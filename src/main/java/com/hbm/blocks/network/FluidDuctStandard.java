package com.hbm.blocks.network;

import com.hbm.blocks.IBlockMulti;
import com.hbm.blocks.ILookOverlay;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.items.ModItems;
import com.hbm.lib.Library;
import com.hbm.tileentity.network.TileEntityPipeBaseNT;
import com.hbm.util.i18n.I18nUtil;
import cpw.mods.fml.client.registry.RenderingRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.IIcon;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.client.event.RenderGameOverlayEvent.Pre;
import net.minecraftforge.common.util.ForgeDirection;

public class FluidDuctStandard extends FluidDuctBase implements IBlockMulti, ILookOverlay {
   @SideOnly(Side.CLIENT)
   protected IIcon[] icon;
   @SideOnly(Side.CLIENT)
   protected IIcon[] overlay;
   public static int renderID = RenderingRegistry.getNextAvailableRenderId();

   public FluidDuctStandard(Material mat) {
      super(mat);
   }

   @SideOnly(Side.CLIENT)
   public void registerBlockIcons(IIconRegister iconRegister) {
      super.registerBlockIcons(iconRegister);
      this.icon = new IIcon[3];
      this.overlay = new IIcon[3];
      this.icon[0] = iconRegister.registerIcon(this.getTextureName());
      this.icon[1] = iconRegister.registerIcon("hbm:pipe_silver");
      this.icon[2] = iconRegister.registerIcon("hbm:pipe_colored");
      this.overlay[0] = iconRegister.registerIcon(this.getTextureName() + "_overlay");
      this.overlay[1] = iconRegister.registerIcon("hbm:pipe_silver_overlay");
      this.overlay[2] = iconRegister.registerIcon("hbm:pipe_colored_overlay");
   }

   @SideOnly(Side.CLIENT)
   public IIcon getIcon(int side, int metadata) {
      return side == 0 ? this.icon[this.rectify(metadata)] : this.overlay[this.rectify(metadata)];
   }

   @SideOnly(Side.CLIENT)
   public void getSubBlocks(Item item, CreativeTabs tab, List list) {
      for (int i = 0; i < 3; i++) {
         list.add(new ItemStack(item, 1, i));
      }
   }

   public int damageDropped(int meta) {
      return this.rectify(meta);
   }

   @SideOnly(Side.CLIENT)
   public ItemStack getPickBlock(MovingObjectPosition target, World world, int x, int y, int z, EntityPlayer player) {
      TileEntity tileEntity = world.getTileEntity(x, y, z);
      if (tileEntity instanceof TileEntityPipeBaseNT) {
         TileEntityPipeBaseNT pipe = (TileEntityPipeBaseNT)tileEntity;
         FluidType fluidType = pipe.getType();
         int retadata = fluidType.getID();
         return new ItemStack(ModItems.fluid_duct, 1, retadata);
      } else {
         return super.getPickBlock(target, world, x, y, z, player);
      }
   }

   public int getRenderType() {
      return renderID;
   }

   public boolean isOpaqueCube() {
      return false;
   }

   public boolean renderAsNormalBlock() {
      return false;
   }

   @Override
   public int getSubCount() {
      return 3;
   }

   public void addCollisionBoxesToList(World world, int x, int y, int z, AxisAlignedBB entityBounding, List list, Entity entity) {
      List<AxisAlignedBB> bbs = new ArrayList<>();
      TileEntity te = world.getTileEntity(x, y, z);
      if (te instanceof TileEntityPipeBaseNT) {
         TileEntityPipeBaseNT pipe = (TileEntityPipeBaseNT)te;
         FluidType type = pipe.getType();
         boolean nX = this.canConnectTo(world, x, y, z, Library.NEG_X, type);
         boolean pX = this.canConnectTo(world, x, y, z, Library.POS_X, type);
         boolean nY = this.canConnectTo(world, x, y, z, Library.NEG_Y, type);
         boolean pY = this.canConnectTo(world, x, y, z, Library.POS_Y, type);
         boolean nZ = this.canConnectTo(world, x, y, z, Library.NEG_Z, type);
         boolean pZ = this.canConnectTo(world, x, y, z, Library.POS_Z, type);
         int mask = 0 + (pX ? 32 : 0) + (nX ? 16 : 0) + (pY ? 8 : 0) + (nY ? 4 : 0) + (pZ ? 2 : 0) + (nZ ? 1 : 0);
         if (mask == 0) {
            bbs.add(AxisAlignedBB.getBoundingBox(x + 0.6875, y + 0.3125, z + 0.3125, x + 1.0, y + 0.6875, z + 0.6875));
            bbs.add(AxisAlignedBB.getBoundingBox(x + 0.0, y + 0.3125, z + 0.3125, x + 0.3125, y + 0.6875, z + 0.6875));
            bbs.add(AxisAlignedBB.getBoundingBox(x + 0.3125, y + 0.6875, z + 0.3125, x + 0.6875, y + 1.0, z + 0.6875));
            bbs.add(AxisAlignedBB.getBoundingBox(x + 0.3125, y + 0.0, z + 0.3125, x + 0.6875, y + 0.3125, z + 0.6875));
            bbs.add(AxisAlignedBB.getBoundingBox(x + 0.3125, y + 0.3125, z + 0.6875, x + 0.6875, y + 0.6875, z + 1.0));
            bbs.add(AxisAlignedBB.getBoundingBox(x + 0.3125, y + 0.3125, z + 0.0, x + 0.6875, y + 0.6875, z + 0.3125));
         } else if (mask == 32 || mask == 16 || mask == 48) {
            bbs.add(AxisAlignedBB.getBoundingBox(x + 0.0, y + 0.3125, z + 0.3125, x + 1.0, y + 0.6875, z + 0.6875));
         } else if (mask == 8 || mask == 4 || mask == 12) {
            bbs.add(AxisAlignedBB.getBoundingBox(x + 0.3125, y + 0.0, z + 0.3125, x + 0.6875, y + 1.0, z + 0.6875));
         } else if (mask != 2 && mask != 1 && mask != 3) {
            bbs.add(AxisAlignedBB.getBoundingBox(x + 0.3125, y + 0.3125, z + 0.3125, x + 0.6875, y + 0.6875, z + 0.6875));
            if (pX) {
               bbs.add(AxisAlignedBB.getBoundingBox(x + 0.6875, y + 0.3125, z + 0.3125, x + 1.0, y + 0.6875, z + 0.6875));
            }

            if (nX) {
               bbs.add(AxisAlignedBB.getBoundingBox(x + 0.0, y + 0.3125, z + 0.3125, x + 0.3125, y + 0.6875, z + 0.6875));
            }

            if (pY) {
               bbs.add(AxisAlignedBB.getBoundingBox(x + 0.3125, y + 0.6875, z + 0.3125, x + 0.6875, y + 1.0, z + 0.6875));
            }

            if (nY) {
               bbs.add(AxisAlignedBB.getBoundingBox(x + 0.3125, y + 0.0, z + 0.3125, x + 0.6875, y + 0.3125, z + 0.6875));
            }

            if (pZ) {
               bbs.add(AxisAlignedBB.getBoundingBox(x + 0.3125, y + 0.3125, z + 0.6875, x + 0.6875, y + 0.6875, z + 1.0));
            }

            if (nZ) {
               bbs.add(AxisAlignedBB.getBoundingBox(x + 0.3125, y + 0.3125, z + 0.0, x + 0.6875, y + 0.6875, z + 0.3125));
            }
         } else {
            bbs.add(AxisAlignedBB.getBoundingBox(x + 0.3125, y + 0.3125, z + 0.0, x + 0.6875, y + 0.6875, z + 1.0));
         }
      }

      for (AxisAlignedBB bb : bbs) {
         if (entityBounding.intersectsWith(bb)) {
            list.add(bb);
         }
      }
   }

   public AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z) {
      this.setBlockBoundsBasedOnState(world, x, y, z);
      return AxisAlignedBB.getBoundingBox(x + this.minX, y + this.minY, z + this.minZ, x + this.maxX, y + this.maxY, z + this.maxZ);
   }

   @SideOnly(Side.CLIENT)
   public AxisAlignedBB getSelectedBoundingBoxFromPool(World world, int x, int y, int z) {
      this.setBlockBoundsBasedOnState(world, x, y, z);
      return AxisAlignedBB.getBoundingBox(x + this.minX, y + this.minY, z + this.minZ, x + this.maxX, y + this.maxY, z + this.maxZ);
   }

   public void setBlockBoundsBasedOnState(IBlockAccess world, int x, int y, int z) {
      TileEntity te = world.getTileEntity(x, y, z);
      if (te instanceof TileEntityPipeBaseNT) {
         TileEntityPipeBaseNT pipe = (TileEntityPipeBaseNT)te;
         FluidType type = pipe.getType();
         boolean nX = this.canConnectTo(world, x, y, z, Library.NEG_X, type);
         boolean pX = this.canConnectTo(world, x, y, z, Library.POS_X, type);
         boolean nY = this.canConnectTo(world, x, y, z, Library.NEG_Y, type);
         boolean pY = this.canConnectTo(world, x, y, z, Library.POS_Y, type);
         boolean nZ = this.canConnectTo(world, x, y, z, Library.NEG_Z, type);
         boolean pZ = this.canConnectTo(world, x, y, z, Library.POS_Z, type);
         int mask = 0 + (pX ? 32 : 0) + (nX ? 16 : 0) + (pY ? 8 : 0) + (nY ? 4 : 0) + (pZ ? 2 : 0) + (nZ ? 1 : 0);
         if (mask == 0) {
            this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
         } else if (mask == 32 || mask == 16 || mask == 48) {
            this.setBlockBounds(0.0F, 0.3125F, 0.3125F, 1.0F, 0.6875F, 0.6875F);
         } else if (mask == 8 || mask == 4 || mask == 12) {
            this.setBlockBounds(0.3125F, 0.0F, 0.3125F, 0.6875F, 1.0F, 0.6875F);
         } else if (mask != 2 && mask != 1 && mask != 3) {
            this.setBlockBounds(nX ? 0.0F : 0.3125F, nY ? 0.0F : 0.3125F, nZ ? 0.0F : 0.3125F, pX ? 1.0F : 0.6875F, pY ? 1.0F : 0.6875F, pZ ? 1.0F : 0.6875F);
         } else {
            this.setBlockBounds(0.3125F, 0.3125F, 0.0F, 0.6875F, 0.6875F, 1.0F);
         }
      }
   }

   public boolean canConnectTo(IBlockAccess world, int x, int y, int z, ForgeDirection dir, FluidType type) {
      return Library.canConnectFluid(world, x + dir.offsetX, y + dir.offsetY, z + dir.offsetZ, dir, type);
   }

   @Override
   public void printHook(Pre event, World world, int x, int y, int z) {
      TileEntity te = world.getTileEntity(x, y, z);
      if (te instanceof TileEntityPipeBaseNT) {
         TileEntityPipeBaseNT duct = (TileEntityPipeBaseNT)te;
         List<String> text = new ArrayList<>();
         text.add("&[" + duct.getType().getColor() + "&]" + duct.getType().getLocalizedName());
         ILookOverlay.printGeneric(event, I18nUtil.resolveKey(this.getUnlocalizedName() + ".name"), 16776960, 4210688, text);
      }
   }
}

package com.hbm.blocks.network;

import com.hbm.blocks.IBlockMulti;
import com.hbm.blocks.ILookOverlay;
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
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.client.event.RenderGameOverlayEvent.Pre;
import net.minecraftforge.common.util.ForgeDirection;

public class FluidDuctBox extends FluidDuctBase implements IBlockMulti, ILookOverlay {
   @SideOnly(Side.CLIENT)
   public IIcon[] iconStraight;
   @SideOnly(Side.CLIENT)
   public IIcon[] iconEnd;
   @SideOnly(Side.CLIENT)
   public IIcon[] iconCurveTL;
   @SideOnly(Side.CLIENT)
   public IIcon[] iconCurveTR;
   @SideOnly(Side.CLIENT)
   public IIcon[] iconCurveBL;
   @SideOnly(Side.CLIENT)
   public IIcon[] iconCurveBR;
   @SideOnly(Side.CLIENT)
   public IIcon[][] iconJunction;
   private static final String[] materials = new String[]{"silver", "copper", "white"};
   public static int renderID = RenderingRegistry.getNextAvailableRenderId();
   public static int cachedColor = 16777215;

   public FluidDuctBox(Material mat) {
      super(mat);
   }

   @SideOnly(Side.CLIENT)
   public void registerBlockIcons(IIconRegister iconRegister) {
      super.registerBlockIcons(iconRegister);
      int count = materials.length;
      this.iconStraight = new IIcon[count];
      this.iconEnd = new IIcon[count];
      this.iconCurveTL = new IIcon[count];
      this.iconCurveTR = new IIcon[count];
      this.iconCurveBL = new IIcon[count];
      this.iconCurveBR = new IIcon[count];
      this.iconJunction = new IIcon[count][5];

      for (int i = 0; i < count; i++) {
         this.iconStraight[i] = iconRegister.registerIcon("hbm:boxduct_" + materials[i] + "_straight");
         this.iconEnd[i] = iconRegister.registerIcon("hbm:boxduct_" + materials[i] + "_end");
         this.iconCurveTL[i] = iconRegister.registerIcon("hbm:boxduct_" + materials[i] + "_curve_tl");
         this.iconCurveTR[i] = iconRegister.registerIcon("hbm:boxduct_" + materials[i] + "_curve_tr");
         this.iconCurveBL[i] = iconRegister.registerIcon("hbm:boxduct_" + materials[i] + "_curve_bl");
         this.iconCurveBR[i] = iconRegister.registerIcon("hbm:boxduct_" + materials[i] + "_curve_br");

         for (int j = 0; j < 5; j++) {
            this.iconJunction[i][j] = iconRegister.registerIcon("hbm:boxduct_" + materials[i] + "_junction_" + j);
         }
      }
   }

   @SideOnly(Side.CLIENT)
   public IIcon getIcon(IBlockAccess world, int x, int y, int z, int side) {
      TileEntity te = world.getTileEntity(x, y, z);
      boolean nX = this.canConnectTo(world, x, y, z, Library.NEG_X, te);
      boolean pX = this.canConnectTo(world, x, y, z, Library.POS_X, te);
      boolean nY = this.canConnectTo(world, x, y, z, Library.NEG_Y, te);
      boolean pY = this.canConnectTo(world, x, y, z, Library.POS_Y, te);
      boolean nZ = this.canConnectTo(world, x, y, z, Library.NEG_Z, te);
      boolean pZ = this.canConnectTo(world, x, y, z, Library.POS_Z, te);
      int mask = 0 + (pX ? 32 : 0) + (nX ? 16 : 0) + (pY ? 8 : 0) + (nY ? 4 : 0) + (pZ ? 2 : 0) + (nZ ? 1 : 0);
      int count = 0 + (pX ? 1 : 0) + (nX ? 1 : 0) + (pY ? 1 : 0) + (nY ? 1 : 0) + (pZ ? 1 : 0) + (nZ ? 1 : 0);
      int meta = world.getBlockMetadata(x, y, z);
      int m = this.rectify(meta);
      if ((mask & 15) == 0 && mask > 0) {
         return side != 4 && side != 5 ? this.iconStraight[m] : this.iconEnd[m];
      } else if ((mask & 60) == 0 && mask > 0) {
         return side != 2 && side != 3 ? this.iconStraight[m] : this.iconEnd[m];
      } else if ((mask & 51) == 0 && mask > 0) {
         return side != 0 && side != 1 ? this.iconStraight[m] : this.iconEnd[m];
      } else if (count != 2) {
         return this.iconJunction[m][meta / 3];
      } else if ((side != 0 || !nY) && (side != 1 || !pY) && (side != 2 || !nZ) && (side != 3 || !pZ) && (side != 4 || !nX) && (side != 5 || !pX)) {
         if ((side != 1 || !nY) && (side != 0 || !pY) && (side != 3 || !nZ) && (side != 2 || !pZ) && (side != 5 || !nX) && (side != 4 || !pX)) {
            if (nY && pZ) {
               return side == 4 ? this.iconCurveBR[m] : this.iconCurveBL[m];
            } else if (nY && nZ) {
               return side == 5 ? this.iconCurveBR[m] : this.iconCurveBL[m];
            } else if (nY && pX) {
               return side == 3 ? this.iconCurveBR[m] : this.iconCurveBL[m];
            } else if (nY && nX) {
               return side == 2 ? this.iconCurveBR[m] : this.iconCurveBL[m];
            } else if (pY && pZ) {
               return side == 4 ? this.iconCurveTR[m] : this.iconCurveTL[m];
            } else if (pY && nZ) {
               return side == 5 ? this.iconCurveTR[m] : this.iconCurveTL[m];
            } else if (pY && pX) {
               return side == 3 ? this.iconCurveTR[m] : this.iconCurveTL[m];
            } else if (pY && nX) {
               return side == 2 ? this.iconCurveTR[m] : this.iconCurveTL[m];
            } else if (pX && nZ) {
               return side == 0 ? this.iconCurveTR[m] : this.iconCurveTR[m];
            } else if (pX && pZ) {
               return side == 0 ? this.iconCurveBR[m] : this.iconCurveBR[m];
            } else if (nX && nZ) {
               return side == 0 ? this.iconCurveTL[m] : this.iconCurveTL[m];
            } else if (nX && pZ) {
               return side == 0 ? this.iconCurveBL[m] : this.iconCurveBL[m];
            } else {
               return this.iconJunction[m][meta / 3];
            }
         } else {
            return this.iconStraight[m];
         }
      } else {
         return this.iconEnd[m];
      }
   }

   @SideOnly(Side.CLIENT)
   public void getSubBlocks(Item item, CreativeTabs tab, List list) {
      for (int i = 0; i < 15; i++) {
         list.add(new ItemStack(item, 1, i));
      }
   }

   public int damageDropped(int meta) {
      return meta % 15;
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

   @SideOnly(Side.CLIENT)
   public boolean shouldSideBeRendered(IBlockAccess p_149646_1_, int p_149646_2_, int p_149646_3_, int p_149646_4_, int p_149646_5_) {
      return true;
   }

   @Override
   public int getSubCount() {
      return 3;
   }

   public void addCollisionBoxesToList(World world, int x, int y, int z, AxisAlignedBB entityBounding, List list, Entity entity) {
      List<AxisAlignedBB> bbs = new ArrayList<>();
      TileEntity te = world.getTileEntity(x, y, z);
      double lower = 0.125;
      double upper = 0.875;
      double jLower = 0.0625;
      double jUpper = 0.9375;
      int meta = world.getBlockMetadata(x, y, z);

      for (int i = 2; i < 13; i += 3) {
         if (meta > i) {
            lower += 0.0625;
            upper -= 0.0625;
            jLower += 0.0625;
            jUpper -= 0.0625;
         }
      }

      boolean nX = this.canConnectTo(world, x, y, z, Library.NEG_X, te);
      boolean pX = this.canConnectTo(world, x, y, z, Library.POS_X, te);
      boolean nY = this.canConnectTo(world, x, y, z, Library.NEG_Y, te);
      boolean pY = this.canConnectTo(world, x, y, z, Library.POS_Y, te);
      boolean nZ = this.canConnectTo(world, x, y, z, Library.NEG_Z, te);
      boolean pZ = this.canConnectTo(world, x, y, z, Library.POS_Z, te);
      int mask = 0 + (pX ? 32 : 0) + (nX ? 16 : 0) + (pY ? 8 : 0) + (nY ? 4 : 0) + (pZ ? 2 : 0) + (nZ ? 1 : 0);
      int count = 0 + (pX ? 1 : 0) + (nX ? 1 : 0) + (pY ? 1 : 0) + (nY ? 1 : 0) + (pZ ? 1 : 0) + (nZ ? 1 : 0);
      if (mask == 0) {
         bbs.add(AxisAlignedBB.getBoundingBox(x + jLower, y + jLower, z + jLower, x + jUpper, y + jUpper, z + jUpper));
      } else if (mask == 32 || mask == 16 || mask == 48) {
         bbs.add(AxisAlignedBB.getBoundingBox(x + 0.0, y + lower, z + lower, x + 1.0, y + upper, z + upper));
      } else if (mask == 8 || mask == 4 || mask == 12) {
         bbs.add(AxisAlignedBB.getBoundingBox(x + lower, y + 0.0, z + lower, x + upper, y + 1.0, z + upper));
      } else if (mask != 2 && mask != 1 && mask != 3) {
         if (count != 2) {
            bbs.add(AxisAlignedBB.getBoundingBox(x + jLower, y + jLower, z + jLower, x + jUpper, y + jUpper, z + jUpper));
         } else {
            bbs.add(AxisAlignedBB.getBoundingBox(x + lower, y + lower, z + lower, x + upper, y + upper, z + upper));
         }

         if (pX) {
            bbs.add(AxisAlignedBB.getBoundingBox(x + upper, y + lower, z + lower, x + 1.0, y + upper, z + upper));
         }

         if (nX) {
            bbs.add(AxisAlignedBB.getBoundingBox(x + 0.0, y + lower, z + lower, x + lower, y + upper, z + upper));
         }

         if (pY) {
            bbs.add(AxisAlignedBB.getBoundingBox(x + lower, y + upper, z + lower, x + upper, y + 1.0, z + upper));
         }

         if (nY) {
            bbs.add(AxisAlignedBB.getBoundingBox(x + lower, y + 0.0, z + lower, x + upper, y + lower, z + upper));
         }

         if (pZ) {
            bbs.add(AxisAlignedBB.getBoundingBox(x + lower, y + lower, z + upper, x + upper, y + upper, z + 1.0));
         }

         if (nZ) {
            bbs.add(AxisAlignedBB.getBoundingBox(x + lower, y + lower, z + 0.0, x + upper, y + upper, z + lower));
         }
      } else {
         bbs.add(AxisAlignedBB.getBoundingBox(x + lower, y + lower, z + 0.0, x + upper, y + upper, z + 1.0));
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
      float lower = 0.125F;
      float upper = 0.875F;
      float jLower = 0.0625F;
      float jUpper = 0.9375F;
      int meta = world.getBlockMetadata(x, y, z);

      for (int i = 2; i < 13; i += 3) {
         if (meta > i) {
            lower += 0.0625F;
            upper -= 0.0625F;
            jLower += 0.0625F;
            jUpper -= 0.0625F;
         }
      }

      boolean nX = this.canConnectTo(world, x, y, z, Library.NEG_X, te);
      boolean pX = this.canConnectTo(world, x, y, z, Library.POS_X, te);
      boolean nY = this.canConnectTo(world, x, y, z, Library.NEG_Y, te);
      boolean pY = this.canConnectTo(world, x, y, z, Library.POS_Y, te);
      boolean nZ = this.canConnectTo(world, x, y, z, Library.NEG_Z, te);
      boolean pZ = this.canConnectTo(world, x, y, z, Library.POS_Z, te);
      int mask = 0 + (pX ? 32 : 0) + (nX ? 16 : 0) + (pY ? 8 : 0) + (nY ? 4 : 0) + (pZ ? 2 : 0) + (nZ ? 1 : 0);
      int count = 0 + (pX ? 1 : 0) + (nX ? 1 : 0) + (pY ? 1 : 0) + (nY ? 1 : 0) + (pZ ? 1 : 0) + (nZ ? 1 : 0);
      if (mask == 0) {
         this.setBlockBounds(jLower, jLower, jLower, jUpper, jUpper, jUpper);
      } else if (mask == 32 || mask == 16 || mask == 48) {
         this.setBlockBounds(0.0F, lower, lower, 1.0F, upper, upper);
      } else if (mask == 8 || mask == 4 || mask == 12) {
         this.setBlockBounds(lower, 0.0F, lower, upper, 1.0F, upper);
      } else if (mask == 2 || mask == 1 || mask == 3) {
         this.setBlockBounds(lower, lower, 0.0F, upper, upper, 1.0F);
      } else if (count != 2) {
         this.setBlockBounds(nX ? 0.0F : jLower, nY ? 0.0F : jLower, nZ ? 0.0F : jLower, pX ? 1.0F : jUpper, pY ? 1.0F : jUpper, pZ ? 1.0F : jUpper);
      } else {
         this.setBlockBounds(nX ? 0.0F : lower, nY ? 0.0F : lower, nZ ? 0.0F : lower, pX ? 1.0F : upper, pY ? 1.0F : upper, pZ ? 1.0F : upper);
      }
   }

   public boolean canConnectTo(IBlockAccess world, int x, int y, int z, ForgeDirection dir, TileEntity tile) {
      return tile instanceof TileEntityPipeBaseNT
         ? Library.canConnectFluid(world, x + dir.offsetX, y + dir.offsetY, z + dir.offsetZ, dir, ((TileEntityPipeBaseNT)tile).getType())
         : false;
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

   @SideOnly(Side.CLIENT)
   public int colorMultiplier(IBlockAccess world, int x, int y, int z) {
      return cachedColor;
   }
}

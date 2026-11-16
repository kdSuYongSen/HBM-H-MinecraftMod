package com.hbm.blocks.generic;

import com.hbm.blocks.ITooltipProvider;
import com.hbm.blocks.ModBlocks;
import com.hbm.util.i18n.I18nUtil;
import cpw.mods.fml.client.registry.RenderingRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.item.EntityXPOrb;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class BlockGrate extends Block implements ITooltipProvider {
   @SideOnly(Side.CLIENT)
   private IIcon sideIcon;
   public static int renderID = RenderingRegistry.getNextAvailableRenderId();

   public BlockGrate(Material material) {
      super(material);
   }

   @SideOnly(Side.CLIENT)
   public void registerBlockIcons(IIconRegister iconRegister) {
      this.blockIcon = iconRegister.registerIcon("hbm" + (this == ModBlocks.steel_grate ? ":grate_top" : ":grate_wide_top"));
      this.sideIcon = iconRegister.registerIcon("hbm:grate_side");
   }

   @SideOnly(Side.CLIENT)
   public IIcon getIcon(int side, int metadata) {
      return side == 1 ? this.blockIcon : (side == 0 ? this.blockIcon : this.sideIcon);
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

   public float getY(int meta) {
      return meta == 9 ? -0.125F : meta * 0.125F;
   }

   public void setBlockBoundsBasedOnState(IBlockAccess world, int x, int y, int z) {
      int meta = world.getBlockMetadata(x, y, z);
      float fy = this.getY(meta);
      this.setBlockBounds(0.0F, fy, 0.0F, 1.0F, fy + 0.125F - (this == ModBlocks.steel_grate_wide ? 0.001F : 0.0F), 1.0F);
   }

   public AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z) {
      int meta = world.getBlockMetadata(x, y, z);
      float fy = this.getY(meta);
      this.setBlockBounds(0.0F, fy, 0.0F, 1.0F, fy + 0.125F - (this == ModBlocks.steel_grate_wide ? 0.001F : 0.0F), 1.0F);
      return AxisAlignedBB.getBoundingBox(x + this.minX, y + this.minY, z + this.minZ, x + this.maxX, y + this.maxY, z + this.maxZ);
   }

   public boolean isSideSolid(IBlockAccess world, int x, int y, int z, ForgeDirection side) {
      int meta = world.getBlockMetadata(x, y, z);
      return side == ForgeDirection.UP && meta == 7 || side == ForgeDirection.DOWN && meta == 0;
   }

   public int onBlockPlaced(World world, int x, int y, int z, int side, float hX, float hY, float hZ, int meta) {
      if (side == 0) {
         return 7;
      } else {
         return side == 1 ? 0 : (int)Math.floor(hY * 8.0);
      }
   }

   public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase player, ItemStack itemStack) {
      if (player.isSneaking()) {
         int meta = world.getBlockMetadata(x, y, z);
         if (meta == 0) {
            Block block = world.getBlock(x, y - 1, z);
            AxisAlignedBB otherBB = block.getCollisionBoundingBoxFromPool(world, x, y - 1, z);
            if (!block.isAir(world, x, y + 1, z) && (otherBB == null || otherBB.maxY - y < -0.05)) {
               world.setBlockMetadataWithNotify(x, y, z, 9, 3);
            }
         } else if (meta == 7) {
            Block block = world.getBlock(x, y + 1, z);
            AxisAlignedBB otherBB = block.getCollisionBoundingBoxFromPool(world, x, y + 1, z);
            if (!block.isAir(world, x, y + 1, z) && (otherBB == null || otherBB.minY - (y + 1) > 0.05)) {
               world.setBlockMetadataWithNotify(x, y, z, 8, 3);
            }
         }
      }
   }

   public void onNeighborBlockChange(World world, int x, int y, int z, Block neighborBlock) {
      if (!world.isRemote) {
         int meta = world.getBlockMetadata(x, y, z);
         boolean breakIt = false;
         if (meta == 9) {
            AxisAlignedBB otherBB = world.getBlock(x, y - 1, z).getCollisionBoundingBoxFromPool(world, x, y - 1, z);
            breakIt = otherBB != null && !(otherBB.maxY - y < -0.05);
         } else if (meta == 8) {
            AxisAlignedBB otherBB = world.getBlock(x, y + 1, z).getCollisionBoundingBoxFromPool(world, x, y + 1, z);
            breakIt = otherBB != null && !(otherBB.minY - (y + 1) > 0.05);
         }

         if (breakIt) {
            this.dropBlockAsItem(world, x, y, z, 0, 0);
            world.setBlockToAir(x, y, z);
         }
      }
   }

   public void addCollisionBoxesToList(World world, int x, int y, int z, AxisAlignedBB entityBounding, List list, Entity entity) {
      if (this == ModBlocks.steel_grate_wide && (entity instanceof EntityItem || entity instanceof EntityXPOrb)) {
         int meta = world.getBlockMetadata(x, y, z);
         if ((entity instanceof EntityItem || entity instanceof EntityXPOrb) && entity.posY < y + meta * 0.125 + 0.375) {
            entity.motionX = 0.0;
            entity.motionY = -0.25;
            entity.motionZ = 0.0;
            entity.setPosition(entity.posX, entity.posY - 0.125, entity.posZ);
         }
      } else {
         super.addCollisionBoxesToList(world, x, y, z, entityBounding, list, entity);
      }
   }

   @Override
   public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean ext) {
      list.add(I18nUtil.resolveKey(this.getUnlocalizedName() + ".desc"));
   }
}

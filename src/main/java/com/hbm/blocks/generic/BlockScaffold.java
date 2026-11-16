package com.hbm.blocks.generic;

import com.hbm.blocks.BlockMulti;
import com.hbm.blocks.ModBlocks;
import cpw.mods.fml.client.registry.RenderingRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.IIcon;
import net.minecraft.util.MathHelper;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class BlockScaffold extends BlockMulti {
   protected String[] variants = new String[]{"scaffold_steel", "scaffold_red", "scaffold_white", "scaffold_yellow"};
   @SideOnly(Side.CLIENT)
   protected IIcon[] icons;
   public static int renderIDScaffold = RenderingRegistry.getNextAvailableRenderId();

   public BlockScaffold() {
      super(Material.iron);
   }

   public int getRenderType() {
      return renderIDScaffold;
   }

   public boolean isOpaqueCube() {
      return false;
   }

   public boolean renderAsNormalBlock() {
      return false;
   }

   @SideOnly(Side.CLIENT)
   public void registerBlockIcons(IIconRegister reg) {
      this.blockIcon = ModBlocks.deco_steel.getIcon(0, 0);
      this.icons = new IIcon[this.variants.length];

      for (int i = 0; i < this.variants.length; i++) {
         this.icons[i] = reg.registerIcon("hbm:" + this.variants[i]);
      }
   }

   @SideOnly(Side.CLIENT)
   public IIcon getIcon(int side, int meta) {
      return this.icons[this.damageDropped(meta)];
   }

   public int onBlockPlaced(World world, int x, int y, int z, int side, float fx, float fy, float fz, int meta) {
      return side;
   }

   public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase player, ItemStack stack) {
      ForgeDirection placed = ForgeDirection.getOrientation(world.getBlockMetadata(x, y, z));
      int meta = stack.getItemDamage();
      if (placed == ForgeDirection.UP || placed == ForgeDirection.DOWN) {
         int rot = MathHelper.floor_double(player.rotationYaw * 4.0F / 360.0F + 0.5) & 3;
         if (rot % 2 == 0) {
            world.setBlockMetadataWithNotify(x, y, z, meta, 2);
         } else {
            world.setBlockMetadataWithNotify(x, y, z, meta + 8, 2);
         }
      } else if (placed != ForgeDirection.NORTH && placed != ForgeDirection.SOUTH) {
         world.setBlockMetadataWithNotify(x, y, z, meta + 12, 2);
      } else {
         world.setBlockMetadataWithNotify(x, y, z, meta + 4, 2);
      }
   }

   @Override
   public int damageDropped(int meta) {
      return this.rectify(meta);
   }

   @Override
   public int getSubCount() {
      return this.variants.length;
   }

   public void setBlockBoundsBasedOnState(IBlockAccess world, int x, int y, int z) {
      int meta = world.getBlockMetadata(x, y, z);
      float f = 0.0625F;
      if (meta >= 12) {
         this.setBlockBounds(0.0F, 2.0F * f, 0.0F, 1.0F, 14.0F * f, 1.0F);
      } else if (meta >= 8) {
         this.setBlockBounds(2.0F * f, 0.0F, 0.0F, 14.0F * f, 1.0F, 1.0F);
      } else if (meta >= 4) {
         this.setBlockBounds(0.0F, 2.0F * f, 0.0F, 1.0F, 14.0F * f, 1.0F);
      } else {
         this.setBlockBounds(0.0F, 0.0F, 2.0F * f, 1.0F, 1.0F, 14.0F * f);
      }
   }

   public AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z) {
      this.setBlockBoundsBasedOnState(world, x, y, z);
      return AxisAlignedBB.getBoundingBox(x + this.minX, y + this.minY, z + this.minZ, x + this.maxX, y + this.maxY, z + this.maxZ);
   }
}

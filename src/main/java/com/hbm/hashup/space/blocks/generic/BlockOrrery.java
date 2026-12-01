// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/blocks/generic/BlockOrrery.java（1:1，仅重写包名）
package com.hbm.hashup.space.blocks.generic;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;

public class BlockOrrery extends BlockContainer {
   public BlockOrrery(Material mat) {
      super(mat);
   }

   public TileEntity createNewTileEntity(World world, int meta) {
      return new BlockOrrery.TileEntityOrrery();
   }

   public int getRenderType() {
      return -1;
   }

   public boolean isOpaqueCube() {
      return false;
   }

   public boolean renderAsNormalBlock() {
      return false;
   }

   public class TileEntityOrrery extends TileEntity {
      AxisAlignedBB bb = null;

      public AxisAlignedBB getRenderBoundingBox() {
         if (this.bb == null) {
            this.bb = AxisAlignedBB.getBoundingBox(this.xCoord - 49, this.yCoord - 19, this.zCoord - 49, this.xCoord + 50, this.yCoord + 20, this.zCoord + 50);
         }

         return this.bb;
      }

      @SideOnly(Side.CLIENT)
      public double getMaxRenderDistanceSquared() {
         return 65536.0;
      }
   }
}

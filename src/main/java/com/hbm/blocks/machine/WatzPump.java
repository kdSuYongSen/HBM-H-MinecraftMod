package com.hbm.blocks.machine;

import com.hbm.blocks.BlockDummyable;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.material.Material;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class WatzPump extends BlockDummyable {
   public WatzPump() {
      super(Material.iron);
   }

   public TileEntity createNewTileEntity(World world, int meta) {
      return meta >= 12 ? new WatzPump.TileEntityWatzPump() : null;
   }

   @Override
   public int[] getDimensions() {
      return new int[]{1, 0, 0, 0, 0, 0};
   }

   @Override
   public int getOffset() {
      return 0;
   }

   public boolean isSideSolid(IBlockAccess world, int x, int y, int z, ForgeDirection side) {
      int meta = world.getBlockMetadata(x, y, z);
      return side == ForgeDirection.UP && meta == 1;
   }

   public static class TileEntityWatzPump extends TileEntity {
      AxisAlignedBB bb = null;

      public boolean canUpdate() {
         return false;
      }

      @SideOnly(Side.CLIENT)
      public double getMaxRenderDistanceSquared() {
         return 65536.0;
      }

      public AxisAlignedBB getRenderBoundingBox() {
         if (this.bb == null) {
            this.bb = AxisAlignedBB.getBoundingBox(this.xCoord - 1, this.yCoord, this.zCoord - 1, this.xCoord + 2, this.yCoord + 2, this.zCoord + 2);
         }

         return this.bb;
      }
   }
}

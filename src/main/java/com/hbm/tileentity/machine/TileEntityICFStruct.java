package com.hbm.tileentity.machine;

import com.hbm.blocks.BlockDummyable;
import com.hbm.blocks.ModBlocks;
import com.hbm.blocks.machine.MachineICF;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraftforge.common.util.ForgeDirection;

public class TileEntityICFStruct extends TileEntity {
   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         if (this.worldObj.getTotalWorldTime() % 20L == 0L) {
            ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata());

            for (int i = -8; i <= 8; i++) {
               if (!this.cbarp(ModBlocks.icf_component, 0, 1, 0, i, dir)) {
                  return;
               }

               if (i != 0 && !this.cbarp(ModBlocks.icf_component, 0, 0, 0, i, dir)) {
                  return;
               }

               if (!this.cbarp(ModBlocks.icf_component, 0, -1, 0, i, dir)) {
                  return;
               }

               if (!this.cbarp(ModBlocks.icf_component, 2, 0, 3, i, dir)) {
                  return;
               }

               for (int j = -1; j <= 1; j++) {
                  if (!this.cbarp(ModBlocks.icf_component, Math.abs(i) <= 2 ? 2 : 4, j, 1, i, dir)) {
                     return;
                  }
               }

               for (int jx = -2; jx <= 2; jx++) {
                  if (!this.cbarp(ModBlocks.icf_component, Math.abs(i) <= 2 ? 2 : 4, jx, 2, i, dir)) {
                     return;
                  }
               }

               for (int jxx = -2; jxx <= 2; jxx++) {
                  if (jxx != 0 && !this.cbarp(ModBlocks.icf_component, Math.abs(i) <= 2 ? 2 : 4, jxx, 3, i, dir)) {
                     return;
                  }
               }

               for (int jxxx = -2; jxxx <= 2; jxxx++) {
                  if (!this.cbarp(ModBlocks.icf_component, Math.abs(i) <= 2 ? 2 : 4, jxxx, 4, i, dir)) {
                     return;
                  }
               }

               for (int jxxxx = -1; jxxxx <= 1; jxxxx++) {
                  if (!this.cbarp(ModBlocks.icf_component, Math.abs(i) <= 2 ? 2 : 4, jxxxx, 5, i, dir)) {
                     return;
                  }
               }
            }

            BlockDummyable.safeRem = true;
            this.worldObj.setBlock(this.xCoord, this.yCoord, this.zCoord, ModBlocks.icf, this.getBlockMetadata() + 10, 3);
            ((MachineICF)ModBlocks.icf)
               .fillSpace(this.worldObj, this.xCoord + dir.offsetX, this.yCoord, this.zCoord + dir.offsetZ, dir, -((MachineICF)ModBlocks.icf).getOffset());
            BlockDummyable.safeRem = false;
         }
      }
   }

   public boolean cbarp(Block block, int meta, int widthwiseOffset, int y, int lengthwiseOffset, ForgeDirection dir) {
      ForgeDirection rot = dir.getRotation(ForgeDirection.UP);
      int ix = this.xCoord + rot.offsetX * lengthwiseOffset + dir.offsetX * widthwiseOffset;
      int iy = this.yCoord + y;
      int iz = this.zCoord + rot.offsetZ * lengthwiseOffset + dir.offsetZ * widthwiseOffset;
      return this.worldObj.getBlock(ix, iy, iz) == block && this.worldObj.getBlockMetadata(ix, iy, iz) == meta;
   }

   public AxisAlignedBB getRenderBoundingBox() {
      return TileEntity.INFINITE_EXTENT_AABB;
   }

   @SideOnly(Side.CLIENT)
   public double getMaxRenderDistanceSquared() {
      return 65536.0;
   }
}

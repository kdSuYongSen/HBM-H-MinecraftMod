package com.hbm.tileentity.machine;

import com.hbm.blocks.BlockDummyable;
import com.hbm.blocks.ModBlocks;
import com.hbm.blocks.machine.fusion.MachineFusionTorus;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraftforge.common.util.ForgeDirection;

public class TileEntityFusionTorusStruct extends TileEntity {
   AxisAlignedBB bb = null;

   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         if (this.worldObj.getTotalWorldTime() % 20L == 0L) {
            for (int y = 0; y < 5; y++) {
               for (int x = 0; x < MachineFusionTorus.layout[0].length; x++) {
                  for (int z = 0; z < MachineFusionTorus.layout[0][0].length; z++) {
                     int ly = y > 2 ? 4 - y : y;
                     int i = MachineFusionTorus.layout[ly][x][z];
                     if (i != 0 && (x != 7 || y != 0 || z != 7) && !this.cbr(ModBlocks.fusion_component, i, x - 7, y, z - 7)) {
                        return;
                     }
                  }
               }
            }

            MachineFusionTorus block = (MachineFusionTorus)ModBlocks.fusion_torus;
            BlockDummyable.safeRem = true;
            this.worldObj.setBlock(this.xCoord, this.yCoord, this.zCoord, ModBlocks.fusion_torus, 12, 3);
            block.fillSpace(this.worldObj, this.xCoord, this.yCoord, this.zCoord - block.getOffset(), ForgeDirection.NORTH, -block.getOffset());
            BlockDummyable.safeRem = false;
         }
      }
   }

   private Block gbr(int x, int y, int z) {
      return this.worldObj.getBlock(this.xCoord + x, this.yCoord + y, this.zCoord + z);
   }

   private int gmr(int x, int y, int z) {
      return this.worldObj.getBlockMetadata(this.xCoord + x, this.yCoord + y, this.zCoord + z);
   }

   private boolean cbr(Block b, int meta, int x, int y, int z) {
      return b == this.gbr(x, y, z) && meta == this.gmr(x, y, z);
   }

   public AxisAlignedBB getRenderBoundingBox() {
      if (this.bb == null) {
         this.bb = AxisAlignedBB.getBoundingBox(this.xCoord - 7, this.yCoord, this.zCoord - 7, this.xCoord + 8, this.yCoord + 5, this.zCoord + 8);
      }

      return this.bb;
   }

   @SideOnly(Side.CLIENT)
   public double getMaxRenderDistanceSquared() {
      return 65536.0;
   }
}

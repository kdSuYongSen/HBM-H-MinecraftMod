package com.hbm.tileentity.network;

import net.minecraft.block.Block;
import net.minecraftforge.common.util.ForgeDirection;

public class TileEntityRadioTorchSender extends TileEntityRadioTorchBase {
   @Override
   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata()).getOpposite();
         int input = this.worldObj
            .getIndirectPowerLevelTo(this.xCoord + dir.offsetX, this.yCoord + dir.offsetY, this.zCoord + dir.offsetZ, this.getBlockMetadata());
         Block b = this.worldObj.getBlock(this.xCoord + dir.offsetX, this.yCoord + dir.offsetY, this.zCoord + dir.offsetZ);
         if (b.hasComparatorInputOverride()) {
            input = b.getComparatorInputOverride(
               this.worldObj, this.xCoord + dir.offsetX, this.yCoord + dir.offsetY, this.zCoord + dir.offsetZ, dir.getOpposite().ordinal()
            );
         }

         boolean shouldSend = this.polling;
         if (input != this.lastState) {
            this.markDirty();
            this.worldObj.markBlockForUpdate(this.xCoord, this.yCoord, this.zCoord);
            this.lastState = input;
            shouldSend = true;
         }

         if (shouldSend && !this.channel.isEmpty()) {
            String toSend = this.customMap ? this.mapping[input] : input + "";
            if (toSend != null && !toSend.isEmpty()) {
               RTTYSystem.broadcast(this.worldObj, this.channel, toSend);
            }
         }
      }

      super.updateEntity();
   }
}

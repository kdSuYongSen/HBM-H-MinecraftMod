package com.hbm.tileentity.machine.pile;

import api.hbm.block.IPileNeutronReceiver;
import com.hbm.blocks.machine.pile.BlockGraphiteNeutronDetector;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;

@Deprecated
public class TileEntityPileNeutronDetector extends TileEntity implements IPileNeutronReceiver {
   public int lastNeutrons;
   public int neutrons;
   public int maxNeutrons = 10;

   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         if (this.neutrons >= this.maxNeutrons && (this.getBlockMetadata() & 8) > 0) {
            ((BlockGraphiteNeutronDetector)this.worldObj.getBlock(this.xCoord, this.yCoord, this.zCoord))
               .triggerRods(this.worldObj, this.xCoord, this.yCoord, this.zCoord);
         }

         if (this.neutrons < this.maxNeutrons && this.lastNeutrons < this.maxNeutrons && (this.getBlockMetadata() & 8) == 0) {
            ((BlockGraphiteNeutronDetector)this.worldObj.getBlock(this.xCoord, this.yCoord, this.zCoord))
               .triggerRods(this.worldObj, this.xCoord, this.yCoord, this.zCoord);
         }

         this.lastNeutrons = this.neutrons;
         this.neutrons = 0;
      }
   }

   @Override
   public void receiveNeutrons(int n) {
      this.neutrons += n;
   }

   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setInteger("maxNeutrons", this.maxNeutrons);
   }

   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.maxNeutrons = nbt.getInteger("maxNeutrons");
   }
}

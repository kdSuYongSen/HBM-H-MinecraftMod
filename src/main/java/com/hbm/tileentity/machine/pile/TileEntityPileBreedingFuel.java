package com.hbm.tileentity.machine.pile;

import api.hbm.block.IPileNeutronReceiver;
import com.hbm.blocks.ModBlocks;
import com.hbm.config.GeneralConfig;
import net.minecraft.nbt.NBTTagCompound;

@Deprecated
public class TileEntityPileBreedingFuel extends TileEntityPileBase implements IPileNeutronReceiver {
   public int neutrons;
   public int lastNeutrons;
   public int progress;
   public static final int maxProgress = GeneralConfig.enable528 ? '\uc350' : 30000;

   @Override
   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         this.react();
         if (this.progress >= maxProgress) {
            this.worldObj.setBlock(this.xCoord, this.yCoord, this.zCoord, ModBlocks.block_graphite_tritium, this.getBlockMetadata(), 3);
         }
      }
   }

   private void react() {
      this.lastNeutrons = this.neutrons;
      this.progress = this.progress + this.neutrons;
      this.neutrons = 0;
      if (this.lastNeutrons > 0) {
         for (int i = 0; i < 2; i++) {
            this.castRay(1);
         }
      }
   }

   @Override
   public void receiveNeutrons(int n) {
      this.neutrons += n;
   }

   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.progress = nbt.getInteger("progress");
      this.neutrons = nbt.getInteger("neutrons");
   }

   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setInteger("progress", this.progress);
      nbt.setInteger("neutrons", this.neutrons);
   }
}

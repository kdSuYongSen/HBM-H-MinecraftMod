package com.hbm.tileentity.machine.pile;

import api.hbm.block.IPileNeutronReceiver;
import com.hbm.blocks.ModBlocks;
import com.hbm.config.GeneralConfig;
import com.hbm.handler.threading.PacketThreading;
import com.hbm.packet.toclient.AuxParticlePacketNT;
import cpw.mods.fml.common.network.NetworkRegistry.TargetPoint;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.MathHelper;

@Deprecated
public class TileEntityPileFuel extends TileEntityPileBase implements IPileNeutronReceiver {
   public int heat;
   public static final int maxHeat = 1000;
   public int neutrons;
   public int lastNeutrons;
   public int progress;
   public static final int maxProgress = GeneralConfig.enable528 ? 75000 : '\uc350';

   @Override
   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         this.dissipateHeat();
         this.checkRedstone(this.react());
         this.transmute();
         if (this.heat >= 1000) {
            this.worldObj.newExplosion(null, this.xCoord + 0.5, this.yCoord + 0.5, this.zCoord + 0.5, 4.0F, true, true);
            this.worldObj.setBlock(this.xCoord, this.yCoord, this.zCoord, ModBlocks.gas_radon_dense);
         }

         if (this.worldObj.rand.nextFloat() * 2.0F <= this.heat / 1000.0F) {
            NBTTagCompound data = new NBTTagCompound();
            data.setString("type", "vanillaExt");
            data.setString("mode", "smoke");
            data.setDouble("mY", 0.05);
            PacketThreading.createAllAroundThreadedPacket(
               new AuxParticlePacketNT(
                  data, this.xCoord + 0.25 + this.worldObj.rand.nextDouble() * 0.5, this.yCoord + 1, this.zCoord + 0.25 + this.worldObj.rand.nextDouble() * 0.5
               ),
               new TargetPoint(this.worldObj.provider.dimensionId, this.xCoord + 0.5, this.yCoord + 1, this.zCoord + 0.5, 20.0)
            );
         }

         if (this.progress >= maxProgress) {
            this.worldObj.setBlock(this.xCoord, this.yCoord, this.zCoord, ModBlocks.block_graphite_plutonium, this.getBlockMetadata() & 7, 3);
         }
      }
   }

   private void dissipateHeat() {
      this.heat = (int)(this.heat - ((this.getBlockMetadata() & 4) == 4 ? this.heat * 0.065 : this.heat * 0.05));
   }

   private int react() {
      int reaction = (int)(this.neutrons * (1.0 - this.heat / 1000.0 * 0.5));
      this.lastNeutrons = this.neutrons;
      this.neutrons = 0;
      int lastProgress = this.progress;
      this.progress += reaction;
      if (reaction <= 0) {
         return lastProgress;
      } else {
         this.heat += reaction;

         for (int i = 0; i < 12; i++) {
            this.castRay((int)Math.max(reaction * 0.25, 1.0));
         }

         return lastProgress;
      }
   }

   private void checkRedstone(int lastProgress) {
      int lastLevel = MathHelper.clamp_int(lastProgress * 16 / maxProgress, 0, 15);
      int newLevel = MathHelper.clamp_int(this.progress * 16 / maxProgress, 0, 15);
      if (lastLevel != newLevel) {
         this.worldObj.notifyBlocksOfNeighborChange(this.xCoord, this.yCoord, this.zCoord, this.getBlockType());
      }
   }

   private void transmute() {
      if ((this.getBlockMetadata() & 8) == 8) {
         if (this.progress < maxProgress - 1000) {
            this.progress = maxProgress - 1000;
         }
      } else if (this.progress >= maxProgress - 1000) {
         this.worldObj.setBlockMetadataWithNotify(this.xCoord, this.yCoord, this.zCoord, this.getBlockMetadata() | 8, 3);
      }
   }

   @Override
   public void receiveNeutrons(int n) {
      this.neutrons += n;
   }

   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.heat = nbt.getInteger("heat");
      this.progress = nbt.getInteger("progress");
      this.neutrons = nbt.getInteger("neutrons");
   }

   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setInteger("heat", this.heat);
      nbt.setInteger("progress", this.progress);
      nbt.setInteger("neutrons", this.neutrons);
   }
}

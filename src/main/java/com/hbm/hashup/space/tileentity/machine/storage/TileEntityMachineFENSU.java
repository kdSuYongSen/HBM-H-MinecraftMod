// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/tileentity/machine/storage/TileEntityMachineFENSU.java（1:1，仅重写包名）
package com.hbm.hashup.space.tileentity.machine.storage;

import api.hbm.energymk2.Nodespace;
import com.hbm.lib.Library;
import com.hbm.util.fauxpointtwelve.BlockPos;
import com.hbm.util.fauxpointtwelve.DirPos;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraftforge.common.util.ForgeDirection;
import com.hbm.hashup.space.api.SpaceEnergyCompat;

public class TileEntityMachineFENSU extends SpaceTileEntityMachineBattery {
   public float prevRotation = 0.0F;
   public float rotation = 0.0F;
   public static final long maxTransfer = 10000000000000000L;

   @Override
   public long getProviderSpeed() {
      int mode = this.getRelevantMode(true);
      return mode != 2 && mode != 1 ? 0L : 10000000000000000L;
   }

   @Override
   public long getReceiverSpeed() {
      int mode = this.getRelevantMode(true);
      return mode != 0 && mode != 1 ? 0L : 10000000000000000L;
   }

   @Override
   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         int mode = this.getRelevantMode(false);
         if (this.node == null || this.node.expired) {
            this.node = Nodespace.getNode(this.worldObj, this.xCoord, this.yCoord, this.zCoord);
            if (this.node == null || this.node.expired) {
               this.node = this.createNode();
               Nodespace.createNode(this.worldObj, this.node);
            }
         }

         long prevPower = this.power;
         this.power = Library.chargeItemsFromTE(this.slots, 1, this.power, this.getMaxPower());
         if (mode == 2 || mode == 1) {
            com.hbm.hashup.space.api.SpaceEnergyCompat.provide(this, this.worldObj, this.xCoord, this.yCoord - 1, this.zCoord, ForgeDirection.DOWN);
         } else if (this.node != null && this.node.hasValidNet()) {
            this.node.net.removeProvider(this);
         }

         byte comp = this.getComparatorPower();
         if (comp != this.lastRedstone) {
            this.markDirty();
         }

         this.lastRedstone = comp;
         if (mode != 0 && mode != 1) {
            if (this.node != null && this.node.hasValidNet()) {
               this.node.net.removeReceiver(this);
            }
         } else if (this.node != null && this.node.hasValidNet()) {
            this.node.net.addReceiver(this);
         }

         this.power = Library.chargeTEFromItems(this.slots, 0, this.power, this.getMaxPower());
         long avg = this.power / 2L + prevPower / 2L;
         this.delta = avg - this.log[0];

         for (int i = 1; i < this.log.length; i++) {
            this.log[i - 1] = this.log[i];
         }

         this.log[19] = avg;
         this.networkPackNT(20);
      }

      if (this.worldObj.isRemote) {
         this.prevRotation = this.rotation;
         this.rotation = this.rotation + this.getSpeed();
         if (this.rotation >= 360.0F) {
            this.rotation -= 360.0F;
            this.prevRotation -= 360.0F;
         }
      }
   }

   @Override
   public Nodespace.PowerNode createNode() {
      return new Nodespace.PowerNode(new BlockPos(this.xCoord, this.yCoord, this.zCoord))
         .setConnections(new DirPos(this.xCoord, this.yCoord - 1, this.zCoord, Library.NEG_Y));
   }

   @Override
   public long getPowerRemainingScaled(long i) {
      double powerScaled = (double)this.power / this.getMaxPower();
      return (long)(i * powerScaled);
   }

   @Override
   public long getMaxPower() {
      return Long.MAX_VALUE;
   }

   public float getSpeed() {
      return (float)Math.pow(Math.log(this.power * 0.75 + 1.0) * 0.05F, 5.0);
   }

   public AxisAlignedBB getRenderBoundingBox() {
      return TileEntity.INFINITE_EXTENT_AABB;
   }

   @SideOnly(Side.CLIENT)
   public double getMaxRenderDistanceSquared() {
      return 65536.0;
   }

   @Override
   public long transferPower(long power) {
      long overshoot = 0L;
      if (power > 10000000000000000L) {
         overshoot += power - 10000000000000000L;
         power = 10000000000000000L;
      }

      long freespace = this.getMaxPower() - this.getPower();
      if (freespace < power) {
         overshoot += power - freespace;
         power = freespace;
      }

      this.setPower(this.getPower() + power);
      return overshoot;
   }
}

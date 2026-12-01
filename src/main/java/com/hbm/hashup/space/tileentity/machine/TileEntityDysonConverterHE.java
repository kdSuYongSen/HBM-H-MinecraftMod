// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/tileentity/machine/TileEntityDysonConverterHE.java（1:1，仅重写包名）
package com.hbm.hashup.space.tileentity.machine;

import api.hbm.energymk2.IEnergyProviderMK2;
import com.hbm.packet.PacketDispatcher;
import com.hbm.packet.toclient.AuxParticlePacketNT;
import com.hbm.hashup.space.tileentity.IDysonConverter;
import com.hbm.tileentity.TileEntityMachineBase;
import com.hbm.util.fauxpointtwelve.DirPos;
import cpw.mods.fml.common.network.NetworkRegistry.TargetPoint;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraftforge.common.util.ForgeDirection;
import com.hbm.hashup.space.api.SpaceEnergyCompat;

public class TileEntityDysonConverterHE extends TileEntityMachineBase implements IDysonConverter, IEnergyProviderMK2 {
   public long power;
   public boolean isConverting;
   private int cooldown;
   AxisAlignedBB bb = null;

   public TileEntityDysonConverterHE() {
      super(0);
   }

   @Override
   public String getName() {
      return "container.machineDysonConverterHE";
   }

   @Override
   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10).getOpposite();
         ForgeDirection rot = dir.getRotation(ForgeDirection.UP);
         DirPos output = new DirPos(this.xCoord + dir.offsetX * 5, this.yCoord, this.zCoord + dir.offsetZ * 5, dir);
         com.hbm.hashup.space.api.SpaceEnergyCompat.provide(this, this.worldObj, output.getX(), output.getY(), output.getZ(), output.getDir());
         this.isConverting = this.power > 0L;
         if (this.isConverting && this.worldObj.getTotalWorldTime() % 2L == 0L) {
            NBTTagCompound dPart = new NBTTagCompound();
            dPart.setString("type", this.worldObj.getTotalWorldTime() % 10L == 0L ? "tau" : "hadron");
            dPart.setByte("count", (byte)1);
            PacketDispatcher.wrapper
               .sendToAllAround(
                  new AuxParticlePacketNT(
                     dPart, this.xCoord + 0.5 + dir.offsetX * 4 + rot.offsetX, this.yCoord + 2.25, this.zCoord + 0.5 + dir.offsetZ * 4 + rot.offsetZ
                  ),
                  new TargetPoint(this.worldObj.provider.dimensionId, this.xCoord, this.yCoord, this.zCoord, 25.0)
               );
            PacketDispatcher.wrapper
               .sendToAllAround(
                  new AuxParticlePacketNT(
                     dPart, this.xCoord + 0.5 + dir.offsetX * 4 - rot.offsetX, this.yCoord + 2.25, this.zCoord + 0.5 + dir.offsetZ * 4 - rot.offsetZ
                  ),
                  new TargetPoint(this.worldObj.provider.dimensionId, this.xCoord, this.yCoord, this.zCoord, 25.0)
               );
            PacketDispatcher.wrapper
               .sendToAllAround(
                  new AuxParticlePacketNT(
                     dPart, this.xCoord + 0.5 + dir.offsetX * 3 + rot.offsetX, this.yCoord + 2.75, this.zCoord + 0.5 + dir.offsetZ * 3 + rot.offsetZ
                  ),
                  new TargetPoint(this.worldObj.provider.dimensionId, this.xCoord, this.yCoord, this.zCoord, 25.0)
               );
            PacketDispatcher.wrapper
               .sendToAllAround(
                  new AuxParticlePacketNT(
                     dPart, this.xCoord + 0.5 + dir.offsetX * 3 - rot.offsetX, this.yCoord + 2.75, this.zCoord + 0.5 + dir.offsetZ * 3 - rot.offsetZ
                  ),
                  new TargetPoint(this.worldObj.provider.dimensionId, this.xCoord, this.yCoord, this.zCoord, 25.0)
               );
            this.cooldown++;
            if (this.cooldown > 10) {
               this.power = 0L;
               this.cooldown = 0;
            }
         }

         this.networkPackNT(250);
      }
   }

   @Override
   public boolean provideEnergy(int x, int y, int z, long energy) {
      ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10);
      int rx = this.xCoord + dir.offsetX * 4;
      int ry = this.yCoord + 1;
      int rz = this.zCoord + dir.offsetZ * 4;
      if (x == rx && y == ry && z == rz) {
         this.power = energy;
         this.cooldown = 0;
         return true;
      } else {
         return false;
      }
   }

   @Override
   public long maximumEnergy() {
      return Long.MAX_VALUE;
   }

   @Override
   public void serialize(ByteBuf buf) {
      super.serialize(buf);
      buf.writeBoolean(this.isConverting);
   }

   @Override
   public void deserialize(ByteBuf buf) {
      super.deserialize(buf);
      this.isConverting = buf.readBoolean();
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
   }

   @Override
   public long getPower() {
      return this.power;
   }

   @Override
   public void setPower(long power) {
      this.power = power;
   }

   @Override
   public long getMaxPower() {
      return this.power;
   }

   public AxisAlignedBB getRenderBoundingBox() {
      if (this.bb == null) {
         this.bb = AxisAlignedBB.getBoundingBox(this.xCoord - 6, this.yCoord, this.zCoord - 6, this.xCoord + 7, this.yCoord + 6, this.zCoord + 7);
      }

      return this.bb;
   }

   @SideOnly(Side.CLIENT)
   public double getMaxRenderDistanceSquared() {
      return 65536.0;
   }
}

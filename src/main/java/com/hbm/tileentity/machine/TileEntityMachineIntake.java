package com.hbm.tileentity.machine;

import api.hbm.energymk2.IEnergyReceiverMK2;
import api.hbm.fluidmk2.IFluidStandardSenderMK2;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.main.MainRegistry;
import com.hbm.sound.AudioWrapper;
import com.hbm.tileentity.TileEntityLoadedBase;
import com.hbm.tileentity.TilePort;
import com.hbm.tileentity.TilePortShapes;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraftforge.common.util.ForgeDirection;

public class TileEntityMachineIntake extends TileEntityLoadedBase implements IEnergyReceiverMK2, IFluidStandardSenderMK2 {
   public FluidTank compair;
   public long power;
   public float fan = 0.0F;
   public float prevFan = 0.0F;
   private AudioWrapper audio;
   protected TilePort.PortDef[] cachedPorts;
   AxisAlignedBB bb = null;

   public TileEntityMachineIntake() {
      this.compair = new FluidTank(Fluids.AIR, 1000);
   }

   public TilePort.PortDef[] getPorts() {
      if (this.cachedPorts == null) {
         this.cachedPorts = TilePortShapes.solderer(this.xCoord, this.yCoord, this.zCoord, this.getBlockMetadata());
      }

      return this.cachedPorts;
   }

   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         this.setupAllPorts(this.getPorts());
         this.updatePortPIFIFO();
         if (this.power >= this.getMaxPower() / 20L) {
            this.compair.setFill(this.compair.getMaxFill());
            this.power = this.power - this.getMaxPower() / 20L;
         }

         this.networkPackNT(50);
      } else {
         this.prevFan = this.fan;
         if (this.power >= this.getMaxPower() / 20L) {
            this.fan += 45.0F;
            if (this.fan >= 360.0F) {
               this.fan -= 360.0F;
               this.prevFan -= 360.0F;
            }

            if (this.audio == null) {
               this.audio = this.createAudioLoop();
               this.audio.startSound();
            } else if (!this.audio.isPlaying()) {
               this.audio = this.rebootAudio(this.audio);
            }

            this.audio.keepAlive();
            this.audio.updateVolume(this.getVolume(0.25F));
         } else if (this.audio != null) {
            this.audio.stopSound();
            this.audio = null;
         }
      }
   }

   @Override
   public AudioWrapper createAudioLoop() {
      return MainRegistry.proxy.getLoopedSound("hbm:block.motor", this.xCoord, this.yCoord, this.zCoord, 0.25F, 10.0F, 1.0F, 20);
   }

   @Override
   public void onChunkUnload() {
      super.onChunkUnload();
      if (this.audio != null) {
         this.audio.stopSound();
         this.audio = null;
      }
   }

   @Override
   public void invalidate() {
      super.invalidate();
      if (this.audio != null) {
         this.audio.stopSound();
         this.audio = null;
      }
   }

   @Override
   public void serialize(ByteBuf buf) {
      super.serialize(buf);
      buf.writeLong(this.power);
      this.compair.serialize(buf);
   }

   @Override
   public void deserialize(ByteBuf buf) {
      super.deserialize(buf);
      this.power = buf.readLong();
      this.compair.deserialize(buf);
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.power = nbt.getLong("power");
      this.compair.readFromNBT(nbt, "compair");
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setLong("power", this.power);
      this.compair.writeToNBT(nbt, "compair");
   }

   @Override
   public boolean canConnect(ForgeDirection dir) {
      return dir != ForgeDirection.UP && dir != ForgeDirection.DOWN;
   }

   @Override
   public boolean canConnect(FluidType type, ForgeDirection dir) {
      return type == Fluids.AIR && dir != ForgeDirection.UP && dir != ForgeDirection.DOWN;
   }

   @Override
   public void setPower(long i) {
      this.power = i;
   }

   @Override
   public long getPower() {
      return this.power;
   }

   @Override
   public long getMaxPower() {
      return 2000L;
   }

   @Override
   public FluidTank[] getAllTanks() {
      return new FluidTank[]{this.compair};
   }

   @Override
   public FluidTank[] getSendingTanks() {
      return new FluidTank[]{this.compair};
   }

   public AxisAlignedBB getRenderBoundingBox() {
      if (this.bb == null) {
         this.bb = AxisAlignedBB.getBoundingBox(this.xCoord - 1, this.yCoord, this.zCoord - 1, this.xCoord + 2, this.yCoord + 1, this.zCoord + 2);
      }

      return this.bb;
   }

   @SideOnly(Side.CLIENT)
   public double getMaxRenderDistanceSquared() {
      return 65536.0;
   }
}

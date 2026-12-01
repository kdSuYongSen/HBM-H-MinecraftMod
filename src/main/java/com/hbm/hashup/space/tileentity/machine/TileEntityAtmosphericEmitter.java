// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/tileentity/machine/TileEntityAtmosphericEmitter.java（1:1，仅重写包名）
package com.hbm.hashup.space.tileentity.machine;

import api.hbm.energymk2.IEnergyReceiverMK2;
import com.hbm.hashup.space.api.fluid.IFluidStandardReceiver;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.hashup.space.inventory.fluid.trait.FT_Gaseous;
import com.hbm.hashup.space.inventory.fluid.trait.SpaceF_Polluting;
import com.hbm.inventory.fluid.trait.FluidTrait;
import com.hbm.inventory.fluid.trait.FluidTraitSimple;
import com.hbm.main.MainRegistry;
import com.hbm.sound.AudioWrapper;
import com.hbm.tileentity.TileEntityLoadedBase;
import com.hbm.util.fauxpointtwelve.DirPos;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraftforge.common.util.ForgeDirection;
import com.hbm.hashup.space.api.SpaceEnergyCompat;
import com.hbm.hashup.space.api.SpaceFluidCompat;

public class TileEntityAtmosphericEmitter extends TileEntityLoadedBase implements IEnergyReceiverMK2, IFluidStandardReceiver {
   public FluidTank tank;
   public long power;
   public float fan = 0.0F;
   public float prevFan = 0.0F;
   private AudioWrapper audio;
   AxisAlignedBB bb = null;

   public TileEntityAtmosphericEmitter() {
      this.tank = new FluidTank(Fluids.NONE, 50000);
   }

   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         if (this.worldObj.getTotalWorldTime() % 20L == 0L) {
            for (DirPos pos : this.getConPos()) {
               com.hbm.hashup.space.api.SpaceFluidCompat.subscribe(this, this.tank.getTankType(), this.worldObj, pos);
               com.hbm.hashup.space.api.SpaceEnergyCompat.trySubscribe(this, this.worldObj, pos);
            }
         }

         this.networkPackNT(50);
         if (this.tank.getFill() > 0) {
            int toSpill = Math.max(this.tank.getFill() / 2, 1);
            if (this.power >= toSpill * 10) {
               if (this.tank.getTankType().hasTrait(FluidTraitSimple.FT_Amat.class)) {
                  this.worldObj.newExplosion(null, this.xCoord + 0.5, this.yCoord + 0.5, this.zCoord + 0.5, 10.0F, true, true);
                  return;
               }

               this.tank.setFill(this.tank.getFill() - toSpill);
               SpaceF_Polluting.pollute(this.worldObj, this.xCoord, this.yCoord, this.zCoord, this.tank.getTankType(), FluidTrait.FluidReleaseType.SPILL, toSpill);
               FT_Gaseous.release(this.worldObj, this.tank.getTankType(), toSpill);
               this.power -= toSpill * 10;
            }
         }
      } else {
         this.prevFan = this.fan;
         if (this.power >= Math.max(this.tank.getFill() / 2, 1) * 10) {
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
            if (this.tank.getFill() > 0 && MainRegistry.proxy.me().getDistance(this.xCoord, this.yCoord, this.zCoord) < 100.0) {
               ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10);
               ForgeDirection rot = dir.getRotation(ForgeDirection.UP);
               NBTTagCompound data = new NBTTagCompound();
               data.setFloat("lift", 0.5F);
               data.setFloat("base", 0.375F);
               data.setFloat("max", 3.0F);
               data.setInteger("life", 100 + this.worldObj.rand.nextInt(50));
               data.setString("type", "tower");
               data.setInteger("color", this.tank.getTankType().getColor());
               data.setDouble("posX", this.xCoord + 0.5 - dir.offsetX * 0.5 + rot.offsetX * 0.5);
               data.setDouble("posZ", this.zCoord + 0.5 - dir.offsetZ * 0.5 + rot.offsetZ * 0.5);
               data.setDouble("posY", this.yCoord + 2.5);
               data.setDouble("mY", 0.2);
               MainRegistry.proxy.effectNT(data);
            }
         } else if (this.audio != null) {
            this.audio.stopSound();
            this.audio = null;
         }
      }
   }

   public DirPos[] getConPos() {
      ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10);
      ForgeDirection rot = dir.getRotation(ForgeDirection.UP);
      return new DirPos[]{
         new DirPos(this.xCoord + dir.offsetX, this.yCoord, this.zCoord + dir.offsetZ, dir),
         new DirPos(this.xCoord + dir.offsetX + rot.offsetX, this.yCoord, this.zCoord + dir.offsetZ + rot.offsetZ, dir),
         new DirPos(this.xCoord - dir.offsetX * 2, this.yCoord, this.zCoord - dir.offsetZ * 2, dir.getOpposite()),
         new DirPos(this.xCoord - dir.offsetX * 2 + rot.offsetX, this.yCoord, this.zCoord - dir.offsetZ * 2 + rot.offsetZ, dir.getOpposite()),
         new DirPos(this.xCoord + rot.offsetX * 2, this.yCoord, this.zCoord + rot.offsetZ * 2, rot),
         new DirPos(this.xCoord + rot.offsetX * 2 - dir.offsetX, this.yCoord, this.zCoord + rot.offsetZ * 2 - dir.offsetZ, rot),
         new DirPos(this.xCoord - rot.offsetX, this.yCoord, this.zCoord - rot.offsetZ, rot.getOpposite()),
         new DirPos(this.xCoord - rot.offsetX - dir.offsetX, this.yCoord, this.zCoord - rot.offsetZ - dir.offsetZ, rot.getOpposite())
      };
   }

   @Override
   public AudioWrapper createAudioLoop() {
      return MainRegistry.proxy.getLoopedSound("hbm:block.motor", this.xCoord, this.yCoord, this.zCoord, 0.25F, 10.0F, 1.0F, 20);
   }

   @Override
   public void onChunkUnload() {
      if (this.audio != null) {
         this.audio.stopSound();
         this.audio = null;
      }
   }

   public void invalidate() {
      super.invalidate();
      if (this.audio != null) {
         this.audio.stopSound();
         this.audio = null;
      }
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.tank.readFromNBT(nbt, "t");
      this.power = nbt.getLong("power");
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setLong("power", this.power);
      this.tank.writeToNBT(nbt, "t");
   }

   @Override
   public void serialize(ByteBuf buf) {
      buf.writeLong(this.power);
      this.tank.serialize(buf);
   }

   @Override
   public void deserialize(ByteBuf buf) {
      this.power = buf.readLong();
      this.tank.deserialize(buf);
   }

   @Override
   public FluidTank[] getAllTanks() {
      return new FluidTank[]{this.tank};
   }

   @Override
   public FluidTank[] getReceivingTanks() {
      return new FluidTank[]{this.tank};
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
      return 250000L;
   }

   public AxisAlignedBB getRenderBoundingBox() {
      if (this.bb == null) {
         this.bb = AxisAlignedBB.getBoundingBox(this.xCoord - 1, this.yCoord, this.zCoord - 1, this.xCoord + 2, this.yCoord + 3, this.zCoord + 2);
      }

      return this.bb;
   }

   @SideOnly(Side.CLIENT)
   public double getMaxRenderDistanceSquared() {
      return 65536.0;
   }
}

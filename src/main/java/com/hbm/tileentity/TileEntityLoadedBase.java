package com.hbm.tileentity;

import api.hbm.energymk2.IEnergyProviderMK2;
import api.hbm.energymk2.IEnergyReceiverMK2;
import api.hbm.energymk2.Nodespace;
import api.hbm.fluidmk2.IFluidStandardReceiverMK2;
import api.hbm.fluidmk2.IFluidStandardSenderMK2;
import api.hbm.tile.ILoadedTile;
import com.hbm.blocks.ModBlocks;
import com.hbm.config.GeneralConfig;
import com.hbm.handler.threading.PacketThreading;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.packet.toclient.BufPacket;
import com.hbm.sound.AudioWrapper;
import com.hbm.util.fauxpointtwelve.BlockPos;
import cpw.mods.fml.common.network.NetworkRegistry.TargetPoint;
import io.netty.buffer.ByteBuf;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.common.util.ForgeDirection;

public class TileEntityLoadedBase extends TileEntity implements ILoadedTile, IBufPacketReceiver {
   public boolean isLoaded = true;
   public boolean muffled = false;
   public boolean tilted = false;
   public int tiltBlocksChecked = 0;
   public int tiltBlocksValid = 0;
   public static boolean destroyPortsOnInvalidate = true;
   @Deprecated
   public TilePort[] powerPorts;
   @Deprecated
   public TilePort[] fluidInPorts;
   @Deprecated
   public TilePort[] fluidOutPorts;
   private ByteBuf lastPackedBuf;

   @Deprecated
   public void setupAllPorts(TilePort.PortDef[] ports) {
      if (ports != null && ports.length != 0) {
         this.setupPowerPorts(ports);
         this.setupFluidPorts(ports);
      }
   }

   @Deprecated
   public void setupPowerPorts(TilePort.PortDef[] ports) {
      if (this.powerPorts == null) {
         this.powerPorts = TilePort.manyToMany(this, ports);

         for (TilePort port : this.powerPorts) {
            port.setupType(Nodespace.THE_POWER_PROVIDER);
         }
      }
   }

   @Deprecated
   public void setupFluidPorts(TilePort.PortDef[] ports) {
      if (this instanceof IFluidStandardReceiverMK2) {
         this.setupFluidInPorts(((IFluidStandardReceiverMK2)this).getReceivingTanks(), TilePort.PortDef.combine(ports));
      }

      if (this instanceof IFluidStandardSenderMK2) {
         this.setupFluidOutPorts(((IFluidStandardSenderMK2)this).getSendingTanks(), TilePort.PortDef.combine(ports));
      }
   }

   @Deprecated
   public void setupFluidInPorts(FluidTank[] tanks, TilePort.PortDef ports) {
      if (this.fluidInPorts == null) {
         this.fluidInPorts = TilePort.oneToMany(this, tanks.length, ports);

         for (int i = 0; i < this.fluidInPorts.length; i++) {
            this.fluidInPorts[i].setupType(tanks[i].getTankType().getNetworkProvider());
         }
      }
   }

   @Deprecated
   public void setupFluidOutPorts(FluidTank[] tanks, TilePort.PortDef ports) {
      if (this.fluidOutPorts == null) {
         this.fluidOutPorts = TilePort.oneToMany(this, tanks.length, ports);

         for (int i = 0; i < this.fluidOutPorts.length; i++) {
            this.fluidOutPorts[i].setupType(tanks[i].getTankType().getNetworkProvider());
         }
      }
   }

   @Deprecated
   public void updateAllPorts() {
      if (this.powerPorts != null) {
         for (TilePort port : this.powerPorts) {
            port.update(this.worldObj);
         }
      }

      if (this.fluidInPorts != null) {
         for (TilePort port : this.fluidInPorts) {
            port.update(this.worldObj);
         }
      }

      if (this.fluidOutPorts != null) {
         for (TilePort port : this.fluidOutPorts) {
            port.update(this.worldObj);
         }
      }
   }

   @Deprecated
   public void updatePortFIFO() {
      this.updateAllPorts();
      if (this instanceof IFluidStandardReceiverMK2) {
         this.receiveFluid(((IFluidStandardReceiverMK2)this).getReceivingTanks());
      }

      if (this instanceof IFluidStandardSenderMK2) {
         this.provideFluid(((IFluidStandardSenderMK2)this).getSendingTanks());
      }
   }

   @Deprecated
   public void updatePortPIFIFO() {
      this.updatePortFIFO();
      this.receivePower();
   }

   @Deprecated
   public void updatePortPOFIFO() {
      this.updatePortFIFO();
      this.providePower();
   }

   @Deprecated
   public void receivePower() {
      if (this.powerPorts != null) {
         if (this instanceof IEnergyReceiverMK2) {
            for (TilePort port : this.powerPorts) {
               port.checkSubscribe(this.worldObj);
            }
         }
      }
   }

   @Deprecated
   public void providePower() {
      if (this.powerPorts != null) {
         if (this instanceof IEnergyProviderMK2) {
            for (TilePort port : this.powerPorts) {
               port.checkProvide(this.worldObj);
            }
         }
      }
   }

   @Deprecated
   public void provideFluid(FluidTank[] tanks) {
      this.provideFluid(tanks, this.fluidOutPorts);
   }

   @Deprecated
   public void provideFluid(FluidTank[] tanks, TilePort[] ports) {
      if (ports != null && ports.length == tanks.length) {
         for (int i = 0; i < ports.length; i++) {
            ports[i].setupType(tanks[i].getTankType().getNetworkProvider());
            if (!ports[i].needsRebuild) {
               ports[i].checkProvide(this.worldObj);
            }
         }
      }
   }

   @Deprecated
   public void receiveFluid(FluidTank[] tanks) {
      this.receiveFluid(tanks, this.fluidInPorts);
   }

   @Deprecated
   public void receiveFluid(FluidTank[] tanks, TilePort[] ports) {
      if (ports != null && ports.length == tanks.length) {
         for (int i = 0; i < ports.length; i++) {
            ports[i].setupType(tanks[i].getTankType().getNetworkProvider());
            if (!ports[i].needsRebuild) {
               ports[i].checkSubscribe(this.worldObj);
            }
         }
      }
   }

   @Deprecated
   public void destroyAllPorts() {
      if (this.powerPorts != null) {
         for (int i = 0; i < this.powerPorts.length; i++) {
            this.powerPorts[i].disableIfPresent(this.worldObj);
            this.powerPorts[i] = null;
         }
      }

      if (this.fluidInPorts != null) {
         for (int i = 0; i < this.fluidInPorts.length; i++) {
            this.fluidInPorts[i].disableIfPresent(this.worldObj);
            this.fluidInPorts[i] = null;
         }
      }

      if (this.fluidOutPorts != null) {
         for (int i = 0; i < this.fluidOutPorts.length; i++) {
            this.fluidOutPorts[i].disableIfPresent(this.worldObj);
            this.fluidOutPorts[i] = null;
         }
      }

      this.powerPorts = null;
      this.fluidInPorts = null;
      this.fluidOutPorts = null;
   }

   @Override
   public boolean isLoaded() {
      return this.isLoaded;
   }

   public void onChunkUnload() {
      super.onChunkUnload();
      this.isLoaded = false;
      if (this.powerPorts != null) {
         for (TilePort port : this.powerPorts) {
            port.disableIfPresent(this.worldObj);
         }
      }

      if (this.fluidInPorts != null) {
         for (TilePort port : this.fluidInPorts) {
            port.disableIfPresent(this.worldObj);
         }
      }

      if (this.fluidOutPorts != null) {
         for (TilePort port : this.fluidOutPorts) {
            port.disableIfPresent(this.worldObj);
         }
      }
   }

   public void invalidate() {
      super.invalidate();
      if (destroyPortsOnInvalidate) {
         if (this.powerPorts != null) {
            for (TilePort port : this.powerPorts) {
               port.disableIfPresent(this.worldObj);
            }
         }

         if (this.fluidInPorts != null) {
            for (TilePort port : this.fluidInPorts) {
               port.disableIfPresent(this.worldObj);
            }
         }

         if (this.fluidOutPorts != null) {
            for (TilePort port : this.fluidOutPorts) {
               port.disableIfPresent(this.worldObj);
            }
         }
      }
   }

   public void markChanged() {
      this.worldObj.markTileEntityChunkModified(this.xCoord, this.yCoord, this.zCoord, this);
   }

   public AudioWrapper createAudioLoop() {
      return null;
   }

   public AudioWrapper rebootAudio(AudioWrapper wrapper) {
      wrapper.stopSound();
      AudioWrapper audio = this.createAudioLoop();
      audio.startSound();
      return audio;
   }

   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.muffled = nbt.getBoolean("muffled");
      this.tilted = nbt.getBoolean("tilted");
   }

   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setBoolean("muffled", this.muffled);
      nbt.setBoolean("tilted", this.tilted);
   }

   public float getVolume(float baseVolume) {
      return this.muffled ? baseVolume * 0.1F : baseVolume;
   }

   @Override
   public void serialize(ByteBuf buf) {
      buf.writeBoolean(this.muffled);
      buf.writeBoolean(this.tilted);
   }

   @Override
   public void deserialize(ByteBuf buf) {
      this.muffled = buf.readBoolean();
      this.tilted = buf.readBoolean();
   }

   public void networkPackNT(int range) {
      if (!this.worldObj.isRemote) {
         BufPacket packet = new BufPacket(this.xCoord, this.yCoord, this.zCoord, this);
         ByteBuf preBuf = packet.getCompiledBuffer();
         if (!preBuf.equals(this.lastPackedBuf) || this.worldObj.getTotalWorldTime() % 20L == 0L) {
            this.lastPackedBuf = preBuf.copy();
            PacketThreading.createAllAroundThreadedPacket(
               packet, new TargetPoint(this.worldObj.provider.dimensionId, this.xCoord, this.yCoord, this.zCoord, range)
            );
         }
      }
   }

   public void checkTilt(TileEntityLoadedBase.TiltType cfg, boolean extraHeavy) {
      boolean doesTilt = false;
      if (cfg == TileEntityLoadedBase.TiltType.UNAVOIDABLE) {
         doesTilt = true;
      }

      if (cfg == TileEntityLoadedBase.TiltType.CONFIG && GeneralConfig.enableMachineGravity) {
         doesTilt = true;
      }

      if (cfg == TileEntityLoadedBase.TiltType.CONFIG && GeneralConfig.enable528MachineGravity) {
         doesTilt = true;
      }

      if (!doesTilt) {
         this.tilted = false;
      } else if (this.getFloorCount() <= 0) {
         this.tilted = false;
      } else if ((this.worldObj.getTotalWorldTime() + BlockPos.getIdentity(this.xCoord, this.yCoord, this.zCoord)) % 20L == 0L) {
         if (this.tiltBlocksChecked >= this.getFloorCount()) {
            if (this.tiltBlocksValid >= this.tiltBlocksChecked * 0.95) {
               this.tilted = false;
            } else {
               if (!this.tilted) {
                  this.worldObj.playSoundEffect(this.xCoord + 0.5, this.yCoord + 0.5, this.zCoord + 0.5, "hbm:block.metalImpact", 3.0F, 1.0F);
               }

               this.tilted = true;
            }

            this.markChanged();
            this.tiltBlocksChecked = 0;
            this.tiltBlocksValid = 0;
         }

         BlockPos pos = this.getFloorPosFromIndex(this.tiltBlocksChecked);
         if (pos != null) {
            Block ground = this.worldObj.getBlock(pos.getX(), pos.getY(), pos.getZ());
            this.tiltBlocksChecked++;
            if (extraHeavy) {
               if (!ground.isBlockSolid(this.worldObj, pos.getX(), pos.getY(), pos.getZ(), 1)) {
                  return;
               }

               if (!ground.isNormalCube()) {
                  return;
               }

               if (ground.getMaterial() == Material.sand || ground.getMaterial() == Material.cloth || ground.getMaterial() == Material.ground) {
                  return;
               }

               if (ground.getExplosionResistance(null) < Blocks.stone.getExplosionResistance(null)) {
                  return;
               }

               this.tiltBlocksValid++;
            } else {
               if (!ground.isSideSolid(this.worldObj, pos.getX(), pos.getY(), pos.getZ(), ForgeDirection.UP)) {
                  return;
               }

               if (ground.getMaterial() == Material.sand) {
                  return;
               }

               if (ground == ModBlocks.dirt_dead || ground == ModBlocks.dirt_oily || ground == ModBlocks.stone_cracked) {
                  return;
               }

               this.tiltBlocksValid++;
            }
         }
      }
   }

   public int getFloorCount() {
      return 0;
   }

   public BlockPos getFloorPosFromIndex(int index) {
      return null;
   }

   public BlockPos standardFloor3x3(int index) {
      return new BlockPos(this.xCoord - 1 + index / 2 * 2, this.yCoord - 1, this.zCoord - 1 + index % 2 * 2);
   }

   public BlockPos standardFloor5x5(int index) {
      return new BlockPos(this.xCoord - 2 + index / 3 * 2, this.yCoord - 1, this.zCoord - 2 + index % 3 * 2);
   }

   public BlockPos standardFloor7x7(int index) {
      return new BlockPos(this.xCoord - 3 + index / 4 * 2, this.yCoord - 1, this.zCoord - 3 + index % 4 * 2);
   }

   public static enum TiltType {
      UNAVOIDABLE,
      CONFIG;
   }
}

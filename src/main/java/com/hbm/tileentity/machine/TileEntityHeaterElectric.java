package com.hbm.tileentity.machine;

import api.hbm.energymk2.IEnergyReceiverMK2;
import api.hbm.tile.IHeatSource;
import api.hbm.tile.IInfoProviderEC;
import com.hbm.interfaces.ICopiable;
import com.hbm.main.MainRegistry;
import com.hbm.sound.AudioWrapper;
import com.hbm.tileentity.IBufPacketReceiver;
import com.hbm.tileentity.TileEntityLoadedBase;
import com.hbm.tileentity.TilePort;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class TileEntityHeaterElectric extends TileEntityLoadedBase implements IHeatSource, IEnergyReceiverMK2, IBufPacketReceiver, ICopiable, IInfoProviderEC {
   public long power;
   public int heatEnergy;
   public boolean isOn;
   protected int setting = 0;
   private AudioWrapper audio;
   protected TilePort.PortDef[] cachedPorts;
   AxisAlignedBB bb = null;

   public TilePort.PortDef[] getPorts() {
      if (this.cachedPorts == null) {
         ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10);
         this.cachedPorts = new TilePort.PortDef[]{TilePort.PortDef.make(this.xCoord + dir.offsetX * 2, this.yCoord, this.zCoord + dir.offsetZ * 2, dir)};
      }

      return this.cachedPorts;
   }

   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         this.setupPowerPorts(this.getPorts());
         this.updateAllPorts();
         this.receivePower();
         this.heatEnergy = (int)(this.heatEnergy * 0.999);
         this.tryPullHeat();
         this.isOn = false;
         if (this.setting > 0 && this.power >= this.getConsumption()) {
            this.power = this.power - this.getConsumption();
            this.heatEnergy = this.heatEnergy + this.getHeatGen();
            this.isOn = true;
         }

         this.networkPackNT(25);
      } else if (this.isOn) {
         if (this.audio == null) {
            this.audio = this.createAudioLoop();
            this.audio.startSound();
         } else if (!this.audio.isPlaying()) {
            this.audio = this.rebootAudio(this.audio);
         }

         this.audio.updateVolume(this.getVolume(1.0F));
         this.audio.keepAlive();
      } else if (this.audio != null) {
         this.audio.stopSound();
         this.audio = null;
      }
   }

   @Override
   public AudioWrapper createAudioLoop() {
      return MainRegistry.proxy.getLoopedSound("hbm:block.electricHum", this.xCoord, this.yCoord, this.zCoord, 0.25F, 7.5F, 1.0F, 20);
   }

   @Override
   public void onChunkUnload() {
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
      buf.writeBoolean(this.muffled);
      buf.writeByte(this.setting);
      buf.writeInt(this.heatEnergy);
      buf.writeBoolean(this.isOn);
   }

   @Override
   public void deserialize(ByteBuf buf) {
      this.muffled = buf.readBoolean();
      this.setting = buf.readByte();
      this.heatEnergy = buf.readInt();
      this.isOn = buf.readBoolean();
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.power = nbt.getLong("power");
      this.setting = nbt.getInteger("setting");
      this.heatEnergy = nbt.getInteger("heatEnergy");
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setLong("power", this.power);
      nbt.setInteger("setting", this.setting);
      nbt.setInteger("heatEnergy", this.heatEnergy);
   }

   protected void tryPullHeat() {
      TileEntity con = this.worldObj.getTileEntity(this.xCoord, this.yCoord - 1, this.zCoord);
      if (con instanceof IHeatSource) {
         IHeatSource source = (IHeatSource)con;
         this.heatEnergy = (int)(this.heatEnergy + source.getHeatStored() * 0.85);
         source.useUpHeat(source.getHeatStored());
      }
   }

   public void toggleSetting() {
      this.setting++;
      if (this.setting > 10) {
         this.setting = 0;
      }
   }

   @Override
   public long getPower() {
      return this.power;
   }

   public long getConsumption() {
      return (long)(Math.pow(this.setting, 1.4) * 200.0);
   }

   @Override
   public long getMaxPower() {
      return this.getConsumption() * 20L;
   }

   public int getHeatGen() {
      return this.setting * 100;
   }

   @Override
   public void setPower(long power) {
      this.power = power;
   }

   @Override
   public int getHeatStored() {
      return this.heatEnergy;
   }

   @Override
   public void useUpHeat(int heat) {
      this.heatEnergy = Math.max(0, this.heatEnergy - heat);
   }

   public AxisAlignedBB getRenderBoundingBox() {
      if (this.bb == null) {
         this.bb = AxisAlignedBB.getBoundingBox(this.xCoord - 2, this.yCoord, this.zCoord - 2, this.xCoord + 3, this.yCoord + 1, this.zCoord + 3);
      }

      return this.bb;
   }

   @SideOnly(Side.CLIENT)
   public double getMaxRenderDistanceSquared() {
      return 65536.0;
   }

   @Override
   public void provideExtraInfo(NBTTagCompound data) {
      data.setLong("consumptionHE", this.getConsumption());
      data.setLong("energyTU", this.getHeatStored());
      data.setLong("outputTU", this.getHeatGen());
   }

   @Override
   public NBTTagCompound getSettings(World world, int x, int y, int z) {
      NBTTagCompound nbt = new NBTTagCompound();
      nbt.setInteger("setting", this.setting);
      return nbt;
   }

   @Override
   public void pasteSettings(NBTTagCompound nbt, int index, World world, EntityPlayer player, int x, int y, int z) {
      this.setting = nbt.getInteger("setting");
   }
}

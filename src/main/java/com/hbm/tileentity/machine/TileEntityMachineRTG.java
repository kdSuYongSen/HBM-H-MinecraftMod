package com.hbm.tileentity.machine;

import api.hbm.energymk2.IEnergyProviderMK2;
import api.hbm.tile.IInfoProviderEC;
import com.hbm.config.VersatileConfig;
import com.hbm.inventory.container.ContainerMachineRTG;
import com.hbm.inventory.gui.GUIMachineRTG;
import com.hbm.tileentity.IGUIProvider;
import com.hbm.tileentity.TileEntityMachineBase;
import com.hbm.tileentity.TilePort;
import com.hbm.tileentity.TilePortShapes;
import com.hbm.util.RTGUtil;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.ISidedInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

public class TileEntityMachineRTG extends TileEntityMachineBase implements ISidedInventory, IEnergyProviderMK2, IGUIProvider, IInfoProviderEC {
   public int heat;
   public final int heatMax = VersatileConfig.rtgDecay() ? 600 : 200;
   public long power;
   public final long powerMax = 100000L;
   public static final int[] slot_io = new int[]{0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14};
   protected TilePort.PortDef[] cachedPorts;

   public TileEntityMachineRTG() {
      super(15);
   }

   @Override
   public String getName() {
      return "container.rtg";
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.power = nbt.getLong("power");
      this.heat = nbt.getInteger("heat");
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setLong("power", this.power);
      nbt.setInteger("heat", this.heat);
   }

   @Override
   public int[] getAccessibleSlotsFromSide(int p_94128_1_) {
      return slot_io;
   }

   @Override
   public boolean canInsertItem(int i, ItemStack itemStack, int j) {
      return this.isItemValidForSlot(i, itemStack);
   }

   @Override
   public boolean canExtractItem(int i, ItemStack itemStack, int j) {
      return false;
   }

   public long getPowerScaled(long i) {
      return this.power * i / 100000L;
   }

   public int getHeatScaled(int i) {
      return this.heat * i / this.heatMax;
   }

   public boolean hasPower() {
      return this.power > 0L;
   }

   public boolean hasHeat() {
      return RTGUtil.hasHeat(this.slots, slot_io);
   }

   public TilePort.PortDef[] getPorts() {
      if (this.cachedPorts == null) {
         this.cachedPorts = TilePortShapes.around(this.xCoord, this.yCoord, this.zCoord);
      }

      return this.cachedPorts;
   }

   @Override
   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         this.setupPowerPorts(this.getPorts());
         this.updateAllPorts();
         this.providePower();
         this.heat = RTGUtil.updateRTGs(this.slots, slot_io);
         if (this.heat > this.heatMax) {
            this.heat = this.heatMax;
         }

         this.power = this.power + this.heat * 5;
         if (this.power > 100000L) {
            this.power = 100000L;
         }

         this.networkPackNT(50);
      }
   }

   @Override
   public void serialize(ByteBuf buf) {
      super.serialize(buf);
      buf.writeLong(this.power);
   }

   @Override
   public void deserialize(ByteBuf buf) {
      super.deserialize(buf);
      this.power = buf.readLong();
   }

   @Override
   public long getPower() {
      return this.power;
   }

   @Override
   public long getMaxPower() {
      return 100000L;
   }

   @Override
   public void setPower(long i) {
      this.power = i;
   }

   @Override
   public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new ContainerMachineRTG(player.inventory, this);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUIMachineRTG(player.inventory, this);
   }

   @Override
   public void provideExtraInfo(NBTTagCompound data) {
      data.setBoolean("active", this.heat > 0);
      data.setDouble("output", this.heat * 5.0);
   }
}

// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/tileentity/machine/TileEntityMachineTurbine.java（1:1，仅重写包名）
package com.hbm.hashup.space.tileentity.machine;

import api.hbm.energymk2.IBatteryItem;
import api.hbm.energymk2.IEnergyProviderMK2;
import com.hbm.hashup.space.api.fluid.IFluidStandardTransceiver;
import api.hbm.tile.IInfoProviderEC;
import com.google.gson.JsonObject;
import com.google.gson.stream.JsonWriter;
import com.hbm.handler.CompatHandler;
import com.hbm.hashup.space.inventory.container.ContainerMachineTurbine;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.inventory.fluid.trait.FT_Coolable;
import com.hbm.hashup.space.inventory.gui.GUIMachineTurbine;
import com.hbm.lib.Library;
import com.hbm.tileentity.IBufPacketReceiver;
import com.hbm.tileentity.IConfigurableMachine;
import com.hbm.tileentity.IFluidCopiable;
import com.hbm.tileentity.IGUIProvider;
import com.hbm.tileentity.TileEntityLoadedBase;
import cpw.mods.fml.common.Optional.Interface;
import cpw.mods.fml.common.Optional.InterfaceList;
import cpw.mods.fml.common.Optional.Method;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import java.io.IOException;
import li.cil.oc.api.machine.Arguments;
import li.cil.oc.api.machine.Callback;
import li.cil.oc.api.machine.Context;
import li.cil.oc.api.network.SimpleComponent;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.ISidedInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;
import com.hbm.hashup.space.api.SpaceEnergyCompat;
import com.hbm.hashup.space.api.SpaceFluidCompat;

@InterfaceList({@Interface(
      iface = "li.cil.oc.api.network.SimpleComponent",
      modid = "OpenComputers"
   )})
public class TileEntityMachineTurbine
   extends TileEntityLoadedBase
   implements ISidedInventory,
   IEnergyProviderMK2,
   IFluidStandardTransceiver,
   IBufPacketReceiver,
   IGUIProvider,
   SimpleComponent,
   IInfoProviderEC,
   CompatHandler.OCComponent,
   IConfigurableMachine,
   IFluidCopiable {
   private ItemStack[] slots;
   public long power;
   public int age = 0;
   public FluidTank[] tanks;
   private static final int[] slots_top = new int[]{4};
   private static final int[] slots_bottom = new int[]{6};
   private static final int[] slots_side = new int[]{4};
   private String customName;
   protected double[] info = new double[3];
   public static long maxPower = 1000000L;
   public static int inputTankSize = 64000;
   public static int outputTankSize = 128000;
   public static int maxSteamPerTick = 6000;
   public static double efficiency = 0.85;

   public TileEntityMachineTurbine() {
      this.slots = new ItemStack[7];
      this.tanks = new FluidTank[2];
      this.tanks[0] = new FluidTank(Fluids.STEAM, inputTankSize);
      this.tanks[1] = new FluidTank(Fluids.SPENTSTEAM, outputTankSize);
   }

   @Override
   public String getConfigName() {
      return "steamturbine";
   }

   @Override
   public void readIfPresent(JsonObject obj) {
      maxPower = IConfigurableMachine.grab(obj, "L:maxPower", maxPower);
      inputTankSize = IConfigurableMachine.grab(obj, "I:inputTankSize", inputTankSize);
      outputTankSize = IConfigurableMachine.grab(obj, "I:outputTankSize", outputTankSize);
      maxSteamPerTick = IConfigurableMachine.grab(obj, "I:maxSteamPerTick", maxSteamPerTick);
      efficiency = IConfigurableMachine.grab(obj, "D:efficiency", efficiency);
   }

   @Override
   public void writeConfig(JsonWriter writer) throws IOException {
      writer.name("L:maxPower").value(maxPower);
      writer.name("I:inputTankSize").value(inputTankSize);
      writer.name("I:outputTankSize").value(outputTankSize);
      writer.name("I:maxSteamPerTick").value(maxSteamPerTick);
      writer.name("D:efficiency").value(efficiency);
   }

   public int getSizeInventory() {
      return this.slots.length;
   }

   public ItemStack getStackInSlot(int i) {
      return this.slots[i];
   }

   public ItemStack getStackInSlotOnClosing(int i) {
      if (this.slots[i] != null) {
         ItemStack itemStack = this.slots[i];
         this.slots[i] = null;
         return itemStack;
      } else {
         return null;
      }
   }

   public void setInventorySlotContents(int i, ItemStack itemStack) {
      this.slots[i] = itemStack;
      if (itemStack != null && itemStack.stackSize > this.getInventoryStackLimit()) {
         itemStack.stackSize = this.getInventoryStackLimit();
      }
   }

   public String getInventoryName() {
      return this.hasCustomInventoryName() ? this.customName : "container.machineTurbine";
   }

   public boolean hasCustomInventoryName() {
      return this.customName != null && this.customName.length() > 0;
   }

   public void setCustomName(String name) {
      this.customName = name;
      this.markDirty();
   }

   public int getInventoryStackLimit() {
      return 64;
   }

   public boolean isUseableByPlayer(EntityPlayer player) {
      return this.worldObj.getTileEntity(this.xCoord, this.yCoord, this.zCoord) != this
         ? false
         : player.getDistanceSq(this.xCoord + 0.5, this.yCoord + 0.5, this.zCoord + 0.5) <= 64.0;
   }

   public void openInventory() {
   }

   public void closeInventory() {
   }

   public boolean isItemValidForSlot(int i, ItemStack stack) {
      return i == 4 && stack != null && stack.getItem() instanceof IBatteryItem;
   }

   public ItemStack decrStackSize(int i, int j) {
      if (this.slots[i] != null) {
         if (this.slots[i].stackSize <= j) {
            ItemStack itemStack = this.slots[i];
            this.slots[i] = null;
            return itemStack;
         } else {
            ItemStack itemStack1 = this.slots[i].splitStack(j);
            if (this.slots[i].stackSize == 0) {
               this.slots[i] = null;
            }

            return itemStack1;
         }
      } else {
         return null;
      }
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      NBTTagList list = nbt.getTagList("items", 10);
      this.tanks[0].readFromNBT(nbt, "water");
      this.tanks[1].readFromNBT(nbt, "steam");
      this.power = nbt.getLong("power");
      this.slots = new ItemStack[this.getSizeInventory()];

      for (int i = 0; i < list.tagCount(); i++) {
         NBTTagCompound nbt1 = list.getCompoundTagAt(i);
         byte b0 = nbt1.getByte("slot");
         if (b0 >= 0 && b0 < this.slots.length) {
            this.slots[b0] = ItemStack.loadItemStackFromNBT(nbt1);
         }
      }

      this.customName = nbt.getString("name");
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      this.tanks[0].writeToNBT(nbt, "water");
      this.tanks[1].writeToNBT(nbt, "steam");
      nbt.setLong("power", this.power);
      NBTTagList list = new NBTTagList();

      for (int i = 0; i < this.slots.length; i++) {
         if (this.slots[i] != null) {
            NBTTagCompound nbt1 = new NBTTagCompound();
            nbt1.setByte("slot", (byte)i);
            this.slots[i].writeToNBT(nbt1);
            list.appendTag(nbt1);
         }
      }

      nbt.setTag("items", list);
      if (this.customName != null) {
         nbt.setString("name", this.customName);
      }
   }

   public int[] getAccessibleSlotsFromSide(int p_94128_1_) {
      return p_94128_1_ == 0 ? slots_bottom : (p_94128_1_ == 1 ? slots_top : slots_side);
   }

   public boolean canInsertItem(int i, ItemStack itemStack, int j) {
      return this.isItemValidForSlot(i, itemStack);
   }

   public boolean canExtractItem(int i, ItemStack itemStack, int j) {
      return false;
   }

   public long getPowerScaled(int i) {
      return this.power * i / maxPower;
   }

   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         this.info = new double[3];
         this.age++;
         if (this.age >= 2) {
            this.age = 0;
         }

         this.subscribeToAllAround(this.tanks[0].getTankType(), this);

         for (ForgeDirection dir : ForgeDirection.VALID_DIRECTIONS) {
            com.hbm.hashup.space.api.SpaceEnergyCompat.provide(this, this.worldObj, this.xCoord + dir.offsetX, this.yCoord + dir.offsetY, this.zCoord + dir.offsetZ, dir);
         }

         this.tanks[0].setType(0, 1, this.slots);
         this.tanks[0].loadTank(2, 3, this.slots);
         this.power = Library.chargeItemsFromTE(this.slots, 4, this.power, maxPower);
         this.power = (long)(this.power * 0.95);
         FluidType in = this.tanks[0].getTankType();
         boolean valid = false;
         if (in.hasTrait(FT_Coolable.class)) {
            FT_Coolable trait = in.getTrait(FT_Coolable.class);
            double eff = trait.getEfficiency(FT_Coolable.CoolingType.TURBINE) * efficiency;
            if (eff > 0.0) {
               this.tanks[1].setTankType(trait.coolsTo);
               int inputOps = this.tanks[0].getFill() / trait.amountReq;
               int outputOps = (this.tanks[1].getMaxFill() - this.tanks[1].getFill()) / trait.amountProduced;
               int cap = maxSteamPerTick / trait.amountReq;
               int ops = Math.min(inputOps, Math.min(outputOps, cap));
               this.tanks[0].setFill(this.tanks[0].getFill() - ops * trait.amountReq);
               this.tanks[1].setFill(this.tanks[1].getFill() + ops * trait.amountProduced);
               this.power = (long)(this.power + ops * trait.heatEnergy * eff);
               this.info[0] = ops * trait.amountReq;
               this.info[1] = ops * trait.amountProduced;
               this.info[2] = ops * trait.heatEnergy * eff;
               valid = true;
            }
         }

         if (!valid) {
            this.tanks[1].setTankType(Fluids.NONE);
         }

         if (this.power > maxPower) {
            this.power = maxPower;
         }

         com.hbm.hashup.space.api.SpaceFluidCompat.sendFluidToAll(this, this.tanks[1], this);
         this.tanks[1].unloadTank(5, 6, this.slots);
         this.networkPackNT(25);
      }
   }

   @Override
   public void serialize(ByteBuf buf) {
      buf.writeLong(this.power);
      this.tanks[0].serialize(buf);
      this.tanks[1].serialize(buf);
   }

   @Override
   public void deserialize(ByteBuf buf) {
      this.power = buf.readLong();
      this.tanks[0].deserialize(buf);
      this.tanks[1].deserialize(buf);
   }

   @Override
   public long getPower() {
      return this.power;
   }

   @Override
   public long getMaxPower() {
      return maxPower;
   }

   @Override
   public void setPower(long i) {
      this.power = i;
   }

   @Override
   public FluidTank[] getSendingTanks() {
      return new FluidTank[]{this.tanks[1]};
   }

   @Override
   public FluidTank[] getReceivingTanks() {
      return new FluidTank[]{this.tanks[0]};
   }

   @Override
   public FluidTank[] getAllTanks() {
      return this.tanks;
   }

   @Method(
      modid = "OpenComputers"
   )
   @Override
   public String getComponentName() {
      return "ntm_turbine";
   }

   @Callback(
      direct = true,
      doc = "function():table -- Gets current tanks state. The format is the following: <input tank amount>, <input tank capacity>, <output tank amount>, <output tank capacity>"
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getFluid(Context context, Arguments args) {
      return new Object[]{this.tanks[0].getFill(), this.tanks[0].getMaxFill(), this.tanks[1].getFill(), this.tanks[1].getMaxFill()};
   }

   @Callback(
      direct = true,
      doc = "function():number -- Gets the current input tank fluid type. 0 stands for steam, 1 for dense steam, 2 for super dense steam and 3 for ultra dense steam."
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getType(Context context, Arguments args) {
      return CompatHandler.steamTypeToInt(this.tanks[0].getTankType());
   }

   @Callback(
      direct = true,
      limit = 4,
      doc = "function(type:number) -- Sets the input tank fluid type. Refer getType() for the accepted values information."
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] setType(Context context, Arguments args) {
      this.tanks[0].setTankType(CompatHandler.intToSteamType(args.checkInteger(0)));
      return new Object[]{true};
   }

   @Callback(
      direct = true,
      doc = "function():number -- Gets the power buffer of the turbine."
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getPower(Context context, Arguments args) {
      return new Object[]{this.power};
   }

   @Callback(
      direct = true,
      doc = "function():table -- Gets information about this turbine. The format is the following: <input tank amount>, <input tank capacity>, <output tank amount>, <output tank capacity>, <input tank fluid type>, <power>"
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getInfo(Context context, Arguments args) {
      return new Object[]{
         this.tanks[0].getFill(),
         this.tanks[0].getMaxFill(),
         this.tanks[1].getFill(),
         this.tanks[1].getMaxFill(),
         CompatHandler.steamTypeToInt(this.tanks[0].getTankType())[0],
         this.power
      };
   }

   @Override
   public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new ContainerMachineTurbine(player.inventory, this);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUIMachineTurbine(player.inventory, this);
   }

   @Override
   public void provideExtraInfo(NBTTagCompound data) {
      data.setBoolean("active", this.info[1] > 0.0);
      data.setDouble("consumption", this.info[0]);
      data.setDouble("outputmb", this.info[1]);
      data.setDouble("output", this.info[2]);
   }
}

package com.hbm.tileentity.machine;

import api.hbm.energymk2.IBatteryItem;
import api.hbm.energymk2.IEnergyProviderMK2;
import api.hbm.fluidmk2.IFluidStandardTransceiverMK2;
import api.hbm.tile.IInfoProviderEC;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.stream.JsonWriter;
import com.hbm.interfaces.IControlReceiver;
import com.hbm.inventory.FluidContainerRegistry;
import com.hbm.inventory.container.ContainerMachineDiesel;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.inventory.fluid.trait.FT_Combustible;
import com.hbm.inventory.fluid.trait.FluidTrait;
import com.hbm.inventory.gui.GUIMachineDiesel;
import com.hbm.items.ModItems;
import com.hbm.lib.Library;
import com.hbm.main.MainRegistry;
import com.hbm.sound.AudioWrapper;
import com.hbm.tileentity.IConfigurableMachine;
import com.hbm.tileentity.IFluidCopiable;
import com.hbm.tileentity.IGUIProvider;
import com.hbm.tileentity.TileEntityMachinePolluting;
import com.hbm.tileentity.TilePort;
import com.hbm.tileentity.TilePortShapes;
import io.netty.buffer.ByteBuf;
import java.io.IOException;
import java.util.HashMap;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

public class TileEntityMachineDiesel
   extends TileEntityMachinePolluting
   implements IEnergyProviderMK2,
   IFluidStandardTransceiverMK2,
   IControlReceiver,
   IConfigurableMachine,
   IGUIProvider,
   IInfoProviderEC,
   IFluidCopiable {
   public boolean isOn = false;
   public long power;
   public long powerCap;
   public FluidTank tank;
   public boolean wasOn;
   private AudioWrapper audio;
   public static long maxPower = 50000L;
   public static int fuelCap = 16000;
   public static HashMap<FT_Combustible.FuelGrade, Double> fuelEfficiency = new HashMap<>();
   private static final int[] slots_top = new int[]{0};
   private static final int[] slots_bottom = new int[]{1, 2};
   private static final int[] slots_side = new int[]{2};
   protected TilePort.PortDef[] cachedPorts;

   @Override
   public String getConfigName() {
      return "dieselgen";
   }

   @Override
   public void readIfPresent(JsonObject obj) {
      maxPower = IConfigurableMachine.grab(obj, "L:powerCap", maxPower);
      fuelCap = IConfigurableMachine.grab(obj, "I:fuelCap", fuelCap);
      if (obj.has("D[:efficiency")) {
         JsonArray array = obj.get("D[:efficiency").getAsJsonArray();

         for (FT_Combustible.FuelGrade grade : FT_Combustible.FuelGrade.values()) {
            fuelEfficiency.put(grade, array.get(grade.ordinal()).getAsDouble());
         }
      }
   }

   @Override
   public void writeConfig(JsonWriter writer) throws IOException {
      writer.name("L:powerCap").value(maxPower);
      writer.name("I:fuelCap").value(fuelCap);
      String info = "Fuel grades in order: ";

      for (FT_Combustible.FuelGrade grade : FT_Combustible.FuelGrade.values()) {
         info = info + grade.name() + " ";
      }

      info = info.trim();
      writer.name("INFO").value(info);
      writer.name("D[:efficiency").beginArray().setIndent("");

      for (FT_Combustible.FuelGrade grade : FT_Combustible.FuelGrade.values()) {
         double d = fuelEfficiency.containsKey(grade) ? fuelEfficiency.get(grade) : 0.0;
         writer.value(d);
      }

      writer.endArray().setIndent("  ");
   }

   public TileEntityMachineDiesel() {
      super(4, 100);
      this.powerCap = maxPower;
      this.wasOn = false;
      this.tank = new FluidTank(Fluids.DIESEL, fuelCap);
   }

   public TilePort.PortDef[] getPorts() {
      if (this.cachedPorts == null) {
         this.cachedPorts = TilePortShapes.around(this.xCoord, this.yCoord, this.zCoord);
      }

      return this.cachedPorts;
   }

   @Override
   public String getName() {
      return "container.machineDiesel";
   }

   @Override
   public boolean isItemValidForSlot(int i, ItemStack stack) {
      if (i == 0) {
         return FluidContainerRegistry.getFluidContent(stack, this.tank.getTankType()) > 0;
      } else {
         return i == 2 ? stack.getItem() instanceof IBatteryItem : false;
      }
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.isOn = nbt.getBoolean("isOn");
      this.power = nbt.getLong("powerTime");
      this.powerCap = nbt.getLong("powerCap");
      this.tank.readFromNBT(nbt, "fuel");
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setBoolean("isOn", this.isOn);
      nbt.setLong("powerTime", this.power);
      nbt.setLong("powerCap", this.powerCap);
      this.tank.writeToNBT(nbt, "fuel");
   }

   @Override
   public int[] getAccessibleSlotsFromSide(int side) {
      return side == 0 ? slots_bottom : (side == 1 ? slots_top : slots_side);
   }

   @Override
   public boolean canExtractItem(int i, ItemStack stack, int j) {
      if (i == 1) {
         return stack.getItem() == ModItems.canister_empty || stack.getItem() == ModItems.tank_steel;
      } else {
         return i != 2
            ? false
            : stack.getItem() instanceof IBatteryItem
               && ((IBatteryItem)stack.getItem()).getCharge(stack) == ((IBatteryItem)stack.getItem()).getMaxCharge(stack);
      }
   }

   public long getPowerScaled(long i) {
      return this.power * i / this.powerCap;
   }

   @Override
   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         this.setupAllPorts(this.getPorts());
         this.updatePortPOFIFO();
         this.wasOn = false;
         this.tank.setType(3, this.slots);
         this.tank.loadTank(0, 1, this.slots);
         this.power = Library.chargeItemsFromTE(this.slots, 2, this.power, this.powerCap);
         if (this.isOn) {
            this.generate();
         }

         this.networkPackNT(50);
      } else if (this.wasOn) {
         if (this.audio == null) {
            this.audio = this.createAudioLoop();
            this.audio.startSound();
         } else if (!this.audio.isPlaying()) {
            this.audio = this.rebootAudio(this.audio);
         }

         this.audio.keepAlive();
         this.audio.updateVolume(this.getVolume(1.0F));
      } else if (this.audio != null) {
         this.audio.stopSound();
         this.audio = null;
      }
   }

   @Override
   public AudioWrapper createAudioLoop() {
      return MainRegistry.proxy.getLoopedSound("hbm:block.engine", this.xCoord, this.yCoord, this.zCoord, 1.0F, 10.0F, 1.0F, 10);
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
      super.serialize(buf);
      buf.writeInt((int)this.power);
      buf.writeInt((int)this.powerCap);
      buf.writeBoolean(this.isOn);
      buf.writeBoolean(this.wasOn);
      this.tank.serialize(buf);
   }

   @Override
   public void deserialize(ByteBuf buf) {
      super.deserialize(buf);
      this.power = buf.readInt();
      this.powerCap = buf.readInt();
      this.isOn = buf.readBoolean();
      this.wasOn = buf.readBoolean();
      this.tank.deserialize(buf);
   }

   public boolean hasAcceptableFuel() {
      return this.getHEFromFuel() > 0L;
   }

   public long getHEFromFuel() {
      return getHEFromFuel(this.tank.getTankType());
   }

   public static long getHEFromFuel(FluidType type) {
      if (type.hasTrait(FT_Combustible.class)) {
         FT_Combustible fuel = type.getTrait(FT_Combustible.class);
         FT_Combustible.FuelGrade grade = fuel.getGrade();
         double efficiency = fuelEfficiency.containsKey(grade) ? fuelEfficiency.get(grade) : 0.0;
         if (fuel.getGrade() != FT_Combustible.FuelGrade.LOW) {
            return (long)(fuel.getCombustionEnergy() / 1000L * efficiency);
         }
      }

      return 0L;
   }

   public void generate() {
      if (this.isOn) {
         if (!this.worldObj.isBlockIndirectlyGettingPowered(this.xCoord, this.yCoord, this.zCoord)) {
            if (this.hasAcceptableFuel()) {
               if (this.tank.getFill() > 0) {
                  this.wasOn = true;
                  this.tank.setFill(this.tank.getFill() - 1);
                  if (this.tank.getFill() < 0) {
                     this.tank.setFill(0);
                  }

                  if (this.worldObj.getTotalWorldTime() % 5L == 0L) {
                     super.pollute(this.tank.getTankType(), FluidTrait.FluidReleaseType.BURN, 5.0F);
                  }

                  if (this.power + this.getHEFromFuel() <= this.powerCap) {
                     this.power = this.power + this.getHEFromFuel();
                  } else {
                     this.power = this.powerCap;
                  }
               }
            }
         }
      }
   }

   @Override
   public boolean hasPermission(EntityPlayer player) {
      return player.getDistance(this.xCoord + 0.5, this.yCoord + 0.5, this.zCoord + 0.5) < 25.0;
   }

   @Override
   public void receiveControl(EntityPlayer player, NBTTagCompound data) {
      if (data.hasKey("turnOn")) {
         this.isOn = !this.isOn;
      }

      this.markChanged();
   }

   @Override
   public long getPower() {
      return this.power;
   }

   @Override
   public void setPower(long i) {
      this.power = i;
   }

   @Override
   public long getMaxPower() {
      return maxPower;
   }

   @Override
   public FluidTank[] getReceivingTanks() {
      return new FluidTank[]{this.tank};
   }

   @Override
   public FluidTank[] getAllTanks() {
      return new FluidTank[]{this.tank};
   }

   @Override
   public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new ContainerMachineDiesel(player.inventory, this);
   }

   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUIMachineDiesel(player.inventory, this);
   }

   @Override
   public FluidTank[] getSendingTanks() {
      return this.getSmokeTanks();
   }

   @Override
   public void provideExtraInfo(NBTTagCompound data) {
      long he = getHEFromFuel(this.tank.getTankType());
      boolean active = this.tank.getFill() > 0 && he > 0L;
      data.setBoolean("active", active);
      data.setDouble("consumption", active ? 1.0 : 0.0);
      data.setDouble("output", he);
   }

   static {
      fuelEfficiency.put(FT_Combustible.FuelGrade.MEDIUM, 0.5);
      fuelEfficiency.put(FT_Combustible.FuelGrade.HIGH, 0.75);
      fuelEfficiency.put(FT_Combustible.FuelGrade.AERO, 0.1);
   }
}

// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/tileentity/machine/storage/TileEntityMachineBattery.java（1:1，仅重写包名）
package com.hbm.hashup.space.tileentity.machine.storage;

import api.hbm.energymk2.IBatteryItem;
import api.hbm.energymk2.IEnergyConductorMK2;
import api.hbm.energymk2.IEnergyProviderMK2;
import api.hbm.energymk2.IEnergyReceiverMK2;
import api.hbm.energymk2.Nodespace;
import api.hbm.redstoneoverradio.IRORInteractive;
import api.hbm.redstoneoverradio.IRORValueProvider;
import api.hbm.tile.IInfoProviderEC;
import com.hbm.blocks.machine.MachineBattery;
import com.hbm.handler.CompatHandler;
import com.hbm.hashup.space.inventory.container.SpaceContainerMachineBattery;
import com.hbm.hashup.space.inventory.gui.SpaceGUIMachineBattery;
import com.hbm.lib.Library;
import com.hbm.tileentity.IGUIProvider;
import com.hbm.tileentity.IPersistentNBT;
import com.hbm.tileentity.TileEntityMachineBase;
import com.hbm.uninos.UniNodespace;
import com.hbm.util.EnumUtil;
import cpw.mods.fml.common.Optional.Interface;
import cpw.mods.fml.common.Optional.InterfaceList;
import cpw.mods.fml.common.Optional.Method;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import li.cil.oc.api.machine.Arguments;
import li.cil.oc.api.machine.Callback;
import li.cil.oc.api.machine.Context;
import li.cil.oc.api.network.SimpleComponent;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;
import com.hbm.hashup.space.api.SpaceEnergyCompat;

@InterfaceList({@Interface(
      iface = "li.cil.oc.api.network.SimpleComponent",
      modid = "opencomputers"
   )})
public class SpaceTileEntityMachineBattery
   extends TileEntityMachineBase
   implements IEnergyConductorMK2,
   IEnergyProviderMK2,
   IEnergyReceiverMK2,
   IPersistentNBT,
   SimpleComponent,
   IGUIProvider,
   IInfoProviderEC,
   CompatHandler.OCComponent,
   IRORValueProvider,
   IRORInteractive {
   public long[] log = new long[20];
   public long delta = 0L;
   public long power = 0L;
   public long prevPowerState = 0L;
   protected Nodespace.PowerNode node;
   public static final int mode_input = 0;
   public static final int mode_buffer = 1;
   public static final int mode_output = 2;
   public static final int mode_none = 3;
   public short redLow = 0;
   public short redHigh = 2;
   public IEnergyReceiverMK2.ConnectionPriority priority = IEnergyReceiverMK2.ConnectionPriority.LOW;
   public byte lastRedstone = 0;
   private static final int[] slots_top = new int[]{0};
   private static final int[] slots_bottom = new int[]{0, 1};
   private static final int[] slots_side = new int[]{1};
   private String customName;
   private short modeCache = 0;
   private long bufferedMax;

   public SpaceTileEntityMachineBattery() {
      super(2);
      this.slots = new ItemStack[2];
   }

   @Override
   public String getName() {
      return "container.battery";
   }

   @Override
   public String getInventoryName() {
      return this.hasCustomInventoryName() ? this.customName : this.getName();
   }

   @Override
   public boolean hasCustomInventoryName() {
      return this.customName != null && this.customName.length() > 0;
   }

   @Override
   public void setCustomName(String name) {
      this.customName = name;
      this.markDirty();
   }

   @Override
   public boolean isItemValidForSlot(int i, ItemStack stack) {
      switch (i) {
         case 0:
         case 1:
            if (stack.getItem() instanceof IBatteryItem) {
               return true;
            }
         default:
            return true;
      }
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.power = nbt.getLong("power");
      this.redLow = nbt.getShort("redLow");
      this.redHigh = nbt.getShort("redHigh");
      this.lastRedstone = nbt.getByte("lastRedstone");
      this.priority = IEnergyReceiverMK2.ConnectionPriority.values()[nbt.getByte("priority")];
      this.customName = nbt.getString("name");
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setLong("power", this.power);
      nbt.setShort("redLow", this.redLow);
      nbt.setShort("redHigh", this.redHigh);
      nbt.setByte("lastRedstone", this.lastRedstone);
      nbt.setByte("priority", (byte)this.priority.ordinal());
      if (this.customName != null) {
         nbt.setString("name", this.customName);
      }
   }

   @Override
   public int[] getAccessibleSlotsFromSide(int p_94128_1_) {
      return p_94128_1_ == 0 ? slots_bottom : (p_94128_1_ == 1 ? slots_top : slots_side);
   }

   @Override
   public boolean canInsertItem(int i, ItemStack itemStack, int j) {
      return this.isItemValidForSlot(i, itemStack);
   }

   @Override
   public boolean canExtractItem(int i, ItemStack itemStack, int j) {
      if (itemStack.getItem() instanceof IBatteryItem) {
         if (i == 0 && ((IBatteryItem)itemStack.getItem()).getCharge(itemStack) == 0L) {
            return true;
         }

         if (i == 1 && ((IBatteryItem)itemStack.getItem()).getCharge(itemStack) == ((IBatteryItem)itemStack.getItem()).getMaxCharge(itemStack)) {
            return true;
         }
      }

      return false;
   }

   public long getPowerRemainingScaled(long i) {
      return this.power * i / this.getMaxPower();
   }

   public byte getComparatorPower() {
      if (this.power == 0L) {
         return 0;
      } else {
         double frac = (double)this.power / this.getMaxPower() * 15.0;
         return (byte)MathHelper.clamp_int((int)frac + 1, 0, 15);
      }
   }

   @Override
   public void updateEntity() {
      if (!this.worldObj.isRemote && this.worldObj.getBlock(this.xCoord, this.yCoord, this.zCoord) instanceof MachineBattery) {
         if (this.priority == null || this.priority.ordinal() == 0 || this.priority.ordinal() == 4) {
            this.priority = IEnergyReceiverMK2.ConnectionPriority.LOW;
         }

         int mode = this.getRelevantMode(false);
         long prevPower = this.power;
         this.power = Library.chargeItemsFromTE(this.slots, 1, this.power, this.getMaxPower());
         if (mode != 1) {
            if (this.node != null) {
               UniNodespace.destroyNode(this.worldObj, this.xCoord, this.yCoord, this.zCoord, Nodespace.THE_POWER_PROVIDER);
               this.node = null;
            }

            for (ForgeDirection dir : ForgeDirection.VALID_DIRECTIONS) {
               Nodespace.PowerNode dirNode = (Nodespace.PowerNode)UniNodespace.getNode(
                  this.worldObj, this.xCoord + dir.offsetX, this.yCoord + dir.offsetY, this.zCoord + dir.offsetZ, Nodespace.THE_POWER_PROVIDER
               );
               if (mode == 2) {
                  com.hbm.hashup.space.api.SpaceEnergyCompat.provide(this, this.worldObj, this.xCoord + dir.offsetX, this.yCoord + dir.offsetY, this.zCoord + dir.offsetZ, dir);
               } else if (dirNode != null && dirNode.hasValidNet()) {
                  dirNode.net.removeProvider(this);
               }

               if (mode == 0) {
                  if (dirNode != null && dirNode.hasValidNet()) {
                     dirNode.net.addReceiver(this);
                  }
               } else if (dirNode != null && dirNode.hasValidNet()) {
                  dirNode.net.removeReceiver(this);
               }
            }
         } else {
            if (this.node == null || this.node.expired) {
               this.node = (Nodespace.PowerNode)UniNodespace.getNode(this.worldObj, this.xCoord, this.yCoord, this.zCoord, Nodespace.THE_POWER_PROVIDER);
               if (this.node == null || this.node.expired) {
                  this.node = this.createNode();
                  UniNodespace.createNode(this.worldObj, this.node);
               }
            }

            com.hbm.hashup.space.api.SpaceEnergyCompat.provide(this, this.worldObj, this.xCoord, this.yCoord, this.zCoord, ForgeDirection.UNKNOWN);
            if (this.node != null && this.node.hasValidNet()) {
               this.node.net.addReceiver(this);
            }
         }

         byte comp = this.getComparatorPower();
         if (comp != this.lastRedstone) {
            this.markDirty();
         }

         this.lastRedstone = comp;
         this.power = Library.chargeTEFromItems(this.slots, 0, this.power, this.getMaxPower());
         long avg = (this.power + prevPower) / 2L;
         this.delta = avg - this.log[0];

         for (int i = 1; i < this.log.length; i++) {
            this.log[i - 1] = this.log[i];
         }

         this.log[19] = avg;
         this.prevPowerState = this.power;
         this.networkPackNT(20);
      }
   }

   public void invalidate() {
      super.invalidate();
      if (!this.worldObj.isRemote && this.node != null) {
         UniNodespace.destroyNode(this.worldObj, this.xCoord, this.yCoord, this.zCoord, Nodespace.THE_POWER_PROVIDER);
      }
   }

   @Override
   public long getProviderSpeed() {
      int mode = this.getRelevantMode(true);
      return mode != 2 && mode != 1 ? 0L : this.getMaxPower() / 600L;
   }

   @Override
   public long getReceiverSpeed() {
      int mode = this.getRelevantMode(true);
      return mode != 0 && mode != 1 ? 0L : this.getMaxPower() / 200L;
   }

   @Override
   public void serialize(ByteBuf buf) {
      super.serialize(buf);
      buf.writeLong(this.power);
      buf.writeLong(this.delta);
      buf.writeShort(this.redLow);
      buf.writeShort(this.redHigh);
      buf.writeByte(this.priority.ordinal());
   }

   @Override
   public void deserialize(ByteBuf buf) {
      super.deserialize(buf);
      this.power = buf.readLong();
      this.delta = buf.readLong();
      this.redLow = buf.readShort();
      this.redHigh = buf.readShort();
      this.priority = IEnergyReceiverMK2.ConnectionPriority.values()[buf.readByte()];
   }

   @Override
   public long getPower() {
      return this.power;
   }

   public short getRelevantMode(boolean useCache) {
      if (useCache) {
         return this.modeCache;
      } else {
         this.modeCache = this.worldObj.isBlockIndirectlyGettingPowered(this.xCoord, this.yCoord, this.zCoord) ? this.redHigh : this.redLow;
         return this.modeCache;
      }
   }

   @Override
   public long getMaxPower() {
      if (this.bufferedMax == 0L) {
         this.bufferedMax = ((MachineBattery)this.worldObj.getBlock(this.xCoord, this.yCoord, this.zCoord)).maxPower;
      }

      return this.bufferedMax;
   }

   @Override
   public boolean canConnect(ForgeDirection dir) {
      return true;
   }

   @Override
   public void setPower(long power) {
      this.power = power;
   }

   @Override
   public IEnergyReceiverMK2.ConnectionPriority getPriority() {
      return this.priority;
   }

   @Method(
      modid = "OpenComputers"
   )
   @Override
   public String getComponentName() {
      return "ntm_energy_storage_legacy";
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getEnergyInfo(Context context, Arguments args) {
      return new Object[]{this.getPower(), this.getMaxPower()};
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getInfo(Context context, Arguments args) {
      return new Object[]{this.getPower(), this.getMaxPower()};
   }

   @Override
   public void writeNBT(NBTTagCompound nbt) {
      NBTTagCompound data = new NBTTagCompound();
      data.setLong("power", this.power);
      data.setLong("prevPowerState", this.prevPowerState);
      data.setShort("redLow", this.redLow);
      data.setShort("redHigh", this.redHigh);
      data.setInteger("priority", this.priority.ordinal());
      nbt.setTag("persistent", data);
   }

   @Override
   public void readNBT(NBTTagCompound nbt) {
      NBTTagCompound data = nbt.getCompoundTag("persistent");
      this.power = data.getLong("power");
      this.prevPowerState = data.getLong("prevPowerState");
      this.redLow = data.getShort("redLow");
      this.redHigh = data.getShort("redHigh");
      this.priority = IEnergyReceiverMK2.ConnectionPriority.values()[data.getInteger("priority")];
   }

   @Override
   public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new SpaceContainerMachineBattery(player.inventory, this);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new SpaceGUIMachineBattery(player.inventory, this);
   }

   @Override
   public void provideExtraInfo(NBTTagCompound data) {
      data.setLong("diff", (this.log[0] - this.log[19]) / 20L);
   }

   @Override
   public String[] getFunctionInfo() {
      return new String[]{
         "VAL:fill",
         "VAL:fillpercent",
         "VAL:delta",
         "FUN:setmode!mode",
         "FUN:setmode!mode:fallback",
         "FUN:setredmode!mode",
         "FUN:setredmode!mode:fallback",
         "FUN:setpriority!priority"
      };
   }

   @Override
   public String provideRORValue(String name) {
      if ("VAL:fill".equals(name)) {
         return "" + this.power;
      } else if ("VAL:fillpercent".equals(name)) {
         return "" + this.getPowerRemainingScaled(100L);
      } else {
         return "VAL:delta".equals(name) ? "" + this.delta : null;
      }
   }

   @Override
   public String runRORFunction(String name, String[] params) {
      if ("FUN:setmode".equals(name) && params.length > 0) {
         int mode = IRORInteractive.parseInt(params[0], 0, 3);
         if (mode != this.redLow) {
            this.redLow = (short)mode;
            this.markChanged();
            return null;
         } else if (params.length > 1) {
            int altmode = IRORInteractive.parseInt(params[1], 0, 3);
            this.redLow = (short)altmode;
            this.markChanged();
            return null;
         } else {
            return null;
         }
      } else if ("FUN:setredmode".equals(name) && params.length > 0) {
         int mode = IRORInteractive.parseInt(params[0], 0, 3);
         if (mode != this.redHigh) {
            this.redHigh = (short)mode;
            this.markChanged();
            return null;
         } else if (params.length > 1) {
            int altmode = IRORInteractive.parseInt(params[1], 0, 3);
            this.redHigh = (short)altmode;
            this.markChanged();
            return null;
         } else {
            return null;
         }
      } else if ("FUN:setpriority".equals(name) && params.length > 0) {
         int priority = IRORInteractive.parseInt(params[0], 0, 2) + 1;
         IEnergyReceiverMK2.ConnectionPriority p = EnumUtil.grabEnumSafely(IEnergyReceiverMK2.ConnectionPriority.class, priority);
         this.priority = p;
         this.markChanged();
         return null;
      } else {
         return null;
      }
   }
}

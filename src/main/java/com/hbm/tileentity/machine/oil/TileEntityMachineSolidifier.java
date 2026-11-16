package com.hbm.tileentity.machine.oil;

import api.hbm.energymk2.IEnergyReceiverMK2;
import api.hbm.fluidmk2.IFluidStandardReceiverMK2;
import api.hbm.tile.IInfoProviderEC;
import com.hbm.blocks.ModBlocks;
import com.hbm.inventory.UpgradeManagerNT;
import com.hbm.inventory.container.ContainerSolidifier;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.inventory.gui.GUISolidifier;
import com.hbm.inventory.recipes.SolidificationRecipes;
import com.hbm.items.machine.ItemMachineUpgrade;
import com.hbm.lib.Library;
import com.hbm.tileentity.IFluidCopiable;
import com.hbm.tileentity.IGUIProvider;
import com.hbm.tileentity.IUpgradeInfoProvider;
import com.hbm.tileentity.TileEntityMachineBase;
import com.hbm.tileentity.TilePort;
import com.hbm.tileentity.TilePortShapes;
import com.hbm.util.Tuple;
import com.hbm.util.i18n.I18nUtil;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import java.util.HashMap;
import java.util.List;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.world.World;

public class TileEntityMachineSolidifier
   extends TileEntityMachineBase
   implements IEnergyReceiverMK2,
   IFluidStandardReceiverMK2,
   IGUIProvider,
   IUpgradeInfoProvider,
   IInfoProviderEC,
   IFluidCopiable {
   public long power;
   public static final long maxPower = 100000L;
   public static final int usageBase = 250;
   public int usage;
   public int progress;
   public static final int processTimeBase = 60;
   public int processTime;
   public FluidTank tank;
   public UpgradeManagerNT upgradeManager = new UpgradeManagerNT();
   protected TilePort.PortDef[] cachedPorts;
   AxisAlignedBB bb = null;

   public TileEntityMachineSolidifier() {
      super(5);
      this.tank = new FluidTank(Fluids.NONE, 24000);
   }

   public TilePort.PortDef[] getPorts() {
      if (this.cachedPorts == null) {
         this.cachedPorts = TilePortShapes.liquefactor(this.xCoord, this.yCoord, this.zCoord);
      }

      return this.cachedPorts;
   }

   @Override
   public String getName() {
      return "container.machineSolidifier";
   }

   @Override
   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         this.setupAllPorts(this.getPorts());
         this.updatePortPIFIFO();
         this.power = Library.chargeTEFromItems(this.slots, 1, this.power, 100000L);
         this.tank.setType(4, this.slots);
         this.upgradeManager.checkSlots(this, this.slots, 2, 3);
         int speed = this.upgradeManager.getLevel(ItemMachineUpgrade.UpgradeType.SPEED);
         int power = this.upgradeManager.getLevel(ItemMachineUpgrade.UpgradeType.POWER);
         this.processTime = 60 - 15 * speed;
         this.usage = (250 + 250 * speed) / (power + 1);
         if (this.canProcess()) {
            this.process();
         } else {
            this.progress = 0;
         }

         this.networkPackNT(50);
      }
   }

   @Override
   public boolean canExtractItem(int slot, ItemStack stack, int side) {
      return slot == 0;
   }

   @Override
   public int[] getAccessibleSlotsFromSide(int side) {
      return new int[]{0};
   }

   public boolean canProcess() {
      if (this.power < this.usage) {
         return false;
      } else {
         Tuple.Pair<Integer, ItemStack> out = SolidificationRecipes.getOutput(this.tank.getTankType());
         if (out == null) {
            return false;
         } else {
            int req = out.getKey();
            ItemStack stack = out.getValue();
            if (req > this.tank.getFill()) {
               return false;
            } else {
               if (this.slots[0] != null) {
                  if (this.slots[0].getItem() != stack.getItem()) {
                     return false;
                  }

                  if (this.slots[0].getItemDamage() != stack.getItemDamage()) {
                     return false;
                  }

                  if (this.slots[0].stackSize + stack.stackSize > this.slots[0].getMaxStackSize()) {
                     return false;
                  }
               }

               return true;
            }
         }
      }
   }

   public void process() {
      this.power = this.power - this.usage;
      this.progress++;
      if (this.progress >= this.processTime) {
         Tuple.Pair<Integer, ItemStack> out = SolidificationRecipes.getOutput(this.tank.getTankType());
         int req = out.getKey();
         ItemStack stack = out.getValue();
         this.tank.setFill(this.tank.getFill() - req);
         if (this.slots[0] == null) {
            this.slots[0] = stack.copy();
         } else {
            this.slots[0].stackSize = this.slots[0].stackSize + stack.stackSize;
         }

         this.progress = 0;
         this.markDirty();
      }
   }

   @Override
   public void serialize(ByteBuf buf) {
      super.serialize(buf);
      buf.writeLong(this.power);
      buf.writeInt(this.progress);
      buf.writeInt(this.usage);
      buf.writeInt(this.processTime);
      this.tank.serialize(buf);
   }

   @Override
   public void deserialize(ByteBuf buf) {
      super.deserialize(buf);
      this.power = buf.readLong();
      this.progress = buf.readInt();
      this.usage = buf.readInt();
      this.processTime = buf.readInt();
      this.tank.deserialize(buf);
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.tank.readFromNBT(nbt, "tank");
      this.power = nbt.getLong("power");
      this.progress = nbt.getInteger("progress");
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      this.tank.writeToNBT(nbt, "tank");
      nbt.setLong("power", this.power);
      nbt.setInteger("progress", this.progress);
   }

   @Override
   public void setPower(long power) {
      this.power = power;
   }

   @Override
   public long getPower() {
      return this.power;
   }

   @Override
   public long getMaxPower() {
      return 100000L;
   }

   public AxisAlignedBB getRenderBoundingBox() {
      if (this.bb == null) {
         this.bb = AxisAlignedBB.getBoundingBox(this.xCoord - 1, this.yCoord, this.zCoord - 1, this.xCoord + 2, this.yCoord + 4, this.zCoord + 2);
      }

      return this.bb;
   }

   @SideOnly(Side.CLIENT)
   public double getMaxRenderDistanceSquared() {
      return 65536.0;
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
      return new ContainerSolidifier(player.inventory, this);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUISolidifier(player.inventory, this);
   }

   @Override
   public boolean canProvideInfo(ItemMachineUpgrade.UpgradeType type, int level, boolean extendedInfo) {
      return type == ItemMachineUpgrade.UpgradeType.SPEED || type == ItemMachineUpgrade.UpgradeType.POWER;
   }

   @Override
   public void provideInfo(ItemMachineUpgrade.UpgradeType type, int level, List<String> info, boolean extendedInfo) {
      info.add(IUpgradeInfoProvider.getStandardLabel(ModBlocks.machine_solidifier));
      if (type == ItemMachineUpgrade.UpgradeType.SPEED) {
         info.add(EnumChatFormatting.GREEN + I18nUtil.resolveKey("upgrade.delay", "-" + level * 25 + "%"));
         info.add(EnumChatFormatting.RED + I18nUtil.resolveKey("upgrade.consumption", "+" + level * 100 + "%"));
      }

      if (type == ItemMachineUpgrade.UpgradeType.POWER) {
         info.add(EnumChatFormatting.GREEN + I18nUtil.resolveKey("upgrade.consumption", "-" + (100 - 100 / (level + 1)) + "%"));
      }
   }

   @Override
   public HashMap<ItemMachineUpgrade.UpgradeType, Integer> getValidUpgrades() {
      HashMap<ItemMachineUpgrade.UpgradeType, Integer> upgrades = new HashMap<>();
      upgrades.put(ItemMachineUpgrade.UpgradeType.SPEED, 3);
      upgrades.put(ItemMachineUpgrade.UpgradeType.POWER, 3);
      return upgrades;
   }

   @Override
   public void provideExtraInfo(NBTTagCompound data) {
      data.setBoolean("active", this.progress > 0);
      data.setDouble("consumptionHE", this.usage);
   }

   @Override
   public FluidTank getTankToPaste() {
      return this.tank;
   }
}

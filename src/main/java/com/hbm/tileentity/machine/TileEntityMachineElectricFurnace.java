package com.hbm.tileentity.machine;

import api.hbm.energymk2.IBatteryItem;
import api.hbm.energymk2.IEnergyReceiverMK2;
import com.hbm.blocks.ModBlocks;
import com.hbm.blocks.machine.MachineElectricFurnace;
import com.hbm.handler.pollution.PollutionHandler;
import com.hbm.inventory.UpgradeManagerNT;
import com.hbm.inventory.container.ContainerElectricFurnace;
import com.hbm.inventory.gui.GUIMachineElectricFurnace;
import com.hbm.items.machine.ItemMachineUpgrade;
import com.hbm.lib.Library;
import com.hbm.tileentity.IGUIProvider;
import com.hbm.tileentity.IUpgradeInfoProvider;
import com.hbm.tileentity.TileEntityMachineBase;
import com.hbm.tileentity.TilePort;
import com.hbm.tileentity.TilePortShapes;
import com.hbm.util.i18n.I18nUtil;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import java.util.HashMap;
import java.util.List;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.FurnaceRecipes;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.world.World;

public class TileEntityMachineElectricFurnace extends TileEntityMachineBase implements IEnergyReceiverMK2, IGUIProvider, IUpgradeInfoProvider {
   public int progress;
   public long power;
   public static final long maxPower = 100000L;
   public int maxProgress = 100;
   public int consumption = 50;
   private int cooldown = 0;
   private static final int[] slots_io = new int[]{0, 1, 2};
   public UpgradeManagerNT upgradeManager = new UpgradeManagerNT();
   protected TilePort.PortDef[] cachedPorts;

   public TileEntityMachineElectricFurnace() {
      super(4);
   }

   public TilePort.PortDef[] getPorts() {
      if (this.cachedPorts == null) {
         this.cachedPorts = TilePortShapes.around(this.xCoord, this.yCoord, this.zCoord);
      }

      return this.cachedPorts;
   }

   @Override
   public String getName() {
      return "container.electricFurnace";
   }

   @Override
   public boolean isItemValidForSlot(int i, ItemStack itemStack) {
      if (i == 0) {
         return itemStack.getItem() instanceof IBatteryItem;
      } else {
         return i == 1 ? FurnaceRecipes.smelting().getSmeltingResult(itemStack) != null : false;
      }
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.power = nbt.getLong("power");
      this.progress = nbt.getInteger("progress");
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setLong("power", this.power);
      nbt.setInteger("progress", this.progress);
   }

   @Override
   public int[] getAccessibleSlotsFromSide(int side) {
      return slots_io;
   }

   @Override
   public boolean canExtractItem(int i, ItemStack itemStack, int j) {
      return i == 2;
   }

   public int getProgressScaled(int i) {
      return this.progress * i / this.maxProgress;
   }

   public long getPowerScaled(long i) {
      return this.power * i / 100000L;
   }

   public boolean hasPower() {
      return this.power >= this.consumption;
   }

   public boolean isProcessing() {
      return this.progress > 0;
   }

   public boolean canProcess() {
      if (this.slots[1] != null && this.cooldown <= 0) {
         ItemStack itemStack = FurnaceRecipes.smelting().getSmeltingResult(this.slots[1]);
         if (itemStack == null) {
            return false;
         } else if (this.slots[2] == null) {
            return true;
         } else if (!this.slots[2].isItemEqual(itemStack)) {
            return false;
         } else {
            return this.slots[2].stackSize < this.getInventoryStackLimit() && this.slots[2].stackSize < this.slots[2].getMaxStackSize()
               ? true
               : this.slots[2].stackSize < itemStack.getMaxStackSize();
         }
      } else {
         return false;
      }
   }

   private void processItem() {
      if (this.canProcess()) {
         ItemStack itemStack = FurnaceRecipes.smelting().getSmeltingResult(this.slots[1]);
         if (this.slots[2] == null) {
            this.slots[2] = itemStack.copy();
         } else if (this.slots[2].isItemEqual(itemStack)) {
            this.slots[2].stackSize = this.slots[2].stackSize + itemStack.stackSize;
         }

         for (int i = 1; i < 2; i++) {
            if (this.slots[i].stackSize <= 0) {
               this.slots[i] = new ItemStack(this.slots[i].getItem());
            } else {
               this.slots[i].stackSize--;
            }

            if (this.slots[i].stackSize <= 0) {
               this.slots[i] = null;
            }
         }
      }
   }

   @Override
   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         boolean wasBurning = this.getBlockType() == ModBlocks.machine_electric_furnace_on;
         boolean markDirty = false;
         this.setupPowerPorts(this.getPorts());
         this.updateAllPorts();
         this.receivePower();
         if (this.cooldown > 0) {
            this.cooldown--;
         }

         this.power = Library.chargeTEFromItems(this.slots, 0, this.power, 100000L);
         this.consumption = 50;
         this.maxProgress = 100;
         this.upgradeManager.checkSlots(this, this.slots, 3, 3);
         int speedLevel = this.upgradeManager.getLevel(ItemMachineUpgrade.UpgradeType.SPEED);
         int powerLevel = this.upgradeManager.getLevel(ItemMachineUpgrade.UpgradeType.POWER);
         this.maxProgress -= speedLevel * 25;
         this.consumption += speedLevel * 50;
         this.maxProgress += powerLevel * 10;
         this.consumption -= powerLevel * 15;
         if (!this.hasPower()) {
            this.cooldown = 20;
         }

         if (this.hasPower() && this.canProcess()) {
            this.progress++;
            this.power = this.power - this.consumption;
            if (this.worldObj.getTotalWorldTime() % 20L == 0L) {
               PollutionHandler.incrementPollution(this.worldObj, this.xCoord, this.yCoord, this.zCoord, PollutionHandler.PollutionType.SOOT, 0.04F);
            }

            if (this.progress >= this.maxProgress) {
               this.progress = 0;
               this.processItem();
               markDirty = true;
            }
         } else {
            this.progress = 0;
         }

         boolean canBurn = this.progress > 0 || this.hasPower() && this.canProcess();
         if (canBurn != wasBurning) {
            markDirty = true;
            destroyPortsOnInvalidate = false;
            MachineElectricFurnace.updateBlockState(canBurn, this.worldObj, this.xCoord, this.yCoord, this.zCoord);
            destroyPortsOnInvalidate = true;
            this.blockType = null;
         }

         this.networkPackNT(50);
         if (markDirty) {
            this.markDirty();
         }
      }
   }

   @Override
   public void serialize(ByteBuf buf) {
      super.serialize(buf);
      buf.writeLong(this.power);
      buf.writeInt(this.maxProgress);
      buf.writeInt(this.progress);
   }

   @Override
   public void deserialize(ByteBuf buf) {
      super.deserialize(buf);
      this.power = buf.readLong();
      this.maxProgress = buf.readInt();
      this.progress = buf.readInt();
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
      return 100000L;
   }

   @Override
   public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new ContainerElectricFurnace(player.inventory, this);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUIMachineElectricFurnace(player.inventory, this);
   }

   @Override
   public boolean canProvideInfo(ItemMachineUpgrade.UpgradeType type, int level, boolean extendedInfo) {
      return type == ItemMachineUpgrade.UpgradeType.SPEED || type == ItemMachineUpgrade.UpgradeType.POWER;
   }

   @Override
   public void provideInfo(ItemMachineUpgrade.UpgradeType type, int level, List<String> info, boolean extendedInfo) {
      info.add(IUpgradeInfoProvider.getStandardLabel(ModBlocks.machine_electric_furnace_off));
      if (type == ItemMachineUpgrade.UpgradeType.SPEED) {
         info.add(EnumChatFormatting.GREEN + I18nUtil.resolveKey("upgrade.delay", "-" + level * 25 + "%"));
         info.add(EnumChatFormatting.RED + I18nUtil.resolveKey("upgrade.consumption", "+" + level * 100 + "%"));
      }

      if (type == ItemMachineUpgrade.UpgradeType.POWER) {
         info.add(EnumChatFormatting.GREEN + I18nUtil.resolveKey("upgrade.consumption", "-" + level * 30 + "%"));
         info.add(EnumChatFormatting.RED + I18nUtil.resolveKey("upgrade.delay", "+" + level * 10 + "%"));
      }
   }

   @Override
   public HashMap<ItemMachineUpgrade.UpgradeType, Integer> getValidUpgrades() {
      HashMap<ItemMachineUpgrade.UpgradeType, Integer> upgrades = new HashMap<>();
      upgrades.put(ItemMachineUpgrade.UpgradeType.SPEED, 3);
      upgrades.put(ItemMachineUpgrade.UpgradeType.POWER, 3);
      return upgrades;
   }
}

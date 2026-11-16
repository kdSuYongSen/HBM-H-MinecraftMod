package com.hbm.tileentity.machine;

import api.hbm.energymk2.IBatteryItem;
import api.hbm.energymk2.IEnergyReceiverMK2;
import api.hbm.tile.IInfoProviderEC;
import com.google.gson.JsonObject;
import com.google.gson.stream.JsonWriter;
import com.hbm.blocks.ModBlocks;
import com.hbm.inventory.UpgradeManagerNT;
import com.hbm.inventory.container.ContainerCentrifuge;
import com.hbm.inventory.gui.GUIMachineCentrifuge;
import com.hbm.inventory.recipes.CentrifugeRecipes;
import com.hbm.items.machine.ItemMachineUpgrade;
import com.hbm.lib.Library;
import com.hbm.main.MainRegistry;
import com.hbm.sound.AudioWrapper;
import com.hbm.tileentity.IConfigurableMachine;
import com.hbm.tileentity.IGUIProvider;
import com.hbm.tileentity.IUpgradeInfoProvider;
import com.hbm.tileentity.TileEntityMachineBase;
import com.hbm.tileentity.TilePort;
import com.hbm.tileentity.TilePortShapes;
import com.hbm.util.BobMathUtil;
import com.hbm.util.i18n.I18nUtil;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class TileEntityMachineCentrifuge
   extends TileEntityMachineBase
   implements IEnergyReceiverMK2,
   IGUIProvider,
   IUpgradeInfoProvider,
   IInfoProviderEC,
   IConfigurableMachine {
   public int progress;
   public long power;
   public boolean isProgressing;
   private int audioDuration = 0;
   private AudioWrapper audio;
   public static int maxPower = 100000;
   public static int processingSpeed = 200;
   public static int baseConsumption = 200;
   public UpgradeManagerNT upgradeManager = new UpgradeManagerNT();
   private static final int[] slot_io = new int[]{0, 2, 3, 4, 5};
   protected TilePort.PortDef[] cachedPorts;
   AxisAlignedBB bb = null;

   @Override
   public String getConfigName() {
      return "centrifuge";
   }

   @Override
   public void readIfPresent(JsonObject obj) {
      maxPower = IConfigurableMachine.grab(obj, "I:powerCap", maxPower);
      processingSpeed = IConfigurableMachine.grab(obj, "I:timeToProcess", processingSpeed);
      baseConsumption = IConfigurableMachine.grab(obj, "I:consumption", baseConsumption);
   }

   @Override
   public void writeConfig(JsonWriter writer) throws IOException {
      writer.name("I:powerCap").value(maxPower);
      writer.name("I:timeToProcess").value(processingSpeed);
      writer.name("I:consumption").value(baseConsumption);
   }

   public TileEntityMachineCentrifuge() {
      super(8);
   }

   @Override
   public String getName() {
      return "container.centrifuge";
   }

   @Override
   public boolean isItemValidForSlot(int i, ItemStack itemStack) {
      return i == 0 && CentrifugeRecipes.getOutput(itemStack) != null ? true : i == 1 && itemStack.getItem() instanceof IBatteryItem;
   }

   @Override
   public int[] getAccessibleSlotsFromSide(int side) {
      return slot_io;
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.power = nbt.getLong("power");
      this.progress = nbt.getShort("progress");
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setLong("power", this.power);
      nbt.setShort("progress", (short)this.progress);
   }

   @Override
   public boolean canExtractItem(int i, ItemStack itemStack, int j) {
      return i > 1;
   }

   public int getCentrifugeProgressScaled(int i) {
      return this.progress * i / processingSpeed;
   }

   public long getPowerRemainingScaled(int i) {
      return this.power * i / maxPower;
   }

   public boolean canProcess() {
      if (this.slots[0] == null) {
         return false;
      } else {
         ItemStack[] out = CentrifugeRecipes.getOutput(this.slots[0]);
         if (out == null) {
            return false;
         } else {
            for (int i = 0; i < Math.min(4, out.length); i++) {
               if (this.slots[i + 2] != null
                  && out[i] != null
                  && (!this.slots[i + 2].isItemEqual(out[i]) || this.slots[i + 2].stackSize + out[i].stackSize > out[i].getMaxStackSize())) {
                  return false;
               }
            }

            return true;
         }
      }
   }

   private void processItem() {
      ItemStack[] out = CentrifugeRecipes.getOutput(this.slots[0]);

      for (int i = 0; i < Math.min(4, out.length); i++) {
         if (out[i] != null) {
            if (this.slots[i + 2] == null) {
               this.slots[i + 2] = out[i].copy();
            } else {
               this.slots[i + 2].stackSize = this.slots[i + 2].stackSize + out[i].stackSize;
            }
         }
      }

      this.decrStackSize(0, 1);
      this.markDirty();
   }

   public boolean hasPower() {
      return this.power > 0L;
   }

   public boolean isProcessing() {
      return this.progress > 0;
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
         this.receivePower();
         this.power = Library.chargeTEFromItems(this.slots, 1, this.power, maxPower);
         int consumption = baseConsumption;
         int speed = 1;
         this.upgradeManager.checkSlots(this, this.slots, 6, 7);
         speed += this.upgradeManager.getLevel(ItemMachineUpgrade.UpgradeType.SPEED);
         consumption += this.upgradeManager.getLevel(ItemMachineUpgrade.UpgradeType.SPEED) * baseConsumption;
         speed *= 1 + this.upgradeManager.getLevel(ItemMachineUpgrade.UpgradeType.OVERDRIVE) * 5;
         consumption += this.upgradeManager.getLevel(ItemMachineUpgrade.UpgradeType.OVERDRIVE) * baseConsumption * 50;
         consumption /= 1 + this.upgradeManager.getLevel(ItemMachineUpgrade.UpgradeType.POWER);
         if (this.hasPower() && this.isProcessing()) {
            this.power -= consumption;
            if (this.power < 0L) {
               this.power = 0L;
            }
         }

         if (this.hasPower() && this.canProcess()) {
            this.isProgressing = true;
         } else {
            this.isProgressing = false;
         }

         if (this.isProgressing) {
            this.progress += speed;
            if (this.progress >= processingSpeed) {
               this.progress = 0;
               this.processItem();
            }
         } else {
            this.progress = 0;
         }

         this.networkPackNT(50);
      } else {
         if (this.isProgressing) {
            this.audioDuration += 2;
         } else {
            this.audioDuration -= 3;
         }

         this.audioDuration = MathHelper.clamp_int(this.audioDuration, 0, 60);
         if (this.audioDuration > 10 && MainRegistry.proxy.me().getDistance(this.xCoord + 0.5, this.yCoord + 0.5, this.zCoord + 0.5) < 25.0) {
            if (this.audio == null) {
               this.audio = this.createAudioLoop();
               this.audio.startSound();
            } else if (!this.audio.isPlaying()) {
               this.audio = this.rebootAudio(this.audio);
            }

            this.audio.updateVolume(this.getVolume(1.0F));
            this.audio.updatePitch((this.audioDuration - 10) / 100.0F + 0.5F);
            this.audio.keepAlive();
         } else if (this.audio != null) {
            this.audio.stopSound();
            this.audio = null;
         }
      }
   }

   @Override
   public void serialize(ByteBuf buf) {
      super.serialize(buf);
      buf.writeLong(this.power);
      buf.writeInt(this.progress);
      buf.writeBoolean(this.isProgressing);
   }

   @Override
   public void deserialize(ByteBuf buf) {
      super.deserialize(buf);
      this.power = buf.readLong();
      this.progress = buf.readInt();
      this.isProgressing = buf.readBoolean();
   }

   @Override
   public AudioWrapper createAudioLoop() {
      return MainRegistry.proxy.getLoopedSound("hbm:block.centrifugeOperate", this.xCoord, this.yCoord, this.zCoord, 1.0F, 10.0F, 1.0F, 20);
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

   public AxisAlignedBB getRenderBoundingBox() {
      if (this.bb == null) {
         this.bb = AxisAlignedBB.getBoundingBox(this.xCoord, this.yCoord, this.zCoord, this.xCoord + 1, this.yCoord + 4, this.zCoord + 1);
      }

      return this.bb;
   }

   @SideOnly(Side.CLIENT)
   public double getMaxRenderDistanceSquared() {
      return 65536.0;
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
      return maxPower;
   }

   @Override
   public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new ContainerCentrifuge(player.inventory, this);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUIMachineCentrifuge(player.inventory, this);
   }

   @Override
   public boolean canProvideInfo(ItemMachineUpgrade.UpgradeType type, int level, boolean extendedInfo) {
      return type == ItemMachineUpgrade.UpgradeType.SPEED || type == ItemMachineUpgrade.UpgradeType.POWER || type == ItemMachineUpgrade.UpgradeType.OVERDRIVE;
   }

   @Override
   public void provideInfo(ItemMachineUpgrade.UpgradeType type, int level, List<String> info, boolean extendedInfo) {
      info.add(IUpgradeInfoProvider.getStandardLabel(ModBlocks.machine_centrifuge));
      if (type == ItemMachineUpgrade.UpgradeType.SPEED) {
         info.add(EnumChatFormatting.GREEN + I18nUtil.resolveKey("upgrade.delay", "-" + (100 - 100 / (level + 1)) + "%"));
         info.add(EnumChatFormatting.RED + I18nUtil.resolveKey("upgrade.consumption", "+" + level * 100 + "%"));
      }

      if (type == ItemMachineUpgrade.UpgradeType.POWER) {
         info.add(EnumChatFormatting.GREEN + I18nUtil.resolveKey("upgrade.consumption", "-" + (100 - 100 / (level + 1)) + "%"));
      }

      if (type == ItemMachineUpgrade.UpgradeType.OVERDRIVE) {
         info.add((BobMathUtil.getBlink() ? EnumChatFormatting.RED : EnumChatFormatting.DARK_GRAY) + "YES");
      }
   }

   @Override
   public HashMap<ItemMachineUpgrade.UpgradeType, Integer> getValidUpgrades() {
      HashMap<ItemMachineUpgrade.UpgradeType, Integer> upgrades = new HashMap<>();
      upgrades.put(ItemMachineUpgrade.UpgradeType.SPEED, 3);
      upgrades.put(ItemMachineUpgrade.UpgradeType.POWER, 3);
      upgrades.put(ItemMachineUpgrade.UpgradeType.OVERDRIVE, 3);
      return upgrades;
   }

   @Override
   public void provideExtraInfo(NBTTagCompound data) {
      data.setBoolean("active", this.progress > 0);
      data.setInteger("active", this.progress);
   }
}

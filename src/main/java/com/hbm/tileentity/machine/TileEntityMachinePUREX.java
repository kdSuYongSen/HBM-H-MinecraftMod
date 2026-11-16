package com.hbm.tileentity.machine;

import api.hbm.energymk2.IEnergyReceiverMK2;
import api.hbm.fluidmk2.IFluidStandardTransceiverMK2;
import api.hbm.redstoneoverradio.IRORValueProvider;
import com.hbm.blocks.ModBlocks;
import com.hbm.interfaces.IControlReceiver;
import com.hbm.inventory.UpgradeManagerNT;
import com.hbm.inventory.container.ContainerMachinePUREX;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.inventory.gui.GUIMachinePUREX;
import com.hbm.inventory.recipes.loader.GenericRecipe;
import com.hbm.items.ModItems;
import com.hbm.items.machine.ItemMachineUpgrade;
import com.hbm.lib.Library;
import com.hbm.main.MainRegistry;
import com.hbm.module.machine.ModuleMachinePUREX;
import com.hbm.sound.AudioWrapper;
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
import java.util.HashMap;
import java.util.List;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.world.World;

public class TileEntityMachinePUREX
   extends TileEntityMachineBase
   implements IEnergyReceiverMK2,
   IFluidStandardTransceiverMK2,
   IUpgradeInfoProvider,
   IControlReceiver,
   IGUIProvider,
   IRORValueProvider {
   public FluidTank[] inputTanks;
   public FluidTank[] outputTanks;
   public long power;
   public long maxPower = 1000000L;
   public boolean didProcess = false;
   public boolean frame = false;
   public int anim;
   public int prevAnim;
   private AudioWrapper audio;
   public ModuleMachinePUREX purexModule;
   public UpgradeManagerNT upgradeManager = new UpgradeManagerNT(this);
   protected TilePort.PortDef[] cachedPorts;
   AxisAlignedBB bb = null;

   public TileEntityMachinePUREX() {
      super(13);
      this.inputTanks = new FluidTank[3];
      this.outputTanks = new FluidTank[1];

      for (int i = 0; i < 3; i++) {
         this.inputTanks[i] = new FluidTank(Fluids.NONE, 24000);
      }

      this.outputTanks[0] = new FluidTank(Fluids.NONE, 24000);
      this.purexModule = new ModuleMachinePUREX(0, this, this.slots)
         .itemInput(4)
         .itemOutput(7)
         .fluidInput(this.inputTanks[0], this.inputTanks[1], this.inputTanks[2])
         .fluidOutput(this.outputTanks[0]);
   }

   public TilePort.PortDef[] getPorts() {
      if (this.cachedPorts == null) {
         this.cachedPorts = TilePortShapes.purex(this.xCoord, this.yCoord, this.zCoord);
      }

      return this.cachedPorts;
   }

   @Override
   public String getName() {
      return "container.machinePUREX";
   }

   @Override
   public void updateEntity() {
      if (this.maxPower <= 0L) {
         this.maxPower = 1000000L;
      }

      if (!this.worldObj.isRemote) {
         this.setupAllPorts(this.getPorts());
         this.updatePortPIFIFO();
         GenericRecipe recipe = this.purexModule.getRecipe();
         if (recipe != null) {
            this.maxPower = recipe.power * 100L;
         }

         this.maxPower = BobMathUtil.max(this.power, this.maxPower, 1000000L);
         this.power = Library.chargeTEFromItems(this.slots, 0, this.power, this.maxPower);
         this.upgradeManager.checkSlots(this.slots, 2, 3);
         double speed = 1.0;
         double pow = 1.0;
         speed += Math.min(this.upgradeManager.getLevel(ItemMachineUpgrade.UpgradeType.SPEED), 3) / 3.0;
         speed += Math.min(this.upgradeManager.getLevel(ItemMachineUpgrade.UpgradeType.OVERDRIVE), 3);
         pow -= Math.min(this.upgradeManager.getLevel(ItemMachineUpgrade.UpgradeType.POWER), 3) * 0.25;
         pow += Math.min(this.upgradeManager.getLevel(ItemMachineUpgrade.UpgradeType.SPEED), 3) * 1.0;
         pow += Math.min(this.upgradeManager.getLevel(ItemMachineUpgrade.UpgradeType.OVERDRIVE), 3) * 10.0 / 3.0;
         this.purexModule.update(speed, pow, true, this.slots[1]);
         this.didProcess = this.purexModule.didProcess;
         if (this.purexModule.markDirty) {
            this.markDirty();
         }

         this.networkPackNT(100);
      } else {
         this.prevAnim = this.anim;
         if (this.worldObj.getTotalWorldTime() % 20L == 0L) {
            this.frame = !this.worldObj.getBlock(this.xCoord, this.yCoord + 5, this.zCoord).isAir(this.worldObj, this.xCoord, this.yCoord + 5, this.zCoord);
         }

         if (this.didProcess) {
            this.anim++;
            if (MainRegistry.proxy.me().getDistance(this.xCoord, this.yCoord, this.zCoord) < 25.0) {
               if (this.audio == null) {
                  this.audio = this.createAudioLoop();
                  this.audio.startSound();
               } else if (!this.audio.isPlaying()) {
                  this.audio = this.rebootAudio(this.audio);
               }

               this.audio.keepAlive();
               this.audio.updateVolume(this.getVolume(1.0F));
               this.audio.updatePitch(0.75F);
            } else if (this.audio != null) {
               this.audio.stopSound();
               this.audio = null;
            }
         } else if (this.audio != null) {
            this.audio.stopSound();
            this.audio = null;
         }
      }
   }

   @Override
   public AudioWrapper createAudioLoop() {
      return MainRegistry.proxy.getLoopedSound("hbm:block.chemicalPlant", this.xCoord, this.yCoord, this.zCoord, 1.0F, 15.0F, 0.75F, 15);
   }

   @Override
   public void onChunkUnload() {
      super.onChunkUnload();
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

      for (FluidTank tank : this.inputTanks) {
         tank.serialize(buf);
      }

      for (FluidTank tank : this.outputTanks) {
         tank.serialize(buf);
      }

      buf.writeLong(this.power);
      buf.writeLong(this.maxPower);
      buf.writeBoolean(this.didProcess);
      this.purexModule.serialize(buf);
   }

   @Override
   public void deserialize(ByteBuf buf) {
      super.deserialize(buf);

      for (FluidTank tank : this.inputTanks) {
         tank.deserialize(buf);
      }

      for (FluidTank tank : this.outputTanks) {
         tank.deserialize(buf);
      }

      this.power = buf.readLong();
      this.maxPower = buf.readLong();
      this.didProcess = buf.readBoolean();
      this.purexModule.deserialize(buf);
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);

      for (int i = 0; i < 3; i++) {
         this.inputTanks[i].readFromNBT(nbt, "i" + i);
      }

      this.outputTanks[0].readFromNBT(nbt, "o0");
      this.power = nbt.getLong("power");
      this.maxPower = nbt.getLong("maxPower");
      this.purexModule.readFromNBT(nbt);
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);

      for (int i = 0; i < 3; i++) {
         this.inputTanks[i].writeToNBT(nbt, "i" + i);
      }

      this.outputTanks[0].writeToNBT(nbt, "o0");
      nbt.setLong("power", this.power);
      nbt.setLong("maxPower", this.maxPower);
      this.purexModule.writeToNBT(nbt);
   }

   @Override
   public boolean isItemValidForSlot(int slot, ItemStack stack) {
      if (slot == 0) {
         return true;
      } else if (slot == 1 && stack.getItem() == ModItems.blueprints) {
         return true;
      } else {
         return slot >= 2 && slot <= 3 && stack.getItem() instanceof ItemMachineUpgrade ? true : this.purexModule.isItemValid(slot, stack);
      }
   }

   @Override
   public boolean canExtractItem(int i, ItemStack itemStack, int j) {
      return i >= 7 && i <= 12 || this.purexModule.isSlotClogged(i);
   }

   @Override
   public int[] getAccessibleSlotsFromSide(int side) {
      return new int[]{4, 5, 6, 7, 8, 9, 10, 11, 12};
   }

   @Override
   public long getPower() {
      return this.power;
   }

   @Override
   public void setPower(long power) {
      this.power = power;
   }

   @Override
   public long getMaxPower() {
      return this.maxPower;
   }

   @Override
   public FluidTank[] getReceivingTanks() {
      return this.inputTanks;
   }

   @Override
   public FluidTank[] getSendingTanks() {
      return this.outputTanks;
   }

   @Override
   public FluidTank[] getAllTanks() {
      return new FluidTank[]{this.inputTanks[0], this.inputTanks[1], this.inputTanks[2], this.outputTanks[0]};
   }

   @Override
   public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new ContainerMachinePUREX(player.inventory, this);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUIMachinePUREX(player.inventory, this);
   }

   @Override
   public boolean hasPermission(EntityPlayer player) {
      return this.isUseableByPlayer(player);
   }

   @Override
   public void receiveControl(EntityPlayer player, NBTTagCompound data) {
      if (data.hasKey("index") && data.hasKey("selection")) {
         int index = data.getInteger("index");
         String selection = data.getString("selection");
         if (index == 0) {
            this.purexModule.setRecipe(selection, false);
            this.markChanged();
         }
      }
   }

   public AxisAlignedBB getRenderBoundingBox() {
      if (this.bb == null) {
         this.bb = AxisAlignedBB.getBoundingBox(this.xCoord - 2, this.yCoord, this.zCoord - 2, this.xCoord + 3, this.yCoord + 5, this.zCoord + 3);
      }

      return this.bb;
   }

   @SideOnly(Side.CLIENT)
   public double getMaxRenderDistanceSquared() {
      return 65536.0;
   }

   @Override
   public boolean canProvideInfo(ItemMachineUpgrade.UpgradeType type, int level, boolean extendedInfo) {
      return type == ItemMachineUpgrade.UpgradeType.SPEED || type == ItemMachineUpgrade.UpgradeType.POWER || type == ItemMachineUpgrade.UpgradeType.OVERDRIVE;
   }

   @Override
   public void provideInfo(ItemMachineUpgrade.UpgradeType type, int level, List<String> info, boolean extendedInfo) {
      info.add(IUpgradeInfoProvider.getStandardLabel(ModBlocks.machine_purex));
      if (type == ItemMachineUpgrade.UpgradeType.SPEED) {
         info.add(EnumChatFormatting.GREEN + I18nUtil.resolveKey("upgrade.speed", "+" + level * 100 / 3 + "%"));
         info.add(EnumChatFormatting.RED + I18nUtil.resolveKey("upgrade.consumption", "+" + level * 50 + "%"));
      }

      if (type == ItemMachineUpgrade.UpgradeType.POWER) {
         info.add(EnumChatFormatting.GREEN + I18nUtil.resolveKey("upgrade.consumption", "-" + level * 25 + "%"));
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
   public String[] getFunctionInfo() {
      return new String[]{"VAL:progress", "VAL:recipe", "VAL:active"};
   }

   @Override
   public String provideRORValue(String name) {
      if ("VAL:progress".equals(name)) {
         return "" + (int)Math.round(this.purexModule.progress * 100.0);
      } else if ("VAL:recipe".equals(name)) {
         return this.purexModule.getRecipeName();
      } else {
         return "VAL:active".equals(name) ? "" + (this.didProcess ? 1 : 0) : null;
      }
   }
}

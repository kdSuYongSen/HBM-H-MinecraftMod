package com.hbm.tileentity.machine;

import api.hbm.energymk2.IEnergyReceiverMK2;
import api.hbm.fluidmk2.IFluidStandardTransceiverMK2;
import com.hbm.blocks.ModBlocks;
import com.hbm.interfaces.IControlReceiver;
import com.hbm.inventory.UpgradeManagerNT;
import com.hbm.inventory.container.ContainerMachinePrecAss;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.inventory.gui.GUIMachinePrecAss;
import com.hbm.inventory.recipes.loader.GenericRecipe;
import com.hbm.items.ModItems;
import com.hbm.items.machine.ItemMachineUpgrade;
import com.hbm.lib.Library;
import com.hbm.main.MainRegistry;
import com.hbm.module.machine.ModuleMachinePrecAss;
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
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class TileEntityMachinePrecAss
   extends TileEntityMachineBase
   implements IEnergyReceiverMK2,
   IFluidStandardTransceiverMK2,
   IUpgradeInfoProvider,
   IControlReceiver,
   IGUIProvider {
   public FluidTank inputTank;
   public FluidTank outputTank;
   public long power;
   public long maxPower = 100000L;
   public boolean didProcess = false;
   public boolean frame = false;
   private AudioWrapper audio;
   public ModuleMachinePrecAss assemblerModule;
   public double prevRing;
   public double ring;
   public double ringSpeed;
   public double ringTarget;
   public int ringDelay;
   public double[] armAngles = new double[]{45.0, -15.0, -5.0};
   public double[] prevArmAngles = new double[]{45.0, -15.0, -5.0};
   public double[] strikers = new double[4];
   public double[] prevStrikers = new double[4];
   public boolean[] strikerDir = new boolean[4];
   protected int strikerIndex;
   protected int strikerDelay;
   public UpgradeManagerNT upgradeManager = new UpgradeManagerNT(this);
   protected TilePort.PortDef[] cachedPorts;
   public double[] NULL_POSITION = new double[]{45.0, -30.0, 45.0};
   public double[] WORKING_POSITION = new double[]{45.0, -15.0, -5.0};
   AxisAlignedBB bb = null;

   public TileEntityMachinePrecAss() {
      super(22);
      this.inputTank = new FluidTank(Fluids.NONE, 4000);
      this.outputTank = new FluidTank(Fluids.NONE, 4000);
      this.assemblerModule = new ModuleMachinePrecAss(0, this, this.slots).itemInput(4).itemOutput(13).fluidInput(this.inputTank).fluidOutput(this.outputTank);
   }

   public TilePort.PortDef[] getPorts() {
      if (this.cachedPorts == null) {
         this.cachedPorts = TilePortShapes.assembler(this.xCoord, this.yCoord, this.zCoord);
      }

      return this.cachedPorts;
   }

   @Override
   public String getName() {
      return "container.machinePrecAss";
   }

   @Override
   public void updateEntity() {
      if (this.maxPower <= 0L) {
         this.maxPower = 1000000L;
      }

      if (!this.worldObj.isRemote) {
         this.setupAllPorts(this.getPorts());
         this.updatePortPIFIFO();
         GenericRecipe recipe = this.assemblerModule.getRecipe();
         if (recipe != null) {
            this.maxPower = recipe.power * 100L;
         }

         this.maxPower = BobMathUtil.max(this.power, this.maxPower, 100000L);
         this.power = Library.chargeTEFromItems(this.slots, 0, this.power, this.maxPower);
         this.upgradeManager.checkSlots(this.slots, 2, 3);
         double speed = 1.0;
         double pow = 1.0;
         speed += Math.min(this.upgradeManager.getLevel(ItemMachineUpgrade.UpgradeType.SPEED), 3) / 3.0;
         speed += Math.min(this.upgradeManager.getLevel(ItemMachineUpgrade.UpgradeType.OVERDRIVE), 3);
         pow -= Math.min(this.upgradeManager.getLevel(ItemMachineUpgrade.UpgradeType.POWER), 3) * 0.25;
         pow += Math.min(this.upgradeManager.getLevel(ItemMachineUpgrade.UpgradeType.SPEED), 3) * 1.0;
         pow += Math.min(this.upgradeManager.getLevel(ItemMachineUpgrade.UpgradeType.OVERDRIVE), 3) * 10.0 / 3.0;
         this.assemblerModule.update(speed, pow, true, this.slots[1]);
         this.didProcess = this.assemblerModule.didProcess;
         if (this.assemblerModule.markDirty) {
            this.markDirty();
         }

         this.networkPackNT(100);
      } else {
         if (this.worldObj.getTotalWorldTime() % 20L == 0L) {
            this.frame = !this.worldObj.getBlock(this.xCoord, this.yCoord + 3, this.zCoord).isAir(this.worldObj, this.xCoord, this.yCoord + 3, this.zCoord);
         }

         if (this.didProcess && MainRegistry.proxy.me().getDistance(this.xCoord, this.yCoord, this.zCoord) < 50.0) {
            if (this.audio == null) {
               this.audio = this.createAudioLoop();
               this.audio.startSound();
            } else if (!this.audio.isPlaying()) {
               this.audio = this.rebootAudio(this.audio);
            }

            this.audio.keepAlive();
            this.audio.updatePitch(0.75F);
            this.audio.updateVolume(this.getVolume(0.5F));
         } else if (this.audio != null) {
            this.audio.stopSound();
            this.audio = null;
         }

         for (int i = 0; i < 3; i++) {
            this.prevArmAngles[i] = this.armAngles[i];
         }

         for (int i = 0; i < 4; i++) {
            this.prevStrikers[i] = this.strikers[i];
         }

         this.prevRing = this.ring;

         for (int i = 0; i < 4; i++) {
            if (this.strikerDir[i]) {
               this.strikers[i] = -0.75;
               this.strikerDir[i] = false;
               if (!this.muffled) {
                  MainRegistry.proxy.playSoundClient(this.xCoord, this.yCoord, this.zCoord, "hbm:block.assemblerStrike", this.getVolume(0.5F), 1.25F);
               }
            } else {
               this.strikers[i] = MathHelper.clamp_double(this.strikers[i] + 0.5, -0.75, 0.0);
            }
         }

         if (this.ring != this.ringTarget) {
            double ringDelta = Math.abs(this.ringTarget - this.ring);
            if (ringDelta <= this.ringSpeed) {
               this.ring = this.ringTarget;
            }

            if (this.ringTarget > this.ring) {
               this.ring = this.ring + this.ringSpeed;
            }

            if (this.ringTarget < this.ring) {
               this.ring = this.ring - this.ringSpeed;
            }

            if (this.ringTarget == this.ring) {
               double sub = this.ringTarget >= 360.0 ? -360.0 : 360.0;
               this.ringTarget += sub;
               this.ring += sub;
               this.prevRing += sub;
               this.ringDelay = 100 + this.worldObj.rand.nextInt(21);
            }
         }

         if (this.didProcess) {
            if (this.ring == this.ringTarget) {
               if (this.ringDelay > 0) {
                  this.ringDelay--;
               }

               if (this.ringDelay <= 0) {
                  this.ringTarget = this.ringTarget + 45 * (this.worldObj.rand.nextBoolean() ? -1 : 1);
                  this.ringSpeed = 10.0 + this.worldObj.rand.nextDouble() * 5.0;
                  if (!this.muffled) {
                     MainRegistry.proxy
                        .playSoundClient(
                           this.xCoord,
                           this.yCoord,
                           this.zCoord,
                           "hbm:block.assemblerStart",
                           this.getVolume(0.25F),
                           1.25F + this.worldObj.rand.nextFloat() * 0.25F
                        );
                  }
               }
            }

            if (!this.isInWorkingPosition(this.armAngles) && this.canArmsMove()) {
               this.move(this.WORKING_POSITION);
            }

            if (this.isInWorkingPosition(this.armAngles)) {
               this.strikerDelay--;
               if (this.strikerDelay <= 0) {
                  this.strikerDir[this.strikerIndex] = true;
                  this.strikerIndex = (this.strikerIndex + 1) % this.strikers.length;
                  this.strikerDelay = this.strikerIndex == 3 ? 10 + this.worldObj.rand.nextInt(3) : 2;
               }
            }
         } else {
            for (int ix = 0; ix < 4; ix++) {
               this.strikerDir[ix] = false;
            }

            if (this.canArmsMove()) {
               this.move(this.NULL_POSITION);
            }
         }

         if (this.isInWorkingPosition(this.prevArmAngles) && !this.isInWorkingPosition(this.armAngles) && !this.muffled) {
            MainRegistry.proxy
               .playSoundClient(
                  this.xCoord, this.yCoord, this.zCoord, "hbm:block.assemblerStop", this.getVolume(0.25F), 1.25F + this.worldObj.rand.nextFloat() * 0.25F
               );
         }
      }
   }

   private boolean canArmsMove() {
      for (int i = 0; i < 4; i++) {
         if (this.strikers[i] != 0.0) {
            return false;
         }
      }

      return true;
   }

   private boolean isInWorkingPosition(double[] arms) {
      for (int i = 0; i < 3; i++) {
         if (arms[i] != this.WORKING_POSITION[i]) {
            return false;
         }
      }

      return true;
   }

   private boolean move(double[] targetAngles) {
      boolean didMove = false;

      for (int i = 0; i < this.armAngles.length; i++) {
         if (this.armAngles[i] != targetAngles[i]) {
            didMove = true;
            double angle = this.armAngles[i];
            double target = targetAngles[i];
            double turn = 15.0;
            double delta = Math.abs(angle - target);
            if (delta <= turn) {
               this.armAngles[i] = targetAngles[i];
            } else if (angle < target) {
               this.armAngles[i] = this.armAngles[i] + turn;
            } else {
               this.armAngles[i] = this.armAngles[i] - turn;
            }
         }
      }

      return !didMove;
   }

   @Override
   public AudioWrapper createAudioLoop() {
      return MainRegistry.proxy.getLoopedSound("hbm:block.motor", this.xCoord, this.yCoord, this.zCoord, 0.5F, 15.0F, 0.75F, 20);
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
      this.inputTank.serialize(buf);
      this.outputTank.serialize(buf);
      buf.writeLong(this.power);
      buf.writeLong(this.maxPower);
      buf.writeBoolean(this.didProcess);
      this.assemblerModule.serialize(buf);
   }

   @Override
   public void deserialize(ByteBuf buf) {
      super.deserialize(buf);
      this.inputTank.deserialize(buf);
      this.outputTank.deserialize(buf);
      this.power = buf.readLong();
      this.maxPower = buf.readLong();
      this.didProcess = buf.readBoolean();
      this.assemblerModule.deserialize(buf);
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.inputTank.readFromNBT(nbt, "i");
      this.outputTank.readFromNBT(nbt, "o");
      this.power = nbt.getLong("power");
      this.maxPower = nbt.getLong("maxPower");
      this.assemblerModule.readFromNBT(nbt);
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      this.inputTank.writeToNBT(nbt, "i");
      this.outputTank.writeToNBT(nbt, "o");
      nbt.setLong("power", this.power);
      nbt.setLong("maxPower", this.maxPower);
      this.assemblerModule.writeToNBT(nbt);
   }

   @Override
   public boolean isItemValidForSlot(int slot, ItemStack stack) {
      if (slot == 0) {
         return true;
      } else if (slot == 1 && stack.getItem() == ModItems.blueprints) {
         return true;
      } else {
         return slot >= 2 && slot <= 3 && stack.getItem() instanceof ItemMachineUpgrade ? true : this.assemblerModule.isItemValid(slot, stack);
      }
   }

   @Override
   public boolean canExtractItem(int i, ItemStack itemStack, int j) {
      return i >= 13 || this.assemblerModule.isSlotClogged(i);
   }

   @Override
   public int[] getAccessibleSlotsFromSide(int side) {
      return new int[]{4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16, 17, 18, 19, 20, 21};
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
      return new FluidTank[]{this.inputTank};
   }

   @Override
   public FluidTank[] getSendingTanks() {
      return new FluidTank[]{this.outputTank};
   }

   @Override
   public FluidTank[] getAllTanks() {
      return new FluidTank[]{this.inputTank, this.outputTank};
   }

   @Override
   public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new ContainerMachinePrecAss(player.inventory, this);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUIMachinePrecAss(player.inventory, this);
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
            this.assemblerModule.setRecipe(selection, false);
            this.markChanged();
         }
      }
   }

   public AxisAlignedBB getRenderBoundingBox() {
      if (this.bb == null) {
         this.bb = AxisAlignedBB.getBoundingBox(this.xCoord - 1, this.yCoord, this.zCoord - 1, this.xCoord + 2, this.yCoord + 3, this.zCoord + 2);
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
      info.add(IUpgradeInfoProvider.getStandardLabel(ModBlocks.machine_precass));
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
}

package com.hbm.tileentity.machine;

import api.hbm.energymk2.IEnergyReceiverMK2;
import api.hbm.fluidmk2.IFluidStandardTransceiverMK2;
import api.hbm.redstoneoverradio.IRORInteractive;
import api.hbm.redstoneoverradio.IRORValueProvider;
import com.hbm.blocks.ModBlocks;
import com.hbm.interfaces.IControlReceiver;
import com.hbm.inventory.UpgradeManagerNT;
import com.hbm.inventory.container.ContainerMachineAssemblyMachine;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.inventory.gui.GUIMachineAssemblyMachine;
import com.hbm.inventory.recipes.loader.GenericRecipe;
import com.hbm.items.ModItems;
import com.hbm.items.machine.ItemMachineUpgrade;
import com.hbm.lib.Library;
import com.hbm.main.MainRegistry;
import com.hbm.module.machine.ModuleMachineAssembler;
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
import java.util.Random;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.world.World;

public class TileEntityMachineAssemblyMachine
   extends TileEntityMachineBase
   implements IEnergyReceiverMK2,
   IFluidStandardTransceiverMK2,
   IUpgradeInfoProvider,
   IControlReceiver,
   IGUIProvider,
   IRORValueProvider,
   IRORInteractive {
   public FluidTank inputTank;
   public FluidTank outputTank;
   public long power;
   public long maxPower = 100000L;
   public boolean didProcess = false;
   public boolean frame = false;
   private AudioWrapper audio;
   public ModuleMachineAssembler assemblerModule;
   public TileEntityMachineAssemblyMachine.AssemblerArm[] arms = new TileEntityMachineAssemblyMachine.AssemblerArm[2];
   public double prevRing;
   public double ring;
   public double ringSpeed;
   public double ringTarget;
   public int ringDelay;
   public UpgradeManagerNT upgradeManager = new UpgradeManagerNT(this);
   protected TilePort.PortDef[] cachedPorts;
   AxisAlignedBB bb = null;

   public TileEntityMachineAssemblyMachine() {
      super(17);
      this.inputTank = new FluidTank(Fluids.NONE, 4000);
      this.outputTank = new FluidTank(Fluids.NONE, 4000);

      for (int i = 0; i < this.arms.length; i++) {
         this.arms[i] = new TileEntityMachineAssemblyMachine.AssemblerArm();
      }

      this.assemblerModule = new ModuleMachineAssembler(0, this, this.slots)
         .itemInput(4)
         .itemOutput(16)
         .fluidInput(this.inputTank)
         .fluidOutput(this.outputTank);
   }

   public TilePort.PortDef[] getPorts() {
      if (this.cachedPorts == null) {
         this.cachedPorts = TilePortShapes.assembler(this.xCoord, this.yCoord, this.zCoord);
      }

      return this.cachedPorts;
   }

   @Override
   public String getName() {
      return "container.machineAssemblyMachine";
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

         if (this.didProcess && this.slots[0] != null && this.slots[0].getItem() == ModItems.meteorite_sword_alloyed) {
            this.slots[0] = new ItemStack(ModItems.meteorite_sword_machined);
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

         for (TileEntityMachineAssemblyMachine.AssemblerArm arm : this.arms) {
            arm.updateInterp();
            if (this.didProcess) {
               arm.updateArm();
            } else {
               arm.returnToNullPos();
            }

            if (!this.muffled && arm.prevAngles[3] != arm.angles[3] && arm.angles[3] == -0.75) {
               MainRegistry.proxy.playSoundClient(this.xCoord, this.yCoord, this.zCoord, "hbm:block.assemblerStrike", this.getVolume(0.5F), 1.0F);
            }
         }

         this.prevRing = this.ring;
         if (this.didProcess) {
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
                  this.ringDelay = 20 + this.worldObj.rand.nextInt(21);
               }
            } else {
               if (this.ringDelay > 0) {
                  this.ringDelay--;
               }

               if (this.ringDelay <= 0) {
                  this.ringTarget = this.ringTarget + (this.worldObj.rand.nextDouble() * 2.0 - 1.0) * 135.0;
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
         }
      }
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
      boolean wasProcessing = this.didProcess;
      this.inputTank.deserialize(buf);
      this.outputTank.deserialize(buf);
      this.power = buf.readLong();
      this.maxPower = buf.readLong();
      this.didProcess = buf.readBoolean();
      this.assemblerModule.deserialize(buf);
      if (wasProcessing && !this.didProcess) {
         MainRegistry.proxy.playSoundClient(this.xCoord, this.yCoord, this.zCoord, "hbm:block.assemblerStop", this.getVolume(0.25F), 1.5F);
      }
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
      return i == 16 || this.assemblerModule.isSlotClogged(i);
   }

   @Override
   public int[] getAccessibleSlotsFromSide(int side) {
      return new int[]{4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16};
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
      return new ContainerMachineAssemblyMachine(player.inventory, this);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUIMachineAssemblyMachine(player.inventory, this);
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
      info.add(IUpgradeInfoProvider.getStandardLabel(ModBlocks.machine_assembly_machine));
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
      return new String[]{"VAL:progress", "VAL:recipe", "VAL:active", "FUN:setrecipe!name"};
   }

   @Override
   public String provideRORValue(String name) {
      if ("VAL:progress".equals(name)) {
         return "" + (int)Math.round(this.assemblerModule.progress * 100.0);
      } else if ("VAL:recipe".equals(name)) {
         return this.assemblerModule.getRecipeName();
      } else {
         return "VAL:active".equals(name) ? "" + (this.didProcess ? 1 : 0) : null;
      }
   }

   @Override
   public String runRORFunction(String name, String[] params) {
      if ("FUN:setrecipe".equals(name) && params.length == 1) {
         this.assemblerModule.setRecipe(params[0], true);
         this.markChanged();
         return null;
      } else {
         return null;
      }
   }

   public static class AssemblerArm {
      public double[] angles = new double[4];
      public double[] prevAngles = new double[4];
      public double[] targetAngles = new double[4];
      public double[] speed = new double[4];
      Random rand = new Random();
      TileEntityMachineAssemblyMachine.AssemblerArm.ArmActionState state = TileEntityMachineAssemblyMachine.AssemblerArm.ArmActionState.ASSUME_POSITION;
      int actionDelay = 0;
      private double[][] pos = new double[][]{{45.0, -15.0, -5.0}, {15.0, 15.0, -15.0}, {25.0, 10.0, -15.0}, {30.0, 0.0, -10.0}, {70.0, -10.0, -25.0}};

      public AssemblerArm() {
         this.resetSpeed();
      }

      private void updateInterp() {
         for (int i = 0; i < this.angles.length; i++) {
            this.prevAngles[i] = this.angles[i];
         }
      }

      private void returnToNullPos() {
         for (int i = 0; i < 4; i++) {
            this.targetAngles[i] = 0.0;
         }

         for (int i = 0; i < 3; i++) {
            this.speed[i] = 3.0;
         }

         this.speed[3] = 0.25;
         this.state = TileEntityMachineAssemblyMachine.AssemblerArm.ArmActionState.RETRACT_STRIKER;
         this.move();
      }

      private void resetSpeed() {
         this.speed[0] = 15.0;
         this.speed[1] = 15.0;
         this.speed[2] = 15.0;
         this.speed[3] = 0.5;
      }

      public void updateArm() {
         this.resetSpeed();
         if (this.actionDelay > 0) {
            this.actionDelay--;
         } else {
            switch (this.state) {
               case ASSUME_POSITION:
                  if (this.move()) {
                     this.actionDelay = 2;
                     this.state = TileEntityMachineAssemblyMachine.AssemblerArm.ArmActionState.EXTEND_STRIKER;
                     this.targetAngles[3] = -0.75;
                  }
                  break;
               case EXTEND_STRIKER:
                  if (this.move()) {
                     this.state = TileEntityMachineAssemblyMachine.AssemblerArm.ArmActionState.RETRACT_STRIKER;
                     this.targetAngles[3] = 0.0;
                  }
                  break;
               case RETRACT_STRIKER:
                  if (this.move()) {
                     this.actionDelay = 2 + this.rand.nextInt(5);
                     this.chooseNewArmPoistion();
                     this.state = TileEntityMachineAssemblyMachine.AssemblerArm.ArmActionState.ASSUME_POSITION;
                  }
            }
         }
      }

      public void chooseNewArmPoistion() {
         int chosen = this.rand.nextInt(this.pos.length);
         this.targetAngles[0] = this.pos[chosen][0];
         this.targetAngles[1] = this.pos[chosen][1];
         this.targetAngles[2] = this.pos[chosen][2];
      }

      private boolean move() {
         boolean didMove = false;

         for (int i = 0; i < this.angles.length; i++) {
            if (this.angles[i] != this.targetAngles[i]) {
               didMove = true;
               double angle = this.angles[i];
               double target = this.targetAngles[i];
               double turn = this.speed[i];
               double delta = Math.abs(angle - target);
               if (delta <= turn) {
                  this.angles[i] = this.targetAngles[i];
               } else if (angle < target) {
                  this.angles[i] = this.angles[i] + turn;
               } else {
                  this.angles[i] = this.angles[i] - turn;
               }
            }
         }

         return !didMove;
      }

      public double[] getPositions(float interp) {
         return new double[]{
            BobMathUtil.interp(this.prevAngles[0], this.angles[0], interp),
            BobMathUtil.interp(this.prevAngles[1], this.angles[1], interp),
            BobMathUtil.interp(this.prevAngles[2], this.angles[2], interp),
            BobMathUtil.interp(this.prevAngles[3], this.angles[3], interp)
         };
      }

      public static enum ArmActionState {
         ASSUME_POSITION,
         EXTEND_STRIKER,
         RETRACT_STRIKER;
      }
   }
}

package com.hbm.tileentity.machine;

import api.hbm.energymk2.IEnergyReceiverMK2;
import api.hbm.fluidmk2.IFluidStandardTransceiverMK2;
import api.hbm.redstoneoverradio.IRORValueProvider;
import com.hbm.blocks.ModBlocks;
import com.hbm.interfaces.IControlReceiver;
import com.hbm.inventory.UpgradeManagerNT;
import com.hbm.inventory.container.ContainerMachineChemicalFactory;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.inventory.gui.GUIMachineChemicalFactory;
import com.hbm.inventory.recipes.loader.GenericRecipe;
import com.hbm.items.ModItems;
import com.hbm.items.machine.ItemMachineUpgrade;
import com.hbm.lib.Library;
import com.hbm.main.MainRegistry;
import com.hbm.module.machine.ModuleMachineChemplant;
import com.hbm.sound.AudioWrapper;
import com.hbm.tileentity.IConditionalInvAccess;
import com.hbm.tileentity.IGUIProvider;
import com.hbm.tileentity.IUpgradeInfoProvider;
import com.hbm.tileentity.TileEntityMachineBase;
import com.hbm.tileentity.TileEntityProxyDyn;
import com.hbm.tileentity.TilePort;
import com.hbm.util.BobMathUtil;
import com.hbm.util.fauxpointtwelve.DirPos;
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
import net.minecraftforge.common.util.ForgeDirection;

public class TileEntityMachineChemicalFactory
   extends TileEntityMachineBase
   implements IEnergyReceiverMK2,
   IFluidStandardTransceiverMK2,
   IUpgradeInfoProvider,
   IControlReceiver,
   IGUIProvider,
   TileEntityProxyDyn.IProxyDelegateProvider,
   IConditionalInvAccess,
   IRORValueProvider {
   public FluidTank[] allTanks;
   public FluidTank[] inputTanks;
   public FluidTank[] outputTanks;
   public TilePort coolantInPort;
   public TilePort coolantOutPort;
   public FluidTank water;
   public FluidTank lps;
   public long power;
   public long maxPower = 1000000L;
   public boolean[] didProcess = new boolean[4];
   public boolean frame = false;
   public int anim;
   public int prevAnim;
   private AudioWrapper audio;
   public ModuleMachineChemplant[] chemplantModule;
   public UpgradeManagerNT upgradeManager = new UpgradeManagerNT(this);
   protected TileEntityMachineChemicalFactory.DelegateChemicalFactoy delegate = new TileEntityMachineChemicalFactory.DelegateChemicalFactoy();
   protected TilePort.PortDef[] powerPorts;
   protected TilePort.PortDef coolantPort;
   protected TilePort.PortDef[] fluidPorts;
   AxisAlignedBB bb = null;
   public DirPos[] coolantLine;

   public TileEntityMachineChemicalFactory() {
      super(32);
      this.inputTanks = new FluidTank[12];
      this.outputTanks = new FluidTank[12];

      for (int i = 0; i < 12; i++) {
         this.inputTanks[i] = new FluidTank(Fluids.NONE, 24000);
         this.outputTanks[i] = new FluidTank(Fluids.NONE, 24000);
      }

      this.water = new FluidTank(Fluids.WATER, 4000);
      this.lps = new FluidTank(Fluids.SPENTSTEAM, 4000);
      this.allTanks = new FluidTank[this.inputTanks.length + this.outputTanks.length + 2];

      for (int i = 0; i < this.inputTanks.length; i++) {
         this.allTanks[i] = this.inputTanks[i];
      }

      for (int i = 0; i < this.outputTanks.length; i++) {
         this.allTanks[i + this.inputTanks.length] = this.outputTanks[i];
      }

      this.allTanks[this.allTanks.length - 2] = this.water;
      this.allTanks[this.allTanks.length - 1] = this.lps;
      this.chemplantModule = new ModuleMachineChemplant[4];

      for (int i = 0; i < 4; i++) {
         this.chemplantModule[i] = new ModuleMachineChemplant(i, this, this.slots)
            .itemInput(5 + i * 7, 6 + i * 7, 7 + i * 7)
            .itemOutput(8 + i * 7, 9 + i * 7, 10 + i * 7)
            .fluidInput(this.inputTanks[0 + i * 3], this.inputTanks[1 + i * 3], this.inputTanks[2 + i * 3])
            .fluidOutput(this.outputTanks[0 + i * 3], this.outputTanks[1 + i * 3], this.outputTanks[2 + i * 3]);
      }
   }

   public TilePort.PortDef[] getPowerPorts() {
      if (this.powerPorts == null) {
         ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10);
         ForgeDirection rot = dir.getRotation(ForgeDirection.UP);
         this.powerPorts = new TilePort.PortDef[]{
            TilePort.PortDef.make(this.xCoord + rot.offsetX + dir.offsetX * 2, this.yCoord, this.zCoord + rot.offsetZ + dir.offsetZ * 2, dir),
            TilePort.PortDef.make(this.xCoord - rot.offsetX + dir.offsetX * 2, this.yCoord, this.zCoord - rot.offsetZ + dir.offsetZ * 2, dir),
            TilePort.PortDef.make(this.xCoord + rot.offsetX - dir.offsetX * 2, this.yCoord, this.zCoord + rot.offsetZ - dir.offsetZ * 2, dir.getOpposite()),
            TilePort.PortDef.make(this.xCoord - rot.offsetX - dir.offsetX * 2, this.yCoord, this.zCoord - rot.offsetZ - dir.offsetZ * 2, dir.getOpposite()),
            TilePort.PortDef.make(this.xCoord + dir.offsetX + rot.offsetX * 2, this.yCoord, this.zCoord + dir.offsetZ + rot.offsetZ * 2, rot),
            TilePort.PortDef.make(this.xCoord - dir.offsetX + rot.offsetX * 2, this.yCoord, this.zCoord - dir.offsetZ + rot.offsetZ * 2, rot),
            TilePort.PortDef.make(this.xCoord + dir.offsetX - rot.offsetX * 2, this.yCoord, this.zCoord + dir.offsetZ - rot.offsetZ * 2, rot.getOpposite()),
            TilePort.PortDef.make(this.xCoord - dir.offsetX - rot.offsetX * 2, this.yCoord, this.zCoord - dir.offsetZ - rot.offsetZ * 2, rot.getOpposite()),
            TilePort.PortDef.make(this.xCoord + 2, this.yCoord, this.zCoord + 0, Library.POS_X),
            TilePort.PortDef.make(this.xCoord + 2, this.yCoord, this.zCoord + 2, Library.POS_X, Library.POS_Z),
            TilePort.PortDef.make(this.xCoord + 0, this.yCoord, this.zCoord + 2, Library.POS_Z),
            TilePort.PortDef.make(this.xCoord - 2, this.yCoord, this.zCoord + 2, Library.NEG_X, Library.POS_Z),
            TilePort.PortDef.make(this.xCoord - 2, this.yCoord, this.zCoord + 0, Library.NEG_X),
            TilePort.PortDef.make(this.xCoord - 2, this.yCoord, this.zCoord - 2, Library.NEG_X, Library.NEG_Z),
            TilePort.PortDef.make(this.xCoord + 0, this.yCoord, this.zCoord - 2, Library.NEG_Z),
            TilePort.PortDef.make(this.xCoord + 2, this.yCoord, this.zCoord - 2, Library.POS_X, Library.NEG_Z),
            TilePort.PortDef.make(
               this.xCoord + dir.offsetX * 2 + rot.offsetX * 2, this.yCoord + 2, this.zCoord + dir.offsetZ * 2 + rot.offsetZ * 2, Library.POS_Y
            ),
            TilePort.PortDef.make(
               this.xCoord + dir.offsetX * 1 + rot.offsetX * 2, this.yCoord + 2, this.zCoord + dir.offsetZ * 1 + rot.offsetZ * 2, Library.POS_Y
            ),
            TilePort.PortDef.make(
               this.xCoord + dir.offsetX * 0 + rot.offsetX * 2, this.yCoord + 2, this.zCoord + dir.offsetZ * 0 + rot.offsetZ * 2, Library.POS_Y
            ),
            TilePort.PortDef.make(
               this.xCoord - dir.offsetX * 1 + rot.offsetX * 2, this.yCoord + 2, this.zCoord - dir.offsetZ * 1 + rot.offsetZ * 2, Library.POS_Y
            ),
            TilePort.PortDef.make(
               this.xCoord - dir.offsetX * 2 + rot.offsetX * 2, this.yCoord + 2, this.zCoord - dir.offsetZ * 2 + rot.offsetZ * 2, Library.POS_Y
            ),
            TilePort.PortDef.make(
               this.xCoord + dir.offsetX * 2 - rot.offsetX * 2, this.yCoord + 2, this.zCoord + dir.offsetZ * 2 - rot.offsetZ * 2, Library.POS_Y
            ),
            TilePort.PortDef.make(
               this.xCoord + dir.offsetX * 1 - rot.offsetX * 2, this.yCoord + 2, this.zCoord + dir.offsetZ * 1 - rot.offsetZ * 2, Library.POS_Y
            ),
            TilePort.PortDef.make(
               this.xCoord + dir.offsetX * 0 - rot.offsetX * 2, this.yCoord + 2, this.zCoord + dir.offsetZ * 0 - rot.offsetZ * 2, Library.POS_Y
            ),
            TilePort.PortDef.make(
               this.xCoord - dir.offsetX * 1 - rot.offsetX * 2, this.yCoord + 2, this.zCoord - dir.offsetZ * 1 - rot.offsetZ * 2, Library.POS_Y
            ),
            TilePort.PortDef.make(
               this.xCoord - dir.offsetX * 2 - rot.offsetX * 2, this.yCoord + 2, this.zCoord - dir.offsetZ * 2 - rot.offsetZ * 2, Library.POS_Y
            )
         };
      }

      return this.powerPorts;
   }

   @Override
   public boolean canExtractItem(int i, ItemStack itemStack, int j) {
      if (i >= 8 && i <= 10) {
         return true;
      } else if (i >= 15 && i <= 17) {
         return true;
      } else if (i >= 22 && i <= 24) {
         return true;
      } else if (i >= 29 && i <= 31) {
         return true;
      } else {
         for (int k = 0; k < 4; k++) {
            if (this.chemplantModule[k].isSlotClogged(i)) {
               return true;
            }
         }

         return false;
      }
   }

   @Override
   public boolean isItemValidForSlot(int slot, ItemStack stack) {
      if (slot == 0) {
         return true;
      } else {
         for (int i = 0; i < 4; i++) {
            if (slot == 4 + i * 7 && stack.getItem() == ModItems.blueprints) {
               return true;
            }
         }

         if (slot >= 1 && slot <= 3 && stack.getItem() instanceof ItemMachineUpgrade) {
            return true;
         } else {
            for (int ix = 0; ix < 4; ix++) {
               if (this.chemplantModule[ix].isItemValid(slot, stack)) {
                  return true;
               }
            }

            return false;
         }
      }
   }

   @Override
   public int[] getAccessibleSlotsFromSide(int side) {
      return new int[]{5, 6, 7, 8, 9, 10, 12, 13, 14, 15, 16, 17, 19, 20, 21, 22, 23, 24, 26, 27, 28, 29, 30, 31};
   }

   @Override
   public boolean isItemValidForSlot(int x, int y, int z, int slot, ItemStack stack) {
      return this.isItemValidForSlot(slot, stack);
   }

   @Override
   public boolean canInsertItem(int x, int y, int z, int slot, ItemStack stack, int side) {
      return this.canInsertItem(slot, stack, side);
   }

   @Override
   public boolean canExtractItem(int x, int y, int z, int slot, ItemStack stack, int side) {
      return this.canExtractItem(slot, stack, side);
   }

   @Override
   public int[] getAccessibleSlotsFromSide(int x, int y, int z, int side) {
      DirPos[] io = this.getIOPos();

      for (int i = 0; i < io.length; i++) {
         if (io[i].compare(x + io[i].getDir().offsetX, y, z + io[i].getDir().offsetZ)) {
            return new int[]{5 + i * 7, 6 + i * 7, 7 + i * 7, 8, 9, 10, 15, 16, 17, 22, 23, 24, 29, 30, 31};
         }
      }

      return this.getAccessibleSlotsFromSide(side);
   }

   @Override
   public String getName() {
      return "container.machineChemicalFactory";
   }

   @Override
   public void updateEntity() {
      if (this.maxPower <= 0L) {
         this.maxPower = 10000000L;
      }

      if (!this.worldObj.isRemote) {
         this.setupPowerPorts(this.getPowerPorts());
         this.setupFluidPorts(this.getFluidPorts());
         if (this.coolantInPort == null) {
            this.coolantInPort = new TilePort()
               .setupOwner(this.delegate)
               .setupPort(this.getCoolantPort())
               .setupType(this.water.getTankType().getNetworkProvider());
         }

         if (this.coolantOutPort == null) {
            this.coolantOutPort = new TilePort()
               .setupOwner(this.delegate)
               .setupPort(this.getCoolantPort())
               .setupType(this.lps.getTankType().getNetworkProvider());
         }

         this.updatePortPIFIFO();
         this.coolantInPort.update(this.worldObj);
         this.coolantInPort.checkSubscribe(this.worldObj);
         this.coolantOutPort.update(this.worldObj);
         this.coolantOutPort.checkProvide(this.worldObj);
         long nextMaxPower = 0L;

         for (int i = 0; i < 4; i++) {
            GenericRecipe recipe = this.chemplantModule[i].getRecipe();
            if (recipe != null) {
               nextMaxPower += recipe.power * 100L;
            }
         }

         this.maxPower = nextMaxPower;
         this.maxPower = BobMathUtil.max(this.power, this.maxPower, 1000000L);
         this.power = Library.chargeTEFromItems(this.slots, 0, this.power, this.maxPower);
         this.upgradeManager.checkSlots(this.slots, 1, 3);
         double speed = 1.0;
         double pow = 1.0;
         speed += Math.min(this.upgradeManager.getLevel(ItemMachineUpgrade.UpgradeType.SPEED), 3) / 3.0;
         speed += Math.min(this.upgradeManager.getLevel(ItemMachineUpgrade.UpgradeType.OVERDRIVE), 3);
         pow -= Math.min(this.upgradeManager.getLevel(ItemMachineUpgrade.UpgradeType.POWER), 3) * 0.25;
         pow += Math.min(this.upgradeManager.getLevel(ItemMachineUpgrade.UpgradeType.SPEED), 3) * 1.0;
         pow += Math.min(this.upgradeManager.getLevel(ItemMachineUpgrade.UpgradeType.OVERDRIVE), 3) * 10.0 / 3.0;
         boolean markDirty = false;

         for (int ix = 0; ix < 4; ix++) {
            this.chemplantModule[ix].update(speed * 2.0, pow * 2.0, this.canCool(), this.slots[4 + ix * 7]);
            this.didProcess[ix] = this.chemplantModule[ix].didProcess;
            markDirty |= this.chemplantModule[ix].markDirty;
            if (this.chemplantModule[ix].didProcess) {
               this.water.setFill(this.water.getFill() - 100);
               this.lps.setFill(this.lps.getFill() + 100);
            }
         }

         for (FluidTank in : this.inputTanks) {
            if (in.getTankType() != Fluids.NONE) {
               for (FluidTank out : this.outputTanks) {
                  if (out.getTankType() != Fluids.NONE && out.getTankType() == in.getTankType() && out.getPressure() == in.getPressure()) {
                     int toMove = BobMathUtil.min(in.getMaxFill() - in.getFill(), out.getFill(), 50);
                     if (toMove > 0) {
                        in.setFill(in.getFill() + toMove);
                        out.setFill(out.getFill() - toMove);
                     }
                  }
               }
            }
         }

         if (markDirty) {
            this.markDirty();
         }

         this.networkPackNT(100);
      } else {
         this.prevAnim = this.anim;
         boolean didSomething = this.didProcess[0] || this.didProcess[1] || this.didProcess[2] || this.didProcess[3];
         if (didSomething) {
            this.anim++;
         }

         if (this.worldObj.getTotalWorldTime() % 20L == 0L) {
            this.frame = !this.worldObj.getBlock(this.xCoord, this.yCoord + 3, this.zCoord).isAir(this.worldObj, this.xCoord, this.yCoord + 3, this.zCoord);
         }

         if (didSomething && MainRegistry.proxy.me().getDistance(this.xCoord, this.yCoord, this.zCoord) < 50.0) {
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
   }

   @Override
   public AudioWrapper createAudioLoop() {
      return MainRegistry.proxy.getLoopedSound("hbm:block.chemicalPlant", this.xCoord, this.yCoord, this.zCoord, 1.0F, 15.0F, 1.0F, 20);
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

   public boolean canCool() {
      return this.water.getFill() >= 100 && this.lps.getFill() <= this.lps.getMaxFill() - 100;
   }

   public TilePort.PortDef getCoolantPort() {
      if (this.coolantPort == null) {
         ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10);
         ForgeDirection rot = dir.getRotation(ForgeDirection.UP);
         this.coolantPort = TilePort.PortDef.combine(
            TilePort.PortDef.make(this.xCoord + rot.offsetX + dir.offsetX * 2, this.yCoord, this.zCoord + rot.offsetZ + dir.offsetZ * 2, dir),
            TilePort.PortDef.make(this.xCoord - rot.offsetX + dir.offsetX * 2, this.yCoord, this.zCoord - rot.offsetZ + dir.offsetZ * 2, dir),
            TilePort.PortDef.make(this.xCoord + rot.offsetX - dir.offsetX * 2, this.yCoord, this.zCoord + rot.offsetZ - dir.offsetZ * 2, dir.getOpposite()),
            TilePort.PortDef.make(this.xCoord - rot.offsetX - dir.offsetX * 2, this.yCoord, this.zCoord - rot.offsetZ - dir.offsetZ * 2, dir.getOpposite())
         );
      }

      return this.coolantPort;
   }

   public TilePort.PortDef[] getFluidPorts() {
      if (this.fluidPorts == null) {
         ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10);
         ForgeDirection rot = dir.getRotation(ForgeDirection.UP);
         this.fluidPorts = new TilePort.PortDef[]{
            TilePort.PortDef.make(this.xCoord + dir.offsetX + rot.offsetX * 2, this.yCoord, this.zCoord + dir.offsetZ + rot.offsetZ * 2, rot),
            TilePort.PortDef.make(this.xCoord - dir.offsetX + rot.offsetX * 2, this.yCoord, this.zCoord - dir.offsetZ + rot.offsetZ * 2, rot),
            TilePort.PortDef.make(this.xCoord + dir.offsetX - rot.offsetX * 2, this.yCoord, this.zCoord + dir.offsetZ - rot.offsetZ * 2, rot.getOpposite()),
            TilePort.PortDef.make(this.xCoord - dir.offsetX - rot.offsetX * 2, this.yCoord, this.zCoord - dir.offsetZ - rot.offsetZ * 2, rot.getOpposite()),
            TilePort.PortDef.make(this.xCoord + 2, this.yCoord, this.zCoord + 0, Library.POS_X),
            TilePort.PortDef.make(this.xCoord + 2, this.yCoord, this.zCoord + 2, Library.POS_X, Library.POS_Z),
            TilePort.PortDef.make(this.xCoord + 0, this.yCoord, this.zCoord + 2, Library.POS_Z),
            TilePort.PortDef.make(this.xCoord - 2, this.yCoord, this.zCoord + 2, Library.NEG_X, Library.POS_Z),
            TilePort.PortDef.make(this.xCoord - 2, this.yCoord, this.zCoord + 0, Library.NEG_X),
            TilePort.PortDef.make(this.xCoord - 2, this.yCoord, this.zCoord - 2, Library.NEG_X, Library.NEG_Z),
            TilePort.PortDef.make(this.xCoord + 0, this.yCoord, this.zCoord - 2, Library.NEG_Z),
            TilePort.PortDef.make(this.xCoord + 2, this.yCoord, this.zCoord - 2, Library.POS_X, Library.NEG_Z),
            TilePort.PortDef.make(
               this.xCoord + dir.offsetX * 2 + rot.offsetX * 2, this.yCoord + 3, this.zCoord + dir.offsetZ * 2 + rot.offsetZ * 2, Library.POS_Y
            ),
            TilePort.PortDef.make(
               this.xCoord + dir.offsetX * 1 + rot.offsetX * 2, this.yCoord + 3, this.zCoord + dir.offsetZ * 1 + rot.offsetZ * 2, Library.POS_Y
            ),
            TilePort.PortDef.make(
               this.xCoord + dir.offsetX * 0 + rot.offsetX * 2, this.yCoord + 3, this.zCoord + dir.offsetZ * 0 + rot.offsetZ * 2, Library.POS_Y
            ),
            TilePort.PortDef.make(
               this.xCoord - dir.offsetX * 1 + rot.offsetX * 2, this.yCoord + 3, this.zCoord - dir.offsetZ * 1 + rot.offsetZ * 2, Library.POS_Y
            ),
            TilePort.PortDef.make(
               this.xCoord - dir.offsetX * 2 + rot.offsetX * 2, this.yCoord + 3, this.zCoord - dir.offsetZ * 2 + rot.offsetZ * 2, Library.POS_Y
            ),
            TilePort.PortDef.make(
               this.xCoord + dir.offsetX * 2 - rot.offsetX * 2, this.yCoord + 3, this.zCoord + dir.offsetZ * 2 - rot.offsetZ * 2, Library.POS_Y
            ),
            TilePort.PortDef.make(
               this.xCoord + dir.offsetX * 1 - rot.offsetX * 2, this.yCoord + 3, this.zCoord + dir.offsetZ * 1 - rot.offsetZ * 2, Library.POS_Y
            ),
            TilePort.PortDef.make(
               this.xCoord + dir.offsetX * 0 - rot.offsetX * 2, this.yCoord + 3, this.zCoord + dir.offsetZ * 0 - rot.offsetZ * 2, Library.POS_Y
            ),
            TilePort.PortDef.make(
               this.xCoord - dir.offsetX * 1 - rot.offsetX * 2, this.yCoord + 3, this.zCoord - dir.offsetZ * 1 - rot.offsetZ * 2, Library.POS_Y
            ),
            TilePort.PortDef.make(
               this.xCoord - dir.offsetX * 2 - rot.offsetX * 2, this.yCoord + 3, this.zCoord - dir.offsetZ * 2 - rot.offsetZ * 2, Library.POS_Y
            ),
            TilePort.PortDef.make(this.xCoord + dir.offsetX + rot.offsetX * 3, this.yCoord, this.zCoord + dir.offsetZ + rot.offsetZ * 3, rot),
            TilePort.PortDef.make(this.xCoord - dir.offsetX + rot.offsetX * 3, this.yCoord, this.zCoord - dir.offsetZ + rot.offsetZ * 3, rot),
            TilePort.PortDef.make(this.xCoord + dir.offsetX - rot.offsetX * 3, this.yCoord, this.zCoord + dir.offsetZ - rot.offsetZ * 3, rot.getOpposite()),
            TilePort.PortDef.make(this.xCoord - dir.offsetX - rot.offsetX * 3, this.yCoord, this.zCoord - dir.offsetZ - rot.offsetZ * 3, rot.getOpposite())
         };
      }

      return this.fluidPorts;
   }

   public DirPos[] getIOPos() {
      ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10);
      ForgeDirection rot = dir.getRotation(ForgeDirection.UP);
      return new DirPos[]{
         new DirPos(this.xCoord + dir.offsetX + rot.offsetX * 3, this.yCoord, this.zCoord + dir.offsetZ + rot.offsetZ * 3, rot),
         new DirPos(this.xCoord - dir.offsetX + rot.offsetX * 3, this.yCoord, this.zCoord - dir.offsetZ + rot.offsetZ * 3, rot),
         new DirPos(this.xCoord + dir.offsetX - rot.offsetX * 3, this.yCoord, this.zCoord + dir.offsetZ - rot.offsetZ * 3, rot.getOpposite()),
         new DirPos(this.xCoord - dir.offsetX - rot.offsetX * 3, this.yCoord, this.zCoord - dir.offsetZ - rot.offsetZ * 3, rot.getOpposite())
      };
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

      this.water.serialize(buf);
      this.lps.serialize(buf);
      buf.writeLong(this.power);
      buf.writeLong(this.maxPower);

      for (boolean b : this.didProcess) {
         buf.writeBoolean(b);
      }

      for (int i = 0; i < 4; i++) {
         this.chemplantModule[i].serialize(buf);
      }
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

      this.water.deserialize(buf);
      this.lps.deserialize(buf);
      this.power = buf.readLong();
      this.maxPower = buf.readLong();

      for (int i = 0; i < 4; i++) {
         this.didProcess[i] = buf.readBoolean();
      }

      for (int i = 0; i < 4; i++) {
         this.chemplantModule[i].deserialize(buf);
      }
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);

      for (int i = 0; i < this.inputTanks.length; i++) {
         this.inputTanks[i].readFromNBT(nbt, "i" + i);
      }

      for (int i = 0; i < this.outputTanks.length; i++) {
         this.outputTanks[i].readFromNBT(nbt, "o" + i);
      }

      this.water.readFromNBT(nbt, "w");
      this.lps.readFromNBT(nbt, "s");
      this.power = nbt.getLong("power");
      this.maxPower = nbt.getLong("maxPower");

      for (int i = 0; i < 4; i++) {
         this.chemplantModule[i].readFromNBT(nbt);
      }
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);

      for (int i = 0; i < this.inputTanks.length; i++) {
         this.inputTanks[i].writeToNBT(nbt, "i" + i);
      }

      for (int i = 0; i < this.outputTanks.length; i++) {
         this.outputTanks[i].writeToNBT(nbt, "o" + i);
      }

      this.water.writeToNBT(nbt, "w");
      this.lps.writeToNBT(nbt, "s");
      nbt.setLong("power", this.power);
      nbt.setLong("maxPower", this.maxPower);

      for (int i = 0; i < 4; i++) {
         this.chemplantModule[i].writeToNBT(nbt);
      }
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
      return this.allTanks;
   }

   @Override
   public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new ContainerMachineChemicalFactory(player.inventory, this);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUIMachineChemicalFactory(player.inventory, this);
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
         if (index >= 0 && index < 4) {
            this.chemplantModule[index].setRecipe(selection, false);
            this.markChanged();
         }
      }
   }

   public AxisAlignedBB getRenderBoundingBox() {
      if (this.bb == null) {
         this.bb = AxisAlignedBB.getBoundingBox(this.xCoord - 2, this.yCoord, this.zCoord - 2, this.xCoord + 3, this.yCoord + 3, this.zCoord + 3);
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
      info.add(IUpgradeInfoProvider.getStandardLabel(ModBlocks.machine_chemical_factory));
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
   public Object getDelegateForPosition(int x, int y, int z) {
      ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10);
      ForgeDirection rot = dir.getRotation(ForgeDirection.UP);
      if (this.coolantLine == null) {
         this.coolantLine = new DirPos[]{
            new DirPos(this.xCoord + rot.offsetX + dir.offsetX * 2, this.yCoord, this.zCoord + rot.offsetZ + dir.offsetZ * 2, dir),
            new DirPos(this.xCoord - rot.offsetX + dir.offsetX * 2, this.yCoord, this.zCoord - rot.offsetZ + dir.offsetZ * 2, dir),
            new DirPos(this.xCoord + rot.offsetX - dir.offsetX * 2, this.yCoord, this.zCoord + rot.offsetZ - dir.offsetZ * 2, dir.getOpposite()),
            new DirPos(this.xCoord - rot.offsetX - dir.offsetX * 2, this.yCoord, this.zCoord - rot.offsetZ - dir.offsetZ * 2, dir.getOpposite())
         };
      }

      for (DirPos pos : this.coolantLine) {
         if (pos.compare(x, y, z)) {
            return this.delegate;
         }
      }

      return null;
   }

   @Override
   public String[] getFunctionInfo() {
      return new String[]{
         "VAL:progress1",
         "VAL:progress2",
         "VAL:progress3",
         "VAL:progress4",
         "VAL:recipe1",
         "VAL:recipe2",
         "VAL:recipe3",
         "VAL:recipe4",
         "VAL:anyactive",
         "VAL:active1",
         "VAL:active2",
         "VAL:active3",
         "VAL:active4"
      };
   }

   @Override
   public String provideRORValue(String name) {
      if (!"VAL:anyactive".equals(name)) {
         for (int i = 0; i < 4; i++) {
            if (("VAL:progress" + (i + 1)).equals(name)) {
               return "" + (int)Math.round(this.chemplantModule[i].progress * 100.0);
            }

            if (("VAL:recipe" + (i + 1)).equals(name)) {
               return this.chemplantModule[i].getRecipeName();
            }

            if (("VAL:active" + (i + 1)).equals(name)) {
               return "" + (this.didProcess[i] ? 1 : 0);
            }
         }

         return null;
      } else {
         return "" + (!this.didProcess[0] && !this.didProcess[1] && !this.didProcess[2] && !this.didProcess[3] ? 0 : 1);
      }
   }

   public class DelegateChemicalFactoy implements IEnergyReceiverMK2, IFluidStandardTransceiverMK2 {
      @Override
      public long getPower() {
         return TileEntityMachineChemicalFactory.this.getPower();
      }

      @Override
      public void setPower(long power) {
         TileEntityMachineChemicalFactory.this.setPower(power);
      }

      @Override
      public long getMaxPower() {
         return TileEntityMachineChemicalFactory.this.getMaxPower();
      }

      @Override
      public boolean isLoaded() {
         return TileEntityMachineChemicalFactory.this.isLoaded();
      }

      @Override
      public FluidTank[] getReceivingTanks() {
         return new FluidTank[]{TileEntityMachineChemicalFactory.this.water};
      }

      @Override
      public FluidTank[] getSendingTanks() {
         return new FluidTank[]{TileEntityMachineChemicalFactory.this.lps};
      }

      @Override
      public FluidTank[] getAllTanks() {
         return TileEntityMachineChemicalFactory.this.getAllTanks();
      }
   }
}

package com.hbm.tileentity.machine;

import api.hbm.energymk2.IEnergyReceiverMK2;
import api.hbm.fluidmk2.IFluidStandardTransceiverMK2;
import api.hbm.redstoneoverradio.IRORValueProvider;
import com.hbm.blocks.ModBlocks;
import com.hbm.interfaces.IControlReceiver;
import com.hbm.interfaces.NotableComments;
import com.hbm.inventory.UpgradeManagerNT;
import com.hbm.inventory.container.ContainerMachineAssemblyFactory;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.inventory.gui.GUIMachineAssemblyFactory;
import com.hbm.inventory.recipes.loader.GenericRecipe;
import com.hbm.items.ModItems;
import com.hbm.items.machine.ItemMachineUpgrade;
import com.hbm.lib.Library;
import com.hbm.main.MainRegistry;
import com.hbm.module.machine.ModuleMachineAssembler;
import com.hbm.sound.AudioWrapper;
import com.hbm.tileentity.IConditionalInvAccess;
import com.hbm.tileentity.IGUIProvider;
import com.hbm.tileentity.IUpgradeInfoProvider;
import com.hbm.tileentity.TileEntityMachineBase;
import com.hbm.tileentity.TileEntityProxyDyn;
import com.hbm.tileentity.TilePort;
import com.hbm.tileentity.TilePortShapes;
import com.hbm.util.BobMathUtil;
import com.hbm.util.fauxpointtwelve.DirPos;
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
import net.minecraftforge.common.util.ForgeDirection;

@NotableComments
public class TileEntityMachineAssemblyFactory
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
   private AudioWrapper audio;
   public TileEntityMachineAssemblyFactory.TragicYuri[] animations;
   public ModuleMachineAssembler[] assemblerModule;
   public UpgradeManagerNT upgradeManager = new UpgradeManagerNT(this);
   protected TileEntityMachineAssemblyFactory.DelegateAssemblyFactoy delegate = new TileEntityMachineAssemblyFactory.DelegateAssemblyFactoy();
   protected TilePort.PortDef[] powerPorts;
   protected TilePort.PortDef coolantPort;
   protected TilePort.PortDef[] fluidPorts;
   AxisAlignedBB bb = null;
   public DirPos[] coolantLine;

   public TileEntityMachineAssemblyFactory() {
      super(60);
      this.animations = new TileEntityMachineAssemblyFactory.TragicYuri[2];

      for (int i = 0; i < this.animations.length; i++) {
         this.animations[i] = new TileEntityMachineAssemblyFactory.TragicYuri(i);
      }

      this.inputTanks = new FluidTank[4];
      this.outputTanks = new FluidTank[4];

      for (int i = 0; i < 4; i++) {
         this.inputTanks[i] = new FluidTank(Fluids.NONE, 4000);
         this.outputTanks[i] = new FluidTank(Fluids.NONE, 4000);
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
      this.assemblerModule = new ModuleMachineAssembler[4];

      for (int i = 0; i < 4; i++) {
         this.assemblerModule[i] = new ModuleMachineAssembler(i, this, this.slots)
            .itemInput(5 + i * 14)
            .itemOutput(17 + i * 14)
            .fluidInput(this.inputTanks[i])
            .fluidOutput(this.outputTanks[i]);
      }
   }

   public TilePort.PortDef[] getPowerPorts() {
      if (this.powerPorts == null) {
         this.powerPorts = TilePortShapes.purex(this.xCoord, this.yCoord, this.zCoord);
      }

      return this.powerPorts;
   }

   @Override
   public boolean canExtractItem(int i, ItemStack itemStack, int j) {
      for (int k = 0; k < 4; k++) {
         if (i == 17 + k * 14) {
            return true;
         }
      }

      for (int kx = 0; kx < 4; kx++) {
         if (this.assemblerModule[kx].isSlotClogged(i)) {
            return true;
         }
      }

      return false;
   }

   @Override
   public boolean isItemValidForSlot(int slot, ItemStack stack) {
      if (slot == 0) {
         return true;
      } else {
         for (int i = 0; i < 4; i++) {
            if (slot == 4 + i * 14 && stack.getItem() == ModItems.blueprints) {
               return true;
            }
         }

         if (slot >= 1 && slot <= 3 && stack.getItem() instanceof ItemMachineUpgrade) {
            return true;
         } else {
            for (int ix = 0; ix < 4; ix++) {
               if (this.assemblerModule[ix].isItemValid(slot, stack)) {
                  return true;
               }
            }

            return false;
         }
      }
   }

   @Override
   public int[] getAccessibleSlotsFromSide(int side) {
      return new int[]{
         5,
         6,
         7,
         8,
         9,
         10,
         11,
         12,
         13,
         14,
         15,
         16,
         17,
         19,
         20,
         21,
         22,
         23,
         24,
         25,
         26,
         27,
         28,
         29,
         30,
         31,
         33,
         34,
         35,
         36,
         37,
         38,
         39,
         40,
         41,
         42,
         43,
         44,
         45,
         47,
         48,
         49,
         50,
         51,
         52,
         53,
         54,
         55,
         56,
         57,
         58,
         59
      };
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
            return new int[]{
               5 + i * 14,
               6 + i * 14,
               7 + i * 14,
               8 + i * 14,
               9 + i * 14,
               10 + i * 14,
               11 + i * 14,
               12 + i * 14,
               13 + i * 14,
               14 + i * 14,
               15 + i * 14,
               16 + i * 14,
               17,
               31,
               45,
               59
            };
         }
      }

      return this.getAccessibleSlotsFromSide(side);
   }

   @Override
   public String getName() {
      return "container.machineAssemblyFactory";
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
            GenericRecipe recipe = this.assemblerModule[i].getRecipe();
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
            this.assemblerModule[ix].update(speed * 2.0, pow * 2.0, this.canCool(), this.slots[4 + ix * 14]);
            this.didProcess[ix] = this.assemblerModule[ix].didProcess;
            markDirty |= this.assemblerModule[ix].markDirty;
            if (this.assemblerModule[ix].didProcess) {
               this.water.setFill(this.water.getFill() - 100);
               this.lps.setFill(this.lps.getFill() + 100);
            }
         }

         if (markDirty) {
            this.markDirty();
         }

         this.networkPackNT(100);
      } else {
         if ((this.didProcess[0] || this.didProcess[1] || this.didProcess[2] || this.didProcess[3])
            && MainRegistry.proxy.me().getDistance(this.xCoord, this.yCoord, this.zCoord) < 50.0) {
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

         for (TileEntityMachineAssemblyFactory.TragicYuri animation : this.animations) {
            animation.update(this.didProcess[0] || this.didProcess[1] || this.didProcess[2] || this.didProcess[3]);
         }

         if (this.worldObj.getTotalWorldTime() % 20L == 0L) {
            this.frame = !this.worldObj.getBlock(this.xCoord, this.yCoord + 3, this.zCoord).isAir(this.worldObj, this.xCoord, this.yCoord + 3, this.zCoord);
         }
      }
   }

   @Override
   public AudioWrapper createAudioLoop() {
      return MainRegistry.proxy.getLoopedSound("hbm:block.motor", this.xCoord, this.yCoord, this.zCoord, 0.5F, 15.0F, 0.75F, 20);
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
            TilePort.PortDef.make(this.xCoord + 2, this.yCoord, this.zCoord - 2, Library.POS_X, Library.NEG_Z)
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
         this.assemblerModule[i].serialize(buf);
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
         this.assemblerModule[i].deserialize(buf);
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
         this.assemblerModule[i].readFromNBT(nbt);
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
         this.assemblerModule[i].writeToNBT(nbt);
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
      return new ContainerMachineAssemblyFactory(player.inventory, this);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUIMachineAssemblyFactory(player.inventory, this);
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
            this.assemblerModule[index].setRecipe(selection, false);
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
      info.add(IUpgradeInfoProvider.getStandardLabel(ModBlocks.machine_assembly_factory));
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
               return "" + (int)Math.round(this.assemblerModule[i].progress * 100.0);
            }

            if (("VAL:recipe" + (i + 1)).equals(name)) {
               return this.assemblerModule[i].getRecipeName();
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

   public static enum ArmState {
      REPOSITION,
      EXTEND,
      CUT,
      RETRACT,
      RETIRE,
      WAIT;
   }

   public class DelegateAssemblyFactoy implements IEnergyReceiverMK2, IFluidStandardTransceiverMK2 {
      @Override
      public long getPower() {
         return TileEntityMachineAssemblyFactory.this.getPower();
      }

      @Override
      public void setPower(long power) {
         TileEntityMachineAssemblyFactory.this.setPower(power);
      }

      @Override
      public long getMaxPower() {
         return TileEntityMachineAssemblyFactory.this.getMaxPower();
      }

      @Override
      public boolean isLoaded() {
         return TileEntityMachineAssemblyFactory.this.isLoaded();
      }

      @Override
      public FluidTank[] getReceivingTanks() {
         return new FluidTank[]{TileEntityMachineAssemblyFactory.this.water};
      }

      @Override
      public FluidTank[] getSendingTanks() {
         return new FluidTank[]{TileEntityMachineAssemblyFactory.this.lps};
      }

      @Override
      public FluidTank[] getAllTanks() {
         return TileEntityMachineAssemblyFactory.this.getAllTanks();
      }
   }

   public class TragicYuri {
      public TileEntityMachineAssemblyFactory.TragicYuri.AssemblerArm striker;
      public TileEntityMachineAssemblyFactory.TragicYuri.AssemblerArm saw;
      Random rand = new Random();
      TileEntityMachineAssemblyFactory.YuriState state = TileEntityMachineAssemblyFactory.YuriState.WORKING;
      double slider = 0.0;
      double prevSlider = 0.0;
      boolean direction = false;
      int timeUntilReposition;

      public TragicYuri(int group) {
         this.striker = new TileEntityMachineAssemblyFactory.TragicYuri.AssemblerArm(group == 0 ? 0 : 3);
         this.saw = new TileEntityMachineAssemblyFactory.TragicYuri.AssemblerArm(group == 0 ? 1 : 2).yepThatsASaw();
         this.timeUntilReposition = 140 + this.rand.nextInt(161);
      }

      public void update(boolean working) {
         this.prevSlider = this.slider;
         if (TileEntityMachineAssemblyFactory.this.didProcess[this.striker.recipeIndex]
            || TileEntityMachineAssemblyFactory.this.didProcess[this.saw.recipeIndex]) {
            switch (this.state) {
               case WORKING:
                  this.timeUntilReposition--;
                  if (this.timeUntilReposition <= 0) {
                     this.state = TileEntityMachineAssemblyFactory.YuriState.RETIRING;
                  }
                  break;
               case RETIRING:
                  if (this.striker.state == TileEntityMachineAssemblyFactory.ArmState.WAIT && this.saw.state == TileEntityMachineAssemblyFactory.ArmState.WAIT) {
                     this.state = TileEntityMachineAssemblyFactory.YuriState.SLIDING;
                     this.direction = !this.direction;
                     if (!TileEntityMachineAssemblyFactory.this.muffled) {
                        MainRegistry.proxy
                           .playSoundClient(
                              TileEntityMachineAssemblyFactory.this.xCoord,
                              TileEntityMachineAssemblyFactory.this.yCoord,
                              TileEntityMachineAssemblyFactory.this.zCoord,
                              "hbm:block.assemblerStart",
                              TileEntityMachineAssemblyFactory.this.getVolume(0.25F),
                              1.25F + TileEntityMachineAssemblyFactory.this.worldObj.rand.nextFloat() * 0.25F
                           );
                     }
                  }
                  break;
               case SLIDING:
                  double sliderSpeed = 0.1;
                  if (this.direction) {
                     this.slider += sliderSpeed;
                     if (this.slider >= 1.0) {
                        this.slider = 1.0;
                        this.state = TileEntityMachineAssemblyFactory.YuriState.WORKING;
                     }
                  } else {
                     this.slider -= sliderSpeed;
                     if (this.slider <= 0.0) {
                        this.slider = 0.0;
                        this.state = TileEntityMachineAssemblyFactory.YuriState.WORKING;
                     }
                  }

                  if (this.state == TileEntityMachineAssemblyFactory.YuriState.WORKING) {
                     this.timeUntilReposition = 140 + this.rand.nextInt(161);
                  }
            }
         }

         this.striker.updateArm();
         this.saw.updateArm();
      }

      public double getSlider(float interp) {
         return this.prevSlider + (this.slider - this.prevSlider) * interp;
      }

      public class AssemblerArm {
         public double[] angles = new double[4];
         public double[] prevAngles = new double[4];
         public double[] targetAngles = new double[4];
         public double[] speed = new double[4];
         public double sawAngle;
         public double prevSawAngle;
         public int recipeIndex;
         TileEntityMachineAssemblyFactory.ArmState state = TileEntityMachineAssemblyFactory.ArmState.REPOSITION;
         int actionDelay = 0;
         boolean saw = false;

         public AssemblerArm(int index) {
            this.recipeIndex = index;
            this.resetSpeed();
            this.chooseNewArmPoistion();
         }

         public TileEntityMachineAssemblyFactory.TragicYuri.AssemblerArm yepThatsASaw() {
            this.saw = true;
            this.chooseNewArmPoistion();
            return this;
         }

         private void resetSpeed() {
            this.speed[0] = 15.0;
            this.speed[1] = 15.0;
            this.speed[2] = 15.0;
            this.speed[3] = this.saw ? 0.125 : 0.5;
         }

         public void updateArm() {
            this.resetSpeed();

            for (int i = 0; i < this.angles.length; i++) {
               this.prevAngles[i] = this.angles[i];
            }

            this.prevSawAngle = this.sawAngle;
            int serviceIndex = this.recipeIndex;
            if (TragicYuri.this.slider > 0.5) {
               serviceIndex += serviceIndex % 2 == 0 ? 1 : -1;
            }

            if (!TileEntityMachineAssemblyFactory.this.didProcess[serviceIndex]) {
               this.state = TileEntityMachineAssemblyFactory.ArmState.RETIRE;
            }

            if (this.state == TileEntityMachineAssemblyFactory.ArmState.CUT || this.state == TileEntityMachineAssemblyFactory.ArmState.EXTEND) {
               this.sawAngle += 45.0;
            }

            if (this.actionDelay > 0) {
               this.actionDelay--;
            } else {
               switch (this.state) {
                  case REPOSITION:
                     if (this.move()) {
                        this.actionDelay = 2;
                        this.state = TileEntityMachineAssemblyFactory.ArmState.EXTEND;
                        this.targetAngles[3] = this.saw ? -0.375 : -0.75;
                     }
                     break;
                  case EXTEND:
                     if (this.move()) {
                        if (this.saw) {
                           this.state = TileEntityMachineAssemblyFactory.ArmState.CUT;
                           this.targetAngles[2] = -this.targetAngles[2];
                           if (!TileEntityMachineAssemblyFactory.this.muffled) {
                              MainRegistry.proxy
                                 .playSoundClient(
                                    TileEntityMachineAssemblyFactory.this.xCoord,
                                    TileEntityMachineAssemblyFactory.this.yCoord,
                                    TileEntityMachineAssemblyFactory.this.zCoord,
                                    "hbm:block.assemblerCut",
                                    TileEntityMachineAssemblyFactory.this.getVolume(0.5F),
                                    1.0F + TragicYuri.this.rand.nextFloat() * 0.25F
                                 );
                           }
                        } else {
                           this.state = TileEntityMachineAssemblyFactory.ArmState.RETRACT;
                           this.targetAngles[3] = 0.0;
                           if (!TileEntityMachineAssemblyFactory.this.muffled) {
                              MainRegistry.proxy
                                 .playSoundClient(
                                    TileEntityMachineAssemblyFactory.this.xCoord,
                                    TileEntityMachineAssemblyFactory.this.yCoord,
                                    TileEntityMachineAssemblyFactory.this.zCoord,
                                    "hbm:block.assemblerStrike",
                                    TileEntityMachineAssemblyFactory.this.getVolume(0.5F),
                                    1.0F
                                 );
                           }
                        }
                     }
                     break;
                  case CUT:
                     this.speed[2] = Math.abs(this.targetAngles[2] / 20.0);
                     if (this.move()) {
                        this.state = TileEntityMachineAssemblyFactory.ArmState.RETRACT;
                        this.targetAngles[3] = 0.0;
                     }
                     break;
                  case RETRACT:
                     if (this.move()) {
                        this.actionDelay = 2 + TragicYuri.this.rand.nextInt(5);
                        this.chooseNewArmPoistion();
                        this.state = TragicYuri.this.state == TileEntityMachineAssemblyFactory.YuriState.RETIRING
                           ? TileEntityMachineAssemblyFactory.ArmState.RETIRE
                           : TileEntityMachineAssemblyFactory.ArmState.REPOSITION;
                     }
                     break;
                  case RETIRE:
                     this.targetAngles[0] = 0.0;
                     this.targetAngles[1] = 0.0;
                     this.targetAngles[2] = 0.0;
                     this.targetAngles[3] = 0.0;
                     if (this.move()) {
                        this.actionDelay = 2 + TragicYuri.this.rand.nextInt(5);
                        this.chooseNewArmPoistion();
                        this.state = TileEntityMachineAssemblyFactory.ArmState.WAIT;
                     }
                     break;
                  case WAIT:
                     if (TragicYuri.this.state == TileEntityMachineAssemblyFactory.YuriState.WORKING) {
                        this.state = TileEntityMachineAssemblyFactory.ArmState.REPOSITION;
                     }
               }
            }
         }

         public void chooseNewArmPoistion() {
            double[][] pos = !this.saw
               ? new double[][]{{10.0, 10.0, -10.0}, {15.0, 15.0, -15.0}, {25.0, 10.0, -15.0}, {30.0, 0.0, -10.0}, {-10.0, 10.0, 0.0}, {-20.0, 30.0, -15.0}}
               : new double[][]{{-15.0, 15.0, -10.0}, {-15.0, 15.0, -15.0}, {-15.0, 15.0, 10.0}, {-15.0, 15.0, 15.0}, {-15.0, 15.0, 2.0}, {-15.0, 15.0, -2.0}};
            int chosen = TragicYuri.this.rand.nextInt(pos.length);
            this.targetAngles[0] = pos[chosen][0];
            this.targetAngles[1] = pos[chosen][1];
            this.targetAngles[2] = pos[chosen][2];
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
               BobMathUtil.interp(this.prevAngles[3], this.angles[3], interp),
               BobMathUtil.interp(this.prevSawAngle, this.sawAngle, interp)
            };
         }
      }
   }

   public static enum YuriState {
      WORKING,
      RETIRING,
      SLIDING;
   }
}

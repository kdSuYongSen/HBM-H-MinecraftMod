package com.hbm.tileentity.machine;

import api.hbm.energymk2.IBatteryItem;
import api.hbm.energymk2.IEnergyReceiverMK2;
import api.hbm.fluidmk2.IFluidStandardReceiverMK2;
import com.hbm.blocks.ModBlocks;
import com.hbm.extprop.HbmPlayerProps;
import com.hbm.inventory.UpgradeManagerNT;
import com.hbm.inventory.container.ContainerCrystallizer;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.inventory.gui.GUICrystallizer;
import com.hbm.inventory.recipes.CrystallizerRecipes;
import com.hbm.items.machine.ItemMachineUpgrade;
import com.hbm.lib.Library;
import com.hbm.main.MainRegistry;
import com.hbm.sound.AudioWrapper;
import com.hbm.tileentity.IFluidCopiable;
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
import net.minecraftforge.common.util.ForgeDirection;

public class TileEntityMachineCrystallizer
   extends TileEntityMachineBase
   implements IEnergyReceiverMK2,
   IFluidStandardReceiverMK2,
   IGUIProvider,
   IUpgradeInfoProvider,
   IFluidCopiable {
   public long power;
   public static final long maxPower = 1000000L;
   public static final int demand = 1000;
   public short progress;
   public short duration = 600;
   public boolean isOn;
   public float angle;
   public float prevAngle;
   private AudioWrapper audio;
   public FluidTank tank;
   public UpgradeManagerNT upgradeManager = new UpgradeManagerNT(this);
   protected TilePort.PortDef[] cachedPorts;
   AxisAlignedBB bb = null;

   public TileEntityMachineCrystallizer() {
      super(8);
      this.tank = new FluidTank(Fluids.PEROXIDE, 8000);
   }

   public TilePort.PortDef[] getPorts() {
      if (this.cachedPorts == null) {
         this.cachedPorts = TilePortShapes.refinery(this.xCoord, this.yCoord, this.zCoord);
      }

      return this.cachedPorts;
   }

   @Override
   public String getName() {
      return "container.crystallizer";
   }

   @Override
   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         this.setupAllPorts(this.getPorts());
         this.updatePortPIFIFO();
         this.isOn = false;
         this.power = Library.chargeTEFromItems(this.slots, 1, this.power, 1000000L);
         this.tank.setType(7, this.slots);
         this.tank.loadTank(3, 4, this.slots);
         this.upgradeManager.checkSlots(this.slots, 5, 6);

         for (int i = 0; i < this.getCycleCount(); i++) {
            if (this.canProcess()) {
               this.progress++;
               this.power = this.power - this.getPowerRequired();
               this.isOn = true;
               if (this.progress > this.getDuration()) {
                  this.progress = 0;
                  this.processItem();
                  this.markDirty();
               }
            } else {
               this.progress = 0;
            }
         }

         this.networkPackNT(25);
      } else {
         this.prevAngle = this.angle;
         if (this.isOn) {
            this.angle = this.angle + 5.0F * this.getCycleCount();
            if (this.angle >= 360.0F) {
               this.angle -= 360.0F;
               this.prevAngle -= 360.0F;
            }

            if (this.worldObj.rand.nextInt(20) == 0 && MainRegistry.proxy.me().getDistance(this.xCoord + 0.5, this.yCoord + 6, this.zCoord + 0.5) < 50.0) {
               this.worldObj
                  .spawnParticle(
                     "cloud", this.xCoord + this.worldObj.rand.nextDouble(), this.yCoord + 6.5, this.zCoord + this.worldObj.rand.nextDouble(), 0.0, 0.1, 0.0
                  );
            }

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

      ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10);
      ForgeDirection rot = dir.getRotation(ForgeDirection.UP);

      for (EntityPlayer player : this.worldObj
         .getEntitiesWithinAABB(
            EntityPlayer.class,
            AxisAlignedBB.getBoundingBox(this.xCoord + 0.25, this.yCoord + 1, this.zCoord + 0.25, this.xCoord + 0.75, this.yCoord + 6, this.zCoord + 0.75)
               .offset(rot.offsetX * 1.5, 0.0, rot.offsetZ * 1.5)
         )) {
         HbmPlayerProps props = HbmPlayerProps.getData(player);
         props.isOnLadder = true;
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
      buf.writeShort(this.progress);
      buf.writeShort(this.getDuration());
      buf.writeLong(this.power);
      buf.writeBoolean(this.isOn);
      this.tank.serialize(buf);
   }

   @Override
   public void deserialize(ByteBuf buf) {
      super.deserialize(buf);
      this.progress = buf.readShort();
      this.duration = buf.readShort();
      this.power = buf.readLong();
      this.isOn = buf.readBoolean();
      this.tank.deserialize(buf);
   }

   private void processItem() {
      CrystallizerRecipes.CrystallizerRecipe result = CrystallizerRecipes.getOutput(this.slots[0], this.tank.getTankType());
      if (result != null) {
         ItemStack stack = result.output.copy();
         if (this.slots[2] == null) {
            this.slots[2] = stack;
         } else if (this.slots[2].stackSize + stack.stackSize <= this.slots[2].getMaxStackSize()) {
            this.slots[2].stackSize = this.slots[2].stackSize + stack.stackSize;
         }

         this.tank.setFill(this.tank.getFill() - this.getRequiredAcid(result.acidAmount));
         float freeChance = this.getFreeChance(result);
         if (freeChance == 0.0F || freeChance < this.worldObj.rand.nextFloat()) {
            this.decrStackSize(0, result.itemAmount);
         }
      }
   }

   private boolean canProcess() {
      if (this.slots[0] == null) {
         return false;
      } else if (this.power < this.getPowerRequired()) {
         return false;
      } else {
         CrystallizerRecipes.CrystallizerRecipe result = CrystallizerRecipes.getOutput(this.slots[0], this.tank.getTankType());
         if (result == null) {
            return false;
         } else if (this.slots[0].stackSize < result.itemAmount) {
            return false;
         } else if (this.tank.getFill() < this.getRequiredAcid(result.acidAmount)) {
            return false;
         } else {
            ItemStack stack = result.output.copy();
            return this.slots[2] == null || this.slots[2].getItem() == stack.getItem() && this.slots[2].getItemDamage() == stack.getItemDamage()
               ? this.slots[2] == null || this.slots[2].stackSize + stack.stackSize <= this.slots[2].getMaxStackSize()
               : false;
         }
      }
   }

   public int getRequiredAcid(int base) {
      return base;
   }

   public float getFreeChance(CrystallizerRecipes.CrystallizerRecipe recipe) {
      int efficiency = this.upgradeManager.getLevel(ItemMachineUpgrade.UpgradeType.EFFECT);
      return efficiency > 0 ? Math.min(efficiency * recipe.productivity, 0.99F) : 0.0F;
   }

   public short getDuration() {
      CrystallizerRecipes.CrystallizerRecipe result = CrystallizerRecipes.getOutput(this.slots[0], this.tank.getTankType());
      int base = result != null ? result.duration : 600;
      int speed = this.upgradeManager.getLevel(ItemMachineUpgrade.UpgradeType.SPEED);
      return speed > 0 ? (short)Math.ceil(base * Math.max(1.0F - 0.25F * speed, 0.25F)) : (short)base;
   }

   public int getPowerRequired() {
      int speed = this.upgradeManager.getLevel(ItemMachineUpgrade.UpgradeType.SPEED);
      int effect = this.upgradeManager.getLevel(ItemMachineUpgrade.UpgradeType.EFFECT);
      return 1000 + speed * 1000 + effect * 1000 * 2;
   }

   public float getCycleCount() {
      int speed = this.upgradeManager.getLevel(ItemMachineUpgrade.UpgradeType.OVERDRIVE);
      return Math.min(1 + speed * 2, 7);
   }

   public long getPowerScaled(int i) {
      return this.power * i / 1000000L;
   }

   public int getProgressScaled(int i) {
      return this.progress * i / this.duration;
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
      return 1000000L;
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.power = nbt.getLong("power");
      this.tank.readFromNBT(nbt, "tank");
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setLong("power", this.power);
      this.tank.writeToNBT(nbt, "tank");
   }

   @Override
   public boolean isItemValidForSlot(int i, ItemStack itemStack) {
      return i == 0 && CrystallizerRecipes.getOutput(itemStack, this.tank.getTankType()) != null ? true : i == 1 && itemStack.getItem() instanceof IBatteryItem;
   }

   @Override
   public boolean canExtractItem(int i, ItemStack itemStack, int j) {
      return i == 2;
   }

   @Override
   public int[] getAccessibleSlotsFromSide(int side) {
      return new int[]{0, 2};
   }

   public AxisAlignedBB getRenderBoundingBox() {
      if (this.bb == null) {
         this.bb = AxisAlignedBB.getBoundingBox(this.xCoord - 1, this.yCoord, this.zCoord - 1, this.xCoord + 2, this.yCoord + 10, this.zCoord + 2);
      }

      return this.bb;
   }

   @SideOnly(Side.CLIENT)
   public double getMaxRenderDistanceSquared() {
      return 65536.0;
   }

   @Override
   public void setInventorySlotContents(int i, ItemStack stack) {
      super.setInventorySlotContents(i, stack);
      if (stack != null && i >= 5 && i <= 6 && stack.getItem() instanceof ItemMachineUpgrade) {
         this.worldObj.playSoundEffect(this.xCoord + 0.5, this.yCoord + 0.5, this.zCoord + 0.5, "hbm:item.upgradePlug", 1.0F, 1.0F);
      }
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
      return new ContainerCrystallizer(player.inventory, this);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUICrystallizer(player.inventory, this);
   }

   @Override
   public boolean canProvideInfo(ItemMachineUpgrade.UpgradeType type, int level, boolean extendedInfo) {
      return type == ItemMachineUpgrade.UpgradeType.SPEED || type == ItemMachineUpgrade.UpgradeType.EFFECT || type == ItemMachineUpgrade.UpgradeType.OVERDRIVE;
   }

   @Override
   public void provideInfo(ItemMachineUpgrade.UpgradeType type, int level, List<String> info, boolean extendedInfo) {
      info.add(IUpgradeInfoProvider.getStandardLabel(ModBlocks.machine_crystallizer));
      if (type == ItemMachineUpgrade.UpgradeType.SPEED) {
         info.add(EnumChatFormatting.GREEN + I18nUtil.resolveKey("upgrade.delay", "-" + level * 25 + "%"));
         info.add(EnumChatFormatting.RED + I18nUtil.resolveKey("upgrade.consumption", "+" + level * 100 + "%"));
      }

      if (type == ItemMachineUpgrade.UpgradeType.EFFECT) {
         info.add(EnumChatFormatting.GREEN + I18nUtil.resolveKey("upgrade.efficiency", "x" + level));
         info.add(EnumChatFormatting.RED + I18nUtil.resolveKey("upgrade.consumption", "+" + level * 200 + "%"));
      }

      if (type == ItemMachineUpgrade.UpgradeType.OVERDRIVE) {
         info.add((BobMathUtil.getBlink() ? EnumChatFormatting.RED : EnumChatFormatting.DARK_GRAY) + "YES");
      }
   }

   @Override
   public HashMap<ItemMachineUpgrade.UpgradeType, Integer> getValidUpgrades() {
      HashMap<ItemMachineUpgrade.UpgradeType, Integer> upgrades = new HashMap<>();
      upgrades.put(ItemMachineUpgrade.UpgradeType.SPEED, 3);
      upgrades.put(ItemMachineUpgrade.UpgradeType.EFFECT, 3);
      upgrades.put(ItemMachineUpgrade.UpgradeType.OVERDRIVE, 3);
      return upgrades;
   }

   @Override
   public int[] getFluidIDToCopy() {
      return new int[]{this.tank.getTankType().getID()};
   }

   @Override
   public FluidTank getTankToPaste() {
      return this.tank;
   }
}

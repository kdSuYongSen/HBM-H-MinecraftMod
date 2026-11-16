package com.hbm.tileentity.machine.oil;

import api.hbm.energymk2.IEnergyReceiverMK2;
import api.hbm.fluidmk2.IFluidStandardTransceiverMK2;
import com.hbm.blocks.ModBlocks;
import com.hbm.handler.pollution.PollutionHandler;
import com.hbm.inventory.UpgradeManagerNT;
import com.hbm.inventory.container.ContainerPyroOven;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.inventory.gui.GUIPyroOven;
import com.hbm.inventory.recipes.PyroOvenRecipes;
import com.hbm.items.machine.ItemMachineUpgrade;
import com.hbm.lib.Library;
import com.hbm.main.MainRegistry;
import com.hbm.sound.AudioWrapper;
import com.hbm.tileentity.IFluidCopiable;
import com.hbm.tileentity.IGUIProvider;
import com.hbm.tileentity.IUpgradeInfoProvider;
import com.hbm.tileentity.TileEntityMachinePolluting;
import com.hbm.tileentity.TilePort;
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

public class TileEntityMachinePyroOven
   extends TileEntityMachinePolluting
   implements IEnergyReceiverMK2,
   IFluidStandardTransceiverMK2,
   IGUIProvider,
   IUpgradeInfoProvider,
   IFluidCopiable {
   public long power;
   public static final long maxPower = 10000000L;
   public boolean isVenting;
   public boolean isProgressing;
   public float progress;
   public static int consumption = 10000;
   public int prevAnim;
   public int anim = 0;
   public FluidTank[] tanks;
   private AudioWrapper audio;
   public UpgradeManagerNT upgradeManager = new UpgradeManagerNT();
   protected TilePort.PortDef[] cachedPorts;
   protected TilePort.PortDef[] smokePorts;
   protected PyroOvenRecipes.PyroOvenRecipe lastValidRecipe;
   AxisAlignedBB bb = null;

   public TileEntityMachinePyroOven() {
      super(6, 50);
      this.tanks = new FluidTank[2];
      this.tanks[0] = new FluidTank(Fluids.NONE, 24000);
      this.tanks[1] = new FluidTank(Fluids.NONE, 24000);
   }

   public TilePort.PortDef[] getPorts() {
      if (this.cachedPorts == null) {
         ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10);
         ForgeDirection rot = dir.getRotation(ForgeDirection.DOWN);
         this.cachedPorts = new TilePort.PortDef[]{
            TilePort.PortDef.make(this.xCoord + dir.offsetX * 2 + rot.offsetX * 2, this.yCoord, this.zCoord + dir.offsetZ * 2 + rot.offsetZ * 2, rot),
            TilePort.PortDef.make(this.xCoord + dir.offsetX * 1 + rot.offsetX * 2, this.yCoord, this.zCoord + dir.offsetZ * 1 + rot.offsetZ * 2, rot),
            TilePort.PortDef.make(this.xCoord + rot.offsetX * 2, this.yCoord, this.zCoord + rot.offsetZ * 2, rot),
            TilePort.PortDef.make(this.xCoord - dir.offsetX * 1 + rot.offsetX * 2, this.yCoord, this.zCoord - dir.offsetZ * 1 + rot.offsetZ * 2, rot),
            TilePort.PortDef.make(this.xCoord - dir.offsetX * 2 + rot.offsetX * 2, this.yCoord, this.zCoord - dir.offsetZ * 2 + rot.offsetZ * 2, rot)
         };
      }

      return this.cachedPorts;
   }

   public TilePort.PortDef[] getSmokePorts() {
      if (this.smokePorts == null) {
         ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10);
         ForgeDirection rot = dir.getRotation(ForgeDirection.DOWN);
         this.smokePorts = new TilePort.PortDef[]{TilePort.PortDef.make(this.xCoord - rot.offsetX, this.yCoord + 2, this.zCoord - rot.offsetZ, Library.POS_Y)};
      }

      return this.smokePorts;
   }

   @Override
   public void setInventorySlotContents(int i, ItemStack stack) {
      super.setInventorySlotContents(i, stack);
      if (stack != null && stack.getItem() instanceof ItemMachineUpgrade && i >= 4 && i <= 5) {
         this.worldObj.playSoundEffect(this.xCoord + 0.5, this.yCoord + 0.5, this.zCoord + 0.5, "hbm:item.upgradePlug", 1.0F, 1.0F);
      }
   }

   @Override
   public String getName() {
      return "container.machinePyroOven";
   }

   @Override
   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         this.moduleSmokePorts.update(this.getSmokePorts());
         this.setupAllPorts(this.getPorts());
         this.updatePortPIFIFO();
         this.power = Library.chargeTEFromItems(this.slots, 0, this.power, 10000000L);
         this.tanks[0].setType(3, this.slots);
         this.upgradeManager.checkSlots(this, this.slots, 4, 5);
         int speed = this.upgradeManager.getLevel(ItemMachineUpgrade.UpgradeType.SPEED);
         int powerSaving = this.upgradeManager.getLevel(ItemMachineUpgrade.UpgradeType.POWER);
         int overdrive = this.upgradeManager.getLevel(ItemMachineUpgrade.UpgradeType.OVERDRIVE);
         this.isProgressing = false;
         this.isVenting = false;
         if (this.canProcess()) {
            PyroOvenRecipes.PyroOvenRecipe recipe = this.getMatchingRecipe();
            this.progress = this.progress + 1.0F / Math.max((recipe.duration - speed * (recipe.duration / 4)) / (overdrive * 2 + 1), 1);
            this.isProgressing = true;
            this.power = this.power - getConsumption(speed + overdrive * 2, powerSaving);
            if (this.progress >= 1.0F) {
               this.progress = 0.0F;
               this.finishRecipe(recipe);
               this.markDirty();
            }

            this.pollute(PollutionHandler.PollutionType.SOOT, 0.04F);
         } else {
            this.progress = 0.0F;
         }

         this.networkPackNT(50);
      } else {
         this.prevAnim = this.anim;
         ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10);
         ForgeDirection rot = dir.getRotation(ForgeDirection.DOWN);
         if (this.isProgressing) {
            this.anim++;
            if (this.audio == null) {
               this.audio = this.createAudioLoop();
               this.audio.startSound();
            } else if (!this.audio.isPlaying()) {
               this.audio = this.rebootAudio(this.audio);
            }

            this.audio.keepAlive();
            this.audio.updateVolume(this.getVolume(1.0F));
            if (MainRegistry.proxy.me().getDistance(this.xCoord + 0.5, this.yCoord + 3, this.zCoord + 0.5) < 50.0) {
               if (this.worldObj.rand.nextInt(20) == 0) {
                  this.worldObj
                     .spawnParticle(
                        "cloud",
                        this.xCoord + 0.5 - rot.offsetX - dir.offsetX * 0.875,
                        this.yCoord + 3,
                        this.zCoord + 0.5 - rot.offsetZ - dir.offsetZ * 0.875,
                        0.0,
                        0.05,
                        0.0
                     );
               }

               if (this.worldObj.rand.nextInt(20) == 0) {
                  this.worldObj
                     .spawnParticle(
                        "cloud",
                        this.xCoord + 0.5 - rot.offsetX - dir.offsetX * 2.375,
                        this.yCoord + 3,
                        this.zCoord + 0.5 - rot.offsetZ - dir.offsetZ * 2.375,
                        0.0,
                        0.05,
                        0.0
                     );
               }

               if (this.worldObj.rand.nextInt(20) == 0) {
                  this.worldObj
                     .spawnParticle(
                        "cloud",
                        this.xCoord + 0.5 - rot.offsetX + dir.offsetX * 0.875,
                        this.yCoord + 3,
                        this.zCoord + 0.5 - rot.offsetZ + dir.offsetZ * 0.875,
                        0.0,
                        0.05,
                        0.0
                     );
               }

               if (this.worldObj.rand.nextInt(20) == 0) {
                  this.worldObj
                     .spawnParticle(
                        "cloud",
                        this.xCoord + 0.5 - rot.offsetX + dir.offsetX * 2.375,
                        this.yCoord + 3,
                        this.zCoord + 0.5 - rot.offsetZ + dir.offsetZ * 2.375,
                        0.0,
                        0.05,
                        0.0
                     );
               }
            }
         } else if (this.audio != null) {
            this.audio.stopSound();
            this.audio = null;
         }

         if (this.isVenting && this.worldObj.getTotalWorldTime() % 2L == 0L) {
            NBTTagCompound fx = new NBTTagCompound();
            fx.setString("type", "tower");
            fx.setFloat("lift", 10.0F);
            fx.setFloat("base", 0.25F);
            fx.setFloat("max", 2.5F);
            fx.setInteger("life", 100 + this.worldObj.rand.nextInt(20));
            fx.setInteger("color", 2105376);
            fx.setDouble("posX", this.xCoord + 0.5 - rot.offsetX);
            fx.setDouble("posY", this.yCoord + 3);
            fx.setDouble("posZ", this.zCoord + 0.5 - rot.offsetZ);
            MainRegistry.proxy.effectNT(fx);
         }
      }
   }

   public static int getConsumption(int speed, int powerSaving) {
      return (int)(consumption * Math.pow(speed + 1, 2.0)) / (powerSaving + 1);
   }

   public PyroOvenRecipes.PyroOvenRecipe getMatchingRecipe() {
      if (this.lastValidRecipe != null && this.doesRecipeMatch(this.lastValidRecipe)) {
         return this.lastValidRecipe;
      } else {
         for (PyroOvenRecipes.PyroOvenRecipe rec : PyroOvenRecipes.recipes) {
            if (this.doesRecipeMatch(rec)) {
               this.lastValidRecipe = rec;
               return rec;
            }
         }

         return null;
      }
   }

   public boolean doesRecipeMatch(PyroOvenRecipes.PyroOvenRecipe recipe) {
      if (recipe.inputFluid != null && this.tanks[0].getTankType() != recipe.inputFluid.type) {
         return false;
      } else {
         if (recipe.inputItem != null) {
            if (this.slots[1] == null) {
               return false;
            }

            if (!recipe.inputItem.matchesRecipe(this.slots[1], true)) {
               return false;
            }
         } else if (this.slots[1] != null) {
            return false;
         }

         return true;
      }
   }

   public boolean canProcess() {
      int speed = this.upgradeManager.getLevel(ItemMachineUpgrade.UpgradeType.SPEED);
      int powerSaving = this.upgradeManager.getLevel(ItemMachineUpgrade.UpgradeType.POWER);
      if (this.power < getConsumption(speed, powerSaving)) {
         return false;
      } else {
         PyroOvenRecipes.PyroOvenRecipe recipe = this.getMatchingRecipe();
         if (recipe == null) {
            return false;
         } else if (recipe.inputFluid != null && this.tanks[0].getFill() < recipe.inputFluid.fill) {
            return false;
         } else if (recipe.inputItem != null && this.slots[1].stackSize < recipe.inputItem.stacksize) {
            return false;
         } else if (recipe.outputFluid != null
            && recipe.outputFluid.fill + this.tanks[1].getFill() > this.tanks[1].getMaxFill()
            && recipe.outputFluid.type == this.tanks[1].getTankType()) {
            return false;
         } else if (recipe.outputItem != null
            && this.slots[2] != null
            && recipe.outputItem.stackSize + this.slots[2].stackSize > this.slots[2].getMaxStackSize()) {
            return false;
         } else {
            return recipe.outputItem != null && this.slots[2] != null && recipe.outputItem.getItem() != this.slots[2].getItem()
               ? false
               : recipe.outputItem == null || this.slots[2] == null || recipe.outputItem.getItemDamage() == this.slots[2].getItemDamage();
         }
      }
   }

   public void finishRecipe(PyroOvenRecipes.PyroOvenRecipe recipe) {
      if (recipe.outputItem != null) {
         if (this.slots[2] == null) {
            this.slots[2] = recipe.outputItem.copy();
         } else {
            this.slots[2].stackSize = this.slots[2].stackSize + recipe.outputItem.stackSize;
         }
      }

      if (recipe.outputFluid != null) {
         this.tanks[1].setTankType(recipe.outputFluid.type);
         this.tanks[1].setFill(this.tanks[1].getFill() + recipe.outputFluid.fill);
      }

      if (recipe.inputItem != null) {
         this.decrStackSize(1, recipe.inputItem.stacksize);
      }

      if (recipe.inputFluid != null) {
         this.tanks[0].setFill(this.tanks[0].getFill() - recipe.inputFluid.fill);
      }
   }

   @Override
   public void serialize(ByteBuf buf) {
      super.serialize(buf);
      this.tanks[0].serialize(buf);
      this.tanks[1].serialize(buf);
      buf.writeLong(this.power);
      buf.writeBoolean(this.isVenting);
      buf.writeBoolean(this.isProgressing);
      buf.writeFloat(this.progress);
   }

   @Override
   public void deserialize(ByteBuf buf) {
      super.deserialize(buf);
      this.tanks[0].deserialize(buf);
      this.tanks[1].deserialize(buf);
      this.power = buf.readLong();
      this.isVenting = buf.readBoolean();
      this.isProgressing = buf.readBoolean();
      this.progress = buf.readFloat();
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.tanks[0].readFromNBT(nbt, "t0");
      this.tanks[1].readFromNBT(nbt, "t1");
      this.progress = nbt.getFloat("prog");
      this.power = nbt.getLong("power");
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      this.tanks[0].writeToNBT(nbt, "t0");
      this.tanks[1].writeToNBT(nbt, "t1");
      nbt.setFloat("prog", this.progress);
      nbt.setLong("power", this.power);
   }

   @Override
   public int[] getAccessibleSlotsFromSide(int meta) {
      return new int[]{1, 2};
   }

   @Override
   public boolean isItemValidForSlot(int i, ItemStack itemStack) {
      return i == 1;
   }

   @Override
   public boolean canExtractItem(int i, ItemStack itemStack, int j) {
      return i == 2;
   }

   @Override
   protected void vent() {
      this.isVenting = true;
   }

   @Override
   public AudioWrapper createAudioLoop() {
      return MainRegistry.proxy.getLoopedSound("hbm:block.pyroOperate", this.xCoord, this.yCoord, this.zCoord, 1.0F, 15.0F, 1.0F, 20);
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
         this.bb = AxisAlignedBB.getBoundingBox(this.xCoord - 3, this.yCoord, this.zCoord - 3, this.xCoord + 4, this.yCoord + 3.5, this.zCoord + 4);
      }

      return this.bb;
   }

   @SideOnly(Side.CLIENT)
   public double getMaxRenderDistanceSquared() {
      return 65536.0;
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
      return 10000000L;
   }

   @Override
   public FluidTank[] getAllTanks() {
      return new FluidTank[]{this.tanks[0], this.tanks[1], this.smoke};
   }

   @Override
   public FluidTank[] getSendingTanks() {
      return new FluidTank[]{this.tanks[1], this.smoke};
   }

   @Override
   public FluidTank[] getReceivingTanks() {
      return new FluidTank[]{this.tanks[0]};
   }

   @Override
   public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new ContainerPyroOven(player.inventory, this);
   }

   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUIPyroOven(player.inventory, this);
   }

   @Override
   public boolean canProvideInfo(ItemMachineUpgrade.UpgradeType type, int level, boolean extendedInfo) {
      return type == ItemMachineUpgrade.UpgradeType.SPEED || type == ItemMachineUpgrade.UpgradeType.POWER;
   }

   @Override
   public void provideInfo(ItemMachineUpgrade.UpgradeType type, int level, List<String> info, boolean extendedInfo) {
      info.add(IUpgradeInfoProvider.getStandardLabel(ModBlocks.machine_pyrooven));
      if (type == ItemMachineUpgrade.UpgradeType.SPEED) {
         info.add(EnumChatFormatting.GREEN + I18nUtil.resolveKey("upgrade.delay", "-" + level * 25 + "%"));
         info.add(EnumChatFormatting.RED + I18nUtil.resolveKey("upgrade.consumption", "+" + (Math.pow(level + 1, 2.0) * 100.0 - 100.0) + "%"));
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
}

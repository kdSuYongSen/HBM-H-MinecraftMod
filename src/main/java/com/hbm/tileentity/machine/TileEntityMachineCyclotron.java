package com.hbm.tileentity.machine;

import api.hbm.energymk2.IEnergyReceiverMK2;
import api.hbm.fluidmk2.IFluidStandardTransceiverMK2;
import api.hbm.tile.IInfoProviderEC;
import com.hbm.blocks.ModBlocks;
import com.hbm.inventory.RecipesCommon;
import com.hbm.inventory.UpgradeManagerNT;
import com.hbm.inventory.container.ContainerMachineCyclotron;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.inventory.gui.GUIMachineCyclotron;
import com.hbm.inventory.recipes.CyclotronRecipes;
import com.hbm.items.ModItems;
import com.hbm.items.machine.ItemMachineUpgrade;
import com.hbm.lib.Library;
import com.hbm.tileentity.IConditionalInvAccess;
import com.hbm.tileentity.IFluidCopiable;
import com.hbm.tileentity.IGUIProvider;
import com.hbm.tileentity.IUpgradeInfoProvider;
import com.hbm.tileentity.TileEntityMachineBase;
import com.hbm.tileentity.TilePort;
import com.hbm.util.Tuple;
import com.hbm.util.i18n.I18nUtil;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import java.util.HashMap;
import java.util.List;
import java.util.Map.Entry;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class TileEntityMachineCyclotron
   extends TileEntityMachineBase
   implements IEnergyReceiverMK2,
   IFluidStandardTransceiverMK2,
   IGUIProvider,
   IConditionalInvAccess,
   IUpgradeInfoProvider,
   IInfoProviderEC,
   IFluidCopiable {
   public long power;
   public static final long maxPower = 100000000L;
   public static int consumption = 1000000;
   private byte plugs;
   public int progress;
   public static final int duration = 690;
   public FluidTank[] tanks;
   public UpgradeManagerNT upgradeManager = new UpgradeManagerNT();
   protected TilePort.PortDef[] cachedPorts;

   public TileEntityMachineCyclotron() {
      super(12);
      this.tanks = new FluidTank[3];
      this.tanks[0] = new FluidTank(Fluids.WATER, 32000);
      this.tanks[1] = new FluidTank(Fluids.SPENTSTEAM, 32000);
      this.tanks[2] = new FluidTank(Fluids.AMAT, 8000);
   }

   public TilePort.PortDef[] getPorts() {
      if (this.cachedPorts == null) {
         this.cachedPorts = new TilePort.PortDef[]{
            TilePort.PortDef.make(this.xCoord + 2, this.yCoord, this.zCoord - 1, Library.POS_X),
            TilePort.PortDef.make(this.xCoord + 2, this.yCoord, this.zCoord, Library.POS_X),
            TilePort.PortDef.make(this.xCoord + 2, this.yCoord, this.zCoord + 1, Library.POS_X),
            TilePort.PortDef.make(this.xCoord - 2, this.yCoord, this.zCoord - 1, Library.NEG_X),
            TilePort.PortDef.make(this.xCoord - 2, this.yCoord, this.zCoord, Library.NEG_X),
            TilePort.PortDef.make(this.xCoord - 2, this.yCoord, this.zCoord + 1, Library.NEG_X),
            TilePort.PortDef.make(this.xCoord - 1, this.yCoord, this.zCoord + 2, Library.POS_Z),
            TilePort.PortDef.make(this.xCoord, this.yCoord, this.zCoord + 2, Library.POS_Z),
            TilePort.PortDef.make(this.xCoord + 1, this.yCoord, this.zCoord + 2, Library.POS_Z),
            TilePort.PortDef.make(this.xCoord - 1, this.yCoord, this.zCoord - 2, Library.NEG_Z),
            TilePort.PortDef.make(this.xCoord, this.yCoord, this.zCoord - 2, Library.NEG_Z),
            TilePort.PortDef.make(this.xCoord + 1, this.yCoord, this.zCoord - 2, Library.NEG_Z)
         };
      }

      return this.cachedPorts;
   }

   @Override
   public String getName() {
      return "container.cyclotron";
   }

   @Override
   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         this.setupAllPorts(this.getPorts());
         this.updatePortPIFIFO();
         this.power = Library.chargeTEFromItems(this.slots, 9, this.power, 100000000L);
         this.upgradeManager.checkSlots(this, this.slots, 10, 11);
         if (this.canProcess()) {
            this.progress = this.progress + this.getSpeed();
            this.power = this.power - this.getConsumption();
            int convert = this.getCoolantConsumption();
            this.tanks[0].setFill(this.tanks[0].getFill() - convert);
            this.tanks[1].setFill(this.tanks[1].getFill() + convert);
            if (this.progress >= 690) {
               this.process();
               this.progress = 0;
               this.markDirty();
            }
         } else {
            this.progress = 0;
         }

         this.networkPackNT(25);
      }
   }

   @Override
   public void serialize(ByteBuf buf) {
      super.serialize(buf);
      buf.writeLong(this.power);
      buf.writeInt(this.progress);
      buf.writeByte(this.plugs);

      for (int i = 0; i < 3; i++) {
         this.tanks[i].serialize(buf);
      }
   }

   @Override
   public void deserialize(ByteBuf buf) {
      super.deserialize(buf);
      this.power = buf.readLong();
      this.progress = buf.readInt();
      this.plugs = buf.readByte();

      for (int i = 0; i < 3; i++) {
         this.tanks[i].deserialize(buf);
      }
   }

   public boolean canProcess() {
      if (this.power < this.getConsumption()) {
         return false;
      } else {
         int convert = this.getCoolantConsumption();
         if (this.tanks[0].getFill() < convert) {
            return false;
         } else if (this.tanks[1].getFill() + convert > this.tanks[1].getMaxFill()) {
            return false;
         } else {
            for (int i = 0; i < 3; i++) {
               Object[] res = CyclotronRecipes.getOutput(this.slots[i + 3], this.slots[i]);
               if (res != null) {
                  ItemStack out = (ItemStack)res[0];
                  if (out != null) {
                     if (this.slots[i + 6] == null) {
                        return true;
                     }

                     if (this.slots[i + 6].getItem() == out.getItem()
                        && this.slots[i + 6].getItemDamage() == out.getItemDamage()
                        && this.slots[i + 6].stackSize < out.getMaxStackSize()) {
                        return true;
                     }
                  }
               }
            }

            return false;
         }
      }
   }

   public void process() {
      for (int i = 0; i < 3; i++) {
         Object[] res = CyclotronRecipes.getOutput(this.slots[i + 3], this.slots[i]);
         if (res != null) {
            ItemStack out = (ItemStack)res[0];
            if (out != null) {
               if (this.slots[i + 6] == null) {
                  this.decrStackSize(i, 1);
                  this.decrStackSize(i + 3, 1);
                  this.slots[i + 6] = out;
                  this.tanks[2].setFill(this.tanks[2].getFill() + (Integer)res[1]);
               } else if (this.slots[i + 6].getItem() == out.getItem()
                  && this.slots[i + 6].getItemDamage() == out.getItemDamage()
                  && this.slots[i + 6].stackSize < out.getMaxStackSize()) {
                  this.decrStackSize(i, 1);
                  this.decrStackSize(i + 3, 1);
                  this.slots[i + 6].stackSize++;
                  this.tanks[2].setFill(this.tanks[2].getFill() + (Integer)res[1]);
               }
            }
         }
      }

      if (this.tanks[2].getFill() > this.tanks[2].getMaxFill()) {
         this.tanks[2].setFill(this.tanks[2].getMaxFill());
      }
   }

   public int getSpeed() {
      return this.upgradeManager.getLevel(ItemMachineUpgrade.UpgradeType.SPEED) + 1;
   }

   public int getConsumption() {
      int efficiency = this.upgradeManager.getLevel(ItemMachineUpgrade.UpgradeType.POWER);
      return consumption - 100000 * efficiency;
   }

   public int getCoolantConsumption() {
      int efficiency = this.upgradeManager.getLevel(ItemMachineUpgrade.UpgradeType.EFFECT);
      return 500 / (efficiency + 1) * this.getSpeed();
   }

   public long getPowerScaled(long i) {
      return this.power * i / 100000000L;
   }

   public int getProgressScaled(int i) {
      return this.progress * i / 690;
   }

   public AxisAlignedBB getRenderBoundingBox() {
      return AxisAlignedBB.getBoundingBox(this.xCoord - 2, this.yCoord, this.zCoord - 2, this.xCoord + 3, this.yCoord + 4, this.zCoord + 3);
   }

   @SideOnly(Side.CLIENT)
   public double getMaxRenderDistanceSquared() {
      return 65536.0;
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);

      for (int i = 0; i < 3; i++) {
         this.tanks[i].readFromNBT(nbt, "t" + i);
      }

      this.progress = nbt.getInteger("progress");
      this.power = nbt.getLong("power");
      this.plugs = nbt.getByte("plugs");
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);

      for (int i = 0; i < 3; i++) {
         this.tanks[i].writeToNBT(nbt, "t" + i);
      }

      nbt.setInteger("progress", this.progress);
      nbt.setLong("power", this.power);
      nbt.setByte("plugs", this.plugs);
   }

   public void setPlug(int index) {
      this.plugs = (byte)(this.plugs | 1 << index);
      this.markDirty();
   }

   public boolean getPlug(int index) {
      return (this.plugs & 1 << index) > 0;
   }

   public static Item getItemForPlug(int i) {
      switch (i) {
         case 0:
            return ModItems.powder_balefire;
         case 1:
            return ModItems.book_of_;
         case 2:
            return ModItems.diamond_gavel;
         case 3:
            return ModItems.coin_maskman;
         default:
            return null;
      }
   }

   @Override
   public void setInventorySlotContents(int i, ItemStack stack) {
      super.setInventorySlotContents(i, stack);
      if (stack != null && i >= 14 && i <= 15 && stack.getItem() instanceof ItemMachineUpgrade) {
         this.worldObj.playSoundEffect(this.xCoord + 0.5, this.yCoord + 1.5, this.zCoord + 0.5, "hbm:item.upgradePlug", 1.5F, 1.0F);
      }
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
      return 100000000L;
   }

   @Override
   public FluidTank[] getSendingTanks() {
      return new FluidTank[]{this.tanks[1], this.tanks[2]};
   }

   @Override
   public FluidTank[] getReceivingTanks() {
      return new FluidTank[]{this.tanks[0]};
   }

   @Override
   public FluidTank[] getAllTanks() {
      return this.tanks;
   }

   @Override
   public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new ContainerMachineCyclotron(player.inventory, this);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUIMachineCyclotron(player.inventory, this);
   }

   @Override
   public boolean isItemValidForSlot(int x, int y, int z, int slot, ItemStack stack) {
      if (slot < 3) {
         for (Entry<Tuple.Pair<RecipesCommon.ComparableStack, RecipesCommon.AStack>, Tuple.Pair<ItemStack, Integer>> entry : CyclotronRecipes.recipes
            .entrySet()) {
            if (entry.getKey().getKey().matchesRecipe(stack, true)) {
               return true;
            }
         }
      } else if (slot < 6) {
         for (Entry<Tuple.Pair<RecipesCommon.ComparableStack, RecipesCommon.AStack>, Tuple.Pair<ItemStack, Integer>> entryx : CyclotronRecipes.recipes
            .entrySet()) {
            if (entryx.getKey().getValue().matchesRecipe(stack, true)) {
               return true;
            }
         }
      }

      return false;
   }

   @Override
   public boolean canInsertItem(int x, int y, int z, int slot, ItemStack stack, int side) {
      return this.isItemValidForSlot(x, y, z, slot, stack);
   }

   @Override
   public boolean canExtractItem(int x, int y, int z, int slot, ItemStack stack, int side) {
      return slot >= 6 && slot <= 8;
   }

   @Override
   public int[] getAccessibleSlotsFromSide(int x, int y, int z, int side) {
      for (int i = 2; i < 6; i++) {
         ForgeDirection dir = ForgeDirection.getOrientation(i);
         ForgeDirection rot = dir.getRotation(ForgeDirection.UP);
         if (x == this.xCoord + dir.offsetX * 2 + rot.offsetX && z == this.zCoord + dir.offsetZ * 2 + rot.offsetZ) {
            return new int[]{0, 3, 6, 7, 8};
         }

         if (x == this.xCoord + dir.offsetX * 2 && z == this.zCoord + dir.offsetZ * 2) {
            return new int[]{1, 4, 6, 7, 8};
         }

         if (x == this.xCoord + dir.offsetX * 2 - rot.offsetX && z == this.zCoord + dir.offsetZ * 2 - rot.offsetZ) {
            return new int[]{2, 5, 6, 7, 8};
         }
      }

      return new int[]{6, 7, 8};
   }

   @Override
   public boolean canProvideInfo(ItemMachineUpgrade.UpgradeType type, int level, boolean extendedInfo) {
      return type == ItemMachineUpgrade.UpgradeType.SPEED || type == ItemMachineUpgrade.UpgradeType.POWER || type == ItemMachineUpgrade.UpgradeType.EFFECT;
   }

   @Override
   public void provideInfo(ItemMachineUpgrade.UpgradeType type, int level, List<String> info, boolean extendedInfo) {
      info.add(IUpgradeInfoProvider.getStandardLabel(ModBlocks.machine_cyclotron));
      if (type == ItemMachineUpgrade.UpgradeType.SPEED) {
         info.add(EnumChatFormatting.GREEN + I18nUtil.resolveKey("upgrade.delay", "-" + (100 - 100 / (level + 1)) + "%"));
         info.add(EnumChatFormatting.RED + I18nUtil.resolveKey("upgrade.coolantConsumption", "+" + level * 100 + "%"));
      }

      if (type == ItemMachineUpgrade.UpgradeType.POWER) {
         info.add(EnumChatFormatting.GREEN + I18nUtil.resolveKey("upgrade.consumption", "-" + level * 10 + "%"));
      }

      if (type == ItemMachineUpgrade.UpgradeType.EFFECT) {
         info.add(EnumChatFormatting.GREEN + I18nUtil.resolveKey("upgrade.coolantConsumption", "-" + (100 - 100 / (level + 1)) + "%"));
      }
   }

   @Override
   public HashMap<ItemMachineUpgrade.UpgradeType, Integer> getValidUpgrades() {
      HashMap<ItemMachineUpgrade.UpgradeType, Integer> upgrades = new HashMap<>();
      upgrades.put(ItemMachineUpgrade.UpgradeType.SPEED, 3);
      upgrades.put(ItemMachineUpgrade.UpgradeType.POWER, 3);
      upgrades.put(ItemMachineUpgrade.UpgradeType.EFFECT, 3);
      return upgrades;
   }

   @Override
   public void provideExtraInfo(NBTTagCompound data) {
      data.setBoolean("active", this.progress > 0);
      data.setDouble("consumptionHE", this.progress > 0 ? this.getConsumption() : 0.0);
   }

   @Override
   public FluidTank getTankToPaste() {
      return null;
   }
}

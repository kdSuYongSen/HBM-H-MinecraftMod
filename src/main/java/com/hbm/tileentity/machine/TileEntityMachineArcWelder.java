package com.hbm.tileentity.machine;

import api.hbm.energymk2.IEnergyReceiverMK2;
import api.hbm.fluidmk2.IFluidStandardReceiverMK2;
import com.hbm.blocks.ModBlocks;
import com.hbm.handler.threading.PacketThreading;
import com.hbm.inventory.RecipesCommon;
import com.hbm.inventory.UpgradeManagerNT;
import com.hbm.inventory.container.ContainerMachineArcWelder;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.inventory.gui.GUIMachineArcWelder;
import com.hbm.inventory.recipes.ArcWelderRecipes;
import com.hbm.items.machine.ItemMachineUpgrade;
import com.hbm.lib.Library;
import com.hbm.packet.toclient.AuxParticlePacketNT;
import com.hbm.tileentity.IConditionalInvAccess;
import com.hbm.tileentity.IFluidCopiable;
import com.hbm.tileentity.IGUIProvider;
import com.hbm.tileentity.IUpgradeInfoProvider;
import com.hbm.tileentity.TileEntityMachineBase;
import com.hbm.tileentity.TilePort;
import com.hbm.util.BobMathUtil;
import com.hbm.util.fauxpointtwelve.BlockPos;
import com.hbm.util.i18n.I18nUtil;
import cpw.mods.fml.common.network.NetworkRegistry.TargetPoint;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import java.util.HashMap;
import java.util.List;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class TileEntityMachineArcWelder
   extends TileEntityMachineBase
   implements IEnergyReceiverMK2,
   IFluidStandardReceiverMK2,
   IConditionalInvAccess,
   IGUIProvider,
   IUpgradeInfoProvider,
   IFluidCopiable {
   public long power;
   public long maxPower = 2000L;
   public long consumption;
   public int progress;
   public int processTime = 1;
   public FluidTank tank;
   public ItemStack display;
   public UpgradeManagerNT upgradeManager = new UpgradeManagerNT();
   protected TilePort.PortDef[] cachedPorts;
   AxisAlignedBB bb = null;

   public TileEntityMachineArcWelder() {
      super(8);
      this.tank = new FluidTank(Fluids.NONE, 24000);
   }

   @Override
   public String getName() {
      return "container.machineArcWelder";
   }

   @Override
   public void setInventorySlotContents(int i, ItemStack stack) {
      super.setInventorySlotContents(i, stack);
      if (stack != null && stack.getItem() instanceof ItemMachineUpgrade && i >= 6 && i <= 7) {
         this.worldObj.playSoundEffect(this.xCoord + 0.5, this.yCoord + 0.5, this.zCoord + 0.5, "hbm:item.upgradePlug", 1.0F, 1.0F);
      }
   }

   @Override
   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         this.setupAllPorts(this.getPorts());
         this.updatePortPIFIFO();
         this.power = Library.chargeTEFromItems(this.slots, 4, this.getPower(), this.getMaxPower());
         this.tank.setType(5, this.slots);
         ArcWelderRecipes.ArcWelderRecipe recipe = ArcWelderRecipes.getRecipe(this.slots[0], this.slots[1], this.slots[2]);
         this.upgradeManager.checkSlots(this, this.slots, 6, 7);
         int redLevel = this.upgradeManager.getLevel(ItemMachineUpgrade.UpgradeType.SPEED);
         int blueLevel = this.upgradeManager.getLevel(ItemMachineUpgrade.UpgradeType.POWER);
         int blackLevel = this.upgradeManager.getLevel(ItemMachineUpgrade.UpgradeType.OVERDRIVE);
         long intendedMaxPower;
         if (recipe != null) {
            this.processTime = recipe.duration - recipe.duration * redLevel / 6 + recipe.duration * blueLevel / 3;
            this.consumption = recipe.consumption + recipe.consumption * redLevel - recipe.consumption * blueLevel / 6L;
            this.consumption = (long)(this.consumption * Math.pow(2.0, blackLevel));
            intendedMaxPower = this.consumption * 20L;
            if (this.canProcess(recipe)) {
               this.progress += 1 + blackLevel;
               this.power = this.power - this.consumption;
               if (this.progress >= this.processTime) {
                  this.progress = 0;
                  this.consumeItems(recipe);
                  if (this.slots[3] == null) {
                     this.slots[3] = recipe.output.copy();
                  } else {
                     this.slots[3].stackSize = this.slots[3].stackSize + recipe.output.stackSize;
                  }

                  this.markDirty();
               }

               if (this.worldObj.getTotalWorldTime() % 2L == 0L) {
                  ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10);
                  NBTTagCompound dPart = new NBTTagCompound();
                  dPart.setString("type", this.worldObj.getTotalWorldTime() % 20L == 0L ? "tau" : "hadron");
                  dPart.setByte("count", (byte)5);
                  PacketThreading.createAllAroundThreadedPacket(
                     new AuxParticlePacketNT(dPart, this.xCoord + 0.5 - dir.offsetX * 0.5, this.yCoord + 1.25, this.zCoord + 0.5 - dir.offsetZ * 0.5),
                     new TargetPoint(this.worldObj.provider.dimensionId, this.xCoord, this.yCoord, this.zCoord, 25.0)
                  );
               }
            } else {
               this.progress = 0;
            }
         } else {
            this.progress = 0;
            this.consumption = 100L;
            intendedMaxPower = 2000L;
         }

         this.maxPower = Math.max(intendedMaxPower, this.power);
         this.networkPackNT(25);
      }
   }

   @Override
   public void serialize(ByteBuf buf) {
      super.serialize(buf);
      buf.writeLong(this.power);
      buf.writeLong(this.maxPower);
      buf.writeLong(this.consumption);
      buf.writeInt(this.progress);
      buf.writeInt(this.processTime);
      this.tank.serialize(buf);
      ArcWelderRecipes.ArcWelderRecipe recipe = ArcWelderRecipes.getRecipe(this.slots[0], this.slots[1], this.slots[2]);
      if (recipe != null) {
         buf.writeBoolean(true);
         buf.writeInt(Item.getIdFromItem(recipe.output.getItem()));
         buf.writeInt(recipe.output.getItemDamage());
      } else {
         buf.writeBoolean(false);
      }
   }

   @Override
   public void deserialize(ByteBuf buf) {
      super.deserialize(buf);
      this.power = buf.readLong();
      this.maxPower = buf.readLong();
      this.consumption = buf.readLong();
      this.progress = buf.readInt();
      this.processTime = buf.readInt();
      this.tank.deserialize(buf);
      if (buf.readBoolean()) {
         this.display = new ItemStack(Item.getItemById(buf.readInt()), 1, buf.readInt());
      } else {
         this.display = null;
      }
   }

   public boolean canProcess(ArcWelderRecipes.ArcWelderRecipe recipe) {
      if (this.power < this.consumption) {
         return false;
      } else {
         if (recipe.fluid != null) {
            if (this.tank.getTankType() != recipe.fluid.type) {
               return false;
            }

            if (this.tank.getFill() < recipe.fluid.fill) {
               return false;
            }
         }

         if (this.slots[3] != null) {
            if (this.slots[3].getItem() != recipe.output.getItem()) {
               return false;
            }

            if (this.slots[3].getItemDamage() != recipe.output.getItemDamage()) {
               return false;
            }

            if (this.slots[3].stackSize + recipe.output.stackSize > this.slots[3].getMaxStackSize()) {
               return false;
            }
         }

         return true;
      }
   }

   public void consumeItems(ArcWelderRecipes.ArcWelderRecipe recipe) {
      for (RecipesCommon.AStack aStack : recipe.ingredients) {
         for (int i = 0; i < 3; i++) {
            ItemStack stack = this.slots[i];
            if (aStack.matchesRecipe(stack, true) && stack.stackSize >= aStack.stacksize) {
               this.decrStackSize(i, aStack.stacksize);
               break;
            }
         }
      }

      if (recipe.fluid != null) {
         this.tank.setFill(this.tank.getFill() - recipe.fluid.fill);
      }
   }

   public TilePort.PortDef[] getPorts() {
      if (this.cachedPorts == null) {
         ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10);
         ForgeDirection rot = dir.getRotation(ForgeDirection.UP);
         this.cachedPorts = new TilePort.PortDef[]{
            TilePort.PortDef.make(this.xCoord, this.yCoord, this.zCoord, dir),
            TilePort.PortDef.make(this.xCoord + rot.offsetX, this.yCoord, this.zCoord + rot.offsetZ, dir, rot),
            TilePort.PortDef.make(this.xCoord - rot.offsetX, this.yCoord, this.zCoord - rot.offsetZ, dir, rot.getOpposite()),
            TilePort.PortDef.make(this.xCoord - dir.offsetX, this.yCoord, this.zCoord - dir.offsetZ, dir.getOpposite()),
            TilePort.PortDef.make(this.xCoord - dir.offsetX + rot.offsetX, this.yCoord, this.zCoord - dir.offsetZ + rot.offsetZ, dir.getOpposite(), rot),
            TilePort.PortDef.make(
               this.xCoord - dir.offsetX - rot.offsetX, this.yCoord, this.zCoord - dir.offsetZ - rot.offsetZ, dir.getOpposite(), rot.getOpposite()
            )
         };
      }

      return this.cachedPorts;
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.power = nbt.getLong("power");
      this.maxPower = nbt.getLong("maxPower");
      this.progress = nbt.getInteger("progress");
      this.processTime = nbt.getInteger("processTime");
      this.tank.readFromNBT(nbt, "t");
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setLong("power", this.power);
      nbt.setLong("maxPower", this.maxPower);
      nbt.setInteger("progress", this.progress);
      nbt.setInteger("processTime", this.processTime);
      this.tank.writeToNBT(nbt, "t");
   }

   @Override
   public long getPower() {
      return Math.max(Math.min(this.power, this.maxPower), 0L);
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
   public FluidTank[] getAllTanks() {
      return new FluidTank[]{this.tank};
   }

   @Override
   public FluidTank[] getReceivingTanks() {
      return new FluidTank[]{this.tank};
   }

   @Override
   public boolean isItemValidForSlot(int slot, ItemStack stack) {
      return slot < 3;
   }

   @Override
   public boolean canExtractItem(int slot, ItemStack stack, int side) {
      return slot == 3;
   }

   @Override
   public int[] getAccessibleSlotsFromSide(int side) {
      return new int[]{1, 3};
   }

   @Override
   public boolean isItemValidForSlot(int x, int y, int z, int slot, ItemStack stack) {
      return slot < 3;
   }

   @Override
   public boolean canInsertItem(int x, int y, int z, int slot, ItemStack stack, int side) {
      return slot < 3;
   }

   @Override
   public boolean canExtractItem(int x, int y, int z, int slot, ItemStack stack, int side) {
      return slot == 3;
   }

   @Override
   public int[] getAccessibleSlotsFromSide(int x, int y, int z, int side) {
      BlockPos pos = new BlockPos(x, y, z);
      ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10);
      ForgeDirection rot = dir.getRotation(ForgeDirection.UP);
      BlockPos core = new BlockPos(this.xCoord, this.yCoord, this.zCoord);
      if (pos.equals(core.clone().offset(rot)) || pos.equals(core.clone().offset(rot.getOpposite()).offset(dir.getOpposite()))) {
         return new int[]{0, 3};
      } else if (pos.equals(core.clone().offset(dir.getOpposite()))) {
         return new int[]{1, 3};
      } else {
         return !pos.equals(core.clone().offset(rot.getOpposite())) && !pos.equals(core.clone().offset(rot).offset(dir.getOpposite()))
            ? new int[0]
            : new int[]{2, 3};
      }
   }

   @Override
   public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new ContainerMachineArcWelder(player.inventory, this);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUIMachineArcWelder(player.inventory, this);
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
      info.add(IUpgradeInfoProvider.getStandardLabel(ModBlocks.machine_arc_welder));
      if (type == ItemMachineUpgrade.UpgradeType.SPEED) {
         info.add(EnumChatFormatting.GREEN + I18nUtil.resolveKey("upgrade.delay", "-" + level * 100 / 6 + "%"));
         info.add(EnumChatFormatting.RED + I18nUtil.resolveKey("upgrade.consumption", "+" + level * 100 + "%"));
      }

      if (type == ItemMachineUpgrade.UpgradeType.POWER) {
         info.add(EnumChatFormatting.GREEN + I18nUtil.resolveKey("upgrade.consumption", "-" + level * 100 / 6 + "%"));
         info.add(EnumChatFormatting.RED + I18nUtil.resolveKey("upgrade.delay", "+" + level * 100 / 3 + "%"));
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
   public FluidTank getTankToPaste() {
      return this.tank;
   }
}

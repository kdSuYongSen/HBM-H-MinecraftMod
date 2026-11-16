package com.hbm.tileentity.machine;

import api.hbm.energymk2.IEnergyReceiverMK2;
import api.hbm.fluidmk2.IFluidStandardReceiverMK2;
import com.hbm.blocks.ModBlocks;
import com.hbm.handler.threading.PacketThreading;
import com.hbm.interfaces.IControlReceiver;
import com.hbm.inventory.RecipesCommon;
import com.hbm.inventory.UpgradeManagerNT;
import com.hbm.inventory.container.ContainerMachineSolderingStation;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.inventory.gui.GUIMachineSolderingStation;
import com.hbm.inventory.recipes.SolderingRecipes;
import com.hbm.items.machine.ItemMachineUpgrade;
import com.hbm.lib.Library;
import com.hbm.packet.toclient.AuxParticlePacketNT;
import com.hbm.tileentity.IFluidCopiable;
import com.hbm.tileentity.IGUIProvider;
import com.hbm.tileentity.IUpgradeInfoProvider;
import com.hbm.tileentity.TileEntityMachineBase;
import com.hbm.tileentity.TilePort;
import com.hbm.tileentity.TilePortShapes;
import com.hbm.util.BobMathUtil;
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

public class TileEntityMachineSolderingStation
   extends TileEntityMachineBase
   implements IEnergyReceiverMK2,
   IFluidStandardReceiverMK2,
   IControlReceiver,
   IGUIProvider,
   IUpgradeInfoProvider,
   IFluidCopiable {
   public long power;
   public long maxPower = 2000L;
   public long consumption;
   public boolean collisionPrevention = false;
   public int progress;
   public int processTime = 1;
   public FluidTank tank;
   public ItemStack display;
   public UpgradeManagerNT upgradeManager = new UpgradeManagerNT();
   protected TilePort.PortDef[] cachedPorts;
   private SolderingRecipes.SolderingRecipe recipe;
   AxisAlignedBB bb = null;

   public TileEntityMachineSolderingStation() {
      super(11);
      this.tank = new FluidTank(Fluids.NONE, 8000);
   }

   public TilePort.PortDef[] getPorts() {
      if (this.cachedPorts == null) {
         this.cachedPorts = TilePortShapes.solderer(this.xCoord, this.yCoord, this.zCoord, this.getBlockMetadata());
      }

      return this.cachedPorts;
   }

   @Override
   public String getName() {
      return "container.machineSolderingStation";
   }

   @Override
   public void setInventorySlotContents(int i, ItemStack stack) {
      super.setInventorySlotContents(i, stack);
      if (stack != null && stack.getItem() instanceof ItemMachineUpgrade && i >= 9 && i <= 10) {
         this.worldObj.playSoundEffect(this.xCoord + 0.5, this.yCoord + 0.5, this.zCoord + 0.5, "hbm:item.upgradePlug", 1.0F, 1.0F);
      }
   }

   @Override
   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         this.setupAllPorts(this.getPorts());
         this.updatePortPIFIFO();
         this.power = Library.chargeTEFromItems(this.slots, 7, this.getPower(), this.getMaxPower());
         this.tank.setType(8, this.slots);
         this.recipe = SolderingRecipes.getRecipe(new ItemStack[]{this.slots[0], this.slots[1], this.slots[2], this.slots[3], this.slots[4], this.slots[5]});
         this.upgradeManager.checkSlots(this, this.slots, 9, 10);
         int redLevel = this.upgradeManager.getLevel(ItemMachineUpgrade.UpgradeType.SPEED);
         int blueLevel = this.upgradeManager.getLevel(ItemMachineUpgrade.UpgradeType.POWER);
         int blackLevel = this.upgradeManager.getLevel(ItemMachineUpgrade.UpgradeType.OVERDRIVE);
         long intendedMaxPower;
         if (this.recipe != null) {
            this.processTime = this.recipe.duration - this.recipe.duration * redLevel / 6 + this.recipe.duration * blueLevel / 3;
            this.consumption = this.recipe.consumption + this.recipe.consumption * redLevel - this.recipe.consumption * blueLevel / 6L;
            this.consumption = (long)(this.consumption * Math.pow(2.0, blackLevel));
            intendedMaxPower = this.consumption * 20L;
            if (this.canProcess(this.recipe)) {
               this.progress += 1 + blackLevel;
               this.power = this.power - this.consumption;
               if (this.progress >= this.processTime) {
                  this.progress = 0;
                  this.consumeItems(this.recipe);
                  if (this.slots[6] == null) {
                     this.slots[6] = this.recipe.output.copy();
                  } else {
                     this.slots[6].stackSize = this.slots[6].stackSize + this.recipe.output.stackSize;
                  }

                  this.markDirty();
               }

               if (this.worldObj.getTotalWorldTime() % 20L == 0L) {
                  ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10);
                  ForgeDirection rot = dir.getRotation(ForgeDirection.UP);
                  NBTTagCompound dPart = new NBTTagCompound();
                  dPart.setString("type", "tau");
                  dPart.setByte("count", (byte)3);
                  PacketThreading.createAllAroundThreadedPacket(
                     new AuxParticlePacketNT(
                        dPart,
                        this.xCoord + 0.5 - dir.offsetX * 0.5 + rot.offsetX * 0.5,
                        this.yCoord + 1.125,
                        this.zCoord + 0.5 - dir.offsetZ * 0.5 + rot.offsetZ * 0.5
                     ),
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

   public boolean canProcess(SolderingRecipes.SolderingRecipe recipe) {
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

         if (this.collisionPrevention && recipe.fluid == null && this.tank.getFill() > 0) {
            return false;
         } else {
            if (this.slots[6] != null) {
               if (this.slots[6].getItem() != recipe.output.getItem()) {
                  return false;
               }

               if (this.slots[6].getItemDamage() != recipe.output.getItemDamage()) {
                  return false;
               }

               if (this.slots[6].stackSize + recipe.output.stackSize > this.slots[6].getMaxStackSize()) {
                  return false;
               }
            }

            return true;
         }
      }
   }

   public void consumeItems(SolderingRecipes.SolderingRecipe recipe) {
      for (RecipesCommon.AStack aStack : recipe.toppings) {
         for (int i = 0; i < 3; i++) {
            ItemStack stack = this.slots[i];
            if (aStack.matchesRecipe(stack, true) && stack.stackSize >= aStack.stacksize) {
               this.decrStackSize(i, aStack.stacksize);
               break;
            }
         }
      }

      for (RecipesCommon.AStack aStack : recipe.pcb) {
         for (int ix = 3; ix < 5; ix++) {
            ItemStack stack = this.slots[ix];
            if (aStack.matchesRecipe(stack, true) && stack.stackSize >= aStack.stacksize) {
               this.decrStackSize(ix, aStack.stacksize);
               break;
            }
         }
      }

      for (RecipesCommon.AStack aStack : recipe.solder) {
         for (int ixx = 5; ixx < 6; ixx++) {
            ItemStack stack = this.slots[ixx];
            if (aStack.matchesRecipe(stack, true) && stack.stackSize >= aStack.stacksize) {
               this.decrStackSize(ixx, aStack.stacksize);
               break;
            }
         }
      }

      if (recipe.fluid != null) {
         this.tank.setFill(this.tank.getFill() - recipe.fluid.fill);
      }
   }

   @Override
   public boolean isItemValidForSlot(int slot, ItemStack stack) {
      if (slot < 3) {
         for (int i = 0; i < 3; i++) {
            if (i != slot && this.slots[i] != null && this.slots[i].isItemEqual(stack)) {
               return false;
            }
         }

         for (RecipesCommon.AStack t : SolderingRecipes.toppings) {
            if (t.matchesRecipe(stack, true)) {
               return true;
            }
         }
      } else if (slot < 5) {
         for (int ix = 3; ix < 5; ix++) {
            if (ix != slot && this.slots[ix] != null && this.slots[ix].isItemEqual(stack)) {
               return false;
            }
         }

         for (RecipesCommon.AStack tx : SolderingRecipes.pcb) {
            if (tx.matchesRecipe(stack, true)) {
               return true;
            }
         }
      } else if (slot < 6) {
         for (int ixx = 5; ixx < 6; ixx++) {
            if (ixx != slot && this.slots[ixx] != null && this.slots[ixx].isItemEqual(stack)) {
               return false;
            }
         }

         for (RecipesCommon.AStack txx : SolderingRecipes.solder) {
            if (txx.matchesRecipe(stack, true)) {
               return true;
            }
         }
      }

      return false;
   }

   @Override
   public boolean canExtractItem(int i, ItemStack itemStack, int j) {
      return i == 6;
   }

   @Override
   public int[] getAccessibleSlotsFromSide(int side) {
      return new int[]{0, 1, 2, 3, 4, 5, 6};
   }

   @Override
   public void serialize(ByteBuf buf) {
      super.serialize(buf);
      buf.writeLong(this.power);
      buf.writeLong(this.maxPower);
      buf.writeLong(this.consumption);
      buf.writeInt(this.progress);
      buf.writeInt(this.processTime);
      buf.writeBoolean(this.collisionPrevention);
      buf.writeBoolean(this.recipe != null);
      if (this.recipe != null) {
         buf.writeInt(Item.getIdFromItem(this.recipe.output.getItem()));
         buf.writeInt(this.recipe.output.getItemDamage());
      }

      this.tank.serialize(buf);
   }

   @Override
   public void deserialize(ByteBuf buf) {
      super.deserialize(buf);
      this.power = buf.readLong();
      this.maxPower = buf.readLong();
      this.consumption = buf.readLong();
      this.progress = buf.readInt();
      this.processTime = buf.readInt();
      this.collisionPrevention = buf.readBoolean();
      if (buf.readBoolean()) {
         int id = buf.readInt();
         this.display = new ItemStack(Item.getItemById(id), 1, buf.readInt());
      } else {
         this.display = null;
      }

      this.tank.deserialize(buf);
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.power = nbt.getLong("power");
      this.maxPower = nbt.getLong("maxPower");
      this.progress = nbt.getInteger("progress");
      this.processTime = nbt.getInteger("processTime");
      this.collisionPrevention = nbt.getBoolean("collisionPrevention");
      this.tank.readFromNBT(nbt, "t");
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setLong("power", this.power);
      nbt.setLong("maxPower", this.maxPower);
      nbt.setInteger("progress", this.progress);
      nbt.setInteger("processTime", this.processTime);
      nbt.setBoolean("collisionPrevention", this.collisionPrevention);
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
   public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new ContainerMachineSolderingStation(player.inventory, this);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUIMachineSolderingStation(player.inventory, this);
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
      info.add(IUpgradeInfoProvider.getStandardLabel(ModBlocks.machine_soldering_station));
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

   @Override
   public boolean hasPermission(EntityPlayer player) {
      return this.isUseableByPlayer(player);
   }

   @Override
   public void receiveControl(EntityPlayer player, NBTTagCompound data) {
      this.collisionPrevention = !this.collisionPrevention;
      this.markDirty();
   }
}

// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/tileentity/machine/TileEntityMachineVacuumCircuit.java（1:1，仅重写包名）
package com.hbm.hashup.space.tileentity.machine;

import api.hbm.energymk2.IEnergyReceiverMK2;
import com.hbm.blocks.ModBlocks;
import com.hbm.hashup.space.dim.trait.CBT_Atmosphere;
import com.hbm.hashup.space.handler.atmosphere.ChunkAtmosphereManager;
import com.hbm.inventory.RecipesCommon;
import com.hbm.inventory.UpgradeManagerNT;
import com.hbm.hashup.space.inventory.container.ContainerVacuumCircuit;
import com.hbm.hashup.space.inventory.gui.GUIVacuumCircuit;
import com.hbm.hashup.space.inventory.recipes.VacuumCircuitRecipes;
import com.hbm.items.machine.ItemMachineUpgrade;
import com.hbm.lib.Library;
import com.hbm.packet.PacketDispatcher;
import com.hbm.packet.toclient.AuxParticlePacketNT;
import com.hbm.tileentity.IGUIProvider;
import com.hbm.tileentity.IUpgradeInfoProvider;
import com.hbm.tileentity.TileEntityMachineBase;
import com.hbm.util.fauxpointtwelve.DirPos;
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
import com.hbm.hashup.space.content.SpaceMachineBlocks;
import com.hbm.hashup.space.api.SpaceEnergyCompat;

public class TileEntityMachineVacuumCircuit extends TileEntityMachineBase implements IEnergyReceiverMK2, IGUIProvider, IUpgradeInfoProvider {
   public long power;
   public long maxPower = 2000L;
   public long consumption;
   public int progress;
   public int processTime = 1;
   private VacuumCircuitRecipes.VacuumCircuitRecipe recipe;
   public ItemStack display;
   public boolean canOperate = true;
   public UpgradeManagerNT upgradeManager = new UpgradeManagerNT();
   AxisAlignedBB bb = null;

   public TileEntityMachineVacuumCircuit() {
      super(8);
   }

   @Override
   public String getName() {
      return "container.machineVacuumCircuit";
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
         CBT_Atmosphere atmosphere = ChunkAtmosphereManager.proxy.getAtmosphere(this.worldObj, this.xCoord, this.yCoord, this.zCoord);
         this.canOperate = atmosphere == null || atmosphere.getPressure() <= 0.001;
         this.power = Library.chargeTEFromItems(this.slots, 5, this.getPower(), this.getMaxPower());
         this.updateConnections();
         this.recipe = VacuumCircuitRecipes.getRecipe(new ItemStack[]{this.slots[0], this.slots[1], this.slots[2], this.slots[3]});
         this.upgradeManager.checkSlots(this, this.slots, 4, 4);
         int redLevel = this.upgradeManager.getLevel(ItemMachineUpgrade.UpgradeType.SPEED);
         int blueLevel = this.upgradeManager.getLevel(ItemMachineUpgrade.UpgradeType.POWER);
         long intendedMaxPower;
         if (this.recipe != null) {
            this.processTime = this.recipe.duration - this.recipe.duration * redLevel / 6 + this.recipe.duration * blueLevel / 3;
            this.consumption = this.recipe.consumption + this.recipe.consumption * redLevel - this.recipe.consumption * blueLevel / 6L;
            intendedMaxPower = this.recipe.consumption * 20L;
            if (this.canProcess(this.recipe)) {
               this.progress++;
               this.power = this.power - this.consumption;
               if (this.progress >= this.processTime) {
                  this.progress = 0;
                  this.consumeItems(this.recipe);
                  if (this.slots[4] == null) {
                     this.slots[4] = this.recipe.output.copy();
                  } else {
                     this.slots[4].stackSize = this.slots[4].stackSize + this.recipe.output.stackSize;
                  }

                  this.markDirty();
               }

               if (this.worldObj.getTotalWorldTime() % 20L == 0L) {
                  ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10);
                  ForgeDirection rot = dir.getRotation(ForgeDirection.UP);
                  NBTTagCompound dPart = new NBTTagCompound();
                  dPart.setString("type", "tau");
                  dPart.setByte("count", (byte)3);
                  PacketDispatcher.wrapper
                     .sendToAllAround(
                        new AuxParticlePacketNT(
                           dPart,
                           this.xCoord + 0.5 + dir.offsetX * 0.625 + rot.offsetX * 0.5,
                           this.yCoord + 1.25,
                           this.zCoord + 0.5 + dir.offsetZ * 0.625 + rot.offsetZ * 0.5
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

   public boolean canProcess(VacuumCircuitRecipes.VacuumCircuitRecipe recipe) {
      if (!this.canOperate) {
         return false;
      } else if (this.power < this.consumption) {
         return false;
      } else {
         if (this.slots[4] != null) {
            if (this.slots[4].getItem() != recipe.output.getItem()) {
               return false;
            }

            if (this.slots[4].getItemDamage() != recipe.output.getItemDamage()) {
               return false;
            }

            if (this.slots[4].stackSize + recipe.output.stackSize > this.slots[4].getMaxStackSize()) {
               return false;
            }
         }

         return true;
      }
   }

   private void updateConnections() {
      for (DirPos pos : this.getConPos()) {
         com.hbm.hashup.space.api.SpaceEnergyCompat.trySubscribe(this, this.worldObj, pos.getX(), pos.getY(), pos.getZ(), pos.getDir());
      }
   }

   public void consumeItems(VacuumCircuitRecipes.VacuumCircuitRecipe recipe) {
      for (RecipesCommon.AStack aStack : recipe.wafer) {
         for (int i = 0; i < 2; i++) {
            ItemStack stack = this.slots[i];
            if (aStack.matchesRecipe(stack, true) && stack.stackSize >= aStack.stacksize) {
               this.decrStackSize(i, aStack.stacksize);
               break;
            }
         }
      }

      for (RecipesCommon.AStack aStack : recipe.pcb) {
         for (int ix = 2; ix < 4; ix++) {
            ItemStack stack = this.slots[ix];
            if (aStack.matchesRecipe(stack, true) && stack.stackSize >= aStack.stacksize) {
               this.decrStackSize(ix, aStack.stacksize);
               break;
            }
         }
      }
   }

   @Override
   public boolean isItemValidForSlot(int slot, ItemStack stack) {
      if (slot < 2) {
         for (int i = 0; i < 2; i++) {
            if (i != slot && this.slots[i] != null && this.slots[i].isItemEqual(stack)) {
               return false;
            }
         }

         for (RecipesCommon.AStack t : VacuumCircuitRecipes.wafer) {
            if (t.matchesRecipe(stack, true)) {
               return true;
            }
         }
      } else if (slot < 4) {
         for (int ix = 2; ix < 4; ix++) {
            if (ix != slot && this.slots[ix] != null && this.slots[ix].isItemEqual(stack)) {
               return false;
            }
         }

         for (RecipesCommon.AStack tx : VacuumCircuitRecipes.pcb) {
            if (tx.matchesRecipe(stack, true)) {
               return true;
            }
         }
      }

      return false;
   }

   @Override
   public boolean canExtractItem(int i, ItemStack itemStack, int j) {
      return i == 4;
   }

   @Override
   public int[] getAccessibleSlotsFromSide(int side) {
      return new int[]{0, 1, 2, 3, 4};
   }

   public DirPos[] getConPos() {
      return new DirPos[]{
         new DirPos(this.xCoord + 2, this.yCoord, this.zCoord + 1, Library.POS_X),
         new DirPos(this.xCoord + 2, this.yCoord, this.zCoord - 1, Library.POS_X),
         new DirPos(this.xCoord - 2, this.yCoord, this.zCoord + 1, Library.NEG_X),
         new DirPos(this.xCoord - 2, this.yCoord, this.zCoord - 1, Library.NEG_X),
         new DirPos(this.xCoord + 1, this.yCoord, this.zCoord + 2, Library.POS_Z),
         new DirPos(this.xCoord - 1, this.yCoord, this.zCoord + 2, Library.POS_Z),
         new DirPos(this.xCoord + 1, this.yCoord, this.zCoord - 2, Library.NEG_Z),
         new DirPos(this.xCoord - 1, this.yCoord, this.zCoord - 2, Library.NEG_Z)
      };
   }

   @Override
   public void serialize(ByteBuf buf) {
      super.serialize(buf);
      buf.writeLong(this.power);
      buf.writeLong(this.maxPower);
      buf.writeLong(this.consumption);
      buf.writeInt(this.progress);
      buf.writeInt(this.processTime);
      buf.writeBoolean(this.canOperate);
      if (this.recipe != null) {
         buf.writeBoolean(true);
         buf.writeInt(Item.getIdFromItem(this.recipe.output.getItem()));
         buf.writeInt(this.recipe.output.getItemDamage());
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
      this.canOperate = buf.readBoolean();
      if (buf.readBoolean()) {
         int id = buf.readInt();
         int meta = buf.readInt();
         this.display = new ItemStack(Item.getItemById(id), 1, meta);
      } else {
         this.display = null;
      }
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.power = nbt.getLong("power");
      this.maxPower = nbt.getLong("maxPower");
      this.progress = nbt.getInteger("progress");
      this.processTime = nbt.getInteger("processTime");
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setLong("power", this.power);
      nbt.setLong("maxPower", this.maxPower);
      nbt.setInteger("progress", this.progress);
      nbt.setInteger("processTime", this.processTime);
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
   public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new ContainerVacuumCircuit(player.inventory, this);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUIVacuumCircuit(player.inventory, this);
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
      return type == ItemMachineUpgrade.UpgradeType.SPEED || type == ItemMachineUpgrade.UpgradeType.POWER;
   }

   @Override
   public void provideInfo(ItemMachineUpgrade.UpgradeType type, int level, List<String> info, boolean extendedInfo) {
      info.add(IUpgradeInfoProvider.getStandardLabel(SpaceMachineBlocks.machine_vacuum_circuit));
      if (type == ItemMachineUpgrade.UpgradeType.SPEED) {
         info.add(EnumChatFormatting.GREEN + I18nUtil.resolveKey("upgrade.delay", "-" + level * 100 / 6 + "%"));
         info.add(EnumChatFormatting.RED + I18nUtil.resolveKey("upgrade.consumption", "+" + level * 100 + "%"));
      }

      if (type == ItemMachineUpgrade.UpgradeType.POWER) {
         info.add(EnumChatFormatting.GREEN + I18nUtil.resolveKey("upgrade.consumption", "-" + level * 100 / 6 + "%"));
         info.add(EnumChatFormatting.RED + I18nUtil.resolveKey("upgrade.delay", "+" + level * 100 / 3 + "%"));
      }
   }

   @Override
   public HashMap<ItemMachineUpgrade.UpgradeType, Integer> getValidUpgrades() {
      HashMap<ItemMachineUpgrade.UpgradeType, Integer> upgrades = new HashMap<>();
      upgrades.put(ItemMachineUpgrade.UpgradeType.SPEED, 3);
      upgrades.put(ItemMachineUpgrade.UpgradeType.POWER, 3);
      return upgrades;
   }
}

package com.hbm.tileentity.machine;

import api.hbm.energymk2.IEnergyReceiverMK2;
import api.hbm.tile.IInfoProviderEC;
import com.hbm.blocks.ModBlocks;
import com.hbm.inventory.UpgradeManagerNT;
import com.hbm.inventory.container.ContainerMachineEPress;
import com.hbm.inventory.gui.GUIMachineEPress;
import com.hbm.inventory.recipes.PressRecipes;
import com.hbm.items.machine.ItemMachineUpgrade;
import com.hbm.items.machine.ItemStamp;
import com.hbm.lib.Library;
import com.hbm.tileentity.IGUIProvider;
import com.hbm.tileentity.IUpgradeInfoProvider;
import com.hbm.tileentity.TileEntityMachineBase;
import com.hbm.tileentity.TilePort;
import com.hbm.tileentity.TilePortShapes;
import com.hbm.util.BufferUtil;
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

public class TileEntityMachineEPress extends TileEntityMachineBase implements IEnergyReceiverMK2, IGUIProvider, IUpgradeInfoProvider, IInfoProviderEC {
   public long power = 0L;
   public static final long maxPower = 50000L;
   public int press;
   public double renderPress;
   public double lastPress;
   private int syncPress;
   private int turnProgress;
   public static final int maxPress = 200;
   boolean isRetracting = false;
   private int delay;
   public ItemStack syncStack;
   public UpgradeManagerNT upgradeManager = new UpgradeManagerNT();
   protected TilePort.PortDef[] cachedPorts;
   AxisAlignedBB aabb;

   public TileEntityMachineEPress() {
      super(5);
   }

   public TilePort.PortDef[] getPorts() {
      if (this.cachedPorts == null) {
         this.cachedPorts = TilePortShapes.around(this.xCoord, this.yCoord, this.zCoord);
      }

      return this.cachedPorts;
   }

   @Override
   public String getName() {
      return "container.epress";
   }

   @Override
   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         this.setupPowerPorts(this.getPorts());
         this.updateAllPorts();
         this.receivePower();
         if (this.worldObj.getBlockMetadata(this.xCoord, this.yCoord, this.zCoord) < 12) {
            this.worldObj.scheduleBlockUpdate(this.xCoord, this.yCoord, this.zCoord, this.worldObj.getBlock(this.xCoord, this.yCoord, this.zCoord), 1);
         }

         this.power = Library.chargeTEFromItems(this.slots, 0, this.power, 50000L);
         boolean canProcess = this.canProcess();
         if ((canProcess || this.isRetracting || this.delay > 0) && this.power >= 100L) {
            this.power -= 100L;
            if (this.delay <= 0) {
               this.upgradeManager.checkSlots(this, this.slots, 4, 4);
               int speed = 1 + this.upgradeManager.getLevel(ItemMachineUpgrade.UpgradeType.SPEED);
               int stampSpeed = this.isRetracting ? 20 : 45;
               stampSpeed = (int)(stampSpeed * (1.0 + speed / 4.0));
               if (this.isRetracting) {
                  this.press -= stampSpeed;
                  if (this.press <= 0) {
                     this.isRetracting = false;
                     this.delay = 5 - speed + 1;
                  }
               } else if (canProcess) {
                  this.press += stampSpeed;
                  if (this.press >= 200) {
                     this.worldObj.playSoundEffect(this.xCoord, this.yCoord, this.zCoord, "hbm:block.pressOperate", this.getVolume(1.5F), 1.0F);
                     ItemStack output = PressRecipes.getOutput(this.slots[2], this.slots[1]);
                     if (this.slots[3] == null) {
                        this.slots[3] = output.copy();
                     } else {
                        this.slots[3].stackSize = this.slots[3].stackSize + output.stackSize;
                     }

                     this.decrStackSize(2, 1);
                     if (this.slots[1].getMaxDamage() != 0) {
                        this.slots[1].setItemDamage(this.slots[1].getItemDamage() + 1);
                        if (this.slots[1].getItemDamage() >= this.slots[1].getMaxDamage()) {
                           this.slots[1] = null;
                        }
                     }

                     this.isRetracting = true;
                     this.delay = 5 - speed + 1;
                     this.markDirty();
                  }
               } else if (this.press > 0) {
                  this.isRetracting = true;
               }
            } else {
               this.delay--;
            }
         }

         this.networkPackNT(50);
      } else {
         this.lastPress = this.renderPress;
         if (this.turnProgress > 0) {
            this.renderPress = this.renderPress + (this.syncPress - this.renderPress) / this.turnProgress;
            this.turnProgress--;
         } else {
            this.renderPress = this.syncPress;
         }
      }
   }

   @Override
   public void serialize(ByteBuf buf) {
      super.serialize(buf);
      buf.writeLong(this.power);
      buf.writeInt(this.press);
      BufferUtil.writeItemStack(buf, this.slots[2]);
   }

   @Override
   public void deserialize(ByteBuf buf) {
      super.deserialize(buf);
      this.power = buf.readLong();
      this.syncPress = buf.readInt();
      this.syncStack = BufferUtil.readItemStack(buf);
      this.turnProgress = 2;
   }

   public boolean canProcess() {
      if (this.power < 100L) {
         return false;
      } else if (this.slots[1] != null && this.slots[2] != null) {
         ItemStack output = PressRecipes.getOutput(this.slots[2], this.slots[1]);
         if (output == null) {
            return false;
         } else {
            return this.slots[3] == null
               ? true
               : this.slots[3].stackSize + output.stackSize <= this.slots[3].getMaxStackSize()
                  && this.slots[3].getItem() == output.getItem()
                  && this.slots[3].getItemDamage() == output.getItemDamage();
         }
      } else {
         return false;
      }
   }

   @Override
   public boolean isItemValidForSlot(int i, ItemStack stack) {
      return stack.getItem() instanceof ItemStamp ? i == 1 : i == 2;
   }

   @Override
   public int[] getAccessibleSlotsFromSide(int side) {
      return new int[]{1, 2, 3};
   }

   @Override
   public boolean canInsertItem(int i, ItemStack itemStack, int j) {
      return this.isItemValidForSlot(i, itemStack);
   }

   @Override
   public boolean canExtractItem(int i, ItemStack itemStack, int j) {
      return i == 3;
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.press = nbt.getInteger("press");
      this.power = nbt.getInteger("power");
      this.isRetracting = nbt.getBoolean("ret");
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setInteger("press", this.press);
      nbt.setLong("power", this.power);
      nbt.setBoolean("ret", this.isRetracting);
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
      return 50000L;
   }

   public AxisAlignedBB getRenderBoundingBox() {
      if (this.aabb != null) {
         return this.aabb;
      } else {
         this.aabb = AxisAlignedBB.getBoundingBox(this.xCoord, this.yCoord, this.zCoord, this.xCoord + 1, this.yCoord + 3, this.zCoord + 1);
         return this.aabb;
      }
   }

   @SideOnly(Side.CLIENT)
   public double getMaxRenderDistanceSquared() {
      return 65536.0;
   }

   @Override
   public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new ContainerMachineEPress(player.inventory, this);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUIMachineEPress(player.inventory, this);
   }

   @Override
   public boolean canProvideInfo(ItemMachineUpgrade.UpgradeType type, int level, boolean extendedInfo) {
      return type == ItemMachineUpgrade.UpgradeType.SPEED;
   }

   @Override
   public void provideInfo(ItemMachineUpgrade.UpgradeType type, int level, List<String> info, boolean extendedInfo) {
      info.add(IUpgradeInfoProvider.getStandardLabel(ModBlocks.machine_epress));
      if (type == ItemMachineUpgrade.UpgradeType.SPEED) {
         info.add(EnumChatFormatting.GREEN + I18nUtil.resolveKey("upgrade.delay", "-" + 50 * level / 3 + "%"));
      }
   }

   @Override
   public HashMap<ItemMachineUpgrade.UpgradeType, Integer> getValidUpgrades() {
      HashMap<ItemMachineUpgrade.UpgradeType, Integer> upgrades = new HashMap<>();
      upgrades.put(ItemMachineUpgrade.UpgradeType.SPEED, 3);
      return upgrades;
   }

   @Override
   public void provideExtraInfo(NBTTagCompound data) {
      data.setInteger("progress", this.press);
   }
}

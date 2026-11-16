package com.hbm.tileentity.machine;

import api.hbm.energymk2.IBatteryItem;
import api.hbm.energymk2.IEnergyReceiverMK2;
import com.hbm.inventory.container.ContainerMachineShredder;
import com.hbm.inventory.gui.GUIMachineShredder;
import com.hbm.inventory.recipes.ShredderRecipes;
import com.hbm.items.machine.ItemBlades;
import com.hbm.lib.Library;
import com.hbm.tileentity.IGUIProvider;
import com.hbm.tileentity.TileEntityLoadedBase;
import com.hbm.tileentity.TilePort;
import com.hbm.tileentity.TilePortShapes;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.ISidedInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.world.World;

public class TileEntityMachineShredder extends TileEntityLoadedBase implements ISidedInventory, IEnergyReceiverMK2, IGUIProvider {
   private ItemStack[] slots;
   public long power;
   public int progress;
   public int soundCycle = 0;
   public static final long maxPower = 10000L;
   public static final int processingSpeed = 60;
   private static final int[] slots_io = new int[]{
      0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16, 17, 18, 19, 20, 21, 22, 23, 24, 25, 26, 27, 28, 29
   };
   private String customName;
   protected TilePort.PortDef[] cachedPorts;

   public TileEntityMachineShredder() {
      this.slots = new ItemStack[30];
   }

   public int getSizeInventory() {
      return this.slots.length;
   }

   public ItemStack getStackInSlot(int i) {
      return this.slots[i];
   }

   public ItemStack getStackInSlotOnClosing(int i) {
      if (this.slots[i] != null) {
         ItemStack itemStack = this.slots[i];
         this.slots[i] = null;
         return itemStack;
      } else {
         return null;
      }
   }

   public void setInventorySlotContents(int i, ItemStack itemStack) {
      this.slots[i] = itemStack;
      if (itemStack != null && itemStack.stackSize > this.getInventoryStackLimit()) {
         itemStack.stackSize = this.getInventoryStackLimit();
      }
   }

   public String getInventoryName() {
      return this.hasCustomInventoryName() ? this.customName : "container.machineShredder";
   }

   public boolean hasCustomInventoryName() {
      return this.customName != null && this.customName.length() > 0;
   }

   public void setCustomName(String name) {
      this.customName = name;
      this.markDirty();
   }

   public int getInventoryStackLimit() {
      return 64;
   }

   public boolean isUseableByPlayer(EntityPlayer player) {
      return this.worldObj.getTileEntity(this.xCoord, this.yCoord, this.zCoord) != this
         ? false
         : player.getDistanceSq(this.xCoord + 0.5, this.yCoord + 0.5, this.zCoord + 0.5) <= 64.0;
   }

   public void openInventory() {
   }

   public void closeInventory() {
   }

   public boolean isItemValidForSlot(int i, ItemStack stack) {
      if (i >= 9) {
         if (i == 29) {
            return stack.getItem() instanceof IBatteryItem;
         } else {
            return i != 27 && i != 28 ? false : stack.getItem() instanceof ItemBlades;
         }
      } else {
         return ShredderRecipes.getShredderResult(stack) != null && !(stack.getItem() instanceof ItemBlades);
      }
   }

   public ItemStack decrStackSize(int i, int j) {
      if (this.slots[i] != null) {
         if (this.slots[i].stackSize <= j) {
            ItemStack itemStack = this.slots[i];
            this.slots[i] = null;
            return itemStack;
         } else {
            ItemStack itemStack1 = this.slots[i].splitStack(j);
            if (this.slots[i].stackSize == 0) {
               this.slots[i] = null;
            }

            return itemStack1;
         }
      } else {
         return null;
      }
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      NBTTagList list = nbt.getTagList("items", 10);
      this.power = nbt.getLong("powerTime");
      this.slots = new ItemStack[this.getSizeInventory()];

      for (int i = 0; i < list.tagCount(); i++) {
         NBTTagCompound nbt1 = list.getCompoundTagAt(i);
         byte b0 = nbt1.getByte("slot");
         if (b0 >= 0 && b0 < this.slots.length) {
            this.slots[b0] = ItemStack.loadItemStackFromNBT(nbt1);
         }
      }

      this.customName = nbt.getString("name");
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setLong("powerTime", this.power);
      NBTTagList list = new NBTTagList();

      for (int i = 0; i < this.slots.length; i++) {
         if (this.slots[i] != null) {
            NBTTagCompound nbt1 = new NBTTagCompound();
            nbt1.setByte("slot", (byte)i);
            this.slots[i].writeToNBT(nbt1);
            list.appendTag(nbt1);
         }
      }

      nbt.setTag("items", list);
      if (this.customName != null) {
         nbt.setString("name", this.customName);
      }
   }

   public int[] getAccessibleSlotsFromSide(int side) {
      return slots_io;
   }

   public boolean canInsertItem(int slot, ItemStack itemStack, int side) {
      if ((slot < 9 || slot == 27 || slot == 28) && this.isItemValidForSlot(slot, itemStack)) {
         if (this.slots[slot] == null) {
            return true;
         } else {
            int size = this.slots[slot].stackSize;

            for (int k = 0; k < 9; k++) {
               if (this.slots[k] == null) {
                  return false;
               }

               if (this.slots[k].getItem() == itemStack.getItem()
                  && this.slots[k].getItemDamage() == itemStack.getItemDamage()
                  && this.slots[k].stackSize < size) {
                  return false;
               }
            }

            return true;
         }
      } else {
         return false;
      }
   }

   public boolean canExtractItem(int i, ItemStack itemStack, int j) {
      return i >= 9 && i <= 26 ? true : i >= 27 && i <= 28 && itemStack.getItemDamage() == itemStack.getMaxDamage() && itemStack.getMaxDamage() > 0;
   }

   public int getDiFurnaceProgressScaled(int i) {
      return this.progress * i / 60;
   }

   public boolean hasPower() {
      return this.power > 0L;
   }

   public boolean isProcessing() {
      return this.progress > 0;
   }

   public TilePort.PortDef[] getPorts() {
      if (this.cachedPorts == null) {
         this.cachedPorts = TilePortShapes.around(this.xCoord, this.yCoord, this.zCoord);
      }

      return this.cachedPorts;
   }

   public void updateEntity() {
      boolean flag1 = false;
      if (!this.worldObj.isRemote) {
         this.setupPowerPorts(this.getPorts());
         this.updateAllPorts();
         this.receivePower();
         if (this.progress == 0) {
            this.soundCycle = 0;
         }

         if (this.hasPower() && this.canProcess()) {
            this.progress++;
            this.power -= 5L;
            if (this.progress == 60) {
               for (int i = 27; i <= 28; i++) {
                  if (this.slots[i].getMaxDamage() > 0) {
                     this.slots[i].setItemDamage(this.slots[i].getItemDamage() + 1);
                  }
               }

               this.progress = 0;
               this.processItem();
               flag1 = true;
            }

            if (this.soundCycle == 0) {
               this.worldObj.playSoundEffect(this.xCoord, this.yCoord, this.zCoord, "minecart.base", this.getVolume(1.0F), 0.75F);
            }

            this.soundCycle++;
            if (this.soundCycle >= 50) {
               this.soundCycle = 0;
            }
         } else {
            this.progress = 0;
         }

         boolean trigger = true;
         if (this.hasPower() && this.canProcess() && this.progress == 0) {
            trigger = false;
         }

         if (trigger) {
            flag1 = true;
         }

         this.power = Library.chargeTEFromItems(this.slots, 29, this.power, 10000L);
         this.networkPackNT(50);
      }

      if (flag1) {
         this.markDirty();
      }
   }

   @Override
   public void serialize(ByteBuf buf) {
      super.serialize(buf);
      buf.writeLong(this.power);
   }

   @Override
   public void deserialize(ByteBuf buf) {
      super.deserialize(buf);
      this.power = buf.readLong();
   }

   public void processItem() {
      for (int inpSlot = 0; inpSlot < 9; inpSlot++) {
         if (this.slots[inpSlot] != null && this.hasSpace(this.slots[inpSlot])) {
            ItemStack inp = this.slots[inpSlot];
            ItemStack outp = ShredderRecipes.getShredderResult(inp);
            boolean flag = false;

            for (int outSlot = 9; outSlot < 27; outSlot++) {
               if (this.slots[outSlot] != null
                  && this.slots[outSlot].getItem() == outp.getItem()
                  && this.slots[outSlot].getItemDamage() == outp.getItemDamage()
                  && this.slots[outSlot].stackSize + outp.stackSize <= outp.getMaxStackSize()) {
                  this.slots[outSlot].stackSize = this.slots[outSlot].stackSize + outp.stackSize;
                  this.slots[inpSlot].stackSize--;
                  flag = true;
                  break;
               }
            }

            if (!flag) {
               for (int outSlotx = 9; outSlotx < 27; outSlotx++) {
                  if (this.slots[outSlotx] == null) {
                     this.slots[outSlotx] = outp.copy();
                     this.slots[inpSlot].stackSize--;
                     break;
                  }
               }
            }

            if (this.slots[inpSlot].stackSize <= 0) {
               this.slots[inpSlot] = null;
            }
         }
      }
   }

   public boolean canProcess() {
      if (this.slots[27] != null
         && this.slots[28] != null
         && this.getGearLeft() > 0
         && this.getGearLeft() < 3
         && this.getGearRight() > 0
         && this.getGearRight() < 3) {
         for (int i = 0; i < 9; i++) {
            if (this.slots[i] != null && this.slots[i].stackSize > 0 && this.hasSpace(this.slots[i])) {
               return true;
            }
         }
      }

      return false;
   }

   public boolean hasSpace(ItemStack stack) {
      ItemStack result = ShredderRecipes.getShredderResult(stack);
      if (result != null) {
         for (int i = 9; i < 27; i++) {
            if (this.slots[i] == null) {
               return true;
            }

            if (this.slots[i] != null
               && this.slots[i].getItem().equals(result.getItem())
               && this.slots[i].stackSize + result.stackSize <= result.getMaxStackSize()) {
               return true;
            }
         }
      }

      return false;
   }

   @Override
   public void setPower(long i) {
      this.power = i;
   }

   public long getPowerScaled(long i) {
      return this.power * i / 10000L;
   }

   @Override
   public long getPower() {
      return this.power;
   }

   @Override
   public long getMaxPower() {
      return 10000L;
   }

   public int getGearLeft() {
      if (this.slots[27] == null || !(this.slots[27].getItem() instanceof ItemBlades)) {
         return 0;
      } else if (this.slots[27].getMaxDamage() == 0) {
         return 1;
      } else if (this.slots[27].getItemDamage() < this.slots[27].getItem().getMaxDamage() / 2) {
         return 1;
      } else {
         return this.slots[27].getItemDamage() != this.slots[27].getItem().getMaxDamage() ? 2 : 3;
      }
   }

   public int getGearRight() {
      if (this.slots[28] == null || !(this.slots[28].getItem() instanceof ItemBlades)) {
         return 0;
      } else if (this.slots[28].getMaxDamage() == 0) {
         return 1;
      } else if (this.slots[28].getItemDamage() < this.slots[28].getItem().getMaxDamage() / 2) {
         return 1;
      } else {
         return this.slots[28].getItemDamage() != this.slots[28].getItem().getMaxDamage() ? 2 : 3;
      }
   }

   @Override
   public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new ContainerMachineShredder(player.inventory, this);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUIMachineShredder(player.inventory, this);
   }
}

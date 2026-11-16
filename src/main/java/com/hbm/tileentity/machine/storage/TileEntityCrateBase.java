package com.hbm.tileentity.machine.storage;

import com.hbm.tileentity.IGUIProvider;
import com.hbm.tileentity.machine.TileEntityLockableBase;
import java.util.Random;
import net.minecraft.entity.monster.EntityCaveSpider;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.ISidedInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S35PacketUpdateTileEntity;
import net.minecraft.world.World;

public abstract class TileEntityCrateBase extends TileEntityLockableBase implements ISidedInventory, IGUIProvider {
   protected ItemStack[] slots;
   public String customName;
   public boolean hasSpiders = false;
   private static final int numSpiders = 3;

   public TileEntityCrateBase(int count) {
      this.slots = new ItemStack[count];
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

      this.markDirty();
   }

   public boolean hasCustomInventoryName() {
      return this.customName != null && !this.customName.isEmpty();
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
      this.worldObj.playSoundEffect(this.xCoord + 0.5, this.yCoord + 0.5, this.zCoord + 0.5, "hbm:block.crateOpen", 1.0F, 1.0F);
   }

   public void closeInventory() {
      this.worldObj.playSoundEffect(this.xCoord + 0.5, this.yCoord + 0.5, this.zCoord + 0.5, "hbm:block.crateClose", 1.0F, 1.0F);
   }

   public boolean isItemValidForSlot(int i, ItemStack stack) {
      return true;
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

            this.markDirty();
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
      this.slots = new ItemStack[this.getSizeInventory()];

      for (int i = 0; i < list.tagCount(); i++) {
         NBTTagCompound nbt1 = list.getCompoundTagAt(i);
         byte b0 = nbt1.getByte("slot");
         if (b0 >= 0 && b0 < this.slots.length) {
            this.slots[b0] = ItemStack.loadItemStackFromNBT(nbt1);
         }
      }

      this.hasSpiders = nbt.getBoolean("spiders");
      this.customName = nbt.getString("name");
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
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
      nbt.setBoolean("spiders", this.hasSpiders);
      if (this.customName != null) {
         nbt.setString("name", this.customName);
      }
   }

   public Packet getDescriptionPacket() {
      NBTTagCompound nbt = new NBTTagCompound();
      this.writeToNBT(nbt);
      return new S35PacketUpdateTileEntity(this.xCoord, this.yCoord, this.zCoord, 0, nbt);
   }

   public void onDataPacket(NetworkManager net, S35PacketUpdateTileEntity packet) {
      this.readFromNBT(packet.func_148857_g());
   }

   public int[] getAccessibleSlotsFromSide(int side) {
      int[] slots = new int[this.slots.length];
      int i = 0;

      while (i < slots.length) {
         slots[i] = i++;
      }

      return slots;
   }

   public boolean canInsertItem(int i, ItemStack itemStack, int j) {
      return this.isItemValidForSlot(i, itemStack) && !this.isLocked();
   }

   public boolean canExtractItem(int i, ItemStack itemStack, int j) {
      return !this.isLocked();
   }

   public void fillWithSpiders() {
      this.hasSpiders = true;
   }

   public static void spawnSpiders(EntityPlayer player, World worldObj, TileEntityCrateBase crate) {
      if (crate.hasSpiders) {
         Random random = new Random();

         for (int i = 0; i < 3; i++) {
            EntityCaveSpider spider = new EntityCaveSpider(worldObj);
            spider.setLocationAndAngles(
               crate.xCoord + random.nextGaussian() * 2.0, crate.yCoord + 1, crate.zCoord + random.nextGaussian() * 2.0, random.nextFloat(), 0.0F
            );
            spider.setAttackTarget(player);
            worldObj.spawnEntityInWorld(spider);
         }

         crate.hasSpiders = false;
         crate.markDirty();
      }
   }

   public static void spawnSpiders(EntityPlayer player, World worldObj, ItemStack crate) {
      if (crate.hasTagCompound() && crate.getTagCompound().getBoolean("spiders")) {
         Random random = new Random();

         for (int i = 0; i < 3; i++) {
            EntityCaveSpider spider = new EntityCaveSpider(worldObj);
            spider.setLocationAndAngles(
               player.posX + random.nextGaussian() * 2.0, player.posY + 1.0, player.posZ + random.nextGaussian() * 2.0, random.nextFloat(), 0.0F
            );
            spider.setAttackTarget(player);
            worldObj.spawnEntityInWorld(spider);
         }

         crate.getTagCompound().removeTag("spiders");
      }
   }
}

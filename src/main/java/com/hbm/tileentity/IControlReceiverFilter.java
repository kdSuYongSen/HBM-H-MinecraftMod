package com.hbm.tileentity;

import com.hbm.interfaces.IControlReceiver;
import com.hbm.interfaces.ICopiable;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

public interface IControlReceiverFilter extends IControlReceiver, ICopiable {
   void nextMode(int var1);

   @Override
   default void receiveControl(EntityPlayer player, NBTTagCompound data) {
      if (data.hasKey("slot")) {
         this.setFilterContents(data);
      }
   }

   default void setFilterContents(NBTTagCompound nbt) {
      TileEntity tile = (TileEntity)this;
      IInventory inv = (IInventory)this;
      int slot = nbt.getInteger("slot");
      int[] filterRange = this.getFilterSlots();
      if (slot >= filterRange[0] && slot < filterRange[1]) {
         NBTTagCompound stack = nbt.getCompoundTag("stack");
         ItemStack item = ItemStack.loadItemStackFromNBT(stack);
         item.stackSize = 1;
         inv.setInventorySlotContents(slot, item);
         this.nextMode(slot);
         tile.getWorldObj().markTileEntityChunkModified(tile.xCoord, tile.yCoord, tile.zCoord, tile);
      }
   }

   int[] getFilterSlots();

   @Override
   default NBTTagCompound getSettings(World world, int x, int y, int z) {
      IInventory inv = (IInventory)this;
      NBTTagCompound nbt = new NBTTagCompound();
      NBTTagList tags = new NBTTagList();
      int count = 0;

      for (int i = this.getFilterSlots()[0]; i < this.getFilterSlots()[1]; i++) {
         NBTTagCompound slotNBT = new NBTTagCompound();
         if (inv.getStackInSlot(i) != null) {
            slotNBT.setByte("slot", (byte)count);
            inv.getStackInSlot(i).writeToNBT(slotNBT);
            tags.appendTag(slotNBT);
         }

         count++;
      }

      nbt.setTag("items", tags);
      return nbt;
   }

   @Override
   default void pasteSettings(NBTTagCompound nbt, int index, World world, EntityPlayer player, int x, int y, int z) {
      TileEntity tile = (TileEntity)this;
      IInventory inv = (IInventory)this;
      NBTTagList items = nbt.getTagList("items", 10);
      int listSize = items.tagCount();
      if (listSize > 0) {
         int count = 0;

         for (int i = this.getFilterSlots()[0]; i < this.getFilterSlots()[1]; i++) {
            if (i < listSize) {
               NBTTagCompound slotNBT = items.getCompoundTagAt(count);
               byte slot = slotNBT.getByte("slot");
               ItemStack loadedStack = ItemStack.loadItemStackFromNBT(slotNBT);
               boolean router = nbt.hasKey("modes") && slot > index * 5 && slot < index * 5;
               if (loadedStack != null && index < listSize && (slot < this.getFilterSlots()[1] || router)) {
                  inv.setInventorySlotContents(slot + this.getFilterSlots()[0], ItemStack.loadItemStackFromNBT(slotNBT));
                  this.nextMode(slot);
                  tile.getWorldObj().markTileEntityChunkModified(tile.xCoord, tile.yCoord, tile.zCoord, tile);
               }
            }

            count++;
         }
      }
   }

   @Override
   default String[] infoForDisplay(World world, int x, int y, int z) {
      return new String[]{"copytool.filter"};
   }
}

package com.hbm.items;

import com.hbm.util.ItemStackUtil;
import java.io.IOException;
import java.util.Random;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.CompressedStreamTools;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.EnumChatFormatting;

public abstract class ItemInventory implements IInventory {
   public EntityPlayer player;
   public ItemStack[] slots;
   public ItemStack target;

   public void markDirty() {
      for (int i = 0; i < this.getSizeInventory(); i++) {
         if (this.getStackInSlot(i) != null && this.getStackInSlot(i).stackSize == 0) {
            this.slots[i] = null;
         }
      }

      ItemStackUtil.addStacksToNBT(this.target, this.slots);
      this.target.setTagCompound(this.checkNBT(this.target.getTagCompound()));
   }

   public NBTTagCompound checkNBT(NBTTagCompound nbt) {
      if (nbt != null && !nbt.hasNoTags()) {
         Random random = new Random();

         try {
            byte[] abyte = CompressedStreamTools.compress(nbt);
            if (abyte.length > 6000) {
               this.player
                  .addChatComponentMessage(new ChatComponentText(EnumChatFormatting.RED + "Warning: Container NBT exceeds 6kB, contents will be ejected!"));

               for (int i1 = 0; i1 < this.getSizeInventory(); i1++) {
                  ItemStack itemstack = this.getStackInSlot(i1);
                  if (itemstack != null) {
                     float f = random.nextFloat() * 0.8F + 0.1F;
                     float f1 = random.nextFloat() * 0.8F + 0.1F;
                     float f2 = random.nextFloat() * 0.8F + 0.1F;

                     while (itemstack.stackSize > 0) {
                        int j1 = random.nextInt(21) + 10;
                        if (j1 > itemstack.stackSize) {
                           j1 = itemstack.stackSize;
                        }

                        itemstack.stackSize -= j1;
                        EntityItem entityitem = new EntityItem(
                           this.player.worldObj,
                           this.player.posX + f,
                           this.player.posY + f1,
                           this.player.posZ + f2,
                           new ItemStack(itemstack.getItem(), j1, itemstack.getItemDamage())
                        );
                        if (itemstack.hasTagCompound()) {
                           entityitem.getEntityItem().setTagCompound((NBTTagCompound)itemstack.getTagCompound().copy());
                        }

                        float f3 = 0.05F;
                        entityitem.motionX = (float)random.nextGaussian() * f3 + this.player.motionX;
                        entityitem.motionY = (float)random.nextGaussian() * f3 + 0.2F + this.player.motionY;
                        entityitem.motionZ = (float)random.nextGaussian() * f3 + this.player.motionZ;
                        this.player.worldObj.spawnEntityInWorld(entityitem);
                     }
                  }
               }

               return null;
            }
         } catch (IOException var12) {
         }

         return nbt;
      } else {
         return null;
      }
   }

   public ItemStack decrStackSize(int slot, int amount) {
      ItemStack stack = this.getStackInSlot(slot);
      if (stack != null) {
         if (stack.stackSize > amount) {
            stack = stack.splitStack(amount);
            this.markDirty();
         } else {
            this.setInventorySlotContents(slot, null);
         }
      }

      return stack;
   }

   public void setInventorySlotContents(int slot, ItemStack stack) {
      if (stack != null) {
         stack.stackSize = Math.min(stack.stackSize, this.getInventoryStackLimit());
      }

      this.slots[slot] = stack;
      this.markDirty();
   }

   public ItemStack getStackInSlotOnClosing(int slot) {
      ItemStack stack = this.getStackInSlot(slot);
      this.setInventorySlotContents(slot, null);
      return stack;
   }

   public ItemStack getStackInSlot(int slot) {
      return this.slots[slot];
   }

   public boolean isUseableByPlayer(EntityPlayer player) {
      return true;
   }

   public boolean isItemValidForSlot(int slot, ItemStack stack) {
      return true;
   }

   public int getInventoryStackLimit() {
      return 64;
   }

   public void openInventory() {
      this.player.worldObj.playSoundEffect(this.player.posX, this.player.posY, this.player.posZ, "hbm:block.crateOpen", 1.0F, 0.8F);
   }

   public void closeInventory() {
      this.player.worldObj.playSoundEffect(this.player.posX, this.player.posY, this.player.posZ, "hbm:block.crateClose", 1.0F, 0.8F);
   }
}

package com.hbm.tileentity.machine;

import com.hbm.items.ModItems;
import com.hbm.items.tool.ItemKey;
import com.hbm.main.MainRegistry;
import com.hbm.tileentity.TileEntityLoadedBase;
import com.hbm.util.ArmorUtil;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

public abstract class TileEntityLockableBase extends TileEntityLoadedBase {
   protected int lock;
   private boolean isLocked = false;
   protected double lockMod = 0.1;
   public boolean cheesable = true;

   public boolean isLocked() {
      return this.isLocked;
   }

   public void lock() {
      if (this.lock == 0) {
         MainRegistry.logger.error("A block has been set to locked state before setting pins, this should not happen and may cause errors! " + this.toString());
      }

      this.isLocked = true;
      this.markDirty();
   }

   public void unlock() {
      this.isLocked = false;
      this.markDirty();
   }

   public void setPins(int pins) {
      this.lock = pins;
      this.markDirty();
   }

   public int getPins() {
      return this.lock;
   }

   public void setMod(double mod) {
      this.lockMod = mod;
      this.markDirty();
   }

   public double getMod() {
      return this.lockMod;
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.lock = nbt.getInteger("lock");
      this.cheesable = nbt.getBoolean("cheesable");
      this.isLocked = nbt.getBoolean("isLocked");
      this.lockMod = nbt.getDouble("lockMod");
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setInteger("lock", this.lock);
      nbt.setBoolean("cheesable", this.cheesable);
      nbt.setBoolean("isLocked", this.isLocked);
      nbt.setDouble("lockMod", this.lockMod);
   }

   @Override
   public void serialize(ByteBuf buf) {
      super.serialize(buf);
      buf.writeInt(this.lock);
      buf.writeBoolean(this.cheesable);
      buf.writeBoolean(this.isLocked);
      buf.writeDouble(this.lockMod);
   }

   @Override
   public void deserialize(ByteBuf buf) {
      super.deserialize(buf);
      this.lock = buf.readInt();
      this.cheesable = buf.readBoolean();
      this.isLocked = buf.readBoolean();
      this.lockMod = buf.readDouble();
   }

   public boolean canAccess(EntityPlayer player) {
      if (!this.isLocked) {
         return true;
      } else if (player == null) {
         return false;
      } else {
         ItemStack stack = player.getHeldItem();
         if (stack != null && stack.getItem() instanceof ItemKey && ItemKey.getPins(stack) == this.lock) {
            this.worldObj.playSoundAtEntity(player, "hbm:block.lockOpen", 1.0F, 1.0F);
            return true;
         } else if (stack != null && stack.getItem() == ModItems.key_red) {
            this.worldObj.playSoundAtEntity(player, "hbm:block.lockOpen", 1.0F, 1.0F);
            return true;
         } else {
            return this.tryPick(player);
         }
      }
   }

   private boolean tryPick(EntityPlayer player) {
      boolean canPick = false;
      ItemStack stack = player.getHeldItem();
      double chanceOfSuccess = this.lockMod * 100.0;
      if (stack != null
         && stack.getItem() == ModItems.pin
         && (player.inventory.hasItem(ModItems.screwdriver) || player.inventory.hasItem(ModItems.screwdriver_desh))) {
         stack.stackSize--;
         canPick = true;
      }

      if (stack != null && (stack.getItem() == ModItems.screwdriver || stack.getItem() == ModItems.screwdriver_desh) && player.inventory.hasItem(ModItems.pin)) {
         player.inventory.consumeInventoryItem(ModItems.pin);
         player.inventoryContainer.detectAndSendChanges();
         canPick = true;
      }

      if (canPick) {
         if (ArmorUtil.checkArmorPiece(player, ModItems.jackt, 2) || ArmorUtil.checkArmorPiece(player, ModItems.jackt2, 2)) {
            chanceOfSuccess *= 100.0;
         }

         double rand = player.worldObj.rand.nextDouble() * 100.0;
         if (chanceOfSuccess > rand) {
            this.worldObj.playSoundAtEntity(player, "hbm:item.pinUnlock", 1.0F, 1.0F);
            return true;
         }

         this.worldObj.playSoundAtEntity(player, "hbm:item.pinBreak", 1.0F, 0.8F + player.worldObj.rand.nextFloat() * 0.2F);
      }

      return false;
   }
}

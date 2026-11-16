package com.hbm.entity.item;

import com.google.common.collect.ImmutableSet;
import com.google.common.collect.UnmodifiableIterator;
import com.hbm.entity.logic.IChunkLoader;
import com.hbm.inventory.FluidStack;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.items.ModItems;
import com.hbm.main.MainRegistry;
import com.hbm.util.ChunkShapeHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.world.ChunkCoordIntPair;
import net.minecraft.world.World;
import net.minecraftforge.common.ForgeChunkManager;
import net.minecraftforge.common.ForgeChunkManager.Ticket;
import net.minecraftforge.common.ForgeChunkManager.Type;

public class EntityDeliveryDrone extends EntityDroneBase implements IInventory, IChunkLoader {
   protected ItemStack[] slots = new ItemStack[this.getSizeInventory()];
   public FluidStack fluid;
   protected boolean chunkLoading = false;
   private Ticket loaderTicket;

   public EntityDeliveryDrone(World world) {
      super(world);
   }

   @Override
   public boolean hitByEntity(Entity attacker) {
      if (this.isDead) {
         return false;
      } else {
         if (attacker instanceof EntityPlayer && !this.worldObj.isRemote) {
            this.setDead();

            for (ItemStack stack : this.slots) {
               if (stack != null) {
                  this.entityDropItem(stack, 1.0F);
               }
            }

            int meta = 0;
            if (this.dataWatcher.getWatchableObjectByte(11) == 1) {
               meta = 2;
            }

            if (this.chunkLoading) {
               meta++;
            }

            this.entityDropItem(new ItemStack(ModItems.drone, 1, meta), 1.0F);
         }

         return false;
      }
   }

   @Override
   protected void entityInit() {
      super.entityInit();
      this.dataWatcher.addObject(11, new Byte((byte)0));
   }

   public void setChunkLoading() {
      this.init(ForgeChunkManager.requestTicket(MainRegistry.instance, this.worldObj, Type.ENTITY));
      this.chunkLoading = true;
   }

   @Override
   public double getSpeed() {
      return this.dataWatcher.getWatchableObjectByte(11) == 1 ? 1.125 : 0.375;
   }

   @Override
   protected void writeEntityToNBT(NBTTagCompound nbt) {
      super.writeEntityToNBT(nbt);
      NBTTagList nbttaglist = new NBTTagList();

      for (int i = 0; i < this.slots.length; i++) {
         if (this.slots[i] != null) {
            NBTTagCompound nbttagcompound1 = new NBTTagCompound();
            nbttagcompound1.setByte("Slot", (byte)i);
            this.slots[i].writeToNBT(nbttagcompound1);
            nbttaglist.appendTag(nbttagcompound1);
         }
      }

      nbt.setTag("Items", nbttaglist);
      if (this.fluid != null) {
         nbt.setInteger("fluidType", this.fluid.type.getID());
         nbt.setInteger("fluidAmount", this.fluid.fill);
      }

      nbt.setByte("load", this.dataWatcher.getWatchableObjectByte(11));
      nbt.setBoolean("chunkLoading", this.chunkLoading);
   }

   @Override
   protected void readEntityFromNBT(NBTTagCompound nbt) {
      super.readEntityFromNBT(nbt);
      NBTTagList nbttaglist = nbt.getTagList("Items", 10);
      this.slots = new ItemStack[this.getSizeInventory()];

      for (int i = 0; i < nbttaglist.tagCount(); i++) {
         NBTTagCompound nbttagcompound1 = nbttaglist.getCompoundTagAt(i);
         int j = nbttagcompound1.getByte("Slot") & 255;
         if (j >= 0 && j < this.slots.length) {
            this.slots[j] = ItemStack.loadItemStackFromNBT(nbttagcompound1);
         }
      }

      if (nbt.hasKey("fluidType")) {
         FluidType type = Fluids.fromNameCompat(nbt.getString("fluidType"));
         if (type != Fluids.NONE) {
            nbt.removeTag(nbt.getString("fluidType"));
         } else {
            type = Fluids.fromID(nbt.getInteger("fluidType"));
         }

         this.fluid = new FluidStack(type, nbt.getInteger("fluidAmount"));
      }

      this.dataWatcher.updateObject(11, nbt.getByte("load"));
      if (nbt.getBoolean("chunkLoading")) {
         this.setChunkLoading();
      }
   }

   public ItemStack getStackInSlot(int slot) {
      return this.slots[slot];
   }

   public ItemStack decrStackSize(int slot, int amount) {
      if (this.slots[slot] != null) {
         if (this.slots[slot].stackSize <= amount) {
            ItemStack itemstack = this.slots[slot];
            this.slots[slot] = null;
            return itemstack;
         } else {
            ItemStack itemstack = this.slots[slot].splitStack(amount);
            if (this.slots[slot].stackSize == 0) {
               this.slots[slot] = null;
            }

            return itemstack;
         }
      } else {
         return null;
      }
   }

   public ItemStack getStackInSlotOnClosing(int slot) {
      if (this.slots[slot] != null) {
         ItemStack itemstack = this.slots[slot];
         this.slots[slot] = null;
         return itemstack;
      } else {
         return null;
      }
   }

   public void setInventorySlotContents(int slot, ItemStack stack) {
      this.slots[slot] = stack;
      if (stack != null && stack.stackSize > this.getInventoryStackLimit()) {
         stack.stackSize = this.getInventoryStackLimit();
      }
   }

   public int getSizeInventory() {
      return 18;
   }

   public String getInventoryName() {
      return "container.drone";
   }

   public int getInventoryStackLimit() {
      return 64;
   }

   public boolean hasCustomInventoryName() {
      return false;
   }

   public boolean isUseableByPlayer(EntityPlayer player) {
      return false;
   }

   public boolean isItemValidForSlot(int slot, ItemStack stack) {
      return false;
   }

   public void markDirty() {
   }

   public void openInventory() {
   }

   public void closeInventory() {
   }

   @Override
   protected void loadNeighboringChunks() {
      if (!this.worldObj.isRemote && this.loaderTicket != null) {
         UnmodifiableIterator var1 = ImmutableSet.copyOf(this.loaderTicket.getChunkList()).iterator();

         while (var1.hasNext()) {
            ChunkCoordIntPair chunk = (ChunkCoordIntPair)var1.next();
            ForgeChunkManager.unforceChunk(this.loaderTicket, chunk);
         }

         for (ChunkCoordIntPair chunk : ChunkShapeHelper.getChunksAlongLineSegment(
            (int)Math.floor(this.posX), (int)Math.floor(this.posZ), (int)Math.floor(this.posX + this.motionX), (int)Math.floor(this.posZ + this.motionZ), 8.0
         )) {
            ForgeChunkManager.forceChunk(this.loaderTicket, chunk);
         }
      }
   }

   public void setDead() {
      super.setDead();
      this.clearChunkLoader();
   }

   public void clearChunkLoader() {
      if (!this.worldObj.isRemote && this.loaderTicket != null) {
         ForgeChunkManager.releaseTicket(this.loaderTicket);
         this.loaderTicket = null;
      }
   }

   @Override
   public void init(Ticket ticket) {
      if (!this.worldObj.isRemote && ticket != null) {
         if (this.loaderTicket == null) {
            this.loaderTicket = ticket;
            this.loaderTicket.bindEntity(this);
            this.loaderTicket.getModData();
         }

         this.loadNeighboringChunks();
      }
   }
}

package com.hbm.entity.item;

import api.hbm.conveyor.IConveyorItem;
import api.hbm.conveyor.IEnterableBlock;
import com.hbm.util.fauxpointtwelve.BlockPos;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class EntityMovingItem extends EntityMovingConveyorObject implements IConveyorItem {
   public EntityItem cacheForRender = null;

   public EntityMovingItem(World p_i1582_1_) {
      super(p_i1582_1_);
      this.setSize(0.375F, 0.375F);
   }

   public void setItemStack(ItemStack stack) {
      this.getDataWatcher().updateObject(10, stack);
      this.getDataWatcher().setObjectWatched(10);
   }

   @Override
   public ItemStack getItemStack() {
      ItemStack stack = this.getDataWatcher().getWatchableObjectItemStack(10);
      return stack == null ? new ItemStack(Blocks.stone) : stack;
   }

   public boolean interactFirst(EntityPlayer player) {
      if (!this.worldObj.isRemote && !this.isDead && player.inventory.addItemStackToInventory(this.getItemStack().copy())) {
         player.inventoryContainer.detectAndSendChanges();
         this.setDead();
      }

      return false;
   }

   @Override
   public boolean hitByEntity(Entity attacker) {
      if (!this.worldObj.isRemote && !this.isDead) {
         this.setDead();
         this.worldObj.spawnEntityInWorld(new EntityItem(this.worldObj, this.posX, this.posY, this.posZ, this.getItemStack()));
      }

      return false;
   }

   public boolean attackEntityFrom(DamageSource source, float amount) {
      this.hitByEntity(source.getEntity());
      return true;
   }

   protected void entityInit() {
      this.getDataWatcher().addObjectByDataType(10, 5);
   }

   @Override
   public void onUpdate() {
      super.onUpdate();
      if (this.worldObj.isRemote) {
         ItemStack item = this.getItemStack();
         if (this.cacheForRender == null) {
            this.cacheForRender = new EntityItem(this.worldObj, 0.0, 0.0, 0.0, item);
         }

         if (!ItemStack.areItemStacksEqual(this.cacheForRender.getEntityItem(), item)) {
            this.cacheForRender.setEntityItemStack(item);
         }
      }
   }

   protected void readEntityFromNBT(NBTTagCompound nbt) {
      NBTTagCompound compound = nbt.getCompoundTag("Item");
      this.setItemStack(ItemStack.loadItemStackFromNBT(compound));
      ItemStack stack = this.getDataWatcher().getWatchableObjectItemStack(10);
      if (stack == null || stack.stackSize <= 0) {
         this.setDead();
      }
   }

   protected void writeEntityToNBT(NBTTagCompound nbt) {
      if (this.getItemStack() != null) {
         nbt.setTag("Item", this.getItemStack().writeToNBT(new NBTTagCompound()));
      }
   }

   @Override
   public void enterBlock(IEnterableBlock enterable, BlockPos pos, ForgeDirection dir) {
      if (!this.isDead) {
         if (enterable.canItemEnter(this.worldObj, pos.getX(), pos.getY(), pos.getZ(), dir, this)) {
            enterable.onItemEnter(this.worldObj, pos.getX(), pos.getY(), pos.getZ(), dir, this);
            this.setDead();
         }
      }
   }

   @Override
   public boolean onLeaveConveyor() {
      if (this.isDead) {
         return true;
      } else {
         this.setDead();
         EntityItem item = new EntityItem(
            this.worldObj, this.posX + this.motionX * 2.0, this.posY + this.motionY * 2.0, this.posZ + this.motionZ * 2.0, this.getItemStack()
         );
         item.lifespan = 1200;
         item.motionX = this.motionX * 2.0;
         item.motionY = 0.1;
         item.motionZ = this.motionZ * 2.0;
         item.velocityChanged = true;
         this.worldObj.spawnEntityInWorld(item);
         return true;
      }
   }
}

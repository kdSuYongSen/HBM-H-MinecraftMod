package com.hbm.entity.grenade;

import com.hbm.entity.effect.EntityMist;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.Fluids;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.Item;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

public class EntityDisperserCanister extends EntityGrenadeBase {
   public EntityDisperserCanister(World world) {
      super(world);
   }

   public EntityDisperserCanister(World world, EntityLivingBase living) {
      super(world, living);
   }

   public EntityDisperserCanister(World world, double x, double y, double z) {
      super(world, x, y, z);
   }

   public EntityDisperserCanister setFluid(int id) {
      this.dataWatcher.updateObject(12, id);
      return this;
   }

   protected void entityInit() {
      this.dataWatcher.addObject(12, 0);
      this.dataWatcher.addObject(13, 0);
   }

   public EntityDisperserCanister setType(int id) {
      this.dataWatcher.updateObject(13, id);
      return this;
   }

   public FluidType getFluid() {
      return Fluids.fromID(this.dataWatcher.getWatchableObjectInt(12));
   }

   public Item getType() {
      return Item.getItemById(this.dataWatcher.getWatchableObjectInt(13));
   }

   @Override
   public void explode() {
      if (!this.worldObj.isRemote) {
         EntityMist mist = new EntityMist(this.worldObj);
         mist.setType(this.getFluid());
         mist.setPosition(this.posX, this.posY, this.posZ);
         mist.setArea(10.0F, 5.0F);
         mist.setDuration(80);
         this.worldObj.spawnEntityInWorld(mist);
         this.setDead();
      }
   }

   public void writeEntityToNBT(NBTTagCompound nbt) {
      super.writeEntityToNBT(nbt);
      nbt.setInteger("fluid", this.dataWatcher.getWatchableObjectInt(12));
      nbt.setInteger("item", this.dataWatcher.getWatchableObjectInt(13));
   }

   public void readEntityFromNBT(NBTTagCompound nbt) {
      super.readEntityFromNBT(nbt);
      this.dataWatcher.updateObject(12, nbt.getInteger("fluid"));
      this.dataWatcher.updateObject(13, nbt.getInteger("item"));
   }
}

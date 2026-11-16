package com.hbm.entity.effect;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.entity.Entity;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

public class EntityCloudTom extends Entity {
   public int maxAge = 100;
   public int age;

   public EntityCloudTom(World p_i1582_1_) {
      super(p_i1582_1_);
      this.setSize(1.0F, 4.0F);
      this.ignoreFrustumCheck = true;
      this.isImmuneToFire = true;
      this.age = 0;
   }

   protected void entityInit() {
      this.dataWatcher.addObject(16, 0);
   }

   @SideOnly(Side.CLIENT)
   public int getBrightnessForRender(float p_70070_1_) {
      return 15728880;
   }

   public float getBrightness(float p_70013_1_) {
      return 1.0F;
   }

   public EntityCloudTom(World p_i1582_1_, int maxAge) {
      super(p_i1582_1_);
      this.setSize(20.0F, 40.0F);
      this.isImmuneToFire = true;
      this.setMaxAge(maxAge);
   }

   public void onUpdate() {
      this.age++;
      this.worldObj.lastLightningBolt = 2;
      if (this.age >= this.getMaxAge()) {
         this.setDead();
      }
   }

   protected void readEntityFromNBT(NBTTagCompound p_70037_1_) {
      this.age = p_70037_1_.getShort("age");
   }

   protected void writeEntityToNBT(NBTTagCompound p_70014_1_) {
      p_70014_1_.setShort("age", (short)this.age);
   }

   public void setMaxAge(int i) {
      this.dataWatcher.updateObject(16, i);
   }

   public int getMaxAge() {
      return this.dataWatcher.getWatchableObjectInt(16);
   }

   @SideOnly(Side.CLIENT)
   public boolean isInRangeToRenderDist(double distance) {
      return true;
   }
}

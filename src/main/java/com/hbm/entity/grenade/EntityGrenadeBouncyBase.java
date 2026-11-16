package com.hbm.entity.grenade;

import com.hbm.config.GeneralConfig;
import com.hbm.main.MainRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IProjectile;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import org.apache.logging.log4j.Level;

public abstract class EntityGrenadeBouncyBase extends Entity implements IProjectile {
   protected EntityLivingBase thrower;
   protected String throwerName;
   protected int timer = 0;

   public EntityGrenadeBouncyBase(World world) {
      super(world);
      this.setSize(0.25F, 0.25F);
   }

   public EntityGrenadeBouncyBase(World world, EntityLivingBase living) {
      super(world);
      this.thrower = living;
      this.setSize(0.25F, 0.25F);
      this.setLocationAndAngles(living.posX, living.posY + living.getEyeHeight(), living.posZ, living.rotationYaw, living.rotationPitch);
      this.posX = this.posX - MathHelper.cos(this.rotationYaw / 180.0F * (float) Math.PI) * 0.16F;
      this.posY -= 0.1F;
      this.posZ = this.posZ - MathHelper.sin(this.rotationYaw / 180.0F * (float) Math.PI) * 0.16F;
      this.setPosition(this.posX, this.posY, this.posZ);
      this.yOffset = 0.0F;
      float f = 0.4F;
      this.motionX = -MathHelper.sin(this.rotationYaw / 180.0F * (float) Math.PI) * MathHelper.cos(this.rotationPitch / 180.0F * (float) Math.PI) * f;
      this.motionZ = MathHelper.cos(this.rotationYaw / 180.0F * (float) Math.PI) * MathHelper.cos(this.rotationPitch / 180.0F * (float) Math.PI) * f;
      this.motionY = -MathHelper.sin((this.rotationPitch + this.func_70183_g()) / 180.0F * (float) Math.PI) * f;
      this.setThrowableHeading(this.motionX, this.motionY, this.motionZ, this.func_70182_d(), 1.0F);
      this.rotationPitch = 0.0F;
      this.prevRotationPitch = 0.0F;
   }

   public EntityGrenadeBouncyBase(World world, double posX, double posY, double posZ) {
      super(world);
      this.setSize(0.25F, 0.25F);
      this.setPosition(posX, posY, posZ);
      this.yOffset = 0.0F;
   }

   protected void entityInit() {
   }

   @SideOnly(Side.CLIENT)
   public boolean isInRangeToRenderDist(double p_70112_1_) {
      double d1 = this.boundingBox.getAverageEdgeLength() * 4.0;
      d1 *= 64.0;
      return p_70112_1_ < d1 * d1;
   }

   protected float func_70182_d() {
      return 1.5F;
   }

   protected float func_70183_g() {
      return 0.0F;
   }

   protected float getGravityVelocity() {
      return 0.03F;
   }

   public void setThrowableHeading(double motionX, double motionY, double motionZ, float f0, float f1) {
      float f2 = MathHelper.sqrt_double(motionX * motionX + motionY * motionY + motionZ * motionZ);
      motionX /= f2;
      motionY /= f2;
      motionZ /= f2;
      motionX += this.rand.nextGaussian() * 0.0075F * f1;
      motionY += this.rand.nextGaussian() * 0.0075F * f1;
      motionZ += this.rand.nextGaussian() * 0.0075F * f1;
      motionX *= f0;
      motionY *= f0;
      motionZ *= f0;
      this.motionX = motionX;
      this.motionY = motionY;
      this.motionZ = motionZ;
      this.prevRotationYaw = this.rotationYaw = (float)(Math.atan2(motionX, motionZ) * 180.0 / Math.PI);
   }

   @SideOnly(Side.CLIENT)
   public void setVelocity(double motionX, double motionY, double motionZ) {
      this.motionX = motionX;
      this.motionY = motionY;
      this.motionZ = motionZ;
      if (this.prevRotationPitch == 0.0F && this.prevRotationYaw == 0.0F) {
         this.prevRotationYaw = this.rotationYaw = (float)(Math.atan2(motionX, motionZ) * 180.0 / Math.PI);
      }
   }

   public void onUpdate() {
      super.onUpdate();
      this.lastTickPosX = this.posX;
      this.lastTickPosY = this.posY;
      this.lastTickPosZ = this.posZ;
      this.prevRotationPitch = this.rotationPitch;
      this.rotationPitch = (float)(this.rotationPitch - Vec3.createVectorHelper(this.motionX, this.motionY, this.motionZ).lengthVector() * 25.0);
      boolean bounce = false;
      Vec3 vec3 = Vec3.createVectorHelper(this.posX, this.posY, this.posZ);
      Vec3 vec31 = Vec3.createVectorHelper(this.posX + this.motionX, this.posY + this.motionY, this.posZ + this.motionZ);
      MovingObjectPosition movingobjectposition = this.worldObj.func_147447_a(vec3, vec31, false, true, false);
      if (movingobjectposition != null) {
         vec31 = Vec3.createVectorHelper(movingobjectposition.hitVec.xCoord, movingobjectposition.hitVec.yCoord, movingobjectposition.hitVec.zCoord);
         this.posX = this.posX + (movingobjectposition.hitVec.xCoord - this.posX) * 0.6;
         this.posY = this.posY + (movingobjectposition.hitVec.yCoord - this.posY) * 0.6;
         this.posZ = this.posZ + (movingobjectposition.hitVec.zCoord - this.posZ) * 0.6;
         switch (movingobjectposition.sideHit) {
            case 0:
            case 1:
               this.motionY *= -1.0;
               break;
            case 2:
            case 3:
               this.motionZ *= -1.0;
               break;
            case 4:
            case 5:
               this.motionX *= -1.0;
         }

         bounce = true;
         Vec3 mot = Vec3.createVectorHelper(this.motionX, this.motionY, this.motionZ);
         if (mot.lengthVector() > 0.05) {
            this.worldObj.playSoundAtEntity(this, "hbm:weapon.gBounce", 2.0F, 1.0F);
         }

         this.motionX = this.motionX * this.getBounceMod();
         this.motionY = this.motionY * this.getBounceMod();
         this.motionZ = this.motionZ * this.getBounceMod();
      }

      if (!bounce) {
         this.posX = this.posX + this.motionX;
         this.posY = this.posY + this.motionY;
         this.posZ = this.posZ + this.motionZ;
      }

      this.rotationYaw = (float)(Math.atan2(this.motionX, this.motionZ) * 180.0 / Math.PI);

      while (this.rotationYaw - this.prevRotationYaw < -180.0F) {
         this.prevRotationYaw -= 360.0F;
      }

      while (this.rotationYaw - this.prevRotationYaw >= 180.0F) {
         this.prevRotationYaw += 360.0F;
      }

      this.rotationYaw = this.prevRotationYaw + (this.rotationYaw - this.prevRotationYaw) * 0.2F;
      float f2 = 0.99F;
      float f3 = this.getGravityVelocity();
      if (this.isInWater()) {
         for (int i = 0; i < 4; i++) {
            float f4 = 0.25F;
            this.worldObj
               .spawnParticle(
                  "bubble",
                  this.posX - this.motionX * f4,
                  this.posY - this.motionY * f4,
                  this.posZ - this.motionZ * f4,
                  this.motionX,
                  this.motionY,
                  this.motionZ
               );
         }

         f2 = 0.8F;
      }

      this.motionX *= f2;
      this.motionY *= f2;
      this.motionZ *= f2;
      this.motionY -= f3;
      this.setPosition(this.posX, this.posY, this.posZ);
      this.timer++;
      if (this.timer >= this.getMaxTimer() && !this.worldObj.isRemote) {
         this.explode();
         String s = "null";
         if (this.thrower != null && this.thrower instanceof EntityPlayer) {
            s = ((EntityPlayer)this.thrower).getDisplayName();
         }

         if (GeneralConfig.enableExtendedLogging) {
            MainRegistry.logger
               .log(Level.INFO, "[GREN] Set off grenade at " + (int)this.posX + " / " + (int)this.posY + " / " + (int)this.posZ + " by " + s + "!");
         }
      }
   }

   protected void readEntityFromNBT(NBTTagCompound nbt) {
      this.timer = nbt.getInteger("timer");
   }

   protected void writeEntityToNBT(NBTTagCompound nbt) {
      nbt.setInteger("timer", this.timer);
   }

   @SideOnly(Side.CLIENT)
   public float getShadowSize() {
      return 0.0F;
   }

   public EntityLivingBase getThrower() {
      if (this.thrower == null && this.throwerName != null && this.throwerName.length() > 0) {
         this.thrower = this.worldObj.getPlayerEntityByName(this.throwerName);
      }

      return this.thrower;
   }

   public abstract void explode();

   protected abstract int getMaxTimer();

   protected abstract double getBounceMod();
}

package com.hbm.entity.mob.glyphid;

import com.hbm.main.ResourceManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

public class EntityGlyphidBrawler extends EntityGlyphid {
   public int timer = 0;
   protected Entity lastTarget;
   protected double lastX;
   protected double lastY;
   protected double lastZ;

   public EntityGlyphidBrawler(World world) {
      super(world);
      this.setSize(2.0F, 1.125F);
   }

   @Override
   public void onUpdate() {
      super.onUpdate();
      Entity e = this.getEntityToAttack();
      if (e != null && this.isEntityAlive()) {
         this.lastX = e.posX;
         this.lastY = e.posY;
         this.lastZ = e.posZ;
         if (--this.timer <= 0) {
            this.leap();
            this.timer = 80 + this.worldObj.rand.nextInt(30);
         }
      }
   }

   public void leap() {
      if (!this.worldObj.isRemote && this.entityToAttack instanceof EntityLivingBase && this.getDistanceToEntity(this.entityToAttack) < 20.0F) {
         Entity e = this.getEntityToAttack();
         double velX = e.posX - this.lastX;
         double velY = e.posY - this.lastY;
         double velZ = e.posZ - this.lastZ;
         if (this.lastTarget != e) {
            velZ = 0.0;
            velY = 0.0;
            velX = 0.0;
         }

         int prediction = 60;
         Vec3 delta = Vec3.createVectorHelper(
            e.posX - this.posX + velX * prediction, e.posY + e.height / 2.0F - (this.posY + 1.0) + velY * prediction, e.posZ - this.posZ + velZ * prediction
         );
         double len = delta.lengthVector();
         if (len < 3.0) {
            return;
         }

         double targetYaw = -Math.atan2(delta.xCoord, delta.zCoord);
         double x = Math.sqrt(delta.xCoord * delta.xCoord + delta.zCoord * delta.zCoord);
         double y = delta.yCoord;
         double v0 = 1.5;
         double v02 = v0 * v0;
         double g = 0.01;
         double targetPitch = Math.atan((v02 + Math.sqrt(v02 * v02 - g * (g * x * x + 2.0 * y * v02)) * 1.0) / (g * x));
         Vec3 fireVec = null;
         if (!Double.isNaN(targetPitch)) {
            fireVec = Vec3.createVectorHelper(v0, 0.0, 0.0);
            fireVec.rotateAroundZ((float)(-targetPitch / 3.5));
            fireVec.rotateAroundY((float)(-(targetYaw + (Math.PI / 2))));
         }

         if (fireVec != null) {
            this.setThrowableHeading(fireVec.xCoord, fireVec.yCoord, fireVec.zCoord, (float)v0, this.rand.nextFloat());
         }
      }
   }

   public void setThrowableHeading(double motionX, double motionY, double motionZ, float velocity, float inaccuracy) {
      float throwLen = MathHelper.sqrt_double(motionX * motionX + motionY * motionY + motionZ * motionZ);
      motionX /= throwLen;
      motionY /= throwLen;
      motionZ /= throwLen;
      motionX += this.rand.nextGaussian() * 0.0075 * inaccuracy;
      motionY += this.rand.nextGaussian() * 0.0075 * inaccuracy;
      motionZ += this.rand.nextGaussian() * 0.0075 * inaccuracy;
      motionX *= velocity;
      motionY *= velocity;
      motionZ *= velocity;
      this.motionX = motionX;
      this.motionY = motionY;
      this.motionZ = motionZ;
      float hyp = MathHelper.sqrt_double(motionX * motionX + motionZ * motionZ);
      this.prevRotationYaw = this.rotationYaw = (float)(Math.atan2(motionX, motionZ) * 180.0 / Math.PI);
      this.prevRotationPitch = this.rotationPitch = (float)(Math.atan2(motionY, hyp) * 180.0 / Math.PI);
   }

   @Override
   public ResourceLocation getSkin() {
      return ResourceManager.glyphid_brawler_tex;
   }

   @Override
   public double getScale() {
      return 1.25;
   }

   @Override
   protected void applyEntityAttributes() {
      super.applyEntityAttributes();
      this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(GlyphidStats.getStats().getBrawler().health);
      this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(GlyphidStats.getStats().getBrawler().speed);
      this.getEntityAttribute(SharedMonsterAttributes.attackDamage).setBaseValue(GlyphidStats.getStats().getBrawler().damage);
   }

   @Override
   public GlyphidStats.StatBundle getStats() {
      return GlyphidStats.getStats().statsBrawler;
   }

   @Override
   public boolean attackEntityFrom(DamageSource source, float amount) {
      return source == DamageSource.fall && amount <= 10.0F ? false : super.attackEntityFrom(source, amount);
   }

   @Override
   public boolean isArmorBroken(float amount) {
      return this.rand.nextInt(100) <= Math.min(Math.pow(amount * 0.25, 2.0), 100.0);
   }
}

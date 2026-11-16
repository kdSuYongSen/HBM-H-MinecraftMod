package com.hbm.entity.mob.botprime;

import com.hbm.entity.mob.ai.EntityAINearestAttackableTargetNT;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class EntityBOTPrimeBody extends EntityBOTPrimeBase {
   public EntityBOTPrimeBody(World world) {
      super(world);
      this.rangeForParts = 70.0;
      this.segmentDistance = 3.5;
      this.maxBodySpeed = 1.4;
      this.targetTasks.addTask(1, new EntityAINearestAttackableTargetNT(this, EntityPlayer.class, 0, false, false, this.selector, 128.0));
   }

   protected void entityInit() {
      super.entityInit();
      this.dataWatcher.addObject(17, (byte)0);
   }

   @Override
   public float getAttackStrength(Entity target) {
      return target instanceof EntityLivingBase ? ((EntityLivingBase)target).getHealth() * 0.75F : 100.0F;
   }

   public boolean isPotionApplicable(PotionEffect potion) {
      return false;
   }

   protected void updateAITasks() {
      this.updateEntityActionState();
      this.targetTasks.onUpdateTasks();
      this.updateMovement();
      if (this.didCheck) {
         if (this.targetedEntity == null || !this.targetedEntity.isEntityAlive()) {
            this.setHealth(this.getHealth() - 1999.0F);
         }

         if ((this.followed == null || !this.followed.isEntityAlive()) && this.rand.nextInt(60) == 0) {
            this.worldObj.createExplosion(this, this.posX, this.posY, this.posZ, 2.0F, false);
         }
      }

      if (this.followed != null && this.followed.isEntityAlive() && this.getAttackTarget() != null) {
         if (this.canEntityBeSeenThroughNonSolids(this.getAttackTarget())) {
            this.attackCounter++;
            if (this.attackCounter == 10) {
               this.laserAttack(this.getAttackTarget(), false);
               this.attackCounter = -20;
            }
         } else if (this.attackCounter > 0) {
            this.attackCounter--;
         }
      } else if (this.attackCounter > 0) {
         this.attackCounter--;
      }

      if (this.targetedEntity != null) {
         double dx = this.targetedEntity.posX - this.posX;
         double dy = this.targetedEntity.posY - this.posY;
         double dz = this.targetedEntity.posZ - this.posZ;
         float f3 = MathHelper.sqrt_double(dx * dx + dz * dz);
         this.prevRotationYaw = this.rotationYaw = (float)(Math.atan2(dx, dz) * 180.0 / Math.PI);
         this.prevRotationPitch = this.rotationPitch = (float)(Math.atan2(dy, f3) * 180.0 / Math.PI);
      }
   }

   public void onUpdate() {
      super.onUpdate();
      if (this.targetedEntity != null) {
         double dx = this.targetedEntity.posX - this.posX;
         double dy = this.targetedEntity.posY - this.posY;
         double dz = this.targetedEntity.posZ - this.posZ;
         float f3 = MathHelper.sqrt_double(dx * dx + dz * dz);
         this.prevRotationYaw = this.rotationYaw = (float)(Math.atan2(dx, dz) * 180.0 / Math.PI);
         this.prevRotationPitch = this.rotationPitch = (float)(Math.atan2(dy, f3) * 180.0 / Math.PI);
      }
   }

   @Override
   public void writeEntityToNBT(NBTTagCompound nbt) {
      super.writeEntityToNBT(nbt);
      nbt.setInteger("partID", this.getPartNumber());
   }

   @Override
   public void readEntityFromNBT(NBTTagCompound nbt) {
      super.readEntityFromNBT(nbt);
      this.setPartNumber(nbt.getInteger("partID"));
   }
}

package com.hbm.entity.mob.ai;

import com.hbm.entity.projectile.EntityBulletBaseMK4;
import com.hbm.items.weapon.sedna.factory.XFactory762mm;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.util.Vec3;

public class EntityAIMaskmanMinigun extends EntityAIBase {
   private EntityCreature owner;
   private EntityLivingBase target;
   int delay;
   int timer;

   public EntityAIMaskmanMinigun(EntityCreature owner, boolean checkSight, boolean nearbyOnly, int delay) {
      this.owner = owner;
      this.delay = delay;
      this.timer = delay;
   }

   public boolean shouldExecute() {
      EntityLivingBase entity = this.owner.getAttackTarget();
      if (entity != null && entity.isEntityAlive()) {
         this.target = entity;
         double dist = Vec3.createVectorHelper(this.target.posX - this.owner.posX, this.target.posY - this.owner.posY, this.target.posZ - this.owner.posZ)
            .lengthVector();
         return dist > 5.0 && dist < 10.0;
      } else {
         return false;
      }
   }

   public boolean continueExecuting() {
      return this.shouldExecute() || !this.owner.getNavigator().noPath();
   }

   public void updateTask() {
      this.timer--;
      if (this.target != null) {
         this.owner.getLookHelper().setLookPositionWithEntity(this.target, 15.0F, 15.0F);
      }

      if (this.timer <= 0) {
         this.timer = this.delay;
         EntityBulletBaseMK4 bullet = new EntityBulletBaseMK4(this.owner, XFactory762mm.r762_fmj, 5.0F, 0.075F, -1.5, -1.5, 0.0);
         this.owner.worldObj.spawnEntityInWorld(bullet);
         this.owner.playSound("hbm:weapon.calShoot", 1.0F, 1.0F);
      }
   }
}

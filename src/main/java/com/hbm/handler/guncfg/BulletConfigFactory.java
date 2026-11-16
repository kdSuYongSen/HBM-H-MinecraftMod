package com.hbm.handler.guncfg;

import com.hbm.entity.projectile.EntityBulletBaseNT;
import com.hbm.handler.BulletConfiguration;
import com.hbm.util.BobMathUtil;
import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.Vec3;

public class BulletConfigFactory {
   public static final float defaultSpread = 0.005F;

   public static BulletConfiguration standardBulletConfig() {
      BulletConfiguration bullet = new BulletConfiguration();
      bullet.velocity = 5.0F;
      bullet.spread = 0.005F;
      bullet.bulletsMin = 1;
      bullet.bulletsMax = 1;
      bullet.gravity = 0.0;
      bullet.maxAge = 100;
      bullet.doesRicochet = true;
      bullet.ricochetAngle = 5.0;
      bullet.HBRC = 2;
      bullet.LBRC = 95;
      bullet.bounceMod = 0.8;
      bullet.doesPenetrate = true;
      bullet.doesBreakGlass = true;
      bullet.destroysBlocks = false;
      bullet.style = 0;
      bullet.plink = 1;
      bullet.leadChance = 5;
      return bullet;
   }

   public static BulletConfiguration standardRocketConfig() {
      BulletConfiguration bullet = new BulletConfiguration();
      bullet.velocity = 2.0F;
      bullet.spread = 0.005F;
      bullet.bulletsMin = 1;
      bullet.bulletsMax = 1;
      bullet.gravity = 0.005;
      bullet.maxAge = 300;
      bullet.doesRicochet = true;
      bullet.ricochetAngle = 10.0;
      bullet.HBRC = 2;
      bullet.LBRC = 100;
      bullet.bounceMod = 0.8;
      bullet.doesPenetrate = false;
      bullet.doesBreakGlass = false;
      bullet.explosive = 5.0F;
      bullet.style = 6;
      bullet.plink = 2;
      bullet.vPFX = "smoke";
      return bullet;
   }

   public static BulletConfiguration standardGrenadeConfig() {
      BulletConfiguration bullet = new BulletConfiguration();
      bullet.velocity = 2.0F;
      bullet.spread = 0.005F;
      bullet.bulletsMin = 1;
      bullet.bulletsMax = 1;
      bullet.gravity = 0.035;
      bullet.maxAge = 300;
      bullet.doesRicochet = false;
      bullet.ricochetAngle = 0.0;
      bullet.HBRC = 0;
      bullet.LBRC = 0;
      bullet.bounceMod = 1.0;
      bullet.doesPenetrate = false;
      bullet.doesBreakGlass = false;
      bullet.explosive = 2.5F;
      bullet.style = 10;
      bullet.plink = 2;
      bullet.vPFX = "smoke";
      return bullet;
   }

   public static EntityBulletBaseNT.IBulletUpdateBehaviorNT getHomingBehavior(final double range, final double angle) {
      return new EntityBulletBaseNT.IBulletUpdateBehaviorNT() {
         @Override
         public void behaveUpdate(EntityBulletBaseNT bullet) {
            if (!bullet.worldObj.isRemote) {
               if (bullet.worldObj.getEntityByID(bullet.getEntityData().getInteger("homingTarget")) == null) {
                  this.chooseTarget(bullet);
               }

               Entity target = bullet.worldObj.getEntityByID(bullet.getEntityData().getInteger("homingTarget"));
               if (target != null) {
                  Vec3 delta = Vec3.createVectorHelper(target.posX - bullet.posX, target.posY + target.height / 2.0F - bullet.posY, target.posZ - bullet.posZ);
                  delta = delta.normalize();
                  double vel = Vec3.createVectorHelper(bullet.motionX, bullet.motionY, bullet.motionZ).lengthVector();
                  bullet.motionX = delta.xCoord * vel;
                  bullet.motionY = delta.yCoord * vel;
                  bullet.motionZ = delta.zCoord * vel;
               }
            }
         }

         private void chooseTarget(EntityBulletBaseNT bullet) {
            List<EntityLivingBase> entities = bullet.worldObj.getEntitiesWithinAABB(EntityLivingBase.class, bullet.boundingBox.expand(range, range, range));
            Vec3 mot = Vec3.createVectorHelper(bullet.motionX, bullet.motionY, bullet.motionZ);
            EntityLivingBase target = null;
            double targetAngle = angle;

            for (EntityLivingBase e : entities) {
               if (e.isEntityAlive() && e != bullet.getThrower()) {
                  Vec3 delta = Vec3.createVectorHelper(e.posX - bullet.posX, e.posY + e.height / 2.0F - bullet.posY, e.posZ - bullet.posZ);
                  if (bullet.worldObj
                        .func_147447_a(
                           Vec3.createVectorHelper(bullet.posX, bullet.posY, bullet.posZ),
                           Vec3.createVectorHelper(e.posX, e.posY + e.height / 2.0F, e.posZ),
                           false,
                           true,
                           false
                        )
                     == null) {
                     double dist = e.getDistanceSqToEntity(bullet);
                     if (dist < range * range) {
                        double deltaAngle = BobMathUtil.getCrossAngle(mot, delta);
                        if (deltaAngle < targetAngle
                           && (
                              !bullet.getConfig().doesPenetrate
                                 || bullet.worldObj.getEntitiesWithinAABB(EntityLivingBase.class, bullet.boundingBox.expand(2.0, 2.0, 2.0)) != null
                           )) {
                           target = e;
                           targetAngle = deltaAngle;
                        }
                     }
                  }
               }
            }

            if (target != null) {
               bullet.getEntityData().setInteger("homingTarget", target.getEntityId());
            }
         }
      };
   }

   public static EntityBulletBaseNT.IBulletHurtBehaviorNT getPenHomingBehavior() {
      return (bullet, hit) -> bullet.getEntityData().setInteger("homingTarget", 0);
   }
}

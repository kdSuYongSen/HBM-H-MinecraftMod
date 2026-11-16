package com.hbm.entity.mob.glyphid;

import com.hbm.entity.projectile.EntityAcidBomb;
import com.hbm.main.ResourceManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

public class EntityGlyphidBombardier extends EntityGlyphid {
   protected Entity lastTarget;
   protected double lastX;
   protected double lastY;
   protected double lastZ;

   public EntityGlyphidBombardier(World world) {
      super(world);
   }

   @Override
   public ResourceLocation getSkin() {
      return ResourceManager.glyphid_bombardier_tex;
   }

   @Override
   protected void applyEntityAttributes() {
      super.applyEntityAttributes();
      this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(GlyphidStats.getStats().getBombardier().health);
      this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(GlyphidStats.getStats().getBombardier().speed);
      this.getEntityAttribute(SharedMonsterAttributes.attackDamage).setBaseValue(GlyphidStats.getStats().getBombardier().damage);
   }

   @Override
   public GlyphidStats.StatBundle getStats() {
      return GlyphidStats.getStats().statsBombardier;
   }

   @Override
   public void onUpdate() {
      super.onUpdate();
      Entity e = this.getEntityToAttack();
      if (!this.worldObj.isRemote && e instanceof EntityLivingBase) {
         if (this.ticksExisted % 20 == 0) {
            this.lastTarget = e;
            this.lastX = e.posX;
            this.lastY = e.posY;
            this.lastZ = e.posZ;
         }

         if (this.ticksExisted % 60 == 1) {
            boolean topAttack = false;
            double velX = e.posX - this.lastX;
            double velY = e.posY - this.lastY;
            double velZ = e.posZ - this.lastZ;
            if (this.lastTarget != e || Vec3.createVectorHelper(velX, velY, velZ).lengthVector() > 30.0) {
               velZ = 0.0;
               velY = 0.0;
               velX = 0.0;
            }

            if (this.getDistanceToEntity(e) > 20.0F) {
               topAttack = true;
            }

            int prediction = topAttack ? 60 : 20;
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
            double v0 = this.getV0();
            double v02 = v0 * v0;
            double g = 0.04;
            double upperLower = topAttack ? 1.0 : -1.0;
            double targetPitch = Math.atan((v02 + Math.sqrt(v02 * v02 - g * (g * x * x + 2.0 * y * v02)) * upperLower) / (g * x));
            if (!Double.isNaN(targetPitch)) {
               Vec3 fireVec = Vec3.createVectorHelper(v0, 0.0, 0.0);
               fireVec.rotateAroundZ((float)(-targetPitch));
               fireVec.rotateAroundY((float)(-(targetYaw + (Math.PI / 2))));

               for (int i = 0; i < this.getBombCount(); i++) {
                  EntityAcidBomb bomb = new EntityAcidBomb(this.worldObj, this.posX, this.posY + 1.0, this.posZ);
                  bomb.setThrower(this);
                  bomb.setThrowableHeading(fireVec.xCoord, fireVec.yCoord, fireVec.zCoord, (float)v0, i * this.getSpreadMult());
                  bomb.damage = this.getBombDamage();
                  this.worldObj.spawnEntityInWorld(bomb);
               }

               this.swingItem();
            }
         }
      }
   }

   public float getBombDamage() {
      return 5.0F;
   }

   public int getBombCount() {
      return 5;
   }

   public float getSpreadMult() {
      return 1.0F;
   }

   public double getV0() {
      return 1.0;
   }
}

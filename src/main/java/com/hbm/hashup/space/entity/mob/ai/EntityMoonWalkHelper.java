// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/entity/mob/ai/EntityMoonWalkHelper.java（1:1，仅重写包名）
package com.hbm.hashup.space.entity.mob.ai;

import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityMoveHelper;
import net.minecraft.util.MathHelper;

public class EntityMoonWalkHelper extends EntityMoveHelper {
   public EntityMoonWalkHelper(EntityLiving entity) {
      super(entity);
   }

   public void onUpdateMoveHelper() {
      this.entity.setMoveForward(0.0F);
      if (this.update) {
         this.update = false;
         int i = MathHelper.floor_double(this.entity.boundingBox.minY + 0.5);
         double d0 = this.posX - this.entity.posX;
         double d1 = this.posZ - this.entity.posZ;
         double d2 = this.posY - i;
         double d3 = d0 * d0 + d2 * d2 + d1 * d1;
         if (d3 >= 2.5000003E-7F) {
            float f = (float)(Math.atan2(d1, d0) * 180.0 / Math.PI) + 90.0F;
            this.entity.rotationYaw = this.limitAngle(this.entity.rotationYaw, f, 30.0F);
            float speed = (float)(this.speed * this.entity.getEntityAttribute(SharedMonsterAttributes.movementSpeed).getAttributeValue());
            this.entity.setAIMoveSpeed(speed);
            this.entity.setMoveForward(-speed);
            if (d2 > 0.0 && d0 * d0 + d1 * d1 < 1.0) {
               this.entity.getJumpHelper().setJumping();
            }
         }
      }
   }
}

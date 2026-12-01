// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/entity/mob/EntityDepthSquid.java（1:1，仅重写包名）
package com.hbm.hashup.space.entity.mob;

import net.minecraft.entity.passive.EntitySquid;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class EntityDepthSquid extends EntitySquid implements IEntityEnumMulti {
   public EntityDepthSquid.DepthSquid type;

   public EntityDepthSquid(World world) {
      super(world);
      this.type = EntityDepthSquid.DepthSquid.values()[world.rand.nextInt(EntityDepthSquid.DepthSquid.values().length)];
   }

   @Override
   public Enum getEnum() {
      return this.type;
   }

   public void moveEntityWithHeading(float strafe, float forward) {
      super.moveEntityWithHeading(strafe, forward);
      this.prevLimbSwingAmount = this.limbSwingAmount;
      double d0 = this.posX - this.prevPosX;
      double d1 = this.posZ - this.prevPosZ;
      float f6 = MathHelper.sqrt_double(d0 * d0 + d1 * d1) * 4.0F;
      if (f6 > 1.0F) {
         f6 = 1.0F;
      }

      this.limbSwingAmount = this.limbSwingAmount + (f6 - this.limbSwingAmount) * 0.4F;
      this.limbSwing = this.limbSwing + this.limbSwingAmount;
   }

   public static enum DepthSquid {
      AQUA,
      BLACK,
      ORANGE,
      OURPLE,
      RED,
      SILVER,
      VICIOUS;
   }
}

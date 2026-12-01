// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/explosion/vanillant/standard/CustomDamageHandlerDyson.java（1:1，仅重写包名）
package com.hbm.hashup.space.explosion.vanillant.standard;

import com.hbm.explosion.vanillant.ExplosionVNT;
import com.hbm.explosion.vanillant.interfaces.ICustomDamageHandler;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.DamageSource;

public class CustomDamageHandlerDyson implements ICustomDamageHandler {
   protected long energy;

   public CustomDamageHandlerDyson(long energy) {
      this.energy = energy;
   }

   @Override
   public void handleAttack(ExplosionVNT explosion, Entity entity, double distanceScaled) {
      if (entity instanceof EntityLivingBase) {
         entity.attackEntityFrom(DamageSource.setExplosionSource(explosion.compat), (float)this.energy / 1000.0F);
      }
   }
}

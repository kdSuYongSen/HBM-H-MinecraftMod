// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/entity/mob/EntitySifterEel.java（1:1，仅重写包名）
package com.hbm.hashup.space.entity.mob;

import net.minecraft.world.World;

public class EntitySifterEel extends EntityFish implements IEntityEnumMulti {
   public EntitySifterEel.SifterEel type;

   public EntitySifterEel(World world) {
      super(world, 1.8, 8.0F);
      this.type = EntitySifterEel.SifterEel.values()[world.rand.nextInt(EntitySifterEel.SifterEel.values().length)];
   }

   @Override
   public Enum getEnum() {
      return this.type;
   }

   public static enum SifterEel {
      PLAIN,
      FAST,
      EXOTIC,
      PHASED,
      ELEMENTAL,
      PERFECT;
   }
}

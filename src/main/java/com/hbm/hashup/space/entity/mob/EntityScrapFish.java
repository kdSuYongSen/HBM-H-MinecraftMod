// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/entity/mob/EntityScrapFish.java（1:1，仅重写包名）
package com.hbm.hashup.space.entity.mob;

import com.hbm.itempool.ItemPool;
import net.minecraft.util.WeightedRandomChestContent;
import net.minecraft.world.World;

public class EntityScrapFish extends EntityFish implements IEntityEnumMulti {
   public EntityScrapFish.ScrapFish type;

   public EntityScrapFish(World world) {
      super(world, 0.8, 4.0F);
      this.type = EntityScrapFish.ScrapFish.values()[world.rand.nextInt(EntityScrapFish.ScrapFish.values().length)];
   }

   @Override
   public Enum getEnum() {
      return this.type;
   }

   protected void dropFewItems(boolean wasPlayer, int looting) {
      WeightedRandomChestContent[] pool = ItemPool.getPool("POOL_MACHINE_PARTS");
      int j = this.rand.nextInt(3 + looting) + 1;

      for (int k = 0; k < j; k++) {
         this.entityDropItem(ItemPool.getStack(pool, this.rand).copy(), 0.0F);
      }
   }

   public static enum ScrapFish {
      STEEL,
      ALUMINIUM,
      ISOTOPE,
      CADMIUM,
      TECH,
      BLOOD,
      HORROR;
   }
}

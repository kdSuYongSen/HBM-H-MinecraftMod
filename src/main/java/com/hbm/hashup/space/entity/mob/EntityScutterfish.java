// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/entity/mob/EntityScutterfish.java（1:1，仅重写包名）
package com.hbm.hashup.space.entity.mob;

import com.hbm.items.ModItems;
import net.minecraft.item.Item;
import net.minecraft.world.World;
import com.hbm.hashup.space.content.SpaceItems;

public class EntityScutterfish extends EntityFish {
   public EntityScutterfish(World world) {
      super(world, 1.5, 6.0F);
   }

   protected Item getDropItem() {
      return SpaceItems.scuttertail;
   }
}

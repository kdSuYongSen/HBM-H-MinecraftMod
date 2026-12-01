// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/entity/mob/EntityMoonCow.java（1:1，仅重写包名）
package com.hbm.hashup.space.entity.mob;

import api.hbm.entity.IRadiationImmune;
import com.hbm.hashup.space.api.entity.ISuffocationImmune;
import com.hbm.hashup.space.entity.mob.ai.EntityMoonWalkHelper;
import com.hbm.items.ModItems;
import net.minecraft.entity.EntityAgeable;
import net.minecraft.entity.passive.EntityCow;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.world.World;

public class EntityMoonCow extends EntityCow implements IRadiationImmune, ISuffocationImmune {
   public EntityMoonCow(World world) {
      super(world);
      com.hbm.hashup.space.util.SpaceEntityAccess.setMoveHelper(this, new EntityMoonWalkHelper(this));
   }

   public EntityMoonCow createChild(EntityAgeable entity) {
      return new EntityMoonCow(this.worldObj);
   }

   protected float getSoundVolume() {
      return 0.1F;
   }

   protected Item getDropItem() {
      return ModItems.cheese;
   }

   protected void dropFewItems(boolean hitByPlayer, int looting) {
      int j = this.rand.nextInt(3) + this.rand.nextInt(1 + looting);

      for (int k = 0; k < j; k++) {
         this.dropItem(Items.leather, 1);
      }

      j = this.rand.nextInt(3) + 1 + this.rand.nextInt(1 + looting);

      for (int var6 = 0; var6 < j; var6++) {
         this.dropItem(ModItems.cheese, 1);
      }
   }
}

// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/entity/mob/EntityScuttlecrab.java（1:1，仅重写包名）
package com.hbm.hashup.space.entity.mob;

import net.minecraft.entity.passive.EntityWaterMob;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.world.World;

public class EntityScuttlecrab extends EntityWaterMob implements IEntityEnumMulti {
   public EntityScuttlecrab.Scuttlecrab type;
   private boolean seafloorWalking = false;
   float crabDirection = 1.0F;
   int switchTimer = 0;

   public EntityScuttlecrab(World world) {
      super(world);
      this.type = EntityScuttlecrab.Scuttlecrab.TROPICAL;
      if (world.rand.nextInt(8) == 0) {
         this.type = EntityScuttlecrab.Scuttlecrab.CLAYINFUSED;
      }
   }

   @Override
   public Enum getEnum() {
      return this.type;
   }

   public boolean isInWater() {
      return this.seafloorWalking ? false : this.inWater;
   }

   public void onLivingUpdate() {
      this.seafloorWalking = true;
      super.onLivingUpdate();
      this.seafloorWalking = false;
   }

   public void moveEntityWithHeading(float strafe, float forwards) {
      this.switchTimer--;
      if (this.switchTimer <= 0) {
         this.crabDirection *= -1.0F;
         this.switchTimer = 20 + this.worldObj.rand.nextInt(80);
      }

      super.moveEntityWithHeading(forwards * this.crabDirection, strafe);
   }

   protected Item getDropItem() {
      return Items.clay_ball;
   }

   public static enum Scuttlecrab {
      TROPICAL,
      CLAYINFUSED;
   }
}

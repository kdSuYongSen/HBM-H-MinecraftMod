package com.hbm.items.weapon.grenade;

import com.hbm.entity.grenade.EntityGrenadeUniversal;
import com.hbm.items.ItemEnumMulti;
import com.hbm.util.Vec3NT;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.MovingObjectPosition.MovingObjectType;

public class ItemGrenadeFuze extends ItemEnumMulti {
   public static Consumer<EntityGrenadeUniversal> FUZE_3S = grenade -> {
      if (grenade.getTimer() >= 60) {
         grenade.explode();
      }
   };
   public static Consumer<EntityGrenadeUniversal> FUZE_7S = grenade -> {
      if (grenade.getTimer() >= 140) {
         grenade.explode();
      }
   };
   public static Consumer<EntityGrenadeUniversal> FUZE_15S = grenade -> {
      if (grenade.getTimer() >= 300) {
         grenade.explode();
      }
   };
   public static BiConsumer<EntityGrenadeUniversal, MovingObjectPosition> FUZE_IMPACT = (grenade, mop) -> {
      if (grenade.getTimer() >= 10) {
         grenade.setPosition(mop.hitVec.xCoord, mop.hitVec.yCoord, mop.hitVec.zCoord);
         grenade.explode();
      }
   };
   public static Consumer<EntityGrenadeUniversal> FUZE_AIRBURST = grenade -> {
      if (grenade.getTimer() >= 30) {
         Vec3NT start = new Vec3NT(grenade);
         Vec3NT end = new Vec3NT(grenade).add(0.0, -10.0, 0.0);
         MovingObjectPosition mop = grenade.worldObj.func_147447_a(start, end, false, false, true);
         if (mop != null && mop.typeOfHit == MovingObjectType.BLOCK) {
            grenade.explode();
         }
      }
   };

   public ItemGrenadeFuze() {
      super(ItemGrenadeFuze.EnumGrenadeFuze.class, true, true);
   }

   public static enum EnumGrenadeFuze {
      S3(ItemGrenadeFuze.FUZE_3S, 0),
      S7(ItemGrenadeFuze.FUZE_7S, 4210752),
      S15(ItemGrenadeFuze.FUZE_15S, 8421504),
      IMPACT(ItemGrenadeFuze.FUZE_IMPACT, 14904343),
      AIRBURST(ItemGrenadeFuze.FUZE_AIRBURST, 5677367);

      public Consumer<EntityGrenadeUniversal> updateTick;
      public BiConsumer<EntityGrenadeUniversal, MovingObjectPosition> onImpact;
      public int bandColor;

      private EnumGrenadeFuze(Consumer<EntityGrenadeUniversal> updateTick, int color) {
         this(updateTick, null, color);
      }

      private EnumGrenadeFuze(BiConsumer<EntityGrenadeUniversal, MovingObjectPosition> onImpact, int color) {
         this(null, onImpact, color);
      }

      private EnumGrenadeFuze(Consumer<EntityGrenadeUniversal> updateTick, BiConsumer<EntityGrenadeUniversal, MovingObjectPosition> onImpact, int color) {
         this.updateTick = updateTick;
         this.onImpact = onImpact;
         this.bandColor = color;
      }
   }
}

package com.hbm.items.weapon.grenade;

import com.hbm.entity.grenade.EntityGrenadeUniversal;
import com.hbm.items.ItemEnumMulti;
import com.hbm.util.Vec3NT;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.MovingObjectPosition.MovingObjectType;

public class ItemGrenadeExtra extends ItemEnumMulti {
   public static BiConsumer<EntityGrenadeUniversal, MovingObjectPosition> EXTRA_GLUE = (grenade, mop) -> {
      if (mop.typeOfHit == MovingObjectType.BLOCK) {
         grenade.setPosition(mop.hitVec.xCoord, mop.hitVec.yCoord, mop.hitVec.zCoord);
         grenade.getStuck(mop.blockX, mop.blockY, mop.blockZ, mop.sideHit);
      }
   };
   public static Consumer<EntityGrenadeUniversal> EXTRA_PROXY = grenade -> {
      if (grenade.getTimer() >= 10 && grenade.getTimer() % 3 == 0) {
         for (EntityLivingBase e : grenade.worldObj
            .getEntitiesWithinAABB(
               EntityLivingBase.class,
               AxisAlignedBB.getBoundingBox(grenade.posX, grenade.posY, grenade.posZ, grenade.posX, grenade.posY, grenade.posZ).expand(10.0, 10.0, 10.0)
            )) {
            if (e != grenade.getThrower() && e.getDistanceToEntity(grenade) <= 10.0F) {
               grenade.explode();
               return;
            }
         }
      }
   };
   public static Consumer<EntityGrenadeUniversal> EXTRA_FRAG = grenade -> ItemGrenadeFilling.standardFragmentation(grenade, 25.0F);
   public static Consumer<EntityGrenadeUniversal> EXTRA_TRIPLEX = grenade -> {
      ItemStack frag = ItemGrenadeUniversal.make(grenade.getShell(), grenade.getFilling(), ItemGrenadeFuze.EnumGrenadeFuze.S3);
      Vec3NT vec = new Vec3NT(0.25, 0.0, 0.0).rotateAroundYDeg(grenade.worldObj.rand.nextDouble() * 360.0);

      for (int i = 0; i < 3; i++) {
         EntityGrenadeUniversal triplet = new EntityGrenadeUniversal(grenade.worldObj, frag).setTrail(1);
         triplet.setPosition(grenade.posX, grenade.posY, grenade.posZ);
         triplet.setThrower(grenade.getThrower());
         triplet.motionX = vec.xCoord;
         triplet.motionY = 0.75;
         triplet.motionZ = vec.zCoord;
         grenade.worldObj.spawnEntityInWorld(triplet);
         vec.rotateAroundYDeg(120.0);
      }
   };

   public ItemGrenadeExtra() {
      super(ItemGrenadeExtra.EnumGrenadeExtra.class, true, true);
   }

   public static enum EnumGrenadeExtra {
      GLUE(null, ItemGrenadeExtra.EXTRA_GLUE, null),
      PROXY_FUZE(ItemGrenadeExtra.EXTRA_PROXY, null, null),
      FRAG_SLEEVE(null, null, ItemGrenadeExtra.EXTRA_FRAG),
      TRIPLEX(null, null, ItemGrenadeExtra.EXTRA_TRIPLEX);

      public Consumer<EntityGrenadeUniversal> updateTick;
      public BiConsumer<EntityGrenadeUniversal, MovingObjectPosition> onImpact;
      public Consumer<EntityGrenadeUniversal> onExplode;

      private EnumGrenadeExtra(
         Consumer<EntityGrenadeUniversal> updateTick,
         BiConsumer<EntityGrenadeUniversal, MovingObjectPosition> onImpact,
         Consumer<EntityGrenadeUniversal> onExplode
      ) {
         this.updateTick = updateTick;
         this.onImpact = onImpact;
         this.onExplode = onExplode;
      }
   }
}

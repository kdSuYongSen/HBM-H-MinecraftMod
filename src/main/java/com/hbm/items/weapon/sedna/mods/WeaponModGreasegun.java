package com.hbm.items.weapon.sedna.mods;

import com.hbm.items.weapon.sedna.ItemGunBaseNT;
import com.hbm.items.weapon.sedna.factory.Orchestras;
import com.hbm.particle.SpentCasing;
import com.hbm.particle.helper.CasingCreator;
import com.hbm.render.anim.AnimationEnums;
import java.util.function.BiConsumer;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;

public class WeaponModGreasegun extends WeaponModBase {
   public static BiConsumer<ItemStack, ItemGunBaseNT.LambdaContext> ORCHESTRA_GREASEGUN = (stack, ctx) -> {
      EntityLivingBase entity = ctx.entity;
      if (!entity.worldObj.isRemote) {
         AnimationEnums.GunAnimation type = ItemGunBaseNT.getLastAnim(stack, ctx.configIndex);
         int timer = ItemGunBaseNT.getAnimTimer(stack, ctx.configIndex);
         boolean aiming = ItemGunBaseNT.getIsAiming(stack);
         if (type == AnimationEnums.GunAnimation.CYCLE) {
            if (timer == 1) {
               SpentCasing casing = ctx.config.getReceivers(stack)[0].getMagazine(stack).getCasing(stack, ctx.inventory);
               if (casing != null) {
                  CasingCreator.composeEffect(
                     entity.worldObj,
                     entity,
                     0.55,
                     aiming ? 0.0 : -0.125,
                     aiming ? 0.0 : -0.25,
                     0.0,
                     0.18,
                     -0.12,
                     0.01,
                     -7.5F + (float)entity.getRNG().nextGaussian() * 5.0F,
                     12.0F + (float)entity.getRNG().nextGaussian() * 5.0F,
                     casing.getName()
                  );
               }
            }
         } else {
            Orchestras.ORCHESTRA_GREASEGUN.accept(stack, ctx);
         }
      }
   };

   public WeaponModGreasegun(int id) {
      super(id, "FURNITURE");
      this.setPriority(500);
   }

   @Override
   public <T> T eval(T base, ItemStack gun, String key, Object parent) {
      if (key == "F_DURABILITY") {
         return this.cast((Float)base * 3.0F, base);
      } else if (key == "F_BASEDAMAGE") {
         return this.cast((Float)base + 2.0F, base);
      } else if (key == "F_SPREADINNATE") {
         return this.cast(0.0F, base);
      } else if (key == "I_DELAYAFTERFIRE") {
         return this.cast((Integer)base / 2, base);
      } else {
         return (T)(key == "CON_ORCHESTRA" ? ORCHESTRA_GREASEGUN : base);
      }
   }
}

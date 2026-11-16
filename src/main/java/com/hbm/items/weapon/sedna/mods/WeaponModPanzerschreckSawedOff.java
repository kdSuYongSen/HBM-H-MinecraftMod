package com.hbm.items.weapon.sedna.mods;

import com.hbm.extprop.HbmLivingProps;
import com.hbm.items.weapon.sedna.BulletConfig;
import com.hbm.items.weapon.sedna.ItemGunBaseNT;
import com.hbm.items.weapon.sedna.factory.Lego;
import com.hbm.items.weapon.sedna.factory.XFactoryRocket;
import com.hbm.render.anim.AnimationEnums;
import com.hbm.render.anim.BusAnimation;
import com.hbm.render.anim.BusAnimationKeyframe;
import com.hbm.render.anim.BusAnimationSequence;
import com.hbm.util.DamageResistanceHandler;
import com.hbm.util.EntityDamageUtil;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import net.minecraft.item.ItemStack;

public class WeaponModPanzerschreckSawedOff extends WeaponModBase {
   public static BiFunction<ItemStack, AnimationEnums.GunAnimation, BusAnimation> LAMBDA_PANZERSCHRECK_ANIMS = (stack, type) -> {
      switch (type) {
         case EQUIP:
            return new BusAnimation()
               .addBus("EQUIP", new BusAnimationSequence().addPos(60.0, 0.0, 0.0, 0).addPos(0.0, 0.0, 0.0, 250, BusAnimationKeyframe.IType.SIN_DOWN));
         default:
            return XFactoryRocket.LAMBDA_PANZERSCHRECK_ANIMS.apply(stack, type);
      }
   };
   public static BiConsumer<ItemStack, ItemGunBaseNT.LambdaContext> LAMBDA_FIRE = (stack, ctx) -> {
      Lego.LAMBDA_STANDARD_FIRE.accept(stack, ctx);
      if (ctx.entity != null) {
         HbmLivingProps.getData(ctx.entity).fire += 100;
         EntityDamageUtil.attackEntityFromNT(
            ctx.entity, BulletConfig.getDamage(ctx.entity, ctx.entity, DamageResistanceHandler.DamageClass.FIRE), 4.0F, true, false, 0.0, 0.0F, 0.0F
         );
      }
   };

   public WeaponModPanzerschreckSawedOff(int id) {
      super(id, "SHIELD");
   }

   @Override
   public <T> T eval(T base, ItemStack gun, String key, Object parent) {
      if (key == "I_DRAWDURATION") {
         return this.cast(5, base);
      } else if (key == "CON_ONFIRE") {
         return (T)LAMBDA_FIRE;
      } else {
         return (T)(key == "FUN_ANIMNATIONS" ? LAMBDA_PANZERSCHRECK_ANIMS : base);
      }
   }
}

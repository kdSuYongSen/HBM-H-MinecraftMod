package com.hbm.items.weapon.sedna.mods;

import com.hbm.items.weapon.sedna.factory.XFactory556mm;
import com.hbm.render.anim.AnimationEnums;
import com.hbm.render.anim.BusAnimation;
import com.hbm.render.anim.BusAnimationKeyframe;
import com.hbm.render.anim.BusAnimationSequence;
import java.util.function.BiFunction;
import net.minecraft.item.ItemStack;

public class WeapnModG3SawedOff extends WeaponModBase {
   public static BiFunction<ItemStack, AnimationEnums.GunAnimation, BusAnimation> LAMBDA_G3_ANIMS = (stack, type) -> {
      switch (type) {
         case EQUIP:
            return new BusAnimation()
               .addBus("EQUIP", new BusAnimationSequence().addPos(45.0, 0.0, 0.0, 0).addPos(0.0, 0.0, 0.0, 250, BusAnimationKeyframe.IType.SIN_FULL));
         default:
            return XFactory556mm.LAMBDA_G3_ANIMS.apply(stack, type);
      }
   };

   public WeapnModG3SawedOff(int id) {
      super(id, "SHIELD");
   }

   @Override
   public <T> T eval(T base, ItemStack gun, String key, Object parent) {
      if (key == "I_DRAWDURATION") {
         return this.cast(5, base);
      } else {
         return (T)(key == "FUN_ANIMNATIONS" ? LAMBDA_G3_ANIMS : base);
      }
   }
}

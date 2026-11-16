package com.hbm.items.weapon.sedna.mods;

import com.hbm.items.weapon.sedna.Receiver;
import com.hbm.items.weapon.sedna.factory.XFactory12ga;
import com.hbm.items.weapon.sedna.mags.IMagazine;
import com.hbm.items.weapon.sedna.mags.MagazineFullReload;
import com.hbm.items.weapon.sedna.mags.MagazineSingleReload;
import com.hbm.render.anim.AnimationEnums;
import com.hbm.render.anim.BusAnimation;
import com.hbm.render.anim.BusAnimationKeyframe;
import com.hbm.render.anim.BusAnimationSequence;
import java.util.function.BiFunction;
import net.minecraft.item.ItemStack;

public class WeaponModLiberatorSpeedloader extends WeaponModBase {
   public static MagazineFullReload MAG = new MagazineFullReload(0, 4);
   public static BiFunction<ItemStack, AnimationEnums.GunAnimation, BusAnimation> LAMBDA_LIBERATOR_ANIMS = (stack, type) -> {
      switch (type) {
         case RELOAD:
            return new BusAnimation()
               .addBus("LATCH", new BusAnimationSequence().addPos(15.0, 0.0, 0.0, 100))
               .addBus("BREAK", new BusAnimationSequence().addPos(0.0, 0.0, 0.0, 100).addPos(60.0, 0.0, 0.0, 350, BusAnimationKeyframe.IType.SIN_DOWN))
               .addBus(
                  "SHELL1",
                  new BusAnimationSequence()
                     .addPos(2.0, -4.0, -2.0, 0)
                     .addPos(2.0, -4.0, -2.0, 400)
                     .addPos(0.0, 0.0, -2.0, 450, BusAnimationKeyframe.IType.SIN_FULL)
                     .addPos(0.0, 0.0, 0.0, 50, BusAnimationKeyframe.IType.SIN_UP)
               )
               .addBus(
                  "SHELL2",
                  new BusAnimationSequence()
                     .addPos(2.0, -4.0, -2.0, 0)
                     .addPos(2.0, -4.0, -2.0, 400)
                     .addPos(0.0, 0.0, -2.0, 450, BusAnimationKeyframe.IType.SIN_FULL)
                     .addPos(0.0, 0.0, 0.0, 50, BusAnimationKeyframe.IType.SIN_UP)
               )
               .addBus(
                  "SHELL3",
                  new BusAnimationSequence()
                     .addPos(2.0, -4.0, -2.0, 0)
                     .addPos(2.0, -4.0, -2.0, 400)
                     .addPos(0.0, 0.0, -2.0, 450, BusAnimationKeyframe.IType.SIN_FULL)
                     .addPos(0.0, 0.0, 0.0, 50, BusAnimationKeyframe.IType.SIN_UP)
               )
               .addBus(
                  "SHELL4",
                  new BusAnimationSequence()
                     .addPos(2.0, -4.0, -2.0, 0)
                     .addPos(2.0, -4.0, -2.0, 400)
                     .addPos(0.0, 0.0, -2.0, 450, BusAnimationKeyframe.IType.SIN_FULL)
                     .addPos(0.0, 0.0, 0.0, 50, BusAnimationKeyframe.IType.SIN_UP)
               );
         case RELOAD_END:
            return new BusAnimation()
               .addBus("LATCH", new BusAnimationSequence().addPos(15.0, 0.0, 0.0, 0).addPos(15.0, 0.0, 0.0, 250).addPos(0.0, 0.0, 0.0, 50))
               .addBus("BREAK", new BusAnimationSequence().addPos(60.0, 0.0, 0.0, 0).addPos(0.0, 0.0, 0.0, 250, BusAnimationKeyframe.IType.SIN_UP));
         case JAMMED:
            return new BusAnimation()
               .addBus(
                  "LATCH",
                  new BusAnimationSequence()
                     .addPos(15.0, 0.0, 0.0, 0)
                     .addPos(15.0, 0.0, 0.0, 250)
                     .addPos(0.0, 0.0, 0.0, 50)
                     .addPos(0.0, 0.0, 0.0, 550)
                     .addPos(15.0, 0.0, 0.0, 100)
                     .addPos(15.0, 0.0, 0.0, 600)
                     .addPos(0.0, 0.0, 0.0, 50)
               )
               .addBus(
                  "BREAK",
                  new BusAnimationSequence()
                     .addPos(60.0, 0.0, 0.0, 0)
                     .addPos(0.0, 0.0, 0.0, 250, BusAnimationKeyframe.IType.SIN_UP)
                     .addPos(0.0, 0.0, 0.0, 600)
                     .addPos(45.0, 0.0, 0.0, 250, BusAnimationKeyframe.IType.SIN_DOWN)
                     .addPos(45.0, 0.0, 0.0, 300)
                     .addPos(0.0, 0.0, 0.0, 150, BusAnimationKeyframe.IType.SIN_UP)
               );
         default:
            return XFactory12ga.LAMBDA_LIBERATOR_ANIMS.apply(stack, type);
      }
   };

   public WeaponModLiberatorSpeedloader(int id) {
      super(id, "SPEEDLOADER");
   }

   @Override
   public <T> T eval(T base, ItemStack gun, String key, Object parent) {
      if (key == "FUN_ANIMNATIONS") {
         return (T)LAMBDA_LIBERATOR_ANIMS;
      } else if (parent instanceof Receiver && base instanceof IMagazine && key == "O_MAGAZINE") {
         MagazineSingleReload originalMag = (MagazineSingleReload)base;
         if (MAG.acceptedBullets.isEmpty()) {
            MAG.acceptedBullets.addAll(originalMag.acceptedBullets);
         }

         return (T)MAG;
      } else {
         return base;
      }
   }
}

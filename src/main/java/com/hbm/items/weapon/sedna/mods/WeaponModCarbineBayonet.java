package com.hbm.items.weapon.sedna.mods;

import com.hbm.items.weapon.sedna.ItemGunBaseNT;
import com.hbm.items.weapon.sedna.factory.Orchestras;
import com.hbm.items.weapon.sedna.factory.XFactory44;
import com.hbm.items.weapon.sedna.factory.XFactory762mm;
import com.hbm.render.anim.AnimationEnums;
import com.hbm.render.anim.BusAnimation;
import com.hbm.render.anim.BusAnimationKeyframe;
import com.hbm.render.anim.BusAnimationSequence;
import com.hbm.util.EntityDamageUtil;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import net.minecraft.block.Block;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.MovingObjectPosition.MovingObjectType;

public class WeaponModCarbineBayonet extends WeaponModBase {
   public static BiConsumer<ItemStack, ItemGunBaseNT.LambdaContext> ORCHESTRA_CARBINE = (stack, ctx) -> {
      EntityLivingBase entity = ctx.entity;
      if (!entity.worldObj.isRemote) {
         AnimationEnums.GunAnimation type = ItemGunBaseNT.getLastAnim(stack, ctx.configIndex);
         int timer = ItemGunBaseNT.getAnimTimer(stack, ctx.configIndex);
         if (type == AnimationEnums.GunAnimation.INSPECT) {
            if (timer == 15 && ctx.getPlayer() != null) {
               MovingObjectPosition mop = EntityDamageUtil.getMouseOver(ctx.getPlayer(), 3.0);
               if (mop != null) {
                  if (mop.typeOfHit == MovingObjectType.ENTITY) {
                     float damage = XFactory762mm.GUN_CARBINE_BAYONET_DAMAGE.get();
                     mop.entityHit.attackEntityFrom(DamageSource.causePlayerDamage(ctx.getPlayer()), damage);
                     mop.entityHit.motionX *= 2.0;
                     mop.entityHit.motionZ *= 2.0;
                     entity.worldObj.playSoundAtEntity(mop.entityHit, "hbm:weapon.fire.stab", 1.0F, 0.9F + entity.getRNG().nextFloat() * 0.2F);
                  }

                  if (mop.typeOfHit == MovingObjectType.BLOCK) {
                     Block b = entity.worldObj.getBlock(mop.blockX, mop.blockY, mop.blockZ);
                     entity.worldObj
                        .playSoundEffect(
                           mop.hitVec.xCoord,
                           mop.hitVec.yCoord,
                           mop.hitVec.zCoord,
                           b.stepSound.getStepResourcePath(),
                           2.0F,
                           0.9F + entity.getRNG().nextFloat() * 0.2F
                        );
                  }
               }
            }
         } else {
            Orchestras.ORCHESTRA_CARBINE.accept(stack, ctx);
         }
      }
   };
   public static BiFunction<ItemStack, AnimationEnums.GunAnimation, BusAnimation> LAMBDA_CARBINE_ANIMS = (stack, type) -> {
      switch (type) {
         case INSPECT:
            return new BusAnimation()
               .addBus(
                  "STAB",
                  new BusAnimationSequence()
                     .addPos(0.0, 1.0, -2.0, 250, BusAnimationKeyframe.IType.SIN_DOWN)
                     .hold(250)
                     .addPos(0.0, 1.0, 5.0, 250, BusAnimationKeyframe.IType.SIN_UP)
                     .hold(250)
                     .addPos(0.0, 0.0, 0.0, 500, BusAnimationKeyframe.IType.SIN_FULL)
               );
         default:
            return XFactory762mm.LAMBDA_CARBINE_ANIMS.apply(stack, type);
      }
   };

   public WeaponModCarbineBayonet(int id) {
      super(id, "BAYONET");
   }

   @Override
   public <T> T eval(T base, ItemStack gun, String key, Object parent) {
      if (key == "FUN_ANIMNATIONS") {
         return (T)LAMBDA_CARBINE_ANIMS;
      } else if (key == "I_INSPECTDURATION") {
         return this.cast(30, base);
      } else if (key == "CON_ONPRESSSECONDARY") {
         return (T)XFactory44.SMACK_A_FUCKER;
      } else if (key == "CON_ORCHESTRA") {
         return (T)ORCHESTRA_CARBINE;
      } else {
         return key == "I_INSPECTCANCEL" ? this.cast(false, base) : base;
      }
   }
}

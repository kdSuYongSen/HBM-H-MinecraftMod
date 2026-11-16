package com.hbm.items.armor;

import com.hbm.items.weapon.sedna.ItemGunBaseNT;
import com.hbm.items.weapon.sedna.factory.ConfettiUtil;
import com.hbm.items.weapon.sedna.factory.XFactoryPA;
import com.hbm.main.ResourceManager;
import com.hbm.render.anim.AnimationEnums;
import com.hbm.render.anim.BusAnimation;
import com.hbm.render.anim.BusAnimationKeyframe;
import com.hbm.render.anim.BusAnimationSequence;
import com.hbm.render.anim.HbmAnimations;
import com.hbm.util.EntityDamageUtil;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.MovingObjectPosition.MovingObjectType;
import org.lwjgl.opengl.GL11;

public class ArmorNCRPAMelee implements IPAMelee {
   @Override
   public void clickPrimary(ItemStack stack, ItemGunBaseNT.LambdaContext ctx) {
      XFactoryPA.doSwing(stack, ctx, AnimationEnums.GunAnimation.CYCLE, 25);
   }

   @Override
   public void clickSecondary(ItemStack stack, ItemGunBaseNT.LambdaContext ctx) {
      XFactoryPA.doSwing(stack, ctx, AnimationEnums.GunAnimation.ALT_CYCLE, 30);
   }

   @Override
   public void orchestra(ItemStack stack, ItemGunBaseNT.LambdaContext ctx) {
      EntityLivingBase entity = ctx.entity;
      if (!entity.worldObj.isRemote) {
         AnimationEnums.GunAnimation type = ItemGunBaseNT.getLastAnim(stack, ctx.configIndex);
         int timer = ItemGunBaseNT.getAnimTimer(stack, ctx.configIndex);
         boolean swings = type == AnimationEnums.GunAnimation.CYCLE && (timer == 5 || timer == 15);
         boolean sweep = type == AnimationEnums.GunAnimation.ALT_CYCLE && timer == 5;
         if ((swings || sweep) && ctx.getPlayer() != null) {
            MovingObjectPosition mop = EntityDamageUtil.getMouseOver(ctx.getPlayer(), 3.0, 0.5);
            if (mop != null) {
               if (mop.typeOfHit == MovingObjectType.ENTITY && mop.entityHit.isEntityAlive()) {
                  float damage = swings ? XFactoryPA.MELEE_NCRPA_SWINGS_DAMAGE.get() : XFactoryPA.MELEE_NCRPA_SWEEP_DAMAGE.get();
                  float knockback = swings ? 0.0F : 1.5F;
                  float dt = swings ? 5.0F : 15.0F;
                  float pierce = swings ? 0.1F : 0.25F;
                  if (mop.entityHit instanceof EntityLivingBase) {
                     EntityLivingBase living = (EntityLivingBase)mop.entityHit;
                     if (living.getMaxHealth() >= 100.0F) {
                        damage *= XFactoryPA.MELEE_NCRPA_LARGE_MULT.get();
                     }

                     EntityDamageUtil.attackEntityFromNT(
                        (EntityLivingBase)mop.entityHit, DamageSource.causePlayerDamage(ctx.getPlayer()), damage, true, false, knockback, dt, pierce
                     );
                     if (!living.isEntityAlive()) {
                        ConfettiUtil.gib(living);
                     }
                  } else {
                     mop.entityHit.attackEntityFrom(DamageSource.causePlayerDamage(ctx.getPlayer()), damage);
                  }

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
      }
   }

   @Override
   public BusAnimation playAnim(ItemStack stack, AnimationEnums.GunAnimation type) {
      if (type == AnimationEnums.GunAnimation.EQUIP) {
         return new BusAnimation()
            .addBus("EQUIP", new BusAnimationSequence().setPos(-1.0, 0.0, 0.0).addPos(0.0, 0.0, 0.0, 750, BusAnimationKeyframe.IType.SIN_DOWN));
      } else if (type == AnimationEnums.GunAnimation.CYCLE) {
         return new BusAnimation()
            .addBus(
               "SWINGRIGHT",
               new BusAnimationSequence()
                  .addPos(1.0, 0.0, 0.0, 250, BusAnimationKeyframe.IType.SIN_DOWN)
                  .addPos(0.0, 0.0, 0.0, 500, BusAnimationKeyframe.IType.SIN_FULL)
            )
            .addBus(
               "SWINGLEFT",
               new BusAnimationSequence()
                  .addPos(0.0, 0.0, 0.0, 500)
                  .addPos(1.0, 0.0, 0.0, 250, BusAnimationKeyframe.IType.SIN_DOWN)
                  .addPos(0.0, 0.0, 0.0, 500, BusAnimationKeyframe.IType.SIN_FULL)
            );
      } else {
         return type == AnimationEnums.GunAnimation.ALT_CYCLE
            ? new BusAnimation()
               .addBus(
                  "SWEEPTURN",
                  new BusAnimationSequence()
                     .addPos(1.0, 0.0, 0.0, 100, BusAnimationKeyframe.IType.LINEAR)
                     .hold(350)
                     .addPos(0.0, 0.0, 0.0, 500, BusAnimationKeyframe.IType.LINEAR)
               )
               .addBus(
                  "SWEEPCUT",
                  new BusAnimationSequence()
                     .hold(100)
                     .addPos(1.0, 0.0, 0.0, 250, BusAnimationKeyframe.IType.SIN_DOWN)
                     .hold(100)
                     .addPos(0.0, 0.0, 0.0, 500, BusAnimationKeyframe.IType.SIN_FULL)
               )
            : null;
      }
   }

   @Override
   public void setupFirstPerson(ItemStack stack) {
   }

   @Override
   public void renderFirstPerson(ItemStack stack) {
      Minecraft.getMinecraft().getTextureManager().bindTexture(ResourceManager.ncrpa_arm);
      GL11.glTranslated(0.0, -1.5, 0.5);
      double scale = 0.125;
      GL11.glScaled(scale, scale, scale);
      double[] equip = HbmAnimations.getRelevantTransformation("EQUIP");
      double swingRight = HbmAnimations.getRelevantTransformation("SWINGRIGHT")[0];
      double swingLeft = HbmAnimations.getRelevantTransformation("SWINGLEFT")[0];
      double sweepTurn = HbmAnimations.getRelevantTransformation("SWEEPTURN")[0];
      double sweepCut = HbmAnimations.getRelevantTransformation("SWEEPCUT")[0];
      double forwardTilt = 60.0 - 60.0 * equip[0];
      double offsetOutward = 3.0;
      double roll = 60.0;
      GL11.glPushMatrix();
      GL11.glTranslated(-14.0 * swingLeft - 4.0 * sweepTurn, 6.0 * sweepCut, 2.0 * swingLeft + 8.0 * sweepCut);
      GL11.glRotated(forwardTilt + swingRight * 40.0 - 60.0 * sweepCut, 1.0, 0.0, 0.0);
      GL11.glTranslated(offsetOutward, 0.0, 0.0);
      GL11.glTranslated(6.0, 8.0, 0.0);
      GL11.glRotated(90.0 * swingLeft, 0.0, 0.0, 1.0);
      GL11.glRotated(roll + 30.0 * swingLeft - 90.0 * sweepTurn, 0.0, 1.0, 0.0);
      GL11.glTranslated(-6.0, -8.0, 0.0);
      ResourceManager.armor_ncr.renderPart("LeftArm");
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      GL11.glTranslated(14.0 * swingRight + 4.0 * sweepTurn, 6.0 * sweepCut, 2.0 * swingRight + 8.0 * sweepCut);
      GL11.glRotated(forwardTilt + swingLeft * 40.0 - 60.0 * sweepCut, 1.0, 0.0, 0.0);
      GL11.glTranslated(-offsetOutward, 0.0, 0.0);
      GL11.glTranslated(-6.0, 8.0, 0.0);
      GL11.glRotated(-90.0 * swingRight, 0.0, 0.0, 1.0);
      GL11.glRotated(-roll - 30.0 * swingRight + 90.0 * sweepTurn, 0.0, 1.0, 0.0);
      GL11.glTranslated(6.0, -8.0, 0.0);
      ResourceManager.armor_ncr.renderPart("RightArm");
      GL11.glPopMatrix();
   }
}

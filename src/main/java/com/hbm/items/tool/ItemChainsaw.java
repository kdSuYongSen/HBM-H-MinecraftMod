package com.hbm.items.tool;

import com.hbm.inventory.fluid.FluidType;
import com.hbm.items.IAnimatedItem;
import com.hbm.items.IHeldSoundProvider;
import com.hbm.render.anim.AnimationEnums;
import com.hbm.render.anim.BusAnimation;
import com.hbm.render.anim.BusAnimationSequence;
import com.hbm.render.anim.HbmAnimations;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item.ToolMaterial;

public class ItemChainsaw extends ItemToolAbilityFueled implements IHeldSoundProvider, IAnimatedItem<AnimationEnums.ToolAnimation> {
   public ItemChainsaw(
      float damage,
      double movement,
      ToolMaterial material,
      ItemToolAbility.EnumToolType type,
      int maxFuel,
      int consumption,
      int fillRate,
      FluidType... acceptedFuels
   ) {
      super(damage, movement, material, type, maxFuel, consumption, fillRate, acceptedFuels);
   }

   public boolean onEntitySwing(EntityLivingBase entityLiving, ItemStack stack) {
      if (!(entityLiving instanceof EntityPlayerMP)) {
         return false;
      } else if (stack.getItemDamage() >= stack.getMaxDamage()) {
         return false;
      } else {
         this.playAnimation((EntityPlayer)entityLiving, AnimationEnums.ToolAnimation.SWING);
         return false;
      }
   }

   public BusAnimation getAnimation(AnimationEnums.ToolAnimation type, ItemStack stack) {
      int forward = 150;
      int sideways = 100;
      int retire = 200;
      if (HbmAnimations.getRelevantAnim() == null) {
         return new BusAnimation()
            .addBus("SWING_ROT", new BusAnimationSequence().addPos(0.0, 0.0, 90.0, forward).addPos(45.0, 0.0, 90.0, sideways).addPos(0.0, 0.0, 0.0, retire))
            .addBus("SWING_TRANS", new BusAnimationSequence().addPos(0.0, 0.0, 3.0, forward).addPos(2.0, 0.0, 2.0, sideways).addPos(0.0, 0.0, 0.0, retire));
      } else {
         double[] rot = HbmAnimations.getRelevantTransformation("SWING_ROT");
         double[] trans = HbmAnimations.getRelevantTransformation("SWING_TRANS");
         return System.currentTimeMillis() - HbmAnimations.getRelevantAnim().startMillis < 50L
            ? null
            : new BusAnimation()
               .addBus(
                  "SWING_ROT",
                  new BusAnimationSequence()
                     .addPos(rot[0], rot[1], rot[2], 0)
                     .addPos(0.0, 0.0, 90.0, forward)
                     .addPos(45.0, 0.0, 90.0, sideways)
                     .addPos(0.0, 0.0, 0.0, retire)
               )
               .addBus(
                  "SWING_TRANS",
                  new BusAnimationSequence()
                     .addPos(trans[0], trans[1], trans[2], 0)
                     .addPos(0.0, 0.0, 3.0, forward)
                     .addPos(2.0, 0.0, 2.0, sideways)
                     .addPos(0.0, 0.0, 0.0, retire)
               );
      }
   }

   @Override
   public Class<AnimationEnums.ToolAnimation> getEnum() {
      return AnimationEnums.ToolAnimation.class;
   }

   @Override
   public boolean shouldPlayerModelAim(ItemStack stack) {
      return false;
   }
}

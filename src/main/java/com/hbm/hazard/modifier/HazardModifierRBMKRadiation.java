package com.hbm.hazard.modifier;

import com.hbm.items.machine.ItemRBMKPellet;
import com.hbm.items.machine.ItemRBMKRod;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;

public class HazardModifierRBMKRadiation extends HazardModifier {
   float target;
   boolean linear = false;

   public HazardModifierRBMKRadiation(float target, boolean linear) {
      this.target = target;
      this.linear = linear;
   }

   @Override
   public float modify(ItemStack stack, EntityLivingBase holder, float level) {
      if (stack.getItem() instanceof ItemRBMKRod) {
         double depletion = this.linear ? 1.0 - ItemRBMKRod.getEnrichment(stack) : 1.0 - Math.pow(ItemRBMKRod.getEnrichment(stack), 2.0);
         double xenon = ItemRBMKRod.getPoisonLevel(stack);
         level = (float)(level + (this.target - level) * depletion);
         level = (float)(level + 1250.0 * xenon);
      } else if (stack.getItem() instanceof ItemRBMKPellet) {
         level += (this.target - level) * (ItemRBMKPellet.rectify(stack.getItemDamage()) % 5 / 4.0F);
         if (ItemRBMKPellet.hasXenon(stack.getItemDamage())) {
            level += 125.0F;
         }
      }

      return level;
   }
}

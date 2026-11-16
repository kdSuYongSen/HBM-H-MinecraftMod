package com.hbm.hazard.type;

import com.hbm.hazard.modifier.HazardModifier;
import com.hbm.util.ContaminationUtil;
import com.hbm.util.i18n.I18nUtil;
import java.util.List;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;

public class HazardTypeDigamma extends HazardTypeBase {
   @Override
   public void onUpdate(EntityLivingBase target, float level, ItemStack stack) {
      ContaminationUtil.applyDigammaData(target, level / 20.0F);
   }

   @Override
   public void updateEntity(EntityItem item, float level) {
   }

   @Override
   public void addHazardInformation(EntityPlayer player, List list, float level, ItemStack stack, List<HazardModifier> modifiers) {
      level = HazardModifier.evalAllModifiers(stack, player, level, modifiers);
      float d = (float)Math.floor(level * 10000.0F) / 10.0F;
      list.add(EnumChatFormatting.RED + "[" + I18nUtil.resolveKey("trait.digamma") + "]");
      list.add(EnumChatFormatting.DARK_RED + "" + d + "mDRX/s");
      if (stack.stackSize > 1) {
         list.add(EnumChatFormatting.DARK_RED + "Stack: " + Math.floor(level * 10000.0F * stack.stackSize) / 10.0 + "mDRX/s");
      }
   }
}

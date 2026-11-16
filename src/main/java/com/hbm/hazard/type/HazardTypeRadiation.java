package com.hbm.hazard.type;

import com.hbm.config.GeneralConfig;
import com.hbm.hazard.modifier.HazardModifier;
import com.hbm.items.ModItems;
import com.hbm.util.BobMathUtil;
import com.hbm.util.ContaminationUtil;
import com.hbm.util.i18n.I18nUtil;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;

public class HazardTypeRadiation extends HazardTypeBase {
   @Override
   public void onUpdate(EntityLivingBase target, float level, ItemStack stack) {
      boolean reacher = false;
      if (target instanceof EntityPlayer) {
         reacher = ((EntityPlayer)target).inventory.hasItem(ModItems.reacher);
      }

      level *= stack.stackSize;
      if (level > 0.0F) {
         float rad = level / 20.0F;
         if (GeneralConfig.enable528 && reacher) {
            rad /= 49.0F;
         } else if (reacher) {
            rad = (float)BobMathUtil.squirt(rad);
         }

         ContaminationUtil.contaminate(target, ContaminationUtil.HazardType.RADIATION, ContaminationUtil.ContaminationType.CREATIVE, rad);
      }
   }

   @Override
   public void updateEntity(EntityItem item, float level) {
   }

   @SideOnly(Side.CLIENT)
   @Override
   public void addHazardInformation(EntityPlayer player, List list, float level, ItemStack stack, List<HazardModifier> modifiers) {
      level = HazardModifier.evalAllModifiers(stack, player, level, modifiers);
      if (!(level < 1.0E-5)) {
         list.add(EnumChatFormatting.GREEN + "[" + I18nUtil.resolveKey("trait.radioactive") + "]");
         String rad = "" + Math.floor(level * 1000.0F) / 1000.0;
         list.add(EnumChatFormatting.YELLOW + rad + "RAD/s");
         if (stack.stackSize > 1) {
            list.add(EnumChatFormatting.YELLOW + "Stack: " + Math.floor(level * 1000.0F * stack.stackSize) / 1000.0 + "RAD/s");
         }
      }
   }
}

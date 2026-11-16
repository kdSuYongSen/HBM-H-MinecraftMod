package com.hbm.items.armor;

import com.hbm.potion.HbmPotion;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.EnumChatFormatting;

public class ItemModMilk extends ItemArmorMod {
   public ItemModMilk() {
      super(7, true, true, true, true);
   }

   @Override
   public void addInformation(ItemStack itemstack, EntityPlayer player, List list, boolean bool) {
      list.add(EnumChatFormatting.WHITE + "Removes bad potion effects");
      list.add("");
      super.addInformation(itemstack, player, list, bool);
   }

   @Override
   public void addDesc(List list, ItemStack stack, ItemStack armor) {
      list.add(EnumChatFormatting.WHITE + "  " + stack.getDisplayName() + " (Removes bad potion effects)");
   }

   @Override
   public void modUpdate(EntityLivingBase entity, ItemStack armor) {
      List<Integer> ints = new ArrayList<>();

      for (PotionEffect eff : entity.getActivePotionEffects()) {
         if (HbmPotion.getIsBadEffect(Potion.potionTypes[eff.getPotionID()])) {
            ints.add(eff.getPotionID());
         }
      }

      for (Integer i : ints) {
         entity.removePotionEffect(i);
      }
   }
}

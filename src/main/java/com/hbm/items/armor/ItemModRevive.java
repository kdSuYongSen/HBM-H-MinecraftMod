package com.hbm.items.armor;

import com.hbm.items.ModItems;
import java.util.List;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;

public class ItemModRevive extends ItemArmorMod {
   public ItemModRevive(int durability) {
      super(7, false, false, true, false);
      this.setMaxDamage(durability);
   }

   @Override
   public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean bool) {
      if (this == ModItems.scrumpy) {
         list.add(EnumChatFormatting.GOLD + "But how did you survive?");
         list.add(EnumChatFormatting.RED + "I was drunk.");
      }

      if (this == ModItems.wild_p) {
         list.add(
            EnumChatFormatting.DARK_GRAY
               + "Explosive "
               + EnumChatFormatting.RED
               + "Reactive "
               + EnumChatFormatting.DARK_GRAY
               + "Plot "
               + EnumChatFormatting.RED
               + "Armor"
         );
      }

      list.add("");
      list.add(EnumChatFormatting.GOLD + "" + (stack.getMaxDamage() - stack.getItemDamage()) + " revives left");
      list.add("");
      super.addInformation(stack, player, list, bool);
   }

   @Override
   public void addDesc(List list, ItemStack stack, ItemStack armor) {
      list.add(EnumChatFormatting.GOLD + "  " + stack.getDisplayName() + " (" + (stack.getMaxDamage() - stack.getItemDamage()) + " revives left)");
   }
}

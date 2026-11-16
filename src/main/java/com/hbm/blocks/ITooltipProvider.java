package com.hbm.blocks;

import com.hbm.util.i18n.I18nUtil;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import org.lwjgl.input.Keyboard;

public interface ITooltipProvider {
   void addInformation(ItemStack var1, EntityPlayer var2, List var3, boolean var4);

   default void addStandardInfo(ItemStack stack, EntityPlayer player, List list, boolean ext) {
      this.addStandardInfo(stack, ((Block)this).getUnlocalizedName() + ".desc", player, list, ext);
   }

   default void addStandardInfo(ItemStack stack, String name, EntityPlayer player, List list, boolean ext) {
      if (Keyboard.isKeyDown(42)) {
         for (String s : I18nUtil.resolveKeyArray(name)) {
            list.add(EnumChatFormatting.YELLOW + s);
         }
      } else {
         list.add(
            EnumChatFormatting.DARK_GRAY
               + ""
               + EnumChatFormatting.ITALIC
               + "Hold <"
               + EnumChatFormatting.YELLOW
               + ""
               + EnumChatFormatting.ITALIC
               + "LSHIFT"
               + EnumChatFormatting.DARK_GRAY
               + ""
               + EnumChatFormatting.ITALIC
               + "> to display more info"
         );
      }
   }

   default EnumRarity getRarity(ItemStack stack) {
      return EnumRarity.common;
   }
}

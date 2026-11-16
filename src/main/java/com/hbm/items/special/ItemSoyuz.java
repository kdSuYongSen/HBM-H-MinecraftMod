package com.hbm.items.special;

import com.hbm.util.i18n.I18nUtil;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IIcon;
import net.minecraft.util.MathHelper;

public class ItemSoyuz extends Item {
   IIcon[] icons = new IIcon[3];

   public ItemSoyuz() {
      this.setHasSubtypes(true);
   }

   @SideOnly(Side.CLIENT)
   public void getSubItems(Item item, CreativeTabs tab, List list) {
      for (int i = 0; i < this.icons.length; i++) {
         list.add(new ItemStack(item, 1, i));
      }
   }

   public EnumRarity getRarity(ItemStack stack) {
      if (stack.getItemDamage() == 0) {
         return EnumRarity.uncommon;
      } else if (stack.getItemDamage() == 1) {
         return EnumRarity.rare;
      } else {
         return stack.getItemDamage() == 2 ? EnumRarity.epic : EnumRarity.common;
      }
   }

   public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean bool) {
      String desc = I18nUtil.resolveKey("item.missile_soyuz.desc") + " ";
      switch (stack.getItemDamage()) {
         case 0:
            list.add(desc + EnumChatFormatting.GOLD + I18nUtil.resolveKey("item.missile_soyuz.orig.desc"));
            break;
         case 1:
            list.add(desc + EnumChatFormatting.BLUE + I18nUtil.resolveKey("item.missile_soyuz.luna.desc"));
            break;
         case 2:
            list.add(desc + EnumChatFormatting.GREEN + I18nUtil.resolveKey("item.missile_soyuz.war.desc"));
      }
   }

   @SideOnly(Side.CLIENT)
   public void registerIcons(IIconRegister reg) {
      for (int i = 0; i < this.icons.length; i++) {
         this.icons[i] = reg.registerIcon("hbm:soyuz_" + i);
      }
   }

   @SideOnly(Side.CLIENT)
   public IIcon getIconFromDamage(int meta) {
      int j = MathHelper.clamp_int(meta, 0, this.icons.length - 1);
      return this.icons[j];
   }
}

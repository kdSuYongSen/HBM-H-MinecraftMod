package com.hbm.items.special;

import com.hbm.entity.mob.siege.SiegeTier;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IIcon;

public class ItemSiegeCoin extends Item {
   @SideOnly(Side.CLIENT)
   private IIcon[] icons;

   public ItemSiegeCoin() {
      this.hasSubtypes = true;
      this.setMaxDamage(0);
   }

   @SideOnly(Side.CLIENT)
   public IIcon getIconFromDamage(int meta) {
      return this.icons[meta % this.icons.length];
   }

   @SideOnly(Side.CLIENT)
   public void registerIcons(IIconRegister p_94581_1_) {
      this.itemIcon = Items.stick.getIconFromDamage(0);
      this.icons = new IIcon[SiegeTier.getLength()];

      for (int i = 0; i < SiegeTier.getLength(); i++) {
         this.icons[i] = p_94581_1_.registerIcon("hbm:coin_siege_" + SiegeTier.tiers[i].name);
      }
   }

   public EnumRarity getRarity(ItemStack stack) {
      return EnumRarity.uncommon;
   }

   @SideOnly(Side.CLIENT)
   public void getSubItems(Item item, CreativeTabs tab, List list) {
      for (int i = 0; i < SiegeTier.getLength(); i++) {
         list.add(new ItemStack(item, 1, i));
      }
   }

   @SideOnly(Side.CLIENT)
   public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean bool) {
      super.addInformation(stack, player, list, bool);
      list.add(EnumChatFormatting.YELLOW + "Tier " + (stack.getItemDamage() + 1));
   }
}

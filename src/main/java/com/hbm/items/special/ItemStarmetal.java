package com.hbm.items.special;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IIcon;

public class ItemStarmetal extends Item {
   private IIcon[] icons = new IIcon[4];

   public ItemStarmetal() {
      this.setHasSubtypes(true);
   }

   @SideOnly(Side.CLIENT)
   public void registerIcons(IIconRegister reg) {
      this.itemIcon = reg.registerIcon(this.getIconString());
      this.icons[0] = reg.registerIcon("hbm:ingot_starmetal");
      this.icons[1] = reg.registerIcon("hbm:ingot_starmetal_astra");
      this.icons[2] = reg.registerIcon("hbm:ingot_starmetal_ursa");
      this.icons[3] = reg.registerIcon("hbm:ingot_starmetal_orion");
   }

   @SideOnly(Side.CLIENT)
   public void getSubItems(Item item, CreativeTabs tab, List list) {
      super.getSubItems(item, tab, list);
   }

   @SideOnly(Side.CLIENT)
   public IIcon getIconFromDamage(int meta) {
      int s = Math.abs(meta) % 4;
      return this.icons[s];
   }

   public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean bool) {
      switch (stack.getItemDamage()) {
         case 1:
            list.add(EnumChatFormatting.ITALIC + "Astra");
            break;
         case 2:
            list.add(EnumChatFormatting.ITALIC + "Ursa");
            break;
         case 3:
            list.add(EnumChatFormatting.ITALIC + "Orion");
      }
   }
}

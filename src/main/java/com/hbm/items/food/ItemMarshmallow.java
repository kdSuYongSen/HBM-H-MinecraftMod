package com.hbm.items.food;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;

public class ItemMarshmallow extends Item {
   @SideOnly(Side.CLIENT)
   private IIcon iconRoasted;

   public ItemMarshmallow() {
      this.setHasSubtypes(true);
   }

   @SideOnly(Side.CLIENT)
   public void getSubItems(Item item, CreativeTabs tab, List list) {
      list.add(new ItemStack(item, 1, 0));
      list.add(new ItemStack(item, 1, 1));
   }

   @SideOnly(Side.CLIENT)
   public void registerIcons(IIconRegister p_94581_1_) {
      super.registerIcons(p_94581_1_);
      this.iconRoasted = p_94581_1_.registerIcon(this.getIconString() + "_roasted");
   }

   @SideOnly(Side.CLIENT)
   public IIcon getIconFromDamage(int damage) {
      return damage == 1 ? this.iconRoasted : super.getIconFromDamage(damage);
   }
}

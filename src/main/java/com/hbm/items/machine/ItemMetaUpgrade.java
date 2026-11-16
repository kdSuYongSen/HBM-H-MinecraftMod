package com.hbm.items.machine;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;

public class ItemMetaUpgrade extends ItemMachineUpgrade {
   protected int levels;
   protected IIcon[] icons;

   public ItemMetaUpgrade(int levels) {
      this.setMaxDamage(0);
      this.setHasSubtypes(true);
      this.levels = levels;
   }

   public ItemMetaUpgrade(ItemMachineUpgrade.UpgradeType type, int levels) {
      super(type);
      this.setMaxDamage(0);
      this.setHasSubtypes(true);
      this.levels = levels;
   }

   @SideOnly(Side.CLIENT)
   public void getSubItems(Item item, CreativeTabs tabs, List list) {
      for (int i = 0; i < this.levels; i++) {
         list.add(new ItemStack(item, 1, i));
      }
   }

   @SideOnly(Side.CLIENT)
   public void registerIcons(IIconRegister reg) {
      this.icons = new IIcon[this.levels];

      for (int i = 0; i < this.levels; i++) {
         this.icons[i] = reg.registerIcon(this.getIconString() + "_" + (i + 1));
      }
   }

   @SideOnly(Side.CLIENT)
   public IIcon getIconFromDamage(int meta) {
      return meta >= 0 && meta < this.levels ? this.icons[meta] : this.icons[0];
   }

   public String getUnlocalizedName(ItemStack stack) {
      return super.getUnlocalizedName() + "_" + (stack.getItemDamage() + 1);
   }
}

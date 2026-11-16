package com.hbm.items.food;

import com.hbm.items.machine.ItemChemicalDye;
import com.hbm.util.EnumUtil;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;

public class ItemCrayon extends ItemFood {
   @SideOnly(Side.CLIENT)
   protected IIcon overlayIcon;
   protected IIcon[] icons;

   public ItemCrayon() {
      super(3, false);
      this.setHasSubtypes(true);
      this.setAlwaysEdible();
   }

   @SideOnly(Side.CLIENT)
   public void getSubItems(Item item, CreativeTabs tab, List list) {
      for (int i = 0; i < ItemChemicalDye.EnumChemDye.values().length; i++) {
         list.add(new ItemStack(item, 1, i));
      }
   }

   @SideOnly(Side.CLIENT)
   public void registerIcons(IIconRegister reg) {
      super.registerIcons(reg);
      this.overlayIcon = reg.registerIcon("hbm:crayon_overlay");
   }

   public String getUnlocalizedName(ItemStack stack) {
      Enum num = EnumUtil.grabEnumSafely(ItemChemicalDye.EnumChemDye.class, stack.getItemDamage());
      return super.getUnlocalizedName() + "." + num.name().toLowerCase(Locale.US);
   }

   @SideOnly(Side.CLIENT)
   public boolean requiresMultipleRenderPasses() {
      return true;
   }

   @SideOnly(Side.CLIENT)
   public IIcon getIconFromDamageForRenderPass(int meta, int pass) {
      return pass == 1 ? this.overlayIcon : super.getIconFromDamageForRenderPass(meta, pass);
   }

   @SideOnly(Side.CLIENT)
   public int getColorFromItemStack(ItemStack stack, int pass) {
      if (pass == 1) {
         ItemChemicalDye.EnumChemDye dye = EnumUtil.grabEnumSafely(ItemChemicalDye.EnumChemDye.class, stack.getItemDamage());
         return dye.color;
      } else {
         return 16777215;
      }
   }
}

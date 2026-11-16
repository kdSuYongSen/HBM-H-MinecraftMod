package com.hbm.items.special;

import com.hbm.items.ItemEnumMulti;
import com.hbm.util.EnumUtil;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.item.ItemStack;

public class ItemByproduct extends ItemEnumMulti {
   public ItemByproduct() {
      super(ItemByproduct.EnumByproduct.class, true, false);
   }

   @SideOnly(Side.CLIENT)
   public int getColorFromItemStack(ItemStack stack, int pass) {
      ItemByproduct.EnumByproduct ore = EnumUtil.grabEnumSafely(ItemByproduct.EnumByproduct.class, stack.getItemDamage());
      return ore.color;
   }

   public static enum EnumByproduct {
      B_IRON(14860458),
      B_COPPER(15506019),
      B_LITHIUM(15592941),
      B_SILICON(16776145),
      B_LEAD(6579312),
      B_TITANIUM(15921122),
      B_ALUMINIUM(15266553),
      B_SULFUR(15389559),
      B_CALCIUM(13619110),
      B_BISMUTH(9274743),
      B_RADIUM(15334134),
      B_TECHNETIUM(13295583),
      B_POLONIUM(13295583),
      B_URANIUM(8818050);

      public int color;

      private EnumByproduct(int color) {
         this.color = color;
      }
   }
}

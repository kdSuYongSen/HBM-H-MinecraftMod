package com.hbm.items.machine;

import com.hbm.items.ItemEnumMulti;
import com.hbm.util.EnumUtil;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

public class ItemArcElectrode extends ItemEnumMulti {
   public ItemArcElectrode() {
      super(ItemArcElectrode.EnumElectrodeType.class, true, true);
      this.setFull3D();
      this.setMaxStackSize(1);
   }

   public static int getDurability(ItemStack stack) {
      return !stack.hasTagCompound() ? 0 : stack.stackTagCompound.getInteger("durability");
   }

   public static boolean damage(ItemStack stack) {
      if (!stack.hasTagCompound()) {
         stack.stackTagCompound = new NBTTagCompound();
      }

      int durability = stack.stackTagCompound.getInteger("durability");
      stack.stackTagCompound.setInteger("durability", ++durability);
      return durability >= getMaxDurability(stack);
   }

   public static int getMaxDurability(ItemStack stack) {
      ItemArcElectrode.EnumElectrodeType num = EnumUtil.grabEnumSafely(ItemArcElectrode.EnumElectrodeType.class, stack.getItemDamage());
      return num.durability;
   }

   public boolean showDurabilityBar(ItemStack stack) {
      return this.getDurabilityForDisplay(stack) > 0.0;
   }

   public double getDurabilityForDisplay(ItemStack stack) {
      return (double)getDurability(stack) / getMaxDurability(stack);
   }

   public static enum EnumElectrodeType {
      GRAPHITE(10),
      LANTHANIUM(100),
      DESH(500),
      SATURNITE(1500);

      public int durability;

      private EnumElectrodeType(int dura) {
         this.durability = dura;
      }
   }
}

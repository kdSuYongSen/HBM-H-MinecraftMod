package api.hbm.energymk2;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

public interface IBatteryItem {
   void chargeBattery(ItemStack var1, long var2);

   void setCharge(ItemStack var1, long var2);

   void dischargeBattery(ItemStack var1, long var2);

   long getCharge(ItemStack var1);

   long getMaxCharge(ItemStack var1);

   long getChargeRate(ItemStack var1);

   long getDischargeRate(ItemStack var1);

   default String getChargeTagName() {
      return "charge";
   }

   static String getChargeTagName(ItemStack stack) {
      return ((IBatteryItem)stack.getItem()).getChargeTagName();
   }

   static ItemStack emptyBattery(ItemStack stack) {
      if (stack != null && stack.getItem() instanceof IBatteryItem) {
         String keyName = getChargeTagName(stack);
         ItemStack stackOut = stack.copy();
         stackOut.stackTagCompound = new NBTTagCompound();
         stackOut.stackTagCompound.setLong(keyName, 0L);
         return stackOut.copy();
      } else {
         return null;
      }
   }

   static ItemStack emptyBattery(Item item) {
      return item instanceof IBatteryItem ? emptyBattery(new ItemStack(item)) : null;
   }
}

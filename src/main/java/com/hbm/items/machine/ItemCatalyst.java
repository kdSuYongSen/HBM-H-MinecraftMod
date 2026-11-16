package com.hbm.items.machine;

import java.util.List;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

public class ItemCatalyst extends Item {
   int color;
   long powerAbs;
   float powerMod;
   float heatMod;
   float fuelMod;

   public ItemCatalyst(int color) {
      this.color = color;
      this.powerAbs = 0L;
      this.powerMod = 1.0F;
      this.heatMod = 1.0F;
      this.fuelMod = 1.0F;
   }

   public ItemCatalyst(int color, long powerAbs, float powerMod, float heatMod, float fuelMod) {
      this.color = color;
      this.powerAbs = powerAbs;
      this.powerMod = powerMod;
      this.heatMod = heatMod;
      this.fuelMod = fuelMod;
   }

   public int getColor() {
      return this.color;
   }

   public void addInformation(ItemStack itemstack, EntityPlayer player, List list, boolean bool) {
      list.add("Adds spice to the core.");
      list.add("Look at all those colors!");
   }

   public static long getPowerAbs(ItemStack stack) {
      return stack != null && stack.getItem() instanceof ItemCatalyst ? ((ItemCatalyst)stack.getItem()).powerAbs : 0L;
   }

   public static float getPowerMod(ItemStack stack) {
      return stack != null && stack.getItem() instanceof ItemCatalyst ? ((ItemCatalyst)stack.getItem()).powerMod : 0.0F;
   }

   public static float getHeatMod(ItemStack stack) {
      return stack != null && stack.getItem() instanceof ItemCatalyst ? ((ItemCatalyst)stack.getItem()).heatMod : 0.0F;
   }

   public static float getFuelMod(ItemStack stack) {
      return stack != null && stack.getItem() instanceof ItemCatalyst ? ((ItemCatalyst)stack.getItem()).fuelMod : 0.0F;
   }
}

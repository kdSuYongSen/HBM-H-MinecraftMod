package com.hbm.items.armor;

public class ItemModBattery extends ItemArmorMod {
   public double mod;

   public ItemModBattery(double mod) {
      super(8, true, true, true, true);
      this.mod = mod;
   }
}

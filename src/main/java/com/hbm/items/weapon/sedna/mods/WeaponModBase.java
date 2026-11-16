package com.hbm.items.weapon.sedna.mods;

public abstract class WeaponModBase implements IWeaponMod {
   public static final int PRIORITY_SET = 1000000;
   public static final int PRIORITY_MULTIPLICATIVE = 1000;
   public static final int PRIORITY_ADDITIVE = 500;
   public static final int PRIORITY_MULT_FINAL = -1;
   public String[] slots;
   public int priority = 0;

   public WeaponModBase(int id, String... slots) {
      this.slots = slots;
      XWeaponModManager.idToMod.put(id, this);
   }

   public WeaponModBase setPriority(int priority) {
      this.priority = priority;
      return this;
   }

   @Override
   public int getModPriority() {
      return this.priority;
   }

   @Override
   public String[] getSlots() {
      return this.slots;
   }

   public <T> T cast(Object arg, T castTo) {
      return (T)arg;
   }
}

package com.hbm.items.weapon.sedna.mods;

import net.minecraft.item.ItemStack;

public class WeaponModDrill extends WeaponModBase {
   protected float damage = 1.0F;
   protected double reach = 1.0;
   protected float dt = -1.0F;
   protected float pierce = -1.0F;
   protected int aoe = -1;
   protected int harvest = -1;

   public WeaponModDrill(int id) {
      super(id, "DRILL");
      this.setPriority(1000000);
   }

   public WeaponModDrill damage(float damage) {
      this.damage = damage;
      return this;
   }

   public WeaponModDrill reach(double reach) {
      this.reach = reach;
      return this;
   }

   public WeaponModDrill dt(float dt) {
      this.dt = dt;
      return this;
   }

   public WeaponModDrill pierce(float pierce) {
      this.pierce = pierce;
      return this;
   }

   public WeaponModDrill aoe(int aoe) {
      this.aoe = aoe;
      return this;
   }

   public WeaponModDrill harvest(int harvest) {
      this.harvest = harvest;
      return this;
   }

   @Override
   public <T> T eval(T base, ItemStack gun, String key, Object parent) {
      if (key.equals("F_BASEDAMAGE")) {
         return this.cast((Float)base * this.damage, base);
      } else if (key.equals("D_REACH")) {
         return this.cast((Double)base * this.reach, base);
      } else if (key.equals("F_DTNEG") && this.dt >= 0.0F) {
         return this.cast(this.dt, base);
      } else if (key.equals("F_PIERCE") && this.pierce >= 0.0F) {
         return this.cast(this.pierce, base);
      } else if (key.equals("I_AOE") && this.aoe >= 0) {
         return this.cast(this.aoe, base);
      } else {
         return key.equals("I_HARVEST") && this.harvest >= 0 ? this.cast(this.harvest, base) : base;
      }
   }
}

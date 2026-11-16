package com.hbm.items.weapon.grenade;

import com.hbm.items.ItemEnumMulti;

public class ItemGrenadeShell extends ItemEnumMulti {
   public ItemGrenadeShell() {
      super(ItemGrenadeShell.EnumGrenadeShell.class, true, true);
   }

   public static enum EnumGrenadeShell {
      FRAG(4, 30, 0.5, 1.0),
      STICK(4, 43, 0.25, 1.5),
      TECH(2, 30, 0.5, 1.0),
      NUKE(1, 43, 0.25, 1.5);

      private int stackLimit;
      private int drawDuration;
      private double bounceModifier = 1.0;
      private double yeetForce = 1.0;

      private EnumGrenadeShell(int stackLimit, int drawDuration, double bounceModifier, double yeetForce) {
         this.stackLimit = stackLimit;
         this.drawDuration = drawDuration;
         this.bounceModifier = bounceModifier;
         this.yeetForce = yeetForce;
      }

      public int getStackLimit() {
         return this.stackLimit;
      }

      public int getDrawDuration() {
         return this.drawDuration;
      }

      public double getBounce() {
         return this.bounceModifier;
      }

      public double getYeetForce() {
         return this.yeetForce;
      }
   }
}

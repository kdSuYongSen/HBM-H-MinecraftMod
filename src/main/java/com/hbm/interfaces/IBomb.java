package com.hbm.interfaces;

import net.minecraft.world.World;

public interface IBomb {
   IBomb.BombReturnCode explode(World var1, int var2, int var3, int var4);

   public static enum BombReturnCode {
      UNDEFINED(false, ""),
      DETONATED(true, "bomb.detonated"),
      TRIGGERED(true, "bomb.triggered"),
      LAUNCHED(true, "bomb.launched"),
      ERROR_MISSING_COMPONENT(false, "bomb.missingComponent"),
      ERROR_INCOMPATIBLE(false, "bomb.incompatible"),
      ERROR_NO_BOMB(false, "bomb.nobomb");

      private String unloc;
      private boolean success;

      private BombReturnCode(boolean success, String unloc) {
         this.unloc = unloc;
         this.success = success;
      }

      public String getUnlocalizedMessage() {
         return this.unloc;
      }

      public boolean wasSuccessful() {
         return this.success;
      }
   }
}

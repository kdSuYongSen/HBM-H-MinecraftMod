package com.hbm.tileentity.machine.rbmk;

import com.hbm.entity.projectile.EntityRBMKDebris;

public class TileEntityRBMKBlank extends TileEntityRBMKBase {
   @Override
   public void onMelt(int reduce) {
      int count = 1 + this.worldObj.rand.nextInt(2);

      for (int i = 0; i < count; i++) {
         this.spawnDebris(EntityRBMKDebris.DebrisType.BLANK);
      }

      super.onMelt(reduce);
   }

   @Override
   public TileEntityRBMKConsole.ColumnType getConsoleType() {
      return TileEntityRBMKConsole.ColumnType.BLANK;
   }
}

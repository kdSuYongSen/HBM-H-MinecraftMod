package com.hbm.tileentity.machine.rbmk;

import com.hbm.entity.projectile.EntityRBMKDebris;
import com.hbm.handler.neutron.RBMKNeutronHandler;

public class TileEntityRBMKReflector extends TileEntityRBMKBase {
   @Override
   public void onMelt(int reduce) {
      int count = 1 + this.worldObj.rand.nextInt(2);

      for (int i = 0; i < count; i++) {
         this.spawnDebris(EntityRBMKDebris.DebrisType.BLANK);
      }

      super.onMelt(reduce);
   }

   @Override
   public RBMKNeutronHandler.RBMKType getRBMKType() {
      return RBMKNeutronHandler.RBMKType.REFLECTOR;
   }

   @Override
   public TileEntityRBMKConsole.ColumnType getConsoleType() {
      return TileEntityRBMKConsole.ColumnType.REFLECTOR;
   }
}

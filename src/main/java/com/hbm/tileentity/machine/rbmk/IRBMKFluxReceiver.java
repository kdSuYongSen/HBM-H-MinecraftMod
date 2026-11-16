package com.hbm.tileentity.machine.rbmk;

import com.hbm.handler.neutron.NeutronStream;

public interface IRBMKFluxReceiver {
   void receiveFlux(NeutronStream var1);

   public static enum NType {
      FAST("trait.rbmk.neutron.fast"),
      SLOW("trait.rbmk.neutron.slow"),
      ANY("trait.rbmk.neutron.any");

      public String unlocalized;

      private NType(String loc) {
         this.unlocalized = loc;
      }
   }
}

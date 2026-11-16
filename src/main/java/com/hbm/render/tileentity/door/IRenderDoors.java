package com.hbm.render.tileentity.door;

import com.hbm.render.anim.BusAnimation;
import com.hbm.render.anim.BusAnimationSequence;
import com.hbm.render.anim.HbmAnimations;
import com.hbm.tileentity.TileEntityDoorGeneric;
import com.hbm.util.Clock;
import java.nio.DoubleBuffer;

public interface IRenderDoors {
   void render(TileEntityDoorGeneric var1, DoubleBuffer var2);

   static double[] getRelevantTransformation(String bus, HbmAnimations.Animation anim) {
      if (anim != null) {
         BusAnimation buses = anim.animation;
         int millis = (int)(Clock.get_ms() - anim.startMillis);
         BusAnimationSequence seq = buses.getBus(bus);
         if (seq != null) {
            double[] trans = seq.getTransformation(millis);
            if (trans != null) {
               return trans;
            }
         }
      }

      return new double[]{0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 1.0, 1.0, 1.0, 0.0, 0.0, 0.0, 0.0, 1.0, 2.0};
   }
}

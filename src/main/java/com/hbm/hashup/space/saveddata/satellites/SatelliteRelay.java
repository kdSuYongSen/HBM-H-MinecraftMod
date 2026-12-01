// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/saveddata/satellites/SatelliteRelay.java（1:1，仅重写包名）
package com.hbm.hashup.space.saveddata.satellites;

import com.hbm.main.MainRegistry;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;
import com.hbm.hashup.space.content.SpaceAchievements;

public class SatelliteRelay extends Satellite {
   public SatelliteRelay() {
      this.satIface = Satellite.Interfaces.NONE;
   }

   @Override
   public void onOrbit(World world, double x, double y, double z) {
      for (Object p : world.playerEntities) {
         ((EntityPlayer)p).triggerAchievement(SpaceAchievements.achFOEQ);
      }
   }

   @Override
   protected float[] getColor() {
      return new float[]{0.0F, 0.0F, 0.0F, 0.0F};
   }
}

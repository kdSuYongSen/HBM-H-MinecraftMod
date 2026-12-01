// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/saveddata/satellites/SatelliteResonator.java（1:1，仅重写包名）
package com.hbm.hashup.space.saveddata.satellites;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.world.World;

public class SatelliteResonator extends Satellite {
   public SatelliteResonator() {
      this.coordAcs.add(Satellite.CoordActions.HAS_Y);
      this.satIface = Satellite.Interfaces.SAT_COORD;
   }

   @Override
   public void onCoordAction(World world, EntityPlayer player, int x, int y, int z) {
      if (player instanceof EntityPlayerMP) {
         world.playSoundEffect(player.posX, player.posY, player.posZ, "mob.endermen.portal", 1.0F, 1.0F);
         player.mountEntity(null);
         ((EntityPlayerMP)player).playerNetServerHandler.setPlayerLocation(x + 0.5, y, z + 0.5, player.rotationYaw, player.rotationPitch);
         world.playSoundEffect(player.posX, player.posY, player.posZ, "mob.endermen.portal", 1.0F, 1.0F);
      }
   }

   @Override
   protected float[] getColor() {
      return new float[]{1.0F, 0.646F, 0.181F, 1.0F};
   }
}

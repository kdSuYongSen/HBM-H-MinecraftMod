// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/dim/WorldTypeTeleport.java（1:1，仅重写包名）
package com.hbm.hashup.space.dim;

import com.hbm.hashup.space.config.SpaceConfig;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.WorldType;

public class WorldTypeTeleport extends WorldType {
   public static WorldType martian;

   public WorldTypeTeleport(String name) {
      super(name);
   }

   public static void init() {
      martian = new WorldTypeTeleport("martian");
   }

   public void onPlayerJoin(EntityPlayer player) {
      if (this == martian) {
         CelestialTeleporter.teleport(player, SpaceConfig.dunaDimension, 0.0, 0.0, 0.0, true);
      }
   }
}

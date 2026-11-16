package com.hbm.handler.neutron;

import com.hbm.tileentity.machine.rbmk.RBMKDials;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent.Phase;
import cpw.mods.fml.common.gameevent.TickEvent.ServerTickEvent;
import java.util.Map.Entry;
import net.minecraft.world.World;

public class NeutronHandler {
   private static int ticks = 0;

   @SubscribeEvent
   public void onServerTick(ServerTickEvent event) {
      if (event.phase == Phase.START) {
         int cacheTime = 20;
         boolean cacheClear = ticks >= cacheTime;
         if (cacheClear) {
            ticks = 0;
         }

         ticks++;
         NeutronNodeWorld.removeEmptyWorlds();

         for (Entry<World, NeutronNodeWorld.StreamWorld> world : NeutronNodeWorld.streamWorlds.entrySet()) {
            RBMKNeutronHandler.reflectorEfficiency = RBMKDials.getReflectorEfficiency(world.getKey());
            RBMKNeutronHandler.absorberEfficiency = RBMKDials.getAbsorberEfficiency(world.getKey());
            RBMKNeutronHandler.moderatorEfficiency = RBMKDials.getModeratorEfficiency(world.getKey());
            RBMKNeutronHandler.columnHeight = RBMKDials.getColumnHeight(world.getKey()) + 1;
            RBMKNeutronHandler.fluxRange = RBMKDials.getFluxRange(world.getKey());
            world.getValue().runStreamInteractions(world.getKey());
            world.getValue().removeAllStreams();
            if (cacheClear) {
               world.getValue().cleanNodes();
            }
         }
      }
   }
}

// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/handler/atmosphere/ChunkAtmosphereManager.java（1:1，仅重写包名）
package com.hbm.hashup.space.handler.atmosphere;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent.ServerTickEvent;
import cpw.mods.fml.common.gameevent.TickEvent.WorldTickEvent;
import net.minecraftforge.event.terraingen.SaplingGrowTreeEvent;
import net.minecraftforge.event.world.BlockEvent.BreakEvent;
import net.minecraftforge.event.world.BlockEvent.PlaceEvent;
import net.minecraftforge.event.world.ExplosionEvent.Detonate;
import net.minecraftforge.event.world.WorldEvent.Load;
import net.minecraftforge.event.world.WorldEvent.Unload;

public class ChunkAtmosphereManager {
   public static ChunkAtmosphereHandler proxy = new ChunkAtmosphereHandler();

   @SubscribeEvent
   public void onWorldLoad(Load event) {
      proxy.receiveWorldLoad(event);
   }

   @SubscribeEvent
   public void onWorldUnload(Unload event) {
      proxy.receiveWorldUnload(event);
   }

   @SubscribeEvent
   public void onWorldTick(WorldTickEvent event) {
      proxy.receiveWorldTick(event);
   }

   @SubscribeEvent
   public void onBlockPlace(PlaceEvent event) {
      proxy.receiveBlockPlaced(event);
   }

   @SubscribeEvent
   public void onBlockBreak(BreakEvent event) {
      proxy.receiveBlockBroken(event);
   }

   @SubscribeEvent
   public void onDetonate(Detonate event) {
      proxy.receiveDetonate(event);
   }

   @SubscribeEvent
   public void onServerTick(ServerTickEvent event) {
      proxy.receiveServerTick(event);
   }

   @SubscribeEvent
   public void onTreeGrow(SaplingGrowTreeEvent event) {
      proxy.receiveTreeGrow(event);
   }
}

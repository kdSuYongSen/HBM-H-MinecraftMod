package com.hbm.handler.radiation;

import com.hbm.config.RadiationConfig;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent.Phase;
import cpw.mods.fml.common.gameevent.TickEvent.ServerTickEvent;
import cpw.mods.fml.relauncher.Side;
import net.minecraftforge.event.world.ChunkDataEvent.Save;
import net.minecraftforge.event.world.WorldEvent.Load;
import net.minecraftforge.event.world.WorldEvent.Unload;

public class ChunkRadiationManager {
   public static ChunkRadiationHandler proxy = new ChunkRadiationHandlerSimple();
   int eggTimer = 0;

   @SubscribeEvent
   public void onWorldLoad(Load event) {
      if (RadiationConfig.enableChunkRads) {
         proxy.receiveWorldLoad(event);
      }
   }

   @SubscribeEvent
   public void onWorldUnload(Unload event) {
      if (RadiationConfig.enableChunkRads) {
         proxy.receiveWorldUnload(event);
      }
   }

   @SubscribeEvent
   public void onChunkLoad(net.minecraftforge.event.world.ChunkDataEvent.Load event) {
      if (RadiationConfig.enableChunkRads) {
         proxy.receiveChunkLoad(event);
      }
   }

   @SubscribeEvent
   public void onChunkSave(Save event) {
      if (RadiationConfig.enableChunkRads) {
         proxy.receiveChunkSave(event);
      }
   }

   @SubscribeEvent
   public void onChunkUnload(net.minecraftforge.event.world.ChunkEvent.Unload event) {
      if (RadiationConfig.enableChunkRads) {
         proxy.receiveChunkUnload(event);
      }
   }

   @SubscribeEvent
   public void updateSystem(ServerTickEvent event) {
      if (RadiationConfig.enableChunkRads && event.side == Side.SERVER && event.phase == Phase.END) {
         this.eggTimer++;
         if (this.eggTimer >= 20) {
            proxy.updateSystem();
            this.eggTimer = 0;
         }

         if (RadiationConfig.worldRadEffects) {
            proxy.handleWorldDestruction();
         }

         proxy.receiveWorldTick(event);
      }
   }
}

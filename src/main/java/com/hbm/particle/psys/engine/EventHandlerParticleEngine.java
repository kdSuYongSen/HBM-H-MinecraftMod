package com.hbm.particle.psys.engine;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent.Phase;
import cpw.mods.fml.common.gameevent.TickEvent.WorldTickEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.event.world.WorldEvent.Load;

@SideOnly(Side.CLIENT)
public class EventHandlerParticleEngine {
   @SubscribeEvent
   public void worldTick(WorldTickEvent event) {
      if (event.phase == Phase.START) {
      }
   }

   @SubscribeEvent
   public void onRenderWorldLast(RenderWorldLastEvent event) {
   }

   @SubscribeEvent
   public void onWorldLoad(Load event) {
      ParticleEngine.INSTANCE = new ParticleEngine(event.world, Minecraft.getMinecraft().renderEngine);
   }
}

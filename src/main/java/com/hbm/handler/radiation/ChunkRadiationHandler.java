package com.hbm.handler.radiation;

import cpw.mods.fml.common.gameevent.TickEvent.ServerTickEvent;
import net.minecraft.world.World;
import net.minecraftforge.event.world.ChunkDataEvent.Save;
import net.minecraftforge.event.world.WorldEvent.Load;
import net.minecraftforge.event.world.WorldEvent.Unload;

public abstract class ChunkRadiationHandler {
   public abstract void updateSystem();

   public abstract float getRadiation(World var1, int var2, int var3, int var4);

   public abstract void setRadiation(World var1, int var2, int var3, int var4, float var5);

   public abstract void incrementRad(World var1, int var2, int var3, int var4, float var5);

   public abstract void decrementRad(World var1, int var2, int var3, int var4, float var5);

   public abstract void clearSystem(World var1);

   public void receiveWorldLoad(Load event) {
   }

   public void receiveWorldUnload(Unload event) {
   }

   public void receiveWorldTick(ServerTickEvent event) {
   }

   public void receiveChunkLoad(net.minecraftforge.event.world.ChunkDataEvent.Load event) {
   }

   public void receiveChunkSave(Save event) {
   }

   public void receiveChunkUnload(net.minecraftforge.event.world.ChunkEvent.Unload event) {
   }

   public void handleWorldDestruction() {
   }
}

package com.hbm.handler.radiation;

import com.hbm.interfaces.Untested;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.util.MathHelper;
import net.minecraft.world.ChunkCoordIntPair;
import net.minecraft.world.World;
import net.minecraftforge.event.world.ChunkDataEvent.Save;
import net.minecraftforge.event.world.WorldEvent.Load;
import net.minecraftforge.event.world.WorldEvent.Unload;

public class ChunkRadiationHandler3D extends ChunkRadiationHandler {
   private Map<World, ChunkRadiationHandler3D.ThreeDimRadiationPerWorld> perWorld = new HashMap<>();
   private static final String NBT_KEY_CHUNK_RADIATION = "hfr_3d_radiation_";

   @Untested
   @Override
   public float getRadiation(World world, int x, int y, int z) {
      ChunkRadiationHandler3D.ThreeDimRadiationPerWorld radWorld = this.perWorld.get(world);
      if (radWorld != null) {
         ChunkCoordIntPair coords = new ChunkCoordIntPair(x >> 4, z >> 4);
         int yReg = MathHelper.clamp_int(y >> 4, 0, 15);
         Float rad = radWorld.radiation.get(coords)[yReg];
         return rad == null ? 0.0F : rad;
      } else {
         return 0.0F;
      }
   }

   @Override
   public void setRadiation(World world, int x, int y, int z, float rad) {
      ChunkRadiationHandler3D.ThreeDimRadiationPerWorld radWorld = this.perWorld.get(world);
      if (radWorld != null && world.blockExists(x, 0, z)) {
         ChunkCoordIntPair coords = new ChunkCoordIntPair(x >> 4, z >> 4);
         int yReg = MathHelper.clamp_int(y >> 4, 0, 15);
         if (radWorld.radiation.containsKey(coords)) {
            radWorld.radiation.get(coords)[yReg] = rad;
         }

         world.getChunkFromBlockCoords(x, z).isModified = true;
      }
   }

   @Override
   public void incrementRad(World world, int x, int y, int z, float rad) {
      this.setRadiation(world, x, y, z, this.getRadiation(world, x, y, z) + rad);
   }

   @Override
   public void decrementRad(World world, int x, int y, int z, float rad) {
      this.setRadiation(world, x, y, z, Math.max(this.getRadiation(world, x, y, z) - rad, 0.0F));
   }

   @Untested
   @Override
   public void updateSystem() {
      for (Entry<World, ChunkRadiationHandler3D.ThreeDimRadiationPerWorld> entry : this.perWorld.entrySet()) {
         Map<ChunkCoordIntPair, Float[]> radiation = entry.getValue().radiation;
         Map<ChunkCoordIntPair, Float[]> buff = new HashMap<>(radiation);
         radiation.clear();

         for (Entry<ChunkCoordIntPair, Float[]> chunk : buff.entrySet()) {
            ChunkCoordIntPair coord = chunk.getKey();

            for (int y = 0; y < 16; y++) {
               for (int i = -1; i <= 1; i++) {
                  for (int j = -1; j <= 1; j++) {
                     for (int k = -1; k <= 1; k++) {
                        int type = Math.abs(i) + Math.abs(j) + Math.abs(k);
                        if (type != 3) {
                           float percent = type == 0 ? 0.6F : (type == 1 ? 0.075F : 0.025F);
                           ChunkCoordIntPair newCoord = new ChunkCoordIntPair(coord.chunkXPos + i, coord.chunkZPos + k);
                           if (buff.containsKey(newCoord)) {
                              int newY = MathHelper.clamp_int(y + j, 0, 15);
                              Float[] vals = radiation.get(newCoord);
                              float newRad = vals[newY] + chunk.getValue()[newY] * percent;
                              vals[newY] = Math.max(0.0F, newRad * 0.999F - 0.05F);
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   @Override
   public void clearSystem(World world) {
      ChunkRadiationHandler3D.ThreeDimRadiationPerWorld radWorld = this.perWorld.get(world);
      if (radWorld != null) {
         radWorld.radiation.clear();
      }
   }

   @Override
   public void receiveWorldLoad(Load event) {
      if (!event.world.isRemote) {
         this.perWorld.put(event.world, new ChunkRadiationHandler3D.ThreeDimRadiationPerWorld());
      }
   }

   @Override
   public void receiveWorldUnload(Unload event) {
      if (!event.world.isRemote) {
         this.perWorld.remove(event.world);
      }
   }

   @Override
   public void receiveChunkLoad(net.minecraftforge.event.world.ChunkDataEvent.Load event) {
      if (!event.world.isRemote) {
         ChunkRadiationHandler3D.ThreeDimRadiationPerWorld radWorld = this.perWorld.get(event.world);
         if (radWorld != null) {
            Float[] vals = new Float[16];

            for (int i = 0; i < 16; i++) {
               vals[i] = event.getData().getFloat("hfr_3d_radiation_" + i);
            }

            radWorld.radiation.put(event.getChunk().getChunkCoordIntPair(), vals);
         }
      }
   }

   @Override
   public void receiveChunkSave(Save event) {
      if (!event.world.isRemote) {
         ChunkRadiationHandler3D.ThreeDimRadiationPerWorld radWorld = this.perWorld.get(event.world);
         if (radWorld != null) {
            Float[] vals = radWorld.radiation.get(event.getChunk().getChunkCoordIntPair());

            for (int i = 0; i < 16; i++) {
               float rad = vals[i] == null ? 0.0F : vals[i];
               event.getData().setFloat("hfr_3d_radiation_" + i, rad);
            }
         }
      }
   }

   @Override
   public void receiveChunkUnload(net.minecraftforge.event.world.ChunkEvent.Unload event) {
      if (!event.world.isRemote) {
         ChunkRadiationHandler3D.ThreeDimRadiationPerWorld radWorld = this.perWorld.get(event.world);
         if (radWorld != null) {
            radWorld.radiation.remove(event.getChunk());
         }
      }
   }

   public static class ThreeDimRadiationPerWorld {
      public Map<ChunkCoordIntPair, Float[]> radiation = new HashMap<>();
   }
}

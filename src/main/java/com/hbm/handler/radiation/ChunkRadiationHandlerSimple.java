package com.hbm.handler.radiation;

import com.hbm.blocks.ModBlocks;
import com.hbm.config.RadiationConfig;
import com.hbm.main.MainRegistry;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.MathHelper;
import net.minecraft.world.ChunkCoordIntPair;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraft.world.gen.ChunkProviderServer;
import net.minecraftforge.event.world.ChunkDataEvent.Save;
import net.minecraftforge.event.world.WorldEvent.Load;
import net.minecraftforge.event.world.WorldEvent.Unload;

public class ChunkRadiationHandlerSimple extends ChunkRadiationHandler {
   private Map<World, ChunkRadiationHandlerSimple.SimpleRadiationPerWorld> perWorld = new HashMap<>();
   private static final float maxRad = 100000.0F;
   private static final String NBT_KEY_CHUNK_RADIATION = "hfr_simple_radiation";

   @Override
   public float getRadiation(World world, int x, int y, int z) {
      ChunkRadiationHandlerSimple.SimpleRadiationPerWorld radWorld = this.perWorld.get(world);
      if (radWorld != null) {
         ChunkCoordIntPair coords = new ChunkCoordIntPair(x >> 4, z >> 4);
         Float rad = radWorld.radiation.get(coords);
         return rad == null ? 0.0F : MathHelper.clamp_float(rad, 0.0F, 100000.0F);
      } else {
         return 0.0F;
      }
   }

   @Override
   public void setRadiation(World world, int x, int y, int z, float rad) {
      ChunkRadiationHandlerSimple.SimpleRadiationPerWorld radWorld = this.perWorld.get(world);
      if (radWorld != null && world.blockExists(x, 0, z)) {
         ChunkCoordIntPair coords = new ChunkCoordIntPair(x >> 4, z >> 4);
         radWorld.radiation.put(coords, MathHelper.clamp_float(rad, 0.0F, 100000.0F));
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

   @Override
   public void updateSystem() {
      for (Entry<World, ChunkRadiationHandlerSimple.SimpleRadiationPerWorld> entry : this.perWorld.entrySet()) {
         Map<ChunkCoordIntPair, Float> radiation = entry.getValue().radiation;
         Map<ChunkCoordIntPair, Float> buff = new HashMap<>(radiation);
         radiation.clear();
         World world = entry.getKey();

         for (Entry<ChunkCoordIntPair, Float> chunk : buff.entrySet()) {
            if (chunk.getValue() != 0.0F) {
               ChunkCoordIntPair coord = chunk.getKey();

               for (int i = -1; i <= 1; i++) {
                  for (int j = -1; j <= 1; j++) {
                     int type = Math.abs(i) + Math.abs(j);
                     float percent = type == 0 ? 0.6F : (type == 1 ? 0.075F : 0.025F);
                     ChunkCoordIntPair newCoord = new ChunkCoordIntPair(coord.chunkXPos + i, coord.chunkZPos + j);
                     if (buff.containsKey(newCoord)) {
                        Float val = radiation.get(newCoord);
                        float rad = val == null ? 0.0F : val;
                        float newRad = rad + chunk.getValue() * percent;
                        newRad = MathHelper.clamp_float(0.0F, newRad * 0.99F - 0.05F, 100000.0F);
                        radiation.put(newCoord, newRad);
                     } else {
                        radiation.put(newCoord, chunk.getValue() * percent);
                     }

                     float rad = radiation.get(newCoord);
                     if (rad > RadiationConfig.fogRad
                        && world != null
                        && world.rand.nextInt(RadiationConfig.fogCh) == 0
                        && world.getChunkProvider().chunkExists(coord.chunkXPos, coord.chunkZPos)) {
                        int x = coord.chunkXPos * 16 + world.rand.nextInt(16);
                        int z = coord.chunkZPos * 16 + world.rand.nextInt(16);
                        int y = world.getHeightValue(x, z) + world.rand.nextInt(5);
                        NBTTagCompound data = new NBTTagCompound();
                        data.setString("type", "radFog");
                        data.setDouble("posX", x);
                        data.setDouble("posY", y);
                        data.setDouble("posZ", z);
                        MainRegistry.proxy.effectNT(data);
                     }
                  }
               }
            }
         }
      }
   }

   @Override
   public void clearSystem(World world) {
      ChunkRadiationHandlerSimple.SimpleRadiationPerWorld radWorld = this.perWorld.get(world);
      if (radWorld != null) {
         radWorld.radiation.clear();
      }
   }

   @Override
   public void receiveWorldLoad(Load event) {
      if (!event.world.isRemote) {
         this.perWorld.put(event.world, new ChunkRadiationHandlerSimple.SimpleRadiationPerWorld());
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
         ChunkRadiationHandlerSimple.SimpleRadiationPerWorld radWorld = this.perWorld.get(event.world);
         if (radWorld != null) {
            radWorld.radiation.put(event.getChunk().getChunkCoordIntPair(), event.getData().getFloat("hfr_simple_radiation"));
         }
      }
   }

   @Override
   public void receiveChunkSave(Save event) {
      if (!event.world.isRemote) {
         ChunkRadiationHandlerSimple.SimpleRadiationPerWorld radWorld = this.perWorld.get(event.world);
         if (radWorld != null) {
            Float val = radWorld.radiation.get(event.getChunk().getChunkCoordIntPair());
            float rad = val == null ? 0.0F : val;
            event.getData().setFloat("hfr_simple_radiation", rad);
         }
      }
   }

   @Override
   public void receiveChunkUnload(net.minecraftforge.event.world.ChunkEvent.Unload event) {
      if (!event.world.isRemote) {
         ChunkRadiationHandlerSimple.SimpleRadiationPerWorld radWorld = this.perWorld.get(event.world);
         if (radWorld != null) {
            radWorld.radiation.remove(event.getChunk());
         }
      }
   }

   @Override
   public void handleWorldDestruction() {
      int count = 10;
      int threshold = 10;
      int chunks = 5;

      for (Entry<World, ChunkRadiationHandlerSimple.SimpleRadiationPerWorld> per : this.perWorld.entrySet()) {
         World world = per.getKey();
         ChunkRadiationHandlerSimple.SimpleRadiationPerWorld list = per.getValue();
         Object[] entries = list.radiation.entrySet().toArray();
         if (entries.length != 0) {
            for (int c = 0; c < chunks; c++) {
               Entry<ChunkCoordIntPair, Float> randEnt = (Entry<ChunkCoordIntPair, Float>)entries[world.rand.nextInt(entries.length)];
               ChunkCoordIntPair coords = randEnt.getKey();
               WorldServer serv = (WorldServer)world;
               ChunkProviderServer provider = (ChunkProviderServer)serv.getChunkProvider();

               for (int i = 0; i < count; i++) {
                  if (randEnt != null && !(randEnt.getValue() < threshold) && provider.chunkExists(coords.chunkXPos, coords.chunkZPos)) {
                     for (int a = 0; a < 16; a++) {
                        for (int b = 0; b < 16; b++) {
                           if (world.rand.nextInt(3) == 0) {
                              int x = coords.getCenterXPos() - 8 + a;
                              int z = coords.getCenterZPosition() - 8 + b;
                              int y = world.getHeightValue(x, z) - world.rand.nextInt(2);
                              if (world.getBlock(x, y, z) == Blocks.grass) {
                                 world.setBlock(x, y, z, ModBlocks.waste_earth);
                              } else if (world.getBlock(x, y, z) == Blocks.tallgrass) {
                                 world.setBlock(x, y, z, Blocks.air);
                              } else if (world.getBlock(x, y, z).getMaterial() == Material.leaves && world.getBlock(x, y, z) != ModBlocks.waste_leaves) {
                                 if (world.rand.nextInt(7) <= 5) {
                                    world.setBlock(x, y, z, ModBlocks.waste_leaves);
                                 } else {
                                    world.setBlock(x, y, z, Blocks.air);
                                 }
                              }
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   public static class SimpleRadiationPerWorld {
      public Map<ChunkCoordIntPair, Float> radiation = new HashMap<>();
   }
}

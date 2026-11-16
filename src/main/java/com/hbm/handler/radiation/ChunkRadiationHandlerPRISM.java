package com.hbm.handler.radiation;

import com.hbm.lib.Library;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.util.MathHelper;
import net.minecraft.world.ChunkCoordIntPair;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.storage.ExtendedBlockStorage;
import net.minecraftforge.common.DimensionManager;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.event.world.ChunkDataEvent.Save;
import net.minecraftforge.event.world.WorldEvent.Load;
import net.minecraftforge.event.world.WorldEvent.Unload;

public class ChunkRadiationHandlerPRISM extends ChunkRadiationHandler {
   public Map<World, ChunkRadiationHandlerPRISM.RadPerWorld> perWorld = new ConcurrentHashMap<>();
   public static int cycles = 0;
   public static final float MAX_RADIATION = 1000000.0F;
   private static final String NBT_KEY_CHUNK_RADIATION = "hfr_prism_radiation_";
   private static final String NBT_KEY_CHUNK_RESISTANCE = "hfr_prism_resistance_";
   private static final String NBT_KEY_CHUNK_EXISTS = "hfr_prism_exists_";
   public static final Map<ChunkCoordIntPair, ChunkRadiationHandlerPRISM.SubChunk[]> newAdditions = new HashMap<>();

   @Override
   public float getRadiation(World world, int x, int y, int z) {
      ChunkRadiationHandlerPRISM.RadPerWorld system = this.perWorld.get(world);
      if (system != null) {
         ChunkCoordIntPair coords = new ChunkCoordIntPair(x >> 4, z >> 4);
         int yReg = MathHelper.clamp_int(y >> 4, 0, 15);
         ChunkRadiationHandlerPRISM.SubChunk[] subChunks = system.radiation.get(coords);
         if (subChunks != null) {
            ChunkRadiationHandlerPRISM.SubChunk rad = subChunks[yReg];
            if (rad != null) {
               return rad.radiation;
            }
         }
      }

      return 0.0F;
   }

   @Override
   public void setRadiation(World world, int x, int y, int z, float rad) {
      if (Float.isNaN(rad)) {
         rad = 0.0F;
      }

      ChunkRadiationHandlerPRISM.RadPerWorld system = this.perWorld.get(world);
      if (system != null) {
         ChunkCoordIntPair coords = new ChunkCoordIntPair(x >> 4, z >> 4);
         int yReg = MathHelper.clamp_int(y >> 4, 0, 15);
         ChunkRadiationHandlerPRISM.SubChunk[] subChunks = system.radiation.get(coords);
         if (subChunks == null) {
            subChunks = new ChunkRadiationHandlerPRISM.SubChunk[16];
            system.radiation.put(coords, subChunks);
         }

         if (subChunks[yReg] == null) {
            subChunks[yReg] = new ChunkRadiationHandlerPRISM.SubChunk().rebuild(world, x, y, z);
         }

         subChunks[yReg].radiation = MathHelper.clamp_float(rad, 0.0F, 1000000.0F);
         world.getChunkFromBlockCoords(x, z).isModified = true;
      }
   }

   @Override
   public void incrementRad(World world, int x, int y, int z, float rad) {
      this.setRadiation(world, x, y, z, this.getRadiation(world, x, y, z) + rad);
   }

   @Override
   public void decrementRad(World world, int x, int y, int z, float rad) {
      this.setRadiation(world, x, y, z, this.getRadiation(world, x, y, z) - rad);
   }

   @Override
   public void receiveWorldLoad(Load event) {
      if (!event.world.isRemote) {
         this.perWorld.put(event.world, new ChunkRadiationHandlerPRISM.RadPerWorld());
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
         ChunkRadiationHandlerPRISM.RadPerWorld radWorld = this.perWorld.get(event.world);
         if (radWorld != null) {
            ChunkRadiationHandlerPRISM.SubChunk[] chunk = new ChunkRadiationHandlerPRISM.SubChunk[16];

            for (int i = 0; i < 16; i++) {
               if (!event.getData().getBoolean("hfr_prism_exists_" + i)) {
                  chunk[i] = new ChunkRadiationHandlerPRISM.SubChunk()
                     .rebuild(event.world, event.getChunk().xPosition << 4, i << 4, event.getChunk().zPosition << 4);
               } else {
                  ChunkRadiationHandlerPRISM.SubChunk sub = new ChunkRadiationHandlerPRISM.SubChunk();
                  chunk[i] = sub;
                  sub.radiation = event.getData().getFloat("hfr_prism_radiation_" + i);

                  for (int j = 0; j < 16; j++) {
                     sub.xResist[j] = event.getData().getFloat("hfr_prism_resistance_x_" + j + "_" + i);
                  }

                  for (int j = 0; j < 16; j++) {
                     sub.yResist[j] = event.getData().getFloat("hfr_prism_resistance_y_" + j + "_" + i);
                  }

                  for (int j = 0; j < 16; j++) {
                     sub.zResist[j] = event.getData().getFloat("hfr_prism_resistance_z_" + j + "_" + i);
                  }
               }
            }

            radWorld.radiation.put(event.getChunk().getChunkCoordIntPair(), chunk);
         }
      }
   }

   @Override
   public void receiveChunkSave(Save event) {
      if (!event.world.isRemote) {
         ChunkRadiationHandlerPRISM.RadPerWorld radWorld = this.perWorld.get(event.world);
         if (radWorld != null) {
            ChunkRadiationHandlerPRISM.SubChunk[] chunk = radWorld.radiation.get(event.getChunk().getChunkCoordIntPair());
            if (chunk != null) {
               for (int i = 0; i < 16; i++) {
                  ChunkRadiationHandlerPRISM.SubChunk sub = chunk[i];
                  if (sub != null) {
                     float rad = sub.radiation;
                     event.getData().setFloat("hfr_prism_radiation_" + i, rad);

                     for (int j = 0; j < 16; j++) {
                        event.getData().setFloat("hfr_prism_resistance_x_" + j + "_" + i, sub.xResist[j]);
                     }

                     for (int j = 0; j < 16; j++) {
                        event.getData().setFloat("hfr_prism_resistance_y_" + j + "_" + i, sub.yResist[j]);
                     }

                     for (int j = 0; j < 16; j++) {
                        event.getData().setFloat("hfr_prism_resistance_z_" + j + "_" + i, sub.zResist[j]);
                     }

                     event.getData().setBoolean("hfr_prism_exists_" + i, true);
                  }
               }
            }
         }
      }
   }

   @Override
   public void receiveChunkUnload(net.minecraftforge.event.world.ChunkEvent.Unload event) {
      if (!event.world.isRemote) {
         ChunkRadiationHandlerPRISM.RadPerWorld radWorld = this.perWorld.get(event.world);
         if (radWorld != null) {
            radWorld.radiation.remove(event.getChunk().getChunkCoordIntPair());
         }
      }
   }

   @Override
   public void updateSystem() {
      cycles++;

      for (WorldServer world : DimensionManager.getWorlds()) {
         ChunkRadiationHandlerPRISM.RadPerWorld system = this.perWorld.get(world);
         if (system != null) {
            int rebuildAllowance = 25;

            for (Entry<ChunkCoordIntPair, ChunkRadiationHandlerPRISM.SubChunk[]> chunk : system.radiation.entrySet()) {
               ChunkCoordIntPair coord = chunk.getKey();

               for (int i = 0; i < 16; i++) {
                  ChunkRadiationHandlerPRISM.SubChunk sub = chunk.getValue()[i];
                  boolean hasTriedRebuild = false;
                  if (sub != null) {
                     sub.prevRadiation = sub.radiation;
                     sub.radiation = 0.0F;
                     if (rebuildAllowance > 0 && sub.needsRebuild) {
                        sub.rebuild(world, coord.chunkXPos << 4, i << 4, coord.chunkZPos << 4);
                        if (!sub.needsRebuild) {
                           rebuildAllowance--;
                           hasTriedRebuild = true;
                        }
                     }

                     if (!hasTriedRebuild
                        && Math.abs(coord.chunkXPos * coord.chunkZPos) % 5 == cycles % 5
                        && world.getChunkProvider().chunkExists(coord.chunkXPos, coord.chunkZPos)) {
                        Chunk c = world.getChunkFromChunkCoords(coord.chunkXPos, coord.chunkZPos);
                        ExtendedBlockStorage[] xbs = c.getBlockStorageArray();
                        ExtendedBlockStorage subChunk = xbs[i];
                        int checksum = 0;
                        if (subChunk != null) {
                           for (int iX = 0; iX < 16; iX++) {
                              for (int iY = 0; iY < 16; iY++) {
                                 for (int iZ = 0; iZ < 16; iZ++) {
                                    checksum += subChunk.getBlockLSBArray()[MathHelper.clamp_int(iY << 8 | iZ << 4 | iX, 0, 4095)];
                                 }
                              }
                           }
                        }

                        if (checksum != sub.checksum) {
                           sub.rebuild(world, coord.chunkXPos << 4, i << 4, coord.chunkZPos << 4);
                        }
                     }
                  }
               }
            }

            for (Entry<ChunkCoordIntPair, ChunkRadiationHandlerPRISM.SubChunk[]> chunk : system.radiation.entrySet()) {
               if (!(getPrevChunkRadiation(chunk.getValue()) <= 0.0F)) {
                  for (int ix = 0; ix < 16; ix++) {
                     ChunkRadiationHandlerPRISM.SubChunk sub = chunk.getValue()[ix];
                     if (sub != null && !(sub.prevRadiation <= 0.0F) && !Float.isNaN(sub.prevRadiation) && !Float.isInfinite(sub.prevRadiation)) {
                        float radSpread = 0.0F;

                        for (ForgeDirection dir : ForgeDirection.VALID_DIRECTIONS) {
                           radSpread += spreadRadiation(world, sub, ix, chunk.getKey(), chunk.getValue(), system.radiation, dir);
                        }

                        sub.radiation = sub.radiation + (sub.prevRadiation - radSpread) * 0.95F;
                        sub.radiation--;
                        sub.radiation = MathHelper.clamp_float(sub.radiation, 0.0F, 1000000.0F);
                     }
                  }
               }
            }

            system.radiation.putAll(newAdditions);
            newAdditions.clear();
         }
      }
   }

   private static float spreadRadiation(
      World world,
      ChunkRadiationHandlerPRISM.SubChunk source,
      int y,
      ChunkCoordIntPair origin,
      ChunkRadiationHandlerPRISM.SubChunk[] chunk,
      Map<ChunkCoordIntPair, ChunkRadiationHandlerPRISM.SubChunk[]> map,
      ForgeDirection dir
   ) {
      float spread = 0.1F;
      float amount = source.prevRadiation * spread;
      if (amount <= 1.0F) {
         return 0.0F;
      } else if (dir.offsetY != 0) {
         if (dir == Library.POS_Y && y == 15) {
            return amount;
         } else if (dir == Library.NEG_Y && y == 0) {
            return amount;
         } else {
            if (chunk[y + dir.offsetY] == null) {
               chunk[y + dir.offsetY] = new ChunkRadiationHandlerPRISM.SubChunk()
                  .rebuild(world, origin.chunkXPos << 4, y + dir.offsetY << 4, origin.chunkZPos << 4);
            }

            ChunkRadiationHandlerPRISM.SubChunk to = chunk[y + dir.offsetY];
            return spreadRadiationTo(source, to, amount, dir);
         }
      } else {
         ChunkCoordIntPair newPos = new ChunkCoordIntPair(origin.chunkXPos + dir.offsetX, origin.chunkZPos + dir.offsetZ);
         if (!world.getChunkProvider().chunkExists(newPos.chunkXPos, newPos.chunkZPos)) {
            return amount;
         } else {
            ChunkRadiationHandlerPRISM.SubChunk[] newChunk = map.get(newPos);
            if (newChunk == null) {
               newChunk = new ChunkRadiationHandlerPRISM.SubChunk[16];
               newAdditions.put(newPos, newChunk);
            }

            if (newChunk[y] == null) {
               newChunk[y] = new ChunkRadiationHandlerPRISM.SubChunk().rebuild(world, newPos.chunkXPos << 4, y << 4, newPos.chunkZPos << 4);
            }

            ChunkRadiationHandlerPRISM.SubChunk to = newChunk[y];
            return spreadRadiationTo(source, to, amount, dir);
         }
      }
   }

   private static float spreadRadiationTo(
      ChunkRadiationHandlerPRISM.SubChunk from, ChunkRadiationHandlerPRISM.SubChunk to, float amount, ForgeDirection movement
   ) {
      float resistance = from.getResistanceValue(movement.getOpposite()) + to.getResistanceValue(movement);
      double fun = Math.pow(Math.E, -resistance / 10000.0);
      float toMove = (float)Math.min(amount * fun, (double)amount);
      to.radiation += toMove;
      return toMove;
   }

   private static float getPrevChunkRadiation(ChunkRadiationHandlerPRISM.SubChunk[] chunk) {
      float rad = 0.0F;

      for (ChunkRadiationHandlerPRISM.SubChunk sub : chunk) {
         if (sub != null) {
            rad += sub.prevRadiation;
         }
      }

      return rad;
   }

   @Override
   public void clearSystem(World world) {
      ChunkRadiationHandlerPRISM.RadPerWorld system = this.perWorld.get(world);
      if (system != null) {
         system.radiation.clear();
      }
   }

   public static class RadPerWorld {
      public Map<ChunkCoordIntPair, ChunkRadiationHandlerPRISM.SubChunk[]> radiation = new ConcurrentHashMap<>();
   }

   public static class SubChunk {
      public float prevRadiation;
      public float radiation;
      public float[] xResist = new float[16];
      public float[] yResist = new float[16];
      public float[] zResist = new float[16];
      public boolean needsRebuild = false;
      public int checksum = 0;

      public ChunkRadiationHandlerPRISM.SubChunk rebuild(World world, int x, int y, int z) {
         this.needsRebuild = true;
         int cX = x >> 4;
         int cY = MathHelper.clamp_int(y >> 4, 0, 15);
         int cZ = z >> 4;
         if (!world.getChunkProvider().chunkExists(cX, cZ)) {
            return this;
         } else {
            int tX = cX << 4;
            int tY = cY << 4;
            int tZ = cZ << 4;

            for (int i = 0; i < 16; i++) {
               this.xResist[i] = this.yResist[i] = this.zResist[i] = 0.0F;
            }

            Chunk chunk = world.getChunkFromChunkCoords(cX, cZ);
            ExtendedBlockStorage[] xbs = chunk.getBlockStorageArray();
            ExtendedBlockStorage subChunk = xbs[cY];
            this.checksum = 0;
            if (subChunk != null) {
               for (int iX = 0; iX < 16; iX++) {
                  for (int iY = 0; iY < 16; iY++) {
                     for (int iZ = 0; iZ < 16; iZ++) {
                        Block b = subChunk.getBlockByExtId(iX, iY, iZ);
                        if (b.getMaterial() != Material.air) {
                           float resistance = Math.min(b.getExplosionResistance(null, world, tX + iX, tY + iY, tZ + iZ, x, y, z), 100.0F);
                           this.xResist[iX] = this.xResist[iX] + resistance;
                           this.yResist[iY] = this.yResist[iY] + resistance;
                           this.zResist[iZ] = this.zResist[iZ] + resistance;
                           this.checksum = this.checksum + subChunk.getBlockLSBArray()[MathHelper.clamp_int(iY << 8 | iZ << 4 | iX, 0, 4095)];
                        }
                     }
                  }
               }
            }

            this.needsRebuild = false;
            return this;
         }
      }

      public float getResistanceValue(ForgeDirection movement) {
         if (movement == Library.POS_X) {
            return this.getResistanceFromArray(this.xResist, true);
         } else if (movement == Library.NEG_X) {
            return this.getResistanceFromArray(this.xResist, false);
         } else if (movement == Library.POS_Y) {
            return this.getResistanceFromArray(this.yResist, true);
         } else if (movement == Library.NEG_Y) {
            return this.getResistanceFromArray(this.yResist, false);
         } else if (movement == Library.POS_Z) {
            return this.getResistanceFromArray(this.zResist, true);
         } else {
            return movement == Library.NEG_Z ? this.getResistanceFromArray(this.zResist, false) : 0.0F;
         }
      }

      private float getResistanceFromArray(float[] resist, boolean reverse) {
         float res = 0.0F;

         for (int i = 1; i < 16; i++) {
            int index = reverse ? 15 - i : i;
            res += resist[index] / 15.0F * i;
         }

         return res;
      }
   }
}

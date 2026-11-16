package com.hbm.entity.effect;

import com.hbm.blocks.BlockDummyable;
import com.hbm.blocks.ModBlocks;
import com.hbm.config.BombConfig;
import com.hbm.config.FalloutConfigJSON;
import com.hbm.config.WorldConfig;
import com.hbm.entity.item.EntityFallingBlockNT;
import com.hbm.entity.logic.EntityExplosionChunkloading;
import com.hbm.world.WorldUtil;
import com.hbm.world.biome.BiomeGenCraterBase;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.Vec3;
import net.minecraft.world.ChunkCoordIntPair;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.common.util.ForgeDirection;

public class EntityFalloutRain extends EntityExplosionChunkloading {
   private boolean firstTick = true;
   private int tickDelay = BombConfig.fDelay;
   private final List<Long> chunksToProcess = new ArrayList<>();
   private final List<Long> outerChunksToProcess = new ArrayList<>();

   public EntityFalloutRain(World p_i1582_1_) {
      super(p_i1582_1_);
      this.setSize(4.0F, 20.0F);
      this.ignoreFrustumCheck = true;
      this.isImmuneToFire = true;
   }

   public EntityFalloutRain(World p_i1582_1_, int maxAge) {
      super(p_i1582_1_);
      this.setSize(4.0F, 20.0F);
      this.isImmuneToFire = true;
   }

   public void onUpdate() {
      if (!this.worldObj.isRemote) {
         long start = System.currentTimeMillis();
         if (this.firstTick) {
            if (this.chunksToProcess.isEmpty() && this.outerChunksToProcess.isEmpty()) {
               this.gatherChunks();
            }

            this.firstTick = false;
         }

         if (this.tickDelay == 0) {
            this.tickDelay = BombConfig.fDelay;

            while (System.currentTimeMillis() < start + BombConfig.mk5) {
               if (!this.chunksToProcess.isEmpty()) {
                  long chunkPos = this.chunksToProcess.remove(this.chunksToProcess.size() - 1);
                  int chunkPosX = (int)(chunkPos & 2147483647L);
                  int chunkPosZ = (int)(chunkPos >> 32 & 2147483647L);
                  boolean biomeModified = false;

                  for (int x = chunkPosX << 4; x < (chunkPosX << 4) + 16; x++) {
                     for (int z = chunkPosZ << 4; z < (chunkPosZ << 4) + 16; z++) {
                        double percent = Math.hypot(x - this.posX, z - this.posZ) * 100.0 / this.getScale();
                        this.stomp(x, z, percent);
                        BiomeGenBase biome = getBiomeChange(percent, this.getScale(), this.worldObj.getBiomeGenForCoords(x, z));
                        if (biome != null) {
                           WorldUtil.setBiome(this.worldObj, x, z, biome);
                           biomeModified = true;
                        }
                     }
                  }

                  if (biomeModified) {
                     WorldUtil.syncBiomeChange(this.worldObj, chunkPosX << 4, chunkPosZ << 4);
                  }
               } else {
                  if (this.outerChunksToProcess.isEmpty()) {
                     this.clearChunkLoader();
                     this.setDead();
                     break;
                  }

                  long chunkPos = this.outerChunksToProcess.remove(this.outerChunksToProcess.size() - 1);
                  int chunkPosX = (int)(chunkPos & 2147483647L);
                  int chunkPosZ = (int)(chunkPos >> 32 & 2147483647L);
                  boolean biomeModified = false;

                  for (int x = chunkPosX << 4; x < (chunkPosX << 4) + 16; x++) {
                     for (int zx = chunkPosZ << 4; zx < (chunkPosZ << 4) + 16; zx++) {
                        double distance = Math.hypot(x - this.posX, zx - this.posZ);
                        if (distance <= this.getScale()) {
                           double percent = distance * 100.0 / this.getScale();
                           this.stomp(x, zx, percent);
                           BiomeGenBase biome = getBiomeChange(percent, this.getScale(), this.worldObj.getBiomeGenForCoords(x, zx));
                           if (biome != null) {
                              WorldUtil.setBiome(this.worldObj, x, zx, biome);
                              biomeModified = true;
                           }
                        }
                     }
                  }

                  if (biomeModified) {
                     WorldUtil.syncBiomeChange(this.worldObj, chunkPosX << 4, chunkPosZ << 4);
                  }
               }
            }
         }

         this.tickDelay--;
      }
   }

   public static BiomeGenBase getBiomeChange(double dist, int scale, BiomeGenBase original) {
      if (!WorldConfig.enableCraterBiomes) {
         return null;
      } else if (scale >= 150 && dist < 15.0) {
         return BiomeGenCraterBase.craterInnerBiome;
      } else if (scale >= 100 && dist < 55.0 && original != BiomeGenCraterBase.craterInnerBiome) {
         return BiomeGenCraterBase.craterBiome;
      } else {
         return scale >= 25 && original != BiomeGenCraterBase.craterInnerBiome && original != BiomeGenCraterBase.craterBiome
            ? BiomeGenCraterBase.craterOuterBiome
            : null;
      }
   }

   private void gatherChunks() {
      Set<Long> chunks = new LinkedHashSet<>();
      Set<Long> outerChunks = new LinkedHashSet<>();
      int outerRange = this.getScale();
      int adjustedMaxAngle = 20 * outerRange / 32;

      for (int angle = 0; angle <= adjustedMaxAngle; angle++) {
         Vec3 vector = Vec3.createVectorHelper(outerRange, 0.0, 0.0);
         vector.rotateAroundY((float)(angle * Math.PI / 180.0 / (adjustedMaxAngle / 360.0)));
         outerChunks.add(ChunkCoordIntPair.chunkXZ2Int((int)(this.posX + vector.xCoord) >> 4, (int)(this.posZ + vector.zCoord) >> 4));
      }

      for (int distance = 0; distance <= outerRange; distance += 8) {
         for (int angle = 0; angle <= adjustedMaxAngle; angle++) {
            Vec3 vector = Vec3.createVectorHelper(distance, 0.0, 0.0);
            vector.rotateAroundY((float)(angle * Math.PI / 180.0 / (adjustedMaxAngle / 360.0)));
            long chunkCoord = ChunkCoordIntPair.chunkXZ2Int((int)(this.posX + vector.xCoord) >> 4, (int)(this.posZ + vector.zCoord) >> 4);
            if (!outerChunks.contains(chunkCoord)) {
               chunks.add(chunkCoord);
            }
         }
      }

      this.chunksToProcess.addAll(chunks);
      this.outerChunksToProcess.addAll(outerChunks);
      Collections.reverse(this.chunksToProcess);
      Collections.reverse(this.outerChunksToProcess);
   }

   private void stomp(int x, int z, double dist) {
      int depth = 0;

      for (int y = 255; y >= 0; y--) {
         if (depth >= 3) {
            return;
         }

         Block b = this.worldObj.getBlock(x, y, z);
         if (b.getMaterial() != Material.air && b != ModBlocks.fallout) {
            if (b == ModBlocks.volcano_core) {
               this.worldObj.setBlock(x, y, z, ModBlocks.volcano_rad_core, this.worldObj.getBlockMetadata(x, y, z), 3);
            } else {
               Block ab = this.worldObj.getBlock(x, y + 1, z);
               int meta = this.worldObj.getBlockMetadata(x, y, z);
               if (depth == 0 && b != ModBlocks.fallout && (ab == Blocks.air || ab.isReplaceable(this.worldObj, x, y + 1, z) && !ab.getMaterial().isLiquid())) {
                  double d = dist / 100.0;
                  double chance = 0.1 - Math.pow((d - 0.7) * 1.0, 2.0);
                  if (chance >= this.rand.nextDouble() && ModBlocks.fallout.canPlaceBlockAt(this.worldObj, x, y + 1, z)) {
                     this.setBlock(x, y + 1, z, ModBlocks.fallout);
                  }
               }

               if (dist < 65.0
                  && b.isFlammable(this.worldObj, x, y, z, ForgeDirection.UP)
                  && this.rand.nextInt(5) == 0
                  && this.worldObj.getBlock(x, y + 1, z).isAir(this.worldObj, x, y + 1, z)) {
                  this.setBlock(x, y + 1, z, Blocks.fire);
               }

               boolean eval = false;

               for (FalloutConfigJSON.FalloutEntry entry : FalloutConfigJSON.entries) {
                  if (entry.eval(this.worldObj, x, y, z, b, meta, dist)) {
                     if (entry.isSolid()) {
                        depth++;
                     }

                     eval = true;
                     break;
                  }
               }

               float hardness = b.getBlockHardness(this.worldObj, x, y, z);
               if (y > 0
                  && dist < 65.0
                  && hardness <= Blocks.stonebrick.getExplosionResistance(null)
                  && hardness >= 0.0F
                  && !(b instanceof BlockDummyable)
                  && this.worldObj.getBlock(x, y - 1, z) == Blocks.air) {
                  for (int i = 0; i <= depth; i++) {
                     Block block = this.worldObj.getBlock(x, y + i, z);
                     hardness = block.getBlockHardness(this.worldObj, x, y + i, z);
                     if (hardness <= Blocks.stonebrick.getExplosionResistance(null) && hardness >= 0.0F) {
                        EntityFallingBlockNT entityfallingblock = new EntityFallingBlockNT(
                           this.worldObj, x + 0.5, y + 0.5 + i, z + 0.5, block, this.worldObj.getBlockMetadata(x, y + i, z)
                        );
                        entityfallingblock.canDrop = false;
                        this.worldObj.spawnEntityInWorld(entityfallingblock);
                     }
                  }
               }

               if (!eval && b.isNormalCube()) {
                  depth++;
               }
            }
         }
      }
   }

   public void setBlock(int x, int y, int z, Block block) {
      this.setBlock(x, y, z, block, 0);
   }

   public void setBlock(int x, int y, int z, Block block, int meta) {
      this.worldObj.setBlock(x, y, z, block, meta, 3);
   }

   @Override
   protected void entityInit() {
      super.entityInit();
      this.dataWatcher.addObject(16, 0);
   }

   protected void readEntityFromNBT(NBTTagCompound tag) {
      this.setScale(tag.getInteger("scale"));
      this.chunksToProcess.addAll(this.readChunksFromIntArray(tag.getIntArray("chunks")));
      this.outerChunksToProcess.addAll(this.readChunksFromIntArray(tag.getIntArray("outerChunks")));
   }

   private Collection<Long> readChunksFromIntArray(int[] data) {
      List<Long> coords = new ArrayList<>();
      boolean firstPart = true;
      int x = 0;

      for (int coord : data) {
         if (firstPart) {
            x = coord;
         } else {
            coords.add(ChunkCoordIntPair.chunkXZ2Int(x, coord));
         }

         firstPart = !firstPart;
      }

      return coords;
   }

   protected void writeEntityToNBT(NBTTagCompound tag) {
      tag.setInteger("scale", this.getScale());
      tag.setIntArray("chunks", this.writeChunksToIntArray(this.chunksToProcess));
      tag.setIntArray("outerChunks", this.writeChunksToIntArray(this.outerChunksToProcess));
   }

   private int[] writeChunksToIntArray(List<Long> coords) {
      int[] data = new int[coords.size() * 2];

      for (int i = 0; i < coords.size(); i++) {
         data[i * 2] = (int)(coords.get(i) & 2147483647L);
         data[i * 2 + 1] = (int)(coords.get(i) >> 32 & 2147483647L);
      }

      return data;
   }

   public void setScale(int i) {
      this.dataWatcher.updateObject(16, i);
   }

   public int getScale() {
      int scale = this.dataWatcher.getWatchableObjectInt(16);
      return scale == 0 ? 1 : scale;
   }
}

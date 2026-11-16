package com.hbm.explosion;

import com.hbm.config.BombConfig;
import com.hbm.interfaces.IExplosionRay;
import com.hbm.main.MainRegistry;
import com.hbm.util.ConcurrentBitSet;
import com.hbm.util.SubChunkKey;
import com.hbm.util.SubChunkSnapshot;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.DoubleAdder;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.util.Vec3;
import net.minecraft.world.ChunkCoordIntPair;
import net.minecraft.world.EnumSkyBlock;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.storage.ExtendedBlockStorage;
import org.apache.logging.log4j.Level;

public class ExplosionNukeRayParallelized implements IExplosionRay {
   private static final int WORLD_HEIGHT = 256;
   private static final int BITSET_SIZE = 65536;
   private static final int SUBCHUNK_PER_CHUNK = 16;
   private static final float NUKE_RESISTANCE_CUTOFF = 2000000.0F;
   private static final float INITIAL_ENERGY_FACTOR = 0.3F;
   private static final double RESOLUTION_FACTOR = 1.0;
   protected final World world;
   private final double explosionX;
   private final double explosionY;
   private final double explosionZ;
   private final int originX;
   private final int originY;
   private final int originZ;
   private final int strength;
   private final int radius;
   private final CompletableFuture<List<Vec3>> directionsFuture;
   private final ConcurrentMap<ChunkCoordIntPair, ConcurrentBitSet> destructionMap;
   private final ConcurrentMap<ChunkCoordIntPair, ConcurrentMap<Integer, DoubleAdder>> damageMap;
   private final ConcurrentMap<SubChunkKey, SubChunkSnapshot> snapshots;
   private final ConcurrentMap<SubChunkKey, ConcurrentLinkedQueue<ExplosionNukeRayParallelized.RayTask>> waitingRoom;
   private final BlockingQueue<ExplosionNukeRayParallelized.RayTask> rayQueue;
   private final ExecutorService pool;
   private final CountDownLatch latch;
   private final Thread latchWatcherThread;
   private final List<ChunkCoordIntPair> orderedChunks;
   private final BlockingQueue<SubChunkKey> highPriorityReactiveQueue;
   private final Iterator<SubChunkKey> lowPriorityProactiveIterator;
   private volatile List<Vec3> directions;
   private volatile boolean collectFinished = false;
   private volatile boolean consolidationFinished = false;
   private volatile boolean destroyFinished = false;

   public ExplosionNukeRayParallelized(World world, double x, double y, double z, int strength, int speed, int radius) {
      this.world = world;
      this.explosionX = x;
      this.explosionY = y;
      this.explosionZ = z;
      this.originX = (int)Math.floor(x);
      this.originY = (int)Math.floor(y);
      this.originZ = (int)Math.floor(z);
      this.strength = strength;
      this.radius = radius;
      int rayCount = Math.max(0, (int)((Math.PI * 5.0 / 2.0) * strength * strength * 1.0));
      this.latch = new CountDownLatch(rayCount);
      List<SubChunkKey> sortedSubChunks = this.getAllSubChunks();
      this.lowPriorityProactiveIterator = sortedSubChunks.iterator();
      this.highPriorityReactiveQueue = new LinkedBlockingQueue<>();
      int initialChunkCapacity = (int)sortedSubChunks.stream().map(SubChunkKey::getPos).distinct().count();
      this.destructionMap = new ConcurrentHashMap<>(initialChunkCapacity);
      this.damageMap = new ConcurrentHashMap<>(initialChunkCapacity);
      int subChunkCount = sortedSubChunks.size();
      this.snapshots = new ConcurrentHashMap<>(subChunkCount);
      this.waitingRoom = new ConcurrentHashMap<>(subChunkCount);
      this.orderedChunks = new ArrayList<>();
      List<ExplosionNukeRayParallelized.RayTask> initialRayTasks = new ArrayList<>(rayCount);

      for (int i = 0; i < rayCount; i++) {
         initialRayTasks.add(new ExplosionNukeRayParallelized.RayTask(i));
      }

      this.rayQueue = new LinkedBlockingQueue<>(initialRayTasks);
      int workers = Math.max(1, Runtime.getRuntime().availableProcessors() - 1);
      this.pool = Executors.newWorkStealingPool(workers);
      this.directionsFuture = CompletableFuture.supplyAsync(() -> this.generateSphereRays(rayCount));

      for (int i = 0; i < workers; i++) {
         this.pool.submit(new ExplosionNukeRayParallelized.Worker());
      }

      this.latchWatcherThread = new Thread(() -> {
         try {
            this.latch.await();
         } catch (InterruptedException var5) {
            Thread.currentThread().interrupt();
         } finally {
            this.collectFinished = true;
            if (BombConfig.explosionAlgorithm == 2) {
               this.pool.submit(this::runConsolidation);
            } else {
               this.consolidationFinished = true;
            }
         }
      }, "ExplosionNuke-LatchWatcher-" + System.nanoTime());
      this.latchWatcherThread.setDaemon(true);
      this.latchWatcherThread.start();
   }

   private static float getNukeResistance(Block b) {
      if (b.getMaterial().isLiquid()) {
         return 0.1F;
      } else if (b == Blocks.sandstone) {
         return Blocks.stone.getExplosionResistance(null);
      } else {
         return b == Blocks.obsidian ? Blocks.stone.getExplosionResistance(null) * 3.0F : b.getExplosionResistance(null);
      }
   }

   private List<SubChunkKey> getAllSubChunks() {
      List<SubChunkKey> keys = new ArrayList<>();
      int cr = this.radius + 15 >> 4;
      int minCX = (this.originX >> 4) - cr;
      int maxCX = (this.originX >> 4) + cr;
      int minCZ = (this.originZ >> 4) - cr;
      int maxCZ = (this.originZ >> 4) + cr;
      int minSubY = Math.max(0, this.originY - this.radius >> 4);
      int maxSubY = Math.min(15, this.originY + this.radius >> 4);
      int originSubY = this.originY >> 4;

      for (int cx = minCX; cx <= maxCX; cx++) {
         for (int cz = minCZ; cz <= maxCZ; cz++) {
            for (int subY = minSubY; subY <= maxSubY; subY++) {
               int chunkCenterX = (cx << 4) + 8;
               int chunkCenterY = (subY << 4) + 8;
               int chunkCenterZ = (cz << 4) + 8;
               double dx = chunkCenterX - this.explosionX;
               double dy = chunkCenterY - this.explosionY;
               double dz = chunkCenterZ - this.explosionZ;
               if (dx * dx + dy * dy + dz * dz <= (this.radius + 14) * (this.radius + 14)) {
                  keys.add(new SubChunkKey(cx, cz, subY));
               }
            }
         }
      }

      keys.sort(Comparator.comparingInt(key -> {
         int distCX = key.getPos().chunkXPos - (this.originX >> 4);
         int distCZ = key.getPos().chunkZPos - (this.originZ >> 4);
         int distSubY = key.getSubY() - originSubY;
         return distCX * distCX + distCZ * distCZ + distSubY * distSubY;
      }));
      return keys;
   }

   @Override
   public void cacheChunksTick(int timeBudgetMs) {
      if (!this.collectFinished) {
         long deadline = System.nanoTime() + timeBudgetMs * 1000000L;

         while (System.nanoTime() < deadline) {
            SubChunkKey ck = this.highPriorityReactiveQueue.poll();
            if (ck == null) {
               break;
            }

            this.processCacheKey(ck);
         }

         while (System.nanoTime() < deadline && this.lowPriorityProactiveIterator.hasNext()) {
            SubChunkKey ck = this.lowPriorityProactiveIterator.next();
            this.processCacheKey(ck);
         }
      }
   }

   private void processCacheKey(SubChunkKey ck) {
      if (!this.snapshots.containsKey(ck)) {
         this.snapshots.put(ck, SubChunkSnapshot.getSnapshot(this.world, ck, BombConfig.chunkloading));
         ConcurrentLinkedQueue<ExplosionNukeRayParallelized.RayTask> waiters = this.waitingRoom.remove(ck);
         if (waiters != null) {
            this.rayQueue.addAll(waiters);
         }
      }
   }

   @Override
   public void destructionTick(int timeBudgetMs) {
      if (this.collectFinished && this.consolidationFinished && !this.destroyFinished) {
         long deadline = System.nanoTime() + timeBudgetMs * 1000000L;
         if (this.orderedChunks.isEmpty() && !this.destructionMap.isEmpty()) {
            this.orderedChunks.addAll(this.destructionMap.keySet());
            this.orderedChunks.sort(Comparator.comparingInt(c -> Math.abs((this.originX >> 4) - c.chunkXPos) + Math.abs((this.originZ >> 4) - c.chunkZPos)));
         }

         Iterator<ChunkCoordIntPair> it = this.orderedChunks.iterator();

         while (it.hasNext() && System.nanoTime() < deadline) {
            ChunkCoordIntPair cp = it.next();
            ConcurrentBitSet bs = this.destructionMap.get(cp);
            if (bs == null) {
               it.remove();
            } else {
               Chunk chunk = this.world.getChunkFromChunkCoords(cp.chunkXPos, cp.chunkZPos);
               ExtendedBlockStorage[] storages = chunk.getBlockStorageArray();
               boolean chunkModified = false;

               for (int subY = 0; subY < storages.length; subY++) {
                  ExtendedBlockStorage storage = storages[subY];
                  if (storage != null) {
                     int startBit = 255 - ((subY << 4) + 15) << 8;
                     int endBit = 255 - (subY << 4) << 8 | 0xFF;

                     for (int bit = bs.nextSetBit(startBit); bit >= 0 && bit <= endBit && System.nanoTime() < deadline; bit = bs.nextSetBit(bit + 1)) {
                        int yGlobal = 255 - (bit >>> 8);
                        int xGlobal = cp.chunkXPos << 4 | bit >>> 4 & 15;
                        int zGlobal = cp.chunkZPos << 4 | bit & 15;
                        int xLocal = xGlobal & 15;
                        int yLocal = yGlobal & 15;
                        int zLocal = zGlobal & 15;
                        if (storage.getBlockByExtId(xLocal, yLocal, zLocal) != Blocks.air) {
                           if (this.world.getTileEntity(xGlobal, yGlobal, zGlobal) != null) {
                              this.world.removeTileEntity(xGlobal, yGlobal, zGlobal);
                           }

                           storage.func_150818_a(xLocal, yLocal, zLocal, Blocks.air);
                           storage.setExtBlockMetadata(xLocal, yLocal, zLocal, 0);
                           chunkModified = true;
                           this.world.notifyBlocksOfNeighborChange(xGlobal, yGlobal, zGlobal, Blocks.air);
                           this.world.markBlockForUpdate(xGlobal, yGlobal, zGlobal);
                           this.world.updateLightByType(EnumSkyBlock.Sky, xGlobal, yGlobal, zGlobal);
                           this.world.updateLightByType(EnumSkyBlock.Block, xGlobal, yGlobal, zGlobal);
                        }

                        bs.clear(bit);
                     }
                  }
               }

               if (chunkModified) {
                  chunk.setChunkModified();
                  this.world.markBlockRangeForRenderUpdate(cp.chunkXPos << 4, 0, cp.chunkZPos << 4, cp.chunkXPos << 4 | 15, 255, cp.chunkZPos << 4 | 15);
               }

               if (bs.isEmpty()) {
                  this.destructionMap.remove(cp);

                  for (int subYx = 0; subYx < 16; subYx++) {
                     this.snapshots.remove(new SubChunkKey(cp, subYx));
                  }

                  it.remove();
               }
            }
         }

         if (this.orderedChunks.isEmpty() && this.destructionMap.isEmpty()) {
            this.destroyFinished = true;
            if (this.pool != null) {
               this.pool.shutdown();
            }
         }
      }
   }

   @Override
   public boolean isComplete() {
      return this.collectFinished && this.consolidationFinished && this.destroyFinished;
   }

   @Override
   public void cancel() {
      this.collectFinished = true;
      this.consolidationFinished = true;
      this.destroyFinished = true;
      if (this.rayQueue != null) {
         this.rayQueue.clear();
      }

      if (this.waitingRoom != null) {
         this.waitingRoom.clear();
      }

      if (this.latch != null) {
         while (this.latch.getCount() > 0L) {
            this.latch.countDown();
         }
      }

      if (this.latchWatcherThread != null && this.latchWatcherThread.isAlive()) {
         this.latchWatcherThread.interrupt();
      }

      if (this.pool != null && !this.pool.isShutdown()) {
         this.pool.shutdownNow();

         try {
            if (!this.pool.awaitTermination(100L, TimeUnit.MILLISECONDS)) {
               MainRegistry.logger.log(Level.ERROR, "ExplosionNukeRayParallelized thread pool did not terminate promptly on cancel.");
            }
         } catch (InterruptedException var2) {
            Thread.currentThread().interrupt();
            if (!this.pool.isShutdown()) {
               this.pool.shutdownNow();
            }
         }
      }

      if (this.destructionMap != null) {
         this.destructionMap.clear();
      }

      if (this.damageMap != null) {
         this.damageMap.clear();
      }

      if (this.snapshots != null) {
         this.snapshots.clear();
      }

      if (this.orderedChunks != null) {
         this.orderedChunks.clear();
      }
   }

   private List<Vec3> generateSphereRays(int count) {
      List<Vec3> list = new ArrayList<>(count);
      if (count == 0) {
         return list;
      } else if (count == 1) {
         list.add(Vec3.createVectorHelper(1.0, 0.0, 0.0));
         return list;
      } else {
         double phi = Math.PI * (3.0 - Math.sqrt(5.0));

         for (int i = 0; i < count; i++) {
            double y = 1.0 - (double)i / (count - 1) * 2.0;
            double r = Math.sqrt(1.0 - y * y);
            double t = phi * i;
            list.add(Vec3.createVectorHelper(Math.cos(t) * r, y, Math.sin(t) * r));
         }

         return list;
      }
   }

   private void runConsolidation() {
      this.damageMap.forEach((cp, innerDamageMap) -> {
         if (innerDamageMap.isEmpty()) {
            this.damageMap.remove(cp);
         } else {
            ConcurrentBitSet chunkDestructionBitSet = this.destructionMap.computeIfAbsent(cp, k -> new ConcurrentBitSet(65536));
            innerDamageMap.forEach((bitIndex, accumulatedDamageAdder) -> {
               float accumulatedDamage = (float)accumulatedDamageAdder.sum();
               if (accumulatedDamage <= 0.0F) {
                  innerDamageMap.remove(bitIndex);
               } else {
                  int yGlobal = 255 - (bitIndex >>> 8);
                  int subY = yGlobal >> 4;
                  if (subY < 0) {
                     innerDamageMap.remove(bitIndex);
                  } else {
                     SubChunkKey snapshotKey = new SubChunkKey(cp, subY);
                     SubChunkSnapshot snap = this.snapshots.get(snapshotKey);
                     if (snap != null && snap != SubChunkSnapshot.EMPTY) {
                        int xLocal = bitIndex >>> 4 & 15;
                        int zLocal = bitIndex & 15;
                        Block originalBlock = snap.getBlock(xLocal, yGlobal & 15, zLocal);
                        if (originalBlock == Blocks.air) {
                           innerDamageMap.remove(bitIndex);
                        } else {
                           float resistance = getNukeResistance(originalBlock);
                           if (accumulatedDamage >= resistance * 1.0) {
                              chunkDestructionBitSet.set(bitIndex);
                           }

                           innerDamageMap.remove(bitIndex);
                        }
                     } else {
                        innerDamageMap.remove(bitIndex);
                     }
                  }
               }
            });
            if (innerDamageMap.isEmpty()) {
               this.damageMap.remove(cp);
            }
         }
      });
      this.damageMap.clear();
      this.consolidationFinished = true;
   }

   private class RayTask {
      private static final double RAY_DIRECTION_EPSILON = 1.0E-6;
      private static final double PROCESSING_EPSILON = 1.0E-9;
      private static final float MIN_EFFECTIVE_DIST_FOR_ENERGY_CALC = 0.01F;
      final int dirIndex;
      double px;
      double py;
      double pz;
      int x;
      int y;
      int z;
      float energy;
      double tMaxX;
      double tMaxY;
      double tMaxZ;
      double tDeltaX;
      double tDeltaY;
      double tDeltaZ;
      int stepX;
      int stepY;
      int stepZ;
      boolean initialised = false;
      double currentRayPosition;
      private int lastCX = Integer.MIN_VALUE;
      private int lastCZ = Integer.MIN_VALUE;
      private int lastSubY = Integer.MIN_VALUE;
      private SubChunkKey currentSubChunkKey = null;

      RayTask(int dirIdx) {
         this.dirIndex = dirIdx;
      }

      void init() {
         if (ExplosionNukeRayParallelized.this.directions == null) {
            ExplosionNukeRayParallelized.this.directions = ExplosionNukeRayParallelized.this.directionsFuture.join();
         }

         Vec3 dir = ExplosionNukeRayParallelized.this.directions.get(this.dirIndex);
         this.energy = ExplosionNukeRayParallelized.this.strength * 0.3F;
         this.px = ExplosionNukeRayParallelized.this.explosionX;
         this.py = ExplosionNukeRayParallelized.this.explosionY;
         this.pz = ExplosionNukeRayParallelized.this.explosionZ;
         this.x = ExplosionNukeRayParallelized.this.originX;
         this.y = ExplosionNukeRayParallelized.this.originY;
         this.z = ExplosionNukeRayParallelized.this.originZ;
         this.currentRayPosition = 0.0;
         double dirX = dir.xCoord;
         double dirY = dir.yCoord;
         double dirZ = dir.zCoord;
         double absDirX = Math.abs(dirX);
         this.stepX = absDirX < 1.0E-6 ? 0 : (dirX > 0.0 ? 1 : -1);
         this.tDeltaX = this.stepX == 0 ? Double.POSITIVE_INFINITY : 1.0 / absDirX;
         this.tMaxX = this.stepX == 0 ? Double.POSITIVE_INFINITY : (this.stepX > 0 ? this.x + 1 - this.px : this.px - this.x) * this.tDeltaX;
         double absDirY = Math.abs(dirY);
         this.stepY = absDirY < 1.0E-6 ? 0 : (dirY > 0.0 ? 1 : -1);
         this.tDeltaY = this.stepY == 0 ? Double.POSITIVE_INFINITY : 1.0 / absDirY;
         this.tMaxY = this.stepY == 0 ? Double.POSITIVE_INFINITY : (this.stepY > 0 ? this.y + 1 - this.py : this.py - this.y) * this.tDeltaY;
         double absDirZ = Math.abs(dirZ);
         this.stepZ = absDirZ < 1.0E-6 ? 0 : (dirZ > 0.0 ? 1 : -1);
         this.tDeltaZ = this.stepZ == 0 ? Double.POSITIVE_INFINITY : 1.0 / absDirZ;
         this.tMaxZ = this.stepZ == 0 ? Double.POSITIVE_INFINITY : (this.stepZ > 0 ? this.z + 1 - this.pz : this.pz - this.z) * this.tDeltaZ;
         this.initialised = true;
      }

      void trace() {
         if (!this.initialised) {
            this.init();
         }

         if (this.energy <= 0.0F) {
            ExplosionNukeRayParallelized.this.latch.countDown();
         } else {
            while (
               this.energy > 0.0F
                  && this.y >= 0
                  && this.y < 256
                  && !Thread.currentThread().isInterrupted()
                  && !(this.currentRayPosition >= ExplosionNukeRayParallelized.this.radius - 1.0E-9)
            ) {
               int cx = this.x >> 4;
               int cz = this.z >> 4;
               int subY = this.y >> 4;
               if (cx != this.lastCX || cz != this.lastCZ || subY != this.lastSubY) {
                  this.currentSubChunkKey = new SubChunkKey(cx, cz, subY);
                  this.lastCX = cx;
                  this.lastCZ = cz;
                  this.lastSubY = subY;
               }

               SubChunkSnapshot snap = ExplosionNukeRayParallelized.this.snapshots.get(this.currentSubChunkKey);
               if (snap == null) {
                  boolean[] amFirst = new boolean[]{false};
                  ConcurrentLinkedQueue<ExplosionNukeRayParallelized.RayTask> waiters = ExplosionNukeRayParallelized.this.waitingRoom
                     .computeIfAbsent(this.currentSubChunkKey, k -> {
                        amFirst[0] = true;
                        return new ConcurrentLinkedQueue<>();
                     });
                  if (amFirst[0]) {
                     ExplosionNukeRayParallelized.this.highPriorityReactiveQueue.add(this.currentSubChunkKey);
                  }

                  waiters.add(this);
                  return;
               }

               double t_exit_voxel = Math.min(this.tMaxX, Math.min(this.tMaxY, this.tMaxZ));
               double segmentLenInVoxel = t_exit_voxel - this.currentRayPosition;
               boolean stopAfterThisSegment = false;
               double segmentLenForProcessing;
               if (this.currentRayPosition + segmentLenInVoxel > ExplosionNukeRayParallelized.this.radius - 1.0E-9) {
                  segmentLenForProcessing = Math.max(0.0, ExplosionNukeRayParallelized.this.radius - this.currentRayPosition);
                  stopAfterThisSegment = true;
               } else {
                  segmentLenForProcessing = segmentLenInVoxel;
               }

               if (snap != SubChunkSnapshot.EMPTY && segmentLenForProcessing > 1.0E-9) {
                  Block block = snap.getBlock(this.x & 15, this.y & 15, this.z & 15);
                  if (block != Blocks.air) {
                     float resistance = ExplosionNukeRayParallelized.getNukeResistance(block);
                     if (resistance >= 2000000.0F) {
                        this.energy = 0.0F;
                     } else {
                        double energyLossFactor = this.getEnergyLossFactor(resistance);
                        float damageDealt = (float)(energyLossFactor * segmentLenForProcessing);
                        this.energy -= damageDealt;
                        if (damageDealt > 0.0F) {
                           int bitIndex = 255 - this.y << 8 | (this.x & 15) << 4 | this.z & 15;
                           ChunkCoordIntPair chunkPos = this.currentSubChunkKey.getPos();
                           if (BombConfig.explosionAlgorithm == 2) {
                              ExplosionNukeRayParallelized.this.damageMap
                                 .computeIfAbsent(chunkPos, cp -> new ConcurrentHashMap<>(256))
                                 .computeIfAbsent(bitIndex, k -> new DoubleAdder())
                                 .add(damageDealt);
                           } else if (this.energy > 0.0F) {
                              ExplosionNukeRayParallelized.this.destructionMap.computeIfAbsent(chunkPos, posKey -> new ConcurrentBitSet(65536)).set(bitIndex);
                           }
                        }
                     }
                  }
               }

               this.currentRayPosition = t_exit_voxel;
               if (this.energy <= 0.0F || stopAfterThisSegment) {
                  break;
               }

               if (this.tMaxX < this.tMaxY) {
                  if (this.tMaxX < this.tMaxZ) {
                     this.x = this.x + this.stepX;
                     this.tMaxX = this.tMaxX + this.tDeltaX;
                  } else {
                     this.z = this.z + this.stepZ;
                     this.tMaxZ = this.tMaxZ + this.tDeltaZ;
                  }
               } else if (this.tMaxY < this.tMaxZ) {
                  this.y = this.y + this.stepY;
                  this.tMaxY = this.tMaxY + this.tDeltaY;
               } else {
                  this.z = this.z + this.stepZ;
                  this.tMaxZ = this.tMaxZ + this.tDeltaZ;
               }
            }

            ExplosionNukeRayParallelized.this.latch.countDown();
         }
      }

      private double getEnergyLossFactor(float resistance) {
         double effectiveDist = Math.max(this.currentRayPosition, 0.01F);
         return Math.pow(resistance + 1.0, 3.0 * (effectiveDist / ExplosionNukeRayParallelized.this.radius)) - 1.0;
      }
   }

   private class Worker implements Runnable {
      private Worker() {
      }

      @Override
      public void run() {
         try {
            while (!ExplosionNukeRayParallelized.this.collectFinished && !Thread.currentThread().isInterrupted()) {
               ExplosionNukeRayParallelized.RayTask task = ExplosionNukeRayParallelized.this.rayQueue.poll(100L, TimeUnit.MILLISECONDS);
               if (task != null) {
                  task.trace();
               }
            }
         } catch (InterruptedException var2) {
            Thread.currentThread().interrupt();
         }
      }
   }
}

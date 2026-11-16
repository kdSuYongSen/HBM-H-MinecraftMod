package com.hbm.explosion;

import com.hbm.interfaces.IExplosionRay;
import com.hbm.util.fauxpointtwelve.BlockPos;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.util.Vec3;
import net.minecraft.world.ChunkCoordIntPair;
import net.minecraft.world.World;

public class ExplosionNukeRayBatched implements IExplosionRay {
   public HashMap<ChunkCoordIntPair, List<ExplosionNukeRayBatched.FloatTriplet>> perChunk = new HashMap<>();
   public List<ChunkCoordIntPair> orderedChunks = new ArrayList<>();
   private ExplosionNukeRayBatched.CoordComparator comparator = new ExplosionNukeRayBatched.CoordComparator();
   int posX;
   int posY;
   int posZ;
   World world;
   int strength;
   int length;
   int speed;
   int gspNumMax;
   int gspNum;
   double gspX;
   double gspY;
   public boolean isAusf3Complete = false;

   public ExplosionNukeRayBatched(World world, int x, int y, int z, int strength, int speed, int length) {
      this.world = world;
      this.posX = x;
      this.posY = y;
      this.posZ = z;
      this.strength = strength;
      this.speed = speed;
      this.length = length;
      this.gspNumMax = (int)((Math.PI * 5.0 / 2.0) * Math.pow(this.strength, 2.0));
      this.gspNum = 1;
      this.gspX = Math.PI;
      this.gspY = 0.0;
   }

   private void generateGspUp() {
      if (this.gspNum < this.gspNumMax) {
         int k = this.gspNum + 1;
         double hk = -1.0 + 2.0 * (k - 1.0) / (this.gspNumMax - 1.0);
         this.gspX = Math.acos(hk);
         double prev_lon = this.gspY;
         double lon = prev_lon + 3.6 / Math.sqrt(this.gspNumMax) / Math.sqrt(1.0 - hk * hk);
         this.gspY = lon % (Math.PI * 2);
      } else {
         this.gspX = 0.0;
         this.gspY = 0.0;
      }

      this.gspNum++;
   }

   private Vec3 getSpherical2cartesian() {
      double dx = Math.sin(this.gspX) * Math.cos(this.gspY);
      double dz = Math.sin(this.gspX) * Math.sin(this.gspY);
      double dy = Math.cos(this.gspX);
      return Vec3.createVectorHelper(dx, dy, dz);
   }

   public void collectTip(int count) {
      int amountProcessed = 0;

      while (this.gspNumMax >= this.gspNum) {
         Vec3 vec = this.getSpherical2cartesian();
         int length = (int)Math.ceil(this.strength);
         float res = this.strength;
         ExplosionNukeRayBatched.FloatTriplet lastPos = null;
         HashSet<ChunkCoordIntPair> chunkCoords = new HashSet<>();

         for (int i = 0; i < length && i <= this.length; i++) {
            float x0 = (float)(this.posX + vec.xCoord * i);
            float y0 = (float)(this.posY + vec.yCoord * i);
            float z0 = (float)(this.posZ + vec.zCoord * i);
            int iX = (int)Math.floor(x0);
            int iY = (int)Math.floor(y0);
            int iZ = (int)Math.floor(z0);
            double fac = 100.0 - (double)i / length * 100.0;
            fac *= 0.07;
            Block block = this.world.getBlock(iX, iY, iZ);
            if (!block.getMaterial().isLiquid()) {
               res = (float)(res - Math.pow(masqueradeResistance(block), 7.5 - fac));
            }

            if (res > 0.0F && block != Blocks.air) {
               lastPos = new ExplosionNukeRayBatched.FloatTriplet(x0, y0, z0);
               ChunkCoordIntPair chunkPos = new ChunkCoordIntPair(iX >> 4, iZ >> 4);
               chunkCoords.add(chunkPos);
            }

            if (res <= 0.0F || i + 1 >= this.length || i == length - 1) {
               break;
            }
         }

         for (ChunkCoordIntPair pos : chunkCoords) {
            List<ExplosionNukeRayBatched.FloatTriplet> triplets = this.perChunk.get(pos);
            if (triplets == null) {
               triplets = new ArrayList<>();
               this.perChunk.put(pos, triplets);
            }

            triplets.add(lastPos);
         }

         this.generateGspUp();
         if (++amountProcessed >= count) {
            return;
         }
      }

      this.orderedChunks.addAll(this.perChunk.keySet());
      this.orderedChunks.sort(this.comparator);
      this.isAusf3Complete = true;
   }

   public static float masqueradeResistance(Block block) {
      if (block == Blocks.sandstone) {
         return Blocks.stone.getExplosionResistance(null);
      } else {
         return block == Blocks.obsidian ? Blocks.stone.getExplosionResistance(null) * 3.0F : block.getExplosionResistance(null);
      }
   }

   public void processChunk() {
      if (!this.perChunk.isEmpty()) {
         ChunkCoordIntPair coord = this.orderedChunks.get(0);
         List<ExplosionNukeRayBatched.FloatTriplet> list = this.perChunk.get(coord);
         HashSet<BlockPos> toRem = new HashSet<>();
         HashSet<BlockPos> toRemTips = new HashSet<>();
         int chunkX = coord.chunkXPos;
         int chunkZ = coord.chunkZPos;
         int enter = Math.min(Math.abs(this.posX - (chunkX << 4)), Math.abs(this.posZ - (chunkZ << 4))) - 16;
         enter = Math.max(enter, 0);

         for (ExplosionNukeRayBatched.FloatTriplet triplet : list) {
            float x = triplet.xCoord;
            float y = triplet.yCoord;
            float z = triplet.zCoord;
            Vec3 vec = Vec3.createVectorHelper(x - this.posX, y - this.posY, z - this.posZ);
            double pX = vec.xCoord / vec.lengthVector();
            double pY = vec.yCoord / vec.lengthVector();
            double pZ = vec.zCoord / vec.lengthVector();
            int tipX = (int)Math.floor(x);
            int tipY = (int)Math.floor(y);
            int tipZ = (int)Math.floor(z);
            boolean inChunk = false;

            for (int i = enter; i < vec.lengthVector(); i++) {
               int x0 = (int)Math.floor(this.posX + pX * i);
               int y0 = (int)Math.floor(this.posY + pY * i);
               int z0 = (int)Math.floor(this.posZ + pZ * i);
               if (x0 >> 4 == chunkX && z0 >> 4 == chunkZ) {
                  inChunk = true;
                  if (!this.world.isAirBlock(x0, y0, z0)) {
                     BlockPos pos = new BlockPos(x0, y0, z0);
                     if (x0 == tipX && y0 == tipY && z0 == tipZ) {
                        toRemTips.add(pos);
                     }

                     toRem.add(pos);
                  }
               } else if (inChunk) {
                  break;
               }
            }
         }

         for (BlockPos pos : toRem) {
            if (toRemTips.contains(pos)) {
               this.handleTip(pos.getX(), pos.getY(), pos.getZ());
            } else {
               this.world.setBlock(pos.getX(), pos.getY(), pos.getZ(), Blocks.air, 0, 2);
            }
         }

         this.perChunk.remove(coord);
         this.orderedChunks.remove(0);
      }
   }

   protected void handleTip(int x, int y, int z) {
      this.world.setBlock(x, y, z, Blocks.air, 0, 3);
   }

   @Override
   public boolean isComplete() {
      return this.isAusf3Complete && this.perChunk.isEmpty();
   }

   @Override
   public void cacheChunksTick(int time) {
      if (!this.isAusf3Complete) {
         this.collectTip(this.speed * 10);
      }
   }

   @Override
   public void destructionTick(int time) {
      if (this.isAusf3Complete) {
         long start = System.currentTimeMillis();

         while (!this.perChunk.isEmpty() && System.currentTimeMillis() < start + time) {
            this.processChunk();
         }
      }
   }

   @Override
   public void cancel() {
      this.isAusf3Complete = true;
      if (this.perChunk != null) {
         this.perChunk.clear();
      }

      if (this.orderedChunks != null) {
         this.orderedChunks.clear();
      }
   }

   public class CoordComparator implements Comparator<ChunkCoordIntPair> {
      public int compare(ChunkCoordIntPair o1, ChunkCoordIntPair o2) {
         int chunkX = ExplosionNukeRayBatched.this.posX >> 4;
         int chunkZ = ExplosionNukeRayBatched.this.posZ >> 4;
         int diff1 = Math.abs(chunkX - o1.chunkXPos) + Math.abs(chunkZ - o1.chunkZPos);
         int diff2 = Math.abs(chunkX - o2.chunkXPos) + Math.abs(chunkZ - o2.chunkZPos);
         return diff1 - diff2;
      }
   }

   public class FloatTriplet {
      public float xCoord;
      public float yCoord;
      public float zCoord;

      public FloatTriplet(float x, float y, float z) {
         this.xCoord = x;
         this.yCoord = y;
         this.zCoord = z;
      }
   }
}

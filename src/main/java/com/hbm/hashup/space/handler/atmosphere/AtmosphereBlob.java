// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/handler/atmosphere/AtmosphereBlob.java（1:1，仅重写包名）
package com.hbm.hashup.space.handler.atmosphere;

import com.hbm.blocks.BlockDummyable;
import com.hbm.config.GeneralConfig;
import com.hbm.hashup.space.dim.trait.CBT_Atmosphere;
import com.hbm.hashup.space.entity.effect.EntityDepress;
import com.hbm.hashup.space.handler.SpaceThreeInts;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.main.MainRegistry;
import com.hbm.util.AdjacencyGraph;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Set;
import java.util.Stack;
import java.util.Map.Entry;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import net.minecraft.block.Block;
import net.minecraft.block.BlockFarmland;
import net.minecraft.block.BlockFence;
import net.minecraft.block.IGrowable;
import net.minecraft.block.material.Material;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.util.ForgeDirection;
import com.hbm.hashup.space.content.SpaceGeneralOptions;

public class AtmosphereBlob implements Runnable {
   protected final AdjacencyGraph<SpaceThreeInts> graph;
   protected IAtmosphereProvider handler;
   private static ThreadPoolExecutor pool = new ThreadPoolExecutor(2, 16, 60L, TimeUnit.SECONDS, new LinkedBlockingQueue<>(32));
   private static HashMap<Block, Boolean> fullBounds = new HashMap<>();
   private boolean executing;
   private SpaceThreeInts blockPos;
   public boolean runDepress;
   public ForgeDirection depressDir = ForgeDirection.UP;
   private LinkedHashMap<SpaceThreeInts, Integer> plants = new LinkedHashMap<>();

   public AtmosphereBlob(IAtmosphereProvider handler) {
      this.handler = handler;
      this.graph = new AdjacencyGraph<>();
   }

   public boolean isPositionAllowed(World world, SpaceThreeInts pos) {
      return !isBlockSealed(world, pos);
   }

   public static boolean isBlockSealed(World world, SpaceThreeInts pos) {
      return isBlockSealed(world, pos.x, pos.y, pos.z);
   }

   public static boolean isBlockSealed(World world, int x, int y, int z) {
      if (y >= 0 && y <= 256) {
         if (world instanceof WorldServer && !((WorldServer)world).getChunkProvider().chunkExists(x >> 4, z >> 4)) {
            return true;
         } else {
            Block block = world.getBlock(x, y, z);
            if (block.isAir(world, x, y, z)) {
               return false;
            } else if (block instanceof BlockFarmland) {
               return false;
            } else if (block instanceof BlockFence) {
               return false;
            } else if (block instanceof IBlockSealable) {
               return ((IBlockSealable)block).isSealed(world, x, y, z);
            } else if (block instanceof BlockDummyable) {
               return false;
            } else {
               Material material = block.getMaterial();
               if (material.isLiquid() || !material.isSolid()) {
                  return false;
               } else if (material == Material.leaves) {
                  return false;
               } else {
                  Boolean isFull = fullBounds.get(block);
                  if (isFull != null) {
                     return isFull;
                  } else {
                     AxisAlignedBB bb = null;

                     try {
                        bb = block.getCollisionBoundingBoxFromPool(null, x, y, z);
                     } catch (Exception var14) {
                     }

                     if (bb == null) {
                        fullBounds.put(block, false);
                        return false;
                     } else {
                        int minX = (int)((bb.minX - x) * 100.0);
                        int minY = (int)((bb.minY - y) * 100.0);
                        int minZ = (int)((bb.minZ - z) * 100.0);
                        int maxX = (int)((bb.maxX - x) * 100.0);
                        int maxY = (int)((bb.maxY - y) * 100.0);
                        int maxZ = (int)((bb.maxZ - z) * 100.0);
                        isFull = minX == 0 && minY == 0 && minZ == 0 && maxX == 100 && maxY == 100 && maxZ == 100;
                        fullBounds.put(block, isFull);
                        return isFull;
                     }
                  }
               }
            }
         }
      } else {
         return false;
      }
   }

   public int getBlobMaxRadius() {
      return this.handler.getMaxBlobRadius();
   }

   public boolean hasFluid(FluidType fluid) {
      return this.hasFluid(fluid, 0.001);
   }

   public boolean hasFluid(FluidType fluid, double abovePressure) {
      return this.handler.getFluidType() != fluid ? false : this.handler.getFluidPressure() >= abovePressure;
   }

   public boolean hasPressure(double abovePressure) {
      return this.handler.getFluidPressure() >= abovePressure;
   }

   public void consume(int amount) {
      this.handler.consume(amount);
   }

   public void produce(int amount) {
      this.handler.produce(amount);
   }

   public void addBlock(int x, int y, int z) {
      this.addBlock(new SpaceThreeInts(x, y, z));
   }

   public void addBlock(SpaceThreeInts blockPos) {
      if (!this.contains(blockPos)
         && (
            this.graph.size() == 0
               || this.contains(blockPos.getPositionAtOffset(ForgeDirection.UP))
               || this.contains(blockPos.getPositionAtOffset(ForgeDirection.DOWN))
               || this.contains(blockPos.getPositionAtOffset(ForgeDirection.EAST))
               || this.contains(blockPos.getPositionAtOffset(ForgeDirection.WEST))
               || this.contains(blockPos.getPositionAtOffset(ForgeDirection.NORTH))
               || this.contains(blockPos.getPositionAtOffset(ForgeDirection.SOUTH))
         )
         && !this.executing) {
         this.blockPos = blockPos;
         this.executing = true;
         if (SpaceGeneralOptions.enableThreadedAtmospheres) {
            try {
               pool.execute(this);
            } catch (RejectedExecutionException var3) {
               MainRegistry.logger.warn("Atmosphere calculation at " + this.getRootPosition() + " aborted due to oversize queue!");
            }
         } else {
            this.run();
         }
      }
   }

   private void addSingleBlock(SpaceThreeInts blockPos) {
      if (!this.graph.contains(blockPos)) {
         this.graph.add(blockPos, this.getPositionsToAdd(blockPos));
         if (this.handler.getWorld().getBlock(blockPos.x, blockPos.y, blockPos.z) instanceof IGrowable) {
            this.addPlant(this.handler.getWorld(), blockPos.x, blockPos.y, blockPos.z);
         }
      }
   }

   public SpaceThreeInts getRootPosition() {
      return this.handler.getRootPosition();
   }

   protected HashSet<SpaceThreeInts> getPositionsToAdd(SpaceThreeInts blockPos) {
      HashSet<SpaceThreeInts> set = new HashSet<>();

      for (ForgeDirection direction : ForgeDirection.VALID_DIRECTIONS) {
         SpaceThreeInts offset = blockPos.getPositionAtOffset(direction);
         if (this.graph.contains(offset)) {
            set.add(offset);
         }
      }

      return set;
   }

   public boolean contains(SpaceThreeInts position) {
      synchronized (this.graph) {
         return this.graph.contains(position);
      }
   }

   public boolean contains(int x, int y, int z) {
      return this.contains(new SpaceThreeInts(x, y, z));
   }

   public void removeBlock(SpaceThreeInts blockPos) {
      synchronized (this.graph) {
         this.graph.remove(blockPos);

         for (ForgeDirection direction : ForgeDirection.VALID_DIRECTIONS) {
            SpaceThreeInts newBlock = blockPos.getPositionAtOffset(direction);
            if (this.graph.contains(newBlock) && !this.graph.doesPathExist(newBlock, this.handler.getRootPosition())) {
               this.runEffectOnWorldBlocks(this.handler.getWorld(), this.graph.removeAllNodesConnectedTo(newBlock));
            }
         }
      }
   }

   public void clearBlob() {
      World world = this.handler.getWorld();
      this.runEffectOnWorldBlocks(world, this.getLocations());
      this.graph.clear();
   }

   public Set<SpaceThreeInts> getLocations() {
      return this.graph.getKeys();
   }

   public int getBlobSize() {
      return this.graph.size();
   }

   @Override
   public void run() {
      Stack<SpaceThreeInts> stack = new Stack<>();
      stack.push(this.blockPos);
      int maxSize = this.getBlobMaxRadius();
      HashSet<SpaceThreeInts> addableBlocks = new HashSet<>();

      while (!stack.isEmpty()) {
         SpaceThreeInts stackElement = stack.pop();
         addableBlocks.add(stackElement);

         for (ForgeDirection dir : ForgeDirection.VALID_DIRECTIONS) {
            SpaceThreeInts searchNextPosition = stackElement.getPositionAtOffset(dir);
            if (!this.graph.contains(searchNextPosition) && !addableBlocks.contains(searchNextPosition)) {
               try {
                  if (this.isPositionAllowed(this.handler.getWorld(), searchNextPosition)) {
                     if (!(searchNextPosition.getDistanceSquared(this.getRootPosition()) <= maxSize * maxSize)) {
                        if (this.runDepress) {
                           this.decompress(this.blockPos, this.depressDir);
                        }

                        this.clearBlob();
                        this.executing = false;
                        return;
                     }

                     stack.push(searchNextPosition);
                     addableBlocks.add(searchNextPosition);
                  }
               } catch (Exception var12) {
                  MainRegistry.logger
                     .info(
                        "Error: AtmosphereBlob has failed to form correctly due to an error. \nCurrentBlock: "
                           + stackElement
                           + "\tNextPos: "
                           + searchNextPosition
                           + "\tDir: "
                           + dir
                           + "\tStackSize: "
                           + stack.size()
                     );
                  var12.printStackTrace();
                  this.clearBlob();
                  this.executing = false;
                  return;
               }
            }
         }
      }

      synchronized (this.graph) {
         for (SpaceThreeInts addableBlock : addableBlocks) {
            this.addSingleBlock(addableBlock);
         }

         this.handler.onBlobCreated(this);
      }

      this.executing = false;
   }

   protected void runEffectOnWorldBlocks(World world, Collection<SpaceThreeInts> blocks) {
      SpaceThreeInts root = this.handler.getRootPosition();
      CBT_Atmosphere newAtmosphere = ChunkAtmosphereManager.proxy.getAtmosphere(world, root.x, root.y, root.z, this);

      for (SpaceThreeInts pos : blocks) {
         Block block = world.getBlock(pos.x, pos.y, pos.z);
         ChunkAtmosphereManager.proxy.runEffectsOnBlock(newAtmosphere, world, block, pos.x, pos.y, pos.z);
      }
   }

   public void decompress(SpaceThreeInts pos, ForgeDirection dir) {
      World world = this.handler.getWorld();
      EntityDepress depress = new EntityDepress(world, dir.getOpposite(), 20);
      depress.posX = pos.x + 0.5;
      depress.posY = pos.y + 0.5;
      depress.posZ = pos.z + 0.5;
      world.spawnEntityInWorld(depress);
      world.playSoundEffect(depress.posX, depress.posY, depress.posZ, "random.explode", 1.0F, 1.6F);
      world.playSoundEffect(depress.posX, depress.posY, depress.posZ, "random.fizz", 1.0F, 0.25F);
   }

   public void checkGrowth() {
      World world = this.handler.getWorld();
      Iterator<Entry<SpaceThreeInts, Integer>> iterator = this.plants.entrySet().iterator();

      while (iterator.hasNext()) {
         Entry<SpaceThreeInts, Integer> entry = iterator.next();
         SpaceThreeInts pos = entry.getKey();
         int oldMeta = entry.getValue();
         Block block = world.getBlock(pos.x, pos.y, pos.z);
         if (!(block instanceof IGrowable)) {
            iterator.remove();
         } else {
            int newMeta = world.getBlockMetadata(pos.x, pos.y, pos.z);
            if (newMeta != oldMeta) {
               entry.setValue(newMeta);
               this.produce(Math.max(newMeta - oldMeta, 0) * 15);
            }
         }
      }
   }

   public void addPlant(World world, int x, int y, int z) {
      this.plants.put(new SpaceThreeInts(x, y, z), world.getBlockMetadata(x, y, z));
   }
}

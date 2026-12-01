// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/handler/atmosphere/ChunkAtmosphereHandler.java（1:1，仅重写包名）
package com.hbm.hashup.space.handler.atmosphere;

import com.hbm.blocks.ModBlocks;
import com.hbm.config.GeneralConfig;
import com.hbm.hashup.space.dim.CelestialBody;
import com.hbm.hashup.space.dim.orbit.WorldProviderOrbit;
import com.hbm.hashup.space.dim.trait.CBT_Atmosphere;
import com.hbm.hashup.space.handler.SpaceThreeInts;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.trait.FT_Corrosive;
import com.hbm.main.MainRegistry;
import com.hbm.util.Tuple;
import cpw.mods.fml.common.gameevent.TickEvent.Phase;
import cpw.mods.fml.common.gameevent.TickEvent.ServerTickEvent;
import cpw.mods.fml.common.gameevent.TickEvent.WorldTickEvent;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;
import net.minecraft.block.Block;
import net.minecraft.block.BlockFire;
import net.minecraft.block.BlockRedstoneTorch;
import net.minecraft.block.BlockTorch;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.util.MathHelper;
import net.minecraft.world.ChunkPosition;
import net.minecraft.world.World;
import net.minecraftforge.common.IPlantable;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.event.terraingen.SaplingGrowTreeEvent;
import net.minecraftforge.event.world.BlockEvent.BreakEvent;
import net.minecraftforge.event.world.BlockEvent.PlaceEvent;
import net.minecraftforge.event.world.ExplosionEvent.Detonate;
import net.minecraftforge.event.world.WorldEvent.Load;
import net.minecraftforge.event.world.WorldEvent.Unload;
import com.hbm.hashup.space.content.SpaceFluids;

public class ChunkAtmosphereHandler {
   private HashMap<Integer, HashMap<IAtmosphereProvider, AtmosphereBlob>> worldBlobs = new HashMap<>();
   private final int MAX_BLOB_RADIUS = 256;
   public static final int TREE_GROWTH_CONVERSION = 400;
   public static final int CROP_GROWTH_CONVERSION = 15;
   public static final int GRASS_GROWTH_CONVERSION = 100;
   private static List<Tuple.Pair<Detonate, List<SpaceThreeInts>>> explosions = new ArrayList<>();
   private static HashMap<Integer, Queue<ChunkAtmosphereHandler.Growth>> growthMap = new HashMap<>();

   public CBT_Atmosphere getAtmosphere(Entity entity) {
      return this.getAtmosphere(
         entity.worldObj,
         MathHelper.floor_double(entity.posX),
         MathHelper.floor_double(entity.posY + entity.getEyeHeight()),
         MathHelper.floor_double(entity.posZ),
         null
      );
   }

   public CBT_Atmosphere getAtmosphere(World world, int x, int y, int z) {
      return this.getAtmosphere(world, x, y, z, null);
   }

   public CBT_Atmosphere getAtmosphere(World world, int x, int y, int z, AtmosphereBlob excludeBlob) {
      SpaceThreeInts pos = new SpaceThreeInts(x, y, z);
      HashMap<IAtmosphereProvider, AtmosphereBlob> blobs = this.worldBlobs.get(world.provider.dimensionId);
      if (blobs == null) {
         return null;
      } else {
         CBT_Atmosphere atmosphere = this.getCelestialAtmosphere(world);

         for (AtmosphereBlob blob : blobs.values()) {
            if (blob != excludeBlob && blob.contains(pos)) {
               double pressure = blob.handler.getFluidPressure();
               if (pressure < 0.0) {
                  atmosphere.reduce(pressure);
               } else {
                  atmosphere.add(blob.handler.getFluidType(), pressure);
               }
            }
         }

         return atmosphere.fluids.size() == 0 ? null : atmosphere;
      }
   }

   private CBT_Atmosphere getCelestialAtmosphere(World world) {
      if (world.provider instanceof WorldProviderOrbit) {
         return new CBT_Atmosphere();
      } else {
         CBT_Atmosphere atmosphere = CelestialBody.getTrait(world, CBT_Atmosphere.class);
         return atmosphere == null ? new CBT_Atmosphere() : atmosphere.clone();
      }
   }

   public List<AtmosphereBlob> getBlobs(World world, int x, int y, int z) {
      List<AtmosphereBlob> inBlobs = new ArrayList<>();
      SpaceThreeInts pos = new SpaceThreeInts(x, y, z);
      HashMap<IAtmosphereProvider, AtmosphereBlob> blobs = this.worldBlobs.get(world.provider.dimensionId);
      if (blobs == null) {
         return inBlobs;
      } else {
         for (AtmosphereBlob blob : blobs.values()) {
            if (blob.contains(pos)) {
               inBlobs.add(blob);
            }
         }

         return inBlobs;
      }
   }

   public boolean hasAtmosphere(World world, int x, int y, int z) {
      SpaceThreeInts pos = new SpaceThreeInts(x, y, z);
      HashMap<IAtmosphereProvider, AtmosphereBlob> blobs = this.worldBlobs.get(world.provider.dimensionId);
      if (blobs == null) {
         return false;
      } else {
         for (AtmosphereBlob blob : blobs.values()) {
            if (blob.contains(pos)) {
               return true;
            }
         }

         return false;
      }
   }

   protected List<AtmosphereBlob> getBlobsWithinRadius(World world, SpaceThreeInts pos) {
      return this.getBlobsWithinRadius(world, pos, 256);
   }

   protected List<AtmosphereBlob> getBlobsWithinRadius(World world, SpaceThreeInts pos, int radius) {
      HashMap<IAtmosphereProvider, AtmosphereBlob> blobs = this.worldBlobs.get(world.provider.dimensionId);
      List<AtmosphereBlob> list = new LinkedList<>();
      if (blobs == null) {
         return list;
      } else {
         double radiusSqr = radius * radius;

         for (AtmosphereBlob blob : blobs.values()) {
            if (blob.getRootPosition().getDistanceSquared(pos) <= radiusSqr) {
               list.add(blob);
            }
         }

         return list;
      }
   }

   public boolean canBreathe(EntityLivingBase entity) {
      CBT_Atmosphere atmosphere = this.getAtmosphere(entity);
      if (GeneralConfig.enableDebugMode && entity instanceof EntityPlayer && entity.worldObj.getTotalWorldTime() % 20L == 0L) {
         if (atmosphere != null && atmosphere.fluids.size() > 0) {
            for (CBT_Atmosphere.FluidEntry entry : atmosphere.fluids) {
               MainRegistry.logger.info("Atmosphere: " + entry.fluid.getUnlocalizedName() + " - " + entry.pressure + "bar");
            }
         } else {
            MainRegistry.logger.info("Atmosphere: TOTAL VACUUM");
         }
      }

      return this.canBreathe(atmosphere);
   }

   public boolean canBreathe(CBT_Atmosphere atmosphere) {
      return atmosphere != null && (atmosphere.hasFluid(SpaceFluids.EARTHAIR, 0.21) || atmosphere.hasFluid(Fluids.OXYGEN, 0.09));
   }

   public boolean hasLiquidPressure(CBT_Atmosphere atmosphere) {
      return atmosphere != null && atmosphere.getPressure() >= 0.19;
   }

   public boolean willCorrode(EntityLivingBase entity) {
      return this.willCorrode(this.getAtmosphere(entity));
   }

   public boolean willCorrode(CBT_Atmosphere atmosphere) {
      return atmosphere != null && atmosphere.hasTrait(FT_Corrosive.class, 0.2);
   }

   private boolean runEffectsOnBlock(CBT_Atmosphere atmosphere, World world, Block block, int x, int y, int z, boolean fetchAtmosphere) {
      boolean requiresPressure = block == Blocks.water || block == Blocks.flowing_water;
      boolean requiresO2 = block instanceof BlockTorch && !(block instanceof BlockRedstoneTorch) || block instanceof BlockFire;
      boolean requiresCO2 = block instanceof IPlantable;
      if (!requiresO2 && !requiresCO2 && !requiresPressure) {
         return false;
      } else {
         if (fetchAtmosphere) {
            atmosphere = this.getAtmosphere(world, x, y, z);
         }

         boolean canExist = true;
         if (requiresO2) {
            canExist = atmosphere != null && (atmosphere.hasFluid(Fluids.OXYGEN, 0.09) || atmosphere.hasFluid(SpaceFluids.EARTHAIR, 0.21));
         } else if (requiresPressure) {
            canExist = this.hasLiquidPressure(atmosphere);
         } else if (requiresCO2) {
            if (block instanceof IPlantableBreathing) {
               canExist = ((IPlantableBreathing)block).canBreathe(atmosphere);
            } else {
               canExist = atmosphere != null && (atmosphere.hasFluid(Fluids.OXYGEN, 0.01) || atmosphere.hasFluid(SpaceFluids.EARTHAIR, 0.1));
            }
         }

         if (canExist) {
            return false;
         } else {
            block.dropBlockAsItem(world, x, y, z, world.getBlockMetadata(x, y, z), 0);
            world.setBlockToAir(x, y, z);
            return true;
         }
      }
   }

   public boolean runEffectsOnBlock(CBT_Atmosphere atmosphere, World world, Block block, int x, int y, int z) {
      return this.runEffectsOnBlock(atmosphere, world, block, x, y, z, false);
   }

   public boolean runEffectsOnBlock(World world, Block block, int x, int y, int z) {
      return this.runEffectsOnBlock(null, world, block, x, y, z, true);
   }

   public void registerAtmosphere(IAtmosphereProvider handler) {
      HashMap<IAtmosphereProvider, AtmosphereBlob> blobs = this.worldBlobs.get(handler.getWorld().provider.dimensionId);
      AtmosphereBlob blob = blobs.get(handler);
      if (blob == null) {
         blob = new AtmosphereBlob(handler);
         blob.addBlock(handler.getRootPosition());
         blobs.put(handler, blob);
      }
   }

   public void unregisterAtmosphere(IAtmosphereProvider handler) {
      HashMap<IAtmosphereProvider, AtmosphereBlob> blobs = this.worldBlobs.get(handler.getWorld().provider.dimensionId);
      blobs.remove(handler);
   }

   public void onSealableChange(World world, SpaceThreeInts pos, IBlockSealable sealable, List<AtmosphereBlob> nearbyBlobs) {
      if (!world.isRemote) {
         if (sealable.isSealed(world, pos.x, pos.y, pos.z)) {
            for (AtmosphereBlob blob : nearbyBlobs) {
               if (blob.contains(pos)) {
                  blob.removeBlock(pos);
               } else if (!blob.contains(blob.getRootPosition())) {
                  blob.runDepress = false;
                  blob.addBlock(blob.getRootPosition());
               }
            }
         } else {
            this.onBlockRemoved(world, pos);
         }
      }
   }

   private void onBlockPlaced(World world, SpaceThreeInts pos) {
      if (AtmosphereBlob.isBlockSealed(world, pos)) {
         for (AtmosphereBlob blob : this.getBlobsWithinRadius(world, pos)) {
            if (blob.contains(pos)) {
               blob.removeBlock(pos);
            } else if (!blob.contains(blob.getRootPosition())) {
               blob.runDepress = false;
               blob.addBlock(blob.getRootPosition());
            }
         }
      }
   }

   private void onBlockRemoved(World world, SpaceThreeInts pos) {
      for (AtmosphereBlob blob : this.getBlobsWithinRadius(world, pos)) {
         for (ForgeDirection dir : ForgeDirection.VALID_DIRECTIONS) {
            if (blob.contains(pos.getPositionAtOffset(dir))) {
               blob.runDepress = true;
               blob.depressDir = dir;
               blob.addBlock(pos);
               break;
            }
         }
      }
   }

   public void receiveWorldLoad(Load event) {
      if (!event.world.isRemote) {
         this.worldBlobs.put(event.world.provider.dimensionId, new HashMap<>());
         growthMap.put(event.world.provider.dimensionId, new ArrayDeque<>());
      }
   }

   public void receiveWorldUnload(Unload event) {
      if (!event.world.isRemote) {
         this.worldBlobs.remove(event.world.provider.dimensionId);
         growthMap.remove(event.world.provider.dimensionId);
      }
   }

   public void receiveWorldTick(WorldTickEvent tick) {
      if (!tick.world.isRemote && tick.phase == Phase.END) {
         this.tickTerraforming(tick.world);
         if (tick.world.getTotalWorldTime() % 20L == 0L) {
            HashMap<IAtmosphereProvider, AtmosphereBlob> blobs = this.worldBlobs.get(tick.world.provider.dimensionId);

            for (AtmosphereBlob blob : blobs.values()) {
               blob.checkGrowth();
            }
         }
      }
   }

   public void receiveBlockPlaced(PlaceEvent event) {
      if (!event.world.isRemote) {
         this.onBlockPlaced(event.world, new SpaceThreeInts(event.x, event.y, event.z));
      }
   }

   public void receiveBlockBroken(BreakEvent event) {
      if (!event.world.isRemote) {
         this.onBlockRemoved(event.world, new SpaceThreeInts(event.x, event.y, event.z));
      }
   }

   public void receiveDetonate(Detonate event) {
      if (!event.world.isRemote) {
         List<SpaceThreeInts> unsealingBlocks = new ArrayList<>();

         for (ChunkPosition block : event.getAffectedBlocks()) {
            if (AtmosphereBlob.isBlockSealed(event.world, block.chunkPosX, block.chunkPosY, block.chunkPosZ)) {
               unsealingBlocks.add(new SpaceThreeInts(block.chunkPosX, block.chunkPosY, block.chunkPosZ));
            }
         }

         explosions.add(new Tuple.Pair<>(event, unsealingBlocks));
      }
   }

   public void receiveServerTick(ServerTickEvent tick) {
      if (tick.phase != Phase.END) {
         if (!explosions.isEmpty()) {
            for (Tuple.Pair<Detonate, List<SpaceThreeInts>> pair : explosions) {
               Detonate event = pair.key;
               SpaceThreeInts explosion = new SpaceThreeInts(
                  MathHelper.floor_double(event.explosion.explosionX),
                  MathHelper.floor_double(event.explosion.explosionY),
                  MathHelper.floor_double(event.explosion.explosionZ)
               );
               List<AtmosphereBlob> nearbyBlobs = this.getBlobsWithinRadius(
                  event.world, explosion, 256 + MathHelper.ceiling_float_int(event.explosion.explosionSize)
               );

               for (SpaceThreeInts pos : pair.value) {
                  if (nearbyBlobs.size() == 0) {
                     break;
                  }

                  Iterator<AtmosphereBlob> iterator = nearbyBlobs.iterator();

                  while (iterator.hasNext()) {
                     AtmosphereBlob blob = iterator.next();

                     for (ForgeDirection dir : ForgeDirection.VALID_DIRECTIONS) {
                        if (blob.contains(pos.getPositionAtOffset(dir))) {
                           blob.runDepress = true;
                           blob.depressDir = dir;
                           blob.addBlock(pos);
                           iterator.remove();
                           break;
                        }
                     }
                  }
               }
            }

            explosions.clear();
         }
      }
   }

   public void receiveTreeGrow(SaplingGrowTreeEvent event) {
      SpaceThreeInts pos = new SpaceThreeInts(event.x, event.y, event.z);

      for (AtmosphereBlob blob : this.getBlobsWithinRadius(event.world, pos, 256)) {
         if (blob.contains(pos)) {
            blob.produce(400);
            break;
         }
      }
   }

   public void trackPlant(World world, int x, int y, int z) {
      SpaceThreeInts pos = new SpaceThreeInts(x, y, z);

      for (AtmosphereBlob blob : this.getBlobsWithinRadius(world, pos)) {
         if (blob.contains(pos)) {
            blob.addPlant(world, x, y, z);
         }
      }
   }

   private void tickTerraforming(World world) {
      Queue<ChunkAtmosphereHandler.Growth> growths = growthMap.get(world.provider.dimensionId);

      for (int g = 0; g < 64; g++) {
         ChunkAtmosphereHandler.Growth growth = growths.poll();
         if (growth == null) {
            return;
         }

         for (int i = 0; i < 4; i++) {
            ForgeDirection dir = ForgeDirection.VALID_DIRECTIONS[world.rand.nextInt(4) + 2];
            int x = growth.x + dir.offsetX;
            int z = growth.z + dir.offsetZ;

            for (int y = growth.y + 1; y >= growth.y - 1; y--) {
               Block block = world.getBlock(x, y, z);
               boolean shouldReplace = growth.from != null
                  ? block == growth.from
                  : block == Blocks.dirt || block == ModBlocks.waste_earth || block == ModBlocks.dirt_dead || block == ModBlocks.dirt_oily;
               if (shouldReplace) {
                  world.setBlock(x, y, z, growth.into);
                  if (growth.into == Blocks.grass) {
                     world.playAuxSFX(2005, x, y + 1, z, 0);
                  }

                  if (growth.time > 0) {
                     this.addGrowth(world, growth.from, growth.into, x, y, z, growth.time - 1);
                  }

                  return;
               }
            }
         }
      }
   }

   public void addGrowth(World world, Block into, int x, int y, int z, int size) {
      this.addGrowth(world, null, into, x, y, z, size);
   }

   public void addGrowth(World world, Block into, int x, int y, int z, int count, int size) {
      this.addGrowth(world, null, into, x, y, z, count, size);
   }

   public void addGrowth(World world, Block from, Block into, int x, int y, int z, int size) {
      Queue<ChunkAtmosphereHandler.Growth> growths = growthMap.get(world.provider.dimensionId);
      growths.add(new ChunkAtmosphereHandler.Growth(from, into, x, y, z, size));
   }

   public void addGrowth(World world, Block from, Block into, int x, int y, int z, int count, int size) {
      Queue<ChunkAtmosphereHandler.Growth> growths = growthMap.get(world.provider.dimensionId);

      for (int i = 0; i < count; i++) {
         growths.add(new ChunkAtmosphereHandler.Growth(from, into, x, y, z, size));
      }
   }

   private static class Growth {
      public final Block from;
      public final Block into;
      public final int time;
      public final int x;
      public final int y;
      public final int z;

      public Growth(Block from, Block into, int x, int y, int z, int time) {
         this.from = from;
         this.into = into;
         this.time = time;
         this.x = x;
         this.y = y;
         this.z = z;
      }
   }
}

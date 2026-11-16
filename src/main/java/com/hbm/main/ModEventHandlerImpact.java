package com.hbm.main;

import com.hbm.blocks.ModBlocks;
import com.hbm.config.GeneralConfig;
import com.hbm.handler.ImpactWorldHandler;
import com.hbm.saveddata.TomSaveData;
import com.hbm.world.WorldProviderNTM;
import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.eventhandler.Event.Result;
import cpw.mods.fml.common.gameevent.TickEvent.Phase;
import cpw.mods.fml.common.gameevent.TickEvent.WorldTickEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.BlockBush;
import net.minecraft.block.BlockCrops;
import net.minecraft.block.BlockDoor;
import net.minecraft.block.BlockLeaves;
import net.minecraft.block.BlockLog;
import net.minecraft.block.material.Material;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.passive.EntityWaterMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.util.DamageSource;
import net.minecraft.world.EnumSkyBlock;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.storage.ExtendedBlockStorage;
import net.minecraftforge.common.DimensionManager;
import net.minecraftforge.event.entity.living.LivingSpawnEvent.CheckSpawn;
import net.minecraftforge.event.terraingen.BiomeEvent;
import net.minecraftforge.event.terraingen.BiomeEvent.GetVillageBlockID;
import net.minecraftforge.event.terraingen.DecorateBiomeEvent.Decorate;
import net.minecraftforge.event.terraingen.PopulateChunkEvent.Populate;
import net.minecraftforge.event.terraingen.PopulateChunkEvent.Post;
import net.minecraftforge.event.terraingen.PopulateChunkEvent.Pre;
import net.minecraftforge.event.terraingen.PopulateChunkEvent.Populate.EventType;
import net.minecraftforge.event.world.WorldEvent.Load;

public class ModEventHandlerImpact {
   private static Random rand = new Random();

   @SubscribeEvent
   public void worldTick(WorldTickEvent event) {
      if (event.world != null && !event.world.isRemote && event.phase == Phase.START) {
         float settle = 6.944445E-8F;
         float cool = 4.1666666E-5F;
         ImpactWorldHandler.impactEffects(event.world);
         TomSaveData data = TomSaveData.forWorld(event.world);
         if (data.dust > 0.0F && data.fire == 0.0F) {
            data.dust = Math.max(0.0F, data.dust - settle);
            data.markDirty();
         }

         if (data.fire > 0.0F) {
            data.fire = Math.max(0.0F, data.fire - cool);
            data.dust = Math.min(1.0F, data.dust + cool);
            data.markDirty();
         }

         if (!event.world.loadedEntityList.isEmpty()) {
            List<Object> oList = new ArrayList<>();
            oList.addAll(event.world.loadedEntityList);

            for (Object e : oList) {
               if (e instanceof EntityLivingBase) {
                  EntityLivingBase entity = (EntityLivingBase)e;
                  if (entity.worldObj.provider.dimensionId == 0
                     && data.fire > 0.0F
                     && data.dust < 0.75F
                     && event.world.getSavedLightValue(EnumSkyBlock.Sky, (int)entity.posX, (int)entity.posY, (int)entity.posZ) > 7) {
                     entity.setFire(5);
                     entity.attackEntityFrom(DamageSource.onFire, 2.0F);
                  }
               }
            }
         }
      }
   }

   @SubscribeEvent
   public void extinction(CheckSpawn event) {
      TomSaveData data = TomSaveData.forWorld(event.world);
      if (data.impact && !(event.entityLiving instanceof EntityPlayer) && event.entityLiving instanceof EntityLivingBase) {
         if (event.world.provider.dimensionId == 0
            && (
               event.entityLiving.height >= 0.85F
                  || event.entityLiving.width >= 0.85F && !(event.entity instanceof EntityWaterMob) && !event.entityLiving.isChild()
            )) {
            event.setResult(Result.DENY);
            event.entityLiving.setDead();
         }

         if (event.entityLiving instanceof EntityWaterMob) {
            Random rand = new Random();
            if (rand.nextInt(5) != 0) {
               event.setResult(Result.DENY);
               event.entityLiving.setDead();
            }
         }
      }
   }

   @SubscribeEvent
   public void onPopulate(Populate event) {
      if (event.type == EventType.ANIMALS) {
         TomSaveData data = TomSaveData.forWorld(event.world);
         if (data.impact) {
            event.setResult(Result.DENY);
         }
      }
   }

   @SubscribeEvent(
      priority = EventPriority.LOWEST
   )
   public void onLoad(Load event) {
      TomSaveData.resetLastCached();
      if (GeneralConfig.enableImpactWorldProvider) {
         DimensionManager.unregisterProviderType(0);
         DimensionManager.registerProviderType(0, WorldProviderNTM.class, true);
      }
   }

   @SubscribeEvent
   public void modifyVillageGen(GetVillageBlockID event) {
      Block b = event.original;
      Material mat = event.original.getMaterial();
      TomSaveData data = TomSaveData.getLastCachedOrNull();
      if (data != null && event.biome != null) {
         if (data.impact) {
            if (mat == Material.wood
               || mat == Material.glass
               || b == Blocks.ladder
               || b instanceof BlockCrops
               || b == Blocks.chest
               || b instanceof BlockDoor
               || mat == Material.cloth
               || mat == Material.water
               || b == Blocks.stone_slab) {
               event.replacement = Blocks.air;
            } else if (b == Blocks.cobblestone || b == Blocks.stonebrick) {
               if (rand.nextInt(3) == 1) {
                  event.replacement = Blocks.gravel;
               }
            } else if (b == Blocks.sandstone) {
               if (rand.nextInt(3) == 1) {
                  event.replacement = Blocks.sand;
               }
            } else if (b == Blocks.farmland) {
               event.replacement = Blocks.dirt;
            }
         }

         if (event.replacement != null) {
            event.setResult(Result.DENY);
         }
      }
   }

   @SubscribeEvent
   public void postImpactGeneration(BiomeEvent event) {
      TomSaveData data = TomSaveData.getLastCachedOrNull();
      if (data != null && event.biome != null && event.biome.topBlock != null && event.biome.topBlock == Blocks.grass) {
         if (!data.impact || !(data.dust > 0.0F) && !(data.fire > 0.0F)) {
            event.biome.topBlock = Blocks.grass;
         } else {
            event.biome.topBlock = ModBlocks.impact_dirt;
         }
      }
   }

   @SubscribeEvent
   public void postImpactDecoration(Decorate event) {
      TomSaveData data = TomSaveData.forWorld(event.world);
      if (data.impact) {
         net.minecraftforge.event.terraingen.DecorateBiomeEvent.Decorate.EventType type = event.type;
         if (!(data.dust > 0.0F) && !(data.fire > 0.0F)) {
            if (data.dust == 0.0F && data.fire == 0.0F) {
               if (type == net.minecraftforge.event.terraingen.DecorateBiomeEvent.Decorate.EventType.TREE
                  || type == net.minecraftforge.event.terraingen.DecorateBiomeEvent.Decorate.EventType.BIG_SHROOM
                  || type == net.minecraftforge.event.terraingen.DecorateBiomeEvent.Decorate.EventType.CACTUS) {
                  if (event.world.rand.nextInt(9) == 0) {
                     event.setResult(Result.DEFAULT);
                  } else {
                     event.setResult(Result.DENY);
                  }
               }

               if (type == net.minecraftforge.event.terraingen.DecorateBiomeEvent.Decorate.EventType.GRASS
                  || type == net.minecraftforge.event.terraingen.DecorateBiomeEvent.Decorate.EventType.REED) {
                  event.setResult(Result.DEFAULT);
               }
            }
         } else if (type == net.minecraftforge.event.terraingen.DecorateBiomeEvent.Decorate.EventType.TREE
            || type == net.minecraftforge.event.terraingen.DecorateBiomeEvent.Decorate.EventType.BIG_SHROOM
            || type == net.minecraftforge.event.terraingen.DecorateBiomeEvent.Decorate.EventType.GRASS
            || type == net.minecraftforge.event.terraingen.DecorateBiomeEvent.Decorate.EventType.REED
            || type == net.minecraftforge.event.terraingen.DecorateBiomeEvent.Decorate.EventType.FLOWERS
            || type == net.minecraftforge.event.terraingen.DecorateBiomeEvent.Decorate.EventType.DEAD_BUSH
            || type == net.minecraftforge.event.terraingen.DecorateBiomeEvent.Decorate.EventType.CACTUS
            || type == net.minecraftforge.event.terraingen.DecorateBiomeEvent.Decorate.EventType.PUMPKIN
            || type == net.minecraftforge.event.terraingen.DecorateBiomeEvent.Decorate.EventType.LILYPAD) {
            event.setResult(Result.DENY);
         }
      } else {
         event.setResult(Result.DEFAULT);
      }
   }

   @SubscribeEvent
   public void populateChunkPre(Pre event) {
      TomSaveData.forWorld(event.world);
   }

   @SubscribeEvent
   public void populateChunkPost(Post event) {
      TomSaveData data = TomSaveData.forWorld(event.world);
      if (data.impact) {
         Chunk chunk = event.world.getChunkFromChunkCoords(event.chunkX, event.chunkZ);

         for (ExtendedBlockStorage storage : chunk.getBlockStorageArray()) {
            if (storage != null) {
               for (int x = 0; x < 16; x++) {
                  for (int y = 0; y < 16; y++) {
                     for (int z = 0; z < 16; z++) {
                        if (data.dust > 0.25 || data.fire > 0.0F) {
                           if (storage.getBlockByExtId(x, y, z) == Blocks.grass) {
                              storage.func_150818_a(x, y, z, ModBlocks.impact_dirt);
                           } else if (storage.getBlockByExtId(x, y, z) instanceof BlockLog) {
                              storage.func_150818_a(x, y, z, Blocks.air);
                           } else if (storage.getBlockByExtId(x, y, z) instanceof BlockLeaves) {
                              storage.func_150818_a(x, y, z, Blocks.air);
                           } else if (storage.getBlockByExtId(x, y, z).getMaterial() == Material.leaves) {
                              storage.func_150818_a(x, y, z, Blocks.air);
                           } else if (storage.getBlockByExtId(x, y, z).getMaterial() == Material.plants) {
                              storage.func_150818_a(x, y, z, Blocks.air);
                           } else if (storage.getBlockByExtId(x, y, z) instanceof BlockBush) {
                              storage.func_150818_a(x, y, z, Blocks.air);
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

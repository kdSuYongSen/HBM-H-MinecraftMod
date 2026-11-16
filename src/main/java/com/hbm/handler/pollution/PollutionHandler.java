package com.hbm.handler.pollution;

import com.hbm.config.MobConfig;
import com.hbm.config.RadiationConfig;
import com.hbm.entity.mob.glyphid.EntityGlyphid;
import com.hbm.entity.mob.glyphid.EntityGlyphidDigger;
import com.hbm.entity.mob.glyphid.EntityGlyphidScout;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent.Phase;
import cpw.mods.fml.common.gameevent.TickEvent.ServerTickEvent;
import cpw.mods.fml.relauncher.Side;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.util.HashMap;
import java.util.Locale;
import java.util.UUID;
import java.util.Map.Entry;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.monster.IMob;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.CompressedStreamTools;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.ChunkCoordIntPair;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraft.world.gen.ChunkProviderServer;
import net.minecraftforge.event.entity.living.LivingSpawnEvent;
import net.minecraftforge.event.entity.player.PlayerSleepInBedEvent;
import net.minecraftforge.event.world.WorldEvent.Load;
import net.minecraftforge.event.world.WorldEvent.PotentialSpawns;
import net.minecraftforge.event.world.WorldEvent.Save;
import net.minecraftforge.event.world.WorldEvent.Unload;

public class PollutionHandler {
   public static final String fileName = "hbmpollution.dat";
   public static HashMap<World, PollutionHandler.PollutionPerWorld> perWorld = new HashMap<>();
   public static final float SOOT_PER_SECOND = 0.04F;
   public static final float HEAVY_METAL_PER_SECOND = 0.02F;
   public static final float POISON_PER_SECOND = 0.02F;
   public static Vec3 targetCoords;
   int eggTimer = 0;
   protected static final float DESTRUCTION_THRESHOLD = 15.0F;
   protected static final int DESTRUCTION_COUNT = 5;
   public static final UUID maxHealth = UUID.fromString("25462f6c-2cb2-4ca8-9b47-3a011cc61207");
   public static final UUID attackDamage = UUID.fromString("8f442d7c-d03f-49f6-a040-249ae742eed9");

   public static void incrementPollution(World world, int x, int y, int z, PollutionHandler.PollutionType type, float amount) {
      if (RadiationConfig.enablePollution) {
         PollutionHandler.PollutionPerWorld ppw = perWorld.get(world);
         if (ppw != null) {
            ChunkCoordIntPair pos = new ChunkCoordIntPair(x >> 6, z >> 6);
            PollutionHandler.PollutionData data = ppw.pollution.get(pos);
            if (data == null) {
               data = new PollutionHandler.PollutionData();
               ppw.pollution.put(pos, data);
            }

            data.pollution[type.ordinal()] = MathHelper.clamp_float((float)(data.pollution[type.ordinal()] + amount * MobConfig.pollutionMult), 0.0F, 10000.0F);
         }
      }
   }

   public static void decrementPollution(World world, int x, int y, int z, PollutionHandler.PollutionType type, float amount) {
      incrementPollution(world, x, y, z, type, -amount);
   }

   public static void setPollution(World world, int x, int y, int z, PollutionHandler.PollutionType type, float amount) {
      if (RadiationConfig.enablePollution) {
         PollutionHandler.PollutionPerWorld ppw = perWorld.get(world);
         if (ppw != null) {
            ChunkCoordIntPair pos = new ChunkCoordIntPair(x >> 6, z >> 6);
            PollutionHandler.PollutionData data = ppw.pollution.get(pos);
            if (data == null) {
               data = new PollutionHandler.PollutionData();
               ppw.pollution.put(pos, data);
            }

            data.pollution[type.ordinal()] = amount;
         }
      }
   }

   public static float getPollution(World world, int x, int y, int z, PollutionHandler.PollutionType type) {
      if (!RadiationConfig.enablePollution) {
         return 0.0F;
      } else {
         PollutionHandler.PollutionPerWorld ppw = perWorld.get(world);
         if (ppw == null) {
            return 0.0F;
         } else {
            ChunkCoordIntPair pos = new ChunkCoordIntPair(x >> 6, z >> 6);
            PollutionHandler.PollutionData data = ppw.pollution.get(pos);
            return data == null ? 0.0F : data.pollution[type.ordinal()];
         }
      }
   }

   public static PollutionHandler.PollutionData getPollutionData(World world, int x, int y, int z) {
      if (!RadiationConfig.enablePollution) {
         return null;
      } else {
         PollutionHandler.PollutionPerWorld ppw = perWorld.get(world);
         if (ppw == null) {
            return null;
         } else {
            ChunkCoordIntPair pos = new ChunkCoordIntPair(x >> 6, z >> 6);
            return ppw.pollution.get(pos);
         }
      }
   }

   @SubscribeEvent
   public void onWorldLoad(Load event) {
      if (!event.world.isRemote && RadiationConfig.enablePollution) {
         WorldServer world = (WorldServer)event.world;
         String dirPath = this.getDataDir(world);

         try {
            File pollutionFile = new File(dirPath, "hbmpollution.dat");
            if (pollutionFile != null) {
               if (pollutionFile.exists()) {
                  FileInputStream io = new FileInputStream(pollutionFile);
                  NBTTagCompound data = CompressedStreamTools.readCompressed(io);
                  io.close();
                  perWorld.put(event.world, new PollutionHandler.PollutionPerWorld(data));
               } else {
                  perWorld.put(event.world, new PollutionHandler.PollutionPerWorld());
               }
            }
         } catch (Exception var7) {
            var7.printStackTrace();
         }
      }
   }

   @SubscribeEvent
   public void onWorldUnload(Unload event) {
      if (!event.world.isRemote) {
         perWorld.remove(event.world);
      }
   }

   @SubscribeEvent
   public void onWorldSave(Save event) {
      if (!event.world.isRemote) {
         WorldServer world = (WorldServer)event.world;
         String dirPath = this.getDataDir(world);
         File pollutionFile = new File(dirPath, "hbmpollution.dat");

         try {
            if (!pollutionFile.getParentFile().exists()) {
               pollutionFile.getParentFile().mkdirs();
            }

            if (!pollutionFile.exists()) {
               pollutionFile.createNewFile();
            }

            PollutionHandler.PollutionPerWorld ppw = perWorld.get(world);
            if (ppw != null) {
               NBTTagCompound data = ppw.writeToNBT();
               CompressedStreamTools.writeCompressed(data, new FileOutputStream(pollutionFile));
            }
         } catch (Exception var7) {
            System.out.println("Failed to write " + pollutionFile.getAbsolutePath());
            var7.printStackTrace();
         }
      }
   }

   public String getDataDir(WorldServer world) {
      String dir = world.getSaveHandler().getWorldDirectory().getAbsolutePath();
      String dimId = File.separator + "DIM" + world.provider.dimensionId;
      if (world.provider.dimensionId != 0 && !dir.endsWith(dimId)) {
         dir = dir + dimId;
      }

      return dir + File.separator + "data";
   }

   @SubscribeEvent
   public void updateSystem(ServerTickEvent event) {
      if (event.side == Side.SERVER && event.phase == Phase.END) {
         handleWorldDestruction();
         this.eggTimer++;
         if (this.eggTimer < 60) {
            return;
         }

         this.eggTimer = 0;

         for (Entry<World, PollutionHandler.PollutionPerWorld> entry : perWorld.entrySet()) {
            HashMap<ChunkCoordIntPair, PollutionHandler.PollutionData> newPollution = new HashMap<>();

            for (Entry<ChunkCoordIntPair, PollutionHandler.PollutionData> chunk : entry.getValue().pollution.entrySet()) {
               int x = chunk.getKey().chunkXPos;
               int z = chunk.getKey().chunkZPos;
               PollutionHandler.PollutionData data = chunk.getValue();
               float[] pollutionForNeightbors = new float[PollutionHandler.PollutionType.values().length];
               int S = PollutionHandler.PollutionType.SOOT.ordinal();
               int H = PollutionHandler.PollutionType.HEAVYMETAL.ordinal();
               int P = PollutionHandler.PollutionType.POISON.ordinal();
               if (data.pollution[S] > 10.0F) {
                  pollutionForNeightbors[S] = data.pollution[S] * 0.05F;
                  data.pollution[S] = data.pollution[S] * 0.8F;
               }

               data.pollution[S] = data.pollution[S] * 0.99F;
               data.pollution[H] = data.pollution[H] * 0.9995F;
               if (data.pollution[P] > 10.0F) {
                  pollutionForNeightbors[P] = data.pollution[P] * 0.025F;
                  data.pollution[P] = data.pollution[P] * 0.9F;
               } else {
                  data.pollution[P] = data.pollution[P] * 0.995F;
               }

               PollutionHandler.PollutionData newData = newPollution.get(chunk.getKey());
               if (newData == null) {
                  newData = new PollutionHandler.PollutionData();
               }

               boolean shouldPut = false;

               for (int i = 0; i < newData.pollution.length; i++) {
                  newData.pollution[i] = newData.pollution[i] + data.pollution[i];
                  if (newData.pollution[i] > 0.0F) {
                     shouldPut = true;
                  }
               }

               if (shouldPut) {
                  newPollution.put(chunk.getKey(), newData);
               }

               int[][] offsets = new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}};

               for (int[] offset : offsets) {
                  ChunkCoordIntPair offPos = new ChunkCoordIntPair(x + offset[0], z + offset[1]);
                  PollutionHandler.PollutionData offsetData = newPollution.get(offPos);
                  if (offsetData == null) {
                     offsetData = new PollutionHandler.PollutionData();
                  }

                  shouldPut = false;

                  for (int ix = 0; ix < offsetData.pollution.length; ix++) {
                     offsetData.pollution[ix] = offsetData.pollution[ix] + pollutionForNeightbors[ix];
                     if (offsetData.pollution[ix] > 0.0F) {
                        shouldPut = true;
                     }
                  }

                  if (shouldPut) {
                     newPollution.put(offPos, offsetData);
                  }
               }
            }

            entry.getValue().pollution.clear();
            entry.getValue().pollution.putAll(newPollution);
         }
      }
   }

   protected static void handleWorldDestruction() {
      for (Entry<World, PollutionHandler.PollutionPerWorld> entry : perWorld.entrySet()) {
         World world = entry.getKey();
         WorldServer serv = (WorldServer)world;
         ChunkProviderServer provider = (ChunkProviderServer)serv.getChunkProvider();

         for (Entry<ChunkCoordIntPair, PollutionHandler.PollutionData> pollution : entry.getValue().pollution.entrySet()) {
            float poison = pollution.getValue().pollution[PollutionHandler.PollutionType.POISON.ordinal()];
            if (!(poison < 15.0F)) {
               ChunkCoordIntPair entryPos = pollution.getKey();

               for (int i = 0; i < 5; i++) {
                  int x = (entryPos.chunkXPos << 6) + world.rand.nextInt(64);
                  int z = (entryPos.chunkZPos << 6) + world.rand.nextInt(64);
                  if (provider.chunkExists(x >> 4, z >> 4)) {
                     int y = world.getHeightValue(x, z) - world.rand.nextInt(3) + 1;
                     Block b = world.getBlock(x, y, z);
                     if (b != Blocks.grass && (b != Blocks.dirt || world.getBlockMetadata(x, y, z) != 0)) {
                        if (b == Blocks.tallgrass || b.getMaterial() == Material.leaves || b.getMaterial() == Material.plants) {
                           world.setBlock(x, y, z, Blocks.air);
                        }
                     } else {
                        world.setBlock(x, y, z, Blocks.dirt, 1, 3);
                     }
                  }
               }
            }
         }
      }
   }

   @SubscribeEvent
   public void decorateMob(LivingSpawnEvent event) {
      if (RadiationConfig.enablePollution) {
         World world = event.world;
         if (!world.isRemote) {
            EntityLivingBase living = event.entityLiving;
            PollutionHandler.PollutionData data = getPollutionData(world, (int)Math.floor(event.x), (int)Math.floor(event.y), (int)Math.floor(event.z));
            if (data != null) {
               if (living instanceof IMob
                  && !(living instanceof EntityGlyphid)
                  && data.pollution[PollutionHandler.PollutionType.SOOT.ordinal()] > RadiationConfig.buffMobThreshold) {
                  if (living.getEntityAttribute(SharedMonsterAttributes.maxHealth) != null
                     && living.getEntityAttribute(SharedMonsterAttributes.maxHealth).getModifier(maxHealth) == null) {
                     living.getEntityAttribute(SharedMonsterAttributes.maxHealth)
                        .applyModifier(new AttributeModifier(maxHealth, "Soot Anger Health Increase", 1.0, 1));
                  }

                  if (living.getEntityAttribute(SharedMonsterAttributes.attackDamage) != null
                     && living.getEntityAttribute(SharedMonsterAttributes.attackDamage).getModifier(attackDamage) == null) {
                     living.getEntityAttribute(SharedMonsterAttributes.attackDamage)
                        .applyModifier(new AttributeModifier(attackDamage, "Soot Anger Damage Increase", 1.5, 1));
                  }

                  living.heal(living.getMaxHealth());
               }
            }
         }
      }
   }

   @SubscribeEvent
   public void rampantTargetSetter(PlayerSleepInBedEvent event) {
      if (MobConfig.rampantGlyphidGuidance) {
         targetCoords = Vec3.createVectorHelper(event.x, event.y, event.z);
      }
   }

   @SubscribeEvent
   public void rampantScoutPopulator(PotentialSpawns event) {
      if (MobConfig.rampantNaturalScoutSpawn
         && !event.world.isRemote
         && event.world.provider.dimensionId == 0
         && event.world.canBlockSeeTheSky(event.x, event.y, event.z)
         && !event.isCanceled()
         && event.world.rand.nextInt(MobConfig.rampantScoutSpawnChance) == 0) {
         float soot = getPollution(event.world, event.x, event.y, event.z, PollutionHandler.PollutionType.SOOT);
         if (soot >= MobConfig.rampantScoutSpawnThresh) {
            EntityGlyphidScout scout = new EntityGlyphidScout(event.world);
            scout.setLocationAndAngles(event.x, event.y, event.z, event.world.rand.nextFloat() * 360.0F, 0.0F);
            if (scout.isValidLightLevel()) {
               EntityGlyphidDigger digger = new EntityGlyphidDigger(event.world);
               scout.setLocationAndAngles(event.x, event.y, event.z, event.world.rand.nextFloat() * 360.0F, 0.0F);
               digger.setLocationAndAngles(event.x, event.y, event.z, event.world.rand.nextFloat() * 360.0F, 0.0F);
               if (scout.getCanSpawnHere()) {
                  event.world.spawnEntityInWorld(scout);
               }

               if (digger.getCanSpawnHere()) {
                  event.world.spawnEntityInWorld(digger);
               }
            }
         }
      }
   }

   public static class PollutionData {
      public float[] pollution = new float[PollutionHandler.PollutionType.values().length];

      public static PollutionHandler.PollutionData fromNBT(NBTTagCompound nbt) {
         PollutionHandler.PollutionData data = new PollutionHandler.PollutionData();

         for (int i = 0; i < PollutionHandler.PollutionType.values().length; i++) {
            data.pollution[i] = nbt.getFloat(PollutionHandler.PollutionType.values()[i].name().toLowerCase(Locale.US));
         }

         return data;
      }

      public void toNBT(NBTTagCompound nbt) {
         for (int i = 0; i < PollutionHandler.PollutionType.values().length; i++) {
            nbt.setFloat(PollutionHandler.PollutionType.values()[i].name().toLowerCase(Locale.US), this.pollution[i]);
         }
      }
   }

   public static class PollutionPerWorld {
      public HashMap<ChunkCoordIntPair, PollutionHandler.PollutionData> pollution = new HashMap<>();

      public PollutionPerWorld() {
      }

      public PollutionPerWorld(NBTTagCompound data) {
         NBTTagList list = data.getTagList("entries", 10);

         for (int i = 0; i < list.tagCount(); i++) {
            NBTTagCompound nbt = list.getCompoundTagAt(i);
            int chunkX = nbt.getInteger("chunkX");
            int chunkZ = nbt.getInteger("chunkZ");
            this.pollution.put(new ChunkCoordIntPair(chunkX, chunkZ), PollutionHandler.PollutionData.fromNBT(nbt));
         }
      }

      public NBTTagCompound writeToNBT() {
         NBTTagCompound data = new NBTTagCompound();
         NBTTagList list = new NBTTagList();

         for (Entry<ChunkCoordIntPair, PollutionHandler.PollutionData> entry : this.pollution.entrySet()) {
            NBTTagCompound nbt = new NBTTagCompound();
            nbt.setInteger("chunkX", entry.getKey().chunkXPos);
            nbt.setInteger("chunkZ", entry.getKey().chunkZPos);
            entry.getValue().toNBT(nbt);
            list.appendTag(nbt);
         }

         data.setTag("entries", list);
         return data;
      }
   }

   public static enum PollutionType {
      SOOT,
      POISON,
      HEAVYMETAL,
      FALLOUT;
   }
}

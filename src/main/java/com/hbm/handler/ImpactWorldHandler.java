package com.hbm.handler;

import com.hbm.blocks.ModBlocks;
import com.hbm.saveddata.TomSaveData;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.BlockBush;
import net.minecraft.block.BlockLeaves;
import net.minecraft.block.BlockVine;
import net.minecraft.init.Blocks;
import net.minecraft.world.ChunkCoordIntPair;
import net.minecraft.world.EnumSkyBlock;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraft.world.chunk.Chunk;
import net.minecraftforge.common.util.ForgeDirection;

public class ImpactWorldHandler {
   public static World lastSyncWorld = null;
   public static float fire = 0.0F;
   public static float dust = 0.0F;
   public static boolean impact = false;

   public static void impactEffects(World world) {
      if (world instanceof WorldServer) {
         if (world.provider.dimensionId == 0) {
            TomSaveData data = TomSaveData.forWorld(world);
            if (!(data.dust <= 0.0F) || !(data.fire <= 0.0F)) {
               WorldServer serv = (WorldServer)world;
               List<Chunk> list = serv.theChunkProviderServer.loadedChunks;
               int listSize = list.size();
               if (listSize > 0) {
                  for (int i = 0; i < 3; i++) {
                     Chunk chunk = list.get(serv.rand.nextInt(listSize));
                     ChunkCoordIntPair coord = chunk.getChunkCoordIntPair();

                     for (int x = 0; x < 16; x++) {
                        for (int z = 0; z < 16; z++) {
                           if (!world.rand.nextBoolean()) {
                              int X = coord.getCenterXPos() - 8 + x;
                              int Z = coord.getCenterZPosition() - 8 + z;
                              int Y = world.getHeightValue(X, Z) - world.rand.nextInt(Math.max(1, world.getHeightValue(X, Z)));
                              if (data.dust > 0.0F) {
                                 die(world, X, Y, Z);
                              }

                              if (data.fire > 0.0F) {
                                 burn(world, X, Y, Z);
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

   public static void die(World world, int x, int y, int z) {
      TomSaveData data = TomSaveData.forWorld(world);
      int light = Math.max(world.getSavedLightValue(EnumSkyBlock.Block, x, y + 1, z), (int)(world.getBlockLightValue(x, y + 1, z) * (1.0F - data.dust)));
      if (light < 4) {
         if (world.getBlock(x, y, z) == Blocks.grass) {
            world.setBlock(x, y, z, Blocks.dirt);
         } else if (world.getBlock(x, y, z) instanceof BlockBush) {
            world.setBlock(x, y, z, Blocks.air);
         } else if (world.getBlock(x, y, z) instanceof BlockLeaves) {
            world.setBlock(x, y, z, Blocks.air);
         } else if (world.getBlock(x, y, z) instanceof BlockVine) {
            world.setBlock(x, y, z, Blocks.air);
         }
      }
   }

   public static void burn(World world, int x, int y, int z) {
      Block b = world.getBlock(x, y, z);
      if (b.isFlammable(world, x, y, z, ForgeDirection.UP)
         && world.getBlock(x, y + 1, z) == Blocks.air
         && world.getSavedLightValue(EnumSkyBlock.Sky, x, y + 1, z) >= 7) {
         if (b instanceof BlockLeaves || b instanceof BlockBush) {
            world.setBlockToAir(x, y, z);
         }

         world.setBlock(x, y + 1, z, Blocks.fire);
      } else if ((b == Blocks.grass || b == Blocks.mycelium || b == ModBlocks.waste_earth || b == ModBlocks.frozen_grass || b == ModBlocks.waste_mycelium)
         && !world.canLightningStrikeAt(x, y, z)
         && world.getSavedLightValue(EnumSkyBlock.Sky, x, y + 1, z) >= 7) {
         world.setBlock(x, y, z, ModBlocks.burning_earth);
      } else if (b == ModBlocks.frozen_dirt && world.getSavedLightValue(EnumSkyBlock.Sky, x, y + 1, z) >= 7) {
         world.setBlock(x, y, z, Blocks.dirt);
      }
   }

   @SideOnly(Side.CLIENT)
   public static float getFireForClient(World world) {
      return world != lastSyncWorld ? 0.0F : fire;
   }

   @SideOnly(Side.CLIENT)
   public static float getDustForClient(World world) {
      return world != lastSyncWorld ? 0.0F : dust;
   }

   @SideOnly(Side.CLIENT)
   public static boolean getImpactForClient(World world) {
      return world != lastSyncWorld ? false : impact;
   }
}

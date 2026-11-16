package com.hbm.items.armor;

import com.hbm.blocks.ModBlocks;
import com.hbm.handler.ArmorModHandler;
import com.hbm.handler.threading.PacketThreading;
import com.hbm.items.ISatChip;
import com.hbm.packet.toclient.AuxParticlePacketNT;
import com.hbm.saveddata.SatelliteSavedData;
import com.hbm.saveddata.satellites.SatelliteBase;
import com.hbm.saveddata.satellites.SatelliteScanner;
import com.hbm.util.i18n.I18nUtil;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;

public class ItemModLens extends ItemArmorMod implements ISatChip {
   public ItemModLens() {
      super(7, true, false, false, false);
   }

   @Override
   public void addInformation(ItemStack itemstack, EntityPlayer player, List list, boolean bool) {
      list.add(EnumChatFormatting.AQUA + I18nUtil.resolveKey("satchip.frequency") + ": " + this.getFreq(itemstack));
      list.add("");
      super.addInformation(itemstack, player, list, bool);
   }

   @Override
   public void addDesc(List list, ItemStack stack, ItemStack armor) {
      list.add(
         EnumChatFormatting.AQUA
            + "  "
            + stack.getDisplayName()
            + " ("
            + I18nUtil.resolveKey("item.neutrino_lens.description.frequency")
            + ": "
            + this.getFreq(stack)
            + ")"
      );
   }

   @Override
   public void modUpdate(EntityLivingBase entity, ItemStack armor) {
      World world = entity.worldObj;
      if (!world.isRemote) {
         if (entity instanceof EntityPlayerMP) {
            EntityPlayerMP player = (EntityPlayerMP)entity;
            ItemStack lens = ArmorModHandler.pryMods(armor)[7];
            if (lens != null) {
               int freq = this.getFreq(lens);
               SatelliteBase sat = SatelliteSavedData.getData(world).getSatFromFreq(freq);
               if (sat instanceof SatelliteScanner) {
                  int x = (int)Math.floor(player.posX);
                  int y = (int)Math.floor(player.posY);
                  int z = (int)Math.floor(player.posZ);
                  int range = 3;
                  int cX = x >> 4;
                  int cZ = z >> 4;
                  int height = Math.max(Math.min(y + 10, 255), 64);
                  int seg = (int)(world.getTotalWorldTime() % height);
                  int hits = 0;

                  for (int chunkX = cX - range; chunkX <= cX + range; chunkX++) {
                     for (int chunkZ = cZ - range; chunkZ <= cZ + range; chunkZ++) {
                        Chunk c = world.getChunkFromChunkCoords(chunkX, chunkZ);

                        for (int ix = 0; ix < 16; ix++) {
                           for (int iz = 0; iz < 16; iz++) {
                              Block b = c.getBlock(ix, seg, iz);
                              int aX = (chunkX << 4) + ix;
                              int aZ = (chunkZ << 4) + iz;
                              if (this.addIf(ModBlocks.ore_alexandrite, b, 1, aX, seg, aZ, "Alexandrite", 65535, player)) {
                                 hits++;
                              }

                              if (this.addIf(ModBlocks.ore_oil, b, 300, aX, seg, aZ, "Oil", 10526880, player)) {
                                 hits++;
                              }

                              if (this.addIf(ModBlocks.ore_bedrock_oil, b, 300, aX, seg, aZ, "Bedrock Oil", 10526880, player)) {
                                 hits++;
                              }

                              if (this.addIf(ModBlocks.ore_coltan, b, 5, aX, seg, aZ, "Coltan", 10526720, player)) {
                                 hits++;
                              }

                              if (this.addIf(ModBlocks.stone_gneiss, b, 5000, aX, seg, aZ, "Schist", 8421631, player)) {
                                 hits++;
                              }

                              if (this.addIf(ModBlocks.ore_australium, b, 1000, aX, seg, aZ, "Australium", 16776960, player)) {
                                 hits++;
                              }

                              if (this.addIf(Blocks.end_portal_frame, b, 1, aX, seg, aZ, "End Portal", 4239488, player)) {
                                 hits++;
                              }

                              if (this.addIf(ModBlocks.volcano_core, b, 1, aX, seg, aZ, "Volcano Core", 16728064, player)) {
                                 hits++;
                              }

                              if (this.addIf(ModBlocks.pink_log, b, 1, aX, seg, aZ, "Pink Log", 16711935, player)) {
                                 hits++;
                              }

                              if (this.addIf(ModBlocks.bobblehead, b, 1, aX, seg, aZ, "A Treasure!", 16711680, player)) {
                                 hits++;
                              }

                              if (this.addIf(ModBlocks.deco_loot, b, 1, aX, seg, aZ, null, 8388608, player)) {
                                 hits++;
                              }

                              if (this.addIf(ModBlocks.crate_ammo, b, 1, aX, seg, aZ, null, 8388608, player)) {
                                 hits++;
                              }

                              if (this.addIf(ModBlocks.crate_can, b, 1, aX, seg, aZ, null, 8388608, player)) {
                                 hits++;
                              }

                              if (this.addIf(ModBlocks.ore_bedrock, b, 1, aX, seg, aZ, "Bedrock Ore", 16711680, player)) {
                                 hits++;
                              }

                              if (hits > 100) {
                                 return;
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

   private boolean addIf(Block target, Block b, int chance, int x, int y, int z, String label, int color, EntityPlayerMP player) {
      if (target == b && player.getRNG().nextInt(chance) == 0) {
         NBTTagCompound data = new NBTTagCompound();
         data.setString("type", "marker");
         data.setInteger("color", color);
         data.setInteger("expires", 15000);
         data.setDouble("dist", 300.0);
         if (label != null) {
            data.setString("label", label);
         }

         PacketThreading.createSendToThreadedPacket(new AuxParticlePacketNT(data, x, y, z), player);
         return true;
      } else {
         return false;
      }
   }
}

package com.hbm.commands;

import com.hbm.lib.HbmWorld;
import com.hbm.world.gen.nbt.NBTStructure;
import com.hbm.world.gen.nbt.SpawnCondition;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import net.minecraft.command.CommandBase;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.PlayerNotFoundException;
import net.minecraft.command.WrongUsageException;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.MathHelper;
import net.minecraft.world.ChunkCoordIntPair;
import net.minecraft.world.World;

public class CommandLocate extends CommandBase {
   private static final int MAX_DISTANCE = 256;

   public String getCommandName() {
      return "ntmlocate";
   }

   public String getCommandUsage(ICommandSender sender) {
      return String.format(
         Locale.US,
         "%s/%s structure <name> %s- Locates the nearest structure with a given name.",
         EnumChatFormatting.GREEN,
         this.getCommandName(),
         EnumChatFormatting.LIGHT_PURPLE
      );
   }

   public void processCommand(ICommandSender sender, String[] args) {
      if (!(sender instanceof EntityPlayer)) {
         throw new PlayerNotFoundException();
      } else if (args.length == 0) {
         throw new WrongUsageException(this.getCommandUsage(sender), new Object[0]);
      } else {
         if (args[0].equals("structure")) {
            EntityPlayer player = (EntityPlayer)sender;
            SpawnCondition structure = NBTStructure.getStructure(args[1]);
            if (structure == null) {
               ChatComponentTranslation message = new ChatComponentTranslation("commands.locate.no_match", new Object[0]);
               message.getChatStyle().setColor(EnumChatFormatting.RED);
               sender.addChatMessage(message);
               return;
            }

            int chunkX = MathHelper.floor_double(player.posX) / 16;
            int chunkZ = MathHelper.floor_double(player.posZ) / 16;
            ChunkCoordIntPair pos = this.getNearestLocationTo(structure, player.worldObj, chunkX, chunkZ);
            if (pos == null) {
               ChatComponentTranslation message = new ChatComponentTranslation("commands.locate.none_found", new Object[0]);
               message.getChatStyle().setColor(EnumChatFormatting.RED);
               sender.addChatMessage(message);
               return;
            }

            ChatComponentTranslation message = new ChatComponentTranslation(
               "commands.locate.success.coordinates", new Object[]{structure.name, pos.chunkXPos * 16, pos.chunkZPos * 16}
            );
            message.getChatStyle().setColor(EnumChatFormatting.GREEN);
            sender.addChatMessage(message);
         } else {
            if (!args[0].equals("list")) {
               throw new WrongUsageException(this.getCommandUsage(sender), new Object[0]);
            }

            sender.addChatMessage(new ChatComponentText(String.join(", ", NBTStructure.listStructures())));
         }
      }
   }

   private ChunkCoordIntPair getNearestLocationTo(SpawnCondition spawn, World world, int chunkX, int chunkZ) {
      if (HbmWorld.worldGenerator.getStructureAt(world, chunkX, chunkZ) == spawn) {
         return new ChunkCoordIntPair(chunkX, chunkZ);
      } else {
         for (int radius = 1; radius < 256; radius++) {
            for (int x = chunkX - radius; x <= chunkX + radius; x++) {
               if (HbmWorld.worldGenerator.getStructureAt(world, x, chunkZ - radius) == spawn) {
                  return new ChunkCoordIntPair(x, chunkZ - radius);
               }

               if (HbmWorld.worldGenerator.getStructureAt(world, x, chunkZ + radius) == spawn) {
                  return new ChunkCoordIntPair(x, chunkZ + radius);
               }
            }

            for (int z = chunkZ - radius; z <= chunkZ + radius; z++) {
               if (HbmWorld.worldGenerator.getStructureAt(world, chunkX - radius, z) == spawn) {
                  return new ChunkCoordIntPair(chunkX - radius, z);
               }

               if (HbmWorld.worldGenerator.getStructureAt(world, chunkX + radius, z) == spawn) {
                  return new ChunkCoordIntPair(chunkX + radius, z);
               }
            }
         }

         return null;
      }
   }

   public List<String> addTabCompletionOptions(ICommandSender sender, String[] args) {
      if (args.length < 1) {
         return Collections.emptyList();
      } else if (args.length == 1) {
         return getListOfStringsMatchingLastWord(args, new String[]{"structure", "list"});
      } else if (args.length == 2 && args[0].equals("structure")) {
         List<String> structures = NBTStructure.listStructures();
         return getListOfStringsMatchingLastWord(args, structures.toArray(new String[structures.size()]));
      } else {
         return Collections.emptyList();
      }
   }
}

package com.hbm.commands;

import com.hbm.items.ISatChip;
import com.hbm.items.ModItems;
import com.hbm.saveddata.SatelliteSavedData;
import com.hbm.saveddata.satellites.XSatelliteRegistry;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;
import net.minecraft.command.CommandBase;
import net.minecraft.command.ICommandSender;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.ChatStyle;
import net.minecraft.util.EnumChatFormatting;

public class CommandSatellites extends CommandBase {
   public String getCommandName() {
      return "ntmsatellites";
   }

   public String getCommandUsage(ICommandSender iCommandSender) {
      return String.format(
         Locale.US,
         "%s/%s orbit %s- Launch the held satellite.\n%s/%s descend <frequency> %s- Deletes satellite by frequency.\n%s/%s list %s- Lists all active satellites.",
         EnumChatFormatting.GREEN,
         this.getCommandName(),
         EnumChatFormatting.LIGHT_PURPLE,
         EnumChatFormatting.GREEN,
         this.getCommandName(),
         EnumChatFormatting.LIGHT_PURPLE,
         EnumChatFormatting.GREEN,
         this.getCommandName(),
         EnumChatFormatting.LIGHT_PURPLE
      );
   }

   public void processCommand(ICommandSender sender, String[] args) {
      if (!(sender instanceof EntityPlayer)) {
         sender.addChatMessage(
            new ChatComponentTranslation("commands.satellite.should_be_run_as_player", new Object[0])
               .setChatStyle(new ChatStyle().setColor(EnumChatFormatting.RED))
         );
      } else {
         String var3 = args[0];
         switch (var3) {
            case "orbit":
               EntityPlayer player = getCommandSenderAsPlayer(sender);
               if (player.getHeldItem().getItem() instanceof ISatChip && player.getHeldItem().getItem() != ModItems.sat_chip) {
                  XSatelliteRegistry.orbit(
                     player.worldObj, player.getHeldItem(), ISatChip.getFreqS(player.getHeldItem()), player.posX, player.posY, player.posZ
                  );
                  player.getHeldItem().stackSize--;
                  sender.addChatMessage(
                     new ChatComponentTranslation("commands.satellite.satellite_orbited", new Object[0])
                        .setChatStyle(new ChatStyle().setColor(EnumChatFormatting.GREEN))
                  );
               } else {
                  sender.addChatMessage(
                     new ChatComponentTranslation("commands.satellite.not_a_satellite", new Object[0])
                        .setChatStyle(new ChatStyle().setColor(EnumChatFormatting.RED))
                  );
               }
               break;
            case "descend":
               int freq = parseInt(sender, args[1]);
               SatelliteSavedData datax = SatelliteSavedData.getData(sender.getEntityWorld());
               if (datax.sats.containsKey(freq)) {
                  datax.sats.remove(freq);
                  datax.markDirty();
                  sender.addChatMessage(
                     new ChatComponentTranslation("commands.satellite.satellite_descended", new Object[0])
                        .setChatStyle(new ChatStyle().setColor(EnumChatFormatting.GREEN))
                  );
               } else {
                  sender.addChatMessage(
                     new ChatComponentTranslation("commands.satellite.no_satellite", new Object[0])
                        .setChatStyle(new ChatStyle().setColor(EnumChatFormatting.RED))
                  );
               }
               break;
            case "list":
               SatelliteSavedData data = SatelliteSavedData.getData(sender.getEntityWorld());
               if (data.sats.isEmpty()) {
                  ChatComponentTranslation message = new ChatComponentTranslation("commands.satellite.no_active_satellites", new Object[0]);
                  message.getChatStyle().setColor(EnumChatFormatting.RED);
                  sender.addChatMessage(message);
               } else {
                  data.sats.forEach((listFreq, sat) -> {
                     String messageText = listFreq + " - " + sat.getClass().getSimpleName();
                     ChatComponentText messagex = new ChatComponentText(messageText);
                     messagex.getChatStyle().setColor(EnumChatFormatting.GREEN);
                     sender.addChatMessage(messagex);
                  });
               }
         }
      }
   }

   public List addTabCompletionOptions(ICommandSender sender, String[] args) {
      if (!(sender instanceof EntityPlayer)) {
         return Collections.emptyList();
      } else if (args.length < 1) {
         return Collections.emptyList();
      } else if (args.length == 1) {
         return getListOfStringsMatchingLastWord(args, new String[]{"orbit", "descend", "list"});
      } else {
         return args[0].equals("descend")
            ? getListOfStringsFromIterableMatchingLastWord(
               args, SatelliteSavedData.getData(sender.getEntityWorld()).sats.keySet().stream().map(String::valueOf).collect(Collectors.toList())
            )
            : Collections.emptyList();
      }
   }
}

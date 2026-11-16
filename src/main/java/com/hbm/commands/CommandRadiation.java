package com.hbm.commands;

import com.hbm.handler.radiation.ChunkRadiationManager;
import net.minecraft.command.CommandBase;
import net.minecraft.command.ICommandSender;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.EnumChatFormatting;

public class CommandRadiation extends CommandBase {
   public String getCommandName() {
      return "ntmrad";
   }

   public String getCommandUsage(ICommandSender sender) {
      return "/ntmrad <set/clear>";
   }

   public void processCommand(ICommandSender sender, String[] args) {
      if (args.length == 1 && "clear".equals(args[0])) {
         ChunkRadiationManager.proxy.clearSystem(sender.getEntityWorld());
         sender.addChatMessage(new ChatComponentText("Cleared radiation data!"));
      } else if (args.length == 2 && "set".equals(args[0])) {
         float amount = (float)parseDoubleBounded(sender, args[1], 0.0, 100000.0);
         ChunkRadiationManager.proxy
            .setRadiation(
               sender.getEntityWorld(), sender.getPlayerCoordinates().posX, sender.getPlayerCoordinates().posY, sender.getPlayerCoordinates().posZ, amount
            );
         sender.addChatMessage(new ChatComponentText("Radiation set."));
      } else {
         sender.addChatMessage(new ChatComponentText(EnumChatFormatting.RED + this.getCommandUsage(sender)));
      }
   }
}

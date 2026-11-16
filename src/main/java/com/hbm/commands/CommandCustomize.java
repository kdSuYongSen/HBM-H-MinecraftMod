package com.hbm.commands;

import com.hbm.items.ICustomizable;
import net.minecraft.command.CommandBase;
import net.minecraft.command.ICommandSender;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ChatStyle;
import net.minecraft.util.EnumChatFormatting;

public class CommandCustomize extends CommandBase {
   public String getCommandName() {
      return "ntmcustomize";
   }

   public String getCommandUsage(ICommandSender sender) {
      return "/ntmcustomize";
   }

   public int getRequiredPermissionLevel() {
      return 0;
   }

   public boolean canCommandSenderUseCommand(ICommandSender sender) {
      return true;
   }

   public void processCommand(ICommandSender sender, String[] args) {
      if (!(sender instanceof EntityPlayer)) {
         sender.addChatMessage(
            new ChatComponentText("Customization is only available to players!").setChatStyle(new ChatStyle().setColor(EnumChatFormatting.RED))
         );
      } else {
         EntityPlayer player = (EntityPlayer)sender;
         if (player.getHeldItem() != null && player.getHeldItem().getItem() instanceof ICustomizable) {
            ICustomizable item = (ICustomizable)player.getHeldItem().getItem();
            item.customize(player, player.getHeldItem(), args);
         } else {
            sender.addChatMessage(
               new ChatComponentText("You have to hold a customizable item to use this command!")
                  .setChatStyle(new ChatStyle().setColor(EnumChatFormatting.RED))
            );
         }
      }
   }
}

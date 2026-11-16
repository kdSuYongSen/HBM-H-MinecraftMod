package com.hbm.commands;

import com.hbm.config.RunningConfig;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map.Entry;
import java.util.stream.Collectors;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.EnumChatFormatting;

public abstract class CommandReloadConfig extends CommandBase {
   public boolean canCommandSenderUseCommand(ICommandSender sender) {
      return sender instanceof EntityPlayer;
   }

   public abstract void help(ICommandSender var1, String[] var2);

   public abstract HashMap<String, RunningConfig.ConfigWrapper> getConfigMap();

   public abstract void refresh();

   public abstract void reload();

   public abstract String getTitle();

   public void processCommand(ICommandSender sender, String[] args) {
      if (args.length < 1) {
         throw new CommandException(this.getCommandUsage(sender), new Object[0]);
      } else {
         String operator = args[0];
         if ("help".equals(operator)) {
            this.help(sender, args);
         } else if (!"list".equals(operator)) {
            if ("reload".equals(operator)) {
               this.reload();
               sender.addChatMessage(new ChatComponentText(EnumChatFormatting.YELLOW + "Variables loaded from config file."));
            } else if (args.length < 2) {
               throw new CommandException(this.getCommandUsage(sender), new Object[0]);
            } else {
               String key = args[1];
               if ("get".equals(operator)) {
                  RunningConfig.ConfigWrapper wrapper = this.getConfigMap().get(key);
                  if (wrapper == null) {
                     throw new CommandException("Key does not exist.", new Object[0]);
                  } else {
                     sender.addChatMessage(new ChatComponentText(EnumChatFormatting.GOLD + key + ": " + EnumChatFormatting.YELLOW + wrapper.value));
                  }
               } else if (args.length < 3) {
                  throw new CommandException(this.getCommandUsage(sender), new Object[0]);
               } else {
                  String value = args[2];
                  if ("set".equals(operator)) {
                     RunningConfig.ConfigWrapper wrapper = this.getConfigMap().get(key);
                     if (wrapper == null) {
                        throw new CommandException("Key does not exist.", new Object[0]);
                     } else {
                        try {
                           wrapper.update(value);
                           this.refresh();
                           sender.addChatMessage(new ChatComponentText(EnumChatFormatting.YELLOW + "Value updated."));
                        } catch (Exception var8) {
                           throw new CommandException(
                              "Error parsing type for " + wrapper.value.getClass().getSimpleName() + ": " + var8.getLocalizedMessage(), new Object[0]
                           );
                        }
                     }
                  } else {
                     throw new CommandException(this.getCommandUsage(sender), new Object[0]);
                  }
               }
            }
         } else {
            sender.addChatMessage(new ChatComponentText(EnumChatFormatting.RED + this.getTitle()));

            for (Entry<String, RunningConfig.ConfigWrapper> line : this.getConfigMap().entrySet()) {
               sender.addChatMessage(
                  new ChatComponentText("  " + EnumChatFormatting.GOLD + line.getKey() + ": " + EnumChatFormatting.YELLOW + line.getValue().value)
               );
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
         return getListOfStringsMatchingLastWord(args, new String[]{"list", "reload", "get", "set"});
      } else {
         String operator = args[0];
         return args.length != 2 || !"get".equals(operator) && !"set".equals(operator)
            ? Collections.emptyList()
            : getListOfStringsFromIterableMatchingLastWord(args, this.getConfigMap().keySet().stream().map(String::valueOf).collect(Collectors.toList()));
      }
   }
}

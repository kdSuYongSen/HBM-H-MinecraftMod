package com.hbm.commands;

import com.hbm.config.ItemPoolConfigJSON;
import com.hbm.inventory.FluidContainerRegistry;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.recipes.loader.SerializableRecipe;
import com.hbm.util.ChatBuilder;
import com.hbm.util.DamageResistanceHandler;
import com.hbm.world.gen.util.LogicBlockActions;
import com.hbm.world.gen.util.LogicBlockConditions;
import com.hbm.world.gen.util.LogicBlockInteractions;
import net.minecraft.command.CommandBase;
import net.minecraft.command.ICommandSender;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.EnumChatFormatting;

public class CommandReloadRecipes extends CommandBase {
   public String getCommandName() {
      return "ntmreload";
   }

   public String getCommandUsage(ICommandSender sender) {
      return "/ntmreload";
   }

   public void processCommand(ICommandSender sender, String[] args) {
      try {
         FluidContainerRegistry.clearRegistry();
         Fluids.reloadFluids();
         FluidContainerRegistry.register();
         SerializableRecipe.initialize();
         ItemPoolConfigJSON.initialize();
         DamageResistanceHandler.init();
         LogicBlockActions.initialize();
         LogicBlockConditions.initialize();
         LogicBlockInteractions.initialize();
         sender.addChatMessage(new ChatComponentText(EnumChatFormatting.YELLOW + "Reload complete :)"));
      } catch (Exception var4) {
         sender.addChatMessage(ChatBuilder.start("----------------------------------").color(EnumChatFormatting.GRAY).flush());
         sender.addChatMessage(ChatBuilder.start("An error has occoured during loading, consult the log for details.").color(EnumChatFormatting.RED).flush());
         sender.addChatMessage(ChatBuilder.start(var4.getLocalizedMessage()).color(EnumChatFormatting.RED).flush());
         sender.addChatMessage(ChatBuilder.start(var4.getStackTrace()[0].toString()).color(EnumChatFormatting.RED).flush());
         sender.addChatMessage(ChatBuilder.start("----------------------------------").color(EnumChatFormatting.GRAY).flush());
         throw var4;
      }
   }
}

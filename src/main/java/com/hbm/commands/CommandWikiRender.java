package com.hbm.commands;

import com.hbm.inventory.gui.GUIScreenWikiRender;
import com.hbm.items.ModItems;
import com.hbm.items.machine.ItemDepletedFuel;
import com.hbm.items.machine.ItemFluidDuct;
import com.hbm.items.machine.ItemRBMKPellet;
import com.hbm.main.MainRegistry;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.relauncher.FMLLaunchHandler;
import cpw.mods.fml.relauncher.Side;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.command.CommandBase;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.PlayerNotFoundException;
import net.minecraft.command.WrongUsageException;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraftforge.client.ClientCommandHandler;

public class CommandWikiRender extends CommandBase {
   public static void register() {
      if (FMLLaunchHandler.side() == Side.CLIENT) {
         ClientCommandHandler.instance.registerCommand(new CommandWikiRender());
      }
   }

   public String getCommandName() {
      return "ntmwikirender";
   }

   public String getCommandUsage(ICommandSender sender) {
      return String.format(
         Locale.US,
         "%s/%s <type> %s- Render screenshots of a selected item type (e.g ItemGunBaseNT). Intended for developers and wiki editors only.",
         EnumChatFormatting.GREEN,
         this.getCommandName(),
         EnumChatFormatting.LIGHT_PURPLE
      );
   }

   public boolean canCommandSenderUseCommand(ICommandSender sender) {
      return true;
   }

   public void processCommand(ICommandSender sender, String[] args) {
      if (!(sender instanceof EntityPlayer)) {
         throw new PlayerNotFoundException();
      } else if (args.length == 0) {
         throw new WrongUsageException(this.getCommandUsage(sender), new Object[0]);
      } else {
         MainRegistry.logger.info("Taking a screenshot of " + args[0]);
         List<Item> ignoredItems = Arrays.asList(ModItems.achievement_icon, Items.spawn_egg, Item.getItemFromBlock(Blocks.mob_spawner));
         List<Class<? extends Item>> collapsedClasses = Arrays.asList(ItemRBMKPellet.class, ItemDepletedFuel.class, ItemFluidDuct.class);
         String prefix = args[0];
         int slotScale = 16;
         boolean ignoreNonNTM = true;
         List<ItemStack> stacks = new ArrayList<>();

         for (Object reg : Item.itemRegistry) {
            Item item = (Item)reg;
            if ((!ignoreNonNTM || Item.itemRegistry.getNameForObject(item).startsWith("hbm:"))
               && !ignoredItems.contains(item)
               && (
                  item.getClass().getSimpleName().equalsIgnoreCase(args[0])
                     || Block.getBlockFromItem(item) != null && Block.getBlockFromItem(item).getClass().getSimpleName().equalsIgnoreCase(args[0])
               )) {
               if (collapsedClasses.contains(item.getClass())) {
                  stacks.add(new ItemStack(item));
               } else {
                  item.getSubItems(item, null, stacks);
               }
            }
         }

         Minecraft.getMinecraft().thePlayer.closeScreen();
         FMLCommonHandler.instance().showGuiScreen(new GUIScreenWikiRender(stacks.toArray(new ItemStack[0]), prefix, "wiki-block-renders-256", slotScale));
      }
   }
}

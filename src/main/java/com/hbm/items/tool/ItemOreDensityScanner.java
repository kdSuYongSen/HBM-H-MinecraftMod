package com.hbm.items.tool;

import com.hbm.inventory.FluidStack;
import com.hbm.items.special.ItemBedrockOreBase;
import com.hbm.items.special.ItemBedrockOreNew;
import com.hbm.packet.PacketDispatcher;
import com.hbm.packet.toclient.PlayerInformPacket;
import com.hbm.util.ChatBuilder;
import com.hbm.world.feature.BedrockOre;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.world.World;

public class ItemOreDensityScanner extends Item {
   public void onUpdate(ItemStack stack, World world, Entity entity, int i, boolean bool) {
      if (entity instanceof EntityPlayerMP && world.getTotalWorldTime() % 5L == 0L) {
         EntityPlayerMP player = (EntityPlayerMP)entity;
         double totalLevel = 0.0;

         for (ItemBedrockOreNew.BedrockOreType type : ItemBedrockOreNew.BedrockOreType.values()) {
            double level = ItemBedrockOreBase.getOreLevel((int)Math.floor(player.posX), (int)Math.floor(player.posZ), type);
            PacketDispatcher.wrapper
               .sendTo(
                  new PlayerInformPacket(
                     ChatBuilder.startTranslation("item.bedrock_ore.type." + type.suffix + ".name")
                        .next(": " + (int)(level * 100.0) / 100.0 + " (")
                        .nextTranslation(translateDensity(level))
                        .color(getColor(level))
                        .next(")")
                        .color(EnumChatFormatting.RESET)
                        .flush(),
                     777 + type.ordinal(),
                     4000
                  ),
                  player
               );
            totalLevel += level;
         }

         totalLevel /= ItemBedrockOreNew.BedrockOreType.values().length;
         int tier = BedrockOre.getTier(totalLevel);
         FluidStack boreFluid = BedrockOre.getBoreFluid(totalLevel);
         ChatBuilder builder = ChatBuilder.start("Tier " + tier).color(EnumChatFormatting.YELLOW);
         if (boreFluid != null) {
            builder.next(" - " + boreFluid.fill + "mB ").nextTranslation(boreFluid.type.getUnlocalizedName());
         }

         PacketDispatcher.wrapper.sendTo(new PlayerInformPacket(builder.flush(), 777 + ItemBedrockOreNew.BedrockOreType.values().length, 4000), player);
      }
   }

   public static String translateDensity(double density) {
      if (density <= 0.1) {
         return "item.ore_density_scanner.verypoor";
      } else if (density <= 0.35) {
         return "item.ore_density_scanner.poor";
      } else if (density <= 0.75) {
         return "item.ore_density_scanner.low";
      } else if (density >= 1.9) {
         return "item.ore_density_scanner.excellent";
      } else if (density >= 1.65) {
         return "item.ore_density_scanner.veryhigh";
      } else {
         return density >= 1.25 ? "item.ore_density_scanner.high" : "item.ore_density_scanner.moderate";
      }
   }

   public static EnumChatFormatting getColor(double density) {
      if (density <= 0.1) {
         return EnumChatFormatting.DARK_RED;
      } else if (density <= 0.35) {
         return EnumChatFormatting.RED;
      } else if (density <= 0.75) {
         return EnumChatFormatting.GOLD;
      } else if (density > 2.0) {
         return EnumChatFormatting.LIGHT_PURPLE;
      } else if (density >= 1.9) {
         return EnumChatFormatting.AQUA;
      } else if (density >= 1.65) {
         return EnumChatFormatting.BLUE;
      } else {
         return density >= 1.25 ? EnumChatFormatting.GREEN : EnumChatFormatting.YELLOW;
      }
   }
}

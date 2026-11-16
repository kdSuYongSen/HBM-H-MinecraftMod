package com.hbm.items.tool;

import com.hbm.handler.pollution.PollutionHandler;
import com.hbm.packet.PacketDispatcher;
import com.hbm.packet.toclient.PlayerInformPacket;
import com.hbm.util.ChatBuilder;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.world.World;

public class ItemPollutionDetector extends Item {
   public void onUpdate(ItemStack stack, World world, Entity entity, int i, boolean bool) {
      if (entity instanceof EntityPlayerMP && world.getTotalWorldTime() % 10L == 0L) {
         PollutionHandler.PollutionData data = PollutionHandler.getPollutionData(
            world, (int)Math.floor(entity.posX), (int)Math.floor(entity.posY), (int)Math.floor(entity.posZ)
         );
         if (data == null) {
            data = new PollutionHandler.PollutionData();
         }

         float soot = data.pollution[PollutionHandler.PollutionType.SOOT.ordinal()];
         float poison = data.pollution[PollutionHandler.PollutionType.POISON.ordinal()];
         float heavymetal = data.pollution[PollutionHandler.PollutionType.HEAVYMETAL.ordinal()];
         soot = (int)(soot * 100.0F) / 100.0F;
         poison = (int)(poison * 100.0F) / 100.0F;
         heavymetal = (int)(heavymetal * 100.0F) / 100.0F;
         PacketDispatcher.wrapper
            .sendTo(
               new PlayerInformPacket(
                  ChatBuilder.startTranslation("pollution.soot").color(EnumChatFormatting.YELLOW).next(": " + soot).color(EnumChatFormatting.YELLOW).flush(),
                  100,
                  4000
               ),
               (EntityPlayerMP)entity
            );
         PacketDispatcher.wrapper
            .sendTo(
               new PlayerInformPacket(
                  ChatBuilder.startTranslation("pollution.poison")
                     .color(EnumChatFormatting.YELLOW)
                     .next(": " + poison)
                     .color(EnumChatFormatting.YELLOW)
                     .flush(),
                  101,
                  4000
               ),
               (EntityPlayerMP)entity
            );
         PacketDispatcher.wrapper
            .sendTo(
               new PlayerInformPacket(
                  ChatBuilder.startTranslation("pollution.heavymetal")
                     .color(EnumChatFormatting.YELLOW)
                     .next(": " + heavymetal)
                     .color(EnumChatFormatting.YELLOW)
                     .flush(),
                  102,
                  4000
               ),
               (EntityPlayerMP)entity
            );
      }
   }
}

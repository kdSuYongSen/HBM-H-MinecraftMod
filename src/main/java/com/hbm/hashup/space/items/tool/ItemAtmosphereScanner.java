// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/items/tool/ItemAtmosphereScanner.java（1:1，仅重写包名）
package com.hbm.hashup.space.items.tool;

import com.hbm.hashup.space.dim.trait.CBT_Atmosphere;
import com.hbm.hashup.space.handler.atmosphere.ChunkAtmosphereManager;
import com.hbm.packet.PacketDispatcher;
import com.hbm.packet.toclient.PlayerInformPacket;
import com.hbm.hashup.space.util.SpaceMath;
import com.hbm.util.ChatBuilder;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.world.World;

public class ItemAtmosphereScanner extends Item {
   public void onUpdate(ItemStack stack, World world, Entity entity, int slot, boolean inHand) {
      if (entity instanceof EntityPlayerMP && world.getTotalWorldTime() % 5L == 0L) {
         EntityPlayerMP player = (EntityPlayerMP)entity;
         CBT_Atmosphere atmosphere = ChunkAtmosphereManager.proxy.getAtmosphere(entity);
         boolean hasAtmosphere = false;
         if (atmosphere != null) {
            for (int i = 0; i < atmosphere.fluids.size(); i++) {
               CBT_Atmosphere.FluidEntry entry = atmosphere.fluids.get(i);
               if (entry.pressure > 1.0E-4) {
                  String pressure = String.format("%.4f", SpaceMath.roundDecimal(entry.pressure, 4));
                  PacketDispatcher.wrapper
                     .sendTo(
                        new PlayerInformPacket(
                           ChatBuilder.startTranslation(entry.fluid.getUnlocalizedName())
                              .color(EnumChatFormatting.AQUA)
                              .next(": ")
                              .next(pressure + "atm")
                              .color(EnumChatFormatting.RESET)
                              .flush(),
                           969 + i,
                           4000
                        ),
                        player
                     );
                  hasAtmosphere = true;
               }
            }
         }

         if (!hasAtmosphere) {
            PacketDispatcher.wrapper
               .sendTo(new PlayerInformPacket(ChatBuilder.start("NEAR VACUUM").color(EnumChatFormatting.YELLOW).flush(), 969, 4000), player);
         }
      }
   }
}

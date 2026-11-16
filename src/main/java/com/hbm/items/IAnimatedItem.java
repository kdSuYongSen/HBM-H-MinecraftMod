package com.hbm.items;

import com.hbm.packet.PacketDispatcher;
import com.hbm.packet.toclient.HbmAnimationPacket;
import com.hbm.render.anim.BusAnimation;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;

public interface IAnimatedItem<T extends Enum<?>> {
   BusAnimation getAnimation(T var1, ItemStack var2);

   boolean shouldPlayerModelAim(ItemStack var1);

   Class<T> getEnum();

   default void playAnimation(EntityPlayer player, T type) {
      if (player instanceof EntityPlayerMP) {
         PacketDispatcher.wrapper.sendTo(new HbmAnimationPacket(type.ordinal(), 0, 0), (EntityPlayerMP)player);
      }
   }
}

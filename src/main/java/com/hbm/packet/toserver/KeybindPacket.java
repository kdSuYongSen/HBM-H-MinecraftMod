package com.hbm.packet.toserver;

import com.hbm.handler.HbmKeybinds;
import com.hbm.handler.HbmKeybindsServer;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayer;

public class KeybindPacket implements IMessage {
   int key;
   boolean pressed;

   public KeybindPacket() {
   }

   public KeybindPacket(HbmKeybinds.EnumKeybind key, boolean pressed) {
      this.key = key.ordinal();
      this.pressed = pressed;
   }

   public void fromBytes(ByteBuf buf) {
      this.key = buf.readInt();
      this.pressed = buf.readBoolean();
   }

   public void toBytes(ByteBuf buf) {
      buf.writeInt(this.key);
      buf.writeBoolean(this.pressed);
   }

   public static class Handler implements IMessageHandler<KeybindPacket, IMessage> {
      public IMessage onMessage(KeybindPacket m, MessageContext ctx) {
         EntityPlayer p = ctx.getServerHandler().playerEntity;
         HbmKeybindsServer.onPressedServer(p, HbmKeybinds.EnumKeybind.values()[m.key], m.pressed);
         return null;
      }
   }
}

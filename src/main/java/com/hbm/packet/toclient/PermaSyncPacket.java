package com.hbm.packet.toclient;

import com.hbm.packet.PermaSyncHandler;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;

public class PermaSyncPacket implements IMessage {
   EntityPlayerMP player;
   ByteBuf out;

   public PermaSyncPacket() {
   }

   public PermaSyncPacket(EntityPlayerMP player) {
      this.player = player;
   }

   public void toBytes(ByteBuf buf) {
      PermaSyncHandler.writePacket(buf, this.player.worldObj, this.player);
   }

   public void fromBytes(ByteBuf buf) {
      this.out = buf;
   }

   public static class Handler implements IMessageHandler<PermaSyncPacket, IMessage> {
      @SideOnly(Side.CLIENT)
      public IMessage onMessage(PermaSyncPacket m, MessageContext ctx) {
         try {
            EntityPlayer player = Minecraft.getMinecraft().thePlayer;
            if (player != null) {
               PermaSyncHandler.readPacket(m.out, player.worldObj, player);
            }
         } catch (Exception var7) {
         } finally {
            m.out.release();
         }

         return null;
      }
   }
}

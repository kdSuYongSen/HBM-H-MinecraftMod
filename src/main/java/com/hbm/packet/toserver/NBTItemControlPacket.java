package com.hbm.packet.toserver;

import com.hbm.items.IItemControlReceiver;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import java.io.IOException;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.PacketBuffer;

public class NBTItemControlPacket implements IMessage {
   PacketBuffer buffer;

   public NBTItemControlPacket() {
   }

   public NBTItemControlPacket(NBTTagCompound nbt) {
      this.buffer = new PacketBuffer(Unpooled.buffer());

      try {
         this.buffer.writeNBTTagCompoundToBuffer(nbt);
      } catch (IOException var3) {
         var3.printStackTrace();
      }
   }

   public void fromBytes(ByteBuf buf) {
      if (this.buffer == null) {
         this.buffer = new PacketBuffer(Unpooled.buffer());
      }

      this.buffer.writeBytes(buf);
   }

   public void toBytes(ByteBuf buf) {
      if (this.buffer == null) {
         this.buffer = new PacketBuffer(Unpooled.buffer());
      }

      buf.writeBytes(this.buffer);
   }

   public static class Handler implements IMessageHandler<NBTItemControlPacket, IMessage> {
      public IMessage onMessage(NBTItemControlPacket m, MessageContext ctx) {
         EntityPlayer p = ctx.getServerHandler().playerEntity;

         try {
            NBTTagCompound nbt = m.buffer.readNBTTagCompoundFromBuffer();
            if (nbt != null) {
               ItemStack held = p.getHeldItem();
               if (held != null && held.getItem() instanceof IItemControlReceiver) {
                  ((IItemControlReceiver)held.getItem()).receiveControl(p, held, nbt);
               }
            }
         } catch (IOException var9) {
            var9.printStackTrace();
         } finally {
            m.buffer.release();
         }

         return null;
      }
   }
}

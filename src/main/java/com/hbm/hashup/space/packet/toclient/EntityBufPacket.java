// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/packet/toclient/EntityBufPacket.java（1:1，仅重写包名）
package com.hbm.hashup.space.packet.toclient;

import com.hbm.main.MainRegistry;
import com.hbm.packet.threading.PrecompiledPacket;
import com.hbm.tileentity.IBufPacketReceiver;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;

public class EntityBufPacket extends PrecompiledPacket {
   int entityId;
   IBufPacketReceiver rec;
   ByteBuf buf;

   public EntityBufPacket() {
   }

   public EntityBufPacket(int entityId, IBufPacketReceiver rec) {
      this.entityId = entityId;
      this.rec = rec;
   }

   public void fromBytes(ByteBuf buf) {
      this.entityId = buf.readInt();
      this.buf = buf;
   }

   public void toBytes(ByteBuf buf) {
      buf.writeInt(this.entityId);
      this.rec.serialize(buf);
   }

   public static class Handler implements IMessageHandler<EntityBufPacket, IMessage> {
      public IMessage onMessage(EntityBufPacket m, MessageContext ctx) {
         if (Minecraft.getMinecraft().theWorld == null) {
            return null;
         } else {
            Entity entity = Minecraft.getMinecraft().theWorld.getEntityByID(m.entityId);
            if (entity instanceof IBufPacketReceiver) {
               try {
                  ((IBufPacketReceiver)entity).deserialize(m.buf);
               } catch (Exception var8) {
                  MainRegistry.logger
                     .warn(
                        "An EntityByteBuf packet failed to be read and has thrown an error. This normally means that there was a buffer underflow and more data was read than was actually in the packet."
                     );
                  MainRegistry.logger.warn("Entity: {}", new Object[]{entity.getCommandSenderName()});
                  MainRegistry.logger.warn(var8.getMessage());
               } finally {
                  m.buf.release();
               }
            }

            return null;
         }
      }
   }
}

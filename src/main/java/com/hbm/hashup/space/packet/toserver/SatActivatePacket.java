// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/packet/toserver/SatActivatePacket.java（1:1，仅重写包名）
package com.hbm.hashup.space.packet.toserver;

import com.hbm.hashup.space.saveddata.SpaceSatelliteSavedData;
import com.hbm.hashup.space.saveddata.satellites.Satellite;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayer;

public class SatActivatePacket implements IMessage {
   int freq;

   public SatActivatePacket() {
   }

   public SatActivatePacket(int freq) {
      this.freq = freq;
   }

   public void fromBytes(ByteBuf buf) {
      this.freq = buf.readInt();
   }

   public void toBytes(ByteBuf buf) {
      buf.writeInt(this.freq);
   }

   public static class Handler implements IMessageHandler<SatActivatePacket, IMessage> {
      public IMessage onMessage(SatActivatePacket m, MessageContext ctx) {
         EntityPlayer p = ctx.getServerHandler().playerEntity;
         Satellite sat = SpaceSatelliteSavedData.getData(p.worldObj, (int)p.posX, (int)p.posZ).getSatFromFreq(m.freq);
         if (sat != null) {
            sat.onClick(p.worldObj, 0, 0);
         }

         System.out.println("facket");
         return null;
      }
   }
}

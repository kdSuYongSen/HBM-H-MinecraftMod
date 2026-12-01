// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/packet/TransporterLinkerPacket.java（1:1，仅重写包名）
package com.hbm.hashup.space.packet;

import com.hbm.hashup.space.items.tool.ItemTransporterLinker;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.network.PacketBuffer;

public class TransporterLinkerPacket implements IMessage {
   PacketBuffer buffer;

   public TransporterLinkerPacket() {
   }

   public TransporterLinkerPacket(List<ItemTransporterLinker.TransporterInfo> transporters) {
      this.buffer = new PacketBuffer(Unpooled.buffer());
      NBTTagCompound nbt = new NBTTagCompound();
      NBTTagList transporterList = new NBTTagList();

      for (ItemTransporterLinker.TransporterInfo info : transporters) {
         NBTTagCompound tag = new NBTTagCompound();
         info.writeToNBT(tag);
         transporterList.appendTag(tag);
      }

      nbt.setTag("a", transporterList);

      try {
         this.buffer.writeNBTTagCompoundToBuffer(nbt);
      } catch (IOException var7) {
         var7.printStackTrace();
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

   public static class Handler implements IMessageHandler<TransporterLinkerPacket, IMessage> {
      @SideOnly(Side.CLIENT)
      public IMessage onMessage(TransporterLinkerPacket m, MessageContext ctx) {
         Minecraft.getMinecraft();

         try {
            NBTTagCompound nbt = m.buffer.readNBTTagCompoundFromBuffer();
            ItemTransporterLinker.currentTransporters = new ArrayList<>();
            if (nbt != null) {
               NBTTagList transporterList = nbt.getTagList("a", 10);

               for (int i = 0; i < transporterList.tagCount(); i++) {
                  NBTTagCompound tag = transporterList.getCompoundTagAt(i);
                  ItemTransporterLinker.TransporterInfo info = ItemTransporterLinker.TransporterInfo.readFromNBT(tag);
                  ItemTransporterLinker.currentTransporters.add(info);
               }
            }
         } catch (Exception var8) {
         }

         return null;
      }
   }
}

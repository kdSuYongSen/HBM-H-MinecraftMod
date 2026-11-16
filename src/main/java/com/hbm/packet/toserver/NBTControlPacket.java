package com.hbm.packet.toserver;

import com.hbm.interfaces.IControlReceiver;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import java.io.IOException;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.PacketBuffer;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.event.ForgeEventFactory;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent.Action;

public class NBTControlPacket implements IMessage {
   PacketBuffer buffer;
   int x;
   int y;
   int z;

   public NBTControlPacket() {
   }

   public NBTControlPacket(NBTTagCompound nbt, int x, int y, int z) {
      this.buffer = new PacketBuffer(Unpooled.buffer());
      this.x = x;
      this.y = y;
      this.z = z;

      try {
         this.buffer.writeNBTTagCompoundToBuffer(nbt);
      } catch (IOException var6) {
         var6.printStackTrace();
      }
   }

   public void fromBytes(ByteBuf buf) {
      this.x = buf.readInt();
      this.y = buf.readInt();
      this.z = buf.readInt();
      if (this.buffer == null) {
         this.buffer = new PacketBuffer(Unpooled.buffer());
      }

      this.buffer.writeBytes(buf);
   }

   public void toBytes(ByteBuf buf) {
      buf.writeInt(this.x);
      buf.writeInt(this.y);
      buf.writeInt(this.z);
      if (this.buffer == null) {
         this.buffer = new PacketBuffer(Unpooled.buffer());
      }

      buf.writeBytes(this.buffer);
   }

   public static class Handler implements IMessageHandler<NBTControlPacket, IMessage> {
      public IMessage onMessage(NBTControlPacket m, MessageContext ctx) {
         EntityPlayer p = ctx.getServerHandler().playerEntity;
         if (p.worldObj == null) {
            return null;
         } else {
            TileEntity te = p.worldObj.getTileEntity(m.x, m.y, m.z);

            try {
               NBTTagCompound nbt = m.buffer.readNBTTagCompoundFromBuffer();
               if (nbt != null && te instanceof IControlReceiver) {
                  IControlReceiver tile = (IControlReceiver)te;
                  if (tile.hasPermission(p)) {
                     PlayerInteractEvent event = ForgeEventFactory.onPlayerInteract(p, Action.RIGHT_CLICK_BLOCK, m.x, m.y, m.z, 1, p.worldObj);
                     if (!event.isCanceled()) {
                        tile.receiveControl(p, nbt);
                     }
                  }
               }
            } catch (IOException var11) {
               var11.printStackTrace();
            } finally {
               m.buffer.release();
            }

            return null;
         }
      }
   }
}

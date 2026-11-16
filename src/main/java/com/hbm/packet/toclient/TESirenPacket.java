package com.hbm.packet.toclient;

import com.hbm.items.machine.ItemCassette;
import com.hbm.sound.SoundLoopSiren;
import com.hbm.tileentity.machine.TileEntityMachineSiren;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import net.minecraft.client.Minecraft;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;

public class TESirenPacket implements IMessage {
   int x;
   int y;
   int z;
   int id;
   boolean active;

   public TESirenPacket() {
   }

   public TESirenPacket(int x, int y, int z, int id, boolean active) {
      this.x = x;
      this.y = y;
      this.z = z;
      this.id = id;
      this.active = active;
   }

   public void fromBytes(ByteBuf buf) {
      this.x = buf.readInt();
      this.y = buf.readInt();
      this.z = buf.readInt();
      this.id = buf.readInt();
      this.active = buf.readBoolean();
   }

   public void toBytes(ByteBuf buf) {
      buf.writeInt(this.x);
      buf.writeInt(this.y);
      buf.writeInt(this.z);
      buf.writeInt(this.id);
      buf.writeBoolean(this.active);
   }

   public static class Handler implements IMessageHandler<TESirenPacket, IMessage> {
      @SideOnly(Side.CLIENT)
      public IMessage onMessage(TESirenPacket m, MessageContext ctx) {
         TileEntity te = Minecraft.getMinecraft().theWorld.getTileEntity(m.x, m.y, m.z);
         if (te != null && te instanceof TileEntityMachineSiren) {
            SoundLoopSiren sound = null;

            for (int i = 0; i < SoundLoopSiren.list.size(); i++) {
               if (SoundLoopSiren.list.get(i).getTE() == te) {
                  sound = SoundLoopSiren.list.get(i);
               }
            }

            if (m.active) {
               if (sound == null) {
                  if (m.id > 0) {
                     boolean b = ItemCassette.TrackType.getEnum(m.id).getType().name().equals(ItemCassette.SoundType.LOOP.name());
                     SoundLoopSiren s = new SoundLoopSiren(
                        ItemCassette.TrackType.getEnum(m.id).getSoundLocation(), te, ItemCassette.TrackType.getEnum(m.id).getType()
                     );
                     s.setRepeat(b);
                     s.intendedVolume = ItemCassette.TrackType.getEnum(m.id).getVolume();
                     Minecraft.getMinecraft().getSoundHandler().playSound(s);
                  }
               } else {
                  ResourceLocation loc = ItemCassette.TrackType.getEnum(m.id).getSoundLocation();
                  if (loc != null) {
                     String path = loc.getResourceDomain() + ":" + loc.getResourcePath();
                     if (!sound.getPath().equals(path)) {
                        sound.endSound();
                        if (m.id > 0) {
                           Minecraft.getMinecraft()
                              .getSoundHandler()
                              .playSound(
                                 new SoundLoopSiren(ItemCassette.TrackType.getEnum(m.id).getSoundLocation(), te, ItemCassette.TrackType.getEnum(m.id).getType())
                              );
                        }
                     }
                  }

                  sound.intendedVolume = ItemCassette.TrackType.getEnum(m.id).getVolume();
               }
            } else if (sound != null) {
               sound.endSound();
               SoundLoopSiren.list.remove(sound);
            }
         }

         return null;
      }
   }
}

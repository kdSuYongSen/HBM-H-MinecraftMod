package com.hbm.hashup.satellite.net;

import com.hbm.hashup.satellite.SatDataCollector;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.nbt.NBTTagCompound;

/** 客户端 → 服务端：请把 {@code freq} 上那颗卫星的测量结果发过来。 */
public class SatQueryPacket implements IMessage {

    public int freq;

    public SatQueryPacket() {}

    public SatQueryPacket(int freq) {
        this.freq = freq;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        this.freq = buf.readInt();
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(this.freq);
    }

    public static class Handler implements IMessageHandler<SatQueryPacket, IMessage> {

        @Override
        public IMessage onMessage(SatQueryPacket message, MessageContext ctx) {
            EntityPlayerMP player = ctx.getServerHandler().playerEntity;
            if (player == null) {
                return null;
            }
            NBTTagCompound data = SatDataCollector.build(player.worldObj, message.freq, player);
            if (data == null) {
                data = new NBTTagCompound();
                data.setBoolean("missing", true);
            }
            return new SatDataPacket(message.freq, data);
        }
    }
}

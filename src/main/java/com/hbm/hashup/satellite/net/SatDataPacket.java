package com.hbm.hashup.satellite.net;

import com.hbm.hashup.satellite.SatDataCache;

import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import net.minecraft.nbt.NBTTagCompound;

/** 服务端 → 客户端：卫星测量结果（NBT 压缩后整包传）。 */
public class SatDataPacket implements IMessage {

    public int freq;
    public NBTTagCompound data = new NBTTagCompound();

    public SatDataPacket() {}

    public SatDataPacket(int freq, NBTTagCompound data) {
        this.freq = freq;
        this.data = data == null ? new NBTTagCompound() : data;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        this.freq = buf.readInt();
        // FML 的 ByteBufUtils 自带压缩，省得自己拼长度头
        NBTTagCompound tag = ByteBufUtils.readTag(buf);
        this.data = tag == null ? new NBTTagCompound() : tag;
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(this.freq);
        ByteBufUtils.writeTag(buf, this.data);
    }

    public static class Handler implements IMessageHandler<SatDataPacket, IMessage> {

        @Override
        public IMessage onMessage(SatDataPacket message, MessageContext ctx) {
            SatDataCache.put(message.freq, message.data);
            return null;
        }
    }
}

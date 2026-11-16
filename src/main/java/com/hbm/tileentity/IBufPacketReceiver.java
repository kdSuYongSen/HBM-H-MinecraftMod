package com.hbm.tileentity;

import io.netty.buffer.ByteBuf;

public interface IBufPacketReceiver {
   void serialize(ByteBuf var1);

   void deserialize(ByteBuf var1);
}

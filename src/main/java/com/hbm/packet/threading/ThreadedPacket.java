package com.hbm.packet.threading;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;

public abstract class ThreadedPacket implements IMessage {
   ByteBuf compiledBuffer;

   public void compile() {
      if (this.compiledBuffer != null) {
         this.compiledBuffer.release();
      }

      this.compiledBuffer = Unpooled.buffer();
      this.toBytes(this.compiledBuffer);
   }

   public ByteBuf getCompiledBuffer() {
      if (this.compiledBuffer == null || this.compiledBuffer.readableBytes() <= 0) {
         this.compile();
      }

      return this.compiledBuffer;
   }
}

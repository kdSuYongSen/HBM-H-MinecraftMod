// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/dim/trait/CBT_Impact.java（1:1，仅重写包名）
package com.hbm.hashup.space.dim.trait;

import io.netty.buffer.ByteBuf;
import net.minecraft.nbt.NBTTagCompound;

public class CBT_Impact extends CelestialBodyTrait {
   public long time;

   public CBT_Impact() {
   }

   public CBT_Impact(long time) {
      this.time = time;
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      nbt.setLong("time", this.time);
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      this.time = nbt.getLong("time");
   }

   @Override
   public void writeToBytes(ByteBuf buf) {
      buf.writeLong(this.time);
   }

   @Override
   public void readFromBytes(ByteBuf buf) {
      this.time = buf.readLong();
   }
}

// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/dim/trait/CBT_Temperature.java（1:1，仅重写包名）
package com.hbm.hashup.space.dim.trait;

import io.netty.buffer.ByteBuf;
import net.minecraft.nbt.NBTTagCompound;

public class CBT_Temperature extends CelestialBodyTrait {
   public float degrees;

   public CBT_Temperature() {
      this.degrees = 20.0F;
   }

   public CBT_Temperature(float degrees) {
      this.degrees = degrees;
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      nbt.setFloat("c", this.degrees);
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      this.degrees = nbt.getFloat("c");
   }

   @Override
   public void writeToBytes(ByteBuf buf) {
      buf.writeFloat(this.degrees);
   }

   @Override
   public void readFromBytes(ByteBuf buf) {
      this.degrees = buf.readFloat();
   }
}

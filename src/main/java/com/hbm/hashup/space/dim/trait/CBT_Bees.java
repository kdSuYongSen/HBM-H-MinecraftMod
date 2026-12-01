// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/dim/trait/CBT_Bees.java（1:1，仅重写包名）
package com.hbm.hashup.space.dim.trait;

import io.netty.buffer.ByteBuf;
import net.minecraft.nbt.NBTTagCompound;

public class CBT_Bees extends CelestialBodyTrait {
   public float bees;

   public CBT_Bees() {
   }

   public CBT_Bees(float bees) {
      this.bees = bees;
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      nbt.setFloat("bees", this.bees);
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      this.bees = nbt.getFloat("bees");
   }

   @Override
   public void writeToBytes(ByteBuf buf) {
      buf.writeFloat(this.bees);
   }

   @Override
   public void readFromBytes(ByteBuf buf) {
      this.bees = buf.readFloat();
   }
}

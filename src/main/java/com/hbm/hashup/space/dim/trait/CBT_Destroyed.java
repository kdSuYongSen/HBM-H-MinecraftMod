// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/dim/trait/CBT_Destroyed.java（1:1，仅重写包名）
package com.hbm.hashup.space.dim.trait;

import com.hbm.hashup.space.dim.CelestialBody;
import io.netty.buffer.ByteBuf;
import net.minecraft.nbt.NBTTagCompound;

public class CBT_Destroyed extends CelestialBodyTrait {
   public float destProgress;

   public CBT_Destroyed() {
   }

   public CBT_Destroyed(float destProgress) {
      this.destProgress = destProgress;
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      nbt.setFloat("destProgress", this.destProgress);
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      this.destProgress = nbt.getFloat("destProgress");
   }

   @Override
   public void writeToBytes(ByteBuf buf) {
   }

   @Override
   public void readFromBytes(ByteBuf buf) {
   }

   @Override
   public void update(boolean isRemote, CelestialBody body) {
      if (isRemote) {
         this.destProgress = Math.min(201.0F, this.destProgress + 0.0025F * (201.0F - this.destProgress) * 0.15F);
         if (this.destProgress >= 200.0F) {
            this.destProgress = 0.0F;
         }
      }
   }
}

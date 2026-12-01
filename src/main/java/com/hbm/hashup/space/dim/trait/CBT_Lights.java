// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/dim/trait/CBT_Lights.java（1:1，仅重写包名）
package com.hbm.hashup.space.dim.trait;

import io.netty.buffer.ByteBuf;
import net.minecraft.block.Block;
import net.minecraft.nbt.NBTTagCompound;

public class CBT_Lights extends CelestialBodyTrait {
   public int lights;
   public boolean isCivilized;

   public CBT_Lights() {
   }

   public CBT_Lights(int light) {
      this.lights = light;
   }

   public int getIntensity() {
      if (this.lights > 10000) {
         return 3;
      } else if (this.lights > 2000) {
         return 2;
      } else {
         return this.lights > 400 ? 1 : 0;
      }
   }

   public void addLight(Block block, int x, int y, int z) {
      this.lights = this.lights + block.getLightValue();
   }

   public void removeLight(Block block, int x, int y, int z) {
      this.lights = this.lights - block.getLightValue();
      if (this.lights < 0) {
         this.lights = 0;
      }
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      nbt.setInteger("lights", this.lights);
      nbt.setBoolean("isCiv", this.isCivilized);
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      this.lights = nbt.getInteger("lights");
      this.isCivilized = nbt.getBoolean("isCiv");
   }

   @Override
   public void writeToBytes(ByteBuf buf) {
      buf.writeInt(this.lights);
      buf.writeBoolean(this.isCivilized);
   }

   @Override
   public void readFromBytes(ByteBuf buf) {
      this.lights = buf.readInt();
      this.isCivilized = buf.readBoolean();
   }
}

// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/dim/trait/CBT_Water.java（1:1，仅重写包名）
package com.hbm.hashup.space.dim.trait;

import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.Fluids;
import io.netty.buffer.ByteBuf;
import net.minecraft.nbt.NBTTagCompound;

public class CBT_Water extends CelestialBodyTrait {
   public FluidType fluid;

   public CBT_Water() {
      this.fluid = Fluids.WATER;
   }

   public CBT_Water(FluidType fluid) {
      this.fluid = fluid;
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      nbt.setInteger("fluid", this.fluid.getID());
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      this.fluid = Fluids.fromID(nbt.getInteger("fluid"));
      if (this.fluid == Fluids.NONE) {
         this.fluid = Fluids.WATER;
      }
   }

   @Override
   public void writeToBytes(ByteBuf buf) {
      buf.writeInt(this.fluid.getID());
   }

   @Override
   public void readFromBytes(ByteBuf buf) {
      this.fluid = Fluids.fromID(buf.readInt());
   }
}

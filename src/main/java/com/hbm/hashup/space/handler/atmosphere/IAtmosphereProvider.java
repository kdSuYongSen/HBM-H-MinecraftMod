// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/handler/atmosphere/IAtmosphereProvider.java（1:1，仅重写包名）
package com.hbm.hashup.space.handler.atmosphere;

import com.hbm.hashup.space.handler.SpaceThreeInts;
import com.hbm.inventory.fluid.FluidType;
import net.minecraft.world.World;

public interface IAtmosphereProvider {
   World getWorld();

   int getMaxBlobRadius();

   SpaceThreeInts getRootPosition();

   FluidType getFluidType();

   double getFluidPressure();

   void consume(int var1);

   void produce(int var1);

   void onBlobCreated(AtmosphereBlob var1);
}

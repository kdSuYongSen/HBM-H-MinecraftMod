// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/tileentity/IDysonConverter.java（1:1，仅重写包名）
package com.hbm.hashup.space.tileentity;

public interface IDysonConverter {
   boolean provideEnergy(int var1, int var2, int var3, long var4);

   long maximumEnergy();
}

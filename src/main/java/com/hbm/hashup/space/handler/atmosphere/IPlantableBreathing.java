// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/handler/atmosphere/IPlantableBreathing.java（1:1，仅重写包名）
package com.hbm.hashup.space.handler.atmosphere;

import com.hbm.hashup.space.dim.trait.CBT_Atmosphere;
import net.minecraftforge.common.IPlantable;

public interface IPlantableBreathing extends IPlantable {
   boolean canBreathe(CBT_Atmosphere var1);
}

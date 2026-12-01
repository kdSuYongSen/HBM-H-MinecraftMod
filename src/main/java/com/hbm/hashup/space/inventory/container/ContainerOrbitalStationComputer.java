// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/inventory/container/ContainerOrbitalStationComputer.java（1:1，仅重写包名）
package com.hbm.hashup.space.inventory.container;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;

public class ContainerOrbitalStationComputer extends Container {
   public boolean canInteractWith(EntityPlayer player) {
      return true;
   }
}

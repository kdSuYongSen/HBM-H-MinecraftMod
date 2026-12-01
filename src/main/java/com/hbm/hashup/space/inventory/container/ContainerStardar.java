// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/inventory/container/ContainerStardar.java（1:1，仅重写包名）
package com.hbm.hashup.space.inventory.container;

import com.hbm.hashup.space.tileentity.machine.TileEntityMachineStardar;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Slot;
import com.hbm.inventory.container.ContainerBase;

public class ContainerStardar extends ContainerBase {
   public ContainerStardar(InventoryPlayer player, TileEntityMachineStardar stardar) {
      super(player, stardar);
      this.addSlotToContainer(new Slot(stardar, 0, 150, 124));
      this.playerInv(player, 8, 174, 232);
   }
}

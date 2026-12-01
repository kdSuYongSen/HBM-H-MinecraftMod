// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/inventory/container/ContainerDriveProcessor.java（1:1，仅重写包名）
package com.hbm.hashup.space.inventory.container;

import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.Slot;
import com.hbm.inventory.container.ContainerBase;

public class ContainerDriveProcessor extends ContainerBase {
   public ContainerDriveProcessor(InventoryPlayer invPlayer, IInventory machine) {
      super(invPlayer, machine);
      this.addSlotToContainer(new Slot(machine, 0, 30, 18));
      this.addSlotToContainer(new Slot(machine, 1, 50, 38));
      this.addSlotToContainer(new Slot(machine, 2, 81, 24));
      this.addSlotToContainer(new Slot(machine, 3, 134, 72));
      this.playerInv(invPlayer, 8, 125, 183);
   }
}

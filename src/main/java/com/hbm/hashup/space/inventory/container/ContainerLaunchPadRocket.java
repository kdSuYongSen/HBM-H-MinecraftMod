// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/inventory/container/ContainerLaunchPadRocket.java（1:1，仅重写包名）
package com.hbm.hashup.space.inventory.container;

import com.hbm.inventory.SlotNonRetarded;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.ISidedInventory;
import net.minecraft.inventory.Slot;
import com.hbm.inventory.container.ContainerBase;

public class ContainerLaunchPadRocket extends ContainerBase {
   public ContainerLaunchPadRocket(InventoryPlayer invPlayer, ISidedInventory machine) {
      super(invPlayer, machine);
      this.addSlotToContainer(new SlotNonRetarded(machine, 0, 37, 21));
      this.addSlotToContainer(new SlotNonRetarded(machine, 1, 37, 39));
      this.addSlotToContainer(new SlotNonRetarded(machine, 2, 167, 90));
      this.addSlotToContainer(new Slot(machine, 3, 77, 21));
      this.addSlotToContainer(new Slot(machine, 4, 77, 39));
      this.addSlots(invPlayer, 9, 14, 154, 3, 9);
      this.addSlots(invPlayer, 0, 14, 212, 1, 9);
   }
}

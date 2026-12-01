// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/inventory/container/ContainerHydroponic.java（1:1，仅重写包名）
package com.hbm.hashup.space.inventory.container;

import com.hbm.inventory.SlotTakeOnly;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.Slot;
import com.hbm.inventory.container.ContainerBase;

public class ContainerHydroponic extends ContainerBase {
   public ContainerHydroponic(InventoryPlayer invPlayer, IInventory inv) {
      super(invPlayer, inv);
      this.addSlotToContainer(new Slot(inv, 0, 67, 18));
      this.addSlotToContainer(new Slot(inv, 1, 67, 54));
      this.addSlotToContainer(new Slot(inv, 2, 147, 54));

      for (int i = 0; i < 3; i++) {
         this.addSlotToContainer(new SlotTakeOnly(inv, i + 3, 111, 18 + i * 18));
      }

      this.playerInv(invPlayer, 8, 104, 162);
   }
}

// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/inventory/container/ContainerCrateTemplate.java（1:1，仅重写包名）
package com.hbm.hashup.space.inventory.container;

import invtweaks.api.container.ChestContainer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.Slot;
import com.hbm.inventory.container.ContainerCrateBase;

@ChestContainer(
   rowSize = 9,
   isLargeChest = false
)
public class ContainerCrateTemplate extends ContainerCrateBase {
   public ContainerCrateTemplate(InventoryPlayer invPlayer, IInventory tedf) {
      super(invPlayer, tedf);

      for (int i = 0; i < 3; i++) {
         for (int j = 0; j < 9; j++) {
            this.addSlotToContainer(new Slot(tedf, j + i * 9, 8 + j * 18, 18 + i * 18));
         }
      }

      this.playerInv(invPlayer, 8, 86, 144);
   }
}

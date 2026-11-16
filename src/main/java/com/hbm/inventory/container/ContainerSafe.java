package com.hbm.inventory.container;

import invtweaks.api.container.ChestContainer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.Slot;

@ChestContainer(
   rowSize = 5,
   isLargeChest = false
)
public class ContainerSafe extends ContainerCrateBase {
   public ContainerSafe(InventoryPlayer invPlayer, IInventory te) {
      super(invPlayer, te);

      for (int i = 0; i < 3; i++) {
         for (int j = 0; j < 5; j++) {
            this.addSlotToContainer(new Slot(te, j + i * 5, 8 + j * 18 + 36, 18 + i * 18));
         }
      }

      this.playerInv(invPlayer, 8, 86, 144);
   }
}

package com.hbm.inventory.container;

import com.hbm.inventory.SlotNonRetarded;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.IInventory;

public class ContainerLaunchpadLambda extends ContainerBase {
   public ContainerLaunchpadLambda(InventoryPlayer invPlayer, IInventory tedf) {
      super(invPlayer, tedf);
      this.addSlotToContainer(new SlotNonRetarded(tedf, 0, 35, 17));
      this.addSlotToContainer(new SlotNonRetarded(tedf, 1, 53, 17));
      this.addSlotToContainer(new SlotNonRetarded(tedf, 2, 107, 80));
      this.addSlotToContainer(new SlotNonRetarded(tedf, 3, 107, 98));
      this.addSlotToContainer(new SlotNonRetarded(tedf, 4, 125, 80));
      this.addSlotToContainer(new SlotNonRetarded(tedf, 5, 125, 98));
      this.addSlotToContainer(new SlotNonRetarded(tedf, 6, 89, 80));
      this.playerInv(invPlayer, 144);
   }
}

// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/inventory/container/ContainerMachineBattery.java（1:1，仅重写包名）
package com.hbm.hashup.space.inventory.container;

import com.hbm.hashup.space.tileentity.machine.storage.SpaceTileEntityMachineBattery;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.ICrafting;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

public class SpaceContainerMachineBattery extends Container {
   private SpaceTileEntityMachineBattery diFurnace;

   public SpaceContainerMachineBattery(InventoryPlayer invPlayer, SpaceTileEntityMachineBattery tedf) {
      this.diFurnace = tedf;
      this.addSlotToContainer(new Slot(tedf, 0, 26, 17));
      this.addSlotToContainer(new Slot(tedf, 1, 26, 53));

      for (int i = 0; i < 3; i++) {
         for (int j = 0; j < 9; j++) {
            this.addSlotToContainer(new Slot(invPlayer, j + i * 9 + 9, 8 + j * 18, 84 + i * 18));
         }
      }

      for (int i = 0; i < 9; i++) {
         this.addSlotToContainer(new Slot(invPlayer, i, 8 + i * 18, 142));
      }
   }

   public void addCraftingToCrafters(ICrafting crafting) {
      super.addCraftingToCrafters(crafting);
   }

   public ItemStack transferStackInSlot(EntityPlayer p_82846_1_, int par2) {
      ItemStack var3 = null;
      Slot var4 = (Slot)this.inventorySlots.get(par2);
      if (var4 != null && var4.getHasStack()) {
         ItemStack var5 = var4.getStack();
         var3 = var5.copy();
         if (par2 <= 1) {
            if (!this.mergeItemStack(var5, 2, this.inventorySlots.size(), true)) {
               return null;
            }
         } else if (!this.mergeItemStack(var5, 0, 2, false)) {
            return null;
         }

         if (var5.stackSize == 0) {
            var4.putStack((ItemStack)null);
         } else {
            var4.onSlotChanged();
         }
      }

      return var3;
   }

   public boolean canInteractWith(EntityPlayer player) {
      return this.diFurnace.isUseableByPlayer(player);
   }
}

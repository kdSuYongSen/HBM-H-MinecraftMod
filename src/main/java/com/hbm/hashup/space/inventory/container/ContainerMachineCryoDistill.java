// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/inventory/container/ContainerMachineCryoDistill.java（1:1，仅重写包名）
package com.hbm.hashup.space.inventory.container;

import api.hbm.energymk2.IBatteryItem;
import com.hbm.inventory.SlotTakeOnly;
import com.hbm.items.machine.IItemFluidIdentifier;
import com.hbm.hashup.space.tileentity.machine.TileEntityMachineCryoDistill;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.ICrafting;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

public class ContainerMachineCryoDistill extends Container {
   private TileEntityMachineCryoDistill cryo;

   public ContainerMachineCryoDistill(InventoryPlayer invPlayer, TileEntityMachineCryoDistill tedf) {
      this.cryo = tedf;
      this.addSlotToContainer(new Slot(tedf, 0, 26, 90));
      this.addSlotToContainer(new Slot(tedf, 1, 80, 90));
      this.addSlotToContainer(new SlotTakeOnly(tedf, 2, 80, 108));
      this.addSlotToContainer(new Slot(tedf, 3, 98, 90));
      this.addSlotToContainer(new SlotTakeOnly(tedf, 4, 98, 108));
      this.addSlotToContainer(new Slot(tedf, 5, 116, 90));
      this.addSlotToContainer(new SlotTakeOnly(tedf, 6, 116, 108));
      this.addSlotToContainer(new Slot(tedf, 7, 26, 108));
      this.addSlotToContainer(new Slot(tedf, 8, 134, 90));
      this.addSlotToContainer(new SlotTakeOnly(tedf, 9, 134, 108));

      for (int i = 0; i < 3; i++) {
         for (int j = 0; j < 9; j++) {
            this.addSlotToContainer(new Slot(invPlayer, j + i * 9 + 9, 8 + j * 18, 156 + i * 18));
         }
      }

      for (int i = 0; i < 9; i++) {
         this.addSlotToContainer(new Slot(invPlayer, i, 8 + i * 18, 214));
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
         if (par2 <= 9) {
            if (!this.mergeItemStack(var5, 8, this.inventorySlots.size(), true)) {
               return null;
            }
         } else if (var3.getItem() instanceof IBatteryItem) {
            if (!this.mergeItemStack(var5, 0, 1, false)) {
               return null;
            }
         } else if (var3.getItem() instanceof IItemFluidIdentifier) {
            if (!this.mergeItemStack(var5, 11, 12, false)) {
               return null;
            }
         } else if (!this.mergeItemStack(var5, 1, 2, false)
            && !this.mergeItemStack(var5, 3, 4, false)
            && !this.mergeItemStack(var5, 5, 6, false)
            && !this.mergeItemStack(var5, 7, 8, false)
            && !this.mergeItemStack(var5, 9, 10, false)) {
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
      return this.cryo.isUseableByPlayer(player);
   }
}

package com.hbm.inventory.container;

import com.hbm.inventory.SlotCraftingOutput;
import com.hbm.inventory.recipes.AmmoPressRecipes;
import com.hbm.tileentity.machine.TileEntityMachineAmmoPress;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

public class ContainerMachineAmmoPress extends Container {
   private TileEntityMachineAmmoPress press;

   public ContainerMachineAmmoPress(InventoryPlayer playerInv, TileEntityMachineAmmoPress tile) {
      this.press = tile;

      for (int i = 0; i < 3; i++) {
         for (int j = 0; j < 3; j++) {
            this.addSlotToContainer(new Slot(tile, i * 3 + j, 116 + j * 18, 18 + i * 18));
         }
      }

      this.addSlotToContainer(new SlotCraftingOutput(playerInv.player, tile, 9, 134, 72));

      for (int i = 0; i < 3; i++) {
         for (int j = 0; j < 9; j++) {
            this.addSlotToContainer(new Slot(playerInv, j + i * 9 + 9, 8 + j * 18, 118 + i * 18));
         }
      }

      for (int i = 0; i < 9; i++) {
         this.addSlotToContainer(new Slot(playerInv, i, 8 + i * 18, 176));
      }
   }

   public ItemStack transferStackInSlot(EntityPlayer player, int index) {
      ItemStack rStack = null;
      Slot slot = (Slot)this.inventorySlots.get(index);
      if (slot != null && slot.getHasStack()) {
         ItemStack stack = slot.getStack();
         rStack = stack.copy();
         if (index > 9) {
            if (this.press.selectedRecipe >= 0 && this.press.selectedRecipe < AmmoPressRecipes.recipes.size()) {
               AmmoPressRecipes.AmmoPressRecipe recipe = AmmoPressRecipes.recipes.get(this.press.selectedRecipe);

               for (int i = 0; i < 9; i++) {
                  if (recipe.input[i] != null && recipe.input[i].matchesRecipe(stack, true) && !this.mergeItemStack(stack, i, i + 1, false)) {
                     return null;
                  }
               }

               return null;
            }

            return null;
         }

         if (!this.mergeItemStack(stack, 10, this.inventorySlots.size(), true)) {
            return null;
         }

         if (stack.stackSize == 0) {
            slot.putStack((ItemStack)null);
         } else {
            slot.onSlotChanged();
         }
      }

      return rStack;
   }

   public boolean canInteractWith(EntityPlayer player) {
      return this.press.isUseableByPlayer(player);
   }
}

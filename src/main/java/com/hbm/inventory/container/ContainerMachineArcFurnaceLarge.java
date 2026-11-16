package com.hbm.inventory.container;

import api.hbm.energymk2.IBatteryItem;
import com.hbm.inventory.SlotNonRetarded;
import com.hbm.inventory.recipes.ArcFurnaceRecipes;
import com.hbm.items.ModItems;
import com.hbm.items.machine.ItemMachineUpgrade;
import com.hbm.tileentity.machine.TileEntityMachineArcFurnaceLarge;
import com.hbm.util.InventoryUtil;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

public class ContainerMachineArcFurnaceLarge extends Container {
   private TileEntityMachineArcFurnaceLarge furnace;

   public ContainerMachineArcFurnaceLarge(InventoryPlayer playerInv, TileEntityMachineArcFurnaceLarge tile) {
      this.furnace = tile;

      for (int i = 0; i < 3; i++) {
         this.addSlotToContainer(new SlotNonRetarded(tile, i, 62 + i * 18, 22));
      }

      this.addSlotToContainer(new Slot(tile, 3, 8, 108));
      this.addSlotToContainer(new Slot(tile, 4, 152, 108));

      for (int i = 0; i < 4; i++) {
         for (int j = 0; j < 5; j++) {
            this.addSlotToContainer(new ContainerMachineArcFurnaceLarge.SlotArcFurnace(tile, 5 + j + i * 5, 44 + j * 18, 54 + i * 18));
         }
      }

      for (int i = 0; i < 5; i++) {
         this.addSlotToContainer(new SlotNonRetarded(tile, i + 25, 44 + i * 18, 129));
      }

      for (int i = 0; i < 3; i++) {
         for (int j = 0; j < 9; j++) {
            this.addSlotToContainer(new Slot(playerInv, j + i * 9 + 9, 8 + j * 18, 174 + i * 18));
         }
      }

      for (int i = 0; i < 9; i++) {
         this.addSlotToContainer(new Slot(playerInv, i, 8 + i * 18, 232));
      }
   }

   public ItemStack transferStackInSlot(EntityPlayer player, int index) {
      ItemStack rStack = null;
      Slot slot = (Slot)this.inventorySlots.get(index);
      if (slot != null && slot.getHasStack()) {
         ItemStack stack = slot.getStack();
         rStack = stack.copy();
         if (index <= 29) {
            if (!this.mergeItemStack(stack, 30, this.inventorySlots.size(), true)) {
               return null;
            }
         } else if (!(rStack.getItem() instanceof IBatteryItem) && rStack.getItem() != ModItems.battery_creative) {
            if (rStack.getItem() == ModItems.arc_electrode) {
               if (!InventoryUtil.mergeItemStack(this.inventorySlots, stack, 0, 3, false)) {
                  return null;
               }
            } else if (rStack.getItem() instanceof ItemMachineUpgrade) {
               if (!InventoryUtil.mergeItemStack(this.inventorySlots, stack, 4, 5, false)) {
                  return null;
               }
            } else if (!InventoryUtil.mergeItemStack(this.inventorySlots, stack, 25, 30, false)) {
               return null;
            }
         } else if (!InventoryUtil.mergeItemStack(this.inventorySlots, stack, 3, 4, false)) {
            return null;
         }

         if (stack != null && stack.stackSize != 0) {
            slot.onSlotChanged();
         } else {
            slot.putStack((ItemStack)null);
         }
      }

      return rStack;
   }

   public boolean canInteractWith(EntityPlayer player) {
      return this.furnace.isUseableByPlayer(player);
   }

   public static class SlotArcFurnace extends SlotNonRetarded {
      public SlotArcFurnace(IInventory inventory, int id, int x, int y) {
         super(inventory, id, x, y);
      }

      @Override
      public boolean isItemValid(ItemStack stack) {
         TileEntityMachineArcFurnaceLarge furnace = (TileEntityMachineArcFurnaceLarge)this.inventory;
         if (furnace.liquidMode) {
            return true;
         } else {
            ArcFurnaceRecipes.ArcFurnaceRecipe recipe = ArcFurnaceRecipes.getOutput(stack, furnace.liquidMode);
            return recipe != null && recipe.solidOutput != null
               ? recipe.solidOutput.stackSize * stack.stackSize <= recipe.solidOutput.getMaxStackSize() && stack.stackSize <= furnace.getMaxInputSize()
               : false;
         }
      }

      @Override
      public int getSlotStackLimit() {
         TileEntityMachineArcFurnaceLarge furnace = (TileEntityMachineArcFurnaceLarge)this.inventory;
         return this.getHasStack() ? furnace.getMaxInputSize() : 1;
      }
   }
}

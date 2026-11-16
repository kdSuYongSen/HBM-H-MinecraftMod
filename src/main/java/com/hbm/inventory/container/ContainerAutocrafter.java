package com.hbm.inventory.container;

import api.hbm.energymk2.IBatteryItem;
import com.hbm.inventory.SlotPattern;
import com.hbm.items.ModItems;
import com.hbm.tileentity.machine.TileEntityMachineAutocrafter;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

public class ContainerAutocrafter extends ContainerBase {
   private TileEntityMachineAutocrafter autocrafter;

   public ContainerAutocrafter(InventoryPlayer invPlayer, TileEntityMachineAutocrafter tedf) {
      super(invPlayer, tedf);
      this.autocrafter = tedf;

      for (int i = 0; i < 3; i++) {
         for (int j = 0; j < 3; j++) {
            this.addSlotToContainer(new SlotPattern(tedf, j + i * 3, 44 + j * 18, 22 + i * 18));
         }
      }

      this.addSlotToContainer(new SlotPattern(tedf, 9, 116, 40).allowStackSize());
      this.addSlots(tedf, 10, 44, 86, 3, 3);
      this.addSlotToContainer(new Slot(tedf, 19, 116, 104));
      this.addSlotToContainer(new Slot(tedf, 20, 17, 99));
      this.playerInv(invPlayer, 8, 158, 216);
   }

   public ItemStack slotClick(int index, int button, int mode, EntityPlayer player) {
      if (index >= 0 && index <= 9) {
         Slot slot = this.getSlot(index);
         ItemStack ret = null;
         ItemStack held = player.inventory.getItemStack();
         if (slot.getHasStack()) {
            ret = slot.getStack().copy();
         }

         if (index == 9) {
            if (button == 1 && mode == 0 && slot.getHasStack()) {
               this.autocrafter.nextTemplate();
               this.detectAndSendChanges();
            }

            return ret;
         } else if (button == 1 && mode == 0 && slot.getHasStack()) {
            this.autocrafter.nextMode(index);
            return ret;
         } else {
            slot.putStack(held);
            this.autocrafter.matcher.initPatternSmart(this.autocrafter.getWorldObj(), slot.getStack(), index);
            this.autocrafter.updateTemplateGrid();
            return ret;
         }
      } else {
         return super.slotClick(index, button, mode, player);
      }
   }

   @Override
   public ItemStack transferStackInSlot(EntityPlayer player, int index) {
      ItemStack rStack = null;
      Slot slot = (Slot)this.inventorySlots.get(index);
      if (slot != null && slot.getHasStack()) {
         ItemStack stack = slot.getStack();
         rStack = stack.copy();
         if (index <= 20 && index >= 10) {
            if (!this.mergeItemStack(stack, 21, this.inventorySlots.size(), true)) {
               return null;
            }
         } else if (index > 20) {
            if (!(rStack.getItem() instanceof IBatteryItem) && rStack.getItem() != ModItems.battery_creative) {
               return null;
            }

            if (!this.mergeItemStack(stack, 20, 21, false)) {
               return null;
            }
         }

         if (stack.stackSize == 0) {
            slot.putStack((ItemStack)null);
         } else {
            slot.onSlotChanged();
         }
      }

      return rStack;
   }
}

package com.hbm.inventory.container;

import com.hbm.inventory.SlotPattern;
import com.hbm.tileentity.network.TileEntityRadioTorchCounter;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

public class ContainerCounterTorch extends ContainerBase {
   protected TileEntityRadioTorchCounter radio;

   public ContainerCounterTorch(InventoryPlayer invPlayer, TileEntityRadioTorchCounter radio) {
      super(invPlayer, radio);
      this.radio = radio;

      for (int i = 0; i < 3; i++) {
         this.addSlotToContainer(new SlotPattern(radio, i, 138, 18 + 44 * i));
      }

      this.playerInv(invPlayer, 12, 156, 214);
   }

   @Override
   public ItemStack transferStackInSlot(EntityPlayer player, int slot) {
      return null;
   }

   public ItemStack slotClick(int index, int button, int mode, EntityPlayer player) {
      if (index >= 0 && index <= 2) {
         Slot slot = this.getSlot(index);
         ItemStack ret = null;
         ItemStack held = player.inventory.getItemStack();
         if (slot.getHasStack()) {
            ret = slot.getStack().copy();
         }

         if (button == 1 && mode == 0 && slot.getHasStack()) {
            this.radio.nextMode(index);
            return ret;
         } else {
            slot.putStack(held);
            this.radio.matcher.initPatternStandard(this.radio.getWorldObj(), slot.getStack(), index);
            return ret;
         }
      } else {
         return super.slotClick(index, button, mode, player);
      }
   }
}

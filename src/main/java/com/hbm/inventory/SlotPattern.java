package com.hbm.inventory;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

public class SlotPattern extends Slot {
   protected boolean canHover = true;
   protected boolean allowStackSize = false;

   public SlotPattern(IInventory inv, int index, int x, int y) {
      super(inv, index, x, y);
   }

   public SlotPattern allowStackSize() {
      this.allowStackSize = true;
      return this;
   }

   public boolean canTakeStack(EntityPlayer player) {
      return false;
   }

   public int getSlotStackLimit() {
      return this.allowStackSize ? 64 : 1;
   }

   public void putStack(ItemStack stack) {
      if (stack != null) {
         stack = stack.copy();
         if (!this.allowStackSize) {
            stack.stackSize = 1;
         }
      }

      super.putStack(stack);
   }

   public SlotPattern disableHover() {
      this.canHover = false;
      return this;
   }

   @SideOnly(Side.CLIENT)
   public boolean func_111238_b() {
      return this.canHover;
   }
}

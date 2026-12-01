// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/inventory/SlotLayer.java（1:1，仅重写包名）
package com.hbm.hashup.space.inventory;

import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

public class SlotLayer extends Slot {
   private int originalYPosition;
   private int layer;
   private boolean isVisible = true;

   public SlotLayer(IInventory inventory, int id, int x, int y, int layer) {
      super(inventory, id, x, y);
      this.layer = layer;
      this.originalYPosition = y;
      if (layer != 0) {
         this.hide();
      }
   }

   public boolean isVisible() {
      return this.isVisible;
   }

   public void setLayer(int layer) {
      if (this.layer == layer) {
         this.show();
      } else {
         this.hide();
      }
   }

   private void hide() {
      this.isVisible = false;
      this.yDisplayPosition = 9999;
   }

   private void show() {
      this.isVisible = true;
      this.yDisplayPosition = this.originalYPosition;
   }

   public boolean isItemValid(ItemStack stack) {
      return this.isVisible;
   }
}

// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/inventory/SlotRocket.java（1:1，仅重写包名）
package com.hbm.hashup.space.inventory;

import com.hbm.hashup.space.items.ItemVOTVdrive;
import com.hbm.items.ModItems;
import com.hbm.hashup.space.items.weapon.SpaceItemCustomMissilePart;
import com.hbm.hashup.space.items.weapon.ItemCustomRocket;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import com.hbm.hashup.space.content.SpaceMissileParts;

public class SlotRocket extends Slot {
   public SlotRocket(IInventory inventory, int id, int x, int y) {
      super(inventory, id, x, y);
   }

   public boolean isItemValid(ItemStack stack) {
      return stack == null ? false : stack.getItem() instanceof ItemCustomRocket;
   }

   public interface IStage extends IInventory {
      void setCurrentStage(int var1);
   }

   public static class SlotCapsule extends Slot {
      public SlotCapsule(IInventory inventory, int id, int x, int y) {
         super(inventory, id, x, y);
      }

      public boolean isItemValid(ItemStack stack) {
         if (stack == null) {
            return false;
         } else if (!(stack.getItem() instanceof SpaceItemCustomMissilePart)) {
            return false;
         } else {
            SpaceItemCustomMissilePart item = (SpaceItemCustomMissilePart)stack.getItem();
            if (item.type != SpaceItemCustomMissilePart.PartType.WARHEAD) {
               return false;
            } else {
               return item == SpaceMissileParts.rp_pod_20
                  ? false
                  : item.attributes[0] == SpaceItemCustomMissilePart.WarheadType.APOLLO || item.attributes[0] == SpaceItemCustomMissilePart.WarheadType.SATELLITE;
            }
         }
      }
   }

   public static class SlotDrive extends SlotLayer {
      SlotRocket.IStage inventory;

      public SlotDrive(SlotRocket.IStage inventory, int id, int x, int y, int layer) {
         super(inventory, id, x, y, layer);
         this.inventory = inventory;
      }

      @Override
      public boolean isItemValid(ItemStack stack) {
         if (!this.isVisible()) {
            return false;
         } else {
            return stack == null ? false : stack.getItem() instanceof ItemVOTVdrive;
         }
      }

      @Override
      public void setLayer(int layer) {
         super.setLayer(layer);
         this.inventory.setCurrentStage(layer);
      }
   }

   public static class SlotRocketPart extends SlotLayer {
      private SpaceItemCustomMissilePart.PartType type;

      public SlotRocketPart(IInventory inventory, int id, int x, int y, int layer, SpaceItemCustomMissilePart.PartType type) {
         super(inventory, id, x, y, layer);
         this.type = type;
      }

      @Override
      public boolean isItemValid(ItemStack stack) {
         if (!super.isItemValid(stack)) {
            return false;
         } else if (stack == null) {
            return false;
         } else if (!(stack.getItem() instanceof SpaceItemCustomMissilePart)) {
            return false;
         } else {
            SpaceItemCustomMissilePart part = (SpaceItemCustomMissilePart)stack.getItem();
            return part.type == this.type;
         }
      }
   }
}

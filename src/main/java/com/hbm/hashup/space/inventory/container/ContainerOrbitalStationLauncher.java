// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/inventory/container/ContainerOrbitalStationLauncher.java（1:1，仅重写包名）
package com.hbm.hashup.space.inventory.container;

import com.hbm.inventory.SlotNonRetarded;
import com.hbm.hashup.space.inventory.SlotRocket;
import com.hbm.hashup.space.items.weapon.SpaceItemCustomMissilePart;
import com.hbm.hashup.space.tileentity.machine.TileEntityOrbitalStationLauncher;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import com.hbm.inventory.container.ContainerBase;

public class ContainerOrbitalStationLauncher extends ContainerBase {
   public ContainerOrbitalStationLauncher(InventoryPlayer invPlayer, TileEntityOrbitalStationLauncher machine) {
      super(invPlayer, machine);
      int slotId = 0;
      this.addSlotToContainer(new SlotNonRetarded(machine, slotId++, 42, 55));
      this.addSlotToContainer(new Slot(machine, slotId++, 42, 73));
      this.addSlotToContainer(new Slot(machine, slotId++, 42, 91));
      this.addSlotToContainer(new SlotRocket.SlotCapsule(machine, slotId++, 18, 13));

      for (int i = 0; i < 5; i++) {
         this.addSlotToContainer(new SlotRocket.SlotRocketPart(machine, slotId++, 18, 44, i, SpaceItemCustomMissilePart.PartType.FUSELAGE));
         this.addSlotToContainer(new SlotRocket.SlotRocketPart(machine, slotId++, 18, 62, i, SpaceItemCustomMissilePart.PartType.FINS));
         this.addSlotToContainer(new SlotRocket.SlotRocketPart(machine, slotId++, 18, 80, i, SpaceItemCustomMissilePart.PartType.THRUSTER));
      }

      for (int i = 0; i < 5; i++) {
         this.addSlotToContainer(new SlotRocket.SlotDrive(machine, slotId++, 161, 54, i));
         this.addSlotToContainer(new SlotRocket.SlotDrive(machine, slotId++, 170, 87, i));
      }

      this.addSlots(invPlayer, 9, 8, 142, 3, 9);
      this.addSlots(invPlayer, 0, 8, 200, 1, 9);
   }

   public ItemStack slotClick(int index, int button, int mode, EntityPlayer player) {
      if (index >= this.tile.getSizeInventory() && mode == 1) {
         return null;
      } else if (index >= this.tile.getSizeInventory() - 10 && index < this.tile.getSizeInventory()) {
         Slot slot = this.getSlot(index);
         ItemStack ret = null;
         ItemStack held = player.inventory.getItemStack();
         if (held != null && !slot.isItemValid(held)) {
            return null;
         } else {
            if (slot.getHasStack()) {
               ret = slot.getStack().copy();
            }

            slot.putStack(held != null ? held.copy() : null);
            if (slot.getHasStack()) {
               slot.getStack().stackSize = 1;
            }

            slot.onSlotChanged();
            return ret;
         }
      } else {
         return super.slotClick(index, button, mode, player);
      }
   }
}

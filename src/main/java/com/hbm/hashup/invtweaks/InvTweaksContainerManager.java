package com.hbm.hashup.invtweaks;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import com.hbm.hashup.invtweaks.api.container.ContainerSection;
import com.hbm.hashup.invtweaks.InvTweaksBridge;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

public class InvTweaksContainerManager {
   public static final int DROP_SLOT = -999;
   public static final int HOTBAR_SIZE = 9;
   private GuiContainer guiContainer;
   private Container container;
   private Map<ContainerSection, List<Slot>> slotRefs = new HashMap<>();
   private int clickDelay = 0;

   @SideOnly(Side.CLIENT)
   public InvTweaksContainerManager(Minecraft mc) {
      super();
      GuiScreen currentScreen = mc.currentScreen;
      if (currentScreen instanceof GuiContainer) {
         this.guiContainer = (GuiContainer)currentScreen;
         this.container = this.guiContainer.inventorySlots;
      } else {
         this.container = mc.thePlayer.inventoryContainer;
      }

      this.initSlots();
   }

   public InvTweaksContainerManager(Container cont, GuiContainer gui) {
      super();
      this.guiContainer = gui;
      this.container = cont;
      this.initSlots();
   }

   private void initSlots() {
      this.slotRefs = InvTweaksObfuscation.getContainerSlotMap(this.container);
      if (this.slotRefs == null) {
         this.slotRefs = new HashMap<>();
      }

      List<Slot> slots = this.container.inventorySlots;
      int size = slots.size();
      if (size >= 36 && !this.slotRefs.containsKey(ContainerSection.INVENTORY)) {
         this.slotRefs.put(ContainerSection.INVENTORY, slots.subList(size - 36, size));
         this.slotRefs.put(ContainerSection.INVENTORY_NOT_HOTBAR, slots.subList(size - 36, size - 9));
         this.slotRefs.put(ContainerSection.INVENTORY_HOTBAR, slots.subList(size - 9, size));
      }
   }

   public boolean move(ContainerSection srcSection, int srcIndex, ContainerSection destSection, int destIndex) {
      ItemStack srcStack = this.getItemStack(srcSection, srcIndex);
      ItemStack destStack = this.getItemStack(destSection, destIndex);
      if (srcStack == null && destIndex != -999) {
         return false;
      } else if (srcSection == destSection && srcIndex == destIndex) {
         return true;
      } else {
         if (destIndex != -999) {
            Slot destSlot = this.getSlot(destSection, destIndex);
            if (!destSlot.isItemValid(srcStack)) {
               return false;
            }
         }

         if (InvTweaks.getInstance().getHeldStack() != null) {
            int firstEmptyIndex = this.getFirstEmptyIndex(ContainerSection.INVENTORY);
            if (firstEmptyIndex == -1) {
               return false;
            }

            this.leftClick(ContainerSection.INVENTORY, firstEmptyIndex);
         }

         if (destStack != null
            && srcStack.getItem() == destStack.getItem()
            && (srcStack.getMaxStackSize() == 1 || srcStack.hasTagCompound() || destStack.hasTagCompound())) {
            int intermediateSlot = this.getFirstEmptyUsableSlotNumber();
            ContainerSection intermediateSection = this.getSlotSection(intermediateSlot);
            int intermediateIndex = this.getSlotIndex(intermediateSlot);
            if (intermediateIndex == -1) {
               return false;
            }

            Slot interSlot = this.getSlot(intermediateSection, intermediateIndex);
            if (!interSlot.isItemValid(destStack)) {
               return false;
            }

            Slot srcSlot = this.getSlot(srcSection, srcIndex);
            if (!srcSlot.isItemValid(destStack)) {
               return false;
            }

            this.leftClick(destSection, destIndex);
            this.leftClick(intermediateSection, intermediateIndex);
            this.leftClick(srcSection, srcIndex);
            this.leftClick(destSection, destIndex);
            this.leftClick(intermediateSection, intermediateIndex);
            this.leftClick(srcSection, srcIndex);
         } else {
            this.leftClick(srcSection, srcIndex);
            this.leftClick(destSection, destIndex);
            if (InvTweaks.getInstance().getHeldStack() != null) {
               Slot srcSlot = this.getSlot(srcSection, srcIndex);
               if (srcSlot.isItemValid(InvTweaks.getInstance().getHeldStack())) {
                  this.leftClick(srcSection, srcIndex);
               } else {
                  int firstEmptyIndex = this.getFirstEmptyIndex(ContainerSection.INVENTORY);
                  if (firstEmptyIndex != -1) {
                     this.leftClick(ContainerSection.INVENTORY, firstEmptyIndex);
                  }
               }
            }
         }

         return true;
      }
   }

   public boolean moveSome(ContainerSection srcSection, int srcIndex, ContainerSection destSection, int destIndex, int amount) {
      ItemStack source = this.getItemStack(srcSection, srcIndex);
      if (source != null && (srcSection != destSection || srcIndex != destIndex)) {
         ItemStack destination = this.getItemStack(srcSection, srcIndex);
         int sourceSize = source.stackSize;
         int movedAmount = Math.min(amount, sourceSize);
         if (destination != null && !InvTweaksObfuscation.areItemStacksEqual(source, destination)) {
            return false;
         } else {
            this.leftClick(srcSection, srcIndex);

            for (int i = 0; i < movedAmount; i++) {
               this.rightClick(destSection, destIndex);
            }

            if (movedAmount < sourceSize) {
               this.leftClick(srcSection, srcIndex);
            }

            return true;
         }
      } else {
         return true;
      }
   }

   public boolean drop(ContainerSection srcSection, int srcIndex) {
      return this.move(srcSection, srcIndex, null, -999);
   }

   public boolean dropSome(ContainerSection srcSection, int srcIndex, int amount) {
      return this.moveSome(srcSection, srcIndex, null, -999, amount);
   }

   public boolean putHoldItemDown(ContainerSection destSection, int destIndex) {
      ItemStack heldStack = InvTweaks.getInstance().getHeldStack();
      if (heldStack != null) {
         if (this.getItemStack(destSection, destIndex) == null) {
            this.click(destSection, destIndex, false);
            return true;
         } else {
            return false;
         }
      } else {
         return true;
      }
   }

   public void leftClick(ContainerSection section, int index) {
      this.click(section, index, false);
   }

   public void rightClick(ContainerSection section, int index) {
      this.click(section, index, true);
   }

   public void click(ContainerSection section, int index, boolean rightClick) {
      int slot = this.indexToSlot(section, index);
      if (slot != -1) {
         int data = rightClick ? 1 : 0;
         InvTweaksBridge.INSTANCE
            .slotClick(InvTweaks.getInstance().getPlayerController(), this.container.windowId, slot, data, 0, InvTweaks.getInstance().getThePlayer());
      }

      if (this.clickDelay > 0) {
         try {
            Thread.sleep(this.clickDelay);
         } catch (InterruptedException var6) {
            var6.printStackTrace();
         }
      }
   }

   public boolean hasSection(ContainerSection section) {
      return this.slotRefs.containsKey(section);
   }

   public List<Slot> getSlots(ContainerSection section) {
      return this.slotRefs.get(section);
   }

   public int getSize() {
      int result = 0;

      for (List<Slot> slots : this.slotRefs.values()) {
         result += slots.size();
      }

      return result;
   }

   public int getSize(ContainerSection section) {
      return this.hasSection(section) ? this.slotRefs.get(section).size() : 0;
   }

   public int getFirstEmptyIndex(ContainerSection section) {
      int i = 0;

      for (Slot slot : this.slotRefs.get(section)) {
         if (!slot.getHasStack()) {
            return i;
         }

         i++;
      }

      return -1;
   }

   public boolean isSlotEmpty(ContainerSection section, int slot) {
      return this.hasSection(section) ? this.getItemStack(section, slot) == null : false;
   }

   public Slot getSlot(ContainerSection section, int index) {
      List<Slot> slots = this.slotRefs.get(section);
      return slots != null ? slots.get(index) : null;
   }

   public int getSlotIndex(int slotNumber) {
      return this.getSlotIndex(slotNumber, false);
   }

   public int getSlotIndex(int slotNumber, boolean preferInventory) {
      for (ContainerSection section : this.slotRefs.keySet()) {
         if (!preferInventory && section != ContainerSection.INVENTORY
            || preferInventory && section != ContainerSection.INVENTORY_NOT_HOTBAR && section != ContainerSection.INVENTORY_HOTBAR) {
            int i = 0;

            for (Slot slot : this.slotRefs.get(section)) {
               if (InvTweaksObfuscation.getSlotNumber(slot) == slotNumber) {
                  return i;
               }

               i++;
            }
         }
      }

      return -1;
   }

   public ContainerSection getSlotSection(int slotNumber) {
      for (ContainerSection section : this.slotRefs.keySet()) {
         if (section != ContainerSection.INVENTORY) {
            for (Slot slot : this.slotRefs.get(section)) {
               if (InvTweaksObfuscation.getSlotNumber(slot) == slotNumber) {
                  return section;
               }
            }
         }
      }

      return null;
   }

   public ItemStack getItemStack(ContainerSection section, int index) throws NullPointerException, IndexOutOfBoundsException {
      int slot = this.indexToSlot(section, index);
      return slot >= 0 && slot < this.container.inventorySlots.size() ? InvTweaksObfuscation.getSlotStack(this.container, slot) : null;
   }

   public Container getContainer() {
      return this.container;
   }

   private int getFirstEmptyUsableSlotNumber() {
      for (ContainerSection section : this.slotRefs.keySet()) {
         for (Slot slot : this.slotRefs.get(section)) {
            if (InvTweaksObfuscation.isBasicSlot(slot) && !slot.getHasStack()) {
               return InvTweaksObfuscation.getSlotNumber(slot);
            }
         }
      }

      return -1;
   }

   private int indexToSlot(ContainerSection section, int index) {
      if (index == -999) {
         return -999;
      } else if (this.hasSection(section)) {
         Slot slot = this.slotRefs.get(section).get(index);
         return slot != null ? InvTweaksObfuscation.getSlotNumber(slot) : -1;
      } else {
         return -1;
      }
   }

   public void setClickDelay(int delay) {
      this.clickDelay = delay;
   }
}

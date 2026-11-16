package com.hbm.inventory.container;

import com.hbm.handler.ArmorModHandler;
import com.hbm.items.armor.ItemArmorMod;
import com.hbm.util.InventoryUtil;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.InventoryBasic;
import net.minecraft.inventory.InventoryCraftResult;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;

public class ContainerArmorTable extends Container {
   public InventoryBasic upgrades = new InventoryBasic("Upgrades", false, 9);
   public IInventory armor = new InventoryCraftResult();

   public ContainerArmorTable(InventoryPlayer inventory) {
      final EntityPlayer player = inventory.player;
      this.addSlotToContainer(new ContainerArmorTable.UpgradeSlot(this.upgrades, 0, 48, 27));
      this.addSlotToContainer(new ContainerArmorTable.UpgradeSlot(this.upgrades, 1, 84, 27));
      this.addSlotToContainer(new ContainerArmorTable.UpgradeSlot(this.upgrades, 2, 120, 27));
      this.addSlotToContainer(new ContainerArmorTable.UpgradeSlot(this.upgrades, 3, 156, 45));
      this.addSlotToContainer(new ContainerArmorTable.UpgradeSlot(this.upgrades, 4, 156, 81));
      this.addSlotToContainer(new ContainerArmorTable.UpgradeSlot(this.upgrades, 5, 120, 99));
      this.addSlotToContainer(new ContainerArmorTable.UpgradeSlot(this.upgrades, 6, 84, 99));
      this.addSlotToContainer(new ContainerArmorTable.UpgradeSlot(this.upgrades, 7, 48, 99));
      this.addSlotToContainer(new ContainerArmorTable.UpgradeSlot(this.upgrades, 8, 30, 63));
      this.addSlotToContainer(new Slot(this.armor, 0, 66, 63) {
         public boolean isItemValid(ItemStack stack) {
            return stack.getItem() instanceof ItemArmor;
         }

         public void putStack(ItemStack stack) {
            if (stack != null) {
               ItemStack[] mods = ArmorModHandler.pryMods(stack);

               for (int i = 0; i < 9; i++) {
                  if (mods != null) {
                     ContainerArmorTable.this.upgrades.setInventorySlotContents(i, mods[i]);
                  }
               }
            }

            super.putStack(stack);
         }

         public void onPickupFromSlot(EntityPlayer player, ItemStack stack) {
            super.onPickupFromSlot(player, stack);

            for (int i = 0; i < 9; i++) {
               ItemStack mod = ContainerArmorTable.this.upgrades.getStackInSlot(i);
               if (ArmorModHandler.isApplicable(stack, mod)) {
                  ContainerArmorTable.this.upgrades.setInventorySlotContents(i, null);
               }
            }
         }
      });

      for (int i = 0; i < 4; i++) {
         final int k = i;
         this.addSlotToContainer(new Slot(inventory, inventory.getSizeInventory() - 1 - i, 5, 36 + i * 18) {
            public int getSlotStackLimit() {
               return 1;
            }

            public boolean isItemValid(ItemStack stack) {
               return stack == null ? false : stack.getItem().isValidArmor(stack, k, player);
            }

            @SideOnly(Side.CLIENT)
            public IIcon getBackgroundIconIndex() {
               return ItemArmor.func_94602_b(k);
            }
         });
      }

      for (int i = 0; i < 3; i++) {
         for (int j = 0; j < 9; j++) {
            this.addSlotToContainer(new Slot(inventory, j + i * 9 + 9, 8 + j * 18 + 22, 84 + i * 18 + 56));
         }
      }

      for (int i = 0; i < 9; i++) {
         this.addSlotToContainer(new Slot(inventory, i, 8 + i * 18 + 22, 198));
      }

      this.onCraftMatrixChanged(this.upgrades);
   }

   public boolean canInteractWith(EntityPlayer player) {
      return true;
   }

   public ItemStack transferStackInSlot(EntityPlayer p_82846_1_, int par2) {
      ItemStack var3 = null;
      Slot var4 = (Slot)this.inventorySlots.get(par2);
      if (var4 != null && var4.getHasStack()) {
         ItemStack var5 = var4.getStack();
         var3 = var5.copy();
         if (par2 <= 9) {
            if ((par2 != 9 || !InventoryUtil.mergeItemStack(this.inventorySlots, var5, 10, 14, false))
               && !this.mergeItemStack(var5, 14, this.inventorySlots.size(), true)) {
               return null;
            }

            var4.onPickupFromSlot(p_82846_1_, var5);
         } else if (var5.getItem() instanceof ItemArmor) {
            if (!this.mergeItemStack(var5, 9, 10, false)) {
               return null;
            }
         } else {
            if (this.inventorySlots.get(9) == null || !(var5.getItem() instanceof ItemArmorMod)) {
               return null;
            }

            ItemArmorMod mod = (ItemArmorMod)var5.getItem();
            int slot = mod.type;
            if (!((Slot)this.inventorySlots.get(slot)).isItemValid(var5)) {
               return null;
            }

            if (!this.mergeItemStack(var5, slot, slot + 1, false)) {
               return null;
            }
         }

         if (var5.stackSize == 0) {
            var4.putStack((ItemStack)null);
         } else {
            var4.onSlotChanged();
         }
      }

      return var3;
   }

   public void onContainerClosed(EntityPlayer player) {
      super.onContainerClosed(player);
      if (!player.worldObj.isRemote) {
         for (int i = 0; i < this.upgrades.getSizeInventory(); i++) {
            ItemStack itemstack = this.upgrades.getStackInSlotOnClosing(i);
            if (itemstack != null) {
               player.dropPlayerItemWithRandomChoice(itemstack, false);
               ArmorModHandler.removeMod(this.armor.getStackInSlot(0), i);
            }
         }

         ItemStack itemstack = this.armor.getStackInSlotOnClosing(0);
         if (itemstack != null) {
            player.dropPlayerItemWithRandomChoice(itemstack, false);
         }
      }
   }

   public class UpgradeSlot extends Slot {
      public UpgradeSlot(IInventory inventory, int index, int x, int y) {
         super(inventory, index, x, y);
      }

      public boolean isItemValid(ItemStack stack) {
         return ContainerArmorTable.this.armor.getStackInSlot(0) != null
            && ArmorModHandler.isApplicable(ContainerArmorTable.this.armor.getStackInSlot(0), stack)
            && ((ItemArmorMod)stack.getItem()).type == this.slotNumber;
      }

      public void putStack(ItemStack stack) {
         super.putStack(stack);
         if (stack != null && ArmorModHandler.isApplicable(ContainerArmorTable.this.armor.getStackInSlot(0), stack)) {
            ArmorModHandler.applyMod(ContainerArmorTable.this.armor.getStackInSlot(0), stack);
         }
      }

      public void onPickupFromSlot(EntityPlayer player, ItemStack stack) {
         super.onPickupFromSlot(player, stack);
         ArmorModHandler.removeMod(ContainerArmorTable.this.armor.getStackInSlot(0), this.slotNumber);
      }
   }
}

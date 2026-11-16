package com.hbm.items.tool;

import com.hbm.main.MainRegistry;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

public class ItemCraftingDegradation extends Item {
   public ItemCraftingDegradation(int durability) {
      this.setMaxStackSize(1);
      this.setMaxDamage(durability);
      this.setNoRepair();
      this.setCreativeTab(MainRegistry.controlTab);
   }

   public boolean doesContainerItemLeaveCraftingGrid(ItemStack stack) {
      return false;
   }

   public boolean hasContainerItem(ItemStack stack) {
      return true;
   }

   public ItemStack getContainerItem(ItemStack stack) {
      if (this.getMaxDamage() > 0) {
         stack.setItemDamage(stack.getItemDamage() + 1);
         return stack;
      } else {
         return stack;
      }
   }

   public Item setUnlocalizedName(String unlocalizedName) {
      super.setUnlocalizedName(unlocalizedName);
      this.setTextureName("hbm:" + unlocalizedName);
      return this;
   }
}

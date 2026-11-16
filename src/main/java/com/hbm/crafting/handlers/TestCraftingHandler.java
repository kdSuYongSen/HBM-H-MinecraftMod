package com.hbm.crafting.handlers;

import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.world.World;

public class TestCraftingHandler implements IRecipe {
   ItemStack input;
   ItemStack output;

   public TestCraftingHandler(ItemStack input, ItemStack output) {
      this.input = input;
      this.output = output;
   }

   public boolean matches(InventoryCrafting inventory, World world) {
      ItemStack inGrid = null;

      for (int i = 0; i < 3; i++) {
         for (int j = 0; j < 3; j++) {
            ItemStack stack = inventory.getStackInRowAndColumn(j, i);
            if (stack != null) {
               if (inGrid != null) {
                  return false;
               }

               inGrid = stack;
            }
         }
      }

      return inGrid != null && inGrid.getItem() == this.input.getItem() && inGrid.getItemDamage() == this.input.getItemDamage();
   }

   public int getRecipeSize() {
      return 1;
   }

   public ItemStack getCraftingResult(InventoryCrafting inventory) {
      return this.output.copy();
   }

   public ItemStack getRecipeOutput() {
      return this.output;
   }
}

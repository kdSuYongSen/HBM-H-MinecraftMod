package com.hbm.crafting.handlers;

import com.hbm.items.machine.ItemRBMKRod;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class RBMKFuelCraftingHandler implements IRecipe {
   public boolean matches(InventoryCrafting inventory, World world) {
      if (!this.hasExactlyOneStack(inventory)) {
         return false;
      } else {
         ItemStack stack = this.getFirstStack(inventory);
         return stack.getItem() instanceof ItemRBMKRod
            && ((ItemRBMKRod)stack.getItem()).pellet != null
            && ItemRBMKRod.getHullHeat(stack) < 50.0
            && ItemRBMKRod.getCoreHeat(stack) < 50.0;
      }
   }

   public int getRecipeSize() {
      return 1;
   }

   public ItemStack getCraftingResult(InventoryCrafting inventory) {
      if (!this.hasExactlyOneStack(inventory)) {
         return null;
      } else {
         ItemStack stack = this.getFirstStack(inventory);
         if (stack.getItem() instanceof ItemRBMKRod) {
            ItemRBMKRod rod = (ItemRBMKRod)stack.getItem();
            if (rod.pellet == null) {
               return null;
            }

            if (ItemRBMKRod.getEnrichment(stack) > 0.99) {
               return null;
            }

            if (ItemRBMKRod.getHullHeat(stack) < 50.0 && ItemRBMKRod.getCoreHeat(stack) < 50.0) {
               ItemStack result = new ItemStack(rod.pellet, 8);
               int enrichment = 4 - MathHelper.clamp_int((int)Math.ceil(ItemRBMKRod.getEnrichment(stack) * 5.0 - 1.0), 0, 4);
               int meta = enrichment + (ItemRBMKRod.getPoisonLevel(stack) >= 0.5 ? 5 : 0);
               result.setItemDamage(meta);
               return result;
            }
         }

         return null;
      }
   }

   public ItemStack getRecipeOutput() {
      return null;
   }

   private boolean hasExactlyOneStack(InventoryCrafting inventory) {
      boolean hasOne = false;

      for (int i = 0; i < 3; i++) {
         for (int j = 0; j < 3; j++) {
            ItemStack stack = inventory.getStackInRowAndColumn(j, i);
            if (stack != null) {
               if (hasOne) {
                  return false;
               }

               hasOne = true;
            }
         }
      }

      return hasOne;
   }

   private ItemStack getFirstStack(InventoryCrafting inventory) {
      for (int i = 0; i < 3; i++) {
         for (int j = 0; j < 3; j++) {
            ItemStack stack = inventory.getStackInRowAndColumn(j, i);
            if (stack != null) {
               return stack;
            }
         }
      }

      return null;
   }
}

package com.hbm.handler.nei;

import codechicken.nei.NEIServerUtils;
import com.hbm.blocks.ModBlocks;
import com.hbm.inventory.recipes.AnnihilatorRecipes;
import com.hbm.items.ModItems;
import com.hbm.util.InventoryUtil;
import com.hbm.util.Tuple;
import net.minecraft.item.ItemStack;

public class AnnihilatorHandler extends NEIUniversalHandler {
   public AnnihilatorHandler() {
      super("Annihilator", ModBlocks.machine_annihilator, AnnihilatorRecipes.getRecipes());
   }

   @Override
   public String getKey() {
      return "ntmAnnihilating";
   }

   @Override
   public void loadCraftingRecipes(ItemStack result) {
      label81:
      for (Tuple.Pair<Object, Object> recipe : this.recipes) {
         ItemStack[][] ins = InventoryUtil.extractObject(recipe.getKey());
         ItemStack[][] outs = InventoryUtil.extractObject(recipe.getValue());

         for (ItemStack[] array : ins) {
            for (ItemStack stack : array) {
               if (stack.getItem() == ModItems.item_secret) {
                  continue label81;
               }
            }
         }

         for (ItemStack[] array : outs) {
            for (ItemStack stackx : array) {
               if (stackx.getItem() == ModItems.item_secret) {
                  continue label81;
               }
            }
         }

         for (ItemStack[] array : outs) {
            for (ItemStack stackxx : array) {
               if (NEIServerUtils.areStacksSameTypeCrafting(stackxx, result) && ItemStack.areItemStackTagsEqual(stackxx, result)) {
                  this.arecipes.add(new NEIUniversalHandler.RecipeSet(ins, outs, recipe.getKey()));
                  continue label81;
               }
            }
         }
      }
   }
}

package com.hbm.handler.nei;

import codechicken.nei.recipe.TemplateRecipeHandler.RecipeTransferRect;
import codechicken.nei.recipe.TemplateRecipeHandler.RecipeTransferRectHandler;
import com.hbm.blocks.ModBlocks;
import com.hbm.inventory.RecipesCommon;
import com.hbm.inventory.gui.GUIRBMKOutgasser;
import com.hbm.inventory.recipes.OutgasserRecipes;
import java.awt.Rectangle;
import java.util.HashMap;
import java.util.Map.Entry;
import net.minecraft.item.ItemStack;

public class OutgasserHandler extends NEIUniversalHandler {
   public OutgasserHandler() {
      super(
         ModBlocks.rbmk_outgasser.getLocalizedName(),
         new ItemStack[]{new ItemStack(ModBlocks.rbmk_outgasser), new ItemStack(ModBlocks.fusion_breeder)},
         OutgasserRecipes.getRecipes()
      );
      this.machineOverrides = new HashMap<>();

      for (Entry<RecipesCommon.AStack, OutgasserRecipes.OutgasserRecipe> entry : OutgasserRecipes.recipes.entrySet()) {
         if (entry.getValue().fusionOnly) {
            this.machineOverrides.put(entry.getKey(), new ItemStack(ModBlocks.fusion_breeder));
         }
      }
   }

   @Override
   public String getKey() {
      return "ntmOutgasser";
   }

   @Override
   public void loadTransferRects() {
      super.loadTransferRects();
      this.transferRectsGui.add(new RecipeTransferRect(new Rectangle(75, 26, 16, 32), "ntmOutgasser", new Object[0]));
      this.guiGui.add(GUIRBMKOutgasser.class);
      RecipeTransferRectHandler.registerRectsToGuis(this.guiGui, this.transferRectsGui);
   }
}

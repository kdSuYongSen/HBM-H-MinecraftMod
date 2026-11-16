package com.hbm.handler.nei;

import codechicken.nei.api.IOverlayHandler;
import codechicken.nei.recipe.IRecipeHandler;
import com.hbm.inventory.gui.GUIAnvil;
import com.hbm.inventory.recipes.anvil.AnvilRecipes;
import net.minecraft.client.gui.inventory.GuiContainer;

public class AnvilOverlayHandler implements IOverlayHandler {
   public void overlayRecipe(GuiContainer firstGui, IRecipeHandler recipe, int recipeIndex, boolean maxTransfer) {
      if (firstGui instanceof GUIAnvil && recipe instanceof AnvilRecipeHandler) {
         AnvilRecipes.AnvilConstructionRecipe construction = ((AnvilRecipeHandler)recipe).getConstructionRecipe(recipeIndex);
         if (construction != null) {
            ((GUIAnvil)firstGui).focusRecipe(construction);
         }
      }
   }
}

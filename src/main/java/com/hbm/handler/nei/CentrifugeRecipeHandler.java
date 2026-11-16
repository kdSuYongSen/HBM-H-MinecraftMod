package com.hbm.handler.nei;

import codechicken.nei.recipe.TemplateRecipeHandler.RecipeTransferRect;
import codechicken.nei.recipe.TemplateRecipeHandler.RecipeTransferRectHandler;
import com.hbm.blocks.ModBlocks;
import com.hbm.inventory.gui.GUIMachineCentrifuge;
import com.hbm.inventory.recipes.CentrifugeRecipes;
import java.awt.Rectangle;

public class CentrifugeRecipeHandler extends NEIUniversalHandler {
   public CentrifugeRecipeHandler() {
      super("Centrifuge", ModBlocks.machine_centrifuge, CentrifugeRecipes.getRecipes());
   }

   @Override
   public String getKey() {
      return "ntmCentrifuge";
   }

   @Override
   public void loadTransferRects() {
      super.loadTransferRects();
      this.transferRectsGui.add(new RecipeTransferRect(new Rectangle(63, 7, 80, 38), "ntmCentrifuge", new Object[0]));
      this.guiGui.add(GUIMachineCentrifuge.class);
      RecipeTransferRectHandler.registerRectsToGuis(this.guiGui, this.transferRectsGui);
   }
}

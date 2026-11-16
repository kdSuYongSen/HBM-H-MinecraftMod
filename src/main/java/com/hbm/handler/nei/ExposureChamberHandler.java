package com.hbm.handler.nei;

import codechicken.nei.recipe.TemplateRecipeHandler.RecipeTransferRect;
import codechicken.nei.recipe.TemplateRecipeHandler.RecipeTransferRectHandler;
import com.hbm.blocks.ModBlocks;
import com.hbm.inventory.gui.GUIMachineExposureChamber;
import com.hbm.inventory.recipes.ExposureChamberRecipes;
import java.awt.Rectangle;

public class ExposureChamberHandler extends NEIUniversalHandler {
   public ExposureChamberHandler() {
      super(ModBlocks.machine_exposure_chamber.getLocalizedName(), ModBlocks.machine_exposure_chamber, ExposureChamberRecipes.getRecipes());
   }

   @Override
   public String getKey() {
      return "ntmExposure";
   }

   @Override
   public void loadTransferRects() {
      super.loadTransferRects();
      this.transferRectsGui.add(new RecipeTransferRect(new Rectangle(31, 28, 41, 10), "ntmExposure", new Object[0]));
      this.guiGui.add(GUIMachineExposureChamber.class);
      RecipeTransferRectHandler.registerRectsToGuis(this.guiGui, this.transferRectsGui);
   }
}

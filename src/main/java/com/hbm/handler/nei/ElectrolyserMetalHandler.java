package com.hbm.handler.nei;

import codechicken.nei.recipe.TemplateRecipeHandler.RecipeTransferRect;
import codechicken.nei.recipe.TemplateRecipeHandler.RecipeTransferRectHandler;
import com.hbm.blocks.ModBlocks;
import com.hbm.inventory.gui.GUIElectrolyserMetal;
import com.hbm.inventory.recipes.ElectrolyserMetalRecipes;
import java.awt.Rectangle;

public class ElectrolyserMetalHandler extends NEIUniversalHandler {
   public ElectrolyserMetalHandler() {
      super(ModBlocks.machine_electrolyser.getLocalizedName(), ModBlocks.machine_electrolyser, ElectrolyserMetalRecipes.getRecipes());
   }

   @Override
   public String getKey() {
      return "ntmElectrolysisMetal";
   }

   @Override
   public void loadTransferRects() {
      super.loadTransferRects();
      this.transferRectsGui.add(new RecipeTransferRect(new Rectangle(2, 35, 22, 25), "ntmElectrolysisMetal", new Object[0]));
      this.guiGui.add(GUIElectrolyserMetal.class);
      RecipeTransferRectHandler.registerRectsToGuis(this.guiGui, this.transferRectsGui);
   }
}

package com.hbm.handler.nei;

import codechicken.nei.recipe.TemplateRecipeHandler.RecipeTransferRect;
import codechicken.nei.recipe.TemplateRecipeHandler.RecipeTransferRectHandler;
import com.hbm.blocks.ModBlocks;
import com.hbm.inventory.gui.GUIElectrolyserFluid;
import com.hbm.inventory.recipes.ElectrolyserFluidRecipes;
import java.awt.Rectangle;

public class ElectrolyserFluidHandler extends NEIUniversalHandler {
   public ElectrolyserFluidHandler() {
      super(ModBlocks.machine_electrolyser.getLocalizedName(), ModBlocks.machine_electrolyser, ElectrolyserFluidRecipes.getRecipes());
   }

   @Override
   public String getKey() {
      return "ntmElectrolysisFluid";
   }

   @Override
   public void loadTransferRects() {
      super.loadTransferRects();
      this.transferRectsGui.add(new RecipeTransferRect(new Rectangle(57, 15, 12, 40), "ntmElectrolysisFluid", new Object[0]));
      this.guiGui.add(GUIElectrolyserFluid.class);
      RecipeTransferRectHandler.registerRectsToGuis(this.guiGui, this.transferRectsGui);
   }
}

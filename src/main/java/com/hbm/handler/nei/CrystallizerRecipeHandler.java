package com.hbm.handler.nei;

import codechicken.nei.recipe.TemplateRecipeHandler.RecipeTransferRect;
import codechicken.nei.recipe.TemplateRecipeHandler.RecipeTransferRectHandler;
import com.hbm.blocks.ModBlocks;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.gui.GUICrystallizer;
import com.hbm.inventory.recipes.CrystallizerRecipes;
import java.awt.Rectangle;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;

public class CrystallizerRecipeHandler extends NEIUniversalHandler {
   public CrystallizerRecipeHandler() {
      super("Acidizer", ModBlocks.machine_crystallizer, CrystallizerRecipes.getRecipes());
   }

   @Override
   public String getKey() {
      return "ntmCrystallizer";
   }

   @Override
   public void loadTransferRects() {
      super.loadTransferRects();
      this.transferRectsGui.add(new RecipeTransferRect(new Rectangle(75, 36, 27, 12), "ntmCrystallizer", new Object[0]));
      this.guiGui.add(GUICrystallizer.class);
      RecipeTransferRectHandler.registerRectsToGuis(this.guiGui, this.transferRectsGui);
   }

   public void drawExtras(int recipe) {
      NEIUniversalHandler.RecipeSet rec = (NEIUniversalHandler.RecipeSet)this.arecipes.get(recipe);
      CrystallizerRecipes.CrystallizerRecipe cRecipe = CrystallizerRecipes.getOutput(rec.input[1].item, Fluids.fromID(rec.input[0].item.getItemDamage()));
      if (cRecipe != null && cRecipe.productivity > 0.0F) {
         FontRenderer fontRenderer = Minecraft.getMinecraft().fontRenderer;
         String momentum = "Effectiveness: +" + Math.min((int)(cRecipe.productivity * 100.0F), 99) + "% per level";
         int side = 8;
         fontRenderer.drawString(momentum, side, 52, 4210752);
      }
   }
}

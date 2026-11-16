package com.hbm.handler.nei;

import codechicken.nei.recipe.TemplateRecipeHandler.RecipeTransferRect;
import codechicken.nei.recipe.TemplateRecipeHandler.RecipeTransferRectHandler;
import com.hbm.blocks.ModBlocks;
import com.hbm.inventory.gui.GUIMachineSolderingStation;
import com.hbm.inventory.recipes.SolderingRecipes;
import java.awt.Rectangle;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.item.ItemStack;

public class SolderingStationHandler extends NEIUniversalHandler {
   public SolderingStationHandler() {
      super(ModBlocks.machine_soldering_station.getLocalizedName(), ModBlocks.machine_soldering_station, SolderingRecipes.getRecipes());
   }

   @Override
   public String getKey() {
      return "ntmSoldering";
   }

   @Override
   public void loadTransferRects() {
      super.loadTransferRects();
      this.transferRectsGui.add(new RecipeTransferRect(new Rectangle(67, 17, 32, 14), "ntmSoldering", new Object[0]));
      this.guiGui.add(GUIMachineSolderingStation.class);
      RecipeTransferRectHandler.registerRectsToGuis(this.guiGui, this.transferRectsGui);
   }

   public void drawExtras(int recipe) {
      NEIUniversalHandler.RecipeSet rec = (NEIUniversalHandler.RecipeSet)this.arecipes.get(recipe);
      ItemStack output = rec.output[0].item;

      for (SolderingRecipes.SolderingRecipe sol : SolderingRecipes.recipes) {
         if (ItemStack.areItemStacksEqual(sol.output, output)) {
            FontRenderer fontRenderer = Minecraft.getMinecraft().fontRenderer;
            String duration = String.format(Locale.US, "%,d", sol.duration) + " ticks";
            String consumption = String.format(Locale.US, "%,d", sol.consumption) + " HE/t";
            int side = 160;
            fontRenderer.drawString(duration, side - fontRenderer.getStringWidth(duration), 43, 4210752);
            fontRenderer.drawString(consumption, side - fontRenderer.getStringWidth(consumption), 55, 4210752);
            return;
         }
      }
   }
}

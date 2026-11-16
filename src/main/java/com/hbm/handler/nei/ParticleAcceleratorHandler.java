package com.hbm.handler.nei;

import com.hbm.blocks.ModBlocks;
import com.hbm.inventory.recipes.ParticleAcceleratorRecipes;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;

public class ParticleAcceleratorHandler extends NEIUniversalHandler {
   public ParticleAcceleratorHandler() {
      super(ModBlocks.pa_detector.getLocalizedName(), ModBlocks.pa_detector, ParticleAcceleratorRecipes.getRecipes());
   }

   @Override
   public String getKey() {
      return "ntmParticleAccelerator";
   }

   public void drawExtras(int recipe) {
      NEIUniversalHandler.RecipeSet rec = (NEIUniversalHandler.RecipeSet)this.arecipes.get(recipe);
      ParticleAcceleratorRecipes.ParticleAcceleratorRecipe paRecipe = ParticleAcceleratorRecipes.getOutput(rec.input[0].item, rec.input[1].item);
      if (paRecipe != null) {
         FontRenderer fontRenderer = Minecraft.getMinecraft().fontRenderer;
         String momentum = "Momentum: " + String.format(Locale.US, "%,d", paRecipe.momentum);
         int side = 8;
         fontRenderer.drawString(momentum, side, 52, 4210752);
      }
   }
}

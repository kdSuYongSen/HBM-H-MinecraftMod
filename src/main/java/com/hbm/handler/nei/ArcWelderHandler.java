package com.hbm.handler.nei;

import codechicken.nei.recipe.TemplateRecipeHandler.RecipeTransferRect;
import codechicken.nei.recipe.TemplateRecipeHandler.RecipeTransferRectHandler;
import com.hbm.blocks.ModBlocks;
import com.hbm.inventory.gui.GUIMachineArcWelder;
import com.hbm.inventory.recipes.ArcWelderRecipes;
import com.hbm.util.BobMathUtil;
import java.awt.Rectangle;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.item.ItemStack;

public class ArcWelderHandler extends NEIUniversalHandler {
   public ArcWelderHandler() {
      super(ModBlocks.machine_arc_welder.getLocalizedName(), ModBlocks.machine_arc_welder, ArcWelderRecipes.getRecipes());
   }

   @Override
   public String getKey() {
      return "ntmArcWelder";
   }

   @Override
   public void loadTransferRects() {
      super.loadTransferRects();
      this.transferRectsGui.add(new RecipeTransferRect(new Rectangle(67, 26, 32, 14), "ntmArcWelder", new Object[0]));
      this.guiGui.add(GUIMachineArcWelder.class);
      RecipeTransferRectHandler.registerRectsToGuis(this.guiGui, this.transferRectsGui);
   }

   public void drawExtras(int recipe) {
      NEIUniversalHandler.RecipeSet rec = (NEIUniversalHandler.RecipeSet)this.arecipes.get(recipe);
      Object[] original = (Object[])rec.originalInputInstance;
      ItemStack output = rec.output[0].item;

      label43:
      for (ArcWelderRecipes.ArcWelderRecipe arc : ArcWelderRecipes.recipes) {
         if (ItemStack.areItemStacksEqual(arc.output, output) && arc.ingredients.length == original.length - (arc.fluid == null ? 0 : 1)) {
            for (int i = 0; i < rec.input.length - (arc.fluid == null ? 0 : 1); i++) {
               if (arc.ingredients[i] != original[i]) {
                  continue label43;
               }
            }

            FontRenderer fontRenderer = Minecraft.getMinecraft().fontRenderer;
            String duration = BobMathUtil.getShortNumber(arc.duration) + " ticks";
            String consumption = BobMathUtil.getShortNumber(arc.consumption) + "HE/t";
            int side = 164;
            fontRenderer.drawString(duration, side - fontRenderer.getStringWidth(duration), 45, 4210752);
            fontRenderer.drawString(consumption, side - fontRenderer.getStringWidth(consumption), 57, 4210752);
            return;
         }
      }
   }
}

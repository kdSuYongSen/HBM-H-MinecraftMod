package com.hbm.handler.nei;

import codechicken.nei.recipe.TemplateRecipeHandler.RecipeTransferRect;
import codechicken.nei.recipe.TemplateRecipeHandler.RecipeTransferRectHandler;
import com.hbm.blocks.ModBlocks;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.gui.GUIMachineRotaryFurnace;
import com.hbm.inventory.recipes.RotaryFurnaceRecipes;
import com.hbm.items.machine.ItemScraps;
import com.hbm.util.i18n.I18nUtil;
import java.awt.Rectangle;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.item.ItemStack;

public class RotaryFurnaceHandler extends NEIUniversalHandler {
   public RotaryFurnaceHandler() {
      super(ModBlocks.machine_rotary_furnace.getLocalizedName(), ModBlocks.machine_rotary_furnace, RotaryFurnaceRecipes.getRecipes());
   }

   @Override
   public String getKey() {
      return "ntmRotaryFurnace";
   }

   @Override
   public void loadTransferRects() {
      super.loadTransferRects();
      this.transferRectsGui.add(new RecipeTransferRect(new Rectangle(58, 19, 32, 10), "ntmRotaryFurnace", new Object[0]));
      this.guiGui.add(GUIMachineRotaryFurnace.class);
      RecipeTransferRectHandler.registerRectsToGuis(this.guiGui, this.transferRectsGui);
   }

   public void drawExtras(int recipe) {
      NEIUniversalHandler.RecipeSet rec = (NEIUniversalHandler.RecipeSet)this.arecipes.get(recipe);
      Object[] original = (Object[])rec.originalInputInstance;
      ItemStack output = rec.output[0].item;

      label43:
      for (RotaryFurnaceRecipes.RotaryFurnaceRecipe arc : RotaryFurnaceRecipes.recipes) {
         if (ItemStack.areItemStacksEqual(ItemScraps.create(arc.output, true), output)
            && arc.ingredients.length == original.length - (arc.fluid == null ? 0 : 1)) {
            for (int i = 0; i < rec.input.length - (arc.fluid == null ? 0 : 1); i++) {
               if (arc.ingredients[i] != original[i]) {
                  continue label43;
               }
            }

            FontRenderer fontRenderer = Minecraft.getMinecraft().fontRenderer;
            String duration = String.format(Locale.US, "%,d", arc.duration) + " ticks";
            String consumption = I18nUtil.resolveKey(Fluids.STEAM.getUnlocalizedName()) + ": " + String.format(Locale.US, "%,d", arc.steam) + " mB/t";
            int side = 160;
            fontRenderer.drawString(duration, side - fontRenderer.getStringWidth(duration), 43, 4210752);
            fontRenderer.drawString(consumption, side - fontRenderer.getStringWidth(consumption), 55, 4210752);
            return;
         }
      }
   }
}

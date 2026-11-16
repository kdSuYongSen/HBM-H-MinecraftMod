package com.hbm.handler.nei;

import codechicken.nei.NEIServerUtils;
import codechicken.nei.PositionedStack;
import codechicken.nei.recipe.TemplateRecipeHandler;
import codechicken.nei.recipe.TemplateRecipeHandler.CachedRecipe;
import codechicken.nei.recipe.TemplateRecipeHandler.RecipeTransferRect;
import codechicken.nei.recipe.TemplateRecipeHandler.RecipeTransferRectHandler;
import com.hbm.blocks.ModBlocks;
import com.hbm.handler.imc.ICompatNHNEI;
import com.hbm.inventory.gui.GUISILEX;
import com.hbm.inventory.recipes.SILEXRecipes;
import com.hbm.items.machine.ItemFELCrystal;
import com.hbm.util.WeightedRandomObject;
import com.hbm.util.i18n.I18nUtil;
import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;

public class SILEXRecipeHandler extends TemplateRecipeHandler implements ICompatNHNEI {
   public LinkedList<RecipeTransferRect> transferRectsRec = new LinkedList<>();
   public LinkedList<RecipeTransferRect> transferRectsGui = new LinkedList<>();
   public LinkedList<Class<? extends GuiContainer>> guiRec = new LinkedList<>();
   public LinkedList<Class<? extends GuiContainer>> guiGui = new LinkedList<>();

   @Override
   public ItemStack[] getMachinesForRecipe() {
      return new ItemStack[]{new ItemStack(ModBlocks.machine_silex)};
   }

   @Override
   public String getRecipeID() {
      return "silex";
   }

   public String getRecipeName() {
      return "SILEX";
   }

   public void loadCraftingRecipes(String outputId, Object... results) {
      if (outputId.equals("silex") && this.getClass() == SILEXRecipeHandler.class) {
         Map<Object, SILEXRecipes.SILEXRecipe> recipes = SILEXRecipes.getRecipes();

         for (Entry<Object, SILEXRecipes.SILEXRecipe> recipe : recipes.entrySet()) {
            this.arecipes.add(new SILEXRecipeHandler.RecipeSet(recipe.getKey(), recipe.getValue()));
         }
      } else {
         super.loadCraftingRecipes(outputId, results);
      }
   }

   public void loadCraftingRecipes(ItemStack result) {
      Map<Object, SILEXRecipes.SILEXRecipe> recipes = SILEXRecipes.getRecipes();

      for (Entry<Object, SILEXRecipes.SILEXRecipe> recipe : recipes.entrySet()) {
         for (WeightedRandomObject out : recipe.getValue().outputs) {
            if (NEIServerUtils.areStacksSameTypeCrafting(out.asStack(), result)) {
               this.arecipes.add(new SILEXRecipeHandler.RecipeSet(recipe.getKey(), recipe.getValue()));
            }
         }
      }
   }

   public void loadUsageRecipes(String inputId, Object... ingredients) {
      if (inputId.equals("silex") && this.getClass() == SILEXRecipeHandler.class) {
         this.loadCraftingRecipes("silex");
      } else {
         super.loadUsageRecipes(inputId, ingredients);
      }
   }

   public void loadUsageRecipes(ItemStack ingredient) {
      Map<Object, SILEXRecipes.SILEXRecipe> recipes = SILEXRecipes.getRecipes();

      for (Entry<Object, SILEXRecipes.SILEXRecipe> recipe : recipes.entrySet()) {
         if (recipe.getKey() instanceof ItemStack) {
            if (NEIServerUtils.areStacksSameTypeCrafting(ingredient, (ItemStack)recipe.getKey())) {
               this.arecipes.add(new SILEXRecipeHandler.RecipeSet(recipe.getKey(), recipe.getValue()));
            }
         } else if (recipe.getKey() instanceof ArrayList) {
            for (Object o : (ArrayList)recipe.getKey()) {
               ItemStack stack = (ItemStack)o;
               if (NEIServerUtils.areStacksSameTypeCrafting(ingredient, stack)) {
                  this.arecipes.add(new SILEXRecipeHandler.RecipeSet(stack, recipe.getValue()));
               }
            }
         }
      }
   }

   public void loadTransferRects() {
      this.transferRectsGui = new LinkedList<>();
      this.guiGui = new LinkedList<>();
      this.transferRects.add(new RecipeTransferRect(new Rectangle(42, 23, 24, 18), "silex", new Object[0]));
      this.transferRectsGui.add(new RecipeTransferRect(new Rectangle(39, 60, 60, 50), "silex", new Object[0]));
      this.guiGui.add(GUISILEX.class);
      RecipeTransferRectHandler.registerRectsToGuis(this.getRecipeTransferRectGuis(), this.transferRects);
      RecipeTransferRectHandler.registerRectsToGuis(this.guiGui, this.transferRectsGui);
   }

   public void drawExtras(int recipe) {
      SILEXRecipeHandler.RecipeSet rec = (SILEXRecipeHandler.RecipeSet)this.arecipes.get(recipe);
      FontRenderer fontRenderer = Minecraft.getMinecraft().fontRenderer;

      for (int i = 0; i < rec.chances.size(); i++) {
         double chance = rec.chances.get(i);
         PositionedStack sta = rec.outputs.get(i);
         fontRenderer.drawString((int)(chance * 10.0) / 10.0 + "%", sta.relx + 18, sta.rely + 4, 4210752);
      }

      String am = (int)(rec.produced * 10.0) / 10.0 + "x";
      fontRenderer.drawString(am, 52 - fontRenderer.getStringWidth(am) / 2, 43, 4210752);
      String wavelength = rec.crystalStrength == ItemFELCrystal.EnumWavelengths.NULL
         ? EnumChatFormatting.WHITE + "N/A"
         : rec.crystalStrength.textColor + I18nUtil.resolveKey(rec.crystalStrength.name);
      fontRenderer.drawString(wavelength, 33 - fontRenderer.getStringWidth(wavelength) / 2, 8, 4210752);
   }

   public int recipiesPerPage() {
      return 2;
   }

   public String getGuiTexture() {
      return "hbm:textures/gui/nei/gui_nei_silex.png";
   }

   public class RecipeSet extends CachedRecipe {
      PositionedStack input;
      List<PositionedStack> outputs;
      List<Double> chances;
      double produced;
      ItemFELCrystal.EnumWavelengths crystalStrength;

      public RecipeSet(Object input, SILEXRecipes.SILEXRecipe recipe) {
         super();
         this.input = new PositionedStack(input, 12, 24);
         this.outputs = new ArrayList<>();
         this.chances = new ArrayList<>();
         this.produced = recipe.fluidProduced / recipe.fluidConsumed;
         this.crystalStrength = recipe.laserStrength;
         double weight = 0.0;

         for (WeightedRandomObject obj : recipe.outputs) {
            weight += obj.itemWeight;
         }

         int sep = recipe.outputs.size() > 4 ? 3 : 2;

         for (int i = 0; i < recipe.outputs.size(); i++) {
            WeightedRandomObject obj = recipe.outputs.get(i);
            if (i < sep) {
               this.outputs.add(new PositionedStack(obj.asStack(), 68, 24 + i * 18 - 9 * ((Math.min(recipe.outputs.size(), sep) + 1) / 2)));
            } else {
               this.outputs.add(new PositionedStack(obj.asStack(), 116, 24 + (i - sep) * 18 - 9 * ((Math.min(recipe.outputs.size() - sep, sep) + 1) / 2)));
            }

            this.chances.add(100 * obj.itemWeight / weight);
         }
      }

      public List<PositionedStack> getIngredients() {
         return this.getCycledIngredients(SILEXRecipeHandler.this.cycleticks / 48, Arrays.asList(this.input));
      }

      public List<PositionedStack> getOtherStacks() {
         return this.outputs;
      }

      public PositionedStack getResult() {
         return this.outputs.get(0);
      }
   }
}

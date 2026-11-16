package com.hbm.handler.nei;

import codechicken.lib.gui.GuiDraw;
import codechicken.nei.NEIServerUtils;
import codechicken.nei.PositionedStack;
import codechicken.nei.recipe.TemplateRecipeHandler;
import codechicken.nei.recipe.TemplateRecipeHandler.CachedRecipe;
import codechicken.nei.recipe.TemplateRecipeHandler.RecipeTransferRect;
import codechicken.nei.recipe.TemplateRecipeHandler.RecipeTransferRectHandler;
import com.hbm.blocks.ModBlocks;
import com.hbm.blocks.machine.NTMAnvil;
import com.hbm.handler.imc.ICompatNHNEI;
import com.hbm.inventory.RecipesCommon;
import com.hbm.inventory.gui.GUIAnvil;
import com.hbm.inventory.recipes.anvil.AnvilRecipes;
import com.hbm.util.ItemStackUtil;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;

public class AnvilRecipeHandler extends TemplateRecipeHandler implements ICompatNHNEI {
   public LinkedList<RecipeTransferRect> transferRectsRec = new LinkedList<>();
   public LinkedList<RecipeTransferRect> transferRectsGui = new LinkedList<>();
   public LinkedList<Class<? extends GuiContainer>> guiRec = new LinkedList<>();
   public LinkedList<Class<? extends GuiContainer>> guiGui = new LinkedList<>();

   @Override
   public ItemStack[] getMachinesForRecipe() {
      return new ItemStack[]{
         new ItemStack(ModBlocks.anvil_iron),
         new ItemStack(ModBlocks.anvil_lead),
         new ItemStack(ModBlocks.anvil_steel),
         new ItemStack(ModBlocks.anvil_desh),
         new ItemStack(ModBlocks.anvil_saturnite),
         new ItemStack(ModBlocks.anvil_ferrouranium),
         new ItemStack(ModBlocks.anvil_bismuth_bronze),
         new ItemStack(ModBlocks.anvil_arsenic_bronze),
         new ItemStack(ModBlocks.anvil_schrabidate),
         new ItemStack(ModBlocks.anvil_dnt),
         new ItemStack(ModBlocks.anvil_osmiridium),
         new ItemStack(ModBlocks.anvil_murky)
      };
   }

   @Override
   public String getRecipeID() {
      return "ntmAnvil";
   }

   public String getOverlayIdentifier() {
      return "ntmAnvil";
   }

   public String getRecipeName() {
      return "Anvil";
   }

   public void loadCraftingRecipes(String outputId, Object... results) {
      if (outputId.equals("ntmAnvil")) {
         for (AnvilRecipes.AnvilConstructionRecipe recipe : AnvilRecipes.getConstruction()) {
            this.addRecipeToList(recipe);
         }
      } else {
         super.loadCraftingRecipes(outputId, results);
      }
   }

   public void loadCraftingRecipes(ItemStack result) {
      for (AnvilRecipes.AnvilConstructionRecipe recipe : AnvilRecipes.getConstruction()) {
         for (AnvilRecipes.AnvilOutput out : recipe.output) {
            if (NEIServerUtils.areStacksSameTypeCrafting(out.stack, result)) {
               this.addRecipeToList(recipe);
               break;
            }
         }
      }
   }

   public void loadUsageRecipes(String inputId, Object... ingredients) {
      if (inputId.equals("ntmAnvil")) {
         this.loadCraftingRecipes("ntmAnvil");
      } else {
         super.loadUsageRecipes(inputId, ingredients);
      }
   }

   public void loadUsageRecipes(ItemStack ingredient) {
      label31:
      for (AnvilRecipes.AnvilConstructionRecipe recipe : AnvilRecipes.getConstruction()) {
         for (RecipesCommon.AStack in : recipe.input) {
            for (ItemStack stack : in.extractForNEI()) {
               if (NEIServerUtils.areStacksSameTypeCrafting(stack, ingredient)) {
                  this.addRecipeToList(recipe);
                  continue label31;
               }
            }
         }
      }
   }

   private void addRecipeToList(AnvilRecipes.AnvilConstructionRecipe recipe) {
      List<Object> ins = new ArrayList<>();

      for (RecipesCommon.AStack input : recipe.input) {
         ins.add(input.extractForNEI());
      }

      List<Object> outs = new ArrayList<>();

      for (AnvilRecipes.AnvilOutput output : recipe.output) {
         ItemStack stack = output.stack.copy();
         if (output.chance != 1.0F) {
            ItemStackUtil.addTooltipToStack(stack, EnumChatFormatting.RED + "" + (int)(output.chance * 1000.0F) / 10.0 + "%");
         }

         outs.add(stack);
      }

      this.arecipes.add(new AnvilRecipeHandler.RecipeSet(ins, outs, recipe.tierLower, recipe));
   }

   public void loadTransferRects() {
      this.transferRectsGui = new LinkedList<>();
      this.guiGui = new LinkedList<>();
      this.guiGui.add(GUIAnvil.class);
      RecipeTransferRectHandler.registerRectsToGuis(this.guiGui, this.transferRectsGui);
   }

   public String getGuiTexture() {
      return "hbm:textures/gui/nei/gui_nei_anvil.png";
   }

   public AnvilRecipes.AnvilConstructionRecipe getConstructionRecipe(int index) {
      return index >= 0 && index < this.arecipes.size() ? ((AnvilRecipeHandler.RecipeSet)this.arecipes.get(index)).recipe : null;
   }

   public void drawBackground(int recipe) {
      super.drawBackground(recipe);
      AnvilRecipeHandler.RecipeSet set = (AnvilRecipeHandler.RecipeSet)this.arecipes.get(recipe);
      switch (set.shape) {
         case NONE:
            GuiDraw.drawTexturedModalRect(2, 5, 5, 87, 72, 54);
            GuiDraw.drawTexturedModalRect(92, 5, 5, 87, 72, 54);
            GuiDraw.drawTexturedModalRect(74, 14, 131, 96, 18, 36);
            break;
         case SMITHING:
            GuiDraw.drawTexturedModalRect(47, 23, 113, 105, 18, 18);
            GuiDraw.drawTexturedModalRect(101, 23, 113, 105, 18, 18);
            GuiDraw.drawTexturedModalRect(74, 14, 149, 96, 18, 36);
            break;
         case CONSTRUCTION:
            GuiDraw.drawTexturedModalRect(11, 5, 5, 87, 108, 54);
            GuiDraw.drawTexturedModalRect(137, 23, 113, 105, 18, 18);
            GuiDraw.drawTexturedModalRect(119, 14, 167, 96, 18, 36);
            break;
         case RECYCLING:
            GuiDraw.drawTexturedModalRect(11, 23, 113, 105, 18, 18);
            GuiDraw.drawTexturedModalRect(47, 5, 5, 87, 108, 54);
            GuiDraw.drawTexturedModalRect(29, 14, 185, 96, 18, 36);
      }
   }

   public class RecipeSet extends CachedRecipe {
      List<PositionedStack> input = new ArrayList<>();
      List<PositionedStack> output = new ArrayList<>();
      PositionedStack anvil;
      int tier;
      final AnvilRecipes.AnvilConstructionRecipe recipe;
      AnvilRecipes.OverlayType shape;

      public RecipeSet(List<Object> in, List<Object> out, int tier, AnvilRecipes.AnvilConstructionRecipe recipe) {
         super();
         int inLine = 1;
         int outLine = 1;
         int inOX = 0;
         int inOY = 0;
         int outOX = 0;
         int outOY = 0;
         int anvX = 0;
         int anvY = 31;
         byte var15;
         byte var16;
         short var17;
         byte var18;
         byte var19;
         if (in.size() == 1 && out.size() == 1) {
            this.shape = AnvilRecipes.OverlayType.SMITHING;
            var15 = 48;
            var16 = 24;
            var17 = 102;
            var18 = 24;
            var19 = 75;
         } else if (in.size() == 1 && out.size() > 1) {
            this.shape = AnvilRecipes.OverlayType.RECYCLING;
            outLine = 6;
            var15 = 12;
            var16 = 24;
            var17 = 48;
            var18 = 6;
            var19 = 30;
         } else if (in.size() > 1 && out.size() == 1) {
            this.shape = AnvilRecipes.OverlayType.CONSTRUCTION;
            inLine = 6;
            var15 = 12;
            var16 = 6;
            var17 = 138;
            var18 = 24;
            var19 = 120;
         } else {
            this.shape = AnvilRecipes.OverlayType.NONE;
            inLine = 4;
            outLine = 4;
            var15 = 3;
            var16 = 6;
            var17 = 93;
            var18 = 6;
            var19 = 75;
         }

         for (int i = 0; i < in.size(); i++) {
            this.input.add(new PositionedStack(in.get(i), var15 + 18 * (i % inLine), var16 + 18 * (i / inLine)));
         }

         for (int i = 0; i < out.size(); i++) {
            this.output.add(new PositionedStack(out.get(i), var17 + 18 * (i % outLine), var18 + 18 * (i / outLine)));
         }

         this.anvil = new PositionedStack(NTMAnvil.getAnvilsFromTier(tier), var19, anvY);
         this.tier = tier;
         this.recipe = recipe;
      }

      public List<PositionedStack> getIngredients() {
         return this.getCycledIngredients(AnvilRecipeHandler.this.cycleticks / 20, this.input);
      }

      public PositionedStack getResult() {
         return this.output.get(0);
      }

      public List<PositionedStack> getOtherStacks() {
         List<PositionedStack> other = new ArrayList<>();
         other.addAll(this.output);
         other.add(this.anvil);
         return this.getCycledIngredients(AnvilRecipeHandler.this.cycleticks / 20, other);
      }
   }
}

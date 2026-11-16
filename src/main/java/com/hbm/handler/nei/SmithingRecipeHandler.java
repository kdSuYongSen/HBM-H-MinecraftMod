package com.hbm.handler.nei;

import codechicken.nei.NEIServerUtils;
import codechicken.nei.PositionedStack;
import codechicken.nei.recipe.TemplateRecipeHandler;
import codechicken.nei.recipe.TemplateRecipeHandler.CachedRecipe;
import codechicken.nei.recipe.TemplateRecipeHandler.RecipeTransferRect;
import codechicken.nei.recipe.TemplateRecipeHandler.RecipeTransferRectHandler;
import com.hbm.blocks.ModBlocks;
import com.hbm.handler.imc.ICompatNHNEI;
import com.hbm.inventory.gui.GUIAnvil;
import com.hbm.inventory.recipes.anvil.AnvilRecipes;
import com.hbm.inventory.recipes.anvil.AnvilSmithingRecipe;
import java.awt.Rectangle;
import java.util.Arrays;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.item.ItemStack;

public class SmithingRecipeHandler extends TemplateRecipeHandler implements ICompatNHNEI {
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
      return "ntmSmithing";
   }

   public String getRecipeName() {
      return "Anvil";
   }

   public void loadCraftingRecipes(String outputId, Object... results) {
      if (outputId.equals("ntmSmithing")) {
         for (AnvilSmithingRecipe recipe : AnvilRecipes.getSmithing()) {
            this.arecipes.add(new SmithingRecipeHandler.RecipeSet(recipe));
         }
      } else {
         super.loadCraftingRecipes(outputId, results);
      }
   }

   public void loadCraftingRecipes(ItemStack result) {
      for (AnvilSmithingRecipe recipe : AnvilRecipes.getSmithing()) {
         if (NEIServerUtils.areStacksSameTypeCrafting(recipe.getSimpleOutput(), result)) {
            this.arecipes.add(new SmithingRecipeHandler.RecipeSet(recipe));
         }
      }
   }

   public void loadUsageRecipes(String inputId, Object... ingredients) {
      if (inputId.equals("ntmSmithing")) {
         this.loadCraftingRecipes("ntmSmithing");
      } else {
         super.loadUsageRecipes(inputId, ingredients);
      }
   }

   public void loadUsageRecipes(ItemStack ingredient) {
      label33:
      for (AnvilSmithingRecipe recipe : AnvilRecipes.getSmithing()) {
         for (ItemStack left : recipe.getLeft()) {
            if (NEIServerUtils.areStacksSameTypeCrafting(left, ingredient)) {
               this.arecipes.add(new SmithingRecipeHandler.RecipeSet(recipe));
               continue label33;
            }
         }

         Iterator var7 = recipe.getRight().iterator();

         ItemStack right;
         do {
            if (!var7.hasNext()) {
               continue label33;
            }

            right = (ItemStack)var7.next();
         } while (!NEIServerUtils.areStacksSameTypeCrafting(right, ingredient));

         this.arecipes.add(new SmithingRecipeHandler.RecipeSet(recipe));
      }
   }

   public void loadTransferRects() {
      this.transferRectsGui = new LinkedList<>();
      this.guiGui = new LinkedList<>();
      this.transferRects.add(new RecipeTransferRect(new Rectangle(56, 24, 18, 18), "ntmSmithing", new Object[0]));
      this.transferRects.add(new RecipeTransferRect(new Rectangle(92, 24, 18, 18), "ntmSmithing", new Object[0]));
      this.transferRectsGui.add(new RecipeTransferRect(new Rectangle(65, 15, 18, 18), "ntmSmithing", new Object[0]));
      this.transferRectsGui.add(new RecipeTransferRect(new Rectangle(29, 15, 18, 18), "ntmSmithing", new Object[0]));
      this.guiGui.add(GUIAnvil.class);
      RecipeTransferRectHandler.registerRectsToGuis(this.getRecipeTransferRectGuis(), this.transferRects);
      RecipeTransferRectHandler.registerRectsToGuis(this.guiGui, this.transferRectsGui);
   }

   public void drawExtras(int recipe) {
      this.loadTransferRects();
      SmithingRecipeHandler.RecipeSet rec = (SmithingRecipeHandler.RecipeSet)this.arecipes.get(recipe);
      FontRenderer fontRenderer = Minecraft.getMinecraft().fontRenderer;
      fontRenderer.drawString("Tier " + rec.tier, 52, 43, 4210752);
   }

   public int recipiesPerPage() {
      return 2;
   }

   public String getGuiTexture() {
      return "hbm:textures/gui/nei/gui_nei_smithing.png";
   }

   public class RecipeSet extends CachedRecipe {
      PositionedStack input1;
      PositionedStack input2;
      PositionedStack output;
      int tier;

      public RecipeSet(AnvilSmithingRecipe recipe) {
         super();
         this.input1 = new PositionedStack(recipe.getLeft(), 39, 24);
         this.input2 = new PositionedStack(recipe.getRight(), 75, 24);
         this.output = new PositionedStack(recipe.getOutput(this.input1.item, this.input2.item), 111, 24);
         this.tier = recipe.tier;
      }

      public List<PositionedStack> getIngredients() {
         return this.getCycledIngredients(SmithingRecipeHandler.this.cycleticks / 48, Arrays.asList(this.input1, this.input2));
      }

      public PositionedStack getResult() {
         return this.output;
      }
   }
}

package com.hbm.handler.nei;

import codechicken.nei.NEIServerUtils;
import codechicken.nei.PositionedStack;
import codechicken.nei.recipe.TemplateRecipeHandler;
import codechicken.nei.recipe.TemplateRecipeHandler.CachedRecipe;
import codechicken.nei.recipe.TemplateRecipeHandler.RecipeTransferRect;
import codechicken.nei.recipe.TemplateRecipeHandler.RecipeTransferRectHandler;
import com.hbm.handler.imc.ICompatNHNEI;
import com.hbm.inventory.recipes.MachineRecipes;
import com.hbm.items.ModItems;
import com.hbm.util.Tuple;
import java.awt.Rectangle;
import java.util.Arrays;
import java.util.List;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.item.ItemStack;

public class FluidRecipeHandler extends TemplateRecipeHandler implements ICompatNHNEI {
   @Override
   public ItemStack[] getMachinesForRecipe() {
      return new ItemStack[]{
         new ItemStack(ModItems.fluid_barrel_empty),
         new ItemStack(ModItems.fluid_tank_empty),
         new ItemStack(ModItems.fluid_tank_lead_empty),
         new ItemStack(ModItems.canister_empty),
         new ItemStack(ModItems.gas_empty),
         new ItemStack(ModItems.cell_empty),
         new ItemStack(ModItems.disperser_canister_empty),
         new ItemStack(ModItems.glyphid_gland_empty)
      };
   }

   @Override
   public String getRecipeID() {
      return "fluidcons";
   }

   public String getRecipeName() {
      return "Fluid Containers";
   }

   public String getGuiTexture() {
      return "hbm:textures/gui/nei/gui_nei_fluid.png";
   }

   public void loadCraftingRecipes(String outputId, Object... results) {
      if (outputId.equals("fluidcons") && this.getClass() == FluidRecipeHandler.class) {
         for (Tuple.Triplet<ItemStack, ItemStack, ItemStack> recipe : MachineRecipes.instance().getFluidContainers()) {
            this.arecipes.add(new FluidRecipeHandler.SmeltingSet(recipe.getX(), recipe.getY(), recipe.getZ()));
         }
      } else {
         super.loadCraftingRecipes(outputId, results);
      }
   }

   public void loadCraftingRecipes(ItemStack result) {
      for (Tuple.Triplet<ItemStack, ItemStack, ItemStack> recipe : MachineRecipes.instance().getFluidContainers()) {
         if (NEIServerUtils.areStacksSameType(recipe.getY(), result)
            || NEIServerUtils.areStacksSameType(recipe.getZ(), result)
            || this.compareFluidStacks(result, recipe.getX())) {
            this.arecipes.add(new FluidRecipeHandler.SmeltingSet(recipe.getX(), recipe.getY(), recipe.getZ()));
         }
      }
   }

   public void loadUsageRecipes(String inputId, Object... ingredients) {
      if (inputId.equals("fluidcons") && this.getClass() == FluidRecipeHandler.class) {
         this.loadCraftingRecipes("fluidcons");
      } else {
         super.loadUsageRecipes(inputId, ingredients);
      }
   }

   public void loadUsageRecipes(ItemStack ingredient) {
      for (Tuple.Triplet<ItemStack, ItemStack, ItemStack> recipe : MachineRecipes.instance().getFluidContainers()) {
         if (NEIServerUtils.areStacksSameType(recipe.getY(), ingredient)
            || NEIServerUtils.areStacksSameType(recipe.getZ(), ingredient)
            || this.compareFluidStacks(ingredient, recipe.getX())) {
            this.arecipes.add(new FluidRecipeHandler.SmeltingSet(recipe.getX(), recipe.getY(), recipe.getZ()));
         }
      }
   }

   private boolean compareFluidStacks(ItemStack sta1, ItemStack sta2) {
      return sta1.getItem() == sta2.getItem() && sta1.getItemDamage() == sta2.getItemDamage();
   }

   public Class<? extends GuiContainer> getGuiClass() {
      return null;
   }

   public void loadTransferRects() {
      this.transferRects.add(new RecipeTransferRect(new Rectangle(71, 23, 42, 18), "fluidcons", new Object[0]));
      RecipeTransferRectHandler.registerRectsToGuis(this.getRecipeTransferRectGuis(), this.transferRects);
   }

   public class SmeltingSet extends CachedRecipe {
      PositionedStack[] input;
      PositionedStack result;

      public SmeltingSet(ItemStack fluid, ItemStack empty, ItemStack full) {
         super();
         fluid.stackSize = 1;
         this.input = new PositionedStack[empty == null ? 1 : 2];
         this.input[0] = new PositionedStack(fluid, 30, 24);
         if (empty != null) {
            this.input[1] = new PositionedStack(empty, 48, 24);
         }

         this.result = new PositionedStack(full, 120, 24);
      }

      public List<PositionedStack> getIngredients() {
         return this.getCycledIngredients(FluidRecipeHandler.this.cycleticks / 48, Arrays.asList(this.input));
      }

      public PositionedStack getResult() {
         return this.result;
      }
   }
}

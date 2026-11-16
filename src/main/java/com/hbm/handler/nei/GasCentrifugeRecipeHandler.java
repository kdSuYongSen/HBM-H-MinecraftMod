package com.hbm.handler.nei;

import codechicken.lib.gui.GuiDraw;
import codechicken.nei.NEIServerUtils;
import codechicken.nei.PositionedStack;
import codechicken.nei.recipe.TemplateRecipeHandler;
import codechicken.nei.recipe.TemplateRecipeHandler.CachedRecipe;
import codechicken.nei.recipe.TemplateRecipeHandler.RecipeTransferRect;
import codechicken.nei.recipe.TemplateRecipeHandler.RecipeTransferRectHandler;
import com.hbm.blocks.ModBlocks;
import com.hbm.handler.imc.ICompatNHNEI;
import com.hbm.inventory.gui.GUIMachineGasCent;
import com.hbm.inventory.recipes.GasCentrifugeRecipes;
import com.hbm.inventory.recipes.MachineRecipes;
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

public class GasCentrifugeRecipeHandler extends TemplateRecipeHandler implements ICompatNHNEI {
   public static ArrayList<GasCentrifugeRecipeHandler.Fuel> fuels;
   public LinkedList<RecipeTransferRect> transferRectsRec = new LinkedList<>();
   public LinkedList<RecipeTransferRect> transferRectsGui = new LinkedList<>();
   public LinkedList<Class<? extends GuiContainer>> guiRec = new LinkedList<>();
   public LinkedList<Class<? extends GuiContainer>> guiGui = new LinkedList<>();

   @Override
   public ItemStack[] getMachinesForRecipe() {
      return new ItemStack[]{new ItemStack(ModBlocks.machine_gascent)};
   }

   @Override
   public String getRecipeID() {
      return "gascentprocessing";
   }

   public String getRecipeName() {
      return "Gas Centrifuge";
   }

   public String getGuiTexture() {
      return "hbm:textures/gui/nei/gui_nei_centrifuge_gas.png";
   }

   public TemplateRecipeHandler newInstance() {
      if (fuels == null || fuels.isEmpty()) {
         fuels = new ArrayList<>();
      }

      for (ItemStack i : MachineRecipes.instance().getBatteries()) {
         fuels.add(new GasCentrifugeRecipeHandler.Fuel(i));
      }

      return super.newInstance();
   }

   public void loadCraftingRecipes(String outputId, Object... results) {
      if (outputId.equals("gascentprocessing") && this.getClass() == GasCentrifugeRecipeHandler.class) {
         Map<Object, Object[]> recipes = GasCentrifugeRecipes.getGasCentrifugeRecipes();

         for (Entry<Object, Object[]> recipe : recipes.entrySet()) {
            this.arecipes
               .add(
                  new GasCentrifugeRecipeHandler.SmeltingSet(
                     (ItemStack)recipe.getKey(), (ItemStack[])recipe.getValue()[0], (Boolean)recipe.getValue()[1], (Integer)recipe.getValue()[2]
                  )
               );
         }
      } else {
         super.loadCraftingRecipes(outputId, results);
      }
   }

   public void loadCraftingRecipes(ItemStack result) {
      Map<Object, Object[]> recipes = GasCentrifugeRecipes.getGasCentrifugeRecipes();

      for (Entry<Object, Object[]> recipe : recipes.entrySet()) {
         if (NEIServerUtils.areStacksSameType(((ItemStack[])recipe.getValue()[0])[0], result)
            || NEIServerUtils.areStacksSameType(((ItemStack[])recipe.getValue()[0])[1], result)
            || NEIServerUtils.areStacksSameType(((ItemStack[])recipe.getValue()[0])[2], result)
            || NEIServerUtils.areStacksSameType(((ItemStack[])recipe.getValue()[0])[3], result)) {
            this.arecipes
               .add(
                  new GasCentrifugeRecipeHandler.SmeltingSet(
                     (ItemStack)recipe.getKey(), (ItemStack[])recipe.getValue()[0], (Boolean)recipe.getValue()[1], (Integer)recipe.getValue()[2]
                  )
               );
         }
      }
   }

   public void loadUsageRecipes(String inputId, Object... ingredients) {
      if (inputId.equals("gascentprocessing") && this.getClass() == GasCentrifugeRecipeHandler.class) {
         this.loadCraftingRecipes("gascentprocessing");
      } else {
         super.loadUsageRecipes(inputId, ingredients);
      }
   }

   public void loadUsageRecipes(ItemStack ingredient) {
      Map<Object, Object[]> recipes = GasCentrifugeRecipes.getGasCentrifugeRecipes();

      for (Entry<Object, Object[]> recipe : recipes.entrySet()) {
         if (this.compareFluidStacks(ingredient, (ItemStack)recipe.getKey())) {
            this.arecipes
               .add(
                  new GasCentrifugeRecipeHandler.SmeltingSet(
                     (ItemStack)recipe.getKey(), (ItemStack[])recipe.getValue()[0], (Boolean)recipe.getValue()[1], (Integer)recipe.getValue()[2]
                  )
               );
         }
      }
   }

   private boolean compareFluidStacks(ItemStack sta1, ItemStack sta2) {
      return sta1.getItem() == sta2.getItem() && sta1.getItemDamage() == sta2.getItemDamage();
   }

   public void drawExtras(int recipe) {
      this.drawProgressBar(3, 6, 176, 0, 16, 34, 480, 7);
      GasCentrifugeRecipeHandler.SmeltingSet set = (GasCentrifugeRecipeHandler.SmeltingSet)this.arecipes.get(recipe);
      this.drawProgressBar(74, 17, 208, 0, 44, 37, set.isHighSpeed ? 80 : 150, 0);
      FontRenderer fontRenderer = Minecraft.getMinecraft().fontRenderer;
      String centrifuges = set.centNumber + " G. Cents";
      fontRenderer.drawString(centrifuges, 50 - fontRenderer.getStringWidth(centrifuges) / 2, 10, 65280);
   }

   public void loadTransferRects() {
      this.transferRectsGui = new LinkedList<>();
      this.guiGui = new LinkedList<>();
      this.transferRects.add(new RecipeTransferRect(new Rectangle(74, 15, 44, 40), "gascentprocessing", new Object[0]));
      this.transferRectsGui.add(new RecipeTransferRect(new Rectangle(65, 25, 36, 12), "gascentprocessing", new Object[0]));
      this.guiGui.add(GUIMachineGasCent.class);
      RecipeTransferRectHandler.registerRectsToGuis(this.getRecipeTransferRectGuis(), this.transferRects);
      RecipeTransferRectHandler.registerRectsToGuis(this.guiGui, this.transferRectsGui);
   }

   public void drawBackground(int recipe) {
      super.drawBackground(recipe);
      GasCentrifugeRecipeHandler.SmeltingSet set = (GasCentrifugeRecipeHandler.SmeltingSet)this.arecipes.get(recipe);
      if (set.isHighSpeed) {
         GuiDraw.drawTexturedModalRect(25, 24, 192, 0, 16, 16);
      }
   }

   public static class Fuel {
      public PositionedStack stack;

      public Fuel(ItemStack ingred) {
         this.stack = new PositionedStack(ingred, 3, 42, false);
      }
   }

   public class SmeltingSet extends CachedRecipe {
      PositionedStack input;
      List<PositionedStack> output = new ArrayList<>();
      boolean isHighSpeed;
      int centNumber;

      public SmeltingSet(ItemStack input, ItemStack[] results, boolean isHighSpeed, int centNumber) {
         super();
         input.stackSize = 1;
         this.input = new PositionedStack(input, 47, 24);
         this.isHighSpeed = isHighSpeed;
         this.centNumber = centNumber;

         for (byte i = 0; i < results.length; i++) {
            this.output.add(new PositionedStack(results[i], i % 2 == 0 ? 129 : 147, i < 2 ? 15 : 33));
         }
      }

      public List<PositionedStack> getIngredients() {
         return this.getCycledIngredients(GasCentrifugeRecipeHandler.this.cycleticks / 48, Arrays.asList(this.input));
      }

      public List<PositionedStack> getOtherStacks() {
         List<PositionedStack> stacks = new ArrayList<>();
         stacks.add(GasCentrifugeRecipeHandler.fuels.get(GasCentrifugeRecipeHandler.this.cycleticks / 48 % GasCentrifugeRecipeHandler.fuels.size()).stack);
         stacks.addAll(this.output);
         return stacks;
      }

      public PositionedStack getResult() {
         return this.output.get(0);
      }
   }
}

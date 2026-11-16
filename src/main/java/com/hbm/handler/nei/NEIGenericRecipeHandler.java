package com.hbm.handler.nei;

import codechicken.lib.gui.GuiDraw;
import codechicken.nei.NEIServerUtils;
import codechicken.nei.PositionedStack;
import codechicken.nei.recipe.TemplateRecipeHandler;
import codechicken.nei.recipe.TemplateRecipeHandler.CachedRecipe;
import codechicken.nei.recipe.TemplateRecipeHandler.RecipeTransferRect;
import codechicken.nei.recipe.TemplateRecipeHandler.RecipeTransferRectHandler;
import com.hbm.config.ClientConfig;
import com.hbm.handler.imc.ICompatNHNEI;
import com.hbm.interfaces.NotableComments;
import com.hbm.inventory.FluidStack;
import com.hbm.inventory.RecipesCommon;
import com.hbm.inventory.recipes.loader.GenericRecipe;
import com.hbm.inventory.recipes.loader.GenericRecipes;
import com.hbm.items.ModItems;
import com.hbm.items.machine.ItemBlueprints;
import com.hbm.items.machine.ItemFluidIcon;
import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedList;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.item.ItemStack;

@NotableComments
public abstract class NEIGenericRecipeHandler extends TemplateRecipeHandler implements ICompatNHNEI {
   public LinkedList<RecipeTransferRect> transferRectsRec = new LinkedList<>();
   public LinkedList<RecipeTransferRect> transferRectsGui = new LinkedList<>();
   public LinkedList<Class<? extends GuiContainer>> guiRec = new LinkedList<>();
   public LinkedList<Class<? extends GuiContainer>> guiGui = new LinkedList<>();
   public final String displayName;
   public final GenericRecipes recipeSet;
   public final ItemStack[] machines;

   public NEIGenericRecipeHandler(String displayName, GenericRecipes recipeSet, Block... machines) {
      ItemStack[] machineStacks = new ItemStack[machines.length];

      for (int i = 0; i < machines.length; i++) {
         machineStacks[i] = new ItemStack(machines[i]);
      }

      this.displayName = displayName;
      this.recipeSet = recipeSet;
      this.machines = machineStacks;
   }

   public NEIGenericRecipeHandler(String displayName, GenericRecipes recipeSet, ItemStack... machines) {
      this.displayName = displayName;
      this.recipeSet = recipeSet;
      this.machines = machines;
   }

   public String getRecipeName() {
      return this.displayName;
   }

   @Override
   public ItemStack[] getMachinesForRecipe() {
      return this.machines;
   }

   public String getGuiTexture() {
      return "hbm:textures/gui/nei/gui_nei.png";
   }

   public int getInputXOffset(GenericRecipe recipe, int inputCount) {
      return 0;
   }

   public int getOutputXOffset(GenericRecipe recipe, int outputCount) {
      return 0;
   }

   public int getMachineXOffset(GenericRecipe recipe) {
      return 0;
   }

   public ItemStack[] getMachines(GenericRecipe recipe) {
      return this.machines;
   }

   public int[][] getInputSlotPositions(int count) {
      if (count == 1) {
         return new int[][]{{48, 24}};
      } else if (count == 2) {
         return new int[][]{{30, 24}, {48, 24}};
      } else if (count == 3) {
         return new int[][]{{12, 24}, {30, 24}, {48, 24}};
      } else if (count == 4) {
         return new int[][]{{30, 15}, {48, 15}, {30, 33}, {48, 33}};
      } else if (count == 5) {
         return new int[][]{{12, 15}, {30, 15}, {48, 15}, {12, 33}, {30, 33}};
      } else if (count == 6) {
         return new int[][]{{12, 15}, {30, 15}, {48, 15}, {12, 33}, {30, 33}, {48, 33}};
      } else {
         int[][] slots = new int[count][2];
         int cols = (count + 2) / 3;

         for (int i = 0; i < count; i++) {
            slots[i][0] = 12 + i % cols * 18 - (cols == 4 ? 18 : 0);
            slots[i][1] = 6 + i / cols * 18;
         }

         return slots;
      }
   }

   public int[][] getOutputSlotPositions(int count) {
      switch (count) {
         case 1:
            return new int[][]{{102, 24}};
         case 2:
            return new int[][]{{102, 24}, {120, 24}};
         case 3:
            return new int[][]{{102, 24}, {120, 24}, {138, 24}};
         case 4:
            return new int[][]{{102, 15}, {120, 15}, {102, 33}, {120, 33}};
         case 5:
            return new int[][]{{102, 15}, {120, 15}, {102, 33}, {120, 33}, {138, 24}};
         case 6:
            return new int[][]{{102, 6}, {120, 6}, {102, 24}, {120, 24}, {102, 42}, {120, 42}};
         case 7:
            return new int[][]{{102, 6}, {120, 6}, {102, 24}, {120, 24}, {102, 42}, {120, 42}, {138, 24}};
         case 8:
            return new int[][]{{102, 6}, {120, 6}, {102, 24}, {120, 24}, {102, 42}, {120, 42}, {138, 24}, {138, 42}};
         default:
            return new int[count][2];
      }
   }

   public void loadCraftingRecipes(ItemStack result) {
      label109:
      for (Object o : this.recipeSet.recipeOrderedList) {
         GenericRecipe recipe = (GenericRecipe)o;
         boolean hasMatch = false;
         boolean hide = ClientConfig.NEI_HIDE_SECRETS.get();
         if (hide && recipe.isPooled()) {
            String[] pools = recipe.getPools();

            for (String pool : pools) {
               if (pool.startsWith("secret.")) {
                  continue label109;
               }
            }
         }

         if (hide && recipe.inputItem != null) {
            for (RecipesCommon.AStack astack : recipe.inputItem) {
               for (ItemStack stack : astack.extractForNEI()) {
                  if (ModItems.excludeNEI.contains(stack.getItem())) {
                     continue label109;
                  }
               }
            }
         }

         if (recipe.outputItem != null) {
            for (GenericRecipes.IOutput output : recipe.outputItem) {
               for (ItemStack stackx : output.getAllPossibilities()) {
                  if (hide && ModItems.excludeNEI.contains(stackx.getItem())) {
                     continue label109;
                  }

                  if (NEIServerUtils.areStacksSameTypeCrafting(stackx, result)) {
                     hasMatch = true;
                  }
               }
            }
         }

         if (recipe.outputFluid != null) {
            for (FluidStack fluid : recipe.outputFluid) {
               if (areItemsAndMetaEqual(ItemFluidIcon.make(fluid), result)) {
                  hasMatch = true;
               }
            }
         }

         if (hasMatch) {
            this.arecipes.add(new NEIGenericRecipeHandler.RecipeSet(recipe));
         }
      }
   }

   public void loadCraftingRecipes(String outputId, Object... results) {
      if (outputId.equals(this.getRecipeID())) {
         label91:
         for (Object o : this.recipeSet.recipeOrderedList) {
            GenericRecipe recipe = (GenericRecipe)o;
            boolean hide = ClientConfig.NEI_HIDE_SECRETS.get();
            if (hide && recipe.isPooled()) {
               String[] pools = recipe.getPools();

               for (String pool : pools) {
                  if (pool.startsWith("secret.")) {
                     continue label91;
                  }
               }
            }

            if (hide && recipe.inputItem != null) {
               for (RecipesCommon.AStack astack : recipe.inputItem) {
                  for (ItemStack stack : astack.extractForNEI()) {
                     if (ModItems.excludeNEI.contains(stack.getItem())) {
                        continue label91;
                     }
                  }
               }
            }

            if (hide && recipe.outputItem != null) {
               for (GenericRecipes.IOutput output : recipe.outputItem) {
                  for (ItemStack stackx : output.getAllPossibilities()) {
                     if (ModItems.excludeNEI.contains(stackx.getItem())) {
                        continue label91;
                     }
                  }
               }
            }

            this.arecipes.add(new NEIGenericRecipeHandler.RecipeSet(recipe));
         }
      } else {
         super.loadCraftingRecipes(outputId, results);
      }
   }

   public void loadUsageRecipes(String inputId, Object... ingredients) {
      if (inputId.equals(this.getRecipeID())) {
         this.loadCraftingRecipes(this.getRecipeID());
      } else {
         super.loadUsageRecipes(inputId, ingredients);
      }
   }

   public void loadUsageRecipes(ItemStack ingredient) {
      label109:
      for (Object o : this.recipeSet.recipeOrderedList) {
         GenericRecipe recipe = (GenericRecipe)o;
         boolean hasMatch = false;
         boolean hide = ClientConfig.NEI_HIDE_SECRETS.get();
         if (hide && recipe.isPooled()) {
            String[] pools = recipe.getPools();

            for (String pool : pools) {
               if (pool.startsWith("secret.")) {
                  continue label109;
               }
            }
         }

         if (recipe.inputItem != null) {
            for (RecipesCommon.AStack astack : recipe.inputItem) {
               for (ItemStack stack : astack.extractForNEI()) {
                  if (hide && ModItems.excludeNEI.contains(stack.getItem())) {
                     continue label109;
                  }

                  if (NEIServerUtils.areStacksSameTypeCrafting(stack, ingredient)) {
                     hasMatch = true;
                  }
               }
            }
         }

         if (recipe.inputFluid != null) {
            for (FluidStack fluid : recipe.inputFluid) {
               if (areItemsAndMetaEqual(ItemFluidIcon.make(fluid), ingredient)) {
                  hasMatch = true;
               }
            }
         }

         if (hide && recipe.outputItem != null) {
            for (GenericRecipes.IOutput output : recipe.outputItem) {
               for (ItemStack stack : output.getAllPossibilities()) {
                  if (ModItems.excludeNEI.contains(stack.getItem())) {
                     continue label109;
                  }
               }
            }
         }

         if (hasMatch) {
            this.arecipes.add(new NEIGenericRecipeHandler.RecipeSet(recipe));
         }
      }
   }

   public static boolean areItemsAndMetaEqual(ItemStack sta1, ItemStack sta2) {
      return sta1.getItem() == sta2.getItem() && sta1.getItemDamage() == sta2.getItemDamage();
   }

   public void loadTransferRects() {
      this.transferRectsGui = new LinkedList<>();
      this.guiGui = new LinkedList<>();
      this.transferRects.add(new RecipeTransferRect(new Rectangle(147, 1, 18, 18), this.getRecipeID(), new Object[0]));
      RecipeTransferRectHandler.registerRectsToGuis(this.getRecipeTransferRectGuis(), this.transferRects);
   }

   public void drawBackground(int recipe) {
      super.drawBackground(recipe);
      NEIGenericRecipeHandler.RecipeSet rec = (NEIGenericRecipeHandler.RecipeSet)this.arecipes.get(recipe);

      for (PositionedStack pos : rec.input) {
         GuiDraw.drawTexturedModalRect(pos.relx - 1, pos.rely - 1, 5, 87, 18, 18);
      }

      for (PositionedStack pos : rec.output) {
         GuiDraw.drawTexturedModalRect(pos.relx - 1, pos.rely - 1, 5, 87, 18, 18);
      }

      if (rec.template == null) {
         GuiDraw.drawTexturedModalRect(74 + this.getMachineXOffset(rec.recipe), 14, 59, 87, 18, 36);
      } else {
         GuiDraw.drawTexturedModalRect(74 + this.getMachineXOffset(rec.recipe), 7, 77, 87, 18, 50);
      }
   }

   public void drawExtras(int recipe) {
      NEIGenericRecipeHandler.RecipeSet rec = (NEIGenericRecipeHandler.RecipeSet)this.arecipes.get(recipe);
      rec.recipe.printNEIExtras();
   }

   public class RecipeSet extends CachedRecipe {
      protected GenericRecipe recipe;
      protected PositionedStack[] input;
      protected PositionedStack[] output;
      protected PositionedStack machine;
      protected PositionedStack template;

      public RecipeSet(GenericRecipe recipe) {
         super();
         this.recipe = recipe;
         int inputSize = 0;
         int outputSize = 0;
         if (recipe.inputItem != null) {
            inputSize += recipe.inputItem.length;
         }

         if (recipe.inputFluid != null) {
            inputSize += recipe.inputFluid.length;
         }

         if (recipe.outputItem != null) {
            outputSize += recipe.outputItem.length;
         }

         if (recipe.outputFluid != null) {
            outputSize += recipe.outputFluid.length;
         }

         int inputOffset = NEIGenericRecipeHandler.this.getInputXOffset(recipe, inputSize);
         int outputOffset = NEIGenericRecipeHandler.this.getOutputXOffset(recipe, outputSize);
         int machineOffset = NEIGenericRecipeHandler.this.getMachineXOffset(recipe);
         this.input = new PositionedStack[inputSize];
         int[][] inPos = NEIGenericRecipeHandler.this.getInputSlotPositions(inputSize);
         inputSize = 0;
         if (recipe.inputItem != null) {
            for (int i = 0; i < recipe.inputItem.length; i++) {
               this.input[i] = new PositionedStack(recipe.inputItem[i].extractForNEI(), inPos[i][0] + inputOffset, inPos[i][1]);
               inputSize = i + 1;
            }
         }

         if (recipe.inputFluid != null) {
            for (int i = 0; i < recipe.inputFluid.length; i++) {
               this.input[inputSize + i] = new PositionedStack(
                  ItemFluidIcon.make(recipe.inputFluid[i]), inPos[inputSize + i][0] + inputOffset, inPos[inputSize + i][1]
               );
            }
         }

         int[][] outPos = NEIGenericRecipeHandler.this.getOutputSlotPositions(outputSize);
         this.output = new PositionedStack[outputSize];
         outputSize = 0;
         if (recipe.outputItem != null) {
            for (int i = 0; i < recipe.outputItem.length; i++) {
               this.output[i] = new PositionedStack(recipe.outputItem[i].getAllPossibilities(), outPos[i][0] + outputOffset, outPos[i][1]);
               outputSize = i + 1;
            }
         }

         if (recipe.outputFluid != null) {
            for (int i = 0; i < recipe.outputFluid.length; i++) {
               this.output[outputSize + i] = new PositionedStack(
                  ItemFluidIcon.make(recipe.outputFluid[i]), outPos[outputSize + i][0] + outputOffset, outPos[outputSize + i][1]
               );
            }
         }

         if (recipe.isPooled()) {
            String[] pools = recipe.getPools();
            ItemStack[] blueprints = new ItemStack[pools.length];

            for (int i = 0; i < pools.length; i++) {
               blueprints[i] = ItemBlueprints.make(pools[i]);
            }

            this.template = new PositionedStack(blueprints, 75 + machineOffset, 10);
         }

         ItemStack[] machineStacks = NEIGenericRecipeHandler.this.getMachines(recipe);
         this.machine = new PositionedStack(machineStacks, 75 + machineOffset, this.template == null ? 31 : 38);
      }

      public List<PositionedStack> getIngredients() {
         return this.getCycledIngredients(NEIGenericRecipeHandler.this.cycleticks / 20, Arrays.asList(this.input));
      }

      public PositionedStack getResult() {
         return null;
      }

      public List<PositionedStack> getOtherStacks() {
         List<PositionedStack> other = new ArrayList<>();

         for (int i = 0; i < this.output.length; i++) {
            other.add(this.output[i]);
         }

         other.add(this.machine);
         if (this.template != null) {
            other.add(this.template);
         }

         return this.getCycledIngredients(NEIGenericRecipeHandler.this.cycleticks / 20, other);
      }
   }
}

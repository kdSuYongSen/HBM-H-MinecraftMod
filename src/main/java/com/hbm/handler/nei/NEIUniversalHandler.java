package com.hbm.handler.nei;

import codechicken.lib.gui.GuiDraw;
import codechicken.nei.NEIServerUtils;
import codechicken.nei.PositionedStack;
import codechicken.nei.recipe.TemplateRecipeHandler;
import codechicken.nei.recipe.TemplateRecipeHandler.CachedRecipe;
import codechicken.nei.recipe.TemplateRecipeHandler.RecipeTransferRect;
import codechicken.nei.recipe.TemplateRecipeHandler.RecipeTransferRectHandler;
import com.hbm.handler.imc.ICompatNHNEI;
import com.hbm.items.ModItems;
import com.hbm.util.InventoryUtil;
import com.hbm.util.Tuple;
import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map.Entry;
import net.minecraft.block.Block;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

public abstract class NEIUniversalHandler extends TemplateRecipeHandler implements ICompatNHNEI {
   public LinkedList<RecipeTransferRect> transferRectsRec = new LinkedList<>();
   public LinkedList<RecipeTransferRect> transferRectsGui = new LinkedList<>();
   public LinkedList<Class<? extends GuiContainer>> guiRec = new LinkedList<>();
   public LinkedList<Class<? extends GuiContainer>> guiGui = new LinkedList<>();
   public final String display;
   public final ItemStack[] machine;
   public final List<Tuple.Pair<Object, Object>> recipes = new ArrayList<>();
   public HashMap<Object, Object> machineOverrides;

   @Deprecated
   public NEIUniversalHandler(String display, ItemStack[] machine, HashMap recipes) {
      this.display = display;
      this.machine = machine;

      for (Object e : recipes.entrySet()) {
         this.recipes.add(new Tuple.Pair<>(((Entry)e).getKey(), ((Entry)e).getValue()));
      }

      this.machineOverrides = null;
   }

   public NEIUniversalHandler(String display, ItemStack[] machine, List recipes) {
      this.display = display;
      this.machine = machine;
      this.recipes.addAll(recipes);
      this.machineOverrides = null;
   }

   @Deprecated
   public NEIUniversalHandler(String display, HashMap recipes, HashMap machines) {
      this(display, (ItemStack[])null, recipes);
      this.machineOverrides = machines;
   }

   public NEIUniversalHandler(String display, List recipes, HashMap machines) {
      this(display, (ItemStack[])null, recipes);
      this.machineOverrides = machines;
   }

   @Deprecated
   public NEIUniversalHandler(String display, ItemStack machine, HashMap recipes) {
      this(display, new ItemStack[]{machine}, recipes);
   }

   @Deprecated
   public NEIUniversalHandler(String display, Item machine, HashMap recipes) {
      this(display, new ItemStack(machine), recipes);
   }

   @Deprecated
   public NEIUniversalHandler(String display, Block machine, HashMap recipes) {
      this(display, new ItemStack(machine), recipes);
   }

   public NEIUniversalHandler(String display, ItemStack machine, List recipes) {
      this(display, new ItemStack[]{machine}, recipes);
   }

   public NEIUniversalHandler(String display, Item machine, List recipes) {
      this(display, new ItemStack(machine), recipes);
   }

   public NEIUniversalHandler(String display, Block machine, List recipes) {
      this(display, new ItemStack(machine), recipes);
   }

   public String getRecipeName() {
      return this.display;
   }

   @Override
   public ItemStack[] getMachinesForRecipe() {
      return this.machine;
   }

   public String getGuiTexture() {
      return "hbm:textures/gui/nei/gui_nei.png";
   }

   public void drawBackground(int recipe) {
      super.drawBackground(recipe);
      NEIUniversalHandler.RecipeSet rec = (NEIUniversalHandler.RecipeSet)this.arecipes.get(recipe);
      int[][] inPos = getInputCoords(rec.input.length);

      for (int[] pos : inPos) {
         GuiDraw.drawTexturedModalRect(pos[0] - 1, pos[1] - 1, 5, 87, 18, 18);
      }

      int[][] outPos = getOutputCoords(rec.output.length);

      for (int[] pos : outPos) {
         GuiDraw.drawTexturedModalRect(pos[0] - 1, pos[1] - 1, 5, 87, 18, 18);
      }

      GuiDraw.drawTexturedModalRect(74, 14, 59, 87, 18, 36);
   }

   public static int[][] getInputCoords(int count) {
      switch (count) {
         case 1:
            return new int[][]{{48, 24}};
         case 2:
            return new int[][]{{48, 24}, {30, 24}};
         case 3:
            return new int[][]{{48, 24}, {30, 24}, {12, 24}};
         case 4:
            return new int[][]{{48, 15}, {30, 15}, {48, 33}, {30, 33}};
         case 5:
            return new int[][]{{48, 15}, {30, 15}, {12, 24}, {48, 33}, {30, 33}};
         case 6:
            return new int[][]{{48, 15}, {30, 15}, {12, 15}, {48, 33}, {30, 33}, {12, 33}};
         case 7:
            return new int[][]{{48, 6}, {30, 15}, {12, 15}, {48, 24}, {30, 33}, {12, 33}, {48, 42}};
         case 8:
            return new int[][]{{48, 6}, {30, 6}, {12, 15}, {48, 24}, {30, 24}, {12, 33}, {48, 42}, {30, 42}};
         case 9:
            return new int[][]{{48, 6}, {30, 6}, {12, 6}, {48, 24}, {30, 24}, {12, 24}, {48, 42}, {30, 42}, {12, 42}};
         default:
            int[][] slots = new int[count][2];

            for (int i = 0; i < count; i++) {
               slots[i] = new int[]{i % 4 * 18, i / 4 * 18};
            }

            return slots;
      }
   }

   public static int[][] getOutputCoords(int count) {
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
            int[][] slots = new int[count][2];

            for (int i = 0; i < count; i++) {
               slots[i] = new int[]{i % 4 * 18, i / 4 * 18};
            }

            return slots;
      }
   }

   public void loadCraftingRecipes(String outputId, Object... results) {
      if (outputId.equals(this.getKey())) {
         label60:
         for (Tuple.Pair<Object, Object> recipe : this.recipes) {
            ItemStack[][] ins = InventoryUtil.extractObject(recipe.getKey());
            ItemStack[][] outs = InventoryUtil.extractObject(recipe.getValue());

            for (ItemStack[] array : ins) {
               for (ItemStack stack : array) {
                  if (stack.getItem() == ModItems.item_secret) {
                     continue label60;
                  }
               }
            }

            for (ItemStack[] array : outs) {
               for (ItemStack stackx : array) {
                  if (stackx.getItem() == ModItems.item_secret) {
                     continue label60;
                  }
               }
            }

            this.arecipes.add(new NEIUniversalHandler.RecipeSet(ins, outs, recipe.getKey()));
         }
      } else {
         super.loadCraftingRecipes(outputId, results);
      }
   }

   public void loadCraftingRecipes(ItemStack result) {
      label79:
      for (Tuple.Pair<Object, Object> recipe : this.recipes) {
         ItemStack[][] ins = InventoryUtil.extractObject(recipe.getKey());
         ItemStack[][] outs = InventoryUtil.extractObject(recipe.getValue());

         for (ItemStack[] array : ins) {
            for (ItemStack stack : array) {
               if (stack.getItem() == ModItems.item_secret) {
                  continue label79;
               }
            }
         }

         for (ItemStack[] array : outs) {
            for (ItemStack stackx : array) {
               if (stackx.getItem() == ModItems.item_secret) {
                  continue label79;
               }
            }
         }

         for (ItemStack[] array : outs) {
            for (ItemStack stackxx : array) {
               if (NEIServerUtils.areStacksSameTypeCrafting(stackxx, result)) {
                  this.arecipes.add(new NEIUniversalHandler.RecipeSet(ins, outs, recipe.getKey()));
                  continue label79;
               }
            }
         }
      }
   }

   public void loadUsageRecipes(String inputId, Object... ingredients) {
      if (inputId.equals(this.getKey())) {
         this.loadCraftingRecipes(this.getKey());
      } else {
         super.loadUsageRecipes(inputId, ingredients);
      }
   }

   public void loadUsageRecipes(ItemStack ingredient) {
      label79:
      for (Tuple.Pair<Object, Object> recipe : this.recipes) {
         ItemStack[][] ins = InventoryUtil.extractObject(recipe.getKey());
         ItemStack[][] outs = InventoryUtil.extractObject(recipe.getValue());

         for (ItemStack[] array : ins) {
            for (ItemStack stack : array) {
               if (stack.getItem() == ModItems.item_secret) {
                  continue label79;
               }
            }
         }

         for (ItemStack[] array : outs) {
            for (ItemStack stackx : array) {
               if (stackx.getItem() == ModItems.item_secret) {
                  continue label79;
               }
            }
         }

         for (ItemStack[] array : ins) {
            for (ItemStack stackxx : array) {
               if (NEIServerUtils.areStacksSameTypeCrafting(stackxx, ingredient)) {
                  this.arecipes.add(new NEIUniversalHandler.RecipeSet(ins, outs, recipe.getKey()));
                  continue label79;
               }
            }
         }
      }
   }

   public void loadTransferRects() {
      this.transferRectsGui = new LinkedList<>();
      this.guiGui = new LinkedList<>();
      this.transferRects.add(new RecipeTransferRect(new Rectangle(147, 1, 18, 18), this.getKey(), new Object[0]));
      RecipeTransferRectHandler.registerRectsToGuis(this.getRecipeTransferRectGuis(), this.transferRects);
   }

   public abstract String getKey();

   @Override
   public String getRecipeID() {
      return this.getKey();
   }

   public class RecipeSet extends CachedRecipe {
      PositionedStack[] input;
      PositionedStack[] output;
      PositionedStack machinePositioned;
      Object originalInputInstance;

      public RecipeSet(ItemStack[][] in, ItemStack[][] out, Object originalInputInstance) {
         super();
         this.originalInputInstance = originalInputInstance;
         this.input = new PositionedStack[in.length];
         int[][] inPos = NEIUniversalHandler.getInputCoords(in.length);

         for (int i = 0; i < in.length; i++) {
            ItemStack[] sub = in[i];
            this.input[i] = new PositionedStack(sub, inPos[i][0], inPos[i][1]);
         }

         this.output = new PositionedStack[out.length];
         int[][] outPos = NEIUniversalHandler.getOutputCoords(out.length);

         for (int i = 0; i < out.length; i++) {
            ItemStack[] sub = out[i];
            this.output[i] = new PositionedStack(sub, outPos[i][0], outPos[i][1]);
         }

         ItemStack[] m = NEIUniversalHandler.this.machine;
         if (NEIUniversalHandler.this.machineOverrides != null) {
            Object key = NEIUniversalHandler.this.machineOverrides.get(originalInputInstance);
            if (key != null) {
               this.machinePositioned = new PositionedStack(key, 75, 31);
            }
         }

         if (this.machinePositioned == null) {
            this.machinePositioned = new PositionedStack(m, 75, 31);
         }
      }

      public List<PositionedStack> getIngredients() {
         return this.getCycledIngredients(NEIUniversalHandler.this.cycleticks / 20, Arrays.asList(this.input));
      }

      public PositionedStack getResult() {
         return this.output[0];
      }

      public List<PositionedStack> getOtherStacks() {
         List<PositionedStack> other = new ArrayList<>();

         for (int i = 1; i < this.output.length; i++) {
            other.add(this.output[i]);
         }

         other.add(this.machinePositioned);
         return this.getCycledIngredients(NEIUniversalHandler.this.cycleticks / 20, other);
      }
   }
}

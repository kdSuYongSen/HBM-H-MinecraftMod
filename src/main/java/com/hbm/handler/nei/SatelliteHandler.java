package com.hbm.handler.nei;

import codechicken.lib.gui.GuiDraw;
import codechicken.nei.NEIServerUtils;
import codechicken.nei.PositionedStack;
import codechicken.nei.recipe.TemplateRecipeHandler;
import codechicken.nei.recipe.TemplateRecipeHandler.CachedRecipe;
import com.hbm.blocks.ModBlocks;
import com.hbm.handler.imc.ICompatNHNEI;
import com.hbm.inventory.RecipesCommon;
import com.hbm.itempool.ItemPool;
import com.hbm.items.ModItems;
import com.hbm.items.special.ItemSatellite;
import com.hbm.saveddata.satellites.SatelliteMiner;
import com.hbm.util.ItemStackUtil;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.WeightedRandomChestContent;

public class SatelliteHandler extends TemplateRecipeHandler implements ICompatNHNEI {
   @Override
   public ItemStack[] getMachinesForRecipe() {
      return new ItemStack[]{new ItemStack(ModBlocks.sat_dock)};
   }

   @Override
   public String getRecipeID() {
      return "ntmSatellite";
   }

   public String getRecipeName() {
      return "Satellite";
   }

   public String getGuiTexture() {
      return "hbm:textures/gui/nei/gui_nei_anvil.png";
   }

   public static RecipesCommon.ComparableStack[] getMiningSatellites() {
      return new RecipesCommon.ComparableStack[]{
         new RecipesCommon.ComparableStack(ModItems.satellite, 1, ItemSatellite.EnumSatType.MINER_ASTRO),
         new RecipesCommon.ComparableStack(ModItems.satellite, 1, ItemSatellite.EnumSatType.MINER_LUNAR),
         new RecipesCommon.ComparableStack(ModItems.sat_miner),
         new RecipesCommon.ComparableStack(ModItems.sat_lunar_miner)
      };
   }

   public void loadCraftingRecipes(String outputId, Object... results) {
      if (outputId.equals("ntmSatellite")) {
         for (RecipesCommon.ComparableStack satelliteItem : getMiningSatellites()) {
            String poolName = SatelliteMiner.getCargoForItem(satelliteItem);
            if (poolName != null) {
               this.addRecipeToList(satelliteItem.toStack(), ItemPool.getPool(poolName));
            }
         }
      } else {
         super.loadCraftingRecipes(outputId, results);
      }
   }

   public void loadCraftingRecipes(ItemStack result) {
      for (RecipesCommon.ComparableStack satelliteItem : getMiningSatellites()) {
         String poolName = SatelliteMiner.getCargoForItem(satelliteItem);
         if (poolName != null) {
            WeightedRandomChestContent[] pool = ItemPool.getPool(poolName);

            for (WeightedRandomChestContent poolEntry : pool) {
               if (NEIServerUtils.areStacksSameTypeCrafting(poolEntry.theItemId, result)) {
                  this.addRecipeToList(satelliteItem.toStack(), pool);
                  break;
               }
            }
         }
      }
   }

   public void loadUsageRecipes(String inputId, Object... ingredients) {
      if (inputId.equals("ntmSatellite")) {
         this.loadCraftingRecipes("ntmSatellite");
      } else {
         super.loadUsageRecipes(inputId, ingredients);
      }
   }

   public void loadUsageRecipes(ItemStack ingredient) {
      for (RecipesCommon.ComparableStack satelliteItem : getMiningSatellites()) {
         if (satelliteItem.matchesRecipe(ingredient, true)) {
            String poolName = SatelliteMiner.getCargoForItem(satelliteItem);
            if (poolName != null) {
               WeightedRandomChestContent[] pool = ItemPool.getPool(poolName);
               this.addRecipeToList(satelliteItem.toStack(), pool);
            }
         }
      }
   }

   private void addRecipeToList(ItemStack poolItem, WeightedRandomChestContent[] poolEntries) {
      List<ItemStack> outs = new ArrayList<>();
      int weight = Arrays.stream(poolEntries).mapToInt(poolEntryx -> poolEntryx.itemWeight).sum();

      for (WeightedRandomChestContent poolEntry : poolEntries) {
         ItemStack stack = poolEntry.theItemId.copy();
         float chance = 100.0F * poolEntry.itemWeight / weight;
         ItemStackUtil.addTooltipToStack(stack, EnumChatFormatting.RED + "" + (int)(chance * 10.0F) / 10.0F + "%");
         outs.add(stack);
      }

      this.arecipes.add(new SatelliteHandler.RecipeSet(poolItem, outs));
   }

   public void drawBackground(int recipe) {
      super.drawBackground(recipe);
      GuiDraw.drawTexturedModalRect(11, 23, 113, 105, 18, 18);
      GuiDraw.drawTexturedModalRect(47, 5, 5, 87, 108, 54);
      GuiDraw.drawTexturedModalRect(29, 14, 131, 96, 18, 36);
   }

   public class RecipeSet extends CachedRecipe {
      List<PositionedStack> input = new ArrayList<>();
      List<PositionedStack> output = new ArrayList<>();
      PositionedStack satelliteDock;

      public RecipeSet(Object in, List<ItemStack> out) {
         super();
         int outLine = 1;
         int inOX = 0;
         int inOY = 0;
         int outOX = 0;
         int outOY = 0;
         int anvX = 0;
         int anvY = 31;
         int var15 = 6;
         int var16 = 12;
         int var17 = 24;
         int var18 = 48;
         int var19 = 6;
         int var20 = 30;
         this.input.add(new PositionedStack(in, var16, var17));
         int overflowCount = out.size() / 18;

         for (int i = 0; i < Math.min(out.size(), 18); i++) {
            ItemStack[] stacks = new ItemStack[overflowCount + 1];

            for (int j = 0; j < overflowCount + 1 && j * 18 + i < out.size(); j++) {
               stacks[j] = out.get(j * 18 + i);
            }

            this.output.add(new PositionedStack(stacks, var18 + 18 * (i % var15), var19 + 18 * (i / var15)));
         }

         this.satelliteDock = new PositionedStack(new ItemStack(ModBlocks.sat_dock), var20, anvY);
      }

      public List<PositionedStack> getIngredients() {
         return this.getCycledIngredients(SatelliteHandler.this.cycleticks / 20, this.input);
      }

      public PositionedStack getResult() {
         return this.output.get(0);
      }

      public List<PositionedStack> getOtherStacks() {
         ArrayList<PositionedStack> stacks = new ArrayList<>(this.output);
         stacks.add(this.satelliteDock);
         return this.getCycledIngredients(SatelliteHandler.this.cycleticks / 20, stacks);
      }
   }
}

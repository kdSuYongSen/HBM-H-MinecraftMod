package com.hbm.inventory.recipes;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.stream.JsonWriter;
import com.hbm.blocks.ModBlocks;
import com.hbm.inventory.FluidStack;
import com.hbm.inventory.OreDictManager;
import com.hbm.inventory.RecipesCommon;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.recipes.loader.SerializableRecipe;
import com.hbm.items.ModItems;
import com.hbm.items.machine.ItemFluidIcon;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map.Entry;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemStack;

public class LiquefactionRecipes extends SerializableRecipe {
   public static HashMap<Object, FluidStack> recipes = new HashMap<>();

   @Override
   public void registerDefaults() {
      int wildcard = 32767;
      recipes.put(OreDictManager.COAL.gem(), new FluidStack(Fluids.COALOIL, 250));
      recipes.put(OreDictManager.COAL.dust(), new FluidStack(Fluids.COALOIL, 250));
      recipes.put(OreDictManager.LIGNITE.gem(), new FluidStack(Fluids.COALOIL, 150));
      recipes.put(OreDictManager.LIGNITE.dust(), new FluidStack(Fluids.COALOIL, 150));
      recipes.put("oiltar", new FluidStack(Fluids.BITUMEN, 75));
      recipes.put("cracktar", new FluidStack(Fluids.BITUMEN, 100));
      recipes.put("coaltar", new FluidStack(Fluids.BITUMEN, 50));
      recipes.put("logWood", new FluidStack(Fluids.MUG, 100));
      recipes.put(OreDictManager.NA.dust(), new FluidStack(Fluids.SODIUM, 100));
      recipes.put(OreDictManager.PB.ingot(), new FluidStack(Fluids.LEAD, 100));
      recipes.put(OreDictManager.PB.dust(), new FluidStack(Fluids.LEAD, 100));
      recipes.put(OreDictManager.PB.block(), new FluidStack(Fluids.LEAD, 900));
      recipes.put(new RecipesCommon.ComparableStack(Blocks.netherrack), new FluidStack(250, Fluids.LAVA));
      recipes.put(new RecipesCommon.ComparableStack(Blocks.cobblestone), new FluidStack(250, Fluids.LAVA));
      recipes.put(new RecipesCommon.ComparableStack(Blocks.stone), new FluidStack(250, Fluids.LAVA));
      recipes.put(new RecipesCommon.ComparableStack(Blocks.obsidian), new FluidStack(500, Fluids.LAVA));
      recipes.put(new RecipesCommon.ComparableStack(Items.snowball), new FluidStack(125, Fluids.WATER));
      recipes.put(new RecipesCommon.ComparableStack(Blocks.snow), new FluidStack(500, Fluids.WATER));
      recipes.put(new RecipesCommon.ComparableStack(Blocks.ice), new FluidStack(1000, Fluids.WATER));
      recipes.put(new RecipesCommon.ComparableStack(Blocks.packed_ice), new FluidStack(1000, Fluids.WATER));
      recipes.put(new RecipesCommon.ComparableStack(Items.ender_pearl), new FluidStack(100, Fluids.ENDERJUICE));
      recipes.put(new RecipesCommon.ComparableStack(ModBlocks.ore_oil_sand), new FluidStack(100, Fluids.BITUMEN));
      recipes.put(new RecipesCommon.ComparableStack(Items.sugar), new FluidStack(Fluids.ETHANOL, 100));
      recipes.put(new RecipesCommon.ComparableStack(Items.melon), new FluidStack(Fluids.ETHANOL, 100));
      recipes.put(new RecipesCommon.ComparableStack(ModBlocks.plant_flower, 1, 3), new FluidStack(Fluids.ETHANOL, 100));
      recipes.put(new RecipesCommon.ComparableStack(ModBlocks.plant_flower, 1, 4), new FluidStack(Fluids.ETHANOL, 50));
      recipes.put(new RecipesCommon.ComparableStack(ModItems.biomass), new FluidStack(Fluids.BIOGAS, 125));
      recipes.put(new RecipesCommon.ComparableStack(ModItems.glyphid_gland_empty), new FluidStack(Fluids.BIOGAS, 2000));
      recipes.put(new RecipesCommon.ComparableStack(Items.fish, 1, wildcard), new FluidStack(Fluids.FISHOIL, 100));
      recipes.put(new RecipesCommon.ComparableStack(Blocks.double_plant, 1, 0), new FluidStack(Fluids.SUNFLOWEROIL, 100));
      recipes.put(new RecipesCommon.ComparableStack(Items.wheat_seeds), new FluidStack(Fluids.SEEDSLURRY, 50));
      recipes.put(new RecipesCommon.ComparableStack(Blocks.tallgrass, 1, 1), new FluidStack(Fluids.SEEDSLURRY, 100));
      recipes.put(new RecipesCommon.ComparableStack(Blocks.tallgrass, 1, 2), new FluidStack(Fluids.SEEDSLURRY, 100));
      recipes.put(new RecipesCommon.ComparableStack(Blocks.vine), new FluidStack(Fluids.SEEDSLURRY, 100));
   }

   public static FluidStack getOutput(ItemStack stack) {
      if (stack != null && stack.getItem() != null) {
         RecipesCommon.ComparableStack comp = new RecipesCommon.ComparableStack(stack.getItem(), 1, stack.getItemDamage());
         if (recipes.containsKey(comp)) {
            return recipes.get(comp);
         } else {
            String[] dictKeys = comp.getDictKeys();
            comp = new RecipesCommon.ComparableStack(stack.getItem(), 1, 32767);
            if (recipes.containsKey(comp)) {
               return recipes.get(comp);
            } else {
               for (String key : dictKeys) {
                  if (recipes.containsKey(key)) {
                     return recipes.get(key);
                  }
               }

               if (stack.getItem() instanceof ItemFood) {
                  ItemFood food = (ItemFood)stack.getItem();
                  float saturation = food.func_150905_g(stack) * food.func_150906_h(stack) * 20.0F;
                  return new FluidStack(Fluids.SALIENT, (int)saturation);
               } else {
                  return null;
               }
            }
         }
      } else {
         return null;
      }
   }

   public static HashMap<Object, ItemStack> getRecipes() {
      HashMap<Object, ItemStack> recipes = new HashMap<>();

      for (Entry<Object, FluidStack> entry : LiquefactionRecipes.recipes.entrySet()) {
         FluidStack out = entry.getValue();
         if (entry.getKey() instanceof String) {
            recipes.put(new RecipesCommon.OreDictStack((String)entry.getKey()), ItemFluidIcon.make(out.type, out.fill));
         } else {
            recipes.put(((RecipesCommon.ComparableStack)entry.getKey()).toStack(), ItemFluidIcon.make(out.type, out.fill));
         }
      }

      return recipes;
   }

   @Override
   public String getFileName() {
      return "hbmLiquefactor.json";
   }

   @Override
   public Object getRecipeObject() {
      return recipes;
   }

   @Override
   public void deleteRecipes() {
      recipes.clear();
   }

   @Override
   public String getComment() {
      return "As with most handlers, stacksizes for the inputs are ignored and default to 1.";
   }

   @Override
   public void readRecipe(JsonElement recipe) {
      JsonObject obj = (JsonObject)recipe;
      RecipesCommon.AStack in = readAStack(obj.get("input").getAsJsonArray());
      FluidStack out = readFluidStack(obj.get("output").getAsJsonArray());
      if (in instanceof RecipesCommon.ComparableStack) {
         recipes.put(((RecipesCommon.ComparableStack)in).makeSingular(), out);
      } else if (in instanceof RecipesCommon.OreDictStack) {
         recipes.put(((RecipesCommon.OreDictStack)in).name, out);
      }
   }

   @Override
   public void writeRecipe(Object recipe, JsonWriter writer) throws IOException {
      Entry<Object, FluidStack> rec = (Entry<Object, FluidStack>)recipe;
      Object key = rec.getKey();
      writer.name("input");
      if (key instanceof String) {
         writeAStack(new RecipesCommon.OreDictStack((String)key), writer);
      } else if (key instanceof RecipesCommon.ComparableStack) {
         writeAStack((RecipesCommon.ComparableStack)key, writer);
      }

      writer.name("output");
      writeFluidStack(rec.getValue(), writer);
   }
}

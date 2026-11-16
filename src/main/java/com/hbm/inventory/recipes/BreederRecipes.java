package com.hbm.inventory.recipes;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.stream.JsonWriter;
import com.hbm.inventory.RecipesCommon;
import com.hbm.inventory.recipes.loader.SerializableRecipe;
import com.hbm.items.ModItems;
import com.hbm.items.machine.ItemBreedingRod;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map.Entry;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

public class BreederRecipes extends SerializableRecipe {
   public static HashMap<RecipesCommon.ComparableStack, BreederRecipes.BreederRecipe> recipes = new HashMap<>();

   @Override
   public void registerDefaults() {
      setRecipe(ItemBreedingRod.BreedingRodType.LITHIUM, ItemBreedingRod.BreedingRodType.TRITIUM, 200);
      setRecipe(ItemBreedingRod.BreedingRodType.CO, ItemBreedingRod.BreedingRodType.CO60, 100);
      setRecipe(ItemBreedingRod.BreedingRodType.RA226, ItemBreedingRod.BreedingRodType.AC227, 300);
      setRecipe(ItemBreedingRod.BreedingRodType.TH232, ItemBreedingRod.BreedingRodType.THF, 500);
      setRecipe(ItemBreedingRod.BreedingRodType.U235, ItemBreedingRod.BreedingRodType.NP237, 300);
      setRecipe(ItemBreedingRod.BreedingRodType.NP237, ItemBreedingRod.BreedingRodType.PU238, 200);
      setRecipe(ItemBreedingRod.BreedingRodType.PU238, ItemBreedingRod.BreedingRodType.PU239, 1000);
      setRecipe(ItemBreedingRod.BreedingRodType.U238, ItemBreedingRod.BreedingRodType.RGP, 300);
      setRecipe(ItemBreedingRod.BreedingRodType.URANIUM, ItemBreedingRod.BreedingRodType.RGP, 200);
      setRecipe(ItemBreedingRod.BreedingRodType.RGP, ItemBreedingRod.BreedingRodType.WASTE, 200);
      recipes.put(
         new RecipesCommon.ComparableStack(ModItems.meteorite_sword_etched),
         new BreederRecipes.BreederRecipe(new ItemStack(ModItems.meteorite_sword_bred), 1000)
      );
   }

   public static void setRecipe(ItemBreedingRod.BreedingRodType inputType, ItemBreedingRod.BreedingRodType outputType, int flux) {
      recipes.put(
         new RecipesCommon.ComparableStack(new ItemStack(ModItems.rod, 1, inputType.ordinal())),
         new BreederRecipes.BreederRecipe(new ItemStack(ModItems.rod, 1, outputType.ordinal()), flux)
      );
      recipes.put(
         new RecipesCommon.ComparableStack(new ItemStack(ModItems.rod_dual, 1, inputType.ordinal())),
         new BreederRecipes.BreederRecipe(new ItemStack(ModItems.rod_dual, 1, outputType.ordinal()), flux * 2)
      );
      recipes.put(
         new RecipesCommon.ComparableStack(new ItemStack(ModItems.rod_quad, 1, inputType.ordinal())),
         new BreederRecipes.BreederRecipe(new ItemStack(ModItems.rod_quad, 1, outputType.ordinal()), flux * 3)
      );
   }

   public static HashMap<ItemStack, BreederRecipes.BreederRecipe> getAllRecipes() {
      HashMap<ItemStack, BreederRecipes.BreederRecipe> map = new HashMap<>();

      for (Entry<RecipesCommon.ComparableStack, BreederRecipes.BreederRecipe> recipe : recipes.entrySet()) {
         map.put(recipe.getKey().toStack(), recipe.getValue());
      }

      return map;
   }

   public static BreederRecipes.BreederRecipe getOutput(ItemStack stack) {
      if (stack == null) {
         return null;
      } else {
         RecipesCommon.ComparableStack sta = new RecipesCommon.ComparableStack(stack).makeSingular();
         return recipes.get(sta);
      }
   }

   @Override
   public String getFileName() {
      return "hbmBreeder.json";
   }

   @Override
   public Object getRecipeObject() {
      return recipes;
   }

   @Override
   public void readRecipe(JsonElement recipe) {
      JsonObject obj = (JsonObject)recipe;
      RecipesCommon.AStack in = readAStack(obj.get("input").getAsJsonArray());
      int flux = obj.get("flux").getAsInt();
      ItemStack out = readItemStack(obj.get("output").getAsJsonArray());
      recipes.put((RecipesCommon.ComparableStack)in, new BreederRecipes.BreederRecipe(out, flux));
   }

   @Override
   public void writeRecipe(Object recipe, JsonWriter writer) throws IOException {
      Entry<RecipesCommon.ComparableStack, BreederRecipes.BreederRecipe> rec = (Entry<RecipesCommon.ComparableStack, BreederRecipes.BreederRecipe>)recipe;
      RecipesCommon.ComparableStack in = rec.getKey();
      writer.name("input");
      writeAStack(in, writer);
      writer.name("flux").value(rec.getValue().flux);
      writer.name("output");
      writeItemStack(rec.getValue().output, writer);
   }

   @Override
   public void deleteRecipes() {
      recipes.clear();
   }

   public static class BreederRecipe {
      public ItemStack output;
      public int flux;

      public BreederRecipe(Item output, int flux) {
         this(new ItemStack(output), flux);
      }

      public BreederRecipe(ItemStack output, int flux) {
         this.output = output;
         this.flux = flux;
      }
   }
}

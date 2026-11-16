package com.hbm.inventory.recipes;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.stream.JsonWriter;
import com.hbm.inventory.FluidStack;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.recipes.loader.SerializableRecipe;
import com.hbm.items.machine.ItemFluidIcon;
import com.hbm.util.Tuple;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map.Entry;
import net.minecraft.item.ItemStack;

public class CompressorRecipes extends SerializableRecipe {
   public static HashMap<Tuple.Pair<FluidType, Integer>, CompressorRecipes.CompressorRecipe> recipes = new HashMap<>();

   @Override
   public void registerDefaults() {
      recipes.put(new Tuple.Pair<>(Fluids.PETROLEUM, 0), new CompressorRecipes.CompressorRecipe(2000, new FluidStack(Fluids.PETROLEUM, 2000, 1), 20));
      recipes.put(new Tuple.Pair<>(Fluids.PETROLEUM, 1), new CompressorRecipes.CompressorRecipe(2000, new FluidStack(Fluids.LPG, 1000, 0), 20));
      recipes.put(new Tuple.Pair<>(Fluids.BLOOD, 3), new CompressorRecipes.CompressorRecipe(1000, new FluidStack(Fluids.HEAVYOIL, 250, 0), 200));
      recipes.put(
         new Tuple.Pair<>(Fluids.PERFLUOROMETHYL, 0), new CompressorRecipes.CompressorRecipe(1000, new FluidStack(Fluids.PERFLUOROMETHYL, 1000, 1), 50)
      );
      recipes.put(
         new Tuple.Pair<>(Fluids.PERFLUOROMETHYL, 1), new CompressorRecipes.CompressorRecipe(1000, new FluidStack(Fluids.PERFLUOROMETHYL_COLD, 1000, 0), 50)
      );
   }

   public static HashMap getRecipes() {
      HashMap<Object, Object> recipes = new HashMap<>();

      for (Entry<Tuple.Pair<FluidType, Integer>, CompressorRecipes.CompressorRecipe> entry : CompressorRecipes.recipes.entrySet()) {
         ItemStack input = ItemFluidIcon.make(entry.getKey().getKey(), entry.getValue().inputAmount, entry.getKey().getValue());
         ItemStack output = ItemFluidIcon.make(entry.getValue().output);
         if (input.getItemDamage() != output.getItemDamage()) {
            recipes.put(input, output);
         }
      }

      return recipes;
   }

   @Override
   public String getFileName() {
      return "hbmCompressor.json";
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
   public void readRecipe(JsonElement recipe) {
      JsonObject obj = recipe.getAsJsonObject();
      FluidStack input = readFluidStack(obj.get("input").getAsJsonArray());
      FluidStack output = readFluidStack(obj.get("output").getAsJsonArray());
      recipes.put(new Tuple.Pair<>(input.type, input.pressure), new CompressorRecipes.CompressorRecipe(input.fill, output));
   }

   @Override
   public void writeRecipe(Object recipe, JsonWriter writer) throws IOException {
      Entry<Tuple.Pair<FluidType, Integer>, CompressorRecipes.CompressorRecipe> entry = (Entry<Tuple.Pair<FluidType, Integer>, CompressorRecipes.CompressorRecipe>)recipe;
      writer.name("input");
      writeFluidStack(new FluidStack(entry.getKey().getKey(), entry.getValue().inputAmount, entry.getKey().getValue()), writer);
      writer.name("output");
      writeFluidStack(entry.getValue().output, writer);
   }

   public static class CompressorRecipe {
      public FluidStack output;
      public int inputAmount;
      public int duration;

      public CompressorRecipe(int input, FluidStack output, int duration) {
         this.output = output;
         this.inputAmount = input;
         this.duration = duration;
      }

      public CompressorRecipe(int input, FluidStack output) {
         this(input, output, 100);
      }
   }
}

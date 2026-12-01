// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/inventory/recipes/AtmosphereRecipes.java（1:1，仅重写包名）
package com.hbm.hashup.space.inventory.recipes;

import com.google.gson.JsonElement;
import com.google.gson.stream.JsonWriter;
import com.hbm.inventory.FluidStack;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.recipes.loader.SerializableRecipe;
import com.hbm.items.machine.ItemFluidIcon;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map.Entry;
import com.hbm.hashup.space.content.SpaceFluids;

public class AtmosphereRecipes extends SerializableRecipe {
   private static HashMap<FluidStack, AtmosphereRecipes.AtmosphereRecipe> recipes = new LinkedHashMap<>();

   @Override
   public void registerDefaults() {
      recipes.put(
         new FluidStack(SpaceFluids.LITHCARBONATE, 32000),
         new AtmosphereRecipes.AtmosphereRecipe(new FluidStack(SpaceFluids.LITHYDRO, 16000), new FluidStack(SpaceFluids.DUNAAIR, 256000))
      );
   }

   public static AtmosphereRecipes.AtmosphereRecipe getOutput(FluidStack type) {
      return recipes.get(type);
   }

   public static HashMap<FluidStack, AtmosphereRecipes.AtmosphereRecipe> getRecipesMap() {
      return recipes;
   }

   public static HashMap<Object[], Object> getRecipes() {
      HashMap<Object[], Object> map = new HashMap<>();

      for (Entry<FluidStack, AtmosphereRecipes.AtmosphereRecipe> recipe : recipes.entrySet()) {
         FluidStack output = recipe.getKey();
         List<Object> objects = new ArrayList<>();

         for (FluidStack fluidStack : recipe.getValue().inputFluids) {
            objects.add(ItemFluidIcon.make(fluidStack));
         }

         map.put(objects.toArray(), ItemFluidIcon.make(output));
      }

      return map;
   }

   @Override
   public String getFileName() {
      return "hbmAtmosphere.json";
   }

   @Override
   public Object getRecipeObject() {
      return recipes;
   }

   @Override
   public void readRecipe(JsonElement recipe) {
   }

   @Override
   public void writeRecipe(Object recipe, JsonWriter writer) throws IOException {
   }

   @Override
   public void deleteRecipes() {
      recipes.clear();
   }

   public static class AtmosphereRecipe {
      public FluidStack[] inputFluids;

      public AtmosphereRecipe(FluidStack inputA, FluidStack inputB) {
         this.inputFluids = new FluidStack[]{inputA, inputB};
      }
   }
}

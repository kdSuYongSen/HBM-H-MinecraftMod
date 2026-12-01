// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/inventory/recipes/AlkylationRecipes.java（1:1，仅重写包名）
package com.hbm.hashup.space.inventory.recipes;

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
import com.hbm.hashup.space.content.SpaceFluids;

public class AlkylationRecipes extends SerializableRecipe {
   private static HashMap<FluidType, Tuple.Triplet<FluidStack, FluidStack, FluidStack>> recipes = new HashMap<>();

   @Override
   public void registerDefaults() {
      recipes.put(
         SpaceFluids.CHLOROMETHANE,
         new Tuple.Triplet<>(new FluidStack(Fluids.NONE, 0), new FluidStack(Fluids.UNSATURATEDS, 75), new FluidStack(Fluids.CHLORINE, 25))
      );
      recipes.put(
         Fluids.UNSATURATEDS, new Tuple.Triplet<>(new FluidStack(Fluids.NONE, 0), new FluidStack(Fluids.AROMATICS, 70), new FluidStack(Fluids.PETROLEUM, 30))
      );
      recipes.put(
         Fluids.AROMATICS,
         new Tuple.Triplet<>(new FluidStack(Fluids.RADIOSOLVENT, 40), new FluidStack(Fluids.XYLENE, 100), new FluidStack(Fluids.CHLORINE, 10))
      );
      recipes.put(
         Fluids.PETROLEUM,
         new Tuple.Triplet<>(new FluidStack(Fluids.SULFURIC_ACID, 50), new FluidStack(Fluids.LIGHTOIL, 50), new FluidStack(Fluids.PEROXIDE, 20))
      );
      recipes.put(
         Fluids.XYLENE, new Tuple.Triplet<>(new FluidStack(SpaceFluids.CCL, 60), new FluidStack(Fluids.REFORMGAS, 100), new FluidStack(SpaceFluids.CHLOROMETHANE, 50))
      );
      recipes.put(
         SpaceFluids.CHLOROETHANE,
         new Tuple.Triplet<>(new FluidStack(Fluids.UNSATURATEDS, 60), new FluidStack(SpaceFluids.CBENZ, 70), new FluidStack(SpaceFluids.CHLOROMETHANE, 10))
      );
   }

   public static Tuple.Triplet<FluidStack, FluidStack, FluidStack> getOutput(FluidType type) {
      return recipes.get(type);
   }

   public static HashMap<Object, Object[]> getRecipes() {
      HashMap<Object, Object[]> map = new HashMap<>();

      for (Entry<FluidType, Tuple.Triplet<FluidStack, FluidStack, FluidStack>> recipe : recipes.entrySet()) {
         ItemStack[] inputs = recipe.getValue().getX().type == Fluids.NONE
            ? new ItemStack[]{ItemFluidIcon.make(recipe.getKey(), 1000)}
            : new ItemStack[]{ItemFluidIcon.make(recipe.getKey(), 1000), ItemFluidIcon.make(recipe.getValue().getX().type, recipe.getValue().getX().fill * 10)};
         map.put(
            inputs,
            new ItemStack[]{
               ItemFluidIcon.make(recipe.getValue().getY().type, recipe.getValue().getY().fill * 10),
               ItemFluidIcon.make(recipe.getValue().getZ().type, recipe.getValue().getZ().fill * 10)
            }
         );
      }

      return map;
   }

   @Override
   public String getFileName() {
      return "hbmAlkylation.json";
   }

   @Override
   public Object getRecipeObject() {
      return recipes;
   }

   @Override
   public void readRecipe(JsonElement recipe) {
      JsonObject obj = (JsonObject)recipe;
      FluidType input = Fluids.fromName(obj.get("input").getAsString());
      FluidStack acid = readFluidStack(obj.get("acid").getAsJsonArray());
      FluidStack output1 = readFluidStack(obj.get("output1").getAsJsonArray());
      FluidStack output2 = readFluidStack(obj.get("output2").getAsJsonArray());
      recipes.put(input, new Tuple.Triplet<>(acid, output1, output2));
   }

   @Override
   public void writeRecipe(Object recipe, JsonWriter writer) throws IOException {
      Entry<FluidType, Tuple.Triplet<FluidStack, FluidStack, FluidStack>> rec = (Entry<FluidType, Tuple.Triplet<FluidStack, FluidStack, FluidStack>>)recipe;
      writer.name("input").value(rec.getKey().getName());
      writer.name("acid");
      writeFluidStack(rec.getValue().getX(), writer);
      writer.name("output1");
      writeFluidStack(rec.getValue().getY(), writer);
      writer.name("output2");
      writeFluidStack(rec.getValue().getZ(), writer);
   }

   @Override
   public void deleteRecipes() {
      recipes.clear();
   }
}

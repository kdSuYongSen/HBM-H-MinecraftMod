// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/inventory/recipes/CryoRecipes.java（1:1，仅重写包名）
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

public class CryoRecipes extends SerializableRecipe {
   private static HashMap<FluidType, Tuple.Quartet<FluidStack, FluidStack, FluidStack, FluidStack>> recipes = new HashMap<>();

   @Override
   public void registerDefaults() {
      recipes.put(
         SpaceFluids.EARTHAIR,
         new Tuple.Quartet<>(
            new FluidStack(SpaceFluids.NITROGEN, 60), new FluidStack(Fluids.OXYGEN, 25), new FluidStack(SpaceFluids.KRYPTON, 10), new FluidStack(Fluids.CARBONDIOXIDE, 5)
         )
      );
      recipes.put(
         SpaceFluids.TEKTOAIR,
         new Tuple.Quartet<>(
            new FluidStack(SpaceFluids.CHLOROMETHANE, 55), new FluidStack(Fluids.CHLORINE, 25), new FluidStack(Fluids.GAS, 15), new FluidStack(SpaceFluids.HCL, 5)
         )
      );
      recipes.put(
         SpaceFluids.JOOLGAS,
         new Tuple.Quartet<>(
            new FluidStack(Fluids.HELIUM3, 40), new FluidStack(Fluids.HYDROGEN, 30), new FluidStack(Fluids.CHLORINE, 20), new FluidStack(SpaceFluids.NEON, 10)
         )
      );
      recipes.put(
         SpaceFluids.NGAS,
         new Tuple.Quartet<>(
            new FluidStack(Fluids.GAS, 45), new FluidStack(SpaceFluids.AMMONIA, 25), new FluidStack(Fluids.UNSATURATEDS, 15), new FluidStack(Fluids.XENON, 15)
         )
      );
      recipes.put(
         SpaceFluids.UGAS,
         new Tuple.Quartet<>(
            new FluidStack(Fluids.OXYGEN, 45), new FluidStack(SpaceFluids.NITROGEN, 25), new FluidStack(SpaceFluids.METHANOL, 15), new FluidStack(Fluids.AROMATICS, 15)
         )
      );
      recipes.put(
         SpaceFluids.SARNUSGAS,
         new Tuple.Quartet<>(
            new FluidStack(Fluids.HYDROGEN, 45), new FluidStack(Fluids.HELIUM3, 35), new FluidStack(Fluids.GAS, 15), new FluidStack(SpaceFluids.NITROGEN, 5)
         )
      );
      recipes.put(
         SpaceFluids.EVEAIR,
         new Tuple.Quartet<>(
            new FluidStack(SpaceFluids.KMnO4, 40), new FluidStack(Fluids.MERCURY, 35), new FluidStack(Fluids.XENON, 15), new FluidStack(SpaceFluids.AMMONIA, 10)
         )
      );
      recipes.put(
         SpaceFluids.DUNAAIR,
         new Tuple.Quartet<>(
            new FluidStack(Fluids.CARBONDIOXIDE, 70), new FluidStack(SpaceFluids.NITROGEN, 15), new FluidStack(SpaceFluids.ARGON, 10), new FluidStack(Fluids.OXYGEN, 5)
         )
      );
   }

   public static Tuple.Quartet<FluidStack, FluidStack, FluidStack, FluidStack> getOutput(FluidType type) {
      return recipes.get(type);
   }

   public static HashMap<Object, Object> getCryoRecipes() {
      HashMap<Object, Object> map = new HashMap<>();

      for (Entry<FluidType, Tuple.Quartet<FluidStack, FluidStack, FluidStack, FluidStack>> recipe : recipes.entrySet()) {
         map.put(
            ItemFluidIcon.make(recipe.getKey(), 1000),
            new ItemStack[]{
               ItemFluidIcon.make(recipe.getValue().getW().type, recipe.getValue().getW().fill * 10),
               ItemFluidIcon.make(recipe.getValue().getX().type, recipe.getValue().getX().fill * 10),
               ItemFluidIcon.make(recipe.getValue().getY().type, recipe.getValue().getY().fill * 10),
               ItemFluidIcon.make(recipe.getValue().getZ().type, recipe.getValue().getZ().fill * 10)
            }
         );
      }

      return map;
   }

   @Override
   public String getFileName() {
      return "hbmCryodistillator.json";
   }

   @Override
   public Object getRecipeObject() {
      return recipes;
   }

   @Override
   public void readRecipe(JsonElement recipe) {
      JsonObject obj = (JsonObject)recipe;
      FluidType input = Fluids.fromName(obj.get("input").getAsString());
      FluidStack output1 = readFluidStack(obj.get("output1").getAsJsonArray());
      FluidStack output2 = readFluidStack(obj.get("output2").getAsJsonArray());
      FluidStack output3 = readFluidStack(obj.get("output3").getAsJsonArray());
      FluidStack output4 = readFluidStack(obj.get("output4").getAsJsonArray());
      recipes.put(input, new Tuple.Quartet<>(output1, output2, output3, output4));
   }

   @Override
   public void writeRecipe(Object recipe, JsonWriter writer) throws IOException {
      Entry<FluidType, Tuple.Quartet<FluidStack, FluidStack, FluidStack, FluidStack>> rec = (Entry<FluidType, Tuple.Quartet<FluidStack, FluidStack, FluidStack, FluidStack>>)recipe;
      writer.name("input").value(rec.getKey().getName());
      writer.name("output1");
      writeFluidStack(rec.getValue().getW(), writer);
      writer.name("output2");
      writeFluidStack(rec.getValue().getZ(), writer);
      writer.name("output3");
      writeFluidStack(rec.getValue().getY(), writer);
      writer.name("output4");
      writeFluidStack(rec.getValue().getX(), writer);
   }

   @Override
   public void deleteRecipes() {
      recipes.clear();
   }
}

// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/inventory/recipes/VacuumCircuitRecipes.java（1:1，仅重写包名）
package com.hbm.hashup.space.inventory.recipes;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.stream.JsonWriter;
import com.hbm.inventory.RecipesCommon;
import com.hbm.inventory.recipes.loader.SerializableRecipe;
import com.hbm.items.ModItems;
import com.hbm.items.machine.ItemCircuit;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import net.minecraft.item.ItemStack;

public class VacuumCircuitRecipes extends SerializableRecipe {
   public static List<VacuumCircuitRecipes.VacuumCircuitRecipe> recipes = new ArrayList<>();
   public static HashSet<RecipesCommon.AStack> wafer = new HashSet<>();
   public static HashSet<RecipesCommon.AStack> pcb = new HashSet<>();

   @Override
   public void registerDefaults() {
      recipes.add(
         new VacuumCircuitRecipes.VacuumCircuitRecipe(
            new ItemStack(ModItems.circuit, 1, ItemCircuit.EnumCircuitType.BASIC.ordinal()),
            200,
            250L,
            new RecipesCommon.AStack[]{new RecipesCommon.ComparableStack(ModItems.circuit, 4, ItemCircuit.EnumCircuitType.CHIP)},
            new RecipesCommon.AStack[]{
               new RecipesCommon.ComparableStack(ModItems.circuit, 1, ItemCircuit.EnumCircuitType.PCB),
               new RecipesCommon.ComparableStack(ModItems.circuit, 2, ItemCircuit.EnumCircuitType.CAPACITOR)
            }
         )
      );
      recipes.add(
         new VacuumCircuitRecipes.VacuumCircuitRecipe(
            new ItemStack(ModItems.circuit, 1, ItemCircuit.EnumCircuitType.ADVANCED.ordinal()),
            400,
            1000L,
            new RecipesCommon.AStack[]{new RecipesCommon.ComparableStack(ModItems.circuit, 1, ItemCircuit.EnumCircuitType.CHIP)},
            new RecipesCommon.AStack[]{
               new RecipesCommon.ComparableStack(ModItems.circuit, 1, ItemCircuit.EnumCircuitType.BASIC),
               new RecipesCommon.ComparableStack(ModItems.circuit, 2, ItemCircuit.EnumCircuitType.CAPACITOR)
            }
         )
      );
      recipes.add(
         new VacuumCircuitRecipes.VacuumCircuitRecipe(
            new ItemStack(ModItems.circuit, 1, ItemCircuit.EnumCircuitType.QUANTUM.ordinal()),
            800,
            25000L,
            new RecipesCommon.AStack[]{
               new RecipesCommon.ComparableStack(ModItems.circuit, 2, ItemCircuit.EnumCircuitType.CHIP),
               new RecipesCommon.ComparableStack(ModItems.circuit, 1, ItemCircuit.EnumCircuitType.CHIP_BISMOID)
            },
            new RecipesCommon.AStack[]{
               new RecipesCommon.ComparableStack(ModItems.circuit, 1, ItemCircuit.EnumCircuitType.ADVANCED),
               new RecipesCommon.ComparableStack(ModItems.circuit, 2, ItemCircuit.EnumCircuitType.CAPACITOR_TANTALIUM)
            }
         )
      );
   }

   public static VacuumCircuitRecipes.VacuumCircuitRecipe getRecipe(ItemStack[] inputs) {
      for (VacuumCircuitRecipes.VacuumCircuitRecipe recipe : recipes) {
         if (matchesIngredients(new ItemStack[]{inputs[0], inputs[1]}, recipe.wafer) && matchesIngredients(new ItemStack[]{inputs[2], inputs[3]}, recipe.pcb)) {
            return recipe;
         }
      }

      return null;
   }

   public static HashMap getRecipes() {
      HashMap<Object, Object> recipes = new HashMap<>();

      for (VacuumCircuitRecipes.VacuumCircuitRecipe recipe : VacuumCircuitRecipes.recipes) {
         List ingredients = new ArrayList();

         for (RecipesCommon.AStack stack : recipe.wafer) {
            ingredients.add(stack);
         }

         for (RecipesCommon.AStack stack : recipe.pcb) {
            ingredients.add(stack);
         }

         recipes.put(ingredients.toArray(), recipe.output);
      }

      return recipes;
   }

   @Override
   public String getFileName() {
      return "hbmVacuumCircuit.json";
   }

   @Override
   public Object getRecipeObject() {
      return recipes;
   }

   @Override
   public void deleteRecipes() {
      recipes.clear();
      wafer.clear();
      pcb.clear();
   }

   @Override
   public void readRecipe(JsonElement recipe) {
      JsonObject obj = (JsonObject)recipe;
      RecipesCommon.AStack[] wafer = readAStackArray(obj.get("wafer").getAsJsonArray());
      RecipesCommon.AStack[] pcb = readAStackArray(obj.get("pcb").getAsJsonArray());
      ItemStack output = readItemStack(obj.get("output").getAsJsonArray());
      int duration = obj.get("duration").getAsInt();
      long consumption = obj.get("consumption").getAsLong();
      recipes.add(new VacuumCircuitRecipes.VacuumCircuitRecipe(output, duration, consumption, wafer, pcb));
   }

   @Override
   public void writeRecipe(Object obj, JsonWriter writer) throws IOException {
      VacuumCircuitRecipes.VacuumCircuitRecipe recipe = (VacuumCircuitRecipes.VacuumCircuitRecipe)obj;
      writer.name("wafer").beginArray();

      for (RecipesCommon.AStack aStack : recipe.wafer) {
         writeAStack(aStack, writer);
      }

      writer.endArray();
      writer.name("pcb").beginArray();

      for (RecipesCommon.AStack aStack : recipe.pcb) {
         writeAStack(aStack, writer);
      }

      writer.endArray();
      writer.name("output");
      writeItemStack(recipe.output, writer);
      writer.name("duration").value(recipe.duration);
      writer.name("consumption").value(recipe.consumption);
   }

   public static class VacuumCircuitRecipe {
      public RecipesCommon.AStack[] wafer;
      public RecipesCommon.AStack[] pcb;
      public ItemStack output;
      public int duration;
      public long consumption;

      public VacuumCircuitRecipe(ItemStack output, int duration, long consumption, RecipesCommon.AStack[] wafer, RecipesCommon.AStack[] pcb) {
         this.wafer = wafer;
         this.pcb = pcb;
         this.output = output;
         this.duration = duration;
         this.consumption = consumption;

         for (RecipesCommon.AStack t : wafer) {
            VacuumCircuitRecipes.wafer.add(t);
         }

         for (RecipesCommon.AStack t : pcb) {
            VacuumCircuitRecipes.pcb.add(t);
         }
      }
   }
}

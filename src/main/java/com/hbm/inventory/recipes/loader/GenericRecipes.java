package com.hbm.inventory.recipes.loader;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.stream.JsonWriter;
import com.hbm.inventory.FluidStack;
import com.hbm.inventory.RecipesCommon;
import com.hbm.util.ItemStackUtil;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Random;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.WeightedRandom;
import net.minecraft.util.WeightedRandom.Item;

public abstract class GenericRecipes<T extends GenericRecipe> extends SerializableRecipe {
   public static final Random RNG = new Random();
   public static final String POOL_PREFIX_ALT = "alt.";
   public static final String POOL_PREFIX_DISCOVER = "discover.";
   public static final String POOL_PREFIX_SECRET = "secret.";
   public static final String POOL_PREFIX_528 = "528.";
   public List<T> recipeOrderedList = new ArrayList<>();
   public HashMap<String, T> recipeNameMap = new HashMap<>();
   public static HashMap<String, List<String>> blueprintPools = new HashMap<>();
   public static HashMap<String, GenericRecipe> nameToRecipeGlobal = new HashMap<>();
   public HashMap<String, List<GenericRecipe>> autoSwitchGroups = new HashMap<>();

   public abstract int inputItemLimit();

   public abstract int inputFluidLimit();

   public abstract int outputItemLimit();

   public abstract int outputFluidLimit();

   public boolean hasDuration() {
      return true;
   }

   public boolean hasPower() {
      return true;
   }

   public static void addToPool(String pool, GenericRecipe recipe) {
      List<String> list = blueprintPools.get(pool);
      if (list == null) {
         list = new ArrayList<>();
         blueprintPools.put(pool, list);
      }

      list.add(recipe.name);
   }

   public void addToGroup(String group, GenericRecipe recipe) {
      List<GenericRecipe> list = this.autoSwitchGroups.get(group);
      if (list == null) {
         list = new ArrayList<>();
      }

      list.add(recipe);
      this.autoSwitchGroups.put(group, list);
   }

   public static void clearPools() {
      blueprintPools.clear();
      nameToRecipeGlobal.clear();
   }

   @Override
   public Object getRecipeObject() {
      return this.recipeOrderedList;
   }

   @Override
   public void deleteRecipes() {
      this.recipeOrderedList.clear();
      this.recipeNameMap.clear();
      this.autoSwitchGroups.clear();
   }

   public void register(T recipe) {
      this.recipeOrderedList.add(recipe);
      if (this.recipeNameMap.containsKey(recipe.name)) {
         throw new IllegalStateException("Recipe " + recipe.name + " has been registered with a duplicate ID!");
      } else {
         this.recipeNameMap.put(recipe.name, recipe);
         nameToRecipeGlobal.put(recipe.name, recipe);
      }
   }

   @Override
   public void readRecipe(JsonElement element) {
      JsonObject obj = (JsonObject)element;
      T recipe = this.instantiateRecipe(obj.get("name").getAsString());
      if (this.inputItemLimit() > 0 && obj.has("inputItem")) {
         recipe.inputItem = readAStackArray(obj.get("inputItem").getAsJsonArray());
      }

      if (this.inputFluidLimit() > 0 && obj.has("inputFluid")) {
         recipe.inputFluid = readFluidArray(obj.get("inputFluid").getAsJsonArray());
      }

      if (this.outputItemLimit() > 0 && obj.has("outputItem")) {
         recipe.outputItem = this.readOutputArray(obj.get("outputItem").getAsJsonArray());
      }

      if (this.outputFluidLimit() > 0 && obj.has("outputFluid")) {
         recipe.outputFluid = readFluidArray(obj.get("outputFluid").getAsJsonArray());
      }

      if (this.hasDuration()) {
         recipe.setDuration(obj.get("duration").getAsInt());
      }

      if (this.hasPower()) {
         recipe.setPower(obj.get("power").getAsLong());
      }

      if (obj.has("icon")) {
         recipe.setIcon(readItemStack(obj.get("icon").getAsJsonArray()));
      }

      if (obj.has("named") && obj.get("named").getAsBoolean()) {
         recipe.setNamed();
      }

      if (obj.has("blueprintpool")) {
         recipe.setPoolsAllow528(obj.get("blueprintpool").getAsString().split(":"));
      }

      if (obj.has("nameWrapper")) {
         recipe.setNameWrapper(obj.get("nameWrapper").getAsString());
      }

      if (obj.has("autoSwitchGroup")) {
         recipe.setGroup(obj.get("autoSwitchGroup").getAsString(), this);
      }

      this.readExtraData(element, recipe);
      this.register(recipe);
   }

   public abstract T instantiateRecipe(String var1);

   public void readExtraData(JsonElement element, T recipe) {
   }

   @Override
   public void writeRecipe(Object recipeObject, JsonWriter writer) throws IOException {
      T recipe = (T)recipeObject;
      writer.name("name").value(recipe.name);
      if (this.inputItemLimit() > 0 && recipe.inputItem != null) {
         writer.name("inputItem").beginArray();

         for (RecipesCommon.AStack stack : recipe.inputItem) {
            writeAStack(stack, writer);
         }

         writer.endArray();
      }

      if (this.inputFluidLimit() > 0 && recipe.inputFluid != null) {
         writer.name("inputFluid").beginArray();

         for (FluidStack stack : recipe.inputFluid) {
            writeFluidStack(stack, writer);
         }

         writer.endArray();
      }

      if (this.outputItemLimit() > 0 && recipe.outputItem != null) {
         writer.name("outputItem").beginArray();

         for (GenericRecipes.IOutput stack : recipe.outputItem) {
            stack.serialize(writer);
         }

         writer.endArray();
      }

      if (this.outputFluidLimit() > 0 && recipe.outputFluid != null) {
         writer.name("outputFluid").beginArray();

         for (FluidStack stack : recipe.outputFluid) {
            writeFluidStack(stack, writer);
         }

         writer.endArray();
      }

      if (this.hasDuration()) {
         writer.name("duration").value(recipe.duration);
      }

      if (this.hasPower()) {
         writer.name("power").value(recipe.power);
      }

      if (recipe.writeIcon) {
         writer.name("icon");
         writeItemStack(recipe.icon, writer);
      }

      if (recipe.customLocalization) {
         writer.name("named").value(true);
      }

      if (recipe.nameWrapper != null) {
         writer.name("nameWrapper").value(recipe.nameWrapper);
      }

      if (recipe.blueprintPools != null && recipe.blueprintPools.length > 0) {
         writer.name("blueprintpool").value(String.join(":", recipe.blueprintPools));
      }

      if (recipe.autoSwitchGroup != null) {
         writer.name("autoSwitchGroup").value(recipe.autoSwitchGroup);
      }

      this.writeExtraData(recipe, writer);
   }

   public void writeExtraData(T recipe, JsonWriter writer) throws IOException {
   }

   public GenericRecipes.IOutput[] readOutputArray(JsonArray array) {
      GenericRecipes.IOutput[] output = new GenericRecipes.IOutput[array.size()];
      int index = 0;

      for (JsonElement element : array) {
         JsonArray arrayElement = element.getAsJsonArray();
         String type = arrayElement.get(0).getAsString();
         if ("single".equals(type)) {
            GenericRecipes.ChanceOutput co = new GenericRecipes.ChanceOutput();
            co.deserialize(arrayElement);
            output[index] = co;
         } else {
            if (!"multi".equals(type)) {
               throw new IllegalArgumentException("Invalid IOutput type '" + type + "', expected 'single' or 'multi' for recipe " + array.toString());
            }

            GenericRecipes.ChanceOutputMulti com = new GenericRecipes.ChanceOutputMulti();
            com.deserialize(arrayElement);
            output[index] = com;
         }

         index++;
      }

      return output;
   }

   public static class ChanceOutput extends Item implements GenericRecipes.IOutput {
      public ItemStack stack;
      public float chance = 1.0F;

      public ChanceOutput() {
         super(0);
      }

      public ChanceOutput(ItemStack stack) {
         this(stack, 1.0F, 0);
      }

      public ChanceOutput(ItemStack stack, int weight) {
         this(stack, 1.0F, weight);
      }

      public ChanceOutput(ItemStack stack, float chance) {
         this(stack, chance, 0);
      }

      public ChanceOutput(ItemStack stack, float chance, int weight) {
         super(weight);
         this.stack = stack;
         this.chance = chance;
      }

      @Override
      public ItemStack collapse() {
         if (this.chance >= 1.0F) {
            return this.getSingle();
         } else {
            int finalSize = 0;

            for (int i = 0; i < this.stack.stackSize; i++) {
               if (GenericRecipes.RNG.nextFloat() <= this.chance) {
                  finalSize++;
               }
            }

            if (finalSize <= 0) {
               return null;
            } else {
               ItemStack finalStack = this.getSingle();
               finalStack.stackSize = finalSize;
               return finalStack;
            }
         }
      }

      @Override
      public ItemStack getSingle() {
         return this.stack.copy();
      }

      @Override
      public boolean possibleMultiOutput() {
         return false;
      }

      @Override
      public ItemStack[] getAllPossibilities() {
         return new ItemStack[]{
            this.chance >= 1.0F
               ? this.getSingle()
               : ItemStackUtil.addTooltipToStack(this.getSingle(), EnumChatFormatting.RED + "" + (int)(this.chance * 1000.0F) / 10.0F + "%")
         };
      }

      @Override
      public void serialize(JsonWriter writer) throws IOException {
         boolean standardStack = this.chance >= 1.0F && this.itemWeight == 0;
         writer.beginArray();
         writer.setIndent("");
         if (this.itemWeight == 0) {
            writer.value("single");
         }

         SerializableRecipe.writeItemStack(this.stack, writer);
         writer.setIndent("");
         if (!standardStack) {
            writer.value(this.chance);
            if (this.itemWeight > 0) {
               writer.value(this.itemWeight);
            }
         }

         writer.endArray();
         writer.setIndent("  ");
      }

      @Override
      public void deserialize(JsonArray array) {
         if (array.get(0).isJsonPrimitive()) {
            this.stack = SerializableRecipe.readItemStack(array.get(1).getAsJsonArray());
            if (array.size() > 2) {
               this.chance = array.get(2).getAsFloat();
            }
         } else {
            this.stack = SerializableRecipe.readItemStack(array.get(0).getAsJsonArray());
            if (array.size() > 1) {
               this.chance = array.get(1).getAsFloat();
            }

            if (array.size() > 2) {
               this.itemWeight = array.get(2).getAsInt();
            }
         }
      }

      @Override
      public String[] getLabel() {
         return new String[]{
            EnumChatFormatting.GRAY
               + ""
               + this.stack.stackSize
               + "x "
               + this.stack.getDisplayName()
               + (this.chance >= 1.0F ? "" : " (" + (int)(this.chance * 1000.0F) / 10.0F + "%)")
         };
      }
   }

   public static class ChanceOutputMulti implements GenericRecipes.IOutput {
      public List<GenericRecipes.ChanceOutput> pool = new ArrayList<>();

      public ChanceOutputMulti(GenericRecipes.ChanceOutput... out) {
         for (GenericRecipes.ChanceOutput output : out) {
            this.pool.add(output);
         }
      }

      @Override
      public ItemStack collapse() {
         return ((GenericRecipes.ChanceOutput)WeightedRandom.getRandomItem(GenericRecipes.RNG, this.pool)).collapse();
      }

      @Override
      public boolean possibleMultiOutput() {
         return this.pool.size() > 1;
      }

      @Override
      public ItemStack getSingle() {
         return this.possibleMultiOutput() ? null : this.pool.get(0).getSingle();
      }

      @Override
      public ItemStack[] getAllPossibilities() {
         ItemStack[] outputs = new ItemStack[this.pool.size()];
         int totalWeight = WeightedRandom.getTotalWeight(this.pool);

         for (int i = 0; i < outputs.length; i++) {
            GenericRecipes.ChanceOutput out = this.pool.get(i);
            float chance = (float)out.itemWeight / totalWeight;
            outputs[i] = chance >= 1.0F
               ? out.getAllPossibilities()[0]
               : ItemStackUtil.addTooltipToStack(out.getAllPossibilities()[0], EnumChatFormatting.RED + "" + (int)(chance * 1000.0F) / 10.0F + "%");
         }

         return outputs;
      }

      @Override
      public void serialize(JsonWriter writer) throws IOException {
         writer.beginArray();
         writer.value("multi");

         for (GenericRecipes.ChanceOutput output : this.pool) {
            output.serialize(writer);
         }

         writer.endArray();
      }

      @Override
      public void deserialize(JsonArray array) {
         for (JsonElement element : array) {
            if (!element.isJsonPrimitive()) {
               GenericRecipes.ChanceOutput output = new GenericRecipes.ChanceOutput();
               output.deserialize(element.getAsJsonArray());
               this.pool.add(output);
            }
         }
      }

      @Override
      public String[] getLabel() {
         String[] label = new String[this.pool.size() + 1];
         label[0] = "One of:";
         int totalWeight = WeightedRandom.getTotalWeight(this.pool);

         for (int i = 1; i < label.length; i++) {
            GenericRecipes.ChanceOutput output = this.pool.get(i - 1);
            float chance = (float)output.itemWeight / totalWeight * output.chance;
            label[i] = "  "
               + EnumChatFormatting.GRAY
               + output.stack.stackSize
               + "x "
               + output.stack.getDisplayName()
               + " ("
               + (int)(chance * 1000.0F) / 10.0F
               + "%)";
         }

         return label;
      }
   }

   public interface IOutput {
      boolean possibleMultiOutput();

      ItemStack collapse();

      ItemStack getSingle();

      ItemStack[] getAllPossibilities();

      void serialize(JsonWriter var1) throws IOException;

      void deserialize(JsonArray var1);

      String[] getLabel();
   }
}

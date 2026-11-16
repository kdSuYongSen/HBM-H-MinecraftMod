package com.hbm.inventory.recipes;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.stream.JsonWriter;
import com.hbm.inventory.OreDictManager;
import com.hbm.inventory.RecipesCommon;
import com.hbm.inventory.recipes.loader.SerializableRecipe;
import com.hbm.items.ItemEnums;
import com.hbm.items.ModItems;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;

public class ParticleAcceleratorRecipes extends SerializableRecipe {
   public static final List<ParticleAcceleratorRecipes.ParticleAcceleratorRecipe> recipes = new ArrayList<>();

   @Override
   public void registerDefaults() {
      recipes.add(
         new ParticleAcceleratorRecipes.ParticleAcceleratorRecipe(
            new RecipesCommon.ComparableStack(ModItems.particle_hydrogen),
            new RecipesCommon.ComparableStack(ModItems.particle_copper),
            300,
            new ItemStack(ModItems.particle_amat),
            null
         )
      );
      recipes.add(
         new ParticleAcceleratorRecipes.ParticleAcceleratorRecipe(
            new RecipesCommon.ComparableStack(ModItems.particle_amat),
            new RecipesCommon.ComparableStack(ModItems.particle_amat),
            400,
            new ItemStack(ModItems.particle_aschrab),
            null
         )
      );
      recipes.add(
         new ParticleAcceleratorRecipes.ParticleAcceleratorRecipe(
            new RecipesCommon.ComparableStack(ModItems.particle_aschrab),
            new RecipesCommon.ComparableStack(ModItems.particle_aschrab),
            10000,
            new ItemStack(ModItems.particle_dark),
            null
         )
      );
      recipes.add(
         new ParticleAcceleratorRecipes.ParticleAcceleratorRecipe(
            new RecipesCommon.ComparableStack(ModItems.particle_hydrogen),
            new RecipesCommon.ComparableStack(ModItems.particle_amat),
            2500,
            new ItemStack(ModItems.particle_muon),
            null
         )
      );
      recipes.add(
         new ParticleAcceleratorRecipes.ParticleAcceleratorRecipe(
            new RecipesCommon.ComparableStack(ModItems.particle_hydrogen),
            new RecipesCommon.ComparableStack(ModItems.particle_lead),
            6500,
            new ItemStack(ModItems.particle_higgs),
            null
         )
      );
      recipes.add(
         new ParticleAcceleratorRecipes.ParticleAcceleratorRecipe(
            new RecipesCommon.ComparableStack(ModItems.particle_muon),
            new RecipesCommon.ComparableStack(ModItems.particle_higgs),
            5000,
            new ItemStack(ModItems.particle_tachyon),
            null
         )
      );
      recipes.add(
         new ParticleAcceleratorRecipes.ParticleAcceleratorRecipe(
            new RecipesCommon.ComparableStack(ModItems.particle_muon),
            new RecipesCommon.ComparableStack(ModItems.particle_dark),
            12500,
            new ItemStack(ModItems.particle_strange),
            null
         )
      );
      recipes.add(
         new ParticleAcceleratorRecipes.ParticleAcceleratorRecipe(
            new RecipesCommon.ComparableStack(ModItems.particle_strange),
            new RecipesCommon.ComparableStack(ModItems.powder_magic),
            12500,
            new ItemStack(ModItems.particle_sparkticle),
            new ItemStack(ModItems.dust)
         )
      );
      recipes.add(
         new ParticleAcceleratorRecipes.ParticleAcceleratorRecipe(
            new RecipesCommon.ComparableStack(ModItems.particle_sparkticle),
            new RecipesCommon.ComparableStack(ModItems.particle_higgs),
            70000,
            new ItemStack(ModItems.particle_digamma),
            null
         )
      );
      recipes.add(
         new ParticleAcceleratorRecipes.ParticleAcceleratorRecipe(
            new RecipesCommon.ComparableStack(ModItems.item_expensive, 1, ItemEnums.EnumExpensiveType.GOLD_DUST),
            new RecipesCommon.OreDictStack(OreDictManager.SBD.ingot()),
            10000,
            new ItemStack(ModItems.item_expensive, 1, ItemEnums.EnumExpensiveType.DEGENERATE_MATTER.ordinal()),
            null
         )
      );
      recipes.add(
         new ParticleAcceleratorRecipes.ParticleAcceleratorRecipe(
            new RecipesCommon.ComparableStack(Items.chicken),
            new RecipesCommon.ComparableStack(Items.chicken),
            100,
            new ItemStack(ModItems.nugget),
            new ItemStack(ModItems.nugget)
         )
      );
   }

   public static ParticleAcceleratorRecipes.ParticleAcceleratorRecipe getOutput(ItemStack input1, ItemStack input2) {
      for (ParticleAcceleratorRecipes.ParticleAcceleratorRecipe recipe : recipes) {
         if (recipe.input1.matchesRecipe(input1, true) && recipe.input2.matchesRecipe(input2, true)
            || recipe.input1.matchesRecipe(input2, true) && recipe.input2.matchesRecipe(input1, true)) {
            return recipe;
         }
      }

      return null;
   }

   public static HashMap getRecipes() {
      HashMap<Object[], Object> recipes = new HashMap<>();

      for (ParticleAcceleratorRecipes.ParticleAcceleratorRecipe entry : ParticleAcceleratorRecipes.recipes) {
         List<ItemStack> outputs = new ArrayList<>();
         if (entry.output1 != null) {
            outputs.add(entry.output1);
         }

         if (entry.output2 != null) {
            outputs.add(entry.output2);
         }

         recipes.put(new Object[]{entry.input1, entry.input2}, outputs.toArray(new ItemStack[0]));
      }

      return recipes;
   }

   @Override
   public String getFileName() {
      return "hbmParticleAccelerator.json";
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
      JsonObject obj = (JsonObject)recipe;
      int momentum = obj.get("momentum").getAsInt();
      RecipesCommon.AStack[] in = readAStackArray(obj.get("inputs").getAsJsonArray());
      ItemStack[] out = readItemStackArray(obj.get("outputs").getAsJsonArray());
      recipes.add(
         new ParticleAcceleratorRecipes.ParticleAcceleratorRecipe(in[0], in.length > 1 ? in[1] : null, momentum, out[0], out.length > 1 ? out[1] : null)
      );
   }

   @Override
   public void writeRecipe(Object recipe, JsonWriter writer) throws IOException {
      ParticleAcceleratorRecipes.ParticleAcceleratorRecipe rec = (ParticleAcceleratorRecipes.ParticleAcceleratorRecipe)recipe;
      writer.name("momentum").value(rec.momentum);
      writer.name("inputs").beginArray();
      writeAStack(rec.input1, writer);
      writeAStack(rec.input2, writer);
      writer.endArray();
      writer.name("outputs").beginArray();
      writeItemStack(rec.output1, writer);
      if (rec.output2 != null) {
         writeItemStack(rec.output2, writer);
      }

      writer.endArray();
   }

   public static class ParticleAcceleratorRecipe {
      public RecipesCommon.AStack input1;
      public RecipesCommon.AStack input2;
      public int momentum;
      public ItemStack output1;
      public ItemStack output2;

      public ParticleAcceleratorRecipe(RecipesCommon.AStack in1, RecipesCommon.AStack in2, int momentum, ItemStack out1, ItemStack out2) {
         this.input1 = in1;
         this.input2 = in2;
         this.momentum = momentum;
         this.output1 = out1;
         this.output2 = out2;
      }

      public boolean matchesRecipe(ItemStack in1, ItemStack in2) {
         return this.input1.matchesRecipe(in1, true) && this.input2.matchesRecipe(in2, true)
            || this.input1.matchesRecipe(in2, true) && this.input2.matchesRecipe(in1, true);
      }
   }
}

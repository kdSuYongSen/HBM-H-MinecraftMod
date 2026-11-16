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
import com.hbm.items.ItemEnums;
import com.hbm.items.ModItems;
import com.hbm.items.machine.ItemFluidIcon;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;

public class OutgasserRecipes extends SerializableRecipe {
   public static Map<RecipesCommon.AStack, OutgasserRecipes.OutgasserRecipe> recipes = new HashMap<>();

   @Override
   public void registerDefaults() {
      recipes.put(new RecipesCommon.OreDictStack(OreDictManager.LI.block()), new OutgasserRecipes.OutgasserRecipe(null, new FluidStack(Fluids.TRITIUM, 10000)));
      recipes.put(new RecipesCommon.OreDictStack(OreDictManager.LI.ingot()), new OutgasserRecipes.OutgasserRecipe(null, new FluidStack(Fluids.TRITIUM, 1000)));
      recipes.put(new RecipesCommon.OreDictStack(OreDictManager.LI.dust()), new OutgasserRecipes.OutgasserRecipe(null, new FluidStack(Fluids.TRITIUM, 1000)));
      recipes.put(new RecipesCommon.OreDictStack(OreDictManager.LI.dustTiny()), new OutgasserRecipes.OutgasserRecipe(null, new FluidStack(Fluids.TRITIUM, 100)));
      recipes.put(new RecipesCommon.OreDictStack(OreDictManager.GOLD.ingot()), new OutgasserRecipes.OutgasserRecipe(new ItemStack(ModItems.ingot_au198), null));
      recipes.put(
         new RecipesCommon.OreDictStack(OreDictManager.GOLD.nugget()), new OutgasserRecipes.OutgasserRecipe(new ItemStack(ModItems.nugget_au198), null)
      );
      recipes.put(new RecipesCommon.OreDictStack(OreDictManager.GOLD.dust()), new OutgasserRecipes.OutgasserRecipe(new ItemStack(ModItems.powder_au198), null));
      recipes.put(
         new RecipesCommon.OreDictStack(OreDictManager.TH232.ingot()), new OutgasserRecipes.OutgasserRecipe(new ItemStack(ModItems.ingot_thorium_fuel), null)
      );
      recipes.put(
         new RecipesCommon.OreDictStack(OreDictManager.TH232.nugget()), new OutgasserRecipes.OutgasserRecipe(new ItemStack(ModItems.nugget_thorium_fuel), null)
      );
      recipes.put(
         new RecipesCommon.OreDictStack(OreDictManager.TH232.billet()), new OutgasserRecipes.OutgasserRecipe(new ItemStack(ModItems.billet_thorium_fuel), null)
      );
      recipes.put(new RecipesCommon.ComparableStack(Blocks.brown_mushroom), new OutgasserRecipes.OutgasserRecipe(new ItemStack(ModBlocks.mush), null));
      recipes.put(new RecipesCommon.ComparableStack(Blocks.red_mushroom), new OutgasserRecipes.OutgasserRecipe(new ItemStack(ModBlocks.mush), null));
      recipes.put(new RecipesCommon.ComparableStack(Items.mushroom_stew), new OutgasserRecipes.OutgasserRecipe(new ItemStack(ModItems.glowing_stew), null));
      recipes.put(
         new RecipesCommon.OreDictStack(OreDictManager.COAL.gem()),
         new OutgasserRecipes.OutgasserRecipe(
            OreDictManager.DictFrame.fromOne(ModItems.oil_tar, ItemEnums.EnumTarType.COAL, 1), new FluidStack(Fluids.SYNGAS, 50)
         )
      );
      recipes.put(
         new RecipesCommon.OreDictStack(OreDictManager.COAL.dust()),
         new OutgasserRecipes.OutgasserRecipe(
            OreDictManager.DictFrame.fromOne(ModItems.oil_tar, ItemEnums.EnumTarType.COAL, 1), new FluidStack(Fluids.SYNGAS, 50)
         )
      );
      recipes.put(
         new RecipesCommon.OreDictStack(OreDictManager.COAL.block()),
         new OutgasserRecipes.OutgasserRecipe(
            OreDictManager.DictFrame.fromOne(ModItems.oil_tar, ItemEnums.EnumTarType.COAL, 9), new FluidStack(Fluids.SYNGAS, 500)
         )
      );
      recipes.put(
         new RecipesCommon.OreDictStack(OreDictManager.PVC.ingot()),
         new OutgasserRecipes.OutgasserRecipe(new ItemStack(ModItems.ingot_c4), new FluidStack(Fluids.COLLOID, 250))
      );
      recipes.put(
         new RecipesCommon.ComparableStack(OreDictManager.DictFrame.fromOne(ModItems.oil_tar, ItemEnums.EnumTarType.COAL)),
         new OutgasserRecipes.OutgasserRecipe(null, new FluidStack(Fluids.COALOIL, 100))
      );
      recipes.put(
         new RecipesCommon.ComparableStack(OreDictManager.DictFrame.fromOne(ModItems.oil_tar, ItemEnums.EnumTarType.WAX)),
         new OutgasserRecipes.OutgasserRecipe(null, new FluidStack(Fluids.RADIOSOLVENT, 100))
      );
   }

   public static OutgasserRecipes.OutgasserRecipe getOutput(ItemStack input) {
      RecipesCommon.ComparableStack comp = new RecipesCommon.ComparableStack(input).makeSingular();
      if (recipes.containsKey(comp)) {
         return recipes.get(comp);
      } else {
         String[] dictKeys = comp.getDictKeys();

         for (String key : dictKeys) {
            RecipesCommon.OreDictStack dict = new RecipesCommon.OreDictStack(key);
            if (recipes.containsKey(dict)) {
               return recipes.get(dict);
            }
         }

         return null;
      }
   }

   public static HashMap getRecipes() {
      HashMap<Object, Object[]> recipes = new HashMap<>();

      for (Entry<RecipesCommon.AStack, OutgasserRecipes.OutgasserRecipe> entry : OutgasserRecipes.recipes.entrySet()) {
         RecipesCommon.AStack input = entry.getKey();
         ItemStack solidOutput = entry.getValue().solidOutput;
         FluidStack fluidOutput = entry.getValue().liquidOutput;
         if (solidOutput != null && fluidOutput != null) {
            recipes.put(input, new Object[]{solidOutput, ItemFluidIcon.make(fluidOutput)});
         }

         if (solidOutput != null && fluidOutput == null) {
            recipes.put(input, new Object[]{solidOutput});
         }

         if (solidOutput == null && fluidOutput != null) {
            recipes.put(input, new Object[]{ItemFluidIcon.make(fluidOutput)});
         }
      }

      return recipes;
   }

   @Override
   public String getFileName() {
      return "hbmIrradiation.json";
   }

   @Override
   public Object getRecipeObject() {
      return recipes;
   }

   @Override
   public void readRecipe(JsonElement recipe) {
      JsonObject obj = (JsonObject)recipe;
      RecipesCommon.AStack input = readAStack(obj.get("input").getAsJsonArray());
      ItemStack solidOutput = null;
      FluidStack fluidOutput = null;
      if (obj.has("solidOutput")) {
         solidOutput = readItemStack(obj.get("solidOutput").getAsJsonArray());
      }

      if (obj.has("fluidOutput")) {
         fluidOutput = readFluidStack(obj.get("fluidOutput").getAsJsonArray());
      }

      OutgasserRecipes.OutgasserRecipe or = new OutgasserRecipes.OutgasserRecipe(solidOutput, fluidOutput);
      if (obj.has("fusionOnly") && obj.get("fusionOnly").getAsBoolean()) {
         or.fusionOnly();
      }

      if (solidOutput != null || fluidOutput != null) {
         recipes.put(input, or);
      }
   }

   @Override
   public void writeRecipe(Object recipe, JsonWriter writer) throws IOException {
      Entry<RecipesCommon.AStack, OutgasserRecipes.OutgasserRecipe> rec = (Entry<RecipesCommon.AStack, OutgasserRecipes.OutgasserRecipe>)recipe;
      writer.name("input");
      writeAStack(rec.getKey(), writer);
      if (rec.getValue().solidOutput != null) {
         writer.name("solidOutput");
         writeItemStack(rec.getValue().solidOutput, writer);
      }

      if (rec.getValue().liquidOutput != null) {
         writer.name("fluidOutput");
         writeFluidStack(rec.getValue().liquidOutput, writer);
      }

      writer.name("fusionOnly").value(rec.getValue().fusionOnly);
   }

   @Override
   public void deleteRecipes() {
      recipes.clear();
   }

   public static class OutgasserRecipe {
      public ItemStack solidOutput;
      public FluidStack liquidOutput;
      public boolean fusionOnly = false;

      public OutgasserRecipe(ItemStack solid, FluidStack liquid) {
         this.solidOutput = solid;
         this.liquidOutput = liquid;
      }

      public OutgasserRecipes.OutgasserRecipe fusionOnly() {
         this.fusionOnly = true;
         return this;
      }
   }
}

package com.hbm.inventory.recipes;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.stream.JsonWriter;
import com.hbm.blocks.BlockEnums;
import com.hbm.blocks.ModBlocks;
import com.hbm.inventory.FluidStack;
import com.hbm.inventory.OreDictManager;
import com.hbm.inventory.RecipesCommon;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.recipes.loader.SerializableRecipe;
import com.hbm.items.ItemEnums;
import com.hbm.items.ModItems;
import com.hbm.items.machine.ItemFluidIcon;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map.Entry;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;

public class MixerRecipes extends SerializableRecipe {
   public static HashMap<FluidType, MixerRecipes.MixerRecipe[]> recipes = new HashMap<>();

   @Override
   public void registerDefaults() {
      register(
         Fluids.COOLANT,
         new MixerRecipes.MixerRecipe(2000, 50)
            .setStack1(new FluidStack(Fluids.WATER, 1800))
            .setSolid(new RecipesCommon.OreDictStack(OreDictManager.KNO.dust()))
      );
      register(
         Fluids.CRYOGEL,
         new MixerRecipes.MixerRecipe(2000, 50)
            .setStack1(new FluidStack(Fluids.COOLANT, 1800))
            .setSolid(new RecipesCommon.ComparableStack(ModItems.powder_ice))
      );
      register(
         Fluids.NITAN,
         new MixerRecipes.MixerRecipe(1000, 50)
            .setStack1(new FluidStack(Fluids.KEROSENE, 600))
            .setStack2(new FluidStack(Fluids.MERCURY, 200))
            .setSolid(new RecipesCommon.ComparableStack(ModItems.powder_nitan_mix))
      );
      register(
         Fluids.FRACKSOL,
         new MixerRecipes.MixerRecipe(1000, 20).setStack1(new FluidStack(Fluids.SULFURIC_ACID, 900)).setStack2(new FluidStack(Fluids.PETROLEUM, 100)),
         new MixerRecipes.MixerRecipe(1000, 20)
            .setStack1(new FluidStack(Fluids.WATER, 1000))
            .setStack2(new FluidStack(Fluids.PETROLEUM, 100))
            .setSolid(new RecipesCommon.OreDictStack(OreDictManager.S.dust()))
      );
      register(
         Fluids.ENDERJUICE,
         new MixerRecipes.MixerRecipe(100, 100)
            .setStack1(new FluidStack(Fluids.XPJUICE, 500))
            .setSolid(new RecipesCommon.OreDictStack(OreDictManager.DIAMOND.dust()))
      );
      register(
         Fluids.SALIENT, new MixerRecipes.MixerRecipe(1000, 20).setStack1(new FluidStack(Fluids.SEEDSLURRY, 500)).setStack2(new FluidStack(Fluids.BLOOD, 500))
      );
      register(
         Fluids.COLLOID,
         new MixerRecipes.MixerRecipe(500, 20).setStack1(new FluidStack(Fluids.WATER, 500)).setSolid(new RecipesCommon.ComparableStack(ModItems.dust))
      );
      register(
         Fluids.PHOSGENE,
         new MixerRecipes.MixerRecipe(1000, 20).setStack1(new FluidStack(Fluids.UNSATURATEDS, 500)).setStack2(new FluidStack(Fluids.CHLORINE, 500))
      );
      register(
         Fluids.MUSTARDGAS,
         new MixerRecipes.MixerRecipe(1000, 20)
            .setStack1(new FluidStack(Fluids.REFORMGAS, 750))
            .setStack2(new FluidStack(Fluids.CHLORINE, 250))
            .setSolid(new RecipesCommon.OreDictStack(OreDictManager.S.dust()))
      );
      register(
         Fluids.IONGEL,
         new MixerRecipes.MixerRecipe(1000, 50)
            .setStack1(new FluidStack(Fluids.WATER, 1000))
            .setStack2(new FluidStack(Fluids.HYDROGEN, 200))
            .setSolid(new RecipesCommon.ComparableStack(ModItems.pellet_charged))
      );
      register(
         Fluids.EGG,
         new MixerRecipes.MixerRecipe(1000, 50).setStack1(new FluidStack(Fluids.RADIOSOLVENT, 500)).setSolid(new RecipesCommon.ComparableStack(Items.egg))
      );
      register(Fluids.FISHOIL, new MixerRecipes.MixerRecipe(100, 50).setSolid(new RecipesCommon.ComparableStack(Items.fish, 1, 32767)));
      register(Fluids.SUNFLOWEROIL, new MixerRecipes.MixerRecipe(100, 50).setSolid(new RecipesCommon.ComparableStack(Blocks.double_plant, 1, 0)));
      register(
         Fluids.FULLERENE,
         new MixerRecipes.MixerRecipe(250, 50)
            .setStack1(new FluidStack(Fluids.RADIOSOLVENT, 500))
            .setSolid(new RecipesCommon.ComparableStack(OreDictManager.DictFrame.fromOne(ModItems.powder_ash, ItemEnums.EnumAshType.SOOT)))
      );
      register(
         Fluids.SOLVENT,
         new MixerRecipes.MixerRecipe(1000, 50).setStack1(new FluidStack(Fluids.NAPHTHA, 500)).setStack2(new FluidStack(Fluids.AROMATICS, 500)),
         new MixerRecipes.MixerRecipe(1000, 50).setStack1(new FluidStack(Fluids.NAPHTHA_CRACK, 500)).setStack2(new FluidStack(Fluids.AROMATICS, 500)),
         new MixerRecipes.MixerRecipe(1000, 50).setStack1(new FluidStack(Fluids.NAPHTHA_DS, 500)).setStack2(new FluidStack(Fluids.AROMATICS, 500)),
         new MixerRecipes.MixerRecipe(1000, 50).setStack1(new FluidStack(Fluids.NAPHTHA_COKER, 500)).setStack2(new FluidStack(Fluids.AROMATICS, 500))
      );
      register(
         Fluids.SULFURIC_ACID,
         new MixerRecipes.MixerRecipe(500, 50)
            .setStack1(new FluidStack(Fluids.PEROXIDE, 800))
            .setSolid(new RecipesCommon.OreDictStack(OreDictManager.S.dust()))
      );
      register(
         Fluids.NITRIC_ACID,
         new MixerRecipes.MixerRecipe(1000, 50)
            .setStack1(new FluidStack(Fluids.SULFURIC_ACID, 500))
            .setSolid(new RecipesCommon.OreDictStack(OreDictManager.KNO.dust()))
      );
      register(
         Fluids.RADIOSOLVENT,
         new MixerRecipes.MixerRecipe(1000, 50).setStack1(new FluidStack(Fluids.REFORMGAS, 750)).setStack2(new FluidStack(Fluids.CHLORINE, 250))
      );
      register(
         Fluids.SCHRABIDIC,
         new MixerRecipes.MixerRecipe(16000, 100)
            .setStack1(new FluidStack(Fluids.SAS3, 8000))
            .setStack2(new FluidStack(Fluids.PEROXIDE, 6000))
            .setSolid(new RecipesCommon.ComparableStack(ModItems.pellet_charged))
      );
      register(
         Fluids.PETROIL,
         new MixerRecipes.MixerRecipe(1000, 30).setStack1(new FluidStack(Fluids.RECLAIMED, 800)).setStack2(new FluidStack(Fluids.LUBRICANT, 200))
      );
      register(
         Fluids.LUBRICANT,
         new MixerRecipes.MixerRecipe(1000, 20).setStack1(new FluidStack(Fluids.HEATINGOIL, 500)).setStack2(new FluidStack(Fluids.UNSATURATEDS, 500)),
         new MixerRecipes.MixerRecipe(1000, 20).setStack1(new FluidStack(Fluids.FISHOIL, 800)).setStack2(new FluidStack(Fluids.ETHANOL, 200)),
         new MixerRecipes.MixerRecipe(1000, 20).setStack1(new FluidStack(Fluids.SUNFLOWEROIL, 800)).setStack2(new FluidStack(Fluids.ETHANOL, 200))
      );
      register(
         Fluids.BIOFUEL,
         new MixerRecipes.MixerRecipe(250, 20).setStack1(new FluidStack(Fluids.FISHOIL, 500)).setStack2(new FluidStack(Fluids.WOODOIL, 500)),
         new MixerRecipes.MixerRecipe(200, 20).setStack1(new FluidStack(Fluids.SUNFLOWEROIL, 500)).setStack2(new FluidStack(Fluids.WOODOIL, 500))
      );
      register(
         Fluids.NITROGLYCERIN,
         new MixerRecipes.MixerRecipe(1000, 20).setStack1(new FluidStack(Fluids.PETROLEUM, 1000)).setStack2(new FluidStack(Fluids.NITRIC_ACID, 1000)),
         new MixerRecipes.MixerRecipe(1000, 20).setStack1(new FluidStack(Fluids.FISHOIL, 500)).setStack2(new FluidStack(Fluids.NITRIC_ACID, 500))
      );
      register(
         Fluids.THORIUM_SALT,
         new MixerRecipes.MixerRecipe(1000, 30)
            .setStack1(new FluidStack(Fluids.CHLORINE, 1000))
            .setSolid(new RecipesCommon.OreDictStack(OreDictManager.TH232.dust()))
      );
      register(
         Fluids.SYNGAS, new MixerRecipes.MixerRecipe(1000, 50).setStack1(new FluidStack(Fluids.COALOIL, 500)).setStack2(new FluidStack(Fluids.STEAM, 500))
      );
      register(
         Fluids.OXYHYDROGEN,
         new MixerRecipes.MixerRecipe(1000, 50).setStack1(new FluidStack(Fluids.HYDROGEN, 500)).setStack2(new FluidStack(Fluids.AIR, 2000)),
         new MixerRecipes.MixerRecipe(1000, 50).setStack1(new FluidStack(Fluids.HYDROGEN, 500)).setStack2(new FluidStack(Fluids.OXYGEN, 500))
      );
      register(
         Fluids.PETROIL_LEADED,
         new MixerRecipes.MixerRecipe(12000, 40)
            .setStack1(new FluidStack(Fluids.PETROIL, 10000))
            .setSolid(new RecipesCommon.ComparableStack(ModItems.fuel_additive, 1, 0))
      );
      register(
         Fluids.GASOLINE_LEADED,
         new MixerRecipes.MixerRecipe(12000, 40)
            .setStack1(new FluidStack(Fluids.GASOLINE, 10000))
            .setSolid(new RecipesCommon.ComparableStack(ModItems.fuel_additive, 1, 0))
      );
      register(
         Fluids.COALGAS_LEADED,
         new MixerRecipes.MixerRecipe(12000, 40)
            .setStack1(new FluidStack(Fluids.COALGAS, 10000))
            .setSolid(new RecipesCommon.ComparableStack(ModItems.fuel_additive, 1, 0))
      );
      register(
         Fluids.DIESEL_REFORM,
         new MixerRecipes.MixerRecipe(1000, 50).setStack1(new FluidStack(Fluids.DIESEL, 900)).setStack2(new FluidStack(Fluids.REFORMATE, 100))
      );
      register(
         Fluids.DIESEL_CRACK_REFORM,
         new MixerRecipes.MixerRecipe(1000, 50).setStack1(new FluidStack(Fluids.DIESEL_CRACK, 900)).setStack2(new FluidStack(Fluids.REFORMATE, 100))
      );
      register(
         Fluids.KEROSENE_REFORM,
         new MixerRecipes.MixerRecipe(1000, 50).setStack1(new FluidStack(Fluids.KEROSENE, 900)).setStack2(new FluidStack(Fluids.REFORMATE, 100))
      );
      register(
         Fluids.CHLOROCALCITE_SOLUTION,
         new MixerRecipes.MixerRecipe(500, 50)
            .setStack1(new FluidStack(Fluids.WATER, 250))
            .setStack2(new FluidStack(Fluids.NITRIC_ACID, 250))
            .setSolid(new RecipesCommon.OreDictStack(OreDictManager.CHLOROCALCITE.dust()))
      );
      register(
         Fluids.CHLOROCALCITE_MIX,
         new MixerRecipes.MixerRecipe(1000, 50)
            .setStack1(new FluidStack(Fluids.CHLOROCALCITE_SOLUTION, 500))
            .setStack2(new FluidStack(Fluids.SULFURIC_ACID, 500))
            .setSolid(new RecipesCommon.ComparableStack(ModItems.powder_flux))
      );
      register(
         Fluids.PHEROMONE_M,
         new MixerRecipes.MixerRecipe(2000, 10)
            .setStack1(new FluidStack(Fluids.PHEROMONE, 1500))
            .setStack2(new FluidStack(Fluids.BLOOD, 500))
            .setSolid(new RecipesCommon.ComparableStack(ModItems.pill_herbal))
      );
      register(
         Fluids.BAUXITE_SOLUTION,
         new MixerRecipes.MixerRecipe(300, 80)
            .setStack1(new FluidStack(Fluids.LYE, 50))
            .setSolid(new RecipesCommon.ComparableStack(ModBlocks.stone_resource, 1, BlockEnums.EnumStoneType.BAUXITE.ordinal()))
      );
      register(
         Fluids.LYE,
         new MixerRecipes.MixerRecipe(100, 100)
            .setStack1(new FluidStack(Fluids.WATER, 100))
            .setSolid(new RecipesCommon.ComparableStack(ModItems.powder_ash, 1, ItemEnums.EnumAshType.WOOD))
      );
      register(
         Fluids.ALUMINA,
         new MixerRecipes.MixerRecipe(200, 40)
            .setStack1(new FluidStack(Fluids.SODIUM_ALUMINATE, 150))
            .setSolid(new RecipesCommon.OreDictStack(OreDictManager.F.dust(), 3)),
         new MixerRecipes.MixerRecipe(300, 40)
            .setStack1(new FluidStack(Fluids.SODIUM_ALUMINATE, 150))
            .setSolid(new RecipesCommon.ComparableStack(OreDictManager.DictFrame.fromOne(ModItems.chunk_ore, ItemEnums.EnumChunkType.CRYOLITE)))
      );
      register(
         Fluids.PERFLUOROMETHYL,
         new MixerRecipes.MixerRecipe(1000, 20)
            .setStack1(new FluidStack(Fluids.PETROLEUM, 1000))
            .setStack2(new FluidStack(Fluids.UNSATURATEDS, 500))
            .setSolid(new RecipesCommon.OreDictStack(OreDictManager.F.dust()))
      );
      register(Fluids.BITUMEN, new MixerRecipes.MixerRecipe(50, 20).setSolid(new RecipesCommon.OreDictStack(OreDictManager.ANY_TAR.any())));
   }

   public static void register(FluidType type, MixerRecipes.MixerRecipe... rec) {
      recipes.put(type, rec);
   }

   public static MixerRecipes.MixerRecipe[] getOutput(FluidType type) {
      return recipes.get(type);
   }

   public static MixerRecipes.MixerRecipe getOutput(FluidType type, int index) {
      MixerRecipes.MixerRecipe[] recs = recipes.get(type);
      return recs == null ? null : recs[index % recs.length];
   }

   @Override
   public String getFileName() {
      return "hbmMixer.json";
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
      FluidType outputType = Fluids.fromName(obj.get("outputType").getAsString());
      JsonArray recipeArray = obj.get("recipes").getAsJsonArray();
      MixerRecipes.MixerRecipe[] array = new MixerRecipes.MixerRecipe[recipeArray.size()];

      for (int i = 0; i < recipeArray.size(); i++) {
         JsonObject sub = recipeArray.get(i).getAsJsonObject();
         MixerRecipes.MixerRecipe mix = new MixerRecipes.MixerRecipe(sub.get("outputAmount").getAsInt(), sub.get("duration").getAsInt());
         if (sub.has("input1")) {
            mix.setStack1(readFluidStack(sub.get("input1").getAsJsonArray()));
         }

         if (sub.has("input2")) {
            mix.setStack2(readFluidStack(sub.get("input2").getAsJsonArray()));
         }

         if (sub.has("solidInput")) {
            mix.setSolid(readAStack(sub.get("solidInput").getAsJsonArray()));
         }

         array[i] = mix;
      }

      recipes.put(outputType, array);
   }

   @Override
   public void writeRecipe(Object recipe, JsonWriter writer) throws IOException {
      Entry<FluidType, MixerRecipes.MixerRecipe[]> rec = (Entry<FluidType, MixerRecipes.MixerRecipe[]>)recipe;
      MixerRecipes.MixerRecipe[] recipes = rec.getValue();
      writer.name("outputType").value(rec.getKey().getName());
      writer.name("recipes").beginArray();

      for (MixerRecipes.MixerRecipe mix : recipes) {
         writer.beginObject();
         writer.name("duration").value(mix.processTime);
         writer.name("outputAmount").value(mix.output);
         if (mix.input1 != null) {
            writer.name("input1");
            writeFluidStack(mix.input1, writer);
         }

         if (mix.input2 != null) {
            writer.name("input2");
            writeFluidStack(mix.input2, writer);
         }

         if (mix.solidInput != null) {
            writer.name("solidInput");
            writeAStack(mix.solidInput, writer);
         }

         writer.endObject();
      }

      writer.endArray();
   }

   public static HashMap getRecipes() {
      HashMap<Object[], Object> recipes = new HashMap<>();

      for (Entry<FluidType, MixerRecipes.MixerRecipe[]> entry : MixerRecipes.recipes.entrySet()) {
         FluidType type = entry.getKey();
         MixerRecipes.MixerRecipe[] recs = entry.getValue();

         for (MixerRecipes.MixerRecipe recipe : recs) {
            FluidStack output = new FluidStack(type, recipe.output);
            List<Object> objects = new ArrayList<>();
            if (recipe.input1 != null) {
               objects.add(ItemFluidIcon.make(recipe.input1));
            }

            if (recipe.input2 != null) {
               objects.add(ItemFluidIcon.make(recipe.input2));
            }

            if (recipe.solidInput != null) {
               objects.add(recipe.solidInput);
            }

            recipes.put(objects.toArray(), ItemFluidIcon.make(output));
         }
      }

      return recipes;
   }

   public static class MixerRecipe {
      public FluidStack input1;
      public FluidStack input2;
      public RecipesCommon.AStack solidInput;
      public int processTime;
      public int output;

      protected MixerRecipe(int output, int processTime) {
         this.output = output;
         this.processTime = processTime;
      }

      protected MixerRecipes.MixerRecipe setStack1(FluidStack stack) {
         this.input1 = stack;
         return this;
      }

      protected MixerRecipes.MixerRecipe setStack2(FluidStack stack) {
         this.input2 = stack;
         return this;
      }

      protected MixerRecipes.MixerRecipe setSolid(RecipesCommon.AStack stack) {
         this.solidInput = stack;
         return this;
      }
   }
}

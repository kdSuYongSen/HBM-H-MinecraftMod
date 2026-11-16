package com.hbm.inventory.recipes;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.stream.JsonWriter;
import com.hbm.inventory.FluidStack;
import com.hbm.inventory.OreDictManager;
import com.hbm.inventory.RecipesCommon;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.trait.FT_Flammable;
import com.hbm.inventory.recipes.loader.SerializableRecipe;
import com.hbm.items.ItemEnums;
import com.hbm.items.ModItems;
import com.hbm.items.machine.ItemFluidIcon;
import com.hbm.items.special.ItemBedrockOreNew;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

public class PyroOvenRecipes extends SerializableRecipe {
   public static List<PyroOvenRecipes.PyroOvenRecipe> recipes = new ArrayList<>();

   @Override
   public void registerDefaults() {
      registerSFAuto(Fluids.SMEAR);
      registerSFAuto(Fluids.HEATINGOIL);
      registerSFAuto(Fluids.HEATINGOIL_VACUUM);
      registerSFAuto(Fluids.RECLAIMED);
      registerSFAuto(Fluids.PETROIL);
      registerSFAuto(Fluids.NAPHTHA);
      registerSFAuto(Fluids.NAPHTHA_CRACK);
      registerSFAuto(Fluids.DIESEL);
      registerSFAuto(Fluids.DIESEL_REFORM);
      registerSFAuto(Fluids.DIESEL_CRACK);
      registerSFAuto(Fluids.DIESEL_CRACK_REFORM);
      registerSFAuto(Fluids.LIGHTOIL);
      registerSFAuto(Fluids.LIGHTOIL_CRACK);
      registerSFAuto(Fluids.LIGHTOIL_VACUUM);
      registerSFAuto(Fluids.KEROSENE);
      registerSFAuto(Fluids.KEROSENE_REFORM);
      registerSFAuto(Fluids.SOURGAS);
      registerSFAuto(Fluids.REFORMGAS);
      registerSFAuto(Fluids.SYNGAS);
      registerSFAuto(Fluids.PETROLEUM);
      registerSFAuto(Fluids.LPG);
      registerSFAuto(Fluids.BIOFUEL);
      registerSFAuto(Fluids.AROMATICS);
      registerSFAuto(Fluids.UNSATURATEDS);
      registerSFAuto(Fluids.REFORMATE);
      registerSFAuto(Fluids.XYLENE);
      registerSFAuto(Fluids.BALEFIRE, 24000000L, ModItems.solid_fuel_bf);

      for (ItemBedrockOreNew.BedrockOreType type : ItemBedrockOreNew.BedrockOreType.values()) {
         recipes.add(
            new PyroOvenRecipes.PyroOvenRecipe(10)
               .in(new RecipesCommon.ComparableStack(ItemBedrockOreNew.make(ItemBedrockOreNew.BedrockOreGrade.BASE, type)))
               .out(new FluidStack(Fluids.VITRIOL, 50))
               .out(ItemBedrockOreNew.make(ItemBedrockOreNew.BedrockOreGrade.BASE_ROASTED, type))
         );
         recipes.add(
            new PyroOvenRecipes.PyroOvenRecipe(10)
               .in(new RecipesCommon.ComparableStack(ItemBedrockOreNew.make(ItemBedrockOreNew.BedrockOreGrade.PRIMARY, type)))
               .out(new FluidStack(Fluids.VITRIOL, 50))
               .out(ItemBedrockOreNew.make(ItemBedrockOreNew.BedrockOreGrade.PRIMARY_ROASTED, type))
         );
         recipes.add(
            new PyroOvenRecipes.PyroOvenRecipe(10)
               .in(new RecipesCommon.ComparableStack(ItemBedrockOreNew.make(ItemBedrockOreNew.BedrockOreGrade.SULFURIC_BYPRODUCT, type)))
               .out(new FluidStack(Fluids.VITRIOL, 50))
               .out(ItemBedrockOreNew.make(ItemBedrockOreNew.BedrockOreGrade.SULFURIC_ROASTED, type))
         );
         recipes.add(
            new PyroOvenRecipes.PyroOvenRecipe(10)
               .in(new RecipesCommon.ComparableStack(ItemBedrockOreNew.make(ItemBedrockOreNew.BedrockOreGrade.SOLVENT_BYPRODUCT, type)))
               .out(new FluidStack(Fluids.VITRIOL, 50))
               .out(ItemBedrockOreNew.make(ItemBedrockOreNew.BedrockOreGrade.SOLVENT_ROASTED, type))
         );
         recipes.add(
            new PyroOvenRecipes.PyroOvenRecipe(10)
               .in(new RecipesCommon.ComparableStack(ItemBedrockOreNew.make(ItemBedrockOreNew.BedrockOreGrade.RAD_BYPRODUCT, type)))
               .out(new FluidStack(Fluids.VITRIOL, 50))
               .out(ItemBedrockOreNew.make(ItemBedrockOreNew.BedrockOreGrade.RAD_ROASTED, type))
         );
      }

      recipes.add(
         new PyroOvenRecipes.PyroOvenRecipe(300)
            .in(new FluidStack(Fluids.SYNGAS, 2000))
            .in(new RecipesCommon.OreDictStack(OreDictManager.W.dust()))
            .out(new FluidStack(Fluids.SPENTSTEAM, 1000))
            .out(new ItemStack(ModItems.ingot_tungsten_carbide))
      );
      recipes.add(
         new PyroOvenRecipes.PyroOvenRecipe(100)
            .in(new FluidStack(Fluids.STEAM, 500))
            .in(new RecipesCommon.OreDictStack(OreDictManager.COAL.gem()))
            .out(new FluidStack(Fluids.SYNGAS, 1000))
      );
      recipes.add(
         new PyroOvenRecipes.PyroOvenRecipe(100)
            .in(new FluidStack(Fluids.STEAM, 500))
            .in(new RecipesCommon.OreDictStack(OreDictManager.COAL.dust()))
            .out(new FluidStack(Fluids.SYNGAS, 1000))
      );
      recipes.add(
         new PyroOvenRecipes.PyroOvenRecipe(100)
            .in(new FluidStack(Fluids.STEAM, 250))
            .in(new RecipesCommon.OreDictStack(OreDictManager.ANY_COKE.gem()))
            .out(new FluidStack(Fluids.SYNGAS, 1000))
      );
      recipes.add(
         new PyroOvenRecipes.PyroOvenRecipe(100)
            .in(new RecipesCommon.ComparableStack(ModItems.biomass, 4))
            .out(new FluidStack(Fluids.SYNGAS, 1000))
            .out(new ItemStack(Items.coal, 1, 1))
      );
      recipes.add(
         new PyroOvenRecipes.PyroOvenRecipe(40)
            .out(new FluidStack(Fluids.HYDROGEN, 250))
            .in(new RecipesCommon.OreDictStack(OreDictManager.ANY_TAR.any(), 4))
            .out(new FluidStack(Fluids.CARBONDIOXIDE, 1000))
            .out(OreDictManager.DictFrame.fromOne(ModItems.powder_ash, ItemEnums.EnumAshType.SOOT))
      );
      recipes.add(
         new PyroOvenRecipes.PyroOvenRecipe(100)
            .in(new FluidStack(Fluids.HYDROGEN, 500))
            .in(new RecipesCommon.OreDictStack(OreDictManager.COAL.gem()))
            .out(new FluidStack(Fluids.HEAVYOIL, 1000))
      );
      recipes.add(
         new PyroOvenRecipes.PyroOvenRecipe(100)
            .in(new FluidStack(Fluids.HYDROGEN, 500))
            .in(new RecipesCommon.OreDictStack(OreDictManager.COAL.dust()))
            .out(new FluidStack(Fluids.HEAVYOIL, 1000))
      );
      recipes.add(
         new PyroOvenRecipes.PyroOvenRecipe(50)
            .in(new FluidStack(Fluids.HEAVYOIL, 500))
            .in(new RecipesCommon.OreDictStack(OreDictManager.COAL.gem()))
            .out(new FluidStack(Fluids.COALGAS, 1000))
      );
      recipes.add(
         new PyroOvenRecipes.PyroOvenRecipe(50)
            .in(new FluidStack(Fluids.HEAVYOIL, 500))
            .in(new RecipesCommon.OreDictStack(OreDictManager.COAL.dust()))
            .out(new FluidStack(Fluids.COALGAS, 1000))
      );
      recipes.add(
         new PyroOvenRecipes.PyroOvenRecipe(50)
            .in(new FluidStack(Fluids.HEAVYOIL, 500))
            .in(new RecipesCommon.OreDictStack(OreDictManager.ANY_COKE.gem()))
            .out(new FluidStack(Fluids.COALGAS, 1000))
      );
      recipes.add(new PyroOvenRecipes.PyroOvenRecipe(60).in(new FluidStack(Fluids.GAS_COKER, 4000)).out(new FluidStack(Fluids.REFORMGAS, 100)));
      recipes.add(
         new PyroOvenRecipes.PyroOvenRecipe(60)
            .in(new FluidStack(Fluids.GAS, 12000))
            .out(new FluidStack(Fluids.HYDROGEN, 8000))
            .out(new ItemStack(ModItems.ingot_graphite, 1))
      );
      recipes.add(
         new PyroOvenRecipes.PyroOvenRecipe(60)
            .in(new FluidStack(Fluids.TITANIUM_TETRACHLORIDE, 1000))
            .out(new FluidStack(Fluids.CHLORINE, 125))
            .out(new ItemStack(ModItems.ingot_titanium, 5))
      );
   }

   public static void registerSFAuto(FluidType fluid) {
      registerSFAuto(fluid, 1440000L, ModItems.solid_fuel);
   }

   private static void registerSFAuto(FluidType fluid, long tuPerSF, Item fuel) {
      long tuPerBucket = fluid.getTrait(FT_Flammable.class).getHeatEnergy();
      double bonus = 0.5;
      int mB = (int)(tuPerSF * 1000L * bonus / tuPerBucket);
      if (mB > 10000) {
         mB -= mB % 1000;
      } else if (mB > 1000) {
         mB -= mB % 100;
      } else if (mB > 100) {
         mB -= mB % 10;
      }

      mB = Math.max(mB, 1);
      registerRecipe(fluid, mB, fuel);
   }

   private static void registerRecipe(FluidType type, int quantity, Item output) {
      registerRecipe(type, quantity, new ItemStack(output));
   }

   private static void registerRecipe(FluidType type, int quantity, ItemStack output) {
      recipes.add(new PyroOvenRecipes.PyroOvenRecipe(60).in(new FluidStack(type, quantity)).out(output));
   }

   public static HashMap getRecipes() {
      HashMap<Object[], Object[]> map = new HashMap<>();

      for (PyroOvenRecipes.PyroOvenRecipe rec : recipes) {
         Object[] in = null;
         Object[] out = null;
         if (rec.inputFluid != null && rec.inputItem != null) {
            in = new Object[]{ItemFluidIcon.make(rec.inputFluid), rec.inputItem};
         }

         if (rec.inputFluid != null && rec.inputItem == null) {
            in = new Object[]{ItemFluidIcon.make(rec.inputFluid)};
         }

         if (rec.inputFluid == null && rec.inputItem != null) {
            in = new Object[]{rec.inputItem};
         }

         if (rec.outputFluid != null && rec.outputItem != null) {
            out = new Object[]{rec.outputItem, ItemFluidIcon.make(rec.outputFluid)};
         }

         if (rec.outputFluid != null && rec.outputItem == null) {
            out = new Object[]{ItemFluidIcon.make(rec.outputFluid)};
         }

         if (rec.outputFluid == null && rec.outputItem != null) {
            out = new Object[]{rec.outputItem};
         }

         if (in != null && out != null) {
            map.put(in, out);
         }
      }

      return map;
   }

   @Override
   public String getFileName() {
      return "hbmPyrolysis.json";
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
      RecipesCommon.AStack inputItem = obj.has("inputItem") ? readAStack(obj.get("inputItem").getAsJsonArray()) : null;
      FluidStack inputFluid = obj.has("inputFluid") ? readFluidStack(obj.get("inputFluid").getAsJsonArray()) : null;
      ItemStack outputItem = obj.has("outputItem") ? readItemStack(obj.get("outputItem").getAsJsonArray()) : null;
      FluidStack outputFluid = obj.has("outputFluid") ? readFluidStack(obj.get("outputFluid").getAsJsonArray()) : null;
      int duration = obj.get("duration").getAsInt();
      recipes.add(new PyroOvenRecipes.PyroOvenRecipe(duration).in(inputFluid).in(inputItem).out(outputFluid).out(outputItem));
   }

   @Override
   public void writeRecipe(Object recipe, JsonWriter writer) throws IOException {
      PyroOvenRecipes.PyroOvenRecipe rec = (PyroOvenRecipes.PyroOvenRecipe)recipe;
      if (rec.inputFluid != null) {
         writer.name("inputFluid");
         writeFluidStack(rec.inputFluid, writer);
      }

      if (rec.inputItem != null) {
         writer.name("inputItem");
         writeAStack(rec.inputItem, writer);
      }

      if (rec.outputFluid != null) {
         writer.name("outputFluid");
         writeFluidStack(rec.outputFluid, writer);
      }

      if (rec.outputItem != null) {
         writer.name("outputItem");
         writeItemStack(rec.outputItem, writer);
      }

      writer.name("duration").value(rec.duration);
   }

   public static class PyroOvenRecipe {
      public FluidStack inputFluid;
      public RecipesCommon.AStack inputItem;
      public FluidStack outputFluid;
      public ItemStack outputItem;
      public int duration;

      public PyroOvenRecipe(int duration) {
         this.duration = duration;
      }

      public PyroOvenRecipes.PyroOvenRecipe in(FluidStack stack) {
         this.inputFluid = stack;
         return this;
      }

      public PyroOvenRecipes.PyroOvenRecipe in(RecipesCommon.AStack stack) {
         this.inputItem = stack;
         return this;
      }

      public PyroOvenRecipes.PyroOvenRecipe out(FluidStack stack) {
         this.outputFluid = stack;
         return this;
      }

      public PyroOvenRecipes.PyroOvenRecipe out(ItemStack stack) {
         this.outputItem = stack;
         return this;
      }
   }
}

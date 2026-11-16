package com.hbm.inventory.recipes;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.stream.JsonWriter;
import com.hbm.blocks.ModBlocks;
import com.hbm.inventory.FluidStack;
import com.hbm.inventory.OreDictManager;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.trait.FT_Flammable;
import com.hbm.inventory.recipes.loader.SerializableRecipe;
import com.hbm.items.ItemEnums;
import com.hbm.items.ModItems;
import com.hbm.items.machine.ItemFluidIcon;
import com.hbm.util.Tuple;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map.Entry;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

public class SolidificationRecipes extends SerializableRecipe {
   public static final int SF_OIL = 200;
   public static final int SF_CRACK = 200;
   public static final int SF_HEAVY = 150;
   public static final int SF_BITUMEN = 100;
   public static final int SF_SMEAR = 100;
   public static final int SF_HEATING = 50;
   public static final int SF_RECLAIMED = 100;
   public static final int SF_PETROIL = 125;
   public static final int SF_LUBE = 100;
   public static final int SF_NAPH = 150;
   public static final int SF_DIESEL = 200;
   public static final int SF_LIGHT = 225;
   public static final int SF_KEROSENE = 275;
   public static final int SF_GAS = 375;
   public static final int SF_PETROLEUM = 300;
   public static final int SF_LPG = 150;
   public static final int SF_BIOGAS = 1750;
   public static final int SF_BIOFUEL = 750;
   public static final int SF_COALOIL = 200;
   public static final int SF_CREOSOTE = 200;
   public static final int SF_WOOD = 1000;
   public static final int SF_AROMA = 1000;
   public static final int SF_UNSAT = 1000;
   public static HashMap<FluidType, Tuple.Pair<Integer, ItemStack>> recipes = new HashMap<>();

   @Override
   public void registerDefaults() {
      registerRecipe(Fluids.WATER, 1000, Blocks.ice);
      registerRecipe(Fluids.LAVA, 1000, Blocks.obsidian);
      registerRecipe(Fluids.MERCURY, 125, ModItems.ingot_mercury);
      registerRecipe(Fluids.BIOGAS, 250, new ItemStack(ModItems.biomass_compressed, 4));
      registerRecipe(Fluids.SALIENT, 1280, new ItemStack(ModItems.bio_wafer, 8));
      registerRecipe(Fluids.ENDERJUICE, 100, Items.ender_pearl);
      registerRecipe(Fluids.WATZ, 1000, ModItems.ingot_mud);
      registerRecipe(Fluids.REDMUD, 450, Items.iron_ingot);
      registerRecipe(Fluids.SODIUM, 100, ModItems.powder_sodium);
      registerRecipe(Fluids.LEAD, 100, ModItems.ingot_lead);
      registerRecipe(Fluids.SLOP, 250, ModBlocks.ore_oil_sand);
      registerRecipe(Fluids.OIL, 200, OreDictManager.DictFrame.fromOne(ModItems.oil_tar, ItemEnums.EnumTarType.CRUDE));
      registerRecipe(Fluids.CRACKOIL, 200, OreDictManager.DictFrame.fromOne(ModItems.oil_tar, ItemEnums.EnumTarType.CRACK));
      registerRecipe(Fluids.COALOIL, 200, OreDictManager.DictFrame.fromOne(ModItems.oil_tar, ItemEnums.EnumTarType.COAL));
      registerRecipe(Fluids.HEAVYOIL, 150, OreDictManager.DictFrame.fromOne(ModItems.oil_tar, ItemEnums.EnumTarType.CRUDE));
      registerRecipe(Fluids.HEAVYOIL_VACUUM, 150, OreDictManager.DictFrame.fromOne(ModItems.oil_tar, ItemEnums.EnumTarType.CRUDE));
      registerRecipe(Fluids.BITUMEN, 100, OreDictManager.DictFrame.fromOne(ModItems.oil_tar, ItemEnums.EnumTarType.CRUDE));
      registerRecipe(Fluids.COALCREOSOTE, 200, OreDictManager.DictFrame.fromOne(ModItems.oil_tar, ItemEnums.EnumTarType.COAL));
      registerRecipe(Fluids.WOODOIL, 1000, OreDictManager.DictFrame.fromOne(ModItems.oil_tar, ItemEnums.EnumTarType.WOOD));
      registerRecipe(Fluids.LUBRICANT, 100, OreDictManager.DictFrame.fromOne(ModItems.oil_tar, ItemEnums.EnumTarType.PARAFFIN));
      registerRecipe(Fluids.BALEFIRE, 250, ModItems.solid_fuel_bf);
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
   }

   private static void registerSFAuto(FluidType fluid) {
      registerSFAuto(fluid, 1440000L, ModItems.solid_fuel);
   }

   private static void registerSFAuto(FluidType fluid, long tuPerSF, Item fuel) {
      long tuPerBucket = fluid.getTrait(FT_Flammable.class).getHeatEnergy();
      double penalty = 1.25;
      int mB = (int)(tuPerSF * 1000L * penalty / tuPerBucket);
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

   private static void registerRecipe(FluidType type, int quantity, Block output) {
      registerRecipe(type, quantity, new ItemStack(output));
   }

   private static void registerRecipe(FluidType type, int quantity, ItemStack output) {
      recipes.put(type, new Tuple.Pair<>(quantity, output));
   }

   public static Tuple.Pair<Integer, ItemStack> getOutput(FluidType type) {
      return recipes.get(type);
   }

   public static HashMap<ItemStack, ItemStack> getRecipes() {
      HashMap<ItemStack, ItemStack> recipes = new HashMap<>();

      for (Entry<FluidType, Tuple.Pair<Integer, ItemStack>> entry : SolidificationRecipes.recipes.entrySet()) {
         FluidType type = entry.getKey();
         int amount = entry.getValue().getKey();
         ItemStack out = entry.getValue().getValue().copy();
         recipes.put(ItemFluidIcon.make(type, amount), out);
      }

      return recipes;
   }

   @Override
   public String getFileName() {
      return "hbmSolidifier.json";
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
      FluidStack in = readFluidStack(obj.get("input").getAsJsonArray());
      ItemStack out = readItemStack(obj.get("output").getAsJsonArray());
      recipes.put(in.type, new Tuple.Pair<>(in.fill, out));
   }

   @Override
   public void writeRecipe(Object recipe, JsonWriter writer) throws IOException {
      Entry<FluidType, Tuple.Pair<Integer, ItemStack>> rec = (Entry<FluidType, Tuple.Pair<Integer, ItemStack>>)recipe;
      FluidStack in = new FluidStack(rec.getKey(), rec.getValue().getKey());
      writer.name("input");
      writeFluidStack(in, writer);
      writer.name("output");
      writeItemStack(rec.getValue().getValue(), writer);
   }
}

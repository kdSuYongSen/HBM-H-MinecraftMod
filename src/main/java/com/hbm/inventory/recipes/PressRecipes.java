package com.hbm.inventory.recipes;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.stream.JsonWriter;
import com.hbm.inventory.OreDictManager;
import com.hbm.inventory.RecipesCommon;
import com.hbm.inventory.material.MaterialShapes;
import com.hbm.inventory.material.Mats;
import com.hbm.inventory.material.NTMMaterial;
import com.hbm.inventory.recipes.loader.SerializableRecipe;
import com.hbm.items.ItemEnums;
import com.hbm.items.ModItems;
import com.hbm.items.machine.ItemCircuit;
import com.hbm.items.machine.ItemStamp;
import com.hbm.util.Tuple;
import java.io.IOException;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map.Entry;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;

public class PressRecipes extends SerializableRecipe {
   public static HashMap<Tuple.Pair<RecipesCommon.AStack, ItemStamp.StampType>, ItemStack> recipes = new HashMap<>();

   public static ItemStack getOutput(ItemStack ingredient, ItemStack stamp) {
      if (ingredient != null && stamp != null) {
         if (!(stamp.getItem() instanceof ItemStamp)) {
            return null;
         } else {
            ItemStamp.StampType type = ((ItemStamp)stamp.getItem()).getStampType(stamp.getItem(), stamp.getItemDamage());

            for (Entry<Tuple.Pair<RecipesCommon.AStack, ItemStamp.StampType>, ItemStack> recipe : recipes.entrySet()) {
               if (recipe.getKey().getValue() == type && recipe.getKey().getKey().matchesRecipe(ingredient, true)) {
                  return recipe.getValue();
               }
            }

            return null;
         }
      } else {
         return null;
      }
   }

   @Override
   public void registerDefaults() {
      makeRecipe(ItemStamp.StampType.FLAT, new RecipesCommon.OreDictStack(OreDictManager.NETHERQUARTZ.dust()), Items.quartz);
      makeRecipe(ItemStamp.StampType.FLAT, new RecipesCommon.OreDictStack(OreDictManager.LAPIS.dust()), new ItemStack(Items.dye, 1, 4));
      makeRecipe(ItemStamp.StampType.FLAT, new RecipesCommon.OreDictStack(OreDictManager.DIAMOND.dust()), Items.diamond);
      makeRecipe(ItemStamp.StampType.FLAT, new RecipesCommon.OreDictStack(OreDictManager.EMERALD.dust()), Items.emerald);
      makeRecipe(ItemStamp.StampType.FLAT, new RecipesCommon.ComparableStack(ModItems.biomass), ModItems.biomass_compressed);
      makeRecipe(ItemStamp.StampType.FLAT, new RecipesCommon.OreDictStack(OreDictManager.ANY_COKE.gem()), ModItems.ingot_graphite);
      makeRecipe(ItemStamp.StampType.FLAT, new RecipesCommon.ComparableStack(ModItems.meteorite_sword_reforged), ModItems.meteorite_sword_hardened);
      makeRecipe(ItemStamp.StampType.FLAT, new RecipesCommon.ComparableStack(Blocks.log, 1, 3), ModItems.ball_resin);
      makeRecipe(
         ItemStamp.StampType.FLAT,
         new RecipesCommon.OreDictStack(OreDictManager.COAL.dust()),
         OreDictManager.DictFrame.fromOne(ModItems.briquette, ItemEnums.EnumBriquetteType.COAL)
      );
      makeRecipe(
         ItemStamp.StampType.FLAT,
         new RecipesCommon.OreDictStack(OreDictManager.LIGNITE.dust()),
         OreDictManager.DictFrame.fromOne(ModItems.briquette, ItemEnums.EnumBriquetteType.LIGNITE)
      );
      makeRecipe(
         ItemStamp.StampType.FLAT,
         new RecipesCommon.ComparableStack(ModItems.powder_sawdust),
         OreDictManager.DictFrame.fromOne(ModItems.briquette, ItemEnums.EnumBriquetteType.WOOD)
      );
      makeRecipe(ItemStamp.StampType.PLATE, new RecipesCommon.OreDictStack(OreDictManager.IRON.ingot()), ModItems.plate_iron);
      makeRecipe(ItemStamp.StampType.PLATE, new RecipesCommon.OreDictStack(OreDictManager.GOLD.ingot()), ModItems.plate_gold);
      makeRecipe(ItemStamp.StampType.PLATE, new RecipesCommon.OreDictStack(OreDictManager.TI.ingot()), ModItems.plate_titanium);
      makeRecipe(ItemStamp.StampType.PLATE, new RecipesCommon.OreDictStack(OreDictManager.AL.ingot()), ModItems.plate_aluminium);
      makeRecipe(ItemStamp.StampType.PLATE, new RecipesCommon.OreDictStack(OreDictManager.STEEL.ingot()), ModItems.plate_steel);
      makeRecipe(ItemStamp.StampType.PLATE, new RecipesCommon.OreDictStack(OreDictManager.PB.ingot()), ModItems.plate_lead);
      makeRecipe(ItemStamp.StampType.PLATE, new RecipesCommon.OreDictStack(OreDictManager.CU.ingot()), ModItems.plate_copper);
      makeRecipe(ItemStamp.StampType.PLATE, new RecipesCommon.OreDictStack(OreDictManager.SA326.ingot()), ModItems.plate_schrabidium);
      makeRecipe(ItemStamp.StampType.PLATE, new RecipesCommon.OreDictStack(OreDictManager.CMB.ingot()), ModItems.plate_combine_steel);
      makeRecipe(ItemStamp.StampType.PLATE, new RecipesCommon.OreDictStack(OreDictManager.GUNMETAL.ingot()), ModItems.plate_gunmetal);
      makeRecipe(ItemStamp.StampType.PLATE, new RecipesCommon.OreDictStack(OreDictManager.WEAPONSTEEL.ingot()), ModItems.plate_weaponsteel);
      makeRecipe(ItemStamp.StampType.PLATE, new RecipesCommon.OreDictStack(OreDictManager.BIGMT.ingot()), ModItems.plate_saturnite);
      makeRecipe(ItemStamp.StampType.PLATE, new RecipesCommon.OreDictStack(OreDictManager.DURA.ingot()), ModItems.plate_dura_steel);
      makeRecipe(
         ItemStamp.StampType.C9,
         new RecipesCommon.OreDictStack(OreDictManager.GUNMETAL.plate()),
         OreDictManager.DictFrame.fromOne(ModItems.casing, ItemEnums.EnumCasingType.SMALL, 4)
      );
      makeRecipe(
         ItemStamp.StampType.C50,
         new RecipesCommon.OreDictStack(OreDictManager.GUNMETAL.plate()),
         OreDictManager.DictFrame.fromOne(ModItems.casing, ItemEnums.EnumCasingType.LARGE, 2)
      );
      makeRecipe(
         ItemStamp.StampType.C9,
         new RecipesCommon.OreDictStack(OreDictManager.WEAPONSTEEL.plate()),
         OreDictManager.DictFrame.fromOne(ModItems.casing, ItemEnums.EnumCasingType.SMALL_STEEL, 4)
      );
      makeRecipe(
         ItemStamp.StampType.C50,
         new RecipesCommon.OreDictStack(OreDictManager.WEAPONSTEEL.plate()),
         OreDictManager.DictFrame.fromOne(ModItems.casing, ItemEnums.EnumCasingType.LARGE_STEEL, 2)
      );

      for (NTMMaterial mat : Mats.orderedList) {
         if (mat.autogen.contains(MaterialShapes.WIRE) && OreDictionary.doesOreNameExist(MaterialShapes.INGOT.make(mat))) {
            makeRecipe(ItemStamp.StampType.WIRE, new RecipesCommon.OreDictStack(MaterialShapes.INGOT.make(mat)), new ItemStack(ModItems.wire_fine, 8, mat.id));
         }
      }

      makeRecipe(
         ItemStamp.StampType.CIRCUIT,
         new RecipesCommon.OreDictStack(OreDictManager.SI.billet()),
         OreDictManager.DictFrame.fromOne(ModItems.circuit, ItemCircuit.EnumCircuitType.SILICON)
      );
      makeRecipe(
         ItemStamp.StampType.PRINTING1,
         new RecipesCommon.ComparableStack(Items.paper),
         OreDictManager.DictFrame.fromOne(ModItems.page_of_, ItemEnums.EnumPages.PAGE1)
      );
      makeRecipe(
         ItemStamp.StampType.PRINTING2,
         new RecipesCommon.ComparableStack(Items.paper),
         OreDictManager.DictFrame.fromOne(ModItems.page_of_, ItemEnums.EnumPages.PAGE2)
      );
      makeRecipe(
         ItemStamp.StampType.PRINTING3,
         new RecipesCommon.ComparableStack(Items.paper),
         OreDictManager.DictFrame.fromOne(ModItems.page_of_, ItemEnums.EnumPages.PAGE3)
      );
      makeRecipe(
         ItemStamp.StampType.PRINTING4,
         new RecipesCommon.ComparableStack(Items.paper),
         OreDictManager.DictFrame.fromOne(ModItems.page_of_, ItemEnums.EnumPages.PAGE4)
      );
      makeRecipe(
         ItemStamp.StampType.PRINTING5,
         new RecipesCommon.ComparableStack(Items.paper),
         OreDictManager.DictFrame.fromOne(ModItems.page_of_, ItemEnums.EnumPages.PAGE5)
      );
      makeRecipe(
         ItemStamp.StampType.PRINTING6,
         new RecipesCommon.ComparableStack(Items.paper),
         OreDictManager.DictFrame.fromOne(ModItems.page_of_, ItemEnums.EnumPages.PAGE6)
      );
      makeRecipe(
         ItemStamp.StampType.PRINTING7,
         new RecipesCommon.ComparableStack(Items.paper),
         OreDictManager.DictFrame.fromOne(ModItems.page_of_, ItemEnums.EnumPages.PAGE7)
      );
      makeRecipe(
         ItemStamp.StampType.PRINTING8,
         new RecipesCommon.ComparableStack(Items.paper),
         OreDictManager.DictFrame.fromOne(ModItems.page_of_, ItemEnums.EnumPages.PAGE8)
      );
   }

   public static void makeRecipe(ItemStamp.StampType type, RecipesCommon.AStack in, Item out) {
      recipes.put(new Tuple.Pair<>(in, type), new ItemStack(out));
   }

   public static void makeRecipe(ItemStamp.StampType type, RecipesCommon.AStack in, ItemStack out) {
      recipes.put(new Tuple.Pair<>(in, type), out);
   }

   @Override
   public String getFileName() {
      return "hbmPress.json";
   }

   @Override
   public Object getRecipeObject() {
      return recipes;
   }

   @Override
   public void readRecipe(JsonElement recipe) {
      JsonObject obj = (JsonObject)recipe;
      RecipesCommon.AStack input = readAStack(obj.get("input").getAsJsonArray());
      ItemStamp.StampType stamp = ItemStamp.StampType.valueOf(obj.get("stamp").getAsString().toUpperCase());
      ItemStack output = readItemStack(obj.get("output").getAsJsonArray());
      if (stamp != null) {
         makeRecipe(stamp, input, output);
      }
   }

   @Override
   public void writeRecipe(Object recipe, JsonWriter writer) throws IOException {
      Entry<Tuple.Pair<RecipesCommon.AStack, ItemStamp.StampType>, ItemStack> entry = (Entry<Tuple.Pair<RecipesCommon.AStack, ItemStamp.StampType>, ItemStack>)recipe;
      writer.name("input");
      writeAStack(entry.getKey().getKey(), writer);
      writer.name("stamp").value(entry.getKey().getValue().name().toLowerCase(Locale.US));
      writer.name("output");
      writeItemStack(entry.getValue(), writer);
   }

   @Override
   public void deleteRecipes() {
      recipes.clear();
   }
}

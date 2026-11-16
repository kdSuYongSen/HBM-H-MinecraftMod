package com.hbm.inventory.material;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.stream.JsonWriter;
import com.hbm.blocks.BlockEnums;
import com.hbm.blocks.ModBlocks;
import com.hbm.inventory.OreDictManager;
import com.hbm.inventory.RecipesCommon;
import com.hbm.inventory.recipes.loader.SerializableRecipe;
import com.hbm.items.ItemEnums;
import com.hbm.items.ModItems;
import com.hbm.util.Compat;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map.Entry;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

public class MatDistribution extends SerializableRecipe {
   @Override
   public void registerDefaults() {
      registerOre("stone", Mats.MAT_STONE, MaterialShapes.BLOCK.q(1));
      registerOre("cobblestone", Mats.MAT_STONE, MaterialShapes.BLOCK.q(1));
      registerEntry(Blocks.obsidian, Mats.MAT_OBSIDIAN, MaterialShapes.BLOCK.q(1));
      registerEntry(Blocks.rail, Mats.MAT_IRON, MaterialShapes.INGOT.q(6, 16));
      registerEntry(Blocks.golden_rail, Mats.MAT_GOLD, MaterialShapes.INGOT.q(6, 6), Mats.MAT_REDSTONE, MaterialShapes.DUST.q(1, 6));
      registerEntry(Blocks.detector_rail, Mats.MAT_IRON, MaterialShapes.INGOT.q(6, 6), Mats.MAT_REDSTONE, MaterialShapes.DUST.q(1, 6));
      registerEntry(Items.minecart, Mats.MAT_IRON, MaterialShapes.INGOT.q(5));
      registerEntry(ModItems.blade_titanium, Mats.MAT_TITANIUM, MaterialShapes.INGOT.q(3));
      registerEntry(ModItems.blade_tungsten, Mats.MAT_TUNGSTEN, MaterialShapes.INGOT.q(3));
      registerEntry(ModItems.blades_steel, Mats.MAT_STEEL, MaterialShapes.INGOT.q(4));
      registerEntry(ModItems.blades_titanium, Mats.MAT_TITANIUM, MaterialShapes.INGOT.q(4));
      registerEntry(ModItems.stamp_stone_flat, Mats.MAT_STONE, MaterialShapes.INGOT.q(3));
      registerEntry(ModItems.stamp_iron_flat, Mats.MAT_IRON, MaterialShapes.INGOT.q(3));
      registerEntry(ModItems.stamp_steel_flat, Mats.MAT_STEEL, MaterialShapes.INGOT.q(3));
      registerEntry(ModItems.stamp_titanium_flat, Mats.MAT_TITANIUM, MaterialShapes.INGOT.q(3));
      registerEntry(ModItems.stamp_obsidian_flat, Mats.MAT_OBSIDIAN, MaterialShapes.INGOT.q(3));
      registerEntry(ModItems.pipes_steel, Mats.MAT_STEEL, MaterialShapes.BLOCK.q(3));
      registerEntry(OreDictManager.DictFrame.fromOne(ModItems.casing, ItemEnums.EnumCasingType.SMALL), Mats.MAT_GUNMETAL, MaterialShapes.PLATE.q(1, 4));
      registerEntry(OreDictManager.DictFrame.fromOne(ModItems.casing, ItemEnums.EnumCasingType.SMALL_STEEL), Mats.MAT_WEAPONSTEEL, MaterialShapes.PLATE.q(1, 4));
      registerEntry(OreDictManager.DictFrame.fromOne(ModItems.casing, ItemEnums.EnumCasingType.LARGE), Mats.MAT_GUNMETAL, MaterialShapes.PLATE.q(1, 2));
      registerEntry(OreDictManager.DictFrame.fromOne(ModItems.casing, ItemEnums.EnumCasingType.LARGE_STEEL), Mats.MAT_WEAPONSTEEL, MaterialShapes.PLATE.q(1, 2));
      registerEntry(Items.minecart, Mats.MAT_IRON, MaterialShapes.INGOT.q(5));
      registerEntry(
         OreDictManager.DictFrame.fromOne(ModItems.chunk_ore, ItemEnums.EnumChunkType.CRYOLITE),
         Mats.MAT_ALUMINIUM,
         MaterialShapes.INGOT.q(1),
         Mats.MAT_SODIUM,
         MaterialShapes.INGOT.q(1)
      );
      if (!Compat.isModLoaded("gregtech")) {
         registerOre(
            OreDictManager.IRON.ore(),
            Mats.MAT_IRON,
            MaterialShapes.INGOT.q(2),
            Mats.MAT_TITANIUM,
            MaterialShapes.NUGGET.q(3),
            Mats.MAT_STONE,
            MaterialShapes.QUART.q(1)
         );
         registerOre(
            OreDictManager.TI.ore(),
            Mats.MAT_TITANIUM,
            MaterialShapes.INGOT.q(2),
            Mats.MAT_IRON,
            MaterialShapes.NUGGET.q(3),
            Mats.MAT_STONE,
            MaterialShapes.QUART.q(1)
         );
         registerOre(OreDictManager.W.ore(), Mats.MAT_TUNGSTEN, MaterialShapes.INGOT.q(2), Mats.MAT_STONE, MaterialShapes.QUART.q(1));
         registerOre(
            OreDictManager.AL.ore(),
            Mats.MAT_ALUMINIUM,
            MaterialShapes.INGOT.q(2),
            Mats.MAT_SODIUM,
            MaterialShapes.NUGGET.q(3),
            Mats.MAT_STONE,
            MaterialShapes.QUART.q(1)
         );
      }

      registerOre(OreDictManager.COAL.ore(), Mats.MAT_CARBON, MaterialShapes.GEM.q(3), Mats.MAT_STONE, MaterialShapes.QUART.q(1));
      registerOre(
         OreDictManager.GOLD.ore(),
         Mats.MAT_GOLD,
         MaterialShapes.INGOT.q(2),
         Mats.MAT_LEAD,
         MaterialShapes.NUGGET.q(3),
         Mats.MAT_STONE,
         MaterialShapes.QUART.q(1)
      );
      registerOre(
         OreDictManager.U.ore(),
         Mats.MAT_URANIUM,
         MaterialShapes.INGOT.q(2),
         Mats.MAT_LEAD,
         MaterialShapes.NUGGET.q(3),
         Mats.MAT_STONE,
         MaterialShapes.QUART.q(1)
      );

      for (String ore : OreDictManager.TH232.all(MaterialShapes.ONLY_ORE)) {
         registerOre(ore, Mats.MAT_THORIUM, MaterialShapes.INGOT.q(2), Mats.MAT_URANIUM, MaterialShapes.NUGGET.q(3), Mats.MAT_STONE, MaterialShapes.QUART.q(1));
      }

      registerOre(OreDictManager.CU.ore(), Mats.MAT_COPPER, MaterialShapes.INGOT.q(2), Mats.MAT_STONE, MaterialShapes.QUART.q(1));
      registerOre(
         OreDictManager.PB.ore(),
         Mats.MAT_LEAD,
         MaterialShapes.INGOT.q(2),
         Mats.MAT_GOLD,
         MaterialShapes.NUGGET.q(1),
         Mats.MAT_STONE,
         MaterialShapes.QUART.q(1)
      );
      registerOre(OreDictManager.BE.ore(), Mats.MAT_BERYLLIUM, MaterialShapes.INGOT.q(2), Mats.MAT_STONE, MaterialShapes.QUART.q(1));
      registerOre(OreDictManager.CO.ore(), Mats.MAT_COBALT, MaterialShapes.INGOT.q(1), Mats.MAT_STONE, MaterialShapes.QUART.q(1));
      registerOre(OreDictManager.REDSTONE.ore(), Mats.MAT_REDSTONE, MaterialShapes.INGOT.q(4), Mats.MAT_STONE, MaterialShapes.QUART.q(1));
      registerOre(OreDictManager.HEMATITE.ore(), Mats.MAT_HEMATITE, MaterialShapes.INGOT.q(1));
      registerOre(OreDictManager.MALACHITE.ore(), Mats.MAT_MALACHITE, MaterialShapes.INGOT.q(6));
      registerEntry(OreDictManager.DictFrame.fromOne(ModBlocks.stone_resource, BlockEnums.EnumStoneType.LIMESTONE), Mats.MAT_FLUX, MaterialShapes.DUST.q(10));
      registerEntry(ModItems.powder_flux, Mats.MAT_FLUX, MaterialShapes.DUST.q(1));
      registerEntry(new ItemStack(Items.coal, 1, 1), Mats.MAT_CARBON, MaterialShapes.NUGGET.q(3));
      registerEntry(OreDictManager.DictFrame.fromOne(ModItems.powder_ash, ItemEnums.EnumAshType.WOOD), Mats.MAT_CARBON, MaterialShapes.NUGGET.q(1));
      registerEntry(OreDictManager.DictFrame.fromOne(ModItems.powder_ash, ItemEnums.EnumAshType.COAL), Mats.MAT_CARBON, MaterialShapes.NUGGET.q(2));
      registerEntry(OreDictManager.DictFrame.fromOne(ModItems.powder_ash, ItemEnums.EnumAshType.MISC), Mats.MAT_CARBON, MaterialShapes.NUGGET.q(1));
   }

   public static void registerEntry(Object key, Object... matDef) {
      RecipesCommon.ComparableStack comp = null;
      if (key instanceof Item) {
         comp = new RecipesCommon.ComparableStack((Item)key);
      }

      if (key instanceof Block) {
         comp = new RecipesCommon.ComparableStack((Block)key);
      }

      if (key instanceof ItemStack) {
         comp = new RecipesCommon.ComparableStack((ItemStack)key);
      }

      if (key instanceof RecipesCommon.ComparableStack) {
         comp = (RecipesCommon.ComparableStack)key;
      }

      if (comp != null) {
         if (matDef.length % 2 != 1) {
            List<Mats.MaterialStack> stacks = new ArrayList<>();

            for (int i = 0; i < matDef.length; i += 2) {
               stacks.add(new Mats.MaterialStack((NTMMaterial)matDef[i], (Integer)matDef[i + 1]));
            }

            if (!stacks.isEmpty()) {
               Mats.materialEntries.put(comp, stacks);
            }
         }
      }
   }

   public static void registerOre(String key, Object... matDef) {
      if (matDef.length % 2 != 1) {
         List<Mats.MaterialStack> stacks = new ArrayList<>();

         for (int i = 0; i < matDef.length; i += 2) {
            stacks.add(new Mats.MaterialStack((NTMMaterial)matDef[i], (Integer)matDef[i + 1]));
         }

         if (!stacks.isEmpty()) {
            Mats.materialOreEntries.put(key, stacks);
         }
      }
   }

   @Override
   public String getFileName() {
      return "hbmCrucibleSmelting.json";
   }

   @Override
   public Object getRecipeObject() {
      List entries = new ArrayList();
      entries.addAll(Mats.materialEntries.entrySet());
      entries.addAll(Mats.materialOreEntries.entrySet());
      return entries;
   }

   @Override
   public void readRecipe(JsonElement recipe) {
      JsonObject obj = (JsonObject)recipe;
      RecipesCommon.AStack input = readAStack(obj.get("input").getAsJsonArray());
      List<Mats.MaterialStack> materials = new ArrayList<>();
      JsonArray output = obj.get("output").getAsJsonArray();

      for (int i = 0; i < output.size(); i++) {
         JsonArray entry = output.get(i).getAsJsonArray();
         String mat = entry.get(0).getAsString();
         int amount = entry.get(1).getAsInt();
         materials.add(new Mats.MaterialStack(Mats.matByName.get(mat), amount));
      }

      if (input instanceof RecipesCommon.ComparableStack) {
         Mats.materialEntries.put((RecipesCommon.ComparableStack)input, materials);
      } else if (input instanceof RecipesCommon.OreDictStack) {
         Mats.materialOreEntries.put(((RecipesCommon.OreDictStack)input).name, materials);
      }
   }

   @Override
   public void writeRecipe(Object recipe, JsonWriter writer) throws IOException {
      RecipesCommon.AStack toSmelt = null;
      Entry entry = (Entry)recipe;
      List<Mats.MaterialStack> materials = (List<Mats.MaterialStack>)entry.getValue();
      if (entry.getKey() instanceof String) {
         toSmelt = new RecipesCommon.OreDictStack((String)entry.getKey());
      } else if (entry.getKey() instanceof RecipesCommon.ComparableStack) {
         toSmelt = (RecipesCommon.ComparableStack)entry.getKey();
      }

      if (toSmelt != null) {
         writer.name("input");
         writeAStack(toSmelt, writer);
         writer.name("output").beginArray();
         writer.setIndent("");

         for (Mats.MaterialStack stack : materials) {
            writer.beginArray();
            writer.value(stack.material.names[0]).value(stack.amount);
            writer.endArray();
         }

         writer.endArray();
         writer.setIndent("  ");
      }
   }

   @Override
   public void deleteRecipes() {
      Mats.materialEntries.clear();
      Mats.materialOreEntries.clear();
   }

   @Override
   public String getComment() {
      return "Defines a set of items that can be smelted. Smelting generated from the ore dictionary (prefix + material) is auto-generated and cannot be changed. This config only changes fixed items (like recycling for certain metallic objects) and ores (with variable byproducts). Amounts used are in quanta (1 quantum is 1/72 of an ingot or 1/8 of a nugget). Material names are the ore dict suffixes, case-sensitive.";
   }
}

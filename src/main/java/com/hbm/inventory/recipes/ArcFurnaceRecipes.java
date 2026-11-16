package com.hbm.inventory.recipes;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.stream.JsonWriter;
import com.hbm.blocks.ModBlocks;
import com.hbm.blocks.generic.BlockNTMSand;
import com.hbm.inventory.OreDictManager;
import com.hbm.inventory.RecipesCommon;
import com.hbm.inventory.material.MaterialShapes;
import com.hbm.inventory.material.Mats;
import com.hbm.inventory.material.NTMMaterial;
import com.hbm.inventory.recipes.loader.SerializableRecipe;
import com.hbm.items.ModItems;
import com.hbm.items.machine.ItemScraps;
import com.hbm.items.special.ItemBedrockOreNew;
import com.hbm.util.Tuple;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map.Entry;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.FurnaceRecipes;
import net.minecraftforge.oredict.OreDictionary;

public class ArcFurnaceRecipes extends SerializableRecipe {
   public static List<Tuple.Pair<RecipesCommon.AStack, ArcFurnaceRecipes.ArcFurnaceRecipe>> recipeList = new ArrayList<>();
   public static HashMap<RecipesCommon.ComparableStack, ArcFurnaceRecipes.ArcFurnaceRecipe> fastCacheSolid = new HashMap<>();
   public static HashMap<RecipesCommon.ComparableStack, ArcFurnaceRecipes.ArcFurnaceRecipe> fastCacheLiquid = new HashMap<>();
   public static HashSet<RecipesCommon.ComparableStack> occupiedSolid = new HashSet<>();
   public static HashSet<RecipesCommon.ComparableStack> occupiedLiquid = new HashSet<>();

   @Override
   public void registerDefaults() {
      register(
         new RecipesCommon.OreDictStack("sand"),
         new ArcFurnaceRecipes.ArcFurnaceRecipe()
            .solid(new ItemStack(ModItems.nugget_silicon))
            .fluid(new Mats.MaterialStack(Mats.MAT_SILICON, MaterialShapes.NUGGET.q(1)))
      );
      register(
         new RecipesCommon.ComparableStack(Items.flint),
         new ArcFurnaceRecipes.ArcFurnaceRecipe()
            .solid(new ItemStack(ModItems.nugget_silicon, 4))
            .fluid(new Mats.MaterialStack(Mats.MAT_SILICON, MaterialShapes.INGOT.q(1, 2)))
      );
      register(
         new RecipesCommon.OreDictStack(OreDictManager.QUARTZ.gem()),
         new ArcFurnaceRecipes.ArcFurnaceRecipe()
            .solid(new ItemStack(ModItems.nugget_silicon, 3))
            .fluid(new Mats.MaterialStack(Mats.MAT_SILICON, MaterialShapes.NUGGET.q(3)))
      );
      register(
         new RecipesCommon.OreDictStack(OreDictManager.QUARTZ.dust()),
         new ArcFurnaceRecipes.ArcFurnaceRecipe()
            .solid(new ItemStack(ModItems.nugget_silicon, 3))
            .fluid(new Mats.MaterialStack(Mats.MAT_SILICON, MaterialShapes.NUGGET.q(3)))
      );
      register(
         new RecipesCommon.OreDictStack(OreDictManager.QUARTZ.block()),
         new ArcFurnaceRecipes.ArcFurnaceRecipe()
            .solid(new ItemStack(ModItems.nugget_silicon, 12))
            .fluid(new Mats.MaterialStack(Mats.MAT_SILICON, MaterialShapes.NUGGET.q(12)))
      );
      register(
         new RecipesCommon.OreDictStack(OreDictManager.FIBER.ingot()),
         new ArcFurnaceRecipes.ArcFurnaceRecipe()
            .solid(new ItemStack(ModItems.nugget_silicon, 4))
            .fluid(new Mats.MaterialStack(Mats.MAT_SILICON, MaterialShapes.INGOT.q(1, 2)))
      );
      register(
         new RecipesCommon.OreDictStack(OreDictManager.FIBER.block()),
         new ArcFurnaceRecipes.ArcFurnaceRecipe()
            .solid(new ItemStack(ModItems.nugget_silicon, 40))
            .fluid(new Mats.MaterialStack(Mats.MAT_SILICON, MaterialShapes.INGOT.q(9, 2)))
      );
      register(
         new RecipesCommon.OreDictStack(OreDictManager.ASBESTOS.ingot()),
         new ArcFurnaceRecipes.ArcFurnaceRecipe()
            .solid(new ItemStack(ModItems.nugget_silicon, 4))
            .fluid(new Mats.MaterialStack(Mats.MAT_SILICON, MaterialShapes.INGOT.q(1, 2)))
      );
      register(
         new RecipesCommon.OreDictStack(OreDictManager.ASBESTOS.dust()),
         new ArcFurnaceRecipes.ArcFurnaceRecipe()
            .solid(new ItemStack(ModItems.nugget_silicon, 4))
            .fluid(new Mats.MaterialStack(Mats.MAT_SILICON, MaterialShapes.INGOT.q(1, 2)))
      );
      register(
         new RecipesCommon.OreDictStack(OreDictManager.ASBESTOS.block()),
         new ArcFurnaceRecipes.ArcFurnaceRecipe()
            .solid(new ItemStack(ModItems.nugget_silicon, 40))
            .fluid(new Mats.MaterialStack(Mats.MAT_SILICON, MaterialShapes.INGOT.q(9, 2)))
      );
      register(
         new RecipesCommon.OreDictStack(OreDictManager.ILMENITE.ingot()),
         new ArcFurnaceRecipes.ArcFurnaceRecipe()
            .solid(new ItemStack(ModItems.ingot_titanium, 3))
            .fluid(new Mats.MaterialStack(Mats.MAT_TITANIUM, MaterialShapes.INGOT.q(3)), new Mats.MaterialStack(Mats.MAT_IRON, MaterialShapes.INGOT.q(2)))
      );
      register(
         new RecipesCommon.ComparableStack(ModBlocks.sand_mix, 1, BlockNTMSand.EnumSandType.QUARTZ),
         new ArcFurnaceRecipes.ArcFurnaceRecipe().solid(new ItemStack(ModBlocks.glass_quartz))
      );
      register(
         new RecipesCommon.OreDictStack(OreDictManager.BORAX.dust()),
         new ArcFurnaceRecipes.ArcFurnaceRecipe()
            .solid(new ItemStack(ModItems.powder_boron_tiny, 3))
            .fluid(new Mats.MaterialStack(Mats.MAT_BORON, MaterialShapes.NUGGET.q(3)))
      );

      for (ItemBedrockOreNew.BedrockOreType type : ItemBedrockOreNew.BedrockOreType.values()) {
         register(
            new RecipesCommon.ComparableStack(ItemBedrockOreNew.make(ItemBedrockOreNew.BedrockOreGrade.SULFURIC_BYPRODUCT, type)),
            new ArcFurnaceRecipes.ArcFurnaceRecipe().solid(ItemBedrockOreNew.make(ItemBedrockOreNew.BedrockOreGrade.SULFURIC_ARC, type, 2))
         );
         register(
            new RecipesCommon.ComparableStack(ItemBedrockOreNew.make(ItemBedrockOreNew.BedrockOreGrade.SULFURIC_ROASTED, type)),
            new ArcFurnaceRecipes.ArcFurnaceRecipe().solid(ItemBedrockOreNew.make(ItemBedrockOreNew.BedrockOreGrade.SULFURIC_ARC, type, 4))
         );
         register(
            new RecipesCommon.ComparableStack(ItemBedrockOreNew.make(ItemBedrockOreNew.BedrockOreGrade.SOLVENT_BYPRODUCT, type)),
            new ArcFurnaceRecipes.ArcFurnaceRecipe().solid(ItemBedrockOreNew.make(ItemBedrockOreNew.BedrockOreGrade.SOLVENT_ARC, type, 2))
         );
         register(
            new RecipesCommon.ComparableStack(ItemBedrockOreNew.make(ItemBedrockOreNew.BedrockOreGrade.SOLVENT_ROASTED, type)),
            new ArcFurnaceRecipes.ArcFurnaceRecipe().solid(ItemBedrockOreNew.make(ItemBedrockOreNew.BedrockOreGrade.SOLVENT_ARC, type, 4))
         );
         register(
            new RecipesCommon.ComparableStack(ItemBedrockOreNew.make(ItemBedrockOreNew.BedrockOreGrade.RAD_BYPRODUCT, type)),
            new ArcFurnaceRecipes.ArcFurnaceRecipe().solid(ItemBedrockOreNew.make(ItemBedrockOreNew.BedrockOreGrade.RAD_ARC, type, 2))
         );
         register(
            new RecipesCommon.ComparableStack(ItemBedrockOreNew.make(ItemBedrockOreNew.BedrockOreGrade.RAD_ROASTED, type)),
            new ArcFurnaceRecipes.ArcFurnaceRecipe().solid(ItemBedrockOreNew.make(ItemBedrockOreNew.BedrockOreGrade.RAD_ARC, type, 4))
         );
         register(
            new RecipesCommon.ComparableStack(ItemBedrockOreNew.make(ItemBedrockOreNew.BedrockOreGrade.PRIMARY_FIRST, type)),
            new ArcFurnaceRecipes.ArcFurnaceRecipe().fluidNull(ItemBedrockOreNew.toFluid(type.primary1, 5.0), ItemBedrockOreNew.toFluid(type.primary2, 2.0))
         );
         register(
            new RecipesCommon.ComparableStack(ItemBedrockOreNew.make(ItemBedrockOreNew.BedrockOreGrade.PRIMARY_SECOND, type)),
            new ArcFurnaceRecipes.ArcFurnaceRecipe().fluidNull(ItemBedrockOreNew.toFluid(type.primary1, 2.0), ItemBedrockOreNew.toFluid(type.primary2, 5.0))
         );
         register(
            new RecipesCommon.ComparableStack(ItemBedrockOreNew.make(ItemBedrockOreNew.BedrockOreGrade.CRUMBS, type)),
            new ArcFurnaceRecipes.ArcFurnaceRecipe().fluidNull(ItemBedrockOreNew.toFluid(type.primary1, 1.0), ItemBedrockOreNew.toFluid(type.primary2, 1.0))
         );
         int i3 = 3;
         register(
            new RecipesCommon.ComparableStack(ItemBedrockOreNew.make(ItemBedrockOreNew.BedrockOreGrade.SULFURIC_WASHED, type)),
            new ArcFurnaceRecipes.ArcFurnaceRecipe()
               .fluidNull(
                  ItemBedrockOreNew.toFluid(type.byproductAcid1, i3),
                  ItemBedrockOreNew.toFluid(type.byproductAcid2, i3),
                  ItemBedrockOreNew.toFluid(type.byproductAcid3, i3)
               )
         );
         register(
            new RecipesCommon.ComparableStack(ItemBedrockOreNew.make(ItemBedrockOreNew.BedrockOreGrade.SOLVENT_WASHED, type)),
            new ArcFurnaceRecipes.ArcFurnaceRecipe()
               .fluidNull(
                  ItemBedrockOreNew.toFluid(type.byproductSolvent1, i3),
                  ItemBedrockOreNew.toFluid(type.byproductSolvent2, i3),
                  ItemBedrockOreNew.toFluid(type.byproductSolvent3, i3)
               )
         );
         register(
            new RecipesCommon.ComparableStack(ItemBedrockOreNew.make(ItemBedrockOreNew.BedrockOreGrade.RAD_WASHED, type)),
            new ArcFurnaceRecipes.ArcFurnaceRecipe()
               .fluidNull(
                  ItemBedrockOreNew.toFluid(type.byproductRad1, i3),
                  ItemBedrockOreNew.toFluid(type.byproductRad2, i3),
                  ItemBedrockOreNew.toFluid(type.byproductRad3, i3)
               )
         );
      }

      for (NTMMaterial material : Mats.orderedList) {
         int in = material.convIn;
         int out = material.convOut;
         NTMMaterial convert = material.smeltsInto;
         if (convert.smeltable == NTMMaterial.SmeltingBehavior.SMELTABLE) {
            for (MaterialShapes shape : MaterialShapes.allShapes) {
               if (!shape.noAutogen) {
                  String name = shape.name() + material.names[0];
                  if (!OreDictionary.getOres(name).isEmpty()) {
                     RecipesCommon.OreDictStack dict = new RecipesCommon.OreDictStack(name);
                     ArcFurnaceRecipes.ArcFurnaceRecipe recipe = new ArcFurnaceRecipes.ArcFurnaceRecipe();
                     recipe.fluid(new Mats.MaterialStack(convert, shape.q(1) * out / in));
                     register(dict, recipe);
                  }
               }
            }
         }
      }

      for (Entry<String, List<Mats.MaterialStack>> entry : Mats.materialOreEntries.entrySet()) {
         RecipesCommon.OreDictStack dict = new RecipesCommon.OreDictStack(entry.getKey());
         addCustomSmeltable(dict, entry.getValue());
      }

      for (Entry<RecipesCommon.ComparableStack, List<Mats.MaterialStack>> entry : Mats.materialEntries.entrySet()) {
         addCustomSmeltable(entry.getKey(), entry.getValue());
      }

      registerFurnaceSmeltables();
   }

   public static void registerFurnaceSmeltables() {
      for (Object o : FurnaceRecipes.smelting().getSmeltingList().entrySet()) {
         Entry entry = (Entry)o;
         ItemStack input = (ItemStack)entry.getKey();
         ItemStack output = (ItemStack)entry.getValue();
         if (input != null && output != null) {
            RecipesCommon.ComparableStack comp = new RecipesCommon.ComparableStack(input);
            if (OreDictManager.arcSmeltable.contains(comp) || OreDictManager.arcSmeltable.contains(new RecipesCommon.ComparableStack(output))) {
               ArcFurnaceRecipes.ArcFurnaceRecipe recipe = new ArcFurnaceRecipes.ArcFurnaceRecipe();
               recipe.solid(output.copy());
               register(comp, recipe);
            }
         }
      }
   }

   public static void register(RecipesCommon.AStack input, ArcFurnaceRecipes.ArcFurnaceRecipe output) {
      List<ItemStack> inputs = input.extractForNEI();

      for (ItemStack stack : inputs) {
         RecipesCommon.ComparableStack compStack = new RecipesCommon.ComparableStack(stack);
         if (compStack.meta == 32767) {
            compStack.meta = 0;
         }

         if (output.solidOutput != null && occupiedSolid.contains(compStack)) {
            return;
         }

         if (output.fluidOutput != null && occupiedLiquid.contains(compStack)) {
            return;
         }
      }

      recipeList.add(new Tuple.Pair<>(input, output));

      for (ItemStack stack : inputs) {
         RecipesCommon.ComparableStack compStackx = new RecipesCommon.ComparableStack(stack);
         if (compStackx.meta == 32767) {
            compStackx.meta = 0;
         }

         if (output.solidOutput != null) {
            occupiedSolid.add(compStackx);
         }

         if (output.fluidOutput != null) {
            occupiedLiquid.add(compStackx);
         }
      }
   }

   private static void addCustomSmeltable(RecipesCommon.AStack astack, List<Mats.MaterialStack> mats) {
      List<Mats.MaterialStack> smeltables = new ArrayList<>();

      for (Mats.MaterialStack mat : mats) {
         if (mat.material.smeltable == NTMMaterial.SmeltingBehavior.SMELTABLE) {
            smeltables.add(mat);
         }
      }

      if (!smeltables.isEmpty()) {
         ArcFurnaceRecipes.ArcFurnaceRecipe recipe = new ArcFurnaceRecipes.ArcFurnaceRecipe();
         recipe.fluid(smeltables.toArray(new Mats.MaterialStack[0]));
         register(astack, recipe);
      }
   }

   public static ArcFurnaceRecipes.ArcFurnaceRecipe getOutput(ItemStack stack, boolean liquid) {
      if (stack != null && stack.getItem() != null) {
         if (stack.getItem() == ModItems.scraps && liquid) {
            NTMMaterial mat = Mats.matById.get(stack.getItemDamage());
            if (mat == null) {
               return null;
            }

            Mats.MaterialStack mats = ItemScraps.getMats(stack);
            if (mats.material.smeltable == NTMMaterial.SmeltingBehavior.SMELTABLE) {
               return new ArcFurnaceRecipes.ArcFurnaceRecipe().fluid(mats);
            }
         }

         RecipesCommon.ComparableStack cacheKey = new RecipesCommon.ComparableStack(stack).makeSingular();
         if (!liquid && fastCacheSolid.containsKey(cacheKey)) {
            return fastCacheSolid.get(cacheKey);
         } else if (liquid && fastCacheLiquid.containsKey(cacheKey)) {
            return fastCacheLiquid.get(cacheKey);
         } else {
            for (Tuple.Pair<RecipesCommon.AStack, ArcFurnaceRecipes.ArcFurnaceRecipe> entry : recipeList) {
               if (entry.getKey().matchesRecipe(stack, true)) {
                  ArcFurnaceRecipes.ArcFurnaceRecipe rec = entry.getValue();
                  if (liquid && rec.fluidOutput != null || !liquid && rec.solidOutput != null) {
                     if (!liquid) {
                        fastCacheSolid.put(cacheKey, rec);
                     }

                     if (liquid) {
                        fastCacheLiquid.put(cacheKey, rec);
                     }

                     return rec;
                  }
               }
            }

            if (!liquid) {
               fastCacheSolid.put(cacheKey, null);
            }

            if (liquid) {
               fastCacheLiquid.put(cacheKey, null);
            }

            return null;
         }
      } else {
         return null;
      }
   }

   public static HashMap getSolidRecipes() {
      HashMap<Object, Object> recipes = new HashMap<>();

      for (Tuple.Pair<RecipesCommon.AStack, ArcFurnaceRecipes.ArcFurnaceRecipe> recipe : recipeList) {
         if (recipe.getValue().solidOutput != null) {
            recipes.put(recipe.getKey().copy(), recipe.getValue().solidOutput.copy());
         }
      }

      return recipes;
   }

   public static HashMap getFluidRecipes() {
      HashMap<Object, Object> recipes = new HashMap<>();

      for (Tuple.Pair<RecipesCommon.AStack, ArcFurnaceRecipes.ArcFurnaceRecipe> recipe : recipeList) {
         if (recipe.getValue().fluidOutput != null && recipe.getValue().fluidOutput.length > 0) {
            Object[] out = new Object[recipe.getValue().fluidOutput.length];

            for (int i = 0; i < out.length; i++) {
               out[i] = ItemScraps.create(recipe.getValue().fluidOutput[i], true);
            }

            recipes.put(recipe.getKey().copy(), out);
         }
      }

      for (NTMMaterial mat : Mats.orderedList) {
         if (mat.smeltable == NTMMaterial.SmeltingBehavior.SMELTABLE) {
            recipes.put(new ItemStack(ModItems.scraps, 1, mat.id), ItemScraps.create(new Mats.MaterialStack(mat, MaterialShapes.INGOT.q(1)), true));
         }
      }

      return recipes;
   }

   @Override
   public String getFileName() {
      return "hbmArcFurnace.json";
   }

   @Override
   public Object getRecipeObject() {
      return recipeList;
   }

   @Override
   public void deleteRecipes() {
      occupiedSolid.clear();
      occupiedLiquid.clear();
      recipeList.clear();
      fastCacheSolid.clear();
      fastCacheLiquid.clear();
   }

   @Override
   public void readRecipe(JsonElement recipe) {
      JsonObject rec = (JsonObject)recipe;
      ArcFurnaceRecipes.ArcFurnaceRecipe arc = new ArcFurnaceRecipes.ArcFurnaceRecipe();
      RecipesCommon.AStack input = readAStack(rec.get("input").getAsJsonArray());
      if (rec.has("solid")) {
         arc.solid(readItemStack(rec.get("solid").getAsJsonArray()));
      }

      if (rec.has("fluid")) {
         JsonArray fluids = rec.get("fluid").getAsJsonArray();
         List<Mats.MaterialStack> mats = new ArrayList<>();

         for (JsonElement fluid : fluids) {
            JsonArray matStack = fluid.getAsJsonArray();
            Mats.MaterialStack stack = new Mats.MaterialStack(Mats.matByName.get(matStack.get(0).getAsString()), matStack.get(1).getAsInt());
            if (stack.material.smeltable == NTMMaterial.SmeltingBehavior.SMELTABLE) {
               mats.add(stack);
            }
         }

         if (!mats.isEmpty()) {
            arc.fluid(mats.toArray(new Mats.MaterialStack[0]));
         }
      }

      register(input, arc);
   }

   @Override
   public void writeRecipe(Object recipe, JsonWriter writer) throws IOException {
      Tuple.Pair<RecipesCommon.AStack, ArcFurnaceRecipes.ArcFurnaceRecipe> rec = (Tuple.Pair<RecipesCommon.AStack, ArcFurnaceRecipes.ArcFurnaceRecipe>)recipe;
      writer.name("input");
      writeAStack(rec.getKey(), writer);
      if (rec.getValue().solidOutput != null) {
         writer.name("solid");
         writeItemStack(rec.getValue().solidOutput, writer);
      }

      if (rec.getValue().fluidOutput != null) {
         writer.name("fluid").beginArray();
         writer.setIndent("");

         for (Mats.MaterialStack stack : rec.getValue().fluidOutput) {
            writer.beginArray();
            writer.value(stack.material.names[0]).value(stack.amount);
            writer.endArray();
         }

         writer.endArray();
         writer.setIndent("  ");
      }
   }

   public static class ArcFurnaceRecipe {
      public Mats.MaterialStack[] fluidOutput;
      public ItemStack solidOutput;

      public ArcFurnaceRecipes.ArcFurnaceRecipe fluid(Mats.MaterialStack... outputs) {
         this.fluidOutput = outputs;
         return this;
      }

      public ArcFurnaceRecipes.ArcFurnaceRecipe fluidNull(Mats.MaterialStack... outputs) {
         List<Mats.MaterialStack> mat = new ArrayList<>();

         for (Mats.MaterialStack stack : outputs) {
            if (stack != null) {
               mat.add(stack);
            }
         }

         if (!mat.isEmpty()) {
            this.fluidOutput = mat.toArray(new Mats.MaterialStack[0]);
         }

         return this;
      }

      public ArcFurnaceRecipes.ArcFurnaceRecipe solid(ItemStack output) {
         this.solidOutput = output;
         return this;
      }
   }
}

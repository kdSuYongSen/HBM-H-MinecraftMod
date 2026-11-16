package com.hbm.inventory.recipes;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.stream.JsonWriter;
import com.hbm.inventory.FluidStack;
import com.hbm.inventory.OreDictManager;
import com.hbm.inventory.RecipesCommon;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.recipes.loader.SerializableRecipe;
import com.hbm.items.ItemEnums;
import com.hbm.items.ModItems;
import com.hbm.items.machine.ItemFluidIcon;
import com.hbm.items.special.ItemBedrockOreNew;
import com.hbm.util.Tuple;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map.Entry;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;

public class CombinationRecipes extends SerializableRecipe {
   public static HashMap<Object, Tuple.Pair<ItemStack, FluidStack>> recipes = new HashMap<>();

   @Override
   public void registerDefaults() {
      recipes.put(
         OreDictManager.COAL.gem(),
         new Tuple.Pair<>(OreDictManager.DictFrame.fromOne(ModItems.coke, ItemEnums.EnumCokeType.COAL), new FluidStack(Fluids.COALCREOSOTE, 100))
      );
      recipes.put(
         OreDictManager.COAL.dust(),
         new Tuple.Pair<>(OreDictManager.DictFrame.fromOne(ModItems.coke, ItemEnums.EnumCokeType.COAL), new FluidStack(Fluids.COALCREOSOTE, 100))
      );
      recipes.put(
         new RecipesCommon.ComparableStack(OreDictManager.DictFrame.fromOne(ModItems.briquette, ItemEnums.EnumBriquetteType.COAL)),
         new Tuple.Pair<>(OreDictManager.DictFrame.fromOne(ModItems.coke, ItemEnums.EnumCokeType.COAL), new FluidStack(Fluids.COALCREOSOTE, 150))
      );
      recipes.put(
         OreDictManager.LIGNITE.gem(),
         new Tuple.Pair<>(OreDictManager.DictFrame.fromOne(ModItems.coke, ItemEnums.EnumCokeType.LIGNITE), new FluidStack(Fluids.COALCREOSOTE, 50))
      );
      recipes.put(
         OreDictManager.LIGNITE.dust(),
         new Tuple.Pair<>(OreDictManager.DictFrame.fromOne(ModItems.coke, ItemEnums.EnumCokeType.LIGNITE), new FluidStack(Fluids.COALCREOSOTE, 50))
      );
      recipes.put(
         new RecipesCommon.ComparableStack(OreDictManager.DictFrame.fromOne(ModItems.briquette, ItemEnums.EnumBriquetteType.LIGNITE)),
         new Tuple.Pair<>(OreDictManager.DictFrame.fromOne(ModItems.coke, ItemEnums.EnumCokeType.LIGNITE), new FluidStack(Fluids.COALCREOSOTE, 100))
      );
      recipes.put(OreDictManager.CHLOROCALCITE.dust(), new Tuple.Pair<>(new ItemStack(ModItems.powder_calcium), new FluidStack(Fluids.CHLORINE, 250)));
      recipes.put(OreDictManager.MOLYSITE.dust(), new Tuple.Pair<>(new ItemStack(Items.iron_ingot), new FluidStack(Fluids.CHLORINE, 250)));
      recipes.put(OreDictManager.CINNABAR.crystal(), new Tuple.Pair<>(new ItemStack(ModItems.sulfur), new FluidStack(Fluids.MERCURY, 100)));
      recipes.put(
         new RecipesCommon.ComparableStack(Items.glowstone_dust), new Tuple.Pair<>(new ItemStack(ModItems.sulfur), new FluidStack(Fluids.CHLORINE, 100))
      );
      recipes.put(OreDictManager.SODALITE.gem(), new Tuple.Pair<>(new ItemStack(ModItems.powder_sodium), new FluidStack(Fluids.CHLORINE, 100)));
      recipes.put(
         new RecipesCommon.ComparableStack(OreDictManager.DictFrame.fromOne(ModItems.chunk_ore, ItemEnums.EnumChunkType.CRYOLITE)),
         new Tuple.Pair<>(new ItemStack(ModItems.powder_aluminium, 1), new FluidStack(Fluids.LYE, 150))
      );
      recipes.put(OreDictManager.NA.dust(), new Tuple.Pair<>(null, new FluidStack(Fluids.SODIUM, 100)));
      recipes.put(OreDictManager.LIMESTONE.dust(), new Tuple.Pair<>(new ItemStack(ModItems.powder_calcium), new FluidStack(Fluids.CARBONDIOXIDE, 50)));
      recipes.put("logWood", new Tuple.Pair<>(new ItemStack(Items.coal, 1, 1), new FluidStack(Fluids.WOODOIL, 250)));
      recipes.put(
         "treeSapling", new Tuple.Pair<>(OreDictManager.DictFrame.fromOne(ModItems.powder_ash, ItemEnums.EnumAshType.WOOD), new FluidStack(Fluids.WOODOIL, 50))
      );
      recipes.put(
         new RecipesCommon.ComparableStack(OreDictManager.DictFrame.fromOne(ModItems.briquette, ItemEnums.EnumBriquetteType.WOOD)),
         new Tuple.Pair<>(new ItemStack(Items.coal, 1, 1), new FluidStack(Fluids.WOODOIL, 500))
      );
      recipes.put(
         new RecipesCommon.ComparableStack(OreDictManager.DictFrame.fromOne(ModItems.oil_tar, ItemEnums.EnumTarType.CRUDE)),
         new Tuple.Pair<>(OreDictManager.DictFrame.fromOne(ModItems.coke, ItemEnums.EnumCokeType.PETROLEUM), null)
      );
      recipes.put(
         new RecipesCommon.ComparableStack(OreDictManager.DictFrame.fromOne(ModItems.oil_tar, ItemEnums.EnumTarType.CRACK)),
         new Tuple.Pair<>(OreDictManager.DictFrame.fromOne(ModItems.coke, ItemEnums.EnumCokeType.PETROLEUM), null)
      );
      recipes.put(
         new RecipesCommon.ComparableStack(OreDictManager.DictFrame.fromOne(ModItems.oil_tar, ItemEnums.EnumTarType.COAL)),
         new Tuple.Pair<>(OreDictManager.DictFrame.fromOne(ModItems.coke, ItemEnums.EnumCokeType.COAL), null)
      );
      recipes.put(
         new RecipesCommon.ComparableStack(OreDictManager.DictFrame.fromOne(ModItems.oil_tar, ItemEnums.EnumTarType.WOOD)),
         new Tuple.Pair<>(OreDictManager.DictFrame.fromOne(ModItems.coke, ItemEnums.EnumCokeType.COAL), null)
      );
      recipes.put(new RecipesCommon.ComparableStack(Items.reeds), new Tuple.Pair<>(new ItemStack(Items.sugar, 2), new FluidStack(Fluids.ETHANOL, 50)));
      recipes.put(new RecipesCommon.ComparableStack(Blocks.clay), new Tuple.Pair<>(new ItemStack(Blocks.brick_block, 1), null));

      for (ItemBedrockOreNew.BedrockOreType type : ItemBedrockOreNew.BedrockOreType.values()) {
         recipes.put(
            new RecipesCommon.ComparableStack(ItemBedrockOreNew.make(ItemBedrockOreNew.BedrockOreGrade.BASE, type)),
            new Tuple.Pair<>(ItemBedrockOreNew.make(ItemBedrockOreNew.BedrockOreGrade.BASE_ROASTED, type), new FluidStack(Fluids.VITRIOL, 50))
         );
         recipes.put(
            new RecipesCommon.ComparableStack(ItemBedrockOreNew.make(ItemBedrockOreNew.BedrockOreGrade.PRIMARY, type)),
            new Tuple.Pair<>(ItemBedrockOreNew.make(ItemBedrockOreNew.BedrockOreGrade.PRIMARY_ROASTED, type), new FluidStack(Fluids.VITRIOL, 50))
         );
         recipes.put(
            new RecipesCommon.ComparableStack(ItemBedrockOreNew.make(ItemBedrockOreNew.BedrockOreGrade.SULFURIC_BYPRODUCT, type)),
            new Tuple.Pair<>(ItemBedrockOreNew.make(ItemBedrockOreNew.BedrockOreGrade.SULFURIC_ROASTED, type), new FluidStack(Fluids.VITRIOL, 50))
         );
         recipes.put(
            new RecipesCommon.ComparableStack(ItemBedrockOreNew.make(ItemBedrockOreNew.BedrockOreGrade.SOLVENT_BYPRODUCT, type)),
            new Tuple.Pair<>(ItemBedrockOreNew.make(ItemBedrockOreNew.BedrockOreGrade.SOLVENT_ROASTED, type), new FluidStack(Fluids.VITRIOL, 50))
         );
         recipes.put(
            new RecipesCommon.ComparableStack(ItemBedrockOreNew.make(ItemBedrockOreNew.BedrockOreGrade.RAD_BYPRODUCT, type)),
            new Tuple.Pair<>(ItemBedrockOreNew.make(ItemBedrockOreNew.BedrockOreGrade.RAD_ROASTED, type), new FluidStack(Fluids.VITRIOL, 50))
         );
      }
   }

   public static Tuple.Pair<ItemStack, FluidStack> getOutput(ItemStack stack) {
      if (stack != null && stack.getItem() != null) {
         RecipesCommon.ComparableStack comp = new RecipesCommon.ComparableStack(stack.getItem(), 1, stack.getItemDamage());
         if (recipes.containsKey(comp)) {
            Tuple.Pair<ItemStack, FluidStack> out = recipes.get(comp);
            return new Tuple.Pair<>(out.getKey() == null ? null : out.getKey().copy(), out.getValue());
         } else {
            String[] dictKeys = comp.getDictKeys();

            for (String key : dictKeys) {
               if (recipes.containsKey(key)) {
                  Tuple.Pair<ItemStack, FluidStack> out = recipes.get(key);
                  return new Tuple.Pair<>(out.getKey() == null ? null : out.getKey().copy(), out.getValue());
               }
            }

            return null;
         }
      } else {
         return null;
      }
   }

   public static HashMap getRecipes() {
      HashMap<Object, Object[]> recipes = new HashMap<>();

      for (Entry<Object, Tuple.Pair<ItemStack, FluidStack>> entry : CombinationRecipes.recipes.entrySet()) {
         Object key = entry.getKey();
         Tuple.Pair<ItemStack, FluidStack> val = entry.getValue();
         Object o = key instanceof String ? new RecipesCommon.OreDictStack((String)key) : key;
         if (val.getKey() != null && val.getValue() != null) {
            recipes.put(o, new ItemStack[]{val.getKey(), ItemFluidIcon.make(val.getValue())});
         } else if (val.getKey() != null) {
            recipes.put(o, new ItemStack[]{val.getKey()});
         } else if (val.getValue() != null) {
            recipes.put(o, new ItemStack[]{ItemFluidIcon.make(val.getValue())});
         }
      }

      return recipes;
   }

   @Override
   public String getFileName() {
      return "hbmCombination.json";
   }

   @Override
   public Object getRecipeObject() {
      return recipes;
   }

   @Override
   public void readRecipe(JsonElement recipe) {
      JsonObject obj = (JsonObject)recipe;
      RecipesCommon.AStack in = readAStack(obj.get("input").getAsJsonArray());
      FluidStack fluid = null;
      ItemStack out = null;
      if (obj.has("fluid")) {
         fluid = readFluidStack(obj.get("fluid").getAsJsonArray());
      }

      if (obj.has("output")) {
         out = readItemStack(obj.get("output").getAsJsonArray());
      }

      if (in instanceof RecipesCommon.ComparableStack) {
         recipes.put(((RecipesCommon.ComparableStack)in).makeSingular(), new Tuple.Pair<>(out, fluid));
      } else if (in instanceof RecipesCommon.OreDictStack) {
         recipes.put(((RecipesCommon.OreDictStack)in).name, new Tuple.Pair<>(out, fluid));
      }
   }

   @Override
   public void writeRecipe(Object recipe, JsonWriter writer) throws IOException {
      Entry<Object, Tuple.Pair> rec = (Entry<Object, Tuple.Pair>)recipe;
      Object in = rec.getKey();
      Tuple.Pair<ItemStack, FluidStack> Pair = rec.getValue();
      ItemStack output = Pair.key;
      FluidStack fluid = Pair.value;
      writer.name("input");
      if (in instanceof String) {
         writeAStack(new RecipesCommon.OreDictStack((String)in), writer);
      } else if (in instanceof RecipesCommon.ComparableStack) {
         writeAStack((RecipesCommon.ComparableStack)in, writer);
      }

      if (output != null) {
         writer.name("output");
         writeItemStack(output, writer);
      }

      if (fluid != null) {
         writer.name("fluid");
         writeFluidStack(fluid, writer);
      }
   }

   @Override
   public void deleteRecipes() {
      recipes.clear();
   }
}

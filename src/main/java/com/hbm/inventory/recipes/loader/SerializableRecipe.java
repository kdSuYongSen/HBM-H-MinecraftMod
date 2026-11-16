package com.hbm.inventory.recipes.loader;

import api.hbm.recipe.IRecipeRegisterListener;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.stream.JsonWriter;
import com.hbm.inventory.FluidStack;
import com.hbm.inventory.RecipesCommon;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.material.MatDistribution;
import com.hbm.inventory.recipes.AmmoPressRecipes;
import com.hbm.inventory.recipes.AnnihilatorRecipes;
import com.hbm.inventory.recipes.ArcFurnaceRecipes;
import com.hbm.inventory.recipes.ArcWelderRecipes;
import com.hbm.inventory.recipes.AssemblyMachineRecipes;
import com.hbm.inventory.recipes.BlastFurnaceRecipes;
import com.hbm.inventory.recipes.BlastFurnaceRecipesNT;
import com.hbm.inventory.recipes.BreederRecipes;
import com.hbm.inventory.recipes.CentrifugeRecipes;
import com.hbm.inventory.recipes.ChemicalPlantRecipes;
import com.hbm.inventory.recipes.CokerRecipes;
import com.hbm.inventory.recipes.CombinationRecipes;
import com.hbm.inventory.recipes.CompressorRecipes;
import com.hbm.inventory.recipes.CrackingRecipes;
import com.hbm.inventory.recipes.CrucibleRecipes;
import com.hbm.inventory.recipes.CrystallizerRecipes;
import com.hbm.inventory.recipes.CustomMachineRecipes;
import com.hbm.inventory.recipes.CyclotronRecipes;
import com.hbm.inventory.recipes.ElectrolyserFluidRecipes;
import com.hbm.inventory.recipes.ElectrolyserMetalRecipes;
import com.hbm.inventory.recipes.ExposureChamberRecipes;
import com.hbm.inventory.recipes.FluidBreederRecipes;
import com.hbm.inventory.recipes.FractionRecipes;
import com.hbm.inventory.recipes.FuelPoolRecipes;
import com.hbm.inventory.recipes.FusionRecipes;
import com.hbm.inventory.recipes.HydrotreatingRecipes;
import com.hbm.inventory.recipes.LiquefactionRecipes;
import com.hbm.inventory.recipes.MixerRecipes;
import com.hbm.inventory.recipes.OutgasserRecipes;
import com.hbm.inventory.recipes.PUREXRecipes;
import com.hbm.inventory.recipes.ParticleAcceleratorRecipes;
import com.hbm.inventory.recipes.PedestalRecipes;
import com.hbm.inventory.recipes.PlasmaForgeRecipes;
import com.hbm.inventory.recipes.PrecAssRecipes;
import com.hbm.inventory.recipes.PressRecipes;
import com.hbm.inventory.recipes.PyroOvenRecipes;
import com.hbm.inventory.recipes.RefineryRecipes;
import com.hbm.inventory.recipes.ReformingRecipes;
import com.hbm.inventory.recipes.RockMillRecipes;
import com.hbm.inventory.recipes.RotaryFurnaceRecipes;
import com.hbm.inventory.recipes.ShredderRecipes;
import com.hbm.inventory.recipes.SolderingRecipes;
import com.hbm.inventory.recipes.SolidificationRecipes;
import com.hbm.inventory.recipes.SpaceAssemblerRecipes;
import com.hbm.inventory.recipes.SuperComputerRecipes;
import com.hbm.inventory.recipes.VacuumRefineryRecipes;
import com.hbm.inventory.recipes.anvil.AnvilRecipes;
import com.hbm.items.ModItems;
import com.hbm.main.MainRegistry;
import com.hbm.util.ItemStackUtil;
import com.hbm.util.Tuple;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.JsonToNBT;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagCompound;

public abstract class SerializableRecipe {
   public static final Gson gson = new Gson();
   public static List<SerializableRecipe> recipeHandlers = new ArrayList<>();
   public static List<IRecipeRegisterListener> additionalListeners = new ArrayList<>();
   public static Map<String, InputStream> recipeSyncHandlers = new HashMap<>();
   public boolean modified = false;

   public static void registerAllHandlers() {
      recipeHandlers.add(new PressRecipes());
      recipeHandlers.add(new BlastFurnaceRecipes());
      recipeHandlers.add(new ShredderRecipes());
      recipeHandlers.add(new SolderingRecipes());
      recipeHandlers.add(new CombinationRecipes());
      recipeHandlers.add(new CentrifugeRecipes());
      recipeHandlers.add(new CrystallizerRecipes());
      recipeHandlers.add(new RefineryRecipes());
      recipeHandlers.add(new VacuumRefineryRecipes());
      recipeHandlers.add(new FractionRecipes());
      recipeHandlers.add(new CrackingRecipes());
      recipeHandlers.add(new ReformingRecipes());
      recipeHandlers.add(new HydrotreatingRecipes());
      recipeHandlers.add(new LiquefactionRecipes());
      recipeHandlers.add(new SolidificationRecipes());
      recipeHandlers.add(new CokerRecipes());
      recipeHandlers.add(new PyroOvenRecipes());
      recipeHandlers.add(new BreederRecipes());
      recipeHandlers.add(new CyclotronRecipes());
      recipeHandlers.add(new FuelPoolRecipes());
      recipeHandlers.add(new MixerRecipes());
      recipeHandlers.add(new OutgasserRecipes());
      recipeHandlers.add(new FluidBreederRecipes());
      recipeHandlers.add(new CompressorRecipes());
      recipeHandlers.add(new ElectrolyserFluidRecipes());
      recipeHandlers.add(new ElectrolyserMetalRecipes());
      recipeHandlers.add(new ArcWelderRecipes());
      recipeHandlers.add(new RotaryFurnaceRecipes());
      recipeHandlers.add(new ExposureChamberRecipes());
      recipeHandlers.add(new ParticleAcceleratorRecipes());
      recipeHandlers.add(new AmmoPressRecipes());
      recipeHandlers.add(new AnvilRecipes());
      recipeHandlers.add(new PedestalRecipes());
      recipeHandlers.add(new AnnihilatorRecipes());
      recipeHandlers.add(CrucibleRecipes.INSTANCE);
      recipeHandlers.add(AssemblyMachineRecipes.INSTANCE);
      recipeHandlers.add(ChemicalPlantRecipes.INSTANCE);
      recipeHandlers.add(PUREXRecipes.INSTANCE);
      recipeHandlers.add(FusionRecipes.INSTANCE);
      recipeHandlers.add(PrecAssRecipes.INSTANCE);
      recipeHandlers.add(PlasmaForgeRecipes.INSTANCE);
      recipeHandlers.add(BlastFurnaceRecipesNT.INSTANCE);
      recipeHandlers.add(RockMillRecipes.INSTANCE);
      recipeHandlers.add(SuperComputerRecipes.INSTANCE);
      recipeHandlers.add(SpaceAssemblerRecipes.INSTANCE);
      recipeHandlers.add(new MatDistribution());
      recipeHandlers.add(new CustomMachineRecipes());
      recipeHandlers.add(new ArcFurnaceRecipes());
   }

   public static void initialize() {
      File recDir = new File(MainRegistry.configDir.getAbsolutePath() + File.separatorChar + "hbmRecipes");
      if (!recDir.exists() && !recDir.mkdir()) {
         throw new IllegalStateException("Unable to make recipe directory " + recDir.getAbsolutePath());
      } else {
         File info = new File(
            recDir.getAbsolutePath() + File.separatorChar + "REMOVE UNDERSCORE TO ENABLE RECIPE LOADING - RECIPES WILL RESET TO DEFAULT OTHERWISE"
         );

         try {
            info.createNewFile();
         } catch (IOException var8) {
         }

         MainRegistry.logger.info("Starting recipe init!");
         GenericRecipes.clearPools();

         for (SerializableRecipe recipe : recipeHandlers) {
            recipe.deleteRecipes();
            File recFile = new File(recDir.getAbsolutePath() + File.separatorChar + recipe.getFileName());
            if (recipeSyncHandlers.containsKey(recipe.getFileName())) {
               MainRegistry.logger.info("Reading synced recipe file " + recipe.getFileName());
               InputStream stream = recipeSyncHandlers.get(recipe.getFileName());

               try {
                  stream.reset();
                  Reader reader = new InputStreamReader(stream);
                  recipe.readRecipeStream(reader);
                  recipe.modified = true;
               } catch (Throwable var7) {
                  MainRegistry.logger.error("Failed to reset synced recipe stream", var7);
               }
            } else if (recFile.exists() && recFile.isFile()) {
               MainRegistry.logger.info("Reading recipe file " + recFile.getName());
               recipe.readRecipeFile(recFile);
               recipe.modified = true;
            } else {
               MainRegistry.logger.info("No recipe file found, registering defaults for " + recipe.getFileName());
               recipe.registerDefaults();

               for (IRecipeRegisterListener listener : additionalListeners) {
                  listener.onRecipeLoad(recipe.getClass().getSimpleName());
               }

               File recTemplate = new File(recDir.getAbsolutePath() + File.separatorChar + "_" + recipe.getFileName());
               MainRegistry.logger.info("Writing template file " + recTemplate.getName());
               recipe.writeTemplateFile(recTemplate);
               recipe.modified = false;
            }

            recipe.registerPost();
         }

         MainRegistry.logger.info("Finished recipe init!");
      }
   }

   public static void receiveRecipes(String filename, byte[] data) {
      recipeSyncHandlers.put(filename, new ByteArrayInputStream(data));
   }

   public static void clearReceivedRecipes() {
      boolean hasCleared = !recipeSyncHandlers.isEmpty();
      recipeSyncHandlers.clear();
      if (hasCleared) {
         initialize();
      }
   }

   public abstract String getFileName();

   public abstract Object getRecipeObject();

   public abstract void readRecipe(JsonElement var1);

   public abstract void writeRecipe(Object var1, JsonWriter var2) throws IOException;

   public abstract void registerDefaults();

   public abstract void deleteRecipes();

   public void registerPost() {
   }

   public String getComment() {
      return null;
   }

   public void writeTemplateFile(File template) {
      try {
         Object recipeObject = this.getRecipeObject();
         List recipeList = new ArrayList();
         if (recipeObject instanceof Collection) {
            recipeList.addAll((Collection)recipeObject);
         } else if (recipeObject instanceof HashMap) {
            recipeList.addAll(((HashMap)recipeObject).entrySet());
         }

         if (recipeList.isEmpty() && !this.allowEmptyRecipeList()) {
            throw new IllegalStateException(
               "Error while writing recipes for " + this.getClass().getSimpleName() + ": Recipe list is either empty or in an unsupported format!"
            );
         }

         JsonWriter writer = new JsonWriter(new FileWriter(template));
         writer.setIndent("  ");
         writer.beginObject();
         if (this.getComment() != null) {
            writer.name("comment").value(this.getComment());
         }

         writer.name("recipes").beginArray();

         for (Object recipe : recipeList) {
            writer.beginObject();
            this.writeRecipe(recipe, writer);
            writer.endObject();
         }

         writer.endArray();
         writer.endObject();
         writer.close();
      } catch (Exception var7) {
         var7.printStackTrace();
      }
   }

   public boolean allowEmptyRecipeList() {
      return false;
   }

   public void readRecipeFile(File file) {
      try {
         this.readRecipeStream(new FileReader(file));
      } catch (FileNotFoundException var3) {
      }
   }

   public void readRecipeStream(Reader reader) {
      JsonObject json = (JsonObject)gson.fromJson(reader, JsonObject.class);

      for (JsonElement recipe : json.get("recipes").getAsJsonArray()) {
         if (recipe != null) {
            this.readRecipe(recipe);
         }
      }
   }

   public static RecipesCommon.AStack readAStack(JsonArray array) {
      try {
         String type = array.get(0).getAsString();
         int stacksize = array.size() > 2 ? array.get(2).getAsInt() : 1;
         if ("nbt".equals(type)) {
            Item item = (Item)Item.itemRegistry.getObject(array.get(1).getAsString());
            NBTBase nbt = array.size() > 4 ? JsonToNBT.func_150315_a(array.get(4).getAsString()) : null;
            return new RecipesCommon.NBTStack(item, stacksize, 0).withNBT(nbt instanceof NBTTagCompound ? (NBTTagCompound)nbt : null);
         }

         if ("item".equals(type)) {
            Item item = (Item)Item.itemRegistry.getObject(array.get(1).getAsString());
            int meta = array.size() > 3 ? array.get(3).getAsInt() : 0;
            return new RecipesCommon.ComparableStack(item, stacksize, meta);
         }

         if ("dict".equals(type)) {
            String dict = array.get(1).getAsString();
            return new RecipesCommon.OreDictStack(dict, stacksize);
         }
      } catch (Exception var5) {
      }

      MainRegistry.logger.error("Error reading stack array " + array.toString());
      return new RecipesCommon.ComparableStack(ModItems.nothing);
   }

   public static RecipesCommon.AStack[] readAStackArray(JsonArray array) {
      try {
         RecipesCommon.AStack[] items = new RecipesCommon.AStack[array.size()];

         for (int i = 0; i < items.length; i++) {
            items[i] = readAStack((JsonArray)array.get(i));
         }

         return items;
      } catch (Exception var3) {
         MainRegistry.logger.error("Error reading stack array " + array.toString());
         return new RecipesCommon.AStack[0];
      }
   }

   public static void writeAStack(RecipesCommon.AStack astack, JsonWriter writer) throws IOException {
      writer.beginArray();
      writer.setIndent("");
      if (astack instanceof RecipesCommon.NBTStack) {
         RecipesCommon.NBTStack comp = (RecipesCommon.NBTStack)astack;
         writer.value(comp.nbt != null ? "nbt" : "item");
         writer.value(Item.itemRegistry.getNameForObject(comp.toStack().getItem()));
         if (comp.stacksize != 1 || comp.meta > 0 || comp.nbt != null) {
            writer.value(comp.stacksize);
         }

         if (comp.meta > 0 || comp.nbt != null) {
            writer.value(comp.meta);
         }

         if (comp.nbt != null) {
            writer.value(comp.nbt.toString());
         }
      } else if (astack instanceof RecipesCommon.ComparableStack) {
         RecipesCommon.ComparableStack compx = (RecipesCommon.ComparableStack)astack;
         writer.value("item");
         writer.value(Item.itemRegistry.getNameForObject(compx.toStack().getItem()));
         if (compx.stacksize != 1 || compx.meta > 0) {
            writer.value(compx.stacksize);
         }

         if (compx.meta > 0) {
            writer.value(compx.meta);
         }
      } else if (astack instanceof RecipesCommon.OreDictStack) {
         RecipesCommon.OreDictStack ore = (RecipesCommon.OreDictStack)astack;
         writer.value("dict");
         writer.value(ore.name);
         if (ore.stacksize != 1) {
            writer.value(ore.stacksize);
         }
      }

      writer.endArray();
      writer.setIndent("  ");
   }

   public static ItemStack readItemStack(JsonArray array) {
      try {
         Item item = (Item)Item.itemRegistry.getObject(array.get(0).getAsString());
         int stacksize = array.size() > 1 ? array.get(1).getAsInt() : 1;
         int meta = array.size() > 2 ? array.get(2).getAsInt() : 0;
         if (item != null) {
            ItemStack stack = new ItemStack(item, stacksize, meta);
            if (array.size() > 3) {
               ItemStackUtil.addNBTFromString(stack, array.get(3).getAsString());
            }

            return stack;
         }
      } catch (Exception var5) {
      }

      MainRegistry.logger.error("Error reading stack array " + array.toString() + " - defaulting to NOTHING item!");
      return new ItemStack(ModItems.nothing);
   }

   public static Tuple.Pair<ItemStack, Float> readItemStackChance(JsonArray array) {
      try {
         Item item = (Item)Item.itemRegistry.getObject(array.get(0).getAsString());
         int stacksize = array.size() > 2 ? array.get(1).getAsInt() : 1;
         int meta = array.size() > 3 ? array.get(2).getAsInt() : 0;
         if (item != null) {
            ItemStack stack = new ItemStack(item, stacksize, meta);
            if (array.size() > 4) {
               ItemStackUtil.addNBTFromString(stack, array.get(3).getAsString());
            }

            float chance = array.get(array.size() - 1).getAsFloat();
            return new Tuple.Pair<>(stack, chance);
         }
      } catch (Exception var6) {
      }

      MainRegistry.logger.error("Error reading stack array " + array.toString() + " - defaulting to NOTHING item!");
      return new Tuple.Pair<>(new ItemStack(ModItems.nothing), 1.0F);
   }

   public static ItemStack[] readItemStackArray(JsonArray array) {
      try {
         ItemStack[] items = new ItemStack[array.size()];

         for (int i = 0; i < items.length; i++) {
            items[i] = readItemStack((JsonArray)array.get(i));
         }

         return items;
      } catch (Exception var3) {
         MainRegistry.logger.error("Error reading stack array " + array.toString());
         return new ItemStack[0];
      }
   }

   public static Tuple.Pair<ItemStack, Float>[] readItemStackArrayChance(JsonArray array) {
      try {
         Tuple.Pair<ItemStack, Float>[] items = new Tuple.Pair[array.size()];

         for (int i = 0; i < items.length; i++) {
            items[i] = readItemStackChance((JsonArray)array.get(i));
         }

         return items;
      } catch (Exception var3) {
         MainRegistry.logger.error("Error reading stack array " + array.toString());
         return new Tuple.Pair[0];
      }
   }

   public static void writeItemStack(ItemStack stack, JsonWriter writer) throws IOException {
      writer.beginArray();
      writer.setIndent("");
      writer.value(Item.itemRegistry.getNameForObject(stack.getItem()));
      if (stack.stackSize != 1 || stack.getItemDamage() != 0 || stack.hasTagCompound()) {
         writer.value(stack.stackSize);
      }

      if (stack.getItemDamage() != 0 || stack.hasTagCompound()) {
         writer.value(stack.getItemDamage());
      }

      if (stack.hasTagCompound()) {
         writer.value(stack.stackTagCompound.toString());
      }

      writer.endArray();
      writer.setIndent("  ");
   }

   public static void writeItemStackChance(Tuple.Pair<ItemStack, Float> stack, JsonWriter writer) throws IOException {
      writer.beginArray();
      writer.setIndent("");
      writer.value(Item.itemRegistry.getNameForObject(stack.getKey().getItem()));
      if (stack.getKey().stackSize != 1 || stack.getKey().getItemDamage() != 0 || stack.getKey().hasTagCompound()) {
         writer.value(stack.getKey().stackSize);
      }

      if (stack.getKey().getItemDamage() != 0 || stack.getKey().hasTagCompound()) {
         writer.value(stack.getKey().getItemDamage());
      }

      if (stack.getKey().hasTagCompound()) {
         writer.value(stack.getKey().stackTagCompound.toString());
      }

      writer.value(stack.value);
      writer.endArray();
      writer.setIndent("  ");
   }

   public static FluidStack readFluidStack(JsonArray array) {
      try {
         FluidType type = Fluids.fromName(array.get(0).getAsString());
         int fill = array.get(1).getAsInt();
         int pressure = array.size() < 3 ? 0 : array.get(2).getAsInt();
         return new FluidStack(type, fill, pressure);
      } catch (Exception var4) {
         MainRegistry.logger.error("Error reading fluid array " + array.toString());
         return new FluidStack(Fluids.NONE, 0);
      }
   }

   public static FluidStack[] readFluidArray(JsonArray array) {
      try {
         FluidStack[] fluids = new FluidStack[array.size()];

         for (int i = 0; i < fluids.length; i++) {
            fluids[i] = readFluidStack((JsonArray)array.get(i));
         }

         return fluids;
      } catch (Exception var3) {
         MainRegistry.logger.error("Error reading fluid array " + array.toString());
         return new FluidStack[0];
      }
   }

   public static void writeFluidStack(FluidStack stack, JsonWriter writer) throws IOException {
      writer.beginArray();
      writer.setIndent("");
      writer.value(stack.type.getName());
      writer.value(stack.fill);
      if (stack.pressure != 0) {
         writer.value(stack.pressure);
      }

      writer.endArray();
      writer.setIndent("  ");
   }

   public static boolean matchesIngredients(ItemStack[] inputs, RecipesCommon.AStack[] recipe) {
      List<RecipesCommon.AStack> recipeList = new ArrayList<>();

      for (RecipesCommon.AStack ingredient : recipe) {
         recipeList.add(ingredient);
      }

      for (int i = 0; i < inputs.length; i++) {
         ItemStack inputStack = inputs[i];
         if (inputStack != null) {
            boolean hasMatch = false;

            for (RecipesCommon.AStack recipeStack : recipeList) {
               if (recipeStack.matchesRecipe(inputStack, true) && inputStack.stackSize >= recipeStack.stacksize) {
                  hasMatch = true;
                  recipeList.remove(recipeStack);
                  break;
               }
            }

            if (!hasMatch) {
               return false;
            }
         }
      }

      return recipeList.isEmpty();
   }
}

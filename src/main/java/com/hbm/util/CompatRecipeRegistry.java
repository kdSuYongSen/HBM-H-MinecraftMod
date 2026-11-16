package com.hbm.util;

import com.hbm.interfaces.Untested;
import com.hbm.inventory.FluidStack;
import com.hbm.inventory.RecipesCommon;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.material.Mats;
import com.hbm.inventory.recipes.AmmoPressRecipes;
import com.hbm.inventory.recipes.ArcFurnaceRecipes;
import com.hbm.inventory.recipes.ArcWelderRecipes;
import com.hbm.inventory.recipes.AssemblyMachineRecipes;
import com.hbm.inventory.recipes.BlastFurnaceRecipes;
import com.hbm.inventory.recipes.BreederRecipes;
import com.hbm.inventory.recipes.CentrifugeRecipes;
import com.hbm.inventory.recipes.ChemicalPlantRecipes;
import com.hbm.inventory.recipes.CokerRecipes;
import com.hbm.inventory.recipes.CombinationRecipes;
import com.hbm.inventory.recipes.CompressorRecipes;
import com.hbm.inventory.recipes.CrackingRecipes;
import com.hbm.inventory.recipes.CrucibleRecipe;
import com.hbm.inventory.recipes.CrucibleRecipes;
import com.hbm.inventory.recipes.CrystallizerRecipes;
import com.hbm.inventory.recipes.CyclotronRecipes;
import com.hbm.inventory.recipes.ElectrolyserFluidRecipes;
import com.hbm.inventory.recipes.ElectrolyserMetalRecipes;
import com.hbm.inventory.recipes.ExposureChamberRecipes;
import com.hbm.inventory.recipes.FractionRecipes;
import com.hbm.inventory.recipes.FuelPoolRecipes;
import com.hbm.inventory.recipes.FusionRecipe;
import com.hbm.inventory.recipes.FusionRecipes;
import com.hbm.inventory.recipes.HydrotreatingRecipes;
import com.hbm.inventory.recipes.LiquefactionRecipes;
import com.hbm.inventory.recipes.OutgasserRecipes;
import com.hbm.inventory.recipes.ParticleAcceleratorRecipes;
import com.hbm.inventory.recipes.PedestalRecipes;
import com.hbm.inventory.recipes.PressRecipes;
import com.hbm.inventory.recipes.PyroOvenRecipes;
import com.hbm.inventory.recipes.ReformingRecipes;
import com.hbm.inventory.recipes.RotaryFurnaceRecipes;
import com.hbm.inventory.recipes.ShredderRecipes;
import com.hbm.inventory.recipes.SolderingRecipes;
import com.hbm.inventory.recipes.SolidificationRecipes;
import com.hbm.inventory.recipes.anvil.AnvilRecipes;
import com.hbm.inventory.recipes.loader.GenericRecipe;
import com.hbm.inventory.recipes.loader.GenericRecipes;
import com.hbm.items.machine.ItemStamp;
import java.util.Arrays;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

@Untested
public class CompatRecipeRegistry {
   public static void registerPress(ItemStamp.StampType stamp, RecipesCommon.AStack input, ItemStack output) {
      PressRecipes.recipes.put(new Tuple.Pair<>(input, stamp), output);
   }

   public static void registerBlastFurnace(Object[] inputs, ItemStack output) {
      if (inputs.length == 2) {
         BlastFurnaceRecipes.addRecipe(inputs[0], inputs[1], output);
      }
   }

   public static void registerShredder(RecipesCommon.AStack input, ItemStack output) {
      for (ItemStack allItems : input.extractForNEI()) {
         RecipesCommon.ComparableStack comp = new RecipesCommon.ComparableStack(allItems);
         ShredderRecipes.shredderRecipes.put(comp, output);
         if (ShredderRecipes.neiShredderRecipes != null) {
            ShredderRecipes.neiShredderRecipes.put(comp, output);
         }
      }
   }

   public static void registerSoldering(
      ItemStack output, int time, long power, FluidStack fluid, RecipesCommon.AStack[] toppings, RecipesCommon.AStack[] pcb, RecipesCommon.AStack[] solder
   ) {
      SolderingRecipes.recipes
         .add(new SolderingRecipes.SolderingRecipe(output, time, power, fluid, copyFirst(toppings, 3), copyFirst(pcb, 2), copyFirst(solder, 1)));
   }

   public static void registerAssembler(
      String name,
      boolean named,
      ItemStack icon,
      int duration,
      long power,
      RecipesCommon.AStack[] inputItems,
      FluidStack inputFluids,
      GenericRecipes.IOutput[] outputItems,
      FluidStack outputFluids
   ) {
      GenericRecipe recipe = new GenericRecipe(name).setDuration(duration).setPower(power);
      if (named) {
         recipe.setNamed();
      }

      if (icon != null) {
         recipe.setIcon(icon);
      }

      if (inputItems != null && inputItems.length > 0) {
         recipe.inputItems(inputItems);
      }

      if (inputFluids != null) {
         recipe.inputFluids(inputFluids);
      }

      if (outputItems != null && outputItems.length > 0) {
         recipe.outputItems(outputItems);
      }

      if (outputFluids != null) {
         recipe.outputFluids(outputFluids);
      }

      AssemblyMachineRecipes.INSTANCE.register(recipe);
   }

   public static void registerChemicalPlant(
      String name,
      boolean named,
      ItemStack icon,
      int duration,
      long power,
      RecipesCommon.AStack[] inputItems,
      FluidStack[] inputFluids,
      GenericRecipes.IOutput[] outputItems,
      FluidStack[] outputFluids
   ) {
      GenericRecipe recipe = new GenericRecipe(name).setDuration(duration).setPower(power);
      if (named) {
         recipe.setNamed();
      }

      if (icon != null) {
         recipe.setIcon(icon);
      }

      if (inputItems != null && inputItems.length > 0) {
         recipe.inputItems(inputItems);
      }

      if (inputFluids != null && inputFluids.length > 0) {
         recipe.inputFluids(inputFluids);
      }

      if (outputItems != null && outputItems.length > 0) {
         recipe.outputItems(outputItems);
      }

      if (outputFluids != null && outputFluids.length > 0) {
         recipe.outputFluids(outputFluids);
      }

      ChemicalPlantRecipes.INSTANCE.register(recipe);
   }

   public static void registerCombination(RecipesCommon.AStack input, ItemStack output, FluidStack fluid) {
      if (output != null || fluid != null) {
         Object o = input instanceof RecipesCommon.OreDictStack ? ((RecipesCommon.OreDictStack)input).name : input;
         CombinationRecipes.recipes.put(o, new Tuple.Pair<>(output, fluid));
      }
   }

   public static void registerCrucible(int index, String name, int frequency, ItemStack icon, Mats.MaterialStack[] input, Mats.MaterialStack[] output) {
      CrucibleRecipe recipe = new CrucibleRecipe(name).setup(frequency, icon).inputs(input).outputs(output);
      CrucibleRecipes.INSTANCE.register(recipe);
   }

   public static void registerCentrifuge(RecipesCommon.AStack input, ItemStack[] outputs) {
      CentrifugeRecipes.recipes.put(input, copyFirst(outputs, 4));
   }

   public static void registerCrystallizer(RecipesCommon.AStack input, ItemStack output, int time, float productivity, FluidStack fluid) {
      CrystallizerRecipes.CrystallizerRecipe recipe = new CrystallizerRecipes.CrystallizerRecipe(output, time).prod(productivity);
      CrystallizerRecipes.registerRecipe(input, recipe, fluid);
   }

   public static void registerFraction(FluidType input, FluidStack[] output) {
      if (output.length == 2) {
         FractionRecipes.fractions.put(input, new Tuple.Pair<>(output[0], output[1]));
      }
   }

   public static void registerCracking(FluidType input, FluidStack[] output) {
      if (output.length == 2) {
         CrackingRecipes.cracking.put(input, new Tuple.Pair<>(output[0], output[1]));
      }
   }

   public static void registerReforming(FluidType input, FluidStack[] output) {
      output = copyFirst(output, 3);
      if (output.length >= 3) {
         ReformingRecipes.recipes.put(input, new Tuple.Triplet<>(output[0], output[1], output[2]));
      }
   }

   public static void registerHydrotreating(FluidType input, FluidStack hydrogen, FluidStack[] output) {
      output = copyFirst(output, 2);
      if (output.length >= 2) {
         HydrotreatingRecipes.recipes.put(input, new Tuple.Triplet<>(hydrogen, output[0], output[1]));
      }
   }

   public static void registerLiquefaction(RecipesCommon.AStack input, FluidStack output) {
      LiquefactionRecipes.recipes.put(input instanceof RecipesCommon.OreDictStack ? ((RecipesCommon.OreDictStack)input).name : input, output);
   }

   public static void registerSolidifying(FluidStack input, ItemStack output) {
      SolidificationRecipes.recipes.put(input.type, new Tuple.Pair<>(input.fill, output));
   }

   public static void registerCoker(FluidStack input, ItemStack output, FluidStack fluid) {
      CokerRecipes.recipes.put(input.type, new Tuple.Triplet<>(input.fill, output, fluid));
   }

   public static void registerCokerAuto(FluidType input, FluidType output) {
      CokerRecipes.registerAuto(input, output);
   }

   public static void registerPyro(FluidStack inputFluid, RecipesCommon.AStack inputItem, FluidStack outputFluid, ItemStack outputItem, int duration) {
      PyroOvenRecipes.recipes.add(new PyroOvenRecipes.PyroOvenRecipe(duration).in(inputFluid).in(inputItem).out(outputFluid).out(outputItem));
   }

   public static void registerPyroAuto(FluidType input) {
      PyroOvenRecipes.registerSFAuto(input);
   }

   public static void registerBreeder(RecipesCommon.ComparableStack input, ItemStack output, int flux) {
      BreederRecipes.recipes.put(input, new BreederRecipes.BreederRecipe(output, flux));
   }

   public static void registerCyclotron(RecipesCommon.ComparableStack box, RecipesCommon.AStack target, ItemStack output, int antimatter) {
      CyclotronRecipes.recipes.put(new Tuple.Pair<>(box, target), new Tuple.Pair<>(output, antimatter));
   }

   public static void registerFuelPool(RecipesCommon.ComparableStack input, ItemStack output) {
      FuelPoolRecipes.recipes.put(input, output);
   }

   @Deprecated
   public static void registerOutgasser(RecipesCommon.AStack input, ItemStack output, FluidStack fluid) {
      OutgasserRecipes.recipes.put(input, new OutgasserRecipes.OutgasserRecipe(output, fluid));
   }

   public static void registerOutgasser(RecipesCommon.AStack input, ItemStack output, FluidStack fluid, boolean fusionOnly) {
      OutgasserRecipes.OutgasserRecipe recipe = new OutgasserRecipes.OutgasserRecipe(output, fluid);
      if (fusionOnly) {
         recipe.fusionOnly();
      }

      OutgasserRecipes.recipes.put(input, recipe);
   }

   public static void registerCompressor(FluidStack input, FluidStack output, int time) {
      CompressorRecipes.recipes.put(new Tuple.Pair<>(input.type, input.pressure), new CompressorRecipes.CompressorRecipe(input.fill, output, time));
   }

   public static void registerElectrolyzerFluid(FluidStack input, FluidStack[] output, ItemStack[] byproduct, int time) {
      output = copyFirst(output, 2);
      if (output.length >= 2) {
         if (byproduct != null) {
            byproduct = copyFirst(byproduct, 3);
         }

         ElectrolyserFluidRecipes.recipes.put(input.type, new ElectrolyserFluidRecipes.ElectrolysisRecipe(input.fill, output[0], output[1], time, byproduct));
      }
   }

   public static void registerElectrolyzerMetal(RecipesCommon.AStack input, Mats.MaterialStack[] output, ItemStack[] byproduct, int time) {
      output = copyFirst(output, 2);
      if (byproduct != null) {
         byproduct = copyFirst(byproduct, 6);
      }

      ElectrolyserMetalRecipes.recipes.put(input, new ElectrolyserMetalRecipes.ElectrolysisMetalRecipe(output[0], output[1], time, byproduct));
   }

   public static void registerArcWelder(ItemStack output, int time, long power, FluidStack fluid, RecipesCommon.AStack[] inputs) {
      ArcWelderRecipes.recipes.add(new ArcWelderRecipes.ArcWelderRecipe(output, time, power, fluid, copyFirst(inputs, 3)));
   }

   public static void registerRotaryFurnace(Mats.MaterialStack output, int time, int steam, FluidStack fluid, RecipesCommon.AStack[] inputs) {
      RotaryFurnaceRecipes.recipes.add(new RotaryFurnaceRecipes.RotaryFurnaceRecipe(output, time, steam, fluid, copyFirst(inputs, 3)));
   }

   public static void registerExposureChamber(RecipesCommon.AStack particle, RecipesCommon.AStack input, ItemStack output) {
      ExposureChamberRecipes.recipes.add(new ExposureChamberRecipes.ExposureChamberRecipe(particle, input, output));
   }

   public static void registerFusionReactor(
      String name, int time, long power, long klystron, long plasma, double neutrons, FluidStack[] inputs, ItemStack outputItem, FluidStack outputFluid
   ) {
      FusionRecipe recipe = (FusionRecipe)new FusionRecipe(name).setInputEnergy(klystron).setOutputEnergy(klystron).setup(time, power);
      if (inputs != null) {
         recipe.inputFluids(copyFirst(inputs, 3));
      }

      if (outputItem != null) {
         recipe.outputItems(new ItemStack[]{outputItem});
      }

      if (outputFluid != null) {
         recipe.outputFluids(new FluidStack[]{outputFluid});
      }

      FusionRecipes.INSTANCE.register(recipe);
   }

   public static void registerParticleAccelerator(RecipesCommon.AStack[] input, int momentum, ItemStack[] output) {
      input = copyFirst(input, 2);
      if (input.length >= 2) {
         output = copyFirst(output, 2);
         if (output.length >= 1) {
            ParticleAcceleratorRecipes.recipes
               .add(new ParticleAcceleratorRecipes.ParticleAcceleratorRecipe(input[0], input[1], momentum, output[0], output.length > 1 ? output[1] : null));
         }
      }
   }

   public static void registerAmmoPress(ItemStack output, RecipesCommon.AStack[] input) {
      if (input.length == 9) {
         AmmoPressRecipes.recipes.add(new AmmoPressRecipes.AmmoPressRecipe(output, input));
      }
   }

   public static void registerAnvilConstruction(RecipesCommon.AStack[] input, AnvilRecipes.AnvilOutput[] output, int tier, int overlayIndex) {
      AnvilRecipes.constructionRecipes
         .add(
            new AnvilRecipes.AnvilConstructionRecipe(input, output)
               .setTier(tier)
               .setOverlay(EnumUtil.grabEnumSafely(AnvilRecipes.OverlayType.class, overlayIndex))
         );
   }

   public static void registerAnvilConstruction(RecipesCommon.AStack[] input, AnvilRecipes.AnvilOutput[] output, int tierLower, int tierUpper, int overlayIndex) {
      AnvilRecipes.constructionRecipes
         .add(
            new AnvilRecipes.AnvilConstructionRecipe(input, output)
               .setTierRange(tierLower, tierUpper)
               .setOverlay(EnumUtil.grabEnumSafely(AnvilRecipes.OverlayType.class, overlayIndex))
         );
   }

   public static void registerPedestal(ItemStack output, RecipesCommon.AStack[] input) {
      registerPedestal(output, input, 0);
   }

   public static void registerPedestal(ItemStack output, RecipesCommon.AStack[] input, int condition) {
      input = copyFirst(input, 9);
      if (input.length >= 9) {
         PedestalRecipes.recipes
            .add(new PedestalRecipes.PedestalRecipe(output, input).extra(EnumUtil.grabEnumSafely(PedestalRecipes.PedestalExtraCondition.class, condition)));
      }
   }

   public static void registerArcFurnace(RecipesCommon.AStack input, ItemStack output, Mats.MaterialStack fluid) {
      if (output != null || fluid != null) {
         ArcFurnaceRecipes.recipeList.add(new Tuple.Pair<>(input, new ArcFurnaceRecipes.ArcFurnaceRecipe().solid(output).fluid(fluid)));
      }
   }

   private static <T> T[] copyFirst(T[] array, int amount) {
      return (T[])(array.length <= amount ? array : Arrays.copyOf(array, amount));
   }

   @Deprecated
   public static void registerAssembler(ItemStack output, RecipesCommon.AStack[] input, int time) {
   }

   @Deprecated
   public static void registerAssembler(ItemStack output, RecipesCommon.AStack[] input, int time, Item... folder) {
   }

   @Deprecated
   public static void registerChemplant(
      int id, String name, int duration, RecipesCommon.AStack[] inputItems, FluidStack[] inputFluids, ItemStack[] outputItems, FluidStack[] outputFluids
   ) {
   }
}

package com.hbm.inventory.recipes;

import com.hbm.inventory.FluidStack;
import com.hbm.inventory.OreDictManager;
import com.hbm.inventory.RecipesCommon;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.recipes.loader.GenericRecipe;
import com.hbm.inventory.recipes.loader.GenericRecipes;
import com.hbm.items.ModItems;
import com.hbm.items.machine.ItemDrive;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;

public class SuperComputerRecipes extends GenericRecipes<GenericRecipe> {
   public static final SuperComputerRecipes INSTANCE = new SuperComputerRecipes();

   @Override
   public int inputItemLimit() {
      return 3;
   }

   @Override
   public int inputFluidLimit() {
      return 1;
   }

   @Override
   public int outputItemLimit() {
      return 3;
   }

   @Override
   public int outputFluidLimit() {
      return 1;
   }

   @Override
   public String getFileName() {
      return "hbmSuperComputer.json";
   }

   @Override
   public GenericRecipe instantiateRecipe(String name) {
      return new GenericRecipe(name);
   }

   @Override
   public void registerDefaults() {
      int min = 1200;
      this.registerSimulation(ItemDrive.EnumDriveType.FLASH_FLIGHTSIM, "com.flightcalc");
      this.registerSimulation(ItemDrive.EnumDriveType.FLASH_PARTICLESIM, "com.particlecalc");
      this.registerTriplet(
         "com.processflight",
         30 * min,
         15 * min,
         2 * min,
         ItemDrive.EnumDriveType.DISK_FLIGHTDATA,
         ItemDrive.EnumDriveType.DISK_FLIGHTDATA_PROCESSED,
         ItemDrive.EnumDriveType.DISK_BROKEN,
         99,
         95,
         90
      );
      this.registerTriplet(
         "com.processorbit",
         60 * min,
         30 * min,
         5 * min,
         ItemDrive.EnumDriveType.DISK_ORBITDATA,
         ItemDrive.EnumDriveType.DISK_ORBITDATA_PROCESSED,
         ItemDrive.EnumDriveType.DISK_BROKEN,
         75,
         65,
         50
      );
      this.registerCopy(
         "com.copyflightcalc", 15 * min, ItemDrive.EnumDriveType.FLASH_FLIGHTSIM, ItemDrive.EnumDriveType.FLASH_EMPTY, ItemDrive.EnumDriveType.FLASH_BROKEN, 95
      );
      this.registerCopy(
         "com.copyparticlecalc",
         15 * min,
         ItemDrive.EnumDriveType.FLASH_PARTICLESIM,
         ItemDrive.EnumDriveType.FLASH_EMPTY,
         ItemDrive.EnumDriveType.FLASH_BROKEN,
         95
      );
      this.registerCopy(
         "com.copyfligthdata",
         15 * min,
         ItemDrive.EnumDriveType.DISK_FLIGHTDATA_PROCESSED,
         ItemDrive.EnumDriveType.DISK_EMPTY,
         ItemDrive.EnumDriveType.DISK_BROKEN,
         75
      );
      this.register(
         new GenericRecipe("com.blueprints")
            .setup(15 * min, 50000L)
            .inputItems(new RecipesCommon.ComparableStack(Items.paper, 16), new RecipesCommon.OreDictStack("dyeBlue", 16))
            .outputItems(
               new GenericRecipes.ChanceOutputMulti(
                  new GenericRecipes.ChanceOutput(new ItemStack(ModItems.blueprint_folder, 1, 0), 20),
                  new GenericRecipes.ChanceOutput(new ItemStack(Items.paper, 16, 0), 80)
               )
            )
      );
      this.register(
         new GenericRecipe("com.beigeprints")
            .setup(15 * min, 50000L)
            .inputItems(new RecipesCommon.ComparableStack(Items.paper, 24), new RecipesCommon.OreDictStack(OreDictManager.CINNABAR.gem(), 24))
            .outputItems(
               new GenericRecipes.ChanceOutputMulti(
                  new GenericRecipes.ChanceOutput(new ItemStack(ModItems.blueprint_folder, 1, 1), 10),
                  new GenericRecipes.ChanceOutput(new ItemStack(Items.paper, 24, 0), 90)
               )
            )
      );
      this.register(
         new GenericRecipe("com.klaus")
            .setup(60 * min, 5000000L)
            .inputItems(
               new RecipesCommon.ComparableStack(ModItems.drive, 64, ItemDrive.EnumDriveType.DISK_EMPTY),
               new RecipesCommon.ComparableStack(ModItems.drive, 64, ItemDrive.EnumDriveType.DISK_EMPTY),
               new RecipesCommon.ComparableStack(ModItems.drive, 64, ItemDrive.EnumDriveType.DISK_EMPTY)
            )
            .inputFluids(new FluidStack(Fluids.WATER, 1000000))
            .outputItems(new ItemStack(ModItems.drive, 1, ItemDrive.EnumDriveType.KLAUS.ordinal()))
            .outputFluids(new FluidStack(Fluids.SLOP, 1000))
      );
   }

   protected void registerSimulation(ItemDrive.EnumDriveType type, String name) {
      int min = 1200;
      this.registerTriplet(name, 15 * min, 5 * min / 2, 1 * min, ItemDrive.EnumDriveType.FLASH_EMPTY, type, ItemDrive.EnumDriveType.FLASH_BROKEN, 95, 50, 25);
   }

   protected void registerTriplet(
      String name,
      int time0,
      int time1,
      int time2,
      ItemDrive.EnumDriveType input,
      ItemDrive.EnumDriveType output,
      ItemDrive.EnumDriveType broken,
      int chance0,
      int chance1,
      int chance2
   ) {
      this.register(
         new GenericRecipe(name + "_water")
            .setup(time0, 10000L)
            .inputItems(new RecipesCommon.ComparableStack(ModItems.drive, 1, input))
            .outputItems(
               new GenericRecipes.ChanceOutputMulti(
                  new GenericRecipes.ChanceOutput(new ItemStack(ModItems.drive, 1, output.ordinal()), chance0),
                  new GenericRecipes.ChanceOutput(new ItemStack(ModItems.drive, 1, broken.ordinal()), 100 - chance0)
               )
            )
            .inputFluids(new FluidStack(Fluids.WATER, 16000))
            .outputFluids(new FluidStack(Fluids.SPENTSTEAM, 16000))
      );
      this.register(
         new GenericRecipe(name + "_pfm")
            .setup(time1, 10000L)
            .inputItems(new RecipesCommon.ComparableStack(ModItems.drive, 1, input))
            .outputItems(
               new GenericRecipes.ChanceOutputMulti(
                  new GenericRecipes.ChanceOutput(new ItemStack(ModItems.drive, 1, output.ordinal()), chance1),
                  new GenericRecipes.ChanceOutput(new ItemStack(ModItems.drive, 1, broken.ordinal()), 100 - chance1)
               )
            )
            .inputFluids(new FluidStack(Fluids.PERFLUOROMETHYL_COLD, 16000))
            .outputFluids(new FluidStack(Fluids.PERFLUOROMETHYL, 16000))
      );
      this.register(
         new GenericRecipe(name + "_helium")
            .setup(time2, 10000L)
            .inputItems(new RecipesCommon.ComparableStack(ModItems.drive, 1, input))
            .outputItems(
               new GenericRecipes.ChanceOutputMulti(
                  new GenericRecipes.ChanceOutput(new ItemStack(ModItems.drive, 1, output.ordinal()), chance2),
                  new GenericRecipes.ChanceOutput(new ItemStack(ModItems.drive, 1, broken.ordinal()), 100 - chance2)
               )
            )
            .inputFluids(new FluidStack(Fluids.HELIUM4, 16000))
      );
   }

   protected void registerCopy(String name, int time, ItemDrive.EnumDriveType full, ItemDrive.EnumDriveType empty, ItemDrive.EnumDriveType broken, int chance) {
      this.register(
         new GenericRecipe(name)
            .setup(time, 10000L)
            .setNameWrapper("com.copy")
            .inputItems(new RecipesCommon.ComparableStack(ModItems.drive, 1, full), new RecipesCommon.ComparableStack(ModItems.drive, 1, empty))
            .outputItems(
               new GenericRecipes.ChanceOutputMulti(
                  new GenericRecipes.ChanceOutput(new ItemStack(ModItems.drive, 2, full.ordinal()), chance),
                  new GenericRecipes.ChanceOutput(new ItemStack(ModItems.drive, 2, broken.ordinal()), 100 - chance)
               )
            )
      );
   }
}

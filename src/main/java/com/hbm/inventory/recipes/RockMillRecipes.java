package com.hbm.inventory.recipes;

import com.hbm.blocks.ModBlocks;
import com.hbm.inventory.FluidStack;
import com.hbm.inventory.OreDictManager;
import com.hbm.inventory.RecipesCommon;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.recipes.loader.GenericRecipe;
import com.hbm.inventory.recipes.loader.GenericRecipes;
import com.hbm.items.ModItems;
import com.hbm.util.Compat;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;

public class RockMillRecipes extends GenericRecipes<GenericRecipe> {
   public static final RockMillRecipes INSTANCE = new RockMillRecipes();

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
      return "hbmRockMill.json";
   }

   @Override
   public GenericRecipe instantiateRecipe(String name) {
      return new GenericRecipe(name);
   }

   @Override
   public void registerDefaults() {
      int consumption = 25;
      int duraShort = 100;
      int duraLong = 200;
      String groupCrush = "autoswitch.crushing";
      this.register(
         new GenericRecipe("rock.cobble")
            .setup(duraShort, consumption)
            .setNameWrapper("rock.crushing")
            .inputItems(new RecipesCommon.OreDictStack("cobblestone"))
            .inputFluids(new FluidStack(Fluids.WATER, 250))
            .outputFluids(new FluidStack(Fluids.COLLOID, 250))
            .outputItems(
               new GenericRecipes.ChanceOutputMulti(
                  new GenericRecipes.ChanceOutput(new ItemStack(Blocks.gravel), 95), new GenericRecipes.ChanceOutput(new ItemStack(ModItems.powder_quartz), 5)
               )
            )
            .setIconToFirstIngredient()
            .setGroup(groupCrush, INSTANCE)
      );
      this.register(
         new GenericRecipe("rock.gravel")
            .setup(duraShort, consumption)
            .setNameWrapper("rock.crushing")
            .inputItems(new RecipesCommon.ComparableStack(Blocks.gravel))
            .inputFluids(new FluidStack(Fluids.WATER, 250))
            .outputFluids(new FluidStack(Fluids.COLLOID, 250))
            .outputItems(
               new GenericRecipes.ChanceOutputMulti(
                  new GenericRecipes.ChanceOutput(new ItemStack(Blocks.sand), 75),
                  new GenericRecipes.ChanceOutput(new ItemStack(Items.flint), 20),
                  new GenericRecipes.ChanceOutput(new ItemStack(ModItems.powder_boron), 5)
               )
            )
            .setIconToFirstIngredient()
            .setGroup(groupCrush, INSTANCE)
      );
      this.register(
         new GenericRecipe("rock.sand")
            .setup(duraShort, consumption)
            .setNameWrapper("rock.crushing")
            .inputItems(new RecipesCommon.OreDictStack("sand"))
            .inputFluids(new FluidStack(Fluids.WATER, 250))
            .outputFluids(new FluidStack(Fluids.COLLOID, 250))
            .outputItems(
               new GenericRecipes.ChanceOutputMulti(
                  new GenericRecipes.ChanceOutput(new ItemStack(ModItems.dust), 90),
                  new GenericRecipes.ChanceOutput(new ItemStack(ModItems.powder_calcium), 5),
                  new GenericRecipes.ChanceOutput(new ItemStack(ModItems.fluorite), 5)
               )
            )
            .setIconToFirstIngredient()
            .setGroup(groupCrush, INSTANCE)
      );
      this.register(
         new GenericRecipe("rock.netherrack")
            .setup(duraShort, consumption)
            .setNameWrapper("rock.crushing")
            .inputItems(new RecipesCommon.ComparableStack(Blocks.netherrack))
            .inputFluids(new FluidStack(Fluids.WATER, 250))
            .outputFluids(new FluidStack(Fluids.LAVA, 100))
            .outputItems(
               new GenericRecipes.ChanceOutputMulti(
                  new GenericRecipes.ChanceOutput(new ItemStack(Blocks.gravel), 50),
                  new GenericRecipes.ChanceOutput(new ItemStack(Blocks.soul_sand), 25),
                  new GenericRecipes.ChanceOutput(new ItemStack(Items.glowstone_dust), 15),
                  new GenericRecipes.ChanceOutput(new ItemStack(ModItems.powder_quartz), 10)
               )
            )
            .setIconToFirstIngredient()
            .setGroup(groupCrush, INSTANCE)
      );
      this.register(
         new GenericRecipe("rock.soulsand")
            .setup(duraShort, consumption)
            .setNameWrapper("rock.crushing")
            .inputItems(new RecipesCommon.ComparableStack(Blocks.soul_sand))
            .inputFluids(new FluidStack(Fluids.WATER, 250))
            .outputFluids(new FluidStack(Fluids.LAVA, 100))
            .outputItems(
               new GenericRecipes.ChanceOutputMulti(
                  new GenericRecipes.ChanceOutput(new ItemStack(Blocks.sand), 50),
                  new GenericRecipes.ChanceOutput(new ItemStack(ModItems.powder_fire), 25),
                  new GenericRecipes.ChanceOutput(new ItemStack(ModItems.powder_uranium), 15),
                  new GenericRecipes.ChanceOutput(new ItemStack(Items.blaze_powder), 5),
                  new GenericRecipes.ChanceOutput(new ItemStack(Items.nether_wart), 5)
               )
            )
            .setIconToFirstIngredient()
            .setGroup(groupCrush, INSTANCE)
      );
      this.register(
         new GenericRecipe("rock.schist")
            .setup(duraLong, consumption)
            .setNameWrapper("rock.crushing")
            .inputItems(new RecipesCommon.ComparableStack(ModBlocks.stone_gneiss))
            .inputFluids(new FluidStack(Fluids.WATER, 250))
            .outputFluids(new FluidStack(Fluids.COLLOID, 250))
            .outputItems(
               new GenericRecipes.ChanceOutputMulti(
                  new GenericRecipes.ChanceOutput(new ItemStack(Blocks.gravel), 50),
                  new GenericRecipes.ChanceOutput(new ItemStack(Blocks.sand), 10),
                  new GenericRecipes.ChanceOutput(new ItemStack(ModItems.powder_lithium), 25),
                  new GenericRecipes.ChanceOutput(new ItemStack(ModItems.powder_niobium), 5),
                  new GenericRecipes.ChanceOutput(new ItemStack(ModItems.powder_uranium), 5),
                  new GenericRecipes.ChanceOutput(new ItemStack(ModItems.powder_gold), 5)
               )
            )
            .setIconToFirstIngredient()
            .setGroup(groupCrush, INSTANCE)
      );
      this.register(
         new GenericRecipe("rock.basalt")
            .setup(duraLong, consumption)
            .setNameWrapper("rock.crushing")
            .inputItems(new RecipesCommon.ComparableStack(ModBlocks.basalt))
            .inputFluids(new FluidStack(Fluids.WATER, 250))
            .outputFluids(new FluidStack(Fluids.COLLOID, 250))
            .outputItems(
               new GenericRecipes.ChanceOutputMulti(
                  new GenericRecipes.ChanceOutput(new ItemStack(Blocks.gravel), 50),
                  new GenericRecipes.ChanceOutput(new ItemStack(ModItems.powder_ash, 1, 2), 25),
                  new GenericRecipes.ChanceOutput(new ItemStack(ModItems.powder_quartz), 15),
                  new GenericRecipes.ChanceOutput(new ItemStack(ModBlocks.gravel_obsidian), 10)
               )
            )
            .setIconToFirstIngredient()
            .setGroup(groupCrush, INSTANCE)
      );
      this.register(
         new GenericRecipe("rock.hematite")
            .setup(duraLong, consumption)
            .setNameWrapper("rock.crushing")
            .inputItems(new RecipesCommon.OreDictStack(OreDictManager.HEMATITE.ore()))
            .inputFluids(new FluidStack(Fluids.WATER, 250))
            .outputFluids(new FluidStack(Fluids.COLLOID, 250))
            .outputItems(
               new GenericRecipes.ChanceOutputMulti(
                  new GenericRecipes.ChanceOutput(new ItemStack(Blocks.gravel), 65),
                  new GenericRecipes.ChanceOutput(new ItemStack(ModItems.powder_iron), 25),
                  new GenericRecipes.ChanceOutput(new ItemStack(ModItems.powder_titanium), 10)
               )
            )
            .setIconToFirstIngredient()
            .setGroup(groupCrush, INSTANCE)
      );
      this.register(
         new GenericRecipe("rock.bauxite")
            .setup(duraLong, consumption)
            .setNameWrapper("rock.crushing")
            .inputItems(new RecipesCommon.OreDictStack(OreDictManager.BAUXITE.ore()))
            .inputFluids(new FluidStack(Fluids.WATER, 250))
            .outputFluids(new FluidStack(Fluids.COLLOID, 250))
            .outputItems(
               new GenericRecipes.ChanceOutputMulti(
                  new GenericRecipes.ChanceOutput(new ItemStack(Blocks.gravel), 25),
                  new GenericRecipes.ChanceOutput(new ItemStack(Items.clay_ball), 25),
                  new GenericRecipes.ChanceOutput(new ItemStack(ModBlocks.stone_resource, 1, 2), 25),
                  new GenericRecipes.ChanceOutput(new ItemStack(ModBlocks.ore_titanium), 25)
               )
            )
            .setIconToFirstIngredient()
            .setGroup(groupCrush, INSTANCE)
      );
      if (Compat.isModLoaded("sift")) {
         Block sculkGrassBlock = Compat.tryLoadBlock("sift", "sculk_grass_block");
         Block lightSculkGrassBlock = Compat.tryLoadBlock("sift", "light_sculk_grass_block");
         if (sculkGrassBlock != null) {
            this.register(
               new GenericRecipe("rock.sculkgrass")
                  .setup(duraLong, consumption)
                  .setNameWrapper("rock.crushing")
                  .inputItems(new RecipesCommon.ComparableStack(sculkGrassBlock))
                  .inputFluids(new FluidStack(Fluids.WATER, 250))
                  .outputFluids(new FluidStack(Fluids.SLOP, 250))
                  .outputItems(
                     new GenericRecipes.ChanceOutputMulti(
                        new GenericRecipes.ChanceOutput(new ItemStack(Blocks.dirt), 50),
                        new GenericRecipes.ChanceOutput(new ItemStack(ModItems.powder_lead), 25),
                        new GenericRecipes.ChanceOutput(new ItemStack(ModItems.powder_asbestos), 25)
                     )
                  )
                  .setIconToFirstIngredient()
                  .setGroup(groupCrush, INSTANCE)
            );
         }

         if (lightSculkGrassBlock != null) {
            this.register(
               new GenericRecipe("rock.lightsculkgrass")
                  .setup(duraLong, consumption)
                  .setNameWrapper("rock.crushing")
                  .inputItems(new RecipesCommon.ComparableStack(lightSculkGrassBlock))
                  .inputFluids(new FluidStack(Fluids.WATER, 250))
                  .outputFluids(new FluidStack(Fluids.SLOP, 250))
                  .outputItems(
                     new GenericRecipes.ChanceOutputMulti(
                        new GenericRecipes.ChanceOutput(new ItemStack(Blocks.dirt), 50),
                        new GenericRecipes.ChanceOutput(new ItemStack(ModItems.scrap_nuclear), 25),
                        new GenericRecipes.ChanceOutput(new ItemStack(ModItems.scrap_oil), 25)
                     )
                  )
                  .setIconToFirstIngredient()
                  .setGroup(groupCrush, INSTANCE)
            );
         }
      }

      this.register(
         new GenericRecipe("rock.clay")
            .setup(duraLong, consumption)
            .inputItems(new RecipesCommon.OreDictStack("sand", 2))
            .inputFluids(new FluidStack(Fluids.COLLOID, 2500))
            .outputItems(new ItemStack(Items.clay_ball, 4))
      );
      this.register(
         new GenericRecipe("rock.colloid")
            .setup(duraShort, consumption)
            .inputFluids(new FluidStack(Fluids.COLLOID, 1000))
            .outputItems(new ItemStack(Blocks.sand))
      );
   }
}

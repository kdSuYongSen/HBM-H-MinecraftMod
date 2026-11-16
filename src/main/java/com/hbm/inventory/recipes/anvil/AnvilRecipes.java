package com.hbm.inventory.recipes.anvil;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.stream.JsonWriter;
import com.hbm.blocks.ModBlocks;
import com.hbm.config.GeneralConfig;
import com.hbm.inventory.OreDictManager;
import com.hbm.inventory.RecipesCommon;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.material.MaterialShapes;
import com.hbm.inventory.material.Mats;
import com.hbm.inventory.material.NTMMaterial;
import com.hbm.inventory.recipes.loader.SerializableRecipe;
import com.hbm.items.ItemEnums;
import com.hbm.items.ModItems;
import com.hbm.items.food.ItemFlask;
import com.hbm.items.machine.ItemBatterySC;
import com.hbm.items.machine.ItemCircuit;
import com.hbm.items.machine.ItemPileRodMK2;
import com.hbm.util.Tuple;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;

public class AnvilRecipes extends SerializableRecipe {
   public static List<AnvilSmithingRecipe> smithingRecipes = new ArrayList<>();
   public static List<AnvilRecipes.AnvilConstructionRecipe> constructionRecipes = new ArrayList<>();

   public static void register() {
      registerSmithing();
   }

   @Override
   public String getFileName() {
      return "hbmAnvil.json";
   }

   @Override
   public Object getRecipeObject() {
      return constructionRecipes;
   }

   @Override
   public void deleteRecipes() {
      constructionRecipes.clear();
   }

   @Override
   public void registerDefaults() {
      registerConstruction();
   }

   public static void registerSmithing() {
      Block[] anvils = new Block[]{ModBlocks.anvil_iron, ModBlocks.anvil_lead};

      for (Block anvil : anvils) {
         smithingRecipes.add(
            new AnvilSmithingRecipe(
               1,
               new ItemStack(ModBlocks.anvil_steel, 1),
               new RecipesCommon.ComparableStack(anvil),
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.ingot(), 10)
            )
         );
         smithingRecipes.add(
            new AnvilSmithingRecipe(
               1,
               new ItemStack(ModBlocks.anvil_desh, 1),
               new RecipesCommon.ComparableStack(anvil),
               new RecipesCommon.OreDictStack(OreDictManager.DESH.ingot(), 10)
            )
         );
         smithingRecipes.add(
            new AnvilSmithingRecipe(
               1,
               new ItemStack(ModBlocks.anvil_saturnite, 1),
               new RecipesCommon.ComparableStack(anvil),
               new RecipesCommon.OreDictStack(OreDictManager.BIGMT.ingot(), 10)
            )
         );
         smithingRecipes.add(
            new AnvilSmithingRecipe(
               1,
               new ItemStack(ModBlocks.anvil_ferrouranium, 1),
               new RecipesCommon.ComparableStack(anvil),
               new RecipesCommon.ComparableStack(ModItems.ingot_ferrouranium, 10)
            )
         );
         smithingRecipes.add(
            new AnvilSmithingRecipe(
               1,
               new ItemStack(ModBlocks.anvil_bismuth_bronze, 1),
               new RecipesCommon.ComparableStack(anvil),
               new RecipesCommon.OreDictStack(OreDictManager.BBRONZE.ingot(), 10)
            )
         );
         smithingRecipes.add(
            new AnvilSmithingRecipe(
               1,
               new ItemStack(ModBlocks.anvil_arsenic_bronze, 1),
               new RecipesCommon.ComparableStack(anvil),
               new RecipesCommon.OreDictStack(OreDictManager.ABRONZE.ingot(), 10)
            )
         );
         smithingRecipes.add(
            new AnvilSmithingRecipe(
               1,
               new ItemStack(ModBlocks.anvil_schrabidate, 1),
               new RecipesCommon.ComparableStack(anvil),
               new RecipesCommon.OreDictStack(OreDictManager.SBD.ingot(), 10)
            )
         );
         smithingRecipes.add(
            new AnvilSmithingRecipe(
               1,
               new ItemStack(ModBlocks.anvil_dnt, 1),
               new RecipesCommon.ComparableStack(anvil),
               new RecipesCommon.OreDictStack(OreDictManager.DNT.ingot(), 10)
            )
         );
         smithingRecipes.add(
            new AnvilSmithingRecipe(
               1,
               new ItemStack(ModBlocks.anvil_osmiridium, 1),
               new RecipesCommon.ComparableStack(anvil),
               new RecipesCommon.OreDictStack(OreDictManager.OSMIRIDIUM.ingot(), 10)
            )
         );
      }

      for (int i = 0; i < 9; i++) {
         smithingRecipes.add(
            new AnvilSmithingHotRecipe(
               3,
               new ItemStack(ModItems.ingot_steel_dusted, 1, i + 1),
               new RecipesCommon.ComparableStack(ModItems.ingot_steel_dusted, 1, i),
               new RecipesCommon.ComparableStack(ModItems.ingot_steel_dusted, 1, i)
            )
         );
      }

      smithingRecipes.add(
         new AnvilSmithingHotRecipe(
            3,
            new ItemStack(ModItems.ingot_chainsteel, 1),
            new RecipesCommon.ComparableStack(ModItems.ingot_steel_dusted, 1, 9),
            new RecipesCommon.ComparableStack(ModItems.ingot_steel_dusted, 1, 9)
         )
      );
      smithingRecipes.add(
         new AnvilSmithingHotRecipe(
            3,
            new ItemStack(ModItems.ingot_meteorite_forged, 1),
            new RecipesCommon.ComparableStack(ModItems.ingot_meteorite),
            new RecipesCommon.ComparableStack(ModItems.ingot_meteorite)
         )
      );
      smithingRecipes.add(
         new AnvilSmithingHotRecipe(
            3,
            new ItemStack(ModItems.blade_meteorite, 1),
            new RecipesCommon.ComparableStack(ModItems.ingot_meteorite_forged),
            new RecipesCommon.ComparableStack(ModItems.ingot_meteorite_forged)
         )
      );
      smithingRecipes.add(
         new AnvilSmithingHotRecipe(
            3,
            new ItemStack(ModItems.meteorite_sword_reforged, 1),
            new RecipesCommon.ComparableStack(ModItems.meteorite_sword_seared),
            new RecipesCommon.ComparableStack(ModItems.ingot_meteorite_forged)
         )
      );
      smithingRecipes.add(
         new AnvilSmithingHotRecipe(
            3,
            new ItemStack(ModItems.cobalt_decorated_sword, 1),
            new RecipesCommon.ComparableStack(ModItems.cobalt_sword),
            new RecipesCommon.ComparableStack(ModItems.ingot_meteorite)
         )
      );
      smithingRecipes.add(
         new AnvilSmithingHotRecipe(
            3,
            new ItemStack(ModItems.cobalt_decorated_pickaxe, 1),
            new RecipesCommon.ComparableStack(ModItems.cobalt_pickaxe),
            new RecipesCommon.ComparableStack(ModItems.ingot_meteorite)
         )
      );
      smithingRecipes.add(
         new AnvilSmithingHotRecipe(
            3,
            new ItemStack(ModItems.cobalt_decorated_axe, 1),
            new RecipesCommon.ComparableStack(ModItems.cobalt_axe),
            new RecipesCommon.ComparableStack(ModItems.ingot_meteorite)
         )
      );
      smithingRecipes.add(
         new AnvilSmithingHotRecipe(
            3,
            new ItemStack(ModItems.cobalt_decorated_shovel, 1),
            new RecipesCommon.ComparableStack(ModItems.cobalt_shovel),
            new RecipesCommon.ComparableStack(ModItems.ingot_meteorite)
         )
      );
      smithingRecipes.add(
         new AnvilSmithingHotRecipe(
            3,
            new ItemStack(ModItems.cobalt_decorated_hoe, 1),
            new RecipesCommon.ComparableStack(ModItems.cobalt_hoe),
            new RecipesCommon.ComparableStack(ModItems.ingot_meteorite)
         )
      );
      smithingRecipes.add(
         new AnvilSmithingRecipe(
            1916169,
            new ItemStack(ModItems.wings_murk, 1),
            new RecipesCommon.ComparableStack(ModItems.wings_limp),
            new RecipesCommon.ComparableStack(ModItems.particle_tachyon)
         )
      );
      smithingRecipes.add(
         new AnvilSmithingRecipe(
            4,
            new ItemStack(ModItems.flask_infusion, 1, ItemFlask.EnumInfusion.SHIELD.ordinal()),
            new RecipesCommon.ComparableStack(ModItems.gem_alexandrite),
            new RecipesCommon.ComparableStack(ModItems.bottle_nuka)
         )
      );
      smithingRecipes.add(
         new AnvilSmithingRecipe(
            1,
            new ItemStack(ModItems.ingot_gunmetal, 1),
            new RecipesCommon.OreDictStack(OreDictManager.CU.ingot()),
            new RecipesCommon.OreDictStack(OreDictManager.AL.ingot())
         )
      );
      smithingRecipes.add(new AnvilSmithingMold(0, new RecipesCommon.OreDictStack(OreDictManager.GOLD.nugget()), new RecipesCommon.OreDictStack("nugget")));
      smithingRecipes.add(new AnvilSmithingMold(1, new RecipesCommon.OreDictStack(OreDictManager.U.billet()), new RecipesCommon.OreDictStack("billet")));
      smithingRecipes.add(new AnvilSmithingMold(2, new RecipesCommon.OreDictStack(OreDictManager.IRON.ingot()), new RecipesCommon.OreDictStack("ingot")));
      smithingRecipes.add(new AnvilSmithingMold(3, new RecipesCommon.OreDictStack(OreDictManager.IRON.plate()), new RecipesCommon.OreDictStack("plate")));
      smithingRecipes.add(
         new AnvilSmithingMold(19, new RecipesCommon.OreDictStack(OreDictManager.IRON.plateCast()), new RecipesCommon.OreDictStack("plateTriple"))
      );
      smithingRecipes.add(
         new AnvilSmithingMold(13, new RecipesCommon.OreDictStack(OreDictManager.IRON.plateCast(), 3), new RecipesCommon.OreDictStack("plateTriple", 3))
      );
      smithingRecipes.add(new AnvilSmithingMold(4, new RecipesCommon.OreDictStack(OreDictManager.CU.wireFine()), new RecipesCommon.OreDictStack("wireFine")));
      smithingRecipes.add(
         new AnvilSmithingMold(
            5,
            new RecipesCommon.ComparableStack(ModItems.blade_titanium),
            new ItemStack[]{new ItemStack(ModItems.blade_titanium), new ItemStack(ModItems.blade_tungsten)}
         )
      );
      smithingRecipes.add(
         new AnvilSmithingMold(
            6,
            new RecipesCommon.ComparableStack(ModItems.blades_steel),
            new ItemStack[]{new ItemStack(ModItems.blades_steel), new ItemStack(ModItems.blades_titanium)}
         )
      );
      smithingRecipes.add(
         new AnvilSmithingMold(
            7,
            new RecipesCommon.ComparableStack(ModItems.stamp_iron_flat),
            new ItemStack[]{
               new ItemStack(ModItems.stamp_stone_flat),
               new ItemStack(ModItems.stamp_iron_flat),
               new ItemStack(ModItems.stamp_steel_flat),
               new ItemStack(ModItems.stamp_titanium_flat),
               new ItemStack(ModItems.stamp_obsidian_flat)
            }
         )
      );
      smithingRecipes.add(
         new AnvilSmithingMold(8, new RecipesCommon.OreDictStack(OreDictManager.STEEL.shell()), new RecipesCommon.OreDictStack(MaterialShapes.SHELL.name()))
      );
      smithingRecipes.add(
         new AnvilSmithingMold(9, new RecipesCommon.OreDictStack(OreDictManager.STEEL.pipe()), new RecipesCommon.OreDictStack(MaterialShapes.PIPE.name()))
      );
      smithingRecipes.add(new AnvilSmithingMold(10, new RecipesCommon.OreDictStack(OreDictManager.IRON.ingot(), 9), new RecipesCommon.OreDictStack("ingot", 9)));
      smithingRecipes.add(new AnvilSmithingMold(11, new RecipesCommon.OreDictStack(OreDictManager.IRON.plate(), 9), new RecipesCommon.OreDictStack("plate", 9)));
      smithingRecipes.add(new AnvilSmithingMold(12, new RecipesCommon.OreDictStack(OreDictManager.IRON.block()), new RecipesCommon.OreDictStack("block")));
      smithingRecipes.add(
         new AnvilSmithingMold(20, new RecipesCommon.OreDictStack(OreDictManager.MINGRADE.wireDense(), 1), new RecipesCommon.OreDictStack("wireDense", 1))
      );
      smithingRecipes.add(
         new AnvilSmithingMold(21, new RecipesCommon.OreDictStack(OreDictManager.MINGRADE.wireDense(), 9), new RecipesCommon.OreDictStack("wireDense", 9))
      );
      smithingRecipes.add(new AnvilSmithingCyanideRecipe());
      smithingRecipes.add(new AnvilSmithingRenameRecipe());
   }

   public static void registerConstruction() {
      constructionRecipes.add(
         new AnvilRecipes.AnvilConstructionRecipe(
               new RecipesCommon.OreDictStack(OreDictManager.IRON.ingot()), new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.plate_iron))
            )
            .setTier(3)
      );
      constructionRecipes.add(
         new AnvilRecipes.AnvilConstructionRecipe(
               new RecipesCommon.OreDictStack(OreDictManager.GOLD.ingot()), new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.plate_gold))
            )
            .setTier(3)
      );
      constructionRecipes.add(
         new AnvilRecipes.AnvilConstructionRecipe(
               new RecipesCommon.OreDictStack(OreDictManager.TI.ingot()), new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.plate_titanium))
            )
            .setTier(3)
      );
      constructionRecipes.add(
         new AnvilRecipes.AnvilConstructionRecipe(
               new RecipesCommon.OreDictStack(OreDictManager.AL.ingot()), new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.plate_aluminium))
            )
            .setTier(3)
      );
      constructionRecipes.add(
         new AnvilRecipes.AnvilConstructionRecipe(
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.ingot()), new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.plate_steel))
            )
            .setTier(3)
      );
      constructionRecipes.add(
         new AnvilRecipes.AnvilConstructionRecipe(
               new RecipesCommon.OreDictStack(OreDictManager.PB.ingot()), new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.plate_lead))
            )
            .setTier(3)
      );
      constructionRecipes.add(
         new AnvilRecipes.AnvilConstructionRecipe(
               new RecipesCommon.OreDictStack(OreDictManager.CU.ingot()), new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.plate_copper))
            )
            .setTier(3)
      );
      constructionRecipes.add(
         new AnvilRecipes.AnvilConstructionRecipe(
               new RecipesCommon.OreDictStack(OreDictManager.GUNMETAL.ingot()), new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.plate_gunmetal))
            )
            .setTier(3)
      );
      constructionRecipes.add(
         new AnvilRecipes.AnvilConstructionRecipe(
               new RecipesCommon.OreDictStack(OreDictManager.WEAPONSTEEL.ingot()), new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.plate_weaponsteel))
            )
            .setTier(3)
      );
      constructionRecipes.add(
         new AnvilRecipes.AnvilConstructionRecipe(
               new RecipesCommon.OreDictStack(OreDictManager.BIGMT.ingot()), new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.plate_saturnite))
            )
            .setTier(3)
      );
      constructionRecipes.add(
         new AnvilRecipes.AnvilConstructionRecipe(
               new RecipesCommon.OreDictStack(OreDictManager.DURA.ingot()), new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.plate_dura_steel))
            )
            .setTier(3)
      );
      constructionRecipes.add(
         new AnvilRecipes.AnvilConstructionRecipe(
               new RecipesCommon.OreDictStack(OreDictManager.SA326.ingot()), new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.plate_schrabidium))
            )
            .setTier(3)
      );
      constructionRecipes.add(
         new AnvilRecipes.AnvilConstructionRecipe(
               new RecipesCommon.OreDictStack(OreDictManager.CMB.ingot()), new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.plate_combine_steel))
            )
            .setTier(3)
      );

      for (NTMMaterial mat : Mats.orderedList) {
         if (mat.autogen.contains(MaterialShapes.WIRE) && OreDictionary.doesOreNameExist(MaterialShapes.INGOT.make(mat))) {
            constructionRecipes.add(
               new AnvilRecipes.AnvilConstructionRecipe(
                     new RecipesCommon.OreDictStack(MaterialShapes.INGOT.name() + mat.names[0]),
                     new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.wire_fine, 8, mat.id))
                  )
                  .setTier(4)
            );
         }
      }

      constructionRecipes.add(
         new AnvilRecipes.AnvilConstructionRecipe(
               new RecipesCommon.OreDictStack(OreDictManager.COAL.dust()), new AnvilRecipes.AnvilOutput(new ItemStack(Items.coal))
            )
            .setTier(3)
      );
      constructionRecipes.add(
         new AnvilRecipes.AnvilConstructionRecipe(
               new RecipesCommon.OreDictStack(OreDictManager.NETHERQUARTZ.dust()), new AnvilRecipes.AnvilOutput(new ItemStack(Items.quartz))
            )
            .setTier(3)
      );
      constructionRecipes.add(
         new AnvilRecipes.AnvilConstructionRecipe(
               new RecipesCommon.OreDictStack(OreDictManager.LAPIS.dust()), new AnvilRecipes.AnvilOutput(new ItemStack(Items.dye, 1, 4))
            )
            .setTier(3)
      );
      constructionRecipes.add(
         new AnvilRecipes.AnvilConstructionRecipe(
               new RecipesCommon.OreDictStack(OreDictManager.DIAMOND.dust()), new AnvilRecipes.AnvilOutput(new ItemStack(Items.diamond))
            )
            .setTier(3)
      );
      constructionRecipes.add(
         new AnvilRecipes.AnvilConstructionRecipe(
               new RecipesCommon.OreDictStack(OreDictManager.EMERALD.dust()), new AnvilRecipes.AnvilOutput(new ItemStack(Items.emerald))
            )
            .setTier(3)
      );
      registerConstructionRecipes();
      registerConstructionStamps();
      registerConstructionAmmo();
      registerConstructionSirens();
      registerConstructionUpgrades();
      registerConstructionRecycling();
   }

   public static void registerConstructionRecipes() {
      constructionRecipes.add(
         new AnvilRecipes.AnvilConstructionRecipe(
               new RecipesCommon.AStack[]{
                  new RecipesCommon.ComparableStack(Blocks.stonebrick, 16),
                  new RecipesCommon.ComparableStack(ModItems.ingot_firebrick, 16),
                  new RecipesCommon.OreDictStack(OreDictManager.IRON.ingot(), 8),
                  new RecipesCommon.OreDictStack(OreDictManager.CU.ingot(), 8)
               },
               new AnvilRecipes.AnvilOutput(new ItemStack(ModBlocks.machine_annihilator))
            )
            .setTier(2)
      );
      constructionRecipes.add(
         new AnvilRecipes.AnvilConstructionRecipe(
               new RecipesCommon.OreDictStack(OreDictManager.IRON.plate(), 1), new AnvilRecipes.AnvilOutput(new ItemStack(ModBlocks.platemetal, 4, 0))
            )
            .setTier(1)
            .setOverlay(AnvilRecipes.OverlayType.CONSTRUCTION)
      );
      constructionRecipes.add(
         new AnvilRecipes.AnvilConstructionRecipe(
               new RecipesCommon.OreDictStack(OreDictManager.AL.ingot(), 1), new AnvilRecipes.AnvilOutput(new ItemStack(ModBlocks.deco_aluminium, 4))
            )
            .setTier(1)
            .setOverlay(AnvilRecipes.OverlayType.CONSTRUCTION)
      );
      constructionRecipes.add(
         new AnvilRecipes.AnvilConstructionRecipe(
               new RecipesCommon.OreDictStack(OreDictManager.BE.ingot(), 1), new AnvilRecipes.AnvilOutput(new ItemStack(ModBlocks.deco_beryllium, 4))
            )
            .setTier(1)
            .setOverlay(AnvilRecipes.OverlayType.CONSTRUCTION)
      );
      constructionRecipes.add(
         new AnvilRecipes.AnvilConstructionRecipe(
               new RecipesCommon.OreDictStack(OreDictManager.PB.ingot(), 1), new AnvilRecipes.AnvilOutput(new ItemStack(ModBlocks.deco_lead, 4))
            )
            .setTier(1)
            .setOverlay(AnvilRecipes.OverlayType.CONSTRUCTION)
      );
      constructionRecipes.add(
         new AnvilRecipes.AnvilConstructionRecipe(
               new RecipesCommon.OreDictStack(OreDictManager.MINGRADE.ingot(), 1), new AnvilRecipes.AnvilOutput(new ItemStack(ModBlocks.deco_red_copper, 4))
            )
            .setTier(1)
            .setOverlay(AnvilRecipes.OverlayType.CONSTRUCTION)
      );
      constructionRecipes.add(
         new AnvilRecipes.AnvilConstructionRecipe(
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.ingot(), 1), new AnvilRecipes.AnvilOutput(new ItemStack(ModBlocks.deco_steel, 4))
            )
            .setTier(1)
            .setOverlay(AnvilRecipes.OverlayType.CONSTRUCTION)
      );
      constructionRecipes.add(
         new AnvilRecipes.AnvilConstructionRecipe(
               new RecipesCommon.OreDictStack(OreDictManager.TI.ingot(), 1), new AnvilRecipes.AnvilOutput(new ItemStack(ModBlocks.deco_titanium, 4))
            )
            .setTier(1)
            .setOverlay(AnvilRecipes.OverlayType.CONSTRUCTION)
      );
      constructionRecipes.add(
         new AnvilRecipes.AnvilConstructionRecipe(
               new RecipesCommon.OreDictStack(OreDictManager.W.ingot(), 1), new AnvilRecipes.AnvilOutput(new ItemStack(ModBlocks.deco_tungsten, 4))
            )
            .setTier(1)
            .setOverlay(AnvilRecipes.OverlayType.CONSTRUCTION)
      );
      constructionRecipes.add(
         new AnvilRecipes.AnvilConstructionRecipe(
               new RecipesCommon.AStack[]{
                  new RecipesCommon.OreDictStack(OreDictManager.DNT.ingot(), 4), new RecipesCommon.ComparableStack(ModBlocks.depth_brick)
               },
               new AnvilRecipes.AnvilOutput(new ItemStack(ModBlocks.depth_dnt))
            )
            .setTier(1916169)
      );

      for (NTMMaterial mat : Mats.orderedList) {
         if (mat.autogen.contains(MaterialShapes.SHELL)) {
            constructionRecipes.add(
               new AnvilRecipes.AnvilConstructionRecipe(
                     new RecipesCommon.OreDictStack(MaterialShapes.PLATE.name() + mat.names[0], 4),
                     new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.shell, 1, mat.id))
                  )
                  .setTier(1)
            );
         }
      }

      for (NTMMaterial matx : Mats.orderedList) {
         if (matx.autogen.contains(MaterialShapes.PIPE)) {
            String key = OreDictionary.doesOreNameExist(MaterialShapes.PLATE.name() + matx.names[0])
               ? MaterialShapes.PLATE.name() + matx.names[0]
               : MaterialShapes.INGOT.name() + matx.names[0];
            constructionRecipes.add(
               new AnvilRecipes.AnvilConstructionRecipe(
                     new RecipesCommon.OreDictStack(key, 3), new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.pipe, 1, matx.id))
                  )
                  .setTier(1)
            );
         }
      }

      constructionRecipes.add(
         new AnvilRecipes.AnvilConstructionRecipe(
               new RecipesCommon.ComparableStack(ModItems.coil_copper, 2), new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.coil_copper_torus))
            )
            .setTier(1)
            .setOverlay(AnvilRecipes.OverlayType.CONSTRUCTION)
      );
      constructionRecipes.add(
         new AnvilRecipes.AnvilConstructionRecipe(
               new RecipesCommon.ComparableStack(ModItems.coil_gold, 2), new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.coil_gold_torus))
            )
            .setTier(1)
            .setOverlay(AnvilRecipes.OverlayType.CONSTRUCTION)
      );
      constructionRecipes.add(
         new AnvilRecipes.AnvilConstructionRecipe(
               new RecipesCommon.AStack[]{
                  new RecipesCommon.OreDictStack(OreDictManager.IRON.plate(), 2),
                  new RecipesCommon.ComparableStack(ModItems.coil_copper),
                  new RecipesCommon.ComparableStack(ModItems.coil_copper_torus)
               },
               new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.motor, 2))
            )
            .setTier(1)
      );
      constructionRecipes.add(
         new AnvilRecipes.AnvilConstructionRecipe(
               new RecipesCommon.AStack[]{
                  new RecipesCommon.ComparableStack(ModItems.motor),
                  new RecipesCommon.OreDictStack(OreDictManager.ANY_PLASTIC.ingot(), 2),
                  new RecipesCommon.OreDictStack(OreDictManager.DESH.ingot(), 2),
                  new RecipesCommon.OreDictStack(OreDictManager.GOLD.wireDense())
               },
               new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.motor_desh, 1))
            )
            .setTier(3)
      );
      constructionRecipes.add(
         new AnvilRecipes.AnvilConstructionRecipe(
               new RecipesCommon.AStack[]{
                  new RecipesCommon.ComparableStack(Blocks.stonebrick, 4),
                  new RecipesCommon.ComparableStack(ModItems.ingot_firebrick, 32),
                  new RecipesCommon.OreDictStack(OreDictManager.CU.plate(), 8)
               },
               new AnvilRecipes.AnvilOutput(new ItemStack(ModBlocks.machine_blast_furnace))
            )
            .setTier(1)
      );
      boolean exp = GeneralConfig.enableExpensiveMode;
      constructionRecipes.add(
         new AnvilRecipes.AnvilConstructionRecipe(
               new RecipesCommon.AStack[]{
                  new RecipesCommon.OreDictStack("stone", 16),
                  new RecipesCommon.OreDictStack(OreDictManager.STEEL.plate(), 4),
                  new RecipesCommon.OreDictStack(OreDictManager.CU.pipe(), 1),
                  new RecipesCommon.ComparableStack(ModItems.motor, 1)
               },
               new AnvilRecipes.AnvilOutput(new ItemStack(ModBlocks.machine_rockmill))
            )
            .setTier(2)
      );
      constructionRecipes.add(
         new AnvilRecipes.AnvilConstructionRecipe(
               new RecipesCommon.AStack[]{
                  new RecipesCommon.OreDictStack(OreDictManager.STEEL.ingot(), 8),
                  new RecipesCommon.OreDictStack(OreDictManager.CU.plate(), 4),
                  new RecipesCommon.ComparableStack(ModItems.motor, 2),
                  exp
                     ? new RecipesCommon.ComparableStack(ModItems.circuit, 2, ItemCircuit.EnumCircuitType.ANALOG)
                     : new RecipesCommon.ComparableStack(ModItems.circuit, 4, ItemCircuit.EnumCircuitType.VACUUM_TUBE)
               },
               new AnvilRecipes.AnvilOutput(new ItemStack(ModBlocks.machine_assembly_machine))
            )
            .setTier(2)
      );
      constructionRecipes.add(
         new AnvilRecipes.AnvilConstructionRecipe(
               new RecipesCommon.AStack[]{
                  new RecipesCommon.OreDictStack("cobblestone", 8),
                  new RecipesCommon.OreDictStack("plankWood", 16),
                  new RecipesCommon.OreDictStack(OreDictManager.CU.plate(), 8),
                  new RecipesCommon.OreDictStack(OreDictManager.PB.pipe(), 2)
               },
               new AnvilRecipes.AnvilOutput(new ItemStack(ModBlocks.pump_steam))
            )
            .setTier(2)
      );
      constructionRecipes.add(
         new AnvilRecipes.AnvilConstructionRecipe(
               new RecipesCommon.AStack[]{
                  new RecipesCommon.ComparableStack(Blocks.stonebrick, 8),
                  new RecipesCommon.OreDictStack(OreDictManager.STEEL.plate(), 16),
                  new RecipesCommon.OreDictStack(OreDictManager.PB.pipe(), 4),
                  new RecipesCommon.ComparableStack(ModItems.motor, 2),
                  new RecipesCommon.ComparableStack(ModItems.circuit, 4, ItemCircuit.EnumCircuitType.VACUUM_TUBE.ordinal())
               },
               new AnvilRecipes.AnvilOutput(new ItemStack(ModBlocks.pump_electric))
            )
            .setTier(3)
      );
      constructionRecipes.add(
         new AnvilRecipes.AnvilConstructionRecipe(
               new RecipesCommon.AStack[]{
                  new RecipesCommon.ComparableStack(Blocks.furnace),
                  new RecipesCommon.OreDictStack(OreDictManager.STEEL.plate(), 8),
                  new RecipesCommon.OreDictStack(OreDictManager.CU.ingot(), 8)
               },
               new AnvilRecipes.AnvilOutput(new ItemStack(ModBlocks.heater_firebox))
            )
            .setTier(2)
      );
      constructionRecipes.add(
         new AnvilRecipes.AnvilConstructionRecipe(
               new RecipesCommon.AStack[]{
                  new RecipesCommon.ComparableStack(ModItems.ingot_firebrick, 16),
                  new RecipesCommon.OreDictStack(OreDictManager.STEEL.plate(), 4),
                  new RecipesCommon.OreDictStack(OreDictManager.CU.ingot(), 8)
               },
               new AnvilRecipes.AnvilOutput(new ItemStack(ModBlocks.heater_oven))
            )
            .setTier(2)
      );
      constructionRecipes.add(
         new AnvilRecipes.AnvilConstructionRecipe(
               new RecipesCommon.AStack[]{
                  new RecipesCommon.ComparableStack(Blocks.stone, 8),
                  new RecipesCommon.OreDictStack(OreDictManager.STEEL.plate(), 2),
                  new RecipesCommon.OreDictStack(OreDictManager.IRON.ingot(), 4)
               },
               new AnvilRecipes.AnvilOutput(new ItemStack(ModBlocks.machine_ashpit))
            )
            .setTier(2)
      );
      constructionRecipes.add(
         new AnvilRecipes.AnvilConstructionRecipe(
               new RecipesCommon.AStack[]{
                  new RecipesCommon.ComparableStack(ModItems.tank_steel, 4),
                  new RecipesCommon.OreDictStack(OreDictManager.STEEL.pipe(), 3),
                  new RecipesCommon.OreDictStack(OreDictManager.TI.ingot(), 12),
                  new RecipesCommon.OreDictStack(OreDictManager.CU.ingot(), 8)
               },
               new AnvilRecipes.AnvilOutput(new ItemStack(ModBlocks.heater_oilburner))
            )
            .setTier(2)
      );
      constructionRecipes.add(
         new AnvilRecipes.AnvilConstructionRecipe(
               new RecipesCommon.AStack[]{
                  new RecipesCommon.OreDictStack(OreDictManager.ANY_PLASTIC.ingot(), 4),
                  new RecipesCommon.OreDictStack(OreDictManager.CU.ingot(), 8),
                  new RecipesCommon.OreDictStack(OreDictManager.STEEL.plate(), 8),
                  new RecipesCommon.ComparableStack(ModItems.coil_tungsten, 8),
                  new RecipesCommon.ComparableStack(ModItems.circuit, 1, ItemCircuit.EnumCircuitType.BASIC.ordinal())
               },
               new AnvilRecipes.AnvilOutput(new ItemStack(ModBlocks.heater_electric))
            )
            .setTier(3)
      );
      constructionRecipes.add(
         new AnvilRecipes.AnvilConstructionRecipe(
               new RecipesCommon.AStack[]{
                  new RecipesCommon.OreDictStack(OreDictManager.RUBBER.ingot(), 4),
                  new RecipesCommon.OreDictStack(OreDictManager.CU.ingot(), 16),
                  new RecipesCommon.OreDictStack(OreDictManager.STEEL.plate(), 16),
                  new RecipesCommon.OreDictStack(OreDictManager.STEEL.pipe(), 3)
               },
               new AnvilRecipes.AnvilOutput(new ItemStack(ModBlocks.heater_heatex))
            )
            .setTier(3)
      );
      constructionRecipes.add(
         new AnvilRecipes.AnvilConstructionRecipe(
               new RecipesCommon.AStack[]{
                  new RecipesCommon.ComparableStack(Blocks.stonebrick, 16),
                  new RecipesCommon.OreDictStack(OreDictManager.IRON.ingot(), 4),
                  new RecipesCommon.OreDictStack(OreDictManager.STEEL.plate(), 16),
                  new RecipesCommon.OreDictStack(OreDictManager.CU.ingot(), 8),
                  new RecipesCommon.ComparableStack(ModBlocks.steel_grate, 16)
               },
               new AnvilRecipes.AnvilOutput(new ItemStack(ModBlocks.furnace_steel))
            )
            .setTier(2)
      );
      constructionRecipes.add(
         new AnvilRecipes.AnvilConstructionRecipe(
               new RecipesCommon.AStack[]{
                  new RecipesCommon.ComparableStack(Blocks.stonebrick, 8),
                  new RecipesCommon.OreDictStack("logWood", 16),
                  new RecipesCommon.OreDictStack(OreDictManager.CU.plateCast(), 2),
                  new RecipesCommon.OreDictStack("ingotBrick", 16)
               },
               new AnvilRecipes.AnvilOutput(new ItemStack(ModBlocks.furnace_combination))
            )
            .setTier(2)
      );
      constructionRecipes.add(
         new AnvilRecipes.AnvilConstructionRecipe(
               new RecipesCommon.AStack[]{
                  new RecipesCommon.ComparableStack(Blocks.stonebrick, 8),
                  new RecipesCommon.ComparableStack(ModItems.ingot_firebrick, 16),
                  new RecipesCommon.OreDictStack(OreDictManager.IRON.ingot(), 4),
                  new RecipesCommon.OreDictStack(OreDictManager.CU.plate(), 8)
               },
               new AnvilRecipes.AnvilOutput(new ItemStack(ModBlocks.machine_rotary_furnace))
            )
            .setTier(2)
      );
      constructionRecipes.add(
         new AnvilRecipes.AnvilConstructionRecipe(
               new RecipesCommon.AStack[]{
                  new RecipesCommon.OreDictStack("plankWood", 16),
                  new RecipesCommon.OreDictStack(OreDictManager.STEEL.plate(), 6),
                  new RecipesCommon.OreDictStack(OreDictManager.CU.ingot(), 8),
                  new RecipesCommon.ComparableStack(ModItems.coil_copper, 4),
                  new RecipesCommon.ComparableStack(ModItems.gear_large, 1, 0)
               },
               new AnvilRecipes.AnvilOutput(new ItemStack(ModBlocks.machine_stirling))
            )
            .setTier(2)
      );
      constructionRecipes.add(
         new AnvilRecipes.AnvilConstructionRecipe(
               new RecipesCommon.AStack[]{
                  new RecipesCommon.OreDictStack(OreDictManager.STEEL.plate(), 16),
                  new RecipesCommon.OreDictStack(OreDictManager.BE.ingot(), 6),
                  new RecipesCommon.OreDictStack(OreDictManager.CU.ingot(), 4),
                  new RecipesCommon.ComparableStack(ModItems.coil_gold, 8),
                  new RecipesCommon.ComparableStack(ModItems.gear_large, 1, 1)
               },
               new AnvilRecipes.AnvilOutput(new ItemStack(ModBlocks.machine_stirling_steel))
            )
            .setTier(2)
      );
      constructionRecipes.add(
         new AnvilRecipes.AnvilConstructionRecipe(
               new RecipesCommon.AStack[]{
                  new RecipesCommon.ComparableStack(ModBlocks.reinforced_stone, 16),
                  new RecipesCommon.OreDictStack(OreDictManager.STEEL.plate(), 12),
                  new RecipesCommon.OreDictStack(OreDictManager.STEEL.shell(), 2),
                  new RecipesCommon.ComparableStack(ModItems.coil_copper, 4),
                  new RecipesCommon.ComparableStack(ModItems.gear_large, 1)
               },
               new AnvilRecipes.AnvilOutput(new ItemStack(ModBlocks.machine_steam_engine))
            )
            .setTier(2)
      );
      constructionRecipes.add(
         new AnvilRecipes.AnvilConstructionRecipe(
               new RecipesCommon.AStack[]{
                  new RecipesCommon.OreDictStack("plankWood", 16),
                  new RecipesCommon.OreDictStack(OreDictManager.STEEL.plate(), 6),
                  new RecipesCommon.OreDictStack(OreDictManager.CU.ingot(), 8),
                  new RecipesCommon.OreDictStack(OreDictManager.IRON.ingot(), 4),
                  new RecipesCommon.ComparableStack(ModItems.sawblade)
               },
               new AnvilRecipes.AnvilOutput(new ItemStack(ModBlocks.machine_sawmill))
            )
            .setTier(2)
      );
      constructionRecipes.add(
         new AnvilRecipes.AnvilConstructionRecipe(
               new RecipesCommon.AStack[]{
                  new RecipesCommon.ComparableStack(ModItems.ingot_firebrick, 20),
                  new RecipesCommon.OreDictStack(OreDictManager.CU.ingot(), 8),
                  new RecipesCommon.OreDictStack(OreDictManager.STEEL.plate(), 8)
               },
               new AnvilRecipes.AnvilOutput(new ItemStack(ModBlocks.machine_crucible))
            )
            .setTier(2)
      );
      constructionRecipes.add(
         new AnvilRecipes.AnvilConstructionRecipe(
               new RecipesCommon.AStack[]{
                  new RecipesCommon.OreDictStack(OreDictManager.STEEL.ingot(), 4),
                  new RecipesCommon.OreDictStack(OreDictManager.CU.plate(), 16),
                  new RecipesCommon.ComparableStack(ModItems.plate_polymer, 8)
               },
               new AnvilRecipes.AnvilOutput(new ItemStack(ModBlocks.machine_boiler))
            )
            .setTier(2)
      );
      constructionRecipes.add(
         new AnvilRecipes.AnvilConstructionRecipe(
               new RecipesCommon.AStack[]{
                  new RecipesCommon.OreDictStack(OreDictManager.STEEL.plateCast(), 2),
                  new RecipesCommon.ComparableStack(ModItems.coil_copper, 4),
                  new RecipesCommon.OreDictStack(OreDictManager.W.bolt(), 4),
                  new RecipesCommon.ComparableStack(ModItems.circuit, 2, ItemCircuit.EnumCircuitType.VACUUM_TUBE.ordinal())
               },
               new AnvilRecipes.AnvilOutput(new ItemStack(ModBlocks.machine_soldering_station))
            )
            .setTier(2)
      );
      constructionRecipes.add(
         new AnvilRecipes.AnvilConstructionRecipe(
               new RecipesCommon.AStack[]{
                  new RecipesCommon.OreDictStack(OreDictManager.STEEL.plateCast(), 4),
                  new RecipesCommon.OreDictStack(OreDictManager.W.ingot(), 8),
                  new RecipesCommon.ComparableStack(ModBlocks.machine_transformer, 1),
                  new RecipesCommon.ComparableStack(ModItems.arc_electrode, 2)
               },
               new AnvilRecipes.AnvilOutput(new ItemStack(ModBlocks.machine_arc_welder))
            )
            .setTier(2)
      );
      constructionRecipes.add(
         new AnvilRecipes.AnvilConstructionRecipe(
               new RecipesCommon.AStack[]{
                  new RecipesCommon.OreDictStack(OreDictManager.STEEL.plateCast(), 8),
                  new RecipesCommon.OreDictStack(OreDictManager.CU.ingot(), 8),
                  new RecipesCommon.OreDictStack(OreDictManager.ANY_PLASTIC.ingot(), 4)
               },
               new AnvilRecipes.AnvilOutput(new ItemStack(ModBlocks.machine_industrial_boiler))
            )
            .setTier(3)
      );
      constructionRecipes.add(
         new AnvilRecipes.AnvilConstructionRecipe(
               new RecipesCommon.AStack[]{
                  new RecipesCommon.OreDictStack(OreDictManager.STEEL.plate(), 4),
                  new RecipesCommon.OreDictStack(OreDictManager.IRON.ingot(), 12),
                  new RecipesCommon.OreDictStack(OreDictManager.CU.ingot(), 2),
                  new RecipesCommon.ComparableStack(ModItems.circuit, 2, ItemCircuit.EnumCircuitType.VACUUM_TUBE.ordinal()),
                  new RecipesCommon.ComparableStack(ModItems.sawblade)
               },
               new AnvilRecipes.AnvilOutput(new ItemStack(ModBlocks.machine_autosaw))
            )
            .setTier(2)
      );
      constructionRecipes.add(
         new AnvilRecipes.AnvilConstructionRecipe(
               new RecipesCommon.AStack[]{
                  new RecipesCommon.OreDictStack(OreDictManager.STEEL.plate(), 8),
                  new RecipesCommon.OreDictStack(OreDictManager.IRON.ingot(), 12),
                  new RecipesCommon.OreDictStack(OreDictManager.CU.ingot(), 2),
                  new RecipesCommon.ComparableStack(ModItems.circuit, 1, ItemCircuit.EnumCircuitType.VACUUM_TUBE.ordinal())
               },
               new AnvilRecipes.AnvilOutput(new ItemStack(ModBlocks.machine_thresher))
            )
            .setTier(2)
      );
      constructionRecipes.add(
         new AnvilRecipes.AnvilConstructionRecipe(
               new RecipesCommon.AStack[]{
                  new RecipesCommon.ComparableStack(ModBlocks.brick_concrete, 64),
                  new RecipesCommon.ComparableStack(Blocks.iron_bars, 128),
                  new RecipesCommon.ComparableStack(ModBlocks.machine_condenser, 4)
               },
               new AnvilRecipes.AnvilOutput(new ItemStack(ModBlocks.machine_tower_small))
            )
            .setTier(3)
      );
      constructionRecipes.add(
         new AnvilRecipes.AnvilConstructionRecipe(
               new RecipesCommon.AStack[]{
                  new RecipesCommon.ComparableStack(ModBlocks.concrete_smooth, 128),
                  new RecipesCommon.ComparableStack(ModBlocks.steel_scaffold, 32),
                  new RecipesCommon.ComparableStack(ModBlocks.machine_condenser, 16),
                  new RecipesCommon.OreDictStack(OreDictManager.STEEL.pipe(), 8)
               },
               new AnvilRecipes.AnvilOutput(new ItemStack(ModBlocks.machine_tower_large))
            )
            .setTier(4)
      );
      constructionRecipes.add(
         new AnvilRecipes.AnvilConstructionRecipe(
               new RecipesCommon.AStack[]{
                  new RecipesCommon.ComparableStack(Items.bone, 16),
                  new RecipesCommon.ComparableStack(Items.leather, 4),
                  new RecipesCommon.ComparableStack(Items.feather, 24)
               },
               new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.wings_limp))
            )
            .setTier(2)
      );
      constructionRecipes.add(
         new AnvilRecipes.AnvilConstructionRecipe(
               new RecipesCommon.AStack[]{
                  new RecipesCommon.ComparableStack(ModItems.sulfur, 12),
                  new RecipesCommon.OreDictStack(OreDictManager.STEEL.shell(), 4),
                  new RecipesCommon.OreDictStack(OreDictManager.CU.plateCast(), 6),
                  new RecipesCommon.ComparableStack(ModItems.circuit, 2, ItemCircuit.EnumCircuitType.BASIC.ordinal())
               },
               new AnvilRecipes.AnvilOutput(new ItemStack(ModBlocks.machine_deuterium_extractor))
            )
            .setTier(2)
      );
      constructionRecipes.add(
         new AnvilRecipes.AnvilConstructionRecipe(
               new RecipesCommon.AStack[]{
                  new RecipesCommon.ComparableStack(ModItems.deuterium_filter, 2),
                  new RecipesCommon.OreDictStack(OreDictManager.STEEL.shell(), 5),
                  new RecipesCommon.OreDictStack(OreDictManager.STEEL.pipe(), 12),
                  new RecipesCommon.ComparableStack(ModBlocks.concrete_asbestos, 8),
                  new RecipesCommon.ComparableStack(ModBlocks.steel_scaffold, 16),
                  new RecipesCommon.OreDictStack(Fluids.SOURGAS.getDict(1000), 8)
               },
               new AnvilRecipes.AnvilOutput(new ItemStack(ModBlocks.machine_deuterium_tower))
            )
            .setTier(4)
      );
      constructionRecipes.add(
         new AnvilRecipes.AnvilConstructionRecipe(
               new RecipesCommon.AStack[]{
                  new RecipesCommon.OreDictStack(OreDictManager.ANY_CONCRETE.any(), 2),
                  new RecipesCommon.ComparableStack(ModBlocks.steel_scaffold, 8),
                  new RecipesCommon.ComparableStack(ModItems.plate_polymer, 8),
                  new RecipesCommon.ComparableStack(ModItems.coil_copper, 4)
               },
               new AnvilRecipes.AnvilOutput(new ItemStack(ModBlocks.red_pylon_large))
            )
            .setTier(2)
      );
      constructionRecipes.add(
         new AnvilRecipes.AnvilConstructionRecipe(
               new RecipesCommon.AStack[]{
                  new RecipesCommon.OreDictStack(OreDictManager.ANY_CONCRETE.any(), 8),
                  new RecipesCommon.OreDictStack(OreDictManager.STEEL.ingot(), 8),
                  new RecipesCommon.ComparableStack(ModItems.plate_polymer, 12),
                  new RecipesCommon.ComparableStack(ModItems.coil_copper, 8)
               },
               new AnvilRecipes.AnvilOutput(new ItemStack(ModBlocks.substation, 2))
            )
            .setTier(2)
      );
      constructionRecipes.add(
         new AnvilRecipes.AnvilConstructionRecipe(
               new RecipesCommon.AStack[]{
                  new RecipesCommon.OreDictStack(OreDictManager.STEEL.plate(), 4),
                  new RecipesCommon.ComparableStack(Blocks.brick_block, 16),
                  new RecipesCommon.ComparableStack(ModBlocks.steel_grate, 2)
               },
               new AnvilRecipes.AnvilOutput(new ItemStack(ModBlocks.chimney_brick))
            )
            .setTier(2)
      );
      constructionRecipes.add(
         new AnvilRecipes.AnvilConstructionRecipe(
               new RecipesCommon.AStack[]{
                  new RecipesCommon.OreDictStack(OreDictManager.STEEL.plate(), 16),
                  new RecipesCommon.OreDictStack(OreDictManager.ANY_CONCRETE.any(), 64),
                  new RecipesCommon.ComparableStack(ModBlocks.steel_grate, 4),
                  new RecipesCommon.ComparableStack(ModItems.filter_coal, 4)
               },
               new AnvilRecipes.AnvilOutput(new ItemStack(ModBlocks.chimney_industrial))
            )
            .setTier(3)
      );
      constructionRecipes.add(
         new AnvilRecipes.AnvilConstructionRecipe(
               new RecipesCommon.AStack[]{
                  new RecipesCommon.ComparableStack(ModItems.tank_steel, 1),
                  new RecipesCommon.OreDictStack(OreDictManager.PB.plate(), 2),
                  new RecipesCommon.ComparableStack(ModItems.nuclear_waste, 10)
               },
               new AnvilRecipes.AnvilOutput(new ItemStack(ModBlocks.yellow_barrel))
            )
            .setTier(3)
      );
      constructionRecipes.add(
         new AnvilRecipes.AnvilConstructionRecipe(
               new RecipesCommon.AStack[]{
                  new RecipesCommon.ComparableStack(ModItems.tank_steel, 1),
                  new RecipesCommon.OreDictStack(OreDictManager.PB.plate(), 2),
                  new RecipesCommon.ComparableStack(ModItems.nuclear_waste_vitrified, 10)
               },
               new AnvilRecipes.AnvilOutput(new ItemStack(ModBlocks.vitrified_barrel))
            )
            .setTier(3)
      );
      constructionRecipes.add(
         new AnvilRecipes.AnvilConstructionRecipe(
               new RecipesCommon.AStack[]{
                  new RecipesCommon.ComparableStack(ModItems.man_core, 1),
                  new RecipesCommon.OreDictStack(OreDictManager.BE.ingot(), 4),
                  new RecipesCommon.ComparableStack(ModItems.screwdriver, 1)
               },
               new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.demon_core_open))
            )
            .setTier(3)
      );
      constructionRecipes.add(
         new AnvilRecipes.AnvilConstructionRecipe(
               new RecipesCommon.AStack[]{
                  new RecipesCommon.OreDictStack(OreDictManager.DESH.ingot(), 4),
                  new RecipesCommon.OreDictStack(OreDictManager.ANY_PLASTIC.dust(), 2),
                  new RecipesCommon.OreDictStack(OreDictManager.DURA.ingot(), 1)
               },
               new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.plate_desh, 4))
            )
            .setTier(3)
      );
      constructionRecipes.add(
         new AnvilRecipes.AnvilConstructionRecipe(
               new RecipesCommon.AStack[]{
                  new RecipesCommon.ComparableStack(ModItems.nugget_bismuth, 2),
                  new RecipesCommon.OreDictStack(OreDictManager.U238.billet(), 2),
                  new RecipesCommon.OreDictStack(OreDictManager.NB.dust(), 1)
               },
               new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.plate_bismuth, 1))
            )
            .setTier(4)
      );
      constructionRecipes.add(
         new AnvilRecipes.AnvilConstructionRecipe(
               new RecipesCommon.AStack[]{
                  new RecipesCommon.OreDictStack(OreDictManager.TI.plate(), 2),
                  new RecipesCommon.OreDictStack(OreDictManager.STEEL.ingot(), 1),
                  new RecipesCommon.OreDictStack(OreDictManager.STEEL.bolt(), 4)
               },
               new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.plate_armor_titanium))
            )
            .setTier(2)
      );
      constructionRecipes.add(
         new AnvilRecipes.AnvilConstructionRecipe(
               new RecipesCommon.AStack[]{
                  new RecipesCommon.OreDictStack(OreDictManager.IRON.plate(), 6),
                  new RecipesCommon.OreDictStack(OreDictManager.NB.ingot(), 1),
                  new RecipesCommon.ComparableStack(ModItems.plate_armor_titanium, 1)
               },
               new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.plate_armor_ajr, 2))
            )
            .setTier(3)
      );
      constructionRecipes.add(
         new AnvilRecipes.AnvilConstructionRecipe(
               new RecipesCommon.AStack[]{
                  new RecipesCommon.OreDictStack(OreDictManager.DURA.plate(), 4),
                  new RecipesCommon.ComparableStack(ModItems.plate_armor_titanium, 1),
                  new RecipesCommon.OreDictStack(OreDictManager.W.wireFine(), 8)
               },
               new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.plate_armor_hev))
            )
            .setTier(4)
      );
      constructionRecipes.add(
         new AnvilRecipes.AnvilConstructionRecipe(
               new RecipesCommon.AStack[]{
                  new RecipesCommon.OreDictStack(OreDictManager.WEAPONSTEEL.plate(), 4),
                  new RecipesCommon.OreDictStack(OreDictManager.STAR.ingot(), 1),
                  new RecipesCommon.OreDictStack(OreDictManager.MAGTUNG.wireFine(), 8)
               },
               new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.plate_armor_lunar))
            )
            .setTier(4)
      );
      constructionRecipes.add(
         new AnvilRecipes.AnvilConstructionRecipe(
               new RecipesCommon.AStack[]{
                  new RecipesCommon.ComparableStack(ModItems.ingot_meteorite_forged, 4),
                  new RecipesCommon.OreDictStack(OreDictManager.DESH.ingot(), 1),
                  new RecipesCommon.ComparableStack(ModItems.billet_yharonite, 1)
               },
               new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.plate_armor_fau))
            )
            .setTier(6)
      );
      constructionRecipes.add(
         new AnvilRecipes.AnvilConstructionRecipe(
               new RecipesCommon.AStack[]{
                  new RecipesCommon.ComparableStack(ModItems.plate_dineutronium, 4),
                  new RecipesCommon.ComparableStack(ModItems.particle_sparkticle, 1),
                  new RecipesCommon.ComparableStack(ModItems.plate_armor_fau, 6)
               },
               new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.plate_armor_dnt))
            )
            .setTier(7)
      );
      constructionRecipes.add(
         new AnvilRecipes.AnvilConstructionRecipe(
               new RecipesCommon.AStack[]{
                  new RecipesCommon.ComparableStack(ModItems.missile_doomsday_rusted, 1),
                  new RecipesCommon.OreDictStack(OreDictManager.ANY_HARDPLASTIC.ingot(), 8),
                  new RecipesCommon.OreDictStack(OreDictManager.AL.plateWelded(), 2),
                  new RecipesCommon.OreDictStack(OreDictManager.PU239.billet(), 3)
               },
               new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.missile_doomsday))
            )
            .setTier(5)
      );

      for (int i = 0; i < 15; i += 3) {
         constructionRecipes.add(
            new AnvilRecipes.AnvilConstructionRecipe(
                  new RecipesCommon.OreDictStack(OreDictManager.IRON.plate(), 1), new AnvilRecipes.AnvilOutput(new ItemStack(ModBlocks.fluid_duct_box, 1, i))
               )
               .setTier(2)
               .setOverlay(AnvilRecipes.OverlayType.CONSTRUCTION)
         );
         constructionRecipes.add(
            new AnvilRecipes.AnvilConstructionRecipe(
                  new RecipesCommon.OreDictStack(OreDictManager.CU.plate(), 1), new AnvilRecipes.AnvilOutput(new ItemStack(ModBlocks.fluid_duct_box, 1, i + 1))
               )
               .setTier(2)
               .setOverlay(AnvilRecipes.OverlayType.CONSTRUCTION)
         );
         constructionRecipes.add(
            new AnvilRecipes.AnvilConstructionRecipe(
                  new RecipesCommon.OreDictStack(OreDictManager.AL.plate(), 1), new AnvilRecipes.AnvilOutput(new ItemStack(ModBlocks.fluid_duct_box, 1, i + 2))
               )
               .setTier(2)
               .setOverlay(AnvilRecipes.OverlayType.CONSTRUCTION)
         );
         constructionRecipes.add(
            new AnvilRecipes.AnvilConstructionRecipe(
                  new RecipesCommon.ComparableStack(ModBlocks.fluid_duct_box, 1, i), new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.plate_iron))
               )
               .setTier(2)
               .setOverlay(AnvilRecipes.OverlayType.RECYCLING)
         );
         constructionRecipes.add(
            new AnvilRecipes.AnvilConstructionRecipe(
                  new RecipesCommon.ComparableStack(ModBlocks.fluid_duct_box, 1, i + 1), new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.plate_copper))
               )
               .setTier(2)
               .setOverlay(AnvilRecipes.OverlayType.RECYCLING)
         );
         constructionRecipes.add(
            new AnvilRecipes.AnvilConstructionRecipe(
                  new RecipesCommon.ComparableStack(ModBlocks.fluid_duct_box, 1, i + 2), new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.plate_aluminium))
               )
               .setTier(2)
               .setOverlay(AnvilRecipes.OverlayType.RECYCLING)
         );
         constructionRecipes.add(
            new AnvilRecipes.AnvilConstructionRecipe(
                  new RecipesCommon.AStack[]{
                     new RecipesCommon.OreDictStack(OreDictManager.IRON.plate(), 1), new RecipesCommon.ComparableStack(ModItems.plate_polymer)
                  },
                  new AnvilRecipes.AnvilOutput(new ItemStack(ModBlocks.fluid_duct_exhaust, 8, i))
               )
               .setTier(2)
               .setOverlay(AnvilRecipes.OverlayType.CONSTRUCTION)
         );
         constructionRecipes.add(
            new AnvilRecipes.AnvilConstructionRecipe(
                  new RecipesCommon.ComparableStack(ModBlocks.fluid_duct_exhaust, 8, i),
                  new AnvilRecipes.AnvilOutput[]{
                     new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.plate_iron)), new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.plate_polymer))
                  }
               )
               .setTier(2)
         );
      }

      for (int i = 0; i < 5; i++) {
         constructionRecipes.add(
            new AnvilRecipes.AnvilConstructionRecipe(
                  new RecipesCommon.AStack[]{
                     new RecipesCommon.OreDictStack(OreDictManager.MINGRADE.ingot(), 1), new RecipesCommon.ComparableStack(ModItems.plate_polymer)
                  },
                  new AnvilRecipes.AnvilOutput(new ItemStack(ModBlocks.red_cable_box, 16, i))
               )
               .setTier(2)
               .setOverlay(AnvilRecipes.OverlayType.CONSTRUCTION)
         );
         constructionRecipes.add(
            new AnvilRecipes.AnvilConstructionRecipe(
                  new RecipesCommon.ComparableStack(ModBlocks.red_cable_box, 16, i),
                  new AnvilRecipes.AnvilOutput[]{
                     new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.ingot_red_copper, 1)),
                     new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.plate_polymer))
                  }
               )
               .setTier(2)
         );
      }
   }

   public static void registerConstructionStamps() {
      constructionRecipes.add(
         new AnvilRecipes.AnvilConstructionRecipe(
               new RecipesCommon.ComparableStack(ModItems.stamp_stone_flat, 1), new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.stamp_stone_plate))
            )
            .setTier(1)
      );
      constructionRecipes.add(
         new AnvilRecipes.AnvilConstructionRecipe(
               new RecipesCommon.ComparableStack(ModItems.stamp_stone_flat, 1), new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.stamp_stone_wire))
            )
            .setTier(1)
      );
      constructionRecipes.add(
         new AnvilRecipes.AnvilConstructionRecipe(
               new RecipesCommon.ComparableStack(ModItems.stamp_stone_flat, 1), new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.stamp_stone_circuit))
            )
            .setTier(1)
      );
      constructionRecipes.add(
         new AnvilRecipes.AnvilConstructionRecipe(
               new RecipesCommon.ComparableStack(ModItems.stamp_iron_flat, 1), new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.stamp_iron_plate))
            )
            .setTier(1)
      );
      constructionRecipes.add(
         new AnvilRecipes.AnvilConstructionRecipe(
               new RecipesCommon.ComparableStack(ModItems.stamp_iron_flat, 1), new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.stamp_iron_wire))
            )
            .setTier(1)
      );
      constructionRecipes.add(
         new AnvilRecipes.AnvilConstructionRecipe(
               new RecipesCommon.ComparableStack(ModItems.stamp_iron_flat, 1), new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.stamp_iron_circuit))
            )
            .setTier(1)
      );
      constructionRecipes.add(
         new AnvilRecipes.AnvilConstructionRecipe(
               new RecipesCommon.ComparableStack(ModItems.stamp_steel_flat, 1), new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.stamp_steel_plate))
            )
            .setTier(2)
      );
      constructionRecipes.add(
         new AnvilRecipes.AnvilConstructionRecipe(
               new RecipesCommon.ComparableStack(ModItems.stamp_steel_flat, 1), new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.stamp_steel_wire))
            )
            .setTier(2)
      );
      constructionRecipes.add(
         new AnvilRecipes.AnvilConstructionRecipe(
               new RecipesCommon.ComparableStack(ModItems.stamp_steel_flat, 1), new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.stamp_steel_circuit))
            )
            .setTier(2)
      );
      constructionRecipes.add(
         new AnvilRecipes.AnvilConstructionRecipe(
               new RecipesCommon.ComparableStack(ModItems.stamp_titanium_flat, 1), new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.stamp_titanium_plate))
            )
            .setTier(2)
      );
      constructionRecipes.add(
         new AnvilRecipes.AnvilConstructionRecipe(
               new RecipesCommon.ComparableStack(ModItems.stamp_titanium_flat, 1), new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.stamp_titanium_wire))
            )
            .setTier(2)
      );
      constructionRecipes.add(
         new AnvilRecipes.AnvilConstructionRecipe(
               new RecipesCommon.ComparableStack(ModItems.stamp_titanium_flat, 1), new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.stamp_titanium_circuit))
            )
            .setTier(2)
      );
      constructionRecipes.add(
         new AnvilRecipes.AnvilConstructionRecipe(
               new RecipesCommon.ComparableStack(ModItems.stamp_obsidian_flat, 1), new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.stamp_obsidian_plate))
            )
            .setTier(2)
      );
      constructionRecipes.add(
         new AnvilRecipes.AnvilConstructionRecipe(
               new RecipesCommon.ComparableStack(ModItems.stamp_obsidian_flat, 1), new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.stamp_obsidian_wire))
            )
            .setTier(2)
      );
      constructionRecipes.add(
         new AnvilRecipes.AnvilConstructionRecipe(
               new RecipesCommon.ComparableStack(ModItems.stamp_obsidian_flat, 1), new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.stamp_obsidian_circuit))
            )
            .setTier(2)
      );
      constructionRecipes.add(
         new AnvilRecipes.AnvilConstructionRecipe(
               new RecipesCommon.ComparableStack(ModItems.stamp_desh_flat, 1), new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.stamp_desh_plate))
            )
            .setTier(3)
      );
      constructionRecipes.add(
         new AnvilRecipes.AnvilConstructionRecipe(
               new RecipesCommon.ComparableStack(ModItems.stamp_desh_flat, 1), new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.stamp_desh_wire))
            )
            .setTier(3)
      );
      constructionRecipes.add(
         new AnvilRecipes.AnvilConstructionRecipe(
               new RecipesCommon.ComparableStack(ModItems.stamp_desh_flat, 1), new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.stamp_desh_circuit))
            )
            .setTier(3)
      );
   }

   public static void registerConstructionAmmo() {
      constructionRecipes.add(
         new AnvilRecipes.AnvilConstructionRecipe(
               new RecipesCommon.AStack[]{
                  new RecipesCommon.ComparableStack(ModItems.stamp_iron_flat), new RecipesCommon.OreDictStack(OreDictManager.GUNMETAL.ingot(), 2)
               },
               new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.stamp_9))
            )
            .setTier(2)
      );
      constructionRecipes.add(
         new AnvilRecipes.AnvilConstructionRecipe(
               new RecipesCommon.AStack[]{
                  new RecipesCommon.ComparableStack(ModItems.stamp_iron_flat), new RecipesCommon.OreDictStack(OreDictManager.GUNMETAL.ingot(), 2)
               },
               new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.stamp_50))
            )
            .setTier(2)
      );
      constructionRecipes.add(
         new AnvilRecipes.AnvilConstructionRecipe(
               new RecipesCommon.AStack[]{
                  new RecipesCommon.ComparableStack(ModItems.stamp_desh_flat), new RecipesCommon.OreDictStack(OreDictManager.WEAPONSTEEL.ingot(), 4)
               },
               new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.stamp_desh_9))
            )
            .setTier(4)
      );
      constructionRecipes.add(
         new AnvilRecipes.AnvilConstructionRecipe(
               new RecipesCommon.AStack[]{
                  new RecipesCommon.ComparableStack(ModItems.stamp_desh_flat), new RecipesCommon.OreDictStack(OreDictManager.WEAPONSTEEL.ingot(), 4)
               },
               new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.stamp_desh_50))
            )
            .setTier(4)
      );
      constructionRecipes.add(
         new AnvilRecipes.AnvilConstructionRecipe(
               new RecipesCommon.AStack[]{
                  new RecipesCommon.ComparableStack(ModItems.mold_base), new RecipesCommon.OreDictStack(OreDictManager.IRON.ingot(), 2)
               },
               new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.mold, 1, 16))
            )
            .setTier(1)
      );
      constructionRecipes.add(
         new AnvilRecipes.AnvilConstructionRecipe(
               new RecipesCommon.AStack[]{
                  new RecipesCommon.ComparableStack(ModItems.mold_base), new RecipesCommon.OreDictStack(OreDictManager.IRON.ingot(), 2)
               },
               new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.mold, 1, 17))
            )
            .setTier(1)
      );
      constructionRecipes.add(
         new AnvilRecipes.AnvilConstructionRecipe(
               new RecipesCommon.AStack[]{
                  new RecipesCommon.ComparableStack(ModItems.mold_base), new RecipesCommon.OreDictStack(OreDictManager.STEEL.ingot(), 4)
               },
               new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.mold, 1, 22))
            )
            .setTier(2)
      );
      constructionRecipes.add(
         new AnvilRecipes.AnvilConstructionRecipe(
               new RecipesCommon.AStack[]{
                  new RecipesCommon.ComparableStack(ModItems.mold_base), new RecipesCommon.OreDictStack(OreDictManager.STEEL.ingot(), 4)
               },
               new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.mold, 1, 23))
            )
            .setTier(2)
      );
      constructionRecipes.add(
         new AnvilRecipes.AnvilConstructionRecipe(
               new RecipesCommon.AStack[]{
                  new RecipesCommon.ComparableStack(ModItems.mold_base), new RecipesCommon.OreDictStack(OreDictManager.STEEL.ingot(), 4)
               },
               new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.mold, 1, 24))
            )
            .setTier(2)
      );
      constructionRecipes.add(
         new AnvilRecipes.AnvilConstructionRecipe(
               new RecipesCommon.AStack[]{
                  new RecipesCommon.ComparableStack(ModItems.mold_base), new RecipesCommon.OreDictStack(OreDictManager.STEEL.ingot(), 4)
               },
               new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.mold, 1, 25))
            )
            .setTier(2)
      );
      constructionRecipes.add(
         new AnvilRecipes.AnvilConstructionRecipe(
               new RecipesCommon.AStack[]{
                  new RecipesCommon.ComparableStack(ModItems.mold_base), new RecipesCommon.OreDictStack(OreDictManager.STEEL.ingot(), 4)
               },
               new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.mold, 1, 26))
            )
            .setTier(2)
      );
      constructionRecipes.add(
         new AnvilRecipes.AnvilConstructionRecipe(
               new RecipesCommon.AStack[]{
                  new RecipesCommon.ComparableStack(ModItems.mold_base), new RecipesCommon.OreDictStack(OreDictManager.STEEL.ingot(), 4)
               },
               new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.mold, 1, 27))
            )
            .setTier(2)
      );
      constructionRecipes.add(
         new AnvilRecipes.AnvilConstructionRecipe(
               new RecipesCommon.AStack[]{
                  new RecipesCommon.ComparableStack(ModItems.mold_base), new RecipesCommon.OreDictStack(OreDictManager.STEEL.ingot(), 4)
               },
               new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.mold, 1, 28))
            )
            .setTier(2)
      );
   }

   public static void registerConstructionSirens() {
      for (int i = 1; i < 21; i++) {
         constructionRecipes.add(
            new AnvilRecipes.AnvilConstructionRecipe(
                  new RecipesCommon.AStack[]{
                     new RecipesCommon.OreDictStack(OreDictManager.STEEL.plate()), new RecipesCommon.ComparableStack(ModItems.plate_polymer)
                  },
                  new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.siren_track, 1, i))
               )
               .setTier(2)
               .setOverlay(AnvilRecipes.OverlayType.CONSTRUCTION)
         );
      }
   }

   public static void registerConstructionUpgrades() {
   }

   public static void registerConstructionRecycling() {
      constructionRecipes.add(
         new AnvilRecipes.AnvilConstructionRecipe(
               new RecipesCommon.ComparableStack(OreDictManager.DictFrame.fromOne(ModItems.chunk_ore, ItemEnums.EnumChunkType.RARE)),
               new AnvilRecipes.AnvilOutput[]{
                  new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.fragment_boron)),
                  new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.fragment_boron), 0.5F),
                  new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.fragment_lanthanium), 0.1F),
                  new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.fragment_cobalt)),
                  new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.fragment_cobalt), 0.5F),
                  new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.fragment_cerium), 0.1F),
                  new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.fragment_neodymium), 0.5F),
                  new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.fragment_niobium), 0.5F)
               }
            )
            .setTier(2)
      );
      constructionRecipes.add(
         new AnvilRecipes.AnvilConstructionRecipe(
               new RecipesCommon.ComparableStack(ModBlocks.deco_titanium, 4),
               new AnvilRecipes.AnvilOutput[]{new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.ingot_titanium, 1))}
            )
            .setTier(1)
      );
      constructionRecipes.add(
         new AnvilRecipes.AnvilConstructionRecipe(
               new RecipesCommon.ComparableStack(ModBlocks.deco_red_copper, 4),
               new AnvilRecipes.AnvilOutput[]{new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.ingot_red_copper, 1))}
            )
            .setTier(1)
      );
      constructionRecipes.add(
         new AnvilRecipes.AnvilConstructionRecipe(
               new RecipesCommon.ComparableStack(ModBlocks.deco_tungsten, 4),
               new AnvilRecipes.AnvilOutput[]{new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.ingot_tungsten, 1))}
            )
            .setTier(1)
      );
      constructionRecipes.add(
         new AnvilRecipes.AnvilConstructionRecipe(
               new RecipesCommon.ComparableStack(ModBlocks.deco_aluminium, 4),
               new AnvilRecipes.AnvilOutput[]{new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.ingot_aluminium, 1))}
            )
            .setTier(1)
      );
      constructionRecipes.add(
         new AnvilRecipes.AnvilConstructionRecipe(
               new RecipesCommon.ComparableStack(ModBlocks.deco_steel, 4),
               new AnvilRecipes.AnvilOutput[]{new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.ingot_steel, 1))}
            )
            .setTier(1)
      );
      constructionRecipes.add(
         new AnvilRecipes.AnvilConstructionRecipe(
               new RecipesCommon.ComparableStack(ModBlocks.deco_rusty_steel, 8),
               new AnvilRecipes.AnvilOutput[]{new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.ingot_steel, 1))}
            )
            .setTier(1)
      );
      constructionRecipes.add(
         new AnvilRecipes.AnvilConstructionRecipe(
               new RecipesCommon.ComparableStack(ModBlocks.deco_lead, 4),
               new AnvilRecipes.AnvilOutput[]{new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.ingot_lead, 1))}
            )
            .setTier(1)
      );
      constructionRecipes.add(
         new AnvilRecipes.AnvilConstructionRecipe(
               new RecipesCommon.ComparableStack(ModBlocks.deco_beryllium, 4),
               new AnvilRecipes.AnvilOutput[]{new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.ingot_beryllium, 1))}
            )
            .setTier(1)
      );
      constructionRecipes.add(
         new AnvilRecipes.AnvilConstructionRecipe(
               new RecipesCommon.ComparableStack(ModBlocks.deco_asbestos, 4),
               new AnvilRecipes.AnvilOutput[]{new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.ingot_asbestos, 1))}
            )
            .setTier(1)
      );
      constructionRecipes.add(
         new AnvilRecipes.AnvilConstructionRecipe(
               new RecipesCommon.ComparableStack(ModBlocks.platemetal, 4, 0),
               new AnvilRecipes.AnvilOutput[]{new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.plate_iron, 1))}
            )
            .setTier(1)
      );
      constructionRecipes.add(
         new AnvilRecipes.AnvilConstructionRecipe(
               new RecipesCommon.ComparableStack(ModBlocks.heater_firebox),
               new AnvilRecipes.AnvilOutput[]{
                  new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.plate_steel, 8)), new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.ingot_copper, 6))
               }
            )
            .setTier(2)
      );
      constructionRecipes.add(
         new AnvilRecipes.AnvilConstructionRecipe(
               new RecipesCommon.ComparableStack(ModBlocks.heater_oven),
               new AnvilRecipes.AnvilOutput[]{
                  new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.ingot_firebrick, 16)),
                  new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.ingot_copper, 8))
               }
            )
            .setTier(2)
      );
      constructionRecipes.add(
         new AnvilRecipes.AnvilConstructionRecipe(
               new RecipesCommon.ComparableStack(ModBlocks.machine_stirling),
               new AnvilRecipes.AnvilOutput[]{
                  new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.plate_steel, 6)),
                  new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.ingot_copper, 8)),
                  new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.coil_copper, 4)),
                  new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.gear_large, 1))
               }
            )
            .setTier(2)
      );
      constructionRecipes.add(
         new AnvilRecipes.AnvilConstructionRecipe(
               new RecipesCommon.ComparableStack(ModBlocks.machine_stirling, 1, 1),
               new AnvilRecipes.AnvilOutput[]{
                  new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.plate_steel, 6)),
                  new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.ingot_copper, 8)),
                  new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.coil_copper, 4))
               }
            )
            .setTier(2)
      );
      constructionRecipes.add(
         new AnvilRecipes.AnvilConstructionRecipe(
               new RecipesCommon.ComparableStack(ModBlocks.machine_stirling_steel),
               new AnvilRecipes.AnvilOutput[]{
                  new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.plate_steel, 16)),
                  new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.ingot_beryllium, 6)),
                  new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.ingot_copper, 4)),
                  new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.coil_gold, 8)),
                  new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.gear_large, 1, 1))
               }
            )
            .setTier(2)
      );
      constructionRecipes.add(
         new AnvilRecipes.AnvilConstructionRecipe(
               new RecipesCommon.ComparableStack(ModItems.gear_large, 1, 1),
               new AnvilRecipes.AnvilOutput[]{
                  new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.plate_steel, 8)), new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.ingot_titanium, 1))
               }
            )
            .setTier(2)
      );
      constructionRecipes.add(
         new AnvilRecipes.AnvilConstructionRecipe(
               new RecipesCommon.ComparableStack(ModItems.gear_large),
               new AnvilRecipes.AnvilOutput[]{
                  new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.plate_iron, 8)), new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.ingot_copper, 1))
               }
            )
            .setTier(2)
      );
      constructionRecipes.add(
         new AnvilRecipes.AnvilConstructionRecipe(
               new RecipesCommon.ComparableStack(ModBlocks.machine_stirling_steel, 1, 1),
               new AnvilRecipes.AnvilOutput[]{
                  new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.plate_steel, 16)),
                  new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.ingot_beryllium, 6)),
                  new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.ingot_copper, 4)),
                  new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.coil_gold, 8))
               }
            )
            .setTier(2)
      );
      constructionRecipes.add(
         new AnvilRecipes.AnvilConstructionRecipe(
               new RecipesCommon.ComparableStack(ModBlocks.machine_bat9000, 1),
               new AnvilRecipes.AnvilOutput[]{
                  new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.plate_welded, 4, Mats.MAT_TCALLOY.id)),
                  new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.plate_steel, 16))
               }
            )
            .setTier(3)
      );
      constructionRecipes.add(
         new AnvilRecipes.AnvilConstructionRecipe(
               new RecipesCommon.ComparableStack(ModBlocks.deco_computer),
               new AnvilRecipes.AnvilOutput[]{
                  new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.crt_display, 1)),
                  new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.scrap, 3)),
                  new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.wire_fine, 4, Mats.MAT_COPPER.id)),
                  new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.circuit, 2, ItemCircuit.EnumCircuitType.PCB.ordinal())),
                  new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.circuit, 1, ItemCircuit.EnumCircuitType.VACUUM_TUBE.ordinal()), 0.5F),
                  new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.circuit, 1, ItemCircuit.EnumCircuitType.CAPACITOR.ordinal()), 0.75F),
                  new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.circuit, 1, ItemCircuit.EnumCircuitType.CAPACITOR.ordinal()), 0.5F),
                  new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.circuit, 1, ItemCircuit.EnumCircuitType.ANALOG.ordinal()), 0.1F)
               }
            )
            .setTier(2)
      );
      constructionRecipes.add(
         new AnvilRecipes.AnvilConstructionRecipe(
               new RecipesCommon.ComparableStack(ModBlocks.deco_crt, 1, 32767),
               new AnvilRecipes.AnvilOutput[]{
                  new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.crt_display, 1)),
                  new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.scrap, 2)),
                  new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.wire_fine, 2, Mats.MAT_COPPER.id)),
                  new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.wire_fine, 2, Mats.MAT_GOLD.id), 0.25F),
                  new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.circuit, 1, ItemCircuit.EnumCircuitType.VACUUM_TUBE.ordinal()), 0.25F)
               }
            )
            .setTier(2)
      );
      constructionRecipes.add(
         new AnvilRecipes.AnvilConstructionRecipe(
               new RecipesCommon.ComparableStack(ModBlocks.deco_toaster, 1, 0),
               new AnvilRecipes.AnvilOutput[]{
                  new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.plate_iron, 3)),
                  new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.scrap, 1)),
                  new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.coil_tungsten, 1)),
                  new AnvilRecipes.AnvilOutput(new ItemStack(Items.bread, 1), 0.5F),
                  new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.fusion_core, 1), 0.01F)
               }
            )
            .setTier(2)
      );
      constructionRecipes.add(
         new AnvilRecipes.AnvilConstructionRecipe(
               new RecipesCommon.ComparableStack(ModBlocks.deco_toaster, 1, 1),
               new AnvilRecipes.AnvilOutput[]{
                  new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.plate_steel, 3)),
                  new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.scrap, 1)),
                  new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.coil_tungsten, 2)),
                  new AnvilRecipes.AnvilOutput(new ItemStack(Items.bread, 1), 0.5F),
                  new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.battery_sc, 1, ItemBatterySC.EnumBatterySC.RA226.ordinal()), 0.1F),
                  new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.fusion_core, 1), 0.05F)
               }
            )
            .setTier(2)
      );
      constructionRecipes.add(
         new AnvilRecipes.AnvilConstructionRecipe(
               new RecipesCommon.ComparableStack(ModBlocks.deco_toaster, 1, 2),
               new AnvilRecipes.AnvilOutput[]{
                  new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.powder_sawdust, 4)),
                  new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.scrap, 1)),
                  new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.coil_tungsten, 4)),
                  new AnvilRecipes.AnvilOutput(new ItemStack(Items.bread, 1), 0.5F),
                  new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.fusion_core, 1), 0.5F),
                  new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.fusion_core, 1), 0.5F),
                  new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.gem_alexandrite, 1), 0.25F),
                  new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.flame_pony, 1), 0.01F)
               }
            )
            .setTier(2)
      );
      constructionRecipes.add(
         new AnvilRecipes.AnvilConstructionRecipe(
               new RecipesCommon.ComparableStack(ModBlocks.radiorec),
               new AnvilRecipes.AnvilOutput[]{
                  new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.plate_steel, 4)),
                  new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.wire_fine, 1, Mats.MAT_COPPER.id)),
                  new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.circuit, 1, ItemCircuit.EnumCircuitType.VACUUM_TUBE.ordinal()), 0.5F),
                  new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.ingot_polymer, 1), 0.25F)
               }
            )
            .setTier(2)
      );
      constructionRecipes.add(
         new AnvilRecipes.AnvilConstructionRecipe(
               new RecipesCommon.ComparableStack(ModBlocks.tape_recorder),
               new AnvilRecipes.AnvilOutput[]{
                  new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.ingot_steel, 1)),
                  new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.ingot_tungsten, 1), 0.25F)
               }
            )
            .setTier(2)
      );
      constructionRecipes.add(
         new AnvilRecipes.AnvilConstructionRecipe(
               new RecipesCommon.ComparableStack(ModBlocks.pole_top),
               new AnvilRecipes.AnvilOutput[]{
                  new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.ingot_tungsten, 3)),
                  new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.ingot_red_copper, 1)),
                  new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.ingot_beryllium, 2)),
                  new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.ingot_beryllium, 1), 0.5F)
               }
            )
            .setTier(2)
      );
      constructionRecipes.add(
         new AnvilRecipes.AnvilConstructionRecipe(
               new RecipesCommon.ComparableStack(ModBlocks.pole_satellite_receiver),
               new AnvilRecipes.AnvilOutput[]{
                  new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.ingot_steel, 3)),
                  new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.ingot_steel, 2), 0.5F),
                  new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.circuit, 1, ItemCircuit.EnumCircuitType.VACUUM_TUBE.ordinal()), 0.5F),
                  new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.wire_fine, 1, Mats.MAT_MINGRADE.id))
               }
            )
            .setTier(2)
      );
      constructionRecipes.add(
         new AnvilRecipes.AnvilConstructionRecipe(
               new RecipesCommon.ComparableStack(ModBlocks.filing_cabinet),
               new AnvilRecipes.AnvilOutput[]{
                  new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.plate_steel, 2)),
                  new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.plate_steel, 2), 0.5F),
                  new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.plate_polymer, 2), 0.25F),
                  new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.scrap, 1))
               }
            )
            .setTier(1)
      );
      constructionRecipes.add(
         new AnvilRecipes.AnvilConstructionRecipe(
               new RecipesCommon.ComparableStack(ModItems.billet_ra226be, 3),
               new AnvilRecipes.AnvilOutput[]{new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.pile_rod, 1, ItemPileRodMK2.EnumPileRod.RA226BE.ordinal()))}
            )
            .setTier(2)
      );
      constructionRecipes.add(
         new AnvilRecipes.AnvilConstructionRecipe(
               new RecipesCommon.ComparableStack(ModItems.billet_po210be, 3),
               new AnvilRecipes.AnvilOutput[]{new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.pile_rod, 1, ItemPileRodMK2.EnumPileRod.PO210BE.ordinal()))}
            )
            .setTier(2)
      );
      constructionRecipes.add(
         new AnvilRecipes.AnvilConstructionRecipe(
               new RecipesCommon.OreDictStack(OreDictManager.ZR.billet(), 3),
               new AnvilRecipes.AnvilOutput[]{new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.pile_rod, 1, ItemPileRodMK2.EnumPileRod.ZR.ordinal()))}
            )
            .setTier(2)
      );
      constructionRecipes.add(
         new AnvilRecipes.AnvilConstructionRecipe(
               new RecipesCommon.OreDictStack(OreDictManager.U.billet(), 3),
               new AnvilRecipes.AnvilOutput[]{new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.pile_rod, 1, ItemPileRodMK2.EnumPileRod.NU.ordinal()))}
            )
            .setTier(2)
      );
      constructionRecipes.add(
         new AnvilRecipes.AnvilConstructionRecipe(
               new RecipesCommon.ComparableStack(ModBlocks.rbmk_moderator),
               new AnvilRecipes.AnvilOutput[]{
                  new AnvilRecipes.AnvilOutput(new ItemStack(ModBlocks.rbmk_blank, 1)),
                  new AnvilRecipes.AnvilOutput(new ItemStack(ModBlocks.block_graphite, 4))
               }
            )
            .setTier(4)
      );
      constructionRecipes.add(
         new AnvilRecipes.AnvilConstructionRecipe(
               new RecipesCommon.ComparableStack(ModBlocks.rbmk_absorber),
               new AnvilRecipes.AnvilOutput[]{
                  new AnvilRecipes.AnvilOutput(new ItemStack(ModBlocks.rbmk_blank, 1)), new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.ingot_boron, 8))
               }
            )
            .setTier(4)
      );
      constructionRecipes.add(
         new AnvilRecipes.AnvilConstructionRecipe(
               new RecipesCommon.ComparableStack(ModBlocks.rbmk_reflector),
               new AnvilRecipes.AnvilOutput[]{
                  new AnvilRecipes.AnvilOutput(new ItemStack(ModBlocks.rbmk_blank, 1)),
                  new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.neutron_reflector, 8))
               }
            )
            .setTier(4)
      );
      constructionRecipes.add(
         new AnvilRecipes.AnvilConstructionRecipe(
               new RecipesCommon.ComparableStack(ModBlocks.rbmk_control),
               new AnvilRecipes.AnvilOutput[]{
                  new AnvilRecipes.AnvilOutput(new ItemStack(ModBlocks.rbmk_absorber, 1)),
                  new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.ingot_graphite, 2)),
                  new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.motor, 2))
               }
            )
            .setTier(4)
      );
      constructionRecipes.add(
         new AnvilRecipes.AnvilConstructionRecipe(
               new RecipesCommon.ComparableStack(ModBlocks.rbmk_control_mod),
               new AnvilRecipes.AnvilOutput[]{
                  new AnvilRecipes.AnvilOutput(new ItemStack(ModBlocks.rbmk_control, 1)),
                  new AnvilRecipes.AnvilOutput(new ItemStack(ModBlocks.block_graphite, 4)),
                  new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.nugget_bismuth, 4))
               }
            )
            .setTier(4)
      );
      constructionRecipes.add(
         new AnvilRecipes.AnvilConstructionRecipe(
               new RecipesCommon.ComparableStack(ModBlocks.rbmk_control_auto),
               new AnvilRecipes.AnvilOutput[]{
                  new AnvilRecipes.AnvilOutput(new ItemStack(ModBlocks.rbmk_control, 1)),
                  new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.circuit, 1, ItemCircuit.EnumCircuitType.ADVANCED.ordinal())),
                  new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.crt_display, 1))
               }
            )
            .setTier(4)
      );
      constructionRecipes.add(
         new AnvilRecipes.AnvilConstructionRecipe(
               new RecipesCommon.ComparableStack(ModBlocks.rbmk_rod_reasim),
               new AnvilRecipes.AnvilOutput[]{
                  new AnvilRecipes.AnvilOutput(new ItemStack(ModBlocks.rbmk_blank, 1)),
                  new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.ingot_zirconium, 4)),
                  new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.shell, 2, Mats.MAT_STEEL.id))
               }
            )
            .setTier(4)
      );
      constructionRecipes.add(
         new AnvilRecipes.AnvilConstructionRecipe(
               new RecipesCommon.ComparableStack(ModBlocks.rbmk_rod_reasim_mod),
               new AnvilRecipes.AnvilOutput[]{
                  new AnvilRecipes.AnvilOutput(new ItemStack(ModBlocks.rbmk_rod_reasim, 1)),
                  new AnvilRecipes.AnvilOutput(new ItemStack(ModBlocks.block_graphite, 4)),
                  new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.ingot_tcalloy, 4))
               }
            )
            .setTier(4)
      );
      constructionRecipes.add(
         new AnvilRecipes.AnvilConstructionRecipe(
               new RecipesCommon.ComparableStack(ModBlocks.rbmk_outgasser),
               new AnvilRecipes.AnvilOutput[]{
                  new AnvilRecipes.AnvilOutput(new ItemStack(ModBlocks.rbmk_blank, 1)),
                  new AnvilRecipes.AnvilOutput(new ItemStack(ModBlocks.steel_grate, 6)),
                  new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.tank_steel, 1)),
                  new AnvilRecipes.AnvilOutput(new ItemStack(Blocks.hopper, 1))
               }
            )
            .setTier(4)
      );
      constructionRecipes.add(
         new AnvilRecipes.AnvilConstructionRecipe(
               new RecipesCommon.ComparableStack(ModBlocks.rbmk_storage),
               new AnvilRecipes.AnvilOutput[]{
                  new AnvilRecipes.AnvilOutput(new ItemStack(ModBlocks.rbmk_blank, 1)), new AnvilRecipes.AnvilOutput(new ItemStack(ModBlocks.crate_steel, 2))
               }
            )
            .setTier(4)
      );
      if (!GeneralConfig.enable528) {
         constructionRecipes.add(
            new AnvilRecipes.AnvilConstructionRecipe(
                  new RecipesCommon.ComparableStack(ModBlocks.rbmk_rod),
                  new AnvilRecipes.AnvilOutput[]{
                     new AnvilRecipes.AnvilOutput(new ItemStack(ModBlocks.rbmk_blank, 1)),
                     new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.shell, 2, Mats.MAT_STEEL.id))
                  }
               )
               .setTier(4)
         );
         constructionRecipes.add(
            new AnvilRecipes.AnvilConstructionRecipe(
                  new RecipesCommon.ComparableStack(ModBlocks.rbmk_rod_mod),
                  new AnvilRecipes.AnvilOutput[]{
                     new AnvilRecipes.AnvilOutput(new ItemStack(ModBlocks.rbmk_rod, 1)),
                     new AnvilRecipes.AnvilOutput(new ItemStack(ModBlocks.block_graphite, 4)),
                     new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.nugget_bismuth, 4))
                  }
               )
               .setTier(4)
         );
         constructionRecipes.add(
            new AnvilRecipes.AnvilConstructionRecipe(
                  new RecipesCommon.ComparableStack(ModBlocks.rbmk_boiler),
                  new AnvilRecipes.AnvilOutput[]{
                     new AnvilRecipes.AnvilOutput(new ItemStack(ModBlocks.rbmk_blank, 1)),
                     new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.pipe, 6, Mats.MAT_COPPER.id)),
                     new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.shell, 2, Mats.MAT_COPPER.id))
                  }
               )
               .setTier(4)
         );
         constructionRecipes.add(
            new AnvilRecipes.AnvilConstructionRecipe(
                  new RecipesCommon.ComparableStack(ModBlocks.rbmk_cooler),
                  new AnvilRecipes.AnvilOutput[]{
                     new AnvilRecipes.AnvilOutput(new ItemStack(ModBlocks.rbmk_blank, 1)),
                     new AnvilRecipes.AnvilOutput(new ItemStack(ModBlocks.steel_grate, 4)),
                     new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.plate_polymer, 4))
                  }
               )
               .setTier(4)
         );
         constructionRecipes.add(
            new AnvilRecipes.AnvilConstructionRecipe(
                  new RecipesCommon.ComparableStack(ModBlocks.reactor_research),
                  new AnvilRecipes.AnvilOutput[]{
                     new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.ingot_steel, 8)),
                     new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.ingot_tcalloy, 4)),
                     new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.motor_desh, 2)),
                     new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.ingot_boron, 5)),
                     new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.plate_lead, 8)),
                     new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.crt_display, 3)),
                     new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.circuit, 1, ItemCircuit.EnumCircuitType.BASIC.ordinal())),
                     new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.circuit, 1, ItemCircuit.EnumCircuitType.BASIC.ordinal()), 0.5F)
                  }
               )
               .setTier(4)
         );
      }

      constructionRecipes.add(
         new AnvilRecipes.AnvilConstructionRecipe(
               new RecipesCommon.ComparableStack(ModBlocks.yellow_barrel),
               new AnvilRecipes.AnvilOutput[]{
                  new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.tank_steel, 1)),
                  new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.plate_lead, 2)),
                  new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.nuclear_waste, 10))
               }
            )
            .setTier(3)
      );
      constructionRecipes.add(
         new AnvilRecipes.AnvilConstructionRecipe(
               new RecipesCommon.ComparableStack(ModBlocks.vitrified_barrel),
               new AnvilRecipes.AnvilOutput[]{
                  new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.tank_steel, 1)),
                  new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.plate_lead, 2)),
                  new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.nuclear_waste_vitrified, 10))
               }
            )
            .setTier(3)
      );
      constructionRecipes.add(
         new AnvilRecipes.AnvilConstructionRecipe(
               new RecipesCommon.ComparableStack(ModItems.egg_glyphid),
               new AnvilRecipes.AnvilOutput[]{
                  new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.glyphid_meat, 2)),
                  new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.glyphid_meat, 1), 0.5F),
                  new AnvilRecipes.AnvilOutput(new ItemStack(Items.bone, 1), 0.75F),
                  new AnvilRecipes.AnvilOutput(new ItemStack(Items.experience_bottle, 1), 0.5F)
               }
            )
            .setTier(1)
      );
      constructionRecipes.add(
         new AnvilRecipes.AnvilConstructionRecipe(
               new RecipesCommon.ComparableStack(ModBlocks.fusion_heater),
               new AnvilRecipes.AnvilOutput[]{
                  new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.pipe, 4, Mats.MAT_STEEL.id)),
                  new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.pipe, 2, Mats.MAT_COPPER.id)),
                  new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.circuit, 1, ItemCircuit.EnumCircuitType.ANALOG.ordinal()), 0.5F)
               }
            )
            .setTier(1)
      );
      constructionRecipes.add(
         new AnvilRecipes.AnvilConstructionRecipe(
               new RecipesCommon.ComparableStack(ModBlocks.fusion_hatch),
               new AnvilRecipes.AnvilOutput[]{
                  new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.pipe, 4, Mats.MAT_STEEL.id)),
                  new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.pipe, 4, Mats.MAT_COPPER.id)),
                  new AnvilRecipes.AnvilOutput(new ItemStack(ModItems.circuit, 1, ItemCircuit.EnumCircuitType.ANALOG.ordinal()), 0.75F)
               }
            )
            .setTier(1)
      );
   }

   public static List<AnvilSmithingRecipe> getSmithing() {
      return smithingRecipes;
   }

   public static List<AnvilRecipes.AnvilConstructionRecipe> getConstruction() {
      return constructionRecipes;
   }

   @Override
   public void readRecipe(JsonElement recipe) {
      JsonObject obj = (JsonObject)recipe;
      RecipesCommon.AStack[] inputs = readAStackArray(obj.get("inputs").getAsJsonArray());
      Tuple.Pair<ItemStack, Float>[] outputs = readItemStackArrayChance(obj.get("outputs").getAsJsonArray());
      int tierLower = obj.get("tierLower").getAsInt();
      int tierUpper = obj.has("tierUpper") ? obj.get("tierUpper").getAsInt() : -1;
      AnvilRecipes.OverlayType overlay = AnvilRecipes.OverlayType.NONE;
      if (obj.has("overlay")) {
         String overlayName = obj.get("overlay").getAsString();
         overlay = AnvilRecipes.OverlayType.valueOf(overlayName);
         if (overlay == null) {
            overlay = AnvilRecipes.OverlayType.NONE;
         }
      }

      constructionRecipes.add(new AnvilRecipes.AnvilConstructionRecipe(inputs, outputs).setTierRange(tierLower, tierUpper).setOverlay(overlay));
   }

   @Override
   public void writeRecipe(Object recipe, JsonWriter writer) throws IOException {
      AnvilRecipes.AnvilConstructionRecipe rec = (AnvilRecipes.AnvilConstructionRecipe)recipe;
      writer.name("inputs").beginArray();

      for (RecipesCommon.AStack stack : rec.input) {
         writeAStack(stack, writer);
      }

      writer.endArray();
      writer.name("outputs").beginArray();

      for (AnvilRecipes.AnvilOutput stack : rec.output) {
         writeItemStackChance(new Tuple.Pair<>(stack.stack, stack.chance), writer);
      }

      writer.endArray();
      writer.name("tierLower").value(rec.tierLower);
      writer.name("tierUpper").value(rec.tierUpper);
      writer.name("overlay").value(rec.overlay.name());
   }

   public static class AnvilConstructionRecipe {
      public List<RecipesCommon.AStack> input = new ArrayList<>();
      public List<AnvilRecipes.AnvilOutput> output = new ArrayList<>();
      public int tierLower = 0;
      public int tierUpper = -1;
      AnvilRecipes.OverlayType overlay = AnvilRecipes.OverlayType.NONE;

      public AnvilConstructionRecipe(RecipesCommon.AStack input, AnvilRecipes.AnvilOutput output) {
         this.input.add(input);
         this.output.add(output);
         this.setOverlay(AnvilRecipes.OverlayType.SMITHING);
      }

      public AnvilConstructionRecipe(RecipesCommon.AStack[] input, AnvilRecipes.AnvilOutput output) {
         for (RecipesCommon.AStack stack : input) {
            this.input.add(stack);
         }

         this.output.add(output);
         this.setOverlay(AnvilRecipes.OverlayType.CONSTRUCTION);
      }

      public AnvilConstructionRecipe(RecipesCommon.AStack input, AnvilRecipes.AnvilOutput[] output) {
         this.input.add(input);

         for (AnvilRecipes.AnvilOutput out : output) {
            this.output.add(out);
         }

         this.setOverlay(AnvilRecipes.OverlayType.RECYCLING);
      }

      public AnvilConstructionRecipe(RecipesCommon.AStack[] input, AnvilRecipes.AnvilOutput[] output) {
         for (RecipesCommon.AStack stack : input) {
            this.input.add(stack);
         }

         for (AnvilRecipes.AnvilOutput out : output) {
            this.output.add(out);
         }

         this.setOverlay(AnvilRecipes.OverlayType.NONE);
      }

      public AnvilConstructionRecipe(RecipesCommon.AStack[] input, Tuple.Pair<ItemStack, Float>[] output) {
         for (RecipesCommon.AStack stack : input) {
            this.input.add(stack);
         }

         for (Tuple.Pair<ItemStack, Float> out : output) {
            this.output.add(new AnvilRecipes.AnvilOutput(out.getKey(), out.getValue()));
         }

         this.setOverlay(AnvilRecipes.OverlayType.NONE);
      }

      public AnvilRecipes.AnvilConstructionRecipe setTier(int tier) {
         this.tierLower = tier;
         if (GeneralConfig.enableLBSM && GeneralConfig.enableLBSMUnlockAnvil) {
            this.tierLower = 1;
         }

         return this;
      }

      public AnvilRecipes.AnvilConstructionRecipe setTierRange(int lower, int upper) {
         this.tierLower = lower;
         this.tierUpper = upper;
         if (GeneralConfig.enableLBSM && GeneralConfig.enableLBSMUnlockAnvil) {
            this.tierLower = this.tierUpper = 1;
         }

         return this;
      }

      public boolean isTierValid(int tier) {
         return this.tierUpper == -1 ? tier >= this.tierLower : tier >= this.tierLower && tier <= this.tierUpper;
      }

      public AnvilRecipes.AnvilConstructionRecipe setOverlay(AnvilRecipes.OverlayType overlay) {
         this.overlay = overlay;
         return this;
      }

      public AnvilRecipes.OverlayType getOverlay() {
         return this.overlay;
      }

      public ItemStack getDisplay() {
         switch (this.overlay) {
            case NONE:
               return this.output.get(0).stack.copy();
            case CONSTRUCTION:
               return this.output.get(0).stack.copy();
            case SMITHING:
               return this.output.get(0).stack.copy();
            case RECYCLING:
               for (RecipesCommon.AStack stack : this.input) {
                  if (stack instanceof RecipesCommon.ComparableStack) {
                     return ((RecipesCommon.ComparableStack)stack).toStack();
                  }
               }

               return this.output.get(0).stack.copy();
            default:
               return new ItemStack(Items.iron_pickaxe);
         }
      }
   }

   public static class AnvilOutput {
      public ItemStack stack;
      public float chance;

      public AnvilOutput(ItemStack stack) {
         this(stack, 1.0F);
      }

      public AnvilOutput(ItemStack stack, float chance) {
         this.stack = stack;
         this.chance = chance;
      }
   }

   public static enum OverlayType {
      NONE,
      CONSTRUCTION,
      RECYCLING,
      SMITHING;
   }
}

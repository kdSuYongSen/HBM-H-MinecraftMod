package com.hbm.main;

import com.hbm.blocks.ModBlocks;
import com.hbm.blocks.BlockEnums.DecoCabinetEnum;
import com.hbm.blocks.BlockEnums.LightstoneType;
import com.hbm.blocks.BlockEnums.PlatemetalType;
import com.hbm.blocks.generic.BlockGenericStairs;
import com.hbm.blocks.generic.BlockMultiSlab;
import com.hbm.blocks.generic.BlockAbsorber.EnumAbsorberTier;
import com.hbm.blocks.generic.BlockConcreteColoredExt.EnumConcreteType;
import com.hbm.blocks.generic.BlockNTMFlower.EnumFlowerType;
import com.hbm.blocks.generic.BlockNTMSand.EnumSandType;
import com.hbm.blocks.generic.BlockPlushie.PlushieType;
import com.hbm.blocks.generic.BlockWoodStructure.EnumWoodStructure;
import com.hbm.config.GeneralConfig;
import com.hbm.crafting.ArmorRecipes;
import com.hbm.crafting.ConsumableRecipes;
import com.hbm.crafting.MineralRecipes;
import com.hbm.crafting.PowderRecipes;
import com.hbm.crafting.RodRecipes;
import com.hbm.crafting.SmeltingRecipes;
import com.hbm.crafting.ToolRecipes;
import com.hbm.crafting.WeaponRecipes;
import com.hbm.crafting.handlers.CargoShellCraftingHandler;
import com.hbm.crafting.handlers.ContainerUpgradeCraftingHandler;
import com.hbm.crafting.handlers.GrenadeCraftingHandler;
import com.hbm.crafting.handlers.MKUCraftingHandler;
import com.hbm.crafting.handlers.RBMKFuelCraftingHandler;
import com.hbm.crafting.handlers.ScrapsCraftingHandler;
import com.hbm.inventory.OreDictManager;
import com.hbm.inventory.OreDictManager.DictFrame;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.material.MaterialShapes;
import com.hbm.inventory.material.Mats;
import com.hbm.inventory.material.NTMMaterial;
import com.hbm.items.ModItems;
import com.hbm.items.ItemEnums.EnumLegendaryType;
import com.hbm.items.ItemEnums.EnumPages;
import com.hbm.items.ItemEnums.EnumPlantType;
import com.hbm.items.ItemGenericPart.EnumPartType;
import com.hbm.items.machine.ItemBattery;
import com.hbm.items.machine.ItemFluidIDMulti;
import com.hbm.items.machine.ItemArcElectrode.EnumElectrodeType;
import com.hbm.items.machine.ItemBatteryPack.EnumBatteryPack;
import com.hbm.items.machine.ItemBatterySC.EnumBatterySC;
import com.hbm.items.machine.ItemCircuit.EnumCircuitType;
import com.hbm.items.special.ItemCircuitStarComponent.CircuitComponentType;
import com.hbm.items.special.ItemHolotapeImage.EnumHoloImage;
import com.hbm.items.special.ItemPlasticScrap.ScrapType;
import com.hbm.items.tool.ItemConveyorWand.ConveyorType;
import com.hbm.items.tool.ItemDrone.EnumDroneType;
import com.hbm.items.tool.ItemGuideBook.BookType;
import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.registry.GameRegistry;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraftforge.oredict.RecipeSorter;
import net.minecraftforge.oredict.ShapedOreRecipe;
import net.minecraftforge.oredict.ShapelessOreRecipe;
import net.minecraftforge.oredict.RecipeSorter.Category;

public class CraftingManager {
   public static void mainRegistry() {
      AddCraftingRec();
      SmeltingRecipes.AddSmeltingRec();
      MineralRecipes.register();
      RodRecipes.register();
      ToolRecipes.register();
      ArmorRecipes.register();
      WeaponRecipes.register();
      ConsumableRecipes.register();
      PowderRecipes.register();
      GameRegistry.addRecipe(new RBMKFuelCraftingHandler());
      GameRegistry.addRecipe(new MKUCraftingHandler());
      GameRegistry.addRecipe(new CargoShellCraftingHandler());
      GameRegistry.addRecipe(new ScrapsCraftingHandler());
      GameRegistry.addRecipe(new GrenadeCraftingHandler());
      RecipeSorter.register("hbm:rbmk", RBMKFuelCraftingHandler.class, Category.SHAPELESS, "after:minecraft:shapeless");
      RecipeSorter.register("hbm:cargo", CargoShellCraftingHandler.class, Category.SHAPELESS, "after:minecraft:shapeless");
      RecipeSorter.register("hbm:scraps", ScrapsCraftingHandler.class, Category.SHAPELESS, "after:minecraft:shapeless");
      RecipeSorter.register("hbm:mku", MKUCraftingHandler.class, Category.SHAPED, "after:minecraft:shaped before:minecraft:shapeless");
      RecipeSorter.register("hbm:containerupgrade", ContainerUpgradeCraftingHandler.class, Category.SHAPED, "after:minecraft:shaped before:minecraft:shapeless");
      RecipeSorter.register("hbm:grenades", GrenadeCraftingHandler.class, Category.SHAPELESS, "after:minecraft:shapeless");
   }

   public static void AddCraftingRec() {
      for (Object[] array : BlockMultiSlab.recipeGen) {
         addRecipeAuto(new ItemStack((Block)array[2], 6, (Integer)array[3]), "###", '#', new ItemStack((Block)array[0], 1, (Integer)array[1]));
      }

      for (Object[] array : BlockGenericStairs.recipeGen) {
         addRecipeAuto(new ItemStack((Block)array[2], 4), "#  ", "## ", "###", '#', new ItemStack((Block)array[0], 1, (Integer)array[1]));
      }

      addRecipeAuto(new ItemStack(ModItems.redstone_sword, 1), "R", "R", "S", 'R', OreDictManager.REDSTONE.block(), 'S', "stickWood");
      addRecipeAuto(
         new ItemStack(ModItems.big_sword, 1), "QIQ", "QIQ", "GSG", 'G', Items.gold_ingot, 'S', "stickWood", 'I', Items.iron_ingot, 'Q', Items.quartz
      );
      addRecipeAuto(Mats.MAT_IRON.make(ModItems.plate_cast), "BPB", "BPB", "BPB", 'B', OreDictManager.STEEL.bolt(), 'P', OreDictManager.IRON.plate());
      addRecipeAuto(new ItemStack(ModItems.hazmat_cloth_red, 1), "C", "R", "C", 'C', ModItems.hazmat_cloth, 'R', OreDictManager.REDSTONE.dust());
      addRecipeAuto(
         new ItemStack(ModItems.hazmat_cloth_grey, 1),
         " P ",
         "ICI",
         " L ",
         'C',
         ModItems.hazmat_cloth_red,
         'P',
         OreDictManager.IRON.plate(),
         'L',
         OreDictManager.PB.plate(),
         'I',
         OreDictManager.ANY_RUBBER.ingot()
      );
      addRecipeAuto(new ItemStack(ModItems.asbestos_cloth, 8), "SCS", "CPC", "SCS", 'S', Items.string, 'P', OreDictManager.BR.dust(), 'C', Blocks.wool);
      addRecipeAuto(new ItemStack(ModItems.bolt_spike, 2), "BB", "B ", "B ", 'B', OreDictManager.STEEL.bolt());
      addRecipeAuto(new ItemStack(ModItems.plate_polymer, 8), "DD", 'D', OreDictManager.ANY_PLASTIC.ingot());
      addRecipeAuto(new ItemStack(ModItems.plate_polymer, 8), "DD", 'D', OreDictManager.ANY_RUBBER.ingot());
      addRecipeAuto(new ItemStack(ModItems.plate_polymer, 16), "DD", 'D', OreDictManager.FIBER.ingot());
      addRecipeAuto(new ItemStack(ModItems.plate_polymer, 16), "DD", 'D', OreDictManager.ASBESTOS.ingot());
      addRecipeAuto(new ItemStack(ModItems.plate_polymer, 4), "SWS", 'S', Items.string, 'W', Blocks.wool);
      addRecipeAuto(new ItemStack(ModItems.plate_polymer, 4), "BB", 'B', "ingotBrick");
      addRecipeAuto(new ItemStack(ModItems.plate_polymer, 4), "BB", 'B', "ingotNetherBrick");
      addRecipeAuto(
         DictFrame.fromOne(ModItems.circuit, EnumCircuitType.VACUUM_TUBE),
         "G",
         "W",
         "I",
         'G',
         "paneGlass",
         'W',
         OreDictManager.W.wireFine(),
         'I',
         ModItems.plate_polymer
      );
      addRecipeAuto(
         DictFrame.fromOne(ModItems.circuit, EnumCircuitType.VACUUM_TUBE),
         "G",
         "W",
         "I",
         'G',
         "paneGlass",
         'W',
         OreDictManager.CARBON.wireFine(),
         'I',
         ModItems.plate_polymer
      );
      addRecipeAuto(
         DictFrame.fromOne(ModItems.circuit, EnumCircuitType.NUMITRON, 3),
         "G",
         "W",
         "I",
         'G',
         "paneGlass",
         'W',
         ModItems.coil_tungsten,
         'I',
         OreDictManager.CU.plate()
      );
      addRecipeAuto(
         DictFrame.fromOne(ModItems.circuit, EnumCircuitType.CAPACITOR),
         "I",
         "N",
         "W",
         'I',
         ModItems.plate_polymer,
         'N',
         OreDictManager.NB.nugget(),
         'W',
         OreDictManager.AL.wireFine()
      );
      addRecipeAuto(
         DictFrame.fromOne(ModItems.circuit, EnumCircuitType.CAPACITOR),
         "I",
         "N",
         "W",
         'I',
         ModItems.plate_polymer,
         'N',
         OreDictManager.NB.nugget(),
         'W',
         OreDictManager.CU.wireFine()
      );
      addRecipeAuto(
         DictFrame.fromOne(ModItems.circuit, EnumCircuitType.CAPACITOR, 2),
         "IAI",
         "W W",
         'I',
         ModItems.plate_polymer,
         'A',
         OreDictManager.AL.dust(),
         'W',
         OreDictManager.AL.wireFine()
      );
      addRecipeAuto(
         DictFrame.fromOne(ModItems.circuit, EnumCircuitType.CAPACITOR, 2),
         "IAI",
         "W W",
         'I',
         ModItems.plate_polymer,
         'A',
         OreDictManager.AL.dust(),
         'W',
         OreDictManager.CU.wireFine()
      );
      addRecipeAuto(
         DictFrame.fromOne(ModItems.circuit, EnumCircuitType.CAPACITOR_TANTALIUM),
         "I",
         "N",
         "W",
         'I',
         ModItems.plate_polymer,
         'N',
         OreDictManager.TA.nugget(),
         'W',
         OreDictManager.AL.wireFine()
      );
      addRecipeAuto(
         DictFrame.fromOne(ModItems.circuit, EnumCircuitType.CAPACITOR_TANTALIUM),
         "I",
         "N",
         "W",
         'I',
         ModItems.plate_polymer,
         'N',
         OreDictManager.TA.nugget(),
         'W',
         OreDictManager.CU.wireFine()
      );
      addRecipeAuto(DictFrame.fromOne(ModItems.circuit, EnumCircuitType.PCB), "I", "P", 'I', ModItems.plate_polymer, 'P', OreDictManager.CU.plate());
      addRecipeAuto(DictFrame.fromOne(ModItems.circuit, EnumCircuitType.PCB, 4), "I", "P", 'I', ModItems.plate_polymer, 'P', OreDictManager.GOLD.plate());
      addRecipeAuto(
         DictFrame.fromOne(ModItems.circuit, EnumCircuitType.CONTROLLER_CHASSIS),
         "PPP",
         "CBB",
         "PPP",
         'P',
         OreDictManager.ANY_PLASTIC.ingot(),
         'C',
         ModItems.crt_display,
         'B',
         DictFrame.fromOne(ModItems.circuit, EnumCircuitType.PCB)
      );
      addRecipeAuto(
         new ItemStack(ModItems.crt_display, 4),
         " A ",
         "SGS",
         " T ",
         'A',
         OreDictManager.AL.dust(),
         'S',
         OreDictManager.STEEL.plate(),
         'G',
         "paneGlass",
         'T',
         DictFrame.fromOne(ModItems.circuit, EnumCircuitType.VACUUM_TUBE)
      );
      addRecipeAuto(new ItemStack(ModItems.cell_empty, 6), " S ", "G G", " S ", 'S', OreDictManager.STEEL.plate(), 'G', "paneGlass");
      addRecipeAuto(new ItemStack(ModItems.cell_deuterium, 8), "DDD", "DTD", "DDD", 'D', ModItems.cell_empty, 'T', ModItems.mike_deut);
      addRecipeAuto(
         new ItemStack(ModItems.particle_empty, 2), "STS", "G G", "STS", 'S', OreDictManager.PB.plateCast(), 'T', ModItems.coil_gold, 'G', "paneGlass"
      );
      addShapelessAuto(new ItemStack(ModItems.particle_copper, 1), ModItems.particle_empty, OreDictManager.CU.dust(), ModItems.pellet_charged);
      addShapelessAuto(new ItemStack(ModItems.particle_lead, 1), ModItems.particle_empty, OreDictManager.PB.dust(), ModItems.pellet_charged);
      addRecipeAuto(new ItemStack(ModItems.canister_empty, 2), "S ", "AA", "AA", 'S', OreDictManager.STEEL.plate(), 'A', OreDictManager.AL.plate());
      addRecipeAuto(new ItemStack(ModItems.gas_empty, 2), "S ", "AA", "AA", 'A', OreDictManager.STEEL.plate(), 'S', OreDictManager.CU.plate());
      addShapelessAuto(new ItemStack(ModBlocks.block_waste_painted, 1), "dyeYellow", ModBlocks.block_waste);
      addRecipeAuto(new ItemStack(ModItems.ingot_aluminium, 1), "###", "###", "###", '#', OreDictManager.AL.wireFine());
      addRecipeAuto(new ItemStack(ModItems.ingot_copper, 1), "###", "###", "###", '#', OreDictManager.CU.wireFine());
      addRecipeAuto(new ItemStack(ModItems.ingot_tungsten, 1), "###", "###", "###", '#', OreDictManager.W.wireFine());
      addRecipeAuto(new ItemStack(ModItems.ingot_red_copper, 1), "###", "###", "###", '#', OreDictManager.MINGRADE.wireFine());
      addRecipeAuto(new ItemStack(Items.gold_ingot, 1), "###", "###", "###", '#', OreDictManager.GOLD.wireFine());
      addRecipeAuto(new ItemStack(ModItems.ingot_schrabidium, 1), "###", "###", "###", '#', OreDictManager.SA326.wireFine());
      addRecipeAuto(new ItemStack(ModItems.ingot_magnetized_tungsten, 1), "###", "###", "###", '#', OreDictManager.MAGTUNG.wireFine());
      addRecipeAuto(new ItemStack(ModItems.ingot_graphite, 1), "###", "###", "###", '#', OreDictManager.CARBON.wireFine());
      addShapelessAuto(
         new ItemStack(ModItems.biomass, 4),
         Items.sugar,
         ModItems.powder_sawdust,
         ModItems.powder_sawdust,
         ModItems.powder_sawdust,
         ModItems.powder_sawdust,
         ModItems.powder_sawdust
      );
      addShapelessAuto(new ItemStack(ModItems.biomass, 4), Items.sugar, ModItems.powder_sawdust, ModItems.powder_sawdust, Items.apple, Items.apple, Items.apple);
      addShapelessAuto(new ItemStack(ModItems.biomass, 4), Items.sugar, ModItems.powder_sawdust, ModItems.powder_sawdust, Items.reeds, Items.reeds, Items.reeds);
      addShapelessAuto(
         new ItemStack(ModItems.biomass, 4),
         Items.sugar,
         ModItems.powder_sawdust,
         ModItems.powder_sawdust,
         Items.rotten_flesh,
         Items.rotten_flesh,
         Items.rotten_flesh
      );
      addShapelessAuto(
         new ItemStack(ModItems.biomass, 4),
         Items.sugar,
         ModItems.powder_sawdust,
         ModItems.powder_sawdust,
         Items.carrot,
         Items.carrot,
         Items.carrot,
         Items.carrot,
         Items.carrot,
         Items.carrot
      );
      addShapelessAuto(
         new ItemStack(ModItems.biomass, 4),
         Items.sugar,
         ModItems.powder_sawdust,
         ModItems.powder_sawdust,
         Items.potato,
         Items.potato,
         Items.potato,
         Items.potato,
         Items.potato,
         Items.potato
      );
      addShapelessAuto(
         new ItemStack(ModItems.biomass, 4),
         Items.sugar,
         ModItems.powder_sawdust,
         ModItems.powder_sawdust,
         "treeSapling",
         "treeSapling",
         "treeSapling",
         "treeSapling",
         "treeSapling",
         "treeSapling"
      );
      addShapelessAuto(
         new ItemStack(ModItems.biomass, 4),
         Items.sugar,
         ModItems.powder_sawdust,
         ModItems.powder_sawdust,
         "treeLeaves",
         "treeLeaves",
         "treeLeaves",
         "treeLeaves",
         "treeLeaves",
         "treeLeaves"
      );
      addShapelessAuto(new ItemStack(ModItems.biomass, 4), Items.sugar, ModItems.powder_sawdust, ModItems.powder_sawdust, Blocks.pumpkin);
      addShapelessAuto(new ItemStack(ModItems.biomass, 4), Items.sugar, ModItems.powder_sawdust, ModItems.powder_sawdust, Blocks.melon_block);
      addShapelessAuto(
         new ItemStack(ModItems.biomass, 4), Items.sugar, ModItems.powder_sawdust, ModItems.powder_sawdust, Blocks.cactus, Blocks.cactus, Blocks.cactus
      );
      addShapelessAuto(
         new ItemStack(ModItems.biomass, 4),
         Items.sugar,
         ModItems.powder_sawdust,
         ModItems.powder_sawdust,
         Items.wheat,
         Items.wheat,
         Items.wheat,
         Items.wheat,
         Items.wheat,
         Items.wheat
      );
      addShapelessAuto(
         new ItemStack(ModItems.biomass, 4),
         DictFrame.fromOne(ModBlocks.plant_flower, EnumFlowerType.WEED),
         DictFrame.fromOne(ModBlocks.plant_flower, EnumFlowerType.WEED),
         DictFrame.fromOne(ModBlocks.plant_flower, EnumFlowerType.WEED),
         DictFrame.fromOne(ModBlocks.plant_flower, EnumFlowerType.WEED),
         DictFrame.fromOne(ModBlocks.plant_flower, EnumFlowerType.WEED),
         DictFrame.fromOne(ModBlocks.plant_flower, EnumFlowerType.WEED)
      );

      for (String ingot : new String[]{OreDictManager.IRON.ingot(), OreDictManager.STEEL.ingot()}) {
         addRecipeAuto(new ItemStack(ModItems.coil_copper, 1), "WWW", "WIW", "WWW", 'W', OreDictManager.MINGRADE.wireFine(), 'I', ingot);
         addRecipeAuto(new ItemStack(ModItems.coil_gold, 1), "WWW", "WIW", "WWW", 'W', OreDictManager.GOLD.wireFine(), 'I', ingot);
         addRecipeAuto(new ItemStack(ModItems.coil_magnetized_tungsten, 1), "WWW", "WIW", "WWW", 'W', OreDictManager.MAGTUNG.wireFine(), 'I', ingot);
         addRecipeAuto(new ItemStack(ModItems.coil_tungsten, 1), "WWW", "WIW", "WWW", 'W', OreDictManager.W.wireFine(), 'I', ingot);
      }

      for (String plate : new String[]{OreDictManager.IRON.plate(), OreDictManager.STEEL.plate()}) {
         addRecipeAuto(new ItemStack(ModItems.coil_copper_torus, 2), " C ", "CPC", " C ", 'P', plate, 'C', ModItems.coil_copper);
         addRecipeAuto(new ItemStack(ModItems.coil_gold_torus, 2), " C ", "CPC", " C ", 'P', plate, 'C', ModItems.coil_gold);
      }

      addRecipeAuto(new ItemStack(ModItems.tank_steel, 2), "STS", "S S", "STS", 'S', OreDictManager.STEEL.plate(), 'T', OreDictManager.TI.plate());
      addRecipeAuto(
         new ItemStack(ModItems.motor, 2),
         " R ",
         "ICI",
         "ITI",
         'R',
         OreDictManager.MINGRADE.wireFine(),
         'T',
         ModItems.coil_copper_torus,
         'I',
         OreDictManager.IRON.plate(),
         'C',
         ModItems.coil_copper
      );
      addRecipeAuto(
         new ItemStack(ModItems.motor, 2),
         " R ",
         "ICI",
         " T ",
         'R',
         OreDictManager.MINGRADE.wireFine(),
         'T',
         ModItems.coil_copper_torus,
         'I',
         OreDictManager.STEEL.plate(),
         'C',
         ModItems.coil_copper
      );
      addRecipeAuto(
         new ItemStack(ModItems.motor_desh, 1),
         "PCP",
         "DMD",
         "PCP",
         'P',
         OreDictManager.ANY_PLASTIC.ingot(),
         'C',
         OreDictManager.GOLD.wireDense(),
         'D',
         OreDictManager.DESH.ingot(),
         'M',
         ModItems.motor
      );
      addRecipeAuto(
         new ItemStack(ModItems.motor_bismuth, 1),
         "BCB",
         "SDS",
         "BCB",
         'B',
         OreDictManager.BI.nugget(),
         'C',
         OreDictManager.ND.wireDense(),
         'S',
         OreDictManager.STEEL.plateCast(),
         'D',
         OreDictManager.DURA.ingot()
      );
      addRecipeAuto(
         new ItemStack(ModItems.deuterium_filter, 1),
         "TST",
         "SCS",
         "TST",
         'T',
         OreDictManager.ANY_RESISTANTALLOY.ingot(),
         'S',
         OreDictManager.S.dust(),
         'C',
         ModItems.catalyst_clay
      );
      addRecipeAuto(new ItemStack(ModItems.fins_flat, 1), "IP", "PP", "IP", 'P', OreDictManager.STEEL.plate(), 'I', OreDictManager.STEEL.ingot());
      addRecipeAuto(new ItemStack(ModItems.fins_small_steel, 1), " PP", "PII", " PP", 'P', OreDictManager.STEEL.plate(), 'I', OreDictManager.STEEL.ingot());
      addRecipeAuto(new ItemStack(ModItems.fins_big_steel, 1), " PI", "III", " PI", 'P', OreDictManager.STEEL.plate(), 'I', OreDictManager.STEEL.ingot());
      addRecipeAuto(
         new ItemStack(ModItems.fins_tri_steel, 1),
         " PI",
         "IIB",
         " PI",
         'P',
         OreDictManager.STEEL.plate(),
         'I',
         OreDictManager.STEEL.ingot(),
         'B',
         OreDictManager.STEEL.block()
      );
      addRecipeAuto(new ItemStack(ModItems.fins_quad_titanium, 1), " PP", "III", " PP", 'P', OreDictManager.TI.plate(), 'I', OreDictManager.TI.ingot());
      addRecipeAuto(new ItemStack(ModItems.sphere_steel, 1), "PIP", "I I", "PIP", 'P', OreDictManager.STEEL.plate(), 'I', OreDictManager.STEEL.ingot());
      addRecipeAuto(new ItemStack(ModItems.pedestal_steel, 1), "P P", "P P", "III", 'P', OreDictManager.STEEL.plate(), 'I', OreDictManager.STEEL.ingot());
      addRecipeAuto(new ItemStack(ModItems.lemon, 1), " D ", "DSD", " D ", 'D', "dyeYellow", 'S', "stone");
      addRecipeAuto(new ItemStack(ModItems.blade_titanium, 2), "TP", "TP", "TT", 'P', OreDictManager.TI.plate(), 'T', OreDictManager.TI.ingot());
      addRecipeAuto(new ItemStack(ModItems.turbine_titanium, 1), "BBB", "BSB", "BBB", 'B', ModItems.blade_titanium, 'S', OreDictManager.STEEL.ingot());
      addRecipeAuto(
         new ItemStack(ModItems.shimmer_head, 1),
         "SSS",
         "DTD",
         "SSS",
         'S',
         OreDictManager.STEEL.ingot(),
         'D',
         OreDictManager.DESH.block(),
         'T',
         OreDictManager.W.block()
      );
      addRecipeAuto(
         new ItemStack(ModItems.shimmer_axe_head, 1),
         "PII",
         "PBB",
         "PII",
         'P',
         OreDictManager.STEEL.plate(),
         'B',
         OreDictManager.DESH.block(),
         'I',
         OreDictManager.W.ingot()
      );
      addRecipeAuto(new ItemStack(ModItems.shimmer_handle, 1), "GP", "GP", "GP", 'G', OreDictManager.GOLD.plate(), 'P', OreDictManager.ANY_PLASTIC.ingot());
      addRecipeAuto(new ItemStack(ModItems.shimmer_sledge, 1), "H", "G", "G", 'G', ModItems.shimmer_handle, 'H', ModItems.shimmer_head);
      addRecipeAuto(new ItemStack(ModItems.shimmer_axe, 1), "H", "G", "G", 'G', ModItems.shimmer_handle, 'H', ModItems.shimmer_axe_head);
      addShapelessAuto(new ItemStack(ModItems.definitelyfood, 4), OreDictManager.ANY_RUBBER.ingot(), Items.wheat, Items.rotten_flesh, "treeSapling");
      addShapelessAuto(
         new ItemStack(ModItems.definitelyfood, 4),
         OreDictManager.ANY_RUBBER.ingot(),
         Items.wheat,
         Items.rotten_flesh,
         Items.wheat_seeds,
         Items.wheat_seeds,
         Items.wheat_seeds
      );
      addRecipeAuto(new ItemStack(ModItems.turbine_tungsten, 1), "BBB", "BSB", "BBB", 'B', ModItems.blade_tungsten, 'S', OreDictManager.DURA.ingot());
      addRecipeAuto(new ItemStack(ModItems.ring_starmetal, 1), " S ", "S S", " S ", 'S', OreDictManager.STAR.ingot());
      addRecipeAuto(
         new ItemStack(ModItems.flywheel_beryllium, 1),
         "IBI",
         "BTB",
         "IBI",
         'B',
         OreDictManager.BE.block(),
         'I',
         OreDictManager.IRON.plateCast(),
         'T',
         OreDictManager.DURA.pipe()
      );
      addShapelessAuto(new ItemStack(ModItems.powder_poison), DictFrame.fromOne(ModBlocks.plant_flower, EnumFlowerType.NIGHTSHADE));
      addShapelessAuto(
         new ItemStack(ModItems.syringe_metal_stimpak),
         ModItems.syringe_metal_empty,
         Items.carrot,
         DictFrame.fromOne(ModBlocks.plant_flower, EnumFlowerType.FOXGLOVE)
      );
      addShapelessAuto(
         new ItemStack(ModItems.pill_herbal),
         OreDictManager.COAL.dust(),
         Items.poisonous_potato,
         Items.nether_wart,
         DictFrame.fromOne(ModBlocks.plant_flower, EnumFlowerType.FOXGLOVE)
      );
      addShapelessAuto(DictFrame.fromOne(ModItems.plant_item, EnumPlantType.ROPE, 1), Items.string, Items.string, Items.string);
      addRecipeAuto(
         DictFrame.fromOne(ModItems.plant_item, EnumPlantType.ROPE, 4), "W", "W", "W", 'W', DictFrame.fromOne(ModBlocks.plant_flower, EnumFlowerType.WEED)
      );
      addShapelessAuto(new ItemStack(Items.string, 3), DictFrame.fromOne(ModBlocks.plant_flower, EnumFlowerType.WEED));
      addRecipeAuto(new ItemStack(Items.paper, 3), "SSS", 'S', ModItems.powder_sawdust);
      addRecipeAuto(new ItemStack(ModItems.wrench, 1), " S ", " IS", "I  ", 'S', OreDictManager.STEEL.ingot(), 'I', OreDictManager.IRON.ingot());
      addRecipeAuto(new ItemStack(ModItems.wrench_flipped, 1), "S", "D", "W", 'S', Items.iron_sword, 'D', ModItems.ducttape, 'W', ModItems.wrench);
      addRecipeAuto(
         new ItemStack(ModItems.memespoon, 1),
         "CGC",
         "PSP",
         "IAI",
         'C',
         ModItems.powder_yellowcake,
         'G',
         OreDictManager.TH232.block(),
         'P',
         ModItems.photo_panel,
         'S',
         ModItems.steel_shovel,
         'I',
         ModItems.plate_polymer,
         'A',
         "ingotAustralium"
      );
      addShapelessAuto(new ItemStack(ModItems.cbt_device, 1), OreDictManager.STEEL.bolt(), ModItems.wrench);
      addRecipeAuto(new ItemStack(ModItems.ducttape, 4), "F", "P", "S", 'F', Items.string, 'S', "slimeball", 'P', Items.paper);
      addRecipeAuto(
         new ItemStack(ModBlocks.radio_torch_sender, 4),
         "G",
         "R",
         "I",
         'G',
         "dustGlowstone",
         'R',
         Blocks.redstone_torch,
         'I',
         OreDictManager.NETHERQUARTZ.gem()
      );
      addRecipeAuto(
         new ItemStack(ModBlocks.radio_torch_receiver, 4), "G", "R", "I", 'G', "dustGlowstone", 'R', Blocks.redstone_torch, 'I', OreDictManager.IRON.ingot()
      );
      addRecipeAuto(
         new ItemStack(ModBlocks.radio_torch_logic, 4),
         "G",
         "R",
         "I",
         'G',
         "dustGlowstone",
         'R',
         Blocks.redstone_torch,
         'I',
         DictFrame.fromOne(ModItems.circuit, EnumCircuitType.CHIP)
      );
      addRecipeAuto(
         new ItemStack(ModBlocks.radio_torch_counter, 4),
         "G",
         "R",
         "I",
         'G',
         "dustGlowstone",
         'R',
         Blocks.redstone_torch,
         'I',
         DictFrame.fromOne(ModItems.circuit, EnumCircuitType.VACUUM_TUBE)
      );
      addRecipeAuto(
         new ItemStack(ModBlocks.radio_torch_reader, 4),
         " G ",
         "IRI",
         'G',
         "dustGlowstone",
         'R',
         Blocks.redstone_torch,
         'I',
         DictFrame.fromOne(ModItems.circuit, EnumCircuitType.VACUUM_TUBE)
      );
      addRecipeAuto(
         new ItemStack(ModBlocks.radio_torch_controller, 4),
         " G ",
         "IRI",
         'G',
         "dustGlowstone",
         'R',
         Blocks.redstone_torch,
         'I',
         DictFrame.fromOne(ModItems.circuit, EnumCircuitType.CHIP)
      );
      addRecipeAuto(
         new ItemStack(ModBlocks.radio_telex, 2),
         "SCR",
         "W#W",
         "WWW",
         'S',
         ModBlocks.radio_torch_sender,
         'C',
         ModItems.crt_display,
         'R',
         ModBlocks.radio_torch_receiver,
         'W',
         "plankWood",
         '#',
         DictFrame.fromOne(ModItems.circuit, EnumCircuitType.ANALOG)
      );
      addRecipeAuto(
         new ItemStack(ModBlocks.radio_autocal, 1),
         "TAR",
         "PAP",
         "PAP",
         'T',
         ModBlocks.radio_torch_sender,
         'R',
         ModBlocks.radio_torch_receiver,
         'A',
         DictFrame.fromOne(ModItems.circuit, EnumCircuitType.ANALOG),
         'P',
         OreDictManager.CU.plateCast()
      );
      addRecipeAuto(
         DictFrame.fromOne(ModItems.conveyor_wand, ConveyorType.REGULAR, 16), "LLL", "I I", "LLL", 'L', Items.leather, 'I', OreDictManager.IRON.ingot()
      );
      addRecipeAuto(
         DictFrame.fromOne(ModItems.conveyor_wand, ConveyorType.REGULAR, 16),
         "RSR",
         "I I",
         "RSR",
         'I',
         OreDictManager.IRON.ingot(),
         'R',
         DictFrame.fromOne(ModItems.plant_item, EnumPlantType.ROPE),
         'S',
         OreDictManager.IRON.plate()
      );
      addRecipeAuto(
         DictFrame.fromOne(ModItems.conveyor_wand, ConveyorType.REGULAR, 64),
         "LLL",
         "I I",
         "LLL",
         'L',
         OreDictManager.ANY_RUBBER.ingot(),
         'I',
         OreDictManager.IRON.ingot()
      );
      addRecipeAuto(
         DictFrame.fromOne(ModItems.conveyor_wand, ConveyorType.EXPRESS, 8),
         "CCC",
         "CLC",
         "CCC",
         'C',
         DictFrame.fromOne(ModItems.conveyor_wand, ConveyorType.REGULAR),
         'L',
         Fluids.LUBRICANT.getDict(1000)
      );
      addRecipeAuto(
         DictFrame.fromOne(ModItems.conveyor_wand, ConveyorType.DOUBLE),
         "CPC",
         'C',
         DictFrame.fromOne(ModItems.conveyor_wand, ConveyorType.REGULAR),
         'P',
         OreDictManager.IRON.plate()
      );
      addRecipeAuto(
         DictFrame.fromOne(ModItems.conveyor_wand, ConveyorType.TRIPLE),
         "DPC",
         'C',
         DictFrame.fromOne(ModItems.conveyor_wand, ConveyorType.REGULAR),
         'D',
         DictFrame.fromOne(ModItems.conveyor_wand, ConveyorType.DOUBLE),
         'P',
         OreDictManager.STEEL.plate()
      );
      addRecipeAuto(
         new ItemStack(Item.getItemFromBlock(ModBlocks.machine_electric_furnace_off), 1),
         "BBB",
         "WFW",
         "RRR",
         'B',
         OreDictManager.BE.ingot(),
         'R',
         ModItems.coil_tungsten,
         'W',
         OreDictManager.CU.plateCast(),
         'F',
         Item.getItemFromBlock(Blocks.furnace)
      );
      addRecipeAuto(
         new ItemStack(ModBlocks.red_wire_coated, 16),
         "WRW",
         "RIR",
         "WRW",
         'W',
         ModItems.plate_polymer,
         'I',
         OreDictManager.MINGRADE.ingot(),
         'R',
         OreDictManager.MINGRADE.wireFine()
      );
      addRecipeAuto(
         new ItemStack(ModBlocks.red_cable_paintable, 16),
         "WRW",
         "RIR",
         "WRW",
         'W',
         OreDictManager.STEEL.plate(),
         'I',
         OreDictManager.MINGRADE.ingot(),
         'R',
         OreDictManager.MINGRADE.wireFine()
      );
      if (ModBlocks.oc_cable_paintable != null) {
         addRecipeAuto(
            new ItemStack(ModBlocks.oc_cable_paintable, 16),
            "WRW",
            "RIR",
            "WRW",
            'W',
            OreDictManager.STEEL.plate(),
            'I',
            OreDictManager.REDSTONE.dust(),
            'R',
            OreDictManager.MINGRADE.wireFine()
         );
      }

      addRecipeAuto(new ItemStack(ModBlocks.cable_switch, 1), "S", "W", 'S', Blocks.lever, 'W', ModBlocks.red_wire_coated);
      addRecipeAuto(new ItemStack(ModBlocks.cable_detector, 1), "S", "W", 'S', OreDictManager.REDSTONE.dust(), 'W', ModBlocks.red_wire_coated);
      addRecipeAuto(
         new ItemStack(ModBlocks.machine_detector, 1),
         "IRI",
         "CTC",
         "IRI",
         'I',
         ModItems.plate_polymer,
         'R',
         OreDictManager.REDSTONE.dust(),
         'C',
         OreDictManager.MINGRADE.wireFine(),
         'T',
         ModItems.coil_tungsten
      );
      addRecipeAuto(
         new ItemStack(ModBlocks.network_separator, 1),
         "SCS",
         "DTD",
         "SCS",
         'S',
         OreDictManager.STEEL.plate(),
         'D',
         ModItems.coil_copper,
         'C',
         DictFrame.fromOne(ModItems.circuit, EnumCircuitType.BASIC),
         'T',
         ModBlocks.machine_transformer
      );
      addRecipeAuto(new ItemStack(ModBlocks.red_cable, 16), " W ", "RRR", " W ", 'W', ModItems.plate_polymer, 'R', OreDictManager.MINGRADE.wireFine());
      addShapelessAuto(new ItemStack(ModBlocks.red_cable_classic, 1), ModBlocks.red_cable);
      addShapelessAuto(new ItemStack(ModBlocks.red_cable, 1), ModBlocks.red_cable_classic);
      addShapelessAuto(
         new ItemStack(ModBlocks.red_cable_gauge),
         ModBlocks.red_wire_coated,
         OreDictManager.STEEL.ingot(),
         DictFrame.fromOne(ModItems.circuit, EnumCircuitType.BASIC)
      );
      addRecipeAuto(
         new ItemStack(ModBlocks.red_connector, 4), "C", "I", "S", 'C', ModItems.coil_copper, 'I', ModItems.plate_polymer, 'S', OreDictManager.STEEL.ingot()
      );
      addRecipeAuto(
         new ItemStack(ModBlocks.red_connector_super, 2),
         "CCC",
         "III",
         " S ",
         'C',
         ModItems.coil_copper,
         'I',
         ModItems.plate_polymer,
         'S',
         OreDictManager.ANY_RESISTANTALLOY.ingot()
      );
      addRecipeAuto(
         new ItemStack(ModBlocks.red_pylon, 4),
         "CWC",
         "PWP",
         " S ",
         'C',
         ModItems.coil_copper,
         'W',
         "plankWood",
         'P',
         ModItems.plate_polymer,
         'S',
         "cobblestone"
      );
      addRecipeAuto(
         new ItemStack(ModBlocks.red_pylon_steel, 4),
         "CWC",
         "PWP",
         " S ",
         'C',
         ModItems.coil_copper,
         'W',
         OreDictManager.STEEL.pipe(),
         'P',
         ModItems.plate_polymer,
         'S',
         "cobblestone"
      );
      addRecipeAuto(
         new ItemStack(ModBlocks.red_pylon_medium_wood, 2),
         "CCW",
         "IIW",
         "  S",
         'C',
         ModItems.coil_copper,
         'W',
         "plankWood",
         'I',
         ModItems.plate_polymer,
         'S',
         "cobblestone"
      );
      addShapelessAuto(
         new ItemStack(ModBlocks.red_pylon_medium_wood_transformer, 1), ModBlocks.red_pylon_medium_wood, ModItems.plate_polymer, ModItems.coil_copper
      );
      addRecipeAuto(
         new ItemStack(ModBlocks.red_pylon_medium_steel, 2),
         "CCW",
         "IIW",
         "  S",
         'C',
         ModItems.coil_copper,
         'W',
         OreDictManager.STEEL.pipe(),
         'I',
         ModItems.plate_polymer,
         'S',
         "cobblestone"
      );
      addShapelessAuto(
         new ItemStack(ModBlocks.red_pylon_medium_steel_transformer, 1), ModBlocks.red_pylon_medium_steel, ModItems.plate_polymer, ModItems.coil_copper
      );
      addRecipeAuto(
         new ItemStack(ModBlocks.machine_wood_burner, 1),
         "PPP",
         "CFC",
         "I I",
         'P',
         OreDictManager.STEEL.plate(),
         'C',
         ModItems.coil_copper,
         'I',
         OreDictManager.IRON.ingot(),
         'F',
         Blocks.furnace
      );
      addRecipeAuto(
         new ItemStack(ModBlocks.machine_converter_he_rf, 1),
         "RRR",
         "WWW",
         "III",
         'R',
         DictFrame.fromOne(ModItems.circuit, EnumCircuitType.CAPACITOR),
         'W',
         OreDictManager.REDSTONE.dust(),
         'I',
         OreDictManager.STEEL.ingot()
      );
      addRecipeAuto(
         new ItemStack(ModBlocks.machine_converter_rf_he, 1),
         "RRR",
         "WWW",
         "III",
         'R',
         OreDictManager.REDSTONE.dust(),
         'W',
         OreDictManager.MINGRADE.wireFine(),
         'I',
         OreDictManager.STEEL.ingot()
      );
      addRecipeAuto(new ItemStack(ModBlocks.crate_iron, 1), "PPP", "I I", "III", 'P', OreDictManager.IRON.plate(), 'I', OreDictManager.IRON.ingot());
      addRecipeAuto(new ItemStack(ModBlocks.crate_steel, 1), "PPP", "I I", "III", 'P', OreDictManager.STEEL.plate(), 'I', OreDictManager.STEEL.ingot());
      addRecipeAuto(new ItemStack(ModBlocks.machine_battery_socket), "I I", "I I", "IRI", 'I', ModItems.plate_polymer, 'R', ModItems.coil_copper);
      addRecipeAuto(new ItemStack(ModBlocks.machine_battery_socket), "PRP", 'P', OreDictManager.STEEL.plate(), 'R', OreDictManager.MINGRADE.ingot());
      addRecipeAuto(
         new ItemStack(ModItems.battery_pack, 1, EnumBatteryPack.BATTERY_REDSTONE.ordinal()),
         "IRI",
         "PRP",
         "IRI",
         'I',
         OreDictManager.IRON.plate(),
         'R',
         OreDictManager.REDSTONE.block(),
         'P',
         ModItems.plate_polymer
      );
      addRecipeAuto(
         new ItemStack(ModItems.battery_pack, 1, EnumBatteryPack.CAPACITOR_COPPER.ordinal()),
         "IRI",
         "PRP",
         "IRI",
         'I',
         OreDictManager.STEEL.plate(),
         'R',
         OreDictManager.CU.block(),
         'P',
         ModItems.plate_polymer
      );
      addRecipeAuto(
         new ItemStack(ModItems.battery_sc, 1, EnumBatterySC.EMPTY.ordinal()),
         "PGP",
         "L L",
         "PGP",
         'P',
         OreDictManager.ANY_PLASTIC.ingot(),
         'G',
         OreDictManager.GOLD.wireFine(),
         'L',
         OreDictManager.PB.plate()
      );
      addShapelessAuto(
         new ItemStack(ModItems.battery_sc, 1, EnumBatterySC.WASTE.ordinal()),
         DictFrame.fromOne(ModItems.battery_sc, EnumBatterySC.EMPTY),
         ModItems.billet_nuclear_waste,
         ModItems.billet_nuclear_waste
      );
      addShapelessAuto(
         new ItemStack(ModItems.battery_sc, 1, EnumBatterySC.RA226.ordinal()),
         DictFrame.fromOne(ModItems.battery_sc, EnumBatterySC.EMPTY),
         OreDictManager.RA226.billet(),
         OreDictManager.RA226.billet()
      );
      addShapelessAuto(
         new ItemStack(ModItems.battery_sc, 1, EnumBatterySC.TC99.ordinal()),
         DictFrame.fromOne(ModItems.battery_sc, EnumBatterySC.EMPTY),
         OreDictManager.TC99.billet(),
         OreDictManager.TC99.billet()
      );
      addShapelessAuto(
         new ItemStack(ModItems.battery_sc, 1, EnumBatterySC.CO60.ordinal()),
         DictFrame.fromOne(ModItems.battery_sc, EnumBatterySC.EMPTY),
         OreDictManager.CO60.billet(),
         OreDictManager.CO60.billet()
      );
      addShapelessAuto(
         new ItemStack(ModItems.battery_sc, 1, EnumBatterySC.PU238.ordinal()),
         DictFrame.fromOne(ModItems.battery_sc, EnumBatterySC.EMPTY),
         OreDictManager.PU238.billet(),
         OreDictManager.PU238.billet()
      );
      addShapelessAuto(
         new ItemStack(ModItems.battery_sc, 1, EnumBatterySC.PO210.ordinal()),
         DictFrame.fromOne(ModItems.battery_sc, EnumBatterySC.EMPTY),
         OreDictManager.PO210.billet(),
         OreDictManager.PO210.billet()
      );
      addShapelessAuto(
         new ItemStack(ModItems.battery_sc, 1, EnumBatterySC.AU198.ordinal()),
         DictFrame.fromOne(ModItems.battery_sc, EnumBatterySC.EMPTY),
         OreDictManager.AU198.billet(),
         OreDictManager.AU198.billet()
      );
      addShapelessAuto(
         new ItemStack(ModItems.battery_sc, 1, EnumBatterySC.PB209.ordinal()),
         DictFrame.fromOne(ModItems.battery_sc, EnumBatterySC.EMPTY),
         OreDictManager.PB209.billet(),
         OreDictManager.PB209.billet()
      );
      addShapelessAuto(
         new ItemStack(ModItems.battery_sc, 1, EnumBatterySC.AM241.ordinal()),
         DictFrame.fromOne(ModItems.battery_sc, EnumBatterySC.EMPTY),
         OreDictManager.AM241.billet(),
         OreDictManager.AM241.billet()
      );
      GameRegistry.addRecipe(
         new ContainerUpgradeCraftingHandler(
            new ItemStack(ModBlocks.crate_desh, 1), new Object[]{" D ", "DSD", " D ", 'D', ModItems.plate_desh, 'S', ModBlocks.crate_steel}
         )
      );
      GameRegistry.addRecipe(
         new ContainerUpgradeCraftingHandler(
            new ItemStack(ModBlocks.crate_tungsten, 1),
            new Object[]{"BPB", "PCP", "BPB", 'B', OreDictManager.W.block(), 'P', OreDictManager.CU.plateCast(), 'C', ModBlocks.crate_steel}
         )
      );
      GameRegistry.addRecipe(
         new ContainerUpgradeCraftingHandler(
            new ItemStack(ModBlocks.safe, 1),
            new Object[]{"LAL", "ACA", "LAL", 'L', OreDictManager.PB.plate(), 'A', OreDictManager.TI.plate(), 'C', ModBlocks.crate_steel}
         )
      );
      addRecipeAuto(
         new ItemStack(ModBlocks.mass_storage, 1, 0),
         " L ",
         "ICI",
         " I ",
         'I',
         OreDictManager.TI.ingot(),
         'C',
         ModBlocks.crate_steel,
         'L',
         DictFrame.fromOne(ModItems.circuit, EnumCircuitType.VACUUM_TUBE)
      );
      GameRegistry.addRecipe(
         new ContainerUpgradeCraftingHandler(
            new ItemStack(ModBlocks.mass_storage, 1, 1),
            new Object[]{
               " C ",
               "PMP",
               " P ",
               'P',
               OreDictManager.DESH.ingot(),
               'C',
               DictFrame.fromOne(ModItems.circuit, EnumCircuitType.CHIP),
               'M',
               new ItemStack(ModBlocks.mass_storage, 1, 0)
            }
         )
      );
      GameRegistry.addRecipe(
         new ContainerUpgradeCraftingHandler(
            new ItemStack(ModBlocks.mass_storage, 1, 2),
            new Object[]{
               " C ",
               "PMP",
               " P ",
               'P',
               OreDictManager.ANY_RESISTANTALLOY.ingot(),
               'C',
               DictFrame.fromOne(ModItems.circuit, EnumCircuitType.ADVANCED),
               'M',
               new ItemStack(ModBlocks.mass_storage, 1, 1)
            }
         )
      );
      addRecipeAuto(new ItemStack(ModBlocks.mass_storage, 1, 3), "PPP", "PIP", "PPP", 'P', "plankWood", 'I', OreDictManager.IRON.plate());
      addRecipeAuto(
         new ItemStack(ModBlocks.machine_autocrafter, 1),
         "SCS",
         "MWM",
         "SCS",
         'S',
         OreDictManager.STEEL.plate(),
         'C',
         DictFrame.fromOne(ModItems.circuit, EnumCircuitType.VACUUM_TUBE),
         'M',
         ModItems.motor,
         'W',
         Blocks.crafting_table
      );
      addRecipeAuto(new ItemStack(ModBlocks.machine_funnel, 1), "S S", "SRS", " S ", 'S', OreDictManager.STEEL.ingot(), 'R', OreDictManager.REDSTONE.dust());
      addRecipeAuto(new ItemStack(Blocks.hopper, 1), "S S", "S S", " S ", 'S', OreDictManager.STEEL.ingot());
      addRecipeAuto(new ItemStack(Items.bucket, 1), "S S", " S ", 'S', OreDictManager.STEEL.ingot());
      addRecipeAuto(
         new ItemStack(ModBlocks.machine_waste_drum, 1),
         "LRL",
         "BRB",
         "LRL",
         'L',
         OreDictManager.PB.ingot(),
         'B',
         Blocks.iron_bars,
         'R',
         ModItems.rod_quad_empty
      );
      addRecipeAuto(
         new ItemStack(ModBlocks.machine_press, 1),
         "IRI",
         "IPI",
         "IBI",
         'I',
         OreDictManager.IRON.ingot(),
         'R',
         Blocks.furnace,
         'B',
         OreDictManager.IRON.block(),
         'P',
         Blocks.piston
      );
      addRecipeAuto(
         new ItemStack(ModBlocks.machine_ammo_press, 1),
         "IPI",
         "C C",
         "SSS",
         'I',
         OreDictManager.IRON.ingot(),
         'P',
         Blocks.piston,
         'C',
         OreDictManager.CU.ingot(),
         'S',
         Blocks.stone
      );
      addRecipeAuto(
         new ItemStack(ModBlocks.machine_siren, 1),
         "SIS",
         "ICI",
         "SRS",
         'S',
         OreDictManager.STEEL.plate(),
         'I',
         OreDictManager.ANY_RUBBER.ingot(),
         'C',
         DictFrame.fromOne(ModItems.circuit, EnumCircuitType.VACUUM_TUBE),
         'R',
         OreDictManager.REDSTONE.dust()
      );
      addRecipeAuto(
         new ItemStack(ModBlocks.machine_microwave, 1),
         "III",
         "SGM",
         "IDI",
         'I',
         ModItems.plate_polymer,
         'S',
         OreDictManager.STEEL.plate(),
         'G',
         "paneGlass",
         'M',
         ModItems.magnetron,
         'D',
         ModItems.motor
      );
      addRecipeAuto(
         new ItemStack(ModBlocks.machine_solar_boiler),
         "SHS",
         "DHD",
         "SHS",
         'S',
         OreDictManager.STEEL.ingot(),
         'H',
         OreDictManager.STEEL.shell(),
         'D',
         "dyeBlack"
      );
      addRecipeAuto(
         new ItemStack(ModBlocks.solar_mirror, 3),
         "AAA",
         " B ",
         "SSS",
         'A',
         OreDictManager.AL.plate(),
         'B',
         ModBlocks.steel_beam,
         'S',
         OreDictManager.STEEL.ingot()
      );
      addRecipeAuto(new ItemStack(ModBlocks.anvil_iron, 1), "III", " B ", "III", 'I', OreDictManager.IRON.ingot(), 'B', OreDictManager.IRON.block());
      addRecipeAuto(new ItemStack(ModBlocks.anvil_lead, 1), "III", " B ", "III", 'I', OreDictManager.PB.ingot(), 'B', OreDictManager.PB.block());
      addRecipeAuto(new ItemStack(ModBlocks.anvil_murky, 1), "UUU", "UAU", "UUU", 'U', ModItems.undefined, 'A', ModBlocks.anvil_steel);
      addRecipeAuto(new ItemStack(ModBlocks.machine_fraction_tower), "H", "G", "H", 'H', OreDictManager.STEEL.plateWelded(), 'G', ModBlocks.steel_grate);
      addRecipeAuto(new ItemStack(ModBlocks.fraction_spacer), "BHB", 'H', OreDictManager.STEEL.shell(), 'B', Blocks.iron_bars);
      addRecipeAuto(new ItemStack(ModBlocks.machine_furnace_brick_off), "III", "I I", "BBB", 'I', Items.brick, 'B', Blocks.stone);
      addRecipeAuto(new ItemStack(ModBlocks.furnace_iron), "III", "IFI", "BBB", 'I', OreDictManager.IRON.ingot(), 'F', Blocks.furnace, 'B', Blocks.stonebrick);
      addRecipeAuto(
         new ItemStack(ModBlocks.machine_mixer),
         "PIP",
         "GCG",
         "PMP",
         'P',
         OreDictManager.STEEL.plate(),
         'I',
         OreDictManager.DURA.ingot(),
         'G',
         "paneGlass",
         'C',
         DictFrame.fromOne(ModItems.circuit, EnumCircuitType.VACUUM_TUBE),
         'M',
         ModItems.motor
      );
      addRecipeAuto(
         new ItemStack(ModBlocks.fan),
         "BPB",
         "PRP",
         "BPB",
         'B',
         OreDictManager.STEEL.bolt(),
         'P',
         OreDictManager.IRON.plate(),
         'R',
         OreDictManager.REDSTONE.dust()
      );
      addRecipeAuto(new ItemStack(ModItems.upgrade_muffler, 16), "III", "IWI", "III", 'I', OreDictManager.ANY_RUBBER.ingot(), 'W', Blocks.wool);
      addRecipeAuto(
         new ItemStack(ModItems.upgrade_template, 1),
         "WIW",
         "PCP",
         "WIW",
         'W',
         OreDictManager.CU.wireFine(),
         'I',
         OreDictManager.IRON.plate(),
         'C',
         DictFrame.fromOne(ModItems.circuit, EnumCircuitType.ANALOG),
         'P',
         ModItems.plate_polymer
      );
      addRecipeAuto(
         new ItemStack(ModItems.upgrade_template, 1),
         "WIW",
         "PCP",
         "WIW",
         'W',
         OreDictManager.CU.wireFine(),
         'I',
         OreDictManager.ANY_PLASTIC.ingot(),
         'C',
         DictFrame.fromOne(ModItems.circuit, EnumCircuitType.BASIC),
         'P',
         ModItems.plate_polymer
      );
      addRecipeAuto(
         DictFrame.fromOne(ModItems.arc_electrode, EnumElectrodeType.GRAPHITE),
         "C",
         "T",
         "C",
         'C',
         OreDictManager.GRAPHITE.ingot(),
         'T',
         OreDictManager.STEEL.bolt()
      );
      addRecipeAuto(
         DictFrame.fromOne(ModItems.arc_electrode, EnumElectrodeType.GRAPHITE),
         "C",
         "T",
         "C",
         'C',
         OreDictManager.PETCOKE.gem(),
         'T',
         OreDictManager.ANY_TAR.any()
      );
      addRecipeAuto(DictFrame.fromOne(ModItems.arc_electrode, EnumElectrodeType.LANTHANIUM), "C", "T", "C", 'C', OreDictManager.LA.ingot(), 'T', "ingotBrick");
      addRecipeAuto(
         DictFrame.fromOne(ModItems.arc_electrode, EnumElectrodeType.DESH), "C", "T", "C", 'C', OreDictManager.DESH.ingot(), 'T', OreDictManager.TI.ingot()
      );
      addRecipeAuto(
         DictFrame.fromOne(ModItems.arc_electrode, EnumElectrodeType.DESH), "C", "T", "C", 'C', OreDictManager.DESH.ingot(), 'T', OreDictManager.W.ingot()
      );
      addRecipeAuto(
         DictFrame.fromOne(ModItems.arc_electrode, EnumElectrodeType.SATURNITE),
         "C",
         "T",
         "C",
         'C',
         OreDictManager.BIGMT.ingot(),
         'T',
         OreDictManager.NB.ingot()
      );
      addRecipeAuto(
         new ItemStack(ModBlocks.pile_device, 1, 0),
         " A ",
         "CBS",
         'A',
         OreDictManager.AL.plate(),
         'C',
         OreDictManager.STEEL.plateCast(),
         'B',
         OreDictManager.B.ingot(),
         'S',
         OreDictManager.STEEL.shell()
      );
      addRecipeAuto(
         new ItemStack(ModBlocks.pile_device, 1, 1),
         " M ",
         "ACA",
         " S ",
         'M',
         ModItems.motor,
         'A',
         OreDictManager.AL.plate(),
         'C',
         OreDictManager.CU.shell(),
         'S',
         OreDictManager.STEEL.plateCast()
      );
      addRecipeAuto(new ItemStack(ModBlocks.pile_device, 1, 2), " B ", "SBS", "SBS", 'B', OreDictManager.B.ingot(), 'S', OreDictManager.STEEL.plate());
      addRecipeAuto(
         new ItemStack(ModItems.detonator, 1), "C", "S", 'S', OreDictManager.STEEL.plate(), 'C', DictFrame.fromOne(ModItems.circuit, EnumCircuitType.BASIC)
      );
      addShapelessAuto(new ItemStack(ModItems.detonator_multi, 1), ModItems.detonator, DictFrame.fromOne(ModItems.circuit, EnumCircuitType.ADVANCED));
      addShapelessAuto(
         new ItemStack(ModItems.detonator_laser, 1),
         ModItems.rangefinder,
         DictFrame.fromOne(ModItems.circuit, EnumCircuitType.ADVANCED),
         OreDictManager.RUBBER.ingot(),
         OreDictManager.GOLD.wireDense()
      );
      addShapelessAuto(new ItemStack(ModItems.detonator_deadman, 1), ModItems.detonator, ModItems.defuser, ModItems.ducttape);
      addRecipeAuto(new ItemStack(ModItems.detonator_de, 1), "T", "D", "T", 'T', Blocks.tnt, 'D', ModItems.detonator_deadman);
      addRecipeAuto(
         new ItemStack(ModItems.singularity, 1),
         "ESE",
         "SBS",
         "ESE",
         'E',
         OreDictManager.EUPH.nugget(),
         'S',
         ModItems.cell_anti_schrabidium,
         'B',
         OreDictManager.SA326.block()
      );
      addRecipeAuto(
         new ItemStack(ModItems.singularity_counter_resonant, 1),
         "CTC",
         "TST",
         "CTC",
         'C',
         OreDictManager.CMB.plate(),
         'T',
         OreDictManager.MAGTUNG.ingot(),
         'S',
         ModItems.singularity
      );
      addRecipeAuto(
         new ItemStack(ModItems.singularity_super_heated, 1),
         "CTC",
         "TST",
         "CTC",
         'C',
         OreDictManager.BIGMT.plate(),
         'T',
         ModItems.powder_power,
         'S',
         ModItems.singularity
      );
      addRecipeAuto(new ItemStack(ModItems.black_hole, 1), "SSS", "SCS", "SSS", 'C', ModItems.singularity, 'S', ModItems.crystal_xen);
      addRecipeAuto(new ItemStack(ModItems.crystal_xen, 1), "EEE", "EIE", "EEE", 'E', ModItems.powder_power, 'I', OreDictManager.EUPH.ingot());
      addShapelessAuto(new ItemStack(ModItems.fuse, 1), OreDictManager.STEEL.plate(), ModItems.plate_polymer, OreDictManager.W.wireFine());
      addRecipeAuto(new ItemStack(ModItems.blades_steel, 1), " P ", "PIP", " P ", 'P', OreDictManager.STEEL.plate(), 'I', OreDictManager.STEEL.ingot());
      addRecipeAuto(new ItemStack(ModItems.blades_titanium, 1), " P ", "PIP", " P ", 'P', OreDictManager.TI.plate(), 'I', OreDictManager.TI.ingot());
      addRecipeAuto(new ItemStack(ModItems.blades_desh, 1), " P ", "PBP", " P ", 'P', ModItems.plate_desh, 'B', ModItems.blades_titanium);
      addRecipeAuto(new ItemStack(ModItems.blades_steel, 1), "PIP", 'P', OreDictManager.STEEL.plate(), 'I', new ItemStack(ModItems.blades_steel, 1, 32767));
      addRecipeAuto(new ItemStack(ModItems.blades_titanium, 1), "PIP", 'P', OreDictManager.TI.plate(), 'I', new ItemStack(ModItems.blades_titanium, 1, 32767));
      addRecipeAuto(
         new ItemStack(ModItems.laser_crystal_co2, 1),
         "QDQ",
         "NCN",
         "QDQ",
         'Q',
         ModBlocks.glass_quartz,
         'D',
         OreDictManager.DESH.ingot(),
         'N',
         OreDictManager.NB.ingot(),
         'C',
         new ItemStack(ModItems.fluid_tank_full, 1, Fluids.CARBONDIOXIDE.getID())
      );
      addRecipeAuto(
         new ItemStack(ModItems.laser_crystal_bismuth, 1),
         "QUQ",
         "BCB",
         "QTQ",
         'Q',
         ModBlocks.glass_quartz,
         'U',
         OreDictManager.U.ingot(),
         'T',
         OreDictManager.TH232.ingot(),
         'B',
         ModItems.nugget_bismuth,
         'C',
         ModItems.crystal_rare
      );
      addRecipeAuto(
         new ItemStack(ModItems.laser_crystal_cmb, 1),
         "QBQ",
         "CSC",
         "QBQ",
         'Q',
         ModBlocks.glass_quartz,
         'B',
         OreDictManager.CMB.ingot(),
         'C',
         OreDictManager.SBD.ingot(),
         'S',
         ModItems.cell_anti_schrabidium
      );
      addRecipeAuto(
         new ItemStack(ModItems.laser_crystal_dnt, 1),
         "QDQ",
         "SBS",
         "QDQ",
         'Q',
         ModBlocks.glass_quartz,
         'D',
         OreDictManager.DNT.ingot(),
         'B',
         ModItems.egg_balefire,
         'S',
         ModItems.powder_spark_mix
      );
      addRecipeAuto(
         new ItemStack(ModItems.laser_crystal_digamma, 1),
         "QUQ",
         "UEU",
         "QUQ",
         'Q',
         ModBlocks.glass_quartz,
         'U',
         ModItems.undefined,
         'E',
         ModItems.ingot_electronium
      );
      Item[] bricks = new Item[]{Items.brick, Items.netherbrick};

      for (Item brick : bricks) {
         addRecipeAuto(new ItemStack(ModItems.stamp_stone_flat, 1), "III", "SSS", 'I', brick, 'S', "stone");
         addRecipeAuto(new ItemStack(ModItems.stamp_iron_flat, 1), "III", "SSS", 'I', brick, 'S', OreDictManager.IRON.ingot());
         addRecipeAuto(new ItemStack(ModItems.stamp_steel_flat, 1), "III", "SSS", 'I', brick, 'S', OreDictManager.STEEL.ingot());
         addRecipeAuto(new ItemStack(ModItems.stamp_titanium_flat, 1), "III", "SSS", 'I', brick, 'S', OreDictManager.TI.ingot());
         addRecipeAuto(new ItemStack(ModItems.stamp_obsidian_flat, 1), "III", "SSS", 'I', brick, 'S', Blocks.obsidian);
         addRecipeAuto(
            new ItemStack(ModItems.stamp_desh_flat, 1), "BDB", "DSD", "BDB", 'B', brick, 'D', OreDictManager.DESH.ingot(), 'S', OreDictManager.FERRO.ingot()
         );
      }

      addRecipeAuto(
         new ItemStack(ModBlocks.watz_pump, 1),
         "MPM",
         "PCP",
         "PSP",
         'M',
         ModItems.motor_desh,
         'P',
         OreDictManager.ANY_RESISTANTALLOY.plateCast(),
         'C',
         DictFrame.fromOne(ModItems.circuit, EnumCircuitType.BISMOID),
         'S',
         OreDictManager.DURA.pipe()
      );
      addRecipeAuto(new ItemStack(ModBlocks.reinforced_stone, 4), "FBF", "BFB", "FBF", 'F', Blocks.cobblestone, 'B', Blocks.stone);
      addRecipeAuto(new ItemStack(ModBlocks.brick_light, 4), "FBF", "BFB", "FBF", 'F', Blocks.fence, 'B', Blocks.brick_block);
      addRecipeAuto(new ItemStack(ModBlocks.brick_asbestos, 2), " A ", "ABA", " A ", 'B', ModBlocks.brick_light, 'A', OreDictManager.ASBESTOS.ingot());
      addRecipeAuto(new ItemStack(ModBlocks.concrete, 4), "CC", "CC", 'C', ModBlocks.concrete_smooth);
      addRecipeAuto(new ItemStack(ModBlocks.concrete_pillar, 6), "CBC", "CBC", "CBC", 'C', ModBlocks.concrete_smooth, 'B', Blocks.iron_bars);
      addRecipeAuto(new ItemStack(ModBlocks.brick_concrete, 4), " C ", "CBC", " C ", 'C', ModBlocks.concrete_smooth, 'B', Items.clay_ball);
      addRecipeAuto(new ItemStack(ModBlocks.brick_concrete, 4), " C ", "CBC", " C ", 'C', ModBlocks.concrete, 'B', Items.clay_ball);
      addRecipeAuto(new ItemStack(ModBlocks.brick_concrete_mossy, 8), "CCC", "CVC", "CCC", 'C', ModBlocks.brick_concrete, 'V', Blocks.vine);
      addRecipeAuto(new ItemStack(ModBlocks.brick_concrete_cracked, 6), " C ", "C C", " C ", 'C', ModBlocks.brick_concrete);
      addRecipeAuto(new ItemStack(ModBlocks.brick_concrete_broken, 6), " C ", "C C", " C ", 'C', ModBlocks.brick_concrete_cracked);
      addRecipeAuto(new ItemStack(ModBlocks.ducrete, 4), "DD", "DD", 'D', ModBlocks.ducrete_smooth);
      addRecipeAuto(
         new ItemStack(ModBlocks.brick_ducrete, 4), "CDC", "DLD", "CDC", 'D', ModBlocks.ducrete_smooth, 'C', Items.clay_ball, 'L', ModItems.plate_lead
      );
      addRecipeAuto(new ItemStack(ModBlocks.brick_ducrete, 4), "CDC", "DLD", "CDC", 'D', ModBlocks.ducrete, 'C', Items.clay_ball, 'L', ModItems.plate_lead);
      addRecipeAuto(
         new ItemStack(ModBlocks.reinforced_ducrete, 4),
         "DSD",
         "SUS",
         "DSD",
         'D',
         ModBlocks.brick_ducrete,
         'S',
         ModItems.plate_steel,
         'U',
         OreDictManager.U238.billet()
      );
      addRecipeAuto(new ItemStack(ModBlocks.brick_obsidian, 4), "FBF", "BFB", "FBF", 'F', Blocks.iron_bars, 'B', Blocks.obsidian);
      addRecipeAuto(new ItemStack(ModBlocks.meteor_polished, 4), "CC", "CC", 'C', ModBlocks.block_meteor_broken);
      addRecipeAuto(new ItemStack(ModBlocks.meteor_pillar, 2), "C", "C", 'C', ModBlocks.meteor_polished);
      addRecipeAuto(new ItemStack(ModBlocks.meteor_brick, 4), "CC", "CC", 'C', ModBlocks.meteor_polished);
      addRecipeAuto(new ItemStack(ModBlocks.meteor_brick_mossy, 8), "CCC", "CVC", "CCC", 'C', ModBlocks.meteor_brick, 'V', Blocks.vine);
      addRecipeAuto(new ItemStack(ModBlocks.meteor_brick_cracked, 6), " C ", "C C", " C ", 'C', ModBlocks.meteor_brick);
      addRecipeAuto(
         new ItemStack(ModBlocks.meteor_battery, 1),
         "MSM",
         "MWM",
         "MSM",
         'M',
         ModBlocks.meteor_polished,
         'S',
         OreDictManager.STAR.block(),
         'W',
         OreDictManager.SA326.wireFine()
      );
      addRecipeAuto(new ItemStack(ModBlocks.tile_lab, 4), "CBC", "CBC", "CBC", 'C', Items.brick, 'B', OreDictManager.ASBESTOS.ingot());
      addRecipeAuto(new ItemStack(ModBlocks.tile_lab_cracked, 6), " C ", "C C", " C ", 'C', ModBlocks.tile_lab);
      addRecipeAuto(new ItemStack(ModBlocks.tile_lab_broken, 6), " C ", "C C", " C ", 'C', ModBlocks.tile_lab_cracked);
      addShapelessAuto(new ItemStack(ModBlocks.asphalt_light, 1), ModBlocks.asphalt, Items.glowstone_dust);
      addShapelessAuto(new ItemStack(ModBlocks.asphalt, 1), ModBlocks.asphalt_light);
      String[] dyes = new String[]{
         "Black", "Red", "Green", "Brown", "Blue", "Purple", "Cyan", "LightGray", "Gray", "Pink", "Lime", "Yellow", "LightBlue", "Magenta", "Orange", "White"
      };

      for (int i = 0; i < 16; i++) {
         String dyeName = "dye" + dyes[15 - i];
         addRecipeAuto(new ItemStack(ModBlocks.concrete_colored, 8, i), "CCC", "CDC", "CCC", 'C', ModBlocks.concrete_smooth, 'D', dyeName);
      }

      addShapelessAuto(new ItemStack(ModBlocks.concrete_smooth, 1), new ItemStack(ModBlocks.concrete_colored, 1, 32767));
      addShapelessAuto(new ItemStack(ModBlocks.concrete_smooth, 1), new ItemStack(ModBlocks.concrete_colored_ext, 1, 32767));
      String[] plateDyes = new String[]{
         "Black", "White", "Red", "Green", "LightGray", "Blue", "Purple", "Cyan", "Pink", "Lime", "Yellow", "LightBlue", "Magenta", "Orange"
      };

      for (int i = 0; i < 14; i++) {
         String dyeName = "dye" + plateDyes[i];
         addRecipeAuto(
            new ItemStack(ModBlocks.platemetal, 8, i + 1),
            "PPP",
            "PDP",
            "PPP",
            'P',
            new ItemStack(ModBlocks.platemetal, 1, PlatemetalType.BASE.ordinal()),
            'D',
            dyeName
         );
      }

      addShapelessAuto(new ItemStack(ModBlocks.platemetal, 1, PlatemetalType.BASE.ordinal()), new ItemStack(ModBlocks.platemetal, 1, 32767));
      addRecipeAuto(
         new ItemStack(ModBlocks.concrete_colored_ext, 6, EnumConcreteType.MACHINE.ordinal()),
         "CCC",
         "1 2",
         "CCC",
         'C',
         ModBlocks.concrete_smooth,
         '1',
         "dyeBrown",
         '2',
         "dyeGray"
      );
      addRecipeAuto(
         new ItemStack(ModBlocks.concrete_colored_ext, 6, EnumConcreteType.MACHINE_STRIPE.ordinal()),
         "CCC",
         "1 2",
         "CCC",
         'C',
         ModBlocks.concrete_smooth,
         '1',
         "dyeBrown",
         '2',
         "dyeBlack"
      );
      addRecipeAuto(
         new ItemStack(ModBlocks.concrete_colored_ext, 6, EnumConcreteType.INDIGO.ordinal()),
         "CCC",
         "1 2",
         "CCC",
         'C',
         ModBlocks.concrete_smooth,
         '1',
         "dyeBlue",
         '2',
         "dyePurple"
      );
      addRecipeAuto(
         new ItemStack(ModBlocks.concrete_colored_ext, 6, EnumConcreteType.PURPLE.ordinal()),
         "CCC",
         "1 2",
         "CCC",
         'C',
         ModBlocks.concrete_smooth,
         '1',
         "dyePurple",
         '2',
         "dyePurple"
      );
      addRecipeAuto(
         new ItemStack(ModBlocks.concrete_colored_ext, 6, EnumConcreteType.PINK.ordinal()),
         "CCC",
         "1 2",
         "CCC",
         'C',
         ModBlocks.concrete_smooth,
         '1',
         "dyePink",
         '2',
         "dyeRed"
      );
      addRecipeAuto(
         new ItemStack(ModBlocks.concrete_colored_ext, 6, EnumConcreteType.HAZARD.ordinal()),
         "CCC",
         "1 2",
         "CCC",
         'C',
         ModBlocks.concrete_smooth,
         '1',
         "dyeYellow",
         '2',
         "dyeBlack"
      );
      addRecipeAuto(
         new ItemStack(ModBlocks.concrete_colored_ext, 6, EnumConcreteType.SAND.ordinal()),
         "CCC",
         "1 2",
         "CCC",
         'C',
         ModBlocks.concrete_smooth,
         '1',
         "dyeYellow",
         '2',
         "dyeGray"
      );
      addRecipeAuto(
         new ItemStack(ModBlocks.concrete_colored_ext, 6, EnumConcreteType.BRONZE.ordinal()),
         "CCC",
         "1 2",
         "CCC",
         'C',
         ModBlocks.concrete_smooth,
         '1',
         "dyeOrange",
         '2',
         "dyeBrown"
      );
      addRecipeAuto(new ItemStack(ModBlocks.gneiss_tile, 4), "CC", "CC", 'C', ModBlocks.stone_gneiss);
      addRecipeAuto(new ItemStack(ModBlocks.gneiss_brick, 4), "CC", "CC", 'C', ModBlocks.gneiss_tile);
      addShapelessAuto(new ItemStack(ModBlocks.gneiss_chiseled, 1), ModBlocks.gneiss_tile);
      addRecipeAuto(new ItemStack(ModBlocks.depth_brick, 4), "CC", "CC", 'C', ModBlocks.stone_depth);
      addRecipeAuto(new ItemStack(ModBlocks.depth_tiles, 4), "CC", "CC", 'C', ModBlocks.depth_brick);
      addRecipeAuto(new ItemStack(ModBlocks.depth_nether_brick, 4), "CC", "CC", 'C', ModBlocks.stone_depth_nether);
      addRecipeAuto(new ItemStack(ModBlocks.depth_nether_tiles, 4), "CC", "CC", 'C', ModBlocks.depth_nether_brick);
      addRecipeAuto(new ItemStack(ModBlocks.basalt_polished, 4), "CC", "CC", 'C', ModBlocks.basalt_smooth);
      addRecipeAuto(new ItemStack(ModBlocks.basalt_brick, 4), "CC", "CC", 'C', ModBlocks.basalt_polished);
      addRecipeAuto(new ItemStack(ModBlocks.basalt_tiles, 4), "CC", "CC", 'C', ModBlocks.basalt_brick);
      addShapelessAuto(new ItemStack(ModBlocks.lightstone, 4), Blocks.stone, Blocks.stone, Blocks.stone, ModItems.powder_limestone);
      addRecipeAuto(new ItemStack(ModBlocks.lightstone, 4, LightstoneType.TILE.ordinal()), "CC", "CC", 'C', new ItemStack(ModBlocks.lightstone, 1, 0));
      addRecipeAuto(
         new ItemStack(ModBlocks.lightstone, 4, LightstoneType.BRICKS.ordinal()),
         "CC",
         "CC",
         'C',
         new ItemStack(ModBlocks.lightstone, 1, LightstoneType.TILE.ordinal())
      );
      addShapelessAuto(
         new ItemStack(ModBlocks.lightstone, 1, LightstoneType.BRICKS_CHISELED.ordinal()),
         new ItemStack(ModBlocks.lightstone, 1, LightstoneType.BRICKS.ordinal())
      );
      addShapelessAuto(new ItemStack(ModBlocks.lightstone, 1, LightstoneType.CHISELED.ordinal()), ModBlocks.lightstone);
      addRecipeAuto(
         new ItemStack(Item.getItemFromBlock(ModBlocks.reinforced_brick), 4), "FBF", "BFB", "FBF", 'F', Blocks.iron_bars, 'B', ModBlocks.brick_concrete
      );
      addRecipeAuto(
         new ItemStack(Item.getItemFromBlock(ModBlocks.brick_compound), 4),
         "FBF",
         "BTB",
         "FBF",
         'F',
         OreDictManager.STEEL.bolt(),
         'B',
         ModBlocks.reinforced_brick,
         'T',
         OreDictManager.ANY_TAR.any()
      );
      addRecipeAuto(new ItemStack(Item.getItemFromBlock(ModBlocks.reinforced_glass), 4), "FBF", "BFB", "FBF", 'F', Blocks.iron_bars, 'B', Blocks.glass);
      addRecipeAuto(new ItemStack(Item.getItemFromBlock(ModBlocks.reinforced_glass_pane), 16), "   ", "GGG", "GGG", 'G', ModBlocks.reinforced_glass);
      addRecipeAuto(new ItemStack(Item.getItemFromBlock(ModBlocks.reinforced_laminate_pane), 16), "   ", "LLL", "LLL", 'L', ModBlocks.reinforced_laminate);
      addRecipeAuto(new ItemStack(Item.getItemFromBlock(ModBlocks.reinforced_light), 1), "FFF", "FBF", "FFF", 'F', Blocks.iron_bars, 'B', Blocks.glowstone);
      addRecipeAuto(
         new ItemStack(Item.getItemFromBlock(ModBlocks.reinforced_lamp_off), 1), "FFF", "FBF", "FFF", 'F', Blocks.iron_bars, 'B', Blocks.redstone_lamp
      );
      addRecipeAuto(new ItemStack(Item.getItemFromBlock(ModBlocks.reinforced_sand), 4), "FBF", "BFB", "FBF", 'F', Blocks.iron_bars, 'B', Blocks.sandstone);
      addShapelessAuto(
         new ItemStack(ModBlocks.lamp_tritium_green_off, 1), "blockGlass", OreDictManager.P_RED.dust(), Fluids.TRITIUM.getDict(1000), OreDictManager.S.dust()
      );
      addShapelessAuto(
         new ItemStack(ModBlocks.lamp_tritium_blue_off, 1), "blockGlass", OreDictManager.P_RED.dust(), Fluids.TRITIUM.getDict(1000), OreDictManager.AL.dust()
      );
      addRecipeAuto(new ItemStack(ModBlocks.lantern, 1), "PGP", " S ", " S ", 'P', "paneGlass", 'G', Items.glowstone_dust, 'S', ModBlocks.steel_beam);
      addRecipeAuto(
         new ItemStack(ModBlocks.spotlight_incandescent, 8),
         "G",
         "T",
         "I",
         'G',
         "paneGlass",
         'T',
         OreDictManager.W.wireFine(),
         'I',
         OreDictManager.IRON.ingot()
      );
      addRecipeAuto(new ItemStack(ModBlocks.spotlight_fluoro, 8), "G", "M", "A", 'G', "paneGlass", 'M', ModItems.ingot_mercury, 'A', ModItems.plate_aluminium);
      addRecipeAuto(
         new ItemStack(ModBlocks.spotlight_halogen, 8), "G", "B", "S", 'G', "paneGlass", 'B', ModItems.powder_bromine, 'S', OreDictManager.STEEL.plate()
      );
      addRecipeAuto(
         new ItemStack(ModBlocks.floodlight, 2),
         "CSC",
         "TST",
         "G G",
         'C',
         DictFrame.fromOne(ModItems.circuit, EnumCircuitType.CAPACITOR),
         'S',
         OreDictManager.STEEL.plate(),
         'T',
         ModItems.coil_tungsten,
         'G',
         "paneGlass"
      );
      addRecipeAuto(new ItemStack(ModBlocks.barbed_wire, 16), "AIA", "I I", "AIA", 'A', OreDictManager.STEEL.wireFine(), 'I', OreDictManager.IRON.ingot());
      addRecipeAuto(new ItemStack(ModBlocks.barbed_wire_fire, 8), "BBB", "BIB", "BBB", 'B', ModBlocks.barbed_wire, 'I', OreDictManager.P_RED.dust());
      addRecipeAuto(new ItemStack(ModBlocks.barbed_wire_poison, 8), "BBB", "BIB", "BBB", 'B', ModBlocks.barbed_wire, 'I', ModItems.powder_poison);
      addRecipeAuto(
         new ItemStack(ModBlocks.barbed_wire_acid, 8),
         "BBB",
         "BIB",
         "BBB",
         'B',
         ModBlocks.barbed_wire,
         'I',
         new ItemStack(ModItems.fluid_tank_full, 1, Fluids.PEROXIDE.getID())
      );
      addRecipeAuto(new ItemStack(ModBlocks.barbed_wire_wither, 8), "BBB", "BIB", "BBB", 'B', ModBlocks.barbed_wire, 'I', new ItemStack(Items.skull, 1, 1));
      addRecipeAuto(
         new ItemStack(ModBlocks.barbed_wire_ultradeath, 4),
         "BCB",
         "CIC",
         "BCB",
         'B',
         ModBlocks.barbed_wire,
         'C',
         ModItems.powder_yellowcake,
         'I',
         ModItems.nuclear_waste
      );
      addShapelessAuto(new ItemStack(ModBlocks.sandbags, 4), ModItems.plate_polymer, "sand", "sand", "sand");
      addRecipeAuto(
         new ItemStack(Item.getItemFromBlock(ModBlocks.tape_recorder), 4), "TST", "SSS", 'T', OreDictManager.W.ingot(), 'S', OreDictManager.STEEL.ingot()
      );
      addRecipeAuto(new ItemStack(Item.getItemFromBlock(ModBlocks.steel_poles), 16), "S S", "SSS", "S S", 'S', OreDictManager.STEEL.ingot());
      addRecipeAuto(
         new ItemStack(Item.getItemFromBlock(ModBlocks.pole_top), 1),
         "T T",
         "TRT",
         "BBB",
         'T',
         OreDictManager.W.ingot(),
         'B',
         OreDictManager.BE.ingot(),
         'R',
         OreDictManager.MINGRADE.ingot()
      );
      addRecipeAuto(
         new ItemStack(Item.getItemFromBlock(ModBlocks.pole_satellite_receiver), 1),
         "SS ",
         "SCR",
         "SS ",
         'S',
         OreDictManager.STEEL.ingot(),
         'C',
         DictFrame.fromOne(ModItems.circuit, EnumCircuitType.VACUUM_TUBE),
         'R',
         OreDictManager.MINGRADE.wireFine()
      );
      addRecipeAuto(new ItemStack(Item.getItemFromBlock(ModBlocks.steel_beam), 8), "S", "S", "S", 'S', OreDictManager.STEEL.ingot());
      addRecipeAuto(new ItemStack(Item.getItemFromBlock(ModBlocks.steel_wall), 4), "SSS", "SSS", 'S', OreDictManager.STEEL.ingot());
      addShapelessAuto(new ItemStack(Item.getItemFromBlock(ModBlocks.steel_corner)), ModBlocks.steel_wall, ModBlocks.steel_wall);
      addRecipeAuto(new ItemStack(Item.getItemFromBlock(ModBlocks.steel_roof), 2), "SSS", 'S', OreDictManager.STEEL.ingot());
      addRecipeAuto(new ItemStack(Item.getItemFromBlock(ModBlocks.steel_scaffold), 8), "SSS", " S ", "SSS", 'S', OreDictManager.STEEL.ingot());
      addRecipeAuto(new ItemStack(Item.getItemFromBlock(ModBlocks.steel_beam), 8), "S", "S", "S", 'S', ModBlocks.steel_scaffold);
      addRecipeAuto(new ItemStack(Item.getItemFromBlock(ModBlocks.chain), 8), "S", "S", "S", 'S', ModBlocks.steel_beam);
      addRecipeAuto(new ItemStack(Item.getItemFromBlock(ModBlocks.steel_grate), 4), "SS", "SS", 'S', ModBlocks.steel_beam);
      addRecipeAuto(new ItemStack(Item.getItemFromBlock(ModBlocks.steel_grate_wide), 4), "SS", 'S', ModBlocks.steel_grate);
      addRecipeAuto(new ItemStack(Item.getItemFromBlock(ModBlocks.steel_grate), 1), "SS", 'S', ModBlocks.steel_grate_wide);
      addRecipeAuto(new ItemStack(ModBlocks.rebar, 8), "BB", "BB", 'B', OreDictManager.STEEL.bolt());
      addRecipeAuto(new ItemStack(ModBlocks.steel_scaffold, 8, 0), "SSS", "SDS", "SSS", 'S', ModBlocks.steel_scaffold, 'D', "dyeGray");
      addRecipeAuto(new ItemStack(ModBlocks.steel_scaffold, 8, 1), "SSS", "SDS", "SSS", 'S', ModBlocks.steel_scaffold, 'D', "dyeRed");
      addRecipeAuto(new ItemStack(ModBlocks.steel_scaffold, 8, 2), "SSS", "SDS", "SSS", 'S', ModBlocks.steel_scaffold, 'D', "dyeWhite");
      addRecipeAuto(new ItemStack(ModBlocks.steel_scaffold, 8, 3), "SSS", "SDS", "SSS", 'S', ModBlocks.steel_scaffold, 'D', "dyeYellow");
      addRecipeAuto(new ItemStack(ModBlocks.wood_barrier, 8), "SFS", "SFS", 'S', "slabWood", 'F', Blocks.fence);
      addRecipeAuto(DictFrame.fromOne(ModBlocks.wood_structure, EnumWoodStructure.ROOF, 16), "SSS", "F F", 'S', "slabWood", 'F', Blocks.fence);
      addRecipeAuto(DictFrame.fromOne(ModBlocks.wood_structure, EnumWoodStructure.CEILING, 16), "F F", "SSS", 'S', "slabWood", 'F', Blocks.fence);
      addRecipeAuto(DictFrame.fromOne(ModBlocks.wood_structure, EnumWoodStructure.SCAFFOLD, 4), "SSS", "F F", "F F", 'S', "slabWood", 'F', Blocks.fence);
      reg2();
   }

   public static void reg2() {
      addRecipeAuto(new ItemStack(ModBlocks.book_guide, 1), "IBI", "LBL", "IBI", 'B', Items.book, 'I', "dyeBlack", 'L', "dyeBlue");
      addRecipeAuto(
         new ItemStack(ModBlocks.rail_wood, 16), "S S", "SRS", "S S", 'S', Items.stick, 'R', DictFrame.fromOne(ModItems.plant_item, EnumPlantType.ROPE)
      );
      addRecipeAuto(new ItemStack(ModBlocks.rail_narrow, 64), "S S", "S S", "S S", 'S', ModBlocks.steel_beam);
      addRecipeAuto(new ItemStack(ModBlocks.rail_highspeed, 16), "S S", "SIS", "S S", 'S', OreDictManager.STEEL.ingot(), 'I', OreDictManager.IRON.plate());
      addRecipeAuto(
         new ItemStack(ModBlocks.rail_booster, 6),
         "S S",
         "CIC",
         "SRS",
         'S',
         OreDictManager.STEEL.ingot(),
         'I',
         OreDictManager.IRON.plate(),
         'R',
         OreDictManager.MINGRADE.ingot(),
         'C',
         ModItems.coil_copper
      );
      addRecipeAuto(
         new ItemStack(Item.getItemFromBlock(ModBlocks.bomb_multi), 1),
         "AAD",
         "CHF",
         "AAD",
         'A',
         OreDictManager.AL.wireFine(),
         'C',
         DictFrame.fromOne(ModItems.circuit, EnumCircuitType.BASIC),
         'H',
         OreDictManager.AL.shell(),
         'F',
         ModItems.fins_quad_titanium,
         'D',
         "dyeWhite"
      );
      addShapelessAuto(new ItemStack(ModItems.powder_ice, 4), Items.snowball, OreDictManager.KNO.dust(), OreDictManager.REDSTONE.dust());
      addShapelessAuto(new ItemStack(ModItems.powder_poison, 4), Items.spider_eye, OreDictManager.REDSTONE.dust(), OreDictManager.NETHERQUARTZ.gem());
      addShapelessAuto(new ItemStack(ModItems.pellet_gas, 2), Items.water_bucket, "dustGlowstone", OreDictManager.STEEL.plate());
      addRecipeAuto(new ItemStack(ModItems.flame_pony, 1), " O ", "DPD", " O ", 'D', "dyePink", 'O', "dyeYellow", 'P', Items.paper);
      addRecipeAuto(new ItemStack(ModItems.flame_conspiracy, 1), " S ", "STS", " S ", 'S', Fluids.KEROSENE.getDict(1000), 'T', OreDictManager.STEEL.ingot());
      addRecipeAuto(new ItemStack(ModItems.flame_politics, 1), " I ", "IPI", " I ", 'P', Items.paper, 'I', "dyeBlack");
      addRecipeAuto(new ItemStack(ModItems.flame_opinion, 1), " R ", "RPR", " R ", 'P', Items.paper, 'R', "dyeRed");
      addRecipeAuto(
         new ItemStack(ModItems.solid_fuel_presto, 1), " P ", "SRS", " P ", 'P', Items.paper, 'S', ModItems.solid_fuel, 'R', OreDictManager.REDSTONE.dust()
      );
      addShapelessAuto(
         new ItemStack(ModItems.solid_fuel_presto_triplet, 1),
         ModItems.solid_fuel_presto,
         ModItems.solid_fuel_presto,
         ModItems.solid_fuel_presto,
         ModItems.ball_dynamite
      );
      addRecipeAuto(
         new ItemStack(ModItems.solid_fuel_presto_bf, 1),
         " P ",
         "SRS",
         " P ",
         'P',
         Items.paper,
         'S',
         ModItems.solid_fuel_bf,
         'R',
         OreDictManager.REDSTONE.dust()
      );
      addShapelessAuto(
         new ItemStack(ModItems.solid_fuel_presto_triplet_bf, 1),
         ModItems.solid_fuel_presto_bf,
         ModItems.solid_fuel_presto_bf,
         ModItems.solid_fuel_presto_bf,
         ModItems.ingot_c4
      );
      addRecipeAuto(
         new ItemStack(Item.getItemFromBlock(ModBlocks.flame_war), 1),
         "WHW",
         "CTP",
         "WOW",
         'W',
         Item.getItemFromBlock(Blocks.planks),
         'T',
         Item.getItemFromBlock(Blocks.tnt),
         'H',
         ModItems.flame_pony,
         'C',
         ModItems.flame_conspiracy,
         'P',
         ModItems.flame_politics,
         'O',
         ModItems.flame_opinion
      );
      addRecipeAuto(new ItemStack(ModBlocks.det_cord, 4), " P ", "PGP", " P ", 'P', Items.paper, 'G', Items.gunpowder);
      addRecipeAuto(
         new ItemStack(ModBlocks.det_charge, 1),
         "PDP",
         "DTD",
         "PDP",
         'P',
         OreDictManager.STEEL.plate(),
         'D',
         ModBlocks.det_cord,
         'T',
         OreDictManager.ANY_PLASTICEXPLOSIVE.ingot()
      );
      addRecipeAuto(
         new ItemStack(ModBlocks.det_nuke, 1),
         "PFP",
         "DCD",
         "PFP",
         'P',
         ModItems.neutron_reflector,
         'D',
         ModBlocks.det_charge,
         'C',
         ModItems.man_core,
         'F',
         DictFrame.fromOne(ModItems.circuit, EnumCircuitType.CONTROLLER)
      );
      addRecipeAuto(new ItemStack(ModBlocks.det_miner, 4), "FFF", "ITI", "ITI", 'F', Items.flint, 'I', OreDictManager.IRON.plate(), 'T', ModItems.ball_dynamite);
      addRecipeAuto(
         new ItemStack(ModBlocks.det_miner, 12),
         "FFF",
         "ITI",
         "ITI",
         'F',
         Items.flint,
         'I',
         OreDictManager.STEEL.plate(),
         'T',
         OreDictManager.ANY_PLASTICEXPLOSIVE.ingot()
      );
      addRecipeAuto(
         new ItemStack(ModBlocks.emp_bomb, 1),
         "LML",
         "LCL",
         "LML",
         'L',
         OreDictManager.PB.plate(),
         'M',
         ModItems.magnetron,
         'C',
         DictFrame.fromOne(ModItems.circuit, EnumCircuitType.ADVANCED)
      );
      addShapelessAuto(
         new ItemStack(ModBlocks.charge_dynamite, 1), ModItems.stick_dynamite, ModItems.stick_dynamite, ModItems.stick_dynamite, ModItems.ducttape
      );
      addRecipeAuto(new ItemStack(ModBlocks.charge_miner, 1), " F ", "FCF", " F ", 'F', Items.flint, 'C', ModBlocks.charge_dynamite);
      addShapelessAuto(new ItemStack(ModBlocks.charge_semtex, 1), ModItems.stick_semtex, ModItems.stick_semtex, ModItems.stick_semtex, ModItems.ducttape);
      addShapelessAuto(new ItemStack(ModBlocks.charge_c4, 1), ModItems.stick_c4, ModItems.stick_c4, ModItems.stick_c4, ModItems.ducttape);
      addRecipeAuto(
         new ItemStack(ModItems.hev_battery, 4),
         " W ",
         "IEI",
         "ICI",
         'W',
         OreDictManager.GOLD.wireFine(),
         'I',
         ModItems.plate_polymer,
         'E',
         OreDictManager.REDSTONE.dust(),
         'C',
         OreDictManager.CO.dust()
      );
      addRecipeAuto(
         new ItemStack(ModItems.hev_battery, 4),
         " W ",
         "ICI",
         "IEI",
         'W',
         OreDictManager.GOLD.wireFine(),
         'I',
         ModItems.plate_polymer,
         'E',
         OreDictManager.REDSTONE.dust(),
         'C',
         OreDictManager.CO.dust()
      );
      addShapelessAuto(new ItemStack(ModItems.hev_battery, 1), ModBlocks.hev_battery);
      addShapelessAuto(new ItemStack(ModBlocks.hev_battery, 1), ModItems.hev_battery);
      addShapelessAuto(ItemBattery.getFullBattery(ModItems.battery_potato), Items.potato, OreDictManager.AL.wireFine(), OreDictManager.CU.wireFine());
      addShapelessAuto(
         ItemBattery.getFullBattery(ModItems.battery_potatos),
         ItemBattery.getFullBattery(ModItems.battery_potato),
         ModItems.turret_chip,
         OreDictManager.REDSTONE.dust()
      );
      addRecipeAuto(new ItemStack(ModItems.wiring_red_copper, 1), "PPP", "PIP", "PPP", 'P', OreDictManager.STEEL.plate(), 'I', OreDictManager.STEEL.ingot());
      addRecipeAuto(
         new ItemStack(ModItems.jetpack_tank, 1),
         " S ",
         "BKB",
         " S ",
         'S',
         OreDictManager.STEEL.plate(),
         'B',
         OreDictManager.STEEL.bolt(),
         'K',
         Fluids.KEROSENE.getDict(1000)
      );
      addShapelessAuto(new ItemStack(ModItems.gun_kit_1, 1), OreDictManager.ANY_RUBBER.ingot(), Fluids.WOODOIL.getDict(1000), OreDictManager.IRON.ingot());
      addShapelessAuto(new ItemStack(ModItems.gun_kit_2, 1), ModItems.gun_kit_1, ModItems.wrench, ModItems.ducttape, Fluids.LUBRICANT.getDict(1000));
      addRecipeAuto(
         new ItemStack(ModItems.igniter, 1),
         " W",
         "SC",
         "CE",
         'S',
         OreDictManager.STEEL.plate(),
         'W',
         OreDictManager.SA326.wireFine(),
         'C',
         DictFrame.fromOne(ModItems.circuit, EnumCircuitType.ADVANCED),
         'E',
         OreDictManager.EUPH.ingot()
      );
      addRecipeAuto(
         new ItemStack(ModItems.watch, 1),
         "LYL",
         "EWE",
         "LYL",
         'E',
         OreDictManager.EUPH.ingot(),
         'L',
         "dyeBlue",
         'W',
         Items.clock,
         'Y',
         ModItems.billet_yharonite
      );
      addRecipeAuto(new ItemStack(ModItems.key, 1), "  B", " B ", "P  ", 'P', OreDictManager.STEEL.plate(), 'B', OreDictManager.STEEL.bolt());
      addRecipeAuto(
         new ItemStack(ModItems.key_kit, 1),
         "PKP",
         "DTD",
         "PKP",
         'P',
         OreDictManager.GOLD.plate(),
         'K',
         ModItems.key,
         'D',
         OreDictManager.DESH.dust(),
         'T',
         "ntmscrewdriver"
      );
      addRecipeAuto(
         new ItemStack(ModItems.key_red, 1),
         "RCA",
         "CIC",
         "KCR",
         'R',
         "dyeRed",
         'C',
         OreDictManager.STAR.wireDense(),
         'A',
         ModItems.gem_alexandrite,
         'I',
         ModItems.ingot_chainsteel,
         'K',
         ModItems.key
      );
      addRecipeAuto(new ItemStack(ModItems.pin, 1), "W ", " W", " W", 'W', OreDictManager.CU.wireFine());
      addRecipeAuto(new ItemStack(ModItems.padlock_rusty, 1), "I", "B", "I", 'I', OreDictManager.IRON.ingot(), 'B', OreDictManager.STEEL.bolt());
      addRecipeAuto(new ItemStack(ModItems.padlock, 1), " P ", "PBP", "PPP", 'P', OreDictManager.STEEL.plate(), 'B', OreDictManager.STEEL.bolt());
      addRecipeAuto(
         new ItemStack(ModItems.padlock_reinforced, 1),
         " P ",
         "PBP",
         "PDP",
         'P',
         OreDictManager.DURA.plate(),
         'D',
         ModItems.plate_desh,
         'B',
         OreDictManager.DURA.bolt()
      );
      addRecipeAuto(
         new ItemStack(ModItems.padlock_unbreakable, 1),
         " P ",
         "PBP",
         "PDP",
         'P',
         OreDictManager.BIGMT.plate(),
         'D',
         OreDictManager.DIAMOND.gem(),
         'B',
         OreDictManager.DURA.bolt()
      );
      addRecipeAuto(new ItemStack(ModItems.record_lc, 1), " S ", "SDS", " S ", 'S', OreDictManager.ANY_PLASTIC.ingot(), 'D', OreDictManager.LAPIS.dust());
      addRecipeAuto(new ItemStack(ModItems.record_ss, 1), " S ", "SDS", " S ", 'S', OreDictManager.ANY_PLASTIC.ingot(), 'D', OreDictManager.MINGRADE.dust());
      addRecipeAuto(new ItemStack(ModItems.record_vc, 1), " S ", "SDS", " S ", 'S', OreDictManager.ANY_PLASTIC.ingot(), 'D', OreDictManager.CMB.dust());
      addRecipeAuto(
         new ItemStack(ModItems.polaroid, 1),
         " C ",
         "RPY",
         " B ",
         'B',
         OreDictManager.LAPIS.dust(),
         'C',
         OreDictManager.COAL.dust(),
         'R',
         OreDictManager.MINGRADE.dust(),
         'Y',
         OreDictManager.GOLD.dust(),
         'P',
         Items.paper
      );
      addShapelessAuto(
         new ItemStack(ModItems.crystal_horn, 1),
         OreDictManager.NP237.dust(),
         OreDictManager.I.dust(),
         OreDictManager.TH232.dust(),
         OreDictManager.AT.dust(),
         OreDictManager.ND.dust(),
         OreDictManager.CS.dust(),
         ModBlocks.block_meteor,
         ModBlocks.gravel_obsidian,
         Items.water_bucket
      );
      addShapelessAuto(
         new ItemStack(ModItems.crystal_charred, 1),
         OreDictManager.ST.dust(),
         OreDictManager.CO.dust(),
         OreDictManager.BR.dust(),
         OreDictManager.NB.dust(),
         OreDictManager.TS.dust(),
         OreDictManager.CE.dust(),
         ModBlocks.block_meteor,
         OreDictManager.AL.block(),
         Items.water_bucket
      );
      addRecipeAuto(
         new ItemStack(ModBlocks.crystal_virus, 1),
         "STS",
         "THT",
         "STS",
         'S',
         ModItems.particle_strange,
         'T',
         OreDictManager.W.dust(),
         'H',
         ModItems.crystal_horn
      );
      addRecipeAuto(
         new ItemStack(ModBlocks.crystal_pulsar, 32), "STS", "THT", "STS", 'S', ModItems.cell_uf6, 'T', OreDictManager.AL.dust(), 'H', ModItems.crystal_charred
      );
      addRecipeAuto(new ItemStack(ModBlocks.fluid_duct_neo, 8, 0), "SAS", "   ", "SAS", 'S', OreDictManager.STEEL.plate(), 'A', OreDictManager.AL.plate());
      addRecipeAuto(new ItemStack(ModBlocks.fluid_duct_neo, 8, 1), "IAI", "   ", "IAI", 'I', OreDictManager.IRON.plate(), 'A', OreDictManager.AL.plate());
      addRecipeAuto(new ItemStack(ModBlocks.fluid_duct_neo, 8, 2), "ASA", "   ", "ASA", 'S', OreDictManager.STEEL.plate(), 'A', OreDictManager.AL.plate());
      addRecipeAuto(new ItemStack(ModBlocks.fluid_duct_paintable, 8), "SAS", "A A", "SAS", 'S', OreDictManager.STEEL.ingot(), 'A', OreDictManager.AL.plate());
      addRecipeAuto(
         new ItemStack(ModBlocks.fluid_duct_paintable_block_exhaust, 8), "SAS", "A A", "SAS", 'S', OreDictManager.IRON.ingot(), 'A', ModItems.plate_polymer
      );
      addShapelessAuto(
         new ItemStack(ModBlocks.fluid_duct_gauge),
         ModBlocks.fluid_duct_paintable,
         OreDictManager.STEEL.ingot(),
         DictFrame.fromOne(ModItems.circuit, EnumCircuitType.BASIC)
      );
      addRecipeAuto(new ItemStack(ModBlocks.fluid_valve, 1), "S", "W", 'S', Blocks.lever, 'W', ModBlocks.fluid_duct_paintable);
      addRecipeAuto(new ItemStack(ModBlocks.fluid_switch, 1), "S", "W", 'S', OreDictManager.REDSTONE.dust(), 'W', ModBlocks.fluid_duct_paintable);
      addRecipeAuto(
         new ItemStack(ModBlocks.fluid_counter_valve, 1), "S", "W", 'S', DictFrame.fromOne(ModItems.circuit, EnumCircuitType.CHIP), 'W', ModBlocks.fluid_switch
      );
      addRecipeAuto(
         new ItemStack(ModBlocks.flow_control_pump, 1),
         " G ",
         "SMS",
         " G ",
         'S',
         OreDictManager.STEEL.shell(),
         'G',
         OreDictManager.GRAPHITE.ingot(),
         'M',
         ModItems.motor
      );
      addRecipeAuto(new ItemStack(ModBlocks.pneumatic_tube, 8), "CRC", 'C', OreDictManager.CU.plateCast(), 'R', OreDictManager.ANY_RUBBER.ingot());
      addRecipeAuto(new ItemStack(ModBlocks.pneumatic_tube, 24), "CRC", 'C', OreDictManager.CU.plateWelded(), 'R', OreDictManager.ANY_RUBBER.ingot());
      addRecipeAuto(new ItemStack(ModBlocks.pneumatic_tube_paintable, 4), "SAS", "A A", "SAS", 'S', OreDictManager.STEEL.plate(), 'A', ModBlocks.pneumatic_tube);
      addRecipeAuto(new ItemStack(ModBlocks.pipe_anchor, 2), "P", "P", "S", 'P', OreDictManager.STEEL.pipe(), 'S', OreDictManager.STEEL.ingot());
      addRecipeAuto(new ItemStack(ModBlocks.pipe_anchor_exhaust, 2), "P", "P", "S", 'P', OreDictManager.IRON.pipe(), 'S', ModItems.plate_polymer);
      addRecipeAuto(
         new ItemStack(ModBlocks.pipe_anchor_pneumatic, 2), "P", "P", "S", 'P', OreDictManager.CU.plateWelded(), 'S', OreDictManager.ANY_RUBBER.ingot()
      );
      addRecipeAuto(new ItemStack(ModItems.template_folder, 1), "LPL", "BPB", "LPL", 'P', Items.paper, 'L', "dye", 'B', "dye");
      addRecipeAuto(new ItemStack(ModItems.pellet_antimatter, 1), "###", "###", "###", '#', ModItems.cell_antimatter);
      addRecipeAuto(
         new ItemStack(ModItems.fluid_tank_empty, 8), "121", "1G1", "121", '1', OreDictManager.AL.plate(), '2', OreDictManager.IRON.plate(), 'G', "paneGlass"
      );
      addRecipeAuto(
         new ItemStack(ModItems.fluid_tank_lead_empty, 4),
         "LUL",
         "LTL",
         "LUL",
         'L',
         OreDictManager.PB.plate(),
         'U',
         OreDictManager.U238.billet(),
         'T',
         ModItems.fluid_tank_empty
      );
      addRecipeAuto(
         new ItemStack(ModItems.fluid_barrel_empty, 2),
         "121",
         "1G1",
         "121",
         '1',
         OreDictManager.STEEL.plate(),
         '2',
         OreDictManager.AL.plate(),
         'G',
         "paneGlass"
      );
      if (!GeneralConfig.enable528) {
         addRecipeAuto(
            new ItemStack(ModItems.inf_water, 1),
            "222",
            "131",
            "222",
            '1',
            Fluids.WATER.getDict(1000),
            '2',
            OreDictManager.AL.plate(),
            '3',
            OreDictManager.DIAMOND.gem()
         );
         addRecipeAuto(
            new ItemStack(ModItems.inf_water_mk2, 1),
            "BPB",
            "PTP",
            "BPB",
            'B',
            ModItems.inf_water,
            'P',
            OreDictManager.STEEL.pipe(),
            'T',
            OreDictManager.STEEL.shell()
         );
      }

      addRecipeAuto(
         new ItemStack(ModItems.piston_selenium, 1),
         "SSS",
         "STS",
         " D ",
         'S',
         OreDictManager.STEEL.plate(),
         'T',
         OreDictManager.W.ingot(),
         'D',
         OreDictManager.DURA.bolt()
      );
      addShapelessAuto(new ItemStack(ModItems.catalyst_clay), OreDictManager.IRON.dust(), Items.clay_ball);
      addRecipeAuto(
         new ItemStack(ModItems.singularity_spark, 1),
         "XAX",
         "BCB",
         "XAX",
         'X',
         ModItems.plate_dineutronium,
         'A',
         ModItems.singularity_counter_resonant,
         'B',
         ModItems.singularity_super_heated,
         'C',
         ModItems.black_hole
      );
      addRecipeAuto(
         new ItemStack(ModItems.singularity_spark, 1),
         "XBX",
         "ACA",
         "XBX",
         'X',
         ModItems.plate_dineutronium,
         'A',
         ModItems.singularity_counter_resonant,
         'B',
         ModItems.singularity_super_heated,
         'C',
         ModItems.black_hole
      );
      addRecipeAuto(
         new ItemStack(ModItems.ams_core_sing, 1),
         "EAE",
         "ASA",
         "EAE",
         'E',
         ModItems.plate_euphemium,
         'A',
         ModItems.cell_anti_schrabidium,
         'S',
         ModItems.singularity
      );
      addRecipeAuto(
         new ItemStack(ModItems.ams_core_wormhole, 1),
         "DPD",
         "PSP",
         "DPD",
         'D',
         ModItems.plate_dineutronium,
         'P',
         ModItems.powder_spark_mix,
         'S',
         ModItems.singularity
      );
      addRecipeAuto(
         new ItemStack(ModItems.ams_core_eyeofharmony, 1),
         "ALA",
         "LSL",
         "ALA",
         'A',
         ModItems.plate_dalekanium,
         'L',
         new ItemStack(ModItems.fluid_barrel_full, 1, Fluids.LAVA.getID()),
         'S',
         ModItems.black_hole
      );
      addRecipeAuto(
         new ItemStack(ModItems.ams_core_thingy),
         "NSN",
         "NGN",
         "G G",
         'N',
         OreDictManager.GOLD.nugget(),
         'G',
         OreDictManager.GOLD.ingot(),
         'S',
         new ItemStack(ModItems.battery_pack, 1, EnumBatteryPack.BATTERY_QUANTUM.ordinal())
      );
      addRecipeAuto(
         new ItemStack(ModItems.photo_panel),
         " G ",
         "IPI",
         " C ",
         'G',
         "paneGlass",
         'I',
         ModItems.plate_polymer,
         'P',
         OreDictManager.SI.billet(),
         'C',
         DictFrame.fromOne(ModItems.circuit, EnumCircuitType.PCB)
      );
      addRecipeAuto(
         new ItemStack(ModBlocks.machine_satlinker),
         "PSP",
         "SCS",
         "PSP",
         'P',
         OreDictManager.ANY_RESISTANTALLOY.ingot(),
         'S',
         OreDictManager.ANY_PLASTIC.ingot(),
         'C',
         ModItems.sat_chip
      );
      addRecipeAuto(
         new ItemStack(ModBlocks.machine_tape_drive),
         "PPP",
         "CCC",
         "PPP",
         'P',
         OreDictManager.ANY_PLASTIC.ingot(),
         'C',
         DictFrame.fromOne(ModItems.circuit, EnumCircuitType.PCB)
      );
      addRecipeAuto(
         new ItemStack(ModBlocks.machine_keyforge),
         "PCP",
         "WSW",
         "WSW",
         'P',
         OreDictManager.STEEL.plate(),
         'S',
         OreDictManager.W.ingot(),
         'C',
         ModItems.padlock,
         'W',
         "plankWood"
      );
      addShapelessAuto(new ItemStack(ModItems.geiger_counter), ModBlocks.geiger);
      addRecipeAuto(
         new ItemStack(ModItems.sat_coord),
         "SII",
         "SCA",
         "SPP",
         'I',
         OreDictManager.STEEL.ingot(),
         'S',
         OreDictManager.STAR.ingot(),
         'P',
         ModItems.plate_polymer,
         'C',
         ModItems.sat_chip,
         'A',
         DictFrame.fromOne(ModItems.circuit, EnumCircuitType.ADVANCED)
      );
      addRecipeAuto(
         new ItemStack(ModBlocks.machine_transformer),
         "SCS",
         "MDM",
         "SCS",
         'S',
         OreDictManager.IRON.ingot(),
         'D',
         OreDictManager.MINGRADE.ingot(),
         'M',
         ModItems.coil_copper,
         'C',
         DictFrame.fromOne(ModItems.circuit, EnumCircuitType.CAPACITOR)
      );
      addRecipeAuto(
         new ItemStack(ModBlocks.radiobox),
         "PLP",
         "PSP",
         "PLP",
         'P',
         OreDictManager.STEEL.plate(),
         'S',
         ModItems.ring_starmetal,
         'C',
         ModItems.fusion_core,
         'L',
         OreDictManager.DURA.plate()
      );
      addRecipeAuto(
         new ItemStack(ModBlocks.radiorec),
         "  W",
         "PCP",
         "PIP",
         'W',
         OreDictManager.CU.wireFine(),
         'P',
         OreDictManager.STEEL.plate(),
         'C',
         DictFrame.fromOne(ModItems.circuit, EnumCircuitType.VACUUM_TUBE),
         'I',
         OreDictManager.ANY_PLASTIC.ingot()
      );
      addRecipeAuto(
         new ItemStack(ModItems.jackt), "S S", "LIL", "LIL", 'S', OreDictManager.STEEL.plate(), 'L', Items.leather, 'I', OreDictManager.ANY_RUBBER.ingot()
      );
      addRecipeAuto(
         new ItemStack(ModItems.jackt2), "S S", "LIL", "III", 'S', OreDictManager.STEEL.plate(), 'L', Items.leather, 'I', OreDictManager.ANY_RUBBER.ingot()
      );
      addRecipeAuto(
         new ItemStack(ModBlocks.vent_chlorine),
         "IGI",
         "ICI",
         "IDI",
         'I',
         OreDictManager.IRON.plate(),
         'G',
         Blocks.iron_bars,
         'C',
         ModItems.pellet_gas,
         'D',
         Blocks.dispenser
      );
      addRecipeAuto(
         new ItemStack(ModBlocks.vent_chlorine_seal),
         "ISI",
         "SCS",
         "ISI",
         'I',
         OreDictManager.BIGMT.ingot(),
         'S',
         OreDictManager.STAR.ingot(),
         'C',
         ModItems.chlorine_pinwheel
      );
      addRecipeAuto(new ItemStack(ModBlocks.spikes, 4), "BBB", "BBB", "TTT", 'B', OreDictManager.STEEL.bolt(), 'T', OreDictManager.STEEL.ingot());
      addRecipeAuto(
         new ItemStack(ModItems.custom_fall, 1),
         "IIP",
         "CHW",
         "IIP",
         'I',
         OreDictManager.ANY_RUBBER.ingot(),
         'P',
         OreDictManager.BIGMT.plate(),
         'C',
         DictFrame.fromOne(ModItems.circuit, EnumCircuitType.ADVANCED),
         'H',
         OreDictManager.STEEL.shell(),
         'W',
         ModItems.coil_copper
      );
      addRecipeAuto(
         new ItemStack(ModItems.containment_box, 1),
         "LUL",
         "UCU",
         "LUL",
         'L',
         OreDictManager.PB.plate(),
         'U',
         OreDictManager.FERRO.ingot(),
         'C',
         ModBlocks.crate_steel
      );
      addRecipeAuto(new ItemStack(ModItems.casing_bag, 1), " L ", "LGL", " L ", 'L', Items.leather, 'G', OreDictManager.GUNMETAL.plate());
      addRecipeAuto(new ItemStack(ModItems.casing_bag, 1), " L ", "LGL", " L ", 'L', OreDictManager.ANY_RUBBER.ingot(), 'G', OreDictManager.GUNMETAL.plate());
      addRecipeAuto(
         new ItemStack(ModItems.ammo_bag, 1),
         "LLL",
         "MGM",
         "LLL",
         'L',
         Items.leather,
         'G',
         OreDictManager.WEAPONSTEEL.plate(),
         'M',
         OreDictManager.WEAPONSTEEL.mechanism()
      );
      addRecipeAuto(
         new ItemStack(ModItems.ammo_bag, 1),
         "LLL",
         "MGM",
         "LLL",
         'L',
         OreDictManager.ANY_RUBBER.ingot(),
         'G',
         OreDictManager.WEAPONSTEEL.plate(),
         'M',
         OreDictManager.WEAPONSTEEL.mechanism()
      );
      addRecipeAuto(
         new ItemStack(ModBlocks.rad_absorber, 1, EnumAbsorberTier.BASE.ordinal()),
         "ICI",
         "CPC",
         "ICI",
         'I',
         OreDictManager.CU.ingot(),
         'C',
         OreDictManager.COAL.dust(),
         'P',
         OreDictManager.PB.dust()
      );
      addRecipeAuto(
         new ItemStack(ModBlocks.rad_absorber, 1, EnumAbsorberTier.RED.ordinal()),
         "ICI",
         "CPC",
         "ICI",
         'I',
         OreDictManager.TI.ingot(),
         'C',
         OreDictManager.COAL.dust(),
         'P',
         new ItemStack(ModBlocks.rad_absorber, 1, EnumAbsorberTier.BASE.ordinal())
      );
      addRecipeAuto(
         new ItemStack(ModBlocks.rad_absorber, 1, EnumAbsorberTier.GREEN.ordinal()),
         "ICI",
         "CPC",
         "ICI",
         'I',
         OreDictManager.ANY_PLASTIC.ingot(),
         'C',
         ModItems.powder_desh_mix,
         'P',
         new ItemStack(ModBlocks.rad_absorber, 1, EnumAbsorberTier.RED.ordinal())
      );
      addRecipeAuto(
         new ItemStack(ModBlocks.rad_absorber, 1, EnumAbsorberTier.PINK.ordinal()),
         "ICI",
         "CPC",
         "ICI",
         'I',
         OreDictManager.BIGMT.ingot(),
         'C',
         ModItems.powder_nitan_mix,
         'P',
         new ItemStack(ModBlocks.rad_absorber, 1, EnumAbsorberTier.GREEN.ordinal())
      );
      addRecipeAuto(
         new ItemStack(ModBlocks.decon, 1),
         "BGB",
         "SAS",
         "BSB",
         'B',
         OreDictManager.BE.ingot(),
         'G',
         Blocks.iron_bars,
         'S',
         OreDictManager.STEEL.ingot(),
         'A',
         new ItemStack(ModBlocks.rad_absorber, 1, EnumAbsorberTier.BASE.ordinal())
      );
      addRecipeAuto(new ItemStack(ModBlocks.pink_planks, 4), "W", 'W', ModBlocks.pink_log);
      addRecipeAuto(new ItemStack(ModBlocks.pink_slab, 6), "WWW", 'W', ModBlocks.pink_planks);
      addRecipeAuto(new ItemStack(ModBlocks.pink_stairs, 6), "W  ", "WW ", "WWW", 'W', ModBlocks.pink_planks);
      addRecipeAuto(
         new ItemStack(ModBlocks.cargo_elevator, 3),
         "GGG",
         "SPS",
         'G',
         ModBlocks.steel_grate,
         'S',
         OreDictManager.STEEL.ingot(),
         'P',
         new ItemStack(ModItems.part_generic, 1, EnumPartType.PISTON_HYDRAULIC.ordinal())
      );
      addRecipeAuto(new ItemStack(ModItems.door_metal, 1), "II", "SS", "II", 'I', OreDictManager.IRON.plate(), 'S', OreDictManager.STEEL.plate());
      addRecipeAuto(new ItemStack(ModItems.door_office, 1), "II", "SS", "II", 'I', "plankWood", 'S', OreDictManager.IRON.plate());
      addRecipeAuto(new ItemStack(ModItems.door_bunker, 1), "II", "SS", "II", 'I', OreDictManager.STEEL.plate(), 'S', OreDictManager.PB.plate());
      addShapelessAuto(
         new ItemStack(Items.slime_ball, 16),
         new ItemStack(Items.dye, 1, 15),
         new ItemStack(Items.dye, 1, 15),
         new ItemStack(Items.dye, 1, 15),
         new ItemStack(Items.dye, 1, 15),
         Fluids.SULFURIC_ACID.getDict(1000)
      );

      for (int i = 1; i < Fluids.getAll().length; i++) {
         ItemStack id = new ItemStack(ModItems.fluid_identifier_multi, 1, i);
         ItemFluidIDMulti.setType(id, Fluids.fromID(i), true);
         addShapelessAuto(new ItemStack(ModItems.fluid_duct, 1, i), new ItemStack(ModBlocks.fluid_duct_neo, 1), id);
         addShapelessAuto(
            new ItemStack(ModItems.fluid_duct, 8, i),
            new ItemStack(ModBlocks.fluid_duct_neo, 1),
            new ItemStack(ModBlocks.fluid_duct_neo, 1),
            new ItemStack(ModBlocks.fluid_duct_neo, 1),
            new ItemStack(ModBlocks.fluid_duct_neo, 1),
            new ItemStack(ModBlocks.fluid_duct_neo, 1),
            new ItemStack(ModBlocks.fluid_duct_neo, 1),
            new ItemStack(ModBlocks.fluid_duct_neo, 1),
            new ItemStack(ModBlocks.fluid_duct_neo, 1),
            id
         );
         addShapelessAuto(new ItemStack(ModItems.fluid_duct, 1, i), new ItemStack(ModItems.fluid_duct, 1, 32767), id);
         addShapelessAuto(
            new ItemStack(ModItems.fluid_duct, 8, i),
            new ItemStack(ModItems.fluid_duct, 1, 32767),
            new ItemStack(ModItems.fluid_duct, 1, 32767),
            new ItemStack(ModItems.fluid_duct, 1, 32767),
            new ItemStack(ModItems.fluid_duct, 1, 32767),
            new ItemStack(ModItems.fluid_duct, 1, 32767),
            new ItemStack(ModItems.fluid_duct, 1, 32767),
            new ItemStack(ModItems.fluid_duct, 1, 32767),
            new ItemStack(ModItems.fluid_duct, 1, 32767),
            id
         );
      }

      addShapelessAuto(new ItemStack(ModBlocks.fluid_duct_neo, 1), new ItemStack(ModItems.fluid_duct, 1, 32767));
      addRecipeAuto(new ItemStack(Blocks.torch, 3), "L", "S", 'L', OreDictManager.LIGNITE.gem(), 'S', "stickWood");
      addRecipeAuto(new ItemStack(Blocks.torch, 8), "L", "S", 'L', OreDictManager.ANY_COKE.gem(), 'S', "stickWood");
      addRecipeAuto(
         new ItemStack(ModBlocks.machine_missile_assembly, 1),
         "PWP",
         "SSS",
         "CCC",
         'P',
         ModItems.pedestal_steel,
         'W',
         ModItems.wrench,
         'S',
         OreDictManager.STEEL.plate(),
         'C',
         ModBlocks.steel_scaffold
      );
      addRecipeAuto(
         new ItemStack(ModBlocks.struct_launcher, 8),
         "PPP",
         "SDS",
         "CCC",
         'P',
         OreDictManager.STEEL.plate(),
         'S',
         ModBlocks.steel_scaffold,
         'D',
         OreDictManager.STEEL.pipe(),
         'C',
         OreDictManager.ANY_CONCRETE.any()
      );
      addRecipeAuto(
         new ItemStack(ModBlocks.struct_scaffold, 8),
         "SSS",
         "DCD",
         "SSS",
         'S',
         ModBlocks.steel_scaffold,
         'D',
         new ItemStack(ModBlocks.fluid_duct_neo, 1, 32767),
         'C',
         ModBlocks.red_cable
      );
      addRecipeAuto(new ItemStack(ModItems.seg_10, 1), "P", "S", "B", 'P', OreDictManager.AL.plate(), 'S', ModBlocks.steel_scaffold, 'B', ModBlocks.steel_beam);
      addRecipeAuto(
         new ItemStack(ModItems.seg_15, 1), "PP", "SS", "BB", 'P', OreDictManager.TI.plate(), 'S', ModBlocks.steel_scaffold, 'B', ModBlocks.steel_beam
      );
      addRecipeAuto(
         new ItemStack(ModItems.seg_20, 1),
         "PGP",
         "SSS",
         "BBB",
         'P',
         OreDictManager.STEEL.plate(),
         'G',
         OreDictManager.GOLD.plate(),
         'S',
         ModBlocks.steel_scaffold,
         'B',
         ModBlocks.steel_beam
      );
      addRecipeAuto(new ItemStack(ModBlocks.obj_tester, 1), "P", "I", "S", 'P', ModItems.polaroid, 'I', ModItems.flame_pony, 'S', OreDictManager.STEEL.plate());
      addRecipeAuto(new ItemStack(ModBlocks.fence_metal, 6), "BIB", "BIB", 'B', Blocks.iron_bars, 'I', Items.iron_ingot);
      addShapelessAuto(new ItemStack(ModBlocks.fence_metal, 1, 1), new ItemStack(ModBlocks.fence_metal, 1, 0));
      addShapelessAuto(new ItemStack(ModBlocks.fence_metal, 1, 0), new ItemStack(ModBlocks.fence_metal, 1, 1));
      addShapelessAuto(new ItemStack(ModBlocks.waste_trinitite), new ItemStack(Blocks.sand, 1, 0), ModItems.trinitite);
      addShapelessAuto(new ItemStack(ModBlocks.waste_trinitite_red), new ItemStack(Blocks.sand, 1, 1), ModItems.trinitite);
      addShapelessAuto(
         new ItemStack(ModBlocks.sand_mix, 8, EnumSandType.URANIUM.ordinal()),
         "sand",
         "sand",
         "sand",
         "sand",
         "sand",
         "sand",
         "sand",
         "sand",
         OreDictManager.U.dust()
      );
      addShapelessAuto(
         new ItemStack(ModBlocks.sand_mix, 8, EnumSandType.POLONIUM.ordinal()),
         "sand",
         "sand",
         "sand",
         "sand",
         "sand",
         "sand",
         "sand",
         "sand",
         OreDictManager.PO210.dust()
      );
      addShapelessAuto(
         new ItemStack(ModBlocks.sand_mix, 8, EnumSandType.BORON.ordinal()),
         "sand",
         "sand",
         "sand",
         "sand",
         "sand",
         "sand",
         "sand",
         "sand",
         OreDictManager.B.dust()
      );
      addShapelessAuto(
         new ItemStack(ModBlocks.sand_mix, 8, EnumSandType.LEAD.ordinal()),
         "sand",
         "sand",
         "sand",
         "sand",
         "sand",
         "sand",
         "sand",
         "sand",
         OreDictManager.PB.dust()
      );
      addShapelessAuto(
         new ItemStack(ModBlocks.sand_mix, 1, EnumSandType.QUARTZ.ordinal()),
         "sand",
         "sand",
         OreDictManager.NETHERQUARTZ.dust(),
         OreDictManager.NETHERQUARTZ.dust()
      );
      addRecipeAuto(
         new ItemStack(ModItems.rune_blank, 1),
         "PSP",
         "SDS",
         "PSP",
         'P',
         ModItems.powder_magic,
         'S',
         OreDictManager.STAR.ingot(),
         'D',
         DictFrame.fromOne(ModItems.circuit, EnumCircuitType.BISMOID)
      );
      addShapelessAuto(new ItemStack(ModItems.rune_isa, 1), ModItems.rune_blank, ModItems.powder_spark_mix, ModItems.singularity_counter_resonant);
      addShapelessAuto(new ItemStack(ModItems.rune_dagaz, 1), ModItems.rune_blank, ModItems.powder_spark_mix, ModItems.singularity);
      addShapelessAuto(new ItemStack(ModItems.rune_hagalaz, 1), ModItems.rune_blank, ModItems.powder_spark_mix, ModItems.singularity_super_heated);
      addShapelessAuto(new ItemStack(ModItems.rune_jera, 1), ModItems.rune_blank, ModItems.powder_spark_mix, ModItems.singularity_spark);
      addShapelessAuto(new ItemStack(ModItems.rune_thurisaz, 1), ModItems.rune_blank, ModItems.powder_spark_mix, ModItems.black_hole);
      addRecipeAuto(
         new ItemStack(ModItems.ams_lens, 1), "PDP", "GDG", "PDP", 'P', ModItems.plate_dineutronium, 'G', ModBlocks.reinforced_glass, 'D', Blocks.diamond_block
      );
      addRecipeAuto(new ItemStack(ModItems.ams_catalyst_blank, 1), "TET", "ETE", "TET", 'T', OreDictManager.TS.dust(), 'E', OreDictManager.EUPH.ingot());
      addShapelessAuto(
         new ItemStack(ModItems.ams_catalyst_lithium, 1),
         ModItems.ams_catalyst_blank,
         ModItems.rune_isa,
         ModItems.rune_isa,
         ModItems.rune_jera,
         ModItems.rune_jera,
         OreDictManager.LI.dust(),
         OreDictManager.LI.dust(),
         OreDictManager.LI.dust(),
         OreDictManager.LI.dust()
      );
      addShapelessAuto(
         new ItemStack(ModItems.ams_catalyst_beryllium, 1),
         ModItems.ams_catalyst_blank,
         ModItems.rune_isa,
         ModItems.rune_dagaz,
         ModItems.rune_jera,
         ModItems.rune_jera,
         OreDictManager.BE.dust(),
         OreDictManager.BE.dust(),
         OreDictManager.BE.dust(),
         OreDictManager.BE.dust()
      );
      addShapelessAuto(
         new ItemStack(ModItems.ams_catalyst_copper, 1),
         ModItems.ams_catalyst_blank,
         ModItems.rune_dagaz,
         ModItems.rune_dagaz,
         ModItems.rune_jera,
         ModItems.rune_jera,
         OreDictManager.CU.dust(),
         OreDictManager.CU.dust(),
         OreDictManager.CU.dust(),
         OreDictManager.CU.dust()
      );
      addShapelessAuto(
         new ItemStack(ModItems.ams_catalyst_cobalt, 1),
         ModItems.ams_catalyst_blank,
         ModItems.rune_dagaz,
         ModItems.rune_hagalaz,
         ModItems.rune_jera,
         ModItems.rune_jera,
         OreDictManager.CO.dust(),
         OreDictManager.CO.dust(),
         OreDictManager.CO.dust(),
         OreDictManager.CO.dust()
      );
      addShapelessAuto(
         new ItemStack(ModItems.ams_catalyst_tungsten, 1),
         ModItems.ams_catalyst_blank,
         ModItems.rune_hagalaz,
         ModItems.rune_hagalaz,
         ModItems.rune_jera,
         ModItems.rune_jera,
         OreDictManager.W.dust(),
         OreDictManager.W.dust(),
         OreDictManager.W.dust(),
         OreDictManager.W.dust()
      );
      addShapelessAuto(
         new ItemStack(ModItems.ams_catalyst_aluminium, 1),
         ModItems.ams_catalyst_blank,
         ModItems.rune_isa,
         ModItems.rune_isa,
         ModItems.rune_jera,
         ModItems.rune_thurisaz,
         OreDictManager.AL.dust(),
         OreDictManager.AL.dust(),
         OreDictManager.AL.dust(),
         OreDictManager.AL.dust()
      );
      addShapelessAuto(
         new ItemStack(ModItems.ams_catalyst_iron, 1),
         ModItems.ams_catalyst_blank,
         ModItems.rune_isa,
         ModItems.rune_dagaz,
         ModItems.rune_jera,
         ModItems.rune_thurisaz,
         OreDictManager.IRON.dust(),
         OreDictManager.IRON.dust(),
         OreDictManager.IRON.dust(),
         OreDictManager.IRON.dust()
      );
      addShapelessAuto(
         new ItemStack(ModItems.ams_catalyst_strontium, 1),
         ModItems.ams_catalyst_blank,
         ModItems.rune_dagaz,
         ModItems.rune_dagaz,
         ModItems.rune_jera,
         ModItems.rune_thurisaz,
         OreDictManager.ST.dust(),
         OreDictManager.ST.dust(),
         OreDictManager.ST.dust(),
         OreDictManager.ST.dust()
      );
      addShapelessAuto(
         new ItemStack(ModItems.ams_catalyst_niobium, 1),
         ModItems.ams_catalyst_blank,
         ModItems.rune_dagaz,
         ModItems.rune_hagalaz,
         ModItems.rune_jera,
         ModItems.rune_thurisaz,
         OreDictManager.NB.dust(),
         OreDictManager.NB.dust(),
         OreDictManager.NB.dust(),
         OreDictManager.NB.dust()
      );
      addShapelessAuto(
         new ItemStack(ModItems.ams_catalyst_cerium, 1),
         ModItems.ams_catalyst_blank,
         ModItems.rune_hagalaz,
         ModItems.rune_hagalaz,
         ModItems.rune_jera,
         ModItems.rune_thurisaz,
         OreDictManager.CE.dust(),
         OreDictManager.CE.dust(),
         OreDictManager.CE.dust(),
         OreDictManager.CE.dust()
      );
      addShapelessAuto(
         new ItemStack(ModItems.ams_catalyst_caesium, 1),
         ModItems.ams_catalyst_blank,
         ModItems.rune_isa,
         ModItems.rune_isa,
         ModItems.rune_thurisaz,
         ModItems.rune_thurisaz,
         OreDictManager.CS.dust(),
         OreDictManager.CS.dust(),
         OreDictManager.CS.dust(),
         OreDictManager.CS.dust()
      );
      addShapelessAuto(
         new ItemStack(ModItems.ams_catalyst_thorium, 1),
         ModItems.ams_catalyst_blank,
         ModItems.rune_isa,
         ModItems.rune_dagaz,
         ModItems.rune_thurisaz,
         ModItems.rune_thurisaz,
         OreDictManager.TH232.dust(),
         OreDictManager.TH232.dust(),
         OreDictManager.TH232.dust(),
         OreDictManager.TH232.dust()
      );
      addShapelessAuto(
         new ItemStack(ModItems.ams_catalyst_euphemium, 1),
         ModItems.ams_catalyst_blank,
         ModItems.rune_dagaz,
         ModItems.rune_dagaz,
         ModItems.rune_thurisaz,
         ModItems.rune_thurisaz,
         OreDictManager.EUPH.dust(),
         OreDictManager.EUPH.dust(),
         OreDictManager.EUPH.dust(),
         OreDictManager.EUPH.dust()
      );
      addShapelessAuto(
         new ItemStack(ModItems.ams_catalyst_schrabidium, 1),
         ModItems.ams_catalyst_blank,
         ModItems.rune_dagaz,
         ModItems.rune_hagalaz,
         ModItems.rune_thurisaz,
         ModItems.rune_thurisaz,
         OreDictManager.SA326.dust(),
         OreDictManager.SA326.dust(),
         OreDictManager.SA326.dust(),
         OreDictManager.SA326.dust()
      );
      addShapelessAuto(
         new ItemStack(ModItems.ams_catalyst_dineutronium, 1),
         ModItems.ams_catalyst_blank,
         ModItems.rune_hagalaz,
         ModItems.rune_hagalaz,
         ModItems.rune_thurisaz,
         ModItems.rune_thurisaz,
         OreDictManager.DNT.dust(),
         OreDictManager.DNT.dust(),
         OreDictManager.DNT.dust(),
         OreDictManager.DNT.dust()
      );
      addRecipeAuto(new ItemStack(ModBlocks.barrel_plastic, 1), "IPI", "I I", "IPI", 'I', ModItems.plate_polymer, 'P', OreDictManager.AL.plate());
      addRecipeAuto(new ItemStack(ModBlocks.barrel_steel, 1), "IPI", "I I", "IPI", 'I', OreDictManager.STEEL.plate(), 'P', OreDictManager.STEEL.ingot());
      addRecipeAuto(new ItemStack(ModBlocks.barrel_tcalloy, 1), "IPI", "I I", "IPI", 'I', OreDictManager.TCALLOY.ingot(), 'P', OreDictManager.TI.plate());
      addRecipeAuto(
         new ItemStack(ModBlocks.barrel_antimatter, 1), "IPI", "I I", "IPI", 'I', OreDictManager.BIGMT.plate(), 'P', OreDictManager.BSCCO.wireDense()
      );
      addRecipeAuto(
         new ItemStack(ModBlocks.tesla, 1),
         "CCC",
         "PIP",
         "WTW",
         'C',
         ModItems.coil_copper,
         'I',
         OreDictManager.IRON.ingot(),
         'P',
         OreDictManager.ANY_PLASTIC.ingot(),
         'T',
         ModBlocks.machine_transformer,
         'W',
         "plankWood"
      );
      addRecipeAuto(
         new ItemStack(ModBlocks.struct_watz_core, 1),
         "CBC",
         "BHB",
         "CBC",
         'C',
         DictFrame.fromOne(ModItems.circuit, EnumCircuitType.ADVANCED),
         'B',
         OreDictManager.ANY_RESISTANTALLOY.plateCast(),
         'H',
         ModBlocks.watz_cooler
      );
      addRecipeAuto(
         new ItemStack(ModItems.catalytic_converter, 1),
         "PCP",
         "PBP",
         "PCP",
         'P',
         OreDictManager.ANY_HARDPLASTIC.ingot(),
         'C',
         OreDictManager.CO.dust(),
         'B',
         OreDictManager.ANY_BISMOID.ingot()
      );
      addRecipeAuto(
         new ItemStack(ModItems.upgrade_nullifier, 1),
         "SPS",
         "PUP",
         "SPS",
         'S',
         OreDictManager.STEEL.plate(),
         'P',
         ModItems.powder_fire,
         'U',
         ModItems.upgrade_template
      );
      addRecipeAuto(
         new ItemStack(ModItems.upgrade_smelter, 1),
         "PHP",
         "CUC",
         "DTD",
         'P',
         OreDictManager.CU.plate(),
         'H',
         Blocks.hopper,
         'C',
         ModItems.coil_tungsten,
         'U',
         ModItems.upgrade_template,
         'D',
         ModItems.coil_copper,
         'T',
         ModBlocks.machine_transformer
      );
      addRecipeAuto(
         new ItemStack(ModItems.upgrade_shredder, 1),
         "PHP",
         "CUC",
         "DTD",
         'P',
         ModItems.motor,
         'H',
         Blocks.hopper,
         'C',
         ModItems.blades_titanium,
         'U',
         ModItems.upgrade_smelter,
         'D',
         OreDictManager.TI.plate(),
         'T',
         ModBlocks.machine_transformer
      );
      addRecipeAuto(
         new ItemStack(ModItems.upgrade_centrifuge, 1),
         "PHP",
         "PUP",
         "DTD",
         'P',
         ModItems.centrifuge_element,
         'H',
         Blocks.hopper,
         'U',
         ModItems.upgrade_shredder,
         'D',
         OreDictManager.ANY_PLASTIC.ingot(),
         'T',
         ModBlocks.machine_transformer
      );
      addRecipeAuto(
         new ItemStack(ModItems.upgrade_crystallizer, 1),
         "PHP",
         "CUC",
         "DTD",
         'P',
         new ItemStack(ModItems.fluid_barrel_full, 1, Fluids.PEROXIDE.getID()),
         'H',
         DictFrame.fromOne(ModItems.circuit, EnumCircuitType.ADVANCED),
         'C',
         ModBlocks.barrel_steel,
         'U',
         ModItems.upgrade_centrifuge,
         'D',
         ModItems.motor,
         'T',
         ModBlocks.machine_transformer
      );
      addRecipeAuto(
         new ItemStack(ModItems.upgrade_screm, 1),
         "SUS",
         "SCS",
         "SUS",
         'S',
         OreDictManager.STEEL.plate(),
         'U',
         ModItems.upgrade_template,
         'C',
         ModItems.crystal_xen
      );
      addRecipeAuto(
         new ItemStack(ModItems.upgrade_gc_speed, 1),
         "GNG",
         "RUR",
         "GMG",
         'R',
         OreDictManager.RUBBER.ingot(),
         'M',
         ModItems.motor,
         'G',
         ModItems.coil_gold,
         'N',
         OreDictManager.NB.ingot(),
         'U',
         ModItems.upgrade_template
      );
      addRecipeAuto(
         new ItemStack(ModItems.upgrade_stack, 1, 0),
         " C ",
         "PUP",
         " C ",
         'C',
         DictFrame.fromOne(ModItems.circuit, EnumCircuitType.VACUUM_TUBE),
         'P',
         DictFrame.fromOne(ModItems.part_generic, EnumPartType.PISTON_PNEUMATIC),
         'U',
         ModItems.upgrade_template
      );
      addRecipeAuto(
         new ItemStack(ModItems.upgrade_stack, 1, 1),
         " C ",
         "PUP",
         " C ",
         'C',
         DictFrame.fromOne(ModItems.circuit, EnumCircuitType.CAPACITOR),
         'P',
         DictFrame.fromOne(ModItems.part_generic, EnumPartType.PISTON_HYDRAULIC),
         'U',
         new ItemStack(ModItems.upgrade_stack, 1, 0)
      );
      addRecipeAuto(
         new ItemStack(ModItems.upgrade_stack, 1, 2),
         " C ",
         "PUP",
         " C ",
         'C',
         DictFrame.fromOne(ModItems.circuit, EnumCircuitType.CHIP),
         'P',
         DictFrame.fromOne(ModItems.part_generic, EnumPartType.PISTON_ELECTRIC),
         'U',
         new ItemStack(ModItems.upgrade_stack, 1, 1)
      );
      addRecipeAuto(
         new ItemStack(ModItems.upgrade_ejector, 1, 0), " C ", "PUP", " C ", 'C', ModItems.plate_copper, 'P', ModItems.motor, 'U', ModItems.upgrade_template
      );
      addRecipeAuto(
         new ItemStack(ModItems.upgrade_ejector, 1, 1),
         " C ",
         "PUP",
         " C ",
         'C',
         ModItems.plate_gold,
         'P',
         ModItems.motor,
         'U',
         new ItemStack(ModItems.upgrade_ejector, 1, 0)
      );
      addRecipeAuto(
         new ItemStack(ModItems.upgrade_ejector, 1, 2),
         " C ",
         "PUP",
         " C ",
         'C',
         ModItems.plate_saturnite,
         'P',
         ModItems.motor,
         'U',
         new ItemStack(ModItems.upgrade_ejector, 1, 1)
      );
      addRecipeAuto(
         new ItemStack(ModItems.mech_key, 1), "MCM", "MKM", "MMM", 'M', ModItems.ingot_meteorite_forged, 'C', ModItems.coin_maskman, 'K', ModItems.key
      );
      addRecipeAuto(
         new ItemStack(ModItems.spawn_ufo, 1), "MMM", "DCD", "MMM", 'M', ModItems.ingot_meteorite, 'D', OreDictManager.DNT.ingot(), 'C', ModItems.coin_worm
      );
      addShapelessAuto(new ItemStack(ModItems.wire_dense, 4, Mats.MAT_GOLD.id), ModBlocks.hadron_coil_gold);
      addShapelessAuto(new ItemStack(ModItems.wire_dense, 4, Mats.MAT_NEODYMIUM.id), ModBlocks.hadron_coil_neodymium);
      addShapelessAuto(new ItemStack(ModItems.wire_dense, 4, Mats.MAT_MAGTUNG.id), ModBlocks.hadron_coil_magtung);
      addShapelessAuto(new ItemStack(ModItems.wire_dense, 2, Mats.MAT_SCHRABIDIUM.id), ModBlocks.hadron_coil_schrabidium);
      addShapelessAuto(new ItemStack(ModItems.wire_dense, 2, Mats.MAT_SCHRABIDATE.id), ModBlocks.hadron_coil_schrabidate);
      addShapelessAuto(new ItemStack(ModItems.wire_dense, 2, Mats.MAT_STAR.id), ModBlocks.hadron_coil_starmetal);
      addShapelessAuto(new ItemStack(ModItems.powder_chlorophyte, 2), ModBlocks.hadron_coil_chlorophyte);
      addShapelessAuto(new ItemStack(ModItems.wire_dense, 1, Mats.MAT_DNT.id), ModBlocks.hadron_coil_mese);
      addRecipeAuto(new ItemStack(ModBlocks.fireworks, 1), "PPP", "PPP", "WIW", 'P', Items.paper, 'W', "plankWood", 'I', OreDictManager.IRON.ingot());
      addRecipeAuto(new ItemStack(ModItems.safety_fuse, 8), "SSS", "SGS", "SSS", 'S', Items.string, 'G', Items.gunpowder);
      addRecipeAuto(new ItemStack(ModItems.rbmk_lid, 4), "PPP", "CCC", "PPP", 'P', OreDictManager.STEEL.plate(), 'C', ModBlocks.concrete_asbestos);
      addRecipeAuto(
         new ItemStack(ModItems.rbmk_lid_glass, 4),
         "LLL",
         "BBB",
         "P P",
         'P',
         OreDictManager.STEEL.plate(),
         'L',
         ModBlocks.glass_lead,
         'B',
         ModBlocks.glass_boron
      );
      addRecipeAuto(
         new ItemStack(ModItems.rbmk_lid_glass, 4),
         "BBB",
         "LLL",
         "P P",
         'P',
         OreDictManager.STEEL.plate(),
         'L',
         ModBlocks.glass_lead,
         'B',
         ModBlocks.glass_boron
      );
      addRecipeAuto(new ItemStack(ModBlocks.rbmk_moderator, 1), " G ", "GRG", " G ", 'G', OreDictManager.GRAPHITE.block(), 'R', ModBlocks.rbmk_blank);
      addRecipeAuto(new ItemStack(ModBlocks.rbmk_absorber, 1), "GGG", "GRG", "GGG", 'G', OreDictManager.B.ingot(), 'R', ModBlocks.rbmk_blank);
      addRecipeAuto(new ItemStack(ModBlocks.rbmk_reflector, 1), "GGG", "GRG", "GGG", 'G', ModItems.neutron_reflector, 'R', ModBlocks.rbmk_blank);
      if (!GeneralConfig.enable528) {
         addRecipeAuto(
            new ItemStack(ModBlocks.rbmk_control, 1),
            " B ",
            "GRG",
            " B ",
            'G',
            OreDictManager.GRAPHITE.ingot(),
            'B',
            ModItems.motor,
            'R',
            ModBlocks.rbmk_absorber
         );
         addRecipeAuto(
            new ItemStack(ModBlocks.rbmk_control_mod, 1),
            "BGB",
            "GRG",
            "BGB",
            'G',
            OreDictManager.GRAPHITE.block(),
            'R',
            ModBlocks.rbmk_control,
            'B',
            ModItems.nugget_bismuth
         );
         addRecipeAuto(
            new ItemStack(ModBlocks.rbmk_control_auto, 1),
            "C",
            "R",
            "D",
            'C',
            DictFrame.fromOne(ModItems.circuit, EnumCircuitType.ADVANCED),
            'R',
            ModBlocks.rbmk_control,
            'D',
            ModItems.crt_display
         );
      } else {
         addRecipeAuto(
            new ItemStack(ModBlocks.rbmk_control_reasim, 1),
            " B ",
            "GRG",
            " B ",
            'G',
            OreDictManager.GRAPHITE.ingot(),
            'B',
            ModItems.motor,
            'R',
            ModBlocks.rbmk_absorber
         );
         addRecipeAuto(
            new ItemStack(ModBlocks.rbmk_control_reasim_auto, 1),
            "C",
            "R",
            "D",
            'C',
            DictFrame.fromOne(ModItems.circuit, EnumCircuitType.ADVANCED),
            'R',
            ModBlocks.rbmk_control_reasim,
            'D',
            ModItems.crt_display
         );
      }

      addRecipeAuto(
         new ItemStack(ModBlocks.rbmk_rod_reasim, 1),
         "ZCZ",
         "ZRZ",
         "ZCZ",
         'C',
         OreDictManager.STEEL.shell(),
         'R',
         ModBlocks.rbmk_blank,
         'Z',
         OreDictManager.ZR.ingot()
      );
      addRecipeAuto(
         new ItemStack(ModBlocks.rbmk_rod_reasim_mod, 1),
         "BGB",
         "GRG",
         "BGB",
         'G',
         OreDictManager.GRAPHITE.block(),
         'R',
         ModBlocks.rbmk_rod_reasim,
         'B',
         OreDictManager.ANY_RESISTANTALLOY.ingot()
      );
      addRecipeAuto(
         new ItemStack(ModBlocks.rbmk_outgasser, 1),
         "GHG",
         "GRG",
         "GTG",
         'G',
         ModBlocks.steel_grate,
         'H',
         Blocks.hopper,
         'T',
         ModItems.tank_steel,
         'R',
         ModBlocks.rbmk_blank
      );
      addRecipeAuto(new ItemStack(ModBlocks.rbmk_storage, 1), "C", "R", "C", 'C', ModBlocks.crate_steel, 'R', ModBlocks.rbmk_blank);
      addRecipeAuto(
         new ItemStack(ModBlocks.rbmk_loader, 1),
         "SCS",
         "CBC",
         "SCS",
         'S',
         OreDictManager.STEEL.plate(),
         'C',
         OreDictManager.CU.ingot(),
         'B',
         ModItems.tank_steel
      );
      addRecipeAuto(
         new ItemStack(ModBlocks.rbmk_steam_inlet, 1),
         "SCS",
         "CBC",
         "SCS",
         'S',
         OreDictManager.STEEL.ingot(),
         'C',
         OreDictManager.IRON.plate(),
         'B',
         ModItems.tank_steel
      );
      addRecipeAuto(
         new ItemStack(ModBlocks.rbmk_steam_outlet, 1),
         "SCS",
         "CBC",
         "SCS",
         'S',
         OreDictManager.STEEL.ingot(),
         'C',
         OreDictManager.CU.plate(),
         'B',
         ModItems.tank_steel
      );
      addRecipeAuto(new ItemStack(ModBlocks.rbmk_display_blank, 8), "B", "D", 'B', OreDictManager.B.ingot(), 'D', ModBlocks.concrete_asbestos);
      addRecipeAuto(new ItemStack(ModBlocks.rbmk_display, 1), "C", "B", 'C', ModItems.crt_display, 'B', ModBlocks.rbmk_display_blank);
      addRecipeAuto(
         new ItemStack(ModBlocks.rbmk_key_pad, 1),
         "R",
         "C",
         "B",
         'R',
         ModBlocks.radio_torch_sender,
         'B',
         ModBlocks.rbmk_display_blank,
         'C',
         DictFrame.fromOne(ModItems.circuit, EnumCircuitType.VACUUM_TUBE)
      );
      addRecipeAuto(
         new ItemStack(ModBlocks.rbmk_gauge, 1),
         "R",
         "C",
         "B",
         'R',
         ModBlocks.radio_torch_receiver,
         'B',
         ModBlocks.rbmk_display_blank,
         'C',
         DictFrame.fromOne(ModItems.circuit, EnumCircuitType.VACUUM_TUBE)
      );
      addRecipeAuto(
         new ItemStack(ModBlocks.rbmk_numitron, 1),
         " R ",
         "CCC",
         " B ",
         'R',
         ModBlocks.radio_torch_receiver,
         'B',
         ModBlocks.rbmk_display_blank,
         'C',
         DictFrame.fromOne(ModItems.circuit, EnumCircuitType.NUMITRON)
      );
      addRecipeAuto(
         new ItemStack(ModBlocks.rbmk_graph, 1),
         "R",
         "C",
         "B",
         'R',
         ModBlocks.radio_torch_receiver,
         'B',
         ModBlocks.rbmk_display_blank,
         'C',
         ModItems.crt_display
      );
      addRecipeAuto(
         new ItemStack(ModBlocks.rbmk_lever, 1),
         "R",
         "C",
         "B",
         'R',
         ModBlocks.radio_torch_sender,
         'B',
         ModBlocks.rbmk_display_blank,
         'C',
         OreDictManager.CU.ingot()
      );
      addRecipeAuto(
         new ItemStack(ModBlocks.rbmk_indicator, 1),
         "R",
         "C",
         "B",
         'R',
         ModBlocks.radio_torch_receiver,
         'B',
         ModBlocks.rbmk_display_blank,
         'C',
         ModItems.coil_tungsten
      );
      addRecipeAuto(
         new ItemStack(ModBlocks.rbmk_terminal, 1),
         "R ",
         "CD",
         "B ",
         'R',
         ModBlocks.radio_torch_sender,
         'B',
         ModBlocks.rbmk_display_blank,
         'C',
         DictFrame.fromOne(ModItems.circuit, EnumCircuitType.ANALOG),
         'D',
         ModItems.crt_display
      );
      addRecipeAuto(
         new ItemStack(ModItems.rtty_pager, 1),
         "R",
         "C",
         "S",
         'R',
         ModBlocks.radio_torch_receiver,
         'C',
         DictFrame.fromOne(ModItems.circuit, EnumCircuitType.BASIC),
         'S',
         OreDictManager.STEEL.plate()
      );
      addRecipeAuto(
         new ItemStack(ModItems.rtty_designator, 1),
         "R",
         "C",
         "T",
         'R',
         ModBlocks.radio_torch_reader,
         'C',
         DictFrame.fromOne(ModItems.circuit, EnumCircuitType.ANALOG),
         'T',
         ModItems.rangefinder
      );
      addRecipeAuto(new ItemStack(ModBlocks.deco_rbmk, 8), "R", 'R', ModBlocks.rbmk_blank);
      addRecipeAuto(new ItemStack(ModBlocks.deco_rbmk_smooth, 1), "R", 'R', ModBlocks.deco_rbmk);
      addRecipeAuto(new ItemStack(ModBlocks.rbmk_blank, 1), "RRR", "R R", "RRR", 'R', ModBlocks.deco_rbmk);
      addRecipeAuto(new ItemStack(ModBlocks.rbmk_blank, 1), "RRR", "R R", "RRR", 'R', ModBlocks.deco_rbmk_smooth);
      addRecipeAuto(new ItemStack(ModBlocks.ladder_sturdy, 8), "LLL", "L#L", "LLL", 'L', Blocks.ladder, '#', "plankWood");
      addRecipeAuto(new ItemStack(ModBlocks.ladder_gold, 8), "LLL", "L#L", "LLL", 'L', Blocks.ladder, '#', OreDictManager.GOLD.ingot());
      addRecipeAuto(new ItemStack(ModBlocks.ladder_copper, 8), "LLL", "L#L", "LLL", 'L', Blocks.ladder, '#', OreDictManager.CU.ingot());
      addRecipeAuto(new ItemStack(ModBlocks.ladder_titanium, 8), "LLL", "L#L", "LLL", 'L', Blocks.ladder, '#', OreDictManager.TI.ingot());
      addRecipeAuto(new ItemStack(ModBlocks.ladder_steel, 8), "LLL", "L#L", "LLL", 'L', Blocks.ladder, '#', OreDictManager.STEEL.ingot());
      addShapelessAuto(new ItemStack(ModBlocks.trapdoor_steel, 1), Blocks.trapdoor, OreDictManager.STEEL.ingot());
      addRecipeAuto(new ItemStack(ModBlocks.machine_storage_drum), "LLL", "L#L", "LLL", 'L', OreDictManager.PB.plate(), '#', ModItems.tank_steel);
      addRecipeAuto(new ItemStack(ModBlocks.deco_pipe, 6), "PP", 'P', OreDictManager.STEEL.pipe());
      addShapelessAuto(new ItemStack(ModBlocks.deco_pipe, 1), ModBlocks.deco_pipe_rim);
      addShapelessAuto(new ItemStack(ModBlocks.deco_pipe, 1), ModBlocks.deco_pipe_framed);
      addShapelessAuto(new ItemStack(ModBlocks.deco_pipe, 1), ModBlocks.deco_pipe_quad);
      addRecipeAuto(new ItemStack(ModBlocks.deco_pipe_rim, 8), "PPP", "PCP", "PPP", 'P', ModBlocks.deco_pipe, 'C', OreDictManager.STEEL.plate());
      addRecipeAuto(new ItemStack(ModBlocks.deco_pipe_quad, 4), "PP", "PP", 'P', ModBlocks.deco_pipe);
      addRecipeAuto(new ItemStack(ModBlocks.deco_pipe_framed, 8), "PPP", "PCP", "PPP", 'P', ModBlocks.deco_pipe, 'C', Blocks.iron_bars);
      addRecipeAuto(new ItemStack(ModBlocks.deco_pipe_framed, 8), "PPP", "PCP", "PPP", 'P', ModBlocks.deco_pipe_rim, 'C', Blocks.iron_bars);
      addRecipeAuto(new ItemStack(ModBlocks.deco_pipe_rusted, 8), "PPP", "PCP", "PPP", 'P', ModBlocks.deco_pipe, 'C', OreDictManager.IRON.dust());
      addRecipeAuto(new ItemStack(ModBlocks.deco_pipe_rim_rusted, 8), "PPP", "PCP", "PPP", 'P', ModBlocks.deco_pipe_rim, 'C', OreDictManager.IRON.dust());
      addRecipeAuto(new ItemStack(ModBlocks.deco_pipe_quad_rusted, 8), "PPP", "PCP", "PPP", 'P', ModBlocks.deco_pipe_quad, 'C', OreDictManager.IRON.dust());
      addRecipeAuto(new ItemStack(ModBlocks.deco_pipe_framed_rusted, 8), "PPP", "PCP", "PPP", 'P', ModBlocks.deco_pipe_framed, 'C', OreDictManager.IRON.dust());
      addRecipeAuto(new ItemStack(ModBlocks.deco_pipe_green, 8), "PPP", "PCP", "PPP", 'P', ModBlocks.deco_pipe, 'C', "dyeGreen");
      addRecipeAuto(new ItemStack(ModBlocks.deco_pipe_rim_green, 8), "PPP", "PCP", "PPP", 'P', ModBlocks.deco_pipe_rim, 'C', "dyeGreen");
      addRecipeAuto(new ItemStack(ModBlocks.deco_pipe_quad_green, 8), "PPP", "PCP", "PPP", 'P', ModBlocks.deco_pipe_quad, 'C', "dyeGreen");
      addRecipeAuto(new ItemStack(ModBlocks.deco_pipe_framed_green, 8), "PPP", "PCP", "PPP", 'P', ModBlocks.deco_pipe_framed, 'C', "dyeGreen");
      addRecipeAuto(new ItemStack(ModBlocks.deco_pipe_green_rusted, 8), "PPP", "PCP", "PPP", 'P', ModBlocks.deco_pipe_green, 'C', OreDictManager.IRON.dust());
      addRecipeAuto(
         new ItemStack(ModBlocks.deco_pipe_rim_green_rusted, 8), "PPP", "PCP", "PPP", 'P', ModBlocks.deco_pipe_rim_green, 'C', OreDictManager.IRON.dust()
      );
      addRecipeAuto(
         new ItemStack(ModBlocks.deco_pipe_quad_green_rusted, 8), "PPP", "PCP", "PPP", 'P', ModBlocks.deco_pipe_quad_green, 'C', OreDictManager.IRON.dust()
      );
      addRecipeAuto(
         new ItemStack(ModBlocks.deco_pipe_framed_green_rusted, 8), "PPP", "PCP", "PPP", 'P', ModBlocks.deco_pipe_framed_green, 'C', OreDictManager.IRON.dust()
      );
      addRecipeAuto(new ItemStack(ModBlocks.deco_pipe_red, 8), "PPP", "PCP", "PPP", 'P', ModBlocks.deco_pipe, 'C', "dyeRed");
      addRecipeAuto(new ItemStack(ModBlocks.deco_pipe_rim_red, 8), "PPP", "PCP", "PPP", 'P', ModBlocks.deco_pipe_rim, 'C', "dyeRed");
      addRecipeAuto(new ItemStack(ModBlocks.deco_pipe_quad_red, 8), "PPP", "PCP", "PPP", 'P', ModBlocks.deco_pipe_quad, 'C', "dyeRed");
      addRecipeAuto(new ItemStack(ModBlocks.deco_pipe_framed_red, 8), "PPP", "PCP", "PPP", 'P', ModBlocks.deco_pipe_framed, 'C', "dyeRed");
      addRecipeAuto(new ItemStack(ModBlocks.deco_pipe_marked, 8), "PPP", "PCP", "PPP", 'P', ModBlocks.deco_pipe_green, 'C', "dyeGreen");
      addRecipeAuto(new ItemStack(ModBlocks.deco_pipe_rim_marked, 8), "PPP", "PCP", "PPP", 'P', ModBlocks.deco_pipe_rim_green, 'C', "dyeGreen");
      addRecipeAuto(new ItemStack(ModBlocks.deco_pipe_quad_marked, 8), "PPP", "PCP", "PPP", 'P', ModBlocks.deco_pipe_quad_green, 'C', "dyeGreen");
      addRecipeAuto(new ItemStack(ModBlocks.deco_pipe_framed_marked, 8), "PPP", "PCP", "PPP", 'P', ModBlocks.deco_pipe_framed_green, 'C', "dyeGreen");
      addRecipeAuto(
         new ItemStack(ModBlocks.deco_emitter),
         "IDI",
         "DRD",
         "IDI",
         'I',
         OreDictManager.IRON.ingot(),
         'D',
         OreDictManager.DIAMOND.gem(),
         'R',
         OreDictManager.REDSTONE.block()
      );
      addRecipeAuto(new ItemStack(Items.name_tag), "SB ", "BPB", " BP", 'S', Items.string, 'B', "slimeball", 'P', Items.paper);
      addRecipeAuto(new ItemStack(Items.name_tag), "SB ", "BPB", " BP", 'S', Items.string, 'B', OreDictManager.ANY_TAR.any(), 'P', Items.paper);
      addRecipeAuto(new ItemStack(Items.lead, 4), "RSR", 'R', DictFrame.fromOne(ModItems.plant_item, EnumPlantType.ROPE), 'S', "slimeball");
      addRecipeAuto(new ItemStack(ModItems.rag, 4), "SW", "WS", 'S', Items.string, 'W', Blocks.wool);
      addShapelessAuto(new ItemStack(ModItems.solid_fuel, 3), Fluids.HEATINGOIL.getDict(16000), "ntmchemistryset");
      addShapelessAuto(
         new ItemStack(ModItems.canister_full, 2, Fluids.LUBRICANT.getID()),
         Fluids.HEATINGOIL.getDict(1000),
         Fluids.UNSATURATEDS.getDict(1000),
         ModItems.canister_empty,
         ModItems.canister_empty,
         "ntmchemistryset"
      );
      addRecipeAuto(
         new ItemStack(ModBlocks.machine_condenser),
         "SIS",
         "ICI",
         "SIS",
         'S',
         OreDictManager.STEEL.ingot(),
         'I',
         OreDictManager.IRON.plate(),
         'C',
         OreDictManager.CU.plateCast()
      );
      addShapelessAuto(new ItemStack(ModItems.book_guide, 1, BookType.RBMK.ordinal()), Items.book, Items.potato);
      addShapelessAuto(new ItemStack(ModItems.book_guide, 1, BookType.STARTER.ordinal()), Items.book, Items.iron_ingot);
      addRecipeAuto(new ItemStack(ModBlocks.charger), "G", "S", "C", 'G', Items.glowstone_dust, 'S', OreDictManager.STEEL.ingot(), 'C', ModItems.coil_copper);
      addRecipeAuto(
         new ItemStack(ModBlocks.charger, 16), "G", "S", "C", 'G', Blocks.glowstone, 'S', OreDictManager.STEEL.block(), 'C', ModItems.coil_copper_torus
      );
      addRecipeAuto(
         new ItemStack(ModBlocks.refueler),
         "SS",
         "HC",
         "SS",
         'S',
         OreDictManager.TI.plate(),
         'H',
         DictFrame.fromOne(ModItems.part_generic, EnumPartType.PISTON_HYDRAULIC),
         'C',
         DictFrame.fromOne(ModItems.circuit, EnumCircuitType.BASIC)
      );
      addRecipeAuto(
         new ItemStack(ModBlocks.press_preheater),
         "CCC",
         "SLS",
         "TST",
         'C',
         OreDictManager.CU.plate(),
         'S',
         Blocks.stone,
         'L',
         Fluids.LAVA.getDict(1000),
         'T',
         OreDictManager.W.ingot()
      );
      addRecipeAuto(
         new ItemStack(ModItems.fluid_identifier_multi, 1, 32767),
         "D",
         "C",
         "P",
         'D',
         "dye",
         'C',
         DictFrame.fromOne(ModItems.circuit, EnumCircuitType.VACUUM_TUBE),
         'P',
         OreDictManager.IRON.plate()
      );
      addShapelessAuto(
         ItemBattery.getEmptyBattery(ModItems.anchor_remote),
         OreDictManager.DIAMOND.gem(),
         ModItems.ducttape,
         DictFrame.fromOne(ModItems.circuit, EnumCircuitType.BASIC)
      );
      addRecipeAuto(
         new ItemStack(ModBlocks.teleanchor),
         "ODO",
         "EAE",
         "ODO",
         'O',
         Blocks.obsidian,
         'D',
         OreDictManager.DIAMOND.gem(),
         'E',
         ModItems.powder_magic,
         'A',
         ModItems.gem_alexandrite
      );
      addRecipeAuto(
         new ItemStack(ModBlocks.field_disturber),
         "ICI",
         "CAC",
         "ICI",
         'I',
         OreDictManager.STAR.ingot(),
         'C',
         DictFrame.fromOne(ModItems.circuit, EnumCircuitType.BISMOID),
         'A',
         ModItems.gem_alexandrite
      );
      addShapelessAuto(
         new ItemStack(ModItems.holotape_image, 1, EnumHoloImage.HOLO_RESTORED.ordinal()),
         new ItemStack(ModItems.holotape_image, 1, EnumHoloImage.HOLO_DIGAMMA.ordinal()),
         "ntmscrewdriver",
         ModItems.ducttape,
         ModItems.armor_polish
      );
      addShapelessAuto(
         new ItemStack(ModItems.holotape_damaged),
         DictFrame.fromOne(ModItems.holotape_image, EnumHoloImage.HOLO_RESTORED),
         ModItems.upgrade_muffler,
         ModItems.crt_display,
         ModItems.gem_alexandrite
      );
      addRecipeAuto(
         DictFrame.fromOne(ModItems.part_generic, EnumPartType.PISTON_PNEUMATIC, 4),
         " I ",
         "CPC",
         " I ",
         'I',
         OreDictManager.IRON.ingot(),
         'C',
         OreDictManager.CU.ingot(),
         'P',
         OreDictManager.IRON.plate()
      );
      addRecipeAuto(
         DictFrame.fromOne(ModItems.part_generic, EnumPartType.PISTON_HYDRAULIC, 4),
         " I ",
         "CPC",
         " I ",
         'I',
         OreDictManager.STEEL.ingot(),
         'C',
         OreDictManager.TI.ingot(),
         'P',
         Fluids.LUBRICANT.getDict(1000)
      );
      addRecipeAuto(
         DictFrame.fromOne(ModItems.part_generic, EnumPartType.PISTON_ELECTRIC, 4),
         " I ",
         "CPC",
         " I ",
         'I',
         OreDictManager.ANY_RESISTANTALLOY.ingot(),
         'C',
         OreDictManager.ANY_PLASTIC.ingot(),
         'P',
         ModItems.motor
      );
      Object[] craneCasing = new Object[]{Blocks.stonebrick, 1, OreDictManager.IRON.ingot(), 2, OreDictManager.STEEL.ingot(), 4};

      for (int i = 0; i < craneCasing.length / 2; i++) {
         Object casing = craneCasing[i * 2];
         int amount = (Integer)craneCasing[i * 2 + 1];
         addRecipeAuto(
            new ItemStack(ModBlocks.crane_inserter, amount),
            "CCC",
            "C C",
            "CBC",
            'C',
            casing,
            'B',
            DictFrame.fromOne(ModItems.conveyor_wand, ConveyorType.REGULAR)
         );
         addRecipeAuto(new ItemStack(ModBlocks.crane_inserter, amount), "CCC", "C C", "CBC", 'C', casing, 'B', ModBlocks.conveyor);
         addRecipeAuto(
            new ItemStack(ModBlocks.crane_extractor, amount),
            "CCC",
            "CPC",
            "CBC",
            'C',
            casing,
            'B',
            DictFrame.fromOne(ModItems.conveyor_wand, ConveyorType.REGULAR),
            'P',
            DictFrame.fromOne(ModItems.part_generic, EnumPartType.PISTON_PNEUMATIC)
         );
         addRecipeAuto(
            new ItemStack(ModBlocks.crane_extractor, amount),
            "CCC",
            "CPC",
            "CBC",
            'C',
            casing,
            'B',
            ModBlocks.conveyor,
            'P',
            DictFrame.fromOne(ModItems.part_generic, EnumPartType.PISTON_PNEUMATIC)
         );
         addRecipeAuto(
            new ItemStack(ModBlocks.crane_grabber, amount),
            "C C",
            "P P",
            "CBC",
            'C',
            casing,
            'B',
            DictFrame.fromOne(ModItems.conveyor_wand, ConveyorType.REGULAR),
            'P',
            DictFrame.fromOne(ModItems.part_generic, EnumPartType.PISTON_PNEUMATIC)
         );
         addRecipeAuto(
            new ItemStack(ModBlocks.crane_grabber, amount),
            "C C",
            "P P",
            "CBC",
            'C',
            casing,
            'B',
            ModBlocks.conveyor,
            'P',
            DictFrame.fromOne(ModItems.part_generic, EnumPartType.PISTON_PNEUMATIC)
         );
      }

      addRecipeAuto(
         new ItemStack(ModBlocks.crane_boxer),
         "WWW",
         "WPW",
         "CCC",
         'W',
         "plankWood",
         'P',
         DictFrame.fromOne(ModItems.part_generic, EnumPartType.PISTON_PNEUMATIC),
         'C',
         DictFrame.fromOne(ModItems.conveyor_wand, ConveyorType.REGULAR)
      );
      addRecipeAuto(
         new ItemStack(ModBlocks.crane_unboxer),
         "WWW",
         "WPW",
         "CCC",
         'W',
         "stickWood",
         'P',
         Items.shears,
         'C',
         DictFrame.fromOne(ModItems.conveyor_wand, ConveyorType.REGULAR)
      );
      addRecipeAuto(
         new ItemStack(ModBlocks.crane_router),
         "PIP",
         "ICI",
         "PIP",
         'P',
         DictFrame.fromOne(ModItems.part_generic, EnumPartType.PISTON_PNEUMATIC),
         'I',
         ModItems.plate_polymer,
         'C',
         DictFrame.fromOne(ModItems.circuit, EnumCircuitType.BASIC)
      );
      addRecipeAuto(
         new ItemStack(ModBlocks.crane_splitter),
         "III",
         "PCP",
         "III",
         'P',
         DictFrame.fromOne(ModItems.part_generic, EnumPartType.PISTON_PNEUMATIC),
         'I',
         OreDictManager.STEEL.ingot(),
         'C',
         DictFrame.fromOne(ModItems.circuit, EnumCircuitType.VACUUM_TUBE)
      );
      addRecipeAuto(
         new ItemStack(ModBlocks.crane_partitioner),
         " M ",
         "BCB",
         'M',
         DictFrame.fromOne(ModItems.circuit, EnumCircuitType.CHIP),
         'B',
         DictFrame.fromOne(ModItems.conveyor_wand, ConveyorType.REGULAR),
         'C',
         ModBlocks.crate_steel
      );
      addRecipeAuto(
         new ItemStack(ModBlocks.machine_conveyor_press),
         "CPC",
         "CBC",
         "CCC",
         'C',
         OreDictManager.CU.plate(),
         'P',
         ModBlocks.machine_epress,
         'B',
         DictFrame.fromOne(ModItems.conveyor_wand, ConveyorType.REGULAR)
      );
      addRecipeAuto(
         new ItemStack(ModBlocks.radar_screen),
         "PCP",
         "SRS",
         "PCP",
         'P',
         OreDictManager.ANY_PLASTIC.ingot(),
         'C',
         DictFrame.fromOne(ModItems.circuit, EnumCircuitType.BASIC),
         'S',
         OreDictManager.STEEL.plate(),
         'R',
         ModItems.crt_display
      );
      addRecipeAuto(
         new ItemStack(ModItems.radar_linker),
         "S",
         "C",
         "P",
         'S',
         ModItems.crt_display,
         'C',
         DictFrame.fromOne(ModItems.circuit, EnumCircuitType.BASIC),
         'P',
         OreDictManager.STEEL.plate()
      );
      addRecipeAuto(
         new ItemStack(ModItems.drone, 2, EnumDroneType.PATROL.ordinal()),
         " P ",
         "HCH",
         " B ",
         'P',
         OreDictManager.ANY_PLASTIC.ingot(),
         'H',
         OreDictManager.STEEL.pipe(),
         'C',
         DictFrame.fromOne(ModItems.circuit, EnumCircuitType.VACUUM_TUBE),
         'B',
         OreDictManager.STEEL.shell()
      );
      addRecipeAuto(
         new ItemStack(ModItems.drone, 1, EnumDroneType.PATROL_CHUNKLOADING.ordinal()),
         "E",
         "D",
         'E',
         Items.ender_pearl,
         'D',
         new ItemStack(ModItems.drone, 1, EnumDroneType.PATROL.ordinal())
      );
      addRecipeAuto(
         new ItemStack(ModItems.drone, 1, EnumDroneType.PATROL_EXPRESS.ordinal()),
         " P ",
         "KDK",
         " P ",
         'P',
         OreDictManager.TI.plateWelded(),
         'K',
         Fluids.KEROSENE.getDict(1000),
         'D',
         new ItemStack(ModItems.drone, 1, EnumDroneType.PATROL.ordinal())
      );
      addRecipeAuto(
         new ItemStack(ModItems.drone, 1, EnumDroneType.PATROL_EXPRESS_CHUNKLOADING.ordinal()),
         "E",
         "D",
         'E',
         Items.ender_pearl,
         'D',
         new ItemStack(ModItems.drone, 1, EnumDroneType.PATROL_EXPRESS.ordinal())
      );
      addRecipeAuto(
         new ItemStack(ModItems.drone, 1, EnumDroneType.PATROL_EXPRESS_CHUNKLOADING.ordinal()),
         " P ",
         "KDK",
         " P ",
         'P',
         OreDictManager.TI.plateWelded(),
         'K',
         Fluids.KEROSENE.getDict(1000),
         'D',
         new ItemStack(ModItems.drone, 1, EnumDroneType.PATROL_CHUNKLOADING.ordinal())
      );
      addShapelessAuto(
         new ItemStack(ModItems.drone, 1, EnumDroneType.PATROL.ordinal()), new ItemStack(ModItems.drone, 1, EnumDroneType.PATROL_CHUNKLOADING.ordinal())
      );
      addShapelessAuto(
         new ItemStack(ModItems.drone, 1, EnumDroneType.PATROL_EXPRESS.ordinal()),
         new ItemStack(ModItems.drone, 1, EnumDroneType.PATROL_EXPRESS_CHUNKLOADING.ordinal())
      );
      addRecipeAuto(
         new ItemStack(ModItems.drone, 1, EnumDroneType.REQUEST.ordinal()),
         "E",
         "D",
         'E',
         DictFrame.fromOne(ModItems.circuit, EnumCircuitType.CHIP),
         'D',
         new ItemStack(ModItems.drone, 1, EnumDroneType.PATROL.ordinal())
      );
      addRecipeAuto(
         new ItemStack(ModItems.drone_linker), "T", "C", 'T', ModBlocks.drone_waypoint, 'C', DictFrame.fromOne(ModItems.circuit, EnumCircuitType.BASIC)
      );
      addRecipeAuto(
         new ItemStack(ModBlocks.drone_waypoint, 4),
         "G",
         "T",
         "C",
         'G',
         "dyeGreen",
         'T',
         Blocks.redstone_torch,
         'C',
         DictFrame.fromOne(ModItems.circuit, EnumCircuitType.BASIC)
      );
      addRecipeAuto(new ItemStack(ModBlocks.drone_crate), "T", "C", 'T', ModBlocks.drone_waypoint, 'C', ModBlocks.crate_steel);
      addRecipeAuto(
         new ItemStack(ModBlocks.drone_waypoint_request, 4),
         "G",
         "T",
         "C",
         'G',
         "dyeBlue",
         'T',
         Blocks.redstone_torch,
         'C',
         DictFrame.fromOne(ModItems.circuit, EnumCircuitType.BASIC)
      );
      addRecipeAuto(
         new ItemStack(ModBlocks.drone_crate_requester), "T", "C", "B", 'T', ModBlocks.drone_waypoint_request, 'C', ModBlocks.crate_steel, 'B', "dyeYellow"
      );
      addRecipeAuto(
         new ItemStack(ModBlocks.drone_crate_provider), "T", "C", "B", 'T', ModBlocks.drone_waypoint_request, 'C', ModBlocks.crate_steel, 'B', "dyeOrange"
      );
      addRecipeAuto(
         new ItemStack(ModBlocks.drone_dock),
         "T",
         "C",
         "B",
         'T',
         ModBlocks.drone_waypoint_request,
         'C',
         ModBlocks.crate_steel,
         'B',
         DictFrame.fromOne(ModItems.circuit, EnumCircuitType.ADVANCED)
      );
      addRecipeAuto(new ItemStack(ModItems.ball_resin), "DD", "DD", 'D', Blocks.yellow_flower);
      addShapelessAuto(
         DictFrame.fromOne(ModItems.parts_legendary, EnumLegendaryType.TIER1),
         ModItems.ingot_chainsteel,
         OreDictManager.ASBESTOS.ingot(),
         ModItems.gem_alexandrite
      );
      addShapelessAuto(
         DictFrame.fromOne(ModItems.parts_legendary, EnumLegendaryType.TIER1, 3), DictFrame.fromOne(ModItems.parts_legendary, EnumLegendaryType.TIER2)
      );
      addShapelessAuto(
         DictFrame.fromOne(ModItems.parts_legendary, EnumLegendaryType.TIER2),
         ModItems.ingot_chainsteel,
         ModItems.ingot_bismuth,
         ModItems.gem_alexandrite,
         ModItems.gem_alexandrite
      );
      addShapelessAuto(
         DictFrame.fromOne(ModItems.parts_legendary, EnumLegendaryType.TIER2, 3), DictFrame.fromOne(ModItems.parts_legendary, EnumLegendaryType.TIER3)
      );
      addShapelessAuto(
         DictFrame.fromOne(ModItems.parts_legendary, EnumLegendaryType.TIER3),
         ModItems.ingot_chainsteel,
         ModItems.ingot_smore,
         ModItems.gem_alexandrite,
         ModItems.gem_alexandrite,
         ModItems.gem_alexandrite
      );
      addRecipeAuto(new ItemStack(ModItems.gear_large, 1, 0), "III", "ICI", "III", 'I', OreDictManager.IRON.plate(), 'C', OreDictManager.CU.ingot());
      addRecipeAuto(new ItemStack(ModItems.gear_large, 1, 1), "III", "ICI", "III", 'I', OreDictManager.STEEL.plate(), 'C', OreDictManager.TI.ingot());
      addRecipeAuto(new ItemStack(ModItems.sawblade), "III", "ICI", "III", 'I', OreDictManager.STEEL.plate(), 'C', OreDictManager.IRON.ingot());
      addRecipeAuto(new ItemStack(ModBlocks.foundry_basin), "B B", "B B", "BSB", 'B', ModItems.ingot_firebrick, 'S', Blocks.stone_slab);
      addRecipeAuto(new ItemStack(ModBlocks.foundry_mold), "B B", "BSB", 'B', ModItems.ingot_firebrick, 'S', Blocks.stone_slab);
      addRecipeAuto(new ItemStack(ModBlocks.foundry_channel, 4), "B B", " S ", 'B', ModItems.ingot_firebrick, 'S', Blocks.stone_slab);
      addRecipeAuto(
         new ItemStack(ModBlocks.foundry_tank), "B B", "I I", "BSB", 'B', ModItems.ingot_firebrick, 'I', OreDictManager.STEEL.ingot(), 'S', Blocks.stone_slab
      );
      addShapelessAuto(new ItemStack(ModBlocks.foundry_outlet), ModBlocks.foundry_channel, OreDictManager.STEEL.plate());
      addShapelessAuto(new ItemStack(ModBlocks.foundry_slagtap), ModBlocks.foundry_channel, Blocks.stonebrick);
      addRecipeAuto(new ItemStack(ModItems.mold_base), " B ", "BIB", " B ", 'B', ModItems.ingot_firebrick, 'I', OreDictManager.IRON.ingot());
      addRecipeAuto(new ItemStack(ModBlocks.brick_fire), "BB", "BB", 'B', ModItems.ingot_firebrick);
      addShapelessAuto(new ItemStack(ModItems.ingot_firebrick, 4), ModBlocks.brick_fire);
      addRecipeAuto(new ItemStack(ModBlocks.machine_drain), "PPP", "T  ", "PPP", 'P', OreDictManager.STEEL.plateCast(), 'T', ModItems.tank_steel);
      addRecipeAuto(
         new ItemStack(ModBlocks.machine_intake),
         "GGG",
         "PMP",
         "PTP",
         'G',
         ModBlocks.steel_grate,
         'P',
         OreDictManager.STEEL.plate(),
         'M',
         ModItems.motor,
         'T',
         ModItems.tank_steel
      );
      addRecipeAuto(
         new ItemStack(ModBlocks.filing_cabinet, 1, DecoCabinetEnum.STEEL.ordinal()),
         " P ",
         "PIP",
         " P ",
         'P',
         OreDictManager.STEEL.plate(),
         'I',
         ModItems.plate_polymer
      );
      addRecipeAuto(new ItemStack(ModBlocks.vinyl_tile, 4), " I ", "IBI", " I ", 'I', ModItems.plate_polymer, 'B', ModBlocks.brick_light);
      addRecipeAuto(new ItemStack(ModBlocks.vinyl_tile, 4, 1), "BB", "BB", 'B', new ItemStack(ModBlocks.vinyl_tile, 1, 0));
      addShapelessAuto(new ItemStack(ModBlocks.vinyl_tile), new ItemStack(ModBlocks.vinyl_tile, 1, 1));
      addShapelessAuto(new ItemStack(ModItems.upgrade_5g), ModItems.upgrade_template, ModItems.gem_alexandrite);
      addShapelessAuto(new ItemStack(ModItems.bdcl), OreDictManager.ANY_TAR.any(), Fluids.WATER.getDict(1000), "dyeWhite");
      addShapelessAuto(
         new ItemStack(ModItems.book_of_),
         DictFrame.fromOne(ModItems.page_of_, EnumPages.PAGE1),
         DictFrame.fromOne(ModItems.page_of_, EnumPages.PAGE2),
         DictFrame.fromOne(ModItems.page_of_, EnumPages.PAGE3),
         DictFrame.fromOne(ModItems.page_of_, EnumPages.PAGE4),
         DictFrame.fromOne(ModItems.page_of_, EnumPages.PAGE5),
         DictFrame.fromOne(ModItems.page_of_, EnumPages.PAGE6),
         DictFrame.fromOne(ModItems.page_of_, EnumPages.PAGE7),
         DictFrame.fromOne(ModItems.page_of_, EnumPages.PAGE8),
         ModItems.egg_balefire
      );
      if (GeneralConfig.enableLBSM && GeneralConfig.enableLBSMSimpleCrafting) {
         addShapelessAuto(new ItemStack(ModItems.cordite, 3), ModItems.ballistite, Items.gunpowder, new ItemStack(Blocks.wool, 1, 32767));
         addShapelessAuto(new ItemStack(ModItems.ingot_semtex, 3), Items.slime_ball, Blocks.tnt, OreDictManager.KNO.dust());
         addShapelessAuto(
            new ItemStack(ModItems.canister_full, 1, Fluids.DIESEL.getID()),
            new ItemStack(ModItems.canister_full, 1, Fluids.OIL.getID()),
            OreDictManager.REDSTONE.dust(),
            ModItems.canister_empty
         );
         addShapelessAuto(new ItemStack(ModBlocks.ore_uranium, 1), ModBlocks.ore_uranium_scorched, Items.water_bucket);
         addRecipeAuto(new ItemStack(ModBlocks.ore_uranium, 8), "OOO", "OBO", "OOO", 'O', ModBlocks.ore_uranium_scorched, 'B', Items.water_bucket);
         addShapelessAuto(new ItemStack(ModBlocks.ore_nether_uranium, 1), ModBlocks.ore_nether_uranium_scorched, Items.water_bucket);
         addRecipeAuto(new ItemStack(ModBlocks.ore_nether_uranium, 8), "OOO", "OBO", "OOO", 'O', ModBlocks.ore_nether_uranium_scorched, 'B', Items.water_bucket);
         addShapelessAuto(new ItemStack(ModBlocks.ore_gneiss_uranium, 1), ModBlocks.ore_gneiss_uranium_scorched, Items.water_bucket);
         addRecipeAuto(new ItemStack(ModBlocks.ore_gneiss_uranium, 8), "OOO", "OBO", "OOO", 'O', ModBlocks.ore_gneiss_uranium_scorched, 'B', Items.water_bucket);
         addShapelessAuto(new ItemStack(ModBlocks.ore_uranium, 1), ModBlocks.ore_sellafield_uranium_scorched, Items.water_bucket);
         addRecipeAuto(new ItemStack(ModBlocks.ore_uranium, 8), "OOO", "OBO", "OOO", 'O', ModBlocks.ore_sellafield_uranium_scorched, 'B', Items.water_bucket);
         addRecipeAuto(new ItemStack(ModItems.plate_iron, 4), "##", "##", '#', OreDictManager.IRON.ingot());
         addRecipeAuto(new ItemStack(ModItems.plate_gold, 4), "##", "##", '#', OreDictManager.GOLD.ingot());
         addRecipeAuto(new ItemStack(ModItems.plate_aluminium, 4), "##", "##", '#', OreDictManager.AL.ingot());
         addRecipeAuto(new ItemStack(ModItems.plate_titanium, 4), "##", "##", '#', OreDictManager.TI.ingot());
         addRecipeAuto(new ItemStack(ModItems.plate_copper, 4), "##", "##", '#', OreDictManager.CU.ingot());
         addRecipeAuto(new ItemStack(ModItems.plate_lead, 4), "##", "##", '#', OreDictManager.PB.ingot());
         addRecipeAuto(new ItemStack(ModItems.plate_steel, 4), "##", "##", '#', OreDictManager.STEEL.ingot());
         addRecipeAuto(new ItemStack(ModItems.plate_schrabidium, 4), "##", "##", '#', OreDictManager.SA326.ingot());
         addRecipeAuto(new ItemStack(ModItems.plate_saturnite, 4), "##", "##", '#', OreDictManager.BIGMT.ingot());
         addRecipeAuto(new ItemStack(ModItems.plate_combine_steel, 4), "##", "##", '#', OreDictManager.CMB.ingot());
         addRecipeAuto(new ItemStack(ModItems.neutron_reflector, 4), "##", "##", '#', OreDictManager.W.ingot());

         for (NTMMaterial mat : Mats.orderedList) {
            if (mat.autogen.contains(MaterialShapes.WIRE)) {
               for (String name : mat.names) {
                  addRecipeAuto(new ItemStack(ModItems.wire_fine, 24, mat.id), "###", '#', MaterialShapes.INGOT.name() + name);
               }
            }
         }

         addRecipeAuto(
            new ItemStack(ModItems.book_of_), "BGB", "GAG", "BGB", 'B', ModItems.egg_balefire_shard, 'G', OreDictManager.GOLD.ingot(), 'A', Items.book
         );
      }

      for (NTMMaterial matx : Mats.orderedList) {
         if (matx.autogen.contains(MaterialShapes.BOLT)) {
            for (String name : matx.names) {
               addRecipeAuto(new ItemStack(ModItems.bolt, 16, matx.id), "#", "#", '#', MaterialShapes.INGOT.name() + name);
            }
         }
      }

      addRecipeAuto(
         new ItemStack(ModBlocks.struct_launcher_core, 1),
         "SCS",
         "SIS",
         "BEB",
         'S',
         ModBlocks.steel_scaffold,
         'I',
         Blocks.iron_bars,
         'C',
         DictFrame.fromOne(ModItems.circuit, EnumCircuitType.BASIC),
         'B',
         ModBlocks.struct_launcher,
         'E',
         new ItemStack(ModItems.battery_pack, 1, EnumBatteryPack.BATTERY_LEAD.ordinal())
      );
      addRecipeAuto(
         new ItemStack(ModBlocks.struct_launcher_core_large, 1),
         "SIS",
         "ICI",
         "BEB",
         'S',
         DictFrame.fromOne(ModItems.circuit, EnumCircuitType.ADVANCED),
         'I',
         Blocks.iron_bars,
         'C',
         DictFrame.fromOne(ModItems.circuit, EnumCircuitType.ADVANCED),
         'B',
         ModBlocks.struct_launcher,
         'E',
         new ItemStack(ModItems.battery_pack, 1, EnumBatteryPack.BATTERY_LEAD.ordinal())
      );
      if (!GeneralConfig.enable528) {
         addRecipeAuto(
            new ItemStack(ModItems.reactor_sensor, 1),
            "WPW",
            "CMC",
            "PPP",
            'W',
            OreDictManager.W.wireFine(),
            'P',
            OreDictManager.PB.plate(),
            'C',
            DictFrame.fromOne(ModItems.circuit, EnumCircuitType.BASIC),
            'M',
            ModItems.magnetron
         );
         addRecipeAuto(
            new ItemStack(ModBlocks.rbmk_console, 1),
            "BBB",
            "DGD",
            "DCD",
            'B',
            OreDictManager.B.ingot(),
            'D',
            ModBlocks.deco_rbmk,
            'G',
            "paneGlass",
            'C',
            DictFrame.fromOne(ModItems.circuit, EnumCircuitType.ANALOG)
         );
         addRecipeAuto(
            new ItemStack(ModBlocks.rbmk_crane_console, 1),
            "BCD",
            "DDD",
            'B',
            OreDictManager.B.ingot(),
            'D',
            ModBlocks.deco_rbmk,
            'C',
            DictFrame.fromOne(ModItems.circuit, EnumCircuitType.ANALOG)
         );
         addRecipeAuto(new ItemStack(ModBlocks.rbmk_rod, 1), "C", "R", "C", 'C', OreDictManager.STEEL.shell(), 'R', ModBlocks.rbmk_blank);
         addRecipeAuto(
            new ItemStack(ModBlocks.rbmk_rod_mod, 1),
            "BGB",
            "GRG",
            "BGB",
            'G',
            OreDictManager.GRAPHITE.block(),
            'R',
            ModBlocks.rbmk_rod,
            'B',
            ModItems.nugget_bismuth
         );
         addRecipeAuto(
            new ItemStack(ModBlocks.rbmk_boiler, 1),
            "CPC",
            "CRC",
            "CPC",
            'C',
            OreDictManager.CU.pipe(),
            'P',
            OreDictManager.CU.shell(),
            'R',
            ModBlocks.rbmk_blank
         );
         addRecipeAuto(
            new ItemStack(ModBlocks.rbmk_heater, 1),
            "CIC",
            "PRP",
            "CIC",
            'C',
            OreDictManager.CU.pipe(),
            'P',
            OreDictManager.STEEL.shell(),
            'R',
            ModBlocks.rbmk_blank,
            'I',
            OreDictManager.ANY_PLASTIC.ingot()
         );
         addRecipeAuto(
            new ItemStack(ModBlocks.rbmk_cooler, 1), "IGI", "GCG", "IGI", 'C', ModBlocks.rbmk_blank, 'I', ModItems.plate_polymer, 'G', ModBlocks.steel_grate
         );
      }

      addShapelessAuto(
         new ItemStack(ModItems.launch_code),
         new ItemStack(ModItems.launch_code_piece),
         new ItemStack(ModItems.launch_code_piece),
         new ItemStack(ModItems.launch_code_piece),
         new ItemStack(ModItems.launch_code_piece),
         new ItemStack(ModItems.launch_code_piece),
         new ItemStack(ModItems.launch_code_piece),
         new ItemStack(ModItems.launch_code_piece),
         new ItemStack(ModItems.launch_code_piece),
         DictFrame.fromOne(ModItems.circuit, EnumCircuitType.ADVANCED)
      );
      addShapelessAuto(
         ModItems.circuit_star_component.stackFromEnum(CircuitComponentType.CHIPSET),
         ModItems.circuit_star_piece.stackFromEnum(ScrapType.BRIDGE_BIOS),
         ModItems.circuit_star_piece.stackFromEnum(ScrapType.BRIDGE_BUS),
         ModItems.circuit_star_piece.stackFromEnum(ScrapType.BRIDGE_CHIPSET),
         ModItems.circuit_star_piece.stackFromEnum(ScrapType.BRIDGE_CMOS),
         ModItems.circuit_star_piece.stackFromEnum(ScrapType.BRIDGE_IO),
         ModItems.circuit_star_piece.stackFromEnum(ScrapType.BRIDGE_NORTH),
         ModItems.circuit_star_piece.stackFromEnum(ScrapType.BRIDGE_SOUTH)
      );
      addShapelessAuto(
         ModItems.circuit_star_component.stackFromEnum(CircuitComponentType.CPU),
         ModItems.circuit_star_piece.stackFromEnum(ScrapType.CPU_CACHE),
         ModItems.circuit_star_piece.stackFromEnum(ScrapType.CPU_CLOCK),
         ModItems.circuit_star_piece.stackFromEnum(ScrapType.CPU_EXT),
         ModItems.circuit_star_piece.stackFromEnum(ScrapType.CPU_LOGIC),
         ModItems.circuit_star_piece.stackFromEnum(ScrapType.CPU_REGISTER),
         ModItems.circuit_star_piece.stackFromEnum(ScrapType.CPU_SOCKET)
      );
      addShapelessAuto(
         ModItems.circuit_star_component.stackFromEnum(CircuitComponentType.RAM),
         ModItems.circuit_star_piece.stackFromEnum(ScrapType.MEM_SOCKET),
         ModItems.circuit_star_piece.stackFromEnum(ScrapType.MEM_16K_A),
         ModItems.circuit_star_piece.stackFromEnum(ScrapType.MEM_16K_B),
         ModItems.circuit_star_piece.stackFromEnum(ScrapType.MEM_16K_C),
         ModItems.circuit_star_piece.stackFromEnum(ScrapType.MEM_16K_D)
      );
      addShapelessAuto(
         ModItems.circuit_star_component.stackFromEnum(CircuitComponentType.CARD),
         ModItems.circuit_star_piece.stackFromEnum(ScrapType.CARD_BOARD),
         ModItems.circuit_star_piece.stackFromEnum(ScrapType.CARD_PROCESSOR)
      );
      addShapelessAuto(
         new ItemStack(ModItems.circuit_star),
         ModItems.circuit_star_component.stackFromEnum(CircuitComponentType.CHIPSET),
         ModItems.circuit_star_component.stackFromEnum(CircuitComponentType.CPU),
         ModItems.circuit_star_component.stackFromEnum(CircuitComponentType.RAM),
         ModItems.circuit_star_component.stackFromEnum(CircuitComponentType.CARD),
         ModItems.circuit_star_piece.stackFromEnum(ScrapType.BOARD_TRANSISTOR),
         ModItems.circuit_star_piece.stackFromEnum(ScrapType.BOARD_CONVERTER),
         ModItems.circuit_star_piece.stackFromEnum(ScrapType.BOARD_BLANK)
      );
      addRecipeAuto(new ItemStack(ModBlocks.cm_block, 4, 0), " I ", "IPI", " I ", 'I', OreDictManager.STEEL.ingot(), 'P', OreDictManager.STEEL.plateCast());
      addRecipeAuto(new ItemStack(ModBlocks.cm_block, 4, 2), " I ", "IPI", " I ", 'I', OreDictManager.DESH.ingot(), 'P', OreDictManager.DESH.plateCast());
      addRecipeAuto(
         new ItemStack(ModBlocks.cm_block, 4, 3),
         " I ",
         "IPI",
         " I ",
         'I',
         OreDictManager.ANY_RESISTANTALLOY.ingot(),
         'P',
         OreDictManager.ANY_RESISTANTALLOY.plateCast()
      );
      addRecipeAuto(
         new ItemStack(ModBlocks.cm_block, 4, 1),
         " I ",
         "IPI",
         " I ",
         'I',
         OreDictManager.ANY_BISMOIDBRONZE.ingot(),
         'P',
         OreDictManager.ANY_BISMOIDBRONZE.plateCast()
      );

      for (int i = 0; i < 4; i++) {
         addRecipeAuto(new ItemStack(ModBlocks.cm_sheet, 16, i), "BB", "BB", 'B', new ItemStack(ModBlocks.cm_block, 1, i));
         addRecipeAuto(new ItemStack(ModBlocks.cm_tank, 4, i), " B ", "BGB", " B ", 'B', new ItemStack(ModBlocks.cm_block, 1, i), 'G', "blockGlass");
         addRecipeAuto(new ItemStack(ModBlocks.cm_port, 1, i), "P", "B", "P", 'B', new ItemStack(ModBlocks.cm_block, 1, i), 'P', OreDictManager.IRON.plate());
      }

      addRecipeAuto(new ItemStack(ModBlocks.cm_engine, 1, 0), " I ", "IMI", " I ", 'I', OreDictManager.STEEL.ingot(), 'M', ModItems.motor);
      addRecipeAuto(new ItemStack(ModBlocks.cm_engine, 1, 1), " I ", "IMI", " I ", 'I', OreDictManager.STEEL.ingot(), 'M', ModItems.motor_desh);
      addRecipeAuto(new ItemStack(ModBlocks.cm_engine, 1, 2), " I ", "IMI", " I ", 'I', OreDictManager.STEEL.ingot(), 'M', ModItems.motor_bismuth);
      addRecipeAuto(
         new ItemStack(ModBlocks.cm_circuit, 1, 0),
         " I ",
         "IMI",
         " I ",
         'I',
         OreDictManager.STEEL.ingot(),
         'M',
         DictFrame.fromOne(ModItems.circuit, EnumCircuitType.VACUUM_TUBE)
      );
      addRecipeAuto(
         new ItemStack(ModBlocks.cm_circuit, 1, 1),
         " I ",
         "IMI",
         " I ",
         'I',
         OreDictManager.STEEL.ingot(),
         'M',
         DictFrame.fromOne(ModItems.circuit, EnumCircuitType.ANALOG)
      );
      addRecipeAuto(
         new ItemStack(ModBlocks.cm_circuit, 1, 2),
         " I ",
         "IMI",
         " I ",
         'I',
         OreDictManager.STEEL.ingot(),
         'M',
         DictFrame.fromOne(ModItems.circuit, EnumCircuitType.BASIC)
      );
      addRecipeAuto(
         new ItemStack(ModBlocks.cm_circuit, 1, 3),
         " I ",
         "IMI",
         " I ",
         'I',
         OreDictManager.STEEL.ingot(),
         'M',
         DictFrame.fromOne(ModItems.circuit, EnumCircuitType.ADVANCED)
      );
      addRecipeAuto(
         new ItemStack(ModBlocks.cm_circuit, 1, 4),
         " I ",
         "IMI",
         " I ",
         'I',
         OreDictManager.STEEL.ingot(),
         'M',
         DictFrame.fromOne(ModItems.circuit, EnumCircuitType.BISMOID)
      );
      addRecipeAuto(
         new ItemStack(ModBlocks.cm_flux, 1, 0),
         "NNN",
         "ZCZ",
         "NNN",
         'Z',
         OreDictManager.ZR.plateCast(),
         'N',
         ModItems.neutron_reflector,
         'C',
         ModItems.reactor_core
      );
      addRecipeAuto(new ItemStack(ModBlocks.cm_heat, 1, 0), "PCP", "PCP", "PCP", 'P', ModItems.plate_polymer, 'C', OreDictManager.CU.ingot());
      addRecipeAuto(
         new ItemStack(ModBlocks.plushie, 1, PlushieType.YOMI.ordinal()),
         "LCR",
         'L',
         "cropCarrot",
         'C',
         ModItems.rag,
         'R',
         DictFrame.fromOne(ModItems.circuit, EnumCircuitType.VACUUM_TUBE)
      );
      addRecipeAuto(
         new ItemStack(ModBlocks.plushie, 1, PlushieType.NUMBERNINE.ordinal()),
         " C ",
         "LCR",
         " C ",
         'L',
         ModItems.cigarette,
         'C',
         ModItems.rag,
         'R',
         OreDictManager.COAL.gem()
      );
   }

   public static void crumple() {
      List<ItemStack> targets = new ArrayList<>();
      if (GeneralConfig.enableMekanismChanges) {
         if (Loader.isModLoaded("Mekanism")) {
            Block mb = (Block)Block.blockRegistry.getObject("Mekanism:MachineBlock");
            Item disassembler = (Item)Item.itemRegistry.getObject("Mekanism:AtomicDisassembler");
            targets.add(new ItemStack(mb, 1, 4));
            targets.add(new ItemStack(disassembler));
         }

         if (Loader.isModLoaded("MekanismGenerators")) {
            Block mb = (Block)Block.blockRegistry.getObject("MekanismGenerators:Generator");
            targets.add(new ItemStack(mb, 1, 6));
         }

         List<IRecipe> toDestroy = new ArrayList<>();
         List recipeList = net.minecraft.item.crafting.CraftingManager.getInstance().getRecipeList();
         synchronized (recipeList) {
            for (Object o : recipeList) {
               if (o instanceof IRecipe) {
                  IRecipe rec = (IRecipe)o;
                  ItemStack stack = rec.getRecipeOutput();

                  for (ItemStack target : targets) {
                     if (stack != null && stack.getItem() == target.getItem() && stack.getItemDamage() == target.getItemDamage()) {
                        toDestroy.add(rec);
                     }
                  }
               }
            }

            if (toDestroy.size() > 0) {
               recipeList.removeAll(toDestroy);
            }

            if (Loader.isModLoaded("Mekanism")) {
               Item disassembler = (Item)Item.itemRegistry.getObject("Mekanism:AtomicDisassembler");
               if (disassembler != null) {
                  addRecipeAuto(
                     new ItemStack(disassembler, 1),
                     "GAG",
                     "EIE",
                     " I ",
                     'G',
                     OreDictManager.GOLD.plateCast(),
                     'A',
                     "alloyUltimate",
                     'E',
                     "battery",
                     'I',
                     "ingotRefinedObsidian"
                  );
               }
            }

            if (Loader.isModLoaded("MekanismGenerators")) {
               Block generator = (Block)Block.blockRegistry.getObject("MekanismGenerators:Generator");
               if (generator != null) {
                  addRecipeAuto(
                     new ItemStack(generator, 1, 6),
                     " T ",
                     "TAT",
                     "BCB",
                     'T',
                     OreDictManager.TI.plateCast(),
                     'A',
                     "alloyAdvanced",
                     'B',
                     "battery",
                     'C',
                     OreDictManager.ANY_PLASTIC.ingot()
                  );
               }
            }
         }
      }
   }

   public static void addRecipeAuto(ItemStack result, Object... ins) {
      boolean shouldUseOD = false;
      boolean engage = false;

      for (int i = 0; i < ins.length; i++) {
         Object ingredient = ins[i];
         if (ingredient instanceof String) {
            if (engage) {
               shouldUseOD = true;
               break;
            }
         } else {
            engage = true;
         }
      }

      if (shouldUseOD) {
         GameRegistry.addRecipe(new ShapedOreRecipe(result, ins));
      } else {
         GameRegistry.addRecipe(result, ins);
      }
   }

   public static void addShapelessAuto(ItemStack result, Object... ins) {
      boolean shouldUseOD = false;

      for (int i = 0; i < ins.length; i++) {
         Object ingredient = ins[i];
         if (ingredient instanceof String) {
            shouldUseOD = true;
            break;
         }
      }

      if (shouldUseOD) {
         GameRegistry.addRecipe(new ShapelessOreRecipe(result, ins));
      } else {
         GameRegistry.addShapelessRecipe(result, ins);
      }
   }
}

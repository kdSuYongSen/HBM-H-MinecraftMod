package com.hbm.crafting;

import com.hbm.blocks.ModBlocks;
import com.hbm.config.GeneralConfig;
import com.hbm.inventory.OreDictManager;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.items.ItemEnums;
import com.hbm.items.ItemGenericPart;
import com.hbm.items.ModItems;
import com.hbm.items.machine.ItemBatteryPack;
import com.hbm.items.machine.ItemCircuit;
import com.hbm.items.tool.ItemBlowtorch;
import com.hbm.items.tool.ItemModMinecart;
import com.hbm.items.tool.ItemToolAbilityFueled;
import com.hbm.main.CraftingManager;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

public class ToolRecipes {
   public static final String[] patternSword = new String[]{"X", "X", "#"};
   public static final String[] patternPick = new String[]{"XXX", " # ", " # "};
   public static final String[] patternAxe = new String[]{"XX", "X#", " #"};
   public static final String[] patternShovel = new String[]{"X", "#", "#"};
   public static final String[] patternHoe = new String[]{"XX", " #", " #"};

   public static void register() {
      addSword(OreDictManager.STEEL.ingot(), ModItems.steel_sword);
      addPickaxe(OreDictManager.STEEL.ingot(), ModItems.steel_pickaxe);
      addAxe(OreDictManager.STEEL.ingot(), ModItems.steel_axe);
      addShovel(OreDictManager.STEEL.ingot(), ModItems.steel_shovel);
      addHoe(OreDictManager.STEEL.ingot(), ModItems.steel_hoe);
      addSword(OreDictManager.TI.ingot(), ModItems.titanium_sword);
      addPickaxe(OreDictManager.TI.ingot(), ModItems.titanium_pickaxe);
      addAxe(OreDictManager.TI.ingot(), ModItems.titanium_axe);
      addShovel(OreDictManager.TI.ingot(), ModItems.titanium_shovel);
      addHoe(OreDictManager.TI.ingot(), ModItems.titanium_hoe);
      addSword(OreDictManager.CO.ingot(), ModItems.cobalt_sword);
      addPickaxe(OreDictManager.CO.ingot(), ModItems.cobalt_pickaxe);
      addAxe(OreDictManager.CO.ingot(), ModItems.cobalt_axe);
      addShovel(OreDictManager.CO.ingot(), ModItems.cobalt_shovel);
      addHoe(OreDictManager.CO.ingot(), ModItems.cobalt_hoe);
      addSword(OreDictManager.CMB.ingot(), ModItems.cmb_sword);
      addPickaxe(OreDictManager.CMB.ingot(), ModItems.cmb_pickaxe);
      addAxe(OreDictManager.CMB.ingot(), ModItems.cmb_axe);
      addShovel(OreDictManager.CMB.ingot(), ModItems.cmb_shovel);
      addHoe(OreDictManager.CMB.ingot(), ModItems.cmb_hoe);
      addSword(OreDictManager.DESH.ingot(), ModItems.desh_sword);
      addPickaxe(OreDictManager.DESH.ingot(), ModItems.desh_pickaxe);
      addAxe(OreDictManager.DESH.ingot(), ModItems.desh_axe);
      addShovel(OreDictManager.DESH.ingot(), ModItems.desh_shovel);
      addHoe(OreDictManager.DESH.ingot(), ModItems.desh_hoe);
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.elec_sword, 1),
         "RPR",
         "RPR",
         " B ",
         'P',
         OreDictManager.ANY_PLASTIC.ingot(),
         'D',
         OreDictManager.DURA.ingot(),
         'R',
         OreDictManager.DURA.bolt(),
         'M',
         ModItems.motor,
         'B',
         ItemBatteryPack.EnumBatteryPack.BATTERY_LEAD.stack()
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.elec_pickaxe, 1),
         "RDM",
         " PB",
         " P ",
         'P',
         OreDictManager.ANY_PLASTIC.ingot(),
         'D',
         OreDictManager.DURA.ingot(),
         'R',
         OreDictManager.DURA.bolt(),
         'M',
         ModItems.motor,
         'B',
         ItemBatteryPack.EnumBatteryPack.BATTERY_LEAD.stack()
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.elec_axe, 1),
         " DP",
         "RRM",
         " PB",
         'P',
         OreDictManager.ANY_PLASTIC.ingot(),
         'D',
         OreDictManager.DURA.ingot(),
         'R',
         OreDictManager.DURA.bolt(),
         'M',
         ModItems.motor,
         'B',
         ItemBatteryPack.EnumBatteryPack.BATTERY_LEAD.stack()
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.elec_shovel, 1),
         "  P",
         "RRM",
         "  B",
         'P',
         OreDictManager.ANY_PLASTIC.ingot(),
         'D',
         OreDictManager.DURA.ingot(),
         'R',
         OreDictManager.DURA.bolt(),
         'M',
         ModItems.motor,
         'B',
         ItemBatteryPack.EnumBatteryPack.BATTERY_LEAD.stack()
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.smashing_hammer, 1),
         "STS",
         "SPS",
         " P ",
         'S',
         OreDictManager.STEEL.block(),
         'T',
         OreDictManager.W.block(),
         'P',
         OreDictManager.ANY_PLASTIC.ingot()
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.meteorite_sword, 1), "  B", "GB ", "SG ", 'B', ModItems.blade_meteorite, 'G', OreDictManager.GOLD.plate(), 'S', "stickWood"
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.dwarven_pickaxe, 1), "CIC", " S ", " S ", 'C', OreDictManager.CU.ingot(), 'I', OreDictManager.IRON.ingot(), 'S', "stickWood"
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.bismuth_pickaxe, 1),
         " BM",
         "BPB",
         "TB ",
         'B',
         OreDictManager.BI.ingot(),
         'M',
         ModItems.ingot_meteorite,
         'P',
         ModItems.starmetal_pickaxe,
         'T',
         OreDictManager.W.bolt()
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.volcanic_pickaxe, 1),
         " BM",
         "BPB",
         "TB ",
         'B',
         ModItems.gem_volcanic,
         'M',
         ModItems.ingot_meteorite,
         'P',
         ModItems.starmetal_pickaxe,
         'T',
         OreDictManager.W.bolt()
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.chlorophyte_pickaxe, 1),
         " SD",
         "APS",
         "FA ",
         'S',
         ModItems.blades_steel,
         'D',
         ModItems.powder_chlorophyte,
         'A',
         OreDictManager.FIBER.ingot(),
         'P',
         ModItems.bismuth_pickaxe,
         'F',
         OreDictManager.DURA.bolt()
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.chlorophyte_pickaxe, 1),
         " SD",
         "APS",
         "FA ",
         'S',
         ModItems.blades_steel,
         'D',
         ModItems.powder_chlorophyte,
         'A',
         OreDictManager.FIBER.ingot(),
         'P',
         ModItems.volcanic_pickaxe,
         'F',
         OreDictManager.DURA.bolt()
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.mese_pickaxe, 1),
         " SD",
         "APS",
         "FA ",
         'S',
         ModItems.blades_desh,
         'D',
         ModItems.powder_dineutronium,
         'A',
         ModItems.plate_paa,
         'P',
         ModItems.chlorophyte_pickaxe,
         'F',
         ModItems.shimmer_handle
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.bismuth_axe, 1),
         " BM",
         "BPB",
         "TB ",
         'B',
         OreDictManager.BI.ingot(),
         'M',
         ModItems.ingot_meteorite,
         'P',
         ModItems.starmetal_axe,
         'T',
         OreDictManager.W.bolt()
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.volcanic_axe, 1),
         " BM",
         "BPB",
         "TB ",
         'B',
         ModItems.gem_volcanic,
         'M',
         ModItems.ingot_meteorite,
         'P',
         ModItems.starmetal_axe,
         'T',
         OreDictManager.W.bolt()
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.chlorophyte_axe, 1),
         " SD",
         "APS",
         "FA ",
         'S',
         ModItems.blades_steel,
         'D',
         ModItems.powder_chlorophyte,
         'A',
         OreDictManager.FIBER.ingot(),
         'P',
         ModItems.bismuth_axe,
         'F',
         OreDictManager.DURA.bolt()
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.chlorophyte_axe, 1),
         " SD",
         "APS",
         "FA ",
         'S',
         ModItems.blades_steel,
         'D',
         ModItems.powder_chlorophyte,
         'A',
         OreDictManager.FIBER.ingot(),
         'P',
         ModItems.volcanic_axe,
         'F',
         OreDictManager.DURA.bolt()
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.mese_axe, 1),
         " SD",
         "APS",
         "FA ",
         'S',
         ModItems.blades_desh,
         'D',
         ModItems.powder_dineutronium,
         'A',
         ModItems.plate_paa,
         'P',
         ModItems.chlorophyte_axe,
         'F',
         ModItems.shimmer_handle
      );
      CraftingManager.addRecipeAuto(
         ItemToolAbilityFueled.getEmptyTool(ModItems.chainsaw),
         "CCH",
         "BBP",
         "CCE",
         'H',
         OreDictManager.STEEL.shell(),
         'B',
         ModItems.blades_steel,
         'P',
         ModItems.piston_selenium,
         'C',
         ModBlocks.chain,
         'E',
         ModItems.canister_empty
      );
      CraftingManager.addRecipeAuto(new ItemStack(ModItems.crowbar, 1), "II", " I", " I", 'I', OreDictManager.STEEL.ingot());
      CraftingManager.addRecipeAuto(new ItemStack(ModItems.bottle_opener, 1), "S", "P", 'S', OreDictManager.STEEL.plate(), 'P', "plankWood");
      CraftingManager.addRecipeAuto(
         new ItemStack(Items.saddle, 1),
         "LLL",
         "LRL",
         " S ",
         'S',
         OreDictManager.STEEL.ingot(),
         'L',
         Items.leather,
         'R',
         OreDictManager.DictFrame.fromOne(ModItems.plant_item, ItemEnums.EnumPlantType.ROPE)
      );
      CraftingManager.addRecipeAuto(new ItemStack(ModItems.matchstick, 16), "I", "S", 'I', OreDictManager.S.dust(), 'S', "stickWood");
      CraftingManager.addRecipeAuto(new ItemStack(ModItems.matchstick, 24), "I", "S", 'I', OreDictManager.P_RED.dust(), 'S', "stickWood");
      CraftingManager.addRecipeAuto(new ItemStack(ModItems.wood_gavel, 1), "SWS", " R ", " R ", 'S', "slabWood", 'W', "logWood", 'R', "stickWood");
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.lead_gavel, 1), "PIP", "IGI", "PIP", 'P', ModItems.pellet_buckshot, 'I', OreDictManager.PB.ingot(), 'G', ModItems.wood_gavel
      );
      CraftingManager.addRecipeAuto(new ItemStack(ModItems.pipe_lead, 1), "II", " I", " I", 'I', OreDictManager.PB.pipe());
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.ullapool_caber, 1), "ITI", " S ", " S ", 'I', OreDictManager.IRON.plate(), 'T', Blocks.tnt, 'S', "stickWood"
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.rangefinder, 1),
         "GRC",
         "  S",
         'G',
         "paneGlass",
         'R',
         OreDictManager.REDSTONE.dust(),
         'C',
         OreDictManager.DictFrame.fromOne(ModItems.circuit, ItemCircuit.EnumCircuitType.BASIC),
         'S',
         OreDictManager.STEEL.plate()
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.designator, 1),
         "  A",
         "#B#",
         "#B#",
         '#',
         OreDictManager.ANY_PLASTIC.ingot(),
         'A',
         OreDictManager.STEEL.plate(),
         'B',
         OreDictManager.DictFrame.fromOne(ModItems.circuit, ItemCircuit.EnumCircuitType.BASIC)
      );
      CraftingManager.addShapelessAuto(
         new ItemStack(ModItems.designator_range, 1), ModItems.rangefinder, ModItems.designator, OreDictManager.ANY_PLASTIC.ingot()
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.designator_manual, 1),
         "  A",
         "#C#",
         "#B#",
         '#',
         OreDictManager.ANY_PLASTIC.ingot(),
         'A',
         OreDictManager.PB.plate(),
         'B',
         OreDictManager.DictFrame.fromOne(ModItems.circuit, ItemCircuit.EnumCircuitType.ADVANCED),
         'C',
         ModItems.designator
      );
      CraftingManager.addShapelessAuto(
         new ItemStack(ModItems.designator_arty_range, 1),
         ModItems.rangefinder,
         OreDictManager.DictFrame.fromOne(ModItems.circuit, ItemCircuit.EnumCircuitType.ADVANCED),
         OreDictManager.ANY_PLASTIC.ingot()
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.linker, 1),
         "I I",
         "ICI",
         "GGG",
         'I',
         OreDictManager.IRON.plate(),
         'G',
         OreDictManager.GOLD.plate(),
         'C',
         OreDictManager.DictFrame.fromOne(ModItems.circuit, ItemCircuit.EnumCircuitType.ADVANCED)
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.oil_detector, 1),
         "W I",
         "WCI",
         "PPP",
         'W',
         OreDictManager.GOLD.wireFine(),
         'I',
         OreDictManager.CU.ingot(),
         'C',
         OreDictManager.DictFrame.fromOne(ModItems.circuit, ItemCircuit.EnumCircuitType.ANALOG),
         'P',
         OreDictManager.STEEL.plate()
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.turret_chip, 1),
         "WWW",
         "CPC",
         "WWW",
         'W',
         OreDictManager.GOLD.wireFine(),
         'P',
         OreDictManager.ANY_PLASTIC.ingot(),
         'C',
         OreDictManager.DictFrame.fromOne(ModItems.circuit, ItemCircuit.EnumCircuitType.ADVANCED)
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.survey_scanner, 1),
         "SWS",
         " G ",
         "PCP",
         'W',
         OreDictManager.GOLD.wireFine(),
         'P',
         OreDictManager.ANY_PLASTIC.ingot(),
         'C',
         OreDictManager.DictFrame.fromOne(ModItems.circuit, ItemCircuit.EnumCircuitType.ADVANCED),
         'S',
         OreDictManager.STEEL.plate(),
         'G',
         OreDictManager.GOLD.ingot()
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.geiger_counter, 1),
         "GPP",
         "WCS",
         "WBB",
         'W',
         OreDictManager.GOLD.wireFine(),
         'P',
         OreDictManager.ANY_RUBBER.ingot(),
         'C',
         OreDictManager.DictFrame.fromOne(ModItems.circuit, ItemCircuit.EnumCircuitType.BASIC),
         'G',
         OreDictManager.GOLD.ingot(),
         'S',
         OreDictManager.STEEL.plate(),
         'B',
         OreDictManager.BE.ingot()
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.dosimeter, 1),
         "WGW",
         "WCW",
         "WBW",
         'W',
         "plankWood",
         'G',
         "paneGlass",
         'C',
         OreDictManager.DictFrame.fromOne(ModItems.circuit, ItemCircuit.EnumCircuitType.VACUUM_TUBE),
         'B',
         OreDictManager.BE.ingot()
      );
      CraftingManager.addShapelessAuto(new ItemStack(ModBlocks.geiger), ModItems.geiger_counter);
      CraftingManager.addShapelessAuto(
         new ItemStack(ModItems.digamma_diagnostic), ModItems.geiger_counter, OreDictManager.PO210.billet(), OreDictManager.ASBESTOS.ingot()
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.pollution_detector, 1),
         "SFS",
         "SCS",
         " S ",
         'S',
         OreDictManager.STEEL.plate(),
         'F',
         ModItems.filter_coal,
         'C',
         OreDictManager.DictFrame.fromOne(ModItems.circuit, ItemCircuit.EnumCircuitType.VACUUM_TUBE)
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.ore_density_scanner, 1),
         "VVV",
         "CSC",
         "GGG",
         'V',
         OreDictManager.DictFrame.fromOne(ModItems.circuit, ItemCircuit.EnumCircuitType.VACUUM_TUBE),
         'C',
         OreDictManager.DictFrame.fromOne(ModItems.circuit, ItemCircuit.EnumCircuitType.CAPACITOR),
         'S',
         OreDictManager.DictFrame.fromOne(ModItems.circuit, ItemCircuit.EnumCircuitType.CONTROLLER_CHASSIS),
         'G',
         OreDictManager.GOLD.plate()
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.defuser, 1), " PS", "P P", " P ", 'P', OreDictManager.ANY_PLASTIC.ingot(), 'S', OreDictManager.STEEL.plate()
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.coltan_tool, 1),
         "ACA",
         "CXC",
         "ACA",
         'A',
         OreDictManager.CU.ingot(),
         'C',
         OreDictManager.CINNABAR.crystal(),
         'X',
         Items.compass
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.reacher, 1),
         "BIB",
         "P P",
         "B B",
         'B',
         OreDictManager.W.bolt(),
         'I',
         OreDictManager.W.ingot(),
         'P',
         OreDictManager.ANY_RUBBER.ingot()
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.sat_designator, 1),
         "RRD",
         "PIC",
         "  P",
         'P',
         OreDictManager.GOLD.plate(),
         'R',
         Items.redstone,
         'C',
         OreDictManager.DictFrame.fromOne(ModItems.circuit, ItemCircuit.EnumCircuitType.ADVANCED),
         'D',
         ModItems.sat_chip,
         'I',
         OreDictManager.GOLD.ingot()
      );
      CraftingManager.addShapelessAuto(new ItemStack(ModItems.sat_relay), ModItems.sat_chip, ModItems.ducttape, ModItems.radar_linker);
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.settings_tool),
         " P ",
         "PCP",
         "III",
         'P',
         OreDictManager.IRON.plate(),
         'C',
         OreDictManager.DictFrame.fromOne(ModItems.circuit, ItemCircuit.EnumCircuitType.ANALOG),
         'I',
         ModItems.plate_polymer
      );
      CraftingManager.addRecipeAuto(new ItemStack(ModItems.pipette, 1), "  L", " G ", "G  ", 'L', OreDictManager.ANY_RUBBER.ingot(), 'G', "blockGlassColorless");
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.pipette_boron, 1), "  P", " B ", "B  ", 'P', OreDictManager.RUBBER.ingot(), 'B', ModBlocks.glass_boron
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.pipette_laboratory, 1),
         "  C",
         " R ",
         "P  ",
         'C',
         OreDictManager.DictFrame.fromOne(ModItems.circuit, ItemCircuit.EnumCircuitType.CHIP),
         'R',
         OreDictManager.RUBBER.ingot(),
         'P',
         ModItems.pipette_boron
      );
      CraftingManager.addRecipeAuto(new ItemStack(ModItems.siphon, 1), " GR", " GR", " G ", 'G', "blockGlassColorless", 'R', OreDictManager.ANY_RUBBER.ingot());
      CraftingManager.addRecipeAuto(new ItemStack(ModItems.mirror_tool), " A ", " IA", "I  ", 'A', OreDictManager.AL.ingot(), 'I', OreDictManager.IRON.ingot());
      CraftingManager.addRecipeAuto(new ItemStack(ModItems.rbmk_tool), " A ", " IA", "I  ", 'A', OreDictManager.PB.ingot(), 'I', OreDictManager.IRON.ingot());
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.power_net_tool),
         "WRW",
         " I ",
         " B ",
         'W',
         OreDictManager.MINGRADE.wireFine(),
         'R',
         OreDictManager.REDSTONE.dust(),
         'I',
         OreDictManager.IRON.ingot(),
         'B',
         ItemBatteryPack.EnumBatteryPack.BATTERY_LEAD.stack()
      );
      CraftingManager.addRecipeAuto(new ItemStack(ModItems.analysis_tool), "  G", " S ", "S  ", 'G', "paneGlass", 'S', OreDictManager.STEEL.ingot());
      CraftingManager.addRecipeAuto(new ItemStack(ModItems.toolbox), "CCC", "CIC", 'C', OreDictManager.CU.plate(), 'I', OreDictManager.IRON.ingot());
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.screwdriver, 1), "  I", " I ", "S  ", 'S', OreDictManager.STEEL.ingot(), 'I', OreDictManager.IRON.ingot()
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.screwdriver_desh, 1), "  I", " I ", "S  ", 'S', OreDictManager.ANY_PLASTIC.ingot(), 'I', OreDictManager.DESH.ingot()
      );
      CraftingManager.addRecipeAuto(new ItemStack(ModItems.hand_drill), " D", "S ", " S", 'D', OreDictManager.DURA.ingot(), 'S', "stickWood");
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.hand_drill_desh), " D", "S ", " S", 'D', OreDictManager.DESH.ingot(), 'S', OreDictManager.ANY_PLASTIC.ingot()
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.chemistry_set), "GIG", "GCG", 'G', "blockGlass", 'I', OreDictManager.IRON.ingot(), 'C', OreDictManager.CU.ingot()
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.chemistry_set_boron),
         "GIG",
         "GCG",
         'G',
         ModBlocks.glass_boron,
         'I',
         OreDictManager.STEEL.ingot(),
         'C',
         OreDictManager.CO.ingot()
      );
      CraftingManager.addRecipeAuto(
         ItemBlowtorch.getEmptyTool(ModItems.blowtorch), "CC ", " I ", "CCC", 'C', OreDictManager.CU.plate(), 'I', OreDictManager.IRON.ingot()
      );
      CraftingManager.addRecipeAuto(
         ItemBlowtorch.getEmptyTool(ModItems.acetylene_torch),
         "SS ",
         " PS",
         " T ",
         'S',
         OreDictManager.STEEL.plate(),
         'P',
         OreDictManager.ANY_PLASTIC.ingot(),
         'T',
         ModItems.tank_steel
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.boltgun),
         "DPS",
         " RD",
         " D ",
         'D',
         OreDictManager.DURA.ingot(),
         'P',
         OreDictManager.DictFrame.fromOne(ModItems.part_generic, ItemGenericPart.EnumPartType.PISTON_PNEUMATIC),
         'R',
         OreDictManager.RUBBER.ingot(),
         'S',
         OreDictManager.STEEL.shell()
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.rebar_placer), "RDR", "DWD", "RDR", 'R', ModBlocks.rebar, 'D', ModItems.ducttape, 'W', ModItems.wrench
      );
      CraftingManager.addShapelessAuto(new ItemStack(ModItems.bobmazon), Items.book, Items.gold_nugget, Items.string, "dyeBlue");
      CraftingManager.addRecipeAuto(
         ItemModMinecart.createCartItem(ItemModMinecart.EnumCartBase.WOOD, ItemModMinecart.EnumMinecart.EMPTY), "P P", "WPW", 'P', "slabWood", 'W', "plankWood"
      );
      CraftingManager.addRecipeAuto(
         ItemModMinecart.createCartItem(ItemModMinecart.EnumCartBase.STEEL, ItemModMinecart.EnumMinecart.EMPTY),
         "P P",
         "IPI",
         'P',
         OreDictManager.STEEL.plate(),
         'I',
         OreDictManager.STEEL.ingot()
      );
      CraftingManager.addShapelessAuto(
         ItemModMinecart.createCartItem(ItemModMinecart.EnumCartBase.PAINTED, ItemModMinecart.EnumMinecart.EMPTY),
         ItemModMinecart.createCartItem(ItemModMinecart.EnumCartBase.STEEL, ItemModMinecart.EnumMinecart.EMPTY),
         "dyeRed"
      );
      CraftingManager.addRecipeAuto(new ItemStack(ModItems.boat_rubber), "L L", "LLL", 'L', OreDictManager.ANY_RUBBER.ingot());

      for (ItemModMinecart.EnumCartBase base : ItemModMinecart.EnumCartBase.values()) {
         if (ItemModMinecart.EnumMinecart.DESTROYER.supportsBase(base)) {
            CraftingManager.addRecipeAuto(
               ItemModMinecart.createCartItem(base, ItemModMinecart.EnumMinecart.DESTROYER),
               "S S",
               "BLB",
               "SCS",
               'S',
               OreDictManager.STEEL.ingot(),
               'B',
               ModItems.blades_steel,
               'L',
               Fluids.LAVA.getDict(1000),
               'C',
               ItemModMinecart.createCartItem(base, ItemModMinecart.EnumMinecart.EMPTY)
            );
         }

         if (ItemModMinecart.EnumMinecart.POWDER.supportsBase(base)) {
            CraftingManager.addRecipeAuto(
               ItemModMinecart.createCartItem(base, ItemModMinecart.EnumMinecart.POWDER),
               "PPP",
               "PCP",
               "PPP",
               'P',
               Items.gunpowder,
               'C',
               ItemModMinecart.createCartItem(base, ItemModMinecart.EnumMinecart.EMPTY)
            );
         }

         if (ItemModMinecart.EnumMinecart.SEMTEX.supportsBase(base)) {
            CraftingManager.addRecipeAuto(
               ItemModMinecart.createCartItem(base, ItemModMinecart.EnumMinecart.SEMTEX),
               "S",
               "C",
               'S',
               ModBlocks.semtex,
               'C',
               ItemModMinecart.createCartItem(base, ItemModMinecart.EnumMinecart.EMPTY)
            );
         }
      }

      net.minecraft.item.crafting.CraftingManager.getInstance()
         .addRecipe(
            OreDictManager.DictFrame.fromOne(ModItems.cart, ItemModMinecart.EnumMinecart.CRATE),
            new Object[]{"C", "S", 'C', ModBlocks.crate_steel, 'S', Items.minecart}
         )
         .func_92100_c();
      if (GeneralConfig.enableLBSM && GeneralConfig.enableLBSMSimpleToolRecipes) {
         addSword(OreDictManager.CO.block(), ModItems.cobalt_decorated_sword);
         addPickaxe(OreDictManager.CO.block(), ModItems.cobalt_decorated_pickaxe);
         addAxe(OreDictManager.CO.block(), ModItems.cobalt_decorated_axe);
         addShovel(OreDictManager.CO.block(), ModItems.cobalt_decorated_shovel);
         addHoe(OreDictManager.CO.block(), ModItems.cobalt_decorated_hoe);
         addSword(OreDictManager.STAR.ingot(), ModItems.starmetal_sword);
         addPickaxe(OreDictManager.STAR.ingot(), ModItems.starmetal_pickaxe);
         addAxe(OreDictManager.STAR.ingot(), ModItems.starmetal_axe);
         addShovel(OreDictManager.STAR.ingot(), ModItems.starmetal_shovel);
         addHoe(OreDictManager.STAR.ingot(), ModItems.starmetal_hoe);
         addSword(OreDictManager.SA326.ingot(), ModItems.schrabidium_sword);
         addPickaxe(OreDictManager.SA326.ingot(), ModItems.schrabidium_pickaxe);
         addAxe(OreDictManager.SA326.ingot(), ModItems.schrabidium_axe);
         addShovel(OreDictManager.SA326.ingot(), ModItems.schrabidium_shovel);
         addHoe(OreDictManager.SA326.ingot(), ModItems.schrabidium_hoe);
      } else {
         CraftingManager.addRecipeAuto(
            new ItemStack(ModItems.starmetal_sword, 1),
            " I ",
            " B ",
            "ISI",
            'I',
            OreDictManager.STAR.ingot(),
            'S',
            ModItems.ring_starmetal,
            'B',
            ModItems.cobalt_decorated_sword
         );
         CraftingManager.addRecipeAuto(
            new ItemStack(ModItems.starmetal_pickaxe, 1),
            "ISI",
            " B ",
            " I ",
            'I',
            OreDictManager.STAR.ingot(),
            'S',
            ModItems.ring_starmetal,
            'B',
            ModItems.cobalt_decorated_pickaxe
         );
         CraftingManager.addRecipeAuto(
            new ItemStack(ModItems.starmetal_axe, 1),
            "IS",
            "IB",
            " I",
            'I',
            OreDictManager.STAR.ingot(),
            'S',
            ModItems.ring_starmetal,
            'B',
            ModItems.cobalt_decorated_axe
         );
         CraftingManager.addRecipeAuto(
            new ItemStack(ModItems.starmetal_shovel, 1), "I", "B", "I", 'I', OreDictManager.STAR.ingot(), 'B', ModItems.cobalt_decorated_shovel
         );
         CraftingManager.addRecipeAuto(
            new ItemStack(ModItems.starmetal_hoe, 1),
            "IS",
            " B",
            " I",
            'I',
            OreDictManager.STAR.ingot(),
            'S',
            ModItems.ring_starmetal,
            'B',
            ModItems.cobalt_decorated_hoe
         );
         CraftingManager.addRecipeAuto(
            new ItemStack(ModItems.schrabidium_sword, 1),
            "I",
            "W",
            "S",
            'I',
            OreDictManager.SA326.block(),
            'W',
            ModItems.desh_sword,
            'S',
            OreDictManager.ANY_PLASTIC.ingot()
         );
         CraftingManager.addRecipeAuto(
            new ItemStack(ModItems.schrabidium_pickaxe, 1),
            "BSB",
            " W ",
            " P ",
            'B',
            ModItems.blades_desh,
            'S',
            OreDictManager.SA326.block(),
            'W',
            ModItems.desh_pickaxe,
            'P',
            OreDictManager.ANY_PLASTIC.ingot()
         );
         CraftingManager.addRecipeAuto(
            new ItemStack(ModItems.schrabidium_axe, 1),
            "BS",
            "BW",
            " P",
            'B',
            ModItems.blades_desh,
            'S',
            OreDictManager.SA326.block(),
            'W',
            ModItems.desh_axe,
            'P',
            OreDictManager.ANY_PLASTIC.ingot()
         );
         CraftingManager.addRecipeAuto(
            new ItemStack(ModItems.schrabidium_shovel, 1),
            "B",
            "W",
            "P",
            'B',
            OreDictManager.SA326.block(),
            'W',
            ModItems.desh_shovel,
            'P',
            OreDictManager.ANY_PLASTIC.ingot()
         );
         CraftingManager.addRecipeAuto(
            new ItemStack(ModItems.schrabidium_hoe, 1),
            "IW",
            " S",
            " S",
            'I',
            OreDictManager.SA326.ingot(),
            'W',
            ModItems.desh_hoe,
            'S',
            OreDictManager.ANY_PLASTIC.ingot()
         );
      }
   }

   public static void addSword(Object ingot, Item sword) {
      addTool(ingot, sword, patternSword);
   }

   public static void addPickaxe(Object ingot, Item pick) {
      addTool(ingot, pick, patternPick);
   }

   public static void addAxe(Object ingot, Item axe) {
      addTool(ingot, axe, patternAxe);
   }

   public static void addShovel(Object ingot, Item shovel) {
      addTool(ingot, shovel, patternShovel);
   }

   public static void addHoe(Object ingot, Item hoe) {
      addTool(ingot, hoe, patternHoe);
   }

   public static void addTool(Object ingot, Item tool, String[] pattern) {
      CraftingManager.addRecipeAuto(new ItemStack(tool), pattern, 'X', ingot, '#', "stickWood");
   }
}

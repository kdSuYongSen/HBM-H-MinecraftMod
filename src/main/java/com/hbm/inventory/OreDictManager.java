package com.hbm.inventory;

import com.hbm.blocks.BlockEnums;
import com.hbm.blocks.ModBlocks;
import com.hbm.blocks.generic.BlockOreBasalt;
import com.hbm.crafting.MineralRecipes;
import com.hbm.hazard.HazardData;
import com.hbm.hazard.HazardEntry;
import com.hbm.hazard.HazardRegistry;
import com.hbm.hazard.HazardSystem;
import com.hbm.interfaces.NotableComments;
import com.hbm.inventory.material.MaterialShapes;
import com.hbm.inventory.material.Mats;
import com.hbm.inventory.material.NTMMaterial;
import com.hbm.items.ItemEnums;
import com.hbm.items.ModItems;
import com.hbm.items.special.ItemAutogen;
import com.hbm.items.special.ItemBedrockOre;
import com.hbm.main.MainRegistry;
import com.hbm.util.Compat;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;
import net.minecraftforge.oredict.OreDictionary.OreRegisterEvent;

@NotableComments
public class OreDictManager {
   private static final HashMap<String, HashSet<String>> reRegistration = new HashMap<>();
   public static final String KEY_STICK = "stickWood";
   public static final String KEY_ANYGLASS = "blockGlass";
   public static final String KEY_CLEARGLASS = "blockGlassColorless";
   public static final String KEY_ANYPANE = "paneGlass";
   public static final String KEY_CLEARPANE = "paneGlassColorless";
   public static final String KEY_BRICK = "ingotBrick";
   public static final String KEY_NETHERBRICK = "ingotBrickNether";
   public static final String KEY_SLIME = "slimeball";
   public static final String KEY_LOG = "logWood";
   public static final String KEY_PLANKS = "plankWood";
   public static final String KEY_SLAB = "slabWood";
   public static final String KEY_LEAVES = "treeLeaves";
   public static final String KEY_SAPLING = "treeSapling";
   public static final String KEY_SAND = "sand";
   public static final String KEY_STONE = "stone";
   public static final String KEY_COBBLESTONE = "cobblestone";
   public static final String KEY_BLACK = "dyeBlack";
   public static final String KEY_RED = "dyeRed";
   public static final String KEY_GREEN = "dyeGreen";
   public static final String KEY_BROWN = "dyeBrown";
   public static final String KEY_BLUE = "dyeBlue";
   public static final String KEY_PURPLE = "dyePurple";
   public static final String KEY_CYAN = "dyeCyan";
   public static final String KEY_LIGHTGRAY = "dyeLightGray";
   public static final String KEY_GRAY = "dyeGray";
   public static final String KEY_PINK = "dyePink";
   public static final String KEY_LIME = "dyeLime";
   public static final String KEY_YELLOW = "dyeYellow";
   public static final String KEY_LIGHTBLUE = "dyeLightBlue";
   public static final String KEY_MAGENTA = "dyeMagenta";
   public static final String KEY_ORANGE = "dyeOrange";
   public static final String KEY_WHITE = "dyeWhite";
   public static final String KEY_OIL_TAR = "oiltar";
   public static final String KEY_CRACK_TAR = "cracktar";
   public static final String KEY_COAL_TAR = "coaltar";
   public static final String KEY_WOOD_TAR = "woodtar";
   public static final String KEY_UNIVERSAL_TANK = "ntmuniversaltank";
   public static final String KEY_HAZARD_TANK = "ntmhazardtank";
   public static final String KEY_UNIVERSAL_BARREL = "ntmuniversalbarrel";
   public static final String KEY_TOOL_SCREWDRIVER = "ntmscrewdriver";
   public static final String KEY_TOOL_HANDDRILL = "ntmhanddrill";
   public static final String KEY_TOOL_CHEMISTRYSET = "ntmchemistryset";
   public static final String KEY_TOOL_TORCH = "ntmtorch";
   public static final String KEY_GLYPHID_MEAT = "glyphidMeat";
   public static final OreDictManager.DictFrame WOOD = new OreDictManager.DictFrame("Wood");
   public static final OreDictManager.DictFrame BONE = new OreDictManager.DictFrame("Bone");
   public static final OreDictManager.DictFrame COAL = new OreDictManager.DictFrame("Coal");
   public static final OreDictManager.DictFrame IRON = new OreDictManager.DictFrame("Iron");
   public static final OreDictManager.DictFrame GOLD = new OreDictManager.DictFrame("Gold");
   public static final OreDictManager.DictFrame LAPIS = new OreDictManager.DictFrame("Lapis");
   public static final OreDictManager.DictFrame REDSTONE = new OreDictManager.DictFrame("Redstone");
   public static final OreDictManager.DictFrame NETHERQUARTZ = new OreDictManager.DictFrame("NetherQuartz");
   public static final OreDictManager.DictFrame QUARTZ = new OreDictManager.DictFrame("Quartz");
   public static final OreDictManager.DictFrame DIAMOND = new OreDictManager.DictFrame("Diamond");
   public static final OreDictManager.DictFrame EMERALD = new OreDictManager.DictFrame("Emerald");
   public static final OreDictManager.DictFrame U = new OreDictManager.DictFrame(Compat.isModLoaded("gregtech") ? "Uraninite" : "Uranium");
   public static final OreDictManager.DictFrame U233 = new OreDictManager.DictFrame("Uranium233", "U233");
   public static final OreDictManager.DictFrame U235 = new OreDictManager.DictFrame("Uranium235", "U235");
   public static final OreDictManager.DictFrame U238 = new OreDictManager.DictFrame("Uranium238", "U238");
   public static final OreDictManager.DictFrame TH232 = new OreDictManager.DictFrame("Thorium232", "Th232", "Thorium");
   public static final OreDictManager.DictFrame PU = new OreDictManager.DictFrame("Plutonium");
   public static final OreDictManager.DictFrame PURG = new OreDictManager.DictFrame("PlutoniumRG");
   public static final OreDictManager.DictFrame PU238 = new OreDictManager.DictFrame("Plutonium238", "Pu238");
   public static final OreDictManager.DictFrame PU239 = new OreDictManager.DictFrame("Plutonium239", "Pu239");
   public static final OreDictManager.DictFrame PU240 = new OreDictManager.DictFrame("Plutonium240", "Pu240");
   public static final OreDictManager.DictFrame PU241 = new OreDictManager.DictFrame("Plutonium241", "Pu241");
   public static final OreDictManager.DictFrame AM241 = new OreDictManager.DictFrame("Americium241", "Am241");
   public static final OreDictManager.DictFrame AM242 = new OreDictManager.DictFrame("Americium242", "Am242");
   public static final OreDictManager.DictFrame AMRG = new OreDictManager.DictFrame("AmericiumRG");
   public static final OreDictManager.DictFrame NP237 = new OreDictManager.DictFrame("Neptunium237", "Np237", "Neptunium");
   public static final OreDictManager.DictFrame PO210 = new OreDictManager.DictFrame("Polonium210", "Po210", "Polonium");
   public static final OreDictManager.DictFrame TC99 = new OreDictManager.DictFrame("Technetium99", "Tc99");
   public static final OreDictManager.DictFrame RA226 = new OreDictManager.DictFrame("Radium226", "Ra226");
   public static final OreDictManager.DictFrame AC227 = new OreDictManager.DictFrame("Actinium227", "Ac227");
   public static final OreDictManager.DictFrame CO60 = new OreDictManager.DictFrame("Cobalt60", "Co60");
   public static final OreDictManager.DictFrame AU198 = new OreDictManager.DictFrame("Gold198", "Au198");
   public static final OreDictManager.DictFrame PB209 = new OreDictManager.DictFrame("Lead209", "Pb209");
   public static final OreDictManager.DictFrame SA326 = new OreDictManager.DictFrame("Schrabidium");
   public static final OreDictManager.DictFrame SA327 = new OreDictManager.DictFrame("Solinium");
   public static final OreDictManager.DictFrame SBD = new OreDictManager.DictFrame("Schrabidate");
   public static final OreDictManager.DictFrame SRN = new OreDictManager.DictFrame("Schraranium");
   public static final OreDictManager.DictFrame GH336 = new OreDictManager.DictFrame("Ghiorsium336", "Gh336");
   public static final OreDictManager.DictFrame MUD = new OreDictManager.DictFrame("WatzMud");
   public static final OreDictManager.DictFrame TI = new OreDictManager.DictFrame("Titanium");
   public static final OreDictManager.DictFrame CU = new OreDictManager.DictFrame("Copper");
   public static final OreDictManager.DictFrame MINGRADE = new OreDictManager.DictFrame("Mingrade");
   public static final OreDictManager.DictFrame W = new OreDictManager.DictFrame("Tungsten");
   public static final OreDictManager.DictFrame WC = new OreDictManager.DictFrame("TungstenCarbide");
   public static final OreDictManager.DictFrame AL = new OreDictManager.DictFrame("Aluminum");
   public static final OreDictManager.DictFrame STEEL = new OreDictManager.DictFrame("Steel");
   public static final OreDictManager.DictFrame TCALLOY = new OreDictManager.DictFrame("TcAlloy");
   public static final OreDictManager.DictFrame CDALLOY = new OreDictManager.DictFrame("CdAlloy");
   public static final OreDictManager.DictFrame BBRONZE = new OreDictManager.DictFrame("BismuthBronze");
   public static final OreDictManager.DictFrame ABRONZE = new OreDictManager.DictFrame("ArsenicBronze");
   public static final OreDictManager.DictFrame BSCCO = new OreDictManager.DictFrame("BSCCO");
   public static final OreDictManager.DictFrame PB = new OreDictManager.DictFrame("Lead");
   public static final OreDictManager.DictFrame BI = new OreDictManager.DictFrame("Bismuth");
   public static final OreDictManager.DictFrame AS = new OreDictManager.DictFrame("Arsenic");
   public static final OreDictManager.DictFrame CA = new OreDictManager.DictFrame("Calcium");
   public static final OreDictManager.DictFrame CD = new OreDictManager.DictFrame("Cadmium");
   public static final OreDictManager.DictFrame TA = new OreDictManager.DictFrame("Tantalum");
   public static final OreDictManager.DictFrame COLTAN = new OreDictManager.DictFrame("Coltan");
   public static final OreDictManager.DictFrame NB = new OreDictManager.DictFrame("Niobium");
   public static final OreDictManager.DictFrame BE = new OreDictManager.DictFrame("Beryllium");
   public static final OreDictManager.DictFrame CO = new OreDictManager.DictFrame("Cobalt");
   public static final OreDictManager.DictFrame B = new OreDictManager.DictFrame("Boron");
   public static final OreDictManager.DictFrame SI = new OreDictManager.DictFrame("Silicon");
   public static final OreDictManager.DictFrame GRAPHITE = new OreDictManager.DictFrame("Graphite");
   public static final OreDictManager.DictFrame CARBON = new OreDictManager.DictFrame("Carbon");
   public static final OreDictManager.DictFrame DURA = new OreDictManager.DictFrame("DuraSteel");
   public static final OreDictManager.DictFrame POLYMER = new OreDictManager.DictFrame("Polymer");
   public static final OreDictManager.DictFrame BAKELITE = new OreDictManager.DictFrame("Bakelite");
   public static final OreDictManager.DictFrame PET = new OreDictManager.DictFrame("PET");
   public static final OreDictManager.DictFrame PC = new OreDictManager.DictFrame("Polycarbonate");
   public static final OreDictManager.DictFrame PVC = new OreDictManager.DictFrame("PVC");
   public static final OreDictManager.DictFrame LATEX = new OreDictManager.DictFrame("Latex");
   public static final OreDictManager.DictFrame RUBBER = new OreDictManager.DictFrame("Rubber");
   public static final OreDictManager.DictFrame MAGTUNG = new OreDictManager.DictFrame("MagnetizedTungsten");
   public static final OreDictManager.DictFrame CMB = new OreDictManager.DictFrame("CMBSteel");
   public static final OreDictManager.DictFrame DESH = new OreDictManager.DictFrame("WorkersAlloy");
   public static final OreDictManager.DictFrame STAR = new OreDictManager.DictFrame("Starmetal");
   public static final OreDictManager.DictFrame GUNMETAL = new OreDictManager.DictFrame("GunMetal");
   public static final OreDictManager.DictFrame WEAPONSTEEL = new OreDictManager.DictFrame("WeaponSteel");
   public static final OreDictManager.DictFrame BIGMT = new OreDictManager.DictFrame("Saturnite");
   public static final OreDictManager.DictFrame FERRO = new OreDictManager.DictFrame("Ferrouranium");
   public static final OreDictManager.DictFrame EUPH = new OreDictManager.DictFrame("Euphemium");
   public static final OreDictManager.DictFrame DNT = new OreDictManager.DictFrame("Dineutronium");
   public static final OreDictManager.DictFrame FIBER = new OreDictManager.DictFrame("Fiberglass");
   public static final OreDictManager.DictFrame ASBESTOS = new OreDictManager.DictFrame("Asbestos");
   public static final OreDictManager.DictFrame OSMIRIDIUM = new OreDictManager.DictFrame("Osmiridium");
   public static final OreDictManager.DictFrame S = new OreDictManager.DictFrame("Sulfur");
   public static final OreDictManager.DictFrame KNO = new OreDictManager.DictFrame("Saltpeter");
   public static final OreDictManager.DictFrame F = new OreDictManager.DictFrame("Fluorite");
   public static final OreDictManager.DictFrame LIGNITE = new OreDictManager.DictFrame("Lignite");
   public static final OreDictManager.DictFrame COALCOKE = new OreDictManager.DictFrame("CoalCoke");
   public static final OreDictManager.DictFrame PETCOKE = new OreDictManager.DictFrame("PetCoke");
   public static final OreDictManager.DictFrame LIGCOKE = new OreDictManager.DictFrame("LigniteCoke");
   public static final OreDictManager.DictFrame CINNABAR = new OreDictManager.DictFrame("Cinnabar");
   public static final OreDictManager.DictFrame BORAX = new OreDictManager.DictFrame("Borax");
   public static final OreDictManager.DictFrame CHLOROCALCITE = new OreDictManager.DictFrame("Chlorocalcite");
   public static final OreDictManager.DictFrame MOLYSITE = new OreDictManager.DictFrame("Molysite");
   public static final OreDictManager.DictFrame SODALITE = new OreDictManager.DictFrame("Sodalite");
   public static final OreDictManager.DictFrame VOLCANIC = new OreDictManager.DictFrame("Volcanic");
   public static final OreDictManager.DictFrame HEMATITE = new OreDictManager.DictFrame("Hematite");
   public static final OreDictManager.DictFrame MALACHITE = new OreDictManager.DictFrame("Malachite");
   public static final OreDictManager.DictFrame ILMENITE = new OreDictManager.DictFrame("Ilmenite");
   public static final OreDictManager.DictFrame LIMESTONE = new OreDictManager.DictFrame("Limestone");
   public static final OreDictManager.DictFrame SLAG = new OreDictManager.DictFrame("Slag");
   public static final OreDictManager.DictFrame BAUXITE = new OreDictManager.DictFrame("Bauxite");
   public static final OreDictManager.DictFrame CRYOLITE = new OreDictManager.DictFrame("Cryolite");
   public static final OreDictManager.DictFrame LI = new OreDictManager.DictFrame("Lithium");
   public static final OreDictManager.DictFrame NA = new OreDictManager.DictFrame("Sodium");
   public static final OreDictManager.DictFrame P_WHITE = new OreDictManager.DictFrame("WhitePhosphorus");
   public static final OreDictManager.DictFrame P_RED = new OreDictManager.DictFrame("RedPhosphorus");
   public static final OreDictManager.DictFrame AUSTRALIUM = new OreDictManager.DictFrame("Australium");
   public static final OreDictManager.DictFrame RAREEARTH = new OreDictManager.DictFrame("RareEarth");
   public static final OreDictManager.DictFrame LA = new OreDictManager.DictFrame("Lanthanum");
   public static final OreDictManager.DictFrame ZR = new OreDictManager.DictFrame("Zirconium");
   public static final OreDictManager.DictFrame ND = new OreDictManager.DictFrame("Neodymium");
   public static final OreDictManager.DictFrame CE = new OreDictManager.DictFrame("Cerium");
   public static final OreDictManager.DictFrame I = new OreDictManager.DictFrame("Iodine");
   public static final OreDictManager.DictFrame AT = new OreDictManager.DictFrame("Astatine");
   public static final OreDictManager.DictFrame CS = new OreDictManager.DictFrame("Caesium");
   public static final OreDictManager.DictFrame ST = new OreDictManager.DictFrame("Strontium");
   public static final OreDictManager.DictFrame BR = new OreDictManager.DictFrame("Bromine");
   public static final OreDictManager.DictFrame TS = new OreDictManager.DictFrame("Tennessine");
   public static final OreDictManager.DictFrame SR = new OreDictManager.DictFrame("Strontium");
   public static final OreDictManager.DictFrame SR90 = new OreDictManager.DictFrame("Strontium90", "Sr90");
   public static final OreDictManager.DictFrame I131 = new OreDictManager.DictFrame("Iodine131", "I131");
   public static final OreDictManager.DictFrame XE135 = new OreDictManager.DictFrame("Xenon135", "Xe135");
   public static final OreDictManager.DictFrame CS137 = new OreDictManager.DictFrame("Caesium137", "Cs137");
   public static final OreDictManager.DictFrame AT209 = new OreDictManager.DictFrame("Astatine209", "At209");
   public static final OreDictManager.DictGroup ANY_RUBBER = new OreDictManager.DictGroup("AnyRubber", LATEX, RUBBER);
   public static final OreDictManager.DictGroup ANY_PLASTIC = new OreDictManager.DictGroup("AnyPlastic", POLYMER, BAKELITE);
   public static final OreDictManager.DictGroup ANY_HARDPLASTIC = new OreDictManager.DictGroup("AnyHardPlastic", PC, PVC);
   public static final OreDictManager.DictGroup ANY_RESISTANTALLOY = new OreDictManager.DictGroup("AnyResistantAlloy", TCALLOY, CDALLOY);
   public static final OreDictManager.DictGroup ANY_BISMOIDBRONZE = new OreDictManager.DictGroup("AnyBismoidBronze", BBRONZE, ABRONZE);
   public static final OreDictManager.DictFrame ANY_GUNPOWDER = new OreDictManager.DictFrame("AnyPropellant");
   public static final OreDictManager.DictFrame ANY_SMOKELESS = new OreDictManager.DictFrame("AnySmokeless");
   public static final OreDictManager.DictFrame ANY_PLASTICEXPLOSIVE = new OreDictManager.DictFrame("AnyPlasticexplosive");
   public static final OreDictManager.DictFrame ANY_HIGHEXPLOSIVE = new OreDictManager.DictFrame("AnyHighexplosive");
   public static final OreDictManager.DictFrame ANY_COKE = new OreDictManager.DictFrame("AnyCoke", "Coke");
   public static final OreDictManager.DictFrame ANY_CONCRETE = new OreDictManager.DictFrame("Concrete");
   public static final OreDictManager.DictGroup ANY_TAR = new OreDictManager.DictGroup("Tar", "oiltar", "coaltar", "cracktar", "woodtar");
   public static final OreDictManager.DictGroup ANY_BISMOID = new OreDictManager.DictGroup("AnyBismoid", BI, AS);
   public static final OreDictManager.DictFrame ANY_ASH = new OreDictManager.DictFrame("Ash");
   private static boolean recursionBrake = false;
   public static final HashSet<RecipesCommon.ComparableStack> arcSmeltable = new HashSet<>();

   public static void registerOres() {
      COAL.gem(Items.coal).dustSmall(ModItems.powder_coal_tiny).dust(ModItems.powder_coal);
      IRON.plate(ModItems.plate_iron).dust(ModItems.powder_iron).ore(ModBlocks.ore_gneiss_iron);
      GOLD.plate(ModItems.plate_gold).dust(ModItems.powder_gold).ore(ModBlocks.ore_gneiss_gold);
      LAPIS.dust(ModItems.powder_lapis);
      NETHERQUARTZ.gem(Items.quartz).dust(ModItems.powder_quartz).ore(Blocks.quartz_ore);
      QUARTZ.dust(ModItems.powder_quartz);
      DIAMOND.dust(ModItems.powder_diamond).ore(ModBlocks.gravel_diamond, ModBlocks.ore_sellafield_diamond);
      EMERALD.dust(ModItems.powder_emerald).ore(ModBlocks.ore_sellafield_emerald);
      U.rad(0.35F)
         .nugget(ModItems.nugget_uranium)
         .billet(ModItems.billet_uranium)
         .ingot(ModItems.ingot_uranium)
         .dust(ModItems.powder_uranium)
         .block(ModBlocks.block_uranium)
         .ore(
            ModBlocks.ore_uranium,
            ModBlocks.ore_uranium_scorched,
            ModBlocks.ore_gneiss_uranium,
            ModBlocks.ore_gneiss_uranium_scorched,
            ModBlocks.ore_nether_uranium,
            ModBlocks.ore_nether_uranium_scorched,
            ModBlocks.ore_sellafield_uranium_scorched
         )
         .oreNether(ModBlocks.ore_nether_uranium, ModBlocks.ore_nether_uranium_scorched);
      U233.rad(5.0F).nugget(ModItems.nugget_u233).billet(ModItems.billet_u233).ingot(ModItems.ingot_u233).block(ModBlocks.block_u233);
      U235.rad(1.0F).nugget(ModItems.nugget_u235).billet(ModItems.billet_u235).ingot(ModItems.ingot_u235).block(ModBlocks.block_u235);
      U238.rad(0.25F).nugget(ModItems.nugget_u238).billet(ModItems.billet_u238).ingot(ModItems.ingot_u238).block(ModBlocks.block_u238);
      TH232.rad(0.1F)
         .nugget(ModItems.nugget_th232)
         .billet(ModItems.billet_th232)
         .ingot(ModItems.ingot_th232)
         .dust(ModItems.powder_thorium)
         .block(ModBlocks.block_thorium)
         .ore(ModBlocks.ore_thorium);
      PU.rad(7.5F)
         .nugget(ModItems.nugget_plutonium)
         .billet(ModItems.billet_plutonium)
         .ingot(ModItems.ingot_plutonium)
         .dust(ModItems.powder_plutonium)
         .block(ModBlocks.block_plutonium)
         .ore(ModBlocks.ore_nether_plutonium)
         .oreNether(ModBlocks.ore_nether_plutonium);
      PURG.rad(6.25F).nugget(ModItems.nugget_pu_mix).billet(ModItems.billet_pu_mix).ingot(ModItems.ingot_pu_mix).block(ModBlocks.block_pu_mix);
      PU238.rad(10.0F).hot(3.0F).nugget(ModItems.nugget_pu238).billet(ModItems.billet_pu238).ingot(ModItems.ingot_pu238).block(ModBlocks.block_pu238);
      PU239.rad(5.0F).nugget(ModItems.nugget_pu239).billet(ModItems.billet_pu239).ingot(ModItems.ingot_pu239).block(ModBlocks.block_pu239);
      PU240.rad(7.5F).nugget(ModItems.nugget_pu240).billet(ModItems.billet_pu240).ingot(ModItems.ingot_pu240).block(ModBlocks.block_pu240);
      PU241.rad(25.0F).nugget(ModItems.nugget_pu241).billet(ModItems.billet_pu241).ingot(ModItems.ingot_pu241);
      AM241.rad(8.5F).nugget(ModItems.nugget_am241).billet(ModItems.billet_am241).ingot(ModItems.ingot_am241);
      AM242.rad(9.5F).nugget(ModItems.nugget_am242).billet(ModItems.billet_am242).ingot(ModItems.ingot_am242);
      AMRG.rad(9.0F).nugget(ModItems.nugget_am_mix).billet(ModItems.billet_am_mix).ingot(ModItems.ingot_am_mix);
      NP237.rad(2.5F)
         .nugget(ModItems.nugget_neptunium)
         .billet(ModItems.billet_neptunium)
         .ingot(ModItems.ingot_neptunium)
         .dust(ModItems.powder_neptunium)
         .block(ModBlocks.block_neptunium);
      PO210.rad(75.0F)
         .hot(3.0F)
         .nugget(ModItems.nugget_polonium)
         .billet(ModItems.billet_polonium)
         .ingot(ModItems.ingot_polonium)
         .dust(ModItems.powder_polonium)
         .block(ModBlocks.block_polonium);
      TC99.rad(2.75F).nugget(ModItems.nugget_technetium).billet(ModItems.billet_technetium).ingot(ModItems.ingot_technetium);
      RA226.rad(7.5F)
         .nugget(ModItems.nugget_ra226)
         .billet(ModItems.billet_ra226)
         .ingot(ModItems.ingot_ra226)
         .dust(ModItems.powder_ra226)
         .block(ModBlocks.block_ra226);
      AC227.rad(30.0F)
         .nugget(ModItems.nugget_actinium)
         .billet(ModItems.billet_actinium)
         .ingot(ModItems.ingot_actinium)
         .dust(ModItems.powder_actinium)
         .block(ModBlocks.block_actinium)
         .dustSmall(ModItems.powder_actinium_tiny);
      CO60.rad(30.0F).hot(1.0F).nugget(ModItems.nugget_co60).billet(ModItems.billet_co60).ingot(ModItems.ingot_co60).dust(ModItems.powder_co60);
      AU198.rad(500.0F).hot(5.0F).nugget(ModItems.nugget_au198).billet(ModItems.billet_au198).ingot(ModItems.ingot_au198).dust(ModItems.powder_au198);
      PB209.rad(10000.0F).blinding(50.0F).hot(7.0F).nugget(ModItems.nugget_pb209).billet(ModItems.billet_pb209).ingot(ModItems.ingot_pb209);
      SA326.rad(15.0F)
         .blinding(50.0F)
         .nugget(ModItems.nugget_schrabidium)
         .billet(ModItems.billet_schrabidium)
         .ingot(ModItems.ingot_schrabidium)
         .dust(ModItems.powder_schrabidium)
         .plate(ModItems.plate_schrabidium)
         .plateCast(Mats.MAT_SCHRABIDIUM.make(ModItems.plate_cast))
         .block(ModBlocks.block_schrabidium)
         .ore(ModBlocks.ore_schrabidium, ModBlocks.ore_gneiss_schrabidium, ModBlocks.ore_nether_schrabidium, ModBlocks.ore_sellafield_schrabidium)
         .oreNether(ModBlocks.ore_nether_schrabidium);
      SA327.rad(17.5F)
         .blinding(50.0F)
         .nugget(ModItems.nugget_solinium)
         .billet(ModItems.billet_solinium)
         .ingot(ModItems.ingot_solinium)
         .block(ModBlocks.block_solinium);
      SBD.rad(1.5F).blinding(50.0F).ingot(ModItems.ingot_schrabidate).dust(ModItems.powder_schrabidate).block(ModBlocks.block_schrabidate);
      SRN.rad(1.5F).blinding(50.0F).ingot(ModItems.ingot_schraranium).block(ModBlocks.block_schraranium);
      GH336.rad(5.0F).nugget(ModItems.nugget_gh336).billet(ModItems.billet_gh336).ingot(ModItems.ingot_gh336);
      MUD.rad(1.0F).ingot(ModItems.ingot_mud);
      TI.ingot(ModItems.ingot_titanium)
         .dust(ModItems.powder_titanium)
         .plate(ModItems.plate_titanium)
         .block(ModBlocks.block_titanium)
         .ore(ModBlocks.ore_titanium);
      CU.ingot(ModItems.ingot_copper)
         .dust(ModItems.powder_copper)
         .plate(ModItems.plate_copper)
         .block(ModBlocks.block_copper)
         .ore(ModBlocks.ore_copper, ModBlocks.ore_gneiss_copper);
      MINGRADE.ingot(ModItems.ingot_red_copper).dust(ModItems.powder_red_copper).block(ModBlocks.block_red_copper);
      W.ingot(ModItems.ingot_tungsten)
         .dust(ModItems.powder_tungsten)
         .block(ModBlocks.block_tungsten)
         .ore(ModBlocks.ore_tungsten, ModBlocks.ore_nether_tungsten)
         .oreNether(ModBlocks.ore_nether_tungsten);
      WC.ingot(ModItems.ingot_tungsten_carbide);
      AL.ingot(ModItems.ingot_aluminium)
         .dust(ModItems.powder_aluminium)
         .plate(ModItems.plate_aluminium)
         .block(ModBlocks.block_aluminium)
         .ore(ModBlocks.ore_aluminium);
      STEEL.ingot(ModItems.ingot_steel)
         .dustSmall(ModItems.powder_steel_tiny)
         .dust(ModItems.powder_steel)
         .plate(ModItems.plate_steel)
         .block(ModBlocks.block_steel);
      TCALLOY.ingot(ModItems.ingot_tcalloy).dust(ModItems.powder_tcalloy).block(ModBlocks.block_tcalloy);
      CDALLOY.ingot(ModItems.ingot_cdalloy).block(ModBlocks.block_cdalloy);
      BBRONZE.ingot(ModItems.ingot_bismuth_bronze);
      ABRONZE.ingot(ModItems.ingot_arsenic_bronze);
      BSCCO.ingot(ModItems.ingot_bscco);
      PB.nugget(ModItems.nugget_lead)
         .ingot(ModItems.ingot_lead)
         .dust(ModItems.powder_lead)
         .plate(ModItems.plate_lead)
         .block(ModBlocks.block_lead)
         .ore(ModBlocks.ore_lead);
      BI.nugget(ModItems.nugget_bismuth)
         .billet(ModItems.billet_bismuth)
         .ingot(ModItems.ingot_bismuth)
         .dust(ModItems.powder_bismuth)
         .block(ModBlocks.block_bismuth);
      AS.nugget(ModItems.nugget_arsenic).ingot(ModItems.ingot_arsenic);
      CA.ingot(ModItems.ingot_calcium).dust(ModItems.powder_calcium);
      CD.ingot(ModItems.ingot_cadmium).dust(ModItems.powder_cadmium).block(ModBlocks.block_cadmium);
      TA.nugget(ModItems.nugget_tantalium)
         .gem(ModItems.gem_tantalium)
         .ingot(ModItems.ingot_tantalium)
         .dust(ModItems.powder_tantalium)
         .block(ModBlocks.block_tantalium);
      COLTAN.ingot(ModItems.fragment_coltan).dust(ModItems.powder_coltan_ore).block(ModBlocks.block_coltan).ore(ModBlocks.ore_coltan);
      NB.nugget(ModItems.nugget_niobium, ModItems.fragment_niobium)
         .ingot(ModItems.ingot_niobium)
         .dustSmall(ModItems.powder_niobium_tiny)
         .dust(ModItems.powder_niobium)
         .block(ModBlocks.block_niobium);
      BE.nugget(ModItems.nugget_beryllium)
         .billet(ModItems.billet_beryllium)
         .ingot(ModItems.ingot_beryllium)
         .dust(ModItems.powder_beryllium)
         .block(ModBlocks.block_beryllium)
         .ore(ModBlocks.ore_beryllium);
      CO.nugget(ModItems.fragment_cobalt)
         .nugget(ModItems.nugget_cobalt)
         .billet(ModItems.billet_cobalt)
         .ingot(ModItems.ingot_cobalt)
         .dust(ModItems.powder_cobalt)
         .dustSmall(ModItems.powder_cobalt_tiny)
         .block(ModBlocks.block_cobalt)
         .ore(ModBlocks.ore_cobalt, ModBlocks.ore_nether_cobalt);
      B.nugget(ModItems.fragment_boron)
         .ingot(ModItems.ingot_boron)
         .dustSmall(ModItems.powder_boron_tiny)
         .dust(ModItems.powder_boron)
         .block(ModBlocks.block_boron);
      SI.nugget(ModItems.nugget_silicon).billet(ModItems.billet_silicon).ingot(ModItems.ingot_silicon);
      GRAPHITE.ingot(ModItems.ingot_graphite).block(ModBlocks.block_graphite);
      CARBON.ingot(ModItems.ingot_graphite).block(ModBlocks.block_graphite);
      DURA.ingot(ModItems.ingot_dura_steel).dust(ModItems.powder_dura_steel).plate(ModItems.plate_dura_steel).block(ModBlocks.block_dura_steel);
      POLYMER.ingot(ModItems.ingot_polymer).dust(ModItems.powder_polymer).block(ModBlocks.block_polymer);
      BAKELITE.ingot(ModItems.ingot_bakelite).dust(ModItems.powder_bakelite).block(ModBlocks.block_bakelite);
      LATEX.gem(ModItems.ball_resin).ingot(ModItems.ingot_biorubber);
      RUBBER.ingot(ModItems.ingot_rubber).block(ModBlocks.block_rubber);
      PC.ingot(ModItems.ingot_pc);
      PVC.ingot(ModItems.ingot_pvc);
      MAGTUNG.ingot(ModItems.ingot_magnetized_tungsten).dust(ModItems.powder_magnetized_tungsten).block(ModBlocks.block_magnetized_tungsten);
      CMB.ingot(ModItems.ingot_combine_steel).dust(ModItems.powder_combine_steel).plate(ModItems.plate_combine_steel).block(ModBlocks.block_combine_steel);
      DESH.nugget(ModItems.nugget_desh).ingot(ModItems.ingot_desh).dust(ModItems.powder_desh).block(ModBlocks.block_desh);
      STAR.ingot(ModItems.ingot_starmetal).block(ModBlocks.block_starmetal);
      GUNMETAL.ingot(ModItems.ingot_gunmetal).plate(ModItems.plate_gunmetal);
      WEAPONSTEEL.ingot(ModItems.ingot_weaponsteel).plate(ModItems.plate_weaponsteel);
      BIGMT.ingot(ModItems.ingot_saturnite).plate(ModItems.plate_saturnite);
      FERRO.ingot(ModItems.ingot_ferrouranium);
      EUPH.nugget(ModItems.nugget_euphemium).ingot(ModItems.ingot_euphemium).dust(ModItems.powder_euphemium).block(ModBlocks.block_euphemium);
      DNT.nugget(ModItems.nugget_dineutronium).ingot(ModItems.ingot_dineutronium).dust(ModItems.powder_dineutronium).block(ModBlocks.block_dineutronium);
      FIBER.ingot(ModItems.ingot_fiberglass).block(ModBlocks.block_fiberglass);
      ASBESTOS.asbestos(1.0F)
         .ingot(ModItems.ingot_asbestos)
         .dust(ModItems.powder_asbestos)
         .block(ModBlocks.block_asbestos)
         .ore(
            ModBlocks.ore_asbestos,
            ModBlocks.ore_gneiss_asbestos,
            OreDictManager.DictFrame.fromOne(ModBlocks.ore_basalt, BlockOreBasalt.EnumBasaltOreType.ASBESTOS),
            OreDictManager.DictFrame.fromOne(ModBlocks.stone_resource, BlockEnums.EnumStoneType.ASBESTOS)
         );
      OSMIRIDIUM.nugget(ModItems.nugget_osmiridium).ingot(ModItems.ingot_osmiridium);
      S.dust(ModItems.sulfur)
         .block(ModBlocks.block_sulfur)
         .ore(
            ModBlocks.ore_sulfur,
            ModBlocks.ore_nether_sulfur,
            OreDictManager.DictFrame.fromOne(ModBlocks.ore_basalt, BlockOreBasalt.EnumBasaltOreType.SULFUR),
            OreDictManager.DictFrame.fromOne(ModBlocks.stone_resource, BlockEnums.EnumStoneType.SULFUR)
         )
         .oreNether(ModBlocks.ore_nether_sulfur);
      KNO.dust(ModItems.niter).block(ModBlocks.block_niter).ore(ModBlocks.ore_niter);
      F.dust(ModItems.fluorite)
         .block(ModBlocks.block_fluorite)
         .ore(ModBlocks.ore_fluorite, OreDictManager.DictFrame.fromOne(ModBlocks.ore_basalt, BlockOreBasalt.EnumBasaltOreType.FLUORITE));
      LIGNITE.gem(ModItems.lignite).dust(ModItems.powder_lignite).ore(ModBlocks.ore_lignite);
      COALCOKE.gem(OreDictManager.DictFrame.fromOne(ModItems.coke, ItemEnums.EnumCokeType.COAL))
         .block(OreDictManager.DictFrame.fromOne(ModBlocks.block_coke, ItemEnums.EnumCokeType.COAL));
      PETCOKE.gem(OreDictManager.DictFrame.fromOne(ModItems.coke, ItemEnums.EnumCokeType.PETROLEUM))
         .block(OreDictManager.DictFrame.fromOne(ModBlocks.block_coke, ItemEnums.EnumCokeType.PETROLEUM));
      LIGCOKE.gem(OreDictManager.DictFrame.fromOne(ModItems.coke, ItemEnums.EnumCokeType.LIGNITE))
         .block(OreDictManager.DictFrame.fromOne(ModBlocks.block_coke, ItemEnums.EnumCokeType.LIGNITE));
      CINNABAR.crystal(ModItems.cinnebar).gem(ModItems.cinnebar).ore(ModBlocks.ore_cinnebar, ModBlocks.ore_depth_cinnebar);
      BORAX.dust(ModItems.powder_borax).ore(ModBlocks.ore_depth_borax);
      CHLOROCALCITE.dust(ModItems.powder_chlorocalcite);
      MOLYSITE.dust(ModItems.powder_molysite).ore(OreDictManager.DictFrame.fromOne(ModBlocks.ore_basalt, BlockOreBasalt.EnumBasaltOreType.MOLYSITE));
      SODALITE.gem(ModItems.gem_sodalite);
      VOLCANIC.gem(ModItems.gem_volcanic).ore(OreDictManager.DictFrame.fromOne(ModBlocks.ore_basalt, BlockOreBasalt.EnumBasaltOreType.GEM));
      HEMATITE.ore(OreDictManager.DictFrame.fromOne(ModBlocks.stone_resource, BlockEnums.EnumStoneType.HEMATITE));
      MALACHITE.ingot(OreDictManager.DictFrame.fromOne(ModItems.chunk_ore, ItemEnums.EnumChunkType.MALACHITE))
         .ore(OreDictManager.DictFrame.fromOne(ModBlocks.stone_resource, BlockEnums.EnumStoneType.MALACHITE));
      ILMENITE.ingot(OreDictManager.DictFrame.fromOne(ModItems.chunk_ore, ItemEnums.EnumChunkType.ILMENITE));
      LIMESTONE.dust(ModItems.powder_limestone).ore(OreDictManager.DictFrame.fromOne(ModBlocks.stone_resource, BlockEnums.EnumStoneType.LIMESTONE));
      BAUXITE.ore(OreDictManager.DictFrame.fromOne(ModBlocks.stone_resource, BlockEnums.EnumStoneType.BAUXITE));
      CRYOLITE.crystal(OreDictManager.DictFrame.fromOne(ModItems.chunk_ore, ItemEnums.EnumChunkType.CRYOLITE));
      SLAG.block(ModBlocks.block_slag);
      LI.hydro(1.0F)
         .hazNugget()
         .ingot(ModItems.lithium)
         .dustSmall(ModItems.powder_lithium_tiny)
         .dust(ModItems.powder_lithium)
         .block(ModBlocks.block_lithium)
         .ore(ModBlocks.ore_gneiss_lithium);
      NA.hydro(1.0F).hazNugget().hazIngot().dust(ModItems.powder_sodium);
      P_WHITE.hot(5.0F).ingot(ModItems.ingot_phosphorus).block(ModBlocks.block_white_phosphorus);
      P_RED.dust(ModItems.powder_fire).block(ModBlocks.block_red_phosphorus);
      AUSTRALIUM.nugget(ModItems.nugget_australium)
         .billet(ModItems.billet_australium)
         .ingot(ModItems.ingot_australium)
         .dust(ModItems.powder_australium)
         .block(ModBlocks.block_australium)
         .ore(ModBlocks.ore_australium);
      RAREEARTH.ingot(OreDictManager.DictFrame.fromOne(ModItems.chunk_ore, ItemEnums.EnumChunkType.RARE)).ore(ModBlocks.ore_rare, ModBlocks.ore_gneiss_rare);
      LA.nugget(ModItems.fragment_lanthanium)
         .ingot(ModItems.ingot_lanthanium)
         .dustSmall(ModItems.powder_lanthanium_tiny)
         .dust(ModItems.powder_lanthanium)
         .block(ModBlocks.block_lanthanium);
      ZR.nugget(ModItems.nugget_zirconium)
         .ingot(ModItems.ingot_zirconium)
         .billet(ModItems.billet_zirconium)
         .dust(ModItems.powder_zirconium)
         .block(ModBlocks.block_zirconium)
         .ore(ModBlocks.ore_depth_zirconium);
      ND.nugget(ModItems.fragment_neodymium)
         .dustSmall(ModItems.powder_neodymium_tiny)
         .dust(ModItems.powder_neodymium)
         .ore(ModBlocks.ore_depth_nether_neodymium)
         .oreNether(ModBlocks.ore_depth_nether_neodymium);
      CE.nugget(ModItems.fragment_cerium).dustSmall(ModItems.powder_cerium_tiny).dust(ModItems.powder_cerium);
      I.dust(ModItems.powder_iodine);
      AT.dust(ModItems.powder_astatine);
      CS.dust(ModItems.powder_caesium);
      ST.dust(ModItems.powder_strontium);
      BR.dust(ModItems.powder_bromine);
      TS.dust(ModItems.powder_tennessine);
      SR.hot(1.0F).hydro(1.0F).hazIngot().dust(ModItems.powder_strontium).hazNugget();
      SR90.rad(15.0F)
         .hot(1.0F)
         .hydro(1.0F)
         .dustSmall(ModItems.powder_sr90_tiny)
         .dust(ModItems.powder_sr90)
         .ingot(ModItems.ingot_sr90)
         .billet(ModItems.billet_sr90)
         .nugget(ModItems.nugget_sr90);
      I131.rad(150.0F).hot(1.0F).dustSmall(ModItems.powder_i131_tiny).dust(ModItems.powder_i131);
      XE135.rad(1250.0F).hot(10.0F).dustSmall(ModItems.powder_xe135_tiny).dust(ModItems.powder_xe135);
      CS137.rad(20.0F).hot(3.0F).hydro(3.0F).dustSmall(ModItems.powder_cs137_tiny).dust(ModItems.powder_cs137);
      AT209.rad(7500.0F).hot(20.0F).dust(ModItems.powder_at209);
      ANY_GUNPOWDER.dust(Items.gunpowder, ModItems.ballistite, ModItems.cordite);
      ANY_SMOKELESS.dust(ModItems.ballistite, ModItems.cordite);
      ANY_PLASTICEXPLOSIVE.ingot(ModItems.ingot_semtex, ModItems.ingot_c4);
      ANY_HIGHEXPLOSIVE.ingot(ModItems.ball_tnt).ingot(ModItems.ball_tatb);
      ANY_CONCRETE.any(ModBlocks.concrete, ModBlocks.concrete_smooth, ModBlocks.concrete_asbestos, ModBlocks.ducrete, ModBlocks.ducrete_smooth);

      for (int i = 0; i < 16; i++) {
         ANY_CONCRETE.any(new ItemStack(ModBlocks.concrete_colored, 1, i));
      }

      for (int i = 0; i < 16; i++) {
         ANY_CONCRETE.any(new ItemStack(ModBlocks.concrete_colored_ext, 1, i));
      }

      ANY_COKE.gem(OreDictManager.DictFrame.fromAll(ModItems.coke, ItemEnums.EnumCokeType.class))
         .block(OreDictManager.DictFrame.fromAll(ModBlocks.block_coke, ItemEnums.EnumCokeType.class));
      ANY_ASH.any(
         OreDictManager.DictFrame.fromOne(ModItems.powder_ash, ItemEnums.EnumAshType.WOOD),
         OreDictManager.DictFrame.fromOne(ModItems.powder_ash, ItemEnums.EnumAshType.COAL),
         OreDictManager.DictFrame.fromOne(ModItems.powder_ash, ItemEnums.EnumAshType.MISC),
         OreDictManager.DictFrame.fromOne(ModItems.powder_ash, ItemEnums.EnumAshType.FLY),
         OreDictManager.DictFrame.fromOne(ModItems.powder_ash, ItemEnums.EnumAshType.SOOT)
      );
      OreDictionary.registerOre("oiltar", OreDictManager.DictFrame.fromOne(ModItems.oil_tar, ItemEnums.EnumTarType.CRUDE));
      OreDictionary.registerOre("cracktar", OreDictManager.DictFrame.fromOne(ModItems.oil_tar, ItemEnums.EnumTarType.CRACK));
      OreDictionary.registerOre("coaltar", OreDictManager.DictFrame.fromOne(ModItems.oil_tar, ItemEnums.EnumTarType.COAL));
      OreDictionary.registerOre("woodtar", OreDictManager.DictFrame.fromOne(ModItems.oil_tar, ItemEnums.EnumTarType.WOOD));
      OreDictionary.registerOre("ntmuniversaltank", new ItemStack(ModItems.fluid_tank_full, 1, 32767));
      OreDictionary.registerOre("ntmhazardtank", new ItemStack(ModItems.fluid_tank_lead_full, 1, 32767));
      OreDictionary.registerOre("ntmuniversalbarrel", new ItemStack(ModItems.fluid_barrel_full, 1, 32767));
      OreDictionary.registerOre("ntmscrewdriver", new ItemStack(ModItems.screwdriver, 1, 32767));
      OreDictionary.registerOre("ntmscrewdriver", new ItemStack(ModItems.screwdriver_desh, 1, 32767));
      OreDictionary.registerOre("ntmhanddrill", new ItemStack(ModItems.hand_drill, 1, 32767));
      OreDictionary.registerOre("ntmhanddrill", new ItemStack(ModItems.hand_drill_desh, 1, 32767));
      OreDictionary.registerOre("ntmchemistryset", new ItemStack(ModItems.chemistry_set, 1, 32767));
      OreDictionary.registerOre("ntmchemistryset", new ItemStack(ModItems.chemistry_set_boron, 1, 32767));
      OreDictionary.registerOre("ntmtorch", new ItemStack(ModItems.blowtorch, 1, 32767));
      OreDictionary.registerOre("ntmtorch", new ItemStack(ModItems.acetylene_torch, 1, 32767));
      OreDictionary.registerOre("glyphidMeat", new ItemStack(ModItems.glyphid_meat));
      OreDictionary.registerOre("glyphidMeat", new ItemStack(ModItems.glyphid_meat_grilled));

      for (NTMMaterial mat : Mats.orderedList) {
         if (mat.smeltable == NTMMaterial.SmeltingBehavior.SMELTABLE) {
            if (mat.autogen.contains(MaterialShapes.CASTPLATE)) {
               for (String name : mat.names) {
                  OreDictionary.registerOre(MaterialShapes.CASTPLATE.name() + name, new ItemStack(ModItems.plate_cast, 1, mat.id));
               }
            }

            if (mat.autogen.contains(MaterialShapes.WELDEDPLATE)) {
               for (String name : mat.names) {
                  OreDictionary.registerOre(MaterialShapes.WELDEDPLATE.name() + name, new ItemStack(ModItems.plate_welded, 1, mat.id));
               }
            }

            if (mat.autogen.contains(MaterialShapes.DENSEWIRE)) {
               for (String name : mat.names) {
                  OreDictionary.registerOre(MaterialShapes.DENSEWIRE.name() + name, new ItemStack(ModItems.wire_dense, 1, mat.id));
               }
            }
         }

         if (mat.autogen.contains(MaterialShapes.BOLT)) {
            for (String name : mat.names) {
               OreDictionary.registerOre(MaterialShapes.BOLT.name() + name, new ItemStack(ModItems.bolt, 1, mat.id));
            }
         }

         if (mat.autogen.contains(MaterialShapes.INGOT)) {
            for (String name : mat.names) {
               OreDictionary.registerOre(MaterialShapes.INGOT.name() + name, new ItemStack(ModItems.ingot_raw, 1, mat.id));
            }
         }

         if (mat.autogen.contains(MaterialShapes.NUGGET)) {
            for (String name : mat.names) {
               OreDictionary.registerOre(MaterialShapes.NUGGET.name() + name, new ItemStack(ModItems.nugget_raw, 1, mat.id));
            }
         }

         if (mat.autogen.contains(MaterialShapes.SHELL)) {
            for (String name : mat.names) {
               OreDictionary.registerOre(MaterialShapes.SHELL.name() + name, new ItemStack(ModItems.shell, 1, mat.id));
            }
         }

         if (mat.autogen.contains(MaterialShapes.PIPE)) {
            for (String name : mat.names) {
               OreDictionary.registerOre(MaterialShapes.PIPE.name() + name, new ItemStack(ModItems.pipe, 1, mat.id));
            }
         }

         if (mat.autogen.contains(MaterialShapes.FRAGMENT)) {
            for (String name : mat.names) {
               OreDictionary.registerOre(MaterialShapes.FRAGMENT.name() + name, new ItemStack(ModItems.bedrock_ore_fragment, 1, mat.id));
            }
         }

         if (mat.autogen.contains(MaterialShapes.WIRE)) {
            for (String name : mat.names) {
               OreDictionary.registerOre(MaterialShapes.WIRE.name() + name, new ItemStack(ModItems.wire_fine, 1, mat.id));
            }
         }

         if (mat.autogen.contains(MaterialShapes.LIGHTBARREL)) {
            for (String name : mat.names) {
               OreDictionary.registerOre(MaterialShapes.LIGHTBARREL.name() + name, new ItemStack(ModItems.part_barrel_light, 1, mat.id));
            }
         }

         if (mat.autogen.contains(MaterialShapes.HEAVYBARREL)) {
            for (String name : mat.names) {
               OreDictionary.registerOre(MaterialShapes.HEAVYBARREL.name() + name, new ItemStack(ModItems.part_barrel_heavy, 1, mat.id));
            }
         }

         if (mat.autogen.contains(MaterialShapes.LIGHTRECEIVER)) {
            for (String name : mat.names) {
               OreDictionary.registerOre(MaterialShapes.LIGHTRECEIVER.name() + name, new ItemStack(ModItems.part_receiver_light, 1, mat.id));
            }
         }

         if (mat.autogen.contains(MaterialShapes.HEAVYRECEIVER)) {
            for (String name : mat.names) {
               OreDictionary.registerOre(MaterialShapes.HEAVYRECEIVER.name() + name, new ItemStack(ModItems.part_receiver_heavy, 1, mat.id));
            }
         }

         if (mat.autogen.contains(MaterialShapes.MECHANISM)) {
            for (String name : mat.names) {
               OreDictionary.registerOre(MaterialShapes.MECHANISM.name() + name, new ItemStack(ModItems.part_mechanism, 1, mat.id));
            }
         }

         if (mat.autogen.contains(MaterialShapes.STOCK)) {
            for (String name : mat.names) {
               OreDictionary.registerOre(MaterialShapes.STOCK.name() + name, new ItemStack(ModItems.part_stock, 1, mat.id));
            }
         }

         if (mat.autogen.contains(MaterialShapes.GRIP)) {
            for (String name : mat.names) {
               OreDictionary.registerOre(MaterialShapes.GRIP.name() + name, new ItemStack(ModItems.part_grip, 1, mat.id));
            }
         }

         for (Item custom : MaterialShapes.customShapesItem) {
            MaterialShapes customShape = ((ItemAutogen)custom).getShape();
            if (mat.autogen.contains(customShape)) {
               for (String name : mat.names) {
                  OreDictionary.registerOre(customShape.name() + name, new ItemStack(custom, 1, mat.id));
               }
            }
         }
      }

      for (ItemBedrockOre.EnumBedrockOre ore : ItemBedrockOre.EnumBedrockOre.values()) {
         OreDictionary.registerOre("ore" + ore.oreName, new ItemStack(ModItems.ore_enriched, 1, ore.ordinal()));
      }

      OreDictionary.registerOre("itemRubber", ModItems.ingot_rubber);
      OreDictionary.registerOre("coalCoke", OreDictManager.DictFrame.fromOne(ModItems.coke, ItemEnums.EnumCokeType.COAL));

      for (String name : new String[]{"fuelCoke", "coke"}) {
         OreDictionary.registerOre(name, OreDictManager.DictFrame.fromOne(ModItems.coke, ItemEnums.EnumCokeType.COAL));
         OreDictionary.registerOre(name, OreDictManager.DictFrame.fromOne(ModItems.coke, ItemEnums.EnumCokeType.LIGNITE));
         OreDictionary.registerOre(name, OreDictManager.DictFrame.fromOne(ModItems.coke, ItemEnums.EnumCokeType.PETROLEUM));
      }

      OreDictionary.registerOre("briquetteCoal", OreDictManager.DictFrame.fromOne(ModItems.briquette, ItemEnums.EnumBriquetteType.COAL));
      OreDictionary.registerOre("briquetteLignite", OreDictManager.DictFrame.fromOne(ModItems.briquette, ItemEnums.EnumBriquetteType.LIGNITE));
      OreDictionary.registerOre("briquetteWood", OreDictManager.DictFrame.fromOne(ModItems.briquette, ItemEnums.EnumBriquetteType.WOOD));
      OreDictionary.registerOre("logWood", ModBlocks.pink_log);
      OreDictionary.registerOre("logWoodPink", ModBlocks.pink_log);
      OreDictionary.registerOre("plankWood", ModBlocks.pink_planks);
      OreDictionary.registerOre("plankWoodPink", ModBlocks.pink_planks);
      OreDictionary.registerOre("slabWood", ModBlocks.pink_slab);
      OreDictionary.registerOre("slabWoodPink", ModBlocks.pink_slab);
      OreDictionary.registerOre("stairWood", ModBlocks.pink_stairs);
      OreDictionary.registerOre("stairWoodPink", ModBlocks.pink_stairs);
      String[] dyes = new String[]{
         "Black", "Red", "Green", "Brown", "Blue", "Purple", "Cyan", "LightGray", "Gray", "Pink", "Lime", "Yellow", "LightBlue", "Magenta", "Orange", "White"
      };

      for (int i = 0; i < 16; i++) {
         String dyeName = "dye" + dyes[i];
         OreDictionary.registerOre(dyeName, new ItemStack(ModItems.chemical_dye, 1, i));
         OreDictionary.registerOre(dyeName, new ItemStack(ModItems.crayon, 1, i));
      }

      OreDictionary.registerOre("dye", new ItemStack(ModItems.chemical_dye, 1, 32767));
      OreDictionary.registerOre("dye", new ItemStack(ModItems.crayon, 1, 32767));
      OreDictionary.registerOre("dyeRed", ModItems.cinnebar);
      OreDictionary.registerOre("dye", ModItems.cinnebar);
      OreDictionary.registerOre("dyeYellow", ModItems.sulfur);
      OreDictionary.registerOre("dye", ModItems.sulfur);
      OreDictionary.registerOre("dyeBlack", ModItems.powder_coal);
      OreDictionary.registerOre("dye", ModItems.powder_coal);
      OreDictionary.registerOre("dyeBrown", ModItems.powder_lignite);
      OreDictionary.registerOre("dye", ModItems.powder_lignite);
      OreDictionary.registerOre("dyeLightGray", ModItems.powder_titanium);
      OreDictionary.registerOre("dye", ModItems.powder_titanium);
      OreDictionary.registerOre("dyeWhite", ModItems.fluorite);
      OreDictionary.registerOre("dye", ModItems.fluorite);
      OreDictionary.registerOre("dyeBlue", ModItems.powder_lapis);
      OreDictionary.registerOre("dye", ModItems.powder_lapis);
      OreDictionary.registerOre("dyeBlack", OreDictManager.DictFrame.fromOne(ModItems.oil_tar, ItemEnums.EnumTarType.CRUDE));
      OreDictionary.registerOre("dyeBlack", OreDictManager.DictFrame.fromOne(ModItems.oil_tar, ItemEnums.EnumTarType.CRACK));
      OreDictionary.registerOre("dyeGray", OreDictManager.DictFrame.fromOne(ModItems.oil_tar, ItemEnums.EnumTarType.COAL));
      OreDictionary.registerOre("dyeBrown", OreDictManager.DictFrame.fromOne(ModItems.oil_tar, ItemEnums.EnumTarType.WOOD));
      OreDictionary.registerOre("dyeCyan", OreDictManager.DictFrame.fromOne(ModItems.oil_tar, ItemEnums.EnumTarType.WAX));
      OreDictionary.registerOre("dyeWhite", OreDictManager.DictFrame.fromOne(ModItems.oil_tar, ItemEnums.EnumTarType.PARAFFIN));
      OreDictionary.registerOre("dye", new ItemStack(ModItems.oil_tar, 1, 32767));
      OreDictionary.registerOre("dyeOrange", ModItems.powder_cadmium);
      OreDictionary.registerOre("dye", ModItems.powder_cadmium);
      OreDictionary.registerOre("dyeLightGray", OreDictManager.DictFrame.fromOne(ModItems.powder_ash, ItemEnums.EnumAshType.WOOD));
      OreDictionary.registerOre("dyeBlack", OreDictManager.DictFrame.fromOne(ModItems.powder_ash, ItemEnums.EnumAshType.COAL));
      OreDictionary.registerOre("dyeGray", OreDictManager.DictFrame.fromOne(ModItems.powder_ash, ItemEnums.EnumAshType.MISC));
      OreDictionary.registerOre("dyeBrown", OreDictManager.DictFrame.fromOne(ModItems.powder_ash, ItemEnums.EnumAshType.FLY));
      OreDictionary.registerOre("dyeBlack", OreDictManager.DictFrame.fromOne(ModItems.powder_ash, ItemEnums.EnumAshType.SOOT));
      OreDictionary.registerOre("dyeMagenta", OreDictManager.DictFrame.fromOne(ModItems.powder_ash, ItemEnums.EnumAshType.FULLERENE));
      OreDictionary.registerOre("dye", new ItemStack(ModItems.powder_ash, 1, 32767));
      OreDictionary.registerOre("blockGlass", ModBlocks.glass_boron);
      OreDictionary.registerOre("blockGlass", ModBlocks.glass_lead);
      OreDictionary.registerOre("blockGlass", ModBlocks.glass_uranium);
      OreDictionary.registerOre("blockGlass", ModBlocks.glass_trinitite);
      OreDictionary.registerOre("blockGlass", ModBlocks.glass_polonium);
      OreDictionary.registerOre("blockGlass", ModBlocks.glass_ash);
      OreDictionary.registerOre("blockGlassYellow", ModBlocks.glass_uranium);
      OreDictionary.registerOre("blockGlassLime", ModBlocks.glass_trinitite);
      OreDictionary.registerOre("blockGlassRed", ModBlocks.glass_polonium);
      OreDictionary.registerOre("blockGlassBlack", ModBlocks.glass_ash);
      OreDictionary.registerOre("container1000lubricant", ModItems.bdcl);
      OreDictionary.registerOre("itemSilicon", ModItems.billet_silicon);

      for (NTMMaterial mat : Mats.orderedList) {
         if (mat.autogen.contains(MaterialShapes.FRAGMENT)) {
            String name = mat.names[0];
            if (!OreDictionary.getOres(MaterialShapes.DUST.name() + name).isEmpty()) {
               MineralRecipes.add9To1(
                  mat.make(ModItems.bedrock_ore_fragment), ((ItemStack)OreDictionary.getOres(MaterialShapes.DUST.name() + name).get(0)).copy()
               );
            } else if (!OreDictionary.getOres(MaterialShapes.GEM.name() + name).isEmpty()) {
               MineralRecipes.add9To1(
                  mat.make(ModItems.bedrock_ore_fragment), ((ItemStack)OreDictionary.getOres(MaterialShapes.GEM.name() + name).get(0)).copy()
               );
            } else if (!OreDictionary.getOres(MaterialShapes.CRYSTAL.name() + name).isEmpty()) {
               MineralRecipes.add9To1(
                  mat.make(ModItems.bedrock_ore_fragment), ((ItemStack)OreDictionary.getOres(MaterialShapes.CRYSTAL.name() + name).get(0)).copy()
               );
            } else if (!OreDictionary.getOres(MaterialShapes.INGOT.name() + name).isEmpty()) {
               MineralRecipes.add9To1(
                  mat.make(ModItems.bedrock_ore_fragment), ((ItemStack)OreDictionary.getOres(MaterialShapes.INGOT.name() + name).get(0)).copy()
               );
            } else if (!OreDictionary.getOres(MaterialShapes.BILLET.name() + name).isEmpty()) {
               MineralRecipes.addBilletFragment(
                  ((ItemStack)OreDictionary.getOres(MaterialShapes.BILLET.name() + name).get(0)).copy(), mat.make(ModItems.bedrock_ore_fragment)
               );
            } else if (!OreDictionary.getOres(MaterialShapes.ORE.name() + name).isEmpty()) {
               MineralRecipes.add9To1(
                  mat.make(ModItems.bedrock_ore_fragment), ((ItemStack)OreDictionary.getOres(MaterialShapes.ORE.name() + name).get(0)).copy()
               );
            } else {
               MineralRecipes.add9To1(mat.make(ModItems.bedrock_ore_fragment), new ItemStack(ModItems.nothing));
            }
         }
      }

      for (NTMMaterial matx : Mats.orderedList) {
         System.out.println("Checking for " + MaterialShapes.INGOT.make(matx));
         if (matx.autogen.contains(MaterialShapes.NUGGET) && !OreDictionary.getOres(MaterialShapes.INGOT.make(matx)).isEmpty()) {
            MineralRecipes.add1To9Pair(
               ((ItemStack)OreDictionary.getOres(MaterialShapes.INGOT.make(matx)).get(0)).copy(), new ItemStack(ModItems.nugget_raw, 9, matx.id)
            );
         }
      }

      MaterialShapes.registerCompatShapes();
      compensateMojangSpaghettiBullshit();
   }

   public static void registerGroups() {
      ANY_RUBBER.addPrefix(MaterialShapes.INGOT, true);
      ANY_PLASTIC.addPrefix(MaterialShapes.INGOT, true)
         .addPrefix(MaterialShapes.DUST, true)
         .addPrefix(MaterialShapes.BLOCK, true)
         .addPrefix(MaterialShapes.GRIP, true)
         .addPrefix(MaterialShapes.STOCK, true);
      ANY_HARDPLASTIC.addPrefix(MaterialShapes.INGOT, true).addPrefix(MaterialShapes.STOCK, true).addPrefix(MaterialShapes.GRIP, true);
      ANY_RESISTANTALLOY.addPrefix(MaterialShapes.INGOT, true)
         .addPrefix(MaterialShapes.DUST, true)
         .addPrefix(MaterialShapes.CASTPLATE, true)
         .addPrefix(MaterialShapes.WELDEDPLATE, true)
         .addPrefix(MaterialShapes.BLOCK, true)
         .addPrefix(MaterialShapes.LIGHTBARREL, true)
         .addPrefix(MaterialShapes.HEAVYBARREL, true)
         .addPrefix(MaterialShapes.LIGHTRECEIVER, true)
         .addPrefix(MaterialShapes.HEAVYRECEIVER, true);
      ANY_BISMOIDBRONZE.addPrefix(MaterialShapes.INGOT, true)
         .addPrefix(MaterialShapes.CASTPLATE, true)
         .addPrefix(MaterialShapes.LIGHTBARREL, true)
         .addPrefix(MaterialShapes.HEAVYBARREL, true)
         .addPrefix(MaterialShapes.LIGHTRECEIVER, true)
         .addPrefix(MaterialShapes.HEAVYRECEIVER, true);
      ANY_TAR.addPrefix(MaterialShapes.ANY, false);
      ANY_BISMOID.addPrefix(MaterialShapes.NUGGET, true).addPrefix(MaterialShapes.INGOT, true).addPrefix(MaterialShapes.BLOCK, true);
   }

   @SubscribeEvent
   public void onRegisterOre(OreRegisterEvent event) {
      if (!recursionBrake) {
         recursionBrake = true;
         HashSet<String> strings = reRegistration.get(event.Name);
         if (strings != null) {
            for (String name : strings) {
               OreDictionary.registerOre(name, event.Ore);
               MainRegistry.logger.info("Re-registration for " + event.Name + " to " + name);
            }
         }

         recursionBrake = false;
         if (event.Name.startsWith("ingot") || event.Name.startsWith("ore") || event.Name.startsWith("plate") || event.Name.startsWith("block")) {
            arcSmeltable.add(new RecipesCommon.ComparableStack(event.Ore));
         }
      }
   }

   public static void compensateMojangSpaghettiBullshit() {
      arcSmeltable.add(new RecipesCommon.ComparableStack(Blocks.gold_ore));
      arcSmeltable.add(new RecipesCommon.ComparableStack(Blocks.iron_ore));
      arcSmeltable.add(new RecipesCommon.ComparableStack(Blocks.lapis_ore));
      arcSmeltable.add(new RecipesCommon.ComparableStack(Blocks.diamond_ore));
      arcSmeltable.add(new RecipesCommon.ComparableStack(Blocks.redstone_ore));
      arcSmeltable.add(new RecipesCommon.ComparableStack(Blocks.emerald_ore));
      arcSmeltable.add(new RecipesCommon.ComparableStack(Blocks.quartz_ore));
      arcSmeltable.add(new RecipesCommon.ComparableStack(Blocks.gold_block));
      arcSmeltable.add(new RecipesCommon.ComparableStack(Blocks.iron_block));
      arcSmeltable.add(new RecipesCommon.ComparableStack(Blocks.lapis_block));
      arcSmeltable.add(new RecipesCommon.ComparableStack(Blocks.diamond_block));
      arcSmeltable.add(new RecipesCommon.ComparableStack(Blocks.redstone_block));
      arcSmeltable.add(new RecipesCommon.ComparableStack(Blocks.emerald_block));
      arcSmeltable.add(new RecipesCommon.ComparableStack(Blocks.quartz_block));
      arcSmeltable.add(new RecipesCommon.ComparableStack(Items.iron_ingot));
      arcSmeltable.add(new RecipesCommon.ComparableStack(Items.gold_ingot));
      arcSmeltable.add(new RecipesCommon.ComparableStack(Items.brick));
      arcSmeltable.add(new RecipesCommon.ComparableStack(Items.netherbrick));
   }

   private static void addReRegistration(String original, String additional) {
      HashSet<String> strings = reRegistration.get(original);
      if (strings == null) {
         strings = new HashSet<>();
      }

      strings.add(additional);
      reRegistration.put(original, strings);
   }

   public static class DictFrame {
      public String[] mats;
      float hazMult = 1.0F;
      List<HazardEntry> hazards = new ArrayList<>();

      public DictFrame(String... mats) {
         this.mats = mats;
      }

      public String any() {
         return MaterialShapes.ANY.name() + this.mats[0];
      }

      public String nugget() {
         return MaterialShapes.NUGGET.name() + this.mats[0];
      }

      public String tiny() {
         return MaterialShapes.TINY.name() + this.mats[0];
      }

      public String bolt() {
         return MaterialShapes.BOLT.name() + this.mats[0];
      }

      public String ingot() {
         return MaterialShapes.INGOT.name() + this.mats[0];
      }

      public String dustTiny() {
         return MaterialShapes.DUSTTINY.name() + this.mats[0];
      }

      public String dust() {
         return MaterialShapes.DUST.name() + this.mats[0];
      }

      public String gem() {
         return MaterialShapes.GEM.name() + this.mats[0];
      }

      public String crystal() {
         return MaterialShapes.CRYSTAL.name() + this.mats[0];
      }

      public String plate() {
         return MaterialShapes.PLATE.name() + this.mats[0];
      }

      public String plateCast() {
         return MaterialShapes.CASTPLATE.name() + this.mats[0];
      }

      public String plateWelded() {
         return MaterialShapes.WELDEDPLATE.name() + this.mats[0];
      }

      @Deprecated
      public String heavyComp() {
         return MaterialShapes.WELDEDPLATE.name() + this.mats[0];
      }

      public String wireFine() {
         return MaterialShapes.WIRE.name() + this.mats[0];
      }

      public String wireDense() {
         return MaterialShapes.DENSEWIRE.name() + this.mats[0];
      }

      public String shell() {
         return MaterialShapes.SHELL.name() + this.mats[0];
      }

      public String pipe() {
         return MaterialShapes.PIPE.name() + this.mats[0];
      }

      public String billet() {
         return MaterialShapes.BILLET.name() + this.mats[0];
      }

      public String block() {
         return MaterialShapes.BLOCK.name() + this.mats[0];
      }

      public String ore() {
         return MaterialShapes.ORE.name() + this.mats[0];
      }

      public String fragment() {
         return MaterialShapes.FRAGMENT.name() + this.mats[0];
      }

      public String lightBarrel() {
         return MaterialShapes.LIGHTBARREL.name() + this.mats[0];
      }

      public String heavyBarrel() {
         return MaterialShapes.HEAVYBARREL.name() + this.mats[0];
      }

      public String lightReceiver() {
         return MaterialShapes.LIGHTRECEIVER.name() + this.mats[0];
      }

      public String heavyReceiver() {
         return MaterialShapes.HEAVYRECEIVER.name() + this.mats[0];
      }

      public String mechanism() {
         return MaterialShapes.MECHANISM.name() + this.mats[0];
      }

      public String stock() {
         return MaterialShapes.STOCK.name() + this.mats[0];
      }

      public String grip() {
         return MaterialShapes.GRIP.name() + this.mats[0];
      }

      public String[] all(MaterialShapes shape) {
         return this.appendToAll(shape.prefixes);
      }

      private String[] appendToAll(String... prefix) {
         String[] names = new String[this.mats.length * prefix.length];

         for (int i = 0; i < this.mats.length; i++) {
            for (int j = 0; j < prefix.length; j++) {
               names[i * prefix.length + j] = prefix[j] + this.mats[i];
            }
         }

         return names;
      }

      public OreDictManager.DictFrame rad(float rad) {
         return this.haz(new HazardEntry(HazardRegistry.RADIATION, rad));
      }

      public OreDictManager.DictFrame hot(float time) {
         return this.haz(new HazardEntry(HazardRegistry.HOT, time));
      }

      public OreDictManager.DictFrame blinding(float time) {
         return this.haz(new HazardEntry(HazardRegistry.BLINDING, time));
      }

      public OreDictManager.DictFrame asbestos(float asb) {
         return this.haz(new HazardEntry(HazardRegistry.ASBESTOS, asb));
      }

      public OreDictManager.DictFrame hydro(float h) {
         return this.haz(new HazardEntry(HazardRegistry.HYDROACTIVE, h));
      }

      public OreDictManager.DictFrame haz(HazardEntry hazard) {
         this.hazards.add(hazard);
         return this;
      }

      public static ItemStack fromOne(Item item, Enum en) {
         return new ItemStack(item, 1, en.ordinal());
      }

      public static ItemStack fromOne(Block block, Enum en) {
         return new ItemStack(block, 1, en.ordinal());
      }

      public static ItemStack fromOne(Item item, Enum en, int stacksize) {
         return new ItemStack(item, stacksize, en.ordinal());
      }

      public static ItemStack fromOne(Block block, Enum en, int stacksize) {
         return new ItemStack(block, stacksize, en.ordinal());
      }

      public static Object[] fromAll(Item item, Class<? extends Enum> en) {
         Enum[] vals = en.getEnumConstants();
         Object[] stacks = new Object[vals.length];

         for (int i = 0; i < vals.length; i++) {
            stacks[i] = new ItemStack(item, 1, vals[i].ordinal());
         }

         return stacks;
      }

      public static Object[] fromAll(Block block, Class<? extends Enum> en) {
         Enum[] vals = en.getEnumConstants();
         Object[] stacks = new Object[vals.length];

         for (int i = 0; i < vals.length; i++) {
            stacks[i] = new ItemStack(block, 1, vals[i].ordinal());
         }

         return stacks;
      }

      public OreDictManager.DictFrame any(Object... thing) {
         return this.makeObject(MaterialShapes.ANY, thing);
      }

      public OreDictManager.DictFrame nugget(Object... nugget) {
         this.hazMult = 0.1F;
         return this.makeObject(MaterialShapes.NUGGET, nugget).makeObject(MaterialShapes.TINY, nugget);
      }

      public OreDictManager.DictFrame ingot(Object... ingot) {
         this.hazMult = 1.0F;
         return this.makeObject(MaterialShapes.INGOT, ingot);
      }

      public OreDictManager.DictFrame dustSmall(Object... dustSmall) {
         this.hazMult = 0.3F;
         return this.makeObject(MaterialShapes.DUSTTINY, dustSmall);
      }

      public OreDictManager.DictFrame dust(Object... dust) {
         this.hazMult = 3.0F;
         return this.makeObject(MaterialShapes.DUST, dust);
      }

      public OreDictManager.DictFrame gem(Object... gem) {
         this.hazMult = 1.0F;
         return this.makeObject(MaterialShapes.GEM, gem);
      }

      public OreDictManager.DictFrame crystal(Object... crystal) {
         this.hazMult = 1.0F;
         return this.makeObject(MaterialShapes.CRYSTAL, crystal);
      }

      public OreDictManager.DictFrame plate(Object... plate) {
         this.hazMult = 1.0F;
         return this.makeObject(MaterialShapes.PLATE, plate);
      }

      public OreDictManager.DictFrame plateCast(Object... plate) {
         this.hazMult = 3.0F;
         return this.makeObject(MaterialShapes.CASTPLATE, plate);
      }

      public OreDictManager.DictFrame billet(Object... billet) {
         this.hazMult = 0.5F;
         return this.makeObject(MaterialShapes.BILLET, billet);
      }

      public OreDictManager.DictFrame block(Object... block) {
         this.hazMult = 10.0F;
         return this.makeObject(MaterialShapes.BLOCK, block);
      }

      public OreDictManager.DictFrame ore(Object... ore) {
         this.hazMult = 1.0F;
         return this.makeObject(MaterialShapes.ORE, ore);
      }

      public OreDictManager.DictFrame oreNether(Object... oreNether) {
         this.hazMult = 1.0F;
         return this.makeObject(MaterialShapes.ORENETHER, oreNether);
      }

      public OreDictManager.DictFrame makeObject(MaterialShapes shape, Object... objects) {
         String tag = shape.name();

         for (Object o : objects) {
            if (o instanceof Item) {
               this.registerStack(tag, new ItemStack((Item)o));
            }

            if (o instanceof Block) {
               this.registerStack(tag, new ItemStack((Block)o));
            }

            if (o instanceof ItemStack) {
               this.registerStack(tag, (ItemStack)o);
            }
         }

         return this;
      }

      public OreDictManager.DictFrame makeItem(String tag, Item... items) {
         for (Item i : items) {
            this.registerStack(tag, new ItemStack(i));
         }

         return this;
      }

      public OreDictManager.DictFrame makeStack(String tag, ItemStack... stacks) {
         for (ItemStack s : stacks) {
            this.registerStack(tag, s);
         }

         return this;
      }

      public OreDictManager.DictFrame makeBlocks(String tag, Block... blocks) {
         for (Block b : blocks) {
            this.registerStack(tag, new ItemStack(b));
         }

         return this;
      }

      public OreDictManager.DictFrame hazNugget() {
         this.hazMult = 0.1F;
         return this.autoRegHazard(MaterialShapes.NUGGET);
      }

      public OreDictManager.DictFrame hazIngot() {
         this.hazMult = 1.0F;
         return this.autoRegHazard(MaterialShapes.INGOT);
      }

      public OreDictManager.DictFrame autoRegHazard(MaterialShapes shape) {
         String tag = shape.name();

         for (String mat : this.mats) {
            registerHazards(this.hazards, this.hazMult, tag + mat);
         }

         return this;
      }

      public static void registerHazards(List<HazardEntry> hazards, float hazMult, String dictKey) {
         if (!hazards.isEmpty() && hazMult > 0.0F) {
            HazardData data = new HazardData().setMutex(1);

            for (HazardEntry hazard : hazards) {
               data.addEntry(hazard.clone(hazMult));
            }

            HazardSystem.register(dictKey, data);
         }
      }

      public void registerStack(String tag, ItemStack stack) {
         for (String mat : this.mats) {
            OreDictionary.registerOre(tag + mat, stack);
            registerHazards(this.hazards, this.hazMult, tag + mat);
         }

         if ("ingot".equals(tag)) {
            this.registerStack("", stack);
         }
      }
   }

   public static class DictGroup {
      private String groupName;
      private HashSet<String> names = new HashSet<>();

      public DictGroup(String groupName) {
         this.groupName = groupName;
      }

      public DictGroup(String groupName, String... names) {
         this(groupName);
         this.addNames(names);
      }

      public DictGroup(String groupName, OreDictManager.DictFrame... frames) {
         this(groupName);
         this.addFrames(frames);
      }

      public OreDictManager.DictGroup addNames(String... names) {
         for (String mat : names) {
            this.names.add(mat);
         }

         return this;
      }

      public OreDictManager.DictGroup addFrames(OreDictManager.DictFrame... frames) {
         for (OreDictManager.DictFrame frame : frames) {
            this.addNames(frame.mats);
         }

         return this;
      }

      public OreDictManager.DictGroup addPrefix(MaterialShapes shape, boolean inputPrefix) {
         String prefix = shape.name();
         String group = prefix + this.groupName;

         for (String name : this.names) {
            String original = (inputPrefix ? prefix : "") + name;
            OreDictManager.addReRegistration(original, group);
         }

         return this;
      }

      public OreDictManager.DictGroup addFixed(String prefix, String original) {
         String group = prefix + this.groupName;
         OreDictManager.addReRegistration(original, group);
         return this;
      }

      public String any() {
         return MaterialShapes.ANY.name() + this.groupName;
      }

      public String nugget() {
         return MaterialShapes.NUGGET.name() + this.groupName;
      }

      public String tiny() {
         return MaterialShapes.TINY.name() + this.groupName;
      }

      public String bolt() {
         return MaterialShapes.BOLT.name() + this.groupName;
      }

      public String ingot() {
         return MaterialShapes.INGOT.name() + this.groupName;
      }

      public String dustTiny() {
         return MaterialShapes.DUSTTINY.name() + this.groupName;
      }

      public String dust() {
         return MaterialShapes.DUST.name() + this.groupName;
      }

      public String gem() {
         return MaterialShapes.GEM.name() + this.groupName;
      }

      public String crystal() {
         return MaterialShapes.CRYSTAL.name() + this.groupName;
      }

      public String plate() {
         return MaterialShapes.PLATE.name() + this.groupName;
      }

      public String plateCast() {
         return MaterialShapes.CASTPLATE.name() + this.groupName;
      }

      public String plateWelded() {
         return MaterialShapes.WELDEDPLATE.name() + this.groupName;
      }

      @Deprecated
      public String heavyComp() {
         return MaterialShapes.WELDEDPLATE.name() + this.groupName;
      }

      public String wireFine() {
         return MaterialShapes.WIRE.name() + this.groupName;
      }

      public String wireDense() {
         return MaterialShapes.DENSEWIRE.name() + this.groupName;
      }

      public String billet() {
         return MaterialShapes.BILLET.name() + this.groupName;
      }

      public String block() {
         return MaterialShapes.BLOCK.name() + this.groupName;
      }

      public String ore() {
         return MaterialShapes.ORE.name() + this.groupName;
      }

      public String lightBarrel() {
         return MaterialShapes.LIGHTBARREL.name() + this.groupName;
      }

      public String heavyBarrel() {
         return MaterialShapes.HEAVYBARREL.name() + this.groupName;
      }

      public String lightReceiver() {
         return MaterialShapes.LIGHTRECEIVER.name() + this.groupName;
      }

      public String heavyReceiver() {
         return MaterialShapes.HEAVYRECEIVER.name() + this.groupName;
      }

      public String mechanism() {
         return MaterialShapes.MECHANISM.name() + this.groupName;
      }

      public String stock() {
         return MaterialShapes.STOCK.name() + this.groupName;
      }

      public String grip() {
         return MaterialShapes.GRIP.name() + this.groupName;
      }
   }
}

package com.hbm.items;

import api.hbm.block.IToolable;
import com.hbm.blocks.ModBlocks;
import com.hbm.config.VersatileConfig;
import com.hbm.handler.BucketHandler;
import com.hbm.handler.ability.IToolAreaAbility;
import com.hbm.handler.ability.IToolHarvestAbility;
import com.hbm.handler.ability.IWeaponAbility;
import com.hbm.interfaces.HalfLifeType;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.inventory.material.MaterialShapes;
import com.hbm.inventory.material.Mats;
import com.hbm.items.armor.ArmorFSB;
import com.hbm.items.armor.ArmorHazmat;
import com.hbm.items.armor.ArmorHazmatMask;
import com.hbm.items.armor.ArmorLiquidator;
import com.hbm.items.armor.ArmorLiquidatorMask;
import com.hbm.items.armor.ItemModAuto;
import com.hbm.items.armor.ItemModBandaid;
import com.hbm.items.armor.ItemModBathwater;
import com.hbm.items.armor.ItemModBattery;
import com.hbm.items.armor.ItemModCard;
import com.hbm.items.armor.ItemModCharm;
import com.hbm.items.armor.ItemModCladding;
import com.hbm.items.armor.ItemModCloud;
import com.hbm.items.armor.ItemModDefuser;
import com.hbm.items.armor.ItemModGasmask;
import com.hbm.items.armor.ItemModHealth;
import com.hbm.items.armor.ItemModInk;
import com.hbm.items.armor.ItemModInsert;
import com.hbm.items.armor.ItemModIron;
import com.hbm.items.armor.ItemModKnife;
import com.hbm.items.armor.ItemModLens;
import com.hbm.items.armor.ItemModLodestone;
import com.hbm.items.armor.ItemModMedal;
import com.hbm.items.armor.ItemModMilk;
import com.hbm.items.armor.ItemModMorningGlory;
import com.hbm.items.armor.ItemModNightVision;
import com.hbm.items.armor.ItemModObsidian;
import com.hbm.items.armor.ItemModPads;
import com.hbm.items.armor.ItemModPolish;
import com.hbm.items.armor.ItemModQuartz;
import com.hbm.items.armor.ItemModRevive;
import com.hbm.items.armor.ItemModSensor;
import com.hbm.items.armor.ItemModSerum;
import com.hbm.items.armor.ItemModServos;
import com.hbm.items.armor.ItemModShackles;
import com.hbm.items.armor.ItemModShield;
import com.hbm.items.armor.ItemModTesla;
import com.hbm.items.armor.ItemModTwoKick;
import com.hbm.items.armor.ItemModWD40;
import com.hbm.items.armor.JetpackBooster;
import com.hbm.items.armor.JetpackBreak;
import com.hbm.items.armor.JetpackRegular;
import com.hbm.items.armor.JetpackVectorized;
import com.hbm.items.armor.MaskOfInfamy;
import com.hbm.items.armor.WingsMurk;
import com.hbm.items.bomb.ItemFleija;
import com.hbm.items.bomb.ItemN2;
import com.hbm.items.bomb.ItemSolinium;
import com.hbm.items.food.ItemAppleEuphemium;
import com.hbm.items.food.ItemAppleSchrabidium;
import com.hbm.items.food.ItemBDCL;
import com.hbm.items.food.ItemCanteen;
import com.hbm.items.food.ItemConserve;
import com.hbm.items.food.ItemCottonCandy;
import com.hbm.items.food.ItemCrayon;
import com.hbm.items.food.ItemEnergy;
import com.hbm.items.food.ItemFlask;
import com.hbm.items.food.ItemLemon;
import com.hbm.items.food.ItemMarshmallow;
import com.hbm.items.food.ItemMuchoMango;
import com.hbm.items.food.ItemPancake;
import com.hbm.items.food.ItemPill;
import com.hbm.items.food.ItemSchnitzelVegan;
import com.hbm.items.food.ItemTemFlakes;
import com.hbm.items.food.ItemWaffle;
import com.hbm.items.machine.ItemArcElectrode;
import com.hbm.items.machine.ItemArcElectrodeBurnt;
import com.hbm.items.machine.ItemBattery;
import com.hbm.items.machine.ItemBatteryCreative;
import com.hbm.items.machine.ItemBatteryPack;
import com.hbm.items.machine.ItemBatterySC;
import com.hbm.items.machine.ItemBlades;
import com.hbm.items.machine.ItemBlueprintFolder;
import com.hbm.items.machine.ItemBlueprints;
import com.hbm.items.machine.ItemBreedingRod;
import com.hbm.items.machine.ItemCanister;
import com.hbm.items.machine.ItemCassette;
import com.hbm.items.machine.ItemCatalyst;
import com.hbm.items.machine.ItemChemicalDye;
import com.hbm.items.machine.ItemCircuit;
import com.hbm.items.machine.ItemDepletedFuel;
import com.hbm.items.machine.ItemDrillbit;
import com.hbm.items.machine.ItemDrive;
import com.hbm.items.machine.ItemFELCrystal;
import com.hbm.items.machine.ItemFluidDuct;
import com.hbm.items.machine.ItemFluidIDMulti;
import com.hbm.items.machine.ItemFluidIcon;
import com.hbm.items.machine.ItemFluidSiphon;
import com.hbm.items.machine.ItemFluidTank;
import com.hbm.items.machine.ItemGasTank;
import com.hbm.items.machine.ItemGear;
import com.hbm.items.machine.ItemICFPellet;
import com.hbm.items.machine.ItemInfiniteFluid;
import com.hbm.items.machine.ItemLens;
import com.hbm.items.machine.ItemMachineUpgrade;
import com.hbm.items.machine.ItemMetaUpgrade;
import com.hbm.items.machine.ItemMold;
import com.hbm.items.machine.ItemMuffler;
import com.hbm.items.machine.ItemOrbitalAssembly;
import com.hbm.items.machine.ItemPACoil;
import com.hbm.items.machine.ItemPWRFuel;
import com.hbm.items.machine.ItemPWRPrinter;
import com.hbm.items.machine.ItemPileRod;
import com.hbm.items.machine.ItemPileRodMK2;
import com.hbm.items.machine.ItemPistons;
import com.hbm.items.machine.ItemPlateFuel;
import com.hbm.items.machine.ItemRBMKLid;
import com.hbm.items.machine.ItemRBMKPellet;
import com.hbm.items.machine.ItemRBMKRod;
import com.hbm.items.machine.ItemRTGPellet;
import com.hbm.items.machine.ItemRTGPelletDepleted;
import com.hbm.items.machine.ItemRTTYCard;
import com.hbm.items.machine.ItemReactorSensor;
import com.hbm.items.machine.ItemSatChip;
import com.hbm.items.machine.ItemScraps;
import com.hbm.items.machine.ItemStamp;
import com.hbm.items.machine.ItemStampBook;
import com.hbm.items.machine.ItemTurretChip;
import com.hbm.items.machine.ItemWatzPellet;
import com.hbm.items.machine.ItemZirnoxRod;
import com.hbm.items.special.ItemAMSCore;
import com.hbm.items.special.ItemAlexandrite;
import com.hbm.items.special.ItemAutogen;
import com.hbm.items.special.ItemBedrockOre;
import com.hbm.items.special.ItemBedrockOreBase;
import com.hbm.items.special.ItemBedrockOreNew;
import com.hbm.items.special.ItemBook;
import com.hbm.items.special.ItemBookLore;
import com.hbm.items.special.ItemByproduct;
import com.hbm.items.special.ItemChopper;
import com.hbm.items.special.ItemCigarette;
import com.hbm.items.special.ItemCircuitStarComponent;
import com.hbm.items.special.ItemClayTablet;
import com.hbm.items.special.ItemDemonCore;
import com.hbm.items.special.ItemDigamma;
import com.hbm.items.special.ItemDrop;
import com.hbm.items.special.ItemExpensive;
import com.hbm.items.special.ItemFusionShield;
import com.hbm.items.special.ItemGlitch;
import com.hbm.items.special.ItemHolotapeImage;
import com.hbm.items.special.ItemHot;
import com.hbm.items.special.ItemHotDusted;
import com.hbm.items.special.ItemKitCustom;
import com.hbm.items.special.ItemLootCrate;
import com.hbm.items.special.ItemModRecord;
import com.hbm.items.special.ItemNuclearWaste;
import com.hbm.items.special.ItemPlasticScrap;
import com.hbm.items.special.ItemPolaroid;
import com.hbm.items.special.ItemPotatos;
import com.hbm.items.special.ItemRag;
import com.hbm.items.special.ItemSatellite;
import com.hbm.items.special.ItemSchraranium;
import com.hbm.items.special.ItemSimpleConsumable;
import com.hbm.items.special.ItemSoyuz;
import com.hbm.items.special.ItemStarmetal;
import com.hbm.items.special.ItemStarterKit;
import com.hbm.items.special.ItemSyringe;
import com.hbm.items.special.ItemTeleLink;
import com.hbm.items.special.ItemTrain;
import com.hbm.items.special.ItemUnstable;
import com.hbm.items.special.ItemWasteLong;
import com.hbm.items.special.ItemWasteShort;
import com.hbm.items.tool.BigSword;
import com.hbm.items.tool.HoeSchrabidium;
import com.hbm.items.tool.ItemAmatExtractor;
import com.hbm.items.tool.ItemAmmoBag;
import com.hbm.items.tool.ItemAmmoContainer;
import com.hbm.items.tool.ItemAnalysisTool;
import com.hbm.items.tool.ItemAnchorRemote;
import com.hbm.items.tool.ItemBalefireMatch;
import com.hbm.items.tool.ItemBlowtorch;
import com.hbm.items.tool.ItemBoatRubber;
import com.hbm.items.tool.ItemBoltgun;
import com.hbm.items.tool.ItemBombCaller;
import com.hbm.items.tool.ItemBookLemegeton;
import com.hbm.items.tool.ItemCMStructure;
import com.hbm.items.tool.ItemCasingBag;
import com.hbm.items.tool.ItemCatalog;
import com.hbm.items.tool.ItemChainsaw;
import com.hbm.items.tool.ItemColtanCompass;
import com.hbm.items.tool.ItemConveyorWand;
import com.hbm.items.tool.ItemCounterfeitKeys;
import com.hbm.items.tool.ItemCouplingTool;
import com.hbm.items.tool.ItemCraftingDegradation;
import com.hbm.items.tool.ItemDefuser;
import com.hbm.items.tool.ItemDesignatorArtyRange;
import com.hbm.items.tool.ItemDesingator;
import com.hbm.items.tool.ItemDesingatorManual;
import com.hbm.items.tool.ItemDesingatorRange;
import com.hbm.items.tool.ItemDetonator;
import com.hbm.items.tool.ItemDigammaDiagnostic;
import com.hbm.items.tool.ItemDiscord;
import com.hbm.items.tool.ItemDosimeter;
import com.hbm.items.tool.ItemDrone;
import com.hbm.items.tool.ItemDroneLinker;
import com.hbm.items.tool.ItemDyatlov;
import com.hbm.items.tool.ItemFertilizer;
import com.hbm.items.tool.ItemFilter;
import com.hbm.items.tool.ItemFusionCore;
import com.hbm.items.tool.ItemGeigerCounter;
import com.hbm.items.tool.ItemGuideBook;
import com.hbm.items.tool.ItemKey;
import com.hbm.items.tool.ItemLaserDetonator;
import com.hbm.items.tool.ItemLeadBox;
import com.hbm.items.tool.ItemLock;
import com.hbm.items.tool.ItemMS;
import com.hbm.items.tool.ItemMatch;
import com.hbm.items.tool.ItemMeteorRemote;
import com.hbm.items.tool.ItemMirrorTool;
import com.hbm.items.tool.ItemModBucket;
import com.hbm.items.tool.ItemModDoor;
import com.hbm.items.tool.ItemModMinecart;
import com.hbm.items.tool.ItemMultiDetonator;
import com.hbm.items.tool.ItemOilDetector;
import com.hbm.items.tool.ItemOreDensityScanner;
import com.hbm.items.tool.ItemPeas;
import com.hbm.items.tool.ItemPipette;
import com.hbm.items.tool.ItemPlasticBag;
import com.hbm.items.tool.ItemPollutionDetector;
import com.hbm.items.tool.ItemPowerNetTool;
import com.hbm.items.tool.ItemRBMKTool;
import com.hbm.items.tool.ItemRTTYDesignator;
import com.hbm.items.tool.ItemRTTYPager;
import com.hbm.items.tool.ItemRadarLinker;
import com.hbm.items.tool.ItemRangefinder;
import com.hbm.items.tool.ItemRebarPlacer;
import com.hbm.items.tool.ItemRepairKit;
import com.hbm.items.tool.ItemSatDesignator;
import com.hbm.items.tool.ItemSatInterface;
import com.hbm.items.tool.ItemSettingsTool;
import com.hbm.items.tool.ItemStructurePattern;
import com.hbm.items.tool.ItemStructureRandomized;
import com.hbm.items.tool.ItemStructureRandomly;
import com.hbm.items.tool.ItemStructureSingle;
import com.hbm.items.tool.ItemStructureSolid;
import com.hbm.items.tool.ItemSurveyScanner;
import com.hbm.items.tool.ItemSwordAbility;
import com.hbm.items.tool.ItemSwordAbilityPower;
import com.hbm.items.tool.ItemSwordMeteorite;
import com.hbm.items.tool.ItemToolAbility;
import com.hbm.items.tool.ItemToolAbilityPower;
import com.hbm.items.tool.ItemToolBox;
import com.hbm.items.tool.ItemTooling;
import com.hbm.items.tool.ItemToolingWeapon;
import com.hbm.items.tool.ItemWand;
import com.hbm.items.tool.ItemWandD;
import com.hbm.items.tool.ItemWandS;
import com.hbm.items.tool.ItemWiring;
import com.hbm.items.tool.ItemWrench;
import com.hbm.items.tool.ModHoe;
import com.hbm.items.tool.ModSword;
import com.hbm.items.tool.RedstoneSword;
import com.hbm.items.tool.WeaponSpecial;
import com.hbm.items.weapon.GunB92;
import com.hbm.items.weapon.GunB92Cell;
import com.hbm.items.weapon.ItemAmmo;
import com.hbm.items.weapon.ItemAmmoArty;
import com.hbm.items.weapon.ItemAmmoHIMARS;
import com.hbm.items.weapon.ItemCrucible;
import com.hbm.items.weapon.ItemCustomMissile;
import com.hbm.items.weapon.ItemCustomMissilePart;
import com.hbm.items.weapon.ItemDisperser;
import com.hbm.items.weapon.ItemGrenadeDynamite;
import com.hbm.items.weapon.ItemGrenadeFishing;
import com.hbm.items.weapon.ItemMissile;
import com.hbm.items.weapon.WeaponizedCell;
import com.hbm.items.weapon.grenade.ItemGrenadeExtra;
import com.hbm.items.weapon.grenade.ItemGrenadeFilling;
import com.hbm.items.weapon.grenade.ItemGrenadeFuze;
import com.hbm.items.weapon.grenade.ItemGrenadeShell;
import com.hbm.items.weapon.grenade.ItemGrenadeUniversal;
import com.hbm.items.weapon.sedna.factory.GunFactory;
import com.hbm.main.MainRegistry;
import com.hbm.tileentity.machine.rbmk.IRBMKFluxReceiver;
import com.hbm.util.RTGUtil;
import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.registry.GameRegistry;
import java.util.HashSet;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.init.Items;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemSoup;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item.ToolMaterial;
import net.minecraft.item.ItemArmor.ArmorMaterial;
import net.minecraft.potion.Potion;
import net.minecraft.util.EnumChatFormatting;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.util.EnumHelper;
import net.minecraftforge.fluids.FluidContainerRegistry;
import net.minecraftforge.fluids.FluidStack;

public class ModItems {
   public static HashSet<Item> excludeNEI = new HashSet<>();
   public static Item redstone_sword;
   public static Item big_sword;
   public static Item ingot_th232;
   public static Item ingot_uranium;
   public static Item ingot_u233;
   public static Item ingot_u235;
   public static Item ingot_u238;
   public static Item ingot_u238m2;
   public static Item ingot_plutonium;
   public static Item ingot_pu238;
   public static Item ingot_pu239;
   public static Item ingot_pu240;
   public static Item ingot_pu241;
   public static Item ingot_pu_mix;
   public static Item ingot_am241;
   public static Item ingot_am242;
   public static Item ingot_am_mix;
   public static Item ingot_neptunium;
   public static Item ingot_polonium;
   public static Item ingot_technetium;
   public static Item ingot_co60;
   public static Item ingot_sr90;
   public static Item ingot_au198;
   public static Item ingot_pb209;
   public static Item ingot_ra226;
   public static Item ingot_titanium;
   public static Item ingot_cobalt;
   public static Item sulfur;
   public static Item nitra;
   public static Item nitra_small;
   public static Item coke;
   public static Item lignite;
   public static Item powder_lignite;
   public static Item briquette;
   public static Item coal_infernal;
   public static Item coal_eternal;
   public static Item cinnebar;
   public static Item powder_ash;
   public static Item powder_limestone;
   public static Item powder_cement;
   public static Item niter;
   public static Item ingot_copper;
   public static Item ingot_red_copper;
   public static Item ingot_tungsten;
   public static Item ingot_tungsten_carbide;
   public static Item ingot_aluminium;
   public static Item fluorite;
   public static Item ingot_beryllium;
   public static Item ingot_schraranium;
   public static Item ingot_schrabidium;
   public static Item ingot_schrabidate;
   public static Item ingot_plutonium_fuel;
   public static Item ingot_neptunium_fuel;
   public static Item ingot_uranium_fuel;
   public static Item ingot_mox_fuel;
   public static Item ingot_americium_fuel;
   public static Item ingot_schrabidium_fuel;
   public static Item ingot_thorium_fuel;
   public static Item nugget_uranium_fuel;
   public static Item nugget_thorium_fuel;
   public static Item nugget_plutonium_fuel;
   public static Item nugget_neptunium_fuel;
   public static Item nugget_mox_fuel;
   public static Item nugget_americium_fuel;
   public static Item nugget_schrabidium_fuel;
   public static Item ingot_tcalloy;
   public static Item ingot_cdalloy;
   public static Item ingot_bismuth_bronze;
   public static Item ingot_arsenic_bronze;
   public static Item ingot_bscco;
   public static Item lithium;
   public static Item ingot_zirconium;
   public static Item ingot_hes;
   public static Item ingot_les;
   public static Item nugget_hes;
   public static Item nugget_les;
   public static Item ingot_magnetized_tungsten;
   public static Item ingot_combine_steel;
   public static Item ingot_solinium;
   public static Item nugget_solinium;
   public static Item ingot_phosphorus;
   public static Item ingot_semtex;
   public static Item ingot_c4;
   public static Item ingot_boron;
   public static Item ingot_graphite;
   public static Item ingot_firebrick;
   public static Item ingot_smore;
   public static Item ingot_gh336;
   public static Item nugget_gh336;
   public static Item ingot_australium;
   public static Item nugget_australium;
   public static Item nugget_australium_lesser;
   public static Item nugget_australium_greater;
   public static Item ingot_desh;
   public static Item nugget_desh;
   public static Item ingot_dineutronium;
   public static Item nugget_dineutronium;
   public static Item powder_dineutronium;
   public static Item ingot_tetraneutronium;
   public static Item nugget_tetraneutronium;
   public static Item powder_tetraneutronium;
   public static Item ingot_starmetal;
   public static Item ingot_gunmetal;
   public static Item plate_gunmetal;
   public static Item ingot_weaponsteel;
   public static Item plate_weaponsteel;
   public static Item ingot_saturnite;
   public static Item plate_saturnite;
   public static Item ingot_ferrouranium;
   public static Item ingot_electronium;
   public static Item nugget_zirconium;
   public static Item nugget_mercury;
   public static Item ingot_mercury;
   public static Item bottle_mercury;
   @Deprecated
   public static Item ore_byproduct;
   @Deprecated
   public static Item ore_bedrock;
   @Deprecated
   public static Item ore_centrifuged;
   @Deprecated
   public static Item ore_cleaned;
   @Deprecated
   public static Item ore_separated;
   @Deprecated
   public static Item ore_purified;
   @Deprecated
   public static Item ore_nitrated;
   @Deprecated
   public static Item ore_nitrocrystalline;
   @Deprecated
   public static Item ore_deepcleaned;
   @Deprecated
   public static Item ore_seared;
   @Deprecated
   public static Item ore_enriched;
   public static Item bedrock_ore_base;
   public static Item bedrock_ore;
   public static Item bedrock_ore_fragment;
   public static Item billet_uranium;
   public static Item billet_u233;
   public static Item billet_u235;
   public static Item billet_u238;
   public static Item billet_uzh;
   public static Item billet_th232;
   public static Item billet_plutonium;
   public static Item billet_pu238;
   public static Item billet_pu239;
   public static Item billet_pu240;
   public static Item billet_pu241;
   public static Item billet_pu_mix;
   public static Item billet_am241;
   public static Item billet_am242;
   public static Item billet_am_mix;
   public static Item billet_neptunium;
   public static Item billet_polonium;
   public static Item billet_technetium;
   public static Item billet_cobalt;
   public static Item billet_co60;
   public static Item billet_sr90;
   public static Item billet_au198;
   public static Item billet_pb209;
   public static Item billet_ra226;
   public static Item billet_actinium;
   public static Item billet_schrabidium;
   public static Item billet_solinium;
   public static Item billet_gh336;
   public static Item billet_australium;
   public static Item billet_australium_lesser;
   public static Item billet_australium_greater;
   public static Item billet_uranium_fuel;
   public static Item billet_thorium_fuel;
   public static Item billet_plutonium_fuel;
   public static Item billet_neptunium_fuel;
   public static Item billet_mox_fuel;
   public static Item billet_americium_fuel;
   public static Item billet_les;
   public static Item billet_schrabidium_fuel;
   public static Item billet_hes;
   public static Item billet_po210be;
   public static Item billet_ra226be;
   public static Item billet_pu238be;
   public static Item billet_yharonite;
   public static Item billet_balefire_gold;
   public static Item billet_flashlead;
   public static Item billet_zfb_bismuth;
   public static Item billet_zfb_pu241;
   public static Item billet_zfb_am_mix;
   public static Item billet_beryllium;
   public static Item billet_bismuth;
   public static Item billet_zirconium;
   public static Item billet_nuclear_waste;
   public static Item nugget_th232;
   public static Item nugget_uranium;
   public static Item nugget_u233;
   public static Item nugget_u235;
   public static Item nugget_u238;
   public static Item nugget_plutonium;
   public static Item nugget_pu238;
   public static Item nugget_pu239;
   public static Item nugget_pu240;
   public static Item nugget_pu241;
   public static Item nugget_pu_mix;
   public static Item nugget_am241;
   public static Item nugget_am242;
   public static Item nugget_am_mix;
   public static Item nugget_neptunium;
   public static Item nugget_polonium;
   public static Item nugget_technetium;
   public static Item nugget_cobalt;
   public static Item nugget_co60;
   public static Item nugget_sr90;
   public static Item nugget_au198;
   public static Item nugget_pb209;
   public static Item nugget_ra226;
   public static Item nugget_actinium;
   public static Item plate_titanium;
   public static Item plate_aluminium;
   public static Item neutron_reflector;
   public static Item ingot_steel;
   public static Item plate_steel;
   public static Item plate_iron;
   public static Item ingot_lead;
   public static Item nugget_lead;
   public static Item ingot_bismuth;
   public static Item nugget_bismuth;
   public static Item ingot_arsenic;
   public static Item nugget_arsenic;
   public static Item ingot_tantalium;
   public static Item nugget_tantalium;
   public static Item ingot_silicon;
   public static Item billet_silicon;
   public static Item nugget_silicon;
   public static Item ingot_niobium;
   public static Item nugget_niobium;
   public static Item ingot_osmiridium;
   public static Item nugget_osmiridium;
   public static Item plate_lead;
   public static Item plate_dura_steel;
   public static Item nugget_schrabidium;
   public static Item plate_schrabidium;
   public static Item plate_copper;
   public static Item nugget_beryllium;
   public static Item plate_gold;
   public static Item hazmat_cloth;
   public static Item hazmat_cloth_red;
   public static Item hazmat_cloth_grey;
   public static Item asbestos_cloth;
   public static Item rag;
   public static Item rag_damp;
   public static Item rag_piss;
   public static Item filter_coal;
   public static Item plate_combine_steel;
   public static Item plate_mixed;
   public static Item plate_paa;
   @Deprecated
   public static Item pipes_steel;
   public static Item drill_titanium;
   public static Item plate_dalekanium;
   public static Item plate_euphemium;
   public static Item bolt;
   public static Item bolt_spike;
   public static Item plate_polymer;
   public static Item plate_kevlar;
   public static Item plate_dineutronium;
   public static Item plate_desh;
   public static Item plate_bismuth;
   public static Item photo_panel;
   public static Item thruster_nuclear;
   public static Item safety_fuse;
   public static Item part_generic;
   public static Item item_expensive;
   public static Item item_secret;
   public static Item ingot_metal;
   public static Item chemical_dye;
   public static Item crayon;
   public static Item undefined;
   public static Item ball_resin;
   public static Item ingot_dura_steel;
   public static Item ingot_polymer;
   public static Item ingot_bakelite;
   public static Item ingot_biorubber;
   public static Item ingot_rubber;
   public static Item ingot_pet;
   public static Item ingot_pc;
   public static Item ingot_pvc;
   public static Item ingot_fiberglass;
   public static Item ingot_asbestos;
   public static Item powder_asbestos;
   public static Item ingot_calcium;
   public static Item powder_calcium;
   public static Item ingot_cadmium;
   public static Item powder_cadmium;
   public static Item powder_bismuth;
   public static Item ingot_mud;
   public static Item ingot_cft;
   public static Item ingot_lanthanium;
   public static Item ingot_actinium;
   public static Item ingot_meteorite;
   public static Item ingot_meteorite_forged;
   public static Item blade_meteorite;
   public static Item ingot_steel_dusted;
   public static Item ingot_chainsteel;
   public static Item plate_armor_titanium;
   public static Item plate_armor_ajr;
   public static Item plate_armor_hev;
   public static Item plate_armor_lunar;
   public static Item plate_armor_fau;
   public static Item plate_armor_dnt;
   public static Item oil_tar;
   public static Item solid_fuel;
   public static Item solid_fuel_presto;
   public static Item solid_fuel_presto_triplet;
   public static Item solid_fuel_bf;
   public static Item solid_fuel_presto_bf;
   public static Item solid_fuel_presto_triplet_bf;
   public static Item rocket_fuel;
   public static Item crystal_coal;
   public static Item crystal_iron;
   public static Item crystal_gold;
   public static Item crystal_redstone;
   public static Item crystal_lapis;
   public static Item crystal_diamond;
   public static Item crystal_uranium;
   public static Item crystal_thorium;
   public static Item crystal_plutonium;
   public static Item crystal_titanium;
   public static Item crystal_sulfur;
   public static Item crystal_niter;
   public static Item crystal_copper;
   public static Item crystal_tungsten;
   public static Item crystal_aluminium;
   public static Item crystal_fluorite;
   public static Item crystal_beryllium;
   public static Item crystal_lead;
   public static Item crystal_schraranium;
   public static Item crystal_schrabidium;
   public static Item crystal_rare;
   public static Item crystal_phosphorus;
   public static Item crystal_lithium;
   public static Item crystal_cobalt;
   public static Item crystal_starmetal;
   public static Item crystal_cinnebar;
   public static Item crystal_trixite;
   public static Item crystal_osmiridium;
   public static Item gem_sodalite;
   public static Item gem_tantalium;
   public static Item gem_volcanic;
   public static Item gem_rad;
   public static Item gem_alexandrite;
   public static Item powder_lead;
   public static Item powder_tantalium;
   public static Item powder_neptunium;
   public static Item powder_polonium;
   public static Item powder_co60;
   public static Item powder_sr90;
   public static Item powder_sr90_tiny;
   public static Item powder_au198;
   public static Item powder_ra226;
   public static Item powder_i131;
   public static Item powder_i131_tiny;
   public static Item powder_xe135;
   public static Item powder_xe135_tiny;
   public static Item powder_cs137;
   public static Item powder_cs137_tiny;
   public static Item powder_at209;
   public static Item powder_schrabidium;
   public static Item powder_schrabidate;
   public static Item powder_aluminium;
   public static Item powder_beryllium;
   public static Item powder_copper;
   public static Item powder_gold;
   public static Item powder_iron;
   public static Item powder_titanium;
   public static Item powder_tungsten;
   public static Item powder_uranium;
   public static Item powder_plutonium;
   public static Item dust;
   public static Item dust_tiny;
   public static Item fallout;
   public static Item powder_power;
   public static Item powder_thorium;
   public static Item powder_iodine;
   public static Item powder_neodymium;
   public static Item powder_astatine;
   public static Item powder_caesium;
   public static Item powder_strontium;
   public static Item powder_cobalt;
   public static Item powder_bromine;
   public static Item powder_niobium;
   public static Item powder_tennessine;
   public static Item powder_cerium;
   public static Item powder_tcalloy;
   public static Item powder_coal;
   public static Item powder_coal_tiny;
   public static Item powder_combine_steel;
   public static Item powder_diamond;
   public static Item powder_emerald;
   public static Item powder_lapis;
   public static Item powder_quartz;
   public static Item powder_magnetized_tungsten;
   public static Item powder_chlorophyte;
   public static Item powder_red_copper;
   public static Item powder_steel;
   public static Item powder_lithium;
   public static Item powder_zirconium;
   public static Item powder_sodium;
   public static Item powder_australium;
   public static Item powder_dura_steel;
   public static Item powder_polymer;
   public static Item powder_bakelite;
   public static Item powder_euphemium;
   public static Item powder_meteorite;
   public static Item powder_steel_tiny;
   public static Item powder_lithium_tiny;
   public static Item powder_neodymium_tiny;
   public static Item powder_cobalt_tiny;
   public static Item powder_niobium_tiny;
   public static Item powder_cerium_tiny;
   public static Item powder_lanthanium_tiny;
   public static Item powder_actinium_tiny;
   public static Item powder_boron_tiny;
   public static Item powder_meteorite_tiny;
   public static Item powder_coltan_ore;
   public static Item powder_coltan;
   public static Item powder_tektite;
   public static Item powder_paleogenite;
   public static Item powder_paleogenite_tiny;
   public static Item powder_impure_osmiridium;
   public static Item powder_borax;
   public static Item powder_chlorocalcite;
   public static Item powder_molysite;
   public static Item powder_lanthanium;
   public static Item powder_actinium;
   public static Item powder_boron;
   public static Item powder_desh;
   public static Item powder_semtex_mix;
   public static Item powder_desh_mix;
   public static Item powder_desh_ready;
   public static Item powder_nitan_mix;
   public static Item powder_spark_mix;
   public static Item powder_yellowcake;
   public static Item powder_magic;
   public static Item powder_balefire;
   public static Item powder_sawdust;
   public static Item powder_flux;
   public static Item powder_fertilizer;
   public static Item fragment_neodymium;
   public static Item fragment_cobalt;
   public static Item fragment_niobium;
   public static Item fragment_cerium;
   public static Item fragment_lanthanium;
   public static Item fragment_actinium;
   public static Item fragment_boron;
   public static Item fragment_meteorite;
   public static Item fragment_coltan;
   public static Item chunk_ore;
   public static Item biomass;
   public static Item biomass_compressed;
   public static Item bio_wafer;
   public static Item plant_item;
   public static Item coil_copper;
   public static Item coil_copper_torus;
   public static Item coil_tungsten;
   public static Item tank_steel;
   public static Item motor;
   public static Item motor_desh;
   public static Item motor_bismuth;
   public static Item centrifuge_element;
   public static Item reactor_core;
   public static Item rtg_unit;
   public static Item coil_magnetized_tungsten;
   public static Item coil_gold;
   public static Item coil_gold_torus;
   public static Item chlorine_pinwheel;
   public static Item deuterium_filter;
   public static Item parts_legendary;
   public static Item circuit;
   public static Item drive;
   public static Item crt_display;
   public static ItemEnumMulti circuit_star_piece;
   public static ItemEnumMulti circuit_star_component;
   public static Item circuit_star;
   public static Item assembly_nuke;
   public static Item casing;
   public static Item wiring_red_copper;
   public static Item wrench;
   public static Item shell;
   public static Item pipe;
   public static Item fins_flat;
   public static Item fins_small_steel;
   public static Item fins_big_steel;
   public static Item fins_tri_steel;
   public static Item fins_quad_titanium;
   public static Item sphere_steel;
   public static Item pedestal_steel;
   public static Item dysfunctional_reactor;
   public static Item blade_titanium;
   public static Item turbine_titanium;
   public static Item blade_tungsten;
   public static Item turbine_tungsten;
   public static Item ring_starmetal;
   public static Item flywheel_beryllium;
   public static Item gear_large;
   public static Item sawblade;
   public static Item ducttape;
   public static Item catalyst_clay;
   public static Item warhead_generic_small;
   public static Item warhead_generic_medium;
   public static Item warhead_generic_large;
   public static Item warhead_incendiary_small;
   public static Item warhead_incendiary_medium;
   public static Item warhead_incendiary_large;
   public static Item warhead_cluster_small;
   public static Item warhead_cluster_medium;
   public static Item warhead_cluster_large;
   public static Item warhead_buster_small;
   public static Item warhead_buster_medium;
   public static Item warhead_buster_large;
   public static Item warhead_nuclear;
   public static Item warhead_mirv;
   public static Item warhead_volcano;
   public static Item fuel_tank_small;
   public static Item fuel_tank_medium;
   public static Item fuel_tank_large;
   public static Item thruster_small;
   public static Item thruster_medium;
   public static Item thruster_large;
   public static Item seg_10;
   public static Item seg_15;
   public static Item seg_20;
   public static Item combine_scrap;
   public static Item shimmer_head;
   public static Item shimmer_axe_head;
   public static Item shimmer_handle;
   public static Item entanglement_kit;
   public static Item stamp_stone_flat;
   public static Item stamp_stone_plate;
   public static Item stamp_stone_wire;
   public static Item stamp_stone_circuit;
   public static Item stamp_iron_flat;
   public static Item stamp_iron_plate;
   public static Item stamp_iron_wire;
   public static Item stamp_iron_circuit;
   public static Item stamp_steel_flat;
   public static Item stamp_steel_plate;
   public static Item stamp_steel_wire;
   public static Item stamp_steel_circuit;
   public static Item stamp_titanium_flat;
   public static Item stamp_titanium_plate;
   public static Item stamp_titanium_wire;
   public static Item stamp_titanium_circuit;
   public static Item stamp_obsidian_flat;
   public static Item stamp_obsidian_plate;
   public static Item stamp_obsidian_wire;
   public static Item stamp_obsidian_circuit;
   public static Item stamp_desh_flat;
   public static Item stamp_desh_plate;
   public static Item stamp_desh_wire;
   public static Item stamp_desh_circuit;
   public static Item stamp_book;
   public static Item stamp_357;
   public static Item stamp_44;
   public static Item stamp_9;
   public static Item stamp_50;
   public static Item stamp_desh_357;
   public static Item stamp_desh_44;
   public static Item stamp_desh_9;
   public static Item stamp_desh_50;
   public static Item blades_steel;
   public static Item blades_titanium;
   public static Item blades_desh;
   public static Item mold_base;
   public static Item mold;
   public static Item scraps;
   public static Item ingot_raw;
   public static Item nugget_raw;
   public static Item plate_cast;
   public static Item plate_welded;
   public static Item wire_fine;
   public static Item wire_dense;
   public static Item part_barrel_light;
   public static Item part_barrel_heavy;
   public static Item part_receiver_light;
   public static Item part_receiver_heavy;
   public static Item part_mechanism;
   public static Item part_stock;
   public static Item part_grip;
   public static Item part_lithium;
   public static Item part_beryllium;
   public static Item part_carbon;
   public static Item part_copper;
   public static Item part_plutonium;
   public static Item laser_crystal_co2;
   public static Item laser_crystal_bismuth;
   public static Item laser_crystal_cmb;
   public static Item laser_crystal_dnt;
   public static Item laser_crystal_digamma;
   public static Item thermo_element;
   public static Item catalytic_converter;
   public static Item crackpipe;
   public static Item pellet_rtg_depleted;
   public static Item pellet_rtg_radium;
   public static Item pellet_rtg_weak;
   public static Item pellet_rtg;
   public static Item pellet_rtg_strontium;
   public static Item pellet_rtg_cobalt;
   public static Item pellet_rtg_actinium;
   public static Item pellet_rtg_polonium;
   public static Item pellet_rtg_americium;
   public static Item pellet_rtg_gold;
   public static Item pellet_rtg_lead;
   public static Item piston_selenium;
   public static Item piston_set;
   public static Item drillbit;
   public static Item rune_blank;
   public static Item rune_isa;
   public static Item rune_dagaz;
   public static Item rune_hagalaz;
   public static Item rune_jera;
   public static Item rune_thurisaz;
   public static Item ams_catalyst_blank;
   public static Item ams_catalyst_aluminium;
   public static Item ams_catalyst_beryllium;
   public static Item ams_catalyst_caesium;
   public static Item ams_catalyst_cerium;
   public static Item ams_catalyst_cobalt;
   public static Item ams_catalyst_copper;
   public static Item ams_catalyst_dineutronium;
   public static Item ams_catalyst_euphemium;
   public static Item ams_catalyst_iron;
   public static Item ams_catalyst_lithium;
   public static Item ams_catalyst_niobium;
   public static Item ams_catalyst_schrabidium;
   public static Item ams_catalyst_strontium;
   public static Item ams_catalyst_thorium;
   public static Item ams_catalyst_tungsten;
   public static Item ams_lens;
   public static Item ams_core_sing;
   public static Item ams_core_wormhole;
   public static Item ams_core_eyeofharmony;
   public static Item ams_core_thingy;
   @Deprecated
   public static Item fusion_shield_tungsten;
   @Deprecated
   public static Item fusion_shield_desh;
   @Deprecated
   public static Item fusion_shield_chlorophyte;
   @Deprecated
   public static Item fusion_shield_vaporwave;
   public static Item cell_empty;
   public static Item cell_uf6;
   public static Item cell_puf6;
   public static Item cell_deuterium;
   public static Item cell_tritium;
   public static Item cell_sas3;
   public static Item cell_antimatter;
   public static Item cell_anti_schrabidium;
   public static Item cell_balefire;
   public static Item demon_core_open;
   public static Item demon_core_closed;
   public static Item pa_coil;
   public static Item particle_empty;
   public static Item particle_hydrogen;
   public static Item particle_copper;
   public static Item particle_lead;
   public static Item particle_amat;
   public static Item particle_aschrab;
   public static Item particle_higgs;
   public static Item particle_muon;
   public static Item particle_tachyon;
   public static Item particle_strange;
   public static Item particle_dark;
   public static Item particle_sparkticle;
   public static Item particle_digamma;
   public static Item particle_lutece;
   public static Item pellet_antimatter;
   public static Item singularity;
   public static Item singularity_counter_resonant;
   public static Item singularity_super_heated;
   public static Item black_hole;
   public static Item singularity_spark;
   public static Item crystal_xen;
   public static Item inf_water;
   public static Item inf_water_mk2;
   public static Item fuel_additive;
   public static Item canister_empty;
   public static Item canister_full;
   public static Item canister_napalm;
   public static Item gas_empty;
   public static Item gas_full;
   public static Item fluid_tank_full;
   public static Item fluid_tank_empty;
   public static Item fluid_tank_lead_full;
   public static Item fluid_tank_lead_empty;
   public static Item fluid_barrel_full;
   public static Item fluid_barrel_empty;
   public static Item fluid_barrel_infinite;
   public static Item fluid_pack_full;
   public static Item fluid_pack_empty;
   public static Item pipette;
   public static Item pipette_boron;
   public static Item pipette_laboratory;
   public static Item siphon;
   public static Item disperser_canister_empty;
   public static Item disperser_canister;
   public static Item glyphid_gland;
   public static Item glyphid_gland_empty;
   public static Item syringe_empty;
   public static Item syringe_antidote;
   public static Item syringe_poison;
   public static Item syringe_awesome;
   public static Item syringe_metal_empty;
   public static Item syringe_metal_stimpak;
   public static Item syringe_metal_medx;
   public static Item syringe_metal_psycho;
   public static Item syringe_metal_super;
   public static Item syringe_taint;
   public static Item syringe_mkunicorn;
   public static Item iv_empty;
   public static Item iv_blood;
   public static Item iv_xp_empty;
   public static Item iv_xp;
   public static Item radaway;
   public static Item radaway_strong;
   public static Item radaway_flush;
   public static Item radx;
   public static Item siox;
   public static Item pill_herbal;
   public static Item xanax;
   public static Item fmn;
   public static Item five_htp;
   public static Item med_bag;
   public static Item pill_iodine;
   public static Item plan_c;
   public static Item pill_red;
   public static Item stealth_boy;
   public static Item gas_mask_filter;
   public static Item gas_mask_filter_mono;
   public static Item gas_mask_filter_combo;
   public static Item gas_mask_filter_rag;
   public static Item gas_mask_filter_piss;
   public static Item jetpack_tank;
   public static Item gun_kit_1;
   public static Item gun_kit_2;
   public static Item cbt_device;
   public static Item cigarette;
   public static Item can_empty;
   public static Item can_smart;
   public static Item can_creature;
   public static Item can_redbomb;
   public static Item can_mrsugar;
   public static Item can_overcharge;
   public static Item can_luna;
   public static Item can_bepis;
   public static Item can_breen;
   public static Item can_mug;
   public static Item mucho_mango;
   public static Item bottle_empty;
   public static Item bottle_nuka;
   public static Item bottle_cherry;
   public static Item bottle_quantum;
   public static Item bottle_sparkle;
   public static Item bottle_rad;
   public static Item bottle2_empty;
   public static Item bottle2_korl;
   public static Item bottle2_fritz;
   public static Item flask_empty;
   public static Item flask_infusion;
   public static Item chocolate_milk;
   public static Item coffee;
   public static Item coffee_radium;
   public static Item chocolate;
   public static Item cap_nuka;
   public static Item cap_quantum;
   public static Item cap_sparkle;
   public static Item cap_rad;
   public static Item cap_korl;
   public static Item cap_fritz;
   public static Item ring_pull;
   public static Item bdcl;
   public static ItemEnumMulti canned_conserve;
   public static Item can_key;
   public static Item boat_rubber;
   public static Item cart;
   public static Item train;
   public static Item drone;
   public static Item coin_creeper;
   public static Item coin_radiation;
   public static Item coin_maskman;
   public static Item coin_worm;
   public static Item coin_ufo;
   public static Item coin_token;
   public static Item rod_empty;
   public static Item rod;
   public static Item rod_dual_empty;
   public static Item rod_dual;
   public static Item rod_quad_empty;
   public static Item rod_quad;
   public static Item rod_zirnox_empty;
   public static Item rod_zirnox_tritium;
   public static ItemEnumMulti rod_zirnox;
   public static Item rod_zirnox_natural_uranium_fuel_depleted;
   public static Item rod_zirnox_uranium_fuel_depleted;
   public static Item rod_zirnox_thorium_fuel_depleted;
   public static Item rod_zirnox_mox_fuel_depleted;
   public static Item rod_zirnox_plutonium_fuel_depleted;
   public static Item rod_zirnox_u233_fuel_depleted;
   public static Item rod_zirnox_u235_fuel_depleted;
   public static Item rod_zirnox_les_fuel_depleted;
   public static Item rod_zirnox_zfb_mox_depleted;
   public static Item waste_natural_uranium;
   public static Item waste_uranium;
   public static Item waste_thorium;
   public static Item waste_mox;
   public static Item waste_plutonium;
   public static Item waste_u233;
   public static Item waste_u235;
   public static Item waste_schrabidium;
   public static Item waste_zfb_mox;
   @Deprecated
   public static Item waste_plate_u233;
   @Deprecated
   public static Item waste_plate_u235;
   @Deprecated
   public static Item waste_plate_mox;
   @Deprecated
   public static Item waste_plate_pu239;
   @Deprecated
   public static Item waste_plate_sa326;
   @Deprecated
   public static Item waste_plate_ra226be;
   @Deprecated
   public static Item waste_plate_pu238be;
   @Deprecated
   public static Item pile_rod_uranium;
   @Deprecated
   public static Item pile_rod_pu239;
   @Deprecated
   public static Item pile_rod_plutonium;
   @Deprecated
   public static Item pile_rod_source;
   @Deprecated
   public static Item pile_rod_boron;
   @Deprecated
   public static Item pile_rod_lithium;
   @Deprecated
   public static Item pile_rod_detector;
   public static Item pile_rod;
   @Deprecated
   public static Item plate_fuel_u233;
   @Deprecated
   public static Item plate_fuel_u235;
   @Deprecated
   public static Item plate_fuel_mox;
   @Deprecated
   public static Item plate_fuel_pu239;
   @Deprecated
   public static Item plate_fuel_sa326;
   @Deprecated
   public static Item plate_fuel_ra226be;
   @Deprecated
   public static Item plate_fuel_pu238be;
   public static Item pwr_fuel;
   public static Item pwr_fuel_hot;
   public static Item pwr_fuel_depleted;
   public static Item pwr_printer;
   public static Item rbmk_lid;
   public static Item rbmk_lid_glass;
   public static Item rbmk_fuel_empty;
   public static ItemRBMKRod rbmk_fuel_ueu;
   public static ItemRBMKRod rbmk_fuel_meu;
   public static ItemRBMKRod rbmk_fuel_heu233;
   public static ItemRBMKRod rbmk_fuel_heu235;
   public static ItemRBMKRod rbmk_fuel_uzh;
   public static ItemRBMKRod rbmk_fuel_thmeu;
   public static ItemRBMKRod rbmk_fuel_lep;
   public static ItemRBMKRod rbmk_fuel_mep;
   public static ItemRBMKRod rbmk_fuel_hep239;
   public static ItemRBMKRod rbmk_fuel_hep241;
   public static ItemRBMKRod rbmk_fuel_lea;
   public static ItemRBMKRod rbmk_fuel_mea;
   public static ItemRBMKRod rbmk_fuel_hea241;
   public static ItemRBMKRod rbmk_fuel_hea242;
   public static ItemRBMKRod rbmk_fuel_men;
   public static ItemRBMKRod rbmk_fuel_hen;
   public static ItemRBMKRod rbmk_fuel_mox;
   public static ItemRBMKRod rbmk_fuel_les;
   public static ItemRBMKRod rbmk_fuel_mes;
   public static ItemRBMKRod rbmk_fuel_hes;
   public static ItemRBMKRod rbmk_fuel_leaus;
   public static ItemRBMKRod rbmk_fuel_heaus;
   public static ItemRBMKRod rbmk_fuel_po210be;
   public static ItemRBMKRod rbmk_fuel_ra226be;
   public static ItemRBMKRod rbmk_fuel_pu238be;
   public static ItemRBMKRod rbmk_fuel_balefire_gold;
   public static ItemRBMKRod rbmk_fuel_flashlead;
   public static ItemRBMKRod rbmk_fuel_balefire;
   public static ItemRBMKRod rbmk_fuel_zfb_bismuth;
   public static ItemRBMKRod rbmk_fuel_zfb_pu241;
   public static ItemRBMKRod rbmk_fuel_zfb_am_mix;
   public static ItemRBMKRod rbmk_fuel_drx;
   public static ItemRBMKRod rbmk_fuel_test;
   public static ItemRBMKPellet rbmk_pellet_ueu;
   public static ItemRBMKPellet rbmk_pellet_meu;
   public static ItemRBMKPellet rbmk_pellet_heu233;
   public static ItemRBMKPellet rbmk_pellet_heu235;
   public static ItemRBMKPellet rbmk_pellet_uzh;
   public static ItemRBMKPellet rbmk_pellet_thmeu;
   public static ItemRBMKPellet rbmk_pellet_lep;
   public static ItemRBMKPellet rbmk_pellet_mep;
   public static ItemRBMKPellet rbmk_pellet_hep239;
   public static ItemRBMKPellet rbmk_pellet_hep241;
   public static ItemRBMKPellet rbmk_pellet_lea;
   public static ItemRBMKPellet rbmk_pellet_mea;
   public static ItemRBMKPellet rbmk_pellet_hea241;
   public static ItemRBMKPellet rbmk_pellet_hea242;
   public static ItemRBMKPellet rbmk_pellet_men;
   public static ItemRBMKPellet rbmk_pellet_hen;
   public static ItemRBMKPellet rbmk_pellet_mox;
   public static ItemRBMKPellet rbmk_pellet_les;
   public static ItemRBMKPellet rbmk_pellet_mes;
   public static ItemRBMKPellet rbmk_pellet_hes;
   public static ItemRBMKPellet rbmk_pellet_leaus;
   public static ItemRBMKPellet rbmk_pellet_heaus;
   public static ItemRBMKPellet rbmk_pellet_po210be;
   public static ItemRBMKPellet rbmk_pellet_ra226be;
   public static ItemRBMKPellet rbmk_pellet_pu238be;
   public static ItemRBMKPellet rbmk_pellet_balefire_gold;
   public static ItemRBMKPellet rbmk_pellet_flashlead;
   public static ItemRBMKPellet rbmk_pellet_balefire;
   public static ItemRBMKPellet rbmk_pellet_zfb_bismuth;
   public static ItemRBMKPellet rbmk_pellet_zfb_pu241;
   public static ItemRBMKPellet rbmk_pellet_zfb_am_mix;
   public static ItemRBMKPellet rbmk_pellet_drx;
   public static Item watz_pellet;
   public static Item watz_pellet_depleted;
   public static Item icf_pellet_empty;
   public static Item icf_pellet;
   public static Item icf_pellet_depleted;
   public static Item scrap_plastic;
   public static Item scrap;
   public static Item scrap_oil;
   public static Item scrap_nuclear;
   public static Item trinitite;
   public static Item nuclear_waste_long;
   public static Item nuclear_waste_long_tiny;
   public static Item nuclear_waste_short;
   public static Item nuclear_waste_short_tiny;
   public static Item nuclear_waste_long_depleted;
   public static Item nuclear_waste_long_depleted_tiny;
   public static Item nuclear_waste_short_depleted;
   public static Item nuclear_waste_short_depleted_tiny;
   public static Item nuclear_waste;
   public static Item nuclear_waste_tiny;
   public static Item nuclear_waste_vitrified;
   public static Item nuclear_waste_vitrified_tiny;
   public static Item debris_graphite;
   public static Item debris_metal;
   public static Item debris_fuel;
   public static Item debris_concrete;
   public static Item debris_exchanger;
   public static Item debris_shrapnel;
   public static Item debris_element;
   public static Item containment_box;
   public static Item plastic_bag;
   public static Item ammo_bag;
   public static Item ammo_bag_infinite;
   public static Item casing_bag;
   public static Item cordite;
   public static Item ballistite;
   public static Item ball_dynamite;
   public static Item ball_tnt;
   public static Item ball_tatb;
   public static Item ball_fireclay;
   public static Item pellet_cluster;
   public static Item powder_fire;
   public static Item powder_ice;
   public static Item powder_poison;
   public static Item powder_thermite;
   public static Item pellet_gas;
   public static Item magnetron;
   public static Item pellet_buckshot;
   public static Item pellet_charged;
   public static Item rangefinder;
   public static Item designator;
   public static Item designator_range;
   public static Item designator_manual;
   public static Item designator_arty_range;
   public static Item linker;
   public static Item reactor_sensor;
   public static Item oil_detector;
   public static Item dosimeter;
   public static Item geiger_counter;
   public static Item digamma_diagnostic;
   public static Item pollution_detector;
   public static Item ore_density_scanner;
   public static Item survey_scanner;
   public static Item mirror_tool;
   public static Item rbmk_tool;
   public static Item coltan_tool;
   public static Item power_net_tool;
   public static Item analysis_tool;
   public static Item coupling_tool;
   public static Item drone_linker;
   public static Item radar_linker;
   public static Item settings_tool;
   public static Item rtty_card;
   public static Item rtty_pager;
   public static Item rtty_designator;
   public static Item blueprints;
   public static Item blueprint_folder;
   public static Item fluid_identifier_multi;
   public static Item fluid_icon;
   public static Item siren_track;
   public static Item fluid_duct;
   public static Item bobmazon;
   public static Item bobmazon_hidden;
   public static Item launch_code_piece;
   public static Item launch_code;
   public static Item launch_key;
   public static Item missile_assembly;
   public static Item missile_generic;
   public static Item missile_anti_ballistic;
   public static Item missile_incendiary;
   public static Item missile_cluster;
   public static Item missile_buster;
   public static Item missile_decoy;
   public static Item missile_strong;
   public static Item missile_incendiary_strong;
   public static Item missile_cluster_strong;
   public static Item missile_buster_strong;
   public static Item missile_emp_strong;
   public static Item missile_burst;
   public static Item missile_inferno;
   public static Item missile_rain;
   public static Item missile_drill;
   public static Item missile_nuclear;
   public static Item missile_nuclear_cluster;
   public static Item missile_volcano;
   public static Item missile_doomsday;
   public static Item missile_doomsday_rusted;
   public static Item missile_taint;
   public static Item missile_micro;
   public static Item missile_bhole;
   public static Item missile_schrabidium;
   public static Item missile_emp;
   public static Item missile_shuttle;
   public static Item missile_stealth;
   public static Item missile_test;
   public static Item mp_thruster_10_kerosene;
   public static Item mp_thruster_10_solid;
   public static Item mp_thruster_10_xenon;
   public static Item mp_thruster_15_kerosene;
   public static Item mp_thruster_15_kerosene_dual;
   public static Item mp_thruster_15_kerosene_triple;
   public static Item mp_thruster_15_solid;
   public static Item mp_thruster_15_solid_hexdecuple;
   public static Item mp_thruster_15_hydrogen;
   public static Item mp_thruster_15_hydrogen_dual;
   public static Item mp_thruster_15_balefire_short;
   public static Item mp_thruster_15_balefire;
   public static Item mp_thruster_15_balefire_large;
   public static Item mp_thruster_15_balefire_large_rad;
   public static Item mp_thruster_20_kerosene;
   public static Item mp_thruster_20_kerosene_dual;
   public static Item mp_thruster_20_kerosene_triple;
   public static Item mp_thruster_20_solid;
   public static Item mp_thruster_20_solid_multi;
   public static Item mp_thruster_20_solid_multier;
   public static Item mp_stability_10_flat;
   public static Item mp_stability_10_cruise;
   public static Item mp_stability_10_space;
   public static Item mp_stability_15_flat;
   public static Item mp_stability_15_thin;
   public static Item mp_stability_15_soyuz;
   public static Item mp_stability_20_flat;
   public static Item mp_fuselage_10_kerosene;
   public static Item mp_fuselage_10_kerosene_camo;
   public static Item mp_fuselage_10_kerosene_desert;
   public static Item mp_fuselage_10_kerosene_sky;
   public static Item mp_fuselage_10_kerosene_flames;
   public static Item mp_fuselage_10_kerosene_insulation;
   public static Item mp_fuselage_10_kerosene_sleek;
   public static Item mp_fuselage_10_kerosene_metal;
   public static Item mp_fuselage_10_kerosene_taint;
   public static Item mp_fuselage_10_solid;
   public static Item mp_fuselage_10_solid_flames;
   public static Item mp_fuselage_10_solid_insulation;
   public static Item mp_fuselage_10_solid_sleek;
   public static Item mp_fuselage_10_solid_soviet_glory;
   public static Item mp_fuselage_10_solid_cathedral;
   public static Item mp_fuselage_10_solid_moonlit;
   public static Item mp_fuselage_10_solid_battery;
   public static Item mp_fuselage_10_solid_duracell;
   public static Item mp_fuselage_10_xenon;
   public static Item mp_fuselage_10_xenon_bhole;
   public static Item mp_fuselage_10_long_kerosene;
   public static Item mp_fuselage_10_long_kerosene_camo;
   public static Item mp_fuselage_10_long_kerosene_desert;
   public static Item mp_fuselage_10_long_kerosene_sky;
   public static Item mp_fuselage_10_long_kerosene_flames;
   public static Item mp_fuselage_10_long_kerosene_insulation;
   public static Item mp_fuselage_10_long_kerosene_sleek;
   public static Item mp_fuselage_10_long_kerosene_metal;
   public static Item mp_fuselage_10_long_kerosene_taint;
   public static Item mp_fuselage_10_long_kerosene_dash;
   public static Item mp_fuselage_10_long_kerosene_vap;
   public static Item mp_fuselage_10_long_solid;
   public static Item mp_fuselage_10_long_solid_flames;
   public static Item mp_fuselage_10_long_solid_insulation;
   public static Item mp_fuselage_10_long_solid_sleek;
   public static Item mp_fuselage_10_long_solid_soviet_glory;
   public static Item mp_fuselage_10_long_solid_bullet;
   public static Item mp_fuselage_10_long_solid_silvermoonlight;
   public static Item mp_fuselage_10_15_kerosene;
   public static Item mp_fuselage_10_15_solid;
   public static Item mp_fuselage_10_15_hydrogen;
   public static Item mp_fuselage_10_15_balefire;
   public static Item mp_fuselage_15_kerosene;
   public static Item mp_fuselage_15_kerosene_camo;
   public static Item mp_fuselage_15_kerosene_desert;
   public static Item mp_fuselage_15_kerosene_sky;
   public static Item mp_fuselage_15_kerosene_insulation;
   public static Item mp_fuselage_15_kerosene_metal;
   public static Item mp_fuselage_15_kerosene_decorated;
   public static Item mp_fuselage_15_kerosene_steampunk;
   public static Item mp_fuselage_15_kerosene_polite;
   public static Item mp_fuselage_15_kerosene_blackjack;
   public static Item mp_fuselage_15_kerosene_lambda;
   public static Item mp_fuselage_15_kerosene_minuteman;
   public static Item mp_fuselage_15_kerosene_pip;
   public static Item mp_fuselage_15_kerosene_taint;
   public static Item mp_fuselage_15_kerosene_yuck;
   public static Item mp_fuselage_15_solid;
   public static Item mp_fuselage_15_solid_insulation;
   public static Item mp_fuselage_15_solid_desh;
   public static Item mp_fuselage_15_solid_soviet_glory;
   public static Item mp_fuselage_15_solid_soviet_stank;
   public static Item mp_fuselage_15_solid_faust;
   public static Item mp_fuselage_15_solid_silvermoonlight;
   public static Item mp_fuselage_15_solid_snowy;
   public static Item mp_fuselage_15_solid_panorama;
   public static Item mp_fuselage_15_solid_roses;
   public static Item mp_fuselage_15_solid_mimi;
   public static Item mp_fuselage_15_hydrogen;
   public static Item mp_fuselage_15_hydrogen_cathedral;
   public static Item mp_fuselage_15_balefire;
   public static Item mp_fuselage_15_20_kerosene;
   public static Item mp_fuselage_15_20_kerosene_magnusson;
   public static Item mp_fuselage_15_20_solid;
   public static Item mp_warhead_10_he;
   public static Item mp_warhead_10_incendiary;
   public static Item mp_warhead_10_buster;
   public static Item mp_warhead_10_nuclear;
   public static Item mp_warhead_10_nuclear_large;
   public static Item mp_warhead_10_taint;
   public static Item mp_warhead_10_cloud;
   public static Item mp_warhead_15_he;
   public static Item mp_warhead_15_incendiary;
   public static Item mp_warhead_15_nuclear;
   public static Item mp_warhead_15_nuclear_shark;
   public static Item mp_warhead_15_nuclear_mimi;
   public static Item mp_warhead_15_boxcar;
   public static Item mp_warhead_15_n2;
   public static Item mp_warhead_15_balefire;
   public static Item mp_warhead_15_turbine;
   public static Item mp_chip_1;
   public static Item mp_chip_2;
   public static Item mp_chip_3;
   public static Item mp_chip_4;
   public static Item mp_chip_5;
   public static Item missile_custom;
   public static Item missile_soyuz;
   public static Item missile_soyuz_lander;
   public static Item missile_lambda;
   public static Item satellite;
   public static Item orbital_assembly;
   public static Item sat_gerald;
   public static Item sat_chip;
   public static Item sat_coord;
   public static Item sat_designator;
   public static Item sat_relay;
   @Deprecated
   public static Item sat_mapper;
   @Deprecated
   public static Item sat_scanner;
   @Deprecated
   public static Item sat_radar;
   @Deprecated
   public static Item sat_laser;
   @Deprecated
   public static Item sat_foeq;
   @Deprecated
   public static Item sat_resonator;
   @Deprecated
   public static Item sat_miner;
   @Deprecated
   public static Item sat_lunar_miner;
   public static ItemEnumMulti ammo_misc;
   public static ItemEnumMulti ammo_shell;
   public static ItemEnumMulti ammo_fireext;
   public static Item ammo_dgk;
   public static Item ammo_arty;
   public static Item ammo_himars;
   public static Item gun_b92;
   public static Item gun_b92_ammo;
   public static Item gun_fireext;
   public static Item gun_debug;
   public static Item ammo_debug;
   public static Item gun_pepperbox;
   public static Item gun_light_revolver;
   public static Item gun_light_revolver_atlas;
   public static Item gun_light_revolver_dani;
   public static Item gun_henry;
   public static Item gun_henry_lincoln;
   public static Item gun_greasegun;
   public static Item gun_maresleg;
   public static Item gun_maresleg_akimbo;
   public static Item gun_maresleg_broken;
   public static Item gun_flaregun;
   public static Item gun_heavy_revolver;
   public static Item gun_heavy_revolver_lilmac;
   public static Item gun_heavy_revolver_protege;
   public static Item gun_carbine;
   public static Item gun_am180;
   public static Item gun_liberator;
   public static Item gun_congolake;
   public static Item gun_flamer;
   public static Item gun_flamer_topaz;
   public static Item gun_flamer_daybreaker;
   public static Item gun_uzi;
   public static Item gun_uzi_akimbo;
   public static Item gun_spas12;
   public static Item gun_panzerschreck;
   public static Item gun_star_f;
   public static Item gun_star_f_akimbo;
   public static Item gun_g3;
   public static Item gun_g3_zebra;
   public static Item gun_stinger;
   public static Item gun_mk108;
   public static Item gun_chemthrower;
   public static Item gun_amat;
   public static Item gun_amat_subtlety;
   public static Item gun_amat_penance;
   public static Item gun_m2;
   public static Item gun_autoshotgun;
   public static Item gun_autoshotgun_shredder;
   public static Item gun_autoshotgun_sexy;
   public static Item gun_autoshotgun_heretic;
   public static Item gun_quadro;
   public static Item gun_fliegerfaust;
   public static Item gun_lag;
   public static Item gun_minigun;
   public static Item gun_minigun_dual;
   public static Item gun_minigun_lacunae;
   public static Item gun_missile_launcher;
   public static Item gun_tesla_cannon;
   public static Item gun_laser_pistol;
   public static Item gun_laser_pistol_pew_pew;
   public static Item gun_laser_pistol_morning_glory;
   public static Item gun_stg77;
   public static Item gun_tau;
   public static Item gun_fatman;
   public static Item gun_lasrifle;
   public static Item gun_coilgun;
   public static Item gun_hangman;
   public static Item gun_mas36;
   public static Item gun_bolter;
   public static Item gun_folly;
   public static Item gun_aberrator;
   public static Item gun_aberrator_eott;
   public static Item gun_double_barrel;
   public static Item gun_double_barrel_sacred_dragon;
   public static Item gun_n_i_4_n_i;
   public static Item gun_charge_thrower;
   public static Item gun_drill;
   public static Item gun_pa_melee;
   public static Item gun_pa_ranged;
   public static Item ammo_standard;
   public static Item ammo_secret;
   public static Item weapon_mod_test;
   public static Item weapon_mod_generic;
   public static Item weapon_mod_special;
   public static Item weapon_mod_caliber;
   public static Item crucible;
   public static Item stick_dynamite;
   public static Item stick_dynamite_fishing;
   public static Item stick_tnt;
   public static Item stick_semtex;
   public static Item stick_c4;
   public static Item grenade_shell;
   public static Item grenade_filling;
   public static Item grenade_fuze;
   public static Item grenade_extra;
   public static Item grenade_universal;
   public static Item ullapool_caber;
   public static Item weaponized_starblaster_cell;
   public static Item bomb_waffle;
   public static Item schnitzel_vegan;
   public static Item cotton_candy;
   public static Item apple_lead;
   public static Item apple_schrabidium;
   public static Item tem_flakes;
   public static Item glowing_stew;
   public static Item balefire_scrambled;
   public static Item balefire_and_ham;
   public static Item lemon;
   public static Item definitelyfood;
   public static Item loops;
   public static Item loop_stew;
   public static Item spongebob_macaroni;
   public static Item fooditem;
   public static Item twinkie;
   public static Item static_sandwich;
   public static Item pudding;
   public static Item pancake;
   public static Item nugget;
   public static Item peas;
   public static Item marshmallow;
   public static Item cheese;
   public static Item quesadilla;
   public static Item glyphid_meat;
   public static Item glyphid_meat_grilled;
   public static Item egg_glyphid;
   public static Item med_ipecac;
   public static Item med_ptsd;
   public static Item med_schizophrenia;
   public static Item canteen_vodka;
   public static Item defuser;
   public static Item reacher;
   public static Item bismuth_tool;
   public static Item meltdown_tool;
   public static Item flame_pony;
   public static Item flame_conspiracy;
   public static Item flame_politics;
   public static Item flame_opinion;
   public static Item early_explosive_lenses;
   public static Item explosive_lenses;
   public static Item gadget_wireing;
   public static Item gadget_core;
   public static Item boy_igniter;
   public static Item boy_propellant;
   public static Item boy_bullet;
   public static Item boy_target;
   public static Item boy_shielding;
   public static Item man_igniter;
   public static Item man_core;
   public static Item mike_core;
   public static Item mike_deut;
   public static Item mike_cooling_unit;
   public static Item tsar_core;
   public static Item fleija_igniter;
   public static Item fleija_propellant;
   public static Item fleija_core;
   public static Item solinium_igniter;
   public static Item solinium_propellant;
   public static Item solinium_core;
   public static Item n2_charge;
   public static Item egg_balefire_shard;
   public static Item egg_balefire;
   public static Item custom_tnt;
   public static Item custom_nuke;
   public static Item custom_hydro;
   public static Item custom_amat;
   public static Item custom_dirty;
   public static Item custom_schrab;
   public static Item custom_fall;
   public static Item battery_pack;
   public static Item battery_creative;
   public static Item cube_power;
   public static Item battery_spark;
   public static Item battery_trixite;
   public static Item battery_sc;
   public static Item battery_potato;
   public static Item battery_potatos;
   public static Item hev_battery;
   public static Item fusion_core;
   public static Item fuse;
   public static Item screwdriver;
   public static Item screwdriver_desh;
   public static Item hand_drill;
   public static Item hand_drill_desh;
   public static Item wrench_archineer;
   public static Item chemistry_set;
   public static Item chemistry_set_boron;
   public static Item blowtorch;
   public static Item acetylene_torch;
   public static Item boltgun;
   public static Item arc_electrode;
   public static Item arc_electrode_burnt;
   public static Item upgrade_muffler;
   public static Item upgrade_template;
   public static Item upgrade_speed_1;
   public static Item upgrade_speed_2;
   public static Item upgrade_speed_3;
   public static Item upgrade_effect_1;
   public static Item upgrade_effect_2;
   public static Item upgrade_effect_3;
   public static Item upgrade_power_1;
   public static Item upgrade_power_2;
   public static Item upgrade_power_3;
   public static Item upgrade_fortune_1;
   public static Item upgrade_fortune_2;
   public static Item upgrade_fortune_3;
   public static Item upgrade_afterburn_1;
   public static Item upgrade_afterburn_2;
   public static Item upgrade_afterburn_3;
   public static Item upgrade_overdrive_1;
   public static Item upgrade_overdrive_2;
   public static Item upgrade_overdrive_3;
   public static Item upgrade_radius;
   public static Item upgrade_health;
   public static Item upgrade_smelter;
   public static Item upgrade_shredder;
   public static Item upgrade_centrifuge;
   public static Item upgrade_crystallizer;
   public static Item upgrade_nullifier;
   public static Item upgrade_screm;
   public static Item upgrade_gc_speed;
   public static Item upgrade_5g;
   public static Item upgrade_stack;
   public static Item upgrade_ejector;
   public static Item ingot_euphemium;
   public static Item nugget_euphemium;
   public static Item euphemium_helmet;
   public static Item euphemium_plate;
   public static Item euphemium_legs;
   public static Item euphemium_boots;
   public static Item apple_euphemium;
   public static Item watch;
   public static Item goggles;
   public static Item ashglasses;
   public static Item gas_mask;
   public static Item gas_mask_m65;
   public static Item gas_mask_mono;
   public static Item gas_mask_olde;
   public static Item mask_rag;
   public static Item mask_piss;
   public static Item hat;
   public static Item beta;
   public static Item no9;
   public static Item t51_helmet;
   public static Item t51_plate;
   public static Item t51_legs;
   public static Item t51_boots;
   public static Item steamsuit_helmet;
   public static Item steamsuit_plate;
   public static Item steamsuit_legs;
   public static Item steamsuit_boots;
   public static Item dieselsuit_helmet;
   public static Item dieselsuit_plate;
   public static Item dieselsuit_legs;
   public static Item dieselsuit_boots;
   public static Item chainsaw;
   public static Item schrabidium_helmet;
   public static Item schrabidium_plate;
   public static Item schrabidium_legs;
   public static Item schrabidium_boots;
   public static Item titanium_helmet;
   public static Item titanium_plate;
   public static Item titanium_legs;
   public static Item titanium_boots;
   public static Item steel_helmet;
   public static Item steel_plate;
   public static Item steel_legs;
   public static Item steel_boots;
   @Deprecated
   public static Item alloy_helmet;
   @Deprecated
   public static Item alloy_plate;
   @Deprecated
   public static Item alloy_legs;
   @Deprecated
   public static Item alloy_boots;
   public static Item cmb_helmet;
   public static Item cmb_plate;
   public static Item cmb_legs;
   public static Item cmb_boots;
   public static Item paa_plate;
   public static Item paa_legs;
   public static Item paa_boots;
   public static Item asbestos_helmet;
   public static Item asbestos_plate;
   public static Item asbestos_legs;
   public static Item asbestos_boots;
   public static Item security_helmet;
   public static Item security_plate;
   public static Item security_legs;
   public static Item security_boots;
   public static Item cobalt_helmet;
   public static Item cobalt_plate;
   public static Item cobalt_legs;
   public static Item cobalt_boots;
   public static Item starmetal_helmet;
   public static Item starmetal_plate;
   public static Item starmetal_legs;
   public static Item starmetal_boots;
   public static Item dnt_helmet;
   public static Item dnt_plate;
   public static Item dnt_legs;
   public static Item dnt_boots;
   public static Item ajr_helmet;
   public static Item ajr_plate;
   public static Item ajr_legs;
   public static Item ajr_boots;
   public static Item ajro_helmet;
   public static Item ajro_plate;
   public static Item ajro_legs;
   public static Item ajro_boots;
   public static Item rpa_helmet;
   public static Item rpa_plate;
   public static Item rpa_legs;
   public static Item rpa_boots;
   public static Item ncrpa_helmet;
   public static Item ncrpa_plate;
   public static Item ncrpa_legs;
   public static Item ncrpa_boots;
   public static Item bismuth_helmet;
   public static Item bismuth_plate;
   public static Item bismuth_legs;
   public static Item bismuth_boots;
   public static Item bj_helmet;
   public static Item bj_plate;
   public static Item bj_plate_jetpack;
   public static Item bj_legs;
   public static Item bj_boots;
   public static Item envsuit_helmet;
   public static Item envsuit_plate;
   public static Item envsuit_legs;
   public static Item envsuit_boots;
   public static Item hev_helmet;
   public static Item hev_plate;
   public static Item hev_legs;
   public static Item hev_boots;
   public static Item fau_helmet;
   public static Item fau_plate;
   public static Item fau_legs;
   public static Item fau_boots;
   public static Item dns_helmet;
   public static Item dns_plate;
   public static Item dns_legs;
   public static Item dns_boots;
   public static Item taurun_helmet;
   public static Item taurun_plate;
   public static Item taurun_legs;
   public static Item taurun_boots;
   public static Item trenchmaster_helmet;
   public static Item trenchmaster_plate;
   public static Item trenchmaster_legs;
   public static Item trenchmaster_boots;
   public static Item zirconium_legs;
   public static Item robes_helmet;
   public static Item robes_plate;
   public static Item robes_legs;
   public static Item robes_boots;
   public static Item jetpack_boost;
   public static Item jetpack_break;
   public static Item jetpack_fly;
   public static Item jetpack_vector;
   public static Item wings_limp;
   public static Item wings_murk;
   public static Item jackt;
   public static Item jackt2;
   public static Item schrabidium_sword;
   public static Item schrabidium_pickaxe;
   public static Item schrabidium_axe;
   public static Item schrabidium_shovel;
   public static Item schrabidium_hoe;
   public static Item titanium_sword;
   public static Item titanium_pickaxe;
   public static Item titanium_axe;
   public static Item titanium_shovel;
   public static Item titanium_hoe;
   public static Item steel_sword;
   public static Item steel_pickaxe;
   public static Item steel_axe;
   public static Item steel_shovel;
   public static Item steel_hoe;
   @Deprecated
   public static Item alloy_sword;
   @Deprecated
   public static Item alloy_pickaxe;
   @Deprecated
   public static Item alloy_axe;
   @Deprecated
   public static Item alloy_shovel;
   @Deprecated
   public static Item alloy_hoe;
   public static Item cmb_sword;
   public static Item cmb_pickaxe;
   public static Item cmb_axe;
   public static Item cmb_shovel;
   public static Item cmb_hoe;
   public static Item elec_sword;
   public static Item elec_pickaxe;
   public static Item elec_axe;
   public static Item elec_shovel;
   public static Item desh_sword;
   public static Item desh_pickaxe;
   public static Item desh_axe;
   public static Item desh_shovel;
   public static Item desh_hoe;
   public static Item cobalt_sword;
   public static Item cobalt_pickaxe;
   public static Item cobalt_axe;
   public static Item cobalt_shovel;
   public static Item cobalt_hoe;
   public static Item cobalt_decorated_sword;
   public static Item cobalt_decorated_pickaxe;
   public static Item cobalt_decorated_axe;
   public static Item cobalt_decorated_shovel;
   public static Item cobalt_decorated_hoe;
   public static Item starmetal_sword;
   public static Item starmetal_pickaxe;
   public static Item starmetal_axe;
   public static Item starmetal_shovel;
   public static Item starmetal_hoe;
   public static Item smashing_hammer;
   public static Item centri_stick;
   public static Item bismuth_pickaxe;
   public static Item bismuth_axe;
   public static Item volcanic_pickaxe;
   public static Item volcanic_axe;
   public static Item chlorophyte_pickaxe;
   public static Item chlorophyte_axe;
   public static Item mese_pickaxe;
   public static Item mese_axe;
   public static Item dnt_sword;
   public static Item dwarven_pickaxe;
   public static Item meteorite_sword;
   public static Item meteorite_sword_seared;
   public static Item meteorite_sword_reforged;
   public static Item meteorite_sword_hardened;
   public static Item meteorite_sword_alloyed;
   public static Item meteorite_sword_machined;
   public static Item meteorite_sword_treated;
   public static Item meteorite_sword_etched;
   public static Item meteorite_sword_bred;
   public static Item meteorite_sword_irradiated;
   public static Item meteorite_sword_fused;
   public static Item meteorite_sword_baleful;
   public static Item matchstick;
   public static Item balefire_and_steel;
   public static Item mask_of_infamy;
   public static Item schrabidium_hammer;
   public static Item shimmer_sledge;
   public static Item shimmer_axe;
   public static Item bottle_opener;
   public static Item pch;
   public static Item wood_gavel;
   public static Item lead_gavel;
   public static Item diamond_gavel;
   public static Item mese_gavel;
   public static Item crowbar;
   public static Item wrench_flipped;
   public static Item memespoon;
   public static Item pipe_lead;
   public static Item reer_graar;
   public static Item stopsign;
   public static Item sopsign;
   public static Item chernobylsign;
   public static Item crystal_horn;
   public static Item crystal_charred;
   public static Item attachment_mask;
   public static Item attachment_mask_mono;
   public static Item back_tesla;
   public static Item servo_set;
   public static Item servo_set_desh;
   public static Item pads_rubber;
   public static Item pads_slime;
   public static Item pads_static;
   public static Item cladding_paint;
   public static Item cladding_rubber;
   public static Item cladding_lead;
   public static Item cladding_desh;
   public static Item cladding_ghiorsium;
   public static Item cladding_iron;
   public static Item cladding_obsidian;
   public static Item insert_kevlar;
   public static Item insert_sapi;
   public static Item insert_esapi;
   public static Item insert_xsapi;
   public static Item insert_steel;
   public static Item insert_du;
   public static Item insert_polonium;
   public static Item insert_ghiorsium;
   public static Item insert_era;
   public static Item insert_yharonite;
   public static Item insert_doxium;
   public static Item armor_polish;
   public static Item bandaid;
   public static Item serum;
   public static Item quartz_plutonium;
   public static Item morning_glory;
   public static Item lodestone;
   public static Item horseshoe_magnet;
   public static Item industrial_magnet;
   public static Item bathwater;
   public static Item bathwater_mk2;
   public static Item spider_milk;
   public static Item ink;
   public static Item heart_piece;
   public static Item heart_container;
   public static Item heart_booster;
   public static Item heart_fab;
   public static Item black_diamond;
   public static Item wd40;
   public static Item scrumpy;
   public static Item wild_p;
   public static Item shackles;
   public static Item injector_5htp;
   public static Item injector_knife;
   public static Item medal_liquidator;
   public static Item bottled_cloud;
   public static Item protection_charm;
   public static Item meteor_charm;
   public static Item neutrino_lens;
   public static Item gas_tester;
   public static Item defuser_gold;
   public static Item ballistic_gauntlet;
   public static Item night_vision;
   public static Item card_aos;
   public static Item card_qos;
   public static Item australium_iii;
   public static Item armor_battery;
   public static Item armor_battery_mk2;
   public static Item armor_battery_mk3;
   public static Item hazmat_helmet;
   public static Item hazmat_plate;
   public static Item hazmat_legs;
   public static Item hazmat_boots;
   public static Item hazmat_helmet_red;
   public static Item hazmat_plate_red;
   public static Item hazmat_legs_red;
   public static Item hazmat_boots_red;
   public static Item hazmat_helmet_grey;
   public static Item hazmat_plate_grey;
   public static Item hazmat_legs_grey;
   public static Item hazmat_boots_grey;
   public static Item liquidator_helmet;
   public static Item liquidator_plate;
   public static Item liquidator_legs;
   public static Item liquidator_boots;
   public static Item hazmat_paa_helmet;
   public static Item hazmat_paa_plate;
   public static Item hazmat_paa_legs;
   public static Item hazmat_paa_boots;
   public static Item rebar_placer;
   public static Item wand;
   public static Item wand_s;
   public static Item wand_d;
   public static Item structure_single;
   public static Item structure_solid;
   public static Item structure_pattern;
   public static Item structure_randomized;
   public static Item structure_randomly;
   public static Item structure_custommachine;
   public static Item rod_of_discord;
   public static Item nuke_starter_kit;
   public static Item nuke_advanced_kit;
   public static Item nuke_commercially_kit;
   public static Item nuke_electric_kit;
   public static Item gadget_kit;
   public static Item boy_kit;
   public static Item man_kit;
   public static Item mike_kit;
   public static Item tsar_kit;
   public static Item multi_kit;
   public static Item custom_kit;
   public static Item fleija_kit;
   public static Item prototype_kit;
   public static Item missile_kit;
   public static Item euphemium_kit;
   public static Item solinium_kit;
   public static Item hazmat_kit;
   public static Item hazmat_red_kit;
   public static Item hazmat_grey_kit;
   public static Item kit_custom;
   public static Item toolbox;
   public static Item loot_10;
   public static Item loot_15;
   public static Item loot_misc;
   public static Item ammo_container;
   public static Item igniter;
   public static Item detonator;
   public static Item detonator_multi;
   public static Item detonator_laser;
   public static Item detonator_deadman;
   public static Item detonator_de;
   public static Item bomb_caller;
   public static Item meteor_remote;
   public static Item anchor_remote;
   public static Item remote;
   public static Item turret_chip;
   public static Item spawn_chopper;
   public static Item spawn_worm;
   public static Item spawn_ufo;
   public static Item spawn_duck;
   public static Item key;
   public static Item key_red;
   public static Item key_red_cracked;
   public static Item key_kit;
   public static Item key_fake;
   public static Item pin;
   public static Item padlock_rusty;
   public static Item padlock;
   public static Item padlock_reinforced;
   public static Item padlock_unbreakable;
   public static Item mech_key;
   public static Item bucket_mud;
   public static Item bucket_acid;
   public static Item bucket_toxic;
   public static Item bucket_schrabidic_acid;
   public static Item bucket_sulfuric_acid;
   public static Item door_metal;
   public static Item door_office;
   public static Item door_bunker;
   public static Item door_red;
   public static Item record_lc;
   public static Item record_ss;
   public static Item record_vc;
   public static Item record_glass;
   public static Item book_guide;
   public static Item book_lore;
   public static Item holotape_image;
   public static Item holotape_damaged;
   public static Item clay_tablet;
   public static Item polaroid;
   public static Item glitch;
   public static Item book_secret;
   public static Item book_of_;
   public static Item page_of_;
   public static Item book_lemegeton;
   public static Item burnt_bark;
   public static Item chlorine1;
   public static Item chlorine2;
   public static Item chlorine3;
   public static Item chlorine4;
   public static Item chlorine5;
   public static Item chlorine6;
   public static Item chlorine7;
   public static Item chlorine8;
   public static Item pc1;
   public static Item pc2;
   public static Item pc3;
   public static Item pc4;
   public static Item pc5;
   public static Item pc6;
   public static Item pc7;
   public static Item pc8;
   public static Item cloud1;
   public static Item cloud2;
   public static Item cloud3;
   public static Item cloud4;
   public static Item cloud5;
   public static Item cloud6;
   public static Item cloud7;
   public static Item cloud8;
   public static Item orange1;
   public static Item orange2;
   public static Item orange3;
   public static Item orange4;
   public static Item orange5;
   public static Item orange6;
   public static Item orange7;
   public static Item orange8;
   public static Item template_folder;
   public static Item nothing;
   public static Item broken_item;
   public static Item achievement_icon;
   public static Item mysteryshovel;
   public static Item memory;
   public static Item conveyor_wand;

   public static void mainRegistry() {
      initializeItem();
      registerItem();
   }

   public static void initializeItem() {
      redstone_sword = new RedstoneSword(ToolMaterial.STONE)
         .setUnlocalizedName("redstone_sword")
         .setCreativeTab(CreativeTabs.tabCombat)
         .setTextureName("hbm:redstone_sword");
      big_sword = new BigSword(ToolMaterial.EMERALD).setUnlocalizedName("big_sword").setCreativeTab(CreativeTabs.tabCombat).setTextureName("hbm:big_sword");
      ingot_th232 = new Item().setUnlocalizedName("ingot_th232").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:ingot_th232");
      ingot_uranium = new Item().setUnlocalizedName("ingot_uranium").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:ingot_uranium");
      ingot_u233 = new Item().setUnlocalizedName("ingot_u233").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:ingot_u233");
      ingot_u235 = new Item().setUnlocalizedName("ingot_u235").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:ingot_u235");
      ingot_u238 = new Item().setUnlocalizedName("ingot_u238").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:ingot_u238");
      ingot_u238m2 = new ItemUnstable(350, 200).setUnlocalizedName("ingot_u238m2").setCreativeTab(null).setTextureName("hbm:ingot_u238m2");
      ingot_plutonium = new Item().setUnlocalizedName("ingot_plutonium").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:ingot_plutonium");
      ingot_pu238 = new Item().setUnlocalizedName("ingot_pu238").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:ingot_pu238");
      ingot_pu239 = new Item().setUnlocalizedName("ingot_pu239").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:ingot_pu239");
      ingot_pu240 = new Item().setUnlocalizedName("ingot_pu240").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:ingot_pu240");
      ingot_pu241 = new Item().setUnlocalizedName("ingot_pu241").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:ingot_pu241");
      ingot_pu_mix = new Item().setUnlocalizedName("ingot_pu_mix").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:ingot_pu_mix");
      ingot_am241 = new Item().setUnlocalizedName("ingot_am241").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:ingot_am241");
      ingot_am242 = new Item().setUnlocalizedName("ingot_am242").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:ingot_am242");
      ingot_am_mix = new Item().setUnlocalizedName("ingot_am_mix").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:ingot_am_mix");
      ingot_neptunium = new ItemCustomLore().setUnlocalizedName("ingot_neptunium").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:ingot_neptunium");
      ingot_polonium = new Item().setUnlocalizedName("ingot_polonium").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:ingot_polonium");
      ingot_technetium = new Item().setUnlocalizedName("ingot_technetium").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:ingot_technetium");
      ingot_co60 = new Item().setUnlocalizedName("ingot_co60").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:ingot_co60");
      ingot_sr90 = new Item().setUnlocalizedName("ingot_sr90").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:ingot_sr90");
      ingot_au198 = new Item().setUnlocalizedName("ingot_au198").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:ingot_au198");
      ingot_pb209 = new Item().setUnlocalizedName("ingot_pb209").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:ingot_pb209");
      ingot_ra226 = new Item().setUnlocalizedName("ingot_ra226").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:ingot_ra226");
      ingot_titanium = new Item().setUnlocalizedName("ingot_titanium").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:ingot_titanium");
      ingot_cobalt = new Item().setUnlocalizedName("ingot_cobalt").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:ingot_cobalt");
      ingot_boron = new Item().setUnlocalizedName("ingot_boron").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:ingot_boron");
      ingot_graphite = new Item().setUnlocalizedName("ingot_graphite").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:ingot_graphite");
      ingot_firebrick = new Item().setUnlocalizedName("ingot_firebrick").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:ingot_firebrick");
      ingot_smore = new ItemFood(10, 20.0F, false).setUnlocalizedName("ingot_smore").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:ingot_smore");
      sulfur = new Item().setUnlocalizedName("sulfur").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:sulfur");
      nitra = new Item().setUnlocalizedName("nitra").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:nitra");
      nitra_small = new Item().setUnlocalizedName("nitra_small").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:nitra_small");
      ingot_uranium_fuel = new Item().setUnlocalizedName("ingot_uranium_fuel").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:ingot_uranium_fuel");
      ingot_plutonium_fuel = new Item()
         .setUnlocalizedName("ingot_plutonium_fuel")
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:ingot_plutonium_fuel");
      ingot_neptunium_fuel = new Item()
         .setUnlocalizedName("ingot_neptunium_fuel")
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:ingot_neptunium_fuel");
      ingot_mox_fuel = new Item().setUnlocalizedName("ingot_mox_fuel").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:ingot_mox_fuel");
      ingot_americium_fuel = new Item()
         .setUnlocalizedName("ingot_americium_fuel")
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:ingot_americium_fuel");
      ingot_schrabidium_fuel = new Item()
         .setUnlocalizedName("ingot_schrabidium_fuel")
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:ingot_schrabidium_fuel");
      ingot_thorium_fuel = new Item().setUnlocalizedName("ingot_thorium_fuel").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:ingot_thorium_fuel");
      nugget_uranium_fuel = new Item()
         .setUnlocalizedName("nugget_uranium_fuel")
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:nugget_uranium_fuel");
      nugget_thorium_fuel = new Item()
         .setUnlocalizedName("nugget_thorium_fuel")
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:nugget_thorium_fuel");
      nugget_plutonium_fuel = new Item()
         .setUnlocalizedName("nugget_plutonium_fuel")
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:nugget_plutonium_fuel");
      nugget_neptunium_fuel = new Item()
         .setUnlocalizedName("nugget_neptunium_fuel")
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:nugget_neptunium_fuel");
      nugget_mox_fuel = new Item().setUnlocalizedName("nugget_mox_fuel").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:nugget_mox_fuel");
      nugget_americium_fuel = new Item()
         .setUnlocalizedName("nugget_americium_fuel")
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:nugget_americium_fuel");
      nugget_schrabidium_fuel = new Item()
         .setUnlocalizedName("nugget_schrabidium_fuel")
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:nugget_schrabidium_fuel");
      ingot_tcalloy = new Item().setUnlocalizedName("ingot_tcalloy").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:ingot_tcalloy");
      ingot_cdalloy = new Item().setUnlocalizedName("ingot_cdalloy").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:ingot_cdalloy");
      ingot_bismuth_bronze = new Item()
         .setUnlocalizedName("ingot_bismuth_bronze")
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:ingot_bismuth_bronze");
      ingot_arsenic_bronze = new Item()
         .setUnlocalizedName("ingot_arsenic_bronze")
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:ingot_arsenic_bronze");
      ingot_bscco = new Item().setUnlocalizedName("ingot_bscco").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:ingot_bscco");
      niter = new Item().setUnlocalizedName("niter").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:salpeter");
      ingot_copper = new Item().setUnlocalizedName("ingot_copper").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:ingot_copper");
      ingot_red_copper = new Item().setUnlocalizedName("ingot_red_copper").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:ingot_red_copper");
      ingot_tungsten = new Item().setUnlocalizedName("ingot_tungsten").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:ingot_tungsten");
      ingot_tungsten_carbide = new Item()
         .setUnlocalizedName("ingot_tungsten_carbide")
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:ingot_tungsten_carbide");
      ingot_aluminium = new Item().setUnlocalizedName("ingot_aluminium").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:ingot_aluminium");
      fluorite = new Item().setUnlocalizedName("fluorite").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:fluorite");
      ingot_beryllium = new Item().setUnlocalizedName("ingot_beryllium").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:ingot_beryllium");
      ingot_steel = new Item().setUnlocalizedName("ingot_steel").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:ingot_steel");
      plate_steel = new Item().setUnlocalizedName("plate_steel").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:plate_steel");
      plate_iron = new Item().setUnlocalizedName("plate_iron").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:plate_iron");
      ingot_lead = new Item().setUnlocalizedName("ingot_lead").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:ingot_lead");
      plate_lead = new Item().setUnlocalizedName("plate_lead").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:plate_lead");
      plate_dura_steel = new Item().setUnlocalizedName("plate_dura_steel").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:plate_dura_steel");
      ingot_schraranium = new ItemSchraranium()
         .setUnlocalizedName("ingot_schraranium")
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:ingot_schraranium");
      ingot_schrabidium = new ItemCustomLore()
         .setRarity(EnumRarity.rare)
         .setUnlocalizedName("ingot_schrabidium")
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:ingot_schrabidium");
      ingot_schrabidate = new ItemCustomLore()
         .setRarity(EnumRarity.rare)
         .setUnlocalizedName("ingot_schrabidate")
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:ingot_schrabidate");
      plate_schrabidium = new ItemCustomLore()
         .setRarity(EnumRarity.rare)
         .setUnlocalizedName("plate_schrabidium")
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:plate_schrabidium");
      plate_copper = new Item().setUnlocalizedName("plate_copper").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:plate_copper");
      plate_gold = new Item().setUnlocalizedName("plate_gold").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:plate_gold");
      lithium = new Item().setUnlocalizedName("lithium").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:lithium");
      ingot_zirconium = new Item().setUnlocalizedName("ingot_zirconium").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:ingot_zirconium");
      ingot_semtex = new ItemLemon(4, 5.0F, true).setUnlocalizedName("ingot_semtex").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:ingot_semtex");
      ingot_c4 = new ItemLemon(4, 5.0F, true).setUnlocalizedName("ingot_c4").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:ingot_c4");
      ingot_phosphorus = new Item().setUnlocalizedName("ingot_phosphorus").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:ingot_phosphorus");
      ingot_magnetized_tungsten = new Item()
         .setUnlocalizedName("ingot_magnetized_tungsten")
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:ingot_magnetized_tungsten");
      ingot_combine_steel = new ItemCustomLore()
         .setUnlocalizedName("ingot_combine_steel")
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:ingot_combine_steel");
      plate_mixed = new Item().setUnlocalizedName("plate_mixed").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:plate_mixed");
      plate_paa = new ItemCustomLore()
         .setRarity(EnumRarity.uncommon)
         .setUnlocalizedName("plate_paa")
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:plate_paa");
      pipes_steel = new Item().setUnlocalizedName("pipes_steel").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:pipes_steel");
      drill_titanium = new Item().setUnlocalizedName("drill_titanium").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:drill_titanium");
      plate_dalekanium = new Item().setUnlocalizedName("plate_dalekanium").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:plate_dalekanium");
      plate_euphemium = new ItemCustomLore()
         .setRarity(EnumRarity.epic)
         .setUnlocalizedName("plate_euphemium")
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:plate_euphemium");
      bolt = new ItemAutogen(MaterialShapes.BOLT).oun("boltntm").setUnlocalizedName("bolt").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:bolt");
      bolt_spike = new ItemCustomLore().setUnlocalizedName("bolt_spike").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:bolt_spike");
      plate_polymer = new Item().setUnlocalizedName("plate_polymer").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:plate_polymer");
      plate_kevlar = new Item().setUnlocalizedName("plate_kevlar").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:plate_kevlar");
      plate_dineutronium = new Item().setUnlocalizedName("plate_dineutronium").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:plate_dineutronium");
      plate_desh = new Item().setUnlocalizedName("plate_desh").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:plate_desh");
      plate_bismuth = new ItemCustomLore().setUnlocalizedName("plate_bismuth").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:plate_bismuth");
      ingot_solinium = new Item().setUnlocalizedName("ingot_solinium").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:ingot_solinium");
      nugget_solinium = new Item().setUnlocalizedName("nugget_solinium").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:nugget_solinium");
      photo_panel = new Item().setUnlocalizedName("photo_panel").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:photo_panel");
      thruster_nuclear = new Item().setUnlocalizedName("thruster_nuclear").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:thruster_nuclear");
      safety_fuse = new Item().setUnlocalizedName("safety_fuse").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:safety_fuse");
      part_generic = new ItemGenericPart().setUnlocalizedName("part_generic").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:part_generic");
      item_expensive = new ItemExpensive().setUnlocalizedName("item_expensive").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:item_expensive");
      item_secret = new ItemEnumMulti(ItemEnums.EnumSecretType.class, true, true)
         .setUnlocalizedName("item_secret")
         .setCreativeTab(null)
         .setTextureName("hbm:item_secret");
      ingot_metal = new ItemEnumMulti(ItemEnums.EnumIngotMetal.class, true, true)
         .setUnlocalizedName("ingot_metal")
         .setCreativeTab(null)
         .setTextureName("hbm:ingot_metal");
      chemical_dye = new ItemChemicalDye().setUnlocalizedName("chemical_dye").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:chemical_dye");
      crayon = new ItemCrayon().setUnlocalizedName("crayon").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:crayon");
      undefined = new ItemCustomLore().setUnlocalizedName("undefined").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:undefined");
      billet_uranium = new Item().setUnlocalizedName("billet_uranium").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:billet_uranium");
      billet_u233 = new Item().setUnlocalizedName("billet_u233").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:billet_u233");
      billet_u235 = new Item().setUnlocalizedName("billet_u235").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:billet_u235");
      billet_u238 = new Item().setUnlocalizedName("billet_u238").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:billet_u238");
      billet_uzh = new Item().setUnlocalizedName("billet_uzh").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:billet_uzh");
      billet_th232 = new Item().setUnlocalizedName("billet_th232").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:billet_th232");
      billet_plutonium = new Item().setUnlocalizedName("billet_plutonium").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:billet_plutonium");
      billet_pu238 = new Item().setUnlocalizedName("billet_pu238").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:billet_pu238");
      billet_pu239 = new Item().setUnlocalizedName("billet_pu239").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:billet_pu239");
      billet_pu240 = new Item().setUnlocalizedName("billet_pu240").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:billet_pu240");
      billet_pu241 = new Item().setUnlocalizedName("billet_pu241").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:billet_pu241");
      billet_pu_mix = new Item().setUnlocalizedName("billet_pu_mix").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:billet_pu_mix");
      billet_am241 = new Item().setUnlocalizedName("billet_am241").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:billet_am241");
      billet_am242 = new Item().setUnlocalizedName("billet_am242").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:billet_am242");
      billet_am_mix = new Item().setUnlocalizedName("billet_am_mix").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:billet_am_mix");
      billet_neptunium = new Item().setUnlocalizedName("billet_neptunium").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:billet_neptunium");
      billet_polonium = new Item().setUnlocalizedName("billet_polonium").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:billet_polonium");
      billet_technetium = new Item().setUnlocalizedName("billet_technetium").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:billet_technetium");
      billet_cobalt = new Item().setUnlocalizedName("billet_cobalt").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:billet_cobalt");
      billet_co60 = new Item().setUnlocalizedName("billet_co60").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:billet_co60");
      billet_sr90 = new Item().setUnlocalizedName("billet_sr90").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:billet_sr90");
      billet_au198 = new Item().setUnlocalizedName("billet_au198").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:billet_au198");
      billet_pb209 = new Item().setUnlocalizedName("billet_pb209").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:billet_pb209");
      billet_ra226 = new Item().setUnlocalizedName("billet_ra226").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:billet_ra226");
      billet_actinium = new Item().setUnlocalizedName("billet_actinium").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:billet_actinium");
      billet_schrabidium = new ItemCustomLore()
         .setRarity(EnumRarity.rare)
         .setUnlocalizedName("billet_schrabidium")
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:billet_schrabidium");
      billet_solinium = new Item().setUnlocalizedName("billet_solinium").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:billet_solinium");
      billet_gh336 = new ItemCustomLore()
         .setRarity(EnumRarity.epic)
         .setUnlocalizedName("billet_gh336")
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:billet_gh336");
      billet_australium = new ItemCustomLore()
         .setRarity(EnumRarity.uncommon)
         .setUnlocalizedName("billet_australium")
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:billet_australium");
      billet_australium_lesser = new ItemCustomLore()
         .setRarity(EnumRarity.uncommon)
         .setUnlocalizedName("billet_australium_lesser")
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:billet_australium_lesser");
      billet_australium_greater = new ItemCustomLore()
         .setRarity(EnumRarity.uncommon)
         .setUnlocalizedName("billet_australium_greater")
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:billet_australium_greater");
      billet_uranium_fuel = new Item()
         .setUnlocalizedName("billet_uranium_fuel")
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:billet_uranium_fuel");
      billet_thorium_fuel = new Item()
         .setUnlocalizedName("billet_thorium_fuel")
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:billet_thorium_fuel");
      billet_plutonium_fuel = new Item()
         .setUnlocalizedName("billet_plutonium_fuel")
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:billet_plutonium_fuel");
      billet_neptunium_fuel = new Item()
         .setUnlocalizedName("billet_neptunium_fuel")
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:billet_neptunium_fuel");
      billet_mox_fuel = new Item().setUnlocalizedName("billet_mox_fuel").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:billet_mox_fuel");
      billet_americium_fuel = new Item()
         .setUnlocalizedName("billet_americium_fuel")
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:billet_americium_fuel");
      billet_les = new Item().setUnlocalizedName("billet_les").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:billet_les");
      billet_schrabidium_fuel = new Item()
         .setUnlocalizedName("billet_schrabidium_fuel")
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:billet_schrabidium_fuel");
      billet_hes = new Item().setUnlocalizedName("billet_hes").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:billet_hes");
      billet_po210be = new Item().setUnlocalizedName("billet_po210be").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:billet_po210be");
      billet_ra226be = new Item().setUnlocalizedName("billet_ra226be").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:billet_ra226be");
      billet_pu238be = new Item().setUnlocalizedName("billet_pu238be").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:billet_pu238be");
      billet_beryllium = new Item().setUnlocalizedName("billet_beryllium").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:billet_beryllium");
      billet_bismuth = new Item().setUnlocalizedName("billet_bismuth").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:billet_bismuth");
      billet_zirconium = new Item().setUnlocalizedName("billet_zirconium").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:billet_zirconium");
      billet_yharonite = new Item().setUnlocalizedName("billet_yharonite").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:billet_yharonite");
      billet_balefire_gold = new ItemCustomLore()
         .setRarity(EnumRarity.uncommon)
         .setUnlocalizedName("billet_balefire_gold")
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:billet_balefire_gold");
      billet_flashlead = new ItemCustomLore()
         .setRarity(EnumRarity.uncommon)
         .setUnlocalizedName("billet_flashlead")
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:billet_flashlead");
      billet_zfb_bismuth = new Item().setUnlocalizedName("billet_zfb_bismuth").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:billet_zfb_bismuth");
      billet_zfb_pu241 = new Item().setUnlocalizedName("billet_zfb_pu241").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:billet_zfb_pu241");
      billet_zfb_am_mix = new Item().setUnlocalizedName("billet_zfb_am_mix").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:billet_zfb_am_mix");
      billet_nuclear_waste = new Item()
         .setUnlocalizedName("billet_nuclear_waste")
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:billet_nuclear_waste");
      ball_resin = new ItemCustomLore().setUnlocalizedName("ball_resin").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:ball_resin");
      ingot_dura_steel = new ItemCustomLore()
         .setUnlocalizedName("ingot_dura_steel")
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:ingot_dura_steel");
      ingot_polymer = new ItemCustomLore().setUnlocalizedName("ingot_polymer").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:ingot_polymer");
      ingot_bakelite = new ItemCustomLore().setUnlocalizedName("ingot_bakelite").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:ingot_bakelite");
      ingot_biorubber = new ItemCustomLore().setUnlocalizedName("ingot_biorubber").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:ingot_biorubber");
      ingot_rubber = new ItemCustomLore().setUnlocalizedName("ingot_rubber").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:ingot_rubber");
      ingot_pc = new ItemCustomLore().setUnlocalizedName("ingot_pc").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:ingot_pc");
      ingot_pvc = new ItemCustomLore().setUnlocalizedName("ingot_pvc").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:ingot_pvc");
      ingot_desh = new ItemCustomLore().setUnlocalizedName("ingot_desh").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:ingot_desh");
      nugget_desh = new ItemCustomLore().setUnlocalizedName("nugget_desh").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:nugget_desh");
      ingot_dineutronium = new ItemCustomLore()
         .setUnlocalizedName("ingot_dineutronium")
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:ingot_dineutronium");
      nugget_dineutronium = new ItemCustomLore()
         .setUnlocalizedName("nugget_dineutronium")
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:nugget_dineutronium");
      powder_dineutronium = new ItemCustomLore()
         .setUnlocalizedName("powder_dineutronium")
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:powder_dineutronium");
      ingot_starmetal = new ItemStarmetal().setUnlocalizedName("ingot_starmetal").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:ingot_starmetal");
      ingot_gunmetal = new Item().setUnlocalizedName("ingot_gunmetal").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:ingot_gunmetal");
      plate_gunmetal = new Item().setUnlocalizedName("plate_gunmetal").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:plate_gunmetal");
      ingot_weaponsteel = new Item().setUnlocalizedName("ingot_weaponsteel").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:ingot_gunsteel");
      plate_weaponsteel = new Item().setUnlocalizedName("plate_weaponsteel").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:plate_gunsteel");
      ingot_saturnite = new ItemCustomLore()
         .setRarity(EnumRarity.rare)
         .setUnlocalizedName("ingot_saturnite")
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:ingot_saturnite");
      plate_saturnite = new ItemCustomLore()
         .setRarity(EnumRarity.rare)
         .setUnlocalizedName("plate_saturnite")
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:plate_saturnite");
      ingot_ferrouranium = new ItemCustomLore()
         .setUnlocalizedName("ingot_ferrouranium")
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:ingot_ferrouranium");
      ingot_fiberglass = new ItemCustomLore()
         .setUnlocalizedName("ingot_fiberglass")
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:ingot_fiberglass");
      ingot_asbestos = new ItemCustomLore().setUnlocalizedName("ingot_asbestos").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:ingot_asbestos");
      powder_asbestos = new ItemCustomLore().setUnlocalizedName("powder_asbestos").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:powder_asbestos");
      ingot_electronium = new ItemCustomLore()
         .setUnlocalizedName("ingot_electronium")
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:ingot_electronium");
      nugget_zirconium = new ItemCustomLore()
         .setUnlocalizedName("nugget_zirconium")
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:nugget_zirconium");
      nugget_mercury = new Item().setUnlocalizedName("nugget_mercury_tiny").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:nugget_mercury_tiny");
      ingot_mercury = new ItemCustomLore().setUnlocalizedName("nugget_mercury").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:nugget_mercury");
      bottle_mercury = new ItemCustomLore()
         .setUnlocalizedName("bottle_mercury")
         .setContainerItem(Items.glass_bottle)
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:bottle_mercury");
      ingot_calcium = new Item().setUnlocalizedName("ingot_calcium").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:ingot_calcium");
      powder_calcium = new Item().setUnlocalizedName("powder_calcium").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:powder_calcium");
      ingot_cadmium = new Item().setUnlocalizedName("ingot_cadmium").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:ingot_cadmium");
      powder_cadmium = new Item().setUnlocalizedName("powder_cadmium").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:powder_cadmium");
      powder_bismuth = new Item().setUnlocalizedName("powder_bismuth").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:powder_bismuth");
      ingot_mud = new Item().setUnlocalizedName("ingot_mud").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:ingot_mud");
      ingot_cft = new Item().setUnlocalizedName("ingot_cft").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:ingot_cft");
      ore_byproduct = new ItemByproduct().setUnlocalizedName("ore_byproduct").setCreativeTab(null).setTextureName("hbm:byproduct");
      ore_bedrock = new ItemBedrockOre().setUnlocalizedName("ore_bedrock").setCreativeTab(null).setTextureName("hbm:ore_bedrock");
      ore_centrifuged = new ItemBedrockOre().setUnlocalizedName("ore_centrifuged").setCreativeTab(null).setTextureName("hbm:ore_centrifuged");
      ore_cleaned = new ItemBedrockOre().setUnlocalizedName("ore_cleaned").setCreativeTab(null).setTextureName("hbm:ore_cleaned");
      ore_separated = new ItemBedrockOre().setUnlocalizedName("ore_separated").setCreativeTab(null).setTextureName("hbm:ore_separated");
      ore_purified = new ItemBedrockOre().setUnlocalizedName("ore_purified").setCreativeTab(null).setTextureName("hbm:ore_purified");
      ore_nitrated = new ItemBedrockOre().setUnlocalizedName("ore_nitrated").setCreativeTab(null).setTextureName("hbm:ore_nitrated");
      ore_nitrocrystalline = new ItemBedrockOre().setUnlocalizedName("ore_nitrocrystalline").setCreativeTab(null).setTextureName("hbm:ore_nitrocrystalline");
      ore_deepcleaned = new ItemBedrockOre().setUnlocalizedName("ore_deepcleaned").setCreativeTab(null).setTextureName("hbm:ore_deepcleaned");
      ore_seared = new ItemBedrockOre().setUnlocalizedName("ore_seared").setCreativeTab(null).setTextureName("hbm:ore_seared");
      ore_enriched = new ItemBedrockOre().setUnlocalizedName("ore_enriched").setCreativeTab(null).setTextureName("hbm:ore_enriched");
      bedrock_ore_base = new ItemBedrockOreBase()
         .setUnlocalizedName("bedrock_ore_base")
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:bedrock_ore_new");
      bedrock_ore = new ItemBedrockOreNew().setUnlocalizedName("bedrock_ore").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:bedrock_ore_new");
      bedrock_ore_fragment = new ItemAutogen(MaterialShapes.FRAGMENT)
         .aot(Mats.MAT_BISMUTH, "bedrock_ore_fragment_bismuth")
         .setUnlocalizedName("bedrock_ore_fragment")
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:bedrock_ore_fragment");
      ingot_lanthanium = new ItemCustomLore()
         .setUnlocalizedName("ingot_lanthanium")
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:ingot_lanthanium");
      ingot_actinium = new ItemCustomLore().setUnlocalizedName("ingot_actinium").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:ingot_actinium");
      ingot_meteorite = new ItemHot(200).setUnlocalizedName("ingot_meteorite").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:ingot_meteorite");
      ingot_meteorite_forged = new ItemHot(200)
         .setUnlocalizedName("ingot_meteorite_forged")
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:ingot_meteorite_forged");
      blade_meteorite = new ItemHot(200).setUnlocalizedName("blade_meteorite").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:blade_meteorite");
      ingot_steel_dusted = new ItemHotDusted(200)
         .setUnlocalizedName("ingot_steel_dusted")
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:ingot_steel_dusted");
      ingot_chainsteel = new ItemHot(100).setUnlocalizedName("ingot_chainsteel").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:ingot_chainsteel");
      plate_armor_titanium = new Item()
         .setUnlocalizedName("plate_armor_titanium")
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:plate_armor_titanium");
      plate_armor_ajr = new Item().setUnlocalizedName("plate_armor_ajr").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:plate_armor_ajr");
      plate_armor_hev = new Item().setUnlocalizedName("plate_armor_hev").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:plate_armor_hev");
      plate_armor_lunar = new Item().setUnlocalizedName("plate_armor_lunar").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:plate_armor_lunar");
      plate_armor_fau = new Item().setUnlocalizedName("plate_armor_fau").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:plate_armor_fau");
      plate_armor_dnt = new Item().setUnlocalizedName("plate_armor_dnt").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:plate_armor_dnt");
      oil_tar = new ItemEnumMulti(ItemEnums.EnumTarType.class, true, true)
         .setUnlocalizedName("oil_tar")
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:oil_tar");
      solid_fuel = new Item().setUnlocalizedName("solid_fuel").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:solid_fuel");
      solid_fuel_presto = new Item().setUnlocalizedName("solid_fuel_presto").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:solid_fuel_presto");
      solid_fuel_presto_triplet = new Item()
         .setUnlocalizedName("solid_fuel_presto_triplet")
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:solid_fuel_presto_triplet");
      solid_fuel_bf = new Item().setUnlocalizedName("solid_fuel_bf").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:solid_fuel_bf");
      solid_fuel_presto_bf = new Item()
         .setUnlocalizedName("solid_fuel_presto_bf")
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:solid_fuel_presto_bf");
      solid_fuel_presto_triplet_bf = new Item()
         .setUnlocalizedName("solid_fuel_presto_triplet_bf")
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:solid_fuel_presto_triplet_bf");
      rocket_fuel = new Item().setUnlocalizedName("rocket_fuel").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:rocket_fuel");
      coke = new ItemEnumMulti(ItemEnums.EnumCokeType.class, true, true)
         .setUnlocalizedName("coke")
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:coke");
      lignite = new Item().setUnlocalizedName("lignite").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:lignite");
      briquette = new ItemEnumMulti(ItemEnums.EnumBriquetteType.class, true, true).setUnlocalizedName("briquette").setCreativeTab(MainRegistry.partsTab);
      powder_lignite = new Item().setUnlocalizedName("powder_lignite").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:powder_lignite");
      coal_infernal = new Item().setUnlocalizedName("coal_infernal").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:coal_infernal");
      coal_eternal = new Item().setUnlocalizedName("coal_eternal").setMaxStackSize(1).setCreativeTab(null).setTextureName("hbm:coal_eternal");
      cinnebar = new Item().setUnlocalizedName("cinnebar").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:cinnebar");
      powder_ash = new ItemEnumMulti(ItemEnums.EnumAshType.class, true, true)
         .setUnlocalizedName("powder_ash")
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:powder_ash");
      powder_limestone = new Item().setUnlocalizedName("powder_limestone").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:powder_limestone");
      powder_cement = new ItemLemon(2, 0.5F, false)
         .setUnlocalizedName("powder_cement")
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:powder_cement");
      ingot_gh336 = new ItemCustomLore()
         .setRarity(EnumRarity.epic)
         .setUnlocalizedName("ingot_gh336")
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:ingot_gh336");
      nugget_gh336 = new ItemCustomLore()
         .setRarity(EnumRarity.epic)
         .setUnlocalizedName("nugget_gh336")
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:nugget_gh336");
      ingot_australium = new ItemCustomLore()
         .setRarity(EnumRarity.uncommon)
         .setUnlocalizedName("ingot_australium")
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:ingot_australium");
      nugget_australium = new ItemCustomLore()
         .setRarity(EnumRarity.uncommon)
         .setUnlocalizedName("nugget_australium")
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:nugget_australium");
      nugget_australium_lesser = new ItemCustomLore()
         .setRarity(EnumRarity.uncommon)
         .setUnlocalizedName("nugget_australium_lesser")
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:nugget_australium_lesser");
      nugget_australium_greater = new ItemCustomLore()
         .setRarity(EnumRarity.uncommon)
         .setUnlocalizedName("nugget_australium_greater")
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:nugget_australium_greater");
      nugget_th232 = new Item().setUnlocalizedName("nugget_th232").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:nugget_th232");
      nugget_uranium = new Item().setUnlocalizedName("nugget_uranium").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:nugget_uranium");
      nugget_u233 = new Item().setUnlocalizedName("nugget_u233").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:nugget_u233");
      nugget_u235 = new Item().setUnlocalizedName("nugget_u235").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:nugget_u235");
      nugget_u238 = new Item().setUnlocalizedName("nugget_u238").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:nugget_u238");
      nugget_plutonium = new Item().setUnlocalizedName("nugget_plutonium").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:nugget_plutonium");
      nugget_pu238 = new Item().setUnlocalizedName("nugget_pu238").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:nugget_pu238");
      nugget_pu239 = new Item().setUnlocalizedName("nugget_pu239").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:nugget_pu239");
      nugget_pu240 = new Item().setUnlocalizedName("nugget_pu240").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:nugget_pu240");
      nugget_pu241 = new Item().setUnlocalizedName("nugget_pu241").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:nugget_pu241");
      nugget_pu_mix = new Item().setUnlocalizedName("nugget_pu_mix").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:nugget_pu_mix");
      nugget_am241 = new Item().setUnlocalizedName("nugget_am241").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:nugget_am241");
      nugget_am242 = new Item().setUnlocalizedName("nugget_am242").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:nugget_am242");
      nugget_am_mix = new Item().setUnlocalizedName("nugget_am_mix").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:nugget_am_mix");
      nugget_neptunium = new Item().setUnlocalizedName("nugget_neptunium").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:nugget_neptunium");
      nugget_polonium = new Item().setUnlocalizedName("nugget_polonium").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:nugget_polonium");
      nugget_technetium = new Item().setUnlocalizedName("nugget_technetium").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:nugget_technetium");
      nugget_cobalt = new Item().setUnlocalizedName("nugget_cobalt").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:nugget_cobalt");
      nugget_co60 = new Item().setUnlocalizedName("nugget_co60").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:nugget_co60");
      nugget_sr90 = new Item().setUnlocalizedName("nugget_sr90").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:nugget_sr90");
      nugget_au198 = new Item().setUnlocalizedName("nugget_au198").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:nugget_au198");
      nugget_pb209 = new Item().setUnlocalizedName("nugget_pb209").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:nugget_pb209");
      nugget_ra226 = new Item().setUnlocalizedName("nugget_ra226").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:nugget_ra226");
      nugget_actinium = new Item().setUnlocalizedName("nugget_actinium").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:nugget_actinium");
      plate_titanium = new Item().setUnlocalizedName("plate_titanium").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:plate_titanium");
      plate_aluminium = new Item().setUnlocalizedName("plate_aluminium").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:plate_aluminium");
      neutron_reflector = new Item().setUnlocalizedName("neutron_reflector").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:neutron_reflector");
      nugget_lead = new Item().setUnlocalizedName("nugget_lead").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:nugget_lead");
      ingot_bismuth = new ItemCustomLore().setUnlocalizedName("ingot_bismuth").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:ingot_bismuth");
      nugget_bismuth = new Item().setUnlocalizedName("nugget_bismuth").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:nugget_bismuth");
      ingot_arsenic = new ItemCustomLore().setUnlocalizedName("ingot_arsenic").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:ingot_arsenic");
      nugget_arsenic = new Item().setUnlocalizedName("nugget_arsenic").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:nugget_arsenic");
      ingot_tantalium = new ItemCustomLore().setUnlocalizedName("ingot_tantalium").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:ingot_tantalium");
      nugget_tantalium = new ItemCustomLore()
         .setUnlocalizedName("nugget_tantalium")
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:nugget_tantalium");
      ingot_silicon = new Item().setUnlocalizedName("ingot_silicon").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:ingot_silicon");
      billet_silicon = new Item().setUnlocalizedName("billet_silicon").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:billet_silicon");
      nugget_silicon = new Item().setUnlocalizedName("nugget_silicon").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:nugget_silicon");
      ingot_niobium = new Item().setUnlocalizedName("ingot_niobium").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:ingot_niobium");
      nugget_niobium = new Item().setUnlocalizedName("nugget_niobium").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:nugget_niobium");
      ingot_osmiridium = new ItemCustomLore()
         .setRarity(EnumRarity.rare)
         .setUnlocalizedName("ingot_osmiridium")
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:ingot_osmiridium");
      nugget_osmiridium = new ItemCustomLore()
         .setRarity(EnumRarity.rare)
         .setUnlocalizedName("nugget_osmiridium")
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:nugget_osmiridium");
      nugget_schrabidium = new ItemCustomLore()
         .setRarity(EnumRarity.rare)
         .setUnlocalizedName("nugget_schrabidium")
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:nugget_schrabidium");
      nugget_beryllium = new Item().setUnlocalizedName("nugget_beryllium").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:nugget_beryllium");
      hazmat_cloth = new Item().setUnlocalizedName("hazmat_cloth").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:hazmat_cloth");
      hazmat_cloth_red = new Item().setUnlocalizedName("hazmat_cloth_red").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:hazmat_cloth_red");
      hazmat_cloth_grey = new Item().setUnlocalizedName("hazmat_cloth_grey").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:hazmat_cloth_grey");
      asbestos_cloth = new Item().setUnlocalizedName("asbestos_cloth").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:asbestos_cloth");
      rag = new ItemRag().setUnlocalizedName("rag").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:rag");
      rag_damp = new Item().setUnlocalizedName("rag_damp").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:rag_damp");
      rag_piss = new Item().setUnlocalizedName("rag_piss").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:rag_piss");
      filter_coal = new Item().setUnlocalizedName("filter_coal").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:filter_coal");
      ingot_hes = new Item().setUnlocalizedName("ingot_hes").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:ingot_hes");
      ingot_les = new Item().setUnlocalizedName("ingot_les").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:ingot_les");
      nugget_hes = new Item().setUnlocalizedName("nugget_hes").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:nugget_hes");
      nugget_les = new Item().setUnlocalizedName("nugget_les").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:nugget_les");
      plate_combine_steel = new Item()
         .setUnlocalizedName("plate_combine_steel")
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:plate_combine_steel");
      crystal_coal = new Item().setUnlocalizedName("crystal_coal").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:crystal_coal");
      crystal_iron = new Item().setUnlocalizedName("crystal_iron").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:crystal_iron");
      crystal_gold = new Item().setUnlocalizedName("crystal_gold").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:crystal_gold");
      crystal_redstone = new Item().setUnlocalizedName("crystal_redstone").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:crystal_redstone");
      crystal_lapis = new Item().setUnlocalizedName("crystal_lapis").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:crystal_lapis");
      crystal_diamond = new Item().setUnlocalizedName("crystal_diamond").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:crystal_diamond");
      crystal_uranium = new Item().setUnlocalizedName("crystal_uranium").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:crystal_uranium");
      crystal_thorium = new Item().setUnlocalizedName("crystal_thorium").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:crystal_thorium");
      crystal_plutonium = new Item().setUnlocalizedName("crystal_plutonium").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:crystal_plutonium");
      crystal_titanium = new Item().setUnlocalizedName("crystal_titanium").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:crystal_titanium");
      crystal_sulfur = new Item().setUnlocalizedName("crystal_sulfur").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:crystal_sulfur");
      crystal_niter = new Item().setUnlocalizedName("crystal_niter").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:crystal_niter");
      crystal_copper = new Item().setUnlocalizedName("crystal_copper").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:crystal_copper");
      crystal_tungsten = new Item().setUnlocalizedName("crystal_tungsten").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:crystal_tungsten");
      crystal_aluminium = new Item().setUnlocalizedName("crystal_aluminium").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:crystal_aluminium");
      crystal_fluorite = new Item().setUnlocalizedName("crystal_fluorite").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:crystal_fluorite");
      crystal_beryllium = new Item().setUnlocalizedName("crystal_beryllium").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:crystal_beryllium");
      crystal_lead = new Item().setUnlocalizedName("crystal_lead").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:crystal_lead");
      crystal_schraranium = new ItemCustomLore()
         .setRarity(EnumRarity.rare)
         .setUnlocalizedName("crystal_schraranium")
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:crystal_schraranium");
      crystal_schrabidium = new ItemCustomLore()
         .setRarity(EnumRarity.rare)
         .setUnlocalizedName("crystal_schrabidium")
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:crystal_schrabidium");
      crystal_rare = new Item().setUnlocalizedName("crystal_rare").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:crystal_rare");
      crystal_phosphorus = new Item().setUnlocalizedName("crystal_phosphorus").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:crystal_phosphorus");
      crystal_lithium = new Item().setUnlocalizedName("crystal_lithium").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:crystal_lithium");
      crystal_cobalt = new Item().setUnlocalizedName("crystal_cobalt").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:crystal_cobalt");
      crystal_starmetal = new Item().setUnlocalizedName("crystal_starmetal").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:crystal_starmetal");
      crystal_cinnebar = new Item().setUnlocalizedName("crystal_cinnebar").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:crystal_cinnebar");
      crystal_trixite = new Item().setUnlocalizedName("crystal_trixite").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:crystal_trixite");
      crystal_osmiridium = new Item().setUnlocalizedName("crystal_osmiridium").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:crystal_osmiridium");
      gem_sodalite = new ItemCustomLore().setUnlocalizedName("gem_sodalite").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:gem_sodalite");
      gem_tantalium = new ItemCustomLore().setUnlocalizedName("gem_tantalium").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:gem_tantalium");
      gem_volcanic = new ItemCustomLore()
         .setRarity(EnumRarity.uncommon)
         .setUnlocalizedName("gem_volcanic")
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:gem_volcanic");
      gem_rad = new ItemCustomLore()
         .setRarity(EnumRarity.uncommon)
         .setUnlocalizedName("gem_rad")
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:gem_rad");
      gem_alexandrite = new ItemAlexandrite().setUnlocalizedName("gem_alexandrite").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:gem_alexandrite");
      powder_lead = new Item().setUnlocalizedName("powder_lead").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:powder_lead");
      powder_tantalium = new ItemCustomLore()
         .setUnlocalizedName("powder_tantalium")
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:powder_tantalium");
      powder_neptunium = new Item().setUnlocalizedName("powder_neptunium").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:powder_neptunium");
      powder_polonium = new Item().setUnlocalizedName("powder_polonium").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:powder_polonium");
      powder_co60 = new Item().setUnlocalizedName("powder_co60").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:powder_co60");
      powder_sr90 = new Item().setUnlocalizedName("powder_sr90").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:powder_sr90");
      powder_sr90_tiny = new Item().setUnlocalizedName("powder_sr90_tiny").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:powder_sr90_tiny");
      powder_i131 = new Item().setUnlocalizedName("powder_i131").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:powder_i131");
      powder_i131_tiny = new Item().setUnlocalizedName("powder_i131_tiny").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:powder_i131_tiny");
      powder_xe135 = new Item().setUnlocalizedName("powder_xe135").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:powder_xe135");
      powder_xe135_tiny = new Item().setUnlocalizedName("powder_xe135_tiny").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:powder_xe135_tiny");
      powder_cs137 = new Item().setUnlocalizedName("powder_cs137").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:powder_cs137");
      powder_cs137_tiny = new Item().setUnlocalizedName("powder_cs137_tiny").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:powder_cs137_tiny");
      powder_au198 = new Item().setUnlocalizedName("powder_au198").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:powder_au198");
      powder_ra226 = new Item().setUnlocalizedName("powder_ra226").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:powder_ra226");
      powder_at209 = new Item().setUnlocalizedName("powder_at209").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:powder_at209");
      powder_schrabidium = new ItemCustomLore()
         .setRarity(EnumRarity.rare)
         .setUnlocalizedName("powder_schrabidium")
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:powder_schrabidium");
      powder_schrabidate = new ItemCustomLore()
         .setRarity(EnumRarity.rare)
         .setUnlocalizedName("powder_schrabidate")
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:powder_schrabidate");
      powder_aluminium = new Item().setUnlocalizedName("powder_aluminium").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:powder_aluminium");
      powder_beryllium = new Item().setUnlocalizedName("powder_beryllium").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:powder_beryllium");
      powder_copper = new Item().setUnlocalizedName("powder_copper").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:powder_copper");
      powder_gold = new Item().setUnlocalizedName("powder_gold").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:powder_gold");
      powder_iron = new Item().setUnlocalizedName("powder_iron").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:powder_iron");
      powder_titanium = new Item().setUnlocalizedName("powder_titanium").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:powder_titanium");
      powder_tungsten = new Item().setUnlocalizedName("powder_tungsten").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:powder_tungsten");
      powder_uranium = new Item().setUnlocalizedName("powder_uranium").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:powder_uranium");
      powder_plutonium = new Item().setUnlocalizedName("powder_plutonium").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:powder_plutonium");
      dust = new ItemCustomLore().setUnlocalizedName("dust").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:dust");
      dust_tiny = new Item().setUnlocalizedName("dust_tiny").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:dust_tiny");
      fallout = new Item().setUnlocalizedName("fallout").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:fallout");
      powder_tcalloy = new Item().setUnlocalizedName("powder_tcalloy").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:powder_tcalloy");
      powder_coal = new Item().setUnlocalizedName("powder_coal").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:powder_coal");
      powder_coal_tiny = new Item().setUnlocalizedName("powder_coal_tiny").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:powder_coal_tiny");
      powder_combine_steel = new Item()
         .setUnlocalizedName("powder_combine_steel")
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:powder_combine_steel");
      powder_diamond = new Item().setUnlocalizedName("powder_diamond").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:powder_diamond");
      powder_emerald = new Item().setUnlocalizedName("powder_emerald").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:powder_emerald");
      powder_lapis = new Item().setUnlocalizedName("powder_lapis").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:powder_lapis");
      powder_quartz = new Item().setUnlocalizedName("powder_quartz").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:powder_quartz");
      powder_magnetized_tungsten = new Item()
         .setUnlocalizedName("powder_magnetized_tungsten")
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:powder_magnetized_tungsten");
      powder_chlorophyte = new Item().setUnlocalizedName("powder_chlorophyte").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:powder_chlorophyte");
      powder_red_copper = new Item().setUnlocalizedName("powder_red_copper").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:powder_red_copper");
      powder_steel = new Item().setUnlocalizedName("powder_steel").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:powder_steel");
      powder_lithium = new Item().setUnlocalizedName("powder_lithium").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:powder_lithium");
      powder_zirconium = new Item().setUnlocalizedName("powder_zirconium").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:powder_zirconium");
      powder_sodium = new Item().setUnlocalizedName("powder_sodium").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:powder_sodium");
      powder_power = new ItemCustomLore()
         .setRarity(EnumRarity.uncommon)
         .setUnlocalizedName("powder_power")
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:powder_energy_alt");
      powder_iodine = new ItemCustomLore()
         .setRarity(EnumRarity.epic)
         .setUnlocalizedName("powder_iodine")
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:powder_iodine");
      powder_thorium = new ItemCustomLore()
         .setRarity(EnumRarity.uncommon)
         .setUnlocalizedName("powder_thorium")
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:powder_thorium");
      powder_neodymium = new ItemCustomLore()
         .setRarity(EnumRarity.epic)
         .setUnlocalizedName("powder_neodymium")
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:powder_neodymium");
      powder_astatine = new ItemCustomLore()
         .setRarity(EnumRarity.epic)
         .setUnlocalizedName("powder_astatine")
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:powder_astatine");
      powder_caesium = new ItemCustomLore()
         .setRarity(EnumRarity.epic)
         .setUnlocalizedName("powder_caesium")
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:powder_caesium");
      powder_australium = new ItemCustomLore()
         .setRarity(EnumRarity.uncommon)
         .setUnlocalizedName("powder_australium")
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:powder_australium");
      powder_strontium = new ItemCustomLore()
         .setRarity(EnumRarity.epic)
         .setUnlocalizedName("powder_strontium")
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:powder_strontium");
      powder_cobalt = new ItemCustomLore()
         .setRarity(EnumRarity.epic)
         .setUnlocalizedName("powder_cobalt")
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:powder_cobalt");
      powder_bromine = new ItemCustomLore()
         .setRarity(EnumRarity.epic)
         .setUnlocalizedName("powder_bromine")
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:powder_bromine");
      powder_niobium = new ItemCustomLore()
         .setRarity(EnumRarity.epic)
         .setUnlocalizedName("powder_niobium")
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:powder_niobium");
      powder_tennessine = new ItemCustomLore()
         .setRarity(EnumRarity.epic)
         .setUnlocalizedName("powder_tennessine")
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:powder_tennessine");
      powder_cerium = new ItemCustomLore()
         .setRarity(EnumRarity.epic)
         .setUnlocalizedName("powder_cerium")
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:powder_cerium");
      powder_dura_steel = new ItemCustomLore()
         .setUnlocalizedName("powder_dura_steel")
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:powder_dura_steel");
      powder_polymer = new ItemCustomLore().setUnlocalizedName("powder_polymer").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:powder_polymer");
      powder_bakelite = new ItemCustomLore().setUnlocalizedName("powder_bakelite").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:powder_bakelite");
      powder_euphemium = new ItemCustomLore()
         .setRarity(EnumRarity.epic)
         .setUnlocalizedName("powder_euphemium")
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:powder_euphemium");
      powder_meteorite = new Item().setUnlocalizedName("powder_meteorite").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:powder_meteorite");
      powder_lanthanium = new ItemCustomLore()
         .setRarity(EnumRarity.epic)
         .setUnlocalizedName("powder_lanthanium")
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:powder_lanthanium");
      powder_actinium = new ItemCustomLore()
         .setRarity(EnumRarity.epic)
         .setUnlocalizedName("powder_actinium")
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:powder_actinium");
      powder_boron = new ItemCustomLore()
         .setRarity(EnumRarity.epic)
         .setUnlocalizedName("powder_boron")
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:powder_boron");
      powder_semtex_mix = new Item().setUnlocalizedName("powder_semtex_mix").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:powder_semtex_mix");
      powder_desh_mix = new Item().setUnlocalizedName("powder_desh_mix").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:powder_desh_mix");
      powder_desh_ready = new Item().setUnlocalizedName("powder_desh_ready").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:powder_desh_ready");
      powder_nitan_mix = new Item().setUnlocalizedName("powder_nitan_mix").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:powder_nitan_mix");
      powder_spark_mix = new Item().setUnlocalizedName("powder_spark_mix").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:powder_spark_mix");
      powder_desh = new Item().setUnlocalizedName("powder_desh").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:powder_desh");
      powder_steel_tiny = new Item().setUnlocalizedName("powder_steel_tiny").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:powder_steel_tiny");
      powder_lithium_tiny = new Item()
         .setUnlocalizedName("powder_lithium_tiny")
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:powder_lithium_tiny");
      powder_neodymium_tiny = new Item()
         .setUnlocalizedName("powder_neodymium_tiny")
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:powder_neodymium_tiny");
      powder_cobalt_tiny = new Item().setUnlocalizedName("powder_cobalt_tiny").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:powder_cobalt_tiny");
      powder_niobium_tiny = new Item()
         .setUnlocalizedName("powder_niobium_tiny")
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:powder_niobium_tiny");
      powder_cerium_tiny = new Item().setUnlocalizedName("powder_cerium_tiny").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:powder_cerium_tiny");
      powder_lanthanium_tiny = new Item()
         .setUnlocalizedName("powder_lanthanium_tiny")
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:powder_lanthanium_tiny");
      powder_actinium_tiny = new Item()
         .setUnlocalizedName("powder_actinium_tiny")
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:powder_actinium_tiny");
      powder_boron_tiny = new Item().setUnlocalizedName("powder_boron_tiny").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:powder_boron_tiny");
      powder_meteorite_tiny = new Item()
         .setUnlocalizedName("powder_meteorite_tiny")
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:powder_meteorite_tiny");
      powder_yellowcake = new Item().setUnlocalizedName("powder_yellowcake").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:powder_yellowcake");
      powder_magic = new Item().setUnlocalizedName("powder_magic").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:powder_magic");
      powder_balefire = new Item().setUnlocalizedName("powder_balefire").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:powder_balefire");
      powder_sawdust = new Item().setUnlocalizedName("powder_sawdust").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:powder_sawdust");
      powder_flux = new Item().setUnlocalizedName("powder_flux").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:powder_flux");
      powder_fertilizer = new ItemFertilizer()
         .setUnlocalizedName("powder_fertilizer")
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:powder_fertilizer");
      powder_coltan_ore = new Item().setUnlocalizedName("powder_coltan_ore").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:powder_coltan_ore");
      powder_coltan = new Item().setUnlocalizedName("powder_coltan").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:powder_coltan");
      powder_tektite = new Item().setUnlocalizedName("powder_tektite").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:powder_tektite");
      powder_paleogenite = new Item().setUnlocalizedName("powder_paleogenite").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:powder_paleogenite");
      powder_paleogenite_tiny = new Item()
         .setUnlocalizedName("powder_paleogenite_tiny")
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:powder_paleogenite_tiny");
      powder_impure_osmiridium = new Item()
         .setUnlocalizedName("powder_impure_osmiridium")
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:powder_impure_osmiridium");
      powder_borax = new Item().setUnlocalizedName("powder_borax").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:powder_borax");
      powder_chlorocalcite = new Item()
         .setUnlocalizedName("powder_chlorocalcite")
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:powder_chlorocalcite");
      powder_molysite = new Item().setUnlocalizedName("powder_molysite").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:powder_molysite");
      fragment_neodymium = new Item().setUnlocalizedName("fragment_neodymium").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:fragment_neodymium");
      fragment_cobalt = new Item().setUnlocalizedName("fragment_cobalt").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:fragment_cobalt");
      fragment_niobium = new Item().setUnlocalizedName("fragment_niobium").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:fragment_niobium");
      fragment_cerium = new Item().setUnlocalizedName("fragment_cerium").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:fragment_cerium");
      fragment_lanthanium = new Item()
         .setUnlocalizedName("fragment_lanthanium")
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:fragment_lanthanium");
      fragment_actinium = new Item().setUnlocalizedName("fragment_actinium").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:fragment_actinium");
      fragment_boron = new Item().setUnlocalizedName("fragment_boron").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:fragment_boron");
      fragment_meteorite = new Item().setUnlocalizedName("fragment_meteorite").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:fragment_meteorite");
      fragment_coltan = new Item().setUnlocalizedName("fragment_coltan").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:fragment_coltan");
      chunk_ore = new ItemEnumMulti(ItemEnums.EnumChunkType.class, true, true).setUnlocalizedName("chunk_ore").setCreativeTab(MainRegistry.partsTab);
      biomass = new Item().setUnlocalizedName("biomass").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:biomass");
      biomass_compressed = new Item().setUnlocalizedName("biomass_compressed").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:biomass_compressed");
      bio_wafer = new ItemLemon(4, 2.0F, false).setUnlocalizedName("bio_wafer").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:bio_wafer");
      plant_item = new ItemEnumMulti(ItemEnums.EnumPlantType.class, true, true)
         .setUnlocalizedName("plant_item")
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:plant_item");
      coil_copper = new Item().setUnlocalizedName("coil_copper").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:coil_copper");
      coil_copper_torus = new Item().setUnlocalizedName("coil_copper_torus").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:coil_copper_torus");
      coil_tungsten = new Item().setUnlocalizedName("coil_tungsten").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:coil_tungsten");
      tank_steel = new Item().setUnlocalizedName("tank_steel").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:tank_steel");
      motor = new Item().setUnlocalizedName("motor").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:motor");
      motor_desh = new Item().setUnlocalizedName("motor_desh").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:motor_desh");
      motor_bismuth = new Item().setUnlocalizedName("motor_bismuth").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:motor_bismuth");
      centrifuge_element = new Item().setUnlocalizedName("centrifuge_element").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:centrifuge_element");
      reactor_core = new Item().setUnlocalizedName("reactor_core").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:reactor_core");
      rtg_unit = new Item().setUnlocalizedName("rtg_unit").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:rtg_unit");
      coil_magnetized_tungsten = new Item()
         .setUnlocalizedName("coil_magnetized_tungsten")
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:coil_magnetized_tungsten");
      coil_gold = new Item().setUnlocalizedName("coil_gold").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:coil_gold");
      coil_gold_torus = new Item().setUnlocalizedName("coil_gold_torus").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:coil_gold_torus");
      chlorine_pinwheel = new ItemInfiniteFluid(Fluids.CHLORINE, 1, 2)
         .setUnlocalizedName("chlorine_pinwheel")
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:chlorine_pinwheel");
      FluidTank.noDualUnload.add(chlorine_pinwheel);
      ring_starmetal = new Item().setUnlocalizedName("ring_starmetal").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:ring_starmetal");
      flywheel_beryllium = new Item().setUnlocalizedName("flywheel_beryllium").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:flywheel_beryllium");
      deuterium_filter = new Item().setUnlocalizedName("deuterium_filter").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:deuterium_filter");
      parts_legendary = new ItemEnumMulti(ItemEnums.EnumLegendaryType.class, false, true)
         .setUnlocalizedName("parts_legendary")
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:parts_legendary");
      gear_large = new ItemGear().setUnlocalizedName("gear_large").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:gear_large");
      sawblade = new Item().setUnlocalizedName("sawblade").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:sawblade");
      shell = new ItemAutogen(MaterialShapes.SHELL)
         .oun("shellntm")
         .setUnlocalizedName("shell")
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:shell");
      pipe = new ItemAutogen(MaterialShapes.PIPE).oun("pipentm").setUnlocalizedName("pipe").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:pipe");
      fins_flat = new Item().setUnlocalizedName("fins_flat").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:fins_flat");
      fins_small_steel = new Item().setUnlocalizedName("fins_small_steel").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:fins_small_steel");
      fins_big_steel = new Item().setUnlocalizedName("fins_big_steel").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:fins_big_steel");
      fins_tri_steel = new Item().setUnlocalizedName("fins_tri_steel").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:fins_tri_steel");
      fins_quad_titanium = new Item().setUnlocalizedName("fins_quad_titanium").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:fins_quad_titanium");
      sphere_steel = new Item().setUnlocalizedName("sphere_steel").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:sphere_steel");
      pedestal_steel = new Item().setUnlocalizedName("pedestal_steel").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:pedestal_steel");
      dysfunctional_reactor = new Item()
         .setUnlocalizedName("dysfunctional_reactor")
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:dysfunctional_reactor");
      blade_titanium = new Item().setUnlocalizedName("blade_titanium").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:blade_titanium");
      turbine_titanium = new Item().setUnlocalizedName("turbine_titanium").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:turbine_titanium");
      blade_tungsten = new Item().setUnlocalizedName("blade_tungsten").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:blade_tungsten");
      turbine_tungsten = new Item().setUnlocalizedName("turbine_tungsten").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:turbine_tungsten");
      ducttape = new Item().setUnlocalizedName("ducttape").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:ducttape");
      catalyst_clay = new Item().setUnlocalizedName("catalyst_clay").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:catalyst_clay");
      warhead_generic_small = new Item()
         .setUnlocalizedName("warhead_generic_small")
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:warhead_generic_small");
      warhead_generic_medium = new Item()
         .setUnlocalizedName("warhead_generic_medium")
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:warhead_generic_medium");
      warhead_generic_large = new Item()
         .setUnlocalizedName("warhead_generic_large")
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:warhead_generic_large");
      warhead_incendiary_small = new Item()
         .setUnlocalizedName("warhead_incendiary_small")
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:warhead_incendiary_small");
      warhead_incendiary_medium = new Item()
         .setUnlocalizedName("warhead_incendiary_medium")
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:warhead_incendiary_medium");
      warhead_incendiary_large = new Item()
         .setUnlocalizedName("warhead_incendiary_large")
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:warhead_incendiary_large");
      warhead_cluster_small = new Item()
         .setUnlocalizedName("warhead_cluster_small")
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:warhead_cluster_small");
      warhead_cluster_medium = new Item()
         .setUnlocalizedName("warhead_cluster_medium")
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:warhead_cluster_medium");
      warhead_cluster_large = new Item()
         .setUnlocalizedName("warhead_cluster_large")
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:warhead_cluster_large");
      warhead_buster_small = new Item()
         .setUnlocalizedName("warhead_buster_small")
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:warhead_buster_small");
      warhead_buster_medium = new Item()
         .setUnlocalizedName("warhead_buster_medium")
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:warhead_buster_medium");
      warhead_buster_large = new Item()
         .setUnlocalizedName("warhead_buster_large")
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:warhead_buster_large");
      warhead_nuclear = new Item().setUnlocalizedName("warhead_nuclear").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:warhead_nuclear");
      warhead_mirv = new Item().setUnlocalizedName("warhead_mirv").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:warhead_mirv");
      warhead_volcano = new Item().setUnlocalizedName("warhead_volcano").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:warhead_volcano");
      fuel_tank_small = new Item().setUnlocalizedName("fuel_tank_small").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:fuel_tank_small");
      fuel_tank_medium = new Item().setUnlocalizedName("fuel_tank_medium").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:fuel_tank_medium");
      fuel_tank_large = new Item().setUnlocalizedName("fuel_tank_large").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:fuel_tank_large");
      thruster_small = new Item().setUnlocalizedName("thruster_small").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:thruster_small");
      thruster_medium = new Item().setUnlocalizedName("thruster_medium").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:thruster_medium");
      thruster_large = new Item().setUnlocalizedName("thruster_large").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:thruster_large");
      seg_10 = new Item().setUnlocalizedName("seg_10").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:seg_10");
      seg_15 = new Item().setUnlocalizedName("seg_15").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:seg_15");
      seg_20 = new Item().setUnlocalizedName("seg_20").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:seg_20");
      combine_scrap = new Item().setUnlocalizedName("combine_scrap").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:combine_scrap");
      shimmer_head = new Item().setUnlocalizedName("shimmer_head").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:shimmer_head_original");
      shimmer_axe_head = new Item().setUnlocalizedName("shimmer_axe_head").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:shimmer_axe_head");
      shimmer_handle = new Item().setUnlocalizedName("shimmer_handle").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:shimmer_handle");
      entanglement_kit = new ItemCustomLore()
         .setUnlocalizedName("entanglement_kit")
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:entanglement_kit");
      circuit = new ItemCircuit().setUnlocalizedName("circuit").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:circuit");
      drive = new ItemDrive().setUnlocalizedName("drive").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:drive");
      crt_display = new Item().setUnlocalizedName("crt_display").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:crt_display");
      circuit_star_piece = (ItemEnumMulti)new ItemEnumMulti(ItemPlasticScrap.ScrapType.class, true, true)
         .setUnlocalizedName("circuit_star_piece")
         .setCreativeTab(null);
      circuit_star_component = (ItemEnumMulti)new ItemCircuitStarComponent().setUnlocalizedName("circuit_star_component").setCreativeTab(null);
      circuit_star = new ItemCustomLore()
         .setRarity(EnumRarity.uncommon)
         .setUnlocalizedName("circuit_star")
         .setCreativeTab(null)
         .setTextureName("hbm:circuit_star");
      assembly_nuke = new Item().setUnlocalizedName("assembly_nuke").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:assembly_nuke");
      casing = new ItemEnumMulti(ItemEnums.EnumCasingType.class, true, true)
         .setUnlocalizedName("casing")
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:casing");
      wiring_red_copper = new ItemWiring()
         .setUnlocalizedName("wiring_red_copper")
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:wiring_red_copper");
      wrench = new ItemWrench(MainRegistry.tMatSteel).setUnlocalizedName("wrench").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:wrench");
      pellet_rtg_depleted = new ItemRTGPelletDepleted()
         .setContainerItem(plate_iron)
         .setUnlocalizedName("pellet_rtg_depleted")
         .setCreativeTab(MainRegistry.controlTab);
      pellet_rtg_radium = new ItemRTGPellet(3)
         .setDecays(ItemRTGPelletDepleted.DepletedRTGMaterial.LEAD, (long)(RTGUtil.getLifespan(16.0F, HalfLifeType.LONG, false) * 1.5))
         .setUnlocalizedName("pellet_rtg_radium")
         .setCreativeTab(MainRegistry.controlTab)
         .setMaxStackSize(1)
         .setTextureName("hbm:pellet_rtg_radium");
      pellet_rtg_weak = new ItemRTGPellet(5)
         .setDecays(ItemRTGPelletDepleted.DepletedRTGMaterial.LEAD, (long)(RTGUtil.getLifespan(1.0F, HalfLifeType.LONG, false) * 1.5))
         .setUnlocalizedName("pellet_rtg_weak")
         .setCreativeTab(MainRegistry.controlTab)
         .setMaxStackSize(1)
         .setTextureName("hbm:pellet_rtg_weak");
      pellet_rtg = new ItemRTGPellet(10)
         .setDecays(ItemRTGPelletDepleted.DepletedRTGMaterial.LEAD, (long)(RTGUtil.getLifespan(87.7F, HalfLifeType.MEDIUM, false) * 1.5))
         .setUnlocalizedName("pellet_rtg")
         .setCreativeTab(MainRegistry.controlTab)
         .setMaxStackSize(1)
         .setTextureName("hbm:pellet_rtg");
      pellet_rtg_strontium = new ItemRTGPellet(15)
         .setDecays(ItemRTGPelletDepleted.DepletedRTGMaterial.ZIRCONIUM, (long)(RTGUtil.getLifespan(29.0F, HalfLifeType.MEDIUM, false) * 1.5))
         .setUnlocalizedName("pellet_rtg_strontium")
         .setCreativeTab(MainRegistry.controlTab)
         .setTextureName("hbm:pellet_rtg_strontium");
      pellet_rtg_cobalt = new ItemRTGPellet(15)
         .setDecays(ItemRTGPelletDepleted.DepletedRTGMaterial.NICKEL, (long)(RTGUtil.getLifespan(5.3F, HalfLifeType.MEDIUM, false) * 1.5))
         .setUnlocalizedName("pellet_rtg_cobalt")
         .setCreativeTab(MainRegistry.controlTab)
         .setTextureName("hbm:pellet_rtg_cobalt");
      pellet_rtg_actinium = new ItemRTGPellet(20)
         .setDecays(ItemRTGPelletDepleted.DepletedRTGMaterial.LEAD, (long)(RTGUtil.getLifespan(21.8F, HalfLifeType.MEDIUM, false) * 1.5))
         .setUnlocalizedName("pellet_rtg_actinium")
         .setCreativeTab(MainRegistry.controlTab)
         .setTextureName("hbm:pellet_rtg_actinium");
      pellet_rtg_americium = new ItemRTGPellet(20)
         .setDecays(ItemRTGPelletDepleted.DepletedRTGMaterial.NEPTUNIUM, (long)(RTGUtil.getLifespan(4.7F, HalfLifeType.LONG, false) * 1.5))
         .setUnlocalizedName("pellet_rtg_americium")
         .setCreativeTab(MainRegistry.controlTab)
         .setMaxStackSize(1)
         .setTextureName("hbm:pellet_rtg_americium");
      pellet_rtg_polonium = new ItemRTGPellet(50)
         .setDecays(ItemRTGPelletDepleted.DepletedRTGMaterial.LEAD, (long)(RTGUtil.getLifespan(138.0F, HalfLifeType.SHORT, false) * 1.5))
         .setUnlocalizedName("pellet_rtg_polonium")
         .setCreativeTab(MainRegistry.controlTab)
         .setMaxStackSize(1)
         .setTextureName("hbm:pellet_rtg_polonium");
      pellet_rtg_gold = new ItemRTGPellet(VersatileConfig.rtgDecay() ? 200 : 100)
         .setDecays(ItemRTGPelletDepleted.DepletedRTGMaterial.MERCURY, (long)(RTGUtil.getLifespan(2.7F, HalfLifeType.SHORT, false) * 1.5))
         .setUnlocalizedName("pellet_rtg_gold")
         .setCreativeTab(MainRegistry.controlTab)
         .setMaxStackSize(1)
         .setTextureName("hbm:pellet_rtg_gold");
      pellet_rtg_lead = new ItemRTGPellet(VersatileConfig.rtgDecay() ? 600 : 200)
         .setDecays(ItemRTGPelletDepleted.DepletedRTGMaterial.BISMUTH, (long)(RTGUtil.getLifespan(0.3F, HalfLifeType.SHORT, false) * 1.5))
         .setUnlocalizedName("pellet_rtg_lead")
         .setCreativeTab(MainRegistry.controlTab)
         .setTextureName("hbm:pellet_rtg_lead");
      piston_selenium = new Item().setUnlocalizedName("piston_selenium").setCreativeTab(MainRegistry.controlTab).setTextureName("hbm:piston_selenium");
      piston_set = new ItemPistons().setUnlocalizedName("piston_set").setCreativeTab(MainRegistry.controlTab).setMaxStackSize(1);
      drillbit = new ItemDrillbit().setUnlocalizedName("drillbit").setCreativeTab(MainRegistry.controlTab).setMaxStackSize(1);
      rune_blank = new ItemCustomLore()
         .setEffect()
         .setUnlocalizedName("rune_blank")
         .setCreativeTab(MainRegistry.partsTab)
         .setMaxStackSize(1)
         .setTextureName("hbm:rune_blank");
      rune_isa = new ItemCustomLore()
         .setEffect()
         .setUnlocalizedName("rune_isa")
         .setCreativeTab(MainRegistry.partsTab)
         .setMaxStackSize(1)
         .setTextureName("hbm:rune_isa");
      rune_dagaz = new ItemCustomLore()
         .setEffect()
         .setUnlocalizedName("rune_dagaz")
         .setCreativeTab(MainRegistry.partsTab)
         .setMaxStackSize(1)
         .setTextureName("hbm:rune_dagaz");
      rune_hagalaz = new ItemCustomLore()
         .setEffect()
         .setUnlocalizedName("rune_hagalaz")
         .setCreativeTab(MainRegistry.partsTab)
         .setMaxStackSize(1)
         .setTextureName("hbm:rune_hagalaz");
      rune_jera = new ItemCustomLore()
         .setEffect()
         .setUnlocalizedName("rune_jera")
         .setCreativeTab(MainRegistry.partsTab)
         .setMaxStackSize(1)
         .setTextureName("hbm:rune_jera");
      rune_thurisaz = new ItemCustomLore()
         .setEffect()
         .setUnlocalizedName("rune_thurisaz")
         .setCreativeTab(MainRegistry.partsTab)
         .setMaxStackSize(1)
         .setTextureName("hbm:rune_thurisaz");
      ams_catalyst_blank = new Item()
         .setUnlocalizedName("ams_catalyst_blank")
         .setCreativeTab(MainRegistry.controlTab)
         .setMaxStackSize(1)
         .setTextureName("hbm:ams_catalyst_blank");
      ams_catalyst_aluminium = new ItemCatalyst(13421772, 1000000L, 1.15F, 0.85F, 1.15F)
         .setUnlocalizedName("ams_catalyst_aluminium")
         .setCreativeTab(MainRegistry.controlTab)
         .setMaxStackSize(1)
         .setTextureName("hbm:ams_catalyst_aluminium");
      ams_catalyst_beryllium = new ItemCatalyst(9934731, 0L, 1.25F, 0.95F, 1.05F)
         .setUnlocalizedName("ams_catalyst_beryllium")
         .setCreativeTab(MainRegistry.controlTab)
         .setMaxStackSize(1)
         .setTextureName("hbm:ams_catalyst_beryllium");
      ams_catalyst_caesium = new ItemCatalyst(6553855, 2500000L, 1.0F, 0.85F, 1.15F)
         .setUnlocalizedName("ams_catalyst_caesium")
         .setCreativeTab(MainRegistry.controlTab)
         .setMaxStackSize(1)
         .setTextureName("hbm:ams_catalyst_caesium");
      ams_catalyst_cerium = new ItemCatalyst(1916927, 1000000L, 1.15F, 1.15F, 0.85F)
         .setUnlocalizedName("ams_catalyst_cerium")
         .setCreativeTab(MainRegistry.controlTab)
         .setMaxStackSize(1)
         .setTextureName("hbm:ams_catalyst_cerium");
      ams_catalyst_cobalt = new ItemCatalyst(7904190, 0L, 1.25F, 1.05F, 0.95F)
         .setUnlocalizedName("ams_catalyst_cobalt")
         .setCreativeTab(MainRegistry.controlTab)
         .setMaxStackSize(1)
         .setTextureName("hbm:ams_catalyst_cobalt");
      ams_catalyst_copper = new ItemCatalyst(11197993, 0L, 1.25F, 1.0F, 1.0F)
         .setUnlocalizedName("ams_catalyst_copper")
         .setCreativeTab(MainRegistry.controlTab)
         .setMaxStackSize(1)
         .setTextureName("hbm:ams_catalyst_copper");
      ams_catalyst_dineutronium = new ItemCatalyst(3358839, 2500000L, 1.0F, 1.15F, 0.85F)
         .setUnlocalizedName("ams_catalyst_dineutronium")
         .setCreativeTab(MainRegistry.controlTab)
         .setMaxStackSize(1)
         .setTextureName("hbm:ams_catalyst_dineutronium");
      ams_catalyst_euphemium = new ItemCatalyst(16751826, 2500000L, 1.0F, 1.0F, 1.0F)
         .setUnlocalizedName("ams_catalyst_euphemium")
         .setCreativeTab(MainRegistry.controlTab)
         .setMaxStackSize(1)
         .setTextureName("hbm:ams_catalyst_euphemium");
      ams_catalyst_iron = new ItemCatalyst(16743970, 1000000L, 1.15F, 0.95F, 1.05F)
         .setUnlocalizedName("ams_catalyst_iron")
         .setCreativeTab(MainRegistry.controlTab)
         .setMaxStackSize(1)
         .setTextureName("hbm:ams_catalyst_iron");
      ams_catalyst_lithium = new ItemCatalyst(16721703, 0L, 1.25F, 0.85F, 1.15F)
         .setUnlocalizedName("ams_catalyst_lithium")
         .setCreativeTab(MainRegistry.controlTab)
         .setMaxStackSize(1)
         .setTextureName("hbm:ams_catalyst_lithium");
      ams_catalyst_niobium = new ItemCatalyst(3928502, 1000000L, 1.15F, 1.05F, 0.95F)
         .setUnlocalizedName("ams_catalyst_niobium")
         .setCreativeTab(MainRegistry.controlTab)
         .setMaxStackSize(1)
         .setTextureName("hbm:ams_catalyst_niobium");
      ams_catalyst_schrabidium = new ItemCatalyst(3342335, 2500000L, 1.0F, 1.05F, 0.95F)
         .setUnlocalizedName("ams_catalyst_schrabidium")
         .setCreativeTab(MainRegistry.controlTab)
         .setMaxStackSize(1)
         .setTextureName("hbm:ams_catalyst_schrabidium");
      ams_catalyst_strontium = new ItemCatalyst(14486837, 1000000L, 1.15F, 1.0F, 1.0F)
         .setUnlocalizedName("ams_catalyst_strontium")
         .setCreativeTab(MainRegistry.controlTab)
         .setMaxStackSize(1)
         .setTextureName("hbm:ams_catalyst_strontium");
      ams_catalyst_thorium = new ItemCatalyst(6634274, 2500000L, 1.0F, 0.95F, 1.05F)
         .setUnlocalizedName("ams_catalyst_thorium")
         .setCreativeTab(MainRegistry.controlTab)
         .setMaxStackSize(1)
         .setTextureName("hbm:ams_catalyst_thorium");
      ams_catalyst_tungsten = new ItemCatalyst(16121672, 0L, 1.25F, 1.15F, 0.85F)
         .setUnlocalizedName("ams_catalyst_tungsten")
         .setCreativeTab(MainRegistry.controlTab)
         .setMaxStackSize(1)
         .setTextureName("hbm:ams_catalyst_tungsten");
      cell_empty = new Item().setUnlocalizedName("cell_empty").setCreativeTab(MainRegistry.controlTab).setTextureName("hbm:cell_empty");
      cell_uf6 = new Item().setUnlocalizedName("cell_uf6").setCreativeTab(MainRegistry.controlTab).setContainerItem(cell_empty).setTextureName("hbm:cell_uf6");
      cell_puf6 = new Item()
         .setUnlocalizedName("cell_puf6")
         .setCreativeTab(MainRegistry.controlTab)
         .setContainerItem(cell_empty)
         .setTextureName("hbm:cell_puf6");
      cell_antimatter = new ItemDrop()
         .setUnlocalizedName("cell_antimatter")
         .setCreativeTab(MainRegistry.controlTab)
         .setContainerItem(cell_empty)
         .setTextureName("hbm:cell_antimatter");
      cell_deuterium = new Item()
         .setUnlocalizedName("cell_deuterium")
         .setCreativeTab(MainRegistry.controlTab)
         .setContainerItem(cell_empty)
         .setTextureName("hbm:cell_deuterium");
      cell_tritium = new Item()
         .setUnlocalizedName("cell_tritium")
         .setCreativeTab(MainRegistry.controlTab)
         .setContainerItem(cell_empty)
         .setTextureName("hbm:cell_tritium");
      cell_sas3 = new ItemCustomLore()
         .setRarity(EnumRarity.rare)
         .setUnlocalizedName("cell_sas3")
         .setCreativeTab(MainRegistry.controlTab)
         .setContainerItem(cell_empty)
         .setTextureName("hbm:cell_sas3");
      cell_anti_schrabidium = new ItemDrop()
         .setUnlocalizedName("cell_anti_schrabidium")
         .setCreativeTab(MainRegistry.controlTab)
         .setContainerItem(cell_empty)
         .setTextureName("hbm:cell_anti_schrabidium");
      cell_balefire = new Item()
         .setUnlocalizedName("cell_balefire")
         .setCreativeTab(MainRegistry.controlTab)
         .setContainerItem(cell_empty)
         .setTextureName("hbm:cell_balefire");
      demon_core_open = new ItemDemonCore().setUnlocalizedName("demon_core_open").setCreativeTab(MainRegistry.nukeTab).setTextureName("hbm:demon_core_open");
      demon_core_closed = new Item().setUnlocalizedName("demon_core_closed").setCreativeTab(MainRegistry.nukeTab).setTextureName("hbm:demon_core_closed");
      pa_coil = new ItemPACoil().setUnlocalizedName("pa_coil").setCreativeTab(MainRegistry.controlTab).setTextureName("hbm:pa_coil");
      particle_empty = new Item().setUnlocalizedName("particle_empty").setCreativeTab(MainRegistry.controlTab).setTextureName("hbm:particle_empty");
      particle_hydrogen = new Item()
         .setUnlocalizedName("particle_hydrogen")
         .setCreativeTab(MainRegistry.controlTab)
         .setContainerItem(particle_empty)
         .setTextureName("hbm:particle_hydrogen");
      particle_copper = new Item()
         .setUnlocalizedName("particle_copper")
         .setCreativeTab(MainRegistry.controlTab)
         .setContainerItem(particle_empty)
         .setTextureName("hbm:particle_copper");
      particle_lead = new Item()
         .setUnlocalizedName("particle_lead")
         .setCreativeTab(MainRegistry.controlTab)
         .setContainerItem(particle_empty)
         .setTextureName("hbm:particle_lead");
      particle_amat = new Item()
         .setUnlocalizedName("particle_amat")
         .setCreativeTab(MainRegistry.controlTab)
         .setContainerItem(particle_empty)
         .setTextureName("hbm:particle_amat");
      particle_aschrab = new Item()
         .setUnlocalizedName("particle_aschrab")
         .setCreativeTab(MainRegistry.controlTab)
         .setContainerItem(particle_empty)
         .setTextureName("hbm:particle_aschrab");
      particle_higgs = new Item()
         .setUnlocalizedName("particle_higgs")
         .setCreativeTab(MainRegistry.controlTab)
         .setContainerItem(particle_empty)
         .setTextureName("hbm:particle_higgs");
      particle_muon = new Item()
         .setUnlocalizedName("particle_muon")
         .setCreativeTab(MainRegistry.controlTab)
         .setContainerItem(particle_empty)
         .setTextureName("hbm:particle_muon");
      particle_tachyon = new Item()
         .setUnlocalizedName("particle_tachyon")
         .setCreativeTab(MainRegistry.controlTab)
         .setContainerItem(particle_empty)
         .setTextureName("hbm:particle_tachyon");
      particle_strange = new Item()
         .setUnlocalizedName("particle_strange")
         .setCreativeTab(MainRegistry.controlTab)
         .setContainerItem(particle_empty)
         .setTextureName("hbm:particle_strange");
      particle_dark = new Item()
         .setUnlocalizedName("particle_dark")
         .setCreativeTab(MainRegistry.controlTab)
         .setContainerItem(particle_empty)
         .setTextureName("hbm:particle_dark");
      particle_sparkticle = new Item()
         .setUnlocalizedName("particle_sparkticle")
         .setCreativeTab(MainRegistry.controlTab)
         .setContainerItem(particle_empty)
         .setTextureName("hbm:particle_sparkticle");
      particle_digamma = new ItemDigamma(60)
         .setUnlocalizedName("particle_digamma")
         .setCreativeTab(MainRegistry.controlTab)
         .setContainerItem(particle_empty)
         .setTextureName("hbm:particle_digamma");
      particle_lutece = new Item()
         .setUnlocalizedName("particle_lutece")
         .setCreativeTab(MainRegistry.controlTab)
         .setContainerItem(particle_empty)
         .setTextureName("hbm:particle_lutece");
      singularity = new ItemDrop()
         .setUnlocalizedName("singularity")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.controlTab)
         .setContainerItem(nuclear_waste)
         .setTextureName("hbm:singularity");
      singularity_counter_resonant = new ItemDrop()
         .setUnlocalizedName("singularity_counter_resonant")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.controlTab)
         .setContainerItem(nuclear_waste)
         .setTextureName("hbm:singularity_alt");
      singularity_super_heated = new ItemDrop()
         .setUnlocalizedName("singularity_super_heated")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.controlTab)
         .setContainerItem(nuclear_waste)
         .setTextureName("hbm:singularity_5");
      black_hole = new ItemDrop()
         .setUnlocalizedName("black_hole")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.controlTab)
         .setContainerItem(nuclear_waste)
         .setTextureName("hbm:singularity_4");
      singularity_spark = new ItemDrop()
         .setUnlocalizedName("singularity_spark")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.controlTab)
         .setContainerItem(nuclear_waste)
         .setTextureName("hbm:singularity_spark_alt");
      pellet_antimatter = new ItemDrop()
         .setUnlocalizedName("pellet_antimatter")
         .setCreativeTab(MainRegistry.controlTab)
         .setContainerItem(cell_empty)
         .setTextureName("hbm:pellet_antimatter");
      crystal_xen = new ItemDrop()
         .setUnlocalizedName("crystal_xen")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.controlTab)
         .setTextureName("hbm:crystal_xen");
      stamp_stone_flat = new ItemStamp(32, ItemStamp.StampType.FLAT)
         .setUnlocalizedName("stamp_stone_flat")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.controlTab)
         .setTextureName("hbm:stamp_stone_flat");
      stamp_stone_plate = new ItemStamp(32, ItemStamp.StampType.PLATE)
         .setUnlocalizedName("stamp_stone_plate")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.controlTab)
         .setTextureName("hbm:stamp_stone_plate");
      stamp_stone_wire = new ItemStamp(32, ItemStamp.StampType.WIRE)
         .setUnlocalizedName("stamp_stone_wire")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.controlTab)
         .setTextureName("hbm:stamp_stone_wire");
      stamp_stone_circuit = new ItemStamp(32, ItemStamp.StampType.CIRCUIT)
         .setUnlocalizedName("stamp_stone_circuit")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.controlTab)
         .setTextureName("hbm:stamp_stone_circuit");
      stamp_iron_flat = new ItemStamp(64, ItemStamp.StampType.FLAT)
         .setUnlocalizedName("stamp_iron_flat")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.controlTab)
         .setTextureName("hbm:stamp_iron_flat");
      stamp_iron_plate = new ItemStamp(64, ItemStamp.StampType.PLATE)
         .setUnlocalizedName("stamp_iron_plate")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.controlTab)
         .setTextureName("hbm:stamp_iron_plate");
      stamp_iron_wire = new ItemStamp(64, ItemStamp.StampType.WIRE)
         .setUnlocalizedName("stamp_iron_wire")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.controlTab)
         .setTextureName("hbm:stamp_iron_wire");
      stamp_iron_circuit = new ItemStamp(64, ItemStamp.StampType.CIRCUIT)
         .setUnlocalizedName("stamp_iron_circuit")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.controlTab)
         .setTextureName("hbm:stamp_iron_circuit");
      stamp_steel_flat = new ItemStamp(192, ItemStamp.StampType.FLAT)
         .setUnlocalizedName("stamp_steel_flat")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.controlTab)
         .setTextureName("hbm:stamp_steel_flat");
      stamp_steel_plate = new ItemStamp(192, ItemStamp.StampType.PLATE)
         .setUnlocalizedName("stamp_steel_plate")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.controlTab)
         .setTextureName("hbm:stamp_steel_plate");
      stamp_steel_wire = new ItemStamp(192, ItemStamp.StampType.WIRE)
         .setUnlocalizedName("stamp_steel_wire")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.controlTab)
         .setTextureName("hbm:stamp_steel_wire");
      stamp_steel_circuit = new ItemStamp(192, ItemStamp.StampType.CIRCUIT)
         .setUnlocalizedName("stamp_steel_circuit")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.controlTab)
         .setTextureName("hbm:stamp_steel_circuit");
      stamp_titanium_flat = new ItemStamp(256, ItemStamp.StampType.FLAT)
         .setUnlocalizedName("stamp_titanium_flat")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.controlTab)
         .setTextureName("hbm:stamp_titanium_flat");
      stamp_titanium_plate = new ItemStamp(256, ItemStamp.StampType.PLATE)
         .setUnlocalizedName("stamp_titanium_plate")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.controlTab)
         .setTextureName("hbm:stamp_titanium_plate");
      stamp_titanium_wire = new ItemStamp(256, ItemStamp.StampType.WIRE)
         .setUnlocalizedName("stamp_titanium_wire")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.controlTab)
         .setTextureName("hbm:stamp_titanium_wire");
      stamp_titanium_circuit = new ItemStamp(256, ItemStamp.StampType.CIRCUIT)
         .setUnlocalizedName("stamp_titanium_circuit")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.controlTab)
         .setTextureName("hbm:stamp_titanium_circuit");
      stamp_obsidian_flat = new ItemStamp(512, ItemStamp.StampType.FLAT)
         .setUnlocalizedName("stamp_obsidian_flat")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.controlTab)
         .setTextureName("hbm:stamp_obsidian_flat");
      stamp_obsidian_plate = new ItemStamp(512, ItemStamp.StampType.PLATE)
         .setUnlocalizedName("stamp_obsidian_plate")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.controlTab)
         .setTextureName("hbm:stamp_obsidian_plate");
      stamp_obsidian_wire = new ItemStamp(512, ItemStamp.StampType.WIRE)
         .setUnlocalizedName("stamp_obsidian_wire")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.controlTab)
         .setTextureName("hbm:stamp_obsidian_wire");
      stamp_obsidian_circuit = new ItemStamp(512, ItemStamp.StampType.CIRCUIT)
         .setUnlocalizedName("stamp_obsidian_circuit")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.controlTab)
         .setTextureName("hbm:stamp_obsidian_circuit");
      stamp_desh_flat = new ItemStamp(0, ItemStamp.StampType.FLAT)
         .setUnlocalizedName("stamp_desh_flat")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.controlTab)
         .setTextureName("hbm:stamp_desh_flat");
      stamp_desh_plate = new ItemStamp(0, ItemStamp.StampType.PLATE)
         .setUnlocalizedName("stamp_desh_plate")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.controlTab)
         .setTextureName("hbm:stamp_desh_plate");
      stamp_desh_wire = new ItemStamp(0, ItemStamp.StampType.WIRE)
         .setUnlocalizedName("stamp_desh_wire")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.controlTab)
         .setTextureName("hbm:stamp_desh_wire");
      stamp_desh_circuit = new ItemStamp(0, ItemStamp.StampType.CIRCUIT)
         .setUnlocalizedName("stamp_desh_circuit")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.controlTab)
         .setTextureName("hbm:stamp_desh_circuit");
      stamp_357 = new ItemStamp(1000, ItemStamp.StampType.C357)
         .setUnlocalizedName("stamp_357")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.controlTab)
         .setTextureName("hbm:stamp_357");
      stamp_44 = new ItemStamp(1000, ItemStamp.StampType.C44)
         .setUnlocalizedName("stamp_44")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.controlTab)
         .setTextureName("hbm:stamp_44");
      stamp_9 = new ItemStamp(1000, ItemStamp.StampType.C9)
         .setUnlocalizedName("stamp_9")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.controlTab)
         .setTextureName("hbm:stamp_9");
      stamp_50 = new ItemStamp(1000, ItemStamp.StampType.C50)
         .setUnlocalizedName("stamp_50")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.controlTab)
         .setTextureName("hbm:stamp_50");
      stamp_book = new ItemStampBook().setUnlocalizedName("stamp_book").setMaxStackSize(1).setCreativeTab(null).setTextureName("hbm:stamp_book");
      stamp_desh_357 = new ItemStamp(0, ItemStamp.StampType.C357)
         .setUnlocalizedName("stamp_desh_357")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.controlTab)
         .setTextureName("hbm:stamp_357_desh");
      stamp_desh_44 = new ItemStamp(0, ItemStamp.StampType.C44)
         .setUnlocalizedName("stamp_desh_44")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.controlTab)
         .setTextureName("hbm:stamp_44_desh");
      stamp_desh_9 = new ItemStamp(0, ItemStamp.StampType.C9)
         .setUnlocalizedName("stamp_desh_9")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.controlTab)
         .setTextureName("hbm:stamp_9_desh");
      stamp_desh_50 = new ItemStamp(0, ItemStamp.StampType.C50)
         .setUnlocalizedName("stamp_desh_50")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.controlTab)
         .setTextureName("hbm:stamp_50_desh");
      blades_steel = new ItemBlades(400)
         .setUnlocalizedName("blades_steel")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.controlTab)
         .setTextureName("hbm:blades_steel");
      blades_titanium = new ItemBlades(500)
         .setUnlocalizedName("blades_titanium")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.controlTab)
         .setTextureName("hbm:blades_titanium");
      blades_desh = new ItemBlades(0)
         .setUnlocalizedName("blades_desh")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.controlTab)
         .setTextureName("hbm:blades_desh");
      mold_base = new Item().setUnlocalizedName("mold_base").setCreativeTab(MainRegistry.controlTab).setTextureName("hbm:mold_base");
      mold = new ItemMold().setUnlocalizedName("mold").setCreativeTab(MainRegistry.controlTab);
      scraps = new ItemScraps()
         .aot(Mats.MAT_BISMUTH, "scraps_bismuth")
         .setUnlocalizedName("scraps")
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:scraps");
      ingot_raw = new ItemAutogen(MaterialShapes.INGOT).setUnlocalizedName("ingot_raw").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:ingot_raw");
      nugget_raw = new ItemAutogen(MaterialShapes.NUGGET)
         .setUnlocalizedName("nugget_raw")
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:nugget_raw");
      plate_cast = new ItemAutogen(MaterialShapes.CASTPLATE)
         .aot(Mats.MAT_BISMUTH, "plate_cast_bismuth")
         .setUnlocalizedName("plate_cast")
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:plate_cast");
      plate_welded = new ItemAutogen(MaterialShapes.WELDEDPLATE)
         .setUnlocalizedName("plate_welded")
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:plate_welded");
      wire_fine = new ItemAutogen(MaterialShapes.WIRE)
         .aot(Mats.MAT_ALUMINIUM, "wire_aluminium")
         .aot(Mats.MAT_COPPER, "wire_copper")
         .aot(Mats.MAT_MINGRADE, "wire_red_copper")
         .aot(Mats.MAT_GOLD, "wire_gold")
         .aot(Mats.MAT_TUNGSTEN, "wire_tungsten")
         .aot(Mats.MAT_CARBON, "wire_carbon")
         .aot(Mats.MAT_SCHRABIDIUM, "wire_schrabidium")
         .aot(Mats.MAT_MAGTUNG, "wire_magnetized_tungsten")
         .setUnlocalizedName("wire_fine")
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:wire_fine");
      wire_dense = new ItemAutogen(MaterialShapes.DENSEWIRE)
         .setUnlocalizedName("wire_dense")
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:wire_dense");
      part_barrel_light = new ItemAutogen(MaterialShapes.LIGHTBARREL)
         .setUnlocalizedName("part_barrel_light")
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:part_barrel_light");
      part_barrel_heavy = new ItemAutogen(MaterialShapes.HEAVYBARREL)
         .setUnlocalizedName("part_barrel_heavy")
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:part_barrel_heavy");
      part_receiver_light = new ItemAutogen(MaterialShapes.LIGHTRECEIVER)
         .setUnlocalizedName("part_receiver_light")
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:part_receiver_light");
      part_receiver_heavy = new ItemAutogen(MaterialShapes.HEAVYRECEIVER)
         .setUnlocalizedName("part_receiver_heavy")
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:part_receiver_heavy");
      part_mechanism = new ItemAutogen(MaterialShapes.MECHANISM)
         .setUnlocalizedName("part_mechanism")
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:part_mechanism");
      part_stock = new ItemAutogen(MaterialShapes.STOCK)
         .setUnlocalizedName("part_stock")
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:part_stock");
      part_grip = new ItemAutogen(MaterialShapes.GRIP).setUnlocalizedName("part_grip").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:part_grip");

      for (MaterialShapes customShape : MaterialShapes.customShapes) {
         MaterialShapes.customShapesItem
            .add(
               new ItemAutogen(customShape)
                  .setUnlocalizedName(customShape.name())
                  .setCreativeTab(MainRegistry.partsTab)
                  .setTextureName("hbm:" + customShape.name())
            );
      }

      part_lithium = new Item().setUnlocalizedName("part_lithium").setCreativeTab(MainRegistry.controlTab).setTextureName("hbm:part_lithium");
      part_beryllium = new Item().setUnlocalizedName("part_beryllium").setCreativeTab(MainRegistry.controlTab).setTextureName("hbm:part_beryllium");
      part_carbon = new Item().setUnlocalizedName("part_carbon").setCreativeTab(MainRegistry.controlTab).setTextureName("hbm:part_carbon");
      part_copper = new Item().setUnlocalizedName("part_copper").setCreativeTab(MainRegistry.controlTab).setTextureName("hbm:part_copper");
      part_plutonium = new Item().setUnlocalizedName("part_plutonium").setCreativeTab(MainRegistry.controlTab).setTextureName("hbm:part_plutonium");
      laser_crystal_co2 = new ItemFELCrystal(ItemFELCrystal.EnumWavelengths.IR)
         .setUnlocalizedName("laser_crystal_co2")
         .setCreativeTab(MainRegistry.controlTab)
         .setTextureName("hbm:laser_crystal_co2");
      laser_crystal_bismuth = new ItemFELCrystal(ItemFELCrystal.EnumWavelengths.VISIBLE)
         .setUnlocalizedName("laser_crystal_bismuth")
         .setCreativeTab(MainRegistry.controlTab)
         .setTextureName("hbm:laser_crystal_bismuth");
      laser_crystal_cmb = new ItemFELCrystal(ItemFELCrystal.EnumWavelengths.UV)
         .setUnlocalizedName("laser_crystal_cmb")
         .setCreativeTab(MainRegistry.controlTab)
         .setTextureName("hbm:laser_crystal_cmb");
      laser_crystal_dnt = new ItemFELCrystal(ItemFELCrystal.EnumWavelengths.GAMMA)
         .setUnlocalizedName("laser_crystal_dnt")
         .setCreativeTab(MainRegistry.controlTab)
         .setTextureName("hbm:laser_crystal_dnt");
      laser_crystal_digamma = new ItemFELCrystal(ItemFELCrystal.EnumWavelengths.DRX)
         .setUnlocalizedName("laser_crystal_digamma")
         .setCreativeTab(MainRegistry.controlTab)
         .setTextureName("hbm:laser_crystal_digamma");
      thermo_element = new Item().setUnlocalizedName("thermo_element").setCreativeTab(MainRegistry.controlTab).setTextureName("hbm:thermo_element");
      catalytic_converter = new Item()
         .setUnlocalizedName("catalytic_converter")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.controlTab)
         .setTextureName("hbm:catalytic_converter");
      fuel_additive = new ItemEnumMulti(ItemEnums.EnumFuelAdditive.class, true, true)
         .setUnlocalizedName("fuel_additive")
         .setCreativeTab(MainRegistry.controlTab)
         .setTextureName("hbm:fuel_additive");
      canister_empty = new ItemCustomLore().setUnlocalizedName("canister_empty").setCreativeTab(MainRegistry.controlTab).setTextureName("hbm:canister_empty");
      canister_full = new ItemCanister()
         .setUnlocalizedName("canister_full")
         .setCreativeTab(MainRegistry.controlTab)
         .setContainerItem(canister_empty)
         .setTextureName("hbm:canister_empty");
      canister_napalm = new ItemCustomLore()
         .setUnlocalizedName("canister_napalm")
         .setCreativeTab(MainRegistry.controlTab)
         .setContainerItem(canister_empty)
         .setTextureName("hbm:canister_napalm");
      gas_empty = new Item().setUnlocalizedName("gas_empty").setCreativeTab(MainRegistry.controlTab).setTextureName("hbm:gas_empty");
      gas_full = new ItemGasTank()
         .setUnlocalizedName("gas_full")
         .setCreativeTab(MainRegistry.controlTab)
         .setContainerItem(gas_empty)
         .setTextureName("hbm:gas_empty");
      ItemSimpleConsumable.init();
      syringe_empty = new Item().setUnlocalizedName("syringe_empty").setFull3D().setCreativeTab(MainRegistry.consumableTab).setTextureName("hbm:syringe_empty");
      syringe_metal_empty = new Item()
         .setUnlocalizedName("syringe_metal_empty")
         .setFull3D()
         .setCreativeTab(MainRegistry.consumableTab)
         .setTextureName("hbm:syringe_metal_empty");
      syringe_metal_stimpak = new ItemSyringe()
         .setUnlocalizedName("syringe_metal_stimpak")
         .setFull3D()
         .setCreativeTab(MainRegistry.consumableTab)
         .setTextureName("hbm:syringe_metal_stimpak");
      syringe_metal_medx = new ItemSyringe()
         .setUnlocalizedName("syringe_metal_medx")
         .setFull3D()
         .setCreativeTab(MainRegistry.consumableTab)
         .setTextureName("hbm:syringe_metal_medx");
      syringe_metal_psycho = new ItemSyringe()
         .setUnlocalizedName("syringe_metal_psycho")
         .setFull3D()
         .setCreativeTab(MainRegistry.consumableTab)
         .setTextureName("hbm:syringe_metal_psycho");
      syringe_metal_super = new ItemSyringe()
         .setUnlocalizedName("syringe_metal_super")
         .setFull3D()
         .setCreativeTab(MainRegistry.consumableTab)
         .setTextureName("hbm:syringe_metal_super");
      syringe_taint = new ItemSyringe()
         .setUnlocalizedName("syringe_taint")
         .setFull3D()
         .setCreativeTab(MainRegistry.consumableTab)
         .setTextureName("hbm:syringe_taint");
      syringe_mkunicorn = new ItemSyringe().setUnlocalizedName("syringe_mkunicorn").setFull3D().setCreativeTab(null).setTextureName("hbm:syringe_mkunicorn");
      med_bag = new ItemSyringe().setUnlocalizedName("med_bag").setCreativeTab(MainRegistry.consumableTab).setTextureName("hbm:med_bag");
      radx = new ItemPill(0).setUnlocalizedName("radx").setCreativeTab(MainRegistry.consumableTab).setTextureName("hbm:radx");
      siox = new ItemPill(0).setUnlocalizedName("siox").setCreativeTab(MainRegistry.consumableTab).setTextureName("hbm:siox");
      pill_herbal = new ItemPill(0).setUnlocalizedName("pill_herbal").setCreativeTab(MainRegistry.consumableTab).setTextureName("hbm:pill_herbal");
      xanax = new ItemPill(0).setUnlocalizedName("xanax").setCreativeTab(MainRegistry.consumableTab).setTextureName("hbm:xanax");
      fmn = new ItemPill(0).setUnlocalizedName("fmn").setCreativeTab(MainRegistry.consumableTab).setTextureName("hbm:tablet");
      five_htp = new ItemPill(0).setUnlocalizedName("five_htp").setCreativeTab(MainRegistry.consumableTab).setTextureName("hbm:5htp");
      pill_iodine = new ItemPill(0).setUnlocalizedName("pill_iodine").setCreativeTab(MainRegistry.consumableTab).setTextureName("hbm:pill_iodine");
      plan_c = new ItemPill(0).setUnlocalizedName("plan_c").setCreativeTab(MainRegistry.consumableTab).setTextureName("hbm:plan_c");
      pill_red = new ItemPill(0).setUnlocalizedName("pill_red").setCreativeTab(MainRegistry.consumableTab).setTextureName("hbm:pill_red");
      stealth_boy = new ItemStarterKit().setUnlocalizedName("stealth_boy").setCreativeTab(MainRegistry.consumableTab).setTextureName("hbm:stealth_boy");
      gas_mask_filter = new ItemFilter().setUnlocalizedName("gas_mask_filter").setTextureName("hbm:gas_mask_filter");
      gas_mask_filter_mono = new ItemFilter().setUnlocalizedName("gas_mask_filter_mono").setTextureName("hbm:gas_mask_filter_mono");
      gas_mask_filter_combo = new ItemFilter().setUnlocalizedName("gas_mask_filter_combo").setTextureName("hbm:gas_mask_filter_combo");
      gas_mask_filter_rag = new ItemFilter().setUnlocalizedName("gas_mask_filter_rag").setTextureName("hbm:gas_mask_filter_rag");
      gas_mask_filter_piss = new ItemFilter().setUnlocalizedName("gas_mask_filter_piss").setTextureName("hbm:gas_mask_filter_piss");
      jetpack_tank = new ItemSyringe()
         .setUnlocalizedName("jetpack_tank")
         .setMaxStackSize(16)
         .setCreativeTab(MainRegistry.consumableTab)
         .setTextureName("hbm:jetpack_tank");
      gun_kit_1 = new ItemRepairKit(10).setUnlocalizedName("gun_kit_1").setCreativeTab(MainRegistry.consumableTab).setTextureName("hbm:gun_kit_1");
      gun_kit_2 = new ItemRepairKit(100).setUnlocalizedName("gun_kit_2").setCreativeTab(MainRegistry.consumableTab).setTextureName("hbm:gun_kit_2");
      cbt_device = new ItemSyringe().setUnlocalizedName("cbt_device").setMaxStackSize(1).setCreativeTab(null).setTextureName("hbm:cbt_device");
      cigarette = new ItemCigarette()
         .setUnlocalizedName("cigarette")
         .setFull3D()
         .setMaxStackSize(16)
         .setCreativeTab(MainRegistry.consumableTab)
         .setTextureName("hbm:cigarette");
      crackpipe = new ItemCigarette()
         .setUnlocalizedName("crackpipe")
         .setFull3D()
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.consumableTab)
         .setTextureName("hbm:crackpipe");
      bdcl = new ItemBDCL().setUnlocalizedName("bdcl").setCreativeTab(MainRegistry.consumableTab).setTextureName("hbm:bdcl");
      attachment_mask = new ItemModGasmask().setUnlocalizedName("attachment_mask").setTextureName("hbm:attachment_mask");
      attachment_mask_mono = new ItemModGasmask().setUnlocalizedName("attachment_mask_mono").setTextureName("hbm:attachment_mask_mono");
      back_tesla = new ItemModTesla().setUnlocalizedName("back_tesla").setTextureName("hbm:back_tesla");
      servo_set = new ItemModServos().setUnlocalizedName("servo_set").setTextureName("hbm:servo_set");
      servo_set_desh = new ItemModServos().setUnlocalizedName("servo_set_desh").setTextureName("hbm:servo_set_desh");
      pads_rubber = new ItemModPads(0.5F).setUnlocalizedName("pads_rubber").setTextureName("hbm:pads_rubber");
      pads_slime = new ItemModPads(0.25F).setUnlocalizedName("pads_slime").setTextureName("hbm:pads_slime");
      pads_static = new ItemModPads(0.75F).setUnlocalizedName("pads_static").setTextureName("hbm:pads_static");
      cladding_paint = new ItemModCladding(0.025).setUnlocalizedName("cladding_paint").setTextureName("hbm:cladding_paint");
      cladding_rubber = new ItemModCladding(0.005).setUnlocalizedName("cladding_rubber").setTextureName("hbm:cladding_rubber");
      cladding_lead = new ItemModCladding(0.1).setUnlocalizedName("cladding_lead").setTextureName("hbm:cladding_lead");
      cladding_desh = new ItemModCladding(0.2).setUnlocalizedName("cladding_desh").setTextureName("hbm:cladding_desh");
      cladding_ghiorsium = new ItemModCladding(0.5).setUnlocalizedName("cladding_ghiorsium").setTextureName("hbm:cladding_ghiorsium");
      cladding_iron = new ItemModIron().setUnlocalizedName("cladding_iron").setTextureName("hbm:cladding_iron");
      cladding_obsidian = new ItemModObsidian().setUnlocalizedName("cladding_obsidian").setTextureName("hbm:cladding_obsidian");
      insert_kevlar = new ItemModInsert(1500, 1.0F, 0.9F, 1.0F, 1.0F).setUnlocalizedName("insert_kevlar").setTextureName("hbm:insert_kevlar");
      insert_sapi = new ItemModInsert(1750, 1.0F, 0.85F, 1.0F, 1.0F).setUnlocalizedName("insert_sapi").setTextureName("hbm:insert_sapi");
      insert_esapi = new ItemModInsert(2000, 0.95F, 0.8F, 1.0F, 1.0F).setUnlocalizedName("insert_esapi").setTextureName("hbm:insert_esapi");
      insert_xsapi = new ItemModInsert(2500, 0.9F, 0.75F, 1.0F, 1.0F).setUnlocalizedName("insert_xsapi").setTextureName("hbm:insert_xsapi");
      insert_steel = new ItemModInsert(1000, 1.0F, 0.95F, 0.75F, 0.95F).setUnlocalizedName("insert_steel").setTextureName("hbm:insert_steel");
      insert_du = new ItemModInsert(1500, 0.9F, 0.85F, 0.5F, 0.9F).setUnlocalizedName("insert_du").setTextureName("hbm:insert_du");
      insert_polonium = new ItemModInsert(500, 0.9F, 1.0F, 0.95F, 0.9F).setUnlocalizedName("insert_polonium").setTextureName("hbm:insert_polonium");
      insert_ghiorsium = new ItemModInsert(2000, 0.8F, 0.75F, 0.35F, 0.9F).setUnlocalizedName("insert_ghiorsium").setTextureName("hbm:insert_ghiorsium");
      insert_era = new ItemModInsert(25, 0.5F, 1.0F, 0.25F, 1.0F).setUnlocalizedName("insert_era").setTextureName("hbm:insert_era");
      insert_yharonite = new ItemModInsert(9999, 0.01F, 1.0F, 1.0F, 1.0F).setUnlocalizedName("insert_yharonite").setTextureName("hbm:insert_yharonite");
      insert_doxium = new ItemModInsert(9999, 5.0F, 1.0F, 1.0F, 1.0F).setUnlocalizedName("insert_doxium").setTextureName("hbm:insert_doxium");
      armor_polish = new ItemModPolish().setUnlocalizedName("armor_polish").setTextureName("hbm:armor_polish");
      bandaid = new ItemModBandaid().setUnlocalizedName("bandaid").setTextureName("hbm:bandaid");
      serum = new ItemModSerum().setUnlocalizedName("serum").setTextureName("hbm:serum");
      quartz_plutonium = new ItemModQuartz().setUnlocalizedName("quartz_plutonium").setTextureName("hbm:quartz_plutonium");
      morning_glory = new ItemModMorningGlory().setUnlocalizedName("morning_glory").setTextureName("hbm:morning_glory");
      lodestone = new ItemModLodestone(5).setUnlocalizedName("lodestone").setTextureName("hbm:lodestone");
      horseshoe_magnet = new ItemModLodestone(8).setUnlocalizedName("horseshoe_magnet").setTextureName("hbm:horseshoe_magnet");
      industrial_magnet = new ItemModLodestone(12).setUnlocalizedName("industrial_magnet").setTextureName("hbm:industrial_magnet");
      bathwater = new ItemModBathwater().setUnlocalizedName("bathwater").setTextureName("hbm:bathwater");
      bathwater_mk2 = new ItemModBathwater().setUnlocalizedName("bathwater_mk2").setTextureName("hbm:bathwater_mk2");
      spider_milk = new ItemModMilk().setUnlocalizedName("spider_milk").setTextureName("hbm:spider_milk");
      ink = new ItemModInk().setUnlocalizedName("ink").setTextureName("hbm:ink");
      heart_piece = new ItemModHealth(5.0F).setUnlocalizedName("heart_piece").setTextureName("hbm:heart_piece");
      heart_container = new ItemModHealth(20.0F).setUnlocalizedName("heart_container").setTextureName("hbm:heart_container");
      heart_booster = new ItemModHealth(40.0F).setUnlocalizedName("heart_booster").setTextureName("hbm:heart_booster");
      heart_fab = new ItemModHealth(60.0F).setUnlocalizedName("heart_fab").setTextureName("hbm:heart_fab");
      black_diamond = new ItemModHealth(40.0F).setUnlocalizedName("black_diamond").setTextureName("hbm:black_diamond");
      wd40 = new ItemModWD40().setUnlocalizedName("wd40").setTextureName("hbm:wd40");
      scrumpy = new ItemModRevive(1).setUnlocalizedName("scrumpy").setTextureName("hbm:scrumpy");
      wild_p = new ItemModRevive(3).setUnlocalizedName("wild_p").setTextureName("hbm:wild_p");
      shackles = new ItemModShackles().setUnlocalizedName("shackles").setTextureName("hbm:shackles");
      injector_5htp = new ItemModAuto().setUnlocalizedName("injector_5htp").setTextureName("hbm:injector_5htp");
      injector_knife = new ItemModKnife().setUnlocalizedName("injector_knife").setTextureName("hbm:injector_knife");
      medal_liquidator = new ItemModMedal().setUnlocalizedName("medal_liquidator").setTextureName("hbm:medal_liquidator");
      bottled_cloud = new ItemModCloud().setUnlocalizedName("bottled_cloud").setTextureName("hbm:bottled_cloud");
      protection_charm = new ItemModCharm().setUnlocalizedName("protection_charm").setTextureName("hbm:protection_charm");
      meteor_charm = new ItemModCharm().setUnlocalizedName("meteor_charm").setTextureName("hbm:meteor_charm");
      neutrino_lens = new ItemModLens().setUnlocalizedName("neutrino_lens").setTextureName("hbm:neutrino_lens");
      gas_tester = new ItemModSensor().setUnlocalizedName("gas_tester").setTextureName("hbm:gas_tester");
      defuser_gold = new ItemModDefuser().setUnlocalizedName("defuser_gold").setTextureName("hbm:defuser_gold");
      ballistic_gauntlet = new ItemModTwoKick().setUnlocalizedName("ballistic_gauntlet").setTextureName("hbm:ballistic_gauntlet");
      night_vision = new ItemModNightVision().setUnlocalizedName("night_vision").setTextureName("hbm:night_vision");
      card_aos = new ItemModCard().setUnlocalizedName("card_aos").setTextureName("hbm:card_aos");
      card_qos = new ItemModCard().setUnlocalizedName("card_qos").setTextureName("hbm:card_qos");
      australium_iii = new ItemModShield(25.0F).setUnlocalizedName("australium_iii").setTextureName("hbm:australium_iii");
      armor_battery = new ItemModBattery(1.25).setUnlocalizedName("armor_battery").setTextureName("hbm:armor_battery");
      armor_battery_mk2 = new ItemModBattery(1.5).setUnlocalizedName("armor_battery_mk2").setTextureName("hbm:armor_battery_mk2");
      armor_battery_mk3 = new ItemModBattery(2.0).setUnlocalizedName("armor_battery_mk3").setTextureName("hbm:armor_battery_mk3");
      cap_nuka = new Item().setUnlocalizedName("cap_nuka").setCreativeTab(MainRegistry.consumableTab).setTextureName("hbm:cap_nuka");
      cap_quantum = new Item().setUnlocalizedName("cap_quantum").setCreativeTab(MainRegistry.consumableTab).setTextureName("hbm:cap_quantum");
      cap_sparkle = new Item().setUnlocalizedName("cap_sparkle").setCreativeTab(MainRegistry.consumableTab).setTextureName("hbm:cap_sparkle");
      cap_rad = new Item().setUnlocalizedName("cap_rad").setCreativeTab(MainRegistry.consumableTab).setTextureName("hbm:cap_rad");
      cap_korl = new Item().setUnlocalizedName("cap_korl").setCreativeTab(MainRegistry.consumableTab).setTextureName("hbm:cap_korl");
      cap_fritz = new Item().setUnlocalizedName("cap_fritz").setCreativeTab(MainRegistry.consumableTab).setTextureName("hbm:cap_fritz");
      ring_pull = new Item().setUnlocalizedName("ring_pull").setCreativeTab(MainRegistry.consumableTab).setTextureName("hbm:ring_pull");
      can_empty = new Item().setUnlocalizedName("can_empty").setCreativeTab(MainRegistry.consumableTab).setTextureName("hbm:can_empty");
      can_smart = new ItemEnergy().makeCan().setUnlocalizedName("can_smart").setTextureName("hbm:can_smart");
      can_creature = new ItemEnergy().makeCan().setUnlocalizedName("can_creature").setTextureName("hbm:can_creature");
      can_redbomb = new ItemEnergy().makeCan().setUnlocalizedName("can_redbomb").setTextureName("hbm:can_redbomb");
      can_mrsugar = new ItemEnergy().makeCan().setUnlocalizedName("can_mrsugar").setTextureName("hbm:can_mrsugar");
      can_overcharge = new ItemEnergy().makeCan().setUnlocalizedName("can_overcharge").setTextureName("hbm:can_overcharge");
      can_luna = new ItemEnergy().makeCan().setUnlocalizedName("can_luna").setTextureName("hbm:can_luna");
      can_bepis = new ItemEnergy().makeCan().setUnlocalizedName("can_bepis").setTextureName("hbm:can_bepis");
      can_breen = new ItemEnergy().makeCan().setUnlocalizedName("can_breen").setTextureName("hbm:can_breen");
      can_mug = new ItemEnergy().makeCan().setUnlocalizedName("can_mug").setTextureName("hbm:can_mug");
      bottle_empty = new Item().setUnlocalizedName("bottle_empty").setTextureName("hbm:bottle_empty");
      bottle_nuka = new ItemEnergy().makeBottle(bottle_empty, cap_nuka).setUnlocalizedName("bottle_nuka").setTextureName("hbm:bottle_nuka");
      bottle_cherry = new ItemEnergy()
         .makeBottle(bottle_empty, cap_nuka)
         .setUnlocalizedName("bottle_cherry")
         .setContainerItem(bottle_empty)
         .setTextureName("hbm:bottle_cherry");
      bottle_quantum = new ItemEnergy()
         .makeBottle(bottle_empty, cap_quantum)
         .setUnlocalizedName("bottle_quantum")
         .setContainerItem(bottle_empty)
         .setTextureName("hbm:bottle_quantum");
      bottle_sparkle = new ItemEnergy()
         .makeBottle(bottle_empty, cap_sparkle)
         .setUnlocalizedName("bottle_sparkle")
         .setContainerItem(bottle_empty)
         .setTextureName("hbm:bottle_sparkle");
      bottle_rad = new ItemEnergy()
         .makeBottle(bottle_empty, cap_rad)
         .setUnlocalizedName("bottle_rad")
         .setContainerItem(bottle_empty)
         .setTextureName("hbm:bottle_rad");
      bottle2_empty = new Item().setUnlocalizedName("bottle2_empty").setTextureName("hbm:bottle2_empty");
      bottle2_korl = new ItemEnergy()
         .makeBottle(bottle2_empty, cap_korl)
         .setUnlocalizedName("bottle2_korl")
         .setContainerItem(bottle2_empty)
         .setTextureName("hbm:bottle2_korl");
      bottle2_fritz = new ItemEnergy()
         .makeBottle(bottle2_empty, cap_fritz)
         .setUnlocalizedName("bottle2_fritz")
         .setContainerItem(bottle2_empty)
         .setTextureName("hbm:bottle2_fritz");
      flask_infusion = new ItemFlask().setUnlocalizedName("flask_infusion").setCreativeTab(MainRegistry.consumableTab).setTextureName("hbm:flask");
      chocolate_milk = new ItemEnergy().setUnlocalizedName("chocolate_milk").setTextureName("hbm:chocolate_milk");
      coffee = new ItemEnergy().setUnlocalizedName("coffee").setTextureName("hbm:coffee");
      coffee_radium = new ItemEnergy().setUnlocalizedName("coffee_radium").setTextureName("hbm:coffee_radium");
      chocolate = new ItemPill(0).setUnlocalizedName("chocolate").setCreativeTab(MainRegistry.consumableTab).setTextureName("hbm:chocolate");
      canned_conserve = (ItemEnumMulti)new ItemConserve()
         .setUnlocalizedName("canned_conserve")
         .setCreativeTab(MainRegistry.consumableTab)
         .setTextureName("hbm:canned");
      can_key = new Item().setUnlocalizedName("can_key").setCreativeTab(MainRegistry.consumableTab).setTextureName("hbm:can_key");
      boat_rubber = new ItemBoatRubber().setUnlocalizedName("boat_rubber").setTextureName("hbm:boat_rubber");
      cart = new ItemModMinecart().setUnlocalizedName("cart");
      train = new ItemTrain().setUnlocalizedName("train");
      drone = new ItemDrone().setUnlocalizedName("drone");
      coin_creeper = new ItemCustomLore()
         .setRarity(EnumRarity.uncommon)
         .setUnlocalizedName("coin_creeper")
         .setCreativeTab(MainRegistry.consumableTab)
         .setTextureName("hbm:coin_creeper");
      coin_radiation = new ItemCustomLore()
         .setRarity(EnumRarity.uncommon)
         .setUnlocalizedName("coin_radiation")
         .setCreativeTab(MainRegistry.consumableTab)
         .setTextureName("hbm:coin_radiation");
      coin_maskman = new ItemCustomLore()
         .setRarity(EnumRarity.uncommon)
         .setUnlocalizedName("coin_maskman")
         .setCreativeTab(MainRegistry.consumableTab)
         .setTextureName("hbm:coin_maskman");
      coin_worm = new ItemCustomLore()
         .setRarity(EnumRarity.uncommon)
         .setUnlocalizedName("coin_worm")
         .setCreativeTab(MainRegistry.consumableTab)
         .setTextureName("hbm:coin_worm");
      coin_ufo = new ItemCustomLore()
         .setRarity(EnumRarity.uncommon)
         .setUnlocalizedName("coin_ufo")
         .setCreativeTab(MainRegistry.consumableTab)
         .setTextureName("hbm:coin_ufo");
      coin_token = new Item().setUnlocalizedName("coin_token").setCreativeTab(MainRegistry.consumableTab).setTextureName("hbm:coin_token");
      rod_empty = new Item().setUnlocalizedName("rod_empty").setCreativeTab(MainRegistry.controlTab).setTextureName("hbm:rod_empty");
      rod = (ItemEnumMulti)new ItemBreedingRod().setUnlocalizedName("rod").setContainerItem(rod_empty).setCreativeTab(MainRegistry.controlTab);
      rod_dual_empty = new Item().setUnlocalizedName("rod_dual_empty").setCreativeTab(MainRegistry.controlTab).setTextureName("hbm:rod_dual_empty");
      rod_dual = (ItemEnumMulti)new ItemBreedingRod().setUnlocalizedName("rod_dual").setContainerItem(rod_dual_empty).setCreativeTab(MainRegistry.controlTab);
      rod_quad_empty = new Item().setUnlocalizedName("rod_quad_empty").setCreativeTab(MainRegistry.controlTab).setTextureName("hbm:rod_quad_empty");
      rod_quad = (ItemEnumMulti)new ItemBreedingRod().setUnlocalizedName("rod_quad").setContainerItem(rod_quad_empty).setCreativeTab(MainRegistry.controlTab);
      rod_zirnox_empty = new Item()
         .setUnlocalizedName("rod_zirnox_empty")
         .setMaxStackSize(64)
         .setCreativeTab(MainRegistry.controlTab)
         .setTextureName("hbm:rod_zirnox_empty");
      rod_zirnox_tritium = new Item()
         .setUnlocalizedName("rod_zirnox_tritium")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.controlTab)
         .setContainerItem(rod_zirnox_empty)
         .setTextureName("hbm:rod_zirnox_tritium");
      rod_zirnox = (ItemEnumMulti)new ItemZirnoxRod().setUnlocalizedName("rod_zirnox").setCreativeTab(MainRegistry.controlTab).setTextureName("hbm:rod_zirnox");
      rod_zirnox_natural_uranium_fuel_depleted = new Item()
         .setUnlocalizedName("rod_zirnox_natural_uranium_fuel_depleted")
         .setCreativeTab(MainRegistry.controlTab)
         .setContainerItem(rod_zirnox_empty)
         .setTextureName("hbm:rod_zirnox_uranium_fuel_depleted");
      rod_zirnox_uranium_fuel_depleted = new Item()
         .setUnlocalizedName("rod_zirnox_uranium_fuel_depleted")
         .setCreativeTab(MainRegistry.controlTab)
         .setContainerItem(rod_zirnox_empty)
         .setTextureName("hbm:rod_zirnox_uranium_fuel_depleted");
      rod_zirnox_thorium_fuel_depleted = new Item()
         .setUnlocalizedName("rod_zirnox_thorium_fuel_depleted")
         .setCreativeTab(MainRegistry.controlTab)
         .setContainerItem(rod_zirnox_empty)
         .setTextureName("hbm:rod_zirnox_thorium_fuel_depleted");
      rod_zirnox_mox_fuel_depleted = new Item()
         .setUnlocalizedName("rod_zirnox_mox_fuel_depleted")
         .setCreativeTab(MainRegistry.controlTab)
         .setContainerItem(rod_zirnox_empty)
         .setTextureName("hbm:rod_zirnox_mox_fuel_depleted");
      rod_zirnox_plutonium_fuel_depleted = new Item()
         .setUnlocalizedName("rod_zirnox_plutonium_fuel_depleted")
         .setCreativeTab(MainRegistry.controlTab)
         .setContainerItem(rod_zirnox_empty)
         .setTextureName("hbm:rod_zirnox_plutonium_fuel_depleted");
      rod_zirnox_u233_fuel_depleted = new Item()
         .setUnlocalizedName("rod_zirnox_u233_fuel_depleted")
         .setCreativeTab(MainRegistry.controlTab)
         .setContainerItem(rod_zirnox_empty)
         .setTextureName("hbm:rod_zirnox_u233_fuel_depleted");
      rod_zirnox_u235_fuel_depleted = new Item()
         .setUnlocalizedName("rod_zirnox_u235_fuel_depleted")
         .setCreativeTab(MainRegistry.controlTab)
         .setContainerItem(rod_zirnox_empty)
         .setTextureName("hbm:rod_zirnox_u235_fuel_depleted");
      rod_zirnox_les_fuel_depleted = new Item()
         .setUnlocalizedName("rod_zirnox_les_fuel_depleted")
         .setCreativeTab(MainRegistry.controlTab)
         .setContainerItem(rod_zirnox_empty)
         .setTextureName("hbm:rod_zirnox_les_fuel_depleted");
      rod_zirnox_zfb_mox_depleted = new Item()
         .setUnlocalizedName("rod_zirnox_zfb_mox_depleted")
         .setCreativeTab(MainRegistry.controlTab)
         .setContainerItem(rod_zirnox_empty)
         .setTextureName("hbm:rod_zirnox_zfb_mox_depleted");
      waste_natural_uranium = new ItemDepletedFuel()
         .setUnlocalizedName("waste_natural_uranium")
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:waste_uranium");
      waste_uranium = new ItemDepletedFuel().setUnlocalizedName("waste_uranium").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:waste_uranium");
      waste_thorium = new ItemDepletedFuel().setUnlocalizedName("waste_thorium").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:waste_thorium");
      waste_mox = new ItemDepletedFuel().setUnlocalizedName("waste_mox").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:waste_mox");
      waste_plutonium = new ItemDepletedFuel()
         .setUnlocalizedName("waste_plutonium")
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:waste_plutonium");
      waste_u233 = new ItemDepletedFuel().setUnlocalizedName("waste_u233").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:waste_uranium");
      waste_u235 = new ItemDepletedFuel().setUnlocalizedName("waste_u235").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:waste_uranium");
      waste_schrabidium = new ItemDepletedFuel()
         .setUnlocalizedName("waste_schrabidium")
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:waste_schrabidium");
      waste_zfb_mox = new ItemDepletedFuel().setUnlocalizedName("waste_zfb_mox").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:waste_zfb_mox");
      waste_plate_u233 = new ItemDepletedFuel().setUnlocalizedName("waste_plate_u233").setCreativeTab(null).setTextureName("hbm:waste_plate_uranium");
      waste_plate_u235 = new ItemDepletedFuel().setUnlocalizedName("waste_plate_u235").setCreativeTab(null).setTextureName("hbm:waste_plate_uranium");
      waste_plate_mox = new ItemDepletedFuel().setUnlocalizedName("waste_plate_mox").setCreativeTab(null).setTextureName("hbm:waste_plate_mox");
      waste_plate_pu239 = new ItemDepletedFuel().setUnlocalizedName("waste_plate_pu239").setCreativeTab(null).setTextureName("hbm:waste_plate_mox");
      waste_plate_sa326 = new ItemDepletedFuel().setUnlocalizedName("waste_plate_sa326").setCreativeTab(null).setTextureName("hbm:waste_plate_sa326");
      waste_plate_ra226be = new ItemDepletedFuel().setUnlocalizedName("waste_plate_ra226be").setCreativeTab(null).setTextureName("hbm:waste_plate_ra226be");
      waste_plate_pu238be = new ItemDepletedFuel().setUnlocalizedName("waste_plate_pu238be").setCreativeTab(null).setTextureName("hbm:waste_plate_pu238be");
      pile_rod_uranium = new ItemPileRod().setUnlocalizedName("pile_rod_uranium").setCreativeTab(null).setTextureName("hbm:pile_rod_uranium");
      pile_rod_pu239 = new ItemPileRod().setUnlocalizedName("pile_rod_pu239").setCreativeTab(null).setTextureName("hbm:pile_rod_pu239");
      pile_rod_plutonium = new ItemPileRod().setUnlocalizedName("pile_rod_plutonium").setCreativeTab(null).setTextureName("hbm:pile_rod_plutonium");
      pile_rod_source = new ItemPileRod().setUnlocalizedName("pile_rod_source").setCreativeTab(null).setTextureName("hbm:pile_rod_source");
      pile_rod_boron = new ItemPileRod().setUnlocalizedName("pile_rod_boron").setCreativeTab(null).setTextureName("hbm:pile_rod_boron");
      pile_rod_lithium = new ItemPileRod().setUnlocalizedName("pile_rod_lithium").setCreativeTab(null).setTextureName("hbm:pile_rod_lithium");
      pile_rod_detector = new ItemPileRod().setUnlocalizedName("pile_rod_detector").setCreativeTab(null).setTextureName("hbm:pile_rod_detector");
      pile_rod = new ItemPileRodMK2().setUnlocalizedName("pile_rod").setCreativeTab(MainRegistry.controlTab).setTextureName("hbm:pile_rod");
      plate_fuel_u233 = new ItemPlateFuel(2200000)
         .setFunction(ItemPlateFuel.FunctionEnum.SQUARE_ROOT, 50)
         .setUnlocalizedName("plate_fuel_u233")
         .setMaxStackSize(1)
         .setCreativeTab(null)
         .setTextureName("hbm:plate_fuel_u233");
      plate_fuel_u235 = new ItemPlateFuel(2200000)
         .setFunction(ItemPlateFuel.FunctionEnum.SQUARE_ROOT, 40)
         .setUnlocalizedName("plate_fuel_u235")
         .setMaxStackSize(1)
         .setCreativeTab(null)
         .setTextureName("hbm:plate_fuel_u235");
      plate_fuel_mox = new ItemPlateFuel(2400000)
         .setFunction(ItemPlateFuel.FunctionEnum.LOGARITHM, 50)
         .setUnlocalizedName("plate_fuel_mox")
         .setMaxStackSize(1)
         .setCreativeTab(null)
         .setTextureName("hbm:plate_fuel_mox");
      plate_fuel_pu239 = new ItemPlateFuel(2000000)
         .setFunction(ItemPlateFuel.FunctionEnum.NEGATIVE_QUADRATIC, 50)
         .setUnlocalizedName("plate_fuel_pu239")
         .setMaxStackSize(1)
         .setCreativeTab(null)
         .setTextureName("hbm:plate_fuel_pu239");
      plate_fuel_sa326 = new ItemPlateFuel(2000000)
         .setFunction(ItemPlateFuel.FunctionEnum.LINEAR, 80)
         .setUnlocalizedName("plate_fuel_sa326")
         .setMaxStackSize(1)
         .setCreativeTab(null)
         .setTextureName("hbm:plate_fuel_sa326");
      plate_fuel_ra226be = new ItemPlateFuel(1300000)
         .setFunction(ItemPlateFuel.FunctionEnum.PASSIVE, 30)
         .setUnlocalizedName("plate_fuel_ra226be")
         .setMaxStackSize(1)
         .setCreativeTab(null)
         .setTextureName("hbm:plate_fuel_ra226be");
      plate_fuel_pu238be = new ItemPlateFuel(1000000)
         .setFunction(ItemPlateFuel.FunctionEnum.PASSIVE, 50)
         .setUnlocalizedName("plate_fuel_pu238be")
         .setMaxStackSize(1)
         .setCreativeTab(null)
         .setTextureName("hbm:plate_fuel_pu238be");
      pwr_fuel = new ItemPWRFuel().setUnlocalizedName("pwr_fuel").setCreativeTab(MainRegistry.controlTab).setTextureName("hbm:pwr_fuel");
      pwr_fuel_hot = new ItemEnumMulti(ItemPWRFuel.EnumPWRFuel.class, true, false)
         .setUnlocalizedName("pwr_fuel_hot")
         .setCreativeTab(MainRegistry.controlTab)
         .setTextureName("hbm:pwr_fuel_hot");
      pwr_fuel_depleted = new ItemEnumMulti(ItemPWRFuel.EnumPWRFuel.class, true, false)
         .setUnlocalizedName("pwr_fuel_depleted")
         .setCreativeTab(MainRegistry.controlTab)
         .setTextureName("hbm:pwr_fuel_depleted");
      pwr_printer = new ItemPWRPrinter().setUnlocalizedName("pwr_printer").setCreativeTab(MainRegistry.controlTab).setTextureName("hbm:pwr_printer");
      rbmk_lid = new ItemRBMKLid().setUnlocalizedName("rbmk_lid").setCreativeTab(MainRegistry.controlTab).setTextureName("hbm:rbmk_lid");
      rbmk_lid_glass = new ItemRBMKLid().setUnlocalizedName("rbmk_lid_glass").setCreativeTab(MainRegistry.controlTab).setTextureName("hbm:rbmk_lid_glass");
      rbmk_pellet_ueu = (ItemRBMKPellet)new ItemRBMKPellet("Unenriched Uranium").setUnlocalizedName("rbmk_pellet_ueu").setTextureName("hbm:rbmk_pellet_ueu");
      rbmk_pellet_meu = (ItemRBMKPellet)new ItemRBMKPellet("Medium Enriched Uranium-235")
         .setUnlocalizedName("rbmk_pellet_meu")
         .setTextureName("hbm:rbmk_pellet_meu");
      rbmk_pellet_heu233 = (ItemRBMKPellet)new ItemRBMKPellet("Highly Enriched Uranium-233")
         .setUnlocalizedName("rbmk_pellet_heu233")
         .setTextureName("hbm:rbmk_pellet_heu233");
      rbmk_pellet_heu235 = (ItemRBMKPellet)new ItemRBMKPellet("Highly Enriched Uranium-235")
         .setUnlocalizedName("rbmk_pellet_heu235")
         .setTextureName("hbm:rbmk_pellet_heu235");
      rbmk_pellet_uzh = (ItemRBMKPellet)new ItemRBMKPellet("Uranium Zirconium Hydride")
         .setUnlocalizedName("rbmk_pellet_uzh")
         .setTextureName("hbm:rbmk_pellet_uzh");
      rbmk_pellet_thmeu = (ItemRBMKPellet)new ItemRBMKPellet("Thorium with MEU Driver Fuel")
         .setUnlocalizedName("rbmk_pellet_thmeu")
         .setTextureName("hbm:rbmk_pellet_thmeu");
      rbmk_pellet_lep = (ItemRBMKPellet)new ItemRBMKPellet("Low Enriched Plutonium-239")
         .setUnlocalizedName("rbmk_pellet_lep")
         .setTextureName("hbm:rbmk_pellet_lep");
      rbmk_pellet_mep = (ItemRBMKPellet)new ItemRBMKPellet("Medium Enriched Plutonium-239")
         .setUnlocalizedName("rbmk_pellet_mep")
         .setTextureName("hbm:rbmk_pellet_mep");
      rbmk_pellet_hep239 = (ItemRBMKPellet)new ItemRBMKPellet("Highly Enriched Plutonium-239")
         .setUnlocalizedName("rbmk_pellet_hep239")
         .setTextureName("hbm:rbmk_pellet_hep239");
      rbmk_pellet_hep241 = (ItemRBMKPellet)new ItemRBMKPellet("Highly Enriched Plutonium-241")
         .setUnlocalizedName("rbmk_pellet_hep241")
         .setTextureName("hbm:rbmk_pellet_hep241");
      rbmk_pellet_lea = (ItemRBMKPellet)new ItemRBMKPellet("Low Enriched Americium-242")
         .setUnlocalizedName("rbmk_pellet_lea")
         .setTextureName("hbm:rbmk_pellet_lea");
      rbmk_pellet_mea = (ItemRBMKPellet)new ItemRBMKPellet("Medium Enriched Americium-242")
         .setUnlocalizedName("rbmk_pellet_mea")
         .setTextureName("hbm:rbmk_pellet_mea");
      rbmk_pellet_hea241 = (ItemRBMKPellet)new ItemRBMKPellet("Highly Enriched Americium-241")
         .setUnlocalizedName("rbmk_pellet_hea241")
         .setTextureName("hbm:rbmk_pellet_hea241");
      rbmk_pellet_hea242 = (ItemRBMKPellet)new ItemRBMKPellet("Highly Enriched Americium-242")
         .setUnlocalizedName("rbmk_pellet_hea242")
         .setTextureName("hbm:rbmk_pellet_hea242");
      rbmk_pellet_men = (ItemRBMKPellet)new ItemRBMKPellet("Medium Enriched Neptunium-237")
         .setUnlocalizedName("rbmk_pellet_men")
         .setTextureName("hbm:rbmk_pellet_men");
      rbmk_pellet_hen = (ItemRBMKPellet)new ItemRBMKPellet("Highly Enriched Neptunium-237")
         .setUnlocalizedName("rbmk_pellet_hen")
         .setTextureName("hbm:rbmk_pellet_hen");
      rbmk_pellet_mox = (ItemRBMKPellet)new ItemRBMKPellet("Mixed MEU & LEP Oxide").setUnlocalizedName("rbmk_pellet_mox").setTextureName("hbm:rbmk_pellet_mox");
      rbmk_pellet_les = (ItemRBMKPellet)new ItemRBMKPellet("Low Enriched Schrabidium-326")
         .setUnlocalizedName("rbmk_pellet_les")
         .setTextureName("hbm:rbmk_pellet_les");
      rbmk_pellet_mes = (ItemRBMKPellet)new ItemRBMKPellet("Medium Enriched Schrabidium-326")
         .setUnlocalizedName("rbmk_pellet_mes")
         .setTextureName("hbm:rbmk_pellet_mes");
      rbmk_pellet_hes = (ItemRBMKPellet)new ItemRBMKPellet("Highly Enriched Schrabidium-326")
         .setUnlocalizedName("rbmk_pellet_hes")
         .setTextureName("hbm:rbmk_pellet_hes");
      rbmk_pellet_leaus = (ItemRBMKPellet)new ItemRBMKPellet("Low Enriched Australium (Tasmanite)")
         .setUnlocalizedName("rbmk_pellet_leaus")
         .setTextureName("hbm:rbmk_pellet_leaus");
      rbmk_pellet_heaus = (ItemRBMKPellet)new ItemRBMKPellet("Highly Enriched Australium (Ayerite)")
         .setUnlocalizedName("rbmk_pellet_heaus")
         .setTextureName("hbm:rbmk_pellet_heaus");
      rbmk_pellet_po210be = (ItemRBMKPellet)new ItemRBMKPellet("Polonium-210 & Beryllium Neutron Source")
         .disableXenon()
         .setUnlocalizedName("rbmk_pellet_po210be")
         .setTextureName("hbm:rbmk_pellet_po210be");
      rbmk_pellet_ra226be = (ItemRBMKPellet)new ItemRBMKPellet("Radium-226 & Beryllium Neutron Source")
         .disableXenon()
         .setUnlocalizedName("rbmk_pellet_ra226be")
         .setTextureName("hbm:rbmk_pellet_ra226be");
      rbmk_pellet_pu238be = (ItemRBMKPellet)new ItemRBMKPellet("Plutonium-238 & Beryllium Neutron Source")
         .setUnlocalizedName("rbmk_pellet_pu238be")
         .setTextureName("hbm:rbmk_pellet_pu238be");
      rbmk_pellet_balefire_gold = (ItemRBMKPellet)new ItemRBMKPellet("Antihydrogen in a Magnetized Gold-198 Lattice")
         .disableXenon()
         .setUnlocalizedName("rbmk_pellet_balefire_gold")
         .setTextureName("hbm:rbmk_pellet_balefire_gold");
      rbmk_pellet_flashlead = (ItemRBMKPellet)new ItemRBMKPellet("Antihydrogen confined by a Magnetized Gold-198 and Lead-209 Lattice")
         .disableXenon()
         .setUnlocalizedName("rbmk_pellet_flashlead")
         .setTextureName("hbm:rbmk_pellet_flashlead");
      rbmk_pellet_balefire = (ItemRBMKPellet)new ItemRBMKPellet("Draconic Flames")
         .disableXenon()
         .setUnlocalizedName("rbmk_pellet_balefire")
         .setTextureName("hbm:rbmk_pellet_balefire");
      rbmk_pellet_zfb_bismuth = (ItemRBMKPellet)new ItemRBMKPellet("Zirconium Fast Breeder - LEU/HEP-241#Bi")
         .setUnlocalizedName("rbmk_pellet_zfb_bismuth")
         .setTextureName("hbm:rbmk_pellet_zfb_bismuth");
      rbmk_pellet_zfb_pu241 = (ItemRBMKPellet)new ItemRBMKPellet("Zirconium Fast Breeder - HEU-235/HEP-240#Pu-241")
         .setUnlocalizedName("rbmk_pellet_zfb_pu241")
         .setTextureName("hbm:rbmk_pellet_zfb_pu241");
      rbmk_pellet_zfb_am_mix = (ItemRBMKPellet)new ItemRBMKPellet("Zirconium Fast Breeder - HEP-241#MEA")
         .setUnlocalizedName("rbmk_pellet_zfb_am_mix")
         .setTextureName("hbm:rbmk_pellet_zfb_am_mix");
      rbmk_pellet_drx = (ItemRBMKPellet)new ItemRBMKPellet(EnumChatFormatting.OBFUSCATED + "can't you hear, can't you hear the thunder?")
         .setUnlocalizedName("rbmk_pellet_drx")
         .setTextureName("hbm:rbmk_pellet_drx");
      int tintUranium = 8818050;
      int tintNeptunium = 7700083;
      int tintPlutonium = 6647403;
      int tintAmericium = 11045519;
      int tintThorium = 6706248;
      int tintZirconium = 11182954;
      int tintSchrabidium = 2988692;
      int tintPolonium = 5650982;
      int tintRadium = 11777709;
      int tintAustralium = 16772608;
      int tintFlashgold = 14456339;
      int tintFlashlead = 8092551;
      int tintBalefire = 11730715;
      int tintDRX = 14119542;
      rbmk_fuel_empty = new Item().setUnlocalizedName("rbmk_fuel_empty").setCreativeTab(MainRegistry.controlTab).setTextureName("hbm:rbmk_fuel_empty");
      rbmk_fuel_ueu = (ItemRBMKRod)new ItemRBMKRod(rbmk_pellet_ueu)
         .setYield(1.0E8)
         .setStats(15.0)
         .setFunction(ItemRBMKRod.EnumBurnFunc.LOG_TEN)
         .setDepletionFunction(ItemRBMKRod.EnumDepleteFunc.RAISING_SLOPE)
         .setHeat(0.65)
         .setMeltingPoint(2865.0)
         .setTint(tintUranium)
         .setUnlocalizedName("rbmk_fuel_ueu")
         .setTextureName("hbm:rbmk_fuel_ueu");
      rbmk_fuel_meu = (ItemRBMKRod)new ItemRBMKRod(rbmk_pellet_meu)
         .setYield(1.0E8)
         .setStats(20.0)
         .setFunction(ItemRBMKRod.EnumBurnFunc.LOG_TEN)
         .setDepletionFunction(ItemRBMKRod.EnumDepleteFunc.RAISING_SLOPE)
         .setHeat(0.65)
         .setMeltingPoint(2865.0)
         .setTint(tintUranium)
         .setUnlocalizedName("rbmk_fuel_meu")
         .setTextureName("hbm:rbmk_fuel_meu");
      rbmk_fuel_heu233 = (ItemRBMKRod)new ItemRBMKRod(rbmk_pellet_heu233)
         .setYield(1.0E8)
         .setStats(27.5)
         .setFunction(ItemRBMKRod.EnumBurnFunc.LINEAR)
         .setHeat(1.25)
         .setMeltingPoint(2865.0)
         .setTint(tintUranium)
         .setUnlocalizedName("rbmk_fuel_heu233")
         .setTextureName("hbm:rbmk_fuel_heu233");
      rbmk_fuel_heu235 = (ItemRBMKRod)new ItemRBMKRod(rbmk_pellet_heu235)
         .setYield(1.0E8)
         .setStats(50.0)
         .setFunction(ItemRBMKRod.EnumBurnFunc.SQUARE_ROOT)
         .setMeltingPoint(2865.0)
         .setTint(tintUranium)
         .setUnlocalizedName("rbmk_fuel_heu235")
         .setTextureName("hbm:rbmk_fuel_heu235");
      rbmk_fuel_uzh = (ItemRBMKRod)new ItemRBMKRod(rbmk_pellet_uzh)
         .setYield(5.0E7)
         .setStats(30.0)
         .setFunction(ItemRBMKRod.EnumBurnFunc.LOG_TEN)
         .setDepletionFunction(ItemRBMKRod.EnumDepleteFunc.GENTLE_SLOPE)
         .setHeat(0.75)
         .setHeatCoeff(1000.0, 500.0)
         .setDiffusion(0.1)
         .setMeltingPoint(1845.0)
         .setTint(7370671)
         .setUnlocalizedName("rbmk_fuel_uzh")
         .setTextureName("hbm:rbmk_fuel_uzh");
      rbmk_fuel_thmeu = (ItemRBMKRod)new ItemRBMKRod(rbmk_pellet_thmeu)
         .setYield(1.0E8)
         .setStats(20.0)
         .setFunction(ItemRBMKRod.EnumBurnFunc.PLATEU)
         .setDepletionFunction(ItemRBMKRod.EnumDepleteFunc.BOOSTED_SLOPE)
         .setHeat(0.65)
         .setMeltingPoint(3350.0)
         .setTint(tintThorium)
         .setUnlocalizedName("rbmk_fuel_thmeu")
         .setTextureName("hbm:rbmk_fuel_thmeu");
      rbmk_fuel_lep = (ItemRBMKRod)new ItemRBMKRod(rbmk_pellet_lep)
         .setYield(1.0E8)
         .setStats(35.0)
         .setFunction(ItemRBMKRod.EnumBurnFunc.LOG_TEN)
         .setDepletionFunction(ItemRBMKRod.EnumDepleteFunc.RAISING_SLOPE)
         .setHeat(0.75)
         .setMeltingPoint(2744.0)
         .setTint(tintPlutonium)
         .setUnlocalizedName("rbmk_fuel_lep")
         .setTextureName("hbm:rbmk_fuel_lep");
      rbmk_fuel_mep = (ItemRBMKRod)new ItemRBMKRod(rbmk_pellet_mep)
         .setYield(1.0E8)
         .setStats(35.0)
         .setFunction(ItemRBMKRod.EnumBurnFunc.SQUARE_ROOT)
         .setMeltingPoint(2744.0)
         .setTint(tintPlutonium)
         .setUnlocalizedName("rbmk_fuel_mep")
         .setTextureName("hbm:rbmk_fuel_mep");
      rbmk_fuel_hep239 = (ItemRBMKRod)new ItemRBMKRod(rbmk_pellet_hep239)
         .setYield(1.0E8)
         .setStats(30.0)
         .setFunction(ItemRBMKRod.EnumBurnFunc.LINEAR)
         .setHeat(1.25)
         .setMeltingPoint(2744.0)
         .setTint(tintPlutonium)
         .setUnlocalizedName("rbmk_fuel_hep")
         .setTextureName("hbm:rbmk_fuel_hep");
      rbmk_fuel_hep241 = (ItemRBMKRod)new ItemRBMKRod(rbmk_pellet_hep241)
         .setYield(1.0E8)
         .setStats(40.0)
         .setFunction(ItemRBMKRod.EnumBurnFunc.LINEAR)
         .setHeat(1.75)
         .setMeltingPoint(2744.0)
         .setTint(tintPlutonium)
         .setUnlocalizedName("rbmk_fuel_hep241")
         .setTextureName("hbm:rbmk_fuel_hep241");
      rbmk_fuel_lea = (ItemRBMKRod)new ItemRBMKRod(rbmk_pellet_lea)
         .setYield(1.0E8)
         .setStats(60.0, 10.0)
         .setFunction(ItemRBMKRod.EnumBurnFunc.SQUARE_ROOT)
         .setDepletionFunction(ItemRBMKRod.EnumDepleteFunc.RAISING_SLOPE)
         .setHeat(1.5)
         .setMeltingPoint(2386.0)
         .setTint(tintAmericium)
         .setUnlocalizedName("rbmk_fuel_lea")
         .setTextureName("hbm:rbmk_fuel_lea");
      rbmk_fuel_mea = (ItemRBMKRod)new ItemRBMKRod(rbmk_pellet_mea)
         .setYield(1.0E8)
         .setStats(35.0, 20.0)
         .setFunction(ItemRBMKRod.EnumBurnFunc.ARCH)
         .setHeat(1.75)
         .setMeltingPoint(2386.0)
         .setTint(tintAmericium)
         .setUnlocalizedName("rbmk_fuel_mea")
         .setTextureName("hbm:rbmk_fuel_mea");
      rbmk_fuel_hea241 = (ItemRBMKRod)new ItemRBMKRod(rbmk_pellet_hea241)
         .setYield(1.0E8)
         .setStats(65.0, 15.0)
         .setFunction(ItemRBMKRod.EnumBurnFunc.SQUARE_ROOT)
         .setHeat(1.85)
         .setMeltingPoint(2386.0)
         .setNeutronTypes(IRBMKFluxReceiver.NType.FAST, IRBMKFluxReceiver.NType.FAST)
         .setTint(tintAmericium)
         .setUnlocalizedName("rbmk_fuel_hea241")
         .setTextureName("hbm:rbmk_fuel_hea241");
      rbmk_fuel_hea242 = (ItemRBMKRod)new ItemRBMKRod(rbmk_pellet_hea242)
         .setYield(1.0E8)
         .setStats(45.0)
         .setFunction(ItemRBMKRod.EnumBurnFunc.LINEAR)
         .setHeat(2.0)
         .setMeltingPoint(2386.0)
         .setTint(tintAmericium)
         .setUnlocalizedName("rbmk_fuel_hea242")
         .setTextureName("hbm:rbmk_fuel_hea242");
      rbmk_fuel_men = (ItemRBMKRod)new ItemRBMKRod(rbmk_pellet_men)
         .setYield(1.0E8)
         .setStats(30.0)
         .setFunction(ItemRBMKRod.EnumBurnFunc.SQUARE_ROOT)
         .setDepletionFunction(ItemRBMKRod.EnumDepleteFunc.RAISING_SLOPE)
         .setHeat(0.75)
         .setMeltingPoint(2800.0)
         .setNeutronTypes(IRBMKFluxReceiver.NType.ANY, IRBMKFluxReceiver.NType.FAST)
         .setTint(tintNeptunium)
         .setUnlocalizedName("rbmk_fuel_men")
         .setTextureName("hbm:rbmk_fuel_men");
      rbmk_fuel_hen = (ItemRBMKRod)new ItemRBMKRod(rbmk_pellet_hen)
         .setYield(1.0E8)
         .setStats(40.0)
         .setFunction(ItemRBMKRod.EnumBurnFunc.SQUARE_ROOT)
         .setMeltingPoint(2800.0)
         .setNeutronTypes(IRBMKFluxReceiver.NType.FAST, IRBMKFluxReceiver.NType.FAST)
         .setTint(tintNeptunium)
         .setUnlocalizedName("rbmk_fuel_hen")
         .setTextureName("hbm:rbmk_fuel_hen");
      rbmk_fuel_mox = (ItemRBMKRod)new ItemRBMKRod(rbmk_pellet_mox)
         .setYield(1.0E8)
         .setStats(40.0)
         .setFunction(ItemRBMKRod.EnumBurnFunc.LOG_TEN)
         .setDepletionFunction(ItemRBMKRod.EnumDepleteFunc.RAISING_SLOPE)
         .setMeltingPoint(2815.0)
         .setTint(tintUranium)
         .setUnlocalizedName("rbmk_fuel_mox")
         .setTextureName("hbm:rbmk_fuel_mox");
      rbmk_fuel_les = (ItemRBMKRod)new ItemRBMKRod(rbmk_pellet_les)
         .setYield(1.0E8)
         .setStats(50.0)
         .setFunction(ItemRBMKRod.EnumBurnFunc.SQUARE_ROOT)
         .setHeat(1.25)
         .setMeltingPoint(2500.0)
         .setNeutronTypes(IRBMKFluxReceiver.NType.SLOW, IRBMKFluxReceiver.NType.SLOW)
         .setTint(tintSchrabidium)
         .setUnlocalizedName("rbmk_fuel_les")
         .setTextureName("hbm:rbmk_fuel_les");
      rbmk_fuel_mes = (ItemRBMKRod)new ItemRBMKRod(rbmk_pellet_mes)
         .setYield(1.0E8)
         .setStats(75.0)
         .setFunction(ItemRBMKRod.EnumBurnFunc.ARCH)
         .setHeat(1.5)
         .setMeltingPoint(2750.0)
         .setTint(tintSchrabidium)
         .setUnlocalizedName("rbmk_fuel_mes")
         .setTextureName("hbm:rbmk_fuel_mes");
      rbmk_fuel_hes = (ItemRBMKRod)new ItemRBMKRod(rbmk_pellet_hes)
         .setYield(1.0E8)
         .setStats(90.0)
         .setFunction(ItemRBMKRod.EnumBurnFunc.LINEAR)
         .setDepletionFunction(ItemRBMKRod.EnumDepleteFunc.LINEAR)
         .setHeat(1.75)
         .setMeltingPoint(3000.0)
         .setTint(tintSchrabidium)
         .setUnlocalizedName("rbmk_fuel_hes")
         .setTextureName("hbm:rbmk_fuel_hes");
      rbmk_fuel_leaus = (ItemRBMKRod)new ItemRBMKRod(rbmk_pellet_leaus)
         .setYield(1.0E8)
         .setStats(30.0)
         .setFunction(ItemRBMKRod.EnumBurnFunc.SIGMOID)
         .setDepletionFunction(ItemRBMKRod.EnumDepleteFunc.LINEAR)
         .setXenon(0.05, 50.0)
         .setHeat(1.5)
         .setTint(tintAustralium)
         .setMeltingPoint(7029.0)
         .setUnlocalizedName("rbmk_fuel_leaus")
         .setTextureName("hbm:rbmk_fuel_leaus");
      rbmk_fuel_heaus = (ItemRBMKRod)new ItemRBMKRod(rbmk_pellet_heaus)
         .setYield(1.0E8)
         .setStats(35.0)
         .setFunction(ItemRBMKRod.EnumBurnFunc.LINEAR)
         .setXenon(0.05, 50.0)
         .setHeat(1.5)
         .setTint(tintAustralium)
         .setMeltingPoint(5211.0)
         .setUnlocalizedName("rbmk_fuel_heaus")
         .setTextureName("hbm:rbmk_fuel_heaus");
      rbmk_fuel_po210be = (ItemRBMKRod)new ItemRBMKRod(rbmk_pellet_po210be)
         .setYield(2.5E7)
         .setStats(0.0, 50.0)
         .setFunction(ItemRBMKRod.EnumBurnFunc.PASSIVE)
         .setDepletionFunction(ItemRBMKRod.EnumDepleteFunc.LINEAR)
         .setXenon(0.0, 50.0)
         .setHeat(0.1)
         .setDiffusion(0.05)
         .setMeltingPoint(1287.0)
         .setNeutronTypes(IRBMKFluxReceiver.NType.SLOW, IRBMKFluxReceiver.NType.SLOW)
         .setTint(tintPolonium)
         .setUnlocalizedName("rbmk_fuel_po210be")
         .setTextureName("hbm:rbmk_fuel_po210be");
      rbmk_fuel_ra226be = (ItemRBMKRod)new ItemRBMKRod(rbmk_pellet_ra226be)
         .setYield(1.0E8)
         .setStats(0.0, 20.0)
         .setFunction(ItemRBMKRod.EnumBurnFunc.PASSIVE)
         .setDepletionFunction(ItemRBMKRod.EnumDepleteFunc.LINEAR)
         .setXenon(0.0, 50.0)
         .setHeat(0.035)
         .setDiffusion(0.5)
         .setMeltingPoint(700.0)
         .setNeutronTypes(IRBMKFluxReceiver.NType.SLOW, IRBMKFluxReceiver.NType.SLOW)
         .setTint(tintRadium)
         .setUnlocalizedName("rbmk_fuel_ra226be")
         .setTextureName("hbm:rbmk_fuel_ra226be");
      rbmk_fuel_pu238be = (ItemRBMKRod)new ItemRBMKRod(rbmk_pellet_pu238be)
         .setYield(5.0E7)
         .setStats(40.0, 40.0)
         .setFunction(ItemRBMKRod.EnumBurnFunc.SQUARE_ROOT)
         .setHeat(0.1)
         .setDiffusion(0.05)
         .setMeltingPoint(1287.0)
         .setNeutronTypes(IRBMKFluxReceiver.NType.SLOW, IRBMKFluxReceiver.NType.SLOW)
         .setTint(tintPlutonium)
         .setUnlocalizedName("rbmk_fuel_pu238be")
         .setTextureName("hbm:rbmk_fuel_pu238be");
      rbmk_fuel_balefire_gold = (ItemRBMKRod)new ItemRBMKRod(rbmk_pellet_balefire_gold)
         .setYield(1.0E8)
         .setStats(50.0, 10.0)
         .setFunction(ItemRBMKRod.EnumBurnFunc.ARCH)
         .setDepletionFunction(ItemRBMKRod.EnumDepleteFunc.LINEAR)
         .setXenon(0.0, 50.0)
         .setMeltingPoint(2000.0)
         .setTint(tintFlashgold)
         .setUnlocalizedName("rbmk_fuel_balefire_gold")
         .setTextureName("hbm:rbmk_fuel_balefire_gold");
      rbmk_fuel_flashlead = (ItemRBMKRod)new ItemRBMKRod(rbmk_pellet_flashlead)
         .setYield(2.5E8)
         .setStats(40.0, 50.0)
         .setFunction(ItemRBMKRod.EnumBurnFunc.ARCH)
         .setDepletionFunction(ItemRBMKRod.EnumDepleteFunc.LINEAR)
         .setXenon(0.0, 50.0)
         .setMeltingPoint(2050.0)
         .setTint(tintFlashlead)
         .setUnlocalizedName("rbmk_fuel_flashlead")
         .setTextureName("hbm:rbmk_fuel_flashlead");
      rbmk_fuel_balefire = (ItemRBMKRod)new ItemRBMKRod(rbmk_pellet_balefire)
         .setYield(1.0E8)
         .setStats(100.0, 35.0)
         .setFunction(ItemRBMKRod.EnumBurnFunc.LINEAR)
         .setXenon(0.0, 50.0)
         .setHeat(3.0)
         .setMeltingPoint(3652.0)
         .setTint(tintBalefire)
         .setUnlocalizedName("rbmk_fuel_balefire")
         .setTextureName("hbm:rbmk_fuel_balefire");
      rbmk_fuel_zfb_bismuth = (ItemRBMKRod)new ItemRBMKRod(rbmk_pellet_zfb_bismuth)
         .setYield(5.0E7)
         .setStats(20.0)
         .setFunction(ItemRBMKRod.EnumBurnFunc.SQUARE_ROOT)
         .setHeat(1.75)
         .setMeltingPoint(2744.0)
         .setTint(tintZirconium)
         .setUnlocalizedName("rbmk_fuel_zfb_bismuth")
         .setTextureName("hbm:rbmk_fuel_zfb_bismuth");
      rbmk_fuel_zfb_pu241 = (ItemRBMKRod)new ItemRBMKRod(rbmk_pellet_zfb_pu241)
         .setYield(5.0E7)
         .setStats(20.0)
         .setFunction(ItemRBMKRod.EnumBurnFunc.SQUARE_ROOT)
         .setMeltingPoint(2865.0)
         .setTint(tintZirconium)
         .setUnlocalizedName("rbmk_fuel_zfb_pu241")
         .setTextureName("hbm:rbmk_fuel_zfb_pu241");
      rbmk_fuel_zfb_am_mix = (ItemRBMKRod)new ItemRBMKRod(rbmk_pellet_zfb_am_mix)
         .setYield(5.0E7)
         .setStats(20.0)
         .setFunction(ItemRBMKRod.EnumBurnFunc.LINEAR)
         .setHeat(1.75)
         .setMeltingPoint(2744.0)
         .setTint(tintZirconium)
         .setUnlocalizedName("rbmk_fuel_zfb_am_mix")
         .setTextureName("hbm:rbmk_fuel_zfb_am_mix");
      rbmk_fuel_drx = (ItemRBMKRod)new ItemRBMKRod(rbmk_pellet_drx)
         .setYield(1.0E7)
         .setStats(1000.0, 10.0)
         .setFunction(ItemRBMKRod.EnumBurnFunc.QUADRATIC)
         .setHeat(0.1)
         .setMeltingPoint(100000.0)
         .setTint(tintDRX)
         .setUnlocalizedName("rbmk_fuel_drx")
         .setTextureName("hbm:rbmk_fuel_drx");
      rbmk_fuel_test = (ItemRBMKRod)new ItemRBMKRod("THE VOICES")
         .setYield(1000000.0)
         .setStats(100.0)
         .setFunction(ItemRBMKRod.EnumBurnFunc.EXPERIMENTAL)
         .setHeat(1.0)
         .setMeltingPoint(100000.0)
         .setUnlocalizedName("rbmk_fuel_test")
         .setTextureName("hbm:rbmk_fuel_test");
      watz_pellet = new ItemWatzPellet().setUnlocalizedName("watz_pellet").setTextureName("hbm:watz_pellet");
      watz_pellet_depleted = new ItemWatzPellet().setUnlocalizedName("watz_pellet_depleted").setTextureName("hbm:watz_pellet");
      icf_pellet_empty = new Item().setUnlocalizedName("icf_pellet_empty").setCreativeTab(MainRegistry.controlTab).setTextureName("hbm:icf_pellet_empty");
      icf_pellet = new ItemICFPellet().setUnlocalizedName("icf_pellet").setCreativeTab(MainRegistry.controlTab).setTextureName("hbm:icf_pellet");
      icf_pellet_depleted = new Item()
         .setUnlocalizedName("icf_pellet_depleted")
         .setCreativeTab(MainRegistry.controlTab)
         .setMaxStackSize(1)
         .setTextureName("hbm:icf_pellet_depleted");
      trinitite = new ItemNuclearWaste().setUnlocalizedName("trinitite").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:trinitite");
      nuclear_waste_long = new ItemWasteLong()
         .setUnlocalizedName("nuclear_waste_long")
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:nuclear_waste_long");
      nuclear_waste_long_tiny = new ItemWasteLong()
         .setUnlocalizedName("nuclear_waste_long_tiny")
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:nuclear_waste_long_tiny");
      nuclear_waste_short = new ItemWasteShort()
         .setUnlocalizedName("nuclear_waste_short")
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:nuclear_waste_short");
      nuclear_waste_short_tiny = new ItemWasteShort()
         .setUnlocalizedName("nuclear_waste_short_tiny")
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:nuclear_waste_short_tiny");
      nuclear_waste_long_depleted = new ItemWasteLong()
         .setUnlocalizedName("nuclear_waste_long_depleted")
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:nuclear_waste_long_depleted");
      nuclear_waste_long_depleted_tiny = new ItemWasteLong()
         .setUnlocalizedName("nuclear_waste_long_depleted_tiny")
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:nuclear_waste_long_depleted_tiny");
      nuclear_waste_short_depleted = new ItemWasteShort()
         .setUnlocalizedName("nuclear_waste_short_depleted")
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:nuclear_waste_short_depleted");
      nuclear_waste_short_depleted_tiny = new ItemWasteShort()
         .setUnlocalizedName("nuclear_waste_short_depleted_tiny")
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:nuclear_waste_short_depleted_tiny");
      nuclear_waste = new ItemNuclearWaste().setUnlocalizedName("nuclear_waste").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:nuclear_waste");
      nuclear_waste_tiny = new ItemNuclearWaste()
         .setUnlocalizedName("nuclear_waste_tiny")
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:nuclear_waste_tiny");
      nuclear_waste_vitrified = new ItemNuclearWaste()
         .setUnlocalizedName("nuclear_waste_vitrified")
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:nuclear_waste_vitrified");
      nuclear_waste_vitrified_tiny = new ItemNuclearWaste()
         .setUnlocalizedName("nuclear_waste_vitrified_tiny")
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:nuclear_waste_vitrified_tiny");
      scrap_plastic = new ItemPlasticScrap().setUnlocalizedName("scrap_plastic").setTextureName("hbm:scrap_plastic");
      scrap = new Item().setUnlocalizedName("scrap").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:scrap");
      scrap_oil = new Item().setUnlocalizedName("scrap_oil").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:scrap_oil");
      scrap_nuclear = new Item().setUnlocalizedName("scrap_nuclear").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:scrap_nuclear");
      containment_box = new ItemLeadBox()
         .setUnlocalizedName("containment_box")
         .setCreativeTab(MainRegistry.consumableTab)
         .setTextureName("hbm:containment_box");
      plastic_bag = new ItemPlasticBag().setUnlocalizedName("plastic_bag").setCreativeTab(MainRegistry.consumableTab).setTextureName("hbm:plastic_bag");
      ammo_bag = new ItemAmmoBag().setUnlocalizedName("ammo_bag").setCreativeTab(MainRegistry.consumableTab).setTextureName("hbm:ammo_bag");
      ammo_bag_infinite = new ItemAmmoBag()
         .setUnlocalizedName("ammo_bag_infinite")
         .setCreativeTab(MainRegistry.consumableTab)
         .setTextureName("hbm:ammo_bag_infinite");
      casing_bag = new ItemCasingBag().setUnlocalizedName("casing_bag").setCreativeTab(MainRegistry.consumableTab).setTextureName("hbm:casing_bag");
      debris_graphite = new Item().setUnlocalizedName("debris_graphite").setCreativeTab(MainRegistry.controlTab).setTextureName("hbm:debris_graphite");
      debris_metal = new Item().setUnlocalizedName("debris_metal").setCreativeTab(MainRegistry.controlTab).setTextureName("hbm:debris_metal");
      debris_fuel = new Item().setUnlocalizedName("debris_fuel").setCreativeTab(MainRegistry.controlTab).setTextureName("hbm:debris_fuel");
      debris_concrete = new Item().setUnlocalizedName("debris_concrete").setCreativeTab(MainRegistry.controlTab).setTextureName("hbm:debris_concrete");
      debris_exchanger = new Item().setUnlocalizedName("debris_exchanger").setCreativeTab(MainRegistry.controlTab).setTextureName("hbm:debris_exchanger");
      debris_shrapnel = new Item().setUnlocalizedName("debris_shrapnel").setCreativeTab(MainRegistry.controlTab).setTextureName("hbm:debris_shrapnel");
      debris_element = new Item().setUnlocalizedName("debris_element").setCreativeTab(MainRegistry.controlTab).setTextureName("hbm:debris_element");
      pellet_cluster = new ItemCustomLore().setUnlocalizedName("pellet_cluster").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:pellet_cluster");
      powder_fire = new ItemCustomLore().setUnlocalizedName("powder_fire").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:powder_red_phosphorus");
      powder_ice = new ItemCustomLore().setUnlocalizedName("powder_ice").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:powder_ice");
      powder_poison = new ItemCustomLore().setUnlocalizedName("powder_poison").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:powder_poison");
      powder_thermite = new ItemCustomLore().setUnlocalizedName("powder_thermite").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:powder_thermite");
      cordite = new Item().setUnlocalizedName("cordite").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:cordite");
      ballistite = new Item().setUnlocalizedName("ballistite").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:ballistite");
      ball_dynamite = new Item().setUnlocalizedName("ball_dynamite").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:ball_dynamite");
      ball_tnt = new Item().setUnlocalizedName("ball_tnt").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:ball_tnt");
      ball_tatb = new Item().setUnlocalizedName("ball_tatb").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:ball_tatb");
      ball_fireclay = new Item().setUnlocalizedName("ball_fireclay").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:ball_fireclay");
      pellet_gas = new ItemCustomLore().setUnlocalizedName("pellet_gas").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:pellet_gas");
      magnetron = new ItemCustomLore().setUnlocalizedName("magnetron").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:magnetron_alt");
      pellet_buckshot = new Item().setUnlocalizedName("pellet_buckshot").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:pellets_lead");
      pellet_charged = new Item().setUnlocalizedName("pellet_charged").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:pellets_charged");
      rangefinder = new ItemRangefinder()
         .setUnlocalizedName("rangefinder")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.missileTab)
         .setTextureName("hbm:rangefinder");
      designator = new ItemDesingator()
         .setUnlocalizedName("designator")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.missileTab)
         .setTextureName("hbm:designator");
      designator_range = new ItemDesingatorRange()
         .setUnlocalizedName("designator_range")
         .setFull3D()
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.missileTab)
         .setTextureName("hbm:designator_range_alt");
      designator_manual = new ItemDesingatorManual()
         .setUnlocalizedName("designator_manual")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.missileTab)
         .setTextureName("hbm:designator_manual");
      designator_arty_range = new ItemDesignatorArtyRange()
         .setUnlocalizedName("designator_arty_range")
         .setCreativeTab(MainRegistry.missileTab)
         .setTextureName("hbm:designator_arty_range");
      launch_code_piece = new Item()
         .setUnlocalizedName("launch_code_piece")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:launch_code_piece");
      launch_code = new Item().setUnlocalizedName("launch_code").setMaxStackSize(1).setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:launch_code");
      launch_key = new Item().setUnlocalizedName("launch_key").setMaxStackSize(1).setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:launch_key");
      missile_assembly = new Item()
         .setUnlocalizedName("missile_assembly")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:missile_assembly");
      missile_generic = new ItemMissile(ItemMissile.MissileFormFactor.V2, ItemMissile.MissileTier.TIER1)
         .setUnlocalizedName("missile_generic")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.missileTab)
         .setTextureName("hbm:missile_generic");
      missile_anti_ballistic = new ItemMissile(ItemMissile.MissileFormFactor.ABM, ItemMissile.MissileTier.TIER1)
         .setUnlocalizedName("missile_anti_ballistic")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.missileTab)
         .setTextureName("hbm:missile_anti_ballistic");
      missile_incendiary = new ItemMissile(ItemMissile.MissileFormFactor.V2, ItemMissile.MissileTier.TIER1)
         .setUnlocalizedName("missile_incendiary")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.missileTab)
         .setTextureName("hbm:missile_incendiary");
      missile_cluster = new ItemMissile(ItemMissile.MissileFormFactor.V2, ItemMissile.MissileTier.TIER1)
         .setUnlocalizedName("missile_cluster")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.missileTab)
         .setTextureName("hbm:missile_cluster");
      missile_buster = new ItemMissile(ItemMissile.MissileFormFactor.V2, ItemMissile.MissileTier.TIER1)
         .setUnlocalizedName("missile_buster")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.missileTab)
         .setTextureName("hbm:missile_buster");
      missile_decoy = new ItemMissile(ItemMissile.MissileFormFactor.V2, ItemMissile.MissileTier.TIER1)
         .setUnlocalizedName("missile_decoy")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.missileTab)
         .setTextureName("hbm:missile_decoy");
      missile_strong = new ItemMissile(ItemMissile.MissileFormFactor.STRONG, ItemMissile.MissileTier.TIER2)
         .setUnlocalizedName("missile_strong")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.missileTab)
         .setTextureName("hbm:missile_strong");
      missile_incendiary_strong = new ItemMissile(ItemMissile.MissileFormFactor.STRONG, ItemMissile.MissileTier.TIER2)
         .setUnlocalizedName("missile_incendiary_strong")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.missileTab)
         .setTextureName("hbm:missile_incendiary_strong");
      missile_cluster_strong = new ItemMissile(ItemMissile.MissileFormFactor.STRONG, ItemMissile.MissileTier.TIER2)
         .setUnlocalizedName("missile_cluster_strong")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.missileTab)
         .setTextureName("hbm:missile_cluster_strong");
      missile_buster_strong = new ItemMissile(ItemMissile.MissileFormFactor.STRONG, ItemMissile.MissileTier.TIER2)
         .setUnlocalizedName("missile_buster_strong")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.missileTab)
         .setTextureName("hbm:missile_buster_strong");
      missile_emp_strong = new ItemMissile(ItemMissile.MissileFormFactor.STRONG, ItemMissile.MissileTier.TIER2)
         .setUnlocalizedName("missile_emp_strong")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.missileTab)
         .setTextureName("hbm:missile_emp_strong");
      missile_burst = new ItemMissile(ItemMissile.MissileFormFactor.HUGE, ItemMissile.MissileTier.TIER3)
         .setUnlocalizedName("missile_burst")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.missileTab)
         .setTextureName("hbm:missile_burst");
      missile_inferno = new ItemMissile(ItemMissile.MissileFormFactor.HUGE, ItemMissile.MissileTier.TIER3)
         .setUnlocalizedName("missile_inferno")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.missileTab)
         .setTextureName("hbm:missile_inferno");
      missile_rain = new ItemMissile(ItemMissile.MissileFormFactor.HUGE, ItemMissile.MissileTier.TIER3)
         .setUnlocalizedName("missile_rain")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.missileTab)
         .setTextureName("hbm:missile_rain");
      missile_drill = new ItemMissile(ItemMissile.MissileFormFactor.HUGE, ItemMissile.MissileTier.TIER3)
         .setUnlocalizedName("missile_drill")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.missileTab)
         .setTextureName("hbm:missile_drill");
      missile_nuclear = new ItemMissile(ItemMissile.MissileFormFactor.ATLAS, ItemMissile.MissileTier.TIER4)
         .setUnlocalizedName("missile_nuclear")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.missileTab)
         .setTextureName("hbm:missile_nuclear");
      missile_nuclear_cluster = new ItemMissile(ItemMissile.MissileFormFactor.ATLAS, ItemMissile.MissileTier.TIER4)
         .setUnlocalizedName("missile_nuclear_cluster")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.missileTab)
         .setTextureName("hbm:missile_nuclear_cluster");
      missile_volcano = new ItemMissile(ItemMissile.MissileFormFactor.ATLAS, ItemMissile.MissileTier.TIER4)
         .setUnlocalizedName("missile_volcano")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.missileTab)
         .setTextureName("hbm:missile_volcano");
      missile_doomsday = new ItemMissile(ItemMissile.MissileFormFactor.ATLAS, ItemMissile.MissileTier.TIER4)
         .setUnlocalizedName("missile_doomsday")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.missileTab)
         .setTextureName("hbm:missile_doomsday");
      missile_doomsday_rusted = new ItemMissile(ItemMissile.MissileFormFactor.ATLAS, ItemMissile.MissileTier.TIER4)
         .notLaunchable()
         .setUnlocalizedName("missile_doomsday_rusted")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.missileTab)
         .setTextureName("hbm:missile_doomsday");
      missile_taint = new ItemMissile(ItemMissile.MissileFormFactor.MICRO, ItemMissile.MissileTier.TIER0)
         .setUnlocalizedName("missile_taint")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.missileTab)
         .setTextureName("hbm:missile_taint");
      missile_micro = new ItemMissile(ItemMissile.MissileFormFactor.MICRO, ItemMissile.MissileTier.TIER0)
         .setUnlocalizedName("missile_micro")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.missileTab)
         .setTextureName("hbm:missile_micro");
      missile_bhole = new ItemMissile(ItemMissile.MissileFormFactor.MICRO, ItemMissile.MissileTier.TIER0)
         .setUnlocalizedName("missile_bhole")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.missileTab)
         .setTextureName("hbm:missile_bhole");
      missile_schrabidium = new ItemMissile(ItemMissile.MissileFormFactor.MICRO, ItemMissile.MissileTier.TIER0)
         .setUnlocalizedName("missile_schrabidium")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.missileTab)
         .setTextureName("hbm:missile_schrabidium");
      missile_emp = new ItemMissile(ItemMissile.MissileFormFactor.MICRO, ItemMissile.MissileTier.TIER0)
         .setUnlocalizedName("missile_emp")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.missileTab)
         .setTextureName("hbm:missile_emp");
      missile_shuttle = new ItemMissile(ItemMissile.MissileFormFactor.OTHER, ItemMissile.MissileTier.TIER3, ItemMissile.MissileFuel.KEROSENE_PEROXIDE)
         .setUnlocalizedName("missile_shuttle")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.missileTab)
         .setTextureName("hbm:missile_shuttle");
      missile_stealth = new ItemMissile(ItemMissile.MissileFormFactor.STRONG, ItemMissile.MissileTier.TIER1)
         .setUnlocalizedName("missile_stealth")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.missileTab)
         .setTextureName("hbm:missile_stealth");
      missile_test = new ItemMissile(ItemMissile.MissileFormFactor.MICRO, ItemMissile.MissileTier.TIER0)
         .setUnlocalizedName("missile_test")
         .setMaxStackSize(1)
         .setCreativeTab(null)
         .setTextureName("hbm:missile_micro");
      missile_soyuz = new ItemSoyuz()
         .setUnlocalizedName("missile_soyuz")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.missileTab)
         .setTextureName("hbm:soyuz");
      missile_soyuz_lander = new ItemCustomLore()
         .setUnlocalizedName("missile_soyuz_lander")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.missileTab)
         .setTextureName("hbm:soyuz_lander");
      missile_lambda = new Item()
         .setUnlocalizedName("missile_lambda")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.missileTab)
         .setTextureName("hbm:lambda_rocket");
      missile_custom = new ItemCustomMissile()
         .setUnlocalizedName("missile_custom")
         .setMaxStackSize(1)
         .setCreativeTab(null)
         .setTextureName("hbm:missile_custom");
      satellite = new ItemSatellite()
         .setUnlocalizedName("satellite")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.missileTab)
         .setTextureName("hbm:satellite");
      orbital_assembly = new ItemOrbitalAssembly()
         .setUnlocalizedName("orbital_assembly")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:orbital_assembly");
      sat_mapper = new ItemSatChip().setUnlocalizedName("sat_mapper").setMaxStackSize(1).setCreativeTab(null).setTextureName("hbm:sat_mapper");
      sat_scanner = new ItemSatChip().setUnlocalizedName("sat_scanner").setMaxStackSize(1).setCreativeTab(null).setTextureName("hbm:sat_scanner");
      sat_radar = new ItemSatChip().setUnlocalizedName("sat_radar").setMaxStackSize(1).setCreativeTab(null).setTextureName("hbm:sat_radar");
      sat_laser = new ItemSatChip().setUnlocalizedName("sat_laser").setMaxStackSize(1).setCreativeTab(null).setTextureName("hbm:sat_laser");
      sat_foeq = new ItemSatChip().setUnlocalizedName("sat_foeq").setMaxStackSize(1).setCreativeTab(null).setTextureName("hbm:sat_foeq");
      sat_resonator = new ItemSatChip().setUnlocalizedName("sat_resonator").setMaxStackSize(1).setCreativeTab(null).setTextureName("hbm:sat_resonator");
      sat_miner = new ItemSatChip().setUnlocalizedName("sat_miner").setMaxStackSize(1).setCreativeTab(null).setTextureName("hbm:sat_miner");
      sat_lunar_miner = new ItemSatChip().setUnlocalizedName("sat_lunar_miner").setMaxStackSize(1).setCreativeTab(null).setTextureName("hbm:sat_lunar_miner");
      sat_gerald = new ItemSatChip()
         .setUnlocalizedName("sat_gerald")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.missileTab)
         .setTextureName("hbm:sat_gerald");
      sat_chip = new ItemSatChip().setUnlocalizedName("sat_chip").setMaxStackSize(1).setCreativeTab(MainRegistry.missileTab).setTextureName("hbm:sat_chip");
      sat_coord = new ItemSatInterface()
         .setUnlocalizedName("sat_coord")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.missileTab)
         .setTextureName("hbm:sat_coord");
      sat_designator = new ItemSatDesignator()
         .setUnlocalizedName("sat_designator")
         .setFull3D()
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.missileTab)
         .setTextureName("hbm:sat_designator");
      sat_relay = new ItemSatChip().setUnlocalizedName("sat_relay").setMaxStackSize(1).setCreativeTab(MainRegistry.missileTab).setTextureName("hbm:sat_relay");
      mp_thruster_10_kerosene = new ItemCustomMissilePart()
         .makeThruster(ItemCustomMissilePart.FuelType.KEROSENE, 1.0F, 1.5F, ItemCustomMissilePart.PartSize.SIZE_10)
         .setHealth(10.0F)
         .setUnlocalizedName("mp_thruster_10_kerosene");
      mp_thruster_10_solid = new ItemCustomMissilePart()
         .makeThruster(ItemCustomMissilePart.FuelType.SOLID, 1.0F, 1.5F, ItemCustomMissilePart.PartSize.SIZE_10)
         .setHealth(15.0F)
         .setUnlocalizedName("mp_thruster_10_solid");
      mp_thruster_10_xenon = new ItemCustomMissilePart()
         .makeThruster(ItemCustomMissilePart.FuelType.XENON, 1.0F, 1.5F, ItemCustomMissilePart.PartSize.SIZE_10)
         .setHealth(5.0F)
         .setUnlocalizedName("mp_thruster_10_xenon");
      mp_thruster_15_kerosene = new ItemCustomMissilePart()
         .makeThruster(ItemCustomMissilePart.FuelType.KEROSENE, 1.0F, 7.5F, ItemCustomMissilePart.PartSize.SIZE_15)
         .setHealth(15.0F)
         .setUnlocalizedName("mp_thruster_15_kerosene");
      mp_thruster_15_kerosene_dual = new ItemCustomMissilePart()
         .makeThruster(ItemCustomMissilePart.FuelType.KEROSENE, 1.0F, 2.5F, ItemCustomMissilePart.PartSize.SIZE_15)
         .setHealth(15.0F)
         .setUnlocalizedName("mp_thruster_15_kerosene_dual");
      mp_thruster_15_kerosene_triple = new ItemCustomMissilePart()
         .makeThruster(ItemCustomMissilePart.FuelType.KEROSENE, 1.0F, 5.0F, ItemCustomMissilePart.PartSize.SIZE_15)
         .setHealth(15.0F)
         .setUnlocalizedName("mp_thruster_15_kerosene_triple");
      mp_thruster_15_solid = new ItemCustomMissilePart()
         .makeThruster(ItemCustomMissilePart.FuelType.SOLID, 1.0F, 5.0F, ItemCustomMissilePart.PartSize.SIZE_15)
         .setHealth(20.0F)
         .setUnlocalizedName("mp_thruster_15_solid");
      mp_thruster_15_solid_hexdecuple = new ItemCustomMissilePart()
         .makeThruster(ItemCustomMissilePart.FuelType.SOLID, 1.0F, 5.0F, ItemCustomMissilePart.PartSize.SIZE_15)
         .setHealth(25.0F)
         .setRarity(ItemCustomMissilePart.Rarity.UNCOMMON)
         .setUnlocalizedName("mp_thruster_15_solid_hexdecuple");
      mp_thruster_15_hydrogen = new ItemCustomMissilePart()
         .makeThruster(ItemCustomMissilePart.FuelType.HYDROGEN, 1.0F, 7.5F, ItemCustomMissilePart.PartSize.SIZE_15)
         .setHealth(20.0F)
         .setUnlocalizedName("mp_thruster_15_hydrogen");
      mp_thruster_15_hydrogen_dual = new ItemCustomMissilePart()
         .makeThruster(ItemCustomMissilePart.FuelType.HYDROGEN, 1.0F, 2.5F, ItemCustomMissilePart.PartSize.SIZE_15)
         .setHealth(15.0F)
         .setUnlocalizedName("mp_thruster_15_hydrogen_dual");
      mp_thruster_15_balefire_short = new ItemCustomMissilePart()
         .makeThruster(ItemCustomMissilePart.FuelType.BALEFIRE, 1.0F, 5.0F, ItemCustomMissilePart.PartSize.SIZE_15)
         .setHealth(25.0F)
         .setUnlocalizedName("mp_thruster_15_balefire_short");
      mp_thruster_15_balefire = new ItemCustomMissilePart()
         .makeThruster(ItemCustomMissilePart.FuelType.BALEFIRE, 1.0F, 5.0F, ItemCustomMissilePart.PartSize.SIZE_15)
         .setHealth(25.0F)
         .setUnlocalizedName("mp_thruster_15_balefire");
      mp_thruster_15_balefire_large = new ItemCustomMissilePart()
         .makeThruster(ItemCustomMissilePart.FuelType.BALEFIRE, 1.0F, 7.5F, ItemCustomMissilePart.PartSize.SIZE_15)
         .setHealth(35.0F)
         .setUnlocalizedName("mp_thruster_15_balefire_large");
      mp_thruster_15_balefire_large_rad = new ItemCustomMissilePart()
         .makeThruster(ItemCustomMissilePart.FuelType.BALEFIRE, 1.0F, 7.5F, ItemCustomMissilePart.PartSize.SIZE_15)
         .setAuthor("The Master")
         .setHealth(35.0F)
         .setRarity(ItemCustomMissilePart.Rarity.UNCOMMON)
         .setUnlocalizedName("mp_thruster_15_balefire_large_rad");
      mp_thruster_20_kerosene = new ItemCustomMissilePart()
         .makeThruster(ItemCustomMissilePart.FuelType.KEROSENE, 1.0F, 100.0F, ItemCustomMissilePart.PartSize.SIZE_20)
         .setHealth(30.0F)
         .setUnlocalizedName("mp_thruster_20_kerosene");
      mp_thruster_20_kerosene_dual = new ItemCustomMissilePart()
         .makeThruster(ItemCustomMissilePart.FuelType.KEROSENE, 1.0F, 100.0F, ItemCustomMissilePart.PartSize.SIZE_20)
         .setHealth(30.0F)
         .setUnlocalizedName("mp_thruster_20_kerosene_dual");
      mp_thruster_20_kerosene_triple = new ItemCustomMissilePart()
         .makeThruster(ItemCustomMissilePart.FuelType.KEROSENE, 1.0F, 100.0F, ItemCustomMissilePart.PartSize.SIZE_20)
         .setHealth(30.0F)
         .setUnlocalizedName("mp_thruster_20_kerosene_triple");
      mp_thruster_20_solid = new ItemCustomMissilePart()
         .makeThruster(ItemCustomMissilePart.FuelType.SOLID, 1.0F, 100.0F, ItemCustomMissilePart.PartSize.SIZE_20)
         .setHealth(35.0F)
         .setWittyText("It's basically just a big hole at the end of the fuel tank.")
         .setUnlocalizedName("mp_thruster_20_solid");
      mp_thruster_20_solid_multi = new ItemCustomMissilePart()
         .makeThruster(ItemCustomMissilePart.FuelType.SOLID, 1.0F, 100.0F, ItemCustomMissilePart.PartSize.SIZE_20)
         .setHealth(35.0F)
         .setUnlocalizedName("mp_thruster_20_solid_multi");
      mp_thruster_20_solid_multier = new ItemCustomMissilePart()
         .makeThruster(ItemCustomMissilePart.FuelType.SOLID, 1.0F, 100.0F, ItemCustomMissilePart.PartSize.SIZE_20)
         .setHealth(35.0F)
         .setWittyText("Did I miscount? Hope not.")
         .setUnlocalizedName("mp_thruster_20_solid_multier");
      mp_stability_10_flat = new ItemCustomMissilePart()
         .makeStability(0.5F, ItemCustomMissilePart.PartSize.SIZE_10)
         .setHealth(10.0F)
         .setUnlocalizedName("mp_stability_10_flat");
      mp_stability_10_cruise = new ItemCustomMissilePart()
         .makeStability(0.25F, ItemCustomMissilePart.PartSize.SIZE_10)
         .setHealth(5.0F)
         .setUnlocalizedName("mp_stability_10_cruise");
      mp_stability_10_space = new ItemCustomMissilePart()
         .makeStability(0.35F, ItemCustomMissilePart.PartSize.SIZE_10)
         .setHealth(5.0F)
         .setRarity(ItemCustomMissilePart.Rarity.COMMON)
         .setWittyText("Standing there alone, the ship is waiting / All systems are go, are you sure?")
         .setUnlocalizedName("mp_stability_10_space");
      mp_stability_15_flat = new ItemCustomMissilePart()
         .makeStability(0.5F, ItemCustomMissilePart.PartSize.SIZE_15)
         .setHealth(10.0F)
         .setUnlocalizedName("mp_stability_15_flat");
      mp_stability_15_thin = new ItemCustomMissilePart()
         .makeStability(0.35F, ItemCustomMissilePart.PartSize.SIZE_15)
         .setHealth(5.0F)
         .setUnlocalizedName("mp_stability_15_thin");
      mp_stability_15_soyuz = new ItemCustomMissilePart()
         .makeStability(0.25F, ItemCustomMissilePart.PartSize.SIZE_15)
         .setHealth(15.0F)
         .setRarity(ItemCustomMissilePart.Rarity.COMMON)
         .setWittyText("\u0421\u043e\u044e\u0437!")
         .setUnlocalizedName("mp_stability_15_soyuz");
      mp_stability_20_flat = new ItemCustomMissilePart().makeStability(0.5F, ItemCustomMissilePart.PartSize.SIZE_20).setUnlocalizedName("mp_s_20");
      mp_fuselage_10_kerosene = new ItemCustomMissilePart()
         .makeFuselage(ItemCustomMissilePart.FuelType.KEROSENE, 2500.0F, ItemCustomMissilePart.PartSize.SIZE_10, ItemCustomMissilePart.PartSize.SIZE_10)
         .setAuthor("Hoboy")
         .setHealth(20.0F)
         .setUnlocalizedName("mp_fuselage_10_kerosene");
      mp_fuselage_10_kerosene_camo = ((ItemCustomMissilePart)mp_fuselage_10_kerosene)
         .copy()
         .setRarity(ItemCustomMissilePart.Rarity.COMMON)
         .setTitle("Camo")
         .setUnlocalizedName("mp_fuselage_10_kerosene_camo");
      mp_fuselage_10_kerosene_desert = ((ItemCustomMissilePart)mp_fuselage_10_kerosene)
         .copy()
         .setRarity(ItemCustomMissilePart.Rarity.COMMON)
         .setTitle("Desert Camo")
         .setUnlocalizedName("mp_fuselage_10_kerosene_desert");
      mp_fuselage_10_kerosene_sky = ((ItemCustomMissilePart)mp_fuselage_10_kerosene)
         .copy()
         .setRarity(ItemCustomMissilePart.Rarity.COMMON)
         .setTitle("Sky Camo")
         .setUnlocalizedName("mp_fuselage_10_kerosene_sky");
      mp_fuselage_10_kerosene_flames = ((ItemCustomMissilePart)mp_fuselage_10_kerosene)
         .copy()
         .setRarity(ItemCustomMissilePart.Rarity.UNCOMMON)
         .setTitle("Sick Flames")
         .setUnlocalizedName("mp_fuselage_10_kerosene_flames");
      mp_fuselage_10_kerosene_insulation = ((ItemCustomMissilePart)mp_fuselage_10_kerosene)
         .copy()
         .setRarity(ItemCustomMissilePart.Rarity.COMMON)
         .setTitle("Orange Insulation")
         .setHealth(25.0F)
         .setUnlocalizedName("mp_fuselage_10_kerosene_insulation");
      mp_fuselage_10_kerosene_sleek = ((ItemCustomMissilePart)mp_fuselage_10_kerosene)
         .copy()
         .setRarity(ItemCustomMissilePart.Rarity.RARE)
         .setTitle("IF-R&D")
         .setHealth(35.0F)
         .setUnlocalizedName("mp_fuselage_10_kerosene_sleek");
      mp_fuselage_10_kerosene_metal = ((ItemCustomMissilePart)mp_fuselage_10_kerosene)
         .copy()
         .setRarity(ItemCustomMissilePart.Rarity.UNCOMMON)
         .setTitle("Bolted Metal")
         .setHealth(30.0F)
         .setAuthor("Hoboy")
         .setUnlocalizedName("mp_fuselage_10_kerosene_metal");
      mp_fuselage_10_kerosene_taint = ((ItemCustomMissilePart)mp_fuselage_10_kerosene)
         .copy()
         .setRarity(ItemCustomMissilePart.Rarity.UNCOMMON)
         .setAuthor("Sam")
         .setTitle("Tainted")
         .setUnlocalizedName("mp_fuselage_10_kerosene_taint");
      mp_fuselage_10_solid = new ItemCustomMissilePart()
         .makeFuselage(ItemCustomMissilePart.FuelType.SOLID, 2500.0F, ItemCustomMissilePart.PartSize.SIZE_10, ItemCustomMissilePart.PartSize.SIZE_10)
         .setHealth(25.0F)
         .setUnlocalizedName("mp_fuselage_10_solid");
      mp_fuselage_10_solid_flames = ((ItemCustomMissilePart)mp_fuselage_10_solid)
         .copy()
         .setRarity(ItemCustomMissilePart.Rarity.UNCOMMON)
         .setTitle("Sick Flames")
         .setUnlocalizedName("mp_fuselage_10_solid_flames");
      mp_fuselage_10_solid_insulation = ((ItemCustomMissilePart)mp_fuselage_10_solid)
         .copy()
         .setRarity(ItemCustomMissilePart.Rarity.COMMON)
         .setTitle("Orange Insulation")
         .setHealth(30.0F)
         .setUnlocalizedName("mp_fuselage_10_solid_insulation");
      mp_fuselage_10_solid_sleek = ((ItemCustomMissilePart)mp_fuselage_10_solid)
         .copy()
         .setRarity(ItemCustomMissilePart.Rarity.RARE)
         .setTitle("IF-R&D")
         .setHealth(35.0F)
         .setUnlocalizedName("mp_fuselage_10_solid_sleek");
      mp_fuselage_10_solid_soviet_glory = ((ItemCustomMissilePart)mp_fuselage_10_solid)
         .copy()
         .setRarity(ItemCustomMissilePart.Rarity.EPIC)
         .setAuthor("Hoboy")
         .setHealth(35.0F)
         .setTitle("Soviet Glory")
         .setUnlocalizedName("mp_fuselage_10_solid_soviet_glory");
      mp_fuselage_10_solid_cathedral = ((ItemCustomMissilePart)mp_fuselage_10_solid)
         .copy()
         .setRarity(ItemCustomMissilePart.Rarity.RARE)
         .setAuthor("Satan")
         .setTitle("Unholy Cathedral")
         .setWittyText("Quakeesque!")
         .setUnlocalizedName("mp_fuselage_10_solid_cathedral");
      mp_fuselage_10_solid_moonlit = ((ItemCustomMissilePart)mp_fuselage_10_solid)
         .copy()
         .setRarity(ItemCustomMissilePart.Rarity.UNCOMMON)
         .setAuthor("The Master & Hoboy")
         .setTitle("Moonlit")
         .setUnlocalizedName("mp_fuselage_10_solid_moonlit");
      mp_fuselage_10_solid_battery = ((ItemCustomMissilePart)mp_fuselage_10_solid)
         .copy()
         .setRarity(ItemCustomMissilePart.Rarity.UNCOMMON)
         .setAuthor("wolfmonster222")
         .setHealth(30.0F)
         .setTitle("Ecstatic")
         .setWittyText("I got caught eating batteries again :(")
         .setUnlocalizedName("mp_fuselage_10_solid_battery");
      mp_fuselage_10_solid_duracell = ((ItemCustomMissilePart)mp_fuselage_10_solid)
         .copy()
         .setRarity(ItemCustomMissilePart.Rarity.RARE)
         .setAuthor("Hoboy")
         .setTitle("Duracell")
         .setHealth(30.0F)
         .setWittyText("The crunchiest battery on the market!")
         .setUnlocalizedName("mp_fuselage_10_solid_duracell");
      mp_fuselage_10_xenon = new ItemCustomMissilePart()
         .makeFuselage(ItemCustomMissilePart.FuelType.XENON, 5000.0F, ItemCustomMissilePart.PartSize.SIZE_10, ItemCustomMissilePart.PartSize.SIZE_10)
         .setHealth(20.0F)
         .setUnlocalizedName("mp_fuselage_10_xenon");
      mp_fuselage_10_xenon_bhole = ((ItemCustomMissilePart)mp_fuselage_10_xenon)
         .copy()
         .setRarity(ItemCustomMissilePart.Rarity.RARE)
         .setAuthor("Sten89")
         .setTitle("Morceus-1457")
         .setUnlocalizedName("mp_fuselage_10_xenon_bhole");
      mp_fuselage_10_long_kerosene = new ItemCustomMissilePart()
         .makeFuselage(ItemCustomMissilePart.FuelType.KEROSENE, 5000.0F, ItemCustomMissilePart.PartSize.SIZE_10, ItemCustomMissilePart.PartSize.SIZE_10)
         .setAuthor("Hoboy")
         .setHealth(30.0F)
         .setUnlocalizedName("mp_fuselage_10_long_kerosene");
      mp_fuselage_10_long_kerosene_camo = ((ItemCustomMissilePart)mp_fuselage_10_long_kerosene)
         .copy()
         .setRarity(ItemCustomMissilePart.Rarity.COMMON)
         .setTitle("Camo")
         .setUnlocalizedName("mp_fuselage_10_long_kerosene_camo");
      mp_fuselage_10_long_kerosene_desert = ((ItemCustomMissilePart)mp_fuselage_10_long_kerosene)
         .copy()
         .setRarity(ItemCustomMissilePart.Rarity.COMMON)
         .setTitle("Desert Camo")
         .setUnlocalizedName("mp_fuselage_10_long_kerosene_desert");
      mp_fuselage_10_long_kerosene_sky = ((ItemCustomMissilePart)mp_fuselage_10_long_kerosene)
         .copy()
         .setRarity(ItemCustomMissilePart.Rarity.COMMON)
         .setTitle("Sky Camo")
         .setUnlocalizedName("mp_fuselage_10_long_kerosene_sky");
      mp_fuselage_10_long_kerosene_flames = ((ItemCustomMissilePart)mp_fuselage_10_long_kerosene)
         .copy()
         .setRarity(ItemCustomMissilePart.Rarity.UNCOMMON)
         .setTitle("Sick Flames")
         .setUnlocalizedName("mp_fuselage_10_long_kerosene_flames");
      mp_fuselage_10_long_kerosene_insulation = ((ItemCustomMissilePart)mp_fuselage_10_long_kerosene)
         .copy()
         .setRarity(ItemCustomMissilePart.Rarity.COMMON)
         .setTitle("Orange Insulation")
         .setHealth(35.0F)
         .setUnlocalizedName("mp_fuselage_10_long_kerosene_insulation");
      mp_fuselage_10_long_kerosene_sleek = ((ItemCustomMissilePart)mp_fuselage_10_long_kerosene)
         .copy()
         .setRarity(ItemCustomMissilePart.Rarity.RARE)
         .setTitle("IF-R&D")
         .setHealth(40.0F)
         .setUnlocalizedName("mp_fuselage_10_long_kerosene_sleek");
      mp_fuselage_10_long_kerosene_metal = ((ItemCustomMissilePart)mp_fuselage_10_long_kerosene)
         .copy()
         .setRarity(ItemCustomMissilePart.Rarity.UNCOMMON)
         .setAuthor("Hoboy")
         .setHealth(35.0F)
         .setUnlocalizedName("mp_fuselage_10_long_kerosene_metal");
      mp_fuselage_10_long_kerosene_dash = ((ItemCustomMissilePart)mp_fuselage_10_long_kerosene)
         .copy()
         .setRarity(ItemCustomMissilePart.Rarity.EPIC)
         .setAuthor("Sam")
         .setTitle("Dash")
         .setWittyText("I wash my hands of it.")
         .setCreativeTab(null)
         .setUnlocalizedName("mp_fuselage_10_long_kerosene_dash");
      mp_fuselage_10_long_kerosene_taint = ((ItemCustomMissilePart)mp_fuselage_10_long_kerosene)
         .copy()
         .setRarity(ItemCustomMissilePart.Rarity.UNCOMMON)
         .setAuthor("Sam")
         .setTitle("Tainted")
         .setUnlocalizedName("mp_fuselage_10_long_kerosene_taint");
      mp_fuselage_10_long_kerosene_vap = ((ItemCustomMissilePart)mp_fuselage_10_long_kerosene)
         .copy()
         .setRarity(ItemCustomMissilePart.Rarity.EPIC)
         .setAuthor("VT-6/24")
         .setTitle("Minty Contrail")
         .setWittyText("Upper rivet!")
         .setUnlocalizedName("mp_fuselage_10_long_kerosene_vap");
      mp_fuselage_10_long_solid = new ItemCustomMissilePart()
         .makeFuselage(ItemCustomMissilePart.FuelType.SOLID, 5000.0F, ItemCustomMissilePart.PartSize.SIZE_10, ItemCustomMissilePart.PartSize.SIZE_10)
         .setHealth(35.0F)
         .setUnlocalizedName("mp_fuselage_10_long_solid");
      mp_fuselage_10_long_solid_flames = ((ItemCustomMissilePart)mp_fuselage_10_long_solid)
         .copy()
         .setRarity(ItemCustomMissilePart.Rarity.UNCOMMON)
         .setTitle("Sick Flames")
         .setUnlocalizedName("mp_fuselage_10_long_solid_flames");
      mp_fuselage_10_long_solid_insulation = ((ItemCustomMissilePart)mp_fuselage_10_long_solid)
         .copy()
         .setRarity(ItemCustomMissilePart.Rarity.COMMON)
         .setTitle("Orange Insulation")
         .setHealth(40.0F)
         .setUnlocalizedName("mp_fuselage_10_long_solid_insulation");
      mp_fuselage_10_long_solid_sleek = ((ItemCustomMissilePart)mp_fuselage_10_long_solid)
         .copy()
         .setRarity(ItemCustomMissilePart.Rarity.RARE)
         .setTitle("IF-R&D")
         .setHealth(45.0F)
         .setUnlocalizedName("mp_fuselage_10_long_solid_sleek");
      mp_fuselage_10_long_solid_soviet_glory = ((ItemCustomMissilePart)mp_fuselage_10_long_solid)
         .copy()
         .setRarity(ItemCustomMissilePart.Rarity.EPIC)
         .setAuthor("Hoboy")
         .setHealth(45.0F)
         .setTitle("Soviet Glory")
         .setWittyText("Fully Automated Luxury Gay Space Communism!")
         .setUnlocalizedName("mp_fuselage_10_long_solid_soviet_glory");
      mp_fuselage_10_long_solid_bullet = ((ItemCustomMissilePart)mp_fuselage_10_long_solid)
         .copy()
         .setRarity(ItemCustomMissilePart.Rarity.COMMON)
         .setAuthor("Sam")
         .setTitle("Bullet Bill")
         .setUnlocalizedName("mp_fuselage_10_long_solid_bullet");
      mp_fuselage_10_long_solid_silvermoonlight = ((ItemCustomMissilePart)mp_fuselage_10_long_solid)
         .copy()
         .setRarity(ItemCustomMissilePart.Rarity.UNCOMMON)
         .setAuthor("The Master")
         .setTitle("Silver Moonlight")
         .setUnlocalizedName("mp_fuselage_10_long_solid_silvermoonlight");
      mp_fuselage_10_15_kerosene = new ItemCustomMissilePart()
         .makeFuselage(ItemCustomMissilePart.FuelType.KEROSENE, 10000.0F, ItemCustomMissilePart.PartSize.SIZE_10, ItemCustomMissilePart.PartSize.SIZE_15)
         .setHealth(40.0F)
         .setUnlocalizedName("mp_fuselage_10_15_kerosene");
      mp_fuselage_10_15_solid = new ItemCustomMissilePart()
         .makeFuselage(ItemCustomMissilePart.FuelType.SOLID, 10000.0F, ItemCustomMissilePart.PartSize.SIZE_10, ItemCustomMissilePart.PartSize.SIZE_15)
         .setHealth(40.0F)
         .setUnlocalizedName("mp_fuselage_10_15_solid");
      mp_fuselage_10_15_hydrogen = new ItemCustomMissilePart()
         .makeFuselage(ItemCustomMissilePart.FuelType.HYDROGEN, 10000.0F, ItemCustomMissilePart.PartSize.SIZE_10, ItemCustomMissilePart.PartSize.SIZE_15)
         .setHealth(40.0F)
         .setUnlocalizedName("mp_fuselage_10_15_hydrogen");
      mp_fuselage_10_15_balefire = new ItemCustomMissilePart()
         .makeFuselage(ItemCustomMissilePart.FuelType.BALEFIRE, 10000.0F, ItemCustomMissilePart.PartSize.SIZE_10, ItemCustomMissilePart.PartSize.SIZE_15)
         .setHealth(40.0F)
         .setUnlocalizedName("mp_fuselage_10_15_balefire");
      mp_fuselage_15_kerosene = new ItemCustomMissilePart()
         .makeFuselage(ItemCustomMissilePart.FuelType.KEROSENE, 15000.0F, ItemCustomMissilePart.PartSize.SIZE_15, ItemCustomMissilePart.PartSize.SIZE_15)
         .setAuthor("Hoboy")
         .setHealth(50.0F)
         .setUnlocalizedName("mp_fuselage_15_kerosene");
      mp_fuselage_15_kerosene_camo = ((ItemCustomMissilePart)mp_fuselage_15_kerosene)
         .copy()
         .setRarity(ItemCustomMissilePart.Rarity.COMMON)
         .setTitle("Camo")
         .setUnlocalizedName("mp_fuselage_15_kerosene_camo");
      mp_fuselage_15_kerosene_desert = ((ItemCustomMissilePart)mp_fuselage_15_kerosene)
         .copy()
         .setRarity(ItemCustomMissilePart.Rarity.COMMON)
         .setTitle("Desert Camo")
         .setUnlocalizedName("mp_fuselage_15_kerosene_desert");
      mp_fuselage_15_kerosene_sky = ((ItemCustomMissilePart)mp_fuselage_15_kerosene)
         .copy()
         .setRarity(ItemCustomMissilePart.Rarity.COMMON)
         .setTitle("Sky Camo")
         .setUnlocalizedName("mp_fuselage_15_kerosene_sky");
      mp_fuselage_15_kerosene_insulation = ((ItemCustomMissilePart)mp_fuselage_15_kerosene)
         .copy()
         .setRarity(ItemCustomMissilePart.Rarity.COMMON)
         .setTitle("Orange Insulation")
         .setHealth(55.0F)
         .setWittyText("Rest in spaghetti Columbia :(")
         .setUnlocalizedName("mp_fuselage_15_kerosene_insulation");
      mp_fuselage_15_kerosene_metal = ((ItemCustomMissilePart)mp_fuselage_15_kerosene)
         .copy()
         .setRarity(ItemCustomMissilePart.Rarity.UNCOMMON)
         .setAuthor("Hoboy")
         .setTitle("Bolted Metal")
         .setHealth(60.0F)
         .setWittyText("Metal frame with metal plating reinforced with bolted metal sheets and metal.")
         .setUnlocalizedName("mp_fuselage_15_kerosene_metal");
      mp_fuselage_15_kerosene_decorated = ((ItemCustomMissilePart)mp_fuselage_15_kerosene)
         .copy()
         .setRarity(ItemCustomMissilePart.Rarity.UNCOMMON)
         .setAuthor("Hoboy")
         .setTitle("Decorated")
         .setHealth(60.0F)
         .setUnlocalizedName("mp_fuselage_15_kerosene_decorated");
      mp_fuselage_15_kerosene_steampunk = ((ItemCustomMissilePart)mp_fuselage_15_kerosene)
         .copy()
         .setRarity(ItemCustomMissilePart.Rarity.RARE)
         .setAuthor("Hoboy")
         .setTitle("Steampunk")
         .setHealth(60.0F)
         .setUnlocalizedName("mp_fuselage_15_kerosene_steampunk");
      mp_fuselage_15_kerosene_polite = ((ItemCustomMissilePart)mp_fuselage_15_kerosene)
         .copy()
         .setRarity(ItemCustomMissilePart.Rarity.LEGENDARY)
         .setAuthor("Hoboy")
         .setTitle("Polite")
         .setHealth(60.0F)
         .setUnlocalizedName("mp_fuselage_15_kerosene_polite");
      mp_fuselage_15_kerosene_blackjack = ((ItemCustomMissilePart)mp_fuselage_15_kerosene)
         .copy()
         .setRarity(ItemCustomMissilePart.Rarity.LEGENDARY)
         .setTitle("Queen Whiskey")
         .setHealth(100.0F)
         .setUnlocalizedName("mp_fuselage_15_kerosene_blackjack");
      mp_fuselage_15_kerosene_lambda = ((ItemCustomMissilePart)mp_fuselage_15_kerosene)
         .copy()
         .setRarity(ItemCustomMissilePart.Rarity.RARE)
         .setAuthor("VT-6/24")
         .setTitle("Lambda Complex")
         .setHealth(75.0F)
         .setWittyText("MAGNIFICENT MICROWAVE CASSEROLE")
         .setUnlocalizedName("mp_fuselage_15_kerosene_lambda");
      mp_fuselage_15_kerosene_minuteman = ((ItemCustomMissilePart)mp_fuselage_15_kerosene)
         .copy()
         .setRarity(ItemCustomMissilePart.Rarity.UNCOMMON)
         .setAuthor("Spexta")
         .setTitle("MX 1702")
         .setUnlocalizedName("mp_fuselage_15_kerosene_minuteman");
      mp_fuselage_15_kerosene_pip = ((ItemCustomMissilePart)mp_fuselage_15_kerosene)
         .copy()
         .setRarity(ItemCustomMissilePart.Rarity.EPIC)
         .setAuthor("The Doctor")
         .setTitle("LittlePip")
         .setWittyText("31!")
         .setCreativeTab(null)
         .setUnlocalizedName("mp_fuselage_15_kerosene_pip");
      mp_fuselage_15_kerosene_taint = ((ItemCustomMissilePart)mp_fuselage_15_kerosene)
         .copy()
         .setRarity(ItemCustomMissilePart.Rarity.UNCOMMON)
         .setAuthor("Sam")
         .setTitle("Tainted")
         .setWittyText("DUN-DUN!")
         .setUnlocalizedName("mp_fuselage_15_kerosene_taint");
      mp_fuselage_15_kerosene_yuck = ((ItemCustomMissilePart)mp_fuselage_15_kerosene)
         .copy()
         .setRarity(ItemCustomMissilePart.Rarity.EPIC)
         .setAuthor("Hoboy")
         .setTitle("Flesh")
         .setWittyText("Note: Never clean DNA vials with your own spit.")
         .setHealth(60.0F)
         .setUnlocalizedName("mp_fuselage_15_kerosene_yuck");
      mp_fuselage_15_solid = new ItemCustomMissilePart()
         .makeFuselage(ItemCustomMissilePart.FuelType.SOLID, 15000.0F, ItemCustomMissilePart.PartSize.SIZE_15, ItemCustomMissilePart.PartSize.SIZE_15)
         .setHealth(60.0F)
         .setUnlocalizedName("mp_fuselage_15_solid")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.missileTab)
         .setTextureName("hbm:mp_fuselage");
      mp_fuselage_15_solid_insulation = ((ItemCustomMissilePart)mp_fuselage_15_solid)
         .copy()
         .setRarity(ItemCustomMissilePart.Rarity.COMMON)
         .setTitle("Orange Insulation")
         .setHealth(65.0F)
         .setUnlocalizedName("mp_fuselage_15_solid_insulation");
      mp_fuselage_15_solid_desh = ((ItemCustomMissilePart)mp_fuselage_15_solid)
         .copy()
         .setRarity(ItemCustomMissilePart.Rarity.RARE)
         .setAuthor("Hoboy")
         .setTitle("Desh Plating")
         .setHealth(80.0F)
         .setUnlocalizedName("mp_fuselage_15_solid_desh");
      mp_fuselage_15_solid_soviet_glory = ((ItemCustomMissilePart)mp_fuselage_15_solid)
         .copy()
         .setRarity(ItemCustomMissilePart.Rarity.RARE)
         .setAuthor("Hoboy")
         .setTitle("Soviet Glory")
         .setHealth(70.0F)
         .setUnlocalizedName("mp_fuselage_15_solid_soviet_glory");
      mp_fuselage_15_solid_soviet_stank = ((ItemCustomMissilePart)mp_fuselage_15_solid)
         .copy()
         .setRarity(ItemCustomMissilePart.Rarity.EPIC)
         .setAuthor("Hoboy")
         .setTitle("Soviet Stank")
         .setHealth(15.0F)
         .setWittyText("Aged like a fine wine! Well, almost.")
         .setUnlocalizedName("mp_fuselage_15_solid_soviet_stank");
      mp_fuselage_15_solid_faust = ((ItemCustomMissilePart)mp_fuselage_15_solid)
         .copy()
         .setRarity(ItemCustomMissilePart.Rarity.LEGENDARY)
         .setAuthor("Dr.Nostalgia")
         .setTitle("Mighty Lauren")
         .setHealth(250.0F)
         .setWittyText("Welcome to Subway, may I take your order?")
         .setUnlocalizedName("mp_fuselage_15_solid_faust");
      mp_fuselage_15_solid_silvermoonlight = ((ItemCustomMissilePart)mp_fuselage_15_solid)
         .copy()
         .setRarity(ItemCustomMissilePart.Rarity.UNCOMMON)
         .setAuthor("The Master")
         .setTitle("Silver Moonlight")
         .setUnlocalizedName("mp_fuselage_15_solid_silvermoonlight");
      mp_fuselage_15_solid_snowy = ((ItemCustomMissilePart)mp_fuselage_15_solid)
         .copy()
         .setRarity(ItemCustomMissilePart.Rarity.UNCOMMON)
         .setAuthor("Dr.Nostalgia")
         .setTitle("Chilly Day")
         .setUnlocalizedName("mp_fuselage_15_solid_snowy");
      mp_fuselage_15_solid_panorama = ((ItemCustomMissilePart)mp_fuselage_15_solid)
         .copy()
         .setRarity(ItemCustomMissilePart.Rarity.RARE)
         .setAuthor("Hoboy")
         .setTitle("Panorama")
         .setUnlocalizedName("mp_fuselage_15_solid_panorama");
      mp_fuselage_15_solid_roses = ((ItemCustomMissilePart)mp_fuselage_15_solid)
         .copy()
         .setRarity(ItemCustomMissilePart.Rarity.UNCOMMON)
         .setAuthor("Hoboy")
         .setTitle("Bed of roses")
         .setUnlocalizedName("mp_fuselage_15_solid_roses");
      mp_fuselage_15_solid_mimi = ((ItemCustomMissilePart)mp_fuselage_15_solid)
         .copy()
         .setRarity(ItemCustomMissilePart.Rarity.RARE)
         .setTitle("Mimi-chan")
         .setUnlocalizedName("mp_fuselage_15_solid_mimi");
      mp_fuselage_15_hydrogen = new ItemCustomMissilePart()
         .makeFuselage(ItemCustomMissilePart.FuelType.HYDROGEN, 15000.0F, ItemCustomMissilePart.PartSize.SIZE_15, ItemCustomMissilePart.PartSize.SIZE_15)
         .setHealth(50.0F)
         .setUnlocalizedName("mp_fuselage_15_hydrogen")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.missileTab)
         .setTextureName("hbm:mp_fuselage");
      mp_fuselage_15_hydrogen_cathedral = ((ItemCustomMissilePart)mp_fuselage_15_hydrogen)
         .copy()
         .setRarity(ItemCustomMissilePart.Rarity.UNCOMMON)
         .setAuthor("Satan")
         .setTitle("Unholy Cathedral")
         .setUnlocalizedName("mp_fuselage_15_hydrogen_cathedral");
      mp_fuselage_15_balefire = new ItemCustomMissilePart()
         .makeFuselage(ItemCustomMissilePart.FuelType.BALEFIRE, 15000.0F, ItemCustomMissilePart.PartSize.SIZE_15, ItemCustomMissilePart.PartSize.SIZE_15)
         .setHealth(75.0F)
         .setUnlocalizedName("mp_fuselage_15_balefire")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.missileTab)
         .setTextureName("hbm:mp_fuselage");
      mp_fuselage_15_20_kerosene = new ItemCustomMissilePart()
         .makeFuselage(ItemCustomMissilePart.FuelType.KEROSENE, 20000.0F, ItemCustomMissilePart.PartSize.SIZE_15, ItemCustomMissilePart.PartSize.SIZE_20)
         .setAuthor("Hoboy")
         .setHealth(70.0F)
         .setUnlocalizedName("mp_fuselage_15_20_kerosene")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.missileTab)
         .setTextureName("hbm:mp_fuselage");
      mp_fuselage_15_20_kerosene_magnusson = ((ItemCustomMissilePart)mp_fuselage_15_20_kerosene)
         .copy()
         .setRarity(ItemCustomMissilePart.Rarity.RARE)
         .setAuthor("VT-6/24")
         .setTitle("White Forest Rocket")
         .setWittyText("And get your cranio-conjugal parasite away from my nose cone!")
         .setUnlocalizedName("mp_fuselage_15_20_kerosene_magnusson");
      mp_fuselage_15_20_solid = new ItemCustomMissilePart()
         .makeFuselage(ItemCustomMissilePart.FuelType.SOLID, 20000.0F, ItemCustomMissilePart.PartSize.SIZE_15, ItemCustomMissilePart.PartSize.SIZE_20)
         .setHealth(70.0F)
         .setUnlocalizedName("mp_fuselage_15_20_solid")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.missileTab)
         .setTextureName("hbm:mp_fuselage");
      mp_warhead_10_he = new ItemCustomMissilePart()
         .makeWarhead(ItemCustomMissilePart.WarheadType.HE, 15.0F, 1.5F, ItemCustomMissilePart.PartSize.SIZE_10)
         .setHealth(5.0F)
         .setUnlocalizedName("mp_warhead_10_he")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.missileTab)
         .setTextureName("hbm:mp_warhead");
      mp_warhead_10_incendiary = new ItemCustomMissilePart()
         .makeWarhead(ItemCustomMissilePart.WarheadType.INC, 15.0F, 1.5F, ItemCustomMissilePart.PartSize.SIZE_10)
         .setHealth(5.0F)
         .setUnlocalizedName("mp_warhead_10_incendiary")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.missileTab)
         .setTextureName("hbm:mp_warhead");
      mp_warhead_10_buster = new ItemCustomMissilePart()
         .makeWarhead(ItemCustomMissilePart.WarheadType.BUSTER, 5.0F, 1.5F, ItemCustomMissilePart.PartSize.SIZE_10)
         .setHealth(5.0F)
         .setUnlocalizedName("mp_warhead_10_buster")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.missileTab)
         .setTextureName("hbm:mp_warhead");
      mp_warhead_10_nuclear = new ItemCustomMissilePart()
         .makeWarhead(ItemCustomMissilePart.WarheadType.NUCLEAR, 35.0F, 1.5F, ItemCustomMissilePart.PartSize.SIZE_10)
         .setTitle("Tater Tot")
         .setHealth(10.0F)
         .setUnlocalizedName("mp_warhead_10_nuclear")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.missileTab)
         .setTextureName("hbm:mp_warhead");
      mp_warhead_10_nuclear_large = new ItemCustomMissilePart()
         .makeWarhead(ItemCustomMissilePart.WarheadType.NUCLEAR, 75.0F, 2.5F, ItemCustomMissilePart.PartSize.SIZE_10)
         .setTitle("Chernobyl Boris")
         .setHealth(15.0F)
         .setUnlocalizedName("mp_warhead_10_nuclear_large")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.missileTab)
         .setTextureName("hbm:mp_warhead");
      mp_warhead_10_taint = new ItemCustomMissilePart()
         .makeWarhead(ItemCustomMissilePart.WarheadType.TAINT, 15.0F, 1.5F, ItemCustomMissilePart.PartSize.SIZE_10)
         .setHealth(20.0F)
         .setRarity(ItemCustomMissilePart.Rarity.UNCOMMON)
         .setWittyText("Eat my taint! Bureaucracy is dead and we killed it!")
         .setUnlocalizedName("mp_warhead_10_taint")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.missileTab)
         .setTextureName("hbm:mp_warhead");
      mp_warhead_10_cloud = new ItemCustomMissilePart()
         .makeWarhead(ItemCustomMissilePart.WarheadType.CLOUD, 15.0F, 1.5F, ItemCustomMissilePart.PartSize.SIZE_10)
         .setHealth(20.0F)
         .setRarity(ItemCustomMissilePart.Rarity.RARE)
         .setUnlocalizedName("mp_warhead_10_cloud")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.missileTab)
         .setTextureName("hbm:mp_warhead");
      mp_warhead_15_he = new ItemCustomMissilePart()
         .makeWarhead(ItemCustomMissilePart.WarheadType.HE, 50.0F, 2.5F, ItemCustomMissilePart.PartSize.SIZE_15)
         .setHealth(10.0F)
         .setUnlocalizedName("mp_warhead_15_he")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.missileTab)
         .setTextureName("hbm:mp_warhead");
      mp_warhead_15_incendiary = new ItemCustomMissilePart()
         .makeWarhead(ItemCustomMissilePart.WarheadType.INC, 35.0F, 2.5F, ItemCustomMissilePart.PartSize.SIZE_15)
         .setHealth(10.0F)
         .setUnlocalizedName("mp_warhead_15_incendiary")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.missileTab)
         .setTextureName("hbm:mp_warhead");
      mp_warhead_15_nuclear = new ItemCustomMissilePart()
         .makeWarhead(ItemCustomMissilePart.WarheadType.NUCLEAR, 125.0F, 5.0F, ItemCustomMissilePart.PartSize.SIZE_15)
         .setTitle("Auntie Bertha")
         .setHealth(15.0F)
         .setUnlocalizedName("mp_warhead_15_nuclear")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.missileTab)
         .setTextureName("hbm:mp_warhead");
      mp_warhead_15_nuclear_shark = ((ItemCustomMissilePart)mp_warhead_15_nuclear)
         .copy()
         .setRarity(ItemCustomMissilePart.Rarity.UNCOMMON)
         .setTitle("Discount Bullet Bill")
         .setWittyText("Nose art on a cannon bullet? Who does that?")
         .setUnlocalizedName("mp_warhead_15_nuclear_shark");
      mp_warhead_15_nuclear_mimi = ((ItemCustomMissilePart)mp_warhead_15_nuclear)
         .copy()
         .setRarity(ItemCustomMissilePart.Rarity.RARE)
         .setTitle("FASHIONABLE MISSILE")
         .setUnlocalizedName("mp_warhead_15_nuclear_mimi");
      mp_warhead_15_boxcar = new ItemCustomMissilePart()
         .makeWarhead(ItemCustomMissilePart.WarheadType.TX, 250.0F, 7.5F, ItemCustomMissilePart.PartSize.SIZE_15)
         .setWittyText("?!?!")
         .setHealth(35.0F)
         .setRarity(ItemCustomMissilePart.Rarity.LEGENDARY)
         .setUnlocalizedName("mp_warhead_15_boxcar")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.missileTab)
         .setTextureName("hbm:mp_warhead");
      mp_warhead_15_n2 = new ItemCustomMissilePart()
         .makeWarhead(ItemCustomMissilePart.WarheadType.N2, 100.0F, 5.0F, ItemCustomMissilePart.PartSize.SIZE_15)
         .setWittyText("[screams geometrically]")
         .setHealth(20.0F)
         .setRarity(ItemCustomMissilePart.Rarity.RARE)
         .setUnlocalizedName("mp_warhead_15_n2")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.missileTab)
         .setTextureName("hbm:mp_warhead");
      mp_warhead_15_balefire = new ItemCustomMissilePart()
         .makeWarhead(ItemCustomMissilePart.WarheadType.BALEFIRE, 100.0F, 7.5F, ItemCustomMissilePart.PartSize.SIZE_15)
         .setRarity(ItemCustomMissilePart.Rarity.LEGENDARY)
         .setAuthor("VT-6/24")
         .setHealth(15.0F)
         .setWittyText("Hightower, never forgetti.")
         .setUnlocalizedName("mp_warhead_15_balefire")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.missileTab)
         .setTextureName("hbm:mp_warhead");
      mp_warhead_15_turbine = new ItemCustomMissilePart()
         .makeWarhead(ItemCustomMissilePart.WarheadType.TURBINE, 200.0F, 5.0F, ItemCustomMissilePart.PartSize.SIZE_15)
         .setRarity(ItemCustomMissilePart.Rarity.SEWS_CLOTHES_AND_SUCKS_HORSE_COCK)
         .setHealth(250.0F)
         .setUnlocalizedName("mp_warhead_15_turbine")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.missileTab)
         .setTextureName("hbm:mp_warhead");
      mp_chip_1 = new ItemCustomMissilePart()
         .makeChip(0.1F)
         .setUnlocalizedName("mp_c_1")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.missileTab)
         .setTextureName("hbm:mp_c_1");
      mp_chip_2 = new ItemCustomMissilePart()
         .makeChip(0.05F)
         .setUnlocalizedName("mp_c_2")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.missileTab)
         .setTextureName("hbm:mp_c_2");
      mp_chip_3 = new ItemCustomMissilePart()
         .makeChip(0.01F)
         .setUnlocalizedName("mp_c_3")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.missileTab)
         .setTextureName("hbm:mp_c_3");
      mp_chip_4 = new ItemCustomMissilePart()
         .makeChip(0.005F)
         .setUnlocalizedName("mp_c_4")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.missileTab)
         .setTextureName("hbm:mp_c_4");
      mp_chip_5 = new ItemCustomMissilePart()
         .makeChip(0.0F)
         .setUnlocalizedName("mp_c_5")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.missileTab)
         .setTextureName("hbm:mp_c_5");
      ammo_shell = (ItemEnumMulti)new ItemAmmo(ItemAmmoEnums.Ammo240Shell.class).setCreativeTab(MainRegistry.weaponTab).setUnlocalizedName("ammo_shell");
      ammo_dgk = new ItemCustomLore().setUnlocalizedName("ammo_dgk").setMaxStackSize(4).setCreativeTab(MainRegistry.weaponTab);
      ammo_fireext = (ItemEnumMulti)new ItemAmmo(ItemAmmoEnums.AmmoFireExt.class).setCreativeTab(MainRegistry.weaponTab).setUnlocalizedName("ammo_fireext");
      ammo_misc = new ItemAmmo(ItemAmmoEnums.AmmoMisc.class).setUnlocalizedName("ammo_misc");
      ammo_arty = new ItemAmmoArty().setUnlocalizedName("ammo_arty");
      ammo_himars = new ItemAmmoHIMARS().setUnlocalizedName("ammo_himars");
      gun_b92_ammo = new GunB92Cell()
         .setUnlocalizedName("gun_b92_ammo")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.weaponTab)
         .setTextureName("hbm:gun_b92_ammo_alt");
      gun_b92 = new GunB92().setUnlocalizedName("gun_b92").setCreativeTab(MainRegistry.weaponTab).setTextureName("hbm:gun_b92");
      ToolMaterial matCrucible = EnumHelper.addToolMaterial("CRUCIBLE", 10, 3, 50.0F, 100.0F, 0);
      crucible = new ItemCrucible(5000.0F, 1.0, matCrucible)
         .setUnlocalizedName("crucible")
         .setCreativeTab(MainRegistry.weaponTab)
         .setTextureName("hbm:crucible");
      stick_dynamite = new ItemGrenadeDynamite(3)
         .setUnlocalizedName("stick_dynamite")
         .setCreativeTab(MainRegistry.weaponTab)
         .setTextureName("hbm:stick_dynamite");
      stick_dynamite_fishing = new ItemGrenadeFishing(3)
         .setUnlocalizedName("stick_dynamite_fishing")
         .setCreativeTab(MainRegistry.weaponTab)
         .setTextureName("hbm:stick_dynamite_fishing");
      stick_tnt = new Item().setUnlocalizedName("stick_tnt").setCreativeTab(MainRegistry.weaponTab).setTextureName("hbm:stick_tnt");
      stick_semtex = new Item().setUnlocalizedName("stick_semtex").setCreativeTab(MainRegistry.weaponTab).setTextureName("hbm:stick_semtex");
      stick_c4 = new Item().setUnlocalizedName("stick_c4").setCreativeTab(MainRegistry.weaponTab).setTextureName("hbm:stick_c4");
      grenade_shell = new ItemGrenadeShell().setUnlocalizedName("grenade_shell").setCreativeTab(MainRegistry.weaponTab).setTextureName("hbm:grenade_shell");
      grenade_filling = new ItemGrenadeFilling()
         .setUnlocalizedName("grenade_filling")
         .setCreativeTab(MainRegistry.weaponTab)
         .setTextureName("hbm:grenade_filling");
      grenade_fuze = new ItemGrenadeFuze().setUnlocalizedName("grenade_fuze").setCreativeTab(MainRegistry.weaponTab).setTextureName("hbm:grenade_fuze");
      grenade_extra = new ItemGrenadeExtra().setUnlocalizedName("grenade_extra").setCreativeTab(MainRegistry.weaponTab).setTextureName("hbm:grenade_extra");
      grenade_universal = new ItemGrenadeUniversal()
         .setUnlocalizedName("grenade_universal")
         .setCreativeTab(MainRegistry.weaponTab)
         .setTextureName("hbm:grenade_universal");
      ullapool_caber = new WeaponSpecial(MainRegistry.tMatSteel)
         .setUnlocalizedName("ullapool_caber")
         .setCreativeTab(MainRegistry.weaponTab)
         .setTextureName("hbm:ullapool_caber");
      weaponized_starblaster_cell = new WeaponizedCell()
         .setUnlocalizedName("weaponized_starblaster_cell")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.weaponTab)
         .setTextureName("hbm:gun_b92_ammo_weaponized");
      bomb_waffle = new ItemWaffle(20, false).setUnlocalizedName("bomb_waffle").setCreativeTab(MainRegistry.consumableTab).setTextureName("hbm:bomb_waffle");
      schnitzel_vegan = new ItemSchnitzelVegan(0, true)
         .setUnlocalizedName("schnitzel_vegan")
         .setCreativeTab(MainRegistry.consumableTab)
         .setTextureName("hbm:schnitzel_vegan");
      cotton_candy = new ItemCottonCandy(5, false)
         .setUnlocalizedName("cotton_candy")
         .setCreativeTab(MainRegistry.consumableTab)
         .setFull3D()
         .setTextureName("hbm:cotton_candy");
      apple_lead = new ItemAppleSchrabidium(5, 0.0F, false)
         .setUnlocalizedName("apple_lead")
         .setCreativeTab(MainRegistry.consumableTab)
         .setTextureName("hbm:apple_lead");
      apple_schrabidium = new ItemAppleSchrabidium(20, 100.0F, false)
         .setUnlocalizedName("apple_schrabidium")
         .setCreativeTab(MainRegistry.consumableTab)
         .setTextureName("hbm:apple_schrabidium");
      tem_flakes = new ItemTemFlakes(0, 0.0F, false)
         .setUnlocalizedName("tem_flakes")
         .setCreativeTab(MainRegistry.consumableTab)
         .setTextureName("hbm:tem_flakes");
      glowing_stew = new ItemSoup(6).setUnlocalizedName("glowing_stew").setCreativeTab(MainRegistry.consumableTab).setTextureName("hbm:glowing_stew");
      balefire_scrambled = new ItemSoup(6)
         .setUnlocalizedName("balefire_scrambled")
         .setCreativeTab(MainRegistry.consumableTab)
         .setTextureName("hbm:balefire_scrambled");
      balefire_and_ham = new ItemSoup(6)
         .setUnlocalizedName("balefire_and_ham")
         .setCreativeTab(MainRegistry.consumableTab)
         .setTextureName("hbm:balefire_and_ham");
      lemon = new ItemLemon(3, 0.5F, false).setUnlocalizedName("lemon").setCreativeTab(MainRegistry.consumableTab).setTextureName("hbm:lemon");
      definitelyfood = new ItemLemon(3, 0.5F, false)
         .setUnlocalizedName("definitelyfood")
         .setCreativeTab(MainRegistry.consumableTab)
         .setTextureName("hbm:definitelyfood");
      med_ipecac = new ItemLemon(0, 0.0F, false)
         .setUnlocalizedName("med_ipecac")
         .setCreativeTab(MainRegistry.consumableTab)
         .setTextureName("hbm:med_ipecac_new");
      med_ptsd = new ItemLemon(0, 0.0F, false).setUnlocalizedName("med_ptsd").setCreativeTab(MainRegistry.consumableTab).setTextureName("hbm:med_ptsd_new");
      med_schizophrenia = new ItemLemon(0, 0.0F, false)
         .setUnlocalizedName("med_schizophrenia")
         .setCreativeTab(MainRegistry.consumableTab)
         .setTextureName("hbm:med_schizophrenia_new");
      loops = new ItemLemon(4, 0.25F, false).setUnlocalizedName("loops").setCreativeTab(MainRegistry.consumableTab).setTextureName("hbm:loops");
      loop_stew = new ItemLemon(10, 0.5F, false)
         .setUnlocalizedName("loop_stew")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.consumableTab)
         .setTextureName("hbm:loop_stew");
      spongebob_macaroni = new ItemLemon(5, 1.0F, false)
         .setUnlocalizedName("spongebob_macaroni")
         .setCreativeTab(MainRegistry.consumableTab)
         .setTextureName("hbm:spongebob_macaroni");
      fooditem = new ItemLemon(2, 5.0F, false).setUnlocalizedName("fooditem").setCreativeTab(MainRegistry.consumableTab).setTextureName("hbm:fooditem");
      twinkie = new ItemLemon(3, 0.25F, false).setUnlocalizedName("twinkie").setCreativeTab(MainRegistry.consumableTab).setTextureName("hbm:twinkie");
      static_sandwich = new ItemLemon(6, 1.0F, false)
         .setUnlocalizedName("static_sandwich")
         .setCreativeTab(MainRegistry.consumableTab)
         .setTextureName("hbm:static_sandwich");
      pudding = new ItemLemon(6, 1.0F, false).setUnlocalizedName("pudding").setCreativeTab(MainRegistry.consumableTab).setTextureName("hbm:pudding");
      canteen_vodka = new ItemCanteen(180).setUnlocalizedName("canteen_vodka").setCreativeTab(MainRegistry.consumableTab).setTextureName("hbm:canteen_vodka");
      pancake = new ItemPancake(20, 20.0F, false).setUnlocalizedName("pancake").setCreativeTab(MainRegistry.consumableTab).setTextureName("hbm:pancake");
      nugget = new ItemLemon(200, 1.0F, false).setUnlocalizedName("nugget").setCreativeTab(MainRegistry.consumableTab).setTextureName("hbm:nugget");
      peas = new ItemPeas().setUnlocalizedName("peas").setCreativeTab(MainRegistry.consumableTab).setTextureName("hbm:peas");
      marshmallow = new ItemMarshmallow()
         .setUnlocalizedName("marshmallow")
         .setMaxStackSize(1)
         .setFull3D()
         .setCreativeTab(MainRegistry.consumableTab)
         .setTextureName("hbm:marshmallow");
      cheese = new ItemLemon(5, 0.75F, false).setUnlocalizedName("cheese").setCreativeTab(MainRegistry.consumableTab).setTextureName("hbm:cheese");
      quesadilla = new ItemLemon(8, 1.0F, false)
         .setUnlocalizedName("cheese_quesadilla")
         .setCreativeTab(MainRegistry.consumableTab)
         .setTextureName("hbm:quesadilla");
      mucho_mango = new ItemMuchoMango(10).setUnlocalizedName("mucho_mango").setCreativeTab(MainRegistry.consumableTab).setTextureName("hbm:mucho_mango");
      glyphid_meat = new ItemLemon(3, 0.5F, true)
         .setUnlocalizedName("glyphid_meat")
         .setCreativeTab(MainRegistry.consumableTab)
         .setTextureName("hbm:glyphid_meat");
      glyphid_meat_grilled = new ItemLemon(8, 0.75F, true)
         .setPotionEffect(Potion.damageBoost.id, 180, 1, 1.0F)
         .setUnlocalizedName("glyphid_meat_grilled")
         .setCreativeTab(MainRegistry.consumableTab)
         .setTextureName("hbm:glyphid_meat_grilled");
      egg_glyphid = new Item().setUnlocalizedName("egg_glyphid").setCreativeTab(MainRegistry.consumableTab).setTextureName("hbm:egg_glyphid");
      defuser = new ItemDefuser(IToolable.ToolType.DEFUSER, 100)
         .setUnlocalizedName("defuser")
         .setMaxStackSize(1)
         .setFull3D()
         .setCreativeTab(MainRegistry.nukeTab)
         .setTextureName("hbm:defuser");
      reacher = new Item().setUnlocalizedName("reacher").setMaxStackSize(1).setFull3D().setCreativeTab(MainRegistry.controlTab).setTextureName("hbm:reacher");
      bismuth_tool = new ItemAmatExtractor()
         .setUnlocalizedName("bismuth_tool")
         .setMaxStackSize(1)
         .setFull3D()
         .setCreativeTab(null)
         .setTextureName("hbm:bismuth_tool");
      meltdown_tool = new ItemDyatlov()
         .setUnlocalizedName("meltdown_tool")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.controlTab)
         .setTextureName("hbm:meltdown_tool");
      flame_pony = new ItemCustomLore().setUnlocalizedName("flame_pony").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:flame_pony");
      flame_conspiracy = new ItemCustomLore()
         .setUnlocalizedName("flame_conspiracy")
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:flame_conspiracy");
      flame_politics = new ItemCustomLore().setUnlocalizedName("flame_politics").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:flame_politics");
      flame_opinion = new ItemCustomLore().setUnlocalizedName("flame_opinion").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:flame_opinion");
      early_explosive_lenses = new ItemCustomLore()
         .setUnlocalizedName("early_explosive_lenses")
         .setCreativeTab(MainRegistry.nukeTab)
         .setTextureName("hbm:gadget_explosive8");
      explosive_lenses = new ItemCustomLore().setUnlocalizedName("explosive_lenses").setCreativeTab(MainRegistry.nukeTab).setTextureName("hbm:man_explosive8");
      gadget_wireing = new Item()
         .setUnlocalizedName("gadget_wireing")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.nukeTab)
         .setTextureName("hbm:gadget_wireing");
      gadget_core = new ItemCustomLore()
         .setRarity(EnumRarity.uncommon)
         .setUnlocalizedName("gadget_core")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.nukeTab)
         .setTextureName("hbm:gadget_core");
      boy_igniter = new Item().setUnlocalizedName("boy_igniter").setMaxStackSize(1).setCreativeTab(MainRegistry.nukeTab).setTextureName("hbm:boy_igniter");
      boy_propellant = new Item()
         .setUnlocalizedName("boy_propellant")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.nukeTab)
         .setTextureName("hbm:boy_propellant");
      boy_bullet = new ItemCustomLore()
         .setRarity(EnumRarity.uncommon)
         .setUnlocalizedName("boy_bullet")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.nukeTab)
         .setTextureName("hbm:boy_bullet");
      boy_target = new ItemCustomLore()
         .setRarity(EnumRarity.uncommon)
         .setUnlocalizedName("boy_target")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.nukeTab)
         .setTextureName("hbm:boy_target");
      boy_shielding = new Item()
         .setUnlocalizedName("boy_shielding")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.nukeTab)
         .setTextureName("hbm:boy_shielding");
      man_igniter = new Item().setUnlocalizedName("man_igniter").setMaxStackSize(1).setCreativeTab(MainRegistry.nukeTab).setTextureName("hbm:man_igniter");
      man_core = new ItemCustomLore()
         .setRarity(EnumRarity.uncommon)
         .setUnlocalizedName("man_core")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.nukeTab)
         .setTextureName("hbm:man_core");
      mike_core = new Item().setUnlocalizedName("mike_core").setMaxStackSize(1).setCreativeTab(MainRegistry.nukeTab).setTextureName("hbm:mike_core");
      mike_deut = new Item()
         .setUnlocalizedName("mike_deut")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.nukeTab)
         .setContainerItem(tank_steel)
         .setTextureName("hbm:mike_deut");
      mike_cooling_unit = new Item()
         .setUnlocalizedName("mike_cooling_unit")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.nukeTab)
         .setTextureName("hbm:mike_cooling_unit");
      tsar_core = new Item().setUnlocalizedName("tsar_core").setMaxStackSize(1).setCreativeTab(MainRegistry.nukeTab).setTextureName("hbm:tsar_core");
      fleija_igniter = new ItemFleija()
         .setUnlocalizedName("fleija_igniter")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.nukeTab)
         .setTextureName("hbm:fleija_igniter");
      fleija_propellant = new ItemFleija()
         .setUnlocalizedName("fleija_propellant")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.nukeTab)
         .setTextureName("hbm:fleija_propellant");
      fleija_core = new ItemFleija()
         .setUnlocalizedName("fleija_core")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.nukeTab)
         .setTextureName("hbm:fleija_core");
      solinium_igniter = new ItemSolinium()
         .setUnlocalizedName("solinium_igniter")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.nukeTab)
         .setTextureName("hbm:solinium_igniter");
      solinium_propellant = new ItemSolinium()
         .setUnlocalizedName("solinium_propellant")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.nukeTab)
         .setTextureName("hbm:solinium_propellant");
      solinium_core = new ItemSolinium()
         .setUnlocalizedName("solinium_core")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.nukeTab)
         .setTextureName("hbm:solinium_core");
      n2_charge = new ItemN2().setUnlocalizedName("n2_charge").setMaxStackSize(1).setCreativeTab(MainRegistry.nukeTab).setTextureName("hbm:n2_charge");
      egg_balefire_shard = new Item()
         .setUnlocalizedName("egg_balefire_shard")
         .setMaxStackSize(16)
         .setCreativeTab(MainRegistry.nukeTab)
         .setTextureName("hbm:egg_balefire_shard");
      egg_balefire = new Item().setUnlocalizedName("egg_balefire").setMaxStackSize(1).setCreativeTab(MainRegistry.nukeTab).setTextureName("hbm:egg_balefire");
      custom_tnt = new ItemCustomLore()
         .setUnlocalizedName("custom_tnt")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.nukeTab)
         .setTextureName("hbm:custom_tnt");
      custom_nuke = new ItemCustomLore()
         .setUnlocalizedName("custom_nuke")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.nukeTab)
         .setTextureName("hbm:custom_nuke");
      custom_hydro = new ItemCustomLore()
         .setUnlocalizedName("custom_hydro")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.nukeTab)
         .setTextureName("hbm:custom_hydro");
      custom_amat = new ItemCustomLore()
         .setUnlocalizedName("custom_amat")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.nukeTab)
         .setTextureName("hbm:custom_amat");
      custom_dirty = new ItemCustomLore()
         .setUnlocalizedName("custom_dirty")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.nukeTab)
         .setTextureName("hbm:custom_dirty");
      custom_schrab = new ItemCustomLore()
         .setUnlocalizedName("custom_schrab")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.nukeTab)
         .setTextureName("hbm:custom_schrab");
      custom_fall = new ItemCustomLore()
         .setUnlocalizedName("custom_fall")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.nukeTab)
         .setTextureName("hbm:custom_fall");
      battery_spark = new Item()
         .setUnlocalizedName("battery_spark")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.nukeTab)
         .setTextureName("hbm:battery_spark");
      battery_trixite = new Item()
         .setUnlocalizedName("battery_trixite")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.nukeTab)
         .setTextureName("hbm:battery_trixite");
      battery_pack = new ItemBatteryPack().setUnlocalizedName("battery_pack").setTextureName("hbm:battery_creative_new");
      battery_creative = new ItemBatteryCreative()
         .setUnlocalizedName("battery_creative")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.controlTab)
         .setTextureName("hbm:battery_creative_new");
      cube_power = new ItemBattery(1000000000000000000L, 1000000000000000L, 1000000000000000L)
         .setUnlocalizedName("cube_power")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.controlTab)
         .setTextureName("hbm:cube_power");
      battery_sc = new ItemBatterySC()
         .setUnlocalizedName("battery_sc")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.controlTab)
         .setTextureName("hbm:battery_sc");
      battery_potato = new ItemBattery(1000L, 0L, 100L)
         .setUnlocalizedName("battery_potato")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.controlTab)
         .setTextureName("hbm:battery_potato");
      battery_potatos = new ItemPotatos(500000L, 0L, 100L)
         .setUnlocalizedName("battery_potatos")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.controlTab)
         .setTextureName("hbm:battery_potatos");
      hev_battery = new ItemFusionCore(150000)
         .setUnlocalizedName("hev_battery")
         .setMaxStackSize(4)
         .setCreativeTab(MainRegistry.controlTab)
         .setTextureName("hbm:hev_battery");
      fusion_core = new ItemFusionCore(2500000)
         .setUnlocalizedName("fusion_core")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.controlTab)
         .setTextureName("hbm:fusion_core");
      fuse = new ItemCustomLore().setUnlocalizedName("fuse").setCreativeTab(MainRegistry.controlTab).setTextureName("hbm:fuse");
      screwdriver = new ItemTooling(IToolable.ToolType.SCREWDRIVER, 100).setUnlocalizedName("screwdriver");
      screwdriver_desh = new ItemTooling(IToolable.ToolType.SCREWDRIVER, 0).setUnlocalizedName("screwdriver_desh");
      hand_drill = new ItemTooling(IToolable.ToolType.HAND_DRILL, 100).setUnlocalizedName("hand_drill");
      hand_drill_desh = new ItemTooling(IToolable.ToolType.HAND_DRILL, 0).setUnlocalizedName("hand_drill_desh");
      wrench_archineer = new ItemToolingWeapon(IToolable.ToolType.WRENCH, 1000, 12.0F)
         .setUnlocalizedName("wrench_archineer")
         .setTextureName("hbm:wrench_archineer_hd");
      chemistry_set = new ItemCraftingDegradation(100).setUnlocalizedName("chemistry_set");
      chemistry_set_boron = new ItemCraftingDegradation(0).setUnlocalizedName("chemistry_set_boron");
      blowtorch = new ItemBlowtorch().setUnlocalizedName("blowtorch");
      acetylene_torch = new ItemBlowtorch().setUnlocalizedName("acetylene_torch");
      boltgun = new ItemBoltgun().setUnlocalizedName("boltgun");
      arc_electrode = new ItemArcElectrode().setUnlocalizedName("arc_electrode").setCreativeTab(MainRegistry.controlTab).setTextureName("hbm:arc_electrode");
      arc_electrode_burnt = new ItemArcElectrodeBurnt()
         .setUnlocalizedName("arc_electrode_burnt")
         .setCreativeTab(MainRegistry.controlTab)
         .setTextureName("hbm:arc_electrode_burnt");
      ams_lens = new ItemLens(432000000L)
         .setUnlocalizedName("ams_lens")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.controlTab)
         .setTextureName("hbm:ams_lens");
      ams_core_sing = new ItemAMSCore(1000000000L, 200, 10)
         .setUnlocalizedName("ams_core_sing")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.controlTab)
         .setTextureName("hbm:ams_core_sing");
      ams_core_wormhole = new ItemAMSCore(1500000000L, 200, 15)
         .setUnlocalizedName("ams_core_wormhole")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.controlTab)
         .setTextureName("hbm:ams_core_wormhole");
      ams_core_eyeofharmony = new ItemAMSCore(2500000000L, 300, 10)
         .setUnlocalizedName("ams_core_eyeofharmony")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.controlTab)
         .setTextureName("hbm:ams_core_eyeofharmony");
      ams_core_thingy = new ItemAMSCore(5000000000L, 250, 5)
         .setUnlocalizedName("ams_core_thingy")
         .setMaxStackSize(1)
         .setCreativeTab(null)
         .setTextureName("hbm:ams_core_thingy");
      fusion_shield_tungsten = new ItemFusionShield(1080000L, 3500)
         .setUnlocalizedName("fusion_shield_tungsten")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.controlTab)
         .setTextureName("hbm:fusion_shield_tungsten");
      fusion_shield_desh = new ItemFusionShield(2160000L, 4500)
         .setUnlocalizedName("fusion_shield_desh")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.controlTab)
         .setTextureName("hbm:fusion_shield_desh");
      fusion_shield_chlorophyte = new ItemFusionShield(3240000L, 9000)
         .setUnlocalizedName("fusion_shield_chlorophyte")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.controlTab)
         .setTextureName("hbm:fusion_shield_chlorophyte");
      fusion_shield_vaporwave = new ItemFusionShield(2160000L, 1916169)
         .setUnlocalizedName("fusion_shield_vaporwave")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.controlTab)
         .setTextureName("hbm:fusion_shield_vaporwave");
      upgrade_muffler = new ItemMuffler().setUnlocalizedName("upgrade_muffler").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:upgrade_muffler");
      upgrade_template = new ItemCustomLore()
         .setUnlocalizedName("upgrade_template")
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:upgrade_template");
      upgrade_speed_1 = new ItemMachineUpgrade(ItemMachineUpgrade.UpgradeType.SPEED, 1)
         .setUnlocalizedName("upgrade_speed_1")
         .setCreativeTab(MainRegistry.controlTab)
         .setTextureName("hbm:upgrade_speed_1");
      upgrade_speed_2 = new ItemMachineUpgrade(ItemMachineUpgrade.UpgradeType.SPEED, 2)
         .setUnlocalizedName("upgrade_speed_2")
         .setCreativeTab(MainRegistry.controlTab)
         .setTextureName("hbm:upgrade_speed_2");
      upgrade_speed_3 = new ItemMachineUpgrade(ItemMachineUpgrade.UpgradeType.SPEED, 3)
         .setUnlocalizedName("upgrade_speed_3")
         .setCreativeTab(MainRegistry.controlTab)
         .setTextureName("hbm:upgrade_speed_3");
      upgrade_effect_1 = new ItemMachineUpgrade(ItemMachineUpgrade.UpgradeType.EFFECT, 1)
         .setUnlocalizedName("upgrade_effect_1")
         .setCreativeTab(MainRegistry.controlTab)
         .setTextureName("hbm:upgrade_effect_1");
      upgrade_effect_2 = new ItemMachineUpgrade(ItemMachineUpgrade.UpgradeType.EFFECT, 2)
         .setUnlocalizedName("upgrade_effect_2")
         .setCreativeTab(MainRegistry.controlTab)
         .setTextureName("hbm:upgrade_effect_2");
      upgrade_effect_3 = new ItemMachineUpgrade(ItemMachineUpgrade.UpgradeType.EFFECT, 3)
         .setUnlocalizedName("upgrade_effect_3")
         .setCreativeTab(MainRegistry.controlTab)
         .setTextureName("hbm:upgrade_effect_3");
      upgrade_power_1 = new ItemMachineUpgrade(ItemMachineUpgrade.UpgradeType.POWER, 1)
         .setUnlocalizedName("upgrade_power_1")
         .setCreativeTab(MainRegistry.controlTab)
         .setTextureName("hbm:upgrade_power_1");
      upgrade_power_2 = new ItemMachineUpgrade(ItemMachineUpgrade.UpgradeType.POWER, 2)
         .setUnlocalizedName("upgrade_power_2")
         .setCreativeTab(MainRegistry.controlTab)
         .setTextureName("hbm:upgrade_power_2");
      upgrade_power_3 = new ItemMachineUpgrade(ItemMachineUpgrade.UpgradeType.POWER, 3)
         .setUnlocalizedName("upgrade_power_3")
         .setCreativeTab(MainRegistry.controlTab)
         .setTextureName("hbm:upgrade_power_3");
      upgrade_fortune_1 = new ItemMachineUpgrade(ItemMachineUpgrade.UpgradeType.FORTUNE, 1)
         .setUnlocalizedName("upgrade_fortune_1")
         .setCreativeTab(MainRegistry.controlTab)
         .setTextureName("hbm:upgrade_fortune_1");
      upgrade_fortune_2 = new ItemMachineUpgrade(ItemMachineUpgrade.UpgradeType.FORTUNE, 2)
         .setUnlocalizedName("upgrade_fortune_2")
         .setCreativeTab(MainRegistry.controlTab)
         .setTextureName("hbm:upgrade_fortune_2");
      upgrade_fortune_3 = new ItemMachineUpgrade(ItemMachineUpgrade.UpgradeType.FORTUNE, 3)
         .setUnlocalizedName("upgrade_fortune_3")
         .setCreativeTab(MainRegistry.controlTab)
         .setTextureName("hbm:upgrade_fortune_3");
      upgrade_afterburn_1 = new ItemMachineUpgrade(ItemMachineUpgrade.UpgradeType.AFTERBURN, 1)
         .setUnlocalizedName("upgrade_afterburn_1")
         .setCreativeTab(MainRegistry.controlTab)
         .setTextureName("hbm:upgrade_afterburn_1");
      upgrade_afterburn_2 = new ItemMachineUpgrade(ItemMachineUpgrade.UpgradeType.AFTERBURN, 2)
         .setUnlocalizedName("upgrade_afterburn_2")
         .setCreativeTab(MainRegistry.controlTab)
         .setTextureName("hbm:upgrade_afterburn_2");
      upgrade_afterburn_3 = new ItemMachineUpgrade(ItemMachineUpgrade.UpgradeType.AFTERBURN, 3)
         .setUnlocalizedName("upgrade_afterburn_3")
         .setCreativeTab(MainRegistry.controlTab)
         .setTextureName("hbm:upgrade_afterburn_3");
      upgrade_overdrive_1 = new ItemMachineUpgrade(ItemMachineUpgrade.UpgradeType.OVERDRIVE, 1)
         .setUnlocalizedName("upgrade_overdrive_1")
         .setCreativeTab(MainRegistry.controlTab)
         .setTextureName("hbm:upgrade_overdrive_1");
      upgrade_overdrive_2 = new ItemMachineUpgrade(ItemMachineUpgrade.UpgradeType.OVERDRIVE, 2)
         .setUnlocalizedName("upgrade_overdrive_2")
         .setCreativeTab(MainRegistry.controlTab)
         .setTextureName("hbm:upgrade_overdrive_2");
      upgrade_overdrive_3 = new ItemMachineUpgrade(ItemMachineUpgrade.UpgradeType.OVERDRIVE, 3)
         .setUnlocalizedName("upgrade_overdrive_3")
         .setCreativeTab(MainRegistry.controlTab)
         .setTextureName("hbm:upgrade_overdrive_3");
      upgrade_radius = new ItemMachineUpgrade()
         .setUnlocalizedName("upgrade_radius")
         .setMaxStackSize(16)
         .setCreativeTab(MainRegistry.controlTab)
         .setTextureName("hbm:upgrade_radius");
      upgrade_health = new ItemMachineUpgrade()
         .setUnlocalizedName("upgrade_health")
         .setMaxStackSize(16)
         .setCreativeTab(MainRegistry.controlTab)
         .setTextureName("hbm:upgrade_health");
      upgrade_smelter = new ItemMachineUpgrade()
         .setUnlocalizedName("upgrade_smelter")
         .setCreativeTab(MainRegistry.controlTab)
         .setTextureName("hbm:upgrade_smelter");
      upgrade_shredder = new ItemMachineUpgrade()
         .setUnlocalizedName("upgrade_shredder")
         .setCreativeTab(MainRegistry.controlTab)
         .setTextureName("hbm:upgrade_shredder");
      upgrade_centrifuge = new ItemMachineUpgrade()
         .setUnlocalizedName("upgrade_centrifuge")
         .setCreativeTab(MainRegistry.controlTab)
         .setTextureName("hbm:upgrade_centrifuge");
      upgrade_crystallizer = new ItemMachineUpgrade()
         .setUnlocalizedName("upgrade_crystallizer")
         .setCreativeTab(MainRegistry.controlTab)
         .setTextureName("hbm:upgrade_crystallizer");
      upgrade_nullifier = new ItemMachineUpgrade()
         .setUnlocalizedName("upgrade_nullifier")
         .setCreativeTab(MainRegistry.controlTab)
         .setTextureName("hbm:upgrade_nullifier");
      upgrade_screm = new ItemMachineUpgrade().setUnlocalizedName("upgrade_screm").setCreativeTab(MainRegistry.controlTab).setTextureName("hbm:upgrade_screm");
      upgrade_gc_speed = new ItemMachineUpgrade()
         .setUnlocalizedName("upgrade_gc_speed")
         .setCreativeTab(MainRegistry.controlTab)
         .setTextureName("hbm:upgrade_gc_speed");
      upgrade_5g = new ItemMachineUpgrade().setUnlocalizedName("upgrade_5g").setCreativeTab(MainRegistry.controlTab).setTextureName("hbm:upgrade_5g");
      upgrade_stack = new ItemMetaUpgrade(3).setUnlocalizedName("upgrade_stack").setCreativeTab(MainRegistry.controlTab).setTextureName("hbm:upgrade_stack");
      upgrade_ejector = new ItemMetaUpgrade(3)
         .setUnlocalizedName("upgrade_ejector")
         .setCreativeTab(MainRegistry.controlTab)
         .setTextureName("hbm:upgrade_ejector");
      rebar_placer = new ItemRebarPlacer()
         .setUnlocalizedName("rebar_placer")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.consumableTab)
         .setTextureName("hbm:rebar_placer");
      wand = new ItemWand().setUnlocalizedName("wand_k").setMaxStackSize(1).setCreativeTab(MainRegistry.consumableTab).setFull3D().setTextureName("hbm:wand");
      wand_s = new ItemWandS()
         .setUnlocalizedName("wand_s")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.consumableTab)
         .setFull3D()
         .setTextureName("hbm:wand_s");
      wand_d = new ItemWandD()
         .setUnlocalizedName("wand_d")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.consumableTab)
         .setFull3D()
         .setTextureName("hbm:wand_d");
      structure_single = new ItemStructureSingle()
         .setUnlocalizedName("structure_single")
         .setMaxStackSize(1)
         .setCreativeTab(null)
         .setFull3D()
         .setTextureName("hbm:structure_single");
      structure_solid = new ItemStructureSolid()
         .setUnlocalizedName("structure_solid")
         .setMaxStackSize(1)
         .setCreativeTab(null)
         .setFull3D()
         .setTextureName("hbm:structure_solid");
      structure_pattern = new ItemStructurePattern()
         .setUnlocalizedName("structure_pattern")
         .setMaxStackSize(1)
         .setCreativeTab(null)
         .setFull3D()
         .setTextureName("hbm:structure_pattern");
      structure_randomized = new ItemStructureRandomized()
         .setUnlocalizedName("structure_randomized")
         .setMaxStackSize(1)
         .setCreativeTab(null)
         .setFull3D()
         .setTextureName("hbm:structure_randomized");
      structure_randomly = new ItemStructureRandomly()
         .setUnlocalizedName("structure_randomly")
         .setMaxStackSize(1)
         .setCreativeTab(null)
         .setFull3D()
         .setTextureName("hbm:structure_randomly");
      structure_custommachine = new ItemCMStructure()
         .setUnlocalizedName("structure_custommachine")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.consumableTab)
         .setFull3D()
         .setTextureName("hbm:structure_custommachine");
      rod_of_discord = new ItemDiscord()
         .setUnlocalizedName("rod_of_discord")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.consumableTab)
         .setFull3D()
         .setTextureName("hbm:rod_of_discord");
      nuke_starter_kit = new ItemStarterKit()
         .setUnlocalizedName("nuke_starter_kit")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.consumableTab)
         .setTextureName("hbm:nuke_starter_kit");
      nuke_advanced_kit = new ItemStarterKit()
         .setUnlocalizedName("nuke_advanced_kit")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.consumableTab)
         .setTextureName("hbm:nuke_advanced_kit");
      nuke_commercially_kit = new ItemStarterKit()
         .setUnlocalizedName("nuke_commercially_kit")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.consumableTab)
         .setTextureName("hbm:nuke_commercially_kit");
      nuke_electric_kit = new ItemStarterKit()
         .setUnlocalizedName("nuke_electric_kit")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.consumableTab)
         .setTextureName("hbm:nuke_electric_kit");
      gadget_kit = new ItemStarterKit()
         .setUnlocalizedName("gadget_kit")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.nukeTab)
         .setTextureName("hbm:gadget_kit");
      boy_kit = new ItemStarterKit().setUnlocalizedName("boy_kit").setMaxStackSize(1).setCreativeTab(MainRegistry.nukeTab).setTextureName("hbm:boy_kit");
      man_kit = new ItemStarterKit().setUnlocalizedName("man_kit").setMaxStackSize(1).setCreativeTab(MainRegistry.nukeTab).setTextureName("hbm:man_kit");
      mike_kit = new ItemStarterKit().setUnlocalizedName("mike_kit").setMaxStackSize(1).setCreativeTab(MainRegistry.nukeTab).setTextureName("hbm:mike_kit");
      tsar_kit = new ItemStarterKit().setUnlocalizedName("tsar_kit").setMaxStackSize(1).setCreativeTab(MainRegistry.nukeTab).setTextureName("hbm:tsar_kit");
      multi_kit = new ItemStarterKit().setUnlocalizedName("multi_kit").setMaxStackSize(1).setCreativeTab(MainRegistry.nukeTab).setTextureName("hbm:multi_kit");
      custom_kit = new ItemStarterKit()
         .setUnlocalizedName("custom_kit")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.nukeTab)
         .setTextureName("hbm:custom_kit");
      fleija_kit = new ItemStarterKit()
         .setUnlocalizedName("fleija_kit")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.nukeTab)
         .setTextureName("hbm:fleija_kit");
      prototype_kit = new ItemStarterKit()
         .setUnlocalizedName("prototype_kit")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.nukeTab)
         .setTextureName("hbm:prototype_kit");
      missile_kit = new ItemStarterKit()
         .setUnlocalizedName("missile_kit")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.missileTab)
         .setTextureName("hbm:missile_kit");
      euphemium_kit = new ItemStarterKit().setUnlocalizedName("euphemium_kit").setMaxStackSize(1).setTextureName("hbm:code");
      solinium_kit = new ItemStarterKit()
         .setUnlocalizedName("solinium_kit")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.nukeTab)
         .setTextureName("hbm:solinium_kit");
      hazmat_kit = new ItemStarterKit()
         .setUnlocalizedName("hazmat_kit")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.consumableTab)
         .setTextureName("hbm:hazmat_kit");
      hazmat_red_kit = new ItemStarterKit()
         .setUnlocalizedName("hazmat_red_kit")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.consumableTab)
         .setTextureName("hbm:hazmat_red_kit");
      hazmat_grey_kit = new ItemStarterKit()
         .setUnlocalizedName("hazmat_grey_kit")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.consumableTab)
         .setTextureName("hbm:hazmat_grey_kit");
      kit_custom = new ItemKitCustom().setUnlocalizedName("kit_custom").setCreativeTab(null).setTextureName("hbm:kit");
      toolbox = new ItemToolBox().setUnlocalizedName("toolbox").setCreativeTab(MainRegistry.consumableTab).setTextureName("hbm:kit_toolbox");
      loot_10 = new ItemLootCrate().setUnlocalizedName("loot_10").setMaxStackSize(1).setCreativeTab(MainRegistry.missileTab).setTextureName("hbm:loot_10");
      loot_15 = new ItemLootCrate().setUnlocalizedName("loot_15").setMaxStackSize(1).setCreativeTab(MainRegistry.missileTab).setTextureName("hbm:loot_15");
      loot_misc = new ItemLootCrate()
         .setUnlocalizedName("loot_misc")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.missileTab)
         .setTextureName("hbm:loot_misc");
      ammo_container = new ItemAmmoContainer().setUnlocalizedName("ammo_container").setCreativeTab(MainRegistry.weaponTab).setTextureName("hbm:ammo_container");
      ingot_euphemium = new ItemCustomLore()
         .setRarity(EnumRarity.epic)
         .setUnlocalizedName("ingot_euphemium")
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:ingot_euphemium");
      nugget_euphemium = new ItemCustomLore()
         .setRarity(EnumRarity.epic)
         .setUnlocalizedName("nugget_euphemium")
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbm:nugget_euphemium");
      watch = new ItemCustomLore().setRarity(EnumRarity.epic).setUnlocalizedName("watch").setMaxStackSize(1).setTextureName("hbm:watch");
      apple_euphemium = new ItemAppleEuphemium(20, 100.0F, false)
         .setUnlocalizedName("apple_euphemium")
         .setMaxStackSize(1)
         .setTextureName("hbm:apple_euphemium");
      igniter = new ItemCustomLore()
         .setUnlocalizedName("igniter")
         .setMaxStackSize(1)
         .setFull3D()
         .setCreativeTab(MainRegistry.nukeTab)
         .setTextureName("hbm:trigger");
      detonator = new ItemDetonator()
         .setUnlocalizedName("detonator")
         .setMaxStackSize(1)
         .setFull3D()
         .setCreativeTab(MainRegistry.nukeTab)
         .setTextureName("hbm:detonator");
      detonator_multi = new ItemMultiDetonator()
         .setUnlocalizedName("detonator_multi")
         .setMaxStackSize(1)
         .setFull3D()
         .setCreativeTab(MainRegistry.nukeTab)
         .setTextureName("hbm:detonator_multi");
      detonator_laser = new ItemLaserDetonator()
         .setUnlocalizedName("detonator_laser")
         .setMaxStackSize(1)
         .setFull3D()
         .setCreativeTab(MainRegistry.nukeTab)
         .setTextureName("hbm:detonator_laser");
      detonator_deadman = new ItemDrop()
         .setUnlocalizedName("detonator_deadman")
         .setMaxStackSize(1)
         .setFull3D()
         .setCreativeTab(MainRegistry.nukeTab)
         .setTextureName("hbm:detonator_deadman");
      detonator_de = new ItemDrop()
         .setUnlocalizedName("detonator_de")
         .setMaxStackSize(1)
         .setFull3D()
         .setCreativeTab(MainRegistry.nukeTab)
         .setTextureName("hbm:detonator_de");
      bomb_caller = new ItemBombCaller()
         .setUnlocalizedName("bomb_caller")
         .setMaxStackSize(1)
         .setFull3D()
         .setCreativeTab(MainRegistry.consumableTab)
         .setTextureName("hbm:bomb_caller");
      meteor_remote = new ItemMeteorRemote()
         .setUnlocalizedName("meteor_remote")
         .setMaxStackSize(1)
         .setFull3D()
         .setCreativeTab(MainRegistry.consumableTab)
         .setTextureName("hbm:meteor_remote");
      anchor_remote = new ItemAnchorRemote()
         .setUnlocalizedName("anchor_remote")
         .setMaxStackSize(1)
         .setFull3D()
         .setCreativeTab(MainRegistry.consumableTab)
         .setTextureName("hbm:anchor_remote");
      spawn_chopper = new ItemChopper()
         .setUnlocalizedName("chopper")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.consumableTab)
         .setTextureName("hbm:chopper");
      spawn_worm = new ItemChopper()
         .setUnlocalizedName("spawn_worm")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.consumableTab)
         .setTextureName("hbm:spawn_worm");
      spawn_ufo = new ItemChopper()
         .setUnlocalizedName("spawn_ufo")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.consumableTab)
         .setTextureName("hbm:spawn_ufo");
      spawn_duck = new ItemChopper()
         .setUnlocalizedName("spawn_duck")
         .setMaxStackSize(16)
         .setCreativeTab(MainRegistry.consumableTab)
         .setTextureName("hbm:spawn_duck");
      linker = new ItemTeleLink().setUnlocalizedName("linker").setMaxStackSize(1).setCreativeTab(MainRegistry.consumableTab).setTextureName("hbm:linker");
      reactor_sensor = new ItemReactorSensor()
         .setUnlocalizedName("reactor_sensor")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.consumableTab)
         .setTextureName("hbm:reactor_sensor");
      oil_detector = new ItemOilDetector()
         .setUnlocalizedName("oil_detector")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.consumableTab)
         .setTextureName("hbm:oil_detector");
      turret_chip = new ItemTurretChip()
         .setUnlocalizedName("turret_chip")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.weaponTab)
         .setTextureName("hbm:turret_chip");
      dosimeter = new ItemDosimeter()
         .setUnlocalizedName("dosimeter")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.consumableTab)
         .setTextureName("hbm:dosimeter");
      geiger_counter = new ItemGeigerCounter()
         .setUnlocalizedName("geiger_counter")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.consumableTab)
         .setTextureName("hbm:geiger_counter");
      digamma_diagnostic = new ItemDigammaDiagnostic()
         .setUnlocalizedName("digamma_diagnostic")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.consumableTab)
         .setTextureName("hbm:digamma_diagnostic");
      pollution_detector = new ItemPollutionDetector()
         .setUnlocalizedName("pollution_detector")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.consumableTab)
         .setTextureName("hbm:pollution_detector");
      ore_density_scanner = new ItemOreDensityScanner()
         .setUnlocalizedName("ore_density_scanner")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.consumableTab)
         .setTextureName("hbm:ore_density_scanner");
      survey_scanner = new ItemSurveyScanner()
         .setUnlocalizedName("survey_scanner")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.consumableTab)
         .setTextureName("hbm:survey_scanner");
      mirror_tool = new ItemMirrorTool()
         .setUnlocalizedName("mirror_tool")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.consumableTab)
         .setTextureName("hbm:mirror_tool");
      rbmk_tool = new ItemRBMKTool()
         .setUnlocalizedName("rbmk_tool")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.consumableTab)
         .setTextureName("hbm:rbmk_tool");
      coltan_tool = new ItemColtanCompass()
         .setUnlocalizedName("coltan_tool")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.consumableTab)
         .setTextureName("hbm:coltass");
      power_net_tool = new ItemPowerNetTool()
         .setUnlocalizedName("power_net_tool")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.consumableTab)
         .setTextureName("hbm:power_net_tool");
      analysis_tool = new ItemAnalysisTool()
         .setUnlocalizedName("analysis_tool")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.consumableTab)
         .setTextureName("hbm:analysis_tool");
      coupling_tool = new ItemCouplingTool()
         .setUnlocalizedName("coupling_tool")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.consumableTab)
         .setTextureName("hbm:coupling_tool");
      drone_linker = new ItemDroneLinker()
         .setUnlocalizedName("drone_linker")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.consumableTab)
         .setTextureName("hbm:drone_linker");
      radar_linker = new ItemRadarLinker()
         .setUnlocalizedName("radar_linker")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.consumableTab)
         .setTextureName("hbm:radar_linker");
      settings_tool = new ItemSettingsTool()
         .setUnlocalizedName("settings_tool")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.consumableTab)
         .setTextureName("hbm:settings_tool");
      rtty_pager = new ItemRTTYPager()
         .setUnlocalizedName("rtty_pager")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.consumableTab)
         .setTextureName("hbm:rtty_pager");
      rtty_designator = new ItemRTTYDesignator()
         .setUnlocalizedName("rtty_designator")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.consumableTab)
         .setTextureName("hbm:rtty_designator");
      key = new ItemKey().setUnlocalizedName("key").setMaxStackSize(1).setCreativeTab(MainRegistry.consumableTab).setTextureName("hbm:key");
      key_red = new ItemCustomLore().setUnlocalizedName("key_red").setMaxStackSize(1).setCreativeTab(null).setTextureName("hbm:key_red");
      key_red_cracked = new ItemCustomLore()
         .setUnlocalizedName("key_red_cracked")
         .setMaxStackSize(1)
         .setCreativeTab(null)
         .setTextureName("hbm:key_red_cracked");
      key_kit = new ItemCounterfeitKeys()
         .setUnlocalizedName("key_kit")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.consumableTab)
         .setTextureName("hbm:key_pair");
      key_fake = new ItemKey().setUnlocalizedName("key_fake").setMaxStackSize(1).setCreativeTab(MainRegistry.consumableTab).setTextureName("hbm:key_gold");
      pin = new ItemCustomLore().setUnlocalizedName("pin").setMaxStackSize(8).setCreativeTab(MainRegistry.consumableTab).setTextureName("hbm:pin");
      padlock_rusty = new ItemLock(1.0)
         .setUnlocalizedName("padlock_rusty")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.consumableTab)
         .setTextureName("hbm:padlock_rusty");
      padlock = new ItemLock(0.1).setUnlocalizedName("padlock").setMaxStackSize(1).setCreativeTab(MainRegistry.consumableTab).setTextureName("hbm:padlock");
      padlock_reinforced = new ItemLock(0.02)
         .setUnlocalizedName("padlock_reinforced")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.consumableTab)
         .setTextureName("hbm:padlock_reinforced");
      padlock_unbreakable = new ItemLock(0.0)
         .setUnlocalizedName("padlock_unbreakable")
         .setMaxStackSize(1)
         .setCreativeTab(null)
         .setTextureName("hbm:padlock_unbreakable");
      mech_key = new ItemCustomLore().setUnlocalizedName("mech_key").setMaxStackSize(1).setCreativeTab(null).setTextureName("hbm:mech_key");
      blueprints = new ItemBlueprints().setUnlocalizedName("blueprints").setCreativeTab(MainRegistry.templateTab).setTextureName("hbm:blueprints");
      blueprint_folder = new ItemBlueprintFolder()
         .setUnlocalizedName("blueprint_folder")
         .setCreativeTab(MainRegistry.templateTab)
         .setTextureName("hbm:blueprint_folder");
      fluid_identifier_multi = new ItemFluidIDMulti()
         .setUnlocalizedName("fluid_identifier_multi")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.templateTab)
         .setTextureName("hbm:fluid_identifier_multi");
      fluid_icon = new ItemFluidIcon().setUnlocalizedName("fluid_icon").setCreativeTab(null).setTextureName("hbm:fluid_icon");
      fluid_tank_empty = new Item().setUnlocalizedName("fluid_tank_empty").setCreativeTab(MainRegistry.controlTab).setTextureName("hbm:fluid_tank");
      fluid_tank_full = new ItemFluidTank()
         .setUnlocalizedName("fluid_tank_full")
         .setContainerItem(fluid_tank_empty)
         .setCreativeTab(MainRegistry.controlTab)
         .setTextureName("hbm:fluid_tank");
      fluid_tank_lead_empty = new Item()
         .setUnlocalizedName("fluid_tank_lead_empty")
         .setCreativeTab(MainRegistry.controlTab)
         .setTextureName("hbm:fluid_tank_lead");
      fluid_tank_lead_full = new ItemFluidTank()
         .setUnlocalizedName("fluid_tank_lead_full")
         .setContainerItem(fluid_tank_lead_empty)
         .setCreativeTab(MainRegistry.controlTab)
         .setTextureName("hbm:fluid_tank_lead");
      fluid_barrel_empty = new Item().setUnlocalizedName("fluid_barrel_empty").setCreativeTab(MainRegistry.controlTab).setTextureName("hbm:fluid_barrel");
      fluid_barrel_full = new ItemFluidTank()
         .setUnlocalizedName("fluid_barrel_full")
         .setContainerItem(fluid_barrel_empty)
         .setCreativeTab(MainRegistry.controlTab)
         .setTextureName("hbm:fluid_barrel");
      fluid_barrel_infinite = new ItemInfiniteFluid(null, 1000000000)
         .setUnlocalizedName("fluid_barrel_infinite")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.controlTab)
         .setTextureName("hbm:fluid_barrel_infinite");
      fluid_pack_empty = new Item().setUnlocalizedName("fluid_pack_empty").setCreativeTab(MainRegistry.controlTab).setTextureName("hbm:fluid_pack");
      fluid_pack_full = new ItemFluidTank()
         .setUnlocalizedName("fluid_pack_full")
         .setContainerItem(fluid_pack_empty)
         .setCreativeTab(MainRegistry.controlTab)
         .setTextureName("hbm:fluid_pack");
      pipette = new ItemPipette().setUnlocalizedName("pipette").setMaxStackSize(1).setCreativeTab(MainRegistry.controlTab).setTextureName("hbm:pipette");
      pipette_boron = new ItemPipette()
         .setUnlocalizedName("pipette_boron")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.controlTab)
         .setTextureName("hbm:pipette_boron");
      pipette_laboratory = new ItemPipette()
         .setUnlocalizedName("pipette_laboratory")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.controlTab)
         .setTextureName("hbm:pipette_laboratory");
      siphon = new ItemFluidSiphon().setUnlocalizedName("siphon").setMaxStackSize(1).setCreativeTab(MainRegistry.controlTab).setTextureName("hbm:siphon");
      inf_water = new ItemInfiniteFluid(Fluids.WATER, 50)
         .setUnlocalizedName("inf_water")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.controlTab)
         .setTextureName("hbm:inf_water");
      inf_water_mk2 = new ItemInfiniteFluid(Fluids.WATER, 500)
         .setUnlocalizedName("inf_water_mk2")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.controlTab)
         .setTextureName("hbm:inf_water_mk2");
      FluidTank.noDualUnload.add(fluid_barrel_infinite);
      FluidTank.noDualUnload.add(inf_water);
      FluidTank.noDualUnload.add(inf_water_mk2);
      disperser_canister_empty = new Item()
         .setUnlocalizedName("disperser_canister_empty")
         .setCreativeTab(MainRegistry.weaponTab)
         .setTextureName("hbm:disperser_canister");
      disperser_canister = new ItemDisperser()
         .setUnlocalizedName("disperser_canister")
         .setContainerItem(disperser_canister_empty)
         .setCreativeTab(MainRegistry.weaponTab)
         .setTextureName("hbm:disperser_canister");
      glyphid_gland_empty = new Item().setUnlocalizedName("glyphid_gland_empty").setCreativeTab(MainRegistry.weaponTab).setTextureName("hbm:glyphid_gland");
      glyphid_gland = new ItemDisperser()
         .setUnlocalizedName("glyphid_gland")
         .setContainerItem(glyphid_gland_empty)
         .setCreativeTab(MainRegistry.weaponTab)
         .setTextureName("hbm:glyphid_gland");
      siren_track = new ItemCassette()
         .setUnlocalizedName("siren_track")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.templateTab)
         .setTextureName("hbm:cassette");
      fluid_duct = new ItemFluidDuct().setUnlocalizedName("fluid_duct").setCreativeTab(MainRegistry.templateTab).setTextureName("hbm:duct");
      bobmazon = new ItemCatalog().setUnlocalizedName("bobmazon").setMaxStackSize(1).setCreativeTab(MainRegistry.consumableTab).setTextureName("hbm:bobmazon");
      bobmazon_hidden = new ItemCatalog().setUnlocalizedName("bobmazon_hidden").setMaxStackSize(1).setCreativeTab(null).setTextureName("hbm:bobmazon_special");
      initializeItem2();
   }

   public static void initializeItem2() {
      ModItemsArmor.init();
      chainsaw = new ItemChainsaw(
            25.0F,
            -0.05,
            MainRegistry.tMatChainsaw,
            ItemToolAbility.EnumToolType.AXE,
            5000,
            1,
            250,
            Fluids.DIESEL,
            Fluids.DIESEL_CRACK,
            Fluids.KEROSENE,
            Fluids.BIOFUEL,
            Fluids.GASOLINE,
            Fluids.GASOLINE_LEADED,
            Fluids.PETROIL,
            Fluids.PETROIL_LEADED,
            Fluids.COALGAS,
            Fluids.COALGAS_LEADED
         )
         .addAbility(IToolHarvestAbility.SILK, 0)
         .addAbility(IToolAreaAbility.RECURSION, 2)
         .addAbility(IWeaponAbility.CHAINSAW, 1)
         .addAbility(IWeaponAbility.BEHEADER, 0)
         .setShears()
         .setUnlocalizedName("chainsaw")
         .setTextureName("hbm:chainsaw");
      schrabidium_sword = new ItemSwordAbility(75.0F, 0.0, MainRegistry.tMatSchrab)
         .addAbility(IWeaponAbility.RADIATION, 1)
         .addAbility(IWeaponAbility.VAMPIRE, 0)
         .setRarity(EnumRarity.rare)
         .setUnlocalizedName("schrabidium_sword")
         .setTextureName("hbm:schrabidium_sword");
      schrabidium_pickaxe = new ItemToolAbility(20.0F, 0.0, MainRegistry.tMatSchrab, ItemToolAbility.EnumToolType.PICKAXE)
         .addAbility(IWeaponAbility.RADIATION, 0)
         .addAbility(IToolAreaAbility.HAMMER, 1)
         .addAbility(IToolAreaAbility.HAMMER_FLAT, 1)
         .addAbility(IToolAreaAbility.RECURSION, 6)
         .addAbility(IToolHarvestAbility.SILK, 0)
         .addAbility(IToolHarvestAbility.LUCK, 4)
         .addAbility(IToolHarvestAbility.SMELTER, 0)
         .addAbility(IToolHarvestAbility.SHREDDER, 0)
         .setRarity(EnumRarity.rare)
         .setUnlocalizedName("schrabidium_pickaxe")
         .setTextureName("hbm:schrabidium_pickaxe");
      schrabidium_axe = new ItemToolAbility(25.0F, 0.0, MainRegistry.tMatSchrab, ItemToolAbility.EnumToolType.AXE)
         .addAbility(IWeaponAbility.RADIATION, 0)
         .addAbility(IToolAreaAbility.HAMMER, 1)
         .addAbility(IToolAreaAbility.HAMMER_FLAT, 1)
         .addAbility(IToolAreaAbility.RECURSION, 6)
         .addAbility(IToolHarvestAbility.SILK, 0)
         .addAbility(IToolHarvestAbility.LUCK, 4)
         .addAbility(IToolHarvestAbility.SMELTER, 0)
         .addAbility(IToolHarvestAbility.SHREDDER, 0)
         .addAbility(IWeaponAbility.BEHEADER, 0)
         .setRarity(EnumRarity.rare)
         .setUnlocalizedName("schrabidium_axe")
         .setTextureName("hbm:schrabidium_axe");
      schrabidium_shovel = new ItemToolAbility(15.0F, 0.0, MainRegistry.tMatSchrab, ItemToolAbility.EnumToolType.SHOVEL)
         .addAbility(IWeaponAbility.RADIATION, 0)
         .addAbility(IToolAreaAbility.HAMMER, 1)
         .addAbility(IToolAreaAbility.HAMMER_FLAT, 1)
         .addAbility(IToolAreaAbility.RECURSION, 6)
         .addAbility(IToolHarvestAbility.SILK, 0)
         .addAbility(IToolHarvestAbility.LUCK, 4)
         .addAbility(IToolHarvestAbility.SMELTER, 0)
         .addAbility(IToolHarvestAbility.SHREDDER, 0)
         .setRarity(EnumRarity.rare)
         .setUnlocalizedName("schrabidium_shovel")
         .setTextureName("hbm:schrabidium_shovel");
      schrabidium_hoe = new HoeSchrabidium(MainRegistry.tMatSchrab).setUnlocalizedName("schrabidium_hoe").setTextureName("hbm:schrabidium_hoe");
      titanium_sword = new ItemSwordAbility(6.5F, 0.0, MainRegistry.tMatTitan).setUnlocalizedName("titanium_sword").setTextureName("hbm:titanium_sword");
      titanium_pickaxe = new ItemToolAbility(4.5F, 0.0, MainRegistry.tMatTitan, ItemToolAbility.EnumToolType.PICKAXE)
         .setUnlocalizedName("titanium_pickaxe")
         .setTextureName("hbm:titanium_pickaxe");
      titanium_axe = new ItemToolAbility(5.5F, 0.0, MainRegistry.tMatTitan, ItemToolAbility.EnumToolType.AXE)
         .addAbility(IWeaponAbility.BEHEADER, 0)
         .setUnlocalizedName("titanium_axe")
         .setTextureName("hbm:titanium_axe");
      titanium_shovel = new ItemToolAbility(3.5F, 0.0, MainRegistry.tMatTitan, ItemToolAbility.EnumToolType.SHOVEL)
         .setUnlocalizedName("titanium_shovel")
         .setTextureName("hbm:titanium_shovel");
      titanium_hoe = new ModHoe(MainRegistry.tMatTitan).setUnlocalizedName("titanium_hoe").setTextureName("hbm:titanium_hoe");
      steel_sword = new ItemSwordAbility(6.0F, 0.0, MainRegistry.tMatSteel)
         .addAbility(IWeaponAbility.STUN, 0)
         .setUnlocalizedName("steel_sword")
         .setTextureName("hbm:steel_sword");
      steel_pickaxe = new ItemToolAbility(4.0F, 0.0, MainRegistry.tMatSteel, ItemToolAbility.EnumToolType.PICKAXE)
         .addAbility(IToolAreaAbility.RECURSION, 0)
         .setUnlocalizedName("steel_pickaxe")
         .setTextureName("hbm:steel_pickaxe");
      steel_axe = new ItemToolAbility(5.0F, 0.0, MainRegistry.tMatSteel, ItemToolAbility.EnumToolType.AXE)
         .addAbility(IToolAreaAbility.RECURSION, 0)
         .addAbility(IWeaponAbility.BEHEADER, 0)
         .setUnlocalizedName("steel_axe")
         .setTextureName("hbm:steel_axe");
      steel_shovel = new ItemToolAbility(3.0F, 0.0, MainRegistry.tMatSteel, ItemToolAbility.EnumToolType.SHOVEL)
         .addAbility(IToolAreaAbility.RECURSION, 0)
         .setUnlocalizedName("steel_shovel")
         .setTextureName("hbm:steel_shovel");
      steel_hoe = new ModHoe(MainRegistry.tMatSteel).setUnlocalizedName("steel_hoe").setTextureName("hbm:steel_hoe");
      alloy_sword = new ItemSwordAbility(8.0F, 0.0, MainRegistry.tMatAlloy)
         .addAbility(IWeaponAbility.STUN, 0)
         .setUnlocalizedName("alloy_sword")
         .setTextureName("hbm:alloy_sword");
      alloy_pickaxe = new ItemToolAbility(5.0F, 0.0, MainRegistry.tMatAlloy, ItemToolAbility.EnumToolType.PICKAXE)
         .addAbility(IToolAreaAbility.RECURSION, 0)
         .setUnlocalizedName("alloy_pickaxe")
         .setTextureName("hbm:alloy_pickaxe");
      alloy_axe = new ItemToolAbility(7.0F, 0.0, MainRegistry.tMatAlloy, ItemToolAbility.EnumToolType.AXE)
         .addAbility(IToolAreaAbility.RECURSION, 0)
         .addAbility(IWeaponAbility.BEHEADER, 0)
         .setUnlocalizedName("alloy_axe")
         .setTextureName("hbm:alloy_axe");
      alloy_shovel = new ItemToolAbility(4.0F, 0.0, MainRegistry.tMatAlloy, ItemToolAbility.EnumToolType.SHOVEL)
         .addAbility(IToolAreaAbility.RECURSION, 0)
         .setUnlocalizedName("alloy_shovel")
         .setTextureName("hbm:alloy_shovel");
      alloy_hoe = new ModHoe(MainRegistry.tMatAlloy).setUnlocalizedName("alloy_hoe").setTextureName("hbm:alloy_hoe");
      cmb_sword = new ItemSwordAbility(35.0F, 0.0, MainRegistry.tMatCMB)
         .addAbility(IWeaponAbility.STUN, 0)
         .addAbility(IWeaponAbility.VAMPIRE, 0)
         .setUnlocalizedName("cmb_sword")
         .setTextureName("hbm:cmb_sword");
      cmb_pickaxe = new ItemToolAbility(10.0F, 0.0, MainRegistry.tMatCMB, ItemToolAbility.EnumToolType.PICKAXE)
         .addAbility(IToolAreaAbility.RECURSION, 2)
         .addAbility(IToolHarvestAbility.SMELTER, 0)
         .addAbility(IToolHarvestAbility.SILK, 0)
         .addAbility(IToolHarvestAbility.LUCK, 2)
         .setUnlocalizedName("cmb_pickaxe")
         .setTextureName("hbm:cmb_pickaxe");
      cmb_axe = new ItemToolAbility(30.0F, 0.0, MainRegistry.tMatCMB, ItemToolAbility.EnumToolType.AXE)
         .addAbility(IToolAreaAbility.RECURSION, 2)
         .addAbility(IToolHarvestAbility.SMELTER, 0)
         .addAbility(IToolHarvestAbility.SILK, 0)
         .addAbility(IToolHarvestAbility.LUCK, 2)
         .addAbility(IWeaponAbility.BEHEADER, 0)
         .setUnlocalizedName("cmb_axe")
         .setTextureName("hbm:cmb_axe");
      cmb_shovel = new ItemToolAbility(8.0F, 0.0, MainRegistry.tMatCMB, ItemToolAbility.EnumToolType.SHOVEL)
         .addAbility(IToolAreaAbility.RECURSION, 2)
         .addAbility(IToolHarvestAbility.SMELTER, 0)
         .addAbility(IToolHarvestAbility.SILK, 0)
         .addAbility(IToolHarvestAbility.LUCK, 2)
         .setUnlocalizedName("cmb_shovel")
         .setTextureName("hbm:cmb_shovel");
      cmb_hoe = new ModHoe(MainRegistry.tMatCMB).setUnlocalizedName("cmb_hoe").setTextureName("hbm:cmb_hoe");
      elec_sword = new ItemSwordAbilityPower(12.5F, 0.0, MainRegistry.tMatElec, 500000L, 1000L, 100L)
         .addAbility(IWeaponAbility.STUN, 2)
         .setUnlocalizedName("elec_sword")
         .setTextureName("hbm:elec_sword_anim");
      elec_pickaxe = new ItemToolAbilityPower(6.0F, 0.0, MainRegistry.tMatElec, ItemToolAbility.EnumToolType.PICKAXE, 500000L, 1000L, 100L)
         .addAbility(IToolAreaAbility.HAMMER, 0)
         .addAbility(IToolAreaAbility.HAMMER_FLAT, 0)
         .addAbility(IToolAreaAbility.RECURSION, 2)
         .addAbility(IToolHarvestAbility.SILK, 0)
         .addAbility(IToolHarvestAbility.LUCK, 1)
         .setUnlocalizedName("elec_pickaxe")
         .setTextureName("hbm:elec_drill_anim");
      elec_axe = new ItemToolAbilityPower(10.0F, 0.0, MainRegistry.tMatElec, ItemToolAbility.EnumToolType.AXE, 500000L, 1000L, 100L)
         .addAbility(IToolAreaAbility.HAMMER, 0)
         .addAbility(IToolAreaAbility.HAMMER_FLAT, 0)
         .addAbility(IToolAreaAbility.RECURSION, 2)
         .addAbility(IToolHarvestAbility.SILK, 0)
         .addAbility(IToolHarvestAbility.LUCK, 1)
         .addAbility(IWeaponAbility.CHAINSAW, 0)
         .addAbility(IWeaponAbility.BEHEADER, 0)
         .setShears()
         .setUnlocalizedName("elec_axe")
         .setTextureName("hbm:elec_chainsaw_anim");
      elec_shovel = new ItemToolAbilityPower(5.0F, 0.0, MainRegistry.tMatElec, ItemToolAbility.EnumToolType.SHOVEL, 500000L, 1000L, 100L)
         .addAbility(IToolAreaAbility.HAMMER, 0)
         .addAbility(IToolAreaAbility.HAMMER_FLAT, 0)
         .addAbility(IToolAreaAbility.RECURSION, 2)
         .addAbility(IToolHarvestAbility.SILK, 0)
         .addAbility(IToolHarvestAbility.LUCK, 1)
         .setUnlocalizedName("elec_shovel")
         .setTextureName("hbm:elec_shovel_anim");
      desh_sword = new ItemSwordAbility(12.5F, 0.0, MainRegistry.tMatDesh)
         .addAbility(IWeaponAbility.STUN, 0)
         .setUnlocalizedName("desh_sword")
         .setTextureName("hbm:desh_sword");
      desh_pickaxe = new ItemToolAbility(5.0F, -0.05, MainRegistry.tMatDesh, ItemToolAbility.EnumToolType.PICKAXE)
         .addAbility(IToolAreaAbility.HAMMER, 0)
         .addAbility(IToolAreaAbility.HAMMER_FLAT, 0)
         .addAbility(IToolAreaAbility.RECURSION, 0)
         .addAbility(IToolHarvestAbility.SILK, 0)
         .addAbility(IToolHarvestAbility.LUCK, 1)
         .setUnlocalizedName("desh_pickaxe")
         .setTextureName("hbm:desh_pickaxe");
      desh_axe = new ItemToolAbility(7.5F, -0.05, MainRegistry.tMatDesh, ItemToolAbility.EnumToolType.AXE)
         .addAbility(IToolAreaAbility.HAMMER, 0)
         .addAbility(IToolAreaAbility.HAMMER_FLAT, 0)
         .addAbility(IToolAreaAbility.RECURSION, 0)
         .addAbility(IToolHarvestAbility.SILK, 0)
         .addAbility(IToolHarvestAbility.LUCK, 1)
         .addAbility(IWeaponAbility.BEHEADER, 0)
         .setUnlocalizedName("desh_axe")
         .setTextureName("hbm:desh_axe");
      desh_shovel = new ItemToolAbility(4.0F, -0.05, MainRegistry.tMatDesh, ItemToolAbility.EnumToolType.SHOVEL)
         .addAbility(IToolAreaAbility.HAMMER, 0)
         .addAbility(IToolAreaAbility.HAMMER_FLAT, 0)
         .addAbility(IToolAreaAbility.RECURSION, 0)
         .addAbility(IToolHarvestAbility.SILK, 0)
         .addAbility(IToolHarvestAbility.LUCK, 1)
         .setUnlocalizedName("desh_shovel")
         .setTextureName("hbm:desh_shovel");
      desh_hoe = new ModHoe(MainRegistry.tMatDesh).setUnlocalizedName("desh_hoe").setTextureName("hbm:desh_hoe");
      cobalt_sword = new ItemSwordAbility(12.0F, 0.0, MainRegistry.tMatCobalt).setUnlocalizedName("cobalt_sword").setTextureName("hbm:cobalt_sword");
      cobalt_pickaxe = new ItemToolAbility(4.0F, 0.0, MainRegistry.tMatCobalt, ItemToolAbility.EnumToolType.PICKAXE)
         .addAbility(IToolAreaAbility.RECURSION, 1)
         .addAbility(IToolHarvestAbility.SILK, 0)
         .addAbility(IToolHarvestAbility.LUCK, 0)
         .setUnlocalizedName("cobalt_pickaxe")
         .setTextureName("hbm:cobalt_pickaxe");
      cobalt_axe = new ItemToolAbility(6.0F, 0.0, MainRegistry.tMatCobalt, ItemToolAbility.EnumToolType.AXE)
         .addAbility(IToolAreaAbility.RECURSION, 1)
         .addAbility(IToolHarvestAbility.SILK, 0)
         .addAbility(IToolHarvestAbility.LUCK, 0)
         .addAbility(IWeaponAbility.BEHEADER, 0)
         .setUnlocalizedName("cobalt_axe")
         .setTextureName("hbm:cobalt_axe");
      cobalt_shovel = new ItemToolAbility(3.5F, 0.0, MainRegistry.tMatCobalt, ItemToolAbility.EnumToolType.SHOVEL)
         .addAbility(IToolAreaAbility.RECURSION, 1)
         .addAbility(IToolHarvestAbility.SILK, 0)
         .addAbility(IToolHarvestAbility.LUCK, 0)
         .setUnlocalizedName("cobalt_shovel")
         .setTextureName("hbm:cobalt_shovel");
      cobalt_hoe = new ModHoe(MainRegistry.tMatCobalt).setUnlocalizedName("cobalt_hoe").setTextureName("hbm:cobalt_hoe");
      ToolMaterial matDecCobalt = EnumHelper.addToolMaterial("HBM_COBALT2", 3, 2500, 15.0F, 2.5F, 75).setRepairItem(new ItemStack(ingot_cobalt));
      cobalt_decorated_sword = new ItemSwordAbility(15.0F, 0.0, matDecCobalt)
         .addAbility(IWeaponAbility.BOBBLE, 0)
         .setUnlocalizedName("cobalt_decorated_sword")
         .setTextureName("hbm:cobalt_decorated_sword");
      cobalt_decorated_pickaxe = new ItemToolAbility(6.0F, 0.0, matDecCobalt, ItemToolAbility.EnumToolType.PICKAXE)
         .addAbility(IToolAreaAbility.RECURSION, 1)
         .addAbility(IToolAreaAbility.HAMMER, 0)
         .addAbility(IToolAreaAbility.HAMMER_FLAT, 0)
         .addAbility(IToolHarvestAbility.SILK, 0)
         .addAbility(IToolHarvestAbility.LUCK, 2)
         .setUnlocalizedName("cobalt_decorated_pickaxe")
         .setTextureName("hbm:cobalt_decorated_pickaxe");
      cobalt_decorated_axe = new ItemToolAbility(8.0F, 0.0, matDecCobalt, ItemToolAbility.EnumToolType.AXE)
         .addAbility(IToolAreaAbility.RECURSION, 1)
         .addAbility(IToolAreaAbility.HAMMER, 0)
         .addAbility(IToolAreaAbility.HAMMER_FLAT, 0)
         .addAbility(IToolHarvestAbility.SILK, 0)
         .addAbility(IToolHarvestAbility.LUCK, 2)
         .addAbility(IWeaponAbility.BEHEADER, 0)
         .setUnlocalizedName("cobalt_decorated_axe")
         .setTextureName("hbm:cobalt_decorated_axe");
      cobalt_decorated_shovel = new ItemToolAbility(5.0F, 0.0, matDecCobalt, ItemToolAbility.EnumToolType.SHOVEL)
         .addAbility(IToolAreaAbility.RECURSION, 1)
         .addAbility(IToolAreaAbility.HAMMER, 0)
         .addAbility(IToolAreaAbility.HAMMER_FLAT, 0)
         .addAbility(IToolHarvestAbility.SILK, 0)
         .addAbility(IToolHarvestAbility.LUCK, 2)
         .setUnlocalizedName("cobalt_decorated_shovel")
         .setTextureName("hbm:cobalt_decorated_shovel");
      cobalt_decorated_hoe = new ModHoe(matDecCobalt).setUnlocalizedName("cobalt_decorated_hoe").setTextureName("hbm:cobalt_decorated_hoe");
      ToolMaterial matStarmetal = EnumHelper.addToolMaterial("HBM_STARMETAL", 3, 3000, 20.0F, 2.5F, 100).setRepairItem(new ItemStack(ingot_starmetal));
      starmetal_sword = new ItemSwordAbility(25.0F, 0.0, matStarmetal)
         .addAbility(IWeaponAbility.BEHEADER, 0)
         .addAbility(IWeaponAbility.STUN, 1)
         .addAbility(IWeaponAbility.BOBBLE, 0)
         .setUnlocalizedName("starmetal_sword")
         .setTextureName("hbm:starmetal_sword");
      starmetal_pickaxe = new ItemToolAbility(8.0F, 0.0, matStarmetal, ItemToolAbility.EnumToolType.PICKAXE)
         .addAbility(IToolAreaAbility.RECURSION, 3)
         .addAbility(IToolAreaAbility.HAMMER, 1)
         .addAbility(IToolAreaAbility.HAMMER_FLAT, 1)
         .addAbility(IToolHarvestAbility.SILK, 0)
         .addAbility(IToolHarvestAbility.LUCK, 4)
         .addAbility(IWeaponAbility.STUN, 1)
         .setUnlocalizedName("starmetal_pickaxe")
         .setTextureName("hbm:starmetal_pickaxe");
      starmetal_axe = new ItemToolAbility(12.0F, 0.0, matStarmetal, ItemToolAbility.EnumToolType.AXE)
         .addAbility(IToolAreaAbility.RECURSION, 3)
         .addAbility(IToolAreaAbility.HAMMER, 1)
         .addAbility(IToolAreaAbility.HAMMER_FLAT, 1)
         .addAbility(IToolHarvestAbility.SILK, 0)
         .addAbility(IToolHarvestAbility.LUCK, 4)
         .addAbility(IWeaponAbility.BEHEADER, 0)
         .addAbility(IWeaponAbility.STUN, 1)
         .setUnlocalizedName("starmetal_axe")
         .setTextureName("hbm:starmetal_axe");
      starmetal_shovel = new ItemToolAbility(7.0F, 0.0, matStarmetal, ItemToolAbility.EnumToolType.SHOVEL)
         .addAbility(IToolAreaAbility.RECURSION, 3)
         .addAbility(IToolAreaAbility.HAMMER, 1)
         .addAbility(IToolAreaAbility.HAMMER_FLAT, 1)
         .addAbility(IToolHarvestAbility.SILK, 0)
         .addAbility(IToolHarvestAbility.LUCK, 4)
         .addAbility(IWeaponAbility.STUN, 1)
         .setUnlocalizedName("starmetal_shovel")
         .setTextureName("hbm:starmetal_shovel");
      starmetal_hoe = new ModHoe(matStarmetal).setUnlocalizedName("starmetal_hoe").setTextureName("hbm:starmetal_hoe");
      centri_stick = new ItemToolAbility(3.0F, 0.0, MainRegistry.tMatElec, ItemToolAbility.EnumToolType.MINER)
         .addAbility(IToolHarvestAbility.CENTRIFUGE, 0)
         .setMaxDamage(50)
         .setUnlocalizedName("centri_stick")
         .setTextureName("hbm:centri_stick");
      smashing_hammer = new ItemToolAbility(12.0F, -0.1, MainRegistry.tMatSteel, ItemToolAbility.EnumToolType.MINER)
         .addAbility(IToolHarvestAbility.SHREDDER, 0)
         .setMaxDamage(2500)
         .setUnlocalizedName("smashing_hammer")
         .setTextureName("hbm:smashing_hammer");
      ToolMaterial matBismuth = EnumHelper.addToolMaterial("HBM_BISMUTH", 4, 0, 50.0F, 0.0F, 200).setRepairItem(new ItemStack(ingot_bismuth));
      bismuth_pickaxe = new ItemToolAbility(15.0F, 0.0, matBismuth, ItemToolAbility.EnumToolType.MINER)
         .addAbility(IToolAreaAbility.HAMMER, 1)
         .addAbility(IToolAreaAbility.HAMMER_FLAT, 1)
         .addAbility(IToolAreaAbility.RECURSION, 1)
         .addAbility(IToolHarvestAbility.SHREDDER, 0)
         .addAbility(IToolHarvestAbility.LUCK, 1)
         .addAbility(IToolHarvestAbility.SILK, 0)
         .addAbility(IWeaponAbility.STUN, 2)
         .addAbility(IWeaponAbility.VAMPIRE, 0)
         .addAbility(IWeaponAbility.BEHEADER, 0)
         .setDepthRockBreaker()
         .setUnlocalizedName("bismuth_pickaxe")
         .setTextureName("hbm:bismuth_pickaxe");
      bismuth_axe = new ItemToolAbility(25.0F, 0.0, matBismuth, ItemToolAbility.EnumToolType.AXE)
         .addAbility(IToolAreaAbility.HAMMER, 1)
         .addAbility(IToolAreaAbility.HAMMER_FLAT, 1)
         .addAbility(IToolAreaAbility.RECURSION, 1)
         .addAbility(IToolHarvestAbility.SHREDDER, 0)
         .addAbility(IToolHarvestAbility.LUCK, 1)
         .addAbility(IToolHarvestAbility.SILK, 0)
         .addAbility(IWeaponAbility.STUN, 3)
         .addAbility(IWeaponAbility.VAMPIRE, 1)
         .addAbility(IWeaponAbility.BEHEADER, 0)
         .setUnlocalizedName("bismuth_axe")
         .setTextureName("hbm:bismuth_axe");
      ToolMaterial matVolcano = EnumHelper.addToolMaterial("HBM_VOLCANIC", 4, 0, 50.0F, 0.0F, 200).setRepairItem(new ItemStack(ingot_bismuth));
      volcanic_pickaxe = new ItemToolAbility(15.0F, 0.0, matVolcano, ItemToolAbility.EnumToolType.MINER)
         .addAbility(IToolAreaAbility.HAMMER, 1)
         .addAbility(IToolAreaAbility.HAMMER_FLAT, 1)
         .addAbility(IToolAreaAbility.RECURSION, 1)
         .addAbility(IToolHarvestAbility.SMELTER, 0)
         .addAbility(IToolHarvestAbility.LUCK, 2)
         .addAbility(IToolHarvestAbility.SILK, 0)
         .addAbility(IWeaponAbility.FIRE, 0)
         .addAbility(IWeaponAbility.VAMPIRE, 0)
         .addAbility(IWeaponAbility.BEHEADER, 0)
         .setDepthRockBreaker()
         .setUnlocalizedName("volcanic_pickaxe")
         .setTextureName("hbm:volcanic_pickaxe");
      volcanic_axe = new ItemToolAbility(25.0F, 0.0, matVolcano, ItemToolAbility.EnumToolType.AXE)
         .addAbility(IToolAreaAbility.HAMMER, 1)
         .addAbility(IToolAreaAbility.HAMMER_FLAT, 1)
         .addAbility(IToolAreaAbility.RECURSION, 1)
         .addAbility(IToolHarvestAbility.SMELTER, 0)
         .addAbility(IToolHarvestAbility.LUCK, 2)
         .addAbility(IToolHarvestAbility.SILK, 0)
         .addAbility(IWeaponAbility.FIRE, 1)
         .addAbility(IWeaponAbility.VAMPIRE, 1)
         .addAbility(IWeaponAbility.BEHEADER, 0)
         .setUnlocalizedName("volcanic_axe")
         .setTextureName("hbm:volcanic_axe");
      ToolMaterial matChlorophyte = EnumHelper.addToolMaterial("HBM_CHLOROPHYTE", 4, 0, 75.0F, 0.0F, 200).setRepairItem(new ItemStack(powder_chlorophyte));
      chlorophyte_pickaxe = new ItemToolAbility(20.0F, 0.0, matChlorophyte, ItemToolAbility.EnumToolType.MINER)
         .addAbility(IToolAreaAbility.HAMMER, 1)
         .addAbility(IToolAreaAbility.HAMMER_FLAT, 1)
         .addAbility(IToolAreaAbility.RECURSION, 1)
         .addAbility(IToolHarvestAbility.LUCK, 3)
         .addAbility(IToolHarvestAbility.CENTRIFUGE, 0)
         .addAbility(IToolHarvestAbility.MERCURY, 0)
         .addAbility(IWeaponAbility.STUN, 3)
         .addAbility(IWeaponAbility.VAMPIRE, 2)
         .addAbility(IWeaponAbility.BEHEADER, 0)
         .setDepthRockBreaker()
         .setUnlocalizedName("chlorophyte_pickaxe")
         .setTextureName("hbm:chlorophyte_pickaxe");
      chlorophyte_axe = new ItemToolAbility(50.0F, 0.0, matChlorophyte, ItemToolAbility.EnumToolType.AXE)
         .addAbility(IToolAreaAbility.HAMMER, 1)
         .addAbility(IToolAreaAbility.HAMMER_FLAT, 1)
         .addAbility(IToolAreaAbility.RECURSION, 1)
         .addAbility(IToolHarvestAbility.LUCK, 3)
         .addAbility(IWeaponAbility.STUN, 4)
         .addAbility(IWeaponAbility.VAMPIRE, 3)
         .addAbility(IWeaponAbility.BEHEADER, 0)
         .setUnlocalizedName("chlorophyte_axe")
         .setTextureName("hbm:chlorophyte_axe");
      ToolMaterial matMese = EnumHelper.addToolMaterial("HBM_MESE", 4, 0, 100.0F, 0.0F, 200).setRepairItem(new ItemStack(plate_paa));
      mese_pickaxe = new ItemToolAbility(35.0F, 0.0, matMese, ItemToolAbility.EnumToolType.MINER)
         .addAbility(IToolAreaAbility.HAMMER, 2)
         .addAbility(IToolAreaAbility.HAMMER_FLAT, 2)
         .addAbility(IToolAreaAbility.RECURSION, 2)
         .addAbility(IToolHarvestAbility.CRYSTALLIZER, 0)
         .addAbility(IToolHarvestAbility.SILK, 0)
         .addAbility(IToolHarvestAbility.LUCK, 5)
         .addAbility(IToolAreaAbility.EXPLOSION, 3)
         .addAbility(IWeaponAbility.STUN, 3)
         .addAbility(IWeaponAbility.PHOSPHORUS, 0)
         .addAbility(IWeaponAbility.BEHEADER, 0)
         .setDepthRockBreaker()
         .setUnlocalizedName("mese_pickaxe")
         .setTextureName("hbm:mese_pickaxe");
      mese_axe = new ItemToolAbility(75.0F, 0.0, matMese, ItemToolAbility.EnumToolType.AXE)
         .addAbility(IToolAreaAbility.HAMMER, 2)
         .addAbility(IToolAreaAbility.HAMMER_FLAT, 2)
         .addAbility(IToolAreaAbility.RECURSION, 2)
         .addAbility(IToolHarvestAbility.SILK, 0)
         .addAbility(IToolHarvestAbility.LUCK, 5)
         .addAbility(IToolAreaAbility.EXPLOSION, 3)
         .addAbility(IWeaponAbility.STUN, 4)
         .addAbility(IWeaponAbility.PHOSPHORUS, 1)
         .addAbility(IWeaponAbility.BEHEADER, 0)
         .setUnlocalizedName("mese_axe")
         .setTextureName("hbm:mese_axe");
      dnt_sword = new ItemSwordAbility(12.0F, 0.0, matMese).setUnlocalizedName("dnt_sword").setTextureName("hbm:dnt_sword");
      ToolMaterial matDwarf = EnumHelper.addToolMaterial("HBM_DWARVEN", 2, 0, 4.0F, 0.0F, 10).setRepairItem(new ItemStack(ingot_copper));
      dwarven_pickaxe = new ItemToolAbility(5.0F, -0.1, matDwarf, ItemToolAbility.EnumToolType.MINER)
         .addAbility(IToolAreaAbility.HAMMER, 0)
         .addAbility(IToolAreaAbility.HAMMER_FLAT, 0)
         .setUnlocalizedName("dwarven_pickaxe")
         .setMaxDamage(250)
         .setTextureName("hbm:dwarven_pickaxe");
      ToolMaterial matMeteorite = EnumHelper.addToolMaterial("HBM_METEORITE", 4, 0, 50.0F, 0.0F, 200).setRepairItem(new ItemStack(plate_paa));
      meteorite_sword = new ItemSwordMeteorite(9.0F, 0.0, matMeteorite).setUnlocalizedName("meteorite_sword").setTextureName("hbm:meteorite_sword");
      meteorite_sword_seared = new ItemSwordMeteorite(10.0F, 0.0, matMeteorite)
         .setUnlocalizedName("meteorite_sword_seared")
         .setTextureName("hbm:meteorite_sword");
      meteorite_sword_reforged = new ItemSwordMeteorite(12.5F, 0.0, matMeteorite)
         .setUnlocalizedName("meteorite_sword_reforged")
         .setTextureName("hbm:meteorite_sword");
      meteorite_sword_hardened = new ItemSwordMeteorite(15.0F, 0.0, matMeteorite)
         .setUnlocalizedName("meteorite_sword_hardened")
         .setTextureName("hbm:meteorite_sword");
      meteorite_sword_alloyed = new ItemSwordMeteorite(17.5F, 0.0, matMeteorite)
         .setUnlocalizedName("meteorite_sword_alloyed")
         .setTextureName("hbm:meteorite_sword");
      meteorite_sword_machined = new ItemSwordMeteorite(20.0F, 0.0, matMeteorite)
         .setUnlocalizedName("meteorite_sword_machined")
         .setTextureName("hbm:meteorite_sword");
      meteorite_sword_treated = new ItemSwordMeteorite(22.5F, 0.0, matMeteorite)
         .setUnlocalizedName("meteorite_sword_treated")
         .setTextureName("hbm:meteorite_sword");
      meteorite_sword_etched = new ItemSwordMeteorite(25.0F, 0.0, matMeteorite)
         .setUnlocalizedName("meteorite_sword_etched")
         .setTextureName("hbm:meteorite_sword");
      meteorite_sword_bred = new ItemSwordMeteorite(30.0F, 0.0, matMeteorite).setUnlocalizedName("meteorite_sword_bred").setTextureName("hbm:meteorite_sword");
      meteorite_sword_irradiated = new ItemSwordMeteorite(35.0F, 0.0, matMeteorite)
         .setUnlocalizedName("meteorite_sword_irradiated")
         .setTextureName("hbm:meteorite_sword");
      meteorite_sword_fused = new ItemSwordMeteorite(50.0F, 0.0, matMeteorite)
         .setUnlocalizedName("meteorite_sword_fused")
         .setTextureName("hbm:meteorite_sword");
      meteorite_sword_baleful = new ItemSwordMeteorite(75.0F, 0.0, matMeteorite)
         .setUnlocalizedName("meteorite_sword_baleful")
         .setTextureName("hbm:meteorite_sword");
      mask_of_infamy = new MaskOfInfamy(ArmorMaterial.IRON, 0).setUnlocalizedName("mask_of_infamy").setMaxStackSize(1).setTextureName("hbm:mask_of_infamy");
      hazmat_helmet = new ArmorHazmatMask(MainRegistry.aMatHaz, 0, "hbm:textures/armor/hazmat_1.png")
         .setUnlocalizedName("hazmat_helmet")
         .setTextureName("hbm:hazmat_helmet");
      hazmat_plate = new ArmorHazmat(MainRegistry.aMatHaz, 1, "hbm:textures/armor/hazmat_1.png")
         .setUnlocalizedName("hazmat_plate")
         .setTextureName("hbm:hazmat_plate");
      hazmat_legs = new ArmorHazmat(MainRegistry.aMatHaz, 2, "hbm:textures/armor/hazmat_2.png")
         .setUnlocalizedName("hazmat_legs")
         .setTextureName("hbm:hazmat_legs");
      hazmat_boots = new ArmorHazmat(MainRegistry.aMatHaz, 3, "hbm:textures/armor/hazmat_1.png")
         .setUnlocalizedName("hazmat_boots")
         .setTextureName("hbm:hazmat_boots");
      hazmat_helmet_red = new ArmorHazmatMask(MainRegistry.aMatHaz2, 0, "hbm:textures/models/ModelHazRed.png")
         .setUnlocalizedName("hazmat_helmet_red")
         .setTextureName("hbm:hazmat_helmet_red");
      hazmat_plate_red = new ArmorHazmat(MainRegistry.aMatHaz2, 1, "hbm:textures/armor/hazmat_1_red.png")
         .setUnlocalizedName("hazmat_plate_red")
         .setTextureName("hbm:hazmat_plate_red");
      hazmat_legs_red = new ArmorHazmat(MainRegistry.aMatHaz2, 2, "hbm:textures/armor/hazmat_2_red.png")
         .setUnlocalizedName("hazmat_legs_red")
         .setTextureName("hbm:hazmat_legs_red");
      hazmat_boots_red = new ArmorHazmat(MainRegistry.aMatHaz2, 3, "hbm:textures/armor/hazmat_1_red.png")
         .setUnlocalizedName("hazmat_boots_red")
         .setTextureName("hbm:hazmat_boots_red");
      hazmat_helmet_grey = new ArmorHazmatMask(MainRegistry.aMatHaz3, 0, "hbm:textures/models/ModelHazGrey.png")
         .setUnlocalizedName("hazmat_helmet_grey")
         .setTextureName("hbm:hazmat_helmet_grey");
      hazmat_plate_grey = new ArmorHazmat(MainRegistry.aMatHaz3, 1, "hbm:textures/armor/hazmat_1_grey.png")
         .cloneStats((ArmorFSB)hazmat_helmet_grey)
         .setUnlocalizedName("hazmat_plate_grey")
         .setTextureName("hbm:hazmat_plate_grey");
      hazmat_legs_grey = new ArmorHazmat(MainRegistry.aMatHaz3, 2, "hbm:textures/armor/hazmat_2_grey.png")
         .cloneStats((ArmorFSB)hazmat_helmet_grey)
         .setUnlocalizedName("hazmat_legs_grey")
         .setTextureName("hbm:hazmat_legs_grey");
      hazmat_boots_grey = new ArmorHazmat(MainRegistry.aMatHaz3, 3, "hbm:textures/armor/hazmat_1_grey.png")
         .cloneStats((ArmorFSB)hazmat_helmet_grey)
         .setUnlocalizedName("hazmat_boots_grey")
         .setTextureName("hbm:hazmat_boots_grey");
      hazmat_paa_helmet = new ArmorHazmatMask(MainRegistry.aMatPaa, 0, "hbm:textures/armor/hazmat_paa_1.png")
         .setUnlocalizedName("hazmat_paa_helmet")
         .setTextureName("hbm:hazmat_paa_helmet");
      hazmat_paa_plate = new ArmorHazmat(MainRegistry.aMatPaa, 1, "hbm:textures/armor/hazmat_paa_1.png")
         .cloneStats((ArmorFSB)hazmat_paa_helmet)
         .setUnlocalizedName("hazmat_paa_plate")
         .setTextureName("hbm:hazmat_paa_plate");
      hazmat_paa_legs = new ArmorHazmat(MainRegistry.aMatPaa, 2, "hbm:textures/armor/hazmat_paa_2.png")
         .cloneStats((ArmorFSB)hazmat_paa_helmet)
         .setUnlocalizedName("hazmat_paa_legs")
         .setTextureName("hbm:hazmat_paa_legs");
      hazmat_paa_boots = new ArmorHazmat(MainRegistry.aMatPaa, 3, "hbm:textures/armor/hazmat_paa_1.png")
         .cloneStats((ArmorFSB)hazmat_paa_helmet)
         .setUnlocalizedName("hazmat_paa_boots")
         .setTextureName("hbm:hazmat_paa_boots");
      ArmorMaterial aMatLiquidator = EnumHelper.addArmorMaterial("HBM_LIQUIDATOR", 750, new int[]{3, 8, 6, 3}, 10);
      aMatLiquidator.customCraftingMaterial = plate_lead;
      liquidator_helmet = new ArmorLiquidatorMask(aMatLiquidator, 0, "hbm:textures/armor/liquidator_helmet.png")
         .setStep("hbm:step.metal")
         .setJump("hbm:step.iron_jump")
         .setFall("hbm:step.iron_land")
         .setUnlocalizedName("liquidator_helmet")
         .setMaxStackSize(1)
         .setTextureName("hbm:liquidator_helmet");
      liquidator_plate = new ArmorLiquidator(aMatLiquidator, 1, "hbm:textures/armor/liquidator_1.png")
         .cloneStats((ArmorFSB)liquidator_helmet)
         .setUnlocalizedName("liquidator_plate")
         .setMaxStackSize(1)
         .setTextureName("hbm:liquidator_plate");
      liquidator_legs = new ArmorLiquidator(aMatLiquidator, 2, "hbm:textures/armor/liquidator_2.png")
         .cloneStats((ArmorFSB)liquidator_helmet)
         .setUnlocalizedName("liquidator_legs")
         .setMaxStackSize(1)
         .setTextureName("hbm:liquidator_legs");
      liquidator_boots = new ArmorLiquidator(aMatLiquidator, 3, "hbm:textures/armor/liquidator_1.png")
         .cloneStats((ArmorFSB)liquidator_helmet)
         .setUnlocalizedName("liquidator_boots")
         .setMaxStackSize(1)
         .setTextureName("hbm:liquidator_boots");
      jetpack_boost = new JetpackBooster(Fluids.BALEFIRE, 32000)
         .setUnlocalizedName("jetpack_boost")
         .setCreativeTab(CreativeTabs.tabCombat)
         .setMaxStackSize(1)
         .setTextureName("hbm:jetpack_boost");
      jetpack_break = new JetpackBreak(Fluids.KEROSENE, 12000)
         .setUnlocalizedName("jetpack_break")
         .setCreativeTab(CreativeTabs.tabCombat)
         .setMaxStackSize(1)
         .setTextureName("hbm:jetpack_break");
      jetpack_fly = new JetpackRegular(Fluids.KEROSENE, 12000)
         .setUnlocalizedName("jetpack_fly")
         .setCreativeTab(CreativeTabs.tabCombat)
         .setMaxStackSize(1)
         .setTextureName("hbm:jetpack_fly");
      jetpack_vector = new JetpackVectorized(Fluids.KEROSENE, 16000)
         .setUnlocalizedName("jetpack_vector")
         .setCreativeTab(CreativeTabs.tabCombat)
         .setMaxStackSize(1)
         .setTextureName("hbm:jetpack_vector");
      wings_murk = new WingsMurk().setUnlocalizedName("wings_murk").setCreativeTab(CreativeTabs.tabCombat).setMaxStackSize(1).setTextureName("hbm:wings_murk");
      wings_limp = new WingsMurk().setUnlocalizedName("wings_limp").setCreativeTab(CreativeTabs.tabCombat).setMaxStackSize(1).setTextureName("hbm:wings_limp");
      schrabidium_hammer = new WeaponSpecial(MainRegistry.tMatHammmer)
         .setUnlocalizedName("schrabidium_hammer")
         .setMaxStackSize(1)
         .setTextureName("hbm:schrabidium_hammer");
      shimmer_sledge = new WeaponSpecial(MainRegistry.enumToolMaterialSledge)
         .setUnlocalizedName("shimmer_sledge")
         .setMaxStackSize(1)
         .setTextureName("hbm:shimmer_sledge_original");
      shimmer_axe = new WeaponSpecial(MainRegistry.enumToolMaterialSledge)
         .setUnlocalizedName("shimmer_axe")
         .setMaxStackSize(1)
         .setTextureName("hbm:shimmer_axe");
      bottle_opener = new WeaponSpecial(MainRegistry.enumToolMaterialBottleOpener)
         .setUnlocalizedName("bottle_opener")
         .setCreativeTab(MainRegistry.consumableTab)
         .setMaxStackSize(1)
         .setTextureName("hbm:bottle_opener");
      pch = new WeaponSpecial(MainRegistry.tMatHammmer)
         .setUnlocalizedName("pch")
         .setMaxStackSize(1)
         .setCreativeTab(null)
         .setTextureName("hbm:schrabidium_hammer");
      matchstick = new ItemMatch().setUnlocalizedName("matchstick").setCreativeTab(CreativeTabs.tabTools).setFull3D().setTextureName("hbm:matchstick");
      balefire_and_steel = new ItemBalefireMatch()
         .setUnlocalizedName("balefire_and_steel")
         .setCreativeTab(CreativeTabs.tabTools)
         .setFull3D()
         .setTextureName("hbm:balefire_and_steel");
      crowbar = new ModSword(MainRegistry.tMatSteel).setUnlocalizedName("crowbar").setFull3D().setTextureName("hbm:crowbar");
      wrench_flipped = new WeaponSpecial(MainRegistry.tMatElec).setUnlocalizedName("wrench_flipped").setMaxStackSize(1).setTextureName("hbm:wrench_flipped");
      memespoon = new WeaponSpecial(MainRegistry.tMatSteel).setUnlocalizedName("memespoon").setMaxStackSize(1).setTextureName("hbm:memespoon");
      wood_gavel = new WeaponSpecial(ToolMaterial.WOOD).setUnlocalizedName("wood_gavel").setMaxStackSize(1).setTextureName("hbm:wood_gavel");
      lead_gavel = new WeaponSpecial(MainRegistry.tMatSteel).setUnlocalizedName("lead_gavel").setMaxStackSize(1).setTextureName("hbm:lead_gavel");
      diamond_gavel = new WeaponSpecial(ToolMaterial.EMERALD).setUnlocalizedName("diamond_gavel").setMaxStackSize(1).setTextureName("hbm:diamond_gavel");
      ToolMaterial matMeseGavel = EnumHelper.addToolMaterial("HBM_MESEGAVEL", 4, 0, 50.0F, 0.0F, 200).setRepairItem(new ItemStack(plate_paa));
      mese_gavel = new ItemSwordAbility(250.0F, 1.5, matMeseGavel)
         .addAbility(IWeaponAbility.PHOSPHORUS, 0)
         .addAbility(IWeaponAbility.RADIATION, 2)
         .addAbility(IWeaponAbility.STUN, 3)
         .addAbility(IWeaponAbility.VAMPIRE, 4)
         .addAbility(IWeaponAbility.BEHEADER, 0)
         .setUnlocalizedName("mese_gavel")
         .setMaxStackSize(1)
         .setTextureName("hbm:mese_gavel");
      pipe_lead = new ModSword(MainRegistry.enumToolMaterialPipeLead).setUnlocalizedName("weapon_pipe_lead").setFull3D().setTextureName("hbm:pipe_lead");
      reer_graar = new ModSword(MainRegistry.tMatTitan).setUnlocalizedName("reer_graar").setFull3D().setTextureName("hbm:reer_graar_hd");
      stopsign = new WeaponSpecial(MainRegistry.tMatAlloy).setUnlocalizedName("stopsign").setTextureName("hbm:stopsign");
      sopsign = new WeaponSpecial(MainRegistry.tMatAlloy).setUnlocalizedName("sopsign").setTextureName("hbm:sopsign");
      chernobylsign = new WeaponSpecial(MainRegistry.tMatAlloy).setUnlocalizedName("chernobylsign").setTextureName("hbm:chernobylsign");
      crystal_horn = new ItemCustomLore().setUnlocalizedName("crystal_horn").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:crystal_horn");
      crystal_charred = new ItemCustomLore().setUnlocalizedName("crystal_charred").setCreativeTab(MainRegistry.partsTab).setTextureName("hbm:crystal_charred");
      bucket_mud = new ItemModBucket(ModBlocks.mud_block)
         .setUnlocalizedName("bucket_mud")
         .setContainerItem(Items.bucket)
         .setCreativeTab(MainRegistry.blockTab)
         .setTextureName("hbm:bucket_mud");
      bucket_acid = new ItemModBucket(ModBlocks.acid_block)
         .setUnlocalizedName("bucket_acid")
         .setContainerItem(Items.bucket)
         .setCreativeTab(MainRegistry.blockTab)
         .setTextureName("hbm:bucket_acid");
      bucket_toxic = new ItemModBucket(ModBlocks.toxic_block)
         .setUnlocalizedName("bucket_toxic")
         .setContainerItem(Items.bucket)
         .setCreativeTab(MainRegistry.blockTab)
         .setTextureName("hbm:bucket_toxic");
      bucket_schrabidic_acid = new ItemModBucket(ModBlocks.schrabidic_block)
         .setUnlocalizedName("bucket_schrabidic_acid")
         .setContainerItem(Items.bucket)
         .setCreativeTab(MainRegistry.blockTab)
         .setTextureName("hbm:bucket_schrabidic_acid");
      bucket_sulfuric_acid = new ItemModBucket(ModBlocks.sulfuric_acid_block)
         .setUnlocalizedName("bucket_sulfuric_acid")
         .setContainerItem(Items.bucket)
         .setCreativeTab(MainRegistry.blockTab)
         .setTextureName("hbm:bucket_sulfuric_acid");
      door_metal = new ItemModDoor().setUnlocalizedName("door_metal").setCreativeTab(MainRegistry.blockTab).setTextureName("hbm:door_metal");
      door_office = new ItemModDoor().setUnlocalizedName("door_office").setCreativeTab(MainRegistry.blockTab).setTextureName("hbm:door_office");
      door_bunker = new ItemModDoor().setUnlocalizedName("door_bunker").setCreativeTab(MainRegistry.blockTab).setTextureName("hbm:door_bunker");
      door_red = new ItemModDoor().setUnlocalizedName("door_red").setCreativeTab(null).setTextureName("hbm:door_red");
      record_lc = new ItemModRecord("lc").setUnlocalizedName("record_lc").setCreativeTab(CreativeTabs.tabMisc).setTextureName("hbm:record_lc");
      record_ss = new ItemModRecord("ss").setUnlocalizedName("record_ss").setCreativeTab(CreativeTabs.tabMisc).setTextureName("hbm:record_ss");
      record_vc = new ItemModRecord("vc").setUnlocalizedName("record_vc").setCreativeTab(CreativeTabs.tabMisc).setTextureName("hbm:record_vc");
      record_glass = new ItemModRecord("glass").setUnlocalizedName("record_glass").setCreativeTab(null).setTextureName("hbm:record_glass");
      book_guide = new ItemGuideBook().setUnlocalizedName("book_guide").setCreativeTab(MainRegistry.consumableTab).setTextureName("hbm:book_guide");
      book_lore = new ItemBookLore().setUnlocalizedName("book_lore").setCreativeTab(null).setTextureName("hbm:book_pages");
      holotape_image = new ItemHolotapeImage().setUnlocalizedName("holotape_image").setCreativeTab(null).setTextureName("hbm:holotape");
      holotape_damaged = new Item().setUnlocalizedName("holotape_damaged").setCreativeTab(null).setTextureName("hbm:holotape_damaged");
      clay_tablet = new ItemClayTablet().setUnlocalizedName("clay_tablet").setCreativeTab(null).setTextureName("hbm:clay_tablet");
      polaroid = new ItemPolaroid()
         .setUnlocalizedName("polaroid")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.consumableTab)
         .setTextureName("hbm:polaroid_" + MainRegistry.polaroidID);
      glitch = new ItemGlitch()
         .setUnlocalizedName("glitch")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.consumableTab)
         .setTextureName("hbm:glitch_" + MainRegistry.polaroidID);
      book_secret = new ItemCustomLore()
         .setUnlocalizedName("book_secret")
         .setCreativeTab(MainRegistry.polaroidID == 11 ? MainRegistry.consumableTab : null)
         .setTextureName("hbm:book_secret");
      book_of_ = new ItemBook().setUnlocalizedName("book_of_").setMaxStackSize(1).setCreativeTab(null).setTextureName("hbm:book_of_");
      page_of_ = new ItemEnumMulti(ItemEnums.EnumPages.class, true, false)
         .setUnlocalizedName("page_of_")
         .setMaxStackSize(1)
         .setCreativeTab(null)
         .setTextureName("hbm:page_of_");
      book_lemegeton = new ItemBookLemegeton()
         .setUnlocalizedName("book_lemegeton")
         .setMaxStackSize(1)
         .setCreativeTab(null)
         .setTextureName("hbm:book_lemegeton");
      burnt_bark = new ItemCustomLore().setUnlocalizedName("burnt_bark").setCreativeTab(null).setTextureName("hbm:burnt_bark");
      chlorine1 = new Item().setUnlocalizedName("chlorine1").setTextureName("hbm:chlorine1");
      chlorine2 = new Item().setUnlocalizedName("chlorine2").setTextureName("hbm:chlorine2");
      chlorine3 = new Item().setUnlocalizedName("chlorine3").setTextureName("hbm:chlorine3");
      chlorine4 = new Item().setUnlocalizedName("chlorine4").setTextureName("hbm:chlorine4");
      chlorine5 = new Item().setUnlocalizedName("chlorine5").setTextureName("hbm:chlorine5");
      chlorine6 = new Item().setUnlocalizedName("chlorine6").setTextureName("hbm:chlorine6");
      chlorine7 = new Item().setUnlocalizedName("chlorine7").setTextureName("hbm:chlorine7");
      chlorine8 = new Item().setUnlocalizedName("chlorine8").setTextureName("hbm:chlorine8");
      pc1 = new Item().setUnlocalizedName("pc1").setTextureName("hbm:pc1");
      pc2 = new Item().setUnlocalizedName("pc2").setTextureName("hbm:pc2");
      pc3 = new Item().setUnlocalizedName("pc3").setTextureName("hbm:pc3");
      pc4 = new Item().setUnlocalizedName("pc4").setTextureName("hbm:pc4");
      pc5 = new Item().setUnlocalizedName("pc5").setTextureName("hbm:pc5");
      pc6 = new Item().setUnlocalizedName("pc6").setTextureName("hbm:pc6");
      pc7 = new Item().setUnlocalizedName("pc7").setTextureName("hbm:pc7");
      pc8 = new Item().setUnlocalizedName("pc8").setTextureName("hbm:pc8");
      cloud1 = new Item().setUnlocalizedName("cloud1").setTextureName("hbm:cloud1");
      cloud2 = new Item().setUnlocalizedName("cloud2").setTextureName("hbm:cloud2");
      cloud3 = new Item().setUnlocalizedName("cloud3").setTextureName("hbm:cloud3");
      cloud4 = new Item().setUnlocalizedName("cloud4").setTextureName("hbm:cloud4");
      cloud5 = new Item().setUnlocalizedName("cloud5").setTextureName("hbm:cloud5");
      cloud6 = new Item().setUnlocalizedName("cloud6").setTextureName("hbm:cloud6");
      cloud7 = new Item().setUnlocalizedName("cloud7").setTextureName("hbm:cloud7");
      cloud8 = new Item().setUnlocalizedName("cloud8").setTextureName("hbm:cloud8");
      orange1 = new Item().setUnlocalizedName("orange1").setTextureName("hbm:orange1");
      orange2 = new Item().setUnlocalizedName("orange2").setTextureName("hbm:orange2");
      orange3 = new Item().setUnlocalizedName("orange3").setTextureName("hbm:orange3");
      orange4 = new Item().setUnlocalizedName("orange4").setTextureName("hbm:orange4");
      orange5 = new Item().setUnlocalizedName("orange5").setTextureName("hbm:orange5");
      orange6 = new Item().setUnlocalizedName("orange6").setTextureName("hbm:orange6");
      orange7 = new Item().setUnlocalizedName("orange7").setTextureName("hbm:orange7");
      orange8 = new Item().setUnlocalizedName("orange8").setTextureName("hbm:orange8");
      template_folder = new Item().setUnlocalizedName("template_folder").setTextureName("hbm:template_folder");
      nothing = new Item().setUnlocalizedName("nothing").setTextureName("hbm:nothing");
      broken_item = new BrokenItem().setUnlocalizedName("broken_item").setTextureName("hbm:broken_item");
      achievement_icon = new ItemEnumMulti(ItemEnums.EnumAchievementType.class, true, true).setUnlocalizedName("achievement_icon");
      mysteryshovel = new ItemMS().setUnlocalizedName("mysteryshovel").setFull3D().setMaxStackSize(1).setTextureName("hbm:cursed_shovel");
      memory = new ItemBattery(92233720368547758L, 100000000000000L, 100000000000000L)
         .setUnlocalizedName("memory")
         .setMaxStackSize(1)
         .setTextureName("hbm:mo8_anim");
      conveyor_wand = new ItemConveyorWand()
         .setUnlocalizedName("conveyor_wand")
         .setCreativeTab(MainRegistry.machineTab)
         .setFull3D()
         .setTextureName("hbm:wand_s");
      if (Loader.isModLoaded("OpenComputers")) {
         rtty_card = new ItemRTTYCard()
            .setUnlocalizedName("rtty_card")
            .setMaxStackSize(1)
            .setCreativeTab(MainRegistry.machineTab)
            .setTextureName("hbm:rtty_card");
      }

      GunFactory.init();
      FluidContainerRegistry.registerFluidContainer(new FluidStack(ModBlocks.mud_fluid, 1000), new ItemStack(bucket_mud), new ItemStack(Items.bucket));
      FluidContainerRegistry.registerFluidContainer(new FluidStack(ModBlocks.acid_fluid, 1000), new ItemStack(bucket_acid), new ItemStack(Items.bucket));
      FluidContainerRegistry.registerFluidContainer(new FluidStack(ModBlocks.toxic_fluid, 1000), new ItemStack(bucket_toxic), new ItemStack(Items.bucket));
      FluidContainerRegistry.registerFluidContainer(
         new FluidStack(ModBlocks.schrabidic_fluid, 1000), new ItemStack(bucket_schrabidic_acid), new ItemStack(Items.bucket)
      );
      FluidContainerRegistry.registerFluidContainer(
         new FluidStack(ModBlocks.sulfuric_acid_fluid, 1000), new ItemStack(bucket_sulfuric_acid), new ItemStack(Items.bucket)
      );
      BucketHandler.INSTANCE.buckets.put(ModBlocks.mud_block, bucket_mud);
      BucketHandler.INSTANCE.buckets.put(ModBlocks.acid_block, bucket_acid);
      BucketHandler.INSTANCE.buckets.put(ModBlocks.toxic_block, bucket_toxic);
      BucketHandler.INSTANCE.buckets.put(ModBlocks.schrabidic_block, bucket_schrabidic_acid);
      BucketHandler.INSTANCE.buckets.put(ModBlocks.sulfuric_acid_block, bucket_sulfuric_acid);
      MinecraftForge.EVENT_BUS.register(BucketHandler.INSTANCE);
      coal_eternal.setContainerItem(coal_eternal);
   }

   private static void registerItem() {
      excludeNEI.add(item_secret);
      excludeNEI.add(meteorite_sword_seared);
      excludeNEI.add(meteorite_sword_reforged);
      excludeNEI.add(meteorite_sword_hardened);
      excludeNEI.add(meteorite_sword_alloyed);
      excludeNEI.add(meteorite_sword_machined);
      excludeNEI.add(meteorite_sword_treated);
      excludeNEI.add(meteorite_sword_etched);
      excludeNEI.add(meteorite_sword_bred);
      excludeNEI.add(meteorite_sword_irradiated);
      excludeNEI.add(meteorite_sword_fused);
      excludeNEI.add(meteorite_sword_baleful);
      GameRegistry.registerItem(redstone_sword, redstone_sword.getUnlocalizedName());
      GameRegistry.registerItem(big_sword, big_sword.getUnlocalizedName());
      GameRegistry.registerItem(ingot_uranium, ingot_uranium.getUnlocalizedName());
      GameRegistry.registerItem(ingot_u233, ingot_u233.getUnlocalizedName());
      GameRegistry.registerItem(ingot_u235, ingot_u235.getUnlocalizedName());
      GameRegistry.registerItem(ingot_u238, ingot_u238.getUnlocalizedName());
      GameRegistry.registerItem(ingot_u238m2, ingot_u238m2.getUnlocalizedName());
      GameRegistry.registerItem(ingot_th232, ingot_th232.getUnlocalizedName());
      GameRegistry.registerItem(ingot_plutonium, ingot_plutonium.getUnlocalizedName());
      GameRegistry.registerItem(ingot_pu238, ingot_pu238.getUnlocalizedName());
      GameRegistry.registerItem(ingot_pu239, ingot_pu239.getUnlocalizedName());
      GameRegistry.registerItem(ingot_pu240, ingot_pu240.getUnlocalizedName());
      GameRegistry.registerItem(ingot_pu241, ingot_pu241.getUnlocalizedName());
      GameRegistry.registerItem(ingot_pu_mix, ingot_pu_mix.getUnlocalizedName());
      GameRegistry.registerItem(ingot_am241, ingot_am241.getUnlocalizedName());
      GameRegistry.registerItem(ingot_am242, ingot_am242.getUnlocalizedName());
      GameRegistry.registerItem(ingot_am_mix, ingot_am_mix.getUnlocalizedName());
      GameRegistry.registerItem(ingot_neptunium, ingot_neptunium.getUnlocalizedName());
      GameRegistry.registerItem(ingot_polonium, ingot_polonium.getUnlocalizedName());
      GameRegistry.registerItem(ingot_technetium, ingot_technetium.getUnlocalizedName());
      GameRegistry.registerItem(ingot_co60, ingot_co60.getUnlocalizedName());
      GameRegistry.registerItem(ingot_sr90, ingot_sr90.getUnlocalizedName());
      GameRegistry.registerItem(ingot_au198, ingot_au198.getUnlocalizedName());
      GameRegistry.registerItem(ingot_pb209, ingot_pb209.getUnlocalizedName());
      GameRegistry.registerItem(ingot_ra226, ingot_ra226.getUnlocalizedName());
      GameRegistry.registerItem(ingot_titanium, ingot_titanium.getUnlocalizedName());
      GameRegistry.registerItem(ingot_copper, ingot_copper.getUnlocalizedName());
      GameRegistry.registerItem(ingot_red_copper, ingot_red_copper.getUnlocalizedName());
      GameRegistry.registerItem(ingot_tungsten, ingot_tungsten.getUnlocalizedName());
      GameRegistry.registerItem(ingot_tungsten_carbide, ingot_tungsten_carbide.getUnlocalizedName());
      GameRegistry.registerItem(ingot_aluminium, ingot_aluminium.getUnlocalizedName());
      GameRegistry.registerItem(ingot_steel, ingot_steel.getUnlocalizedName());
      GameRegistry.registerItem(ingot_tcalloy, ingot_tcalloy.getUnlocalizedName());
      GameRegistry.registerItem(ingot_cdalloy, ingot_cdalloy.getUnlocalizedName());
      GameRegistry.registerItem(ingot_bismuth_bronze, ingot_bismuth_bronze.getUnlocalizedName());
      GameRegistry.registerItem(ingot_arsenic_bronze, ingot_arsenic_bronze.getUnlocalizedName());
      GameRegistry.registerItem(ingot_bscco, ingot_bscco.getUnlocalizedName());
      GameRegistry.registerItem(ingot_lead, ingot_lead.getUnlocalizedName());
      GameRegistry.registerItem(ingot_bismuth, ingot_bismuth.getUnlocalizedName());
      GameRegistry.registerItem(ingot_arsenic, ingot_arsenic.getUnlocalizedName());
      GameRegistry.registerItem(ingot_calcium, ingot_calcium.getUnlocalizedName());
      GameRegistry.registerItem(ingot_cadmium, ingot_cadmium.getUnlocalizedName());
      GameRegistry.registerItem(ingot_tantalium, ingot_tantalium.getUnlocalizedName());
      GameRegistry.registerItem(ingot_silicon, ingot_silicon.getUnlocalizedName());
      GameRegistry.registerItem(ingot_niobium, ingot_niobium.getUnlocalizedName());
      GameRegistry.registerItem(ingot_beryllium, ingot_beryllium.getUnlocalizedName());
      GameRegistry.registerItem(ingot_cobalt, ingot_cobalt.getUnlocalizedName());
      GameRegistry.registerItem(ingot_boron, ingot_boron.getUnlocalizedName());
      GameRegistry.registerItem(ingot_graphite, ingot_graphite.getUnlocalizedName());
      GameRegistry.registerItem(ingot_firebrick, ingot_firebrick.getUnlocalizedName());
      GameRegistry.registerItem(ingot_dura_steel, ingot_dura_steel.getUnlocalizedName());
      GameRegistry.registerItem(ingot_polymer, ingot_polymer.getUnlocalizedName());
      GameRegistry.registerItem(ingot_bakelite, ingot_bakelite.getUnlocalizedName());
      GameRegistry.registerItem(ingot_biorubber, ingot_biorubber.getUnlocalizedName());
      GameRegistry.registerItem(ingot_rubber, ingot_rubber.getUnlocalizedName());
      GameRegistry.registerItem(ingot_pc, ingot_pc.getUnlocalizedName());
      GameRegistry.registerItem(ingot_pvc, ingot_pvc.getUnlocalizedName());
      GameRegistry.registerItem(ingot_mud, ingot_mud.getUnlocalizedName());
      GameRegistry.registerItem(ingot_cft, ingot_cft.getUnlocalizedName());
      GameRegistry.registerItem(ingot_schraranium, ingot_schraranium.getUnlocalizedName());
      GameRegistry.registerItem(ingot_schrabidium, ingot_schrabidium.getUnlocalizedName());
      GameRegistry.registerItem(ingot_schrabidate, ingot_schrabidate.getUnlocalizedName());
      GameRegistry.registerItem(ingot_magnetized_tungsten, ingot_magnetized_tungsten.getUnlocalizedName());
      GameRegistry.registerItem(ingot_combine_steel, ingot_combine_steel.getUnlocalizedName());
      GameRegistry.registerItem(ingot_solinium, ingot_solinium.getUnlocalizedName());
      GameRegistry.registerItem(ingot_gh336, ingot_gh336.getUnlocalizedName());
      GameRegistry.registerItem(ingot_uranium_fuel, ingot_uranium_fuel.getUnlocalizedName());
      GameRegistry.registerItem(ingot_thorium_fuel, ingot_thorium_fuel.getUnlocalizedName());
      GameRegistry.registerItem(ingot_plutonium_fuel, ingot_plutonium_fuel.getUnlocalizedName());
      GameRegistry.registerItem(ingot_neptunium_fuel, ingot_neptunium_fuel.getUnlocalizedName());
      GameRegistry.registerItem(ingot_mox_fuel, ingot_mox_fuel.getUnlocalizedName());
      GameRegistry.registerItem(ingot_americium_fuel, ingot_americium_fuel.getUnlocalizedName());
      GameRegistry.registerItem(ingot_schrabidium_fuel, ingot_schrabidium_fuel.getUnlocalizedName());
      GameRegistry.registerItem(ingot_hes, ingot_hes.getUnlocalizedName());
      GameRegistry.registerItem(ingot_les, ingot_les.getUnlocalizedName());
      GameRegistry.registerItem(ingot_australium, ingot_australium.getUnlocalizedName());
      GameRegistry.registerItem(ingot_lanthanium, ingot_lanthanium.getUnlocalizedName());
      GameRegistry.registerItem(ingot_actinium, ingot_actinium.getUnlocalizedName());
      GameRegistry.registerItem(ingot_desh, ingot_desh.getUnlocalizedName());
      GameRegistry.registerItem(ingot_ferrouranium, ingot_ferrouranium.getUnlocalizedName());
      GameRegistry.registerItem(ingot_starmetal, ingot_starmetal.getUnlocalizedName());
      GameRegistry.registerItem(ingot_gunmetal, ingot_gunmetal.getUnlocalizedName());
      GameRegistry.registerItem(ingot_weaponsteel, ingot_weaponsteel.getUnlocalizedName());
      GameRegistry.registerItem(ingot_saturnite, ingot_saturnite.getUnlocalizedName());
      GameRegistry.registerItem(ingot_euphemium, ingot_euphemium.getUnlocalizedName());
      GameRegistry.registerItem(ingot_dineutronium, ingot_dineutronium.getUnlocalizedName());
      GameRegistry.registerItem(ingot_electronium, ingot_electronium.getUnlocalizedName());
      GameRegistry.registerItem(ingot_smore, ingot_smore.getUnlocalizedName());
      GameRegistry.registerItem(ingot_osmiridium, ingot_osmiridium.getUnlocalizedName());
      GameRegistry.registerItem(ingot_steel_dusted, ingot_steel_dusted.getUnlocalizedName());
      GameRegistry.registerItem(ingot_chainsteel, ingot_chainsteel.getUnlocalizedName());
      GameRegistry.registerItem(ingot_meteorite, ingot_meteorite.getUnlocalizedName());
      GameRegistry.registerItem(ingot_meteorite_forged, ingot_meteorite_forged.getUnlocalizedName());
      GameRegistry.registerItem(blade_meteorite, blade_meteorite.getUnlocalizedName());
      GameRegistry.registerItem(ingot_phosphorus, ingot_phosphorus.getUnlocalizedName());
      GameRegistry.registerItem(lithium, lithium.getUnlocalizedName());
      GameRegistry.registerItem(ingot_zirconium, ingot_zirconium.getUnlocalizedName());
      GameRegistry.registerItem(ingot_semtex, ingot_semtex.getUnlocalizedName());
      GameRegistry.registerItem(ingot_c4, ingot_c4.getUnlocalizedName());
      GameRegistry.registerItem(oil_tar, oil_tar.getUnlocalizedName());
      GameRegistry.registerItem(solid_fuel, solid_fuel.getUnlocalizedName());
      GameRegistry.registerItem(solid_fuel_presto, solid_fuel_presto.getUnlocalizedName());
      GameRegistry.registerItem(solid_fuel_presto_triplet, solid_fuel_presto_triplet.getUnlocalizedName());
      GameRegistry.registerItem(solid_fuel_bf, solid_fuel_bf.getUnlocalizedName());
      GameRegistry.registerItem(solid_fuel_presto_bf, solid_fuel_presto_bf.getUnlocalizedName());
      GameRegistry.registerItem(solid_fuel_presto_triplet_bf, solid_fuel_presto_triplet_bf.getUnlocalizedName());
      GameRegistry.registerItem(rocket_fuel, rocket_fuel.getUnlocalizedName());
      GameRegistry.registerItem(ingot_fiberglass, ingot_fiberglass.getUnlocalizedName());
      GameRegistry.registerItem(ingot_asbestos, ingot_asbestos.getUnlocalizedName());
      GameRegistry.registerItem(ingot_raw, ingot_raw.getUnlocalizedName());
      GameRegistry.registerItem(nugget_raw, nugget_raw.getUnlocalizedName());
      GameRegistry.registerItem(billet_uranium, billet_uranium.getUnlocalizedName());
      GameRegistry.registerItem(billet_u233, billet_u233.getUnlocalizedName());
      GameRegistry.registerItem(billet_u235, billet_u235.getUnlocalizedName());
      GameRegistry.registerItem(billet_u238, billet_u238.getUnlocalizedName());
      GameRegistry.registerItem(billet_uzh, billet_uzh.getUnlocalizedName());
      GameRegistry.registerItem(billet_th232, billet_th232.getUnlocalizedName());
      GameRegistry.registerItem(billet_plutonium, billet_plutonium.getUnlocalizedName());
      GameRegistry.registerItem(billet_pu238, billet_pu238.getUnlocalizedName());
      GameRegistry.registerItem(billet_pu239, billet_pu239.getUnlocalizedName());
      GameRegistry.registerItem(billet_pu240, billet_pu240.getUnlocalizedName());
      GameRegistry.registerItem(billet_pu241, billet_pu241.getUnlocalizedName());
      GameRegistry.registerItem(billet_pu_mix, billet_pu_mix.getUnlocalizedName());
      GameRegistry.registerItem(billet_am241, billet_am241.getUnlocalizedName());
      GameRegistry.registerItem(billet_am242, billet_am242.getUnlocalizedName());
      GameRegistry.registerItem(billet_am_mix, billet_am_mix.getUnlocalizedName());
      GameRegistry.registerItem(billet_neptunium, billet_neptunium.getUnlocalizedName());
      GameRegistry.registerItem(billet_polonium, billet_polonium.getUnlocalizedName());
      GameRegistry.registerItem(billet_technetium, billet_technetium.getUnlocalizedName());
      GameRegistry.registerItem(billet_cobalt, billet_cobalt.getUnlocalizedName());
      GameRegistry.registerItem(billet_co60, billet_co60.getUnlocalizedName());
      GameRegistry.registerItem(billet_sr90, billet_sr90.getUnlocalizedName());
      GameRegistry.registerItem(billet_au198, billet_au198.getUnlocalizedName());
      GameRegistry.registerItem(billet_pb209, billet_pb209.getUnlocalizedName());
      GameRegistry.registerItem(billet_ra226, billet_ra226.getUnlocalizedName());
      GameRegistry.registerItem(billet_actinium, billet_actinium.getUnlocalizedName());
      GameRegistry.registerItem(billet_schrabidium, billet_schrabidium.getUnlocalizedName());
      GameRegistry.registerItem(billet_solinium, billet_solinium.getUnlocalizedName());
      GameRegistry.registerItem(billet_gh336, billet_gh336.getUnlocalizedName());
      GameRegistry.registerItem(billet_australium, billet_australium.getUnlocalizedName());
      GameRegistry.registerItem(billet_australium_lesser, billet_australium_lesser.getUnlocalizedName());
      GameRegistry.registerItem(billet_australium_greater, billet_australium_greater.getUnlocalizedName());
      GameRegistry.registerItem(billet_uranium_fuel, billet_uranium_fuel.getUnlocalizedName());
      GameRegistry.registerItem(billet_thorium_fuel, billet_thorium_fuel.getUnlocalizedName());
      GameRegistry.registerItem(billet_plutonium_fuel, billet_plutonium_fuel.getUnlocalizedName());
      GameRegistry.registerItem(billet_neptunium_fuel, billet_neptunium_fuel.getUnlocalizedName());
      GameRegistry.registerItem(billet_mox_fuel, billet_mox_fuel.getUnlocalizedName());
      GameRegistry.registerItem(billet_americium_fuel, billet_americium_fuel.getUnlocalizedName());
      GameRegistry.registerItem(billet_les, billet_les.getUnlocalizedName());
      GameRegistry.registerItem(billet_schrabidium_fuel, billet_schrabidium_fuel.getUnlocalizedName());
      GameRegistry.registerItem(billet_hes, billet_hes.getUnlocalizedName());
      GameRegistry.registerItem(billet_po210be, billet_po210be.getUnlocalizedName());
      GameRegistry.registerItem(billet_ra226be, billet_ra226be.getUnlocalizedName());
      GameRegistry.registerItem(billet_pu238be, billet_pu238be.getUnlocalizedName());
      GameRegistry.registerItem(billet_beryllium, billet_beryllium.getUnlocalizedName());
      GameRegistry.registerItem(billet_bismuth, billet_bismuth.getUnlocalizedName());
      GameRegistry.registerItem(billet_silicon, billet_silicon.getUnlocalizedName());
      GameRegistry.registerItem(billet_zirconium, billet_zirconium.getUnlocalizedName());
      GameRegistry.registerItem(billet_zfb_bismuth, billet_zfb_bismuth.getUnlocalizedName());
      GameRegistry.registerItem(billet_zfb_pu241, billet_zfb_pu241.getUnlocalizedName());
      GameRegistry.registerItem(billet_zfb_am_mix, billet_zfb_am_mix.getUnlocalizedName());
      GameRegistry.registerItem(billet_yharonite, billet_yharonite.getUnlocalizedName());
      GameRegistry.registerItem(billet_balefire_gold, billet_balefire_gold.getUnlocalizedName());
      GameRegistry.registerItem(billet_flashlead, billet_flashlead.getUnlocalizedName());
      GameRegistry.registerItem(billet_nuclear_waste, billet_nuclear_waste.getUnlocalizedName());
      GameRegistry.registerItem(cinnebar, cinnebar.getUnlocalizedName());
      GameRegistry.registerItem(nugget_mercury, nugget_mercury.getUnlocalizedName());
      GameRegistry.registerItem(ingot_mercury, ingot_mercury.getUnlocalizedName());
      GameRegistry.registerItem(bottle_mercury, bottle_mercury.getUnlocalizedName());
      GameRegistry.registerItem(coke, coke.getUnlocalizedName());
      GameRegistry.registerItem(lignite, lignite.getUnlocalizedName());
      GameRegistry.registerItem(coal_infernal, coal_infernal.getUnlocalizedName());
      GameRegistry.registerItem(coal_eternal, coal_eternal.getUnlocalizedName());
      GameRegistry.registerItem(briquette, briquette.getUnlocalizedName());
      GameRegistry.registerItem(sulfur, sulfur.getUnlocalizedName());
      GameRegistry.registerItem(niter, niter.getUnlocalizedName());
      GameRegistry.registerItem(nitra, nitra.getUnlocalizedName());
      GameRegistry.registerItem(nitra_small, nitra_small.getUnlocalizedName());
      GameRegistry.registerItem(fluorite, fluorite.getUnlocalizedName());
      GameRegistry.registerItem(powder_coal, powder_coal.getUnlocalizedName());
      GameRegistry.registerItem(powder_coal_tiny, powder_coal_tiny.getUnlocalizedName());
      GameRegistry.registerItem(powder_iron, powder_iron.getUnlocalizedName());
      GameRegistry.registerItem(powder_gold, powder_gold.getUnlocalizedName());
      GameRegistry.registerItem(powder_lapis, powder_lapis.getUnlocalizedName());
      GameRegistry.registerItem(powder_quartz, powder_quartz.getUnlocalizedName());
      GameRegistry.registerItem(powder_diamond, powder_diamond.getUnlocalizedName());
      GameRegistry.registerItem(powder_emerald, powder_emerald.getUnlocalizedName());
      GameRegistry.registerItem(powder_uranium, powder_uranium.getUnlocalizedName());
      GameRegistry.registerItem(powder_plutonium, powder_plutonium.getUnlocalizedName());
      GameRegistry.registerItem(powder_neptunium, powder_neptunium.getUnlocalizedName());
      GameRegistry.registerItem(powder_polonium, powder_polonium.getUnlocalizedName());
      GameRegistry.registerItem(powder_co60, powder_co60.getUnlocalizedName());
      GameRegistry.registerItem(powder_sr90, powder_sr90.getUnlocalizedName());
      GameRegistry.registerItem(powder_sr90_tiny, powder_sr90_tiny.getUnlocalizedName());
      GameRegistry.registerItem(powder_i131, powder_i131.getUnlocalizedName());
      GameRegistry.registerItem(powder_i131_tiny, powder_i131_tiny.getUnlocalizedName());
      GameRegistry.registerItem(powder_xe135, powder_xe135.getUnlocalizedName());
      GameRegistry.registerItem(powder_xe135_tiny, powder_xe135_tiny.getUnlocalizedName());
      GameRegistry.registerItem(powder_cs137, powder_cs137.getUnlocalizedName());
      GameRegistry.registerItem(powder_cs137_tiny, powder_cs137_tiny.getUnlocalizedName());
      GameRegistry.registerItem(powder_au198, powder_au198.getUnlocalizedName());
      GameRegistry.registerItem(powder_ra226, powder_ra226.getUnlocalizedName());
      GameRegistry.registerItem(powder_at209, powder_at209.getUnlocalizedName());
      GameRegistry.registerItem(powder_titanium, powder_titanium.getUnlocalizedName());
      GameRegistry.registerItem(powder_copper, powder_copper.getUnlocalizedName());
      GameRegistry.registerItem(powder_red_copper, powder_red_copper.getUnlocalizedName());
      GameRegistry.registerItem(powder_tungsten, powder_tungsten.getUnlocalizedName());
      GameRegistry.registerItem(powder_aluminium, powder_aluminium.getUnlocalizedName());
      GameRegistry.registerItem(powder_steel, powder_steel.getUnlocalizedName());
      GameRegistry.registerItem(powder_steel_tiny, powder_steel_tiny.getUnlocalizedName());
      GameRegistry.registerItem(powder_tcalloy, powder_tcalloy.getUnlocalizedName());
      GameRegistry.registerItem(powder_lead, powder_lead.getUnlocalizedName());
      GameRegistry.registerItem(powder_bismuth, powder_bismuth.getUnlocalizedName());
      GameRegistry.registerItem(powder_calcium, powder_calcium.getUnlocalizedName());
      GameRegistry.registerItem(powder_cadmium, powder_cadmium.getUnlocalizedName());
      GameRegistry.registerItem(powder_coltan_ore, powder_coltan_ore.getUnlocalizedName());
      GameRegistry.registerItem(powder_coltan, powder_coltan.getUnlocalizedName());
      GameRegistry.registerItem(powder_tantalium, powder_tantalium.getUnlocalizedName());
      GameRegistry.registerItem(powder_tektite, powder_tektite.getUnlocalizedName());
      GameRegistry.registerItem(powder_paleogenite, powder_paleogenite.getUnlocalizedName());
      GameRegistry.registerItem(powder_paleogenite_tiny, powder_paleogenite_tiny.getUnlocalizedName());
      GameRegistry.registerItem(powder_impure_osmiridium, powder_impure_osmiridium.getUnlocalizedName());
      GameRegistry.registerItem(powder_borax, powder_borax.getUnlocalizedName());
      GameRegistry.registerItem(powder_chlorocalcite, powder_chlorocalcite.getUnlocalizedName());
      GameRegistry.registerItem(powder_molysite, powder_molysite.getUnlocalizedName());
      GameRegistry.registerItem(powder_yellowcake, powder_yellowcake.getUnlocalizedName());
      GameRegistry.registerItem(powder_beryllium, powder_beryllium.getUnlocalizedName());
      GameRegistry.registerItem(powder_dura_steel, powder_dura_steel.getUnlocalizedName());
      GameRegistry.registerItem(powder_polymer, powder_polymer.getUnlocalizedName());
      GameRegistry.registerItem(powder_bakelite, powder_bakelite.getUnlocalizedName());
      GameRegistry.registerItem(powder_schrabidium, powder_schrabidium.getUnlocalizedName());
      GameRegistry.registerItem(powder_schrabidate, powder_schrabidate.getUnlocalizedName());
      GameRegistry.registerItem(powder_magnetized_tungsten, powder_magnetized_tungsten.getUnlocalizedName());
      GameRegistry.registerItem(powder_chlorophyte, powder_chlorophyte.getUnlocalizedName());
      GameRegistry.registerItem(powder_combine_steel, powder_combine_steel.getUnlocalizedName());
      GameRegistry.registerItem(powder_lithium, powder_lithium.getUnlocalizedName());
      GameRegistry.registerItem(powder_lithium_tiny, powder_lithium_tiny.getUnlocalizedName());
      GameRegistry.registerItem(powder_zirconium, powder_zirconium.getUnlocalizedName());
      GameRegistry.registerItem(powder_sodium, powder_sodium.getUnlocalizedName());
      GameRegistry.registerItem(powder_lignite, powder_lignite.getUnlocalizedName());
      GameRegistry.registerItem(powder_iodine, powder_iodine.getUnlocalizedName());
      GameRegistry.registerItem(powder_thorium, powder_thorium.getUnlocalizedName());
      GameRegistry.registerItem(powder_neodymium, powder_neodymium.getUnlocalizedName());
      GameRegistry.registerItem(powder_neodymium_tiny, powder_neodymium_tiny.getUnlocalizedName());
      GameRegistry.registerItem(powder_astatine, powder_astatine.getUnlocalizedName());
      GameRegistry.registerItem(powder_caesium, powder_caesium.getUnlocalizedName());
      GameRegistry.registerItem(powder_australium, powder_australium.getUnlocalizedName());
      GameRegistry.registerItem(powder_strontium, powder_strontium.getUnlocalizedName());
      GameRegistry.registerItem(powder_cobalt, powder_cobalt.getUnlocalizedName());
      GameRegistry.registerItem(powder_cobalt_tiny, powder_cobalt_tiny.getUnlocalizedName());
      GameRegistry.registerItem(powder_bromine, powder_bromine.getUnlocalizedName());
      GameRegistry.registerItem(powder_niobium, powder_niobium.getUnlocalizedName());
      GameRegistry.registerItem(powder_niobium_tiny, powder_niobium_tiny.getUnlocalizedName());
      GameRegistry.registerItem(powder_tennessine, powder_tennessine.getUnlocalizedName());
      GameRegistry.registerItem(powder_cerium, powder_cerium.getUnlocalizedName());
      GameRegistry.registerItem(powder_cerium_tiny, powder_cerium_tiny.getUnlocalizedName());
      GameRegistry.registerItem(powder_lanthanium, powder_lanthanium.getUnlocalizedName());
      GameRegistry.registerItem(powder_lanthanium_tiny, powder_lanthanium_tiny.getUnlocalizedName());
      GameRegistry.registerItem(powder_actinium, powder_actinium.getUnlocalizedName());
      GameRegistry.registerItem(powder_actinium_tiny, powder_actinium_tiny.getUnlocalizedName());
      GameRegistry.registerItem(powder_boron, powder_boron.getUnlocalizedName());
      GameRegistry.registerItem(powder_boron_tiny, powder_boron_tiny.getUnlocalizedName());
      GameRegistry.registerItem(powder_asbestos, powder_asbestos.getUnlocalizedName());
      GameRegistry.registerItem(powder_magic, powder_magic.getUnlocalizedName());
      GameRegistry.registerItem(powder_sawdust, powder_sawdust.getUnlocalizedName());
      GameRegistry.registerItem(powder_flux, powder_flux.getUnlocalizedName());
      GameRegistry.registerItem(powder_fertilizer, powder_fertilizer.getUnlocalizedName());
      GameRegistry.registerItem(powder_balefire, powder_balefire.getUnlocalizedName());
      GameRegistry.registerItem(powder_semtex_mix, powder_semtex_mix.getUnlocalizedName());
      GameRegistry.registerItem(powder_desh_mix, powder_desh_mix.getUnlocalizedName());
      GameRegistry.registerItem(powder_desh_ready, powder_desh_ready.getUnlocalizedName());
      GameRegistry.registerItem(powder_desh, powder_desh.getUnlocalizedName());
      GameRegistry.registerItem(powder_nitan_mix, powder_nitan_mix.getUnlocalizedName());
      GameRegistry.registerItem(powder_spark_mix, powder_spark_mix.getUnlocalizedName());
      GameRegistry.registerItem(powder_meteorite, powder_meteorite.getUnlocalizedName());
      GameRegistry.registerItem(powder_meteorite_tiny, powder_meteorite_tiny.getUnlocalizedName());
      GameRegistry.registerItem(powder_euphemium, powder_euphemium.getUnlocalizedName());
      GameRegistry.registerItem(powder_dineutronium, powder_dineutronium.getUnlocalizedName());
      GameRegistry.registerItem(dust, dust.getUnlocalizedName());
      GameRegistry.registerItem(dust_tiny, dust_tiny.getUnlocalizedName());
      GameRegistry.registerItem(fallout, fallout.getUnlocalizedName());
      GameRegistry.registerItem(powder_ash, powder_ash.getUnlocalizedName());
      GameRegistry.registerItem(powder_limestone, powder_limestone.getUnlocalizedName());
      GameRegistry.registerItem(powder_cement, powder_cement.getUnlocalizedName());
      GameRegistry.registerItem(powder_fire, powder_fire.getUnlocalizedName());
      GameRegistry.registerItem(powder_ice, powder_ice.getUnlocalizedName());
      GameRegistry.registerItem(powder_poison, powder_poison.getUnlocalizedName());
      GameRegistry.registerItem(powder_thermite, powder_thermite.getUnlocalizedName());
      GameRegistry.registerItem(powder_power, powder_power.getUnlocalizedName());
      GameRegistry.registerItem(cordite, cordite.getUnlocalizedName());
      GameRegistry.registerItem(ballistite, ballistite.getUnlocalizedName());
      GameRegistry.registerItem(ball_dynamite, ball_dynamite.getUnlocalizedName());
      GameRegistry.registerItem(ball_tnt, ball_tnt.getUnlocalizedName());
      GameRegistry.registerItem(ball_tatb, ball_tatb.getUnlocalizedName());
      GameRegistry.registerItem(ball_resin, ball_resin.getUnlocalizedName());
      GameRegistry.registerItem(ball_fireclay, ball_fireclay.getUnlocalizedName());
      GameRegistry.registerItem(ore_bedrock, ore_bedrock.getUnlocalizedName());
      GameRegistry.registerItem(ore_centrifuged, ore_centrifuged.getUnlocalizedName());
      GameRegistry.registerItem(ore_cleaned, ore_cleaned.getUnlocalizedName());
      GameRegistry.registerItem(ore_separated, ore_separated.getUnlocalizedName());
      GameRegistry.registerItem(ore_purified, ore_purified.getUnlocalizedName());
      GameRegistry.registerItem(ore_nitrated, ore_nitrated.getUnlocalizedName());
      GameRegistry.registerItem(ore_nitrocrystalline, ore_nitrocrystalline.getUnlocalizedName());
      GameRegistry.registerItem(ore_deepcleaned, ore_deepcleaned.getUnlocalizedName());
      GameRegistry.registerItem(ore_seared, ore_seared.getUnlocalizedName());
      GameRegistry.registerItem(ore_enriched, ore_enriched.getUnlocalizedName());
      GameRegistry.registerItem(ore_byproduct, ore_byproduct.getUnlocalizedName());
      GameRegistry.registerItem(bedrock_ore_base, bedrock_ore_base.getUnlocalizedName());
      GameRegistry.registerItem(bedrock_ore, bedrock_ore.getUnlocalizedName());
      GameRegistry.registerItem(bedrock_ore_fragment, bedrock_ore_fragment.getUnlocalizedName());
      GameRegistry.registerItem(crystal_coal, crystal_coal.getUnlocalizedName());
      GameRegistry.registerItem(crystal_iron, crystal_iron.getUnlocalizedName());
      GameRegistry.registerItem(crystal_gold, crystal_gold.getUnlocalizedName());
      GameRegistry.registerItem(crystal_redstone, crystal_redstone.getUnlocalizedName());
      GameRegistry.registerItem(crystal_lapis, crystal_lapis.getUnlocalizedName());
      GameRegistry.registerItem(crystal_diamond, crystal_diamond.getUnlocalizedName());
      GameRegistry.registerItem(crystal_uranium, crystal_uranium.getUnlocalizedName());
      GameRegistry.registerItem(crystal_thorium, crystal_thorium.getUnlocalizedName());
      GameRegistry.registerItem(crystal_plutonium, crystal_plutonium.getUnlocalizedName());
      GameRegistry.registerItem(crystal_titanium, crystal_titanium.getUnlocalizedName());
      GameRegistry.registerItem(crystal_sulfur, crystal_sulfur.getUnlocalizedName());
      GameRegistry.registerItem(crystal_niter, crystal_niter.getUnlocalizedName());
      GameRegistry.registerItem(crystal_copper, crystal_copper.getUnlocalizedName());
      GameRegistry.registerItem(crystal_tungsten, crystal_tungsten.getUnlocalizedName());
      GameRegistry.registerItem(crystal_aluminium, crystal_aluminium.getUnlocalizedName());
      GameRegistry.registerItem(crystal_fluorite, crystal_fluorite.getUnlocalizedName());
      GameRegistry.registerItem(crystal_beryllium, crystal_beryllium.getUnlocalizedName());
      GameRegistry.registerItem(crystal_lead, crystal_lead.getUnlocalizedName());
      GameRegistry.registerItem(crystal_schraranium, crystal_schraranium.getUnlocalizedName());
      GameRegistry.registerItem(crystal_schrabidium, crystal_schrabidium.getUnlocalizedName());
      GameRegistry.registerItem(crystal_rare, crystal_rare.getUnlocalizedName());
      GameRegistry.registerItem(crystal_phosphorus, crystal_phosphorus.getUnlocalizedName());
      GameRegistry.registerItem(crystal_lithium, crystal_lithium.getUnlocalizedName());
      GameRegistry.registerItem(crystal_cobalt, crystal_cobalt.getUnlocalizedName());
      GameRegistry.registerItem(crystal_starmetal, crystal_starmetal.getUnlocalizedName());
      GameRegistry.registerItem(crystal_cinnebar, crystal_cinnebar.getUnlocalizedName());
      GameRegistry.registerItem(crystal_trixite, crystal_trixite.getUnlocalizedName());
      GameRegistry.registerItem(crystal_osmiridium, crystal_osmiridium.getUnlocalizedName());
      GameRegistry.registerItem(gem_sodalite, gem_sodalite.getUnlocalizedName());
      GameRegistry.registerItem(gem_tantalium, gem_tantalium.getUnlocalizedName());
      GameRegistry.registerItem(gem_volcanic, gem_volcanic.getUnlocalizedName());
      GameRegistry.registerItem(gem_rad, gem_rad.getUnlocalizedName());
      GameRegistry.registerItem(gem_alexandrite, gem_alexandrite.getUnlocalizedName());
      GameRegistry.registerItem(fragment_neodymium, fragment_neodymium.getUnlocalizedName());
      GameRegistry.registerItem(fragment_cobalt, fragment_cobalt.getUnlocalizedName());
      GameRegistry.registerItem(fragment_niobium, fragment_niobium.getUnlocalizedName());
      GameRegistry.registerItem(fragment_cerium, fragment_cerium.getUnlocalizedName());
      GameRegistry.registerItem(fragment_lanthanium, fragment_lanthanium.getUnlocalizedName());
      GameRegistry.registerItem(fragment_actinium, fragment_actinium.getUnlocalizedName());
      GameRegistry.registerItem(fragment_boron, fragment_boron.getUnlocalizedName());
      GameRegistry.registerItem(fragment_meteorite, fragment_meteorite.getUnlocalizedName());
      GameRegistry.registerItem(fragment_coltan, fragment_coltan.getUnlocalizedName());
      GameRegistry.registerItem(chunk_ore, chunk_ore.getUnlocalizedName());
      GameRegistry.registerItem(biomass, biomass.getUnlocalizedName());
      GameRegistry.registerItem(biomass_compressed, biomass_compressed.getUnlocalizedName());
      GameRegistry.registerItem(bio_wafer, bio_wafer.getUnlocalizedName());
      GameRegistry.registerItem(nugget_uranium, nugget_uranium.getUnlocalizedName());
      GameRegistry.registerItem(nugget_u233, nugget_u233.getUnlocalizedName());
      GameRegistry.registerItem(nugget_u235, nugget_u235.getUnlocalizedName());
      GameRegistry.registerItem(nugget_u238, nugget_u238.getUnlocalizedName());
      GameRegistry.registerItem(nugget_th232, nugget_th232.getUnlocalizedName());
      GameRegistry.registerItem(nugget_plutonium, nugget_plutonium.getUnlocalizedName());
      GameRegistry.registerItem(nugget_pu238, nugget_pu238.getUnlocalizedName());
      GameRegistry.registerItem(nugget_pu239, nugget_pu239.getUnlocalizedName());
      GameRegistry.registerItem(nugget_pu240, nugget_pu240.getUnlocalizedName());
      GameRegistry.registerItem(nugget_pu241, nugget_pu241.getUnlocalizedName());
      GameRegistry.registerItem(nugget_pu_mix, nugget_pu_mix.getUnlocalizedName());
      GameRegistry.registerItem(nugget_am241, nugget_am241.getUnlocalizedName());
      GameRegistry.registerItem(nugget_am242, nugget_am242.getUnlocalizedName());
      GameRegistry.registerItem(nugget_am_mix, nugget_am_mix.getUnlocalizedName());
      GameRegistry.registerItem(nugget_neptunium, nugget_neptunium.getUnlocalizedName());
      GameRegistry.registerItem(nugget_polonium, nugget_polonium.getUnlocalizedName());
      GameRegistry.registerItem(nugget_cobalt, nugget_cobalt.getUnlocalizedName());
      GameRegistry.registerItem(nugget_co60, nugget_co60.getUnlocalizedName());
      GameRegistry.registerItem(nugget_sr90, nugget_sr90.getUnlocalizedName());
      GameRegistry.registerItem(nugget_technetium, nugget_technetium.getUnlocalizedName());
      GameRegistry.registerItem(nugget_au198, nugget_au198.getUnlocalizedName());
      GameRegistry.registerItem(nugget_pb209, nugget_pb209.getUnlocalizedName());
      GameRegistry.registerItem(nugget_ra226, nugget_ra226.getUnlocalizedName());
      GameRegistry.registerItem(nugget_actinium, nugget_actinium.getUnlocalizedName());
      GameRegistry.registerItem(nugget_lead, nugget_lead.getUnlocalizedName());
      GameRegistry.registerItem(nugget_bismuth, nugget_bismuth.getUnlocalizedName());
      GameRegistry.registerItem(nugget_arsenic, nugget_arsenic.getUnlocalizedName());
      GameRegistry.registerItem(nugget_tantalium, nugget_tantalium.getUnlocalizedName());
      GameRegistry.registerItem(nugget_silicon, nugget_silicon.getUnlocalizedName());
      GameRegistry.registerItem(nugget_niobium, nugget_niobium.getUnlocalizedName());
      GameRegistry.registerItem(nugget_beryllium, nugget_beryllium.getUnlocalizedName());
      GameRegistry.registerItem(nugget_schrabidium, nugget_schrabidium.getUnlocalizedName());
      GameRegistry.registerItem(nugget_solinium, nugget_solinium.getUnlocalizedName());
      GameRegistry.registerItem(nugget_gh336, nugget_gh336.getUnlocalizedName());
      GameRegistry.registerItem(nugget_uranium_fuel, nugget_uranium_fuel.getUnlocalizedName());
      GameRegistry.registerItem(nugget_thorium_fuel, nugget_thorium_fuel.getUnlocalizedName());
      GameRegistry.registerItem(nugget_plutonium_fuel, nugget_plutonium_fuel.getUnlocalizedName());
      GameRegistry.registerItem(nugget_neptunium_fuel, nugget_neptunium_fuel.getUnlocalizedName());
      GameRegistry.registerItem(nugget_mox_fuel, nugget_mox_fuel.getUnlocalizedName());
      GameRegistry.registerItem(nugget_americium_fuel, nugget_americium_fuel.getUnlocalizedName());
      GameRegistry.registerItem(nugget_schrabidium_fuel, nugget_schrabidium_fuel.getUnlocalizedName());
      GameRegistry.registerItem(nugget_hes, nugget_hes.getUnlocalizedName());
      GameRegistry.registerItem(nugget_les, nugget_les.getUnlocalizedName());
      GameRegistry.registerItem(nugget_zirconium, nugget_zirconium.getUnlocalizedName());
      GameRegistry.registerItem(nugget_australium, nugget_australium.getUnlocalizedName());
      GameRegistry.registerItem(nugget_australium_lesser, nugget_australium_lesser.getUnlocalizedName());
      GameRegistry.registerItem(nugget_australium_greater, nugget_australium_greater.getUnlocalizedName());
      GameRegistry.registerItem(nugget_desh, nugget_desh.getUnlocalizedName());
      GameRegistry.registerItem(nugget_euphemium, nugget_euphemium.getUnlocalizedName());
      GameRegistry.registerItem(nugget_dineutronium, nugget_dineutronium.getUnlocalizedName());
      GameRegistry.registerItem(nugget_osmiridium, nugget_osmiridium.getUnlocalizedName());
      GameRegistry.registerItem(plate_iron, plate_iron.getUnlocalizedName());
      GameRegistry.registerItem(plate_gold, plate_gold.getUnlocalizedName());
      GameRegistry.registerItem(plate_titanium, plate_titanium.getUnlocalizedName());
      GameRegistry.registerItem(plate_aluminium, plate_aluminium.getUnlocalizedName());
      GameRegistry.registerItem(plate_steel, plate_steel.getUnlocalizedName());
      GameRegistry.registerItem(plate_lead, plate_lead.getUnlocalizedName());
      GameRegistry.registerItem(plate_copper, plate_copper.getUnlocalizedName());
      GameRegistry.registerItem(plate_dura_steel, plate_dura_steel.getUnlocalizedName());
      GameRegistry.registerItem(neutron_reflector, neutron_reflector.getUnlocalizedName());
      GameRegistry.registerItem(plate_schrabidium, plate_schrabidium.getUnlocalizedName());
      GameRegistry.registerItem(plate_combine_steel, plate_combine_steel.getUnlocalizedName());
      GameRegistry.registerItem(plate_mixed, plate_mixed.getUnlocalizedName());
      GameRegistry.registerItem(plate_gunmetal, plate_gunmetal.getUnlocalizedName());
      GameRegistry.registerItem(plate_weaponsteel, plate_weaponsteel.getUnlocalizedName());
      GameRegistry.registerItem(plate_saturnite, plate_saturnite.getUnlocalizedName());
      GameRegistry.registerItem(plate_paa, plate_paa.getUnlocalizedName());
      GameRegistry.registerItem(plate_polymer, plate_polymer.getUnlocalizedName());
      GameRegistry.registerItem(plate_kevlar, plate_kevlar.getUnlocalizedName());
      GameRegistry.registerItem(plate_dalekanium, plate_dalekanium.getUnlocalizedName());
      GameRegistry.registerItem(plate_desh, plate_desh.getUnlocalizedName());
      GameRegistry.registerItem(plate_bismuth, plate_bismuth.getUnlocalizedName());
      GameRegistry.registerItem(plate_euphemium, plate_euphemium.getUnlocalizedName());
      GameRegistry.registerItem(plate_dineutronium, plate_dineutronium.getUnlocalizedName());
      GameRegistry.registerItem(plate_armor_titanium, plate_armor_titanium.getUnlocalizedName());
      GameRegistry.registerItem(plate_armor_ajr, plate_armor_ajr.getUnlocalizedName());
      GameRegistry.registerItem(plate_armor_hev, plate_armor_hev.getUnlocalizedName());
      GameRegistry.registerItem(plate_armor_lunar, plate_armor_lunar.getUnlocalizedName());
      GameRegistry.registerItem(plate_armor_fau, plate_armor_fau.getUnlocalizedName());
      GameRegistry.registerItem(plate_armor_dnt, plate_armor_dnt.getUnlocalizedName());
      GameRegistry.registerItem(plate_cast, plate_cast.getUnlocalizedName());
      GameRegistry.registerItem(plate_welded, plate_welded.getUnlocalizedName());
      GameRegistry.registerItem(shell, shell.getUnlocalizedName());
      GameRegistry.registerItem(pipe, pipe.getUnlocalizedName());
      GameRegistry.registerItem(bolt, bolt.getUnlocalizedName());
      GameRegistry.registerItem(bolt_spike, bolt_spike.getUnlocalizedName());
      GameRegistry.registerItem(hazmat_cloth, hazmat_cloth.getUnlocalizedName());
      GameRegistry.registerItem(hazmat_cloth_red, hazmat_cloth_red.getUnlocalizedName());
      GameRegistry.registerItem(hazmat_cloth_grey, hazmat_cloth_grey.getUnlocalizedName());
      GameRegistry.registerItem(asbestos_cloth, asbestos_cloth.getUnlocalizedName());
      GameRegistry.registerItem(rag, rag.getUnlocalizedName());
      GameRegistry.registerItem(rag_damp, rag_damp.getUnlocalizedName());
      GameRegistry.registerItem(rag_piss, rag_piss.getUnlocalizedName());
      GameRegistry.registerItem(filter_coal, filter_coal.getUnlocalizedName());
      GameRegistry.registerItem(wire_fine, wire_fine.getUnlocalizedName());
      GameRegistry.registerItem(wire_dense, wire_dense.getUnlocalizedName());
      GameRegistry.registerItem(coil_copper, coil_copper.getUnlocalizedName());
      GameRegistry.registerItem(coil_copper_torus, coil_copper_torus.getUnlocalizedName());
      GameRegistry.registerItem(coil_gold, coil_gold.getUnlocalizedName());
      GameRegistry.registerItem(coil_gold_torus, coil_gold_torus.getUnlocalizedName());
      GameRegistry.registerItem(coil_tungsten, coil_tungsten.getUnlocalizedName());
      GameRegistry.registerItem(coil_magnetized_tungsten, coil_magnetized_tungsten.getUnlocalizedName());
      GameRegistry.registerItem(safety_fuse, safety_fuse.getUnlocalizedName());
      GameRegistry.registerItem(tank_steel, tank_steel.getUnlocalizedName());
      GameRegistry.registerItem(motor, motor.getUnlocalizedName());
      GameRegistry.registerItem(motor_desh, motor_desh.getUnlocalizedName());
      GameRegistry.registerItem(motor_bismuth, motor_bismuth.getUnlocalizedName());
      GameRegistry.registerItem(centrifuge_element, centrifuge_element.getUnlocalizedName());
      GameRegistry.registerItem(reactor_core, reactor_core.getUnlocalizedName());
      GameRegistry.registerItem(rtg_unit, rtg_unit.getUnlocalizedName());
      GameRegistry.registerItem(pipes_steel, pipes_steel.getUnlocalizedName());
      GameRegistry.registerItem(drill_titanium, drill_titanium.getUnlocalizedName());
      GameRegistry.registerItem(photo_panel, photo_panel.getUnlocalizedName());
      GameRegistry.registerItem(chlorine_pinwheel, chlorine_pinwheel.getUnlocalizedName());
      GameRegistry.registerItem(ring_starmetal, ring_starmetal.getUnlocalizedName());
      GameRegistry.registerItem(deuterium_filter, deuterium_filter.getUnlocalizedName());
      GameRegistry.registerItem(chemical_dye, chemical_dye.getUnlocalizedName());
      GameRegistry.registerItem(crayon, crayon.getUnlocalizedName());
      GameRegistry.registerItem(part_generic, part_generic.getUnlocalizedName());
      GameRegistry.registerItem(item_expensive, item_expensive.getUnlocalizedName());
      GameRegistry.registerItem(item_secret, item_secret.getUnlocalizedName());
      GameRegistry.registerItem(ingot_metal, ingot_metal.getUnlocalizedName());
      GameRegistry.registerItem(parts_legendary, parts_legendary.getUnlocalizedName());
      GameRegistry.registerItem(gear_large, gear_large.getUnlocalizedName());
      GameRegistry.registerItem(sawblade, sawblade.getUnlocalizedName());
      GameRegistry.registerItem(part_barrel_light, part_barrel_light.getUnlocalizedName());
      GameRegistry.registerItem(part_barrel_heavy, part_barrel_heavy.getUnlocalizedName());
      GameRegistry.registerItem(part_receiver_light, part_receiver_light.getUnlocalizedName());
      GameRegistry.registerItem(part_receiver_heavy, part_receiver_heavy.getUnlocalizedName());
      GameRegistry.registerItem(part_mechanism, part_mechanism.getUnlocalizedName());
      GameRegistry.registerItem(part_stock, part_stock.getUnlocalizedName());
      GameRegistry.registerItem(part_grip, part_grip.getUnlocalizedName());

      for (Item customShape : MaterialShapes.customShapesItem) {
         GameRegistry.registerItem(customShape, customShape.getUnlocalizedName());
      }

      GameRegistry.registerItem(plant_item, plant_item.getUnlocalizedName());
      GameRegistry.registerItem(entanglement_kit, entanglement_kit.getUnlocalizedName());
      GameRegistry.registerItem(fins_flat, fins_flat.getUnlocalizedName());
      GameRegistry.registerItem(fins_small_steel, fins_small_steel.getUnlocalizedName());
      GameRegistry.registerItem(fins_big_steel, fins_big_steel.getUnlocalizedName());
      GameRegistry.registerItem(fins_tri_steel, fins_tri_steel.getUnlocalizedName());
      GameRegistry.registerItem(fins_quad_titanium, fins_quad_titanium.getUnlocalizedName());
      GameRegistry.registerItem(sphere_steel, sphere_steel.getUnlocalizedName());
      GameRegistry.registerItem(pedestal_steel, pedestal_steel.getUnlocalizedName());
      GameRegistry.registerItem(dysfunctional_reactor, dysfunctional_reactor.getUnlocalizedName());
      GameRegistry.registerItem(blade_titanium, blade_titanium.getUnlocalizedName());
      GameRegistry.registerItem(blade_tungsten, blade_tungsten.getUnlocalizedName());
      GameRegistry.registerItem(turbine_titanium, turbine_titanium.getUnlocalizedName());
      GameRegistry.registerItem(turbine_tungsten, turbine_tungsten.getUnlocalizedName());
      GameRegistry.registerItem(flywheel_beryllium, flywheel_beryllium.getUnlocalizedName());
      GameRegistry.registerItem(ducttape, ducttape.getUnlocalizedName());
      GameRegistry.registerItem(catalyst_clay, catalyst_clay.getUnlocalizedName());
      GameRegistry.registerItem(missile_assembly, missile_assembly.getUnlocalizedName());
      GameRegistry.registerItem(warhead_generic_small, warhead_generic_small.getUnlocalizedName());
      GameRegistry.registerItem(warhead_generic_medium, warhead_generic_medium.getUnlocalizedName());
      GameRegistry.registerItem(warhead_generic_large, warhead_generic_large.getUnlocalizedName());
      GameRegistry.registerItem(warhead_incendiary_small, warhead_incendiary_small.getUnlocalizedName());
      GameRegistry.registerItem(warhead_incendiary_medium, warhead_incendiary_medium.getUnlocalizedName());
      GameRegistry.registerItem(warhead_incendiary_large, warhead_incendiary_large.getUnlocalizedName());
      GameRegistry.registerItem(warhead_cluster_small, warhead_cluster_small.getUnlocalizedName());
      GameRegistry.registerItem(warhead_cluster_medium, warhead_cluster_medium.getUnlocalizedName());
      GameRegistry.registerItem(warhead_cluster_large, warhead_cluster_large.getUnlocalizedName());
      GameRegistry.registerItem(warhead_buster_small, warhead_buster_small.getUnlocalizedName());
      GameRegistry.registerItem(warhead_buster_medium, warhead_buster_medium.getUnlocalizedName());
      GameRegistry.registerItem(warhead_buster_large, warhead_buster_large.getUnlocalizedName());
      GameRegistry.registerItem(warhead_nuclear, warhead_nuclear.getUnlocalizedName());
      GameRegistry.registerItem(warhead_mirv, warhead_mirv.getUnlocalizedName());
      GameRegistry.registerItem(warhead_volcano, warhead_volcano.getUnlocalizedName());
      GameRegistry.registerItem(fuel_tank_small, fuel_tank_small.getUnlocalizedName());
      GameRegistry.registerItem(fuel_tank_medium, fuel_tank_medium.getUnlocalizedName());
      GameRegistry.registerItem(fuel_tank_large, fuel_tank_large.getUnlocalizedName());
      GameRegistry.registerItem(thruster_small, thruster_small.getUnlocalizedName());
      GameRegistry.registerItem(thruster_medium, thruster_medium.getUnlocalizedName());
      GameRegistry.registerItem(thruster_large, thruster_large.getUnlocalizedName());
      GameRegistry.registerItem(thruster_nuclear, thruster_nuclear.getUnlocalizedName());
      GameRegistry.registerItem(seg_10, seg_10.getUnlocalizedName());
      GameRegistry.registerItem(seg_15, seg_15.getUnlocalizedName());
      GameRegistry.registerItem(seg_20, seg_20.getUnlocalizedName());
      GameRegistry.registerItem(combine_scrap, combine_scrap.getUnlocalizedName());
      GameRegistry.registerItem(shimmer_head, shimmer_head.getUnlocalizedName());
      GameRegistry.registerItem(shimmer_axe_head, shimmer_axe_head.getUnlocalizedName());
      GameRegistry.registerItem(shimmer_handle, shimmer_handle.getUnlocalizedName());
      GameRegistry.registerItem(circuit, circuit.getUnlocalizedName());
      GameRegistry.registerItem(drive, drive.getUnlocalizedName());
      GameRegistry.registerItem(crt_display, crt_display.getUnlocalizedName());
      GameRegistry.registerItem(circuit_star_piece, circuit_star_piece.getUnlocalizedName());
      GameRegistry.registerItem(circuit_star_component, circuit_star_component.getUnlocalizedName());
      GameRegistry.registerItem(circuit_star, circuit_star.getUnlocalizedName());
      GameRegistry.registerItem(casing, casing.getUnlocalizedName());
      GameRegistry.registerItem(assembly_nuke, assembly_nuke.getUnlocalizedName());
      GameRegistry.registerItem(wiring_red_copper, wiring_red_copper.getUnlocalizedName());
      GameRegistry.registerItem(flame_pony, flame_pony.getUnlocalizedName());
      GameRegistry.registerItem(flame_conspiracy, flame_conspiracy.getUnlocalizedName());
      GameRegistry.registerItem(flame_politics, flame_politics.getUnlocalizedName());
      GameRegistry.registerItem(flame_opinion, flame_opinion.getUnlocalizedName());
      GameRegistry.registerItem(pellet_rtg_radium, pellet_rtg_radium.getUnlocalizedName());
      GameRegistry.registerItem(pellet_rtg_weak, pellet_rtg_weak.getUnlocalizedName());
      GameRegistry.registerItem(pellet_rtg, pellet_rtg.getUnlocalizedName());
      GameRegistry.registerItem(pellet_rtg_strontium, pellet_rtg_strontium.getUnlocalizedName());
      GameRegistry.registerItem(pellet_rtg_cobalt, pellet_rtg_cobalt.getUnlocalizedName());
      GameRegistry.registerItem(pellet_rtg_actinium, pellet_rtg_actinium.getUnlocalizedName());
      GameRegistry.registerItem(pellet_rtg_polonium, pellet_rtg_polonium.getUnlocalizedName());
      GameRegistry.registerItem(pellet_rtg_americium, pellet_rtg_americium.getUnlocalizedName());
      GameRegistry.registerItem(pellet_rtg_gold, pellet_rtg_gold.getUnlocalizedName());
      GameRegistry.registerItem(pellet_rtg_lead, pellet_rtg_lead.getUnlocalizedName());
      GameRegistry.registerItem(pellet_rtg_depleted, pellet_rtg_depleted.getUnlocalizedName());
      GameRegistry.registerItem(pellet_cluster, pellet_cluster.getUnlocalizedName());
      GameRegistry.registerItem(pellet_buckshot, pellet_buckshot.getUnlocalizedName());
      GameRegistry.registerItem(pellet_charged, pellet_charged.getUnlocalizedName());
      GameRegistry.registerItem(pellet_gas, pellet_gas.getUnlocalizedName());
      GameRegistry.registerItem(magnetron, magnetron.getUnlocalizedName());
      GameRegistry.registerItem(piston_selenium, piston_selenium.getUnlocalizedName());
      GameRegistry.registerItem(piston_set, piston_set.getUnlocalizedName());
      GameRegistry.registerItem(drillbit, drillbit.getUnlocalizedName());
      GameRegistry.registerItem(cell_empty, cell_empty.getUnlocalizedName());
      GameRegistry.registerItem(cell_uf6, cell_uf6.getUnlocalizedName());
      GameRegistry.registerItem(cell_puf6, cell_puf6.getUnlocalizedName());
      GameRegistry.registerItem(cell_deuterium, cell_deuterium.getUnlocalizedName());
      GameRegistry.registerItem(cell_tritium, cell_tritium.getUnlocalizedName());
      GameRegistry.registerItem(cell_sas3, cell_sas3.getUnlocalizedName());
      GameRegistry.registerItem(cell_antimatter, cell_antimatter.getUnlocalizedName());
      GameRegistry.registerItem(cell_anti_schrabidium, cell_anti_schrabidium.getUnlocalizedName());
      GameRegistry.registerItem(cell_balefire, cell_balefire.getUnlocalizedName());
      GameRegistry.registerItem(demon_core_open, demon_core_open.getUnlocalizedName());
      GameRegistry.registerItem(demon_core_closed, demon_core_closed.getUnlocalizedName());
      GameRegistry.registerItem(pa_coil, pa_coil.getUnlocalizedName());
      GameRegistry.registerItem(particle_empty, particle_empty.getUnlocalizedName());
      GameRegistry.registerItem(particle_hydrogen, particle_hydrogen.getUnlocalizedName());
      GameRegistry.registerItem(particle_copper, particle_copper.getUnlocalizedName());
      GameRegistry.registerItem(particle_lead, particle_lead.getUnlocalizedName());
      GameRegistry.registerItem(particle_amat, particle_amat.getUnlocalizedName());
      GameRegistry.registerItem(particle_aschrab, particle_aschrab.getUnlocalizedName());
      GameRegistry.registerItem(particle_higgs, particle_higgs.getUnlocalizedName());
      GameRegistry.registerItem(particle_muon, particle_muon.getUnlocalizedName());
      GameRegistry.registerItem(particle_tachyon, particle_tachyon.getUnlocalizedName());
      GameRegistry.registerItem(particle_strange, particle_strange.getUnlocalizedName());
      GameRegistry.registerItem(particle_dark, particle_dark.getUnlocalizedName());
      GameRegistry.registerItem(particle_sparkticle, particle_sparkticle.getUnlocalizedName());
      GameRegistry.registerItem(particle_digamma, particle_digamma.getUnlocalizedName());
      GameRegistry.registerItem(particle_lutece, particle_lutece.getUnlocalizedName());
      GameRegistry.registerItem(singularity, singularity.getUnlocalizedName());
      GameRegistry.registerItem(singularity_counter_resonant, singularity_counter_resonant.getUnlocalizedName());
      GameRegistry.registerItem(singularity_super_heated, singularity_super_heated.getUnlocalizedName());
      GameRegistry.registerItem(black_hole, black_hole.getUnlocalizedName());
      GameRegistry.registerItem(singularity_spark, singularity_spark.getUnlocalizedName());
      GameRegistry.registerItem(crystal_xen, crystal_xen.getUnlocalizedName());
      GameRegistry.registerItem(pellet_antimatter, pellet_antimatter.getUnlocalizedName());
      GameRegistry.registerItem(inf_water, inf_water.getUnlocalizedName());
      GameRegistry.registerItem(inf_water_mk2, inf_water_mk2.getUnlocalizedName());
      GameRegistry.registerItem(fuel_additive, fuel_additive.getUnlocalizedName());
      GameRegistry.registerItem(canister_empty, canister_empty.getUnlocalizedName());
      GameRegistry.registerItem(canister_full, canister_full.getUnlocalizedName());
      GameRegistry.registerItem(canister_napalm, canister_napalm.getUnlocalizedName());
      GameRegistry.registerItem(gas_empty, gas_empty.getUnlocalizedName());
      GameRegistry.registerItem(gas_full, gas_full.getUnlocalizedName());
      GameRegistry.registerItem(fluid_tank_empty, fluid_tank_empty.getUnlocalizedName());
      GameRegistry.registerItem(fluid_tank_full, fluid_tank_full.getUnlocalizedName());
      GameRegistry.registerItem(fluid_tank_lead_empty, fluid_tank_lead_empty.getUnlocalizedName());
      GameRegistry.registerItem(fluid_tank_lead_full, fluid_tank_lead_full.getUnlocalizedName());
      GameRegistry.registerItem(fluid_barrel_empty, fluid_barrel_empty.getUnlocalizedName());
      GameRegistry.registerItem(fluid_barrel_full, fluid_barrel_full.getUnlocalizedName());
      GameRegistry.registerItem(fluid_barrel_infinite, fluid_barrel_infinite.getUnlocalizedName());
      GameRegistry.registerItem(fluid_pack_empty, fluid_pack_empty.getUnlocalizedName());
      GameRegistry.registerItem(fluid_pack_full, fluid_pack_full.getUnlocalizedName());
      GameRegistry.registerItem(pipette, pipette.getUnlocalizedName());
      GameRegistry.registerItem(pipette_boron, pipette_boron.getUnlocalizedName());
      GameRegistry.registerItem(pipette_laboratory, pipette_laboratory.getUnlocalizedName());
      GameRegistry.registerItem(siphon, siphon.getUnlocalizedName());
      GameRegistry.registerItem(battery_spark, battery_spark.getUnlocalizedName());
      GameRegistry.registerItem(battery_trixite, battery_trixite.getUnlocalizedName());
      GameRegistry.registerItem(battery_pack, battery_pack.getUnlocalizedName());
      GameRegistry.registerItem(battery_sc, battery_sc.getUnlocalizedName());
      GameRegistry.registerItem(battery_creative, battery_creative.getUnlocalizedName());
      GameRegistry.registerItem(cube_power, cube_power.getUnlocalizedName());
      GameRegistry.registerItem(battery_potato, battery_potato.getUnlocalizedName());
      GameRegistry.registerItem(battery_potatos, battery_potatos.getUnlocalizedName());
      GameRegistry.registerItem(hev_battery, hev_battery.getUnlocalizedName());
      GameRegistry.registerItem(fusion_core, fusion_core.getUnlocalizedName());
      GameRegistry.registerItem(blueprints, blueprints.getUnlocalizedName());
      GameRegistry.registerItem(blueprint_folder, blueprint_folder.getUnlocalizedName());
      GameRegistry.registerItem(bobmazon, bobmazon.getUnlocalizedName());
      GameRegistry.registerItem(bobmazon_hidden, bobmazon_hidden.getUnlocalizedName());
      GameRegistry.registerItem(stamp_stone_flat, stamp_stone_flat.getUnlocalizedName());
      GameRegistry.registerItem(stamp_stone_plate, stamp_stone_plate.getUnlocalizedName());
      GameRegistry.registerItem(stamp_stone_wire, stamp_stone_wire.getUnlocalizedName());
      GameRegistry.registerItem(stamp_stone_circuit, stamp_stone_circuit.getUnlocalizedName());
      GameRegistry.registerItem(stamp_iron_flat, stamp_iron_flat.getUnlocalizedName());
      GameRegistry.registerItem(stamp_iron_plate, stamp_iron_plate.getUnlocalizedName());
      GameRegistry.registerItem(stamp_iron_wire, stamp_iron_wire.getUnlocalizedName());
      GameRegistry.registerItem(stamp_iron_circuit, stamp_iron_circuit.getUnlocalizedName());
      GameRegistry.registerItem(stamp_steel_flat, stamp_steel_flat.getUnlocalizedName());
      GameRegistry.registerItem(stamp_steel_plate, stamp_steel_plate.getUnlocalizedName());
      GameRegistry.registerItem(stamp_steel_wire, stamp_steel_wire.getUnlocalizedName());
      GameRegistry.registerItem(stamp_steel_circuit, stamp_steel_circuit.getUnlocalizedName());
      GameRegistry.registerItem(stamp_titanium_flat, stamp_titanium_flat.getUnlocalizedName());
      GameRegistry.registerItem(stamp_titanium_plate, stamp_titanium_plate.getUnlocalizedName());
      GameRegistry.registerItem(stamp_titanium_wire, stamp_titanium_wire.getUnlocalizedName());
      GameRegistry.registerItem(stamp_titanium_circuit, stamp_titanium_circuit.getUnlocalizedName());
      GameRegistry.registerItem(stamp_obsidian_flat, stamp_obsidian_flat.getUnlocalizedName());
      GameRegistry.registerItem(stamp_obsidian_plate, stamp_obsidian_plate.getUnlocalizedName());
      GameRegistry.registerItem(stamp_obsidian_wire, stamp_obsidian_wire.getUnlocalizedName());
      GameRegistry.registerItem(stamp_obsidian_circuit, stamp_obsidian_circuit.getUnlocalizedName());
      GameRegistry.registerItem(stamp_desh_flat, stamp_desh_flat.getUnlocalizedName());
      GameRegistry.registerItem(stamp_desh_plate, stamp_desh_plate.getUnlocalizedName());
      GameRegistry.registerItem(stamp_desh_wire, stamp_desh_wire.getUnlocalizedName());
      GameRegistry.registerItem(stamp_desh_circuit, stamp_desh_circuit.getUnlocalizedName());
      GameRegistry.registerItem(stamp_357, stamp_357.getUnlocalizedName());
      GameRegistry.registerItem(stamp_44, stamp_44.getUnlocalizedName());
      GameRegistry.registerItem(stamp_9, stamp_9.getUnlocalizedName());
      GameRegistry.registerItem(stamp_50, stamp_50.getUnlocalizedName());
      GameRegistry.registerItem(stamp_desh_357, stamp_desh_357.getUnlocalizedName());
      GameRegistry.registerItem(stamp_desh_44, stamp_desh_44.getUnlocalizedName());
      GameRegistry.registerItem(stamp_desh_9, stamp_desh_9.getUnlocalizedName());
      GameRegistry.registerItem(stamp_desh_50, stamp_desh_50.getUnlocalizedName());
      GameRegistry.registerItem(stamp_book, stamp_book.getUnlocalizedName());
      GameRegistry.registerItem(mold_base, mold_base.getUnlocalizedName());
      GameRegistry.registerItem(mold, mold.getUnlocalizedName());
      GameRegistry.registerItem(scraps, scraps.getUnlocalizedName());
      GameRegistry.registerItem(upgrade_muffler, upgrade_muffler.getUnlocalizedName());
      GameRegistry.registerItem(upgrade_template, upgrade_template.getUnlocalizedName());
      GameRegistry.registerItem(upgrade_speed_1, upgrade_speed_1.getUnlocalizedName());
      GameRegistry.registerItem(upgrade_speed_2, upgrade_speed_2.getUnlocalizedName());
      GameRegistry.registerItem(upgrade_speed_3, upgrade_speed_3.getUnlocalizedName());
      GameRegistry.registerItem(upgrade_effect_1, upgrade_effect_1.getUnlocalizedName());
      GameRegistry.registerItem(upgrade_effect_2, upgrade_effect_2.getUnlocalizedName());
      GameRegistry.registerItem(upgrade_effect_3, upgrade_effect_3.getUnlocalizedName());
      GameRegistry.registerItem(upgrade_power_1, upgrade_power_1.getUnlocalizedName());
      GameRegistry.registerItem(upgrade_power_2, upgrade_power_2.getUnlocalizedName());
      GameRegistry.registerItem(upgrade_power_3, upgrade_power_3.getUnlocalizedName());
      GameRegistry.registerItem(upgrade_fortune_1, upgrade_fortune_1.getUnlocalizedName());
      GameRegistry.registerItem(upgrade_fortune_2, upgrade_fortune_2.getUnlocalizedName());
      GameRegistry.registerItem(upgrade_fortune_3, upgrade_fortune_3.getUnlocalizedName());
      GameRegistry.registerItem(upgrade_afterburn_1, upgrade_afterburn_1.getUnlocalizedName());
      GameRegistry.registerItem(upgrade_afterburn_2, upgrade_afterburn_2.getUnlocalizedName());
      GameRegistry.registerItem(upgrade_afterburn_3, upgrade_afterburn_3.getUnlocalizedName());
      GameRegistry.registerItem(upgrade_overdrive_1, upgrade_overdrive_1.getUnlocalizedName());
      GameRegistry.registerItem(upgrade_overdrive_2, upgrade_overdrive_2.getUnlocalizedName());
      GameRegistry.registerItem(upgrade_overdrive_3, upgrade_overdrive_3.getUnlocalizedName());
      GameRegistry.registerItem(upgrade_radius, upgrade_radius.getUnlocalizedName());
      GameRegistry.registerItem(upgrade_health, upgrade_health.getUnlocalizedName());
      GameRegistry.registerItem(upgrade_smelter, upgrade_smelter.getUnlocalizedName());
      GameRegistry.registerItem(upgrade_shredder, upgrade_shredder.getUnlocalizedName());
      GameRegistry.registerItem(upgrade_centrifuge, upgrade_centrifuge.getUnlocalizedName());
      GameRegistry.registerItem(upgrade_crystallizer, upgrade_crystallizer.getUnlocalizedName());
      GameRegistry.registerItem(upgrade_nullifier, upgrade_nullifier.getUnlocalizedName());
      GameRegistry.registerItem(upgrade_screm, upgrade_screm.getUnlocalizedName());
      GameRegistry.registerItem(upgrade_gc_speed, upgrade_gc_speed.getUnlocalizedName());
      GameRegistry.registerItem(upgrade_5g, upgrade_5g.getUnlocalizedName());
      GameRegistry.registerItem(upgrade_stack, upgrade_stack.getUnlocalizedName());
      GameRegistry.registerItem(upgrade_ejector, upgrade_ejector.getUnlocalizedName());
      GameRegistry.registerItem(siren_track, siren_track.getUnlocalizedName());
      GameRegistry.registerItem(fluid_identifier_multi, fluid_identifier_multi.getUnlocalizedName());
      GameRegistry.registerItem(fluid_icon, fluid_icon.getUnlocalizedName());
      GameRegistry.registerItem(fluid_duct, fluid_duct.getUnlocalizedName());
      GameRegistry.registerItem(fuse, fuse.getUnlocalizedName());
      GameRegistry.registerItem(screwdriver, screwdriver.getUnlocalizedName());
      GameRegistry.registerItem(screwdriver_desh, screwdriver_desh.getUnlocalizedName());
      GameRegistry.registerItem(hand_drill, hand_drill.getUnlocalizedName());
      GameRegistry.registerItem(hand_drill_desh, hand_drill_desh.getUnlocalizedName());
      GameRegistry.registerItem(chemistry_set, chemistry_set.getUnlocalizedName());
      GameRegistry.registerItem(chemistry_set_boron, chemistry_set_boron.getUnlocalizedName());
      GameRegistry.registerItem(blowtorch, blowtorch.getUnlocalizedName());
      GameRegistry.registerItem(acetylene_torch, acetylene_torch.getUnlocalizedName());
      GameRegistry.registerItem(boltgun, boltgun.getUnlocalizedName());
      GameRegistry.registerItem(arc_electrode, arc_electrode.getUnlocalizedName());
      GameRegistry.registerItem(arc_electrode_burnt, arc_electrode_burnt.getUnlocalizedName());
      GameRegistry.registerItem(part_lithium, part_lithium.getUnlocalizedName());
      GameRegistry.registerItem(part_beryllium, part_beryllium.getUnlocalizedName());
      GameRegistry.registerItem(part_carbon, part_carbon.getUnlocalizedName());
      GameRegistry.registerItem(part_copper, part_copper.getUnlocalizedName());
      GameRegistry.registerItem(part_plutonium, part_plutonium.getUnlocalizedName());
      GameRegistry.registerItem(laser_crystal_co2, laser_crystal_co2.getUnlocalizedName());
      GameRegistry.registerItem(laser_crystal_bismuth, laser_crystal_bismuth.getUnlocalizedName());
      GameRegistry.registerItem(laser_crystal_cmb, laser_crystal_cmb.getUnlocalizedName());
      GameRegistry.registerItem(laser_crystal_dnt, laser_crystal_dnt.getUnlocalizedName());
      GameRegistry.registerItem(laser_crystal_digamma, laser_crystal_digamma.getUnlocalizedName());
      GameRegistry.registerItem(rune_blank, rune_blank.getUnlocalizedName());
      GameRegistry.registerItem(rune_isa, rune_isa.getUnlocalizedName());
      GameRegistry.registerItem(rune_dagaz, rune_dagaz.getUnlocalizedName());
      GameRegistry.registerItem(rune_hagalaz, rune_hagalaz.getUnlocalizedName());
      GameRegistry.registerItem(rune_jera, rune_jera.getUnlocalizedName());
      GameRegistry.registerItem(rune_thurisaz, rune_thurisaz.getUnlocalizedName());
      GameRegistry.registerItem(ams_catalyst_blank, ams_catalyst_blank.getUnlocalizedName());
      GameRegistry.registerItem(ams_catalyst_aluminium, ams_catalyst_aluminium.getUnlocalizedName());
      GameRegistry.registerItem(ams_catalyst_beryllium, ams_catalyst_beryllium.getUnlocalizedName());
      GameRegistry.registerItem(ams_catalyst_caesium, ams_catalyst_caesium.getUnlocalizedName());
      GameRegistry.registerItem(ams_catalyst_cerium, ams_catalyst_cerium.getUnlocalizedName());
      GameRegistry.registerItem(ams_catalyst_cobalt, ams_catalyst_cobalt.getUnlocalizedName());
      GameRegistry.registerItem(ams_catalyst_copper, ams_catalyst_copper.getUnlocalizedName());
      GameRegistry.registerItem(ams_catalyst_euphemium, ams_catalyst_euphemium.getUnlocalizedName());
      GameRegistry.registerItem(ams_catalyst_dineutronium, ams_catalyst_dineutronium.getUnlocalizedName());
      GameRegistry.registerItem(ams_catalyst_iron, ams_catalyst_iron.getUnlocalizedName());
      GameRegistry.registerItem(ams_catalyst_lithium, ams_catalyst_lithium.getUnlocalizedName());
      GameRegistry.registerItem(ams_catalyst_niobium, ams_catalyst_niobium.getUnlocalizedName());
      GameRegistry.registerItem(ams_catalyst_schrabidium, ams_catalyst_schrabidium.getUnlocalizedName());
      GameRegistry.registerItem(ams_catalyst_strontium, ams_catalyst_strontium.getUnlocalizedName());
      GameRegistry.registerItem(ams_catalyst_thorium, ams_catalyst_thorium.getUnlocalizedName());
      GameRegistry.registerItem(ams_catalyst_tungsten, ams_catalyst_tungsten.getUnlocalizedName());
      GameRegistry.registerItem(blades_steel, blades_steel.getUnlocalizedName());
      GameRegistry.registerItem(blades_titanium, blades_titanium.getUnlocalizedName());
      GameRegistry.registerItem(blades_desh, blades_desh.getUnlocalizedName());
      GameRegistry.registerItem(thermo_element, thermo_element.getUnlocalizedName());
      GameRegistry.registerItem(catalytic_converter, catalytic_converter.getUnlocalizedName());
      GameRegistry.registerItem(ams_lens, ams_lens.getUnlocalizedName());
      GameRegistry.registerItem(ams_core_sing, ams_core_sing.getUnlocalizedName());
      GameRegistry.registerItem(ams_core_wormhole, ams_core_wormhole.getUnlocalizedName());
      GameRegistry.registerItem(ams_core_eyeofharmony, ams_core_eyeofharmony.getUnlocalizedName());
      GameRegistry.registerItem(ams_core_thingy, ams_core_thingy.getUnlocalizedName());
      GameRegistry.registerItem(fusion_shield_tungsten, fusion_shield_tungsten.getUnlocalizedName());
      GameRegistry.registerItem(fusion_shield_desh, fusion_shield_desh.getUnlocalizedName());
      GameRegistry.registerItem(fusion_shield_chlorophyte, fusion_shield_chlorophyte.getUnlocalizedName());
      GameRegistry.registerItem(fusion_shield_vaporwave, fusion_shield_vaporwave.getUnlocalizedName());
      GameRegistry.registerItem(rod_empty, rod_empty.getUnlocalizedName());
      GameRegistry.registerItem(rod, rod.getUnlocalizedName());
      GameRegistry.registerItem(rod_dual_empty, rod_dual_empty.getUnlocalizedName());
      GameRegistry.registerItem(rod_dual, rod_dual.getUnlocalizedName());
      GameRegistry.registerItem(rod_quad_empty, rod_quad_empty.getUnlocalizedName());
      GameRegistry.registerItem(rod_quad, rod_quad.getUnlocalizedName());
      GameRegistry.registerItem(rod_zirnox_empty, rod_zirnox_empty.getUnlocalizedName());
      GameRegistry.registerItem(rod_zirnox_tritium, rod_zirnox_tritium.getUnlocalizedName());
      GameRegistry.registerItem(rod_zirnox, rod_zirnox.getUnlocalizedName());
      GameRegistry.registerItem(rod_zirnox_natural_uranium_fuel_depleted, rod_zirnox_natural_uranium_fuel_depleted.getUnlocalizedName());
      GameRegistry.registerItem(rod_zirnox_uranium_fuel_depleted, rod_zirnox_uranium_fuel_depleted.getUnlocalizedName());
      GameRegistry.registerItem(rod_zirnox_thorium_fuel_depleted, rod_zirnox_thorium_fuel_depleted.getUnlocalizedName());
      GameRegistry.registerItem(rod_zirnox_mox_fuel_depleted, rod_zirnox_mox_fuel_depleted.getUnlocalizedName());
      GameRegistry.registerItem(rod_zirnox_plutonium_fuel_depleted, rod_zirnox_plutonium_fuel_depleted.getUnlocalizedName());
      GameRegistry.registerItem(rod_zirnox_u233_fuel_depleted, rod_zirnox_u233_fuel_depleted.getUnlocalizedName());
      GameRegistry.registerItem(rod_zirnox_u235_fuel_depleted, rod_zirnox_u235_fuel_depleted.getUnlocalizedName());
      GameRegistry.registerItem(rod_zirnox_les_fuel_depleted, rod_zirnox_les_fuel_depleted.getUnlocalizedName());
      GameRegistry.registerItem(rod_zirnox_zfb_mox_depleted, rod_zirnox_zfb_mox_depleted.getUnlocalizedName());
      GameRegistry.registerItem(waste_natural_uranium, waste_natural_uranium.getUnlocalizedName());
      GameRegistry.registerItem(waste_uranium, waste_uranium.getUnlocalizedName());
      GameRegistry.registerItem(waste_thorium, waste_thorium.getUnlocalizedName());
      GameRegistry.registerItem(waste_mox, waste_mox.getUnlocalizedName());
      GameRegistry.registerItem(waste_plutonium, waste_plutonium.getUnlocalizedName());
      GameRegistry.registerItem(waste_u233, waste_u233.getUnlocalizedName());
      GameRegistry.registerItem(waste_u235, waste_u235.getUnlocalizedName());
      GameRegistry.registerItem(waste_schrabidium, waste_schrabidium.getUnlocalizedName());
      GameRegistry.registerItem(waste_zfb_mox, waste_zfb_mox.getUnlocalizedName());
      GameRegistry.registerItem(waste_plate_u233, waste_plate_u233.getUnlocalizedName());
      GameRegistry.registerItem(waste_plate_u235, waste_plate_u235.getUnlocalizedName());
      GameRegistry.registerItem(waste_plate_mox, waste_plate_mox.getUnlocalizedName());
      GameRegistry.registerItem(waste_plate_pu239, waste_plate_pu239.getUnlocalizedName());
      GameRegistry.registerItem(waste_plate_ra226be, waste_plate_ra226be.getUnlocalizedName());
      GameRegistry.registerItem(waste_plate_sa326, waste_plate_sa326.getUnlocalizedName());
      GameRegistry.registerItem(waste_plate_pu238be, waste_plate_pu238be.getUnlocalizedName());
      GameRegistry.registerItem(pile_rod_uranium, pile_rod_uranium.getUnlocalizedName());
      GameRegistry.registerItem(pile_rod_pu239, pile_rod_pu239.getUnlocalizedName());
      GameRegistry.registerItem(pile_rod_plutonium, pile_rod_plutonium.getUnlocalizedName());
      GameRegistry.registerItem(pile_rod_source, pile_rod_source.getUnlocalizedName());
      GameRegistry.registerItem(pile_rod_boron, pile_rod_boron.getUnlocalizedName());
      GameRegistry.registerItem(pile_rod_lithium, pile_rod_lithium.getUnlocalizedName());
      GameRegistry.registerItem(pile_rod_detector, pile_rod_detector.getUnlocalizedName());
      GameRegistry.registerItem(pile_rod, pile_rod.getUnlocalizedName());
      GameRegistry.registerItem(plate_fuel_u233, plate_fuel_u233.getUnlocalizedName());
      GameRegistry.registerItem(plate_fuel_u235, plate_fuel_u235.getUnlocalizedName());
      GameRegistry.registerItem(plate_fuel_mox, plate_fuel_mox.getUnlocalizedName());
      GameRegistry.registerItem(plate_fuel_pu239, plate_fuel_pu239.getUnlocalizedName());
      GameRegistry.registerItem(plate_fuel_sa326, plate_fuel_sa326.getUnlocalizedName());
      GameRegistry.registerItem(plate_fuel_ra226be, plate_fuel_ra226be.getUnlocalizedName());
      GameRegistry.registerItem(plate_fuel_pu238be, plate_fuel_pu238be.getUnlocalizedName());
      GameRegistry.registerItem(pwr_fuel, pwr_fuel.getUnlocalizedName());
      GameRegistry.registerItem(pwr_fuel_hot, pwr_fuel_hot.getUnlocalizedName());
      GameRegistry.registerItem(pwr_fuel_depleted, pwr_fuel_depleted.getUnlocalizedName());
      GameRegistry.registerItem(pwr_printer, pwr_printer.getUnlocalizedName());
      GameRegistry.registerItem(rbmk_lid, rbmk_lid.getUnlocalizedName());
      GameRegistry.registerItem(rbmk_lid_glass, rbmk_lid_glass.getUnlocalizedName());
      GameRegistry.registerItem(rbmk_fuel_empty, rbmk_fuel_empty.getUnlocalizedName());
      GameRegistry.registerItem(rbmk_fuel_ueu, rbmk_fuel_ueu.getUnlocalizedName());
      GameRegistry.registerItem(rbmk_fuel_meu, rbmk_fuel_meu.getUnlocalizedName());
      GameRegistry.registerItem(rbmk_fuel_heu233, rbmk_fuel_heu233.getUnlocalizedName());
      GameRegistry.registerItem(rbmk_fuel_heu235, rbmk_fuel_heu235.getUnlocalizedName());
      GameRegistry.registerItem(rbmk_fuel_uzh, rbmk_fuel_uzh.getUnlocalizedName());
      GameRegistry.registerItem(rbmk_fuel_thmeu, rbmk_fuel_thmeu.getUnlocalizedName());
      GameRegistry.registerItem(rbmk_fuel_lep, rbmk_fuel_lep.getUnlocalizedName());
      GameRegistry.registerItem(rbmk_fuel_mep, rbmk_fuel_mep.getUnlocalizedName());
      GameRegistry.registerItem(rbmk_fuel_hep239, rbmk_fuel_hep239.getUnlocalizedName());
      GameRegistry.registerItem(rbmk_fuel_hep241, rbmk_fuel_hep241.getUnlocalizedName());
      GameRegistry.registerItem(rbmk_fuel_lea, rbmk_fuel_lea.getUnlocalizedName());
      GameRegistry.registerItem(rbmk_fuel_mea, rbmk_fuel_mea.getUnlocalizedName());
      GameRegistry.registerItem(rbmk_fuel_hea241, rbmk_fuel_hea241.getUnlocalizedName());
      GameRegistry.registerItem(rbmk_fuel_hea242, rbmk_fuel_hea242.getUnlocalizedName());
      GameRegistry.registerItem(rbmk_fuel_men, rbmk_fuel_men.getUnlocalizedName());
      GameRegistry.registerItem(rbmk_fuel_hen, rbmk_fuel_hen.getUnlocalizedName());
      GameRegistry.registerItem(rbmk_fuel_mox, rbmk_fuel_mox.getUnlocalizedName());
      GameRegistry.registerItem(rbmk_fuel_les, rbmk_fuel_les.getUnlocalizedName());
      GameRegistry.registerItem(rbmk_fuel_mes, rbmk_fuel_mes.getUnlocalizedName());
      GameRegistry.registerItem(rbmk_fuel_hes, rbmk_fuel_hes.getUnlocalizedName());
      GameRegistry.registerItem(rbmk_fuel_leaus, rbmk_fuel_leaus.getUnlocalizedName());
      GameRegistry.registerItem(rbmk_fuel_heaus, rbmk_fuel_heaus.getUnlocalizedName());
      GameRegistry.registerItem(rbmk_fuel_po210be, rbmk_fuel_po210be.getUnlocalizedName());
      GameRegistry.registerItem(rbmk_fuel_ra226be, rbmk_fuel_ra226be.getUnlocalizedName());
      GameRegistry.registerItem(rbmk_fuel_pu238be, rbmk_fuel_pu238be.getUnlocalizedName());
      GameRegistry.registerItem(rbmk_fuel_balefire_gold, rbmk_fuel_balefire_gold.getUnlocalizedName());
      GameRegistry.registerItem(rbmk_fuel_flashlead, rbmk_fuel_flashlead.getUnlocalizedName());
      GameRegistry.registerItem(rbmk_fuel_balefire, rbmk_fuel_balefire.getUnlocalizedName());
      GameRegistry.registerItem(rbmk_fuel_zfb_bismuth, rbmk_fuel_zfb_bismuth.getUnlocalizedName());
      GameRegistry.registerItem(rbmk_fuel_zfb_pu241, rbmk_fuel_zfb_pu241.getUnlocalizedName());
      GameRegistry.registerItem(rbmk_fuel_zfb_am_mix, rbmk_fuel_zfb_am_mix.getUnlocalizedName());
      GameRegistry.registerItem(rbmk_fuel_drx, rbmk_fuel_drx.getUnlocalizedName());
      GameRegistry.registerItem(rbmk_fuel_test, rbmk_fuel_test.getUnlocalizedName());
      GameRegistry.registerItem(rbmk_pellet_ueu, rbmk_pellet_ueu.getUnlocalizedName());
      GameRegistry.registerItem(rbmk_pellet_meu, rbmk_pellet_meu.getUnlocalizedName());
      GameRegistry.registerItem(rbmk_pellet_heu233, rbmk_pellet_heu233.getUnlocalizedName());
      GameRegistry.registerItem(rbmk_pellet_heu235, rbmk_pellet_heu235.getUnlocalizedName());
      GameRegistry.registerItem(rbmk_pellet_uzh, rbmk_pellet_uzh.getUnlocalizedName());
      GameRegistry.registerItem(rbmk_pellet_thmeu, rbmk_pellet_thmeu.getUnlocalizedName());
      GameRegistry.registerItem(rbmk_pellet_lep, rbmk_pellet_lep.getUnlocalizedName());
      GameRegistry.registerItem(rbmk_pellet_mep, rbmk_pellet_mep.getUnlocalizedName());
      GameRegistry.registerItem(rbmk_pellet_hep239, rbmk_pellet_hep239.getUnlocalizedName());
      GameRegistry.registerItem(rbmk_pellet_hep241, rbmk_pellet_hep241.getUnlocalizedName());
      GameRegistry.registerItem(rbmk_pellet_lea, rbmk_pellet_lea.getUnlocalizedName());
      GameRegistry.registerItem(rbmk_pellet_mea, rbmk_pellet_mea.getUnlocalizedName());
      GameRegistry.registerItem(rbmk_pellet_hea241, rbmk_pellet_hea241.getUnlocalizedName());
      GameRegistry.registerItem(rbmk_pellet_hea242, rbmk_pellet_hea242.getUnlocalizedName());
      GameRegistry.registerItem(rbmk_pellet_men, rbmk_pellet_men.getUnlocalizedName());
      GameRegistry.registerItem(rbmk_pellet_hen, rbmk_pellet_hen.getUnlocalizedName());
      GameRegistry.registerItem(rbmk_pellet_mox, rbmk_pellet_mox.getUnlocalizedName());
      GameRegistry.registerItem(rbmk_pellet_les, rbmk_pellet_les.getUnlocalizedName());
      GameRegistry.registerItem(rbmk_pellet_mes, rbmk_pellet_mes.getUnlocalizedName());
      GameRegistry.registerItem(rbmk_pellet_hes, rbmk_pellet_hes.getUnlocalizedName());
      GameRegistry.registerItem(rbmk_pellet_leaus, rbmk_pellet_leaus.getUnlocalizedName());
      GameRegistry.registerItem(rbmk_pellet_heaus, rbmk_pellet_heaus.getUnlocalizedName());
      GameRegistry.registerItem(rbmk_pellet_po210be, rbmk_pellet_po210be.getUnlocalizedName());
      GameRegistry.registerItem(rbmk_pellet_ra226be, rbmk_pellet_ra226be.getUnlocalizedName());
      GameRegistry.registerItem(rbmk_pellet_pu238be, rbmk_pellet_pu238be.getUnlocalizedName());
      GameRegistry.registerItem(rbmk_pellet_balefire_gold, rbmk_pellet_balefire_gold.getUnlocalizedName());
      GameRegistry.registerItem(rbmk_pellet_flashlead, rbmk_pellet_flashlead.getUnlocalizedName());
      GameRegistry.registerItem(rbmk_pellet_balefire, rbmk_pellet_balefire.getUnlocalizedName());
      GameRegistry.registerItem(rbmk_pellet_zfb_bismuth, rbmk_pellet_zfb_bismuth.getUnlocalizedName());
      GameRegistry.registerItem(rbmk_pellet_zfb_pu241, rbmk_pellet_zfb_pu241.getUnlocalizedName());
      GameRegistry.registerItem(rbmk_pellet_zfb_am_mix, rbmk_pellet_zfb_am_mix.getUnlocalizedName());
      GameRegistry.registerItem(rbmk_pellet_drx, rbmk_pellet_drx.getUnlocalizedName());
      GameRegistry.registerItem(watz_pellet, watz_pellet.getUnlocalizedName());
      GameRegistry.registerItem(watz_pellet_depleted, watz_pellet_depleted.getUnlocalizedName());
      GameRegistry.registerItem(icf_pellet_empty, icf_pellet_empty.getUnlocalizedName());
      GameRegistry.registerItem(icf_pellet, icf_pellet.getUnlocalizedName());
      GameRegistry.registerItem(icf_pellet_depleted, icf_pellet_depleted.getUnlocalizedName());
      GameRegistry.registerItem(debris_graphite, debris_graphite.getUnlocalizedName());
      GameRegistry.registerItem(debris_metal, debris_metal.getUnlocalizedName());
      GameRegistry.registerItem(debris_fuel, debris_fuel.getUnlocalizedName());
      GameRegistry.registerItem(debris_concrete, debris_concrete.getUnlocalizedName());
      GameRegistry.registerItem(debris_exchanger, debris_exchanger.getUnlocalizedName());
      GameRegistry.registerItem(debris_shrapnel, debris_shrapnel.getUnlocalizedName());
      GameRegistry.registerItem(debris_element, debris_element.getUnlocalizedName());
      GameRegistry.registerItem(undefined, undefined.getUnlocalizedName());
      GameRegistry.registerItem(scrap_plastic, scrap_plastic.getUnlocalizedName());
      GameRegistry.registerItem(scrap, scrap.getUnlocalizedName());
      GameRegistry.registerItem(scrap_oil, scrap_oil.getUnlocalizedName());
      GameRegistry.registerItem(scrap_nuclear, scrap_nuclear.getUnlocalizedName());
      GameRegistry.registerItem(trinitite, trinitite.getUnlocalizedName());
      GameRegistry.registerItem(nuclear_waste_long, nuclear_waste_long.getUnlocalizedName());
      GameRegistry.registerItem(nuclear_waste_long_tiny, nuclear_waste_long_tiny.getUnlocalizedName());
      GameRegistry.registerItem(nuclear_waste_short, nuclear_waste_short.getUnlocalizedName());
      GameRegistry.registerItem(nuclear_waste_short_tiny, nuclear_waste_short_tiny.getUnlocalizedName());
      GameRegistry.registerItem(nuclear_waste_long_depleted, nuclear_waste_long_depleted.getUnlocalizedName());
      GameRegistry.registerItem(nuclear_waste_long_depleted_tiny, nuclear_waste_long_depleted_tiny.getUnlocalizedName());
      GameRegistry.registerItem(nuclear_waste_short_depleted, nuclear_waste_short_depleted.getUnlocalizedName());
      GameRegistry.registerItem(nuclear_waste_short_depleted_tiny, nuclear_waste_short_depleted_tiny.getUnlocalizedName());
      GameRegistry.registerItem(nuclear_waste, nuclear_waste.getUnlocalizedName());
      GameRegistry.registerItem(nuclear_waste_tiny, nuclear_waste_tiny.getUnlocalizedName());
      GameRegistry.registerItem(nuclear_waste_vitrified, nuclear_waste_vitrified.getUnlocalizedName());
      GameRegistry.registerItem(nuclear_waste_vitrified_tiny, nuclear_waste_vitrified_tiny.getUnlocalizedName());
      GameRegistry.registerItem(spawn_chopper, spawn_chopper.getUnlocalizedName());
      GameRegistry.registerItem(spawn_worm, spawn_worm.getUnlocalizedName());
      GameRegistry.registerItem(spawn_ufo, spawn_ufo.getUnlocalizedName());
      GameRegistry.registerItem(spawn_duck, spawn_duck.getUnlocalizedName());
      GameRegistry.registerItem(rangefinder, rangefinder.getUnlocalizedName());
      GameRegistry.registerItem(designator, designator.getUnlocalizedName());
      GameRegistry.registerItem(designator_range, designator_range.getUnlocalizedName());
      GameRegistry.registerItem(designator_manual, designator_manual.getUnlocalizedName());
      GameRegistry.registerItem(designator_arty_range, designator_arty_range.getUnlocalizedName());
      GameRegistry.registerItem(turret_chip, turret_chip.getUnlocalizedName());
      GameRegistry.registerItem(linker, linker.getUnlocalizedName());
      GameRegistry.registerItem(reactor_sensor, reactor_sensor.getUnlocalizedName());
      GameRegistry.registerItem(oil_detector, oil_detector.getUnlocalizedName());
      GameRegistry.registerItem(ore_density_scanner, ore_density_scanner.getUnlocalizedName());
      GameRegistry.registerItem(survey_scanner, survey_scanner.getUnlocalizedName());
      GameRegistry.registerItem(mirror_tool, mirror_tool.getUnlocalizedName());
      GameRegistry.registerItem(rbmk_tool, rbmk_tool.getUnlocalizedName());
      GameRegistry.registerItem(drone_linker, drone_linker.getUnlocalizedName());
      GameRegistry.registerItem(radar_linker, radar_linker.getUnlocalizedName());
      GameRegistry.registerItem(coltan_tool, coltan_tool.getUnlocalizedName());
      GameRegistry.registerItem(power_net_tool, power_net_tool.getUnlocalizedName());
      GameRegistry.registerItem(analysis_tool, analysis_tool.getUnlocalizedName());
      GameRegistry.registerItem(coupling_tool, coupling_tool.getUnlocalizedName());
      GameRegistry.registerItem(settings_tool, settings_tool.getUnlocalizedName());
      GameRegistry.registerItem(rtty_pager, rtty_pager.getUnlocalizedName());
      GameRegistry.registerItem(rtty_designator, rtty_designator.getUnlocalizedName());
      GameRegistry.registerItem(dosimeter, dosimeter.getUnlocalizedName());
      GameRegistry.registerItem(geiger_counter, geiger_counter.getUnlocalizedName());
      GameRegistry.registerItem(digamma_diagnostic, digamma_diagnostic.getUnlocalizedName());
      GameRegistry.registerItem(pollution_detector, pollution_detector.getUnlocalizedName());
      GameRegistry.registerItem(containment_box, containment_box.getUnlocalizedName());
      GameRegistry.registerItem(plastic_bag, plastic_bag.getUnlocalizedName());
      GameRegistry.registerItem(ammo_bag, ammo_bag.getUnlocalizedName());
      GameRegistry.registerItem(ammo_bag_infinite, ammo_bag_infinite.getUnlocalizedName());
      GameRegistry.registerItem(casing_bag, casing_bag.getUnlocalizedName());
      GameRegistry.registerItem(key, key.getUnlocalizedName());
      GameRegistry.registerItem(key_red, key_red.getUnlocalizedName());
      GameRegistry.registerItem(key_red_cracked, key_red_cracked.getUnlocalizedName());
      GameRegistry.registerItem(key_kit, key_kit.getUnlocalizedName());
      GameRegistry.registerItem(key_fake, key_fake.getUnlocalizedName());
      GameRegistry.registerItem(mech_key, mech_key.getUnlocalizedName());
      GameRegistry.registerItem(pin, pin.getUnlocalizedName());
      GameRegistry.registerItem(padlock_rusty, padlock_rusty.getUnlocalizedName());
      GameRegistry.registerItem(padlock, padlock.getUnlocalizedName());
      GameRegistry.registerItem(padlock_reinforced, padlock_reinforced.getUnlocalizedName());
      GameRegistry.registerItem(padlock_unbreakable, padlock_unbreakable.getUnlocalizedName());
      GameRegistry.registerItem(launch_code_piece, launch_code_piece.getUnlocalizedName());
      GameRegistry.registerItem(launch_code, launch_code.getUnlocalizedName());
      GameRegistry.registerItem(launch_key, launch_key.getUnlocalizedName());
      GameRegistry.registerItem(missile_test, missile_test.getUnlocalizedName());
      GameRegistry.registerItem(missile_taint, missile_taint.getUnlocalizedName());
      GameRegistry.registerItem(missile_micro, missile_micro.getUnlocalizedName());
      GameRegistry.registerItem(missile_bhole, missile_bhole.getUnlocalizedName());
      GameRegistry.registerItem(missile_schrabidium, missile_schrabidium.getUnlocalizedName());
      GameRegistry.registerItem(missile_emp, missile_emp.getUnlocalizedName());
      GameRegistry.registerItem(missile_generic, missile_generic.getUnlocalizedName());
      GameRegistry.registerItem(missile_decoy, missile_decoy.getUnlocalizedName());
      GameRegistry.registerItem(missile_incendiary, missile_incendiary.getUnlocalizedName());
      GameRegistry.registerItem(missile_cluster, missile_cluster.getUnlocalizedName());
      GameRegistry.registerItem(missile_buster, missile_buster.getUnlocalizedName());
      GameRegistry.registerItem(missile_stealth, missile_stealth.getUnlocalizedName());
      GameRegistry.registerItem(missile_anti_ballistic, missile_anti_ballistic.getUnlocalizedName());
      GameRegistry.registerItem(missile_strong, missile_strong.getUnlocalizedName());
      GameRegistry.registerItem(missile_incendiary_strong, missile_incendiary_strong.getUnlocalizedName());
      GameRegistry.registerItem(missile_cluster_strong, missile_cluster_strong.getUnlocalizedName());
      GameRegistry.registerItem(missile_buster_strong, missile_buster_strong.getUnlocalizedName());
      GameRegistry.registerItem(missile_emp_strong, missile_emp_strong.getUnlocalizedName());
      GameRegistry.registerItem(missile_burst, missile_burst.getUnlocalizedName());
      GameRegistry.registerItem(missile_inferno, missile_inferno.getUnlocalizedName());
      GameRegistry.registerItem(missile_rain, missile_rain.getUnlocalizedName());
      GameRegistry.registerItem(missile_drill, missile_drill.getUnlocalizedName());
      GameRegistry.registerItem(missile_shuttle, missile_shuttle.getUnlocalizedName());
      GameRegistry.registerItem(missile_nuclear, missile_nuclear.getUnlocalizedName());
      GameRegistry.registerItem(missile_nuclear_cluster, missile_nuclear_cluster.getUnlocalizedName());
      GameRegistry.registerItem(missile_volcano, missile_volcano.getUnlocalizedName());
      GameRegistry.registerItem(missile_doomsday, missile_doomsday.getUnlocalizedName());
      GameRegistry.registerItem(missile_doomsday_rusted, missile_doomsday_rusted.getUnlocalizedName());
      GameRegistry.registerItem(missile_soyuz, missile_soyuz.getUnlocalizedName());
      GameRegistry.registerItem(missile_soyuz_lander, missile_soyuz_lander.getUnlocalizedName());
      GameRegistry.registerItem(missile_lambda, missile_lambda.getUnlocalizedName());
      GameRegistry.registerItem(missile_custom, missile_custom.getUnlocalizedName());
      GameRegistry.registerItem(mp_thruster_10_kerosene, mp_thruster_10_kerosene.getUnlocalizedName());
      GameRegistry.registerItem(mp_thruster_10_solid, mp_thruster_10_solid.getUnlocalizedName());
      GameRegistry.registerItem(mp_thruster_10_xenon, mp_thruster_10_xenon.getUnlocalizedName());
      GameRegistry.registerItem(mp_thruster_15_kerosene, mp_thruster_15_kerosene.getUnlocalizedName());
      GameRegistry.registerItem(mp_thruster_15_kerosene_dual, mp_thruster_15_kerosene_dual.getUnlocalizedName());
      GameRegistry.registerItem(mp_thruster_15_kerosene_triple, mp_thruster_15_kerosene_triple.getUnlocalizedName());
      GameRegistry.registerItem(mp_thruster_15_solid, mp_thruster_15_solid.getUnlocalizedName());
      GameRegistry.registerItem(mp_thruster_15_solid_hexdecuple, mp_thruster_15_solid_hexdecuple.getUnlocalizedName());
      GameRegistry.registerItem(mp_thruster_15_hydrogen, mp_thruster_15_hydrogen.getUnlocalizedName());
      GameRegistry.registerItem(mp_thruster_15_hydrogen_dual, mp_thruster_15_hydrogen_dual.getUnlocalizedName());
      GameRegistry.registerItem(mp_thruster_15_balefire_short, mp_thruster_15_balefire_short.getUnlocalizedName());
      GameRegistry.registerItem(mp_thruster_15_balefire, mp_thruster_15_balefire.getUnlocalizedName());
      GameRegistry.registerItem(mp_thruster_15_balefire_large, mp_thruster_15_balefire_large.getUnlocalizedName());
      GameRegistry.registerItem(mp_thruster_15_balefire_large_rad, mp_thruster_15_balefire_large_rad.getUnlocalizedName());
      GameRegistry.registerItem(mp_thruster_20_kerosene, mp_thruster_20_kerosene.getUnlocalizedName());
      GameRegistry.registerItem(mp_thruster_20_kerosene_dual, mp_thruster_20_kerosene_dual.getUnlocalizedName());
      GameRegistry.registerItem(mp_thruster_20_kerosene_triple, mp_thruster_20_kerosene_triple.getUnlocalizedName());
      GameRegistry.registerItem(mp_thruster_20_solid, mp_thruster_20_solid.getUnlocalizedName());
      GameRegistry.registerItem(mp_thruster_20_solid_multi, mp_thruster_20_solid_multi.getUnlocalizedName());
      GameRegistry.registerItem(mp_thruster_20_solid_multier, mp_thruster_20_solid_multier.getUnlocalizedName());
      GameRegistry.registerItem(mp_stability_10_flat, mp_stability_10_flat.getUnlocalizedName());
      GameRegistry.registerItem(mp_stability_10_cruise, mp_stability_10_cruise.getUnlocalizedName());
      GameRegistry.registerItem(mp_stability_10_space, mp_stability_10_space.getUnlocalizedName());
      GameRegistry.registerItem(mp_stability_15_flat, mp_stability_15_flat.getUnlocalizedName());
      GameRegistry.registerItem(mp_stability_15_thin, mp_stability_15_thin.getUnlocalizedName());
      GameRegistry.registerItem(mp_stability_15_soyuz, mp_stability_15_soyuz.getUnlocalizedName());
      GameRegistry.registerItem(mp_stability_20_flat, mp_stability_20_flat.getUnlocalizedName());
      GameRegistry.registerItem(mp_fuselage_10_kerosene, mp_fuselage_10_kerosene.getUnlocalizedName());
      GameRegistry.registerItem(mp_fuselage_10_kerosene_camo, mp_fuselage_10_kerosene_camo.getUnlocalizedName());
      GameRegistry.registerItem(mp_fuselage_10_kerosene_desert, mp_fuselage_10_kerosene_desert.getUnlocalizedName());
      GameRegistry.registerItem(mp_fuselage_10_kerosene_sky, mp_fuselage_10_kerosene_sky.getUnlocalizedName());
      GameRegistry.registerItem(mp_fuselage_10_kerosene_flames, mp_fuselage_10_kerosene_flames.getUnlocalizedName());
      GameRegistry.registerItem(mp_fuselage_10_kerosene_insulation, mp_fuselage_10_kerosene_insulation.getUnlocalizedName());
      GameRegistry.registerItem(mp_fuselage_10_kerosene_sleek, mp_fuselage_10_kerosene_sleek.getUnlocalizedName());
      GameRegistry.registerItem(mp_fuselage_10_kerosene_metal, mp_fuselage_10_kerosene_metal.getUnlocalizedName());
      GameRegistry.registerItem(mp_fuselage_10_kerosene_taint, mp_fuselage_10_kerosene_taint.getUnlocalizedName());
      GameRegistry.registerItem(mp_fuselage_10_solid, mp_fuselage_10_solid.getUnlocalizedName());
      GameRegistry.registerItem(mp_fuselage_10_solid_flames, mp_fuselage_10_solid_flames.getUnlocalizedName());
      GameRegistry.registerItem(mp_fuselage_10_solid_insulation, mp_fuselage_10_solid_insulation.getUnlocalizedName());
      GameRegistry.registerItem(mp_fuselage_10_solid_sleek, mp_fuselage_10_solid_sleek.getUnlocalizedName());
      GameRegistry.registerItem(mp_fuselage_10_solid_soviet_glory, mp_fuselage_10_solid_soviet_glory.getUnlocalizedName());
      GameRegistry.registerItem(mp_fuselage_10_solid_cathedral, mp_fuselage_10_solid_cathedral.getUnlocalizedName());
      GameRegistry.registerItem(mp_fuselage_10_solid_moonlit, mp_fuselage_10_solid_moonlit.getUnlocalizedName());
      GameRegistry.registerItem(mp_fuselage_10_solid_battery, mp_fuselage_10_solid_battery.getUnlocalizedName());
      GameRegistry.registerItem(mp_fuselage_10_solid_duracell, mp_fuselage_10_solid_duracell.getUnlocalizedName());
      GameRegistry.registerItem(mp_fuselage_10_xenon, mp_fuselage_10_xenon.getUnlocalizedName());
      GameRegistry.registerItem(mp_fuselage_10_xenon_bhole, mp_fuselage_10_xenon_bhole.getUnlocalizedName());
      GameRegistry.registerItem(mp_fuselage_10_long_kerosene, mp_fuselage_10_long_kerosene.getUnlocalizedName());
      GameRegistry.registerItem(mp_fuselage_10_long_kerosene_camo, mp_fuselage_10_long_kerosene_camo.getUnlocalizedName());
      GameRegistry.registerItem(mp_fuselage_10_long_kerosene_desert, mp_fuselage_10_long_kerosene_desert.getUnlocalizedName());
      GameRegistry.registerItem(mp_fuselage_10_long_kerosene_sky, mp_fuselage_10_long_kerosene_sky.getUnlocalizedName());
      GameRegistry.registerItem(mp_fuselage_10_long_kerosene_flames, mp_fuselage_10_long_kerosene_flames.getUnlocalizedName());
      GameRegistry.registerItem(mp_fuselage_10_long_kerosene_insulation, mp_fuselage_10_long_kerosene_insulation.getUnlocalizedName());
      GameRegistry.registerItem(mp_fuselage_10_long_kerosene_sleek, mp_fuselage_10_long_kerosene_sleek.getUnlocalizedName());
      GameRegistry.registerItem(mp_fuselage_10_long_kerosene_metal, mp_fuselage_10_long_kerosene_metal.getUnlocalizedName());
      GameRegistry.registerItem(mp_fuselage_10_long_kerosene_dash, mp_fuselage_10_long_kerosene_dash.getUnlocalizedName());
      GameRegistry.registerItem(mp_fuselage_10_long_kerosene_taint, mp_fuselage_10_long_kerosene_taint.getUnlocalizedName());
      GameRegistry.registerItem(mp_fuselage_10_long_kerosene_vap, mp_fuselage_10_long_kerosene_vap.getUnlocalizedName());
      GameRegistry.registerItem(mp_fuselage_10_long_solid, mp_fuselage_10_long_solid.getUnlocalizedName());
      GameRegistry.registerItem(mp_fuselage_10_long_solid_flames, mp_fuselage_10_long_solid_flames.getUnlocalizedName());
      GameRegistry.registerItem(mp_fuselage_10_long_solid_insulation, mp_fuselage_10_long_solid_insulation.getUnlocalizedName());
      GameRegistry.registerItem(mp_fuselage_10_long_solid_sleek, mp_fuselage_10_long_solid_sleek.getUnlocalizedName());
      GameRegistry.registerItem(mp_fuselage_10_long_solid_soviet_glory, mp_fuselage_10_long_solid_soviet_glory.getUnlocalizedName());
      GameRegistry.registerItem(mp_fuselage_10_long_solid_bullet, mp_fuselage_10_long_solid_bullet.getUnlocalizedName());
      GameRegistry.registerItem(mp_fuselage_10_long_solid_silvermoonlight, mp_fuselage_10_long_solid_silvermoonlight.getUnlocalizedName());
      GameRegistry.registerItem(mp_fuselage_10_15_kerosene, mp_fuselage_10_15_kerosene.getUnlocalizedName());
      GameRegistry.registerItem(mp_fuselage_10_15_solid, mp_fuselage_10_15_solid.getUnlocalizedName());
      GameRegistry.registerItem(mp_fuselage_10_15_hydrogen, mp_fuselage_10_15_hydrogen.getUnlocalizedName());
      GameRegistry.registerItem(mp_fuselage_10_15_balefire, mp_fuselage_10_15_balefire.getUnlocalizedName());
      GameRegistry.registerItem(mp_fuselage_15_kerosene, mp_fuselage_15_kerosene.getUnlocalizedName());
      GameRegistry.registerItem(mp_fuselage_15_kerosene_camo, mp_fuselage_15_kerosene_camo.getUnlocalizedName());
      GameRegistry.registerItem(mp_fuselage_15_kerosene_desert, mp_fuselage_15_kerosene_desert.getUnlocalizedName());
      GameRegistry.registerItem(mp_fuselage_15_kerosene_sky, mp_fuselage_15_kerosene_sky.getUnlocalizedName());
      GameRegistry.registerItem(mp_fuselage_15_kerosene_insulation, mp_fuselage_15_kerosene_insulation.getUnlocalizedName());
      GameRegistry.registerItem(mp_fuselage_15_kerosene_metal, mp_fuselage_15_kerosene_metal.getUnlocalizedName());
      GameRegistry.registerItem(mp_fuselage_15_kerosene_decorated, mp_fuselage_15_kerosene_decorated.getUnlocalizedName());
      GameRegistry.registerItem(mp_fuselage_15_kerosene_steampunk, mp_fuselage_15_kerosene_steampunk.getUnlocalizedName());
      GameRegistry.registerItem(mp_fuselage_15_kerosene_polite, mp_fuselage_15_kerosene_polite.getUnlocalizedName());
      GameRegistry.registerItem(mp_fuselage_15_kerosene_blackjack, mp_fuselage_15_kerosene_blackjack.getUnlocalizedName());
      GameRegistry.registerItem(mp_fuselage_15_kerosene_lambda, mp_fuselage_15_kerosene_lambda.getUnlocalizedName());
      GameRegistry.registerItem(mp_fuselage_15_kerosene_minuteman, mp_fuselage_15_kerosene_minuteman.getUnlocalizedName());
      GameRegistry.registerItem(mp_fuselage_15_kerosene_pip, mp_fuselage_15_kerosene_pip.getUnlocalizedName());
      GameRegistry.registerItem(mp_fuselage_15_kerosene_taint, mp_fuselage_15_kerosene_taint.getUnlocalizedName());
      GameRegistry.registerItem(mp_fuselage_15_kerosene_yuck, mp_fuselage_15_kerosene_yuck.getUnlocalizedName());
      GameRegistry.registerItem(mp_fuselage_15_solid, mp_fuselage_15_solid.getUnlocalizedName());
      GameRegistry.registerItem(mp_fuselage_15_solid_insulation, mp_fuselage_15_solid_insulation.getUnlocalizedName());
      GameRegistry.registerItem(mp_fuselage_15_solid_desh, mp_fuselage_15_solid_desh.getUnlocalizedName());
      GameRegistry.registerItem(mp_fuselage_15_solid_soviet_glory, mp_fuselage_15_solid_soviet_glory.getUnlocalizedName());
      GameRegistry.registerItem(mp_fuselage_15_solid_soviet_stank, mp_fuselage_15_solid_soviet_stank.getUnlocalizedName());
      GameRegistry.registerItem(mp_fuselage_15_solid_faust, mp_fuselage_15_solid_faust.getUnlocalizedName());
      GameRegistry.registerItem(mp_fuselage_15_solid_silvermoonlight, mp_fuselage_15_solid_silvermoonlight.getUnlocalizedName());
      GameRegistry.registerItem(mp_fuselage_15_solid_snowy, mp_fuselage_15_solid_snowy.getUnlocalizedName());
      GameRegistry.registerItem(mp_fuselage_15_solid_panorama, mp_fuselage_15_solid_panorama.getUnlocalizedName());
      GameRegistry.registerItem(mp_fuselage_15_solid_roses, mp_fuselage_15_solid_roses.getUnlocalizedName());
      GameRegistry.registerItem(mp_fuselage_15_solid_mimi, mp_fuselage_15_solid_mimi.getUnlocalizedName());
      GameRegistry.registerItem(mp_fuselage_15_hydrogen, mp_fuselage_15_hydrogen.getUnlocalizedName());
      GameRegistry.registerItem(mp_fuselage_15_hydrogen_cathedral, mp_fuselage_15_hydrogen_cathedral.getUnlocalizedName());
      GameRegistry.registerItem(mp_fuselage_15_balefire, mp_fuselage_15_balefire.getUnlocalizedName());
      GameRegistry.registerItem(mp_fuselage_15_20_kerosene, mp_fuselage_15_20_kerosene.getUnlocalizedName());
      GameRegistry.registerItem(mp_fuselage_15_20_kerosene_magnusson, mp_fuselage_15_20_kerosene_magnusson.getUnlocalizedName());
      GameRegistry.registerItem(mp_fuselage_15_20_solid, mp_fuselage_15_20_solid.getUnlocalizedName());
      GameRegistry.registerItem(mp_warhead_10_he, mp_warhead_10_he.getUnlocalizedName());
      GameRegistry.registerItem(mp_warhead_10_incendiary, mp_warhead_10_incendiary.getUnlocalizedName());
      GameRegistry.registerItem(mp_warhead_10_buster, mp_warhead_10_buster.getUnlocalizedName());
      GameRegistry.registerItem(mp_warhead_10_nuclear, mp_warhead_10_nuclear.getUnlocalizedName());
      GameRegistry.registerItem(mp_warhead_10_nuclear_large, mp_warhead_10_nuclear_large.getUnlocalizedName());
      GameRegistry.registerItem(mp_warhead_10_taint, mp_warhead_10_taint.getUnlocalizedName());
      GameRegistry.registerItem(mp_warhead_10_cloud, mp_warhead_10_cloud.getUnlocalizedName());
      GameRegistry.registerItem(mp_warhead_15_he, mp_warhead_15_he.getUnlocalizedName());
      GameRegistry.registerItem(mp_warhead_15_incendiary, mp_warhead_15_incendiary.getUnlocalizedName());
      GameRegistry.registerItem(mp_warhead_15_nuclear, mp_warhead_15_nuclear.getUnlocalizedName());
      GameRegistry.registerItem(mp_warhead_15_nuclear_shark, mp_warhead_15_nuclear_shark.getUnlocalizedName());
      GameRegistry.registerItem(mp_warhead_15_nuclear_mimi, mp_warhead_15_nuclear_mimi.getUnlocalizedName());
      GameRegistry.registerItem(mp_warhead_15_boxcar, mp_warhead_15_boxcar.getUnlocalizedName());
      GameRegistry.registerItem(mp_warhead_15_n2, mp_warhead_15_n2.getUnlocalizedName());
      GameRegistry.registerItem(mp_warhead_15_balefire, mp_warhead_15_balefire.getUnlocalizedName());
      GameRegistry.registerItem(mp_warhead_15_turbine, mp_warhead_15_turbine.getUnlocalizedName());
      GameRegistry.registerItem(mp_chip_1, mp_chip_1.getUnlocalizedName());
      GameRegistry.registerItem(mp_chip_2, mp_chip_2.getUnlocalizedName());
      GameRegistry.registerItem(mp_chip_3, mp_chip_3.getUnlocalizedName());
      GameRegistry.registerItem(mp_chip_4, mp_chip_4.getUnlocalizedName());
      GameRegistry.registerItem(mp_chip_5, mp_chip_5.getUnlocalizedName());
      GameRegistry.registerItem(satellite, satellite.getUnlocalizedName());
      GameRegistry.registerItem(sat_mapper, sat_mapper.getUnlocalizedName());
      GameRegistry.registerItem(sat_scanner, sat_scanner.getUnlocalizedName());
      GameRegistry.registerItem(sat_radar, sat_radar.getUnlocalizedName());
      GameRegistry.registerItem(sat_laser, sat_laser.getUnlocalizedName());
      GameRegistry.registerItem(sat_foeq, sat_foeq.getUnlocalizedName());
      GameRegistry.registerItem(sat_resonator, sat_resonator.getUnlocalizedName());
      GameRegistry.registerItem(sat_miner, sat_miner.getUnlocalizedName());
      GameRegistry.registerItem(sat_lunar_miner, sat_lunar_miner.getUnlocalizedName());
      GameRegistry.registerItem(sat_gerald, sat_gerald.getUnlocalizedName());
      GameRegistry.registerItem(sat_chip, sat_chip.getUnlocalizedName());
      GameRegistry.registerItem(sat_coord, sat_coord.getUnlocalizedName());
      GameRegistry.registerItem(sat_designator, sat_designator.getUnlocalizedName());
      GameRegistry.registerItem(sat_relay, sat_relay.getUnlocalizedName());
      GameRegistry.registerItem(orbital_assembly, orbital_assembly.getUnlocalizedName());
      GameRegistry.registerItem(gun_b92, gun_b92.getUnlocalizedName());
      GameRegistry.registerItem(crucible, crucible.getUnlocalizedName());
      GameRegistry.registerItem(gun_debug, gun_debug.getUnlocalizedName());
      GameRegistry.registerItem(ammo_debug, ammo_debug.getUnlocalizedName());
      GameRegistry.registerItem(gun_pepperbox, gun_pepperbox.getUnlocalizedName());
      GameRegistry.registerItem(gun_light_revolver, gun_light_revolver.getUnlocalizedName());
      GameRegistry.registerItem(gun_light_revolver_atlas, gun_light_revolver_atlas.getUnlocalizedName());
      GameRegistry.registerItem(gun_light_revolver_dani, gun_light_revolver_dani.getUnlocalizedName());
      GameRegistry.registerItem(gun_henry, gun_henry.getUnlocalizedName());
      GameRegistry.registerItem(gun_henry_lincoln, gun_henry_lincoln.getUnlocalizedName());
      GameRegistry.registerItem(gun_greasegun, gun_greasegun.getUnlocalizedName());
      GameRegistry.registerItem(gun_maresleg, gun_maresleg.getUnlocalizedName());
      GameRegistry.registerItem(gun_maresleg_akimbo, gun_maresleg_akimbo.getUnlocalizedName());
      GameRegistry.registerItem(gun_maresleg_broken, gun_maresleg_broken.getUnlocalizedName());
      GameRegistry.registerItem(gun_flaregun, gun_flaregun.getUnlocalizedName());
      GameRegistry.registerItem(gun_heavy_revolver, gun_heavy_revolver.getUnlocalizedName());
      GameRegistry.registerItem(gun_heavy_revolver_lilmac, gun_heavy_revolver_lilmac.getUnlocalizedName());
      GameRegistry.registerItem(gun_heavy_revolver_protege, gun_heavy_revolver_protege.getUnlocalizedName());
      GameRegistry.registerItem(gun_carbine, gun_carbine.getUnlocalizedName());
      GameRegistry.registerItem(gun_am180, gun_am180.getUnlocalizedName());
      GameRegistry.registerItem(gun_liberator, gun_liberator.getUnlocalizedName());
      GameRegistry.registerItem(gun_congolake, gun_congolake.getUnlocalizedName());
      GameRegistry.registerItem(gun_flamer, gun_flamer.getUnlocalizedName());
      GameRegistry.registerItem(gun_flamer_topaz, gun_flamer_topaz.getUnlocalizedName());
      GameRegistry.registerItem(gun_flamer_daybreaker, gun_flamer_daybreaker.getUnlocalizedName());
      GameRegistry.registerItem(gun_uzi, gun_uzi.getUnlocalizedName());
      GameRegistry.registerItem(gun_uzi_akimbo, gun_uzi_akimbo.getUnlocalizedName());
      GameRegistry.registerItem(gun_spas12, gun_spas12.getUnlocalizedName());
      GameRegistry.registerItem(gun_panzerschreck, gun_panzerschreck.getUnlocalizedName());
      GameRegistry.registerItem(gun_star_f, gun_star_f.getUnlocalizedName());
      GameRegistry.registerItem(gun_star_f_akimbo, gun_star_f_akimbo.getUnlocalizedName());
      GameRegistry.registerItem(gun_g3, gun_g3.getUnlocalizedName());
      GameRegistry.registerItem(gun_g3_zebra, gun_g3_zebra.getUnlocalizedName());
      GameRegistry.registerItem(gun_mk108, gun_mk108.getUnlocalizedName());
      GameRegistry.registerItem(gun_chemthrower, gun_chemthrower.getUnlocalizedName());
      GameRegistry.registerItem(gun_amat, gun_amat.getUnlocalizedName());
      GameRegistry.registerItem(gun_amat_subtlety, gun_amat_subtlety.getUnlocalizedName());
      GameRegistry.registerItem(gun_amat_penance, gun_amat_penance.getUnlocalizedName());
      GameRegistry.registerItem(gun_m2, gun_m2.getUnlocalizedName());
      GameRegistry.registerItem(gun_autoshotgun, gun_autoshotgun.getUnlocalizedName());
      GameRegistry.registerItem(gun_autoshotgun_shredder, gun_autoshotgun_shredder.getUnlocalizedName());
      GameRegistry.registerItem(gun_autoshotgun_sexy, gun_autoshotgun_sexy.getUnlocalizedName());
      GameRegistry.registerItem(gun_autoshotgun_heretic, gun_autoshotgun_heretic.getUnlocalizedName());
      GameRegistry.registerItem(gun_quadro, gun_quadro.getUnlocalizedName());
      GameRegistry.registerItem(gun_lag, gun_lag.getUnlocalizedName());
      GameRegistry.registerItem(gun_minigun, gun_minigun.getUnlocalizedName());
      GameRegistry.registerItem(gun_minigun_dual, gun_minigun_dual.getUnlocalizedName());
      GameRegistry.registerItem(gun_minigun_lacunae, gun_minigun_lacunae.getUnlocalizedName());
      GameRegistry.registerItem(gun_missile_launcher, gun_missile_launcher.getUnlocalizedName());
      GameRegistry.registerItem(gun_tesla_cannon, gun_tesla_cannon.getUnlocalizedName());
      GameRegistry.registerItem(gun_laser_pistol, gun_laser_pistol.getUnlocalizedName());
      GameRegistry.registerItem(gun_laser_pistol_pew_pew, gun_laser_pistol_pew_pew.getUnlocalizedName());
      GameRegistry.registerItem(gun_laser_pistol_morning_glory, gun_laser_pistol_morning_glory.getUnlocalizedName());
      GameRegistry.registerItem(gun_stg77, gun_stg77.getUnlocalizedName());
      GameRegistry.registerItem(gun_tau, gun_tau.getUnlocalizedName());
      GameRegistry.registerItem(gun_fatman, gun_fatman.getUnlocalizedName());
      GameRegistry.registerItem(gun_lasrifle, gun_lasrifle.getUnlocalizedName());
      GameRegistry.registerItem(gun_stinger, gun_stinger.getUnlocalizedName());
      GameRegistry.registerItem(gun_fliegerfaust, gun_fliegerfaust.getUnlocalizedName());
      GameRegistry.registerItem(gun_coilgun, gun_coilgun.getUnlocalizedName());
      GameRegistry.registerItem(gun_hangman, gun_hangman.getUnlocalizedName());
      GameRegistry.registerItem(gun_mas36, gun_mas36.getUnlocalizedName());
      GameRegistry.registerItem(gun_bolter, gun_bolter.getUnlocalizedName());
      GameRegistry.registerItem(gun_folly, gun_folly.getUnlocalizedName());
      GameRegistry.registerItem(gun_aberrator, gun_aberrator.getUnlocalizedName());
      GameRegistry.registerItem(gun_aberrator_eott, gun_aberrator_eott.getUnlocalizedName());
      GameRegistry.registerItem(gun_double_barrel, gun_double_barrel.getUnlocalizedName());
      GameRegistry.registerItem(gun_double_barrel_sacred_dragon, gun_double_barrel_sacred_dragon.getUnlocalizedName());
      GameRegistry.registerItem(gun_n_i_4_n_i, gun_n_i_4_n_i.getUnlocalizedName());
      GameRegistry.registerItem(gun_fireext, gun_fireext.getUnlocalizedName());
      GameRegistry.registerItem(gun_charge_thrower, gun_charge_thrower.getUnlocalizedName());
      GameRegistry.registerItem(gun_drill, gun_drill.getUnlocalizedName());
      GameRegistry.registerItem(gun_pa_melee, gun_pa_melee.getUnlocalizedName());
      GameRegistry.registerItem(gun_pa_ranged, gun_pa_ranged.getUnlocalizedName());
      GameRegistry.registerItem(ammo_standard, ammo_standard.getUnlocalizedName());
      GameRegistry.registerItem(ammo_secret, ammo_secret.getUnlocalizedName());
      GameRegistry.registerItem(weapon_mod_test, weapon_mod_test.getUnlocalizedName());
      GameRegistry.registerItem(weapon_mod_generic, weapon_mod_generic.getUnlocalizedName());
      GameRegistry.registerItem(weapon_mod_special, weapon_mod_special.getUnlocalizedName());
      GameRegistry.registerItem(weapon_mod_caliber, weapon_mod_caliber.getUnlocalizedName());
      GameRegistry.registerItem(gun_b92_ammo, gun_b92_ammo.getUnlocalizedName());
      GameRegistry.registerItem(ammo_fireext, ammo_fireext.getUnlocalizedName());
      GameRegistry.registerItem(ammo_shell, ammo_shell.getUnlocalizedName());
      GameRegistry.registerItem(ammo_dgk, ammo_dgk.getUnlocalizedName());
      GameRegistry.registerItem(ammo_arty, ammo_arty.getUnlocalizedName());
      GameRegistry.registerItem(ammo_himars, ammo_himars.getUnlocalizedName());
      GameRegistry.registerItem(ammo_container, ammo_container.getUnlocalizedName());
      GameRegistry.registerItem(stick_dynamite, stick_dynamite.getUnlocalizedName());
      GameRegistry.registerItem(stick_dynamite_fishing, stick_dynamite_fishing.getUnlocalizedName());
      GameRegistry.registerItem(stick_tnt, stick_tnt.getUnlocalizedName());
      GameRegistry.registerItem(stick_semtex, stick_semtex.getUnlocalizedName());
      GameRegistry.registerItem(stick_c4, stick_c4.getUnlocalizedName());
      GameRegistry.registerItem(grenade_shell, grenade_shell.getUnlocalizedName());
      GameRegistry.registerItem(grenade_filling, grenade_filling.getUnlocalizedName());
      GameRegistry.registerItem(grenade_fuze, grenade_fuze.getUnlocalizedName());
      GameRegistry.registerItem(grenade_extra, grenade_extra.getUnlocalizedName());
      GameRegistry.registerItem(grenade_universal, grenade_universal.getUnlocalizedName());
      GameRegistry.registerItem(disperser_canister_empty, disperser_canister_empty.getUnlocalizedName());
      GameRegistry.registerItem(disperser_canister, disperser_canister.getUnlocalizedName());
      GameRegistry.registerItem(glyphid_gland_empty, glyphid_gland_empty.getUnlocalizedName());
      GameRegistry.registerItem(glyphid_gland, glyphid_gland.getUnlocalizedName());
      GameRegistry.registerItem(ullapool_caber, ullapool_caber.getUnlocalizedName());
      GameRegistry.registerItem(weaponized_starblaster_cell, weaponized_starblaster_cell.getUnlocalizedName());
      GameRegistry.registerItem(dwarven_pickaxe, dwarven_pickaxe.getUnlocalizedName());
      GameRegistry.registerItem(schrabidium_sword, schrabidium_sword.getUnlocalizedName());
      GameRegistry.registerItem(schrabidium_hammer, schrabidium_hammer.getUnlocalizedName());
      GameRegistry.registerItem(shimmer_sledge, shimmer_sledge.getUnlocalizedName());
      GameRegistry.registerItem(shimmer_axe, shimmer_axe.getUnlocalizedName());
      GameRegistry.registerItem(wood_gavel, wood_gavel.getUnlocalizedName());
      GameRegistry.registerItem(lead_gavel, lead_gavel.getUnlocalizedName());
      GameRegistry.registerItem(diamond_gavel, diamond_gavel.getUnlocalizedName());
      GameRegistry.registerItem(mese_gavel, mese_gavel.getUnlocalizedName());
      GameRegistry.registerItem(schrabidium_pickaxe, schrabidium_pickaxe.getUnlocalizedName());
      GameRegistry.registerItem(schrabidium_axe, schrabidium_axe.getUnlocalizedName());
      GameRegistry.registerItem(schrabidium_shovel, schrabidium_shovel.getUnlocalizedName());
      GameRegistry.registerItem(schrabidium_hoe, schrabidium_hoe.getUnlocalizedName());
      GameRegistry.registerItem(steel_sword, steel_sword.getUnlocalizedName());
      GameRegistry.registerItem(steel_pickaxe, steel_pickaxe.getUnlocalizedName());
      GameRegistry.registerItem(steel_axe, steel_axe.getUnlocalizedName());
      GameRegistry.registerItem(steel_shovel, steel_shovel.getUnlocalizedName());
      GameRegistry.registerItem(steel_hoe, steel_hoe.getUnlocalizedName());
      GameRegistry.registerItem(titanium_sword, titanium_sword.getUnlocalizedName());
      GameRegistry.registerItem(titanium_pickaxe, titanium_pickaxe.getUnlocalizedName());
      GameRegistry.registerItem(titanium_axe, titanium_axe.getUnlocalizedName());
      GameRegistry.registerItem(titanium_shovel, titanium_shovel.getUnlocalizedName());
      GameRegistry.registerItem(titanium_hoe, titanium_hoe.getUnlocalizedName());
      GameRegistry.registerItem(cobalt_sword, cobalt_sword.getUnlocalizedName());
      GameRegistry.registerItem(cobalt_pickaxe, cobalt_pickaxe.getUnlocalizedName());
      GameRegistry.registerItem(cobalt_axe, cobalt_axe.getUnlocalizedName());
      GameRegistry.registerItem(cobalt_shovel, cobalt_shovel.getUnlocalizedName());
      GameRegistry.registerItem(cobalt_hoe, cobalt_hoe.getUnlocalizedName());
      GameRegistry.registerItem(cobalt_decorated_sword, cobalt_decorated_sword.getUnlocalizedName());
      GameRegistry.registerItem(cobalt_decorated_pickaxe, cobalt_decorated_pickaxe.getUnlocalizedName());
      GameRegistry.registerItem(cobalt_decorated_axe, cobalt_decorated_axe.getUnlocalizedName());
      GameRegistry.registerItem(cobalt_decorated_shovel, cobalt_decorated_shovel.getUnlocalizedName());
      GameRegistry.registerItem(cobalt_decorated_hoe, cobalt_decorated_hoe.getUnlocalizedName());
      GameRegistry.registerItem(starmetal_sword, starmetal_sword.getUnlocalizedName());
      GameRegistry.registerItem(starmetal_pickaxe, starmetal_pickaxe.getUnlocalizedName());
      GameRegistry.registerItem(starmetal_axe, starmetal_axe.getUnlocalizedName());
      GameRegistry.registerItem(starmetal_shovel, starmetal_shovel.getUnlocalizedName());
      GameRegistry.registerItem(starmetal_hoe, starmetal_hoe.getUnlocalizedName());
      GameRegistry.registerItem(alloy_sword, alloy_sword.getUnlocalizedName());
      GameRegistry.registerItem(alloy_pickaxe, alloy_pickaxe.getUnlocalizedName());
      GameRegistry.registerItem(alloy_axe, alloy_axe.getUnlocalizedName());
      GameRegistry.registerItem(alloy_shovel, alloy_shovel.getUnlocalizedName());
      GameRegistry.registerItem(alloy_hoe, alloy_hoe.getUnlocalizedName());
      GameRegistry.registerItem(cmb_sword, cmb_sword.getUnlocalizedName());
      GameRegistry.registerItem(cmb_pickaxe, cmb_pickaxe.getUnlocalizedName());
      GameRegistry.registerItem(cmb_axe, cmb_axe.getUnlocalizedName());
      GameRegistry.registerItem(cmb_shovel, cmb_shovel.getUnlocalizedName());
      GameRegistry.registerItem(cmb_hoe, cmb_hoe.getUnlocalizedName());
      GameRegistry.registerItem(desh_sword, desh_sword.getUnlocalizedName());
      GameRegistry.registerItem(desh_pickaxe, desh_pickaxe.getUnlocalizedName());
      GameRegistry.registerItem(desh_axe, desh_axe.getUnlocalizedName());
      GameRegistry.registerItem(desh_shovel, desh_shovel.getUnlocalizedName());
      GameRegistry.registerItem(desh_hoe, desh_hoe.getUnlocalizedName());
      GameRegistry.registerItem(elec_sword, elec_sword.getUnlocalizedName());
      GameRegistry.registerItem(elec_pickaxe, elec_pickaxe.getUnlocalizedName());
      GameRegistry.registerItem(elec_axe, elec_axe.getUnlocalizedName());
      GameRegistry.registerItem(elec_shovel, elec_shovel.getUnlocalizedName());
      GameRegistry.registerItem(dnt_sword, dnt_sword.getUnlocalizedName());
      GameRegistry.registerItem(smashing_hammer, smashing_hammer.getUnlocalizedName());
      GameRegistry.registerItem(centri_stick, centri_stick.getUnlocalizedName());
      GameRegistry.registerItem(bismuth_pickaxe, bismuth_pickaxe.getUnlocalizedName());
      GameRegistry.registerItem(bismuth_axe, bismuth_axe.getUnlocalizedName());
      GameRegistry.registerItem(volcanic_pickaxe, volcanic_pickaxe.getUnlocalizedName());
      GameRegistry.registerItem(volcanic_axe, volcanic_axe.getUnlocalizedName());
      GameRegistry.registerItem(chlorophyte_pickaxe, chlorophyte_pickaxe.getUnlocalizedName());
      GameRegistry.registerItem(chlorophyte_axe, chlorophyte_axe.getUnlocalizedName());
      GameRegistry.registerItem(mese_pickaxe, mese_pickaxe.getUnlocalizedName());
      GameRegistry.registerItem(mese_axe, mese_axe.getUnlocalizedName());
      GameRegistry.registerItem(matchstick, matchstick.getUnlocalizedName());
      GameRegistry.registerItem(balefire_and_steel, balefire_and_steel.getUnlocalizedName());
      GameRegistry.registerItem(crowbar, crowbar.getUnlocalizedName());
      GameRegistry.registerItem(wrench, wrench.getUnlocalizedName());
      GameRegistry.registerItem(wrench_archineer, wrench_archineer.getUnlocalizedName());
      GameRegistry.registerItem(wrench_flipped, wrench_flipped.getUnlocalizedName());
      GameRegistry.registerItem(memespoon, memespoon.getUnlocalizedName());
      GameRegistry.registerItem(pipe_lead, pipe_lead.getUnlocalizedName());
      GameRegistry.registerItem(reer_graar, reer_graar.getUnlocalizedName());
      GameRegistry.registerItem(stopsign, stopsign.getUnlocalizedName());
      GameRegistry.registerItem(sopsign, sopsign.getUnlocalizedName());
      GameRegistry.registerItem(chernobylsign, chernobylsign.getUnlocalizedName());
      GameRegistry.registerItem(meteorite_sword, meteorite_sword.getUnlocalizedName());
      GameRegistry.registerItem(meteorite_sword_seared, meteorite_sword_seared.getUnlocalizedName());
      GameRegistry.registerItem(meteorite_sword_reforged, meteorite_sword_reforged.getUnlocalizedName());
      GameRegistry.registerItem(meteorite_sword_hardened, meteorite_sword_hardened.getUnlocalizedName());
      GameRegistry.registerItem(meteorite_sword_alloyed, meteorite_sword_alloyed.getUnlocalizedName());
      GameRegistry.registerItem(meteorite_sword_machined, meteorite_sword_machined.getUnlocalizedName());
      GameRegistry.registerItem(meteorite_sword_treated, meteorite_sword_treated.getUnlocalizedName());
      GameRegistry.registerItem(meteorite_sword_etched, meteorite_sword_etched.getUnlocalizedName());
      GameRegistry.registerItem(meteorite_sword_bred, meteorite_sword_bred.getUnlocalizedName());
      GameRegistry.registerItem(meteorite_sword_irradiated, meteorite_sword_irradiated.getUnlocalizedName());
      GameRegistry.registerItem(meteorite_sword_fused, meteorite_sword_fused.getUnlocalizedName());
      GameRegistry.registerItem(meteorite_sword_baleful, meteorite_sword_baleful.getUnlocalizedName());
      GameRegistry.registerItem(syringe_empty, syringe_empty.getUnlocalizedName());
      GameRegistry.registerItem(syringe_antidote, syringe_antidote.getUnlocalizedName());
      GameRegistry.registerItem(syringe_poison, syringe_poison.getUnlocalizedName());
      GameRegistry.registerItem(syringe_awesome, syringe_awesome.getUnlocalizedName());
      GameRegistry.registerItem(syringe_metal_empty, syringe_metal_empty.getUnlocalizedName());
      GameRegistry.registerItem(syringe_metal_stimpak, syringe_metal_stimpak.getUnlocalizedName());
      GameRegistry.registerItem(syringe_metal_medx, syringe_metal_medx.getUnlocalizedName());
      GameRegistry.registerItem(syringe_metal_psycho, syringe_metal_psycho.getUnlocalizedName());
      GameRegistry.registerItem(syringe_metal_super, syringe_metal_super.getUnlocalizedName());
      GameRegistry.registerItem(syringe_taint, syringe_taint.getUnlocalizedName());
      GameRegistry.registerItem(syringe_mkunicorn, syringe_mkunicorn.getUnlocalizedName());
      GameRegistry.registerItem(med_bag, med_bag.getUnlocalizedName());
      GameRegistry.registerItem(iv_empty, iv_empty.getUnlocalizedName());
      GameRegistry.registerItem(iv_blood, iv_blood.getUnlocalizedName());
      GameRegistry.registerItem(iv_xp_empty, iv_xp_empty.getUnlocalizedName());
      GameRegistry.registerItem(iv_xp, iv_xp.getUnlocalizedName());
      GameRegistry.registerItem(radaway, radaway.getUnlocalizedName());
      GameRegistry.registerItem(radaway_strong, radaway_strong.getUnlocalizedName());
      GameRegistry.registerItem(radaway_flush, radaway_flush.getUnlocalizedName());
      GameRegistry.registerItem(radx, radx.getUnlocalizedName());
      GameRegistry.registerItem(siox, siox.getUnlocalizedName());
      GameRegistry.registerItem(pill_herbal, pill_herbal.getUnlocalizedName());
      GameRegistry.registerItem(pill_iodine, pill_iodine.getUnlocalizedName());
      GameRegistry.registerItem(xanax, xanax.getUnlocalizedName());
      GameRegistry.registerItem(fmn, fmn.getUnlocalizedName());
      GameRegistry.registerItem(five_htp, five_htp.getUnlocalizedName());
      GameRegistry.registerItem(plan_c, plan_c.getUnlocalizedName());
      GameRegistry.registerItem(pill_red, pill_red.getUnlocalizedName());
      GameRegistry.registerItem(stealth_boy, stealth_boy.getUnlocalizedName());
      GameRegistry.registerItem(gas_mask_filter, gas_mask_filter.getUnlocalizedName());
      GameRegistry.registerItem(gas_mask_filter_mono, gas_mask_filter_mono.getUnlocalizedName());
      GameRegistry.registerItem(gas_mask_filter_combo, gas_mask_filter_combo.getUnlocalizedName());
      GameRegistry.registerItem(gas_mask_filter_rag, gas_mask_filter_rag.getUnlocalizedName());
      GameRegistry.registerItem(gas_mask_filter_piss, gas_mask_filter_piss.getUnlocalizedName());
      GameRegistry.registerItem(jetpack_tank, jetpack_tank.getUnlocalizedName());
      GameRegistry.registerItem(gun_kit_1, gun_kit_1.getUnlocalizedName());
      GameRegistry.registerItem(gun_kit_2, gun_kit_2.getUnlocalizedName());
      GameRegistry.registerItem(bomb_waffle, bomb_waffle.getUnlocalizedName());
      GameRegistry.registerItem(schnitzel_vegan, schnitzel_vegan.getUnlocalizedName());
      GameRegistry.registerItem(cotton_candy, cotton_candy.getUnlocalizedName());
      GameRegistry.registerItem(apple_lead, apple_lead.getUnlocalizedName());
      GameRegistry.registerItem(apple_schrabidium, apple_schrabidium.getUnlocalizedName());
      GameRegistry.registerItem(tem_flakes, tem_flakes.getUnlocalizedName());
      GameRegistry.registerItem(glowing_stew, glowing_stew.getUnlocalizedName());
      GameRegistry.registerItem(balefire_scrambled, balefire_scrambled.getUnlocalizedName());
      GameRegistry.registerItem(balefire_and_ham, balefire_and_ham.getUnlocalizedName());
      GameRegistry.registerItem(lemon, lemon.getUnlocalizedName());
      GameRegistry.registerItem(definitelyfood, definitelyfood.getUnlocalizedName());
      GameRegistry.registerItem(loops, loops.getUnlocalizedName());
      GameRegistry.registerItem(loop_stew, loop_stew.getUnlocalizedName());
      GameRegistry.registerItem(spongebob_macaroni, spongebob_macaroni.getUnlocalizedName());
      GameRegistry.registerItem(fooditem, fooditem.getUnlocalizedName());
      GameRegistry.registerItem(twinkie, twinkie.getUnlocalizedName());
      GameRegistry.registerItem(static_sandwich, static_sandwich.getUnlocalizedName());
      GameRegistry.registerItem(pudding, pudding.getUnlocalizedName());
      GameRegistry.registerItem(pancake, pancake.getUnlocalizedName());
      GameRegistry.registerItem(nugget, nugget.getUnlocalizedName());
      GameRegistry.registerItem(peas, peas.getUnlocalizedName());
      GameRegistry.registerItem(marshmallow, marshmallow.getUnlocalizedName());
      GameRegistry.registerItem(cheese, cheese.getUnlocalizedName());
      GameRegistry.registerItem(quesadilla, quesadilla.getUnlocalizedName());
      GameRegistry.registerItem(glyphid_meat, glyphid_meat.getUnlocalizedName());
      GameRegistry.registerItem(glyphid_meat_grilled, glyphid_meat_grilled.getUnlocalizedName());
      GameRegistry.registerItem(egg_glyphid, egg_glyphid.getUnlocalizedName());
      GameRegistry.registerItem(med_ipecac, med_ipecac.getUnlocalizedName());
      GameRegistry.registerItem(med_ptsd, med_ptsd.getUnlocalizedName());
      GameRegistry.registerItem(canteen_vodka, canteen_vodka.getUnlocalizedName());
      GameRegistry.registerItem(mucho_mango, mucho_mango.getUnlocalizedName());
      GameRegistry.registerItem(chocolate, chocolate.getUnlocalizedName());
      GameRegistry.registerItem(can_empty, can_empty.getUnlocalizedName());
      GameRegistry.registerItem(can_smart, can_smart.getUnlocalizedName());
      GameRegistry.registerItem(can_creature, can_creature.getUnlocalizedName());
      GameRegistry.registerItem(can_redbomb, can_redbomb.getUnlocalizedName());
      GameRegistry.registerItem(can_mrsugar, can_mrsugar.getUnlocalizedName());
      GameRegistry.registerItem(can_overcharge, can_overcharge.getUnlocalizedName());
      GameRegistry.registerItem(can_luna, can_luna.getUnlocalizedName());
      GameRegistry.registerItem(can_bepis, can_bepis.getUnlocalizedName());
      GameRegistry.registerItem(can_breen, can_breen.getUnlocalizedName());
      GameRegistry.registerItem(can_mug, can_mug.getUnlocalizedName());
      GameRegistry.registerItem(coffee, coffee.getUnlocalizedName());
      GameRegistry.registerItem(coffee_radium, coffee_radium.getUnlocalizedName());
      GameRegistry.registerItem(bottle_empty, bottle_empty.getUnlocalizedName());
      GameRegistry.registerItem(bottle_nuka, bottle_nuka.getUnlocalizedName());
      GameRegistry.registerItem(bottle_cherry, bottle_cherry.getUnlocalizedName());
      GameRegistry.registerItem(bottle_quantum, bottle_quantum.getUnlocalizedName());
      GameRegistry.registerItem(bottle_sparkle, bottle_sparkle.getUnlocalizedName());
      GameRegistry.registerItem(bottle_rad, bottle_rad.getUnlocalizedName());
      GameRegistry.registerItem(bottle2_empty, bottle2_empty.getUnlocalizedName());
      GameRegistry.registerItem(bottle2_korl, bottle2_korl.getUnlocalizedName());
      GameRegistry.registerItem(bottle2_fritz, bottle2_fritz.getUnlocalizedName());
      GameRegistry.registerItem(bottle_opener, bottle_opener.getUnlocalizedName());
      GameRegistry.registerItem(flask_infusion, flask_infusion.getUnlocalizedName());
      GameRegistry.registerItem(canned_conserve, canned_conserve.getUnlocalizedName());
      GameRegistry.registerItem(cap_nuka, cap_nuka.getUnlocalizedName());
      GameRegistry.registerItem(cap_quantum, cap_quantum.getUnlocalizedName());
      GameRegistry.registerItem(cap_sparkle, cap_sparkle.getUnlocalizedName());
      GameRegistry.registerItem(cap_rad, cap_rad.getUnlocalizedName());
      GameRegistry.registerItem(cap_korl, cap_korl.getUnlocalizedName());
      GameRegistry.registerItem(cap_fritz, cap_fritz.getUnlocalizedName());
      GameRegistry.registerItem(ring_pull, ring_pull.getUnlocalizedName());
      GameRegistry.registerItem(can_key, can_key.getUnlocalizedName());
      GameRegistry.registerItem(coin_creeper, coin_creeper.getUnlocalizedName());
      GameRegistry.registerItem(coin_radiation, coin_radiation.getUnlocalizedName());
      GameRegistry.registerItem(coin_maskman, coin_maskman.getUnlocalizedName());
      GameRegistry.registerItem(coin_worm, coin_worm.getUnlocalizedName());
      GameRegistry.registerItem(coin_ufo, coin_ufo.getUnlocalizedName());
      GameRegistry.registerItem(coin_token, coin_token.getUnlocalizedName());
      GameRegistry.registerItem(medal_liquidator, medal_liquidator.getUnlocalizedName());
      GameRegistry.registerItem(bottled_cloud, bottled_cloud.getUnlocalizedName());
      GameRegistry.registerItem(protection_charm, protection_charm.getUnlocalizedName());
      GameRegistry.registerItem(meteor_charm, meteor_charm.getUnlocalizedName());
      GameRegistry.registerItem(neutrino_lens, neutrino_lens.getUnlocalizedName());
      GameRegistry.registerItem(gas_tester, gas_tester.getUnlocalizedName());
      GameRegistry.registerItem(defuser_gold, defuser_gold.getUnlocalizedName());
      GameRegistry.registerItem(ballistic_gauntlet, ballistic_gauntlet.getUnlocalizedName());
      GameRegistry.registerItem(night_vision, night_vision.getUnlocalizedName());
      GameRegistry.registerItem(card_aos, card_aos.getUnlocalizedName());
      GameRegistry.registerItem(card_qos, card_qos.getUnlocalizedName());
      GameRegistry.registerItem(australium_iii, australium_iii.getUnlocalizedName());
      GameRegistry.registerItem(armor_battery, armor_battery.getUnlocalizedName());
      GameRegistry.registerItem(armor_battery_mk2, armor_battery_mk2.getUnlocalizedName());
      GameRegistry.registerItem(armor_battery_mk3, armor_battery_mk3.getUnlocalizedName());
      GameRegistry.registerItem(chocolate_milk, chocolate_milk.getUnlocalizedName());
      GameRegistry.registerItem(cbt_device, cbt_device.getUnlocalizedName());
      GameRegistry.registerItem(cigarette, cigarette.getUnlocalizedName());
      GameRegistry.registerItem(crackpipe, crackpipe.getUnlocalizedName());
      GameRegistry.registerItem(bdcl, bdcl.getUnlocalizedName());
      GameRegistry.registerItem(attachment_mask, attachment_mask.getUnlocalizedName());
      GameRegistry.registerItem(attachment_mask_mono, attachment_mask_mono.getUnlocalizedName());
      GameRegistry.registerItem(back_tesla, back_tesla.getUnlocalizedName());
      GameRegistry.registerItem(servo_set, servo_set.getUnlocalizedName());
      GameRegistry.registerItem(servo_set_desh, servo_set_desh.getUnlocalizedName());
      GameRegistry.registerItem(pads_rubber, pads_rubber.getUnlocalizedName());
      GameRegistry.registerItem(pads_slime, pads_slime.getUnlocalizedName());
      GameRegistry.registerItem(pads_static, pads_static.getUnlocalizedName());
      GameRegistry.registerItem(cladding_paint, cladding_paint.getUnlocalizedName());
      GameRegistry.registerItem(cladding_rubber, cladding_rubber.getUnlocalizedName());
      GameRegistry.registerItem(cladding_lead, cladding_lead.getUnlocalizedName());
      GameRegistry.registerItem(cladding_desh, cladding_desh.getUnlocalizedName());
      GameRegistry.registerItem(cladding_ghiorsium, cladding_ghiorsium.getUnlocalizedName());
      GameRegistry.registerItem(cladding_iron, cladding_iron.getUnlocalizedName());
      GameRegistry.registerItem(cladding_obsidian, cladding_obsidian.getUnlocalizedName());
      GameRegistry.registerItem(insert_kevlar, insert_kevlar.getUnlocalizedName());
      GameRegistry.registerItem(insert_sapi, insert_sapi.getUnlocalizedName());
      GameRegistry.registerItem(insert_esapi, insert_esapi.getUnlocalizedName());
      GameRegistry.registerItem(insert_xsapi, insert_xsapi.getUnlocalizedName());
      GameRegistry.registerItem(insert_steel, insert_steel.getUnlocalizedName());
      GameRegistry.registerItem(insert_du, insert_du.getUnlocalizedName());
      GameRegistry.registerItem(insert_polonium, insert_polonium.getUnlocalizedName());
      GameRegistry.registerItem(insert_ghiorsium, insert_ghiorsium.getUnlocalizedName());
      GameRegistry.registerItem(insert_era, insert_era.getUnlocalizedName());
      GameRegistry.registerItem(insert_yharonite, insert_yharonite.getUnlocalizedName());
      GameRegistry.registerItem(insert_doxium, insert_doxium.getUnlocalizedName());
      GameRegistry.registerItem(armor_polish, armor_polish.getUnlocalizedName());
      GameRegistry.registerItem(bandaid, bandaid.getUnlocalizedName());
      GameRegistry.registerItem(serum, serum.getUnlocalizedName());
      GameRegistry.registerItem(quartz_plutonium, quartz_plutonium.getUnlocalizedName());
      GameRegistry.registerItem(morning_glory, morning_glory.getUnlocalizedName());
      GameRegistry.registerItem(lodestone, lodestone.getUnlocalizedName());
      GameRegistry.registerItem(horseshoe_magnet, horseshoe_magnet.getUnlocalizedName());
      GameRegistry.registerItem(industrial_magnet, industrial_magnet.getUnlocalizedName());
      GameRegistry.registerItem(bathwater, bathwater.getUnlocalizedName());
      GameRegistry.registerItem(bathwater_mk2, bathwater_mk2.getUnlocalizedName());
      GameRegistry.registerItem(spider_milk, spider_milk.getUnlocalizedName());
      GameRegistry.registerItem(ink, ink.getUnlocalizedName());
      GameRegistry.registerItem(heart_piece, heart_piece.getUnlocalizedName());
      GameRegistry.registerItem(heart_container, heart_container.getUnlocalizedName());
      GameRegistry.registerItem(heart_booster, heart_booster.getUnlocalizedName());
      GameRegistry.registerItem(heart_fab, heart_fab.getUnlocalizedName());
      GameRegistry.registerItem(black_diamond, black_diamond.getUnlocalizedName());
      GameRegistry.registerItem(wd40, wd40.getUnlocalizedName());
      GameRegistry.registerItem(scrumpy, scrumpy.getUnlocalizedName());
      GameRegistry.registerItem(wild_p, wild_p.getUnlocalizedName());
      GameRegistry.registerItem(shackles, shackles.getUnlocalizedName());
      GameRegistry.registerItem(injector_5htp, injector_5htp.getUnlocalizedName());
      GameRegistry.registerItem(injector_knife, injector_knife.getUnlocalizedName());
      GameRegistry.registerItem(boat_rubber, boat_rubber.getUnlocalizedName());
      GameRegistry.registerItem(cart, cart.getUnlocalizedName());
      GameRegistry.registerItem(train, train.getUnlocalizedName());
      GameRegistry.registerItem(drone, drone.getUnlocalizedName());
      GameRegistry.registerItem(early_explosive_lenses, early_explosive_lenses.getUnlocalizedName());
      GameRegistry.registerItem(explosive_lenses, explosive_lenses.getUnlocalizedName());
      GameRegistry.registerItem(gadget_wireing, gadget_wireing.getUnlocalizedName());
      GameRegistry.registerItem(gadget_core, gadget_core.getUnlocalizedName());
      GameRegistry.registerItem(boy_shielding, boy_shielding.getUnlocalizedName());
      GameRegistry.registerItem(boy_target, boy_target.getUnlocalizedName());
      GameRegistry.registerItem(boy_bullet, boy_bullet.getUnlocalizedName());
      GameRegistry.registerItem(boy_propellant, boy_propellant.getUnlocalizedName());
      GameRegistry.registerItem(boy_igniter, boy_igniter.getUnlocalizedName());
      GameRegistry.registerItem(man_igniter, man_igniter.getUnlocalizedName());
      GameRegistry.registerItem(man_core, man_core.getUnlocalizedName());
      GameRegistry.registerItem(mike_core, mike_core.getUnlocalizedName());
      GameRegistry.registerItem(mike_deut, mike_deut.getUnlocalizedName());
      GameRegistry.registerItem(mike_cooling_unit, mike_cooling_unit.getUnlocalizedName());
      GameRegistry.registerItem(tsar_core, tsar_core.getUnlocalizedName());
      GameRegistry.registerItem(fleija_igniter, fleija_igniter.getUnlocalizedName());
      GameRegistry.registerItem(fleija_propellant, fleija_propellant.getUnlocalizedName());
      GameRegistry.registerItem(fleija_core, fleija_core.getUnlocalizedName());
      GameRegistry.registerItem(solinium_igniter, solinium_igniter.getUnlocalizedName());
      GameRegistry.registerItem(solinium_propellant, solinium_propellant.getUnlocalizedName());
      GameRegistry.registerItem(solinium_core, solinium_core.getUnlocalizedName());
      GameRegistry.registerItem(n2_charge, n2_charge.getUnlocalizedName());
      GameRegistry.registerItem(egg_balefire_shard, egg_balefire_shard.getUnlocalizedName());
      GameRegistry.registerItem(egg_balefire, egg_balefire.getUnlocalizedName());
      GameRegistry.registerItem(goggles, goggles.getUnlocalizedName());
      GameRegistry.registerItem(ashglasses, ashglasses.getUnlocalizedName());
      GameRegistry.registerItem(gas_mask, gas_mask.getUnlocalizedName());
      GameRegistry.registerItem(gas_mask_m65, gas_mask_m65.getUnlocalizedName());
      GameRegistry.registerItem(gas_mask_mono, gas_mask_mono.getUnlocalizedName());
      GameRegistry.registerItem(gas_mask_olde, gas_mask_olde.getUnlocalizedName());
      GameRegistry.registerItem(mask_rag, mask_rag.getUnlocalizedName());
      GameRegistry.registerItem(mask_piss, mask_piss.getUnlocalizedName());
      GameRegistry.registerItem(hat, hat.getUnlocalizedName());
      GameRegistry.registerItem(beta, beta.getUnlocalizedName());
      GameRegistry.registerItem(no9, no9.getUnlocalizedName());
      GameRegistry.registerItem(steel_helmet, steel_helmet.getUnlocalizedName());
      GameRegistry.registerItem(steel_plate, steel_plate.getUnlocalizedName());
      GameRegistry.registerItem(steel_legs, steel_legs.getUnlocalizedName());
      GameRegistry.registerItem(steel_boots, steel_boots.getUnlocalizedName());
      GameRegistry.registerItem(titanium_helmet, titanium_helmet.getUnlocalizedName());
      GameRegistry.registerItem(titanium_plate, titanium_plate.getUnlocalizedName());
      GameRegistry.registerItem(titanium_legs, titanium_legs.getUnlocalizedName());
      GameRegistry.registerItem(titanium_boots, titanium_boots.getUnlocalizedName());
      GameRegistry.registerItem(alloy_helmet, alloy_helmet.getUnlocalizedName());
      GameRegistry.registerItem(alloy_plate, alloy_plate.getUnlocalizedName());
      GameRegistry.registerItem(alloy_legs, alloy_legs.getUnlocalizedName());
      GameRegistry.registerItem(alloy_boots, alloy_boots.getUnlocalizedName());
      GameRegistry.registerItem(custom_tnt, custom_tnt.getUnlocalizedName());
      GameRegistry.registerItem(custom_nuke, custom_nuke.getUnlocalizedName());
      GameRegistry.registerItem(custom_hydro, custom_hydro.getUnlocalizedName());
      GameRegistry.registerItem(custom_amat, custom_amat.getUnlocalizedName());
      GameRegistry.registerItem(custom_dirty, custom_dirty.getUnlocalizedName());
      GameRegistry.registerItem(custom_schrab, custom_schrab.getUnlocalizedName());
      GameRegistry.registerItem(custom_fall, custom_fall.getUnlocalizedName());
      GameRegistry.registerItem(steamsuit_helmet, steamsuit_helmet.getUnlocalizedName());
      GameRegistry.registerItem(steamsuit_plate, steamsuit_plate.getUnlocalizedName());
      GameRegistry.registerItem(steamsuit_legs, steamsuit_legs.getUnlocalizedName());
      GameRegistry.registerItem(steamsuit_boots, steamsuit_boots.getUnlocalizedName());
      GameRegistry.registerItem(dieselsuit_helmet, dieselsuit_helmet.getUnlocalizedName());
      GameRegistry.registerItem(dieselsuit_plate, dieselsuit_plate.getUnlocalizedName());
      GameRegistry.registerItem(dieselsuit_legs, dieselsuit_legs.getUnlocalizedName());
      GameRegistry.registerItem(dieselsuit_boots, dieselsuit_boots.getUnlocalizedName());
      GameRegistry.registerItem(t51_helmet, t51_helmet.getUnlocalizedName());
      GameRegistry.registerItem(t51_plate, t51_plate.getUnlocalizedName());
      GameRegistry.registerItem(t51_legs, t51_legs.getUnlocalizedName());
      GameRegistry.registerItem(t51_boots, t51_boots.getUnlocalizedName());
      GameRegistry.registerItem(ajr_helmet, ajr_helmet.getUnlocalizedName());
      GameRegistry.registerItem(ajr_plate, ajr_plate.getUnlocalizedName());
      GameRegistry.registerItem(ajr_legs, ajr_legs.getUnlocalizedName());
      GameRegistry.registerItem(ajr_boots, ajr_boots.getUnlocalizedName());
      GameRegistry.registerItem(ajro_helmet, ajro_helmet.getUnlocalizedName());
      GameRegistry.registerItem(ajro_plate, ajro_plate.getUnlocalizedName());
      GameRegistry.registerItem(ajro_legs, ajro_legs.getUnlocalizedName());
      GameRegistry.registerItem(ajro_boots, ajro_boots.getUnlocalizedName());
      GameRegistry.registerItem(rpa_helmet, rpa_helmet.getUnlocalizedName());
      GameRegistry.registerItem(rpa_plate, rpa_plate.getUnlocalizedName());
      GameRegistry.registerItem(rpa_legs, rpa_legs.getUnlocalizedName());
      GameRegistry.registerItem(rpa_boots, rpa_boots.getUnlocalizedName());
      GameRegistry.registerItem(ncrpa_helmet, ncrpa_helmet.getUnlocalizedName());
      GameRegistry.registerItem(ncrpa_plate, ncrpa_plate.getUnlocalizedName());
      GameRegistry.registerItem(ncrpa_legs, ncrpa_legs.getUnlocalizedName());
      GameRegistry.registerItem(ncrpa_boots, ncrpa_boots.getUnlocalizedName());
      GameRegistry.registerItem(bj_helmet, bj_helmet.getUnlocalizedName());
      GameRegistry.registerItem(bj_plate, bj_plate.getUnlocalizedName());
      GameRegistry.registerItem(bj_plate_jetpack, bj_plate_jetpack.getUnlocalizedName());
      GameRegistry.registerItem(bj_legs, bj_legs.getUnlocalizedName());
      GameRegistry.registerItem(bj_boots, bj_boots.getUnlocalizedName());
      GameRegistry.registerItem(envsuit_helmet, envsuit_helmet.getUnlocalizedName());
      GameRegistry.registerItem(envsuit_plate, envsuit_plate.getUnlocalizedName());
      GameRegistry.registerItem(envsuit_legs, envsuit_legs.getUnlocalizedName());
      GameRegistry.registerItem(envsuit_boots, envsuit_boots.getUnlocalizedName());
      GameRegistry.registerItem(hev_helmet, hev_helmet.getUnlocalizedName());
      GameRegistry.registerItem(hev_plate, hev_plate.getUnlocalizedName());
      GameRegistry.registerItem(hev_legs, hev_legs.getUnlocalizedName());
      GameRegistry.registerItem(hev_boots, hev_boots.getUnlocalizedName());
      GameRegistry.registerItem(fau_helmet, fau_helmet.getUnlocalizedName());
      GameRegistry.registerItem(fau_plate, fau_plate.getUnlocalizedName());
      GameRegistry.registerItem(fau_legs, fau_legs.getUnlocalizedName());
      GameRegistry.registerItem(fau_boots, fau_boots.getUnlocalizedName());
      GameRegistry.registerItem(dns_helmet, dns_helmet.getUnlocalizedName());
      GameRegistry.registerItem(dns_plate, dns_plate.getUnlocalizedName());
      GameRegistry.registerItem(dns_legs, dns_legs.getUnlocalizedName());
      GameRegistry.registerItem(dns_boots, dns_boots.getUnlocalizedName());
      GameRegistry.registerItem(taurun_helmet, taurun_helmet.getUnlocalizedName());
      GameRegistry.registerItem(taurun_plate, taurun_plate.getUnlocalizedName());
      GameRegistry.registerItem(taurun_legs, taurun_legs.getUnlocalizedName());
      GameRegistry.registerItem(taurun_boots, taurun_boots.getUnlocalizedName());
      GameRegistry.registerItem(trenchmaster_helmet, trenchmaster_helmet.getUnlocalizedName());
      GameRegistry.registerItem(trenchmaster_plate, trenchmaster_plate.getUnlocalizedName());
      GameRegistry.registerItem(trenchmaster_legs, trenchmaster_legs.getUnlocalizedName());
      GameRegistry.registerItem(trenchmaster_boots, trenchmaster_boots.getUnlocalizedName());
      GameRegistry.registerItem(chainsaw, chainsaw.getUnlocalizedName());
      GameRegistry.registerItem(igniter, igniter.getUnlocalizedName());
      GameRegistry.registerItem(detonator, detonator.getUnlocalizedName());
      GameRegistry.registerItem(detonator_multi, detonator_multi.getUnlocalizedName());
      GameRegistry.registerItem(detonator_laser, detonator_laser.getUnlocalizedName());
      GameRegistry.registerItem(detonator_deadman, detonator_deadman.getUnlocalizedName());
      GameRegistry.registerItem(detonator_de, detonator_de.getUnlocalizedName());
      GameRegistry.registerItem(bomb_caller, bomb_caller.getUnlocalizedName());
      GameRegistry.registerItem(meteor_remote, meteor_remote.getUnlocalizedName());
      GameRegistry.registerItem(anchor_remote, anchor_remote.getUnlocalizedName());
      GameRegistry.registerItem(defuser, defuser.getUnlocalizedName());
      GameRegistry.registerItem(reacher, reacher.getUnlocalizedName());
      GameRegistry.registerItem(bismuth_tool, bismuth_tool.getUnlocalizedName());
      GameRegistry.registerItem(meltdown_tool, meltdown_tool.getUnlocalizedName());
      GameRegistry.registerItem(hazmat_helmet, hazmat_helmet.getUnlocalizedName());
      GameRegistry.registerItem(hazmat_plate, hazmat_plate.getUnlocalizedName());
      GameRegistry.registerItem(hazmat_legs, hazmat_legs.getUnlocalizedName());
      GameRegistry.registerItem(hazmat_boots, hazmat_boots.getUnlocalizedName());
      GameRegistry.registerItem(hazmat_helmet_red, hazmat_helmet_red.getUnlocalizedName());
      GameRegistry.registerItem(hazmat_plate_red, hazmat_plate_red.getUnlocalizedName());
      GameRegistry.registerItem(hazmat_legs_red, hazmat_legs_red.getUnlocalizedName());
      GameRegistry.registerItem(hazmat_boots_red, hazmat_boots_red.getUnlocalizedName());
      GameRegistry.registerItem(hazmat_helmet_grey, hazmat_helmet_grey.getUnlocalizedName());
      GameRegistry.registerItem(hazmat_plate_grey, hazmat_plate_grey.getUnlocalizedName());
      GameRegistry.registerItem(hazmat_legs_grey, hazmat_legs_grey.getUnlocalizedName());
      GameRegistry.registerItem(hazmat_boots_grey, hazmat_boots_grey.getUnlocalizedName());
      GameRegistry.registerItem(hazmat_paa_helmet, hazmat_paa_helmet.getUnlocalizedName());
      GameRegistry.registerItem(hazmat_paa_plate, hazmat_paa_plate.getUnlocalizedName());
      GameRegistry.registerItem(hazmat_paa_legs, hazmat_paa_legs.getUnlocalizedName());
      GameRegistry.registerItem(hazmat_paa_boots, hazmat_paa_boots.getUnlocalizedName());
      GameRegistry.registerItem(liquidator_helmet, liquidator_helmet.getUnlocalizedName());
      GameRegistry.registerItem(liquidator_plate, liquidator_plate.getUnlocalizedName());
      GameRegistry.registerItem(liquidator_legs, liquidator_legs.getUnlocalizedName());
      GameRegistry.registerItem(liquidator_boots, liquidator_boots.getUnlocalizedName());
      GameRegistry.registerItem(cmb_helmet, cmb_helmet.getUnlocalizedName());
      GameRegistry.registerItem(cmb_plate, cmb_plate.getUnlocalizedName());
      GameRegistry.registerItem(cmb_legs, cmb_legs.getUnlocalizedName());
      GameRegistry.registerItem(cmb_boots, cmb_boots.getUnlocalizedName());
      GameRegistry.registerItem(paa_plate, paa_plate.getUnlocalizedName());
      GameRegistry.registerItem(paa_legs, paa_legs.getUnlocalizedName());
      GameRegistry.registerItem(paa_boots, paa_boots.getUnlocalizedName());
      GameRegistry.registerItem(asbestos_helmet, asbestos_helmet.getUnlocalizedName());
      GameRegistry.registerItem(asbestos_plate, asbestos_plate.getUnlocalizedName());
      GameRegistry.registerItem(asbestos_legs, asbestos_legs.getUnlocalizedName());
      GameRegistry.registerItem(asbestos_boots, asbestos_boots.getUnlocalizedName());
      GameRegistry.registerItem(security_helmet, security_helmet.getUnlocalizedName());
      GameRegistry.registerItem(security_plate, security_plate.getUnlocalizedName());
      GameRegistry.registerItem(security_legs, security_legs.getUnlocalizedName());
      GameRegistry.registerItem(security_boots, security_boots.getUnlocalizedName());
      GameRegistry.registerItem(cobalt_helmet, cobalt_helmet.getUnlocalizedName());
      GameRegistry.registerItem(cobalt_plate, cobalt_plate.getUnlocalizedName());
      GameRegistry.registerItem(cobalt_legs, cobalt_legs.getUnlocalizedName());
      GameRegistry.registerItem(cobalt_boots, cobalt_boots.getUnlocalizedName());
      GameRegistry.registerItem(starmetal_helmet, starmetal_helmet.getUnlocalizedName());
      GameRegistry.registerItem(starmetal_plate, starmetal_plate.getUnlocalizedName());
      GameRegistry.registerItem(starmetal_legs, starmetal_legs.getUnlocalizedName());
      GameRegistry.registerItem(starmetal_boots, starmetal_boots.getUnlocalizedName());
      GameRegistry.registerItem(zirconium_legs, zirconium_legs.getUnlocalizedName());
      GameRegistry.registerItem(dnt_helmet, dnt_helmet.getUnlocalizedName());
      GameRegistry.registerItem(dnt_plate, dnt_plate.getUnlocalizedName());
      GameRegistry.registerItem(dnt_legs, dnt_legs.getUnlocalizedName());
      GameRegistry.registerItem(dnt_boots, dnt_boots.getUnlocalizedName());
      GameRegistry.registerItem(schrabidium_helmet, schrabidium_helmet.getUnlocalizedName());
      GameRegistry.registerItem(schrabidium_plate, schrabidium_plate.getUnlocalizedName());
      GameRegistry.registerItem(schrabidium_legs, schrabidium_legs.getUnlocalizedName());
      GameRegistry.registerItem(schrabidium_boots, schrabidium_boots.getUnlocalizedName());
      GameRegistry.registerItem(bismuth_helmet, bismuth_helmet.getUnlocalizedName());
      GameRegistry.registerItem(bismuth_plate, bismuth_plate.getUnlocalizedName());
      GameRegistry.registerItem(bismuth_legs, bismuth_legs.getUnlocalizedName());
      GameRegistry.registerItem(bismuth_boots, bismuth_boots.getUnlocalizedName());
      GameRegistry.registerItem(euphemium_helmet, euphemium_helmet.getUnlocalizedName());
      GameRegistry.registerItem(euphemium_plate, euphemium_plate.getUnlocalizedName());
      GameRegistry.registerItem(euphemium_legs, euphemium_legs.getUnlocalizedName());
      GameRegistry.registerItem(euphemium_boots, euphemium_boots.getUnlocalizedName());
      GameRegistry.registerItem(robes_helmet, robes_helmet.getUnlocalizedName());
      GameRegistry.registerItem(robes_plate, robes_plate.getUnlocalizedName());
      GameRegistry.registerItem(robes_legs, robes_legs.getUnlocalizedName());
      GameRegistry.registerItem(robes_boots, robes_boots.getUnlocalizedName());
      GameRegistry.registerItem(apple_euphemium, apple_euphemium.getUnlocalizedName());
      GameRegistry.registerItem(watch, watch.getUnlocalizedName());
      GameRegistry.registerItem(mask_of_infamy, mask_of_infamy.getUnlocalizedName());
      GameRegistry.registerItem(jackt, jackt.getUnlocalizedName());
      GameRegistry.registerItem(jackt2, jackt2.getUnlocalizedName());
      GameRegistry.registerItem(jetpack_fly, jetpack_fly.getUnlocalizedName());
      GameRegistry.registerItem(jetpack_break, jetpack_break.getUnlocalizedName());
      GameRegistry.registerItem(jetpack_vector, jetpack_vector.getUnlocalizedName());
      GameRegistry.registerItem(jetpack_boost, jetpack_boost.getUnlocalizedName());
      GameRegistry.registerItem(wings_limp, wings_limp.getUnlocalizedName());
      GameRegistry.registerItem(wings_murk, wings_murk.getUnlocalizedName());
      GameRegistry.registerItem(crystal_horn, crystal_horn.getUnlocalizedName());
      GameRegistry.registerItem(crystal_charred, crystal_charred.getUnlocalizedName());
      GameRegistry.registerItem(rebar_placer, rebar_placer.getUnlocalizedName());
      GameRegistry.registerItem(wand, wand.getUnlocalizedName());
      GameRegistry.registerItem(wand_s, wand_s.getUnlocalizedName());
      GameRegistry.registerItem(wand_d, wand_d.getUnlocalizedName());
      GameRegistry.registerItem(structure_single, structure_single.getUnlocalizedName());
      GameRegistry.registerItem(structure_solid, structure_solid.getUnlocalizedName());
      GameRegistry.registerItem(structure_pattern, structure_pattern.getUnlocalizedName());
      GameRegistry.registerItem(structure_randomized, structure_randomized.getUnlocalizedName());
      GameRegistry.registerItem(structure_randomly, structure_randomly.getUnlocalizedName());
      GameRegistry.registerItem(structure_custommachine, structure_custommachine.getUnlocalizedName());
      GameRegistry.registerItem(rod_of_discord, rod_of_discord.getUnlocalizedName());
      GameRegistry.registerItem(polaroid, polaroid.getUnlocalizedName());
      GameRegistry.registerItem(glitch, glitch.getUnlocalizedName());
      GameRegistry.registerItem(book_secret, book_secret.getUnlocalizedName());
      GameRegistry.registerItem(book_of_, book_of_.getUnlocalizedName());
      GameRegistry.registerItem(page_of_, page_of_.getUnlocalizedName());
      GameRegistry.registerItem(book_lemegeton, book_lemegeton.getUnlocalizedName());
      GameRegistry.registerItem(burnt_bark, burnt_bark.getUnlocalizedName());
      GameRegistry.registerItem(nuke_starter_kit, nuke_starter_kit.getUnlocalizedName());
      GameRegistry.registerItem(nuke_advanced_kit, nuke_advanced_kit.getUnlocalizedName());
      GameRegistry.registerItem(nuke_commercially_kit, nuke_commercially_kit.getUnlocalizedName());
      GameRegistry.registerItem(nuke_electric_kit, nuke_electric_kit.getUnlocalizedName());
      GameRegistry.registerItem(gadget_kit, gadget_kit.getUnlocalizedName());
      GameRegistry.registerItem(boy_kit, boy_kit.getUnlocalizedName());
      GameRegistry.registerItem(man_kit, man_kit.getUnlocalizedName());
      GameRegistry.registerItem(mike_kit, mike_kit.getUnlocalizedName());
      GameRegistry.registerItem(tsar_kit, tsar_kit.getUnlocalizedName());
      GameRegistry.registerItem(prototype_kit, prototype_kit.getUnlocalizedName());
      GameRegistry.registerItem(fleija_kit, fleija_kit.getUnlocalizedName());
      GameRegistry.registerItem(solinium_kit, solinium_kit.getUnlocalizedName());
      GameRegistry.registerItem(multi_kit, multi_kit.getUnlocalizedName());
      GameRegistry.registerItem(custom_kit, custom_kit.getUnlocalizedName());
      GameRegistry.registerItem(missile_kit, missile_kit.getUnlocalizedName());
      GameRegistry.registerItem(hazmat_kit, hazmat_kit.getUnlocalizedName());
      GameRegistry.registerItem(hazmat_red_kit, hazmat_red_kit.getUnlocalizedName());
      GameRegistry.registerItem(hazmat_grey_kit, hazmat_grey_kit.getUnlocalizedName());
      GameRegistry.registerItem(kit_custom, kit_custom.getUnlocalizedName());
      GameRegistry.registerItem(euphemium_kit, euphemium_kit.getUnlocalizedName());
      GameRegistry.registerItem(toolbox, toolbox.getUnlocalizedName());
      GameRegistry.registerItem(loot_10, loot_10.getUnlocalizedName());
      GameRegistry.registerItem(loot_15, loot_15.getUnlocalizedName());
      GameRegistry.registerItem(loot_misc, loot_misc.getUnlocalizedName());
      GameRegistry.registerItem(bucket_mud, bucket_mud.getUnlocalizedName());
      GameRegistry.registerItem(bucket_acid, bucket_acid.getUnlocalizedName());
      GameRegistry.registerItem(bucket_toxic, bucket_toxic.getUnlocalizedName());
      GameRegistry.registerItem(bucket_schrabidic_acid, bucket_schrabidic_acid.getUnlocalizedName());
      GameRegistry.registerItem(bucket_sulfuric_acid, bucket_sulfuric_acid.getUnlocalizedName());
      GameRegistry.registerItem(door_metal, door_metal.getUnlocalizedName());
      GameRegistry.registerItem(door_office, door_office.getUnlocalizedName());
      GameRegistry.registerItem(door_bunker, door_bunker.getUnlocalizedName());
      GameRegistry.registerItem(door_red, door_red.getUnlocalizedName());
      GameRegistry.registerItem(record_lc, record_lc.getUnlocalizedName());
      GameRegistry.registerItem(record_ss, record_ss.getUnlocalizedName());
      GameRegistry.registerItem(record_vc, record_vc.getUnlocalizedName());
      GameRegistry.registerItem(record_glass, record_glass.getUnlocalizedName());
      GameRegistry.registerItem(book_guide, book_guide.getUnlocalizedName());
      GameRegistry.registerItem(book_lore, book_lore.getUnlocalizedName());
      GameRegistry.registerItem(holotape_image, holotape_image.getUnlocalizedName());
      GameRegistry.registerItem(holotape_damaged, holotape_damaged.getUnlocalizedName());
      GameRegistry.registerItem(clay_tablet, clay_tablet.getUnlocalizedName());
      GameRegistry.registerItem(chlorine1, chlorine1.getUnlocalizedName());
      GameRegistry.registerItem(chlorine2, chlorine2.getUnlocalizedName());
      GameRegistry.registerItem(chlorine3, chlorine3.getUnlocalizedName());
      GameRegistry.registerItem(chlorine4, chlorine4.getUnlocalizedName());
      GameRegistry.registerItem(chlorine5, chlorine5.getUnlocalizedName());
      GameRegistry.registerItem(chlorine6, chlorine6.getUnlocalizedName());
      GameRegistry.registerItem(chlorine7, chlorine7.getUnlocalizedName());
      GameRegistry.registerItem(chlorine8, chlorine8.getUnlocalizedName());
      GameRegistry.registerItem(pc1, pc1.getUnlocalizedName());
      GameRegistry.registerItem(pc2, pc2.getUnlocalizedName());
      GameRegistry.registerItem(pc3, pc3.getUnlocalizedName());
      GameRegistry.registerItem(pc4, pc4.getUnlocalizedName());
      GameRegistry.registerItem(pc5, pc5.getUnlocalizedName());
      GameRegistry.registerItem(pc6, pc6.getUnlocalizedName());
      GameRegistry.registerItem(pc7, pc7.getUnlocalizedName());
      GameRegistry.registerItem(pc8, pc8.getUnlocalizedName());
      GameRegistry.registerItem(cloud1, cloud1.getUnlocalizedName());
      GameRegistry.registerItem(cloud2, cloud2.getUnlocalizedName());
      GameRegistry.registerItem(cloud3, cloud3.getUnlocalizedName());
      GameRegistry.registerItem(cloud4, cloud4.getUnlocalizedName());
      GameRegistry.registerItem(cloud5, cloud5.getUnlocalizedName());
      GameRegistry.registerItem(cloud6, cloud6.getUnlocalizedName());
      GameRegistry.registerItem(cloud7, cloud7.getUnlocalizedName());
      GameRegistry.registerItem(cloud8, cloud8.getUnlocalizedName());
      GameRegistry.registerItem(orange1, orange1.getUnlocalizedName());
      GameRegistry.registerItem(orange2, orange2.getUnlocalizedName());
      GameRegistry.registerItem(orange3, orange3.getUnlocalizedName());
      GameRegistry.registerItem(orange4, orange4.getUnlocalizedName());
      GameRegistry.registerItem(orange5, orange5.getUnlocalizedName());
      GameRegistry.registerItem(orange6, orange6.getUnlocalizedName());
      GameRegistry.registerItem(orange7, orange7.getUnlocalizedName());
      GameRegistry.registerItem(orange8, orange8.getUnlocalizedName());
      GameRegistry.registerItem(achievement_icon, achievement_icon.getUnlocalizedName());
      GameRegistry.registerItem(mysteryshovel, mysteryshovel.getUnlocalizedName());
      GameRegistry.registerItem(memory, memory.getUnlocalizedName());
      GameRegistry.registerItem(conveyor_wand, conveyor_wand.getUnlocalizedName());
      GameRegistry.registerItem(template_folder, template_folder.getUnlocalizedName());
      GameRegistry.registerItem(nothing, nothing.getUnlocalizedName());
      GameRegistry.registerItem(broken_item, broken_item.getUnlocalizedName());
      if (Loader.isModLoaded("OpenComputers")) {
         GameRegistry.registerItem(rtty_card, rtty_card.getUnlocalizedName());
      }
   }

   public static void addRemap(String unloc, Item item, Enum sub) {
      addRemap(unloc, item, sub.ordinal());
   }

   public static void addRemap(String unloc, Item item, int meta) {
      Item remap = new ItemRemap(item, meta).setUnlocalizedName(unloc).setTextureName("hbm:plate_armor_titanium");
      GameRegistry.registerItem(remap, remap.getUnlocalizedName());
   }
}

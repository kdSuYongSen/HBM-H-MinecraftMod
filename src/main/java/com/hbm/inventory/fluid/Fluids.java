package com.hbm.inventory.fluid;

import api.hbm.fluidmk2.IFluidRegisterListener;
import com.google.common.collect.HashBiMap;
import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.stream.JsonWriter;
import com.hbm.handler.pollution.PollutionHandler;
import com.hbm.inventory.fluid.trait.FT_Combustible;
import com.hbm.inventory.fluid.trait.FT_Coolable;
import com.hbm.inventory.fluid.trait.FT_Corrosive;
import com.hbm.inventory.fluid.trait.FT_Flammable;
import com.hbm.inventory.fluid.trait.FT_Heatable;
import com.hbm.inventory.fluid.trait.FT_PWRModerator;
import com.hbm.inventory.fluid.trait.FT_Pheromone;
import com.hbm.inventory.fluid.trait.FT_Poison;
import com.hbm.inventory.fluid.trait.FT_Polluting;
import com.hbm.inventory.fluid.trait.FT_Toxin;
import com.hbm.inventory.fluid.trait.FT_VentRadiation;
import com.hbm.inventory.fluid.trait.FluidTrait;
import com.hbm.inventory.fluid.trait.FluidTraitSimple;
import com.hbm.lib.ModDamageSource;
import com.hbm.main.MainRegistry;
import com.hbm.potion.HbmPotion;
import com.hbm.render.util.EnumSymbol;
import com.hbm.util.ArmorRegistry;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map.Entry;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;

public class Fluids {
   public static final Gson gson = new Gson();
   public static List<IFluidRegisterListener> additionalListeners = new ArrayList<>();
   public static FluidType NONE;
   public static FluidType AIR;
   public static FluidType AIRBLAST;
   public static FluidType WATER;
   public static FluidType STEAM;
   public static FluidType HOTSTEAM;
   public static FluidType SUPERHOTSTEAM;
   public static FluidType ULTRAHOTSTEAM;
   public static FluidType COOLANT;
   public static FluidType COOLANT_HOT;
   public static FluidType PERFLUOROMETHYL;
   public static FluidType PERFLUOROMETHYL_COLD;
   public static FluidType PERFLUOROMETHYL_HOT;
   public static FluidType LAVA;
   public static FluidType DEUTERIUM;
   public static FluidType TRITIUM;
   public static FluidType OIL;
   public static FluidType CRACKOIL;
   public static FluidType COALOIL;
   public static FluidType OIL_DS;
   public static FluidType CRACKOIL_DS;
   public static FluidType HOTOIL;
   public static FluidType HOTCRACKOIL;
   public static FluidType HOTOIL_DS;
   public static FluidType HOTCRACKOIL_DS;
   public static FluidType HEAVYOIL;
   public static FluidType BITUMEN;
   public static FluidType SMEAR;
   public static FluidType HEATINGOIL;
   public static FluidType RECLAIMED;
   public static FluidType LUBRICANT;
   public static FluidType NAPHTHA;
   public static FluidType NAPHTHA_CRACK;
   public static FluidType NAPHTHA_DS;
   public static FluidType DIESEL;
   public static FluidType DIESEL_CRACK;
   public static FluidType LIGHTOIL;
   public static FluidType LIGHTOIL_CRACK;
   public static FluidType LIGHTOIL_DS;
   public static FluidType KEROSENE;
   public static FluidType GAS;
   public static FluidType PETROLEUM;
   public static FluidType LPG;
   public static FluidType AROMATICS;
   public static FluidType UNSATURATEDS;
   public static FluidType BIOGAS;
   public static FluidType BIOFUEL;
   public static FluidType NITAN;
   public static FluidType UF6;
   public static FluidType PUF6;
   public static FluidType SAS3;
   public static FluidType SCHRABIDIC;
   public static FluidType AMAT;
   public static FluidType ASCHRAB;
   public static FluidType PEROXIDE;
   public static FluidType WATZ;
   public static FluidType CRYOGEL;
   public static FluidType HYDROGEN;
   public static FluidType OXYGEN;
   public static FluidType XENON;
   public static FluidType BALEFIRE;
   public static FluidType MERCURY;
   public static FluidType PAIN;
   public static FluidType WASTEFLUID;
   public static FluidType WASTEGAS;
   public static FluidType PETROIL;
   public static FluidType PETROIL_LEADED;
   public static FluidType GASOLINE;
   public static FluidType GASOLINE_LEADED;
   public static FluidType COALGAS;
   public static FluidType COALGAS_LEADED;
   public static FluidType SPENTSTEAM;
   public static FluidType FRACKSOL;
   public static FluidType PLASMA_DT;
   public static FluidType PLASMA_HD;
   public static FluidType PLASMA_HT;
   public static FluidType PLASMA_DH3;
   public static FluidType PLASMA_XM;
   public static FluidType PLASMA_BF;
   public static FluidType CARBONDIOXIDE;
   public static FluidType HELIUM3;
   public static FluidType DEATH;
   public static FluidType ETHANOL;
   public static FluidType HEAVYWATER;
   public static FluidType SALIENT;
   public static FluidType XPJUICE;
   public static FluidType ENDERJUICE;
   public static FluidType SULFURIC_ACID;
   public static FluidType MUG;
   public static FluidType MUG_HOT;
   public static FluidType WOODOIL;
   public static FluidType COALCREOSOTE;
   public static FluidType SEEDSLURRY;
   public static FluidType NITRIC_ACID;
   public static FluidType SOLVENT;
   public static FluidType BLOOD;
   public static FluidType BLOOD_HOT;
   public static FluidType PHEROMONE;
   public static FluidType PHEROMONE_M;
   public static FluidType SYNGAS;
   public static FluidType OXYHYDROGEN;
   public static FluidType RADIOSOLVENT;
   public static FluidType CHLORINE;
   public static FluidType HEAVYOIL_VACUUM;
   public static FluidType REFORMATE;
   public static FluidType LIGHTOIL_VACUUM;
   public static FluidType SOURGAS;
   public static FluidType XYLENE;
   public static FluidType HEATINGOIL_VACUUM;
   public static FluidType DIESEL_REFORM;
   public static FluidType DIESEL_CRACK_REFORM;
   public static FluidType KEROSENE_REFORM;
   public static FluidType REFORMGAS;
   public static FluidType COLLOID;
   public static FluidType PHOSGENE;
   public static FluidType MUSTARDGAS;
   public static FluidType IONGEL;
   public static FluidType OIL_COKER;
   public static FluidType NAPHTHA_COKER;
   public static FluidType GAS_COKER;
   public static FluidType FLUE;
   public static FluidType EGG;
   public static FluidType CHOLESTEROL;
   public static FluidType ESTRADIOL;
   public static FluidType FISHOIL;
   public static FluidType SUNFLOWEROIL;
   public static FluidType NITROGLYCERIN;
   public static FluidType REDMUD;
   public static FluidType CHLOROCALCITE_SOLUTION;
   public static FluidType CHLOROCALCITE_MIX;
   public static FluidType CHLOROCALCITE_CLEANED;
   public static FluidType POTASSIUM_CHLORIDE;
   public static FluidType CALCIUM_CHLORIDE;
   public static FluidType CALCIUM_SOLUTION;
   public static FluidType SMOKE;
   public static FluidType SMOKE_LEADED;
   public static FluidType SMOKE_POISON;
   public static FluidType HELIUM4;
   public static FluidType HEAVYWATER_HOT;
   public static FluidType SODIUM;
   public static FluidType SODIUM_HOT;
   public static FluidType LEAD;
   public static FluidType LEAD_HOT;
   public static FluidType THORIUM_SALT;
   public static FluidType THORIUM_SALT_HOT;
   public static FluidType THORIUM_SALT_DEPLETED;
   public static FluidType FULLERENE;
   public static FluidType STELLAR_FLUX;
   public static FluidType VITRIOL;
   public static FluidType SLOP;
   public static FluidType LYE;
   public static FluidType SODIUM_ALUMINATE;
   public static FluidType BAUXITE_SOLUTION;
   public static FluidType ALUMINA;
   public static FluidType TITANIUM_TETRACHLORIDE;
   public static FluidType CONCRETE;
   public static FluidType DHC;
   @Deprecated
   public static FluidType ACID;
   public static final HashBiMap<String, FluidType> renameMapping = HashBiMap.create();
   public static List<FluidType> customFluids = new ArrayList<>();
   public static List<FluidType> foreignFluids = new ArrayList<>();
   private static final HashMap<Integer, FluidType> idMapping = new HashMap<>();
   private static final HashMap<String, FluidType> nameMapping = new HashMap<>();
   protected static final List<FluidType> registerOrder = new ArrayList<>();
   public static final List<FluidType> metaOrder = new ArrayList<>();
   public static final FluidTraitSimple.FT_Liquid LIQUID = new FluidTraitSimple.FT_Liquid();
   public static final FluidTraitSimple.FT_Viscous VISCOUS = new FluidTraitSimple.FT_Viscous();
   public static final FluidTraitSimple.FT_Gaseous_ART EVAP = new FluidTraitSimple.FT_Gaseous_ART();
   public static final FluidTraitSimple.FT_Gaseous GASEOUS = new FluidTraitSimple.FT_Gaseous();
   public static final FluidTraitSimple.FT_Plasma PLASMA = new FluidTraitSimple.FT_Plasma();
   public static final FluidTraitSimple.FT_Amat ANTI = new FluidTraitSimple.FT_Amat();
   public static final FluidTraitSimple.FT_LeadContainer LEADCON = new FluidTraitSimple.FT_LeadContainer();
   public static final FluidTraitSimple.FT_NoContainer NOCON = new FluidTraitSimple.FT_NoContainer();
   public static final FluidTraitSimple.FT_NoID NOID = new FluidTraitSimple.FT_NoID();
   public static final FluidTraitSimple.FT_Delicious DELICIOUS = new FluidTraitSimple.FT_Delicious();
   public static final FluidTraitSimple.FT_Unsiphonable UNSIPHONABLE = new FluidTraitSimple.FT_Unsiphonable();
   public static final float SOOT_UNREFINED_OIL = 0.004F;
   public static final float SOOT_REFINED_OIL = 0.001F;
   public static final float SOOT_GAS = 2.0E-4F;
   public static final float LEAD_FUEL = 5.0E-4F;
   public static final float POISON_OIL = 5.0E-5F;
   public static final float POISON_EXTREME = 5.0E-4F;
   public static final float POISON_MINOR = 2.0000001E-5F;
   public static final FT_Polluting P_OIL = new FT_Polluting()
      .burn(PollutionHandler.PollutionType.SOOT, 0.004F)
      .release(PollutionHandler.PollutionType.POISON, 5.0E-5F);
   public static final FT_Polluting P_FUEL = new FT_Polluting()
      .burn(PollutionHandler.PollutionType.SOOT, 0.001F)
      .release(PollutionHandler.PollutionType.POISON, 5.0E-5F);
   public static final FT_Polluting P_FUEL_LEADED = new FT_Polluting()
      .burn(PollutionHandler.PollutionType.SOOT, 0.001F)
      .burn(PollutionHandler.PollutionType.HEAVYMETAL, 5.0E-4F)
      .release(PollutionHandler.PollutionType.POISON, 5.0E-5F)
      .release(PollutionHandler.PollutionType.HEAVYMETAL, 5.0000002E-5F);
   public static final FT_Polluting P_GAS = new FT_Polluting()
      .burn(PollutionHandler.PollutionType.SOOT, 2.0E-4F)
      .release(PollutionHandler.PollutionType.POISON, 5.0E-5F);
   public static final FT_Polluting P_LIQUID_GAS = new FT_Polluting().burn(PollutionHandler.PollutionType.SOOT, 4.0E-4F);
   public static HashMap<String, FluidType> fluidMigration = new HashMap<>();

   public static void init() {
      NONE = new FluidType("NONE", 8947848, 0, 0, 0, EnumSymbol.NONE);
      WATER = new FluidType("WATER", 3355647, 0, 0, 0, EnumSymbol.NONE).addTraits(LIQUID, UNSIPHONABLE);
      STEAM = new FluidType("STEAM", 15066597, 3, 0, 0, EnumSymbol.NONE).setTemp(100).addTraits(GASEOUS, UNSIPHONABLE);
      HOTSTEAM = new FluidType("HOTSTEAM", 15193814, 4, 0, 0, EnumSymbol.NONE).setTemp(300).addTraits(GASEOUS, UNSIPHONABLE);
      SUPERHOTSTEAM = new FluidType("SUPERHOTSTEAM", 15185847, 4, 0, 0, EnumSymbol.NONE).setTemp(450).addTraits(GASEOUS, UNSIPHONABLE);
      ULTRAHOTSTEAM = new FluidType("ULTRAHOTSTEAM", 14914451, 4, 0, 0, EnumSymbol.NONE).setTemp(600).addTraits(GASEOUS, UNSIPHONABLE);
      COOLANT = new FluidType("COOLANT", 14220543, 1, 0, 0, EnumSymbol.NONE).addTraits(LIQUID);
      LAVA = new FluidType("LAVA", 16724736, 4, 0, 0, EnumSymbol.NOWATER).setTemp(1200).addTraits(LIQUID, VISCOUS);
      DEUTERIUM = new FluidType("DEUTERIUM", 255, 3, 4, 0, EnumSymbol.NONE)
         .addContainers(new Fluids.CD_Gastank(255, 16777215))
         .addTraits(new FT_Flammable(5000L), new FT_Combustible(FT_Combustible.FuelGrade.HIGH, 10000L), GASEOUS);
      TRITIUM = new FluidType("TRITIUM", 153, 3, 4, 0, EnumSymbol.RADIATION)
         .addContainers(new Fluids.CD_Gastank(153, 15335338))
         .addTraits(new FT_Flammable(5000L), new FT_Combustible(FT_Combustible.FuelGrade.HIGH, 10000L), GASEOUS, new FT_VentRadiation(0.001F));
      OIL = new FluidType("OIL", 131586, 2, 1, 0, EnumSymbol.NONE)
         .addContainers(new Fluids.CD_Canister(4342338))
         .addTraits(new FT_Flammable(10000L), LIQUID, VISCOUS, P_OIL);
      HOTOIL = new FluidType("HOTOIL", 3148032, 2, 3, 0, EnumSymbol.NONE).setTemp(350).addTraits(LIQUID, VISCOUS, P_OIL);
      HEAVYOIL = new FluidType("HEAVYOIL", 1315602, 2, 1, 0, EnumSymbol.NONE)
         .addContainers(new Fluids.CD_Canister(5324601))
         .addTraits(new FT_Flammable(50000L), new FT_Combustible(FT_Combustible.FuelGrade.LOW, 25000L), LIQUID, VISCOUS, P_OIL);
      BITUMEN = new FluidType("BITUMEN", 2040870, 2, 0, 0, EnumSymbol.NONE).addContainers(new Fluids.CD_Canister(5920887)).addTraits(LIQUID, VISCOUS, P_OIL);
      SMEAR = new FluidType("SMEAR", 1642241, 2, 1, 0, EnumSymbol.NONE)
         .addContainers(new Fluids.CD_Canister(6442811))
         .addTraits(new FT_Flammable(50000L), LIQUID, VISCOUS, P_OIL);
      HEATINGOIL = new FluidType("HEATINGOIL", 2168838, 2, 2, 0, EnumSymbol.NONE)
         .addContainers(new Fluids.CD_Canister(6898229))
         .addTraits(new FT_Flammable(150000L), new FT_Combustible(FT_Combustible.FuelGrade.LOW, 100000L), LIQUID, VISCOUS, P_OIL);
      RECLAIMED = new FluidType("RECLAIMED", 3353378, 2, 2, 0, EnumSymbol.NONE)
         .addContainers(new Fluids.CD_Canister(16144163))
         .addTraits(new FT_Flammable(100000L), new FT_Combustible(FT_Combustible.FuelGrade.LOW, 200000L), LIQUID, VISCOUS, P_FUEL);
      PETROIL = new FluidType("PETROIL", 4473149, 1, 3, 0, EnumSymbol.NONE)
         .addContainers(new Fluids.CD_Canister(2320886))
         .addTraits(new FT_Flammable(125000L), new FT_Combustible(FT_Combustible.FuelGrade.MEDIUM, 300000L), LIQUID, P_FUEL);
      LUBRICANT = new FluidType("LUBRICANT", 6316128, 2, 1, 0, EnumSymbol.NONE).addContainers(new Fluids.CD_Canister(15846405)).addTraits(LIQUID, P_OIL);
      NAPHTHA = new FluidType("NAPHTHA", 5855044, 2, 1, 0, EnumSymbol.NONE)
         .addContainers(new Fluids.CD_Canister(6253892))
         .addTraits(new FT_Flammable(125000L), new FT_Combustible(FT_Combustible.FuelGrade.MEDIUM, 200000L), LIQUID, VISCOUS, P_FUEL);
      DIESEL = new FluidType("DIESEL", 15920853, 1, 2, 0, EnumSymbol.NONE)
         .addContainers(new Fluids.CD_Canister(16722988))
         .addTraits(new FT_Flammable(200000L), new FT_Combustible(FT_Combustible.FuelGrade.HIGH, 500000L), LIQUID, P_FUEL);
      LIGHTOIL = new FluidType("LIGHTOIL", 9204817, 1, 2, 0, EnumSymbol.NONE)
         .addContainers(new Fluids.CD_Canister(11823954))
         .addTraits(new FT_Flammable(200000L), new FT_Combustible(FT_Combustible.FuelGrade.MEDIUM, 500000L), LIQUID, P_FUEL);
      KEROSENE = new FluidType("KEROSENE", 16754130, 1, 2, 0, EnumSymbol.NONE)
         .addContainers(new Fluids.CD_Canister(16725885))
         .addTraits(new FT_Flammable(300000L), new FT_Combustible(FT_Combustible.FuelGrade.AERO, 1250000L), LIQUID, P_FUEL);
      GAS = new FluidType("GAS", 16776941, 1, 4, 1, EnumSymbol.NONE)
         .addContainers(new Fluids.CD_Gastank(16729413, 16771455))
         .addTraits(new FT_Flammable(10000L), GASEOUS, P_GAS);
      PETROLEUM = new FluidType("PETROLEUM", 8173513, 1, 4, 1, EnumSymbol.NONE)
         .addContainers(new Fluids.CD_Gastank(6192383, 16771455))
         .addTraits(new FT_Flammable(25000L), GASEOUS, P_GAS);
      LPG = new FluidType("LPG", 4671466, 1, 3, 1, EnumSymbol.NONE)
         .addTraits(new FT_Flammable(200000L), new FT_Combustible(FT_Combustible.FuelGrade.HIGH, 400000L), LIQUID, P_LIQUID_GAS);
      BIOGAS = new FluidType("BIOGAS", 12571516, 1, 4, 1, EnumSymbol.NONE)
         .addContainers(new Fluids.CD_Gastank(13172511, 3158064))
         .addTraits(new FT_Flammable(25000L), GASEOUS, P_GAS);
      BIOFUEL = new FluidType("BIOFUEL", 15659636, 1, 2, 0, EnumSymbol.NONE)
         .addContainers(new Fluids.CD_Canister(10401315))
         .addTraits(new FT_Flammable(150000L), new FT_Combustible(FT_Combustible.FuelGrade.HIGH, 400000L), LIQUID, P_FUEL);
      NITAN = new FluidType("NITAN", 8394925, 2, 4, 1, EnumSymbol.NONE)
         .addContainers(new Fluids.CD_Canister(7021452))
         .addTraits(new FT_Flammable(2000000L), new FT_Combustible(FT_Combustible.FuelGrade.HIGH, 5000000L), LIQUID, P_FUEL);
      UF6 = new FluidType("UF6", 13749950, 4, 0, 2, EnumSymbol.RADIATION).addTraits(new FT_VentRadiation(0.2F), new FT_Corrosive(15), GASEOUS);
      PUF6 = new FluidType("PUF6", 5000268, 4, 0, 4, EnumSymbol.RADIATION).addTraits(new FT_VentRadiation(0.1F), new FT_Corrosive(15), GASEOUS);
      SAS3 = new FluidType("SAS3", 5242876, 5, 0, 4, EnumSymbol.RADIATION).addTraits(new FT_VentRadiation(1.0F), new FT_Corrosive(30), LIQUID);
      SCHRABIDIC = new FluidType("SCHRABIDIC", 27499, 5, 0, 5, EnumSymbol.ACID)
         .addTraits(new FT_VentRadiation(1.0F), new FT_Corrosive(75), new FT_Poison(true, 2), LIQUID);
      AMAT = new FluidType("AMAT", 65793, 5, 0, 5, EnumSymbol.ANTIMATTER).addTraits(ANTI, GASEOUS);
      ASCHRAB = new FluidType("ASCHRAB", 11862016, 5, 0, 5, EnumSymbol.ANTIMATTER).addTraits(ANTI, GASEOUS);
      PEROXIDE = new FluidType("PEROXIDE", 16775082, 3, 0, 3, EnumSymbol.OXIDIZER).addTraits(new FT_Corrosive(40), LIQUID);
      WATZ = new FluidType("WATZ", 8807742, 4, 0, 3, EnumSymbol.ACID)
         .addTraits(
            new FT_Corrosive(60), new FT_VentRadiation(0.1F), LIQUID, VISCOUS, new FT_Polluting().release(PollutionHandler.PollutionType.POISON, 5.0E-4F)
         );
      CRYOGEL = new FluidType("CRYOGEL", 3342335, 2, 0, 0, EnumSymbol.CROYGENIC).setTemp(-170).addTraits(LIQUID, VISCOUS);
      HYDROGEN = new FluidType("HYDROGEN", 4359924, 3, 4, 0, EnumSymbol.CROYGENIC)
         .setTemp(-260)
         .addContainers(new Fluids.CD_Gastank(4359924, 16777215))
         .addTraits(new FT_Flammable(5000L), new FT_Combustible(FT_Combustible.FuelGrade.HIGH, 10000L), LIQUID, EVAP);
      OXYGEN = new FluidType("OXYGEN", 10010105, 3, 0, 0, EnumSymbol.CROYGENIC)
         .setTemp(-100)
         .addContainers(new Fluids.CD_Gastank(10010105, 16777215))
         .addTraits(LIQUID, EVAP);
      XENON = new FluidType("XENON", 12207592, 0, 0, 0, EnumSymbol.ASPHYXIANT).addContainers(new Fluids.CD_Gastank(9183743, 3158064)).addTraits(GASEOUS);
      BALEFIRE = new FluidType("BALEFIRE", 2678830, 4, 4, 3, EnumSymbol.RADIATION)
         .setTemp(1500)
         .addTraits(new FT_Corrosive(50), new FT_Flammable(1000000L), new FT_Combustible(FT_Combustible.FuelGrade.HIGH, 2500000L), LIQUID, VISCOUS, P_FUEL);
      MERCURY = new FluidType("MERCURY", 8421504, 2, 0, 0, EnumSymbol.NONE).addTraits(LIQUID, new FT_Poison(false, 2));
      PAIN = new FluidType("PAIN", 9667905, 2, 0, 1, EnumSymbol.ACID).setTemp(300).addTraits(new FT_Corrosive(30), new FT_Poison(true, 2), LIQUID, VISCOUS);
      WASTEFLUID = new FluidType("WASTEFLUID", 5522432, 2, 0, 1, EnumSymbol.RADIATION).addTraits(new FT_VentRadiation(0.5F), NOCON, LIQUID, VISCOUS);
      WASTEGAS = new FluidType("WASTEGAS", 12105912, 2, 0, 1, EnumSymbol.RADIATION).addTraits(new FT_VentRadiation(0.5F), NOCON, GASEOUS);
      GASOLINE = new FluidType("GASOLINE", 4478834, 1, 2, 0, EnumSymbol.NONE)
         .addContainers(new Fluids.CD_Canister(3110727))
         .addTraits(new FT_Flammable(400000L), new FT_Combustible(FT_Combustible.FuelGrade.HIGH, 1000000L), LIQUID, P_FUEL);
      COALGAS = new FluidType("COALGAS", 4478834, 1, 2, 0, EnumSymbol.NONE)
         .addContainers(new Fluids.CD_Canister(3020127))
         .addTraits(new FT_Flammable(75000L), new FT_Combustible(FT_Combustible.FuelGrade.MEDIUM, 150000L), LIQUID, P_FUEL);
      SPENTSTEAM = new FluidType("SPENTSTEAM", 4478834, 2, 0, 0, EnumSymbol.NONE).addTraits(NOCON, GASEOUS);
      FRACKSOL = new FluidType("FRACKSOL", 7965291, 1, 3, 3, EnumSymbol.ACID)
         .addContainers(new Fluids.CD_Canister(5212287))
         .addTraits(new FT_Corrosive(15), new FT_Poison(false, 0), LIQUID, VISCOUS);
      PLASMA_DT = new FluidType("PLASMA_DT", 16232414, 0, 4, 0, EnumSymbol.RADIATION).setTemp(3250).addTraits(NOCON, NOID, PLASMA);
      PLASMA_HD = new FluidType("PLASMA_HD", 15773172, 0, 4, 0, EnumSymbol.RADIATION).setTemp(2500).addTraits(NOCON, NOID, PLASMA);
      PLASMA_HT = new FluidType("PLASMA_HT", 13741042, 0, 4, 0, EnumSymbol.RADIATION).setTemp(3000).addTraits(NOCON, NOID, PLASMA);
      PLASMA_XM = new FluidType("PLASMA_XM", 13018623, 0, 4, 1, EnumSymbol.RADIATION).setTemp(4250).addTraits(NOCON, NOID, PLASMA);
      PLASMA_BF = new FluidType("PLASMA_BF", 11006371, 4, 5, 4, EnumSymbol.ANTIMATTER).setTemp(8500).addTraits(NOCON, NOID, PLASMA);
      CARBONDIOXIDE = new FluidType("CARBONDIOXIDE", 4210752, 3, 0, 0, EnumSymbol.ASPHYXIANT)
         .addTraits(GASEOUS, new FT_Polluting().release(PollutionHandler.PollutionType.POISON, 2.0000001E-5F));
      PLASMA_DH3 = new FluidType("PLASMA_DH3", 16745386, 0, 4, 0, EnumSymbol.RADIATION).setTemp(3480).addTraits(NOCON, NOID, PLASMA);
      HELIUM3 = new FluidType("HELIUM3", 16576708, 0, 0, 0, EnumSymbol.ASPHYXIANT).addTraits(GASEOUS).addContainers(new Fluids.CD_Gastank(16605983, 16777215));
      DEATH = new FluidType("DEATH", 7436936, 2, 0, 1, EnumSymbol.ACID)
         .setTemp(300)
         .addTraits(new FT_Corrosive(80), new FT_Poison(true, 4), LEADCON, LIQUID, VISCOUS);
      ETHANOL = new FluidType("ETHANOL", 14745599, 2, 3, 0, EnumSymbol.NONE)
         .addContainers(new Fluids.CD_Canister(15400947))
         .addTraits(new FT_Flammable(75000L), new FT_Combustible(FT_Combustible.FuelGrade.HIGH, 200000L), LIQUID, P_FUEL);
      HEAVYWATER = new FluidType("HEAVYWATER", 41136, 1, 0, 0, EnumSymbol.NONE).addTraits(LIQUID);
      CRACKOIL = new FluidType("CRACKOIL", 131586, 2, 1, 0, EnumSymbol.NONE)
         .addContainers(new Fluids.CD_Canister(4342338))
         .addTraits(new FT_Flammable(10000L), LIQUID, VISCOUS, P_OIL);
      COALOIL = new FluidType("COALOIL", 131586, 2, 1, 0, EnumSymbol.NONE)
         .addContainers(new Fluids.CD_Canister(4342338))
         .addTraits(new FT_Flammable(10000L), LIQUID, VISCOUS, P_OIL);
      HOTCRACKOIL = new FluidType("HOTCRACKOIL", 3148032, 2, 3, 0, EnumSymbol.NONE).setTemp(350).addTraits(LIQUID, VISCOUS, P_OIL);
      NAPHTHA_CRACK = new FluidType("NAPHTHA_CRACK", 5855044, 2, 1, 0, EnumSymbol.NONE)
         .addContainers(new Fluids.CD_Canister(6253892))
         .addTraits(new FT_Flammable(125000L), new FT_Combustible(FT_Combustible.FuelGrade.MEDIUM, 200000L), LIQUID, VISCOUS, P_FUEL);
      LIGHTOIL_CRACK = new FluidType("LIGHTOIL_CRACK", 9204817, 1, 2, 0, EnumSymbol.NONE)
         .addContainers(new Fluids.CD_Canister(11823954))
         .addTraits(new FT_Flammable(200000L), new FT_Combustible(FT_Combustible.FuelGrade.MEDIUM, 500000L), LIQUID, P_FUEL);
      DIESEL_CRACK = new FluidType("DIESEL_CRACK", 15920853, 1, 2, 0, EnumSymbol.NONE)
         .addContainers(new Fluids.CD_Canister(16722988))
         .addTraits(new FT_Flammable(200000L), new FT_Combustible(FT_Combustible.FuelGrade.HIGH, 450000L), LIQUID, P_FUEL);
      AROMATICS = new FluidType("AROMATICS", 6856858, 1, 4, 1, EnumSymbol.NONE)
         .addContainers(new Fluids.CD_Gastank(6856858, 15585063))
         .addTraits(new FT_Flammable(25000L), LIQUID, VISCOUS, P_GAS);
      UNSATURATEDS = new FluidType("UNSATURATEDS", 6459310, 1, 4, 1, EnumSymbol.NONE)
         .addContainers(new Fluids.CD_Gastank(6459310, 15585063))
         .addTraits(new FT_Flammable(1000000L), GASEOUS, P_GAS);
      SALIENT = new FluidType("SALIENT", 4554541, 0, 0, 0, EnumSymbol.NONE).addTraits(DELICIOUS, LIQUID, VISCOUS);
      XPJUICE = new FluidType("XPJUICE", 12320521, 0, 0, 0, EnumSymbol.NONE).addTraits(LIQUID, VISCOUS);
      ENDERJUICE = new FluidType("ENDERJUICE", 1210214, 0, 0, 0, EnumSymbol.NONE).addTraits(LIQUID);
      PETROIL_LEADED = new FluidType("PETROIL_LEADED", 4473149, 1, 3, 0, EnumSymbol.NONE)
         .addContainers(new Fluids.CD_Canister(2306550))
         .addTraits(new FT_Flammable(125000L), new FT_Combustible(FT_Combustible.FuelGrade.MEDIUM, 450000L), LIQUID, P_FUEL_LEADED);
      GASOLINE_LEADED = new FluidType("GASOLINE_LEADED", 4478834, 1, 2, 0, EnumSymbol.NONE)
         .addContainers(new Fluids.CD_Canister(3110746))
         .addTraits(new FT_Flammable(400000L), new FT_Combustible(FT_Combustible.FuelGrade.HIGH, 1500000L), LIQUID, P_FUEL_LEADED);
      COALGAS_LEADED = new FluidType("COALGAS_LEADED", 4478834, 1, 2, 0, EnumSymbol.NONE)
         .addContainers(new Fluids.CD_Canister(1971551))
         .addTraits(new FT_Flammable(75000L), new FT_Combustible(FT_Combustible.FuelGrade.MEDIUM, 250000L), LIQUID, P_FUEL_LEADED);
      SULFURIC_ACID = new FluidType("SULFURIC_ACID", 11577956, 3, 0, 2, EnumSymbol.ACID).addTraits(new FT_Corrosive(50), LIQUID);
      COOLANT_HOT = new FluidType("COOLANT_HOT", 10048094, 1, 0, 0, EnumSymbol.NONE).setTemp(600).addTraits(LIQUID);
      MUG = new FluidType("MUG", 4926760, 0, 0, 0, EnumSymbol.NONE).addTraits(DELICIOUS, LIQUID);
      MUG_HOT = new FluidType("MUG_HOT", 7023136, 0, 0, 0, EnumSymbol.NONE).setTemp(500).addTraits(DELICIOUS, LIQUID);
      WOODOIL = new FluidType("WOODOIL", 8682836, 2, 2, 0, EnumSymbol.NONE).addContainers(new Fluids.CD_Canister(12549711)).addTraits(LIQUID, VISCOUS, P_OIL);
      COALCREOSOTE = new FluidType("COALCREOSOTE", 5335375, 3, 2, 0, EnumSymbol.NONE)
         .addContainers(new Fluids.CD_Canister(2644543))
         .addTraits(LIQUID, VISCOUS, P_OIL);
      SEEDSLURRY = new FluidType("SEEDSLURRY", 8176478, 0, 0, 0, EnumSymbol.NONE).addContainers(new Fluids.CD_Canister(8176478)).addTraits(LIQUID, VISCOUS);
      NITRIC_ACID = new FluidType("NITRIC_ACID", 12286494, 3, 0, 2, EnumSymbol.OXIDIZER)
         .addTraits(LIQUID, new FT_Corrosive(60), new FT_Polluting().release(PollutionHandler.PollutionType.POISON, 5.0E-4F));
      SOLVENT = new FluidType("SOLVENT", 15000559, 2, 3, 0, EnumSymbol.NONE)
         .addContainers(new Fluids.CD_Canister(15000559))
         .addTraits(LIQUID, new FT_Corrosive(30));
      BLOOD = new FluidType("BLOOD", 11674660, 0, 0, 0, EnumSymbol.NONE).addTraits(LIQUID, VISCOUS, DELICIOUS);
      BLOOD_HOT = new FluidType("BLOOD_HOT", 15868953, 3, 0, 0, EnumSymbol.NONE).addTraits(LIQUID, VISCOUS).setTemp(666);
      SYNGAS = new FluidType("SYNGAS", 1250067, 1, 4, 2, EnumSymbol.NONE).addContainers(new Fluids.CD_Gastank(16777215, 1250067)).addTraits(GASEOUS);
      OXYHYDROGEN = new FluidType("OXYHYDROGEN", 4734913, 0, 4, 2, EnumSymbol.NONE).addTraits(GASEOUS);
      RADIOSOLVENT = new FluidType("RADIOSOLVENT", 10803165, 3, 3, 0, EnumSymbol.NONE).addTraits(LIQUID, new FT_Corrosive(50));
      CHLORINE = new FluidType("CHLORINE", 12236146, 3, 0, 0, EnumSymbol.OXIDIZER)
         .addContainers(new Fluids.CD_Gastank(12236146, 8944436))
         .addTraits(GASEOUS, new FT_Corrosive(25));
      HEAVYOIL_VACUUM = new FluidType("HEAVYOIL_VACUUM", 1249812, 2, 1, 0, EnumSymbol.NONE)
         .addTraits(LIQUID, VISCOUS, P_OIL)
         .addContainers(new Fluids.CD_Canister(5324601));
      REFORMATE = new FluidType("REFORMATE", 8606834, 2, 2, 0, EnumSymbol.NONE)
         .addTraits(LIQUID, VISCOUS, P_FUEL)
         .addContainers(new Fluids.CD_Canister(13730006));
      LIGHTOIL_VACUUM = new FluidType("LIGHTOIL_VACUUM", 9209937, 1, 2, 0, EnumSymbol.NONE)
         .addTraits(LIQUID, P_FUEL)
         .addContainers(new Fluids.CD_Canister(11823954));
      SOURGAS = new FluidType("SOURGAS", 13221389, 4, 4, 0, EnumSymbol.ACID)
         .addContainers(new Fluids.CD_Gastank(13221389, 3158064))
         .addTraits(
            GASEOUS,
            new FT_Corrosive(10),
            new FT_Poison(false, 1),
            new FT_Polluting().burn(PollutionHandler.PollutionType.SOOT, 2.0E-4F).release(PollutionHandler.PollutionType.POISON, 5.0E-4F)
         );
      XYLENE = new FluidType("XYLENE", 6049398, 2, 3, 0, EnumSymbol.NONE).addTraits(LIQUID, VISCOUS, P_FUEL).addContainers(new Fluids.CD_Canister(10715350));
      HEATINGOIL_VACUUM = new FluidType("HEATINGOIL_VACUUM", 2170118, 2, 2, 0, EnumSymbol.NONE)
         .addTraits(LIQUID, VISCOUS, P_OIL)
         .addContainers(new Fluids.CD_Canister(6898229));
      DIESEL_REFORM = new FluidType("DIESEL_REFORM", 13484998, 1, 2, 0, EnumSymbol.NONE)
         .addTraits(LIQUID, P_FUEL)
         .addContainers(new Fluids.CD_Canister(16762112));
      DIESEL_CRACK_REFORM = new FluidType("DIESEL_CRACK_REFORM", 13485004, 1, 2, 0, EnumSymbol.NONE)
         .addTraits(LIQUID, P_FUEL)
         .addContainers(new Fluids.CD_Canister(16762112));
      KEROSENE_REFORM = new FluidType("KEROSENE_REFORM", 16754163, 1, 2, 0, EnumSymbol.NONE)
         .addTraits(LIQUID, P_FUEL)
         .addContainers(new Fluids.CD_Canister(16725885));
      REFORMGAS = new FluidType("REFORMGAS", 6513326, 1, 4, 1, EnumSymbol.NONE)
         .addContainers(new Fluids.CD_Gastank(9671423, 16759186))
         .addTraits(GASEOUS, P_GAS);
      COLLOID = new FluidType("COLLOID", 7895160, 0, 0, 0, EnumSymbol.NONE).addTraits(LIQUID, VISCOUS);
      PHOSGENE = new FluidType("PHOSGENE", 13616292, 4, 0, 1, EnumSymbol.NONE)
         .addContainers(new Fluids.CD_Gastank(13616292, 3544084))
         .addTraits(GASEOUS, new FT_Polluting().release(PollutionHandler.PollutionType.POISON, 5.0E-4F));
      MUSTARDGAS = new FluidType("MUSTARDGAS", 12236146, 4, 1, 1, EnumSymbol.NONE)
         .addContainers(new Fluids.CD_Gastank(12236146, 3544084))
         .addTraits(GASEOUS, new FT_Polluting().release(PollutionHandler.PollutionType.POISON, 5.0E-4F));
      IONGEL = new FluidType("IONGEL", 12124159, 1, 0, 4, EnumSymbol.NONE).addTraits(LIQUID, VISCOUS);
      OIL_COKER = new FluidType("OIL_COKER", 6146, 2, 1, 0, EnumSymbol.NONE).addTraits(LIQUID, VISCOUS, P_OIL);
      NAPHTHA_COKER = new FluidType("NAPHTHA_COKER", 4806980, 2, 1, 0, EnumSymbol.NONE).addTraits(LIQUID, VISCOUS, P_OIL);
      GAS_COKER = new FluidType("GAS_COKER", 14611658, 1, 4, 0, EnumSymbol.NONE).addTraits(GASEOUS, P_GAS);
      EGG = new FluidType("EGG", 13812339, 0, 0, 0, EnumSymbol.NONE).addTraits(LIQUID);
      CHOLESTEROL = new FluidType("CHOLESTEROL", 14078653, 0, 0, 0, EnumSymbol.NONE).addTraits(LIQUID);
      ESTRADIOL = new FluidType("ESTRADIOL", 13489624, 0, 0, 0, EnumSymbol.NONE).addTraits(LIQUID);
      FISHOIL = new FluidType("FISHOIL", 4934213, 0, 1, 0, EnumSymbol.NONE).addTraits(LIQUID, P_FUEL);
      SUNFLOWEROIL = new FluidType("SUNFLOWEROIL", 13348165, 0, 1, 0, EnumSymbol.NONE).addTraits(LIQUID, P_FUEL);
      NITROGLYCERIN = new FluidType("NITROGLYCERIN", 9612454, 0, 4, 0, EnumSymbol.NONE).addTraits(LIQUID);
      REDMUD = new FluidType("REDMUD", 14177848, 3, 0, 4, EnumSymbol.NONE)
         .addTraits(
            LIQUID, VISCOUS, LEADCON, new FT_Corrosive(60), new FT_Flammable(1000L), new FT_Polluting().release(PollutionHandler.PollutionType.POISON, 5.0E-4F)
         );
      CHLOROCALCITE_SOLUTION = new FluidType("CHLOROCALCITE_SOLUTION", 8421504, 0, 0, 0, EnumSymbol.NONE).addTraits(LIQUID, NOCON, new FT_Corrosive(60));
      CHLOROCALCITE_MIX = new FluidType("CHLOROCALCITE_MIX", 8421504, 0, 0, 0, EnumSymbol.NONE).addTraits(LIQUID, NOCON, new FT_Corrosive(60));
      CHLOROCALCITE_CLEANED = new FluidType("CHLOROCALCITE_CLEANED", 8421504, 0, 0, 0, EnumSymbol.NONE).addTraits(LIQUID, NOCON, new FT_Corrosive(60));
      POTASSIUM_CHLORIDE = new FluidType("POTASSIUM_CHLORIDE", 8421504, 0, 0, 0, EnumSymbol.NONE).addTraits(LIQUID, NOCON, new FT_Corrosive(60));
      CALCIUM_CHLORIDE = new FluidType("CALCIUM_CHLORIDE", 8421504, 0, 0, 0, EnumSymbol.NONE).addTraits(LIQUID, NOCON, new FT_Corrosive(60));
      CALCIUM_SOLUTION = new FluidType("CALCIUM_SOLUTION", 8421504, 0, 0, 0, EnumSymbol.NONE).addTraits(LIQUID, NOCON, new FT_Corrosive(60));
      SMOKE = new FluidType("SMOKE", 8421504, 0, 0, 0, EnumSymbol.NONE).addTraits(GASEOUS, NOID, NOCON);
      SMOKE_LEADED = new FluidType("SMOKE_LEADED", 8421504, 0, 0, 0, EnumSymbol.NONE).addTraits(GASEOUS, NOID, NOCON);
      SMOKE_POISON = new FluidType("SMOKE_POISON", 8421504, 0, 0, 0, EnumSymbol.NONE).addTraits(GASEOUS, NOID, NOCON);
      HELIUM4 = new FluidType("HELIUM4", 15026954, 0, 0, 0, EnumSymbol.ASPHYXIANT).addTraits(GASEOUS).addContainers(new Fluids.CD_Gastank(16605983, 16776960));
      HEAVYWATER_HOT = new FluidType("HEAVYWATER_HOT", 5046395, 1, 0, 0, EnumSymbol.NONE).setTemp(600).addTraits(LIQUID, VISCOUS);
      SODIUM = new FluidType("SODIUM", 13423829, 1, 2, 3, EnumSymbol.NONE).setTemp(400).addTraits(LIQUID, VISCOUS);
      SODIUM_HOT = new FluidType("SODIUM_HOT", 14855617, 1, 2, 3, EnumSymbol.NONE).setTemp(1200).addTraits(LIQUID, VISCOUS);
      THORIUM_SALT = new FluidType("THORIUM_SALT", 8017218, 2, 0, 3, EnumSymbol.NONE).setTemp(800).addTraits(LIQUID, VISCOUS, new FT_Corrosive(65));
      THORIUM_SALT_HOT = new FluidType("THORIUM_SALT_HOT", 4077095, 2, 0, 3, EnumSymbol.NONE).setTemp(1600).addTraits(LIQUID, VISCOUS, new FT_Corrosive(65));
      THORIUM_SALT_DEPLETED = new FluidType("THORIUM_SALT_DEPLETED", 3157276, 2, 0, 3, EnumSymbol.NONE)
         .setTemp(800)
         .addTraits(LIQUID, VISCOUS, new FT_Corrosive(65));
      FULLERENE = new FluidType("FULLERENE", 16744429, 3, 3, 3, EnumSymbol.NONE)
         .addTraits(LIQUID, new FT_Corrosive(65), new FT_Polluting().release(PollutionHandler.PollutionType.POISON, 2.0000001E-5F));
      PHEROMONE = new FluidType("PHEROMONE", 6268648, 0, 0, 0, EnumSymbol.NONE).addTraits(LIQUID, new FT_Pheromone(1));
      PHEROMONE_M = new FluidType("PHEROMONE_M", 4770224, 0, 0, 0, EnumSymbol.NONE).addTraits(LIQUID, new FT_Pheromone(2));
      OIL_DS = new FluidType("OIL_DS", 1184274, 2, 1, 0, EnumSymbol.NONE).addContainers(new Fluids.CD_Canister(4342338)).addTraits(LIQUID, VISCOUS, P_OIL);
      HOTOIL_DS = new FluidType("HOTOIL_DS", 4134927, 2, 3, 0, EnumSymbol.NONE).setTemp(350).addTraits(LIQUID, VISCOUS, P_OIL);
      CRACKOIL_DS = new FluidType("CRACKOIL_DS", 2759697, 2, 1, 0, EnumSymbol.NONE)
         .addContainers(new Fluids.CD_Canister(4342338))
         .addTraits(LIQUID, VISCOUS, P_OIL);
      HOTCRACKOIL_DS = new FluidType("HOTCRACKOIL_DS", 3807784, 2, 3, 0, EnumSymbol.NONE).setTemp(350).addTraits(LIQUID, VISCOUS, P_OIL);
      NAPHTHA_DS = new FluidType("NAPHTHA_DS", 6512974, 2, 1, 0, EnumSymbol.NONE)
         .addContainers(new Fluids.CD_Canister(6253892))
         .addTraits(LIQUID, VISCOUS, P_FUEL);
      LIGHTOIL_DS = new FluidType("LIGHTOIL_DS", 6509630, 1, 2, 0, EnumSymbol.NONE).addContainers(new Fluids.CD_Canister(11823954)).addTraits(LIQUID, P_FUEL);
      STELLAR_FLUX = new FluidType("STELLAR_FLUX", 14876927, 0, 4, 4, EnumSymbol.ANTIMATTER).addTraits(ANTI, GASEOUS);
      VITRIOL = new FluidType("VITRIOL", 7229986, 2, 0, 1, EnumSymbol.NONE).addTraits(LIQUID, VISCOUS);
      SLOP = new FluidType("SLOP", 9608517, 0, 0, 0, EnumSymbol.NONE).addTraits(LIQUID, VISCOUS);
      LEAD = new FluidType("LEAD", 6710898, 4, 0, 0, EnumSymbol.NONE).setTemp(350).addTraits(LIQUID, VISCOUS);
      LEAD_HOT = new FluidType("LEAD_HOT", 7824739, 4, 0, 0, EnumSymbol.NONE).setTemp(1500).addTraits(LIQUID, VISCOUS);
      PERFLUOROMETHYL = new FluidType("PERFLUOROMETHYL", 12437724, 1, 0, 1, EnumSymbol.NONE).setTemp(15).addTraits(LIQUID);
      PERFLUOROMETHYL_COLD = new FluidType("PERFLUOROMETHYL_COLD", 10083038, 1, 0, 1, EnumSymbol.NONE).setTemp(-150).addTraits(LIQUID);
      PERFLUOROMETHYL_HOT = new FluidType("PERFLUOROMETHYL_HOT", 12098014, 1, 0, 1, EnumSymbol.NONE).setTemp(250).addTraits(LIQUID);
      LYE = new FluidType("LYE", 16772300, 3, 0, 1, EnumSymbol.ACID).addTraits(new FT_Corrosive(40), LIQUID);
      SODIUM_ALUMINATE = new FluidType("SODIUM_ALUMINATE", 16765329, 3, 0, 1, EnumSymbol.ACID).addTraits(new FT_Corrosive(30), LIQUID);
      BAUXITE_SOLUTION = new FluidType("BAUXITE_SOLUTION", 14833167, 3, 0, 3, EnumSymbol.ACID).addTraits(new FT_Corrosive(40), LIQUID, VISCOUS);
      ALUMINA = new FluidType("ALUMINA", 14548991, 0, 0, 0, EnumSymbol.NONE).addTraits(LIQUID);
      AIR = new FluidType("AIR", 15198955, 0, 0, 0, EnumSymbol.NONE).addTraits(GASEOUS);
      CONCRETE = new FluidType("CONCRETE", 10658466, 0, 0, 0, EnumSymbol.NONE).addTraits(LIQUID);
      DHC = new FluidType("DHC", 13807615, 0, 0, 0, EnumSymbol.NONE).addTraits(GASEOUS);
      AIRBLAST = new FluidType("AIRBLAST", 16767706, 0, 3, 0, EnumSymbol.NONE).setTemp(1200).addTraits(GASEOUS);
      FLUE = new FluidType("FLUE", 1250067, 1, 4, 1, EnumSymbol.NONE)
         .addContainers(new Fluids.CD_Gastank(16729413, 16771455))
         .addTraits(
            new FT_Flammable(25000L),
            GASEOUS,
            new FT_Polluting().burn(PollutionHandler.PollutionType.SOOT, 2.0E-4F).release(PollutionHandler.PollutionType.SOOT, 9.999999E-4F)
         );
      TITANIUM_TETRACHLORIDE = new FluidType(156, "TITANIUM_TETRACHLORIDE", 14415766, 3, 0, 2, EnumSymbol.NOWATER)
         .addContainers(new Fluids.CD_Canister(14804297))
         .addTraits(LIQUID);
      File folder = MainRegistry.configHbmDir;
      File customTypes = new File(folder.getAbsolutePath() + File.separatorChar + "hbmFluidTypes.json");
      if (!customTypes.exists()) {
         initDefaultFluids(customTypes);
      }

      readCustomFluids(customTypes);

      for (IFluidRegisterListener listener : additionalListeners) {
         listener.onFluidsLoad();
      }

      metaOrder.add(NONE);
      metaOrder.add(AIR);
      metaOrder.add(AIRBLAST);
      metaOrder.add(WATER);
      metaOrder.add(HEAVYWATER);
      metaOrder.add(HEAVYWATER_HOT);
      metaOrder.add(LAVA);
      metaOrder.add(STEAM);
      metaOrder.add(HOTSTEAM);
      metaOrder.add(SUPERHOTSTEAM);
      metaOrder.add(ULTRAHOTSTEAM);
      metaOrder.add(SPENTSTEAM);
      metaOrder.add(CARBONDIOXIDE);
      metaOrder.add(COOLANT);
      metaOrder.add(COOLANT_HOT);
      metaOrder.add(PERFLUOROMETHYL);
      metaOrder.add(PERFLUOROMETHYL_COLD);
      metaOrder.add(PERFLUOROMETHYL_HOT);
      metaOrder.add(CRYOGEL);
      metaOrder.add(MUG);
      metaOrder.add(MUG_HOT);
      metaOrder.add(BLOOD);
      metaOrder.add(BLOOD_HOT);
      metaOrder.add(SODIUM);
      metaOrder.add(SODIUM_HOT);
      metaOrder.add(LEAD);
      metaOrder.add(LEAD_HOT);
      metaOrder.add(THORIUM_SALT);
      metaOrder.add(THORIUM_SALT_HOT);
      metaOrder.add(THORIUM_SALT_DEPLETED);
      metaOrder.add(HYDROGEN);
      metaOrder.add(DEUTERIUM);
      metaOrder.add(TRITIUM);
      metaOrder.add(HELIUM3);
      metaOrder.add(HELIUM4);
      metaOrder.add(OXYGEN);
      metaOrder.add(XENON);
      metaOrder.add(CHLORINE);
      metaOrder.add(MERCURY);
      metaOrder.add(OIL);
      metaOrder.add(OIL_DS);
      metaOrder.add(CRACKOIL);
      metaOrder.add(CRACKOIL_DS);
      metaOrder.add(COALOIL);
      metaOrder.add(OIL_COKER);
      metaOrder.add(HOTOIL);
      metaOrder.add(HOTOIL_DS);
      metaOrder.add(HOTCRACKOIL);
      metaOrder.add(HOTCRACKOIL_DS);
      metaOrder.add(HEAVYOIL);
      metaOrder.add(HEAVYOIL_VACUUM);
      metaOrder.add(NAPHTHA);
      metaOrder.add(NAPHTHA_DS);
      metaOrder.add(NAPHTHA_CRACK);
      metaOrder.add(NAPHTHA_COKER);
      metaOrder.add(REFORMATE);
      metaOrder.add(LIGHTOIL);
      metaOrder.add(LIGHTOIL_DS);
      metaOrder.add(LIGHTOIL_CRACK);
      metaOrder.add(LIGHTOIL_VACUUM);
      metaOrder.add(BITUMEN);
      metaOrder.add(SMEAR);
      metaOrder.add(HEATINGOIL);
      metaOrder.add(HEATINGOIL_VACUUM);
      metaOrder.add(RECLAIMED);
      metaOrder.add(LUBRICANT);
      metaOrder.add(FLUE);
      metaOrder.add(GAS);
      metaOrder.add(GAS_COKER);
      metaOrder.add(PETROLEUM);
      metaOrder.add(SOURGAS);
      metaOrder.add(LPG);
      metaOrder.add(SYNGAS);
      metaOrder.add(OXYHYDROGEN);
      metaOrder.add(AROMATICS);
      metaOrder.add(UNSATURATEDS);
      metaOrder.add(XYLENE);
      metaOrder.add(REFORMGAS);
      metaOrder.add(DIESEL);
      metaOrder.add(DIESEL_REFORM);
      metaOrder.add(DIESEL_CRACK);
      metaOrder.add(DIESEL_CRACK_REFORM);
      metaOrder.add(KEROSENE);
      metaOrder.add(KEROSENE_REFORM);
      metaOrder.add(PETROIL);
      metaOrder.add(PETROIL_LEADED);
      metaOrder.add(GASOLINE);
      metaOrder.add(GASOLINE_LEADED);
      metaOrder.add(COALGAS);
      metaOrder.add(COALGAS_LEADED);
      metaOrder.add(COALCREOSOTE);
      metaOrder.add(WOODOIL);
      metaOrder.add(BIOGAS);
      metaOrder.add(BIOFUEL);
      metaOrder.add(ETHANOL);
      metaOrder.add(FISHOIL);
      metaOrder.add(SUNFLOWEROIL);
      metaOrder.add(NITAN);
      metaOrder.add(DHC);
      metaOrder.add(BALEFIRE);
      metaOrder.add(SALIENT);
      metaOrder.add(SEEDSLURRY);
      metaOrder.add(COLLOID);
      metaOrder.add(VITRIOL);
      metaOrder.add(SLOP);
      metaOrder.add(IONGEL);
      metaOrder.add(PEROXIDE);
      metaOrder.add(SULFURIC_ACID);
      metaOrder.add(NITRIC_ACID);
      metaOrder.add(SOLVENT);
      metaOrder.add(RADIOSOLVENT);
      metaOrder.add(SCHRABIDIC);
      metaOrder.add(UF6);
      metaOrder.add(PUF6);
      metaOrder.add(SAS3);
      metaOrder.add(PAIN);
      metaOrder.add(DEATH);
      metaOrder.add(WATZ);
      metaOrder.add(REDMUD);
      metaOrder.add(FULLERENE);
      metaOrder.add(EGG);
      metaOrder.add(CHOLESTEROL);
      metaOrder.add(CHLOROCALCITE_SOLUTION);
      metaOrder.add(CHLOROCALCITE_MIX);
      metaOrder.add(CHLOROCALCITE_CLEANED);
      metaOrder.add(POTASSIUM_CHLORIDE);
      metaOrder.add(CALCIUM_CHLORIDE);
      metaOrder.add(CALCIUM_SOLUTION);
      metaOrder.add(SODIUM_ALUMINATE);
      metaOrder.add(BAUXITE_SOLUTION);
      metaOrder.add(ALUMINA);
      metaOrder.add(TITANIUM_TETRACHLORIDE);
      metaOrder.add(CONCRETE);
      metaOrder.add(FRACKSOL);
      metaOrder.add(LYE);
      metaOrder.add(PHOSGENE);
      metaOrder.add(MUSTARDGAS);
      metaOrder.add(ESTRADIOL);
      metaOrder.add(NITROGLYCERIN);
      metaOrder.add(AMAT);
      metaOrder.add(ASCHRAB);
      metaOrder.add(WASTEFLUID);
      metaOrder.add(WASTEGAS);
      metaOrder.add(XPJUICE);
      metaOrder.add(ENDERJUICE);
      metaOrder.add(STELLAR_FLUX);
      metaOrder.add(PLASMA_DT);
      metaOrder.add(PLASMA_HD);
      metaOrder.add(PLASMA_HT);
      metaOrder.add(PLASMA_DH3);
      metaOrder.add(PLASMA_XM);
      metaOrder.add(PLASMA_BF);
      metaOrder.add(SMOKE);
      metaOrder.add(SMOKE_LEADED);
      metaOrder.add(SMOKE_POISON);
      metaOrder.add(PHEROMONE);
      metaOrder.add(PHEROMONE_M);
      renameMapping.put("ACID", PEROXIDE);
      ACID = PEROXIDE;

      for (FluidType custom : customFluids) {
         metaOrder.add(custom);
      }

      for (FluidType custom : foreignFluids) {
         metaOrder.add(custom);
      }

      CHLORINE.addTraits(new FT_Toxin().addEntry(new FT_Toxin.ToxinDirectDamage(ModDamageSource.cloud, 2.0F, 20, ArmorRegistry.HazardClass.GAS_LUNG, false)));
      PHOSGENE.addTraits(new FT_Toxin().addEntry(new FT_Toxin.ToxinDirectDamage(ModDamageSource.cloud, 4.0F, 20, ArmorRegistry.HazardClass.GAS_LUNG, false)));
      MUSTARDGAS.addTraits(
         new FT_Toxin()
            .addEntry(new FT_Toxin.ToxinDirectDamage(ModDamageSource.cloud, 4.0F, 10, ArmorRegistry.HazardClass.GAS_BLISTERING, false))
            .addEntry(
               new FT_Toxin.ToxinEffects(ArmorRegistry.HazardClass.GAS_BLISTERING, true)
                  .add(new PotionEffect(Potion.wither.id, 100, 1), new PotionEffect(Potion.confusion.id, 100, 0))
            )
      );
      ESTRADIOL.addTraits(
         new FT_Toxin().addEntry(new FT_Toxin.ToxinEffects(ArmorRegistry.HazardClass.PARTICLE_FINE, false).add(new PotionEffect(HbmPotion.death.id, 72000, 0)))
      );
      REDMUD.addTraits(
         new FT_Toxin().addEntry(new FT_Toxin.ToxinEffects(ArmorRegistry.HazardClass.GAS_BLISTERING, false).add(new PotionEffect(Potion.wither.id, 600, 2)))
      );
      AIR.addTraits(new FT_Heatable().setEff(FT_Heatable.HeatingType.BOILER, 1.0).addStep(5, 1, AIRBLAST, 1));
      double eff_steam_boil = 1.0;
      double eff_steam_heatex = 0.25;
      WATER.addTraits(
         new FT_Heatable()
            .setEff(FT_Heatable.HeatingType.BOILER, eff_steam_boil)
            .setEff(FT_Heatable.HeatingType.HEATEXCHANGER, eff_steam_heatex)
            .addStep(200, 1, STEAM, 100)
            .addStep(220, 1, HOTSTEAM, 10)
            .addStep(238, 1, SUPERHOTSTEAM, 1)
            .addStep(2500, 10, ULTRAHOTSTEAM, 1)
      );
      double eff_steam_turbine = 1.0;
      double eff_steam_cool = 0.5;
      STEAM.addTraits(
         new FT_Coolable(SPENTSTEAM, 100, 1, 200)
            .setEff(FT_Coolable.CoolingType.TURBINE, eff_steam_turbine)
            .setEff(FT_Coolable.CoolingType.HEATEXCHANGER, eff_steam_cool)
      );
      HOTSTEAM.addTraits(
         new FT_Coolable(STEAM, 1, 10, 2)
            .setEff(FT_Coolable.CoolingType.TURBINE, eff_steam_turbine)
            .setEff(FT_Coolable.CoolingType.HEATEXCHANGER, eff_steam_cool)
      );
      SUPERHOTSTEAM.addTraits(
         new FT_Coolable(HOTSTEAM, 1, 10, 18)
            .setEff(FT_Coolable.CoolingType.TURBINE, eff_steam_turbine)
            .setEff(FT_Coolable.CoolingType.HEATEXCHANGER, eff_steam_cool)
      );
      ULTRAHOTSTEAM.addTraits(
         new FT_Coolable(SUPERHOTSTEAM, 1, 10, 120)
            .setEff(FT_Coolable.CoolingType.TURBINE, eff_steam_turbine)
            .setEff(FT_Coolable.CoolingType.HEATEXCHANGER, eff_steam_cool)
      );
      OIL.addTraits(new FT_Heatable().setEff(FT_Heatable.HeatingType.BOILER, 1.0).setEff(FT_Heatable.HeatingType.HEATEXCHANGER, 1.0).addStep(10, 1, HOTOIL, 1));
      OIL_DS.addTraits(
         new FT_Heatable().setEff(FT_Heatable.HeatingType.BOILER, 1.0).setEff(FT_Heatable.HeatingType.HEATEXCHANGER, 1.0).addStep(10, 1, HOTOIL_DS, 1)
      );
      CRACKOIL.addTraits(
         new FT_Heatable().setEff(FT_Heatable.HeatingType.BOILER, 1.0).setEff(FT_Heatable.HeatingType.HEATEXCHANGER, 1.0).addStep(10, 1, HOTCRACKOIL, 1)
      );
      CRACKOIL_DS.addTraits(
         new FT_Heatable().setEff(FT_Heatable.HeatingType.BOILER, 1.0).setEff(FT_Heatable.HeatingType.HEATEXCHANGER, 1.0).addStep(10, 1, HOTCRACKOIL_DS, 1)
      );
      HOTOIL.addTraits(new FT_Coolable(OIL, 1, 1, 10).setEff(FT_Coolable.CoolingType.HEATEXCHANGER, 1.0));
      HOTOIL_DS.addTraits(new FT_Coolable(OIL_DS, 1, 1, 10).setEff(FT_Coolable.CoolingType.HEATEXCHANGER, 1.0));
      HOTCRACKOIL.addTraits(new FT_Coolable(CRACKOIL, 1, 1, 10).setEff(FT_Coolable.CoolingType.HEATEXCHANGER, 1.0));
      HOTCRACKOIL_DS.addTraits(new FT_Coolable(CRACKOIL_DS, 1, 1, 10).setEff(FT_Coolable.CoolingType.HEATEXCHANGER, 1.0));
      COOLANT.addTraits(
         new FT_Heatable()
            .setEff(FT_Heatable.HeatingType.HEATEXCHANGER, 1.0)
            .setEff(FT_Heatable.HeatingType.PWR, 1.0)
            .setEff(FT_Heatable.HeatingType.ICF, 1.0)
            .addStep(300, 1, COOLANT_HOT, 1)
      );
      COOLANT_HOT.addTraits(new FT_Coolable(COOLANT, 1, 1, 300).setEff(FT_Coolable.CoolingType.HEATEXCHANGER, 1.0));
      PERFLUOROMETHYL_COLD.addTraits(new FT_Heatable().setEff(FT_Heatable.HeatingType.PA, 1.0).addStep(300, 1, PERFLUOROMETHYL, 1));
      PERFLUOROMETHYL.addTraits(
         new FT_Heatable()
            .setEff(FT_Heatable.HeatingType.HEATEXCHANGER, 1.0)
            .setEff(FT_Heatable.HeatingType.PWR, 1.0)
            .setEff(FT_Heatable.HeatingType.ICF, 1.0)
            .addStep(300, 1, PERFLUOROMETHYL_HOT, 1)
      );
      PERFLUOROMETHYL_HOT.addTraits(new FT_Coolable(PERFLUOROMETHYL, 1, 1, 300).setEff(FT_Coolable.CoolingType.HEATEXCHANGER, 1.0));
      MUG.addTraits(
         new FT_Heatable()
            .setEff(FT_Heatable.HeatingType.HEATEXCHANGER, 1.0)
            .setEff(FT_Heatable.HeatingType.PWR, 1.0)
            .setEff(FT_Heatable.HeatingType.ICF, 1.25)
            .addStep(400, 1, MUG_HOT, 1),
         new FT_PWRModerator(1.15)
      );
      MUG_HOT.addTraits(new FT_Coolable(MUG, 1, 1, 400).setEff(FT_Coolable.CoolingType.HEATEXCHANGER, 1.0));
      BLOOD.addTraits(
         new FT_Heatable().setEff(FT_Heatable.HeatingType.HEATEXCHANGER, 1.0).setEff(FT_Heatable.HeatingType.ICF, 1.25).addStep(500, 1, BLOOD_HOT, 1)
      );
      BLOOD_HOT.addTraits(new FT_Coolable(BLOOD, 1, 1, 500).setEff(FT_Coolable.CoolingType.HEATEXCHANGER, 1.0));
      HEAVYWATER.addTraits(new FT_Heatable().setEff(FT_Heatable.HeatingType.PWR, 1.0).addStep(300, 1, HEAVYWATER_HOT, 1), new FT_PWRModerator(1.25));
      HEAVYWATER_HOT.addTraits(new FT_Coolable(HEAVYWATER, 1, 1, 300).setEff(FT_Coolable.CoolingType.HEATEXCHANGER, 1.0));
      SODIUM.addTraits(new FT_Heatable().setEff(FT_Heatable.HeatingType.PWR, 2.5).setEff(FT_Heatable.HeatingType.ICF, 3.0).addStep(400, 1, SODIUM_HOT, 1));
      SODIUM_HOT.addTraits(new FT_Coolable(SODIUM, 1, 1, 400).setEff(FT_Coolable.CoolingType.HEATEXCHANGER, 1.0));
      LEAD.addTraits(
         new FT_Heatable().setEff(FT_Heatable.HeatingType.PWR, 0.75).setEff(FT_Heatable.HeatingType.ICF, 4.0).addStep(800, 1, LEAD_HOT, 1),
         new FT_PWRModerator(0.75)
      );
      LEAD_HOT.addTraits(new FT_Coolable(LEAD, 1, 1, 680).setEff(FT_Coolable.CoolingType.HEATEXCHANGER, 1.0));
      THORIUM_SALT.addTraits(new FT_Heatable().setEff(FT_Heatable.HeatingType.PWR, 1.0).addStep(400, 1, THORIUM_SALT_HOT, 1), new FT_PWRModerator(2.5));
      THORIUM_SALT_HOT.addTraits(new FT_Coolable(THORIUM_SALT_DEPLETED, 1, 1, 400).setEff(FT_Coolable.CoolingType.HEATEXCHANGER, 1.0));
      if (idMapping.size() != metaOrder.size()) {
         throw new IllegalStateException(
            "A severe error has occoured during NTM's fluid registering process! The MetaOrder and Mappings are inconsistent! Mapping size: "
               + idMapping.size()
               + " / MetaOrder size: "
               + metaOrder.size()
         );
      } else {
         long baseline = 100000L;
         double demandVeryLow = 0.5;
         double demandLow = 1.0;
         double demandMedium = 1.5;
         double demandHigh = 2.0;
         double complexityRefinery = 1.1;
         double complexityFraction = 1.05;
         double complexityCracking = 1.25;
         double complexityCoker = 1.25;
         double complexityChemplant = 1.1;
         double complexityLubed = 1.15;
         double complexityLeaded = 1.5;
         double complexityVacuum = 3.0;
         double complexityReform = 2.5;
         double complexityHydro = 2.0;
         double flammabilityLow = 0.25;
         double flammabilityNormal = 1.0;
         double flammabilityHigh = 2.0;
         registerCalculatedFuel(OIL, baseline / 1.0 * flammabilityLow * demandLow, 0.0, null);
         registerCalculatedFuel(OIL_DS, baseline / 1.0 * flammabilityLow * demandLow * complexityHydro, 0.0, null);
         registerCalculatedFuel(CRACKOIL, baseline / 1.0 * flammabilityLow * demandLow * complexityCracking, 0.0, null);
         registerCalculatedFuel(CRACKOIL_DS, baseline / 1.0 * flammabilityLow * demandLow * complexityCracking * complexityHydro, 0.0, null);
         registerCalculatedFuel(OIL_COKER, baseline / 1.0 * flammabilityLow * demandLow * complexityCoker, 0.0, null);
         registerCalculatedFuel(GAS, baseline / 1.0 * flammabilityNormal * demandVeryLow, 1.5, FT_Combustible.FuelGrade.GAS);
         registerCalculatedFuel(GAS_COKER, baseline / 1.0 * flammabilityNormal * demandVeryLow * complexityCoker, 1.5, FT_Combustible.FuelGrade.GAS);
         registerCalculatedFuel(HEAVYOIL, baseline / 0.5 * flammabilityLow * demandLow * complexityRefinery, 1.25, FT_Combustible.FuelGrade.LOW);
         registerCalculatedFuel(
            SMEAR, baseline / 0.35 * flammabilityLow * demandLow * complexityRefinery * complexityFraction, 1.25, FT_Combustible.FuelGrade.LOW
         );
         registerCalculatedFuel(
            RECLAIMED,
            baseline / 0.28 * flammabilityLow * demandLow * complexityRefinery * complexityFraction * complexityChemplant,
            1.25,
            FT_Combustible.FuelGrade.LOW
         );
         registerCalculatedFuel(
            PETROIL,
            baseline / 0.28 * flammabilityLow * demandLow * complexityRefinery * complexityFraction * complexityChemplant * complexityLubed,
            1.5,
            FT_Combustible.FuelGrade.MEDIUM
         );
         registerCalculatedFuel(
            PETROIL_LEADED,
            baseline / 0.28 * flammabilityLow * demandLow * complexityRefinery * complexityFraction * complexityChemplant * complexityLubed * complexityLeaded,
            1.5,
            FT_Combustible.FuelGrade.MEDIUM
         );
         registerCalculatedFuel(
            HEATINGOIL,
            baseline / 0.31 * flammabilityNormal * demandLow * complexityRefinery * complexityFraction * complexityFraction,
            1.25,
            FT_Combustible.FuelGrade.LOW
         );
         registerCalculatedFuel(NAPHTHA, baseline / 0.25 * flammabilityLow * demandLow * complexityRefinery, 1.5, FT_Combustible.FuelGrade.MEDIUM);
         registerCalculatedFuel(
            NAPHTHA_DS, baseline / 0.25 * flammabilityLow * demandLow * complexityRefinery * complexityHydro, 1.5, FT_Combustible.FuelGrade.MEDIUM
         );
         registerCalculatedFuel(
            NAPHTHA_CRACK, baseline / 0.4 * flammabilityLow * demandLow * complexityRefinery * complexityCracking, 1.5, FT_Combustible.FuelGrade.MEDIUM
         );
         registerCalculatedFuel(NAPHTHA_COKER, baseline / 0.25 * flammabilityLow * demandLow * complexityCoker, 1.5, FT_Combustible.FuelGrade.MEDIUM);
         registerCalculatedFuel(
            GASOLINE, baseline / 0.2 * flammabilityNormal * demandLow * complexityRefinery * complexityChemplant, 2.5, FT_Combustible.FuelGrade.HIGH
         );
         registerCalculatedFuel(
            GASOLINE_LEADED,
            baseline / 0.2 * flammabilityNormal * demandLow * complexityRefinery * complexityChemplant * complexityLeaded,
            2.5,
            FT_Combustible.FuelGrade.HIGH
         );
         registerCalculatedFuel(
            DIESEL, baseline / 0.21 * flammabilityNormal * demandLow * complexityRefinery * complexityFraction, 2.5, FT_Combustible.FuelGrade.HIGH
         );
         registerCalculatedFuel(
            DIESEL_CRACK,
            baseline / 0.28 * flammabilityNormal * demandLow * complexityRefinery * complexityCracking * complexityFraction,
            2.5,
            FT_Combustible.FuelGrade.HIGH
         );
         registerCalculatedFuel(LIGHTOIL, baseline / 0.15 * flammabilityNormal * demandHigh * complexityRefinery, 1.5, FT_Combustible.FuelGrade.MEDIUM);
         registerCalculatedFuel(
            LIGHTOIL_DS, baseline / 0.15 * flammabilityNormal * demandHigh * complexityRefinery * complexityHydro, 1.5, FT_Combustible.FuelGrade.MEDIUM
         );
         registerCalculatedFuel(
            LIGHTOIL_CRACK, baseline / 0.3 * flammabilityNormal * demandHigh * complexityRefinery * complexityCracking, 1.5, FT_Combustible.FuelGrade.MEDIUM
         );
         registerCalculatedFuel(
            KEROSENE, baseline / 0.09 * flammabilityNormal * demandHigh * complexityRefinery * complexityFraction, 1.5, FT_Combustible.FuelGrade.AERO
         );
         registerCalculatedFuel(PETROLEUM, baseline / 0.1 * flammabilityNormal * demandMedium * complexityRefinery, 1.5, FT_Combustible.FuelGrade.GAS);
         registerCalculatedFuel(AROMATICS, baseline / 0.15 * flammabilityLow * demandHigh * complexityRefinery * complexityCracking, 0.0, null);
         registerCalculatedFuel(UNSATURATEDS, baseline / 0.15 * flammabilityHigh * demandHigh * complexityRefinery * complexityCracking, 0.0, null);
         registerCalculatedFuel(
            LPG, baseline / 0.1 * flammabilityNormal * demandMedium * complexityRefinery * complexityChemplant, 2.5, FT_Combustible.FuelGrade.HIGH
         );
         registerCalculatedFuel(NITAN, KEROSENE.getTrait(FT_Flammable.class).getHeatEnergy() * 25L, 2.5, FT_Combustible.FuelGrade.HIGH);
         registerCalculatedFuel(BALEFIRE, KEROSENE.getTrait(FT_Flammable.class).getHeatEnergy() * 100L, 2.5, FT_Combustible.FuelGrade.HIGH);
         registerCalculatedFuel(HEAVYOIL_VACUUM, baseline / 0.4 * flammabilityLow * demandLow * complexityVacuum, 1.25, FT_Combustible.FuelGrade.LOW);
         registerCalculatedFuel(REFORMATE, baseline / 0.25 * flammabilityNormal * demandHigh * complexityVacuum, 2.5, FT_Combustible.FuelGrade.HIGH);
         registerCalculatedFuel(LIGHTOIL_VACUUM, baseline / 0.2 * flammabilityNormal * demandHigh * complexityVacuum, 1.5, FT_Combustible.FuelGrade.MEDIUM);
         registerCalculatedFuel(SOURGAS, baseline / 0.15 * flammabilityLow * demandVeryLow * complexityVacuum, 0.0, null);
         registerCalculatedFuel(
            XYLENE, baseline / 0.15 * flammabilityNormal * demandMedium * complexityVacuum * complexityFraction, 2.5, FT_Combustible.FuelGrade.HIGH
         );
         registerCalculatedFuel(
            HEATINGOIL_VACUUM, baseline / 0.24 * flammabilityNormal * demandLow * complexityVacuum * complexityFraction, 1.25, FT_Combustible.FuelGrade.LOW
         );
         registerCalculatedFuel(DIESEL_REFORM, DIESEL.getTrait(FT_Flammable.class).getHeatEnergy() * complexityReform, 2.5, FT_Combustible.FuelGrade.HIGH);
         registerCalculatedFuel(
            DIESEL_CRACK_REFORM, DIESEL_CRACK.getTrait(FT_Flammable.class).getHeatEnergy() * complexityReform, 2.5, FT_Combustible.FuelGrade.HIGH
         );
         registerCalculatedFuel(KEROSENE_REFORM, KEROSENE.getTrait(FT_Flammable.class).getHeatEnergy() * complexityReform, 1.5, FT_Combustible.FuelGrade.AERO);
         registerCalculatedFuel(
            REFORMGAS, baseline / 0.06 * flammabilityHigh * demandLow * complexityVacuum * complexityFraction, 1.5, FT_Combustible.FuelGrade.GAS
         );
         int coalHeat = 400000;
         registerCalculatedFuel(COALOIL, coalHeat * 10 * flammabilityLow * demandLow * complexityChemplant, 0.0, null);
         long coaloil = COALOIL.getTrait(FT_Flammable.class).getHeatEnergy();
         registerCalculatedFuel(
            COALGAS, coaloil / 0.3 * flammabilityNormal * demandMedium * complexityChemplant * complexityFraction, 1.5, FT_Combustible.FuelGrade.MEDIUM
         );
         registerCalculatedFuel(
            COALGAS_LEADED,
            coaloil / 0.3 * flammabilityNormal * demandMedium * complexityChemplant * complexityFraction * complexityLeaded,
            1.5,
            FT_Combustible.FuelGrade.MEDIUM
         );
         registerCalculatedFuel(ETHANOL, 275000.0, 2.5, FT_Combustible.FuelGrade.HIGH);
         registerCalculatedFuel(BIOGAS, 250000.0 * flammabilityLow, 1.25, FT_Combustible.FuelGrade.GAS);
         registerCalculatedFuel(BIOFUEL, 500000.0, 2.5, FT_Combustible.FuelGrade.HIGH);
         registerCalculatedFuel(WOODOIL, 110000.0, 0.0, null);
         registerCalculatedFuel(COALCREOSOTE, 250000.0, 0.0, null);
         registerCalculatedFuel(FISHOIL, 75000.0, 0.0, null);
         registerCalculatedFuel(SUNFLOWEROIL, 50000.0, 0.0, null);
         registerCalculatedFuel(SOLVENT, 100000.0, 0.0, null);
         registerCalculatedFuel(RADIOSOLVENT, 150000.0, 0.0, null);
         registerCalculatedFuel(SYNGAS, coalHeat * 10 * flammabilityLow * demandLow * complexityChemplant * 1.5, 1.25, FT_Combustible.FuelGrade.GAS);
         registerCalculatedFuel(OXYHYDROGEN, 5000.0, 3.0, FT_Combustible.FuelGrade.GAS);
         File config = new File(folder.getAbsolutePath() + File.separatorChar + "hbmFluidTraits.json");
         File template = new File(folder.getAbsolutePath() + File.separatorChar + "_hbmFluidTraits.json");
         if (!config.exists()) {
            writeDefaultTraits(template);
         } else {
            readTraits(config);
         }
      }
   }

   private static void initDefaultFluids(File file) {
      try {
         JsonWriter writer = new JsonWriter(new FileWriter(file));
         writer.setIndent("  ");
         writer.beginObject();
         writer.name("CUSTOM_DEMO").beginObject();
         writer.name("name").value("Custom Fluid Demo");
         writer.name("id").value(1000L);
         writer.name("color").value(16711680L);
         writer.name("tint").value(16711680L);
         writer.name("p").value(1L).name("f").value(2L).name("r").value(0L);
         writer.name("symbol").value(EnumSymbol.OXIDIZER.name());
         writer.name("texture").value("custom_water");
         writer.name("temperature").value(20L);
         writer.endObject();
         writer.endObject();
         writer.close();
      } catch (IOException var2) {
         var2.printStackTrace();
      }
   }

   private static void readCustomFluids(File file) {
      try {
         JsonObject json = (JsonObject)gson.fromJson(new InputStreamReader(Files.newInputStream(file.toPath()), StandardCharsets.UTF_8), JsonObject.class);

         for (Entry<String, JsonElement> entry : json.entrySet()) {
            JsonObject obj = (JsonObject)entry.getValue();
            String name = entry.getKey();
            int id = obj.get("id").getAsInt();
            String displayName = obj.get("name").getAsString();
            int color = obj.get("color").getAsInt();
            int tint = obj.get("tint").getAsInt();
            int p = obj.get("p").getAsInt();
            int f = obj.get("f").getAsInt();
            int r = obj.get("r").getAsInt();
            EnumSymbol symbol = obj.has("symbol") ? EnumSymbol.valueOf(obj.get("symbol").getAsString()) : EnumSymbol.NONE;
            String texture = obj.get("texture").getAsString();
            int temperature = obj.get("temperature").getAsInt();
            FluidType type = fluidMigration.get(name);
            if (type == null) {
               type = new FluidType(name, color, p, f, r, symbol, texture, tint, id, displayName).setTemp(temperature);
            } else {
               type.setupCustom(name, color, p, f, r, symbol, texture, tint, id, displayName).setTemp(temperature);
            }

            customFluids.add(type);
         }
      } catch (Exception var17) {
         var17.printStackTrace();
      }
   }

   private static void writeDefaultTraits(File file) {
      try {
         JsonWriter writer = new JsonWriter(new FileWriter(file));
         writer.setIndent("  ");
         writer.beginObject();

         for (FluidType type : metaOrder) {
            writer.name(type.getName()).beginObject();

            for (Entry<Class<? extends FluidTrait>, FluidTrait> entry : type.traits.entrySet()) {
               writer.name((String)FluidTrait.traitNameMap.inverse().get(entry.getKey())).beginObject();
               entry.getValue().serializeJSON(writer);
               writer.endObject();
            }

            writer.endObject();
         }

         writer.endObject();
         writer.close();
      } catch (IOException var6) {
         var6.printStackTrace();
      }
   }

   private static void readTraits(File config) {
      try {
         JsonObject json = (JsonObject)gson.fromJson(new FileReader(config), JsonObject.class);

         for (FluidType type : metaOrder) {
            JsonElement element = json.get(type.getName());
            if (element != null) {
               type.traits.clear();
               JsonObject obj = element.getAsJsonObject();

               for (Entry<String, JsonElement> entry : obj.entrySet()) {
                  Class<? extends FluidTrait> traitClass = (Class<? extends FluidTrait>)FluidTrait.traitNameMap.get(entry.getKey());

                  try {
                     FluidTrait trait = traitClass.newInstance();
                     trait.deserializeJSON(entry.getValue().getAsJsonObject());
                     type.addTraits(trait);
                  } catch (Exception var10) {
                     var10.printStackTrace();
                  }
               }
            }
         }
      } catch (Exception var11) {
         var11.printStackTrace();
      }
   }

   public static void reloadFluids() {
      File folder = MainRegistry.configHbmDir;
      File customTypes = new File(folder.getAbsolutePath() + File.separatorChar + "hbmFluidTypes.json");
      if (!customTypes.exists()) {
         initDefaultFluids(customTypes);
      }

      for (FluidType type : customFluids) {
         fluidMigration.put(type.getName(), type);
         idMapping.remove(type.getID());
         registerOrder.remove(type);
         nameMapping.remove(type.getName());
         metaOrder.remove(type);
      }

      customFluids.clear();

      for (FluidType type : foreignFluids) {
         fluidMigration.put(type.getName(), type);
         idMapping.remove(type.getID());
         registerOrder.remove(type);
         nameMapping.remove(type.getName());
         metaOrder.remove(type);
      }

      foreignFluids.clear();
      readCustomFluids(customTypes);

      for (FluidType custom : customFluids) {
         metaOrder.add(custom);
      }

      File config = new File(MainRegistry.configHbmDir.getAbsolutePath() + File.separatorChar + "hbmFluidTraits.json");
      File template = new File(MainRegistry.configHbmDir.getAbsolutePath() + File.separatorChar + "_hbmFluidTraits.json");
      if (!config.exists()) {
         writeDefaultTraits(template);
      } else {
         readTraits(config);
      }

      for (IFluidRegisterListener listener : additionalListeners) {
         listener.onFluidsLoad();
      }

      for (FluidType custom : foreignFluids) {
         metaOrder.add(custom);
      }
   }

   private static void registerCalculatedFuel(FluidType type, double base, double combustMult, FT_Combustible.FuelGrade grade) {
      long flammable = (long)base;
      long combustible = (long)(base * combustMult);
      flammable = round(flammable);
      combustible = round(combustible);
      type.addTraits(new FT_Flammable(flammable));
      if (combustible > 0L && grade != null) {
         type.addTraits(new FT_Combustible(grade, combustible));
      }
   }

   private static long round(long l) {
      if (l > 10000000L) {
         return l - l % 100000L;
      } else if (l > 1000000L) {
         return l - l % 10000L;
      } else if (l > 100000L) {
         return l - l % 1000L;
      } else if (l > 10000L) {
         return l - l % 100L;
      } else {
         return l > 1000L ? l - l % 10L : l;
      }
   }

   protected static int registerSelf(FluidType fluid) {
      int id = idMapping.size();
      idMapping.put(id, fluid);
      registerOrder.add(fluid);
      nameMapping.put(fluid.getName(), fluid);
      return id;
   }

   protected static void register(FluidType fluid, int id) {
      idMapping.put(id, fluid);
      registerOrder.add(fluid);
      nameMapping.put(fluid.getName(), fluid);
   }

   public static FluidType fromID(int id) {
      FluidType fluid = idMapping.get(id);
      if (fluid == null) {
         fluid = NONE;
      }

      return fluid;
   }

   public static FluidType fromName(String name) {
      FluidType fluid = nameMapping.get(name);
      if (fluid == null) {
         fluid = NONE;
      }

      return fluid;
   }

   public static FluidType fromNameCompat(String name) {
      if (renameMapping.containsKey(name)) {
         FluidType fluid = (FluidType)renameMapping.get(name);
         if (fluid == null) {
            fluid = NONE;
         }

         return fluid;
      } else {
         return fromName(name);
      }
   }

   public static String toNameCompat(FluidType type) {
      if (renameMapping.containsValue(type)) {
         String name = (String)renameMapping.inverse().get(type);
         if (name == null) {
            name = NONE.getName();
         }

         return name;
      } else {
         return type.getName();
      }
   }

   public static FluidType[] getAll() {
      return getInOrder(false);
   }

   public static FluidType[] getInNiceOrder() {
      return getInOrder(true);
   }

   private static FluidType[] getInOrder(boolean nice) {
      FluidType[] all = new FluidType[idMapping.size()];

      for (int i = 0; i < all.length; i++) {
         FluidType type = nice ? metaOrder.get(i) : registerOrder.get(i);
         if (type == null) {
            throw new IllegalStateException("A severe error has occoured with NTM's fluid system! Fluid of the ID " + i + " has returned NULL in the registry!");
         }

         all[i] = type;
      }

      return all;
   }

   public static boolean isSmoke(FluidType type) {
      return type == SMOKE || type == SMOKE_POISON || type == SMOKE_LEADED;
   }

   public static class CD_Canister {
      public int color;

      public CD_Canister(int color) {
         this.color = color;
      }
   }

   public static class CD_Gastank {
      public int bottleColor;
      public int labelColor;

      public CD_Gastank(int bottle, int label) {
         this.bottleColor = bottle;
         this.labelColor = label;
      }
   }
}

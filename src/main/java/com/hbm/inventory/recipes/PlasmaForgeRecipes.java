package com.hbm.inventory.recipes;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.stream.JsonWriter;
import com.hbm.blocks.ModBlocks;
import com.hbm.blocks.machine.BlockICFLaserComponent;
import com.hbm.inventory.FluidStack;
import com.hbm.inventory.OreDictManager;
import com.hbm.inventory.RecipesCommon;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.material.Mats;
import com.hbm.inventory.recipes.loader.GenericRecipe;
import com.hbm.inventory.recipes.loader.GenericRecipes;
import com.hbm.items.ItemEnums;
import com.hbm.items.ItemGenericPart;
import com.hbm.items.ModItems;
import com.hbm.items.machine.ItemBatteryPack;
import com.hbm.items.machine.ItemCircuit;
import com.hbm.items.machine.ItemDrive;
import com.hbm.items.machine.ItemFluidIcon;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import net.minecraft.item.ItemStack;

public class PlasmaForgeRecipes extends GenericRecipes<PlasmaForgeRecipe> {
   public static final PlasmaForgeRecipes INSTANCE = new PlasmaForgeRecipes();

   @Override
   public int inputItemLimit() {
      return 12;
   }

   @Override
   public int inputFluidLimit() {
      return 1;
   }

   @Override
   public int outputItemLimit() {
      return 1;
   }

   @Override
   public int outputFluidLimit() {
      return 0;
   }

   @Override
   public String getFileName() {
      return "hbmPlasmaForge.json";
   }

   public PlasmaForgeRecipe instantiateRecipe(String name) {
      return new PlasmaForgeRecipe(name);
   }

   @Override
   public void registerDefaults() {
      String autoPlate = "autoswitch.weldPlates";
      this.register(
         (PlasmaForgeRecipe)new PlasmaForgeRecipe("plsm.plateeuphemium")
            .setInputEnergy(1000000L)
            .setup(600, 10000000L)
            .outputItems(new ItemStack(ModItems.plate_euphemium, 4))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.EUPH.ingot(), 4),
               new RecipesCommon.OreDictStack(OreDictManager.AT.dust(), 3),
               new RecipesCommon.OreDictStack(OreDictManager.BI.dust(), 1),
               new RecipesCommon.OreDictStack(OreDictManager.VOLCANIC.gem(), 1),
               new RecipesCommon.OreDictStack(OreDictManager.OSMIRIDIUM.ingot())
            )
      );
      this.register(
         (PlasmaForgeRecipe)new PlasmaForgeRecipe("plsm.platednt")
            .setInputEnergy(1000000L)
            .setup(600, 10000000L)
            .outputItems(new ItemStack(ModItems.plate_dineutronium, 4))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.DNT.ingot(), 4),
               new RecipesCommon.ComparableStack(ModItems.powder_spark_mix, 2),
               new RecipesCommon.OreDictStack(OreDictManager.DESH.ingot(), 1)
            )
      );
      this.register(
         (PlasmaForgeRecipe)new PlasmaForgeRecipe("plsm.hde")
            .setInputEnergy(10000000L)
            .setup(600, 25000000L)
            .outputItems(OreDictManager.DictFrame.fromOne(ModItems.part_generic, ItemGenericPart.EnumPartType.HDE))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.ANY_BISMOIDBRONZE.plateCast(), 2),
               new RecipesCommon.OreDictStack(OreDictManager.CMB.plateWelded(), 1),
               new RecipesCommon.ComparableStack(ModItems.ingot_cft)
            )
            .inputFluids(new FluidStack(Fluids.STELLAR_FLUX, 4000))
      );
      this.register(
         (PlasmaForgeRecipe)new PlasmaForgeRecipe("plsm.exsteelplating")
            .setInputEnergy(1000000L)
            .setup(40, 100000L)
            .outputItems(new ItemStack(ModItems.item_expensive, 1, ItemEnums.EnumExpensiveType.STEEL_PLATING.ordinal()))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.plateCast(), 4),
               new RecipesCommon.OreDictStack(OreDictManager.TI.plate(), 4),
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.bolt(), 16)
            )
      );
      this.register(
         (PlasmaForgeRecipe)new PlasmaForgeRecipe("plsm.exheavyframe")
            .setInputEnergy(1000000L)
            .setup(120, 100000L)
            .outputItems(new ItemStack(ModItems.item_expensive, 1, ItemEnums.EnumExpensiveType.HEAVY_FRAME.ordinal()))
            .inputItems(
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 3, ItemEnums.EnumExpensiveType.STEEL_PLATING),
               new RecipesCommon.OreDictStack(OreDictManager.ANY_PLASTIC.ingot(), 8),
               new RecipesCommon.OreDictStack(OreDictManager.CU.plateWelded(), 4),
               new RecipesCommon.OreDictStack(OreDictManager.DESH.ingot(), 1),
               new RecipesCommon.OreDictStack(OreDictManager.DURA.bolt(), 32)
            )
      );
      this.register(
         (PlasmaForgeRecipe)new PlasmaForgeRecipe("plsm.excircuit")
            .setInputEnergy(1000000L)
            .setup(80, 100000L)
            .outputItems(new ItemStack(ModItems.item_expensive, 1, ItemEnums.EnumExpensiveType.CIRCUIT.ordinal()))
            .inputItems(
               new RecipesCommon.ComparableStack(ModItems.circuit, 12, ItemCircuit.EnumCircuitType.BASIC),
               new RecipesCommon.ComparableStack(ModItems.circuit, 8, ItemCircuit.EnumCircuitType.CAPACITOR),
               new RecipesCommon.OreDictStack(OreDictManager.RUBBER.ingot(), 4)
            )
            .inputFluids(new FluidStack(Fluids.SULFURIC_ACID, 1000))
      );
      this.register(
         (PlasmaForgeRecipe)new PlasmaForgeRecipe("plsm.exleadplating")
            .setInputEnergy(1000000L)
            .setup(80, 100000L)
            .outputItems(new ItemStack(ModItems.item_expensive, 1, ItemEnums.EnumExpensiveType.LEAD_PLATING.ordinal()))
            .inputItems(
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 2, ItemEnums.EnumExpensiveType.STEEL_PLATING),
               new RecipesCommon.OreDictStack(OreDictManager.PB.plateCast(), 8),
               new RecipesCommon.OreDictStack(OreDictManager.B.ingot(), 2),
               new RecipesCommon.OreDictStack(OreDictManager.W.bolt(), 32)
            )
            .inputFluids(new FluidStack(Fluids.LUBRICANT, 1000))
      );
      this.register(
         (PlasmaForgeRecipe)new PlasmaForgeRecipe("plsm.exferroplating")
            .setInputEnergy(1000000L)
            .setup(240, 100000L)
            .outputItems(new ItemStack(ModItems.item_expensive, 1, ItemEnums.EnumExpensiveType.FERRO_PLATING.ordinal()))
            .inputItems(
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 3, ItemEnums.EnumExpensiveType.LEAD_PLATING),
               new RecipesCommon.OreDictStack(OreDictManager.FERRO.plateCast(), 4),
               new RecipesCommon.OreDictStack(OreDictManager.ANY_RESISTANTALLOY.ingot(), 4)
            )
            .inputFluids(new FluidStack(Fluids.UNSATURATEDS, 1000))
      );
      this.register(
         (PlasmaForgeRecipe)new PlasmaForgeRecipe("plsm.excomputer")
            .setInputEnergy(1000000L)
            .setup(240, 100000L)
            .outputItems(new ItemStack(ModItems.item_expensive, 1, ItemEnums.EnumExpensiveType.COMPUTER.ordinal()))
            .inputItems(
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 3, ItemEnums.EnumExpensiveType.CIRCUIT),
               new RecipesCommon.ComparableStack(ModItems.circuit, 4, ItemCircuit.EnumCircuitType.CONTROLLER),
               new RecipesCommon.ComparableStack(ModItems.circuit, 4, ItemCircuit.EnumCircuitType.CAPACITOR_BOARD),
               new RecipesCommon.ComparableStack(ModBlocks.glass_quartz, 8)
            )
            .inputFluids(new FluidStack(Fluids.PERFLUOROMETHYL, 2000))
      );
      this.register(
         (PlasmaForgeRecipe)new PlasmaForgeRecipe("plsm.bronzetubes")
            .setInputEnergy(10000000L)
            .setup(600, 1000000L)
            .outputItems(new ItemStack(ModItems.item_expensive, 1, ItemEnums.EnumExpensiveType.BRONZE_TUBES.ordinal()))
            .inputItems(
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 3, ItemEnums.EnumExpensiveType.HEAVY_FRAME),
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 1, ItemEnums.EnumExpensiveType.FERRO_PLATING),
               new RecipesCommon.OreDictStack(OreDictManager.ANY_BISMOIDBRONZE.plateCast(), 4),
               new RecipesCommon.OreDictStack(OreDictManager.ZR.plateWelded(), 1)
            )
            .inputFluids(new FluidStack(Fluids.PERFLUOROMETHYL_COLD, 4000))
            .outputFluids(new FluidStack(Fluids.PERFLUOROMETHYL, 4000))
      );
      this.register(
         (PlasmaForgeRecipe)new PlasmaForgeRecipe("plsm.explastic")
            .setInputEnergy(1000000L)
            .setup(120, 100000L)
            .outputItems(new ItemStack(ModItems.item_expensive, 1, ItemEnums.EnumExpensiveType.PLASTIC.ordinal()))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.ANY_HARDPLASTIC.ingot(), 4),
               new RecipesCommon.OreDictStack(OreDictManager.ANY_PLASTIC.ingot(), 16),
               new RecipesCommon.OreDictStack(OreDictManager.RUBBER.ingot(), 8)
            )
            .inputFluids(new FluidStack(Fluids.SOLVENT, 1000))
      );
      this.register(
         (PlasmaForgeRecipe)new PlasmaForgeRecipe("plsm.exgold")
            .setInputEnergy(1000000L)
            .setup(120, 100000L)
            .outputItems(new ItemStack(ModItems.item_expensive, 1, ItemEnums.EnumExpensiveType.GOLD_DUST.ordinal()))
            .inputItems(new RecipesCommon.OreDictStack(OreDictManager.GOLD.dust(), 64), new RecipesCommon.OreDictStack(OreDictManager.GOLD.dust(), 64))
      );
      this.register(
         (PlasmaForgeRecipe)new PlasmaForgeRecipe("plsm.cmbtubes")
            .setInputEnergy(12500000L)
            .setup(6000, 10000000L)
            .outputItems(new ItemStack(ModItems.item_expensive, 1, ItemEnums.EnumExpensiveType.CMB_TUBES.ordinal()))
            .inputItems(
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 3, ItemEnums.EnumExpensiveType.BRONZE_TUBES),
               new RecipesCommon.OreDictStack(OreDictManager.CMB.plateCast(), 4),
               new RecipesCommon.ComparableStack(ModItems.powder_chlorophyte, 12)
            )
            .inputFluids(new FluidStack(Fluids.REFORMGAS, 4000))
      );
      this.register(
         (PlasmaForgeRecipe)new PlasmaForgeRecipe("plsm.weldiron")
            .setInputEnergy(500000L)
            .setup(50, 100L)
            .outputItems(new ItemStack(ModItems.plate_welded, 1, Mats.MAT_IRON.id))
            .inputItems(new RecipesCommon.OreDictStack(OreDictManager.IRON.plateCast(), 2))
            .setGroup(autoPlate, this)
      );
      this.register(
         (PlasmaForgeRecipe)new PlasmaForgeRecipe("plsm.weldsteel")
            .setInputEnergy(500000L)
            .setup(50, 500L)
            .outputItems(new ItemStack(ModItems.plate_welded, 1, Mats.MAT_STEEL.id))
            .inputItems(new RecipesCommon.OreDictStack(OreDictManager.STEEL.plateCast(), 2))
            .setGroup(autoPlate, this)
      );
      this.register(
         (PlasmaForgeRecipe)new PlasmaForgeRecipe("plsm.weldcopper")
            .setInputEnergy(500000L)
            .setup(50, 1000L)
            .outputItems(new ItemStack(ModItems.plate_welded, 1, Mats.MAT_COPPER.id))
            .inputItems(new RecipesCommon.OreDictStack(OreDictManager.CU.plateCast(), 2))
            .setGroup(autoPlate, this)
      );
      this.register(
         (PlasmaForgeRecipe)new PlasmaForgeRecipe("plsm.weldtitanium")
            .setInputEnergy(500000L)
            .setup(300, 50000L)
            .outputItems(new ItemStack(ModItems.plate_welded, 1, Mats.MAT_TITANIUM.id))
            .inputItems(new RecipesCommon.OreDictStack(OreDictManager.TI.plateCast(), 2))
            .setGroup(autoPlate, this)
      );
      this.register(
         (PlasmaForgeRecipe)new PlasmaForgeRecipe("plsm.weldzirconium")
            .setInputEnergy(500000L)
            .setup(300, 10000L)
            .outputItems(new ItemStack(ModItems.plate_welded, 1, Mats.MAT_ZIRCONIUM.id))
            .inputItems(new RecipesCommon.OreDictStack(OreDictManager.ZR.plateCast(), 2))
            .setGroup(autoPlate, this)
      );
      this.register(
         (PlasmaForgeRecipe)new PlasmaForgeRecipe("plsm.weldaluminium")
            .setInputEnergy(500000L)
            .setup(150, 10000L)
            .outputItems(new ItemStack(ModItems.plate_welded, 1, Mats.MAT_ALUMINIUM.id))
            .inputItems(new RecipesCommon.OreDictStack(OreDictManager.AL.plateCast(), 2))
            .setGroup(autoPlate, this)
      );
      this.register(
         (PlasmaForgeRecipe)new PlasmaForgeRecipe("plsm.weldtcalloy")
            .setInputEnergy(500000L)
            .setup(600, 1000000L)
            .outputItems(new ItemStack(ModItems.plate_welded, 1, Mats.MAT_TCALLOY.id))
            .inputItems(new RecipesCommon.OreDictStack(OreDictManager.TCALLOY.plateCast(), 2))
            .inputFluids(new FluidStack(Fluids.OXYGEN, 1000))
            .setGroup(autoPlate, this)
      );
      this.register(
         (PlasmaForgeRecipe)new PlasmaForgeRecipe("plsm.weldcdalloy")
            .setInputEnergy(500000L)
            .setup(600, 1000000L)
            .outputItems(new ItemStack(ModItems.plate_welded, 1, Mats.MAT_CDALLOY.id))
            .inputItems(new RecipesCommon.OreDictStack(OreDictManager.CDALLOY.plateCast(), 2))
            .inputFluids(new FluidStack(Fluids.OXYGEN, 1000))
            .setGroup(autoPlate, this)
      );
      this.register(
         (PlasmaForgeRecipe)new PlasmaForgeRecipe("plsm.weldtungsten")
            .setInputEnergy(500000L)
            .setup(600, 250000L)
            .outputItems(new ItemStack(ModItems.plate_welded, 1, Mats.MAT_TUNGSTEN.id))
            .inputItems(new RecipesCommon.OreDictStack(OreDictManager.W.plateCast(), 2))
            .inputFluids(new FluidStack(Fluids.OXYGEN, 1000))
            .setGroup(autoPlate, this)
      );
      this.register(
         (PlasmaForgeRecipe)new PlasmaForgeRecipe("plsm.weldcmb")
            .setInputEnergy(500000L)
            .setup(600, 10000000L)
            .outputItems(new ItemStack(ModItems.plate_welded, 1, Mats.MAT_CMB.id))
            .inputItems(new RecipesCommon.OreDictStack(OreDictManager.CMB.plateCast(), 2))
            .inputFluids(new FluidStack(Fluids.REFORMGAS, 1000))
            .setGroup(autoPlate, this)
      );
      this.register(
         (PlasmaForgeRecipe)new PlasmaForgeRecipe("plsm.weldosmiridium")
            .setInputEnergy(500000L)
            .setup(3000, 50000000L)
            .outputItems(new ItemStack(ModItems.plate_welded, 1, Mats.MAT_OSMIRIDIUM.id))
            .inputItems(new RecipesCommon.OreDictStack(OreDictManager.OSMIRIDIUM.plateCast(), 2))
            .inputFluids(new FluidStack(Fluids.REFORMGAS, 16000))
            .setGroup(autoPlate, this)
      );
      this.register(
         (PlasmaForgeRecipe)new PlasmaForgeRecipe("plsm.fusionvessel")
            .setInputEnergy(3000000L)
            .setup(1200, 2000000L)
            .outputItems(new ItemStack(ModBlocks.fusion_torus))
            .inputItems(
               new RecipesCommon.ComparableStack(ModBlocks.fusion_component, 64, 0),
               new RecipesCommon.ComparableStack(ModBlocks.fusion_component, 64, 0),
               new RecipesCommon.ComparableStack(ModBlocks.fusion_component, 64, 0),
               new RecipesCommon.ComparableStack(ModBlocks.fusion_component, 64, 0),
               new RecipesCommon.ComparableStack(ModBlocks.fusion_component, 64, 0),
               new RecipesCommon.ComparableStack(ModBlocks.fusion_component, 64, 0),
               new RecipesCommon.ComparableStack(ModBlocks.fusion_component, 64, 3),
               new RecipesCommon.ComparableStack(ModBlocks.fusion_component, 64, 3),
               new RecipesCommon.ComparableStack(ModBlocks.fusion_component, 64, 3),
               new RecipesCommon.ComparableStack(ModBlocks.fusion_component, 64, 2),
               new RecipesCommon.ComparableStack(ModBlocks.fusion_component, 64, 2),
               new RecipesCommon.ComparableStack(ModItems.circuit, 4, ItemCircuit.EnumCircuitType.QUANTUM)
            )
            .setPools528("528.chlorophyte")
      );
      this.register(
         (PlasmaForgeRecipe)new PlasmaForgeRecipe("plsm.icfcell")
            .setInputEnergy(1000000L)
            .setup(800, 10000000L)
            .outputItems(new ItemStack(ModBlocks.icf_laser_component, 1, BlockICFLaserComponent.EnumICFPart.CELL.ordinal()))
            .inputItems(
               new RecipesCommon.ComparableStack(ModItems.ingot_cft, 2),
               new RecipesCommon.OreDictStack(OreDictManager.ANY_BISMOIDBRONZE.plateCast(), 4),
               new RecipesCommon.ComparableStack(ModBlocks.glass_quartz, 16)
            )
            .inputItemsEx(
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 1, ItemEnums.EnumExpensiveType.CMB_TUBES),
               new RecipesCommon.ComparableStack(ModItems.ingot_cft, 8),
               new RecipesCommon.ComparableStack(ModBlocks.glass_quartz, 16)
            )
            .setPools528("528.chlorophyte")
      );
      this.register(
         (PlasmaForgeRecipe)new PlasmaForgeRecipe("plsm.icfemitter")
            .setInputEnergy(1000000L)
            .setup(800, 10000000L)
            .outputItems(new ItemStack(ModBlocks.icf_laser_component, 1, BlockICFLaserComponent.EnumICFPart.EMITTER.ordinal()))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.W.plateWelded(), 4), new RecipesCommon.OreDictStack(OreDictManager.MAGTUNG.wireDense(), 16)
            )
            .inputItemsEx(
               new RecipesCommon.OreDictStack(OreDictManager.W.plateWelded(), 8), new RecipesCommon.OreDictStack(OreDictManager.MAGTUNG.wireDense(), 16)
            )
            .inputFluids(new FluidStack(Fluids.XENON, 16000))
            .setPools528("528.chlorophyte")
      );
      this.register(
         (PlasmaForgeRecipe)new PlasmaForgeRecipe("plsm.icfcapacitor")
            .setInputEnergy(1000000L)
            .setup(800, 10000000L)
            .outputItems(new ItemStack(ModBlocks.icf_laser_component, 1, BlockICFLaserComponent.EnumICFPart.CAPACITOR.ordinal()))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.ANY_RESISTANTALLOY.plateWelded(), 1),
               new RecipesCommon.OreDictStack(OreDictManager.ND.wireDense(), 16),
               new RecipesCommon.OreDictStack(OreDictManager.SBD.wireDense(), 2)
            )
            .inputItemsEx(
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 3, ItemEnums.EnumExpensiveType.FERRO_PLATING),
               new RecipesCommon.OreDictStack(OreDictManager.ND.wireDense(), 16),
               new RecipesCommon.OreDictStack(OreDictManager.SBD.wireDense(), 2)
            )
            .setPools528("528.chlorophyte")
      );
      this.register(
         (PlasmaForgeRecipe)new PlasmaForgeRecipe("plsm.icfturbo")
            .setInputEnergy(1000000L)
            .setup(800, 10000000L)
            .outputItems(new ItemStack(ModBlocks.icf_laser_component, 1, BlockICFLaserComponent.EnumICFPart.TURBO.ordinal()))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.ANY_RESISTANTALLOY.plateWelded(), 2),
               new RecipesCommon.OreDictStack(OreDictManager.DNT.wireDense(), 4),
               new RecipesCommon.OreDictStack(OreDictManager.SBD.wireDense(), 4)
            )
            .inputItemsEx(
               new RecipesCommon.OreDictStack(OreDictManager.ANY_RESISTANTALLOY.plateWelded(), 8),
               new RecipesCommon.OreDictStack(OreDictManager.DNT.wireDense(), 8),
               new RecipesCommon.OreDictStack(OreDictManager.SBD.wireDense(), 4)
            )
            .setPools528("528.chlorophyte")
      );
      this.register(
         (PlasmaForgeRecipe)new PlasmaForgeRecipe("plsm.icfcasing")
            .setInputEnergy(1000000L)
            .setup(800, 10000000L)
            .outputItems(new ItemStack(ModBlocks.icf_laser_component, 1, BlockICFLaserComponent.EnumICFPart.CASING.ordinal()))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.ANY_BISMOIDBRONZE.plateCast(), 4),
               new RecipesCommon.OreDictStack(OreDictManager.BIGMT.plateCast(), 4),
               new RecipesCommon.OreDictStack(OreDictManager.ANY_HARDPLASTIC.ingot(), 16)
            )
            .inputItemsEx(
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 4, ItemEnums.EnumExpensiveType.BRONZE_TUBES),
               new RecipesCommon.OreDictStack(OreDictManager.BIGMT.plateCast(), 4),
               new RecipesCommon.OreDictStack(OreDictManager.ANY_HARDPLASTIC.ingot(), 16)
            )
            .setPools528("528.chlorophyte")
      );
      this.register(
         (PlasmaForgeRecipe)new PlasmaForgeRecipe("plsm.icfport")
            .setInputEnergy(1000000L)
            .setup(800, 10000000L)
            .outputItems(new ItemStack(ModBlocks.icf_laser_component, 1, BlockICFLaserComponent.EnumICFPart.PORT.ordinal()))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.ANY_BISMOIDBRONZE.plateCast(), 4),
               new RecipesCommon.OreDictStack(OreDictManager.ANY_HARDPLASTIC.ingot(), 16),
               new RecipesCommon.OreDictStack(OreDictManager.ND.wireDense(), 16)
            )
            .inputItemsEx(
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 4, ItemEnums.EnumExpensiveType.BRONZE_TUBES),
               new RecipesCommon.OreDictStack(OreDictManager.ANY_HARDPLASTIC.ingot(), 16),
               new RecipesCommon.OreDictStack(OreDictManager.ND.wireDense(), 16)
            )
            .setPools528("528.chlorophyte")
      );
      this.register(
         (PlasmaForgeRecipe)new PlasmaForgeRecipe("plsm.icfcontroller")
            .setInputEnergy(1000000L)
            .setup(800, 10000000L)
            .outputItems(new ItemStack(ModBlocks.icf_controller, 1))
            .inputItems(
               new RecipesCommon.ComparableStack(ModItems.ingot_cft, 16),
               new RecipesCommon.OreDictStack(OreDictManager.ANY_BISMOIDBRONZE.plateCast(), 4),
               new RecipesCommon.OreDictStack(OreDictManager.ANY_HARDPLASTIC.ingot(), 16),
               new RecipesCommon.ComparableStack(ModItems.circuit, 16, ItemCircuit.EnumCircuitType.BISMOID)
            )
            .inputItemsEx(
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 4, ItemEnums.EnumExpensiveType.CMB_TUBES),
               new RecipesCommon.ComparableStack(ModItems.ingot_cft, 16),
               new RecipesCommon.OreDictStack(OreDictManager.ANY_HARDPLASTIC.ingot(), 16),
               new RecipesCommon.ComparableStack(ModItems.circuit, 32, ItemCircuit.EnumCircuitType.BISMOID),
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 4, ItemEnums.EnumExpensiveType.COMPUTER)
            )
            .setPools528("528.chlorophyte")
      );
      this.register(
         (PlasmaForgeRecipe)new PlasmaForgeRecipe("plsm.icfscaffold")
            .setInputEnergy(1000000L)
            .setup(800, 10000000L)
            .outputItems(new ItemStack(ModBlocks.icf_component, 1, 0))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.plateWelded(), 4), new RecipesCommon.OreDictStack(OreDictManager.TI.plateWelded(), 2)
            )
            .inputItemsEx(new RecipesCommon.ComparableStack(ModItems.item_expensive, 8, ItemEnums.EnumExpensiveType.STEEL_PLATING))
            .setPools528("528.chlorophyte")
      );
      this.register(
         (PlasmaForgeRecipe)new PlasmaForgeRecipe("plsm.icfvessel")
            .setInputEnergy(1000000L)
            .setup(800, 10000000L)
            .outputItems(new ItemStack(ModBlocks.icf_component, 1, 1))
            .inputItems(
               new RecipesCommon.ComparableStack(ModItems.ingot_cft, 1),
               new RecipesCommon.OreDictStack(OreDictManager.CMB.plateCast(), 1),
               new RecipesCommon.OreDictStack(OreDictManager.W.plateWelded(), 2)
            )
            .inputItemsEx(
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 1, ItemEnums.EnumExpensiveType.CMB_TUBES),
               new RecipesCommon.ComparableStack(ModItems.ingot_cft, 1),
               new RecipesCommon.OreDictStack(OreDictManager.W.plateWelded(), 2)
            )
            .setPools528("528.chlorophyte")
      );
      this.register(
         (PlasmaForgeRecipe)new PlasmaForgeRecipe("plsm.icfstructural")
            .setInputEnergy(1000000L)
            .setup(800, 10000000L)
            .outputItems(new ItemStack(ModBlocks.icf_component, 1, 3))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.plateWelded(), 2),
               new RecipesCommon.OreDictStack(OreDictManager.CU.plateWelded(), 2),
               new RecipesCommon.OreDictStack(OreDictManager.ANY_BISMOIDBRONZE.plateCast(), 1)
            )
            .inputItemsEx(
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 1, ItemEnums.EnumExpensiveType.BRONZE_TUBES),
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.plateWelded(), 8)
            )
            .setPools528("528.chlorophyte")
      );
      this.register(
         (PlasmaForgeRecipe)new PlasmaForgeRecipe("plsm.icfcore")
            .setInputEnergy(1000000L)
            .setup(3000, 10000000L)
            .outputItems(new ItemStack(ModBlocks.struct_icf_core, 1))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.CMB.plateWelded(), 16),
               new RecipesCommon.OreDictStack(OreDictManager.ANY_RESISTANTALLOY.plateWelded(), 16),
               new RecipesCommon.OreDictStack(OreDictManager.ANY_BISMOIDBRONZE.plateCast(), 16),
               new RecipesCommon.OreDictStack(OreDictManager.SBD.wireDense(), 32),
               new RecipesCommon.ComparableStack(ModItems.circuit, 32, ItemCircuit.EnumCircuitType.BISMOID),
               new RecipesCommon.ComparableStack(ModItems.circuit, 16, ItemCircuit.EnumCircuitType.QUANTUM)
            )
            .inputItemsEx(
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 12, ItemEnums.EnumExpensiveType.CMB_TUBES),
               new RecipesCommon.OreDictStack(OreDictManager.CMB.plateWelded(), 16),
               new RecipesCommon.OreDictStack(OreDictManager.SBD.wireDense(), 32),
               new RecipesCommon.ComparableStack(ModItems.circuit, 32, ItemCircuit.EnumCircuitType.QUANTUM),
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 16, ItemEnums.EnumExpensiveType.COMPUTER)
            )
            .setPools528("528.chlorophyte")
      );
      this.register(
         (PlasmaForgeRecipe)new PlasmaForgeRecipe("plsm.icfpress")
            .setInputEnergy(1000000L)
            .setup(800, 10000000L)
            .outputItems(new ItemStack(ModBlocks.machine_icf_press, 1))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.GOLD.plateCast(), 8),
               new RecipesCommon.ComparableStack(ModItems.motor, 4),
               new RecipesCommon.ComparableStack(ModItems.circuit, 1, ItemCircuit.EnumCircuitType.BISMOID)
            )
            .setPools528("528.chlorophyte")
      );
      this.register(
         (PlasmaForgeRecipe)new PlasmaForgeRecipe("plsm.schrabhammer")
            .setInputEnergy(25000000L)
            .setup(6000, 10000000L)
            .outputItems(new ItemStack(ModItems.schrabidium_hammer, 1))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.SA326.block(), 35),
               new RecipesCommon.ComparableStack(ModItems.billet_yharonite, 64),
               new RecipesCommon.ComparableStack(ModItems.billet_yharonite, 64),
               new RecipesCommon.ComparableStack(ModItems.coin_ufo, 1),
               new RecipesCommon.ComparableStack(ModItems.fragment_meteorite, 64),
               new RecipesCommon.ComparableStack(ModItems.fragment_meteorite, 64),
               new RecipesCommon.ComparableStack(ModItems.fragment_meteorite, 64),
               new RecipesCommon.ComparableStack(ModItems.fragment_meteorite, 64),
               new RecipesCommon.ComparableStack(ModItems.fragment_meteorite, 64),
               new RecipesCommon.ComparableStack(ModItems.fragment_meteorite, 64),
               new RecipesCommon.ComparableStack(ModItems.fragment_meteorite, 64),
               new RecipesCommon.ComparableStack(ModItems.fragment_meteorite, 64)
            )
      );
      this.register(
         (PlasmaForgeRecipe)new PlasmaForgeRecipe("ass.fensusan")
            .setInputEnergy(50000000L)
            .setup(6000, 50000000L)
            .outputItems(new ItemStack(ModBlocks.machine_battery_redd, 1))
            .inputItems(
               new RecipesCommon.ComparableStack(ModItems.ingot_electronium, 64),
               new RecipesCommon.ComparableStack(ModItems.battery_pack, 1, ItemBatteryPack.EnumBatteryPack.BATTERY_QUANTUM),
               new RecipesCommon.OreDictStack(OreDictManager.OSMIRIDIUM.plateWelded(), 64),
               new RecipesCommon.OreDictStack(OreDictManager.OSMIRIDIUM.plateWelded(), 64),
               new RecipesCommon.OreDictStack(OreDictManager.ANY_BISMOIDBRONZE.plateCast(), 64),
               new RecipesCommon.OreDictStack(OreDictManager.CMB.plateCast(), 32),
               new RecipesCommon.OreDictStack(OreDictManager.MAGTUNG.wireDense(), 32),
               new RecipesCommon.ComparableStack(ModItems.plate_dineutronium, 64),
               new RecipesCommon.ComparableStack(ModItems.powder_magic, 64),
               new RecipesCommon.ComparableStack(ModItems.ingot_u238m2),
               new RecipesCommon.ComparableStack(ModItems.ingot_cft, 64),
               new RecipesCommon.ComparableStack(ModItems.ingot_cft, 64)
            )
            .inputItemsEx(
               new RecipesCommon.ComparableStack(ModItems.ingot_electronium, 64),
               new RecipesCommon.ComparableStack(ModItems.battery_pack, 1, ItemBatteryPack.EnumBatteryPack.BATTERY_QUANTUM),
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 64, ItemEnums.EnumExpensiveType.CMB_TUBES),
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 64, ItemEnums.EnumExpensiveType.FERRO_PLATING),
               new RecipesCommon.OreDictStack(OreDictManager.OSMIRIDIUM.plateWelded(), 64),
               new RecipesCommon.OreDictStack(OreDictManager.OSMIRIDIUM.plateWelded(), 64),
               new RecipesCommon.OreDictStack(OreDictManager.OSMIRIDIUM.plateWelded(), 64),
               new RecipesCommon.OreDictStack(OreDictManager.ANY_BISMOIDBRONZE.plateCast(), 64),
               new RecipesCommon.OreDictStack(OreDictManager.CMB.plateCast(), 64),
               new RecipesCommon.ComparableStack(ModItems.ingot_u238m2),
               new RecipesCommon.ComparableStack(ModItems.ingot_cft, 64),
               new RecipesCommon.ComparableStack(ModItems.ingot_cft, 64)
            )
      );
      this.register(
         (PlasmaForgeRecipe)new PlasmaForgeRecipe("plsm.gerald")
            .setInputEnergy(25000000L)
            .setup(12000, 50000000L)
            .outputItems(new ItemStack(ModItems.sat_gerald, 1))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.SBD.plateCast(), 64),
               new RecipesCommon.OreDictStack(OreDictManager.SBD.plateCast(), 64),
               new RecipesCommon.OreDictStack(OreDictManager.BSCCO.wireDense(), 64),
               new RecipesCommon.OreDictStack(OreDictManager.BSCCO.wireDense(), 64),
               new RecipesCommon.ComparableStack(ModBlocks.det_nuke, 64),
               new RecipesCommon.ComparableStack(ModItems.part_generic, 64, ItemGenericPart.EnumPartType.HDE),
               new RecipesCommon.ComparableStack(ModItems.part_generic, 64, ItemGenericPart.EnumPartType.HDE),
               new RecipesCommon.ComparableStack(ModItems.part_generic, 64, ItemGenericPart.EnumPartType.HDE),
               new RecipesCommon.ComparableStack(ModItems.part_generic, 64, ItemGenericPart.EnumPartType.HDE),
               new RecipesCommon.ComparableStack(ModItems.circuit, 64, ItemCircuit.EnumCircuitType.CONTROLLER_QUANTUM),
               new RecipesCommon.ComparableStack(ModItems.circuit, 12, ItemCircuit.EnumCircuitType.CRYSTAL),
               new RecipesCommon.ComparableStack(ModItems.drive, 16, ItemDrive.EnumDriveType.DISK_ORBITDATA_PROCESSED)
            )
            .inputItemsEx(
               new RecipesCommon.OreDictStack(OreDictManager.SBD.plateCast(), 64),
               new RecipesCommon.OreDictStack(OreDictManager.BSCCO.wireDense(), 64),
               new RecipesCommon.ComparableStack(ModBlocks.det_nuke, 64),
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 64, ItemEnums.EnumExpensiveType.CMB_TUBES),
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 64, ItemEnums.EnumExpensiveType.CMB_TUBES),
               new RecipesCommon.ComparableStack(ModItems.part_generic, 64, ItemGenericPart.EnumPartType.HDE),
               new RecipesCommon.ComparableStack(ModItems.part_generic, 64, ItemGenericPart.EnumPartType.HDE),
               new RecipesCommon.ComparableStack(ModItems.part_generic, 64, ItemGenericPart.EnumPartType.HDE),
               new RecipesCommon.ComparableStack(ModItems.circuit, 64, ItemCircuit.EnumCircuitType.CONTROLLER_QUANTUM),
               new RecipesCommon.ComparableStack(ModItems.circuit, 64, ItemCircuit.EnumCircuitType.CRYSTAL),
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 64, ItemEnums.EnumExpensiveType.COMPUTER),
               new RecipesCommon.ComparableStack(ModItems.drive, 64, ItemDrive.EnumDriveType.DISK_ORBITDATA_PROCESSED)
            )
      );
      this.register(
         (PlasmaForgeRecipe)new PlasmaForgeRecipe("plsm.dfccore")
            .setInputEnergy(50000000L)
            .setup(12000, 100000000L)
            .outputItems(new ItemStack(ModBlocks.dfc_core))
            .inputFluids(new FluidStack(Fluids.STELLAR_FLUX, 12000))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.OSMIRIDIUM.plateWelded(), 16),
               new RecipesCommon.OreDictStack(OreDictManager.DNT.wireDense(), 16),
               new RecipesCommon.ComparableStack(ModItems.circuit, 12, ItemCircuit.EnumCircuitType.CONTROLLER_QUANTUM),
               new RecipesCommon.ComparableStack(ModItems.singularity_spark),
               new RecipesCommon.ComparableStack(ModItems.powder_chlorophyte, 64)
            )
      );
      this.register(
         (PlasmaForgeRecipe)new PlasmaForgeRecipe("plsm.dfcemitter")
            .setInputEnergy(50000000L)
            .setup(1200, 10000000L)
            .outputItems(new ItemStack(ModBlocks.dfc_emitter))
            .inputFluids(new FluidStack(Fluids.STELLAR_FLUX, 4000))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.OSMIRIDIUM.plateWelded(), 16),
               new RecipesCommon.OreDictStack(OreDictManager.STAR.wireDense(), 16),
               new RecipesCommon.ComparableStack(ModItems.circuit, 8, ItemCircuit.EnumCircuitType.CONTROLLER_QUANTUM),
               new RecipesCommon.ComparableStack(ModItems.circuit, 4, ItemCircuit.EnumCircuitType.CRYSTAL)
            )
      );
      this.register(
         (PlasmaForgeRecipe)new PlasmaForgeRecipe("plsm.dfcreceiver")
            .setInputEnergy(50000000L)
            .setup(1200, 10000000L)
            .outputItems(new ItemStack(ModBlocks.dfc_receiver))
            .inputFluids(new FluidStack(Fluids.STELLAR_FLUX, 4000))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.OSMIRIDIUM.plateWelded(), 16),
               new RecipesCommon.OreDictStack(OreDictManager.STAR.plateCast(), 16),
               new RecipesCommon.ComparableStack(ModItems.circuit, 8, ItemCircuit.EnumCircuitType.CONTROLLER_QUANTUM)
            )
      );
      this.register(
         (PlasmaForgeRecipe)new PlasmaForgeRecipe("plsm.dfcinjector")
            .setInputEnergy(50000000L)
            .setup(1200, 10000000L)
            .outputItems(new ItemStack(ModBlocks.dfc_injector))
            .inputFluids(new FluidStack(Fluids.STELLAR_FLUX, 4000))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.OSMIRIDIUM.plateWelded(), 16),
               new RecipesCommon.OreDictStack(OreDictManager.BIGMT.plateCast(), 16),
               new RecipesCommon.ComparableStack(ModItems.circuit, 4, ItemCircuit.EnumCircuitType.CONTROLLER_ADVANCED)
            )
      );
      this.register(
         (PlasmaForgeRecipe)new PlasmaForgeRecipe("plsm.dfcstabilizer")
            .setInputEnergy(50000000L)
            .setup(1200, 10000000L)
            .outputItems(new ItemStack(ModBlocks.dfc_stabilizer))
            .inputFluids(new FluidStack(Fluids.STELLAR_FLUX, 4000))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.OSMIRIDIUM.plateWelded(), 16),
               new RecipesCommon.OreDictStack(OreDictManager.SBD.wireDense(), 16),
               new RecipesCommon.ComparableStack(ModItems.circuit, 8, ItemCircuit.EnumCircuitType.CONTROLLER_QUANTUM)
            )
      );
   }

   public void readExtraData(JsonElement element, PlasmaForgeRecipe recipe) {
      JsonObject obj = (JsonObject)element;
      recipe.ignitionTemp = obj.get("ignitionTemp").getAsLong();
   }

   public void writeExtraData(PlasmaForgeRecipe recipe, JsonWriter writer) throws IOException {
      writer.name("ignitionTemp").value(recipe.ignitionTemp);
   }

   public static HashMap getRecipes() {
      HashMap<Object, Object> recipes = new HashMap<>();

      for (GenericRecipe recipe : INSTANCE.recipeOrderedList) {
         List input = new ArrayList();
         if (recipe.inputItem != null) {
            for (RecipesCommon.AStack stack : recipe.inputItem) {
               input.add(stack);
            }
         }

         if (recipe.inputFluid != null) {
            for (FluidStack stack : recipe.inputFluid) {
               input.add(ItemFluidIcon.make(stack));
            }
         }

         List output = new ArrayList();
         if (recipe.outputItem != null) {
            for (GenericRecipes.IOutput stack : recipe.outputItem) {
               output.add(stack.getAllPossibilities());
            }
         }

         recipes.put(input.toArray(), output.toArray());
      }

      return recipes;
   }
}

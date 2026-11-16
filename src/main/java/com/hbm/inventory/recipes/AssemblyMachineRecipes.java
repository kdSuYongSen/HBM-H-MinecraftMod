package com.hbm.inventory.recipes;

import com.hbm.blocks.ModBlocks;
import com.hbm.blocks.generic.BlockCap;
import com.hbm.config.GeneralConfig;
import com.hbm.inventory.FluidStack;
import com.hbm.inventory.OreDictManager;
import com.hbm.inventory.RecipesCommon;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.material.Mats;
import com.hbm.inventory.recipes.loader.GenericRecipe;
import com.hbm.inventory.recipes.loader.GenericRecipes;
import com.hbm.items.ItemEnums;
import com.hbm.items.ItemGenericPart;
import com.hbm.items.ModItems;
import com.hbm.items.machine.ItemBatteryPack;
import com.hbm.items.machine.ItemBatterySC;
import com.hbm.items.machine.ItemCircuit;
import com.hbm.items.machine.ItemDrillbit;
import com.hbm.items.machine.ItemDrive;
import com.hbm.items.machine.ItemFluidIcon;
import com.hbm.items.machine.ItemPACoil;
import com.hbm.items.machine.ItemPileRodMK2;
import com.hbm.items.machine.ItemPistons;
import com.hbm.items.special.ItemSatellite;
import com.hbm.items.weapon.grenade.ItemGrenadeFuze;
import com.hbm.items.weapon.grenade.ItemGrenadeShell;
import com.hbm.items.weapon.sedna.factory.GunFactory;
import cpw.mods.fml.common.Loader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;

public class AssemblyMachineRecipes extends GenericRecipes<GenericRecipe> {
   public static final AssemblyMachineRecipes INSTANCE = new AssemblyMachineRecipes();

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
      return 1;
   }

   @Override
   public String getFileName() {
      return "hbmAssemblyMachine.json";
   }

   @Override
   public GenericRecipe instantiateRecipe(String name) {
      return new GenericRecipe(name);
   }

   @Override
   public void registerDefaults() {
      boolean no528 = !GeneralConfig.enable528;
      String autoPlate = "autoswitch.plates";
      this.register(
         new GenericRecipe("ass.plateiron")
            .setup(60, 100L)
            .outputItems(new ItemStack(ModItems.plate_iron, 1))
            .inputItems(new RecipesCommon.OreDictStack(OreDictManager.IRON.ingot()))
            .setPools("alt.plates")
            .setGroup(autoPlate, this)
      );
      this.register(
         new GenericRecipe("ass.plategold")
            .setup(60, 100L)
            .outputItems(new ItemStack(ModItems.plate_gold, 1))
            .inputItems(new RecipesCommon.OreDictStack(OreDictManager.GOLD.ingot()))
            .setPools("alt.plates")
            .setGroup(autoPlate, this)
      );
      this.register(
         new GenericRecipe("ass.platetitanium")
            .setup(60, 100L)
            .outputItems(new ItemStack(ModItems.plate_titanium, 1))
            .inputItems(new RecipesCommon.OreDictStack(OreDictManager.TI.ingot()))
            .setPools("alt.plates")
            .setGroup(autoPlate, this)
      );
      this.register(
         new GenericRecipe("ass.platealu")
            .setup(60, 100L)
            .outputItems(new ItemStack(ModItems.plate_aluminium, 1))
            .inputItems(new RecipesCommon.OreDictStack(OreDictManager.AL.ingot()))
            .setPools("alt.plates")
            .setGroup(autoPlate, this)
      );
      this.register(
         new GenericRecipe("ass.platesteel")
            .setup(60, 100L)
            .outputItems(new ItemStack(ModItems.plate_steel, 1))
            .inputItems(new RecipesCommon.OreDictStack(OreDictManager.STEEL.ingot()))
            .setPools("alt.plates")
            .setGroup(autoPlate, this)
      );
      this.register(
         new GenericRecipe("ass.platelead")
            .setup(60, 100L)
            .outputItems(new ItemStack(ModItems.plate_lead, 1))
            .inputItems(new RecipesCommon.OreDictStack(OreDictManager.PB.ingot()))
            .setPools("alt.plates")
            .setGroup(autoPlate, this)
      );
      this.register(
         new GenericRecipe("ass.platecopper")
            .setup(60, 100L)
            .outputItems(new ItemStack(ModItems.plate_copper, 1))
            .inputItems(new RecipesCommon.OreDictStack(OreDictManager.CU.ingot()))
            .setPools("alt.plates")
            .setGroup(autoPlate, this)
      );
      this.register(
         new GenericRecipe("ass.plateschrab")
            .setup(60, 100L)
            .outputItems(new ItemStack(ModItems.plate_schrabidium, 1))
            .inputItems(new RecipesCommon.OreDictStack(OreDictManager.SA326.ingot()))
            .setPools("alt.plates")
            .setGroup(autoPlate, this)
      );
      this.register(
         new GenericRecipe("ass.platecmb")
            .setup(60, 100L)
            .outputItems(new ItemStack(ModItems.plate_combine_steel, 1))
            .inputItems(new RecipesCommon.OreDictStack(OreDictManager.CMB.ingot()))
            .setPools("alt.plates")
            .setGroup(autoPlate, this)
      );
      this.register(
         new GenericRecipe("ass.plategunmetal")
            .setup(60, 100L)
            .outputItems(new ItemStack(ModItems.plate_gunmetal, 1))
            .inputItems(new RecipesCommon.OreDictStack(OreDictManager.GUNMETAL.ingot()))
            .setPools("alt.plates")
            .setGroup(autoPlate, this)
      );
      this.register(
         new GenericRecipe("ass.plateweaponsteel")
            .setup(60, 100L)
            .outputItems(new ItemStack(ModItems.plate_weaponsteel, 1))
            .inputItems(new RecipesCommon.OreDictStack(OreDictManager.WEAPONSTEEL.ingot()))
            .setPools("alt.plates")
            .setGroup(autoPlate, this)
      );
      this.register(
         new GenericRecipe("ass.platesaturnite")
            .setup(60, 100L)
            .outputItems(new ItemStack(ModItems.plate_saturnite, 1))
            .inputItems(new RecipesCommon.OreDictStack(OreDictManager.BIGMT.ingot()))
            .setPools("alt.plates")
            .setGroup(autoPlate, this)
      );
      this.register(
         new GenericRecipe("ass.platedura")
            .setup(60, 100L)
            .outputItems(new ItemStack(ModItems.plate_dura_steel, 1))
            .inputItems(new RecipesCommon.OreDictStack(OreDictManager.DURA.ingot()))
            .setPools("alt.plates")
            .setGroup(autoPlate, this)
      );
      this.register(
         new GenericRecipe("ass.platemixed")
            .setup(50, 100L)
            .outputItems(new ItemStack(ModItems.plate_mixed, 4))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.CU.plate(), 2),
               new RecipesCommon.ComparableStack(ModItems.neutron_reflector, 1),
               new RecipesCommon.OreDictStack(OreDictManager.BIGMT.plate(), 1)
            )
      );
      this.register(
         new GenericRecipe("ass.dalekanium")
            .setup(200, 100L)
            .outputItems(new ItemStack(ModItems.plate_dalekanium, 1))
            .inputItems(new RecipesCommon.ComparableStack(ModBlocks.block_meteor, 1))
      );
      this.register(
         new GenericRecipe("ass.platedesh")
            .setup(200, 100L)
            .outputItems(new ItemStack(ModItems.plate_desh, 4))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.DESH.ingot(), 4),
               new RecipesCommon.OreDictStack(OreDictManager.ANY_PLASTIC.dust(), 2),
               new RecipesCommon.OreDictStack(OreDictManager.DURA.ingot(), 1)
            )
      );
      this.register(
         new GenericRecipe("ass.platebismuth")
            .setup(200, 100L)
            .outputItems(new ItemStack(ModItems.plate_bismuth, 1))
            .inputItems(
               new RecipesCommon.ComparableStack(ModItems.nugget_bismuth, 2),
               new RecipesCommon.OreDictStack(OreDictManager.U238.billet(), 2),
               new RecipesCommon.OreDictStack(OreDictManager.NB.dust(), 1)
            )
      );
      this.register(
         new GenericRecipe("ass.exsteelplating")
            .setup(200, 400L)
            .outputItems(new ItemStack(ModItems.item_expensive, 1, ItemEnums.EnumExpensiveType.STEEL_PLATING.ordinal()))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.plateCast(), 4),
               new RecipesCommon.OreDictStack(OreDictManager.TI.plate(), 4),
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.bolt(), 16)
            )
      );
      this.register(
         new GenericRecipe("ass.exheavyframe")
            .setup(600, 800L)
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
         new GenericRecipe("ass.excircuit")
            .setup(400, 4000L)
            .outputItems(new ItemStack(ModItems.item_expensive, 1, ItemEnums.EnumExpensiveType.CIRCUIT.ordinal()))
            .inputItems(
               new RecipesCommon.ComparableStack(ModItems.circuit, 12, ItemCircuit.EnumCircuitType.BASIC),
               new RecipesCommon.ComparableStack(ModItems.circuit, 8, ItemCircuit.EnumCircuitType.CAPACITOR),
               new RecipesCommon.OreDictStack(OreDictManager.RUBBER.ingot(), 4)
            )
            .inputFluids(new FluidStack(Fluids.SULFURIC_ACID, 1000))
      );
      this.register(
         new GenericRecipe("ass.exleadplating")
            .setup(400, 4000L)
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
         new GenericRecipe("ass.exferroplating")
            .setup(1200, 10000L)
            .outputItems(new ItemStack(ModItems.item_expensive, 1, ItemEnums.EnumExpensiveType.FERRO_PLATING.ordinal()))
            .inputItems(
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 3, ItemEnums.EnumExpensiveType.LEAD_PLATING),
               new RecipesCommon.OreDictStack(OreDictManager.FERRO.plateCast(), 4),
               new RecipesCommon.OreDictStack(OreDictManager.ANY_RESISTANTALLOY.ingot(), 4)
            )
            .inputFluids(new FluidStack(Fluids.UNSATURATEDS, 1000))
      );
      this.register(
         new GenericRecipe("ass.excomputer")
            .setup(1200, 16000L)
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
         new GenericRecipe("ass.bronzetubes")
            .setup(3000, 250000L)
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
         new GenericRecipe("ass.explastic")
            .setup(600, 20000L)
            .outputItems(new ItemStack(ModItems.item_expensive, 1, ItemEnums.EnumExpensiveType.PLASTIC.ordinal()))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.ANY_HARDPLASTIC.ingot(), 4),
               new RecipesCommon.OreDictStack(OreDictManager.ANY_PLASTIC.ingot(), 16),
               new RecipesCommon.OreDictStack(OreDictManager.RUBBER.ingot(), 8)
            )
            .inputFluids(new FluidStack(Fluids.SOLVENT, 1000))
      );
      this.register(
         new GenericRecipe("ass.exgold")
            .setup(600, 10000L)
            .outputItems(new ItemStack(ModItems.item_expensive, 1, ItemEnums.EnumExpensiveType.GOLD_DUST.ordinal()))
            .inputItems(new RecipesCommon.OreDictStack(OreDictManager.GOLD.dust(), 64), new RecipesCommon.OreDictStack(OreDictManager.GOLD.dust(), 64))
      );
      this.register(
         new GenericRecipe("ass.hazcloth")
            .setup(50, 100L)
            .outputItems(new ItemStack(ModItems.hazmat_cloth, 4))
            .inputItems(new RecipesCommon.OreDictStack(OreDictManager.PB.dust(), 4), new RecipesCommon.ComparableStack(Items.string, 8))
      );
      this.register(
         new GenericRecipe("ass.firecloth")
            .setup(50, 100L)
            .outputItems(new ItemStack(ModItems.asbestos_cloth, 4))
            .inputItems(new RecipesCommon.OreDictStack(OreDictManager.ASBESTOS.ingot(), 1), new RecipesCommon.ComparableStack(Items.string, 8))
      );
      this.register(
         new GenericRecipe("ass.filtercoal")
            .setup(50, 100L)
            .outputItems(new ItemStack(ModItems.filter_coal, 1))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.COAL.dust(), 4),
               new RecipesCommon.ComparableStack(Items.string, 2),
               new RecipesCommon.ComparableStack(Items.paper, 1)
            )
      );
      if (!GeneralConfig.enable528) {
         this.register(
            new GenericRecipe("ass.chip")
               .setup(50, 250L)
               .outputItems(OreDictManager.DictFrame.fromOne(ModItems.circuit, ItemCircuit.EnumCircuitType.CHIP))
               .inputItems(
                  new RecipesCommon.ComparableStack(ModItems.plate_polymer),
                  new RecipesCommon.ComparableStack(ModItems.circuit, 1, ItemCircuit.EnumCircuitType.SILICON),
                  new RecipesCommon.OreDictStack(OreDictManager.GOLD.wireFine())
               )
         );
         this.register(
            new GenericRecipe("ass.chipBismoid")
               .setup(100, 1500L)
               .outputItems(OreDictManager.DictFrame.fromOne(ModItems.circuit, ItemCircuit.EnumCircuitType.CHIP_BISMOID))
               .inputItems(
                  new RecipesCommon.ComparableStack(ModItems.plate_polymer, 2),
                  new RecipesCommon.ComparableStack(ModItems.circuit, 2, ItemCircuit.EnumCircuitType.SILICON),
                  new RecipesCommon.OreDictStack(OreDictManager.ANY_BISMOID.nugget()),
                  new RecipesCommon.OreDictStack(OreDictManager.GOLD.wireFine(), 2)
               )
         );
         this.register(
            new GenericRecipe("ass.chipQuantum")
               .setup(200, 15000L)
               .outputItems(OreDictManager.DictFrame.fromOne(ModItems.circuit, ItemCircuit.EnumCircuitType.CHIP_QUANTUM))
               .inputItems(
                  new RecipesCommon.OreDictStack(OreDictManager.ANY_HARDPLASTIC.ingot(), 2),
                  new RecipesCommon.OreDictStack(OreDictManager.BSCCO.wireDense()),
                  new RecipesCommon.ComparableStack(ModItems.pellet_charged),
                  new RecipesCommon.OreDictStack(OreDictManager.GOLD.wireFine(), 8)
               )
         );
         this.register(
            new GenericRecipe("ass.atomicClock")
               .setup(300, 1000L)
               .outputItems(OreDictManager.DictFrame.fromOne(ModItems.circuit, ItemCircuit.EnumCircuitType.ATOMIC_CLOCK))
               .inputItems(
                  new RecipesCommon.OreDictStack(OreDictManager.ANY_PLASTIC.ingot(), 2),
                  new RecipesCommon.ComparableStack(ModItems.circuit, 3, ItemCircuit.EnumCircuitType.CHIP),
                  new RecipesCommon.OreDictStack(OreDictManager.SR.dust(), 1)
               )
         );
         this.register(
            new GenericRecipe("ass.analogAlt")
               .setupNamed(200, 250L)
               .outputItems(OreDictManager.DictFrame.fromOne(ModItems.circuit, ItemCircuit.EnumCircuitType.ANALOG))
               .inputItems(
                  new RecipesCommon.ComparableStack(ModItems.circuit, 4, ItemCircuit.EnumCircuitType.PCB),
                  new RecipesCommon.OreDictStack(OreDictManager.ANY_PLASTIC.ingot(), 4),
                  new RecipesCommon.OreDictStack(OreDictManager.W.wireFine(), 8),
                  new RecipesCommon.OreDictStack(OreDictManager.NB.ingot())
               )
               .setPools("alt..circuit")
         );
         this.register(
            new GenericRecipe("ass.factorioChip")
               .setupNamed(300, 20000L)
               .outputItems(OreDictManager.DictFrame.fromOne(ModItems.circuit, ItemCircuit.EnumCircuitType.BASIC))
               .inputItems(
                  new RecipesCommon.OreDictStack(OreDictManager.RUBBER.ingot(), 2),
                  new RecipesCommon.OreDictStack(OreDictManager.IRON.plate(), 4),
                  new RecipesCommon.OreDictStack(OreDictManager.CU.wireFine(), 8)
               )
               .setPools("alt..circuit")
         );
         this.register(
            new GenericRecipe("ass.atomicClockAlt")
               .setupNamed(300, 20000L)
               .outputItems(OreDictManager.DictFrame.fromOne(ModItems.circuit, ItemCircuit.EnumCircuitType.ATOMIC_CLOCK, 4))
               .inputItems(
                  new RecipesCommon.OreDictStack(OreDictManager.ANY_PLASTIC.ingot(), 4),
                  new RecipesCommon.ComparableStack(ModItems.circuit, 3, ItemCircuit.EnumCircuitType.CHIP),
                  new RecipesCommon.OreDictStack(OreDictManager.CS137.dust(), 1)
               )
               .setPools("alt..circuit")
         );
      }

      this.register(
         new GenericRecipe("ass.flashdrive")
            .setup(100, 250L)
            .outputItems(OreDictManager.DictFrame.fromOne(ModItems.drive, ItemDrive.EnumDriveType.FLASH_EMPTY))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.ANY_PLASTIC.ingot(), 2),
               new RecipesCommon.ComparableStack(ModItems.circuit, 1, ItemCircuit.EnumCircuitType.CHIP),
               new RecipesCommon.OreDictStack(OreDictManager.GOLD.plate())
            )
      );
      this.register(
         new GenericRecipe("ass.diskdrive")
            .setup(200, 250L)
            .outputItems(OreDictManager.DictFrame.fromOne(ModItems.drive, ItemDrive.EnumDriveType.DISK_EMPTY))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.ANY_PLASTIC.ingot(), 8),
               new RecipesCommon.ComparableStack(ModItems.circuit, 1, ItemCircuit.EnumCircuitType.BASIC),
               new RecipesCommon.OreDictStack(OreDictManager.ND.wireDense())
            )
      );
      this.register(
         new GenericRecipe("ass.centrifugetower")
            .setup(100, 100L)
            .outputItems(new ItemStack(ModItems.centrifuge_element, 1))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.DURA.plate(), 4),
               new RecipesCommon.OreDictStack(OreDictManager.TI.plate(), 4),
               new RecipesCommon.ComparableStack(ModItems.motor, 1)
            )
      );
      this.register(
         new GenericRecipe("ass.reactorcore")
            .setup(100, 100L)
            .outputItems(new ItemStack(ModItems.reactor_core, 1))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.PB.plateCast(), 4),
               new RecipesCommon.OreDictStack(OreDictManager.BE.ingot(), 8),
               new RecipesCommon.OreDictStack(OreDictManager.DURA.plate(), 8),
               new RecipesCommon.OreDictStack(OreDictManager.ASBESTOS.ingot(), 4)
            )
      );
      this.register(
         new GenericRecipe("ass.thermoelement")
            .setup(60, 100L)
            .outputItems(new ItemStack(ModItems.thermo_element, 1))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.plate(), 1),
               new RecipesCommon.OreDictStack(OreDictManager.MINGRADE.wireFine(), 2),
               new RecipesCommon.OreDictStack(OreDictManager.NETHERQUARTZ.dust(), 2)
            )
      );
      this.register(
         new GenericRecipe("ass.thermoelementsilicon")
            .setup(60, 100L)
            .outputItems(new ItemStack(ModItems.thermo_element, 1))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.plate(), 1),
               new RecipesCommon.OreDictStack(OreDictManager.GOLD.wireFine(), 2),
               new RecipesCommon.OreDictStack(OreDictManager.SI.billet(), 1)
            )
      );
      this.register(
         new GenericRecipe("ass.rtgunit")
            .setup(100, 100L)
            .outputItems(new ItemStack(ModItems.rtg_unit, 1))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.PB.plateCast(), 2),
               new RecipesCommon.OreDictStack(OreDictManager.CU.plate(), 4),
               new RecipesCommon.ComparableStack(ModItems.thermo_element, 2)
            )
      );
      this.register(
         new GenericRecipe("ass.magnetron")
            .setup(40, 100L)
            .outputItems(new ItemStack(ModItems.magnetron, 1))
            .inputItems(new RecipesCommon.OreDictStack(OreDictManager.CU.plate(), 3), new RecipesCommon.OreDictStack(OreDictManager.W.wireFine(), 4))
      );
      this.register(
         new GenericRecipe("ass.titaniumdrill")
            .setup(100, 100L)
            .outputItems(new ItemStack(ModItems.drill_titanium, 1))
            .inputItems(new RecipesCommon.OreDictStack(OreDictManager.DURA.plateCast(), 1), new RecipesCommon.OreDictStack(OreDictManager.TI.plate(), 8))
      );
      this.register(
         new GenericRecipe("ass.entanglementkit")
            .setup(200, 100L)
            .outputItems(new ItemStack(ModItems.entanglement_kit, 1))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.DURA.plateCast(), 4),
               new RecipesCommon.OreDictStack(OreDictManager.CU.plate(), 24),
               new RecipesCommon.OreDictStack(OreDictManager.GOLD.wireDense(), 16)
            )
            .inputFluids(new FluidStack(Fluids.XENON, 8000))
      );
      this.register(
         new GenericRecipe("ass.protoreactor")
            .setup(200, 100L)
            .outputItems(new ItemStack(ModItems.dysfunctional_reactor, 1))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.shell(), 4),
               new RecipesCommon.OreDictStack(OreDictManager.PB.plateCast(), 4),
               new RecipesCommon.ComparableStack(ModItems.rod_quad_empty, 10),
               new RecipesCommon.OreDictStack("dyeBrown", 3)
            )
      );
      String autoPileRod = "autoswitch.pilerod";
      this.register(
         new GenericRecipe("ass.pilepabe")
            .setup(40, 200L)
            .outputItems(new ItemStack(ModItems.pile_rod, 1, ItemPileRodMK2.EnumPileRod.RA226BE.ordinal()))
            .inputItems(new RecipesCommon.ComparableStack(ModItems.billet_ra226be, 3))
            .setGroup(autoPileRod, INSTANCE)
      );
      this.register(
         new GenericRecipe("ass.pilepobe")
            .setup(40, 200L)
            .outputItems(new ItemStack(ModItems.pile_rod, 1, ItemPileRodMK2.EnumPileRod.PO210BE.ordinal()))
            .inputItems(new RecipesCommon.ComparableStack(ModItems.billet_po210be, 3))
            .setGroup(autoPileRod, INSTANCE)
      );
      this.register(
         new GenericRecipe("ass.pilezr")
            .setup(40, 200L)
            .outputItems(new ItemStack(ModItems.pile_rod, 3, ItemPileRodMK2.EnumPileRod.ZR.ordinal()))
            .inputItems(new RecipesCommon.OreDictStack(OreDictManager.ZR.billet(), 1))
            .setGroup(autoPileRod, INSTANCE)
      );
      this.register(
         new GenericRecipe("ass.pilenu")
            .setup(40, 200L)
            .outputItems(new ItemStack(ModItems.pile_rod, 1, ItemPileRodMK2.EnumPileRod.NU.ordinal()))
            .inputItems(new RecipesCommon.OreDictStack(OreDictManager.U.billet(), 3))
            .setGroup(autoPileRod, INSTANCE)
      );
      this.register(
         new GenericRecipe("ass.pilethorium")
            .setup(40, 200L)
            .outputItems(new ItemStack(ModItems.pile_rod, 1, ItemPileRodMK2.EnumPileRod.THORIUM.ordinal()))
            .inputItems(new RecipesCommon.OreDictStack(OreDictManager.TH232.billet(), 3))
            .setGroup(autoPileRod, INSTANCE)
      );
      String autoCyclotron = "autoswitch.cyclotron";
      this.register(
         new GenericRecipe("ass.partlith")
            .setup(40, 100L)
            .outputItems(new ItemStack(ModItems.part_lithium, 8))
            .inputItems(new RecipesCommon.OreDictStack(OreDictManager.LI.dust(), 1))
            .setGroup(autoCyclotron, INSTANCE)
      );
      this.register(
         new GenericRecipe("ass.partberyl")
            .setup(40, 100L)
            .outputItems(new ItemStack(ModItems.part_beryllium, 8))
            .inputItems(new RecipesCommon.OreDictStack(OreDictManager.BE.dust(), 1))
            .setGroup(autoCyclotron, INSTANCE)
      );
      this.register(
         new GenericRecipe("ass.partcoal")
            .setup(40, 100L)
            .outputItems(new ItemStack(ModItems.part_carbon, 8))
            .inputItems(new RecipesCommon.OreDictStack(OreDictManager.COAL.dust(), 1))
            .setGroup(autoCyclotron, INSTANCE)
      );
      this.register(
         new GenericRecipe("ass.partcop")
            .setup(40, 100L)
            .outputItems(new ItemStack(ModItems.part_copper, 8))
            .inputItems(new RecipesCommon.OreDictStack(OreDictManager.CU.dust(), 1))
            .setGroup(autoCyclotron, INSTANCE)
      );
      this.register(
         new GenericRecipe("ass.partplut")
            .setup(40, 100L)
            .outputItems(new ItemStack(ModItems.part_plutonium, 8))
            .inputItems(new RecipesCommon.OreDictStack(OreDictManager.PU.dust(), 1))
            .setGroup(autoCyclotron, INSTANCE)
      );
      this.register(
         new GenericRecipe("ass.cmbtile")
            .setup(100, 100L)
            .outputItems(new ItemStack(ModBlocks.cmb_brick, 8))
            .inputItems(new RecipesCommon.OreDictStack(OreDictManager.ANY_CONCRETE.any(), 4), new RecipesCommon.OreDictStack(OreDictManager.CMB.plate(), 4))
      );
      this.register(
         new GenericRecipe("ass.cmbbrick")
            .setup(100, 100L)
            .outputItems(new ItemStack(ModBlocks.cmb_brick_reinforced, 8))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.MAGTUNG.ingot(), 8),
               new RecipesCommon.ComparableStack(ModBlocks.ducrete, 4),
               new RecipesCommon.ComparableStack(ModBlocks.cmb_brick, 8)
            )
      );
      this.register(
         new GenericRecipe("ass.sealframe")
            .setup(100, 100L)
            .outputItems(new ItemStack(ModBlocks.seal_frame, 1))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.DURA.ingot(), 1),
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.plateCast(), 1),
               new RecipesCommon.OreDictStack(OreDictManager.MINGRADE.wireDense(), 1)
            )
      );
      this.register(
         new GenericRecipe("ass.sealcontroller")
            .setup(100, 100L)
            .outputItems(new ItemStack(ModBlocks.seal_controller, 1))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.DURA.ingot(), 1),
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.plateCast(), 1),
               new RecipesCommon.OreDictStack(OreDictManager.ANY_PLASTIC.ingot(), 4),
               new RecipesCommon.OreDictStack(OreDictManager.MINGRADE.wireDense(), 4)
            )
      );
      this.register(
         new GenericRecipe("ass.yellowbarrel")
            .setup(400, 400L)
            .outputItems(new ItemStack(ModBlocks.yellow_barrel, 1))
            .inputItems(
               new RecipesCommon.ComparableStack(ModItems.tank_steel, 1),
               new RecipesCommon.OreDictStack(OreDictManager.PB.plate(), 2),
               new RecipesCommon.ComparableStack(ModItems.nuclear_waste, 10)
            )
      );
      this.register(
         new GenericRecipe("ass.vitrifiedbarrel")
            .setup(400, 400L)
            .outputItems(new ItemStack(ModBlocks.vitrified_barrel, 1))
            .inputItems(
               new RecipesCommon.ComparableStack(ModItems.tank_steel, 1),
               new RecipesCommon.OreDictStack(OreDictManager.PB.plate(), 2),
               new RecipesCommon.ComparableStack(ModItems.nuclear_waste_vitrified, 10)
            )
      );
      this.register(
         new GenericRecipe("ass.vaultdoor")
            .setup(600, 100L)
            .outputItems(new ItemStack(ModBlocks.vault_door, 1))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.ingot(), 32),
               new RecipesCommon.OreDictStack(OreDictManager.DURA.ingot(), 32),
               new RecipesCommon.OreDictStack(OreDictManager.PB.plateCast(), 8),
               new RecipesCommon.OreDictStack(OreDictManager.ANY_RUBBER.ingot(), 12),
               new RecipesCommon.OreDictStack(OreDictManager.DURA.bolt(), 32),
               new RecipesCommon.ComparableStack(ModItems.motor, 3)
            )
      );
      this.register(
         new GenericRecipe("ass.blastdoor")
            .setup(200, 100L)
            .outputItems(new ItemStack(ModBlocks.blast_door, 1))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.ingot(), 12),
               new RecipesCommon.OreDictStack(OreDictManager.PB.plate(), 6),
               new RecipesCommon.OreDictStack(OreDictManager.ANY_RUBBER.ingot(), 2),
               new RecipesCommon.OreDictStack(OreDictManager.DURA.bolt(), 8),
               new RecipesCommon.ComparableStack(ModItems.motor, 1)
            )
      );
      this.register(
         new GenericRecipe("ass.firedoor")
            .setup(300, 100L)
            .outputItems(new ItemStack(ModBlocks.fire_door, 1))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.plate(), 16),
               new RecipesCommon.OreDictStack(OreDictManager.DURA.bolt(), 8),
               new RecipesCommon.ComparableStack(ModItems.motor, 2)
            )
      );
      this.register(
         new GenericRecipe("ass.seal")
            .setup(1200, 100L)
            .outputItems(new ItemStack(ModBlocks.transition_seal, 1))
            .inputItems(
               new RecipesCommon.ComparableStack(ModBlocks.cmb_brick_reinforced, 16),
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.plate(), 64),
               new RecipesCommon.OreDictStack(OreDictManager.ANY_RUBBER.ingot(), 36),
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.block(), 32),
               new RecipesCommon.ComparableStack(ModItems.motor_desh, 16),
               new RecipesCommon.OreDictStack("dyeYellow", 4)
            )
      );
      this.register(
         new GenericRecipe("ass.slidingdoor")
            .setup(200, 100L)
            .outputItems(new ItemStack(ModBlocks.sliding_blast_door, 1))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.plate(), 16),
               new RecipesCommon.OreDictStack(OreDictManager.W.ingot(), 8),
               new RecipesCommon.ComparableStack(ModBlocks.reinforced_glass, 4),
               new RecipesCommon.OreDictStack(OreDictManager.ANY_RUBBER.ingot(), 4),
               new RecipesCommon.OreDictStack(OreDictManager.DURA.bolt(), 16),
               new RecipesCommon.ComparableStack(ModItems.motor, 2)
            )
      );
      this.register(
         new GenericRecipe("ass.vehicledoor")
            .setup(400, 100L)
            .outputItems(new ItemStack(ModBlocks.large_vehicle_door, 1))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.plateCast(), 16),
               new RecipesCommon.ComparableStack(ModItems.plate_polymer, 4),
               new RecipesCommon.ComparableStack(ModItems.motor, 4),
               new RecipesCommon.OreDictStack(OreDictManager.DURA.bolt(), 16),
               new RecipesCommon.OreDictStack("dyeGreen", 4)
            )
      );
      this.register(
         new GenericRecipe("ass.waterdoor")
            .setup(200, 100L)
            .outputItems(new ItemStack(ModBlocks.water_door, 1))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.plate(), 16),
               new RecipesCommon.OreDictStack(OreDictManager.DURA.bolt(), 4),
               new RecipesCommon.OreDictStack("dyeRed", 1)
            )
      );
      this.register(
         new GenericRecipe("ass.qedoor")
            .setup(400, 100L)
            .outputItems(new ItemStack(ModBlocks.qe_containment, 1))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.plateCast(), 6),
               new RecipesCommon.ComparableStack(ModItems.plate_polymer, 8),
               new RecipesCommon.ComparableStack(ModItems.motor, 2),
               new RecipesCommon.OreDictStack(OreDictManager.DURA.bolt(), 32),
               new RecipesCommon.OreDictStack("dyeBlack", 4)
            )
      );
      this.register(
         new GenericRecipe("ass.queslidingdoor")
            .setup(200, 100L)
            .outputItems(new ItemStack(ModBlocks.qe_sliding_door, 1))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.plate(), 4),
               new RecipesCommon.ComparableStack(ModItems.plate_polymer, 4),
               new RecipesCommon.ComparableStack(ModItems.motor, 2),
               new RecipesCommon.OreDictStack(OreDictManager.DURA.bolt(), 4),
               new RecipesCommon.OreDictStack("dyeWhite", 4),
               new RecipesCommon.ComparableStack(Blocks.glass, 4)
            )
      );
      this.register(
         new GenericRecipe("ass.roundairlock")
            .setup(400, 100L)
            .outputItems(new ItemStack(ModBlocks.round_airlock_door, 1))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.plateCast(), 12),
               new RecipesCommon.ComparableStack(ModItems.plate_polymer, 16),
               new RecipesCommon.ComparableStack(ModItems.motor, 4),
               new RecipesCommon.OreDictStack(OreDictManager.DURA.bolt(), 16),
               new RecipesCommon.OreDictStack("dyeGreen", 4)
            )
      );
      this.register(
         new GenericRecipe("ass.secureaccess")
            .setup(400, 100L)
            .outputItems(new ItemStack(ModBlocks.secure_access_door, 1))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.plateCast(), 12),
               new RecipesCommon.ComparableStack(ModItems.plate_polymer, 8),
               new RecipesCommon.ComparableStack(ModItems.motor, 4),
               new RecipesCommon.OreDictStack(OreDictManager.DURA.bolt(), 32),
               new RecipesCommon.OreDictStack("dyeRed", 8)
            )
      );
      this.register(
         new GenericRecipe("ass.slidingseal")
            .setup(200, 100L)
            .outputItems(new ItemStack(ModBlocks.sliding_seal_door, 1))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.plate(), 12),
               new RecipesCommon.ComparableStack(ModItems.plate_polymer, 4),
               new RecipesCommon.ComparableStack(ModItems.motor, 2),
               new RecipesCommon.OreDictStack(OreDictManager.DURA.bolt(), 4),
               new RecipesCommon.OreDictStack("dyeWhite", 2)
            )
      );
      this.register(
         new GenericRecipe("ass.silohatch")
            .setup(200, 100L)
            .outputItems(new ItemStack(ModBlocks.silo_hatch, 1))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.plateWelded(), 4),
               new RecipesCommon.ComparableStack(ModItems.plate_polymer, 4),
               new RecipesCommon.ComparableStack(ModItems.motor, 2),
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.bolt(), 16),
               new RecipesCommon.OreDictStack("dyeGreen", 4)
            )
      );
      this.register(
         new GenericRecipe("ass.silohatchlarge")
            .setup(300, 100L)
            .outputItems(new ItemStack(ModBlocks.silo_hatch_large, 1))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.plateWelded(), 6),
               new RecipesCommon.ComparableStack(ModItems.plate_polymer, 8),
               new RecipesCommon.ComparableStack(ModItems.motor, 2),
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.bolt(), 16),
               new RecipesCommon.OreDictStack("dyeGreen", 8)
            )
      );
      this.register(
         new GenericRecipe("ass.cargodoor")
            .setup(200, 100L)
            .outputItems(new ItemStack(ModBlocks.cargo_door, 1))
            .inputItems(
               new RecipesCommon.ComparableStack(ModBlocks.steel_beam, 32),
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.plate(), 4),
               new RecipesCommon.OreDictStack(OreDictManager.DURA.bolt(), 4),
               new RecipesCommon.ComparableStack(ModItems.motor, 2),
               new RecipesCommon.OreDictStack("dyeGray", 1)
            )
      );
      this.register(
         new GenericRecipe("ass.capnuka")
            .setup(10, 100L)
            .outputItems(OreDictManager.DictFrame.fromOne(ModBlocks.block_cap, BlockCap.EnumCapBlock.NUKA))
            .inputItems(new RecipesCommon.ComparableStack(ModItems.cap_nuka, 64), new RecipesCommon.ComparableStack(ModItems.cap_nuka, 64))
      );
      this.register(
         new GenericRecipe("ass.capquantum")
            .setup(10, 100L)
            .outputItems(OreDictManager.DictFrame.fromOne(ModBlocks.block_cap, BlockCap.EnumCapBlock.QUANTUM))
            .inputItems(new RecipesCommon.ComparableStack(ModItems.cap_quantum, 64), new RecipesCommon.ComparableStack(ModItems.cap_quantum, 64))
      );
      this.register(
         new GenericRecipe("ass.capsparkle")
            .setup(10, 100L)
            .outputItems(OreDictManager.DictFrame.fromOne(ModBlocks.block_cap, BlockCap.EnumCapBlock.SPARKLE))
            .inputItems(new RecipesCommon.ComparableStack(ModItems.cap_sparkle, 64), new RecipesCommon.ComparableStack(ModItems.cap_sparkle, 64))
      );
      this.register(
         new GenericRecipe("ass.caprad")
            .setup(10, 100L)
            .outputItems(OreDictManager.DictFrame.fromOne(ModBlocks.block_cap, BlockCap.EnumCapBlock.RAD))
            .inputItems(new RecipesCommon.ComparableStack(ModItems.cap_rad, 64), new RecipesCommon.ComparableStack(ModItems.cap_rad, 64))
      );
      this.register(
         new GenericRecipe("ass.capfritz")
            .setup(10, 100L)
            .outputItems(OreDictManager.DictFrame.fromOne(ModBlocks.block_cap, BlockCap.EnumCapBlock.FRITZ))
            .inputItems(new RecipesCommon.ComparableStack(ModItems.cap_fritz, 64), new RecipesCommon.ComparableStack(ModItems.cap_fritz, 64))
      );
      this.register(
         new GenericRecipe("ass.capkorl")
            .setup(10, 100L)
            .outputItems(OreDictManager.DictFrame.fromOne(ModBlocks.block_cap, BlockCap.EnumCapBlock.KORL))
            .inputItems(new RecipesCommon.ComparableStack(ModItems.cap_korl, 64), new RecipesCommon.ComparableStack(ModItems.cap_korl, 64))
      );
      this.register(
         new GenericRecipe("ass.shredder")
            .setup(100, 100L)
            .outputItems(new ItemStack(ModBlocks.machine_shredder, 1))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.plate(), 8),
               new RecipesCommon.OreDictStack(OreDictManager.CU.plate(), 4),
               new RecipesCommon.ComparableStack(ModItems.motor, 2)
            )
            .inputItemsEx(
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 1, ItemEnums.EnumExpensiveType.STEEL_PLATING),
               new RecipesCommon.OreDictStack(OreDictManager.CU.plate(), 4),
               new RecipesCommon.ComparableStack(ModItems.motor, 2)
            )
      );
      this.register(
         new GenericRecipe("ass.assembler")
            .setup(200, 100L)
            .outputItems(new ItemStack(ModBlocks.machine_assembly_machine, 1))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.ingot(), 4),
               new RecipesCommon.OreDictStack(OreDictManager.CU.plate(), 4),
               new RecipesCommon.ComparableStack(ModItems.motor, 2),
               new RecipesCommon.ComparableStack(ModItems.circuit, 1, ItemCircuit.EnumCircuitType.BASIC)
            )
      );
      this.register(
         new GenericRecipe("ass.chemplant")
            .setup(200, 100L)
            .outputItems(new ItemStack(ModBlocks.machine_chemical_plant, 1))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.ingot(), 8),
               new RecipesCommon.OreDictStack(OreDictManager.CU.pipe(), 2),
               new RecipesCommon.ComparableStack(ModItems.plate_polymer, 16),
               new RecipesCommon.ComparableStack(ModItems.motor, 2),
               new RecipesCommon.ComparableStack(ModItems.coil_tungsten, 2),
               new RecipesCommon.ComparableStack(ModItems.circuit, 1, ItemCircuit.EnumCircuitType.ANALOG)
            )
            .inputItemsEx(
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 3, ItemEnums.EnumExpensiveType.STEEL_PLATING),
               new RecipesCommon.OreDictStack(OreDictManager.CU.pipe(), 2),
               new RecipesCommon.ComparableStack(ModItems.plate_polymer, 16),
               new RecipesCommon.ComparableStack(ModItems.motor, 2),
               new RecipesCommon.ComparableStack(ModItems.coil_tungsten, 2),
               new RecipesCommon.ComparableStack(ModItems.circuit, 3, ItemCircuit.EnumCircuitType.ANALOG)
            )
      );
      this.register(
         new GenericRecipe("ass.chemplantAlt")
            .setup(200, 100L)
            .outputItems(new ItemStack(ModBlocks.machine_chemical_plant, 1))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.DURA.plate(), 8),
               new RecipesCommon.OreDictStack(OreDictManager.CU.pipe(), 4),
               new RecipesCommon.ComparableStack(ModItems.motor, 2),
               new RecipesCommon.ComparableStack(ModItems.circuit, 1, ItemCircuit.EnumCircuitType.BASIC)
            )
            .inputItemsEx(
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 5, ItemEnums.EnumExpensiveType.STEEL_PLATING),
               new RecipesCommon.OreDictStack(OreDictManager.CU.pipe(), 4),
               new RecipesCommon.ComparableStack(ModItems.motor, 2),
               new RecipesCommon.ComparableStack(ModItems.circuit, 2, ItemCircuit.EnumCircuitType.BASIC)
            )
      );
      this.register(
         new GenericRecipe("ass.purex")
            .setup(300, 100L)
            .outputItems(new ItemStack(ModBlocks.machine_purex, 1))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.shell(), 4),
               new RecipesCommon.OreDictStack(OreDictManager.RUBBER.pipe(), 8),
               new RecipesCommon.OreDictStack(OreDictManager.PB.plateCast(), 4),
               new RecipesCommon.ComparableStack(ModItems.motor_desh, 1),
               new RecipesCommon.ComparableStack(ModItems.circuit, 4, ItemCircuit.EnumCircuitType.BASIC)
            )
            .inputItemsEx(
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 2, ItemEnums.EnumExpensiveType.LEAD_PLATING),
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.shell(), 4),
               new RecipesCommon.OreDictStack(OreDictManager.RUBBER.pipe(), 12),
               new RecipesCommon.ComparableStack(ModItems.motor_desh, 3),
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 2, ItemEnums.EnumExpensiveType.CIRCUIT)
            )
      );
      this.register(
         new GenericRecipe("ass.precass")
            .setup(1200, 100L)
            .outputItems(new ItemStack(ModBlocks.machine_precass, 1))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.plateCast(), 8),
               new RecipesCommon.OreDictStack(OreDictManager.ZR.ingot(), 8),
               new RecipesCommon.ComparableStack(ModItems.motor, 4),
               new RecipesCommon.ComparableStack(ModItems.circuit, 4, ItemCircuit.EnumCircuitType.CAPACITOR_BOARD)
            )
            .inputItemsEx(
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 4, ItemEnums.EnumExpensiveType.STEEL_PLATING),
               new RecipesCommon.OreDictStack(OreDictManager.ZR.ingot(), 8),
               new RecipesCommon.ComparableStack(ModItems.motor, 4),
               new RecipesCommon.ComparableStack(ModItems.circuit, 8, ItemCircuit.EnumCircuitType.CAPACITOR_BOARD)
            )
      );
      this.register(
         new GenericRecipe("ass.sal9000")
            .setup(400, 1000L)
            .outputItems(new ItemStack(ModBlocks.machine_supercomputer, 1))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.ANY_RESISTANTALLOY.ingot(), 16),
               new RecipesCommon.OreDictStack(OreDictManager.ANY_PLASTIC.ingot(), 64),
               new RecipesCommon.OreDictStack(OreDictManager.GOLD.wireDense(), 32),
               new RecipesCommon.OreDictStack(OreDictManager.CU.pipe(), 8),
               new RecipesCommon.ComparableStack(ModItems.circuit, 32, ItemCircuit.EnumCircuitType.BASIC),
               new RecipesCommon.ComparableStack(ModItems.circuit, 1, ItemCircuit.EnumCircuitType.BISMOID)
            )
            .inputItemsEx(
               new RecipesCommon.OreDictStack(OreDictManager.ANY_RESISTANTALLOY.ingot(), 16),
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 8, ItemEnums.EnumExpensiveType.PLASTIC),
               new RecipesCommon.OreDictStack(OreDictManager.GOLD.wireDense(), 64),
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 8, ItemEnums.EnumExpensiveType.COMPUTER),
               new RecipesCommon.ComparableStack(ModItems.circuit, 8, ItemCircuit.EnumCircuitType.BISMOID)
            )
      );
      this.register(
         new GenericRecipe("ass.centrifuge")
            .setup(200, 100L)
            .outputItems(new ItemStack(ModBlocks.machine_centrifuge, 1))
            .inputItems(
               new RecipesCommon.ComparableStack(ModItems.centrifuge_element, 1),
               new RecipesCommon.OreDictStack(OreDictManager.ANY_PLASTIC.ingot(), 4),
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.plate(), 8),
               new RecipesCommon.OreDictStack(OreDictManager.CU.plate(), 4),
               new RecipesCommon.ComparableStack(ModItems.circuit, 1, ItemCircuit.EnumCircuitType.ANALOG)
            )
            .inputItemsEx(
               new RecipesCommon.ComparableStack(ModItems.centrifuge_element, 1),
               new RecipesCommon.OreDictStack(OreDictManager.ANY_PLASTIC.ingot(), 4),
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 3, ItemEnums.EnumExpensiveType.STEEL_PLATING),
               new RecipesCommon.OreDictStack(OreDictManager.CU.plateCast(), 4),
               new RecipesCommon.ComparableStack(ModItems.circuit, 1, ItemCircuit.EnumCircuitType.ANALOG)
            )
      );
      this.register(
         new GenericRecipe("ass.gascent")
            .setup(400, 100L)
            .outputItems(new ItemStack(ModBlocks.machine_gascent, 1))
            .inputItems(
               new RecipesCommon.ComparableStack(ModItems.centrifuge_element, 4),
               new RecipesCommon.OreDictStack(OreDictManager.ANY_PLASTIC.ingot(), 8),
               new RecipesCommon.OreDictStack(OreDictManager.DESH.ingot(), 2),
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.plate(), 8),
               new RecipesCommon.ComparableStack(ModItems.circuit, 1, ItemCircuit.EnumCircuitType.ADVANCED.ordinal())
            )
            .inputItemsEx(
               new RecipesCommon.ComparableStack(ModItems.centrifuge_element, 4),
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.plateWelded(), 4),
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 1, ItemEnums.EnumExpensiveType.HEAVY_FRAME),
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 1, ItemEnums.EnumExpensiveType.CIRCUIT)
            )
            .setPools528("528.gascent")
      );
      this.register(
         new GenericRecipe("ass.arcfurnace")
            .setup(200, 100L)
            .outputItems(new ItemStack(ModBlocks.machine_arc_furnace, 1))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.ANY_CONCRETE.any(), 12),
               new RecipesCommon.OreDictStack(OreDictManager.ANY_PLASTIC.ingot(), 8),
               new RecipesCommon.ComparableStack(ModItems.ingot_firebrick, 16),
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.plateCast(), 8),
               new RecipesCommon.ComparableStack(ModBlocks.machine_transformer, 1),
               new RecipesCommon.ComparableStack(ModItems.circuit, 1, ItemCircuit.EnumCircuitType.ANALOG.ordinal())
            )
            .inputItemsEx(
               new RecipesCommon.OreDictStack(OreDictManager.ANY_CONCRETE.any(), 12),
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 4, ItemEnums.EnumExpensiveType.HEAVY_FRAME),
               new RecipesCommon.ComparableStack(ModItems.ingot_firebrick, 16),
               new RecipesCommon.ComparableStack(ModBlocks.machine_transformer, 1),
               new RecipesCommon.ComparableStack(ModItems.circuit, 3, ItemCircuit.EnumCircuitType.ANALOG.ordinal())
            )
      );
      this.register(
         new GenericRecipe("ass.acidizer")
            .setup(200, 100L)
            .outputItems(new ItemStack(ModBlocks.machine_crystallizer, 1))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.plateWelded(), 2),
               new RecipesCommon.OreDictStack(OreDictManager.TI.shell(), 3),
               new RecipesCommon.OreDictStack(OreDictManager.DESH.ingot(), 4),
               new RecipesCommon.ComparableStack(ModItems.motor, 1),
               new RecipesCommon.ComparableStack(ModItems.circuit, 2, ItemCircuit.EnumCircuitType.BASIC)
            )
            .inputItemsEx(
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 2, ItemEnums.EnumExpensiveType.HEAVY_FRAME),
               new RecipesCommon.OreDictStack(OreDictManager.TI.shell(), 3),
               new RecipesCommon.ComparableStack(ModItems.motor, 1),
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 1, ItemEnums.EnumExpensiveType.CIRCUIT)
            )
      );
      this.register(
         new GenericRecipe("ass.electrolyzer")
            .setup(200, 100L)
            .outputItems(new ItemStack(ModBlocks.machine_electrolyser, 1))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.plateCast(), 8),
               new RecipesCommon.OreDictStack(OreDictManager.CU.plate(), 16),
               new RecipesCommon.OreDictStack(OreDictManager.RUBBER.ingot(), 8),
               new RecipesCommon.ComparableStack(ModItems.ingot_firebrick, 16),
               new RecipesCommon.ComparableStack(ModItems.arc_electrode, 1),
               new RecipesCommon.ComparableStack(ModItems.circuit, 4, ItemCircuit.EnumCircuitType.BASIC)
            )
            .inputItemsEx(
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 4, ItemEnums.EnumExpensiveType.HEAVY_FRAME),
               new RecipesCommon.OreDictStack(OreDictManager.RUBBER.ingot(), 8),
               new RecipesCommon.ComparableStack(ModItems.ingot_firebrick, 16),
               new RecipesCommon.ComparableStack(ModItems.coil_copper, 16),
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 4, ItemEnums.EnumExpensiveType.CIRCUIT)
            )
      );
      this.register(
         new GenericRecipe("ass.rtg")
            .setup(200, 100L)
            .outputItems(new ItemStack(ModBlocks.machine_rtg, 1))
            .inputItems(
               new RecipesCommon.ComparableStack(ModItems.rtg_unit, 3),
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.plate(), 4),
               new RecipesCommon.OreDictStack(OreDictManager.MINGRADE.wireFine(), 16),
               new RecipesCommon.OreDictStack(OreDictManager.ANY_PLASTIC.ingot(), 4)
            )
      );
      this.register(
         new GenericRecipe("ass.derrick")
            .setup(200, 100L)
            .outputItems(new ItemStack(ModBlocks.machine_well, 1))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.plate(), 8),
               new RecipesCommon.OreDictStack(OreDictManager.CU.plateCast(), 2),
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.pipe(), 4),
               new RecipesCommon.ComparableStack(ModItems.motor, 1),
               new RecipesCommon.ComparableStack(ModItems.drill_titanium, 1)
            )
            .inputItemsEx(
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 2, ItemEnums.EnumExpensiveType.STEEL_PLATING),
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.pipe(), 4),
               new RecipesCommon.ComparableStack(ModItems.motor, 3),
               new RecipesCommon.ComparableStack(ModItems.drill_titanium, 1)
            )
            .setPools528("528.steel")
      );
      this.register(
         new GenericRecipe("ass.pumpjack")
            .setup(400, 100L)
            .outputItems(new ItemStack(ModBlocks.machine_pumpjack, 1))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.DURA.plate(), 8),
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.plateWelded(), 8),
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.pipe(), 12),
               new RecipesCommon.ComparableStack(ModItems.motor_desh),
               new RecipesCommon.ComparableStack(ModItems.drill_titanium, 1)
            )
            .inputItemsEx(
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 1, ItemEnums.EnumExpensiveType.HEAVY_FRAME),
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.pipe(), 12),
               new RecipesCommon.ComparableStack(ModItems.motor_desh, 3),
               new RecipesCommon.ComparableStack(ModItems.drill_titanium, 1)
            )
            .setPools528("528.steel")
      );
      this.register(
         new GenericRecipe("ass.fracker")
            .setup(600, 100L)
            .outputItems(new ItemStack(ModBlocks.machine_fracking_tower, 1))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.shell(), 24),
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.pipe(), 12),
               new RecipesCommon.ComparableStack(ModBlocks.concrete_smooth, 64),
               new RecipesCommon.ComparableStack(ModItems.drill_titanium),
               new RecipesCommon.ComparableStack(ModItems.motor_desh, 2),
               new RecipesCommon.ComparableStack(ModItems.plate_desh, 24),
               new RecipesCommon.ComparableStack(ModItems.circuit, 16, ItemCircuit.EnumCircuitType.CAPACITOR)
            )
            .inputItemsEx(
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 4, ItemEnums.EnumExpensiveType.HEAVY_FRAME),
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 2, ItemEnums.EnumExpensiveType.FERRO_PLATING),
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.pipe(), 12),
               new RecipesCommon.ComparableStack(ModBlocks.concrete_smooth, 64),
               new RecipesCommon.ComparableStack(ModItems.drill_titanium),
               new RecipesCommon.ComparableStack(ModItems.motor_desh, 5),
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 4, ItemEnums.EnumExpensiveType.CIRCUIT)
            )
            .setPools528("528.plastic")
      );
      this.register(
         new GenericRecipe("ass.flarestack")
            .setup(100, 100L)
            .outputItems(new ItemStack(ModBlocks.machine_flare, 1))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.plate(), 12),
               new RecipesCommon.OreDictStack(OreDictManager.CU.plate(), 4),
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.shell(), 4),
               new RecipesCommon.ComparableStack(ModItems.thermo_element, 3)
            )
            .inputItemsEx(
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 8, ItemEnums.EnumExpensiveType.STEEL_PLATING),
               new RecipesCommon.OreDictStack(OreDictManager.CU.plate(), 4),
               new RecipesCommon.ComparableStack(ModItems.thermo_element, 3)
            )
            .setPools528("528.plastic")
      );
      this.register(
         new GenericRecipe("ass.refinery")
            .setup(200, 100L)
            .outputItems(new ItemStack(ModBlocks.machine_refinery, 1))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.plateWelded(), 3),
               new RecipesCommon.OreDictStack(OreDictManager.CU.plate(), 8),
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.shell(), 4),
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.pipe(), 12),
               new RecipesCommon.ComparableStack(ModItems.plate_polymer, 8),
               new RecipesCommon.ComparableStack(ModItems.circuit, 3, ItemCircuit.EnumCircuitType.ANALOG)
            )
            .inputItemsEx(
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 4, ItemEnums.EnumExpensiveType.STEEL_PLATING),
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.pipe(), 12),
               new RecipesCommon.ComparableStack(ModItems.plate_polymer, 8),
               new RecipesCommon.ComparableStack(ModItems.circuit, 5, ItemCircuit.EnumCircuitType.ANALOG)
            )
      );
      this.register(
         new GenericRecipe("ass.crackingtower")
            .setup(200, 100L)
            .outputItems(new ItemStack(ModBlocks.machine_catalytic_cracker, 1))
            .inputItems(
               new RecipesCommon.ComparableStack(ModBlocks.steel_scaffold, 16),
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.shell(), 6),
               new RecipesCommon.OreDictStack(OreDictManager.DESH.ingot(), 12),
               new RecipesCommon.OreDictStack(OreDictManager.NB.ingot(), 4)
            )
            .inputItemsEx(
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 2, ItemEnums.EnumExpensiveType.HEAVY_FRAME),
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 8, ItemEnums.EnumExpensiveType.STEEL_PLATING),
               new RecipesCommon.OreDictStack(OreDictManager.ANY_PLASTIC.ingot(), 16),
               new RecipesCommon.OreDictStack(OreDictManager.NB.ingot(), 4)
            )
            .setPools528("528.plastic")
      );
      this.register(
         new GenericRecipe("ass.radiolysis")
            .setup(200, 100L)
            .outputItems(new ItemStack(ModBlocks.machine_radiolysis, 1))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.shell(), 4),
               new RecipesCommon.OreDictStack(OreDictManager.ANY_RESISTANTALLOY.ingot(), 4),
               new RecipesCommon.OreDictStack(OreDictManager.PB.plate(), 12),
               new RecipesCommon.OreDictStack(OreDictManager.CU.plateCast(), 4),
               new RecipesCommon.OreDictStack(OreDictManager.RUBBER.ingot(), 8),
               new RecipesCommon.ComparableStack(ModItems.thermo_element, 8)
            )
            .inputItemsEx(
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 2, ItemEnums.EnumExpensiveType.HEAVY_FRAME),
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 4, ItemEnums.EnumExpensiveType.LEAD_PLATING),
               new RecipesCommon.OreDictStack(OreDictManager.CU.plateCast(), 4),
               new RecipesCommon.OreDictStack(OreDictManager.RUBBER.ingot(), 16),
               new RecipesCommon.ComparableStack(ModItems.thermo_element, 8)
            )
      );
      this.register(
         new GenericRecipe("ass.coker")
            .setup(200, 100L)
            .outputItems(new ItemStack(ModBlocks.machine_coker, 1))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.plateWelded(), 8),
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.shell(), 4),
               new RecipesCommon.OreDictStack(OreDictManager.CU.plate(), 8),
               new RecipesCommon.OreDictStack(OreDictManager.RUBBER.ingot(), 4),
               new RecipesCommon.OreDictStack(OreDictManager.NB.ingot(), 4)
            )
            .inputItemsEx(
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 4, ItemEnums.EnumExpensiveType.HEAVY_FRAME),
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 8, ItemEnums.EnumExpensiveType.STEEL_PLATING),
               new RecipesCommon.OreDictStack(OreDictManager.RUBBER.ingot(), 16),
               new RecipesCommon.OreDictStack(OreDictManager.NB.ingot(), 4)
            )
            .setPools528("528.rubber")
      );
      this.register(
         new GenericRecipe("ass.vaccumrefinery")
            .setup(200, 100L)
            .outputItems(new ItemStack(ModBlocks.machine_vacuum_distill, 1))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.plateCast(), 16),
               new RecipesCommon.OreDictStack(OreDictManager.CU.plate(), 16),
               new RecipesCommon.OreDictStack(OreDictManager.ANY_RESISTANTALLOY.ingot(), 4),
               new RecipesCommon.ComparableStack(ModItems.sphere_steel, 1),
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.pipe(), 12),
               new RecipesCommon.ComparableStack(ModItems.motor_desh, 3),
               new RecipesCommon.ComparableStack(ModItems.circuit, 4, ItemCircuit.EnumCircuitType.CHIP_BISMOID)
            )
            .inputItemsEx(
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 2, ItemEnums.EnumExpensiveType.BRONZE_TUBES),
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 2, ItemEnums.EnumExpensiveType.FERRO_PLATING),
               new RecipesCommon.OreDictStack(OreDictManager.DURA.pipe(), 16),
               new RecipesCommon.ComparableStack(ModItems.motor_bismuth, 3),
               new RecipesCommon.ComparableStack(ModItems.circuit, 16, ItemCircuit.EnumCircuitType.CHIP_BISMOID),
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 1, ItemEnums.EnumExpensiveType.COMPUTER)
            )
      );
      this.register(
         new GenericRecipe("ass.reformer")
            .setup(200, 100L)
            .outputItems(new ItemStack(ModBlocks.machine_catalytic_reformer, 1))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.plateCast(), 12),
               new RecipesCommon.OreDictStack(OreDictManager.CU.plate(), 8),
               new RecipesCommon.OreDictStack(OreDictManager.NB.ingot(), 8),
               new RecipesCommon.OreDictStack(OreDictManager.ANY_RESISTANTALLOY.ingot(), 4),
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.shell(), 3),
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.pipe(), 8),
               new RecipesCommon.ComparableStack(ModItems.motor, 1),
               new RecipesCommon.ComparableStack(ModItems.circuit, 1, ItemCircuit.EnumCircuitType.BISMOID)
            )
            .inputItemsEx(
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 2, ItemEnums.EnumExpensiveType.BRONZE_TUBES),
               new RecipesCommon.OreDictStack(OreDictManager.NB.ingot(), 8),
               new RecipesCommon.OreDictStack(OreDictManager.ANY_RESISTANTALLOY.ingot(), 4),
               new RecipesCommon.OreDictStack(OreDictManager.DURA.pipe(), 16),
               new RecipesCommon.ComparableStack(ModItems.motor_bismuth, 8),
               new RecipesCommon.ComparableStack(ModItems.circuit, 4, ItemCircuit.EnumCircuitType.BISMOID),
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 1, ItemEnums.EnumExpensiveType.COMPUTER)
            )
            .setPools528("528.hardplastic")
      );
      this.register(
         new GenericRecipe("ass.hydrotreater")
            .setup(200, 100L)
            .outputItems(new ItemStack(ModBlocks.machine_hydrotreater, 1))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.plateWelded(), 8),
               new RecipesCommon.OreDictStack(OreDictManager.CU.plateCast(), 4),
               new RecipesCommon.OreDictStack(OreDictManager.NB.ingot(), 8),
               new RecipesCommon.OreDictStack(OreDictManager.ANY_RESISTANTALLOY.ingot(), 4),
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.shell(), 2),
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.pipe(), 8),
               new RecipesCommon.ComparableStack(ModItems.motor_desh, 2),
               new RecipesCommon.ComparableStack(ModItems.circuit, 1, ItemCircuit.EnumCircuitType.BISMOID)
            )
            .inputItemsEx(
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 2, ItemEnums.EnumExpensiveType.BRONZE_TUBES),
               new RecipesCommon.OreDictStack(OreDictManager.NB.ingot(), 8),
               new RecipesCommon.OreDictStack(OreDictManager.ANY_RESISTANTALLOY.ingot(), 4),
               new RecipesCommon.OreDictStack(OreDictManager.DURA.pipe(), 16),
               new RecipesCommon.ComparableStack(ModItems.motor_bismuth, 8),
               new RecipesCommon.ComparableStack(ModItems.circuit, 4, ItemCircuit.EnumCircuitType.BISMOID),
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 1, ItemEnums.EnumExpensiveType.COMPUTER)
            )
            .setPools528("528.hardplastic")
      );
      this.register(
         new GenericRecipe("ass.pyrooven")
            .setup(300, 100L)
            .outputItems(new ItemStack(ModBlocks.machine_pyrooven, 1))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.plateWelded(), 16),
               new RecipesCommon.OreDictStack(OreDictManager.ANY_HARDPLASTIC.ingot(), 24),
               new RecipesCommon.OreDictStack(OreDictManager.CU.pipe(), 12),
               new RecipesCommon.ComparableStack(ModItems.motor_desh, 1),
               new RecipesCommon.ComparableStack(ModItems.circuit, 1, ItemCircuit.EnumCircuitType.BISMOID)
            )
            .inputItemsEx(
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 6, ItemEnums.EnumExpensiveType.BRONZE_TUBES),
               new RecipesCommon.OreDictStack(OreDictManager.ANY_HARDPLASTIC.ingot(), 32),
               new RecipesCommon.ComparableStack(ModItems.ingot_cft, 4),
               new RecipesCommon.ComparableStack(ModItems.motor_bismuth, 4),
               new RecipesCommon.ComparableStack(ModItems.circuit, 4, ItemCircuit.EnumCircuitType.BISMOID),
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 2, ItemEnums.EnumExpensiveType.COMPUTER)
            )
            .setPools528("528.hardplastic")
      );
      this.register(
         new GenericRecipe("ass.liquefactor")
            .setup(200, 100L)
            .outputItems(new ItemStack(ModBlocks.machine_liquefactor, 1))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.shell(), 4),
               new RecipesCommon.OreDictStack(OreDictManager.CU.plate(), 12),
               new RecipesCommon.OreDictStack(OreDictManager.ANY_TAR.any(), 4),
               new RecipesCommon.ComparableStack(ModItems.circuit, 12, ItemCircuit.EnumCircuitType.CAPACITOR),
               new RecipesCommon.ComparableStack(ModItems.coil_tungsten, 8)
            )
            .inputItemsEx(
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 1, ItemEnums.EnumExpensiveType.HEAVY_FRAME),
               new RecipesCommon.OreDictStack(OreDictManager.ANY_TAR.any(), 16),
               new RecipesCommon.ComparableStack(ModItems.circuit, 16, ItemCircuit.EnumCircuitType.CAPACITOR)
            )
      );
      this.register(
         new GenericRecipe("ass.solidifier")
            .setup(200, 100L)
            .outputItems(new ItemStack(ModBlocks.machine_solidifier, 1))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.shell(), 4),
               new RecipesCommon.OreDictStack(OreDictManager.AL.plate(), 12),
               new RecipesCommon.OreDictStack(OreDictManager.ANY_PLASTIC.ingot(), 4),
               new RecipesCommon.ComparableStack(ModItems.circuit, 12, ItemCircuit.EnumCircuitType.CAPACITOR),
               new RecipesCommon.ComparableStack(ModItems.coil_copper, 4)
            )
            .inputItemsEx(
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 1, ItemEnums.EnumExpensiveType.HEAVY_FRAME),
               new RecipesCommon.OreDictStack(OreDictManager.ANY_PLASTIC.ingot(), 16),
               new RecipesCommon.ComparableStack(ModItems.circuit, 16, ItemCircuit.EnumCircuitType.CAPACITOR)
            )
      );
      this.register(
         new GenericRecipe("ass.compressor")
            .setup(200, 100L)
            .outputItems(new ItemStack(ModBlocks.machine_compressor, 1))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.plateCast(), 8),
               new RecipesCommon.OreDictStack(OreDictManager.CU.plate(), 4),
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.shell(), 2),
               new RecipesCommon.ComparableStack(ModItems.motor, 3),
               new RecipesCommon.ComparableStack(ModItems.circuit, 1, ItemCircuit.EnumCircuitType.ANALOG)
            )
            .inputItemsEx(
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 3, ItemEnums.EnumExpensiveType.STEEL_PLATING),
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.shell(), 4),
               new RecipesCommon.ComparableStack(ModItems.motor, 3),
               new RecipesCommon.ComparableStack(ModItems.circuit, 3, ItemCircuit.EnumCircuitType.ANALOG)
            )
      );
      this.register(
         new GenericRecipe("ass.compactcompressor")
            .setup(200, 100L)
            .outputItems(new ItemStack(ModBlocks.machine_compressor_compact, 1))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.plateCast(), 8),
               new RecipesCommon.OreDictStack(OreDictManager.TI.shell(), 4),
               new RecipesCommon.OreDictStack(OreDictManager.CU.pipe(), 4),
               new RecipesCommon.ComparableStack(ModItems.motor, 2),
               new RecipesCommon.ComparableStack(ModItems.circuit, 4, ItemCircuit.EnumCircuitType.BASIC)
            )
            .inputItemsEx(
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 4, ItemEnums.EnumExpensiveType.STEEL_PLATING),
               new RecipesCommon.OreDictStack(OreDictManager.CU.pipe(), 16),
               new RecipesCommon.ComparableStack(ModItems.motor, 3),
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 1, ItemEnums.EnumExpensiveType.CIRCUIT)
            )
      );
      this.register(
         new GenericRecipe("ass.epress")
            .setup(100, 100L)
            .outputItems(new ItemStack(ModBlocks.machine_epress, 1))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.plate(), 8),
               new RecipesCommon.OreDictStack(OreDictManager.ANY_RUBBER.ingot(), 4),
               new RecipesCommon.ComparableStack(ModItems.part_generic, 2, ItemGenericPart.EnumPartType.PISTON_HYDRAULIC.ordinal()),
               new RecipesCommon.ComparableStack(ModItems.circuit, 1, ItemCircuit.EnumCircuitType.BASIC)
            )
            .inputItemsEx(
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 1, ItemEnums.EnumExpensiveType.HEAVY_FRAME),
               new RecipesCommon.ComparableStack(ModItems.part_generic, 4, ItemGenericPart.EnumPartType.PISTON_HYDRAULIC.ordinal()),
               new RecipesCommon.ComparableStack(ModItems.circuit, 4, ItemCircuit.EnumCircuitType.BASIC)
            )
      );
      this.register(
         new GenericRecipe("ass.fel")
            .setup(400, 100L)
            .outputItems(new ItemStack(ModBlocks.machine_fel, 1))
            .inputItems(
               new RecipesCommon.ComparableStack(ModItems.battery_pack, 1, ItemBatteryPack.EnumBatteryPack.BATTERY_LITHIUM),
               new RecipesCommon.OreDictStack(OreDictManager.GOLD.wireDense(), 64),
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.plateCast(), 12),
               new RecipesCommon.OreDictStack(OreDictManager.ANY_PLASTIC.ingot(), 16),
               new RecipesCommon.ComparableStack(ModItems.part_generic, 4, ItemGenericPart.EnumPartType.GLASS_POLARIZED),
               new RecipesCommon.ComparableStack(ModItems.circuit, 16, ItemCircuit.EnumCircuitType.CAPACITOR),
               new RecipesCommon.ComparableStack(ModItems.circuit, 4, ItemCircuit.EnumCircuitType.BASIC)
            )
            .inputItemsEx(
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 3, ItemEnums.EnumExpensiveType.FERRO_PLATING),
               new RecipesCommon.OreDictStack(OreDictManager.GOLD.wireDense(), 64),
               new RecipesCommon.OreDictStack(OreDictManager.ANY_PLASTIC.ingot(), 16),
               new RecipesCommon.ComparableStack(ModItems.part_generic, 4, ItemGenericPart.EnumPartType.GLASS_POLARIZED),
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 3, ItemEnums.EnumExpensiveType.CIRCUIT)
            )
      );
      this.register(
         new GenericRecipe("ass.silex")
            .setup(400, 100L)
            .outputItems(new ItemStack(ModBlocks.machine_silex, 1))
            .inputItems(
               new RecipesCommon.ComparableStack(ModBlocks.glass_quartz, 16),
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.plateCast(), 8),
               new RecipesCommon.OreDictStack(OreDictManager.DESH.ingot(), 4),
               new RecipesCommon.OreDictStack(OreDictManager.RUBBER.ingot(), 8),
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.pipe(), 8)
            )
            .inputItemsEx(
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 2, ItemEnums.EnumExpensiveType.FERRO_PLATING),
               new RecipesCommon.ComparableStack(ModBlocks.glass_quartz, 16),
               new RecipesCommon.OreDictStack(OreDictManager.RUBBER.ingot(), 16)
            )
      );
      this.register(
         new GenericRecipe("ass.excavator")
            .setup(200, 100L)
            .outputItems(new ItemStack(ModBlocks.machine_excavator, 1))
            .inputItems(
               new RecipesCommon.ComparableStack(Blocks.stonebrick, 8),
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.ingot(), 8),
               new RecipesCommon.OreDictStack(OreDictManager.IRON.ingot(), 8),
               new RecipesCommon.ComparableStack(ModItems.motor, 2),
               new RecipesCommon.ComparableStack(ModItems.circuit, 1, ItemCircuit.EnumCircuitType.ANALOG)
            )
      );
      this.register(
         new GenericRecipe("ass.drillsteel")
            .setup(100, 100L)
            .outputItems(new ItemStack(ModItems.drillbit, 1, ItemDrillbit.EnumDrillType.STEEL.ordinal()))
            .inputItems(new RecipesCommon.OreDictStack(OreDictManager.STEEL.ingot(), 12), new RecipesCommon.OreDictStack(OreDictManager.W.ingot(), 4))
      );
      this.register(
         new GenericRecipe("ass.drillsteeldiamond")
            .setup(100, 100L)
            .outputItems(new ItemStack(ModItems.drillbit, 1, ItemDrillbit.EnumDrillType.STEEL_DIAMOND.ordinal()))
            .inputItems(
               new RecipesCommon.ComparableStack(ModItems.drillbit, 1, ItemDrillbit.EnumDrillType.STEEL.ordinal()),
               new RecipesCommon.OreDictStack(OreDictManager.DIAMOND.dust(), 16)
            )
      );
      this.register(
         new GenericRecipe("ass.drilldura")
            .setup(100, 100L)
            .outputItems(new ItemStack(ModItems.drillbit, 1, ItemDrillbit.EnumDrillType.HSS.ordinal()))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.DURA.ingot(), 12),
               new RecipesCommon.OreDictStack(OreDictManager.ANY_PLASTIC.ingot(), 12),
               new RecipesCommon.OreDictStack(OreDictManager.TI.ingot(), 8)
            )
      );
      this.register(
         new GenericRecipe("ass.drillduradiamond")
            .setup(100, 100L)
            .outputItems(new ItemStack(ModItems.drillbit, 1, ItemDrillbit.EnumDrillType.HSS_DIAMOND.ordinal()))
            .inputItems(
               new RecipesCommon.ComparableStack(ModItems.drillbit, 1, ItemDrillbit.EnumDrillType.HSS.ordinal()),
               new RecipesCommon.OreDictStack(OreDictManager.DIAMOND.dust(), 24)
            )
      );
      this.register(
         new GenericRecipe("ass.drilldesh")
            .setup(100, 100L)
            .outputItems(new ItemStack(ModItems.drillbit, 1, ItemDrillbit.EnumDrillType.DESH.ordinal()))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.DESH.ingot(), 16),
               new RecipesCommon.OreDictStack(OreDictManager.RUBBER.ingot(), 12),
               new RecipesCommon.OreDictStack(OreDictManager.NB.ingot(), 4)
            )
      );
      this.register(
         new GenericRecipe("ass.drilldeshdiamond")
            .setup(100, 100L)
            .outputItems(new ItemStack(ModItems.drillbit, 1, ItemDrillbit.EnumDrillType.DESH_DIAMOND.ordinal()))
            .inputItems(
               new RecipesCommon.ComparableStack(ModItems.drillbit, 1, ItemDrillbit.EnumDrillType.DESH.ordinal()),
               new RecipesCommon.OreDictStack(OreDictManager.DIAMOND.dust(), 32)
            )
      );
      this.register(
         new GenericRecipe("ass.drilltc")
            .setup(100, 100L)
            .outputItems(new ItemStack(ModItems.drillbit, 1, ItemDrillbit.EnumDrillType.TCALLOY.ordinal()))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.ANY_RESISTANTALLOY.ingot(), 20),
               new RecipesCommon.OreDictStack(OreDictManager.DESH.ingot(), 12),
               new RecipesCommon.OreDictStack(OreDictManager.RUBBER.ingot(), 8)
            )
      );
      this.register(
         new GenericRecipe("ass.drilltcdiamond")
            .setup(100, 100L)
            .outputItems(new ItemStack(ModItems.drillbit, 1, ItemDrillbit.EnumDrillType.TCALLOY_DIAMOND.ordinal()))
            .inputItems(
               new RecipesCommon.ComparableStack(ModItems.drillbit, 1, ItemDrillbit.EnumDrillType.TCALLOY.ordinal()),
               new RecipesCommon.OreDictStack(OreDictManager.DIAMOND.dust(), 48)
            )
      );
      this.register(
         new GenericRecipe("ass.drillferro")
            .setup(100, 100L)
            .outputItems(new ItemStack(ModItems.drillbit, 1, ItemDrillbit.EnumDrillType.FERRO.ordinal()))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.FERRO.ingot(), 24),
               new RecipesCommon.OreDictStack(OreDictManager.ANY_RESISTANTALLOY.ingot(), 12),
               new RecipesCommon.OreDictStack(OreDictManager.BI.ingot(), 4)
            )
      );
      this.register(
         new GenericRecipe("ass.drillferrodiamond")
            .setup(100, 100L)
            .outputItems(new ItemStack(ModItems.drillbit, 1, ItemDrillbit.EnumDrillType.FERRO_DIAMOND.ordinal()))
            .inputItems(
               new RecipesCommon.ComparableStack(ModItems.drillbit, 1, ItemDrillbit.EnumDrillType.FERRO.ordinal()),
               new RecipesCommon.OreDictStack(OreDictManager.DIAMOND.dust(), 56)
            )
      );
      this.register(
         new GenericRecipe("ass.slopper")
            .setup(200, 100L)
            .outputItems(new ItemStack(ModBlocks.machine_ore_slopper, 1))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.plateCast(), 6),
               new RecipesCommon.OreDictStack(OreDictManager.TI.plate(), 8),
               new RecipesCommon.OreDictStack(OreDictManager.CU.pipe(), 3),
               new RecipesCommon.ComparableStack(ModItems.motor, 3),
               new RecipesCommon.ComparableStack(ModItems.circuit, 1, ItemCircuit.EnumCircuitType.ANALOG)
            )
      );
      this.register(
         new GenericRecipe("ass.mininglaser")
            .setup(400, 100L)
            .outputItems(new ItemStack(ModBlocks.machine_mining_laser, 1))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.plate(), 16),
               new RecipesCommon.OreDictStack(OreDictManager.TI.shell(), 4),
               new RecipesCommon.OreDictStack(OreDictManager.DURA.plate(), 4),
               new RecipesCommon.ComparableStack(ModItems.crystal_redstone, 3),
               new RecipesCommon.ComparableStack(Items.diamond, 3),
               new RecipesCommon.OreDictStack(OreDictManager.ANY_PLASTIC.ingot(), 8),
               new RecipesCommon.ComparableStack(ModItems.motor, 3)
            )
            .inputItemsEx(
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 4, ItemEnums.EnumExpensiveType.HEAVY_FRAME),
               new RecipesCommon.OreDictStack(OreDictManager.DURA.plate(), 4),
               new RecipesCommon.ComparableStack(ModItems.crystal_redstone, 12),
               new RecipesCommon.OreDictStack(OreDictManager.ANY_PLASTIC.ingot(), 16),
               new RecipesCommon.ComparableStack(ModItems.motor_desh, 3)
            )
      );
      this.register(
         new GenericRecipe("ass.teleporter")
            .setup(100, 100L)
            .outputItems(new ItemStack(ModBlocks.machine_teleporter, 1))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.TI.plate(), 12),
               new RecipesCommon.OreDictStack(OreDictManager.DURA.plate(), 12),
               new RecipesCommon.OreDictStack(OreDictManager.GOLD.wireFine(), 32),
               new RecipesCommon.ComparableStack(ModItems.entanglement_kit, 1),
               new RecipesCommon.ComparableStack(ModItems.battery_pack, 1, ItemBatteryPack.EnumBatteryPack.BATTERY_LITHIUM)
            )
      );
      this.register(
         new GenericRecipe("ass.radar")
            .setup(300, 100L)
            .outputItems(new ItemStack(ModBlocks.machine_radar, 1))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.plate(), 12),
               new RecipesCommon.OreDictStack(OreDictManager.ANY_RUBBER.ingot(), 12),
               new RecipesCommon.ComparableStack(ModItems.magnetron, 5),
               new RecipesCommon.ComparableStack(ModItems.motor, 1),
               new RecipesCommon.ComparableStack(ModItems.circuit, 8, ItemCircuit.EnumCircuitType.BASIC.ordinal()),
               new RecipesCommon.ComparableStack(ModItems.crt_display, 4)
            )
            .inputItemsEx(
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 2, ItemEnums.EnumExpensiveType.HEAVY_FRAME),
               new RecipesCommon.ComparableStack(ModItems.magnetron, 16),
               new RecipesCommon.ComparableStack(ModItems.motor, 3),
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 2, ItemEnums.EnumExpensiveType.CIRCUIT),
               new RecipesCommon.ComparableStack(ModItems.crt_display, 4)
            )
      );
      this.register(
         new GenericRecipe("ass.radarlarge")
            .setup(400, 100L)
            .outputItems(new ItemStack(ModBlocks.machine_radar_large, 1))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.plateWelded(), 6),
               new RecipesCommon.OreDictStack(OreDictManager.ANY_RESISTANTALLOY.ingot(), 4),
               new RecipesCommon.OreDictStack(OreDictManager.ANY_RUBBER.ingot(), 24),
               new RecipesCommon.ComparableStack(ModItems.magnetron, 16),
               new RecipesCommon.ComparableStack(ModItems.motor_desh, 1),
               new RecipesCommon.ComparableStack(ModItems.circuit, 4, ItemCircuit.EnumCircuitType.ADVANCED),
               new RecipesCommon.ComparableStack(ModItems.crt_display, 4)
            )
            .inputItemsEx(
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 4, ItemEnums.EnumExpensiveType.HEAVY_FRAME),
               new RecipesCommon.OreDictStack(OreDictManager.ANY_RESISTANTALLOY.ingot(), 8),
               new RecipesCommon.OreDictStack(OreDictManager.ANY_RUBBER.ingot(), 24),
               new RecipesCommon.ComparableStack(ModItems.magnetron, 16),
               new RecipesCommon.ComparableStack(ModItems.motor_desh, 3),
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 6, ItemEnums.EnumExpensiveType.CIRCUIT),
               new RecipesCommon.ComparableStack(ModItems.crt_display, 4)
            )
      );
      this.register(
         new GenericRecipe("ass.forcefield")
            .setup(600, 100L)
            .outputItems(new ItemStack(ModBlocks.machine_forcefield, 1))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.DURA.plate(), 8),
               new RecipesCommon.ComparableStack(ModItems.plate_desh, 4),
               new RecipesCommon.ComparableStack(ModItems.coil_gold_torus, 6),
               new RecipesCommon.ComparableStack(ModItems.coil_magnetized_tungsten, 12),
               new RecipesCommon.ComparableStack(ModItems.motor, 1),
               new RecipesCommon.ComparableStack(ModItems.upgrade_radius, 1),
               new RecipesCommon.ComparableStack(ModItems.upgrade_health, 1),
               new RecipesCommon.ComparableStack(ModItems.circuit, 4, ItemCircuit.EnumCircuitType.ADVANCED),
               new RecipesCommon.ComparableStack(ModBlocks.machine_transformer, 1)
            )
      );
      this.register(
         new GenericRecipe("ass.strandcaster")
            .setup(200, 100L)
            .outputItems(new ItemStack(ModBlocks.machine_strand_caster, 1))
            .inputItems(
               new RecipesCommon.ComparableStack(ModItems.ingot_firebrick, 16),
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.plateCast(), 6),
               new RecipesCommon.OreDictStack(OreDictManager.CU.plateWelded(), 2),
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.shell(), 2),
               new RecipesCommon.OreDictStack(OreDictManager.ANY_CONCRETE.any(), 8)
            )
            .inputItemsEx(
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 8, ItemEnums.EnumExpensiveType.STEEL_PLATING),
               new RecipesCommon.ComparableStack(ModItems.ingot_firebrick, 16),
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.shell(), 4),
               new RecipesCommon.OreDictStack(OreDictManager.ANY_CONCRETE.any(), 8)
            )
      );
      this.register(
         new GenericRecipe("ass.assemfac")
            .setup(400, 100L)
            .outputItems(new ItemStack(ModBlocks.machine_assembly_factory, 1))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.DURA.ingot(), 16),
               new RecipesCommon.OreDictStack(OreDictManager.ANY_RESISTANTALLOY.ingot(), 8),
               new RecipesCommon.OreDictStack(OreDictManager.RUBBER.ingot(), 16),
               new RecipesCommon.OreDictStack(OreDictManager.B.ingot(), 8),
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.shell(), 4),
               new RecipesCommon.ComparableStack(ModItems.motor, 12),
               new RecipesCommon.ComparableStack(ModItems.circuit, 16, ItemCircuit.EnumCircuitType.BASIC)
            )
            .inputItemsEx(
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 4, ItemEnums.EnumExpensiveType.HEAVY_FRAME),
               new RecipesCommon.OreDictStack(OreDictManager.ANY_RESISTANTALLOY.ingot(), 16),
               new RecipesCommon.OreDictStack(OreDictManager.RUBBER.ingot(), 16),
               new RecipesCommon.OreDictStack(OreDictManager.B.ingot(), 8),
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.shell(), 4),
               new RecipesCommon.ComparableStack(ModItems.motor, 24),
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 4, ItemEnums.EnumExpensiveType.CIRCUIT)
            )
      );
      this.register(
         new GenericRecipe("ass.chemfac")
            .setup(400, 100L)
            .outputItems(new ItemStack(ModBlocks.machine_chemical_factory, 1))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.DURA.ingot(), 16),
               new RecipesCommon.OreDictStack(OreDictManager.ANY_RESISTANTALLOY.ingot(), 8),
               new RecipesCommon.OreDictStack(OreDictManager.RUBBER.ingot(), 16),
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.shell(), 12),
               new RecipesCommon.OreDictStack(OreDictManager.CU.pipe(), 8),
               new RecipesCommon.ComparableStack(ModItems.motor_desh, 4),
               new RecipesCommon.ComparableStack(ModItems.coil_tungsten, 16),
               new RecipesCommon.ComparableStack(ModItems.circuit, 16, ItemCircuit.EnumCircuitType.BASIC)
            )
            .inputItemsEx(
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 4, ItemEnums.EnumExpensiveType.HEAVY_FRAME),
               new RecipesCommon.OreDictStack(OreDictManager.ANY_RESISTANTALLOY.ingot(), 16),
               new RecipesCommon.OreDictStack(OreDictManager.RUBBER.ingot(), 16),
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.shell(), 12),
               new RecipesCommon.OreDictStack(OreDictManager.CU.pipe(), 16),
               new RecipesCommon.ComparableStack(ModItems.motor_desh, 16),
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 4, ItemEnums.EnumExpensiveType.CIRCUIT)
            )
      );
      this.register(
         new GenericRecipe("ass.dieselgen")
            .setup(200, 100L)
            .outputItems(new ItemStack(ModBlocks.machine_diesel, 1))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.shell(), 1),
               new RecipesCommon.OreDictStack(OreDictManager.CU.plateCast(), 2),
               new RecipesCommon.ComparableStack(ModItems.coil_copper, 4)
            )
            .inputItemsEx(
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 1, ItemEnums.EnumExpensiveType.STEEL_PLATING),
               new RecipesCommon.OreDictStack(OreDictManager.CU.pipe(), 2),
               new RecipesCommon.ComparableStack(ModItems.coil_copper, 4)
            )
      );
      this.register(
         new GenericRecipe("ass.combustiongen")
            .setup(300, 100L)
            .outputItems(new ItemStack(ModBlocks.machine_combustion_engine, 1))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.plate(), 16),
               new RecipesCommon.OreDictStack(OreDictManager.CU.ingot(), 12),
               new RecipesCommon.OreDictStack(OreDictManager.GOLD.wireDense(), 8),
               new RecipesCommon.ComparableStack(ModItems.canister_empty, 4),
               new RecipesCommon.ComparableStack(ModItems.circuit, 1, ItemCircuit.EnumCircuitType.BASIC)
            )
            .inputItemsEx(
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 2, ItemEnums.EnumExpensiveType.HEAVY_FRAME),
               new RecipesCommon.OreDictStack(OreDictManager.GOLD.wireDense(), 16),
               new RecipesCommon.ComparableStack(ModItems.canister_empty, 4),
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 1, ItemEnums.EnumExpensiveType.CIRCUIT)
            )
      );
      this.register(
         new GenericRecipe("ass.pistonsetsteel")
            .setup(200, 100L)
            .outputItems(new ItemStack(ModItems.piston_set, 1, ItemPistons.EnumPistonType.STEEL.ordinal()))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.plate(), 16),
               new RecipesCommon.OreDictStack(OreDictManager.CU.plate(), 4),
               new RecipesCommon.OreDictStack(OreDictManager.W.ingot(), 8),
               new RecipesCommon.OreDictStack(OreDictManager.W.bolt(), 16)
            )
      );
      this.register(
         new GenericRecipe("ass.pistonsetdura")
            .setup(200, 100L)
            .outputItems(new ItemStack(ModItems.piston_set, 1, ItemPistons.EnumPistonType.DURA.ordinal()))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.DURA.ingot(), 24),
               new RecipesCommon.OreDictStack(OreDictManager.TI.plate(), 8),
               new RecipesCommon.OreDictStack(OreDictManager.W.ingot(), 8),
               new RecipesCommon.OreDictStack(OreDictManager.DURA.bolt(), 16)
            )
      );
      this.register(
         new GenericRecipe("ass.pistonsetdesh")
            .setup(200, 100L)
            .outputItems(new ItemStack(ModItems.piston_set, 1, ItemPistons.EnumPistonType.DESH.ordinal()))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.DESH.ingot(), 24),
               new RecipesCommon.OreDictStack(OreDictManager.ANY_PLASTIC.ingot(), 12),
               new RecipesCommon.OreDictStack(OreDictManager.CU.plate(), 24),
               new RecipesCommon.OreDictStack(OreDictManager.W.ingot(), 16),
               new RecipesCommon.OreDictStack(OreDictManager.DURA.pipe(), 4)
            )
      );
      this.register(
         new GenericRecipe("ass.pistonsetstar")
            .setup(200, 100L)
            .outputItems(new ItemStack(ModItems.piston_set, 1, ItemPistons.EnumPistonType.STARMETAL.ordinal()))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.STAR.ingot(), 24),
               new RecipesCommon.OreDictStack(OreDictManager.RUBBER.ingot(), 16),
               new RecipesCommon.OreDictStack(OreDictManager.BIGMT.plate(), 24),
               new RecipesCommon.OreDictStack(OreDictManager.NB.ingot(), 16),
               new RecipesCommon.OreDictStack(OreDictManager.DURA.pipe(), 4)
            )
      );
      this.register(
         new GenericRecipe("ass.turbofan")
            .setup(300, 100L)
            .outputItems(new ItemStack(ModBlocks.machine_turbofan, 1))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.TI.shell(), 8),
               new RecipesCommon.OreDictStack(OreDictManager.DURA.pipe(), 4),
               new RecipesCommon.OreDictStack(OreDictManager.ANY_PLASTIC.ingot(), 12),
               new RecipesCommon.ComparableStack(ModItems.turbine_tungsten, 1),
               new RecipesCommon.OreDictStack(OreDictManager.GOLD.wireDense(), 12),
               new RecipesCommon.ComparableStack(ModItems.circuit, 3, ItemCircuit.EnumCircuitType.BASIC.ordinal())
            )
            .inputItemsEx(
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 3, ItemEnums.EnumExpensiveType.HEAVY_FRAME),
               new RecipesCommon.OreDictStack(OreDictManager.ANY_PLASTIC.ingot(), 16),
               new RecipesCommon.ComparableStack(ModItems.turbine_tungsten, 3),
               new RecipesCommon.OreDictStack(OreDictManager.GOLD.wireDense(), 16),
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 3, ItemEnums.EnumExpensiveType.CIRCUIT)
            )
      );
      this.register(
         new GenericRecipe("ass.gasturbine")
            .setup(400, 100L)
            .outputItems(new ItemStack(ModBlocks.machine_turbinegas, 1))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.shell(), 10),
               new RecipesCommon.OreDictStack(OreDictManager.GOLD.wireDense(), 12),
               new RecipesCommon.OreDictStack(OreDictManager.DURA.pipe(), 4),
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.pipe(), 4),
               new RecipesCommon.ComparableStack(ModItems.turbine_tungsten, 1),
               new RecipesCommon.OreDictStack(OreDictManager.RUBBER.ingot(), 12),
               new RecipesCommon.ComparableStack(ModItems.circuit, 3, ItemCircuit.EnumCircuitType.BASIC.ordinal())
            )
            .inputItemsEx(
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 4, ItemEnums.EnumExpensiveType.HEAVY_FRAME),
               new RecipesCommon.OreDictStack(OreDictManager.GOLD.wireDense(), 16),
               new RecipesCommon.OreDictStack(OreDictManager.DURA.pipe(), 16),
               new RecipesCommon.ComparableStack(ModItems.turbine_tungsten, 2),
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 3, ItemEnums.EnumExpensiveType.CIRCUIT)
            )
      );
      this.register(
         new GenericRecipe("ass.hephaestus")
            .setup(200, 100L)
            .outputItems(new ItemStack(ModBlocks.machine_hephaestus, 1))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.pipe(), 12),
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.ingot(), 24),
               new RecipesCommon.OreDictStack(OreDictManager.CU.plate(), 24),
               new RecipesCommon.OreDictStack(OreDictManager.NB.ingot(), 4),
               new RecipesCommon.OreDictStack(OreDictManager.RUBBER.ingot(), 12),
               new RecipesCommon.ComparableStack(ModBlocks.glass_quartz, 16)
            )
            .inputItemsEx(
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 4, ItemEnums.EnumExpensiveType.HEAVY_FRAME),
               new RecipesCommon.OreDictStack(OreDictManager.NB.ingot(), 16),
               new RecipesCommon.OreDictStack(OreDictManager.RUBBER.ingot(), 16),
               new RecipesCommon.ComparableStack(ModBlocks.glass_quartz, 16)
            )
      );
      this.register(
         new GenericRecipe("ass.iturbine")
            .setup(200, 100L)
            .outputItems(new ItemStack(ModBlocks.machine_industrial_turbine, 1))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.plate(), 16),
               new RecipesCommon.OreDictStack(OreDictManager.RUBBER.ingot(), 4),
               new RecipesCommon.ComparableStack(ModItems.turbine_titanium, 2),
               new RecipesCommon.OreDictStack(OreDictManager.GOLD.wireDense(), 4),
               new RecipesCommon.OreDictStack(OreDictManager.DURA.pipe(), 4),
               new RecipesCommon.ComparableStack(ModItems.circuit, 2, ItemCircuit.EnumCircuitType.BASIC)
            )
            .inputItemsEx(
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 4, ItemEnums.EnumExpensiveType.HEAVY_FRAME),
               new RecipesCommon.ComparableStack(ModItems.turbine_titanium, 3),
               new RecipesCommon.OreDictStack(OreDictManager.GOLD.wireDense(), 16),
               new RecipesCommon.OreDictStack(OreDictManager.DURA.pipe(), 16),
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 3, ItemEnums.EnumExpensiveType.CIRCUIT)
            )
      );
      this.register(
         new GenericRecipe("ass.leviturbine")
            .setup(600, 100L)
            .outputItems(new ItemStack(ModBlocks.machine_chungus, 1))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.shell(), 6),
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.plateWelded(), 16),
               new RecipesCommon.OreDictStack(OreDictManager.TI.plate(), 12),
               new RecipesCommon.OreDictStack(OreDictManager.ANY_RESISTANTALLOY.ingot(), 16),
               new RecipesCommon.ComparableStack(ModItems.turbine_tungsten, 5),
               new RecipesCommon.ComparableStack(ModItems.turbine_titanium, 3),
               new RecipesCommon.ComparableStack(ModItems.flywheel_beryllium, 1),
               new RecipesCommon.OreDictStack(OreDictManager.GOLD.wireDense(), 48),
               new RecipesCommon.OreDictStack(OreDictManager.DURA.pipe(), 16),
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.pipe(), 16)
            )
            .inputItemsEx(
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 8, ItemEnums.EnumExpensiveType.HEAVY_FRAME),
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 4, ItemEnums.EnumExpensiveType.FERRO_PLATING),
               new RecipesCommon.ComparableStack(ModItems.turbine_tungsten, 5),
               new RecipesCommon.ComparableStack(ModItems.turbine_titanium, 12),
               new RecipesCommon.ComparableStack(ModItems.flywheel_beryllium, 1),
               new RecipesCommon.OreDictStack(OreDictManager.GOLD.wireDense(), 64)
            )
      );
      this.register(
         new GenericRecipe("ass.radgen")
            .setup(400, 100L)
            .outputItems(new ItemStack(ModBlocks.machine_radgen, 1))
            .setPools("discover.radgen")
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.ingot(), 8),
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.plate(), 32),
               new RecipesCommon.ComparableStack(ModItems.coil_magnetized_tungsten, 6),
               new RecipesCommon.OreDictStack(OreDictManager.MAGTUNG.wireFine(), 24),
               new RecipesCommon.ComparableStack(ModItems.circuit, 16, ItemCircuit.EnumCircuitType.BASIC),
               new RecipesCommon.ComparableStack(ModItems.reactor_core, 3),
               new RecipesCommon.OreDictStack(OreDictManager.STAR.ingot(), 1),
               new RecipesCommon.OreDictStack("dyeRed", 1)
            )
            .inputItemsEx(
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 4, ItemEnums.EnumExpensiveType.HEAVY_FRAME),
               new RecipesCommon.ComparableStack(ModItems.coil_magnetized_tungsten, 16),
               new RecipesCommon.ComparableStack(ModItems.reactor_core, 3),
               new RecipesCommon.OreDictStack(OreDictManager.STAR.ingot(), 1),
               new RecipesCommon.OreDictStack("dyeRed", 1),
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 3, ItemEnums.EnumExpensiveType.CIRCUIT)
            )
      );
      this.register(
         new GenericRecipe("ass.hpcondenser")
            .setup(600, 100L)
            .outputItems(new ItemStack(ModBlocks.machine_condenser_powered, 1))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.plateWelded(), 8),
               new RecipesCommon.OreDictStack(OreDictManager.ANY_RESISTANTALLOY.plateWelded(), 4),
               new RecipesCommon.OreDictStack(OreDictManager.CU.plate(), 16),
               new RecipesCommon.ComparableStack(ModItems.motor_desh, 3),
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.pipe(), 24),
               new RecipesCommon.OreDictStack(Fluids.LUBRICANT.getDict(1000), 4)
            )
            .inputItemsEx(
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 4, ItemEnums.EnumExpensiveType.FERRO_PLATING),
               new RecipesCommon.ComparableStack(ModItems.motor_desh, 5),
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.pipe(), 24),
               new RecipesCommon.OreDictStack(Fluids.LUBRICANT.getDict(1000), 16)
            )
      );
      this.register(
         new GenericRecipe("ass.capacitorgold")
            .setup(100, 100L)
            .outputItems(new ItemStack(ModItems.battery_pack, 1, ItemBatteryPack.EnumBatteryPack.CAPACITOR_GOLD.ordinal()))
            .inputItems(new RecipesCommon.OreDictStack(OreDictManager.STEEL.plate(), 8), new RecipesCommon.OreDictStack(OreDictManager.GOLD.wireDense(), 16))
      );
      this.register(
         new GenericRecipe("ass.capacitorniobium")
            .setup(100, 1000L)
            .outputItems(new ItemStack(ModItems.battery_pack, 1, ItemBatteryPack.EnumBatteryPack.CAPACITOR_NIOBIUM.ordinal()))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.ANY_PLASTIC.ingot(), 12), new RecipesCommon.OreDictStack(OreDictManager.NB.wireDense(), 24)
            )
      );
      this.register(
         new GenericRecipe("ass.capacitortantalum")
            .setup(100, 10000L)
            .outputItems(new ItemStack(ModItems.battery_pack, 1, ItemBatteryPack.EnumBatteryPack.CAPACITOR_TANTALUM.ordinal()))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.ANY_HARDPLASTIC.ingot(), 16), new RecipesCommon.OreDictStack(OreDictManager.TA.ingot(), 24)
            )
      );
      this.register(
         new GenericRecipe("ass.capacitorbismuth")
            .setup(100, 25000L)
            .outputItems(new ItemStack(ModItems.battery_pack, 1, ItemBatteryPack.EnumBatteryPack.CAPACITOR_BISMUTH.ordinal()))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.ANY_HARDPLASTIC.ingot(), 24),
               new RecipesCommon.OreDictStack(OreDictManager.BI.ingot(), 24),
               new RecipesCommon.ComparableStack(ModItems.circuit, 1, ItemCircuit.EnumCircuitType.CHIP_QUANTUM)
            )
      );
      this.register(
         new GenericRecipe("ass.capacitorspark")
            .setup(100, 100000L)
            .outputItems(new ItemStack(ModItems.battery_pack, 1, ItemBatteryPack.EnumBatteryPack.CAPACITOR_SPARK.ordinal()))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.CMB.plateCast(), 12),
               new RecipesCommon.ComparableStack(ModItems.powder_spark_mix, 32),
               new RecipesCommon.ComparableStack(ModItems.pellet_charged, 32),
               new RecipesCommon.ComparableStack(ModItems.circuit, 16, ItemCircuit.EnumCircuitType.CHIP_QUANTUM)
            )
            .inputFluids(new FluidStack(Fluids.PERFLUOROMETHYL_COLD, 8000))
            .outputFluids(new FluidStack(Fluids.PERFLUOROMETHYL, 8000))
      );
      this.register(
         new GenericRecipe("ass.tank")
            .setup(200, 100L)
            .outputItems(new ItemStack(ModBlocks.machine_fluidtank, 1))
            .inputItems(new RecipesCommon.OreDictStack(OreDictManager.STEEL.plate(), 8), new RecipesCommon.OreDictStack(OreDictManager.STEEL.shell(), 4))
            .inputItemsEx(
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 4, ItemEnums.EnumExpensiveType.STEEL_PLATING),
               new RecipesCommon.OreDictStack(OreDictManager.ANY_TAR.any(), 16)
            )
      );
      this.register(
         new GenericRecipe("ass.bigasstank")
            .setup(200, 100L)
            .outputItems(new ItemStack(ModBlocks.machine_bigasstank, 1))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.plate(), 16),
               new RecipesCommon.OreDictStack(OreDictManager.ANY_RESISTANTALLOY.plateWelded(), 4),
               new RecipesCommon.ComparableStack(ModBlocks.steel_scaffold, 16)
            )
            .inputItemsEx(
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 6, ItemEnums.EnumExpensiveType.FERRO_PLATING),
               new RecipesCommon.ComparableStack(ModBlocks.steel_scaffold, 16),
               new RecipesCommon.OreDictStack(OreDictManager.ANY_TAR.any(), 16)
            )
      );
      this.register(
         new GenericRecipe("ass.orbus")
            .setup(300, 100L)
            .outputItems(new ItemStack(ModBlocks.machine_orbus, 1))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.ANY_RESISTANTALLOY.plateWelded(), 8),
               new RecipesCommon.OreDictStack(OreDictManager.BIGMT.plateCast(), 4),
               new RecipesCommon.OreDictStack(OreDictManager.BSCCO.wireDense(), 8),
               new RecipesCommon.ComparableStack(ModItems.battery_sc, 1, ItemBatterySC.EnumBatterySC.PO210)
            )
            .inputItemsEx(
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 8, ItemEnums.EnumExpensiveType.FERRO_PLATING),
               new RecipesCommon.OreDictStack(OreDictManager.BIGMT.plateCast(), 16),
               new RecipesCommon.OreDictStack(OreDictManager.BSCCO.wireDense(), 16),
               new RecipesCommon.ComparableStack(ModItems.battery_sc, 1, ItemBatterySC.EnumBatterySC.PO210)
            )
      );
      this.register(
         new GenericRecipe("ass.cyclotron")
            .setup(600, 100L)
            .outputItems(new ItemStack(ModBlocks.machine_cyclotron, 1))
            .inputItems(
               new RecipesCommon.ComparableStack(ModItems.battery_pack, 1, ItemBatteryPack.EnumBatteryPack.BATTERY_LITHIUM),
               new RecipesCommon.OreDictStack(OreDictManager.ND.wireDense(), 32),
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.plateCast(), 16),
               new RecipesCommon.OreDictStack(OreDictManager.ANY_PLASTIC.ingot(), 24),
               new RecipesCommon.OreDictStack(OreDictManager.RUBBER.ingot(), 24),
               new RecipesCommon.ComparableStack(ModItems.circuit, 16, ItemCircuit.EnumCircuitType.BASIC)
            )
            .inputItemsEx(
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 8, ItemEnums.EnumExpensiveType.FERRO_PLATING),
               new RecipesCommon.OreDictStack(OreDictManager.ND.wireDense(), 32),
               new RecipesCommon.OreDictStack(OreDictManager.AL.plateWelded(), 16),
               new RecipesCommon.OreDictStack(OreDictManager.RUBBER.ingot(), 32),
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 8, ItemEnums.EnumExpensiveType.CIRCUIT)
            )
      );
      this.register(
         new GenericRecipe("ass.beamline")
            .setup(200, 100L)
            .outputItems(new ItemStack(ModBlocks.pa_beamline, 1))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.plateCast(), 8),
               new RecipesCommon.OreDictStack(OreDictManager.CU.plate(), 16),
               new RecipesCommon.OreDictStack(OreDictManager.GOLD.wireDense(), 4)
            )
            .inputItemsEx(
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 4, ItemEnums.EnumExpensiveType.STEEL_PLATING),
               new RecipesCommon.OreDictStack(OreDictManager.CU.plate(), 16),
               new RecipesCommon.OreDictStack(OreDictManager.GOLD.wireDense(), 4)
            )
            .setPools528("528.chip_quantum")
      );
      this.register(
         new GenericRecipe("ass.rfc")
            .setup(400, 100L)
            .outputItems(new ItemStack(ModBlocks.pa_rfc, 1))
            .inputItems(
               new RecipesCommon.ComparableStack(ModBlocks.pa_beamline, 3),
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.plateCast(), 16),
               new RecipesCommon.OreDictStack(OreDictManager.CU.plate(), 64),
               new RecipesCommon.OreDictStack(OreDictManager.ANY_HARDPLASTIC.ingot(), 16),
               new RecipesCommon.ComparableStack(ModItems.magnetron, 16)
            )
            .inputItemsEx(
               new RecipesCommon.ComparableStack(ModBlocks.pa_beamline, 3),
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 4, ItemEnums.EnumExpensiveType.LEAD_PLATING),
               new RecipesCommon.OreDictStack(OreDictManager.CU.plate(), 64),
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 4, ItemEnums.EnumExpensiveType.PLASTIC),
               new RecipesCommon.ComparableStack(ModItems.magnetron, 16)
            )
            .setPools528("528.chip_quantum")
      );
      this.register(
         new GenericRecipe("ass.quadrupole")
            .setup(400, 100L)
            .outputItems(new ItemStack(ModBlocks.pa_quadrupole, 1))
            .inputItems(
               new RecipesCommon.ComparableStack(ModBlocks.pa_beamline, 1),
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.plateCast(), 16),
               new RecipesCommon.OreDictStack(OreDictManager.ANY_HARDPLASTIC.ingot(), 16),
               new RecipesCommon.ComparableStack(ModItems.circuit, 1, ItemCircuit.EnumCircuitType.BISMOID)
            )
            .inputItemsEx(
               new RecipesCommon.ComparableStack(ModBlocks.pa_beamline, 1),
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 2, ItemEnums.EnumExpensiveType.CMB_TUBES),
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 4, ItemEnums.EnumExpensiveType.PLASTIC),
               new RecipesCommon.ComparableStack(ModItems.circuit, 4, ItemCircuit.EnumCircuitType.BISMOID),
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 1, ItemEnums.EnumExpensiveType.COMPUTER)
            )
            .setPools528("528.chip_quantum")
      );
      this.register(
         new GenericRecipe("ass.dipole")
            .setup(400, 100L)
            .outputItems(new ItemStack(ModBlocks.pa_dipole, 1))
            .inputItems(
               new RecipesCommon.ComparableStack(ModBlocks.pa_beamline, 2),
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.plateCast(), 16),
               new RecipesCommon.OreDictStack(OreDictManager.ANY_HARDPLASTIC.ingot(), 32),
               new RecipesCommon.ComparableStack(ModItems.circuit, 4, ItemCircuit.EnumCircuitType.BISMOID)
            )
            .inputItemsEx(
               new RecipesCommon.ComparableStack(ModBlocks.pa_beamline, 2),
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 2, ItemEnums.EnumExpensiveType.CMB_TUBES),
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 4, ItemEnums.EnumExpensiveType.PLASTIC),
               new RecipesCommon.ComparableStack(ModItems.circuit, 16, ItemCircuit.EnumCircuitType.BISMOID),
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 1, ItemEnums.EnumExpensiveType.COMPUTER)
            )
            .setPools528("528.chip_quantum")
      );
      this.register(
         new GenericRecipe("ass.source")
            .setup(400, 100L)
            .outputItems(new ItemStack(ModBlocks.pa_source, 1))
            .inputItems(
               new RecipesCommon.ComparableStack(ModBlocks.pa_beamline, 3),
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.plateCast(), 16),
               new RecipesCommon.OreDictStack(OreDictManager.ANY_HARDPLASTIC.ingot(), 16),
               new RecipesCommon.ComparableStack(ModItems.magnetron, 16),
               new RecipesCommon.ComparableStack(ModItems.circuit, 1, ItemCircuit.EnumCircuitType.QUANTUM)
            )
            .inputItemsEx(
               new RecipesCommon.ComparableStack(ModBlocks.pa_beamline, 3),
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 8, ItemEnums.EnumExpensiveType.CMB_TUBES),
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 8, ItemEnums.EnumExpensiveType.PLASTIC),
               new RecipesCommon.ComparableStack(ModItems.magnetron, 16),
               new RecipesCommon.ComparableStack(ModItems.circuit, 4, ItemCircuit.EnumCircuitType.QUANTUM),
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 4, ItemEnums.EnumExpensiveType.COMPUTER)
            )
            .setPools528("528.chip_quantum")
      );
      this.register(
         new GenericRecipe("ass.detector")
            .setup(400, 100L)
            .outputItems(new ItemStack(ModBlocks.pa_detector, 1))
            .inputItems(
               new RecipesCommon.ComparableStack(ModBlocks.pa_beamline, 3),
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.plateCast(), 24),
               new RecipesCommon.OreDictStack(OreDictManager.GOLD.wireDense(), 16),
               new RecipesCommon.OreDictStack(OreDictManager.ANY_HARDPLASTIC.ingot(), 16),
               new RecipesCommon.ComparableStack(ModItems.circuit, 4, ItemCircuit.EnumCircuitType.QUANTUM)
            )
            .inputItemsEx(
               new RecipesCommon.ComparableStack(ModBlocks.pa_beamline, 3),
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 8, ItemEnums.EnumExpensiveType.CMB_TUBES),
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 8, ItemEnums.EnumExpensiveType.PLASTIC),
               new RecipesCommon.OreDictStack(OreDictManager.GOLD.wireDense(), 64),
               new RecipesCommon.ComparableStack(ModItems.circuit, 4, ItemCircuit.EnumCircuitType.QUANTUM),
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 8, ItemEnums.EnumExpensiveType.COMPUTER)
            )
            .setPools528("528.chip_quantum")
      );
      this.register(
         new GenericRecipe("ass.pagold")
            .setup(400, 100L)
            .outputItems(new ItemStack(ModItems.pa_coil, 1, ItemPACoil.EnumCoilType.GOLD.ordinal()))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.GOLD.wireDense(), 64), new RecipesCommon.OreDictStack(OreDictManager.GOLD.wireDense(), 64)
            )
      );
      this.register(
         new GenericRecipe("ass.panbti")
            .setup(400, 100L)
            .outputItems(new ItemStack(ModItems.pa_coil, 1, ItemPACoil.EnumCoilType.NIOBIUM.ordinal()))
            .inputItems(new RecipesCommon.OreDictStack(OreDictManager.NB.wireDense(), 64), new RecipesCommon.OreDictStack(OreDictManager.TI.wireDense(), 64))
      );
      this.register(
         new GenericRecipe("ass.pabscco")
            .setup(400, 100L)
            .outputItems(new ItemStack(ModItems.pa_coil, 1, ItemPACoil.EnumCoilType.BSCCO.ordinal()))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.BSCCO.wireDense(), 64), new RecipesCommon.OreDictStack(OreDictManager.ANY_PLASTIC.ingot(), 64)
            )
      );
      this.register(
         new GenericRecipe("ass.pachlorophyte")
            .setup(400, 100L)
            .outputItems(new ItemStack(ModItems.pa_coil, 1, ItemPACoil.EnumCoilType.CHLOROPHYTE.ordinal()))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.CU.wireDense(), 64),
               new RecipesCommon.OreDictStack(OreDictManager.CU.wireDense(), 64),
               new RecipesCommon.ComparableStack(ModItems.powder_chlorophyte, 16)
            )
      );
      this.register(
         new GenericRecipe("ass.exposurechamber")
            .setup(200, 100L)
            .outputItems(new ItemStack(ModBlocks.machine_exposure_chamber, 1))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.AL.plateCast(), 12),
               new RecipesCommon.OreDictStack(OreDictManager.ANY_RESISTANTALLOY.ingot(), 4),
               new RecipesCommon.OreDictStack(OreDictManager.ANY_HARDPLASTIC.ingot(), 12),
               new RecipesCommon.OreDictStack(OreDictManager.GOLD.wireDense(), 32),
               new RecipesCommon.ComparableStack(ModItems.motor_desh, 2),
               new RecipesCommon.ComparableStack(ModItems.circuit, 4, ItemCircuit.EnumCircuitType.BISMOID),
               new RecipesCommon.ComparableStack(ModItems.battery_pack, 1, ItemBatteryPack.EnumBatteryPack.CAPACITOR_TANTALUM),
               new RecipesCommon.ComparableStack(ModBlocks.glass_quartz, 16)
            )
            .inputItemsEx(
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 8, ItemEnums.EnumExpensiveType.LEAD_PLATING),
               new RecipesCommon.OreDictStack(OreDictManager.ANY_HARDPLASTIC.ingot(), 24),
               new RecipesCommon.OreDictStack(OreDictManager.GOLD.wireDense(), 32),
               new RecipesCommon.ComparableStack(ModItems.circuit, 4, ItemCircuit.EnumCircuitType.BISMOID),
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 2, ItemEnums.EnumExpensiveType.COMPUTER)
            )
            .setPools528("528.chip_quantum")
      );
      this.register(
         new GenericRecipe("ass.pileblock")
            .setup(20, 250L)
            .outputItems(new ItemStack(ModBlocks.pile_brick, 1))
            .inputItems(
               new RecipesCommon.OreDictStack("plankWood", 1),
               new RecipesCommon.OreDictStack(OreDictManager.GRAPHITE.ingot(), 2),
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.bolt(), 2)
            )
            .inputItemsEx(
               new RecipesCommon.OreDictStack("plankWood", 1),
               new RecipesCommon.OreDictStack(OreDictManager.GRAPHITE.ingot(), 8),
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.plate(), 1)
            )
      );
      this.register(
         new GenericRecipe("ass.cirnox")
            .setup(600, 100L)
            .outputItems(new ItemStack(ModBlocks.reactor_zirnox, 1))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.shell(), 4),
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.pipe(), 8),
               new RecipesCommon.OreDictStack(OreDictManager.B.ingot(), 8),
               new RecipesCommon.OreDictStack(OreDictManager.GRAPHITE.ingot(), 16),
               new RecipesCommon.OreDictStack(OreDictManager.RUBBER.ingot(), 16),
               new RecipesCommon.OreDictStack(OreDictManager.ANY_CONCRETE.any(), 16),
               new RecipesCommon.ComparableStack(ModItems.circuit, 4, ItemCircuit.EnumCircuitType.BASIC)
            )
            .inputItemsEx(
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 4, ItemEnums.EnumExpensiveType.LEAD_PLATING),
               new RecipesCommon.OreDictStack(OreDictManager.GRAPHITE.ingot(), 16),
               new RecipesCommon.OreDictStack(OreDictManager.RUBBER.ingot(), 16),
               new RecipesCommon.OreDictStack(OreDictManager.ANY_CONCRETE.any(), 16),
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 2, ItemEnums.EnumExpensiveType.CIRCUIT)
            )
      );
      this.register(
         new GenericRecipe("ass.rbmk")
            .setup(100, 100L)
            .outputItems(new ItemStack(ModBlocks.rbmk_blank, 1))
            .inputItems(
               new RecipesCommon.ComparableStack(ModBlocks.concrete_asbestos, 4),
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.plateCast(), 2),
               new RecipesCommon.OreDictStack(OreDictManager.CU.plate(), 4),
               new RecipesCommon.OreDictStack(OreDictManager.RUBBER.ingot(), 2)
            )
            .inputItemsEx(
               new RecipesCommon.ComparableStack(ModBlocks.concrete_asbestos, 4),
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 1, ItemEnums.EnumExpensiveType.LEAD_PLATING),
               new RecipesCommon.OreDictStack(OreDictManager.CU.plate(), 16)
            )
            .setPools528("528.ferrouranium")
      );
      this.register(
         new GenericRecipe("ass.rbmkautoloader")
            .setup(100, 100L)
            .outputItems(new ItemStack(ModBlocks.rbmk_autoloader, 1))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.plateWelded(), 4),
               new RecipesCommon.OreDictStack(OreDictManager.PB.plateCast(), 4),
               new RecipesCommon.OreDictStack(OreDictManager.B.ingot(), 4),
               new RecipesCommon.ComparableStack(ModItems.motor, 3)
            )
            .inputItemsEx(
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 1, ItemEnums.EnumExpensiveType.FERRO_PLATING),
               new RecipesCommon.ComparableStack(ModItems.motor_desh, 3)
            )
            .setPools528("528.ferrouranium")
      );
      this.register(
         new GenericRecipe("ass.pwrfuel")
            .setup(200, 500L)
            .outputItems(new ItemStack(ModBlocks.pwr_fuel, 4))
            .inputItems(new RecipesCommon.OreDictStack(OreDictManager.PB.plateCast(), 4), new RecipesCommon.OreDictStack(OreDictManager.ZR.plateWelded(), 2))
            .inputItemsEx(
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 1, ItemEnums.EnumExpensiveType.LEAD_PLATING),
               new RecipesCommon.OreDictStack(OreDictManager.ZR.plateWelded(), 2)
            )
      );
      this.register(
         new GenericRecipe("ass.pwrcontrol")
            .setup(200, 500L)
            .outputItems(new ItemStack(ModBlocks.pwr_control, 4))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.plateCast(), 2),
               new RecipesCommon.OreDictStack(OreDictManager.B.ingot(), 4),
               new RecipesCommon.ComparableStack(ModItems.motor, 1)
            )
            .inputItemsEx(
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 1, ItemEnums.EnumExpensiveType.STEEL_PLATING),
               new RecipesCommon.OreDictStack(OreDictManager.B.ingot(), 4),
               new RecipesCommon.ComparableStack(ModItems.motor, 1)
            )
      );
      this.register(
         new GenericRecipe("ass.pwrchannel")
            .setup(200, 500L)
            .outputItems(new ItemStack(ModBlocks.pwr_channel, 4))
            .inputItems(new RecipesCommon.OreDictStack(OreDictManager.STEEL.pipe(), 4), new RecipesCommon.OreDictStack(OreDictManager.CU.plate(), 4))
            .inputItemsEx(
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 2, ItemEnums.EnumExpensiveType.STEEL_PLATING),
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.pipe(), 4)
            )
      );
      this.register(
         new GenericRecipe("ass.pwrheatex")
            .setup(200, 500L)
            .outputItems(new ItemStack(ModBlocks.pwr_heatex, 4))
            .inputItems(new RecipesCommon.OreDictStack(OreDictManager.CU.plateCast(), 4), new RecipesCommon.ComparableStack(ModItems.motor, 1))
            .inputItemsEx(
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 2, ItemEnums.EnumExpensiveType.STEEL_PLATING),
               new RecipesCommon.OreDictStack(OreDictManager.CU.plateCast(), 4)
            )
            .inputFluidsEx(new FluidStack(Fluids.PERFLUOROMETHYL, 4000))
      );
      this.register(
         new GenericRecipe("ass.pwrheatsink")
            .setup(200, 500L)
            .outputItems(new ItemStack(ModBlocks.pwr_heatsink, 4))
            .inputItems(new RecipesCommon.OreDictStack(OreDictManager.BIGMT.plateCast(), 4), new RecipesCommon.OreDictStack(OreDictManager.CU.plateCast(), 4))
            .inputItemsEx(
               new RecipesCommon.OreDictStack(OreDictManager.BIGMT.plateCast(), 4),
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 1, ItemEnums.EnumExpensiveType.FERRO_PLATING)
            )
      );
      this.register(
         new GenericRecipe("ass.pwrreflector")
            .setup(200, 500L)
            .outputItems(new ItemStack(ModBlocks.pwr_reflector, 4))
            .inputItems(new RecipesCommon.OreDictStack(OreDictManager.STEEL.plateCast(), 2), new RecipesCommon.ComparableStack(ModItems.neutron_reflector, 4))
            .inputItemsEx(
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 1, ItemEnums.EnumExpensiveType.STEEL_PLATING),
               new RecipesCommon.ComparableStack(ModItems.neutron_reflector, 16)
            )
      );
      this.register(
         new GenericRecipe("ass.pwrreflectoralt")
            .setup(200, 500L)
            .outputItems(new ItemStack(ModBlocks.pwr_reflector, 4))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.plateCast(), 2), new RecipesCommon.OreDictStack(OreDictManager.WEAPONSTEEL.plate(), 16)
            )
            .inputItemsEx(
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 1, ItemEnums.EnumExpensiveType.STEEL_PLATING),
               new RecipesCommon.OreDictStack(OreDictManager.WEAPONSTEEL.plate(), 32)
            )
      );
      this.register(
         new GenericRecipe("ass.pwrcasing")
            .setup(200, 500L)
            .outputItems(new ItemStack(ModBlocks.pwr_casing, 4))
            .inputItems(new RecipesCommon.OreDictStack(OreDictManager.PB.plate(), 4), new RecipesCommon.OreDictStack(OreDictManager.ANY_CONCRETE.any(), 4))
            .inputItemsEx(
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 1, ItemEnums.EnumExpensiveType.LEAD_PLATING),
               new RecipesCommon.OreDictStack(OreDictManager.ANY_CONCRETE.any(), 4)
            )
      );
      this.register(
         new GenericRecipe("ass.pwrcontroller")
            .setup(200, 500L)
            .outputItems(new ItemStack(ModBlocks.pwr_controller, 1))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.PB.plateCast(), 4),
               new RecipesCommon.OreDictStack(OreDictManager.RUBBER.ingot(), 4),
               new RecipesCommon.ComparableStack(ModItems.circuit, 4, ItemCircuit.EnumCircuitType.BASIC)
            )
            .inputItemsEx(
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 1, ItemEnums.EnumExpensiveType.LEAD_PLATING),
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 3, ItemEnums.EnumExpensiveType.CIRCUIT)
            )
      );
      this.register(
         new GenericRecipe("ass.pwrport")
            .setup(200, 500L)
            .outputItems(new ItemStack(ModBlocks.pwr_port, 4))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.PB.plate(), 4),
               new RecipesCommon.OreDictStack(OreDictManager.ANY_CONCRETE.any(), 4),
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.pipe(), 4)
            )
            .inputItemsEx(
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 1, ItemEnums.EnumExpensiveType.LEAD_PLATING),
               new RecipesCommon.OreDictStack(OreDictManager.ANY_CONCRETE.any(), 4),
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.pipe(), 4)
            )
      );
      this.register(
         new GenericRecipe("ass.pwrneutronsource")
            .setup(200, 500L)
            .outputItems(new ItemStack(ModBlocks.pwr_neutron_source, 1))
            .inputItems(new RecipesCommon.OreDictStack(OreDictManager.ZR.plateWelded(), 1), new RecipesCommon.ComparableStack(ModItems.billet_ra226be, 3))
            .inputItemsEx(
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 1, ItemEnums.EnumExpensiveType.LEAD_PLATING),
               new RecipesCommon.OreDictStack(OreDictManager.ZR.plateWelded(), 1),
               new RecipesCommon.ComparableStack(ModItems.billet_ra226be, 3)
            )
      );
      this.register(
         new GenericRecipe("ass.fusioncore")
            .setup(600, 100L)
            .outputItems(new ItemStack(ModBlocks.struct_torus_core, 1))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.ANY_RESISTANTALLOY.plateWelded(), 8),
               new RecipesCommon.OreDictStack(OreDictManager.ANY_HARDPLASTIC.ingot(), 32),
               new RecipesCommon.ComparableStack(ModItems.circuit, 8, ItemCircuit.EnumCircuitType.BISMOID),
               new RecipesCommon.ComparableStack(ModItems.drive, 4, ItemDrive.EnumDriveType.FLASH_PARTICLESIM)
            )
            .inputItemsEx(
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 4, ItemEnums.EnumExpensiveType.BRONZE_TUBES),
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 8, ItemEnums.EnumExpensiveType.PLASTIC),
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 1, ItemEnums.EnumExpensiveType.COMPUTER),
               new RecipesCommon.ComparableStack(ModItems.circuit, 8, ItemCircuit.EnumCircuitType.BISMOID),
               new RecipesCommon.ComparableStack(ModItems.drive, 16, ItemDrive.EnumDriveType.FLASH_PARTICLESIM)
            )
            .setPools528("528.tcalloy")
      );
      this.register(
         new GenericRecipe("ass.fusionbscco")
            .setup(100, 100L)
            .outputItems(new ItemStack(ModBlocks.fusion_component, 2, 0))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.BSCCO.wireDense(), 1),
               new RecipesCommon.OreDictStack(OreDictManager.CU.pipe(), 1),
               new RecipesCommon.OreDictStack(OreDictManager.ANY_RESISTANTALLOY.ingot(), 1),
               new RecipesCommon.OreDictStack(OreDictManager.ANY_PLASTIC.ingot(), 4)
            )
            .inputItemsEx(
               new RecipesCommon.OreDictStack(OreDictManager.BSCCO.wireDense(), 4),
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 1, ItemEnums.EnumExpensiveType.FERRO_PLATING),
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 1, ItemEnums.EnumExpensiveType.PLASTIC)
            )
            .setPools528("528.tcalloy")
      );
      this.register(
         new GenericRecipe("ass.fusionblanket")
            .setup(100, 100L)
            .outputItems(new ItemStack(ModBlocks.fusion_component, 4, 2))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.W.plateWelded(), 1),
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.plateWelded(), 2),
               new RecipesCommon.OreDictStack(OreDictManager.BE.ingot(), 4)
            )
            .inputItemsEx(
               new RecipesCommon.OreDictStack(OreDictManager.W.plateWelded(), 4),
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 1, ItemEnums.EnumExpensiveType.HEAVY_FRAME),
               new RecipesCommon.OreDictStack(OreDictManager.BE.ingot(), 4)
            )
            .setPools528("528.tcalloy")
      );
      this.register(
         new GenericRecipe("ass.fusionpipes")
            .setup(100, 100L)
            .outputItems(new ItemStack(ModBlocks.fusion_component, 4, 3))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.ANY_HARDPLASTIC.ingot(), 4),
               new RecipesCommon.OreDictStack(OreDictManager.CU.pipe(), 2),
               new RecipesCommon.ComparableStack(ModItems.motor, 2),
               new RecipesCommon.ComparableStack(ModItems.circuit, 1, ItemCircuit.EnumCircuitType.BASIC)
            )
            .inputItemsEx(
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 1, ItemEnums.EnumExpensiveType.PLASTIC),
               new RecipesCommon.OreDictStack(OreDictManager.CU.pipe(), 4),
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 1, ItemEnums.EnumExpensiveType.CIRCUIT)
            )
            .setPools528("528.tcalloy")
      );
      this.register(
         new GenericRecipe("ass.fusionklystron")
            .setup(300, 100L)
            .outputItems(new ItemStack(ModBlocks.fusion_klystron, 1))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.W.plateWelded(), 4),
               new RecipesCommon.OreDictStack(OreDictManager.ANY_RESISTANTALLOY.plateCast(), 16),
               new RecipesCommon.OreDictStack(OreDictManager.CU.plate(), 32),
               new RecipesCommon.OreDictStack(OreDictManager.ANY_HARDPLASTIC.ingot(), 16),
               new RecipesCommon.OreDictStack(OreDictManager.BSCCO.wireDense(), 8),
               new RecipesCommon.ComparableStack(ModItems.circuit, 2, ItemCircuit.EnumCircuitType.BISMOID)
            )
            .inputItemsEx(
               new RecipesCommon.OreDictStack(OreDictManager.BSCCO.wireDense(), 32),
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 16, ItemEnums.EnumExpensiveType.FERRO_PLATING),
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 8, ItemEnums.EnumExpensiveType.PLASTIC),
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 1, ItemEnums.EnumExpensiveType.COMPUTER)
            )
      );
      this.register(
         new GenericRecipe("ass.fusioncollector")
            .setup(300, 100L)
            .outputItems(new ItemStack(ModBlocks.fusion_collector, 1))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.ANY_RESISTANTALLOY.plateCast(), 4),
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.plate(), 16),
               new RecipesCommon.OreDictStack(OreDictManager.GRAPHITE.ingot(), 16),
               new RecipesCommon.OreDictStack(OreDictManager.ANY_HARDPLASTIC.ingot(), 4)
            )
            .inputItemsEx(
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 2, ItemEnums.EnumExpensiveType.FERRO_PLATING),
               new RecipesCommon.OreDictStack(OreDictManager.GRAPHITE.ingot(), 64),
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 4, ItemEnums.EnumExpensiveType.PLASTIC)
            )
      );
      this.register(
         new GenericRecipe("ass.fusionbreeder")
            .setup(300, 100L)
            .outputItems(new ItemStack(ModBlocks.fusion_breeder, 1))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.ANY_RESISTANTALLOY.plateCast(), 4),
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.pipe(), 4),
               new RecipesCommon.OreDictStack(OreDictManager.B.ingot(), 16),
               new RecipesCommon.OreDictStack(OreDictManager.ANY_HARDPLASTIC.ingot(), 16)
            )
            .inputItemsEx(
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 4, ItemEnums.EnumExpensiveType.FERRO_PLATING),
               new RecipesCommon.OreDictStack(OreDictManager.B.ingot(), 64),
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 4, ItemEnums.EnumExpensiveType.PLASTIC)
            )
      );
      this.register(
         new GenericRecipe("ass.fusionboiler")
            .setup(300, 100L)
            .outputItems(new ItemStack(ModBlocks.fusion_boiler, 1))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.ANY_RESISTANTALLOY.plateCast(), 16),
               new RecipesCommon.OreDictStack(OreDictManager.CU.shell(), 16),
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.pipe(), 8),
               new RecipesCommon.OreDictStack(OreDictManager.ANY_HARDPLASTIC.ingot(), 16)
            )
            .inputItemsEx(
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 8, ItemEnums.EnumExpensiveType.FERRO_PLATING),
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 8, ItemEnums.EnumExpensiveType.HEAVY_FRAME),
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 16, ItemEnums.EnumExpensiveType.PLASTIC)
            )
      );
      this.register(
         new GenericRecipe("ass.fusionmhdt")
            .setup(1200, 100L)
            .outputItems(new ItemStack(ModBlocks.fusion_mhdt, 1))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.ANY_RESISTANTALLOY.plateWelded(), 16),
               new RecipesCommon.OreDictStack(OreDictManager.CU.plateWelded(), 64),
               new RecipesCommon.OreDictStack(OreDictManager.ANY_BISMOIDBRONZE.plateCast(), 16),
               new RecipesCommon.OreDictStack(OreDictManager.SBD.wireDense(), 64),
               new RecipesCommon.ComparableStack(ModItems.circuit, 4, ItemCircuit.EnumCircuitType.QUANTUM)
            )
            .inputItemsEx(
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 16, ItemEnums.EnumExpensiveType.FERRO_PLATING),
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 16, ItemEnums.EnumExpensiveType.PLASTIC),
               new RecipesCommon.OreDictStack(OreDictManager.ANY_BISMOIDBRONZE.plateCast(), 32),
               new RecipesCommon.ComparableStack(ModItems.circuit, 8, ItemCircuit.EnumCircuitType.QUANTUM)
            )
            .setPools528("528.chlorophyte")
      );
      this.register(
         new GenericRecipe("ass.fusioncoupler")
            .setup(300, 100L)
            .outputItems(new ItemStack(ModBlocks.fusion_coupler, 1))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.ANY_RESISTANTALLOY.plateWelded(), 4),
               new RecipesCommon.OreDictStack(OreDictManager.CU.plate(), 32),
               new RecipesCommon.OreDictStack(OreDictManager.BSCCO.wireDense(), 16),
               new RecipesCommon.ComparableStack(ModItems.circuit, 4, ItemCircuit.EnumCircuitType.BISMOID)
            )
            .inputItemsEx(
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 4, ItemEnums.EnumExpensiveType.FERRO_PLATING),
               new RecipesCommon.OreDictStack(OreDictManager.BSCCO.wireDense(), 16),
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 2, ItemEnums.EnumExpensiveType.COMPUTER)
            )
      );
      this.register(
         new GenericRecipe("ass.fusionplasmaforge")
            .setup(1200, 100L)
            .outputItems(new ItemStack(ModBlocks.fusion_plasma_forge, 1))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.ANY_RESISTANTALLOY.plateWelded(), 8),
               new RecipesCommon.OreDictStack(OreDictManager.BSCCO.wireDense(), 32),
               new RecipesCommon.OreDictStack(OreDictManager.ANY_BISMOIDBRONZE.plateCast(), 16),
               new RecipesCommon.ComparableStack(ModItems.circuit, 4, ItemCircuit.EnumCircuitType.BISMOID)
            )
            .inputItemsEx(
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 16, ItemEnums.EnumExpensiveType.FERRO_PLATING),
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 16, ItemEnums.EnumExpensiveType.PLASTIC),
               new RecipesCommon.OreDictStack(OreDictManager.BSCCO.wireDense(), 32),
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 4, ItemEnums.EnumExpensiveType.COMPUTER)
            )
            .setPools528("528.chlorophyte")
      );
      this.register(
         new GenericRecipe("ass.watzrod")
            .setup(200, 100L)
            .outputItems(new ItemStack(ModBlocks.watz_element, 3))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.plateCast(), 2),
               new RecipesCommon.OreDictStack(OreDictManager.ZR.ingot(), 2),
               new RecipesCommon.OreDictStack(OreDictManager.BIGMT.ingot(), 2),
               new RecipesCommon.OreDictStack(OreDictManager.ANY_HARDPLASTIC.ingot(), 4)
            )
            .inputItemsEx(
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 3, ItemEnums.EnumExpensiveType.FERRO_PLATING),
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 8, ItemEnums.EnumExpensiveType.PLASTIC),
               new RecipesCommon.OreDictStack(OreDictManager.BIGMT.plateCast(), 3),
               new RecipesCommon.OreDictStack(OreDictManager.ZR.plateCast(), 3)
            )
            .setPools528("528.tcalloy")
      );
      this.register(
         new GenericRecipe("ass.watzcooler")
            .setup(200, 100L)
            .outputItems(new ItemStack(ModBlocks.watz_cooler, 3))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.plateCast(), 2),
               new RecipesCommon.OreDictStack(OreDictManager.CU.plateCast(), 4),
               new RecipesCommon.OreDictStack(OreDictManager.RUBBER.ingot(), 2)
            )
            .inputItemsEx(
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 3, ItemEnums.EnumExpensiveType.FERRO_PLATING),
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 4, ItemEnums.EnumExpensiveType.PLASTIC)
            )
            .setPools528("528.tcalloy")
      );
      this.register(
         new GenericRecipe("ass.watzcasing")
            .setup(100, 100L)
            .outputItems(new ItemStack(ModBlocks.watz_end, 3))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.ANY_RESISTANTALLOY.plateWelded()),
               new RecipesCommon.OreDictStack(OreDictManager.B.ingot(), 3),
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.plateWelded(), 2)
            )
            .inputItemsEx(
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 6, ItemEnums.EnumExpensiveType.FERRO_PLATING),
               new RecipesCommon.OreDictStack(OreDictManager.ANY_RESISTANTALLOY.plateWelded()),
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.plateWelded(), 2)
            )
            .setPools528("528.tcalloy")
      );
      if (no528) {
         this.register(
            new GenericRecipe("ass.overdrive1")
               .setup(200, 100L)
               .outputItems(new ItemStack(ModItems.upgrade_overdrive_1, 1))
               .inputItems(
                  new RecipesCommon.ComparableStack(ModItems.upgrade_speed_3, 1),
                  new RecipesCommon.ComparableStack(ModItems.upgrade_effect_3, 1),
                  new RecipesCommon.OreDictStack(OreDictManager.BIGMT.ingot(), 16),
                  new RecipesCommon.OreDictStack(OreDictManager.ANY_HARDPLASTIC.ingot(), 16),
                  new RecipesCommon.ComparableStack(ModItems.circuit, 16, ItemCircuit.EnumCircuitType.ADVANCED)
               )
         );
         this.register(
            new GenericRecipe("ass.overdrive2")
               .setup(600, 100L)
               .outputItems(new ItemStack(ModItems.upgrade_overdrive_2, 1))
               .inputItems(
                  new RecipesCommon.ComparableStack(ModItems.upgrade_overdrive_1, 1),
                  new RecipesCommon.ComparableStack(ModItems.upgrade_speed_3, 1),
                  new RecipesCommon.ComparableStack(ModItems.upgrade_effect_3, 1),
                  new RecipesCommon.OreDictStack(OreDictManager.BIGMT.ingot(), 16),
                  new RecipesCommon.ComparableStack(ModItems.ingot_cft, 8),
                  new RecipesCommon.ComparableStack(ModItems.circuit, 16, ItemCircuit.EnumCircuitType.CAPACITOR_BOARD)
               )
         );
         this.register(
            new GenericRecipe("ass.overdrive3")
               .setup(1200, 100L)
               .outputItems(new ItemStack(ModItems.upgrade_overdrive_3, 1))
               .inputItems(
                  new RecipesCommon.ComparableStack(ModItems.upgrade_overdrive_2, 1),
                  new RecipesCommon.ComparableStack(ModItems.upgrade_speed_3, 1),
                  new RecipesCommon.ComparableStack(ModItems.upgrade_effect_3, 1),
                  new RecipesCommon.OreDictStack(OreDictManager.ANY_BISMOIDBRONZE.ingot(), 16),
                  new RecipesCommon.ComparableStack(ModItems.ingot_cft, 16),
                  new RecipesCommon.ComparableStack(ModItems.circuit, 16, ItemCircuit.EnumCircuitType.BISMOID)
               )
         );
      }

      this.register(
         new GenericRecipe("ass.chopper")
            .setup(1200, 100L)
            .outputItems(new ItemStack(ModItems.spawn_chopper, 1))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.CMB.plateCast(), 24),
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.plate(), 32),
               new RecipesCommon.OreDictStack(OreDictManager.MAGTUNG.wireFine(), 48),
               new RecipesCommon.ComparableStack(ModItems.motor_desh, 5),
               new RecipesCommon.ComparableStack(ModItems.circuit, 1, ItemCircuit.EnumCircuitType.CONTROLLER_ADVANCED)
            )
      );
      this.register(
         new GenericRecipe("ass.ballsotron")
            .setup(1200, 100L)
            .outputItems(new ItemStack(ModItems.spawn_worm, 1))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.TI.plateWelded(), 32),
               new RecipesCommon.OreDictStack(OreDictManager.RUBBER.ingot(), 64),
               new RecipesCommon.ComparableStack(ModItems.motor, 64),
               new RecipesCommon.OreDictStack(OreDictManager.GOLD.wireDense(), 64),
               new RecipesCommon.OreDictStack(OreDictManager.U238.block(), 10),
               new RecipesCommon.ComparableStack(ModItems.mech_key, 1)
            )
      );
      this.register(
         new GenericRecipe("ass.clusterpellets")
            .setup(50, 100L)
            .outputItems(new ItemStack(ModItems.pellet_cluster, 1))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.plate(), 4), new RecipesCommon.OreDictStack(OreDictManager.ANY_HIGHEXPLOSIVE.ingot(), 1)
            )
      );
      this.register(
         new GenericRecipe("ass.buckshot")
            .setup(50, 100L)
            .outputItems(new ItemStack(ModItems.pellet_buckshot, 1))
            .inputItems(new RecipesCommon.OreDictStack(OreDictManager.PB.nugget(), 6))
      );
      this.register(
         new GenericRecipe("ass.minenaval")
            .setup(300, 100L)
            .outputItems(new ItemStack(ModBlocks.mine_naval, 1))
            .inputItems(
               new RecipesCommon.ComparableStack(ModItems.sphere_steel, 1),
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.pipe(), 3),
               new RecipesCommon.ComparableStack(ModItems.circuit, 1, ItemCircuit.EnumCircuitType.ADVANCED),
               new RecipesCommon.OreDictStack(OreDictManager.ANY_PLASTICEXPLOSIVE.ingot(), 24)
            )
      );
      this.register(
         new GenericRecipe("ass.gadget")
            .setup(300, 100L)
            .outputItems(new ItemStack(ModBlocks.nuke_gadget, 1))
            .inputItems(
               new RecipesCommon.ComparableStack(ModItems.sphere_steel, 1),
               new RecipesCommon.ComparableStack(ModItems.fins_flat, 2),
               new RecipesCommon.ComparableStack(ModItems.pedestal_steel, 1),
               new RecipesCommon.ComparableStack(ModItems.circuit, 3, ItemCircuit.EnumCircuitType.CONTROLLER),
               new RecipesCommon.OreDictStack("dyeGray", 8)
            )
            .setPools528("528.controller")
      );
      this.register(
         new GenericRecipe("ass.littleboy")
            .setup(300, 100L)
            .outputItems(new ItemStack(ModBlocks.nuke_boy, 1))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.shell(), 2),
               new RecipesCommon.ComparableStack(ModItems.fins_small_steel, 1),
               new RecipesCommon.ComparableStack(ModItems.circuit, 2, ItemCircuit.EnumCircuitType.CONTROLLER),
               new RecipesCommon.OreDictStack("dyeBlue", 4)
            )
            .setPools528("528.controller")
      );
      this.register(
         new GenericRecipe("ass.fatman")
            .setup(300, 100L)
            .outputItems(new ItemStack(ModBlocks.nuke_man, 1))
            .inputItems(
               new RecipesCommon.ComparableStack(ModItems.sphere_steel, 1),
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.shell(), 2),
               new RecipesCommon.ComparableStack(ModItems.fins_big_steel, 1),
               new RecipesCommon.ComparableStack(ModItems.circuit, 3, ItemCircuit.EnumCircuitType.CONTROLLER),
               new RecipesCommon.OreDictStack("dyeYellow", 6)
            )
            .setPools528("528.controller")
      );
      this.register(
         new GenericRecipe("ass.ivymike")
            .setup(600, 100L)
            .outputItems(new ItemStack(ModBlocks.nuke_mike, 1))
            .inputItems(
               new RecipesCommon.ComparableStack(ModItems.sphere_steel, 1),
               new RecipesCommon.OreDictStack(OreDictManager.AL.shell(), 4),
               new RecipesCommon.ComparableStack(ModItems.circuit, 8, ItemCircuit.EnumCircuitType.CONTROLLER_ADVANCED),
               new RecipesCommon.OreDictStack("dyeLightGray", 16)
            )
            .setPools528("528.controller")
      );
      this.register(
         new GenericRecipe("ass.tsarbomba")
            .setup(1200, 100L)
            .outputItems(new ItemStack(ModBlocks.nuke_tsar, 1))
            .inputItems(
               new RecipesCommon.ComparableStack(ModItems.sphere_steel, 1),
               new RecipesCommon.OreDictStack(OreDictManager.TI.shell(), 6),
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.shell(), 2),
               new RecipesCommon.ComparableStack(ModItems.fins_tri_steel, 1),
               new RecipesCommon.ComparableStack(ModItems.circuit, 16, ItemCircuit.EnumCircuitType.CONTROLLER_ADVANCED),
               new RecipesCommon.OreDictStack("dyeBlack", 8)
            )
            .setPools528("528.controller")
      );
      this.register(
         new GenericRecipe("ass.ninadidnothingwrong")
            .setup(300, 100L)
            .outputItems(new ItemStack(ModBlocks.nuke_prototype, 1))
            .inputItems(
               new RecipesCommon.ComparableStack(ModItems.dysfunctional_reactor, 1),
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.shell(), 2),
               new RecipesCommon.ComparableStack(ModItems.ingot_euphemium, 3),
               new RecipesCommon.ComparableStack(ModItems.circuit, 8, ItemCircuit.EnumCircuitType.CONTROLLER_ADVANCED)
            )
            .setPools528("528.controller")
      );
      this.register(
         new GenericRecipe("ass.fleija")
            .setup(300, 100L)
            .outputItems(new ItemStack(ModBlocks.nuke_fleija, 1))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.AL.shell(), 1),
               new RecipesCommon.ComparableStack(ModItems.fins_quad_titanium, 1),
               new RecipesCommon.ComparableStack(ModItems.circuit, 1, ItemCircuit.EnumCircuitType.CONTROLLER),
               new RecipesCommon.OreDictStack("dyeWhite", 4)
            )
            .setPools528("528.controller")
      );
      this.register(
         new GenericRecipe("ass.solinium")
            .setup(300, 100L)
            .outputItems(new ItemStack(ModBlocks.nuke_solinium, 1))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.shell(), 2),
               new RecipesCommon.ComparableStack(ModItems.fins_quad_titanium, 1),
               new RecipesCommon.ComparableStack(ModItems.circuit, 1, ItemCircuit.EnumCircuitType.CONTROLLER),
               new RecipesCommon.OreDictStack("dyeGray", 8)
            )
            .setPools528("528.controller")
      );
      this.register(
         new GenericRecipe("ass.n2mine")
            .setup(200, 100L)
            .outputItems(new ItemStack(ModBlocks.nuke_n2, 1))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.shell(), 6),
               new RecipesCommon.OreDictStack(OreDictManager.MAGTUNG.wireFine(), 12),
               new RecipesCommon.ComparableStack(ModItems.circuit, 2, ItemCircuit.EnumCircuitType.CONTROLLER),
               new RecipesCommon.OreDictStack("dyeGreen", 8)
            )
            .setPools528("528.controller")
      );
      this.register(
         new GenericRecipe("ass.balefirebomb")
            .setup(400, 100L)
            .outputItems(new ItemStack(ModBlocks.nuke_fstbmb, 1))
            .inputItems(
               new RecipesCommon.ComparableStack(ModItems.sphere_steel, 1),
               new RecipesCommon.OreDictStack(OreDictManager.TI.shell(), 6),
               new RecipesCommon.ComparableStack(ModItems.fins_big_steel, 1),
               new RecipesCommon.ComparableStack(ModItems.powder_magic, 8),
               new RecipesCommon.ComparableStack(ModItems.circuit, 4, ItemCircuit.EnumCircuitType.CONTROLLER_ADVANCED),
               new RecipesCommon.OreDictStack("dyeGray", 8)
            )
            .setPools528("528.controller")
      );
      this.register(
         new GenericRecipe("ass.customnuke")
            .setup(300, 100L)
            .outputItems(new ItemStack(ModBlocks.nuke_custom, 1))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.shell(), 2),
               new RecipesCommon.ComparableStack(ModItems.fins_small_steel, 1),
               new RecipesCommon.ComparableStack(ModItems.circuit, 8, ItemCircuit.EnumCircuitType.CONTROLLER_ADVANCED),
               new RecipesCommon.OreDictStack("dyeGray", 4)
            )
            .setPools528("528.controller")
      );
      this.register(
         new GenericRecipe("ass.levibomb")
            .setup(200, 100L)
            .outputItems(new ItemStack(ModBlocks.float_bomb, 1))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.TI.plate(), 12),
               new RecipesCommon.OreDictStack(OreDictManager.SA326.nugget(), 3),
               new RecipesCommon.ComparableStack(ModItems.circuit, 4, ItemCircuit.EnumCircuitType.ADVANCED),
               new RecipesCommon.OreDictStack(OreDictManager.GOLD.wireDense(), 8)
            )
      );
      this.register(
         new GenericRecipe("ass.endobomb")
            .setup(200, 100L)
            .outputItems(new ItemStack(ModBlocks.therm_endo, 1))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.TI.plate(), 12),
               new RecipesCommon.ComparableStack(ModItems.powder_ice, 32),
               new RecipesCommon.ComparableStack(ModItems.circuit, 1, ItemCircuit.EnumCircuitType.ADVANCED),
               new RecipesCommon.ComparableStack(ModItems.coil_gold, 4)
            )
      );
      this.register(
         new GenericRecipe("ass.exobomb")
            .setup(200, 100L)
            .outputItems(new ItemStack(ModBlocks.therm_exo, 1))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.TI.plate(), 12),
               new RecipesCommon.OreDictStack(OreDictManager.P_RED.dust(), 32),
               new RecipesCommon.ComparableStack(ModItems.circuit, 1, ItemCircuit.EnumCircuitType.ADVANCED),
               new RecipesCommon.ComparableStack(ModItems.coil_gold, 4)
            )
      );
      this.register(
         new GenericRecipe("ass.explosivelenses1")
            .setup(400, 100L)
            .outputItems(new ItemStack(ModItems.early_explosive_lenses, 1))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.AL.plate(), 8),
               new RecipesCommon.ComparableStack(ModBlocks.det_cord, 8),
               new RecipesCommon.OreDictStack(OreDictManager.BIGMT.plate(), 2),
               new RecipesCommon.OreDictStack(OreDictManager.ANY_HIGHEXPLOSIVE.ingot(), 20),
               new RecipesCommon.OreDictStack(OreDictManager.ANY_PLASTIC.ingot(), 4)
            )
      );
      this.register(
         new GenericRecipe("ass.explosivelenses2")
            .setup(400, 100L)
            .outputItems(new ItemStack(ModItems.explosive_lenses, 1))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.AL.plate(), 8),
               new RecipesCommon.OreDictStack(OreDictManager.ANY_PLASTICEXPLOSIVE.ingot(), 4),
               new RecipesCommon.ComparableStack(ModItems.neutron_reflector, 2),
               new RecipesCommon.ComparableStack(ModItems.ball_tatb, 16),
               new RecipesCommon.OreDictStack(OreDictManager.RUBBER.ingot(), 2)
            )
      );
      this.register(
         new GenericRecipe("ass.wiring")
            .setup(200, 100L)
            .outputItems(new ItemStack(ModItems.gadget_wireing, 1))
            .inputItems(new RecipesCommon.OreDictStack(OreDictManager.GOLD.wireFine(), 24))
      );
      this.register(
         new GenericRecipe("ass.core1")
            .setup(1200, 100L)
            .outputItems(new ItemStack(ModItems.gadget_core, 1))
            .inputItems(new RecipesCommon.OreDictStack(OreDictManager.PU239.nugget(), 7), new RecipesCommon.OreDictStack(OreDictManager.U238.nugget(), 3))
      );
      this.register(
         new GenericRecipe("ass.boyshield")
            .setup(200, 100L)
            .outputItems(new ItemStack(ModItems.boy_shielding, 1))
            .inputItems(new RecipesCommon.ComparableStack(ModItems.neutron_reflector, 12), new RecipesCommon.OreDictStack(OreDictManager.STEEL.plate(), 4))
      );
      this.register(
         new GenericRecipe("ass.boytarget")
            .setup(200, 100L)
            .outputItems(new ItemStack(ModItems.boy_target, 1))
            .inputItems(new RecipesCommon.OreDictStack(OreDictManager.U235.nugget(), 18))
      );
      this.register(
         new GenericRecipe("ass.boybullet")
            .setup(200, 100L)
            .outputItems(new ItemStack(ModItems.boy_bullet, 1))
            .inputItems(new RecipesCommon.OreDictStack(OreDictManager.U235.nugget(), 9))
      );
      this.register(
         new GenericRecipe("ass.boypropellant")
            .setup(200, 100L)
            .outputItems(new ItemStack(ModItems.boy_propellant, 1))
            .inputItems(
               new RecipesCommon.ComparableStack(ModItems.cordite, 8),
               new RecipesCommon.OreDictStack(OreDictManager.IRON.plate(), 8),
               new RecipesCommon.OreDictStack(OreDictManager.AL.plate(), 4),
               new RecipesCommon.OreDictStack(OreDictManager.MINGRADE.wireFine(), 4)
            )
      );
      this.register(
         new GenericRecipe("ass.boyigniter")
            .setup(200, 100L)
            .outputItems(new ItemStack(ModItems.boy_igniter, 1))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.AL.shell(), 3),
               new RecipesCommon.OreDictStack(OreDictManager.DURA.plateCast(), 1),
               new RecipesCommon.ComparableStack(ModItems.circuit, 1, ItemCircuit.EnumCircuitType.ADVANCED.ordinal()),
               new RecipesCommon.OreDictStack(OreDictManager.MINGRADE.wireFine(), 16)
            )
      );
      this.register(
         new GenericRecipe("ass.manigniter")
            .setup(200, 100L)
            .outputItems(new ItemStack(ModItems.man_igniter, 1))
            .inputItems(
               new RecipesCommon.ComparableStack(ModItems.circuit, 3, ItemCircuit.EnumCircuitType.ADVANCED.ordinal()),
               new RecipesCommon.OreDictStack(OreDictManager.GOLD.wireFine(), 24)
            )
      );
      this.register(
         new GenericRecipe("ass.mancore")
            .setup(1200, 100L)
            .outputItems(new ItemStack(ModItems.man_core, 1))
            .inputItems(new RecipesCommon.OreDictStack(OreDictManager.PU239.nugget(), 8), new RecipesCommon.OreDictStack(OreDictManager.BE.nugget(), 2))
      );
      this.register(
         new GenericRecipe("ass.mikecore")
            .setup(1200, 100L)
            .outputItems(new ItemStack(ModItems.mike_core, 1))
            .inputItems(new RecipesCommon.OreDictStack(OreDictManager.U238.nugget(), 24), new RecipesCommon.OreDictStack(OreDictManager.PB.plate(), 6))
      );
      this.register(
         new GenericRecipe("ass.mikedeut")
            .setup(600, 100L)
            .outputItems(new ItemStack(ModItems.mike_deut, 1))
            .inputItems(new RecipesCommon.OreDictStack(OreDictManager.WEAPONSTEEL.plate(), 16), new RecipesCommon.OreDictStack(OreDictManager.TI.plate(), 16))
            .inputFluids(new FluidStack(Fluids.DEUTERIUM, 10000))
      );
      this.register(
         new GenericRecipe("ass.mikecooler")
            .setup(300, 100L)
            .outputItems(new ItemStack(ModItems.mike_cooling_unit, 1))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.DURA.plate(), 8),
               new RecipesCommon.ComparableStack(ModItems.coil_copper, 5),
               new RecipesCommon.ComparableStack(ModItems.coil_tungsten, 5),
               new RecipesCommon.ComparableStack(ModItems.motor, 2)
            )
      );
      this.register(
         new GenericRecipe("ass.fleijaigniter")
            .setup(200, 100L)
            .outputItems(new ItemStack(ModItems.fleija_igniter, 1))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.TI.plate(), 6),
               new RecipesCommon.OreDictStack(OreDictManager.SA326.wireFine(), 2),
               new RecipesCommon.ComparableStack(ModItems.circuit, 1, ItemCircuit.EnumCircuitType.ADVANCED.ordinal())
            )
      );
      this.register(
         new GenericRecipe("ass.fleijacore")
            .setup(600, 100L)
            .outputItems(new ItemStack(ModItems.fleija_core, 1))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.U235.nugget(), 8),
               new RecipesCommon.OreDictStack(OreDictManager.NP237.nugget(), 2),
               new RecipesCommon.OreDictStack(OreDictManager.BE.nugget(), 4),
               new RecipesCommon.ComparableStack(ModItems.coil_copper, 2)
            )
      );
      this.register(
         new GenericRecipe("ass.fleijacharge")
            .setup(300, 100L)
            .outputItems(new ItemStack(ModItems.fleija_propellant, 1))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.ANY_HIGHEXPLOSIVE.ingot(), 3), new RecipesCommon.OreDictStack(OreDictManager.SA326.plate(), 8)
            )
      );
      this.register(
         new GenericRecipe("ass.soliniumigniter")
            .setup(200, 100L)
            .outputItems(new ItemStack(ModItems.solinium_igniter, 1))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.TI.plate(), 4),
               new RecipesCommon.OreDictStack(OreDictManager.MINGRADE.wireFine(), 8),
               new RecipesCommon.ComparableStack(ModItems.circuit, 1, ItemCircuit.EnumCircuitType.ADVANCED.ordinal()),
               new RecipesCommon.ComparableStack(ModItems.coil_gold, 1)
            )
      );
      this.register(
         new GenericRecipe("ass.soliniumcore")
            .setup(600, 100L)
            .outputItems(new ItemStack(ModItems.solinium_core, 1))
            .inputItems(new RecipesCommon.OreDictStack(OreDictManager.SA327.nugget(), 9), new RecipesCommon.OreDictStack(OreDictManager.EUPH.nugget(), 1))
      );
      this.register(
         new GenericRecipe("ass.soliniumcharge")
            .setup(300, 100L)
            .outputItems(new ItemStack(ModItems.solinium_propellant, 1))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.ANY_HIGHEXPLOSIVE.ingot(), 3),
               new RecipesCommon.ComparableStack(ModItems.neutron_reflector, 2),
               new RecipesCommon.ComparableStack(ModItems.plate_polymer, 6),
               new RecipesCommon.OreDictStack(OreDictManager.W.wireFine(), 6),
               new RecipesCommon.ComparableStack(ModItems.biomass_compressed, 4)
            )
      );
      this.register(
         new GenericRecipe("ass.turretchekhov")
            .setup(200, 100L)
            .outputItems(new ItemStack(ModBlocks.turret_chekhov, 1))
            .inputItems(
               new RecipesCommon.ComparableStack(ModItems.battery_pack, 1, ItemBatteryPack.EnumBatteryPack.BATTERY_LEAD),
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.ingot(), 16),
               new RecipesCommon.ComparableStack(ModItems.motor, 3),
               new RecipesCommon.ComparableStack(ModItems.circuit, 1, ItemCircuit.EnumCircuitType.ADVANCED),
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.pipe(), 3),
               new RecipesCommon.OreDictStack(OreDictManager.GUNMETAL.mechanism(), 3),
               new RecipesCommon.ComparableStack(ModBlocks.crate_iron, 1),
               new RecipesCommon.ComparableStack(ModItems.crt_display, 1)
            )
            .setPools528("528.bmg")
      );
      this.register(
         new GenericRecipe("ass.turretfriendly")
            .setup(200, 100L)
            .outputItems(new ItemStack(ModBlocks.turret_friendly, 1))
            .inputItems(
               new RecipesCommon.ComparableStack(ModItems.battery_pack, 1, ItemBatteryPack.EnumBatteryPack.BATTERY_LEAD),
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.ingot(), 16),
               new RecipesCommon.ComparableStack(ModItems.motor, 3),
               new RecipesCommon.ComparableStack(ModItems.circuit, 1, ItemCircuit.EnumCircuitType.BASIC),
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.pipe(), 3),
               new RecipesCommon.OreDictStack(OreDictManager.GUNMETAL.mechanism(), 1),
               new RecipesCommon.ComparableStack(ModBlocks.crate_iron, 1),
               new RecipesCommon.ComparableStack(ModItems.crt_display, 1)
            )
            .setPools528("528.bmg")
      );
      this.register(
         new GenericRecipe("ass.turretjeremy")
            .setup(200, 100L)
            .outputItems(new ItemStack(ModBlocks.turret_jeremy, 1))
            .inputItems(
               new RecipesCommon.ComparableStack(ModItems.battery_pack, 1, ItemBatteryPack.EnumBatteryPack.BATTERY_LEAD),
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.ingot(), 16),
               new RecipesCommon.ComparableStack(ModItems.motor, 2),
               new RecipesCommon.ComparableStack(ModItems.circuit, 1, ItemCircuit.EnumCircuitType.ADVANCED),
               new RecipesCommon.ComparableStack(ModItems.motor_desh, 1),
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.shell(), 3),
               new RecipesCommon.OreDictStack(OreDictManager.WEAPONSTEEL.mechanism(), 3),
               new RecipesCommon.ComparableStack(ModBlocks.crate_steel, 1),
               new RecipesCommon.ComparableStack(ModItems.crt_display, 1)
            )
            .setPools528("528.bmg")
      );
      this.register(
         new GenericRecipe("ass.turrettauon")
            .setup(200, 100L)
            .outputItems(new ItemStack(ModBlocks.turret_tauon, 1))
            .inputItems(
               new RecipesCommon.ComparableStack(ModItems.battery_pack, 1, ItemBatteryPack.EnumBatteryPack.CAPACITOR_NIOBIUM),
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.ingot(), 16),
               new RecipesCommon.OreDictStack(OreDictManager.ANY_PLASTIC.ingot(), 4),
               new RecipesCommon.ComparableStack(ModItems.motor, 2),
               new RecipesCommon.ComparableStack(ModItems.circuit, 1, ItemCircuit.EnumCircuitType.ADVANCED),
               new RecipesCommon.ComparableStack(ModItems.motor_desh, 1),
               new RecipesCommon.OreDictStack(OreDictManager.CU.ingot(), 32),
               new RecipesCommon.OreDictStack(OreDictManager.BIGMT.mechanism(), 3),
               new RecipesCommon.ComparableStack(ModItems.crt_display, 1)
            )
            .setPools528("528.bmg")
      );
      this.register(
         new GenericRecipe("ass.turretrichard")
            .setup(200, 100L)
            .outputItems(new ItemStack(ModBlocks.turret_richard, 1))
            .inputItems(
               new RecipesCommon.ComparableStack(ModItems.battery_pack, 1, ItemBatteryPack.EnumBatteryPack.BATTERY_LEAD),
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.ingot(), 16),
               new RecipesCommon.ComparableStack(ModItems.motor, 2),
               new RecipesCommon.ComparableStack(ModItems.circuit, 1, ItemCircuit.EnumCircuitType.ADVANCED),
               new RecipesCommon.OreDictStack(OreDictManager.ANY_PLASTIC.ingot(), 2),
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.shell(), 8),
               new RecipesCommon.OreDictStack(OreDictManager.WEAPONSTEEL.mechanism(), 3),
               new RecipesCommon.ComparableStack(ModBlocks.crate_steel, 1),
               new RecipesCommon.ComparableStack(ModItems.crt_display, 1)
            )
            .setPools528("528.bmg")
      );
      this.register(
         new GenericRecipe("ass.turrethoward")
            .setup(200, 100L)
            .outputItems(new ItemStack(ModBlocks.turret_howard, 1))
            .inputItems(
               new RecipesCommon.ComparableStack(ModItems.battery_pack, 1, ItemBatteryPack.EnumBatteryPack.BATTERY_LEAD),
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.ingot(), 24),
               new RecipesCommon.ComparableStack(ModItems.motor, 2),
               new RecipesCommon.ComparableStack(ModItems.motor_desh, 2),
               new RecipesCommon.ComparableStack(ModItems.circuit, 3, ItemCircuit.EnumCircuitType.ADVANCED),
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.pipe(), 10),
               new RecipesCommon.OreDictStack(OreDictManager.WEAPONSTEEL.mechanism(), 3),
               new RecipesCommon.ComparableStack(ModBlocks.crate_steel, 1),
               new RecipesCommon.ComparableStack(ModItems.crt_display, 1)
            )
            .setPools528("528.bmg")
      );
      this.register(
         new GenericRecipe("ass.maxwell")
            .setup(200, 100L)
            .outputItems(new ItemStack(ModBlocks.turret_maxwell, 1))
            .inputItems(
               new RecipesCommon.ComparableStack(ModItems.battery_pack, 1, ItemBatteryPack.EnumBatteryPack.CAPACITOR_NIOBIUM),
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.ingot(), 24),
               new RecipesCommon.ComparableStack(ModItems.motor, 2),
               new RecipesCommon.ComparableStack(ModItems.circuit, 2, ItemCircuit.EnumCircuitType.ADVANCED),
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.pipe(), 4),
               new RecipesCommon.OreDictStack(OreDictManager.BIGMT.mechanism(), 3),
               new RecipesCommon.ComparableStack(ModItems.magnetron, 16),
               new RecipesCommon.OreDictStack(OreDictManager.ANY_RESISTANTALLOY.ingot(), 8),
               new RecipesCommon.ComparableStack(ModItems.crt_display, 1)
            )
            .setPools528("528.bmg")
      );
      this.register(
         new GenericRecipe("ass.fritz")
            .setup(200, 100L)
            .outputItems(new ItemStack(ModBlocks.turret_fritz, 1))
            .inputItems(
               new RecipesCommon.ComparableStack(ModItems.battery_pack, 1, ItemBatteryPack.EnumBatteryPack.BATTERY_LEAD),
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.ingot(), 16),
               new RecipesCommon.ComparableStack(ModItems.motor, 3),
               new RecipesCommon.ComparableStack(ModItems.circuit, 1, ItemCircuit.EnumCircuitType.ADVANCED),
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.pipe(), 8),
               new RecipesCommon.OreDictStack(OreDictManager.GUNMETAL.mechanism(), 3),
               new RecipesCommon.ComparableStack(ModBlocks.barrel_steel)
            )
            .setPools528("528.bmg")
      );
      this.register(
         new GenericRecipe("ass.arty")
            .setup(1200, 100L)
            .outputItems(new ItemStack(ModBlocks.turret_arty, 1))
            .inputItems(
               new RecipesCommon.ComparableStack(ModItems.battery_pack, 1, ItemBatteryPack.EnumBatteryPack.BATTERY_LITHIUM),
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.ingot(), 64),
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.ingot(), 64),
               new RecipesCommon.ComparableStack(ModItems.motor_desh, 5),
               new RecipesCommon.ComparableStack(ModItems.circuit, 3, ItemCircuit.EnumCircuitType.ADVANCED),
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.pipe(), 12),
               new RecipesCommon.OreDictStack(OreDictManager.WEAPONSTEEL.mechanism(), 16),
               new RecipesCommon.ComparableStack(ModBlocks.machine_radar, 1),
               new RecipesCommon.ComparableStack(ModItems.crt_display, 1)
            )
            .setPools528("528.arty")
      );
      this.register(
         new GenericRecipe("ass.himars")
            .setup(1200, 100L)
            .outputItems(new ItemStack(ModBlocks.turret_himars, 1))
            .inputItems(
               new RecipesCommon.ComparableStack(ModItems.battery_pack, 1, ItemBatteryPack.EnumBatteryPack.BATTERY_LITHIUM),
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.ingot(), 64),
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.ingot(), 64),
               new RecipesCommon.OreDictStack(OreDictManager.ANY_PLASTIC.ingot(), 64),
               new RecipesCommon.ComparableStack(ModItems.motor_desh, 5),
               new RecipesCommon.ComparableStack(ModItems.circuit, 8, ItemCircuit.EnumCircuitType.ADVANCED),
               new RecipesCommon.OreDictStack(OreDictManager.BIGMT.mechanism(), 8),
               new RecipesCommon.ComparableStack(ModBlocks.machine_radar, 1),
               new RecipesCommon.ComparableStack(ModItems.crt_display, 1)
            )
            .setPools528("528.arty")
      );
      this.register(
         new GenericRecipe("ass.himarssmall")
            .setup(100, 100L)
            .outputItems(new ItemStack(ModItems.ammo_himars, 1, 0))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.plate(), 24),
               new RecipesCommon.OreDictStack(OreDictManager.ANY_PLASTIC.ingot(), 12),
               new RecipesCommon.ComparableStack(ModItems.rocket_fuel, 48),
               new RecipesCommon.OreDictStack(OreDictManager.ANY_HIGHEXPLOSIVE.ingot(), 48),
               new RecipesCommon.ComparableStack(ModItems.circuit, 6, ItemCircuit.EnumCircuitType.BASIC)
            )
      );
      this.register(
         new GenericRecipe("ass.himarssmallhe")
            .setup(100, 100L)
            .outputItems(new ItemStack(ModItems.ammo_himars, 1, 2))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.plate(), 24),
               new RecipesCommon.OreDictStack(OreDictManager.ANY_PLASTIC.ingot(), 24),
               new RecipesCommon.ComparableStack(ModItems.rocket_fuel, 48),
               new RecipesCommon.OreDictStack(OreDictManager.ANY_PLASTICEXPLOSIVE.ingot(), 18),
               new RecipesCommon.OreDictStack(OreDictManager.ANY_HIGHEXPLOSIVE.ingot(), 48),
               new RecipesCommon.ComparableStack(ModItems.circuit, 6, ItemCircuit.EnumCircuitType.BASIC)
            )
      );
      this.register(
         new GenericRecipe("ass.himarssmallwp")
            .setup(100, 100L)
            .outputItems(new ItemStack(ModItems.ammo_himars, 1, 3))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.plate(), 24),
               new RecipesCommon.OreDictStack(OreDictManager.ANY_PLASTIC.ingot(), 24),
               new RecipesCommon.ComparableStack(ModItems.rocket_fuel, 48),
               new RecipesCommon.OreDictStack(OreDictManager.P_WHITE.ingot(), 18),
               new RecipesCommon.OreDictStack(OreDictManager.ANY_HIGHEXPLOSIVE.ingot(), 48),
               new RecipesCommon.ComparableStack(ModItems.circuit, 6, ItemCircuit.EnumCircuitType.BASIC)
            )
      );
      this.register(
         new GenericRecipe("ass.himarssmalltb")
            .setup(100, 100L)
            .outputItems(new ItemStack(ModItems.ammo_himars, 1, 4))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.plate(), 24),
               new RecipesCommon.OreDictStack(OreDictManager.ANY_PLASTIC.ingot(), 24),
               new RecipesCommon.ComparableStack(ModItems.rocket_fuel, 48),
               new RecipesCommon.ComparableStack(ModItems.ball_tatb, 32),
               new RecipesCommon.OreDictStack(Fluids.KEROSENE_REFORM.getDict(1000), 12),
               new RecipesCommon.OreDictStack(Fluids.PEROXIDE.getDict(1000), 12),
               new RecipesCommon.ComparableStack(ModItems.circuit, 6, ItemCircuit.EnumCircuitType.BASIC)
            )
      );
      this.register(
         new GenericRecipe("ass.himarssmallnuke")
            .setup(100, 100L)
            .outputItems(new ItemStack(ModItems.ammo_himars, 1, 6))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.plate(), 24),
               new RecipesCommon.OreDictStack(OreDictManager.ANY_PLASTIC.ingot(), 24),
               new RecipesCommon.ComparableStack(ModItems.rocket_fuel, 48),
               new RecipesCommon.ComparableStack(ModItems.ball_tatb, 6),
               new RecipesCommon.OreDictStack(OreDictManager.PU239.nugget(), 12),
               new RecipesCommon.ComparableStack(ModItems.neutron_reflector, 12),
               new RecipesCommon.ComparableStack(ModItems.circuit, 6, ItemCircuit.EnumCircuitType.BASIC)
            )
      );
      this.register(
         new GenericRecipe("ass.himarssmalllava")
            .setup(100, 100L)
            .outputItems(new ItemStack(ModItems.ammo_himars, 1, 7))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.plate(), 24),
               new RecipesCommon.OreDictStack(OreDictManager.ANY_HARDPLASTIC.ingot(), 12),
               new RecipesCommon.ComparableStack(ModItems.rocket_fuel, 32),
               new RecipesCommon.ComparableStack(ModItems.ball_tatb, 4),
               new RecipesCommon.OreDictStack(OreDictManager.VOLCANIC.gem(), 1),
               new RecipesCommon.ComparableStack(ModItems.circuit, 6, ItemCircuit.EnumCircuitType.BASIC)
            )
      );
      this.register(
         new GenericRecipe("ass.himarslarge")
            .setup(200, 100L)
            .outputItems(new ItemStack(ModItems.ammo_himars, 1, 1))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.plate(), 24),
               new RecipesCommon.OreDictStack(OreDictManager.ANY_HARDPLASTIC.ingot(), 12),
               new RecipesCommon.ComparableStack(ModItems.rocket_fuel, 36),
               new RecipesCommon.ComparableStack(ModItems.ball_tatb, 16),
               new RecipesCommon.ComparableStack(ModItems.circuit, 1, ItemCircuit.EnumCircuitType.ADVANCED)
            )
      );
      this.register(
         new GenericRecipe("ass.himarslargetb")
            .setup(200, 100L)
            .outputItems(new ItemStack(ModItems.ammo_himars, 1, 5))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.plate(), 24),
               new RecipesCommon.OreDictStack(OreDictManager.ANY_HARDPLASTIC.ingot(), 12),
               new RecipesCommon.ComparableStack(ModItems.rocket_fuel, 36),
               new RecipesCommon.ComparableStack(ModItems.ball_tatb, 24),
               new RecipesCommon.OreDictStack(Fluids.KEROSENE_REFORM.getDict(1000), 16),
               new RecipesCommon.OreDictStack(Fluids.PEROXIDE.getDict(1000), 16),
               new RecipesCommon.ComparableStack(ModItems.circuit, 1, ItemCircuit.EnumCircuitType.ADVANCED)
            )
      );
      this.register(
         new GenericRecipe("ass.missileassembly")
            .setup(200, 100L)
            .outputItems(new ItemStack(ModItems.missile_assembly, 1))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.AL.shell(), 2),
               new RecipesCommon.OreDictStack(OreDictManager.TI.shell(), 4),
               new RecipesCommon.OreDictStack(OreDictManager.ANY_PLASTIC.ingot(), 8),
               new RecipesCommon.ComparableStack(ModItems.rocket_fuel, 8),
               new RecipesCommon.ComparableStack(ModItems.circuit, 1, ItemCircuit.EnumCircuitType.BASIC)
            )
      );
      this.register(
         new GenericRecipe("ass.warheadhe1")
            .setup(100, 100L)
            .outputItems(new ItemStack(ModItems.warhead_generic_small, 1))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.TI.plate(), 4),
               new RecipesCommon.ComparableStack(ModItems.ball_dynamite, 2),
               new RecipesCommon.ComparableStack(ModItems.circuit, 1, ItemCircuit.EnumCircuitType.CHIP)
            )
      );
      this.register(
         new GenericRecipe("ass.warheadhe2")
            .setup(200, 100L)
            .outputItems(new ItemStack(ModItems.warhead_generic_medium, 1))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.TI.plate(), 8),
               new RecipesCommon.OreDictStack(OreDictManager.ANY_HIGHEXPLOSIVE.ingot(), 4),
               new RecipesCommon.ComparableStack(ModItems.circuit, 1, ItemCircuit.EnumCircuitType.BASIC)
            )
      );
      this.register(
         new GenericRecipe("ass.warheadhe3")
            .setup(400, 100L)
            .outputItems(new ItemStack(ModItems.warhead_generic_large, 1))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.TI.plate(), 16),
               new RecipesCommon.OreDictStack(OreDictManager.ANY_HIGHEXPLOSIVE.ingot(), 8),
               new RecipesCommon.ComparableStack(ModItems.circuit, 1, ItemCircuit.EnumCircuitType.ADVANCED)
            )
      );
      this.register(
         new GenericRecipe("ass.warheadinc1")
            .setup(100, 100L)
            .outputItems(new ItemStack(ModItems.warhead_incendiary_small, 1))
            .inputItems(new RecipesCommon.ComparableStack(ModItems.warhead_generic_small, 1), new RecipesCommon.OreDictStack(OreDictManager.P_RED.dust(), 2))
      );
      this.register(
         new GenericRecipe("ass.warheadinc2")
            .setup(200, 100L)
            .outputItems(new ItemStack(ModItems.warhead_incendiary_medium, 1))
            .inputItems(new RecipesCommon.ComparableStack(ModItems.warhead_generic_medium, 1), new RecipesCommon.OreDictStack(OreDictManager.P_RED.dust(), 4))
      );
      this.register(
         new GenericRecipe("ass.warheadinc3")
            .setup(400, 100L)
            .outputItems(new ItemStack(ModItems.warhead_incendiary_large, 1))
            .inputItems(new RecipesCommon.ComparableStack(ModItems.warhead_generic_large, 1), new RecipesCommon.OreDictStack(OreDictManager.P_RED.dust(), 8))
      );
      this.register(
         new GenericRecipe("ass.warheadcl1")
            .setup(100, 100L)
            .outputItems(new ItemStack(ModItems.warhead_cluster_small, 1))
            .inputItems(new RecipesCommon.ComparableStack(ModItems.warhead_generic_small, 1), new RecipesCommon.ComparableStack(ModItems.pellet_cluster, 2))
      );
      this.register(
         new GenericRecipe("ass.warheadcl2")
            .setup(200, 100L)
            .outputItems(new ItemStack(ModItems.warhead_cluster_medium, 1))
            .inputItems(new RecipesCommon.ComparableStack(ModItems.warhead_generic_medium, 1), new RecipesCommon.ComparableStack(ModItems.pellet_cluster, 4))
      );
      this.register(
         new GenericRecipe("ass.warheadcl3")
            .setup(400, 100L)
            .outputItems(new ItemStack(ModItems.warhead_cluster_large, 1))
            .inputItems(new RecipesCommon.ComparableStack(ModItems.warhead_generic_large, 1), new RecipesCommon.ComparableStack(ModItems.pellet_cluster, 8))
      );
      this.register(
         new GenericRecipe("ass.warheadbb1")
            .setup(100, 100L)
            .outputItems(new ItemStack(ModItems.warhead_buster_small, 1))
            .inputItems(
               new RecipesCommon.ComparableStack(ModItems.warhead_generic_small, 1),
               new RecipesCommon.OreDictStack(OreDictManager.ANY_HIGHEXPLOSIVE.ingot(), 2)
            )
      );
      this.register(
         new GenericRecipe("ass.warheadbb2")
            .setup(200, 100L)
            .outputItems(new ItemStack(ModItems.warhead_buster_medium, 1))
            .inputItems(
               new RecipesCommon.ComparableStack(ModItems.warhead_generic_medium, 1),
               new RecipesCommon.OreDictStack(OreDictManager.ANY_HIGHEXPLOSIVE.ingot(), 4)
            )
      );
      this.register(
         new GenericRecipe("ass.warheadbb3")
            .setup(400, 100L)
            .outputItems(new ItemStack(ModItems.warhead_buster_large, 1))
            .inputItems(
               new RecipesCommon.ComparableStack(ModItems.warhead_generic_large, 1),
               new RecipesCommon.OreDictStack(OreDictManager.ANY_HIGHEXPLOSIVE.ingot(), 8)
            )
      );
      this.register(
         new GenericRecipe("ass.warheadnuke")
            .setup(400, 100L)
            .outputItems(new ItemStack(ModItems.warhead_nuclear, 1))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.TI.plateCast(), 12),
               new RecipesCommon.OreDictStack(OreDictManager.PB.plateCast(), 6),
               new RecipesCommon.OreDictStack(OreDictManager.U235.billet(), 6),
               new RecipesCommon.ComparableStack(ModItems.cordite, 12),
               new RecipesCommon.ComparableStack(ModItems.circuit, 1, ItemCircuit.EnumCircuitType.CONTROLLER)
            )
            .setPools528("528.controller")
      );
      this.register(
         new GenericRecipe("ass.warheadthermonuke")
            .setup(600, 100L)
            .outputItems(new ItemStack(ModItems.warhead_mirv, 1))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.TI.plateCast(), 12),
               new RecipesCommon.OreDictStack(OreDictManager.PB.plateCast(), 6),
               new RecipesCommon.OreDictStack(OreDictManager.PU239.billet(), 8),
               new RecipesCommon.ComparableStack(ModItems.ball_tatb, 12),
               new RecipesCommon.ComparableStack(ModItems.circuit, 2, ItemCircuit.EnumCircuitType.CONTROLLER_ADVANCED)
            )
            .inputFluids(new FluidStack(Fluids.DEUTERIUM, 4000))
            .setPools528("528.controller")
      );
      this.register(
         new GenericRecipe("ass.warheadvolcano")
            .setup(600, 100L)
            .outputItems(new ItemStack(ModItems.warhead_volcano, 1))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.TI.plateCast(), 12),
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.plateCast(), 6),
               new RecipesCommon.ComparableStack(ModBlocks.det_nuke, 3),
               new RecipesCommon.OreDictStack(OreDictManager.U238.block(), 24),
               new RecipesCommon.ComparableStack(ModItems.circuit, 5, ItemCircuit.EnumCircuitType.CAPACITOR_BOARD.ordinal())
            )
      );
      this.register(
         new GenericRecipe("ass.thrusternerva")
            .setup(600, 100L)
            .outputItems(new ItemStack(ModItems.thruster_nuclear, 1))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.DURA.ingot(), 32),
               new RecipesCommon.OreDictStack(OreDictManager.B.ingot(), 8),
               new RecipesCommon.OreDictStack(OreDictManager.PB.plate(), 16),
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.pipe(), 4)
            )
      );
      this.register(
         new GenericRecipe("ass.stealthmissile")
            .setup(1200, 100L)
            .outputItems(new ItemStack(ModItems.missile_stealth, 1))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.TI.plate(), 20),
               new RecipesCommon.OreDictStack(OreDictManager.AL.plate(), 20),
               new RecipesCommon.OreDictStack("dyeBlack", 16),
               new RecipesCommon.OreDictStack(OreDictManager.ANY_HARDPLASTIC.ingot(), 16),
               new RecipesCommon.OreDictStack(OreDictManager.ANY_HIGHEXPLOSIVE.ingot(), 4),
               new RecipesCommon.ComparableStack(ModItems.circuit, 4, ItemCircuit.EnumCircuitType.ADVANCED.ordinal()),
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.bolt(), 32)
            )
      );
      this.register(
         new GenericRecipe("ass.shuttlemissile")
            .setup(200, 100L)
            .outputItems(new ItemStack(ModItems.missile_shuttle, 1))
            .inputItems(
               new RecipesCommon.ComparableStack(ModItems.missile_generic, 1),
               new RecipesCommon.ComparableStack(ModItems.missile_strong, 1),
               new RecipesCommon.OreDictStack("dyeOrange", 5),
               new RecipesCommon.ComparableStack(ModItems.canister_full, 24, Fluids.GASOLINE_LEADED.getID()),
               new RecipesCommon.OreDictStack(OreDictManager.FIBER.ingot(), 12),
               new RecipesCommon.ComparableStack(ModItems.circuit, 3, ItemCircuit.EnumCircuitType.BASIC),
               new RecipesCommon.OreDictStack(OreDictManager.ANY_PLASTICEXPLOSIVE.ingot(), 8),
               new RecipesCommon.OreDictStack("paneGlass", 6),
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.plate(), 4)
            )
      );
      this.register(
         new GenericRecipe("ass.launchpad")
            .setup(200, 100L)
            .outputItems(new ItemStack(ModBlocks.launch_pad_large, 1))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.plateCast(), 6),
               new RecipesCommon.OreDictStack(OreDictManager.ANY_CONCRETE.any(), 64),
               new RecipesCommon.OreDictStack(OreDictManager.ANY_PLASTIC.ingot(), 16),
               new RecipesCommon.ComparableStack(ModBlocks.steel_scaffold, 24),
               new RecipesCommon.ComparableStack(ModItems.circuit, 2, ItemCircuit.EnumCircuitType.ADVANCED)
            )
      );
      this.register(
         new GenericRecipe("ass.launchpadsilo")
            .setup(200, 100L)
            .outputItems(new ItemStack(ModBlocks.launch_pad, 1))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.plateWelded(), 8),
               new RecipesCommon.OreDictStack(OreDictManager.ANY_CONCRETE.any(), 8),
               new RecipesCommon.OreDictStack(OreDictManager.ANY_HARDPLASTIC.ingot(), 16),
               new RecipesCommon.ComparableStack(ModItems.circuit, 4, ItemCircuit.EnumCircuitType.ADVANCED)
            )
      );
      this.register(
         new GenericRecipe("ass.mpt10kero")
            .setup(100, 100L)
            .outputItems(new ItemStack(ModItems.mp_thruster_10_kerosene, 1))
            .inputItems(
               new RecipesCommon.ComparableStack(ModItems.seg_10, 1),
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.pipe(), 1),
               new RecipesCommon.OreDictStack(OreDictManager.W.ingot(), 4),
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.plate(), 4)
            )
      );
      this.register(
         new GenericRecipe("ass.mpt10solid")
            .setup(100, 100L)
            .outputItems(new ItemStack(ModItems.mp_thruster_10_solid, 1))
            .inputItems(
               new RecipesCommon.ComparableStack(ModItems.seg_10, 1),
               new RecipesCommon.OreDictStack(OreDictManager.DURA.pipe(), 1),
               new RecipesCommon.OreDictStack(OreDictManager.W.ingot(), 4),
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.plate(), 4)
            )
      );
      this.register(
         new GenericRecipe("ass.mpt10xenon")
            .setup(100, 100L)
            .outputItems(new ItemStack(ModItems.mp_thruster_10_xenon, 1))
            .inputItems(
               new RecipesCommon.ComparableStack(ModItems.seg_10, 1),
               new RecipesCommon.OreDictStack(OreDictManager.DURA.plate(), 4),
               new RecipesCommon.ComparableStack(ModItems.arc_electrode, 1)
            )
      );
      this.register(
         new GenericRecipe("ass.mpt15kero")
            .setup(200, 100L)
            .outputItems(new ItemStack(ModItems.mp_thruster_15_kerosene, 1))
            .inputItems(
               new RecipesCommon.ComparableStack(ModItems.seg_15, 1),
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.pipe(), 3),
               new RecipesCommon.OreDictStack(OreDictManager.W.ingot(), 8),
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.plate(), 8)
            )
      );
      this.register(
         new GenericRecipe("ass.mpt15kerodual")
            .setup(200, 100L)
            .outputItems(new ItemStack(ModItems.mp_thruster_15_kerosene_dual, 1))
            .inputItems(
               new RecipesCommon.ComparableStack(ModItems.seg_15, 1),
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.pipe(), 3),
               new RecipesCommon.OreDictStack(OreDictManager.W.ingot(), 8),
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.plate(), 8)
            )
      );
      this.register(
         new GenericRecipe("ass.mpt15kerotriple")
            .setup(200, 100L)
            .outputItems(new ItemStack(ModItems.mp_thruster_15_kerosene_triple, 1))
            .inputItems(
               new RecipesCommon.ComparableStack(ModItems.seg_15, 1),
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.pipe(), 3),
               new RecipesCommon.OreDictStack(OreDictManager.W.ingot(), 8),
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.plate(), 8)
            )
      );
      this.register(
         new GenericRecipe("ass.mpt15solid")
            .setup(200, 100L)
            .outputItems(new ItemStack(ModItems.mp_thruster_15_solid, 1))
            .inputItems(
               new RecipesCommon.ComparableStack(ModItems.seg_15, 1),
               new RecipesCommon.OreDictStack(OreDictManager.DURA.pipe(), 3),
               new RecipesCommon.OreDictStack(OreDictManager.W.ingot(), 8),
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.plate(), 8)
            )
      );
      this.register(
         new GenericRecipe("ass.mpt15solid16")
            .setup(200, 100L)
            .outputItems(new ItemStack(ModItems.mp_thruster_15_solid_hexdecuple, 1))
            .inputItems(
               new RecipesCommon.ComparableStack(ModItems.seg_15, 1),
               new RecipesCommon.OreDictStack(OreDictManager.DURA.pipe(), 3),
               new RecipesCommon.OreDictStack(OreDictManager.W.ingot(), 8),
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.plate(), 8)
            )
      );
      this.register(
         new GenericRecipe("ass.mpt15hydro")
            .setup(200, 100L)
            .outputItems(new ItemStack(ModItems.mp_thruster_15_hydrogen, 1))
            .inputItems(
               new RecipesCommon.ComparableStack(ModItems.seg_15, 1),
               new RecipesCommon.OreDictStack(OreDictManager.DURA.pipe(), 3),
               new RecipesCommon.OreDictStack(OreDictManager.W.ingot(), 8),
               new RecipesCommon.OreDictStack(OreDictManager.DESH.ingot(), 4)
            )
      );
      this.register(
         new GenericRecipe("ass.mpt15hydrodual")
            .setup(200, 100L)
            .outputItems(new ItemStack(ModItems.mp_thruster_15_hydrogen_dual, 1))
            .inputItems(
               new RecipesCommon.ComparableStack(ModItems.seg_15, 1),
               new RecipesCommon.OreDictStack(OreDictManager.DURA.pipe(), 3),
               new RecipesCommon.OreDictStack(OreDictManager.W.ingot(), 8),
               new RecipesCommon.OreDictStack(OreDictManager.DESH.ingot(), 4)
            )
      );
      this.register(
         new GenericRecipe("ass.mpt15bfshort")
            .setup(200, 100L)
            .outputItems(new ItemStack(ModItems.mp_thruster_15_balefire_short, 1))
            .inputItems(
               new RecipesCommon.ComparableStack(ModItems.seg_15, 1),
               new RecipesCommon.OreDictStack(OreDictManager.DURA.pipe(), 5),
               new RecipesCommon.OreDictStack(OreDictManager.W.plateCast(), 8),
               new RecipesCommon.OreDictStack(OreDictManager.BIGMT.plate(), 8)
            )
      );
      this.register(
         new GenericRecipe("ass.mpt15bf")
            .setup(200, 100L)
            .outputItems(new ItemStack(ModItems.mp_thruster_15_balefire, 1))
            .inputItems(
               new RecipesCommon.ComparableStack(ModItems.seg_15, 1),
               new RecipesCommon.OreDictStack(OreDictManager.DURA.pipe(), 5),
               new RecipesCommon.OreDictStack(OreDictManager.W.plateCast(), 16),
               new RecipesCommon.OreDictStack(OreDictManager.BIGMT.plate(), 16)
            )
      );
      this.register(
         new GenericRecipe("ass.mpt15bflarge")
            .setup(200, 100L)
            .outputItems(new ItemStack(ModItems.mp_thruster_15_balefire_large, 1))
            .inputItems(
               new RecipesCommon.ComparableStack(ModItems.seg_15, 1),
               new RecipesCommon.OreDictStack(OreDictManager.DURA.pipe(), 10),
               new RecipesCommon.OreDictStack(OreDictManager.W.plateCast(), 16),
               new RecipesCommon.OreDictStack(OreDictManager.BIGMT.plate(), 24)
            )
      );
      this.register(
         new GenericRecipe("ass.mpt20kero")
            .setup(400, 100L)
            .outputItems(new ItemStack(ModItems.mp_thruster_20_kerosene, 1))
            .inputItems(
               new RecipesCommon.ComparableStack(ModItems.seg_20, 1),
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.pipe(), 6),
               new RecipesCommon.OreDictStack(OreDictManager.W.ingot(), 16),
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.plate(), 16)
            )
      );
      this.register(
         new GenericRecipe("ass.mpt20kerodual")
            .setup(400, 100L)
            .outputItems(new ItemStack(ModItems.mp_thruster_20_kerosene_dual, 1))
            .inputItems(
               new RecipesCommon.ComparableStack(ModItems.seg_20, 1),
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.pipe(), 6),
               new RecipesCommon.OreDictStack(OreDictManager.W.ingot(), 16),
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.plate(), 16)
            )
      );
      this.register(
         new GenericRecipe("ass.mpt20kerotriple")
            .setup(400, 100L)
            .outputItems(new ItemStack(ModItems.mp_thruster_20_kerosene_triple, 1))
            .inputItems(
               new RecipesCommon.ComparableStack(ModItems.seg_20, 1),
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.pipe(), 6),
               new RecipesCommon.OreDictStack(OreDictManager.W.ingot(), 16),
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.plate(), 16)
            )
      );
      this.register(
         new GenericRecipe("ass.mpt20solid")
            .setup(400, 100L)
            .outputItems(new ItemStack(ModItems.mp_thruster_20_solid, 1))
            .inputItems(
               new RecipesCommon.ComparableStack(ModItems.seg_20, 1),
               new RecipesCommon.OreDictStack(OreDictManager.DURA.pipe(), 6),
               new RecipesCommon.OreDictStack(OreDictManager.W.ingot(), 16),
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.plate(), 16)
            )
      );
      this.register(
         new GenericRecipe("ass.mpt20solidmulti")
            .setup(400, 100L)
            .outputItems(new ItemStack(ModItems.mp_thruster_20_solid_multi, 1))
            .inputItems(
               new RecipesCommon.ComparableStack(ModItems.seg_20, 1),
               new RecipesCommon.OreDictStack(OreDictManager.DURA.pipe(), 6),
               new RecipesCommon.OreDictStack(OreDictManager.W.ingot(), 16),
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.plate(), 16)
            )
      );
      this.register(
         new GenericRecipe("ass.mpt20solidmultier")
            .setup(400, 100L)
            .outputItems(new ItemStack(ModItems.mp_thruster_20_solid_multier, 1))
            .inputItems(
               new RecipesCommon.ComparableStack(ModItems.seg_20, 1),
               new RecipesCommon.OreDictStack(OreDictManager.DURA.pipe(), 6),
               new RecipesCommon.OreDictStack(OreDictManager.W.ingot(), 16),
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.plate(), 16)
            )
      );
      this.register(
         new GenericRecipe("ass.mpf10kero")
            .setup(100, 100L)
            .outputItems(new ItemStack(ModItems.mp_fuselage_10_kerosene, 1))
            .inputItems(
               new RecipesCommon.ComparableStack(ModItems.seg_10, 2),
               new RecipesCommon.OreDictStack(OreDictManager.AL.plate(), 12),
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.plate(), 3)
            )
      );
      this.register(
         new GenericRecipe("ass.mpf10kerolong")
            .setup(100, 100L)
            .outputItems(new ItemStack(ModItems.mp_fuselage_10_long_kerosene, 1))
            .inputItems(
               new RecipesCommon.ComparableStack(ModItems.seg_10, 2),
               new RecipesCommon.OreDictStack(OreDictManager.AL.plate(), 16),
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.plate(), 6)
            )
      );
      this.register(
         new GenericRecipe("ass.mpf10solid")
            .setup(100, 100L)
            .outputItems(new ItemStack(ModItems.mp_fuselage_10_solid, 1))
            .inputItems(
               new RecipesCommon.ComparableStack(ModItems.seg_10, 2),
               new RecipesCommon.OreDictStack(OreDictManager.TI.plate(), 12),
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.plate(), 3)
            )
      );
      this.register(
         new GenericRecipe("ass.mpf10solidlong")
            .setup(100, 100L)
            .outputItems(new ItemStack(ModItems.mp_fuselage_10_long_solid, 1))
            .inputItems(
               new RecipesCommon.ComparableStack(ModItems.seg_10, 2),
               new RecipesCommon.OreDictStack(OreDictManager.TI.plate(), 16),
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.plate(), 6)
            )
      );
      this.register(
         new GenericRecipe("ass.mpf10xenon")
            .setup(100, 100L)
            .outputItems(new ItemStack(ModItems.mp_fuselage_10_xenon, 1))
            .inputItems(
               new RecipesCommon.ComparableStack(ModItems.seg_10, 2),
               new RecipesCommon.OreDictStack(OreDictManager.CU.plate(), 12),
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.plate(), 3)
            )
      );
      this.register(
         new GenericRecipe("ass.mpf1015kero")
            .setup(200, 100L)
            .outputItems(new ItemStack(ModItems.mp_fuselage_10_15_kerosene, 1))
            .inputItems(
               new RecipesCommon.ComparableStack(ModItems.seg_10, 1),
               new RecipesCommon.ComparableStack(ModItems.seg_15, 1),
               new RecipesCommon.OreDictStack(OreDictManager.AL.plate(), 24),
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.plate(), 8)
            )
      );
      this.register(
         new GenericRecipe("ass.mpf1015solid")
            .setup(200, 100L)
            .outputItems(new ItemStack(ModItems.mp_fuselage_10_15_solid, 1))
            .inputItems(
               new RecipesCommon.ComparableStack(ModItems.seg_10, 1),
               new RecipesCommon.ComparableStack(ModItems.seg_15, 1),
               new RecipesCommon.OreDictStack(OreDictManager.TI.plate(), 24),
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.plate(), 8)
            )
      );
      this.register(
         new GenericRecipe("ass.mpf1015hydro")
            .setup(200, 100L)
            .outputItems(new ItemStack(ModItems.mp_fuselage_10_15_hydrogen, 1))
            .inputItems(
               new RecipesCommon.ComparableStack(ModItems.seg_10, 1),
               new RecipesCommon.ComparableStack(ModItems.seg_15, 1),
               new RecipesCommon.OreDictStack(OreDictManager.CU.plate(), 24),
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.plate(), 8)
            )
      );
      this.register(
         new GenericRecipe("ass.mpf1015bf")
            .setup(200, 100L)
            .outputItems(new ItemStack(ModItems.mp_fuselage_10_15_balefire, 1))
            .inputItems(
               new RecipesCommon.ComparableStack(ModItems.seg_10, 1),
               new RecipesCommon.ComparableStack(ModItems.seg_15, 1),
               new RecipesCommon.OreDictStack(OreDictManager.BIGMT.plate(), 24),
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.plate(), 8)
            )
      );
      this.register(
         new GenericRecipe("ass.mpf15kero")
            .setup(200, 100L)
            .outputItems(new ItemStack(ModItems.mp_fuselage_15_kerosene, 1))
            .inputItems(
               new RecipesCommon.ComparableStack(ModItems.seg_15, 2),
               new RecipesCommon.OreDictStack(OreDictManager.AL.plate(), 32),
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.plate(), 12)
            )
      );
      this.register(
         new GenericRecipe("ass.mpf15solid")
            .setup(200, 100L)
            .outputItems(new ItemStack(ModItems.mp_fuselage_15_solid, 1))
            .inputItems(
               new RecipesCommon.ComparableStack(ModItems.seg_15, 2),
               new RecipesCommon.OreDictStack(OreDictManager.TI.plate(), 32),
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.plate(), 12)
            )
      );
      this.register(
         new GenericRecipe("ass.mpf15hydro")
            .setup(200, 100L)
            .outputItems(new ItemStack(ModItems.mp_fuselage_15_hydrogen, 1))
            .inputItems(
               new RecipesCommon.ComparableStack(ModItems.seg_15, 2),
               new RecipesCommon.OreDictStack(OreDictManager.CU.plate(), 32),
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.plate(), 12)
            )
      );
      this.register(
         new GenericRecipe("ass.mpf1520kero")
            .setup(400, 100L)
            .outputItems(new ItemStack(ModItems.mp_fuselage_15_20_kerosene, 1))
            .inputItems(
               new RecipesCommon.ComparableStack(ModItems.seg_15, 1),
               new RecipesCommon.ComparableStack(ModItems.seg_20, 1),
               new RecipesCommon.OreDictStack(OreDictManager.AL.plate(), 48),
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.plate(), 16)
            )
      );
      this.register(
         new GenericRecipe("ass.mpf1520solid")
            .setup(400, 100L)
            .outputItems(new ItemStack(ModItems.mp_fuselage_15_20_solid, 1))
            .inputItems(
               new RecipesCommon.ComparableStack(ModItems.seg_15, 1),
               new RecipesCommon.ComparableStack(ModItems.seg_20, 1),
               new RecipesCommon.OreDictStack(OreDictManager.TI.plate(), 48),
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.plate(), 16)
            )
      );
      this.register(
         new GenericRecipe("ass.mpw10he")
            .setup(100, 100L)
            .outputItems(new ItemStack(ModItems.mp_warhead_10_he, 1))
            .inputItems(
               new RecipesCommon.ComparableStack(ModItems.seg_10, 1),
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.plate(), 6),
               new RecipesCommon.OreDictStack(OreDictManager.ANY_HIGHEXPLOSIVE.ingot(), 3),
               new RecipesCommon.ComparableStack(ModItems.circuit, 1, ItemCircuit.EnumCircuitType.BASIC)
            )
      );
      this.register(
         new GenericRecipe("ass.mpw10inc")
            .setup(100, 100L)
            .outputItems(new ItemStack(ModItems.mp_warhead_10_incendiary, 1))
            .inputItems(
               new RecipesCommon.ComparableStack(ModItems.seg_10, 1),
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.plate(), 6),
               new RecipesCommon.OreDictStack(OreDictManager.ANY_HIGHEXPLOSIVE.ingot(), 2),
               new RecipesCommon.OreDictStack(OreDictManager.P_RED.dust(), 6),
               new RecipesCommon.ComparableStack(ModItems.circuit, 1, ItemCircuit.EnumCircuitType.BASIC)
            )
      );
      this.register(
         new GenericRecipe("ass.mpw10bus")
            .setup(100, 100L)
            .outputItems(new ItemStack(ModItems.mp_warhead_10_buster, 1))
            .inputItems(
               new RecipesCommon.ComparableStack(ModItems.seg_10, 1),
               new RecipesCommon.OreDictStack(OreDictManager.WEAPONSTEEL.plate(), 6),
               new RecipesCommon.OreDictStack(OreDictManager.ANY_HIGHEXPLOSIVE.ingot(), 6),
               new RecipesCommon.ComparableStack(ModItems.circuit, 2, ItemCircuit.EnumCircuitType.BASIC)
            )
      );
      this.register(
         new GenericRecipe("ass.mpw10nukesmall")
            .setup(200, 100L)
            .outputItems(new ItemStack(ModItems.mp_warhead_10_nuclear, 1))
            .inputItems(
               new RecipesCommon.ComparableStack(ModItems.seg_10, 1),
               new RecipesCommon.OreDictStack(OreDictManager.WEAPONSTEEL.plate(), 16),
               new RecipesCommon.OreDictStack(OreDictManager.PU239.billet(), 2),
               new RecipesCommon.ComparableStack(ModItems.neutron_reflector, 4),
               new RecipesCommon.OreDictStack(OreDictManager.ANY_HIGHEXPLOSIVE.ingot(), 4),
               new RecipesCommon.ComparableStack(ModItems.circuit, 1, ItemCircuit.EnumCircuitType.CONTROLLER)
            )
            .setPools528("528.controller")
      );
      this.register(
         new GenericRecipe("ass.mpw10nukelarge")
            .setup(200, 100L)
            .outputItems(new ItemStack(ModItems.mp_warhead_10_nuclear_large, 1))
            .inputItems(
               new RecipesCommon.ComparableStack(ModItems.seg_10, 1),
               new RecipesCommon.OreDictStack(OreDictManager.WEAPONSTEEL.plate(), 16),
               new RecipesCommon.OreDictStack(OreDictManager.PU239.billet(), 6),
               new RecipesCommon.ComparableStack(ModItems.neutron_reflector, 8),
               new RecipesCommon.OreDictStack(OreDictManager.ANY_HIGHEXPLOSIVE.ingot(), 12),
               new RecipesCommon.ComparableStack(ModItems.circuit, 1, ItemCircuit.EnumCircuitType.CONTROLLER)
            )
            .setPools528("528.controller")
      );
      this.register(
         new GenericRecipe("ass.mpw10taint")
            .setup(100, 100L)
            .outputItems(new ItemStack(ModItems.mp_warhead_10_taint, 1))
            .inputItems(
               new RecipesCommon.ComparableStack(ModItems.seg_10, 1),
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.plate(), 12),
               new RecipesCommon.ComparableStack(ModBlocks.det_cord, 2),
               new RecipesCommon.ComparableStack(ModItems.powder_magic, 12),
               new RecipesCommon.OreDictStack(Fluids.WATZ.getDict(1000), 1)
            )
      );
      this.register(
         new GenericRecipe("ass.mpw10cloud")
            .setup(100, 100L)
            .outputItems(new ItemStack(ModItems.mp_warhead_10_cloud, 1))
            .inputItems(
               new RecipesCommon.ComparableStack(ModItems.seg_10, 1),
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.plate(), 12),
               new RecipesCommon.ComparableStack(ModBlocks.det_cord, 2),
               new RecipesCommon.ComparableStack(ModItems.powder_magic, 16)
            )
      );
      this.register(
         new GenericRecipe("ass.mpw15he")
            .setup(200, 100L)
            .outputItems(new ItemStack(ModItems.mp_warhead_15_he, 1))
            .inputItems(
               new RecipesCommon.ComparableStack(ModItems.seg_15, 1),
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.plate(), 12),
               new RecipesCommon.OreDictStack(OreDictManager.ANY_HIGHEXPLOSIVE.ingot(), 12),
               new RecipesCommon.ComparableStack(ModItems.circuit, 3, ItemCircuit.EnumCircuitType.BASIC)
            )
      );
      this.register(
         new GenericRecipe("ass.mpw15inc")
            .setup(200, 100L)
            .outputItems(new ItemStack(ModItems.mp_warhead_15_incendiary, 1))
            .inputItems(
               new RecipesCommon.ComparableStack(ModItems.seg_15, 1),
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.plate(), 12),
               new RecipesCommon.OreDictStack(OreDictManager.ANY_HIGHEXPLOSIVE.ingot(), 8),
               new RecipesCommon.OreDictStack(OreDictManager.P_RED.dust(), 16),
               new RecipesCommon.ComparableStack(ModItems.circuit, 3, ItemCircuit.EnumCircuitType.BASIC)
            )
      );
      this.register(
         new GenericRecipe("ass.mpw15nuke")
            .setup(400, 100L)
            .outputItems(new ItemStack(ModItems.mp_warhead_15_nuclear, 1))
            .inputItems(
               new RecipesCommon.ComparableStack(ModItems.seg_15, 1),
               new RecipesCommon.OreDictStack(OreDictManager.WEAPONSTEEL.plate(), 32),
               new RecipesCommon.OreDictStack(OreDictManager.PU239.billet(), 12),
               new RecipesCommon.ComparableStack(ModItems.neutron_reflector, 12),
               new RecipesCommon.ComparableStack(ModItems.ball_tatb, 24),
               new RecipesCommon.ComparableStack(ModItems.circuit, 3, ItemCircuit.EnumCircuitType.CONTROLLER)
            )
            .setPools528("528.controller")
      );
      this.register(
         new GenericRecipe("ass.mpw15n2")
            .setup(400, 100L)
            .outputItems(new ItemStack(ModItems.mp_warhead_15_n2, 1))
            .inputItems(
               new RecipesCommon.ComparableStack(ModItems.seg_15, 1),
               new RecipesCommon.OreDictStack(OreDictManager.WEAPONSTEEL.plate(), 32),
               new RecipesCommon.ComparableStack(ModItems.ball_tatb, 32),
               new RecipesCommon.ComparableStack(ModItems.circuit, 8, ItemCircuit.EnumCircuitType.ADVANCED)
            )
            .setPools528("528.controller")
      );
      this.register(
         new GenericRecipe("ass.mpw15bf")
            .setup(400, 100L)
            .outputItems(new ItemStack(ModItems.mp_warhead_15_balefire, 1))
            .inputItems(
               new RecipesCommon.ComparableStack(ModItems.seg_15, 1),
               new RecipesCommon.OreDictStack(OreDictManager.WEAPONSTEEL.plate(), 32),
               new RecipesCommon.ComparableStack(ModItems.neutron_reflector, 16),
               new RecipesCommon.ComparableStack(ModItems.powder_magic, 8),
               new RecipesCommon.ComparableStack(ModItems.egg_balefire_shard, 4),
               new RecipesCommon.OreDictStack(OreDictManager.ANY_HIGHEXPLOSIVE.ingot(), 16),
               new RecipesCommon.ComparableStack(ModItems.circuit, 2, ItemCircuit.EnumCircuitType.CONTROLLER)
            )
            .setPools528("528.controller")
      );
      this.register(
         new GenericRecipe("ass.50bmgsm")
            .setup(100, 100L)
            .outputItems(new ItemStack(ModItems.ammo_standard, 6, GunFactory.EnumAmmo.BMG50_SM.ordinal()))
            .inputItems(
               new RecipesCommon.ComparableStack(ModItems.casing, 1, ItemEnums.EnumCasingType.LARGE_STEEL),
               new RecipesCommon.OreDictStack(OreDictManager.ANY_SMOKELESS.dust(), 6),
               new RecipesCommon.OreDictStack(OreDictManager.STAR.ingot(), 3)
            )
            .setPools("discover.silverstorm")
      );
      this.register(
         new GenericRecipe("ass.50bmgbypass")
            .setup(100, 100L)
            .outputItems(new ItemStack(ModItems.ammo_secret, 12, GunFactory.EnumAmmoSecret.BMG50_BLACK.ordinal()))
            .inputItems(
               new RecipesCommon.ComparableStack(ModItems.casing, 2, ItemEnums.EnumCasingType.LARGE_STEEL),
               new RecipesCommon.OreDictStack(OreDictManager.ANY_SMOKELESS.dust(), 24),
               new RecipesCommon.ComparableStack(ModItems.item_secret, 1, ItemEnums.EnumSecretType.SELENIUM_STEEL),
               new RecipesCommon.ComparableStack(ModItems.black_diamond)
            )
            .setPools("secret.psalm")
      );
      this.register(
         new GenericRecipe("chem.shellchlorine")
            .setup(100, 1000L)
            .outputItems(new ItemStack(ModItems.ammo_arty, 1, 9))
            .inputItems(new RecipesCommon.ComparableStack(ModItems.ammo_arty, 1, 0), new RecipesCommon.OreDictStack(OreDictManager.ANY_PLASTIC.ingot(), 1))
            .inputFluids(new FluidStack(Fluids.CHLORINE, 4000))
      );
      this.register(
         new GenericRecipe("ass.shellphosgene")
            .setup(100, 1000L)
            .outputItems(new ItemStack(ModItems.ammo_arty, 1, 10))
            .inputItems(new RecipesCommon.ComparableStack(ModItems.ammo_arty, 1, 0), new RecipesCommon.OreDictStack(OreDictManager.ANY_PLASTIC.ingot(), 1))
            .inputFluids(new FluidStack(Fluids.PHOSGENE, 4000))
      );
      this.register(
         new GenericRecipe("ass.shellmustard")
            .setup(100, 1000L)
            .outputItems(new ItemStack(ModItems.ammo_arty, 1, 11))
            .inputItems(new RecipesCommon.ComparableStack(ModItems.ammo_arty, 1, 0), new RecipesCommon.OreDictStack(OreDictManager.ANY_PLASTIC.ingot(), 1))
            .inputFluids(new FluidStack(Fluids.MUSTARDGAS, 4000))
      );
      this.register(
         new GenericRecipe("ass.launchpadsoyuz")
            .setup(1200, 5000L)
            .outputItems(new ItemStack(ModBlocks.launchpad_soyuz, 1))
            .inputItems(
               new RecipesCommon.ComparableStack(ModBlocks.concrete_rebar, 64),
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.plateWelded(), 48),
               new RecipesCommon.OreDictStack(OreDictManager.ANY_RESISTANTALLOY.plateWelded(), 12),
               new RecipesCommon.OreDictStack(OreDictManager.ANY_HARDPLASTIC.ingot(), 24),
               new RecipesCommon.ComparableStack(ModItems.motor, 24),
               new RecipesCommon.ComparableStack(ModItems.circuit, 1, ItemCircuit.EnumCircuitType.CONTROLLER_ADVANCED)
            )
            .inputItemsEx(
               new RecipesCommon.ComparableStack(ModBlocks.concrete_rebar, 64),
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 32, ItemEnums.EnumExpensiveType.FERRO_PLATING),
               new RecipesCommon.OreDictStack(OreDictManager.ANY_HARDPLASTIC.ingot(), 64),
               new RecipesCommon.ComparableStack(ModItems.motor, 32),
               new RecipesCommon.ComparableStack(ModItems.circuit, 1, ItemCircuit.EnumCircuitType.CONTROLLER_ADVANCED)
            )
      );
      this.register(
         new GenericRecipe("ass.launchpadlambda")
            .setup(1200, 5000L)
            .outputItems(new ItemStack(ModBlocks.launchpad_lambda, 1))
            .inputItems(
               new RecipesCommon.ComparableStack(ModBlocks.concrete_rebar, 64),
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.plateWelded(), 24),
               new RecipesCommon.ComparableStack(ModItems.motor_bismuth, 4),
               new RecipesCommon.ComparableStack(ModItems.circuit, 1, ItemCircuit.EnumCircuitType.CONTROLLER_ADVANCED),
               new RecipesCommon.ComparableStack(ModItems.drive, 1, ItemDrive.EnumDriveType.DISK_FLIGHTDATA_PROCESSED)
            )
            .inputItemsEx(
               new RecipesCommon.ComparableStack(ModBlocks.concrete_rebar, 64),
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 8, ItemEnums.EnumExpensiveType.BRONZE_TUBES),
               new RecipesCommon.ComparableStack(ModItems.circuit, 3, ItemCircuit.EnumCircuitType.CONTROLLER_ADVANCED),
               new RecipesCommon.ComparableStack(ModItems.drive, 16, ItemDrive.EnumDriveType.DISK_FLIGHTDATA_PROCESSED)
            )
      );
      this.register(
         new GenericRecipe("ass.satdock")
            .setup(100, 5000L)
            .outputItems(new ItemStack(ModBlocks.sat_dock, 1))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.ANY_RESISTANTALLOY.ingot(), 2),
               new RecipesCommon.OreDictStack(OreDictManager.ANY_HARDPLASTIC.ingot(), 8),
               new RecipesCommon.ComparableStack(ModItems.circuit, 1, ItemCircuit.EnumCircuitType.CONTROLLER)
            )
      );
      this.register(
         new GenericRecipe("ass.alclad")
            .setupNamed(200, 50000L)
            .outputItems(new ItemStack(ModItems.part_generic, 1, ItemGenericPart.EnumPartType.ALCLAD.ordinal()))
            .inputItems(new RecipesCommon.OreDictStack(OreDictManager.AL.dust(), 8), new RecipesCommon.OreDictStack(OreDictManager.CU.plate(), 2))
      );
      this.register(
         new GenericRecipe("ass.titaniumconstruction")
            .setupNamed(600, 1000L)
            .outputItems(new ItemStack(ModItems.part_generic, 1, ItemGenericPart.EnumPartType.ALCLAD.ordinal()))
            .inputItems(new RecipesCommon.OreDictStack(OreDictManager.TI.plate(), 4), new RecipesCommon.OreDictStack(OreDictManager.ANY_PLASTIC.ingot(), 8))
      );
      this.register(
         new GenericRecipe("ass.soyuz")
            .setup(6000, 25000L)
            .outputItems(new ItemStack(ModItems.missile_soyuz, 1))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.TI.shell(), 32),
               new RecipesCommon.OreDictStack(OreDictManager.RUBBER.ingot(), 64),
               new RecipesCommon.ComparableStack(ModItems.rocket_fuel, 64),
               new RecipesCommon.ComparableStack(ModItems.thruster_small, 12),
               new RecipesCommon.ComparableStack(ModItems.thruster_medium, 12),
               new RecipesCommon.ComparableStack(ModItems.circuit, 4, ItemCircuit.EnumCircuitType.CONTROLLER),
               new RecipesCommon.ComparableStack(ModItems.part_generic, 32, ItemGenericPart.EnumPartType.LDE),
               new RecipesCommon.ComparableStack(ModItems.drive, 4, ItemDrive.EnumDriveType.FLASH_FLIGHTSIM)
            )
            .setPools528("528.soyuz")
      );
      this.register(
         new GenericRecipe("ass.lander")
            .setup(2400, 25000L)
            .outputItems(new ItemStack(ModItems.missile_soyuz_lander, 1))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.AL.shell(), 4),
               new RecipesCommon.OreDictStack(OreDictManager.RUBBER.ingot(), 16),
               new RecipesCommon.ComparableStack(ModItems.rocket_fuel, 16),
               new RecipesCommon.ComparableStack(ModItems.thruster_small, 3),
               new RecipesCommon.ComparableStack(ModItems.circuit, 3, ItemCircuit.EnumCircuitType.CONTROLLER_ADVANCED),
               new RecipesCommon.ComparableStack(ModItems.part_generic, 12, ItemGenericPart.EnumPartType.LDE),
               new RecipesCommon.ComparableStack(ModItems.drive, 8, ItemDrive.EnumDriveType.FLASH_FLIGHTSIM)
            )
            .setPools528("528.soyuz")
      );
      this.register(
         new GenericRecipe("ass.lambdarocket")
            .setup(1200, 50000L)
            .outputItems(new ItemStack(ModItems.missile_lambda, 1))
            .inputItems(
               new RecipesCommon.ComparableStack(ModItems.part_generic, 32, ItemGenericPart.EnumPartType.ALCLAD),
               new RecipesCommon.ComparableStack(ModItems.ingot_tungsten_carbide, 12),
               new RecipesCommon.ComparableStack(ModItems.rocket_fuel, 64),
               new RecipesCommon.ComparableStack(ModItems.circuit, 24, ItemCircuit.EnumCircuitType.BASIC),
               new RecipesCommon.ComparableStack(ModItems.drive, 1, ItemDrive.EnumDriveType.DISK_FLIGHTDATA_PROCESSED)
            )
            .setPools528("528.soyuz")
      );
      this.register(
         new GenericRecipe("ass.spacelab")
            .setup(1200, 25000L)
            .outputItems(new ItemStack(ModItems.satellite, 1, ItemSatellite.EnumSatType.SCIENCE.ordinal()))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.AL.shell(), 16),
               new RecipesCommon.ComparableStack(ModItems.photo_panel, 32),
               new RecipesCommon.ComparableStack(ModItems.circuit, 16, ItemCircuit.EnumCircuitType.BASIC),
               new RecipesCommon.ComparableStack(ModItems.circuit, 4, ItemCircuit.EnumCircuitType.ATOMIC_CLOCK),
               new RecipesCommon.ComparableStack(ModItems.part_generic, 16, ItemGenericPart.EnumPartType.LDE),
               new RecipesCommon.ComparableStack(ModItems.circuit, 1, ItemCircuit.EnumCircuitType.CONTROLLER)
            )
      );
      this.register(
         new GenericRecipe("ass.sensorrelay")
            .setup(600, 25000L)
            .outputItems(new ItemStack(ModItems.satellite, 1, ItemSatellite.EnumSatType.SCIENCE_SENSOR.ordinal()))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.AL.shell(), 1),
               new RecipesCommon.ComparableStack(ModItems.coil_gold, 4),
               new RecipesCommon.ComparableStack(ModItems.circuit, 1, ItemCircuit.EnumCircuitType.QUANTUM),
               new RecipesCommon.ComparableStack(ModItems.part_generic, 1, ItemGenericPart.EnumPartType.LDE)
            )
            .inputItemsEx(
               new RecipesCommon.ComparableStack(ModItems.item_expensive, 1, ItemEnums.EnumExpensiveType.BRONZE_TUBES),
               new RecipesCommon.ComparableStack(ModItems.circuit, 1, ItemCircuit.EnumCircuitType.QUANTUM),
               new RecipesCommon.ComparableStack(ModItems.part_generic, 1, ItemGenericPart.EnumPartType.LDE)
            )
      );
      this.register(
         new GenericRecipe("ass.0gassembler")
            .setup(600, 25000L)
            .outputItems(new ItemStack(ModItems.satellite, 1, ItemSatellite.EnumSatType.SCIENCE_ASSEMBLER.ordinal()))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.AL.shell(), 4),
               new RecipesCommon.OreDictStack(OreDictManager.ANY_BISMOIDBRONZE.plateCast(), 4),
               new RecipesCommon.OreDictStack(OreDictManager.PURG.billet(), 16),
               new RecipesCommon.ComparableStack(ModItems.motor_bismuth, 4),
               new RecipesCommon.ComparableStack(ModItems.circuit, 4, ItemCircuit.EnumCircuitType.QUANTUM),
               new RecipesCommon.ComparableStack(ModItems.part_generic, 4, ItemGenericPart.EnumPartType.LDE)
            )
      );
      this.register(
         new GenericRecipe("ass.spysat")
            .setup(1200, 25000L)
            .outputItems(new ItemStack(ModItems.satellite, 1, ItemSatellite.EnumSatType.SPY.ordinal()))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.AL.shell(), 16),
               new RecipesCommon.ComparableStack(ModItems.photo_panel, 32),
               new RecipesCommon.ComparableStack(ModItems.circuit, 16, ItemCircuit.EnumCircuitType.BASIC),
               new RecipesCommon.ComparableStack(ModItems.part_generic, 8, ItemGenericPart.EnumPartType.GLASS_POLARIZED),
               new RecipesCommon.ComparableStack(ModItems.part_generic, 16, ItemGenericPart.EnumPartType.LDE),
               new RecipesCommon.ComparableStack(ModItems.circuit, 3, ItemCircuit.EnumCircuitType.CONTROLLER)
            )
      );
      this.register(
         new GenericRecipe("ass.scansat")
            .setup(1200, 25000L)
            .outputItems(new ItemStack(ModItems.satellite, 1, ItemSatellite.EnumSatType.SCANNER.ordinal()))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.AL.shell(), 16),
               new RecipesCommon.ComparableStack(ModItems.photo_panel, 32),
               new RecipesCommon.OreDictStack(OreDictManager.GOLD.wireDense(), 32),
               new RecipesCommon.ComparableStack(ModItems.circuit, 16, ItemCircuit.EnumCircuitType.BISMOID),
               new RecipesCommon.ComparableStack(ModItems.part_generic, 16, ItemGenericPart.EnumPartType.LDE),
               new RecipesCommon.ComparableStack(ModItems.circuit, 3, ItemCircuit.EnumCircuitType.CONTROLLER)
            )
      );
      this.register(
         new GenericRecipe("ass.radarsat")
            .setup(1200, 25000L)
            .outputItems(new ItemStack(ModItems.satellite, 1, ItemSatellite.EnumSatType.RADAR.ordinal()))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.GOLD.plateCast(), 16),
               new RecipesCommon.ComparableStack(ModItems.photo_panel, 32),
               new RecipesCommon.ComparableStack(ModItems.magnetron, 32),
               new RecipesCommon.ComparableStack(ModItems.circuit, 16, ItemCircuit.EnumCircuitType.BISMOID),
               new RecipesCommon.ComparableStack(ModItems.part_generic, 4, ItemGenericPart.EnumPartType.LDE),
               new RecipesCommon.ComparableStack(ModItems.circuit, 3, ItemCircuit.EnumCircuitType.CONTROLLER)
            )
      );
      this.register(
         new GenericRecipe("ass.astrominer")
            .setup(1200, 25000L)
            .outputItems(new ItemStack(ModItems.satellite, 1, ItemSatellite.EnumSatType.MINER_ASTRO.ordinal()))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.BIGMT.plateCast(), 16),
               new RecipesCommon.ComparableStack(ModItems.photo_panel, 8),
               new RecipesCommon.ComparableStack(ModItems.thruster_medium, 1),
               new RecipesCommon.ComparableStack(ModItems.motor_bismuth, 4),
               new RecipesCommon.ComparableStack(ModItems.part_generic, 16, ItemGenericPart.EnumPartType.LDE),
               new RecipesCommon.ComparableStack(ModItems.circuit, 2, ItemCircuit.EnumCircuitType.CONTROLLER_ADVANCED)
            )
      );
      this.register(
         new GenericRecipe("ass.lunarminer")
            .setup(1200, 25000L)
            .outputItems(new ItemStack(ModItems.satellite, 1, ItemSatellite.EnumSatType.MINER_LUNAR.ordinal()))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.BIGMT.plateCast(), 16),
               new RecipesCommon.ComparableStack(ModItems.photo_panel, 8),
               new RecipesCommon.ComparableStack(ModItems.thruster_medium, 1),
               new RecipesCommon.ComparableStack(ModItems.motor_bismuth, 4),
               new RecipesCommon.ComparableStack(ModItems.part_generic, 16, ItemGenericPart.EnumPartType.LDE),
               new RecipesCommon.ComparableStack(ModItems.circuit, 2, ItemCircuit.EnumCircuitType.CONTROLLER_ADVANCED)
            )
      );
      this.register(
         new GenericRecipe("ass.orbitallaser")
            .setup(1200, 25000L)
            .outputItems(new ItemStack(ModItems.satellite, 1, ItemSatellite.EnumSatType.PRECISION_LASER.ordinal()))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.WEAPONSTEEL.shell(), 16),
               new RecipesCommon.ComparableStack(ModItems.photo_panel, 32),
               new RecipesCommon.ComparableStack(ModItems.battery_pack, 1, ItemBatteryPack.EnumBatteryPack.CAPACITOR_TANTALUM),
               new RecipesCommon.ComparableStack(ModItems.crystal_redstone, 16),
               new RecipesCommon.ComparableStack(ModItems.part_generic, 16, ItemGenericPart.EnumPartType.LDE),
               new RecipesCommon.ComparableStack(ModItems.circuit, 3, ItemCircuit.EnumCircuitType.CONTROLLER_ADVANCED)
            )
      );
      this.register(
         new GenericRecipe("ass.deathray")
            .setup(1200, 25000L)
            .outputItems(new ItemStack(ModItems.satellite, 1, ItemSatellite.EnumSatType.DEATH_RAY.ordinal()))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.WEAPONSTEEL.shell(), 32),
               new RecipesCommon.OreDictStack(OreDictManager.PURG.billet(), 32),
               new RecipesCommon.ComparableStack(ModItems.battery_pack, 1, ItemBatteryPack.EnumBatteryPack.CAPACITOR_BISMUTH),
               new RecipesCommon.OreDictStack(OreDictManager.EMERALD.gem(), 32),
               new RecipesCommon.ComparableStack(ModItems.part_generic, 16, ItemGenericPart.EnumPartType.LDE),
               new RecipesCommon.ComparableStack(ModItems.circuit, 5, ItemCircuit.EnumCircuitType.CONTROLLER_ADVANCED)
            )
      );
      this.register(
         new GenericRecipe("ass.xenrelay")
            .setup(1200, 25000L)
            .outputItems(new ItemStack(ModItems.satellite, 1, ItemSatellite.EnumSatType.XENIUM_RESONATOR.ordinal()))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.GOLD.plateCast(), 16),
               new RecipesCommon.ComparableStack(ModItems.photo_panel, 32),
               new RecipesCommon.ComparableStack(ModItems.crystal_xen, 1),
               new RecipesCommon.ComparableStack(ModItems.circuit, 24, ItemCircuit.EnumCircuitType.BISMOID),
               new RecipesCommon.ComparableStack(ModItems.part_generic, 4, ItemGenericPart.EnumPartType.LDE),
               new RecipesCommon.ComparableStack(ModItems.circuit, 1, ItemCircuit.EnumCircuitType.CONTROLLER_ADVANCED)
            )
      );
      this.register(
         new GenericRecipe("ass.relaysat")
            .setup(1200, 25000L)
            .outputItems(new ItemStack(ModItems.satellite, 1, ItemSatellite.EnumSatType.RELAY.ordinal()))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.AL.shell(), 16),
               new RecipesCommon.ComparableStack(ModItems.photo_panel, 16),
               new RecipesCommon.ComparableStack(ModItems.circuit, 24, ItemCircuit.EnumCircuitType.BASIC),
               new RecipesCommon.ComparableStack(ModItems.part_generic, 16, ItemGenericPart.EnumPartType.LDE),
               new RecipesCommon.ComparableStack(ModItems.circuit, 1, ItemCircuit.EnumCircuitType.CONTROLLER)
            )
      );
      this.register(
         new GenericRecipe("ass.detectorsat")
            .setup(1200, 25000L)
            .outputItems(new ItemStack(ModItems.satellite, 1, ItemSatellite.EnumSatType.DETECTOR.ordinal()))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.GOLD.plateCast(), 16),
               new RecipesCommon.ComparableStack(ModItems.photo_panel, 64),
               new RecipesCommon.OreDictStack(OreDictManager.BSCCO.wireDense(), 16),
               new RecipesCommon.ComparableStack(ModItems.circuit, 24, ItemCircuit.EnumCircuitType.BISMOID),
               new RecipesCommon.ComparableStack(ModItems.part_generic, 16, ItemGenericPart.EnumPartType.LDE),
               new RecipesCommon.ComparableStack(ModItems.circuit, 1, ItemCircuit.EnumCircuitType.CONTROLLER_ADVANCED)
            )
      );
      this.register(
         new GenericRecipe("ass.rayscansat")
            .setup(1200, 25000L)
            .outputItems(new ItemStack(ModItems.satellite, 1, ItemSatellite.EnumSatType.RAY_SCAN.ordinal()))
            .inputItems(
               new RecipesCommon.OreDictStack(OreDictManager.BIGMT.shell(), 16),
               new RecipesCommon.ComparableStack(ModItems.photo_panel, 32),
               new RecipesCommon.OreDictStack(OreDictManager.SBD.wireDense(), 16),
               new RecipesCommon.ComparableStack(ModItems.circuit, 16, ItemCircuit.EnumCircuitType.QUANTUM),
               new RecipesCommon.ComparableStack(ModItems.part_generic, 16, ItemGenericPart.EnumPartType.LDE),
               new RecipesCommon.ComparableStack(ModItems.circuit, 3, ItemCircuit.EnumCircuitType.CONTROLLER_ADVANCED)
            )
      );
      this.register(
         new GenericRecipe("ass.satlink")
            .setup(100, 1000L)
            .outputItems(new ItemStack(ModBlocks.machine_satlink))
            .inputItems(
               new RecipesCommon.ComparableStack(ModBlocks.steel_scaffold, 16),
               new RecipesCommon.OreDictStack(OreDictManager.AL.plate(), 16),
               new RecipesCommon.ComparableStack(ModItems.magnetron, 3),
               new RecipesCommon.ComparableStack(ModItems.circuit, 1, ItemCircuit.EnumCircuitType.CONTROLLER)
            )
      );
      this.register(
         new GenericRecipe("ass.nitra")
            .setupNamed(200, 500L)
            .inputItems(new RecipesCommon.ComparableStack(ModItems.nitra))
            .setIconToFirstIngredient()
            .outputItems(
               new GenericRecipes.ChanceOutputMulti(
                  new GenericRecipes.ChanceOutput(new ItemStack(ModItems.casing, 1, ItemEnums.EnumCasingType.SHOTSHELL.ordinal()), 20),
                  new GenericRecipes.ChanceOutput(new ItemStack(ModItems.casing, 1, ItemEnums.EnumCasingType.BUCKSHOT.ordinal()), 10),
                  new GenericRecipes.ChanceOutput(new ItemStack(ModItems.casing, 2, ItemEnums.EnumCasingType.SMALL.ordinal()), 20),
                  new GenericRecipes.ChanceOutput(new ItemStack(ModItems.casing, 1, ItemEnums.EnumCasingType.LARGE.ordinal()), 10),
                  new GenericRecipes.ChanceOutput(new ItemStack(Items.gunpowder), 30),
                  new GenericRecipes.ChanceOutput(new ItemStack(ModItems.cordite), 20),
                  new GenericRecipes.ChanceOutput(new ItemStack(ModItems.ballistite), 20),
                  new GenericRecipes.ChanceOutput(new ItemStack(ModItems.grenade_shell, 1, ItemGrenadeShell.EnumGrenadeShell.FRAG.ordinal()), 5),
                  new GenericRecipes.ChanceOutput(new ItemStack(ModItems.grenade_shell, 1, ItemGrenadeShell.EnumGrenadeShell.STICK.ordinal()), 5),
                  new GenericRecipes.ChanceOutput(new ItemStack(ModItems.grenade_fuze, 1, ItemGrenadeFuze.EnumGrenadeFuze.S3.ordinal()), 10)
               )
            )
      );
      this.register(
         new GenericRecipe("ass.emptypackage")
            .setup(40, 100L)
            .outputItems(new ItemStack(ModItems.fluid_pack_empty, 1))
            .inputItems(new RecipesCommon.OreDictStack(OreDictManager.TI.plate(), 4), new RecipesCommon.OreDictStack(OreDictManager.ANY_PLASTIC.ingot(), 2))
      );
      FluidType[] order = Fluids.getInNiceOrder();

      for (int i = 1; i < order.length; i++) {
         FluidType type = order[i];
         if (!type.hasNoContainer()) {
            this.register(
               new GenericRecipe("ass.package" + type.getUnlocalizedName())
                  .setup(40, 100L)
                  .outputItems(new ItemStack(ModItems.fluid_pack_full, 1, type.getID()))
                  .inputItems(new RecipesCommon.ComparableStack(ModItems.fluid_pack_empty))
                  .inputFluids(new FluidStack(type, 32000))
            );
            this.register(
               new GenericRecipe("ass.unpackage" + type.getUnlocalizedName())
                  .setup(40, 100L)
                  .setIcon(ItemFluidIcon.make(type, 32000))
                  .outputItems(new ItemStack(ModItems.fluid_pack_empty))
                  .inputItems(new RecipesCommon.ComparableStack(ModItems.fluid_pack_full, 1, type.getID()))
                  .outputFluids(new FluidStack(type, 32000))
            );
         }
      }

      if (GeneralConfig.enableMekanismChanges && Loader.isModLoaded("Mekanism")) {
         Block mb = (Block)Block.blockRegistry.getObject("Mekanism:MachineBlock");
         if (mb != null) {
            this.register(
               new GenericRecipe("ass.digimemer")
                  .setup(1200, 100L)
                  .outputItems(new ItemStack(mb, 1, 4))
                  .inputItems(
                     new RecipesCommon.OreDictStack(OreDictManager.BIGMT.plateCast(), 16),
                     new RecipesCommon.OreDictStack(OreDictManager.CU.plateWelded(), 12),
                     new RecipesCommon.OreDictStack("alloyUltimate", 32),
                     new RecipesCommon.ComparableStack(ModItems.circuit, 16, ItemCircuit.EnumCircuitType.BISMOID),
                     new RecipesCommon.ComparableStack(ModItems.circuit, 32, ItemCircuit.EnumCircuitType.CAPACITOR_BOARD),
                     new RecipesCommon.ComparableStack(ModItems.wire_dense, 32, Mats.MAT_GOLD.id),
                     new RecipesCommon.ComparableStack(ModItems.motor_bismuth, 3)
                  )
            );
         }
      }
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

         if (recipe.outputFluid != null) {
            for (FluidStack stack : recipe.outputFluid) {
               output.add(ItemFluidIcon.make(stack));
            }
         }

         recipes.put(input.toArray(), output.toArray());
      }

      return recipes;
   }
}

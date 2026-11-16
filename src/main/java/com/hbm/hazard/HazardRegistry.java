package com.hbm.hazard;

import com.hbm.blocks.ModBlocks;
import com.hbm.config.GeneralConfig;
import com.hbm.hazard.modifier.HazardModifierFuelRadiation;
import com.hbm.hazard.modifier.HazardModifierRBMKHot;
import com.hbm.hazard.modifier.HazardModifierRBMKRadiation;
import com.hbm.hazard.modifier.HazardModifierRTGRadiation;
import com.hbm.hazard.transformer.HazardTransformerRadiationContainer;
import com.hbm.hazard.transformer.HazardTransformerRadiationME;
import com.hbm.hazard.transformer.HazardTransformerRadiationNBT;
import com.hbm.hazard.type.HazardTypeAsbestos;
import com.hbm.hazard.type.HazardTypeBase;
import com.hbm.hazard.type.HazardTypeBlinding;
import com.hbm.hazard.type.HazardTypeCoal;
import com.hbm.hazard.type.HazardTypeDigamma;
import com.hbm.hazard.type.HazardTypeExplosive;
import com.hbm.hazard.type.HazardTypeHot;
import com.hbm.hazard.type.HazardTypeHydroactive;
import com.hbm.hazard.type.HazardTypeRadiation;
import com.hbm.inventory.OreDictManager;
import com.hbm.inventory.material.MaterialShapes;
import com.hbm.items.ModItems;
import com.hbm.items.machine.ItemBreedingRod;
import com.hbm.items.machine.ItemPWRFuel;
import com.hbm.items.machine.ItemPileRodMK2;
import com.hbm.items.machine.ItemRTGPelletDepleted;
import com.hbm.items.machine.ItemWatzPellet;
import com.hbm.items.machine.ItemZirnoxRod;
import com.hbm.items.special.ItemHolotapeImage;
import com.hbm.util.Compat;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

public class HazardRegistry {
   public static final float gen_S = 10000.0F;
   public static final float gen_H = 2000.0F;
   public static final float gen_10D = 100.0F;
   public static final float gen_100D = 80.0F;
   public static final float gen_1Y = 50.0F;
   public static final float gen_10Y = 30.0F;
   public static final float gen_100Y = 10.0F;
   public static final float gen_1K = 7.5F;
   public static final float gen_10K = 6.25F;
   public static final float gen_100K = 5.0F;
   public static final float gen_1M = 2.5F;
   public static final float gen_10M = 1.5F;
   public static final float gen_100M = 1.0F;
   public static final float gen_1B = 0.5F;
   public static final float gen_10B = 0.1F;
   public static final float co60 = 30.0F;
   public static final float sr90 = 15.0F;
   public static final float tc99 = 2.75F;
   public static final float i131 = 150.0F;
   public static final float xe135 = 1250.0F;
   public static final float cs137 = 20.0F;
   public static final float au198 = 500.0F;
   public static final float pb209 = 10000.0F;
   public static final float at209 = 7500.0F;
   public static final float po210 = 75.0F;
   public static final float ra226 = 7.5F;
   public static final float ac227 = 30.0F;
   public static final float th232 = 0.1F;
   public static final float thf = 1.75F;
   public static final float u = 0.35F;
   public static final float u233 = 5.0F;
   public static final float u235 = 1.0F;
   public static final float u238 = 0.25F;
   public static final float uf = 0.5F;
   public static final float uzh = 0.125F;
   public static final float np237 = 2.5F;
   public static final float npf = 1.5F;
   public static final float pu = 7.5F;
   public static final float purg = 6.25F;
   public static final float pu238 = 10.0F;
   public static final float pu239 = 5.0F;
   public static final float pu240 = 7.5F;
   public static final float pu241 = 25.0F;
   public static final float puf = 4.25F;
   public static final float am241 = 8.5F;
   public static final float am242 = 9.5F;
   public static final float amrg = 9.0F;
   public static final float amf = 4.75F;
   public static final float mox = 2.5F;
   public static final float sa326 = 15.0F;
   public static final float sa327 = 17.5F;
   public static final float saf = 5.85F;
   public static final float sas3 = 5.0F;
   public static final float gh336 = 5.0F;
   public static final float mud = 1.0F;
   public static final float radsource_mult = 3.0F;
   public static final float pobe = 225.0F;
   public static final float rabe = 22.5F;
   public static final float pube = 30.0F;
   public static final float zfb_bi = 0.35F;
   public static final float zfb_pu241 = 12.5F;
   public static final float zfb_am_mix = 4.5F;
   public static final float bf = 300000.0F;
   public static final float bfb = 500000.0F;
   public static final float sr = 1.5F;
   public static final float sb = 1.5F;
   public static final float trx = 25.0F;
   public static final float trn = 0.1F;
   public static final float wst = 15.0F;
   public static final float wstv = 7.5F;
   public static final float yc = 0.35F;
   public static final float fo = 10.0F;
   public static final float nugget = 0.1F;
   public static final float ingot = 1.0F;
   public static final float gem = 1.0F;
   public static final float plate = 1.0F;
   public static final float plateCast = 3.0F;
   public static final float powder_mult = 3.0F;
   public static final float powder = 3.0F;
   public static final float powder_tiny = 0.3F;
   public static final float ore = 1.0F;
   public static final float block = 10.0F;
   public static final float crystal = 10.0F;
   public static final float billet = 0.5F;
   public static final float rtg = 1.5F;
   public static final float rod = 0.5F;
   public static final float rod_dual = 1.0F;
   public static final float rod_quad = 2.0F;
   public static final float rod_rbmk = 4.0F;
   public static final HazardTypeBase RADIATION = new HazardTypeRadiation();
   public static final HazardTypeBase DIGAMMA = new HazardTypeDigamma();
   public static final HazardTypeBase HOT = new HazardTypeHot();
   public static final HazardTypeBase BLINDING = new HazardTypeBlinding();
   public static final HazardTypeBase ASBESTOS = new HazardTypeAsbestos();
   public static final HazardTypeBase COAL = new HazardTypeCoal();
   public static final HazardTypeBase HYDROACTIVE = new HazardTypeHydroactive();
   public static final HazardTypeBase EXPLOSIVE = new HazardTypeExplosive();

   public static void registerItems() {
      HazardSystem.register(Items.gunpowder, makeData(EXPLOSIVE, 1.0F));
      HazardSystem.register(Blocks.tnt, makeData(EXPLOSIVE, 4.0F));
      HazardSystem.register(Items.pumpkin_pie, makeData(EXPLOSIVE, 1.0F));
      HazardSystem.register(ModItems.ball_dynamite, makeData(EXPLOSIVE, 2.0F));
      HazardSystem.register(ModItems.stick_dynamite, makeData(EXPLOSIVE, 1.0F));
      HazardSystem.register(ModItems.stick_tnt, makeData(EXPLOSIVE, 1.5F));
      HazardSystem.register(ModItems.stick_semtex, makeData(EXPLOSIVE, 2.5F));
      HazardSystem.register(ModItems.stick_c4, makeData(EXPLOSIVE, 2.5F));
      HazardSystem.register(ModItems.cordite, makeData(EXPLOSIVE, 2.0F));
      HazardSystem.register(ModItems.ballistite, makeData(EXPLOSIVE, 1.0F));
      HazardSystem.register("dustCoal", makeData(COAL, 3.0F));
      HazardSystem.register("dustTinyCoal", makeData(COAL, 0.3F));
      HazardSystem.register("dustLignite", makeData(COAL, 3.0F));
      HazardSystem.register("dustTinyLignite", makeData(COAL, 0.3F));
      HazardSystem.register(ModItems.insert_polonium, makeData(RADIATION, 100.0F));
      HazardSystem.register(ModItems.demon_core_open, makeData(RADIATION, 5.0F));
      HazardSystem.register(ModItems.demon_core_closed, makeData(RADIATION, 100000.0F));
      HazardSystem.register(ModBlocks.lamp_demon, makeData(RADIATION, 100000.0F));
      HazardSystem.register(ModItems.cell_tritium, makeData(RADIATION, 0.001F));
      HazardSystem.register(ModItems.cell_sas3, makeData().addEntry(RADIATION, 5.0F).addEntry(BLINDING, 60.0F));
      HazardSystem.register(ModItems.cell_balefire, makeData(RADIATION, 50.0F));
      HazardSystem.register(ModItems.powder_balefire, makeData(RADIATION, 500.0F));
      HazardSystem.register(ModItems.egg_balefire_shard, makeData(RADIATION, 30000.0F));
      HazardSystem.register(ModItems.egg_balefire, makeData(RADIATION, 300000.0F));
      HazardSystem.register(ModItems.solid_fuel_bf, makeData(RADIATION, 1000.0F));
      HazardSystem.register(ModItems.solid_fuel_presto_bf, makeData(RADIATION, 2000.0F));
      HazardSystem.register(ModItems.solid_fuel_presto_triplet_bf, makeData(RADIATION, 6000.0F));
      HazardSystem.register(ModItems.nuclear_waste_long, makeData(RADIATION, 5.0F));
      HazardSystem.register(ModItems.nuclear_waste_long_tiny, makeData(RADIATION, 0.5F));
      HazardSystem.register(ModItems.nuclear_waste_short, makeData().addEntry(RADIATION, 30.0F).addEntry(HOT, 5.0F));
      HazardSystem.register(ModItems.nuclear_waste_short_tiny, makeData().addEntry(RADIATION, 3.0F).addEntry(HOT, 5.0F));
      HazardSystem.register(ModItems.nuclear_waste_long_depleted, makeData(RADIATION, 0.5F));
      HazardSystem.register(ModItems.nuclear_waste_long_depleted_tiny, makeData(RADIATION, 0.05F));
      HazardSystem.register(ModItems.nuclear_waste_short_depleted, makeData(RADIATION, 3.0F));
      HazardSystem.register(ModItems.nuclear_waste_short_depleted_tiny, makeData(RADIATION, 0.3F));
      HazardSystem.register(ModItems.scrap_nuclear, makeData(RADIATION, 1.0F));
      HazardSystem.register(ModItems.trinitite, makeData(RADIATION, 0.1F));
      HazardSystem.register(ModBlocks.block_trinitite, makeData(RADIATION, 1.0F));
      HazardSystem.register(ModItems.nuclear_waste, makeData(RADIATION, 15.0F));
      HazardSystem.register(ModBlocks.yellow_barrel, makeData(RADIATION, 150.0F));
      HazardSystem.register(ModItems.billet_nuclear_waste, makeData(RADIATION, 7.5F));
      HazardSystem.register(ModItems.nuclear_waste_tiny, makeData(RADIATION, 1.5F));
      HazardSystem.register(ModItems.nuclear_waste_vitrified, makeData(RADIATION, 7.5F));
      HazardSystem.register(ModItems.nuclear_waste_vitrified_tiny, makeData(RADIATION, 0.75F));
      HazardSystem.register(ModBlocks.block_waste, makeData(RADIATION, 150.0F));
      HazardSystem.register(ModBlocks.block_waste_painted, makeData(RADIATION, 150.0F));
      HazardSystem.register(ModBlocks.block_waste_vitrified, makeData(RADIATION, 75.0F));
      HazardSystem.register(ModBlocks.ancient_scrap, makeData(RADIATION, 150.0F));
      HazardSystem.register(ModBlocks.block_corium, makeData(RADIATION, 150.0F));
      HazardSystem.register(ModBlocks.block_corium_cobble, makeData(RADIATION, 150.0F));
      HazardSystem.register(new ItemStack(ModBlocks.sellafield, 1, 0), makeData(RADIATION, 0.5F));
      HazardSystem.register(new ItemStack(ModBlocks.sellafield, 1, 1), makeData(RADIATION, 1.0F));
      HazardSystem.register(new ItemStack(ModBlocks.sellafield, 1, 2), makeData(RADIATION, 2.5F));
      HazardSystem.register(new ItemStack(ModBlocks.sellafield, 1, 3), makeData(RADIATION, 4.0F));
      HazardSystem.register(new ItemStack(ModBlocks.sellafield, 1, 4), makeData(RADIATION, 5.0F));
      HazardSystem.register(new ItemStack(ModBlocks.sellafield, 1, 5), makeData(RADIATION, 10.0F));
      HazardSystem.register(new ItemStack(ModBlocks.ore_sellafield_radgem), makeData(RADIATION, 25.0F));
      HazardSystem.register(new ItemStack(ModItems.gem_rad), makeData(RADIATION, 25.0F));
      registerOtherFuel(ModItems.rod_zirnox, ItemZirnoxRod.EnumZirnoxType.NATURAL_URANIUM_FUEL.ordinal(), 0.35F, 172.5F, false);
      registerOtherFuel(ModItems.rod_zirnox, ItemZirnoxRod.EnumZirnoxType.URANIUM_FUEL.ordinal(), 0.5F, 150.0F, false);
      registerOtherFuel(ModItems.rod_zirnox, ItemZirnoxRod.EnumZirnoxType.TH232.ordinal(), 0.1F, 1.75F, false);
      registerOtherFuel(ModItems.rod_zirnox, ItemZirnoxRod.EnumZirnoxType.THORIUM_FUEL.ordinal(), 1.75F, 112.5F, false);
      registerOtherFuel(ModItems.rod_zirnox, ItemZirnoxRod.EnumZirnoxType.MOX_FUEL.ordinal(), 2.5F, 150.0F, false);
      registerOtherFuel(ModItems.rod_zirnox, ItemZirnoxRod.EnumZirnoxType.PLUTONIUM_FUEL.ordinal(), 4.25F, 187.5F, false);
      registerOtherFuel(ModItems.rod_zirnox, ItemZirnoxRod.EnumZirnoxType.U233_FUEL.ordinal(), 5.0F, 150.0F, false);
      registerOtherFuel(ModItems.rod_zirnox, ItemZirnoxRod.EnumZirnoxType.U235_FUEL.ordinal(), 1.0F, 165.0F, false);
      registerOtherFuel(ModItems.rod_zirnox, ItemZirnoxRod.EnumZirnoxType.LES_FUEL.ordinal(), 5.85F, 225.0F, false);
      registerOtherFuel(ModItems.rod_zirnox, ItemZirnoxRod.EnumZirnoxType.LITHIUM.ordinal(), 0.0F, 0.001F, false);
      registerOtherFuel(ModItems.rod_zirnox, ItemZirnoxRod.EnumZirnoxType.ZFB_MOX.ordinal(), 2.5F, 75.0F, false);
      HazardSystem.register(ModItems.rod_zirnox_natural_uranium_fuel_depleted, makeData(RADIATION, 172.5F));
      HazardSystem.register(ModItems.rod_zirnox_uranium_fuel_depleted, makeData(RADIATION, 150.0F));
      HazardSystem.register(ModItems.rod_zirnox_thorium_fuel_depleted, makeData(RADIATION, 112.5F));
      HazardSystem.register(ModItems.rod_zirnox_mox_fuel_depleted, makeData(RADIATION, 150.0F));
      HazardSystem.register(ModItems.rod_zirnox_plutonium_fuel_depleted, makeData(RADIATION, 187.5F));
      HazardSystem.register(ModItems.rod_zirnox_u233_fuel_depleted, makeData(RADIATION, 150.0F));
      HazardSystem.register(ModItems.rod_zirnox_u235_fuel_depleted, makeData(RADIATION, 165.0F));
      HazardSystem.register(ModItems.rod_zirnox_les_fuel_depleted, makeData().addEntry(RADIATION, 225.0F).addEntry(BLINDING, 20.0F));
      HazardSystem.register(ModItems.rod_zirnox_tritium, makeData(RADIATION, 0.001F));
      HazardSystem.register(ModItems.rod_zirnox_zfb_mox_depleted, makeData(RADIATION, 75.0F));
      registerOtherWaste(ModItems.waste_natural_uranium, 86.25F);
      registerOtherWaste(ModItems.waste_uranium, 75.0F);
      registerOtherWaste(ModItems.waste_thorium, 56.25F);
      registerOtherWaste(ModItems.waste_mox, 75.0F);
      registerOtherWaste(ModItems.waste_plutonium, 93.75F);
      registerOtherWaste(ModItems.waste_u233, 75.0F);
      registerOtherWaste(ModItems.waste_u235, 82.5F);
      registerOtherWaste(ModItems.waste_schrabidium, 112.5F);
      registerOtherWaste(ModItems.waste_zfb_mox, 37.5F);
      registerOtherFuel(ModItems.plate_fuel_u233, 5.0F, 195.0F, false);
      registerOtherFuel(ModItems.plate_fuel_u235, 1.0F, 150.0F, false);
      registerOtherFuel(ModItems.plate_fuel_mox, 2.5F, 240.0F, false);
      registerOtherFuel(ModItems.plate_fuel_pu239, 5.0F, 202.5F, false);
      registerOtherFuel(ModItems.plate_fuel_sa326, 15.0F, 150.0F, true);
      registerOtherFuel(ModItems.plate_fuel_ra226be, 11.25F, 67.5F, false);
      registerOtherFuel(ModItems.plate_fuel_pu238be, 15.0F, 3.0F, false);
      registerOtherWaste(ModItems.waste_plate_u233, 195.0F);
      registerOtherWaste(ModItems.waste_plate_u235, 150.0F);
      registerOtherWaste(ModItems.waste_plate_mox, 240.0F);
      registerOtherWaste(ModItems.waste_plate_pu239, 202.5F);
      registerOtherWaste(ModItems.waste_plate_sa326, 150.0F);
      registerRadSourceWaste(ModItems.waste_plate_ra226be, 67.5F);
      registerRadSourceWaste(ModItems.waste_plate_pu238be, 3.0F);
      HazardSystem.register(ModItems.debris_graphite, makeData().addEntry(RADIATION, 70.0F).addEntry(HOT, 5.0F));
      HazardSystem.register(ModItems.debris_metal, makeData(RADIATION, 5.0F));
      HazardSystem.register(ModItems.debris_fuel, makeData().addEntry(RADIATION, 500.0F).addEntry(HOT, 5.0F));
      HazardSystem.register(ModItems.debris_concrete, makeData(RADIATION, 30.0F));
      HazardSystem.register(ModItems.debris_exchanger, makeData(RADIATION, 25.0F));
      HazardSystem.register(ModItems.debris_shrapnel, makeData(RADIATION, 2.5F));
      HazardSystem.register(ModItems.debris_element, makeData(RADIATION, 100.0F));
      HazardSystem.register(ModItems.nugget_uranium_fuel, makeData(RADIATION, 0.05F));
      HazardSystem.register(ModItems.billet_uranium_fuel, makeData(RADIATION, 0.25F));
      HazardSystem.register(ModItems.ingot_uranium_fuel, makeData(RADIATION, 0.5F));
      HazardSystem.register(ModBlocks.block_uranium_fuel, makeData(RADIATION, 5.0F));
      HazardSystem.register(ModItems.billet_uzh, makeData(RADIATION, 0.0625F));
      HazardSystem.register(ModItems.nugget_plutonium_fuel, makeData(RADIATION, 0.425F));
      HazardSystem.register(ModItems.billet_plutonium_fuel, makeData(RADIATION, 2.125F));
      HazardSystem.register(ModItems.ingot_plutonium_fuel, makeData(RADIATION, 4.25F));
      HazardSystem.register(ModBlocks.block_plutonium_fuel, makeData(RADIATION, 42.5F));
      HazardSystem.register(ModItems.nugget_thorium_fuel, makeData(RADIATION, 0.175F));
      HazardSystem.register(ModItems.billet_thorium_fuel, makeData(RADIATION, 0.875F));
      HazardSystem.register(ModItems.ingot_thorium_fuel, makeData(RADIATION, 1.75F));
      HazardSystem.register(ModBlocks.block_thorium_fuel, makeData(RADIATION, 17.5F));
      HazardSystem.register(ModItems.nugget_neptunium_fuel, makeData(RADIATION, 0.15F));
      HazardSystem.register(ModItems.billet_neptunium_fuel, makeData(RADIATION, 0.75F));
      HazardSystem.register(ModItems.ingot_neptunium_fuel, makeData(RADIATION, 1.5F));
      HazardSystem.register(ModItems.nugget_mox_fuel, makeData(RADIATION, 0.25F));
      HazardSystem.register(ModItems.billet_mox_fuel, makeData(RADIATION, 1.25F));
      HazardSystem.register(ModItems.ingot_mox_fuel, makeData(RADIATION, 2.5F));
      HazardSystem.register(ModBlocks.block_mox_fuel, makeData(RADIATION, 25.0F));
      HazardSystem.register(ModItems.nugget_americium_fuel, makeData(RADIATION, 0.475F));
      HazardSystem.register(ModItems.billet_americium_fuel, makeData(RADIATION, 2.375F));
      HazardSystem.register(ModItems.ingot_americium_fuel, makeData(RADIATION, 4.75F));
      HazardSystem.register(ModItems.nugget_schrabidium_fuel, makeData().addEntry(RADIATION, 0.585F).addEntry(BLINDING, 0.5F));
      HazardSystem.register(ModItems.billet_schrabidium_fuel, makeData().addEntry(RADIATION, 2.925F).addEntry(BLINDING, 2.5F));
      HazardSystem.register(ModItems.ingot_schrabidium_fuel, makeData().addEntry(RADIATION, 5.85F).addEntry(BLINDING, 5.0F));
      HazardSystem.register(ModBlocks.block_schrabidium_fuel, makeData().addEntry(RADIATION, 58.5F).addEntry(BLINDING, 50.0F));
      HazardSystem.register(ModItems.nugget_hes, makeData(RADIATION, 0.585F));
      HazardSystem.register(ModItems.billet_hes, makeData(RADIATION, 2.925F));
      HazardSystem.register(ModItems.ingot_hes, makeData(RADIATION, 5.85F));
      HazardSystem.register(ModItems.nugget_les, makeData(RADIATION, 0.585F));
      HazardSystem.register(ModItems.billet_les, makeData(RADIATION, 2.925F));
      HazardSystem.register(ModItems.ingot_les, makeData(RADIATION, 5.85F));
      HazardSystem.register(ModItems.billet_balefire_gold, makeData(RADIATION, 250.0F));
      HazardSystem.register(ModItems.billet_flashlead, makeData().addEntry(RADIATION, 6250.0F).addEntry(HOT, 7.0F));
      HazardSystem.register(ModItems.billet_po210be, makeData(RADIATION, 112.5F));
      HazardSystem.register(ModItems.billet_ra226be, makeData(RADIATION, 11.25F));
      HazardSystem.register(ModItems.billet_pu238be, makeData(RADIATION, 15.0F));
      registerRTGPellet(ModItems.pellet_rtg, 15.0F, 0.0F, 3.0F);
      registerRTGPellet(ModItems.pellet_rtg_radium, 11.25F, 0.0F);
      registerRTGPellet(ModItems.pellet_rtg_weak, 5.25F, 0.0F);
      registerRTGPellet(ModItems.pellet_rtg_strontium, 22.5F, 0.0F);
      registerRTGPellet(ModItems.pellet_rtg_cobalt, 45.0F, 0.0F);
      registerRTGPellet(ModItems.pellet_rtg_actinium, 45.0F, 0.0F);
      registerRTGPellet(ModItems.pellet_rtg_polonium, 112.5F, 0.0F, 3.0F);
      registerRTGPellet(ModItems.pellet_rtg_lead, 15000.0F, 0.0F, 7.0F, 50.0F);
      registerRTGPellet(ModItems.pellet_rtg_gold, 750.0F, 0.0F, 5.0F);
      registerRTGPellet(ModItems.pellet_rtg_americium, 12.75F, 0.0F);
      HazardSystem.register(
         new ItemStack(ModItems.pellet_rtg_depleted, 1, ItemRTGPelletDepleted.DepletedRTGMaterial.NEPTUNIUM.ordinal()), makeData(RADIATION, 3.75F)
      );
      HazardSystem.register(new ItemStack(ModItems.pile_rod, 1, ItemPileRodMK2.EnumPileRod.RA226BE.ordinal()), makeData(RADIATION, 33.75F));
      HazardSystem.register(new ItemStack(ModItems.pile_rod, 1, ItemPileRodMK2.EnumPileRod.PO210BE.ordinal()), makeData(RADIATION, 337.5F));
      HazardSystem.register(new ItemStack(ModItems.pile_rod, 1, ItemPileRodMK2.EnumPileRod.NU.ordinal()), makeData(RADIATION, 0.525F));
      HazardSystem.register(new ItemStack(ModItems.pile_rod, 1, ItemPileRodMK2.EnumPileRod.PU239.ordinal()), makeData(RADIATION, 7.5F));
      HazardSystem.register(new ItemStack(ModItems.pile_rod, 1, ItemPileRodMK2.EnumPileRod.RGP.ordinal()), makeData(RADIATION, 9.375F));
      HazardSystem.register(new ItemStack(ModItems.pile_rod, 1, ItemPileRodMK2.EnumPileRod.WASTE.ordinal()), makeData(RADIATION, 22.5F));
      HazardSystem.register(new ItemStack(ModItems.pile_rod, 1, ItemPileRodMK2.EnumPileRod.THORIUM.ordinal()), makeData(RADIATION, 0.15F));
      HazardSystem.register(new ItemStack(ModItems.pile_rod, 1, ItemPileRodMK2.EnumPileRod.THORIUM_FUEL.ordinal()), makeData(RADIATION, 2.625F));
      HazardSystem.register(ModItems.pile_rod_uranium, makeData(RADIATION, 0.525F));
      HazardSystem.register(ModItems.pile_rod_pu239, makeData(RADIATION, !GeneralConfig.enable528 ? 5.8F : 13.125F));
      HazardSystem.register(ModItems.pile_rod_plutonium, makeData(RADIATION, !GeneralConfig.enable528 ? 6.425F : 13.75F));
      HazardSystem.register(ModItems.pile_rod_source, makeData(RADIATION, 33.75F));
      registerBreedingRodRadiation(ItemBreedingRod.BreedingRodType.TRITIUM, 0.001F);
      registerBreedingRodRadiation(ItemBreedingRod.BreedingRodType.CO60, 30.0F);
      registerBreedingRodRadiation(ItemBreedingRod.BreedingRodType.RA226, 7.5F);
      registerBreedingRodRadiation(ItemBreedingRod.BreedingRodType.AC227, 30.0F);
      registerBreedingRodRadiation(ItemBreedingRod.BreedingRodType.TH232, 0.1F);
      registerBreedingRodRadiation(ItemBreedingRod.BreedingRodType.THF, 1.75F);
      registerBreedingRodRadiation(ItemBreedingRod.BreedingRodType.U235, 1.0F);
      registerBreedingRodRadiation(ItemBreedingRod.BreedingRodType.NP237, 2.5F);
      registerBreedingRodRadiation(ItemBreedingRod.BreedingRodType.U238, 0.25F);
      registerBreedingRodRadiation(ItemBreedingRod.BreedingRodType.PU238, 10.0F);
      registerBreedingRodRadiation(ItemBreedingRod.BreedingRodType.PU239, 5.0F);
      registerBreedingRodRadiation(ItemBreedingRod.BreedingRodType.RGP, 6.25F);
      registerBreedingRodRadiation(ItemBreedingRod.BreedingRodType.WASTE, 15.0F);
      registerBreedingRodRadiation(ItemBreedingRod.BreedingRodType.URANIUM, 0.35F);
      registerRBMKRod(ModItems.rbmk_fuel_ueu, 1.4F, 1200.0F);
      registerRBMKRod(ModItems.rbmk_fuel_meu, 2.0F, 1290.0F);
      registerRBMKRod(ModItems.rbmk_fuel_heu233, 20.0F, 1860.0F);
      registerRBMKRod(ModItems.rbmk_fuel_heu235, 4.0F, 1800.0F);
      registerRBMKRod(ModItems.rbmk_fuel_uzh, 0.5F, 1200.0F);
      registerRBMKRod(ModItems.rbmk_fuel_thmeu, 7.0F, 1050.0F);
      registerRBMKRod(ModItems.rbmk_fuel_lep, 17.0F, 1500.0F);
      registerRBMKRod(ModItems.rbmk_fuel_mep, 25.0F, 1800.0F);
      registerRBMKRod(ModItems.rbmk_fuel_hep239, 20.0F, 1950.0F);
      registerRBMKRod(ModItems.rbmk_fuel_hep241, 100.0F, 2100.0F);
      registerRBMKRod(ModItems.rbmk_fuel_lea, 19.0F, 1560.0F);
      registerRBMKRod(ModItems.rbmk_fuel_mea, 36.0F, 1830.0F);
      registerRBMKRod(ModItems.rbmk_fuel_hea241, 34.0F, 2010.0F);
      registerRBMKRod(ModItems.rbmk_fuel_hea242, 38.0F, 2040.0F);
      registerRBMKRod(ModItems.rbmk_fuel_men, 6.0F, 1350.0F);
      registerRBMKRod(ModItems.rbmk_fuel_hen, 10.0F, 1800.0F);
      registerRBMKRod(ModItems.rbmk_fuel_mox, 10.0F, 1530.0F);
      registerRBMKRod(ModItems.rbmk_fuel_les, 23.4F, 1470.0F);
      registerRBMKRod(ModItems.rbmk_fuel_mes, 23.4F, 1800.0F);
      registerRBMKRod(ModItems.rbmk_fuel_hes, 23.4F, 3000.0F);
      registerRBMKRod(ModItems.rbmk_fuel_leaus, 0.0F, 2250.0F);
      registerRBMKRod(ModItems.rbmk_fuel_heaus, 0.0F, 1950.0F);
      registerRBMKRod(ModItems.rbmk_fuel_po210be, 900.0F, 90.0F, true);
      registerRBMKRod(ModItems.rbmk_fuel_ra226be, 90.0F, 36.0F, true);
      registerRBMKRod(ModItems.rbmk_fuel_pu238be, 120.0F, 150.0F);
      registerRBMKRod(ModItems.rbmk_fuel_balefire_gold, 2000.0F, 600000.0F, true);
      registerRBMKRod(ModItems.rbmk_fuel_flashlead, 50000.0F, 200.0F, true);
      registerRBMKRod(ModItems.rbmk_fuel_balefire, 1200000.0F, 1.2E8F, true);
      registerRBMKRod(ModItems.rbmk_fuel_zfb_bismuth, 10.0F, 300.0F);
      registerRBMKRod(ModItems.rbmk_fuel_zfb_pu241, 2.0F, 450.0F);
      registerRBMKRod(ModItems.rbmk_fuel_zfb_am_mix, 10.0F, 600.0F);
      registerRBMK(ModItems.rbmk_fuel_drx, 1200000.0F, 1.2E8F, true, true, 0.0F, 0.33333334F);
      registerRBMKPellet(ModItems.rbmk_pellet_ueu, 0.175F, 150.0F);
      registerRBMKPellet(ModItems.rbmk_pellet_meu, 0.25F, 161.25F);
      registerRBMKPellet(ModItems.rbmk_pellet_heu233, 2.5F, 232.5F);
      registerRBMKPellet(ModItems.rbmk_pellet_heu235, 0.5F, 225.0F);
      registerRBMKPellet(ModItems.rbmk_pellet_uzh, 0.0625F, 150.0F);
      registerRBMKPellet(ModItems.rbmk_pellet_thmeu, 0.875F, 131.25F);
      registerRBMKPellet(ModItems.rbmk_pellet_lep, 2.125F, 187.5F);
      registerRBMKPellet(ModItems.rbmk_pellet_mep, 3.125F, 225.0F);
      registerRBMKPellet(ModItems.rbmk_pellet_hep239, 2.5F, 243.75F);
      registerRBMKPellet(ModItems.rbmk_pellet_hep241, 12.5F, 262.5F);
      registerRBMKPellet(ModItems.rbmk_pellet_lea, 2.375F, 195.0F);
      registerRBMKPellet(ModItems.rbmk_pellet_mea, 4.5F, 228.75F);
      registerRBMKPellet(ModItems.rbmk_pellet_hea241, 4.25F, 251.25F);
      registerRBMKPellet(ModItems.rbmk_pellet_hea242, 4.75F, 255.0F);
      registerRBMKPellet(ModItems.rbmk_pellet_men, 0.75F, 168.75F);
      registerRBMKPellet(ModItems.rbmk_pellet_hen, 1.25F, 225.0F);
      registerRBMKPellet(ModItems.rbmk_pellet_mox, 1.25F, 191.25F);
      registerRBMKPellet(ModItems.rbmk_pellet_les, 2.925F, 183.75F);
      registerRBMKPellet(ModItems.rbmk_pellet_mes, 2.925F, 225.0F);
      registerRBMKPellet(ModItems.rbmk_pellet_hes, 2.925F, 375.0F);
      registerRBMKPellet(ModItems.rbmk_pellet_leaus, 0.0F, 281.25F);
      registerRBMKPellet(ModItems.rbmk_pellet_heaus, 0.0F, 243.75F);
      registerRBMKPellet(ModItems.rbmk_pellet_po210be, 112.5F, 11.25F, true);
      registerRBMKPellet(ModItems.rbmk_pellet_ra226be, 11.25F, 4.5F, true);
      registerRBMKPellet(ModItems.rbmk_pellet_pu238be, 15.0F, 22.5F);
      registerRBMKPellet(ModItems.rbmk_pellet_balefire_gold, 250.0F, 75000.0F, true);
      registerRBMKPellet(ModItems.rbmk_pellet_flashlead, 6250.0F, 50.0F, true);
      registerRBMKPellet(ModItems.rbmk_pellet_balefire, 150000.0F, 1.5E7F, true);
      registerRBMKPellet(ModItems.rbmk_pellet_zfb_bismuth, 1.25F, 37.5F);
      registerRBMKPellet(ModItems.rbmk_pellet_zfb_pu241, 0.25F, 56.25F);
      registerRBMKPellet(ModItems.rbmk_pellet_zfb_am_mix, 1.25F, 75.0F);
      registerRBMKPellet(ModItems.rbmk_pellet_drx, 150000.0F, 1.5E7F, true, 0.0F, 0.041666668F);
      HazardSystem.register(OreDictManager.DictFrame.fromOne(ModItems.watz_pellet, ItemWatzPellet.EnumWatzType.SCHRABIDIUM), makeData(RADIATION, 60.0F));
      HazardSystem.register(OreDictManager.DictFrame.fromOne(ModItems.watz_pellet, ItemWatzPellet.EnumWatzType.HES), makeData(RADIATION, 23.4F));
      HazardSystem.register(OreDictManager.DictFrame.fromOne(ModItems.watz_pellet, ItemWatzPellet.EnumWatzType.MES), makeData(RADIATION, 23.4F));
      HazardSystem.register(OreDictManager.DictFrame.fromOne(ModItems.watz_pellet, ItemWatzPellet.EnumWatzType.LES), makeData(RADIATION, 23.4F));
      HazardSystem.register(OreDictManager.DictFrame.fromOne(ModItems.watz_pellet, ItemWatzPellet.EnumWatzType.HEN), makeData(RADIATION, 10.0F));
      HazardSystem.register(OreDictManager.DictFrame.fromOne(ModItems.watz_pellet, ItemWatzPellet.EnumWatzType.MEU), makeData(RADIATION, 2.0F));
      HazardSystem.register(OreDictManager.DictFrame.fromOne(ModItems.watz_pellet, ItemWatzPellet.EnumWatzType.MEP), makeData(RADIATION, 25.0F));
      HazardSystem.register(OreDictManager.DictFrame.fromOne(ModItems.watz_pellet, ItemWatzPellet.EnumWatzType.DU), makeData(RADIATION, 1.0F));
      HazardSystem.register(OreDictManager.DictFrame.fromOne(ModItems.watz_pellet, ItemWatzPellet.EnumWatzType.NQD), makeData(RADIATION, 4.0F));
      HazardSystem.register(OreDictManager.DictFrame.fromOne(ModItems.watz_pellet, ItemWatzPellet.EnumWatzType.NQR), makeData(RADIATION, 20.0F));
      registerPWRFuel(ItemPWRFuel.EnumPWRFuel.MEU, 0.5F);
      registerPWRFuel(ItemPWRFuel.EnumPWRFuel.HEU233, 5.0F);
      registerPWRFuel(ItemPWRFuel.EnumPWRFuel.HEU235, 1.0F);
      registerPWRFuel(ItemPWRFuel.EnumPWRFuel.MEN, 1.5F);
      registerPWRFuel(ItemPWRFuel.EnumPWRFuel.HEN237, 2.5F);
      registerPWRFuel(ItemPWRFuel.EnumPWRFuel.MOX, 2.5F);
      registerPWRFuel(ItemPWRFuel.EnumPWRFuel.MEP, 6.25F);
      registerPWRFuel(ItemPWRFuel.EnumPWRFuel.HEP239, 5.0F);
      registerPWRFuel(ItemPWRFuel.EnumPWRFuel.HEP241, 25.0F);
      registerPWRFuel(ItemPWRFuel.EnumPWRFuel.MEA, 9.0F);
      registerPWRFuel(ItemPWRFuel.EnumPWRFuel.HEA242, 9.5F);
      registerPWRFuel(ItemPWRFuel.EnumPWRFuel.HES326, 15.0F);
      registerPWRFuel(ItemPWRFuel.EnumPWRFuel.HES327, 17.5F);
      registerPWRFuel(ItemPWRFuel.EnumPWRFuel.BFB_AM_MIX, 4.5F);
      registerPWRFuel(ItemPWRFuel.EnumPWRFuel.BFB_PU241, 12.5F);
      HazardSystem.register(ModItems.powder_yellowcake, makeData(RADIATION, 1.05F));
      HazardSystem.register(ModBlocks.block_yellowcake, makeData(RADIATION, 10.5F));
      HazardSystem.register(ModItems.fallout, makeData(RADIATION, 30.0F));
      HazardSystem.register(ModBlocks.fallout, makeData(RADIATION, 60.0F));
      HazardSystem.register(ModBlocks.block_fallout, makeData(RADIATION, 10.5F));
      HazardSystem.register(ModItems.powder_caesium, makeData().addEntry(HYDROACTIVE, 1.0F).addEntry(HOT, 3.0F));
      HazardSystem.register(ModBlocks.brick_asbestos, makeData(ASBESTOS, 1.0F));
      HazardSystem.register(ModBlocks.tile_lab_broken, makeData(ASBESTOS, 1.0F));
      HazardSystem.register(ModItems.powder_coltan_ore, makeData(ASBESTOS, 3.0F));
      HazardSystem.register(ModItems.crystal_uranium, makeData(RADIATION, 3.5F));
      HazardSystem.register(ModItems.crystal_thorium, makeData(RADIATION, 1.0F));
      HazardSystem.register(ModItems.crystal_plutonium, makeData(RADIATION, 75.0F));
      HazardSystem.register(ModItems.crystal_schraranium, makeData(RADIATION, 15.0F));
      HazardSystem.register(ModItems.crystal_schrabidium, makeData(RADIATION, 150.0F));
      HazardSystem.register(ModItems.crystal_phosphorus, makeData(HOT, 20.0F));
      HazardSystem.register(ModItems.crystal_lithium, makeData(HYDROACTIVE, 10.0F));
      HazardSystem.register(ModItems.crystal_trixite, makeData(RADIATION, 250.0F));
      HazardSystem.register(ModItems.boy_propellant, makeData(EXPLOSIVE, 2.0F));
      HazardSystem.register(ModItems.gadget_core, makeData(RADIATION, 5.0F));
      HazardSystem.register(ModItems.boy_target, makeData(RADIATION, 2.0F));
      HazardSystem.register(ModItems.boy_bullet, makeData(RADIATION, 1.0F));
      HazardSystem.register(ModItems.man_core, makeData(RADIATION, 5.0F));
      HazardSystem.register(ModItems.mike_core, makeData(RADIATION, 0.25F));
      HazardSystem.register(ModItems.tsar_core, makeData(RADIATION, 7.5F));
      HazardSystem.register(ModItems.fleija_propellant, makeData().addEntry(RADIATION, 15.0F).addEntry(EXPLOSIVE, 8.0F).addEntry(BLINDING, 50.0F));
      HazardSystem.register(ModItems.fleija_core, makeData(RADIATION, 10.0F));
      HazardSystem.register(ModItems.solinium_propellant, makeData(EXPLOSIVE, 10.0F));
      HazardSystem.register(ModItems.solinium_core, makeData().addEntry(RADIATION, 14.0F).addEntry(BLINDING, 45.0F));
      HazardSystem.register(ModBlocks.nuke_fstbmb, makeData(DIGAMMA, 0.01F));
      HazardSystem.register(OreDictManager.DictFrame.fromOne(ModItems.holotape_image, ItemHolotapeImage.EnumHoloImage.HOLO_RESTORED), makeData(DIGAMMA, 1.0F));
      HazardSystem.register(ModItems.holotape_damaged, makeData(DIGAMMA, 1000.0F));

      for (String ore : OreDictManager.TH232.all(MaterialShapes.ORE)) {
         HazardSystem.blacklist(ore);
      }

      for (String ore : OreDictManager.U.all(MaterialShapes.ORE)) {
         HazardSystem.blacklist(ore);
      }

      Item recWaste = Compat.tryLoadItem("ReactorCraft", "reactorcraft_item_waste");
      if (recWaste != null) {
         for (Compat.ReikaIsotope i : Compat.ReikaIsotope.values()) {
            if (i.getRad() > 0.0F) {
               HazardSystem.register(new ItemStack(recWaste, 1, i.ordinal()), makeData(RADIATION, i.getRad()));
            }
         }
      }

      if (Compat.isModLoaded("gregtech")) {
         Object[][] data = new Object[][]{{"Naquadah", 0.35F}, {"Naquadah-Enriched", 1.0F}, {"Naquadria", 5.0F}};

         for (MaterialShapes shape : MaterialShapes.allShapes) {
            if (!shape.noAutogen) {
               for (String prefix : shape.prefixes) {
                  for (Object[] o : data) {
                     HazardSystem.register(
                        prefix + o[0], new HazardData().setMutex(1).addEntry(new HazardEntry(RADIATION, (Float)o[1] * shape.q(1) / MaterialShapes.INGOT.q(1)))
                     );
                  }
               }
            }
         }
      }
   }

   public static void registerTrafos() {
      HazardSystem.trafos.add(new HazardTransformerRadiationNBT());
      if (!GeneralConfig.enableLBSM || !GeneralConfig.enableLBSMSafeCrates) {
         HazardSystem.trafos.add(new HazardTransformerRadiationContainer());
      }

      if (!GeneralConfig.enableLBSM || !GeneralConfig.enableLBSMSafeMEDrives) {
         HazardSystem.trafos.add(new HazardTransformerRadiationME());
      }
   }

   private static HazardData makeData() {
      return new HazardData();
   }

   private static HazardData makeData(HazardTypeBase hazard) {
      return new HazardData().addEntry(hazard);
   }

   private static HazardData makeData(HazardTypeBase hazard, float level) {
      return new HazardData().addEntry(hazard, level);
   }

   private static HazardData makeData(HazardTypeBase hazard, float level, boolean override) {
      return new HazardData().addEntry(hazard, level, override);
   }

   private static void registerPWRFuel(ItemPWRFuel.EnumPWRFuel fuel, float baseRad) {
      HazardSystem.register(OreDictManager.DictFrame.fromOne(ModItems.pwr_fuel, fuel), makeData(RADIATION, baseRad));
      HazardSystem.register(OreDictManager.DictFrame.fromOne(ModItems.pwr_fuel_hot, fuel), makeData(RADIATION, baseRad * 10.0F).addEntry(HOT, 5.0F));
      HazardSystem.register(OreDictManager.DictFrame.fromOne(ModItems.pwr_fuel_depleted, fuel), makeData(RADIATION, baseRad * 10.0F));
   }

   private static void registerRBMKPellet(Item pellet, float base, float dep) {
      registerRBMKPellet(pellet, base, dep, false, 0.0F, 0.0F);
   }

   private static void registerRBMKPellet(Item pellet, float base, float dep, boolean linear) {
      registerRBMKPellet(pellet, base, dep, linear, 0.0F, 0.0F);
   }

   private static void registerRBMKPellet(Item pellet, float base, float dep, boolean linear, float blinding, float digamma) {
      HazardData data = new HazardData();
      data.addEntry(new HazardEntry(RADIATION, base).addMod(new HazardModifierRBMKRadiation(dep, linear)));
      if (blinding > 0.0F) {
         data.addEntry(new HazardEntry(BLINDING, blinding));
      }

      if (digamma > 0.0F) {
         data.addEntry(new HazardEntry(DIGAMMA, digamma));
      }

      HazardSystem.register(pellet, data);
   }

   private static void registerRBMKRod(Item rod, float base, float dep) {
      registerRBMK(rod, base, dep, true, false, 0.0F, 0.0F);
   }

   private static void registerRBMKRod(Item rod, float base, float dep, float blinding) {
      registerRBMK(rod, base, dep, true, false, blinding, 0.0F);
   }

   private static void registerRBMKRod(Item rod, float base, float dep, boolean linear) {
      registerRBMK(rod, base, dep, true, linear, 0.0F, 0.0F);
   }

   private static void registerRBMK(Item rod, float base, float dep, boolean hot, boolean linear, float blinding, float digamma) {
      HazardData data = new HazardData();
      data.addEntry(new HazardEntry(RADIATION, base).addMod(new HazardModifierRBMKRadiation(dep, linear)));
      if (hot) {
         data.addEntry(new HazardEntry(HOT, 0.0F).addMod(new HazardModifierRBMKHot()));
      }

      if (blinding > 0.0F) {
         data.addEntry(new HazardEntry(BLINDING, blinding));
      }

      if (digamma > 0.0F) {
         data.addEntry(new HazardEntry(DIGAMMA, digamma));
      }

      HazardSystem.register(rod, data);
   }

   private static void registerBreedingRodRadiation(ItemBreedingRod.BreedingRodType type, float base) {
      HazardSystem.register(new ItemStack(ModItems.rod, 1, type.ordinal()), makeData(RADIATION, base));
      HazardSystem.register(new ItemStack(ModItems.rod_dual, 1, type.ordinal()), makeData(RADIATION, base * 1.0F));
      HazardSystem.register(new ItemStack(ModItems.rod_quad, 1, type.ordinal()), makeData(RADIATION, base * 2.0F));
   }

   private static void registerOtherFuel(Item fuel, float base, float target, boolean blinding) {
      HazardData data = new HazardData();
      data.addEntry(new HazardEntry(RADIATION, base).addMod(new HazardModifierFuelRadiation(target)));
      if (blinding) {
         data.addEntry(BLINDING, 20.0F);
      }

      HazardSystem.register(fuel, data);
   }

   private static void registerOtherFuel(Item fuel, int meta, float base, float target, boolean blinding) {
      HazardData data = new HazardData();
      data.addEntry(new HazardEntry(RADIATION, base).addMod(new HazardModifierFuelRadiation(target)));
      if (blinding) {
         data.addEntry(BLINDING, 20.0F);
      }

      HazardSystem.register(new ItemStack(fuel, 1, meta), data);
   }

   private static void registerRTGPellet(Item pellet, float base, float target) {
      registerRTGPellet(pellet, base, target, 0.0F, 0.0F);
   }

   private static void registerRTGPellet(Item pellet, float base, float target, float hot) {
      registerRTGPellet(pellet, base, target, hot, 0.0F);
   }

   private static void registerRTGPellet(Item pellet, float base, float target, float hot, float blinding) {
      HazardData data = new HazardData();
      data.addEntry(new HazardEntry(RADIATION, base).addMod(new HazardModifierRTGRadiation(target)));
      if (hot > 0.0F) {
         data.addEntry(new HazardEntry(HOT, hot));
      }

      if (blinding > 0.0F) {
         data.addEntry(new HazardEntry(BLINDING, blinding));
      }

      HazardSystem.register(pellet, data);
   }

   private static void registerOtherWaste(Item waste, float base) {
      HazardSystem.register(new ItemStack(waste, 1, 0), makeData(RADIATION, base * 0.075F));
      HazardData data = new HazardData();
      data.addEntry(new HazardEntry(RADIATION, base));
      data.addEntry(new HazardEntry(HOT, 5.0F));
      HazardSystem.register(new ItemStack(waste, 1, 1), data);
   }

   private static void registerRadSourceWaste(Item waste, float base) {
      HazardSystem.register(new ItemStack(waste, 1, 0), makeData(RADIATION, base));
      HazardData data = new HazardData();
      data.addEntry(new HazardEntry(RADIATION, base));
      data.addEntry(new HazardEntry(HOT, 5.0F));
      HazardSystem.register(new ItemStack(waste, 1, 1), data);
   }
}

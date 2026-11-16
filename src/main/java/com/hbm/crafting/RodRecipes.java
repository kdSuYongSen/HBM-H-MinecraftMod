package com.hbm.crafting;

import com.hbm.inventory.OreDictManager;
import com.hbm.items.ModItems;
import com.hbm.items.machine.ItemBreedingRod;
import com.hbm.items.machine.ItemPWRFuel;
import com.hbm.items.machine.ItemWatzPellet;
import com.hbm.items.machine.ItemZirnoxRod;
import com.hbm.main.CraftingManager;
import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;
import net.minecraftforge.oredict.ShapedOreRecipe;

public class RodRecipes {
   public static void register() {
      GameRegistry.addRecipe(
         new ShapedOreRecipe(
            new ItemStack(ModItems.rod_zirnox_empty, 4), new Object[]{"Z Z", "ZBZ", "Z Z", 'Z', OreDictManager.ZR.nugget(), 'B', OreDictManager.BE.ingot()}
         )
      );
      addZIRNOXRod(OreDictManager.U, ItemZirnoxRod.EnumZirnoxType.NATURAL_URANIUM_FUEL);
      addZIRNOXRod(ModItems.billet_uranium_fuel, ItemZirnoxRod.EnumZirnoxType.URANIUM_FUEL);
      addZIRNOXRod(OreDictManager.TH232, ItemZirnoxRod.EnumZirnoxType.TH232);
      addZIRNOXRod(ModItems.billet_thorium_fuel, ItemZirnoxRod.EnumZirnoxType.THORIUM_FUEL);
      addZIRNOXRod(ModItems.billet_mox_fuel, ItemZirnoxRod.EnumZirnoxType.MOX_FUEL);
      addZIRNOXRod(ModItems.billet_plutonium_fuel, ItemZirnoxRod.EnumZirnoxType.PLUTONIUM_FUEL);
      addZIRNOXRod(OreDictManager.U233, ItemZirnoxRod.EnumZirnoxType.U233_FUEL);
      addZIRNOXRod(OreDictManager.U235, ItemZirnoxRod.EnumZirnoxType.U235_FUEL);
      addZIRNOXRod(ModItems.billet_les, ItemZirnoxRod.EnumZirnoxType.LES_FUEL);
      CraftingManager.addShapelessAuto(
         new ItemStack(ModItems.rod_zirnox, 1, ItemZirnoxRod.EnumZirnoxType.LITHIUM.ordinal()),
         ModItems.rod_zirnox_empty,
         OreDictManager.LI.ingot(),
         OreDictManager.LI.ingot()
      );
      CraftingManager.addShapelessAuto(
         new ItemStack(ModItems.rod_zirnox, 1, ItemZirnoxRod.EnumZirnoxType.ZFB_MOX.ordinal()),
         ModItems.rod_zirnox_empty,
         ModItems.billet_mox_fuel,
         OreDictManager.ZR.billet()
      );
      CraftingManager.addShapelessAuto(new ItemStack(ModItems.waste_natural_uranium, 2, 1), ModItems.rod_zirnox_natural_uranium_fuel_depleted);
      CraftingManager.addShapelessAuto(new ItemStack(ModItems.waste_uranium, 2, 1), ModItems.rod_zirnox_uranium_fuel_depleted);
      CraftingManager.addShapelessAuto(new ItemStack(ModItems.waste_thorium, 2, 1), ModItems.rod_zirnox_thorium_fuel_depleted);
      CraftingManager.addShapelessAuto(new ItemStack(ModItems.waste_mox, 2, 1), ModItems.rod_zirnox_mox_fuel_depleted);
      CraftingManager.addShapelessAuto(new ItemStack(ModItems.waste_plutonium, 2, 1), ModItems.rod_zirnox_plutonium_fuel_depleted);
      CraftingManager.addShapelessAuto(new ItemStack(ModItems.waste_u233, 2, 1), ModItems.rod_zirnox_u233_fuel_depleted);
      CraftingManager.addShapelessAuto(new ItemStack(ModItems.waste_u235, 2, 1), ModItems.rod_zirnox_u235_fuel_depleted);
      CraftingManager.addShapelessAuto(new ItemStack(ModItems.waste_schrabidium, 2, 1), ModItems.rod_zirnox_les_fuel_depleted);
      CraftingManager.addShapelessAuto(new ItemStack(ModItems.waste_zfb_mox, 2, 1), ModItems.rod_zirnox_zfb_mox_depleted);
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.rod_empty, 16), "SSS", "L L", "SSS", 'S', OreDictManager.STEEL.plate(), 'L', OreDictManager.PB.plate()
      );
      CraftingManager.addShapelessAuto(new ItemStack(ModItems.rod_empty, 2), ModItems.rod_dual_empty);
      CraftingManager.addShapelessAuto(new ItemStack(ModItems.rod_dual_empty, 1), ModItems.rod_empty, ModItems.rod_empty);
      CraftingManager.addShapelessAuto(new ItemStack(ModItems.rod_empty, 4), ModItems.rod_quad_empty);
      CraftingManager.addShapelessAuto(
         new ItemStack(ModItems.rod_quad_empty, 1), ModItems.rod_empty, ModItems.rod_empty, ModItems.rod_empty, ModItems.rod_empty
      );
      CraftingManager.addShapelessAuto(new ItemStack(ModItems.rod_quad_empty, 1), ModItems.rod_dual_empty, ModItems.rod_dual_empty);
      CraftingManager.addShapelessAuto(
         new ItemStack(ModItems.rod, 1, ItemBreedingRod.BreedingRodType.LITHIUM.ordinal()), ModItems.rod_empty, OreDictManager.LI.ingot()
      );
      CraftingManager.addShapelessAuto(new ItemStack(ModItems.lithium, 1), new ItemStack(ModItems.rod, 1, ItemBreedingRod.BreedingRodType.LITHIUM.ordinal()));
      CraftingManager.addShapelessAuto(
         new ItemStack(ModItems.rod_dual, 1, ItemBreedingRod.BreedingRodType.LITHIUM.ordinal()),
         ModItems.rod_dual_empty,
         OreDictManager.LI.ingot(),
         OreDictManager.LI.ingot()
      );
      CraftingManager.addShapelessAuto(
         new ItemStack(ModItems.lithium, 2), new ItemStack(ModItems.rod_dual, 1, ItemBreedingRod.BreedingRodType.LITHIUM.ordinal())
      );
      CraftingManager.addShapelessAuto(
         new ItemStack(ModItems.rod_quad, 1, ItemBreedingRod.BreedingRodType.LITHIUM.ordinal()),
         ModItems.rod_quad_empty,
         OreDictManager.LI.ingot(),
         OreDictManager.LI.ingot(),
         OreDictManager.LI.ingot(),
         OreDictManager.LI.ingot()
      );
      CraftingManager.addShapelessAuto(
         new ItemStack(ModItems.lithium, 4), new ItemStack(ModItems.rod_quad, 1, ItemBreedingRod.BreedingRodType.LITHIUM.ordinal())
      );
      CraftingManager.addShapelessAuto(
         new ItemStack(ModItems.cell_tritium, 1), new ItemStack(ModItems.rod, 1, ItemBreedingRod.BreedingRodType.TRITIUM.ordinal()), ModItems.cell_empty
      );
      CraftingManager.addShapelessAuto(
         new ItemStack(ModItems.cell_tritium, 2),
         new ItemStack(ModItems.rod_dual, 1, ItemBreedingRod.BreedingRodType.TRITIUM.ordinal()),
         ModItems.cell_empty,
         ModItems.cell_empty
      );
      CraftingManager.addShapelessAuto(
         new ItemStack(ModItems.cell_tritium, 4),
         new ItemStack(ModItems.rod_quad, 1, ItemBreedingRod.BreedingRodType.TRITIUM.ordinal()),
         ModItems.cell_empty,
         ModItems.cell_empty,
         ModItems.cell_empty,
         ModItems.cell_empty
      );
      addBreedingRod(OreDictManager.CO, ModItems.billet_cobalt, ItemBreedingRod.BreedingRodType.CO);
      addBreedingRod(OreDictManager.CO60, ModItems.billet_co60, ItemBreedingRod.BreedingRodType.CO60);
      addBreedingRod(OreDictManager.RA226, ModItems.billet_ra226, ItemBreedingRod.BreedingRodType.RA226);
      addBreedingRod(OreDictManager.AC227, ModItems.billet_actinium, ItemBreedingRod.BreedingRodType.AC227);
      addBreedingRod(OreDictManager.TH232, ModItems.billet_th232, ItemBreedingRod.BreedingRodType.TH232);
      addBreedingRod(ModItems.billet_thorium_fuel, ItemBreedingRod.BreedingRodType.THF);
      addBreedingRod(OreDictManager.U235, ModItems.billet_u235, ItemBreedingRod.BreedingRodType.U235);
      addBreedingRod(OreDictManager.NP237, ModItems.billet_neptunium, ItemBreedingRod.BreedingRodType.NP237);
      addBreedingRod(OreDictManager.U238, ModItems.billet_u238, ItemBreedingRod.BreedingRodType.U238);
      addBreedingRod(OreDictManager.PU238, ModItems.billet_pu238, ItemBreedingRod.BreedingRodType.PU238);
      addBreedingRod(OreDictManager.PU239, ModItems.billet_pu239, ItemBreedingRod.BreedingRodType.PU239);
      addBreedingRod(ModItems.billet_pu_mix, ItemBreedingRod.BreedingRodType.RGP);
      addBreedingRod(ModItems.billet_nuclear_waste, ItemBreedingRod.BreedingRodType.WASTE);
      CraftingManager.addShapelessAuto(
         new ItemStack(ModItems.rod, 1, ItemBreedingRod.BreedingRodType.LEAD.ordinal()),
         ModItems.rod_empty,
         OreDictManager.PB.nugget(),
         OreDictManager.PB.nugget(),
         OreDictManager.PB.nugget(),
         OreDictManager.PB.nugget(),
         OreDictManager.PB.nugget(),
         OreDictManager.PB.nugget()
      );
      CraftingManager.addShapelessAuto(new ItemStack(ModItems.nugget_lead, 6), new ItemStack(ModItems.rod, 1, ItemBreedingRod.BreedingRodType.LEAD.ordinal()));
      CraftingManager.addShapelessAuto(
         new ItemStack(ModItems.rod_dual, 1, ItemBreedingRod.BreedingRodType.LEAD.ordinal()),
         ModItems.rod_dual_empty,
         OreDictManager.PB.ingot(),
         OreDictManager.PB.nugget(),
         OreDictManager.PB.nugget(),
         OreDictManager.PB.nugget()
      );
      CraftingManager.addShapelessAuto(
         new ItemStack(ModItems.nugget_lead, 12), new ItemStack(ModItems.rod_dual, 1, ItemBreedingRod.BreedingRodType.LEAD.ordinal())
      );
      CraftingManager.addShapelessAuto(
         new ItemStack(ModItems.rod_quad, 1, ItemBreedingRod.BreedingRodType.LEAD.ordinal()),
         ModItems.rod_quad_empty,
         OreDictManager.PB.ingot(),
         OreDictManager.PB.ingot(),
         OreDictManager.PB.nugget(),
         OreDictManager.PB.nugget(),
         OreDictManager.PB.nugget(),
         OreDictManager.PB.nugget(),
         OreDictManager.PB.nugget(),
         OreDictManager.PB.nugget()
      );
      CraftingManager.addShapelessAuto(
         new ItemStack(ModItems.nugget_lead, 24), new ItemStack(ModItems.rod_quad, 1, ItemBreedingRod.BreedingRodType.LEAD.ordinal())
      );
      addBreedingRod(OreDictManager.U, ModItems.billet_uranium, ItemBreedingRod.BreedingRodType.URANIUM);
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.rbmk_fuel_empty, 1), "ZRZ", "Z Z", "ZRZ", 'Z', OreDictManager.ZR.ingot(), 'R', ModItems.rod_quad_empty
      );
      addRBMKRod(OreDictManager.U, ModItems.rbmk_fuel_ueu);
      addRBMKRod(ModItems.billet_uranium_fuel, ModItems.rbmk_fuel_meu);
      addRBMKRod(OreDictManager.U233, ModItems.rbmk_fuel_heu233);
      addRBMKRod(OreDictManager.U235, ModItems.rbmk_fuel_heu235);
      addRBMKRod(ModItems.billet_uzh, ModItems.rbmk_fuel_uzh);
      addRBMKRod(ModItems.billet_thorium_fuel, ModItems.rbmk_fuel_thmeu);
      addRBMKRod(ModItems.billet_mox_fuel, ModItems.rbmk_fuel_mox);
      addRBMKRod(ModItems.billet_plutonium_fuel, ModItems.rbmk_fuel_lep);
      addRBMKRod(OreDictManager.PURG, ModItems.rbmk_fuel_mep);
      addRBMKRod(OreDictManager.PU239, ModItems.rbmk_fuel_hep239);
      addRBMKRod(OreDictManager.PU241, ModItems.rbmk_fuel_hep241);
      addRBMKRod(ModItems.billet_americium_fuel, ModItems.rbmk_fuel_lea);
      addRBMKRod(OreDictManager.AMRG, ModItems.rbmk_fuel_mea);
      addRBMKRod(OreDictManager.AM241, ModItems.rbmk_fuel_hea241);
      addRBMKRod(OreDictManager.AM242, ModItems.rbmk_fuel_hea242);
      addRBMKRod(ModItems.billet_neptunium_fuel, ModItems.rbmk_fuel_men);
      addRBMKRod(OreDictManager.NP237, ModItems.rbmk_fuel_hen);
      addRBMKRod(ModItems.billet_po210be, ModItems.rbmk_fuel_po210be);
      addRBMKRod(ModItems.billet_ra226be, ModItems.rbmk_fuel_ra226be);
      addRBMKRod(ModItems.billet_pu238be, ModItems.rbmk_fuel_pu238be);
      addRBMKRod(ModItems.billet_australium_lesser, ModItems.rbmk_fuel_leaus);
      addRBMKRod(ModItems.billet_australium_greater, ModItems.rbmk_fuel_heaus);
      addRBMKRod(ModItems.egg_balefire_shard, ModItems.rbmk_fuel_balefire);
      addRBMKRod(ModItems.billet_les, ModItems.rbmk_fuel_les);
      addRBMKRod(ModItems.billet_schrabidium_fuel, ModItems.rbmk_fuel_mes);
      addRBMKRod(ModItems.billet_hes, ModItems.rbmk_fuel_hes);
      addRBMKRod(ModItems.billet_balefire_gold, ModItems.rbmk_fuel_balefire_gold);
      addRBMKRod(ModItems.billet_flashlead, ModItems.rbmk_fuel_flashlead);
      addRBMKRod(ModItems.billet_zfb_bismuth, ModItems.rbmk_fuel_zfb_bismuth);
      addRBMKRod(ModItems.billet_zfb_pu241, ModItems.rbmk_fuel_zfb_pu241);
      addRBMKRod(ModItems.billet_zfb_am_mix, ModItems.rbmk_fuel_zfb_am_mix);
      CraftingManager.addShapelessAuto(new ItemStack(ModItems.rbmk_fuel_drx, 1), ModItems.rbmk_fuel_balefire, ModItems.particle_digamma);
      addPellet(OreDictManager.SA326, ItemWatzPellet.EnumWatzType.SCHRABIDIUM);
      addPellet(ModItems.ingot_hes, ItemWatzPellet.EnumWatzType.HES);
      addPellet(ModItems.ingot_schrabidium_fuel, ItemWatzPellet.EnumWatzType.MES);
      addPellet(ModItems.ingot_les, ItemWatzPellet.EnumWatzType.LES);
      addPellet(OreDictManager.NP237, ItemWatzPellet.EnumWatzType.HEN);
      addPellet(ModItems.ingot_uranium_fuel, ItemWatzPellet.EnumWatzType.MEU);
      addPellet(ModItems.ingot_pu_mix, ItemWatzPellet.EnumWatzType.MEP);
      addPellet(OreDictManager.PB, ItemWatzPellet.EnumWatzType.LEAD);
      addPellet(OreDictManager.B, ItemWatzPellet.EnumWatzType.BORON);
      addPellet(OreDictManager.U238, ItemWatzPellet.EnumWatzType.DU);
      CraftingManager.addRecipeAuto(
         OreDictManager.DictFrame.fromOne(ModItems.pwr_fuel, ItemPWRFuel.EnumPWRFuel.MEU),
         "F",
         "I",
         "F",
         'F',
         ModItems.billet_uranium_fuel,
         'I',
         ModItems.plate_polymer
      );
      CraftingManager.addRecipeAuto(
         OreDictManager.DictFrame.fromOne(ModItems.pwr_fuel, ItemPWRFuel.EnumPWRFuel.HEU233),
         "F",
         "I",
         "F",
         'F',
         OreDictManager.U233.billet(),
         'I',
         ModItems.plate_polymer
      );
      CraftingManager.addRecipeAuto(
         OreDictManager.DictFrame.fromOne(ModItems.pwr_fuel, ItemPWRFuel.EnumPWRFuel.HEU235),
         "F",
         "I",
         "F",
         'F',
         OreDictManager.U235.billet(),
         'I',
         ModItems.plate_polymer
      );
      CraftingManager.addRecipeAuto(
         OreDictManager.DictFrame.fromOne(ModItems.pwr_fuel, ItemPWRFuel.EnumPWRFuel.MEN),
         "F",
         "I",
         "F",
         'F',
         ModItems.billet_neptunium_fuel,
         'I',
         ModItems.plate_polymer
      );
      CraftingManager.addRecipeAuto(
         OreDictManager.DictFrame.fromOne(ModItems.pwr_fuel, ItemPWRFuel.EnumPWRFuel.HEN237),
         "F",
         "I",
         "F",
         'F',
         OreDictManager.NP237.billet(),
         'I',
         ModItems.plate_polymer
      );
      CraftingManager.addRecipeAuto(
         OreDictManager.DictFrame.fromOne(ModItems.pwr_fuel, ItemPWRFuel.EnumPWRFuel.MOX),
         "F",
         "I",
         "F",
         'F',
         ModItems.billet_mox_fuel,
         'I',
         ModItems.plate_polymer
      );
      CraftingManager.addRecipeAuto(
         OreDictManager.DictFrame.fromOne(ModItems.pwr_fuel, ItemPWRFuel.EnumPWRFuel.MEP),
         "F",
         "I",
         "F",
         'F',
         ModItems.billet_pu_mix,
         'I',
         ModItems.plate_polymer
      );
      CraftingManager.addRecipeAuto(
         OreDictManager.DictFrame.fromOne(ModItems.pwr_fuel, ItemPWRFuel.EnumPWRFuel.HEP239),
         "F",
         "I",
         "F",
         'F',
         OreDictManager.PU239.billet(),
         'I',
         ModItems.plate_polymer
      );
      CraftingManager.addRecipeAuto(
         OreDictManager.DictFrame.fromOne(ModItems.pwr_fuel, ItemPWRFuel.EnumPWRFuel.HEP241),
         "F",
         "I",
         "F",
         'F',
         OreDictManager.PU241.billet(),
         'I',
         ModItems.plate_polymer
      );
      CraftingManager.addRecipeAuto(
         OreDictManager.DictFrame.fromOne(ModItems.pwr_fuel, ItemPWRFuel.EnumPWRFuel.MEA),
         "F",
         "I",
         "F",
         'F',
         ModItems.billet_am_mix,
         'I',
         ModItems.plate_polymer
      );
      CraftingManager.addRecipeAuto(
         OreDictManager.DictFrame.fromOne(ModItems.pwr_fuel, ItemPWRFuel.EnumPWRFuel.HEA242),
         "F",
         "I",
         "F",
         'F',
         OreDictManager.AM242.billet(),
         'I',
         ModItems.plate_polymer
      );
      CraftingManager.addRecipeAuto(
         OreDictManager.DictFrame.fromOne(ModItems.pwr_fuel, ItemPWRFuel.EnumPWRFuel.HES326),
         "F",
         "I",
         "F",
         'F',
         OreDictManager.SA326.billet(),
         'I',
         ModItems.plate_polymer
      );
      CraftingManager.addRecipeAuto(
         OreDictManager.DictFrame.fromOne(ModItems.pwr_fuel, ItemPWRFuel.EnumPWRFuel.HES327),
         "F",
         "I",
         "F",
         'F',
         OreDictManager.SA327.billet(),
         'I',
         ModItems.plate_polymer
      );
      CraftingManager.addRecipeAuto(
         OreDictManager.DictFrame.fromOne(ModItems.pwr_fuel, ItemPWRFuel.EnumPWRFuel.BFB_AM_MIX),
         "NFN",
         "NIN",
         "NBN",
         'F',
         ModItems.billet_am_mix,
         'I',
         ModItems.plate_polymer,
         'B',
         OreDictManager.BI.billet(),
         'N',
         ModItems.nugget_plutonium_fuel
      );
      CraftingManager.addRecipeAuto(
         OreDictManager.DictFrame.fromOne(ModItems.pwr_fuel, ItemPWRFuel.EnumPWRFuel.BFB_PU241),
         "NFN",
         "NIN",
         "NBN",
         'F',
         OreDictManager.PU241.billet(),
         'I',
         ModItems.plate_polymer,
         'B',
         OreDictManager.BI.billet(),
         'N',
         ModItems.nugget_uranium_fuel
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.icf_pellet_empty), "ZLZ", "L L", "ZLZ", 'Z', OreDictManager.ZR.wireFine(), 'L', OreDictManager.PB.wireFine()
      );
   }

   public static void registerInit() {
      if (OreDictionary.doesOreNameExist("ingotNaquadahEnriched")) {
         addPellet(new OreDictManager.DictFrame("NaquadahEnriched"), ItemWatzPellet.EnumWatzType.NQD);
      }

      if (OreDictionary.doesOreNameExist("ingotNaquadria")) {
         addPellet(new OreDictManager.DictFrame("Naquadria"), ItemWatzPellet.EnumWatzType.NQR);
      }
   }

   public static void addFuelRodBillet(Item billet, Item out) {
      CraftingManager.addShapelessAuto(new ItemStack(out), ModItems.rod_empty, billet);
   }

   public static void addDualFuelRodBillet(Item billet, Item out) {
      CraftingManager.addShapelessAuto(new ItemStack(out), ModItems.rod_dual_empty, billet, billet);
   }

   public static void addQuadFuelRodBillet(Item billet, Item out) {
      CraftingManager.addShapelessAuto(new ItemStack(out), ModItems.rod_quad_empty, billet, billet, billet, billet);
   }

   public static void addRodBilletUnload(Item billet, Item out) {
      CraftingManager.addShapelessAuto(new ItemStack(out), ModItems.rod_empty, billet);
      CraftingManager.addShapelessAuto(new ItemStack(billet, 1), out);
   }

   public static void addRodBilletUnload(OreDictManager.DictFrame mat, Item billet, Item out) {
      CraftingManager.addShapelessAuto(new ItemStack(out), ModItems.rod_empty, mat.billet());
      CraftingManager.addShapelessAuto(new ItemStack(billet, 1), out);
   }

   public static void addDualRodBilletUnload(Item billet, Item out) {
      CraftingManager.addShapelessAuto(new ItemStack(out), ModItems.rod_dual_empty, billet, billet);
      CraftingManager.addShapelessAuto(new ItemStack(billet, 2), out);
   }

   public static void addDualRodBilletUnload(OreDictManager.DictFrame mat, Item billet, Item out) {
      CraftingManager.addShapelessAuto(new ItemStack(out), ModItems.rod_dual_empty, mat.billet(), mat.billet());
      CraftingManager.addShapelessAuto(new ItemStack(billet, 2), out);
   }

   public static void addQuadRodBilletUnload(Item billet, Item out) {
      CraftingManager.addShapelessAuto(new ItemStack(out), ModItems.rod_quad_empty, billet, billet, billet, billet);
      CraftingManager.addShapelessAuto(new ItemStack(billet, 4), out);
   }

   public static void addQuadRodBilletUnload(OreDictManager.DictFrame mat, Item billet, Item out) {
      CraftingManager.addShapelessAuto(new ItemStack(out), ModItems.rod_quad_empty, mat.billet(), mat.billet(), mat.billet(), mat.billet());
      CraftingManager.addShapelessAuto(new ItemStack(billet, 4), out);
   }

   public static void addBreedingRod(Item billet, ItemBreedingRod.BreedingRodType type) {
      addBreedingRodLoad(billet, type);
      addBreedingRodUnload(billet, type);
   }

   public static void addBreedingRod(OreDictManager.DictFrame mat, Item billet, ItemBreedingRod.BreedingRodType type) {
      addBreedingRodLoad(mat, billet, type);
      addBreedingRodUnload(mat, billet, type);
   }

   public static void addBreedingRodLoad(Item billet, ItemBreedingRod.BreedingRodType type) {
      CraftingManager.addShapelessAuto(new ItemStack(ModItems.rod, 1, type.ordinal()), ModItems.rod_empty, billet);
      CraftingManager.addShapelessAuto(new ItemStack(ModItems.rod_dual, 1, type.ordinal()), ModItems.rod_dual_empty, billet, billet);
      CraftingManager.addShapelessAuto(new ItemStack(ModItems.rod_quad, 1, type.ordinal()), ModItems.rod_quad_empty, billet, billet, billet, billet);
   }

   public static void addBreedingRodUnload(Item billet, ItemBreedingRod.BreedingRodType type) {
      CraftingManager.addShapelessAuto(new ItemStack(billet, 1), new ItemStack(ModItems.rod, 1, type.ordinal()));
      CraftingManager.addShapelessAuto(new ItemStack(billet, 2), new ItemStack(ModItems.rod_dual, 1, type.ordinal()));
      CraftingManager.addShapelessAuto(new ItemStack(billet, 4), new ItemStack(ModItems.rod_quad, 1, type.ordinal()));
   }

   public static void addBreedingRodLoad(OreDictManager.DictFrame mat, Item billet, ItemBreedingRod.BreedingRodType type) {
      CraftingManager.addShapelessAuto(new ItemStack(ModItems.rod, 1, type.ordinal()), ModItems.rod_empty, mat.billet());
      CraftingManager.addShapelessAuto(new ItemStack(ModItems.rod_dual, 1, type.ordinal()), ModItems.rod_dual_empty, mat.billet(), mat.billet());
      CraftingManager.addShapelessAuto(
         new ItemStack(ModItems.rod_quad, 1, type.ordinal()), ModItems.rod_quad_empty, mat.billet(), mat.billet(), mat.billet(), mat.billet()
      );
   }

   public static void addBreedingRodUnload(OreDictManager.DictFrame mat, Item billet, ItemBreedingRod.BreedingRodType type) {
      CraftingManager.addShapelessAuto(new ItemStack(billet, 1), new ItemStack(ModItems.rod, 1, type.ordinal()));
      CraftingManager.addShapelessAuto(new ItemStack(billet, 2), new ItemStack(ModItems.rod_dual, 1, type.ordinal()));
      CraftingManager.addShapelessAuto(new ItemStack(billet, 4), new ItemStack(ModItems.rod_quad, 1, type.ordinal()));
   }

   public static void addRBMKRod(OreDictManager.DictFrame mat, Item out) {
      CraftingManager.addShapelessAuto(
         new ItemStack(out),
         ModItems.rbmk_fuel_empty,
         mat.billet(),
         mat.billet(),
         mat.billet(),
         mat.billet(),
         mat.billet(),
         mat.billet(),
         mat.billet(),
         mat.billet()
      );
   }

   public static void addRBMKRod(Item billet, Item out) {
      CraftingManager.addShapelessAuto(new ItemStack(out), ModItems.rbmk_fuel_empty, billet, billet, billet, billet, billet, billet, billet, billet);
   }

   public static void addZIRNOXRod(Item billet, ItemZirnoxRod.EnumZirnoxType num) {
      CraftingManager.addShapelessAuto(new ItemStack(ModItems.rod_zirnox, 1, num.ordinal()), ModItems.rod_zirnox_empty, billet, billet);
   }

   public static void addZIRNOXRod(OreDictManager.DictFrame mat, ItemZirnoxRod.EnumZirnoxType num) {
      CraftingManager.addShapelessAuto(new ItemStack(ModItems.rod_zirnox, 1, num.ordinal()), ModItems.rod_zirnox_empty, mat.billet(), mat.billet());
   }

   public static void addPellet(OreDictManager.DictFrame mat, ItemWatzPellet.EnumWatzType num) {
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.watz_pellet, 1, num.ordinal()), " I ", "IGI", " I ", 'I', mat.ingot(), 'G', OreDictManager.GRAPHITE.ingot()
      );
   }

   public static void addPellet(Item item, ItemWatzPellet.EnumWatzType num) {
      CraftingManager.addRecipeAuto(new ItemStack(ModItems.watz_pellet, 1, num.ordinal()), " I ", "IGI", " I ", 'I', item, 'G', OreDictManager.GRAPHITE.ingot());
   }
}

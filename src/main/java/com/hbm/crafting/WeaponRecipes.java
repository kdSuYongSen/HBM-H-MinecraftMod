package com.hbm.crafting;

import com.hbm.blocks.ModBlocks;
import com.hbm.blocks.generic.BlockNTMSand;
import com.hbm.inventory.OreDictManager;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.material.Mats;
import com.hbm.items.ItemAmmoEnums;
import com.hbm.items.ItemEnums;
import com.hbm.items.ModItems;
import com.hbm.items.machine.ItemBatteryPack;
import com.hbm.items.machine.ItemCircuit;
import com.hbm.items.weapon.GunB92Cell;
import com.hbm.items.weapon.grenade.ItemGrenadeExtra;
import com.hbm.items.weapon.grenade.ItemGrenadeFilling;
import com.hbm.items.weapon.grenade.ItemGrenadeFuze;
import com.hbm.items.weapon.grenade.ItemGrenadeShell;
import com.hbm.items.weapon.sedna.factory.GunFactory;
import com.hbm.main.CraftingManager;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;

public class WeaponRecipes {
   public static void register() {
      CraftingManager.addRecipeAuto(
         new ItemStack(ModBlocks.machine_weapon_table, 1),
         "PPP",
         "TCT",
         "TST",
         'P',
         OreDictManager.GUNMETAL.plate(),
         'T',
         OreDictManager.STEEL.ingot(),
         'C',
         Blocks.crafting_table,
         'S',
         OreDictManager.STEEL.block()
      );
      CraftingManager.addRecipeAuto(new ItemStack(ModItems.part_stock, 1, Mats.MAT_WOOD.id), "WWW", "  W", 'W', "plankWood");
      CraftingManager.addRecipeAuto(new ItemStack(ModItems.part_grip, 1, Mats.MAT_WOOD.id), "W ", " W", " W", 'W', "plankWood");
      CraftingManager.addRecipeAuto(new ItemStack(ModItems.part_stock, 1, Mats.MAT_POLYMER.id), "WWW", "  W", 'W', OreDictManager.POLYMER.ingot());
      CraftingManager.addRecipeAuto(new ItemStack(ModItems.part_grip, 1, Mats.MAT_POLYMER.id), "W ", " W", " W", 'W', OreDictManager.POLYMER.ingot());
      CraftingManager.addRecipeAuto(new ItemStack(ModItems.part_stock, 1, Mats.MAT_BAKELITE.id), "WWW", "  W", 'W', OreDictManager.BAKELITE.ingot());
      CraftingManager.addRecipeAuto(new ItemStack(ModItems.part_grip, 1, Mats.MAT_BAKELITE.id), "W ", " W", " W", 'W', OreDictManager.BAKELITE.ingot());
      CraftingManager.addRecipeAuto(new ItemStack(ModItems.part_stock, 1, Mats.MAT_HARDPLASTIC.id), "WWW", "  W", 'W', OreDictManager.PC.ingot());
      CraftingManager.addRecipeAuto(new ItemStack(ModItems.part_grip, 1, Mats.MAT_HARDPLASTIC.id), "W ", " W", " W", 'W', OreDictManager.PC.ingot());
      CraftingManager.addRecipeAuto(new ItemStack(ModItems.part_stock, 1, Mats.MAT_PVC.id), "WWW", "  W", 'W', OreDictManager.PVC.ingot());
      CraftingManager.addRecipeAuto(new ItemStack(ModItems.part_grip, 1, Mats.MAT_PVC.id), "W ", " W", " W", 'W', OreDictManager.PVC.ingot());
      CraftingManager.addRecipeAuto(new ItemStack(ModItems.part_grip, 1, Mats.MAT_RUBBER.id), "W ", " W", " W", 'W', OreDictManager.RUBBER.ingot());
      CraftingManager.addRecipeAuto(new ItemStack(ModItems.part_grip, 1, Mats.MAT_IVORY.id), "W ", " W", " W", 'W', Items.bone);
      CraftingManager.addRecipeAuto(
         OreDictManager.DictFrame.fromOne(ModItems.casing, ItemEnums.EnumCasingType.SHOTSHELL, 2),
         "P",
         "C",
         'P',
         OreDictManager.GUNMETAL.plate(),
         'C',
         OreDictManager.DictFrame.fromOne(ModItems.casing, ItemEnums.EnumCasingType.LARGE)
      );
      CraftingManager.addRecipeAuto(
         OreDictManager.DictFrame.fromOne(ModItems.casing, ItemEnums.EnumCasingType.BUCKSHOT, 2),
         "P",
         "C",
         'P',
         OreDictManager.ANY_PLASTIC.ingot(),
         'C',
         OreDictManager.DictFrame.fromOne(ModItems.casing, ItemEnums.EnumCasingType.LARGE)
      );
      CraftingManager.addRecipeAuto(
         OreDictManager.DictFrame.fromOne(ModItems.casing, ItemEnums.EnumCasingType.BUCKSHOT_ADVANCED, 2),
         "P",
         "C",
         'P',
         OreDictManager.ANY_PLASTIC.ingot(),
         'C',
         OreDictManager.DictFrame.fromOne(ModItems.casing, ItemEnums.EnumCasingType.LARGE_STEEL)
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.gun_pepperbox, 1), "IIW", "  C", 'I', OreDictManager.IRON.ingot(), 'W', "plankWood", 'C', OreDictManager.CU.ingot()
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.gun_light_revolver, 1),
         "BRM",
         "  G",
         'B',
         OreDictManager.STEEL.lightBarrel(),
         'R',
         OreDictManager.STEEL.lightReceiver(),
         'M',
         OreDictManager.GUNMETAL.mechanism(),
         'G',
         OreDictManager.WOOD.grip()
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.gun_light_revolver_atlas, 1),
         " M ",
         "MAM",
         " M ",
         'M',
         OreDictManager.WEAPONSTEEL.mechanism(),
         'A',
         ModItems.gun_light_revolver
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.gun_henry, 1),
         "BRP",
         "BMS",
         'B',
         OreDictManager.STEEL.lightBarrel(),
         'R',
         OreDictManager.GUNMETAL.lightReceiver(),
         'M',
         OreDictManager.GUNMETAL.mechanism(),
         'S',
         OreDictManager.WOOD.stock(),
         'P',
         OreDictManager.GUNMETAL.plate()
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.gun_henry_lincoln, 1),
         " M ",
         "PGP",
         " M ",
         'M',
         OreDictManager.WEAPONSTEEL.mechanism(),
         'P',
         OreDictManager.GOLD.plateCast(),
         'G',
         ModItems.gun_henry
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.gun_greasegun, 1),
         "BRS",
         "SMG",
         'B',
         OreDictManager.STEEL.lightBarrel(),
         'R',
         OreDictManager.STEEL.lightReceiver(),
         'S',
         OreDictManager.STEEL.bolt(),
         'M',
         OreDictManager.GUNMETAL.mechanism(),
         'G',
         OreDictManager.STEEL.grip()
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.gun_maresleg, 1),
         "BRM",
         "BGS",
         'B',
         OreDictManager.STEEL.lightBarrel(),
         'R',
         OreDictManager.STEEL.lightReceiver(),
         'M',
         OreDictManager.GUNMETAL.mechanism(),
         'G',
         OreDictManager.STEEL.bolt(),
         'S',
         OreDictManager.WOOD.stock()
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.gun_maresleg_akimbo, 1), "SMS", 'S', ModItems.gun_maresleg, 'M', OreDictManager.WEAPONSTEEL.mechanism()
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.gun_flaregun, 1),
         "BRM",
         "  G",
         'B',
         OreDictManager.STEEL.heavyBarrel(),
         'R',
         OreDictManager.STEEL.lightReceiver(),
         'M',
         OreDictManager.GUNMETAL.mechanism(),
         'G',
         OreDictManager.STEEL.grip()
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.gun_am180, 1),
         "BRS",
         "GMG",
         'B',
         OreDictManager.DURA.lightBarrel(),
         'R',
         OreDictManager.DURA.lightReceiver(),
         'M',
         OreDictManager.GUNMETAL.mechanism(),
         'G',
         OreDictManager.WOOD.grip(),
         'S',
         OreDictManager.WOOD.stock()
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.gun_liberator, 1),
         "BB ",
         "BBM",
         "G G",
         'B',
         OreDictManager.DURA.lightBarrel(),
         'M',
         OreDictManager.GUNMETAL.mechanism(),
         'G',
         OreDictManager.WOOD.grip()
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.gun_congolake, 1),
         "BM ",
         "BRS",
         "G  ",
         'B',
         OreDictManager.DURA.heavyBarrel(),
         'M',
         OreDictManager.GUNMETAL.mechanism(),
         'R',
         OreDictManager.DURA.lightReceiver(),
         'S',
         OreDictManager.WOOD.stock(),
         'G',
         OreDictManager.WOOD.grip()
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.gun_flamer, 1),
         " MG",
         "BBR",
         " GM",
         'M',
         OreDictManager.GUNMETAL.mechanism(),
         'G',
         OreDictManager.DURA.grip(),
         'B',
         OreDictManager.DURA.heavyBarrel(),
         'R',
         OreDictManager.DURA.heavyReceiver()
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.gun_flamer_topaz, 1), " M ", "MFM", " M ", 'M', OreDictManager.WEAPONSTEEL.mechanism(), 'F', ModItems.gun_flamer
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.gun_heavy_revolver, 1),
         "BRM",
         "  G",
         'B',
         OreDictManager.DESH.lightBarrel(),
         'R',
         OreDictManager.DESH.lightReceiver(),
         'M',
         OreDictManager.GUNMETAL.mechanism(),
         'G',
         OreDictManager.WOOD.grip()
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.gun_carbine, 1),
         "BRM",
         "G S",
         'B',
         OreDictManager.DESH.lightBarrel(),
         'R',
         OreDictManager.DESH.lightReceiver(),
         'M',
         OreDictManager.GUNMETAL.mechanism(),
         'G',
         OreDictManager.WOOD.grip(),
         'S',
         OreDictManager.WOOD.stock()
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.gun_uzi, 1),
         "BRS",
         " GM",
         'B',
         OreDictManager.DESH.lightBarrel(),
         'R',
         OreDictManager.DESH.lightReceiver(),
         'S',
         OreDictManager.ANY_PLASTIC.stock(),
         'G',
         OreDictManager.ANY_PLASTIC.grip(),
         'M',
         OreDictManager.GUNMETAL.mechanism()
      );
      CraftingManager.addRecipeAuto(new ItemStack(ModItems.gun_uzi_akimbo, 1), "UMU", 'U', ModItems.gun_uzi, 'M', OreDictManager.WEAPONSTEEL.mechanism());
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.gun_spas12, 1),
         "BRM",
         "BGS",
         'B',
         OreDictManager.DESH.lightBarrel(),
         'R',
         OreDictManager.DESH.lightReceiver(),
         'M',
         OreDictManager.GUNMETAL.mechanism(),
         'G',
         OreDictManager.ANY_PLASTIC.grip(),
         'S',
         OreDictManager.DESH.stock()
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.gun_panzerschreck, 1),
         "BBB",
         "PGM",
         'B',
         OreDictManager.DESH.heavyBarrel(),
         'P',
         OreDictManager.STEEL.plateCast(),
         'G',
         OreDictManager.DESH.grip(),
         'M',
         OreDictManager.GUNMETAL.mechanism()
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.gun_star_f, 1),
         "BRM",
         "  G",
         'B',
         OreDictManager.WEAPONSTEEL.lightBarrel(),
         'R',
         OreDictManager.WEAPONSTEEL.lightReceiver(),
         'M',
         OreDictManager.WEAPONSTEEL.mechanism(),
         'G',
         OreDictManager.ANY_PLASTIC.grip()
      );
      CraftingManager.addRecipeAuto(new ItemStack(ModItems.gun_star_f_akimbo, 1), "UMU", 'U', ModItems.gun_star_f, 'M', OreDictManager.BIGMT.mechanism());
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.gun_g3, 1),
         "BRM",
         "WGS",
         'B',
         OreDictManager.WEAPONSTEEL.lightBarrel(),
         'R',
         OreDictManager.WEAPONSTEEL.lightReceiver(),
         'M',
         OreDictManager.WEAPONSTEEL.mechanism(),
         'W',
         OreDictManager.WOOD.grip(),
         'G',
         OreDictManager.RUBBER.grip(),
         'S',
         OreDictManager.WOOD.stock()
      );
      CraftingManager.addRecipeAuto(new ItemStack(ModItems.gun_g3_zebra, 1), " M ", "MPM", " M ", 'M', OreDictManager.BIGMT.mechanism(), 'P', ModItems.gun_g3);
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.gun_stinger, 1),
         "BBB",
         "PGM",
         'B',
         OreDictManager.WEAPONSTEEL.heavyBarrel(),
         'P',
         OreDictManager.DictFrame.fromOne(ModItems.circuit, ItemCircuit.EnumCircuitType.ADVANCED),
         'G',
         OreDictManager.WEAPONSTEEL.grip(),
         'M',
         OreDictManager.WEAPONSTEEL.mechanism()
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.gun_mk108, 1),
         " GG",
         "BRM",
         " D ",
         'G',
         OreDictManager.ANY_PLASTIC.grip(),
         'B',
         OreDictManager.WEAPONSTEEL.heavyBarrel(),
         'R',
         OreDictManager.WEAPONSTEEL.heavyReceiver(),
         'M',
         OreDictManager.WEAPONSTEEL.mechanism(),
         'D',
         OreDictManager.WEAPONSTEEL.shell()
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.gun_chemthrower, 1),
         "MHW",
         "PSS",
         'M',
         OreDictManager.WEAPONSTEEL.mechanism(),
         'H',
         OreDictManager.RUBBER.pipe(),
         'W',
         ModItems.wrench,
         'P',
         OreDictManager.WEAPONSTEEL.heavyBarrel(),
         'S',
         OreDictManager.WEAPONSTEEL.shell()
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.gun_amat, 1),
         " C ",
         "BRS",
         " MG",
         'G',
         OreDictManager.WOOD.grip(),
         'B',
         OreDictManager.FERRO.heavyBarrel(),
         'R',
         OreDictManager.FERRO.heavyReceiver(),
         'M',
         OreDictManager.WEAPONSTEEL.mechanism(),
         'C',
         OreDictManager.DictFrame.fromOne(ModItems.weapon_mod_special, GunFactory.EnumModSpecial.SCOPE),
         'S',
         OreDictManager.WOOD.stock()
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.gun_m2, 1),
         "  G",
         "BRM",
         "  G",
         'G',
         OreDictManager.WOOD.grip(),
         'B',
         OreDictManager.FERRO.heavyBarrel(),
         'R',
         OreDictManager.FERRO.heavyReceiver(),
         'M',
         OreDictManager.WEAPONSTEEL.mechanism()
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.gun_autoshotgun, 1),
         "BRM",
         "G G",
         'B',
         OreDictManager.FERRO.heavyBarrel(),
         'R',
         OreDictManager.FERRO.heavyReceiver(),
         'M',
         OreDictManager.WEAPONSTEEL.mechanism(),
         'G',
         OreDictManager.ANY_PLASTIC.grip()
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.gun_autoshotgun_shredder, 1), " M ", "MAM", " M ", 'M', OreDictManager.BIGMT.mechanism(), 'A', ModItems.gun_autoshotgun
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.gun_quadro, 1),
         "BCB",
         "BMB",
         "GG ",
         'B',
         OreDictManager.FERRO.heavyBarrel(),
         'C',
         OreDictManager.DictFrame.fromOne(ModItems.circuit, ItemCircuit.EnumCircuitType.ADVANCED),
         'M',
         OreDictManager.WEAPONSTEEL.mechanism(),
         'G',
         OreDictManager.ANY_PLASTIC.grip()
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.gun_lag, 1),
         "BRM",
         "  G",
         'B',
         OreDictManager.ANY_RESISTANTALLOY.lightBarrel(),
         'R',
         OreDictManager.ANY_RESISTANTALLOY.lightReceiver(),
         'M',
         OreDictManager.WEAPONSTEEL.mechanism(),
         'G',
         OreDictManager.ANY_PLASTIC.grip()
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.gun_minigun, 1),
         "BMG",
         "BRE",
         "BGM",
         'B',
         OreDictManager.ANY_RESISTANTALLOY.lightBarrel(),
         'M',
         OreDictManager.WEAPONSTEEL.mechanism(),
         'G',
         OreDictManager.ANY_PLASTIC.grip(),
         'R',
         OreDictManager.ANY_RESISTANTALLOY.heavyReceiver(),
         'E',
         ModItems.motor_desh
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.gun_missile_launcher, 1),
         " CM",
         "BBB",
         "G  ",
         'C',
         OreDictManager.DictFrame.fromOne(ModItems.circuit, ItemCircuit.EnumCircuitType.ADVANCED),
         'M',
         OreDictManager.WEAPONSTEEL.mechanism(),
         'B',
         OreDictManager.ANY_RESISTANTALLOY.heavyBarrel(),
         'G',
         OreDictManager.ANY_PLASTIC.grip()
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.gun_tesla_cannon, 1),
         "CCC",
         "BRB",
         "MGE",
         'C',
         ModItems.coil_copper,
         'B',
         OreDictManager.ANY_RESISTANTALLOY.heavyBarrel(),
         'R',
         OreDictManager.ANY_RESISTANTALLOY.heavyReceiver(),
         'M',
         OreDictManager.WEAPONSTEEL.mechanism(),
         'G',
         OreDictManager.ANY_PLASTIC.grip(),
         'E',
         OreDictManager.DictFrame.fromOne(ModItems.circuit, ItemCircuit.EnumCircuitType.ADVANCED)
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.gun_laser_pistol, 1),
         "CRM",
         "GG ",
         'C',
         ModItems.crystal_redstone,
         'R',
         OreDictManager.BIGMT.lightReceiver(),
         'M',
         OreDictManager.BIGMT.mechanism(),
         'G',
         OreDictManager.ANY_HARDPLASTIC.grip()
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.gun_laser_pistol_pew_pew, 1), " M ", "MPM", " M ", 'M', OreDictManager.BIGMT.mechanism(), 'P', ModItems.gun_laser_pistol
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.gun_stg77, 1),
         " D ",
         "BRS",
         "GGM",
         'D',
         OreDictManager.DictFrame.fromOne(ModItems.weapon_mod_special, GunFactory.EnumModSpecial.SCOPE),
         'B',
         OreDictManager.BIGMT.lightBarrel(),
         'R',
         OreDictManager.BIGMT.lightReceiver(),
         'S',
         OreDictManager.ANY_HARDPLASTIC.stock(),
         'G',
         OreDictManager.ANY_HARDPLASTIC.grip(),
         'M',
         OreDictManager.BIGMT.mechanism()
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.gun_fatman, 1),
         "PPP",
         "BSR",
         "G M",
         'P',
         OreDictManager.BIGMT.plate(),
         'B',
         OreDictManager.BIGMT.heavyBarrel(),
         'S',
         OreDictManager.BIGMT.shell(),
         'R',
         OreDictManager.BIGMT.heavyReceiver(),
         'G',
         OreDictManager.ANY_HARDPLASTIC.grip(),
         'M',
         OreDictManager.BIGMT.mechanism()
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.gun_tau, 1),
         " RD",
         "CTT",
         "GMS",
         'D',
         OreDictManager.DictFrame.fromOne(ModItems.circuit, ItemCircuit.EnumCircuitType.BISMOID),
         'C',
         OreDictManager.CU.pipe(),
         'T',
         ModItems.coil_copper_torus,
         'G',
         OreDictManager.ANY_HARDPLASTIC.grip(),
         'R',
         OreDictManager.BIGMT.lightReceiver(),
         'M',
         OreDictManager.BIGMT.mechanism(),
         'S',
         OreDictManager.ANY_HARDPLASTIC.stock()
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.gun_lasrifle, 1),
         "DLC",
         "BRS",
         "MG ",
         'D',
         ModItems.crystal_redstone,
         'L',
         OreDictManager.DictFrame.fromOne(ModItems.weapon_mod_special, GunFactory.EnumModSpecial.SCOPE),
         'C',
         OreDictManager.DictFrame.fromOne(ModItems.circuit, ItemCircuit.EnumCircuitType.BISMOID),
         'B',
         OreDictManager.ANY_BISMOIDBRONZE.lightBarrel(),
         'R',
         OreDictManager.ANY_BISMOIDBRONZE.lightReceiver(),
         'S',
         OreDictManager.ANY_HARDPLASTIC.stock(),
         'M',
         OreDictManager.BIGMT.mechanism(),
         'G',
         OreDictManager.ANY_HARDPLASTIC.grip()
      );
      CraftingManager.addShapelessAuto(
         new ItemStack(ModItems.gun_double_barrel_sacred_dragon, 1),
         ModItems.gun_double_barrel,
         OreDictManager.DictFrame.fromOne(ModItems.item_secret, ItemEnums.EnumSecretType.SELENIUM_STEEL)
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.gun_charge_thrower, 1),
         "MMM",
         "BBL",
         "GG ",
         'M',
         OreDictManager.GUNMETAL.mechanism(),
         'B',
         OreDictManager.STEEL.heavyBarrel(),
         'G',
         OreDictManager.STEEL.grip(),
         'L',
         Items.leather
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.gun_charge_thrower, 1),
         "MMM",
         "BBL",
         "GG ",
         'M',
         OreDictManager.GUNMETAL.mechanism(),
         'B',
         OreDictManager.STEEL.heavyBarrel(),
         'G',
         OreDictManager.STEEL.grip(),
         'L',
         OreDictManager.ANY_RUBBER.ingot()
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.gun_drill, 1),
         " GL",
         "IBP",
         " GL",
         'G',
         OreDictManager.GUNMETAL.ingot(),
         'L',
         OreDictManager.ANY_RUBBER.ingot(),
         'I',
         OreDictManager.TI.ingot(),
         'B',
         OreDictManager.STEEL.block(),
         'P',
         ModItems.piston_selenium
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.gun_pa_melee, 1),
         " C ",
         "MWM",
         'C',
         OreDictManager.DictFrame.fromOne(ModItems.circuit, ItemCircuit.EnumCircuitType.BASIC),
         'M',
         ModItems.motor,
         'W',
         OreDictManager.GOLD.wireDense()
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.gun_pa_ranged, 1),
         "C",
         "W",
         "P",
         'C',
         OreDictManager.DictFrame.fromOne(ModItems.circuit, ItemCircuit.EnumCircuitType.BASIC),
         'P',
         OreDictManager.ANY_PLASTIC.ingot(),
         'W',
         OreDictManager.GOLD.wireDense()
      );
      CraftingManager.addRecipeAuto(
         OreDictManager.DictFrame.fromOne(ModItems.ammo_standard, GunFactory.EnumAmmo.STONE, 6),
         "C",
         "P",
         "G",
         'C',
         "cobblestone",
         'P',
         Items.paper,
         'G',
         Items.gunpowder
      );
      CraftingManager.addRecipeAuto(
         OreDictManager.DictFrame.fromOne(ModItems.ammo_standard, GunFactory.EnumAmmo.STONE_AP, 6),
         "C",
         "P",
         "G",
         'C',
         Items.flint,
         'P',
         Items.paper,
         'G',
         Items.gunpowder
      );
      CraftingManager.addRecipeAuto(
         OreDictManager.DictFrame.fromOne(ModItems.ammo_standard, GunFactory.EnumAmmo.STONE_SHOT, 6),
         "C",
         "P",
         "G",
         'C',
         Blocks.gravel,
         'P',
         Items.paper,
         'G',
         Items.gunpowder
      );
      CraftingManager.addRecipeAuto(
         OreDictManager.DictFrame.fromOne(ModItems.ammo_standard, GunFactory.EnumAmmo.STONE_IRON, 6),
         "C",
         "P",
         "G",
         'C',
         OreDictManager.IRON.ingot(),
         'P',
         Items.paper,
         'G',
         Items.gunpowder
      );
      CraftingManager.addShapelessAuto(
         OreDictManager.DictFrame.fromOne(ModItems.ammo_standard, GunFactory.EnumAmmo.CT_MORTAR_CHARGE, 1),
         OreDictManager.DictFrame.fromOne(ModItems.ammo_standard, GunFactory.EnumAmmo.CT_MORTAR),
         OreDictManager.DictFrame.fromOne(ModItems.ammo_standard, GunFactory.EnumAmmo.CT_MORTAR),
         OreDictManager.DictFrame.fromOne(ModItems.ammo_standard, GunFactory.EnumAmmo.CT_MORTAR),
         OreDictManager.DictFrame.fromOne(ModItems.ammo_standard, GunFactory.EnumAmmo.CT_MORTAR),
         OreDictManager.DictFrame.fromOne(ModItems.ammo_standard, GunFactory.EnumAmmo.CT_MORTAR),
         OreDictManager.DictFrame.fromOne(ModItems.ammo_standard, GunFactory.EnumAmmo.CT_MORTAR),
         OreDictManager.DictFrame.fromOne(ModItems.ammo_standard, GunFactory.EnumAmmo.CT_MORTAR),
         ModItems.ducttape,
         ModItems.ducttape
      );
      CraftingManager.addShapelessAuto(
         new ItemStack(ModItems.weapon_mod_generic, 1, GunFactory.EnumModGeneric.IRON_DAMAGE.ordinal()),
         OreDictManager.GUNMETAL.ingot(),
         OreDictManager.IRON.ingot(),
         OreDictManager.IRON.ingot(),
         OreDictManager.IRON.ingot(),
         ModItems.ducttape
      );
      CraftingManager.addShapelessAuto(
         new ItemStack(ModItems.weapon_mod_generic, 1, GunFactory.EnumModGeneric.IRON_DURA.ordinal()),
         OreDictManager.GUNMETAL.ingot(),
         OreDictManager.IRON.ingot(),
         ModItems.ducttape
      );
      CraftingManager.addShapelessAuto(
         new ItemStack(ModItems.weapon_mod_generic, 1, GunFactory.EnumModGeneric.STEEL_DAMAGE.ordinal()),
         OreDictManager.GUNMETAL.mechanism(),
         OreDictManager.STEEL.plateCast(),
         OreDictManager.STEEL.plateCast(),
         OreDictManager.STEEL.plateCast(),
         ModItems.ducttape
      );
      CraftingManager.addShapelessAuto(
         new ItemStack(ModItems.weapon_mod_generic, 1, GunFactory.EnumModGeneric.STEEL_DURA.ordinal()),
         OreDictManager.GUNMETAL.plate(),
         OreDictManager.STEEL.plateCast(),
         ModItems.ducttape
      );
      CraftingManager.addShapelessAuto(
         new ItemStack(ModItems.weapon_mod_generic, 1, GunFactory.EnumModGeneric.DURA_DAMAGE.ordinal()),
         OreDictManager.GUNMETAL.mechanism(),
         OreDictManager.DURA.plateCast(),
         OreDictManager.DURA.plateCast(),
         OreDictManager.DURA.plateCast(),
         ModItems.ducttape
      );
      CraftingManager.addShapelessAuto(
         new ItemStack(ModItems.weapon_mod_generic, 1, GunFactory.EnumModGeneric.DURA_DURA.ordinal()),
         OreDictManager.GUNMETAL.plate(),
         OreDictManager.DURA.plateCast(),
         ModItems.ducttape
      );
      CraftingManager.addShapelessAuto(
         new ItemStack(ModItems.weapon_mod_generic, 1, GunFactory.EnumModGeneric.DESH_DAMAGE.ordinal()),
         OreDictManager.GUNMETAL.mechanism(),
         OreDictManager.DESH.plateCast(),
         OreDictManager.DESH.plateCast(),
         OreDictManager.DESH.plateCast(),
         ModItems.ducttape
      );
      CraftingManager.addShapelessAuto(
         new ItemStack(ModItems.weapon_mod_generic, 1, GunFactory.EnumModGeneric.DESH_DURA.ordinal()),
         OreDictManager.GUNMETAL.plate(),
         OreDictManager.DESH.plateCast(),
         ModItems.ducttape
      );
      CraftingManager.addShapelessAuto(
         new ItemStack(ModItems.weapon_mod_generic, 1, GunFactory.EnumModGeneric.WSTEEL_DAMAGE.ordinal()),
         OreDictManager.WEAPONSTEEL.mechanism(),
         OreDictManager.WEAPONSTEEL.plateCast(),
         OreDictManager.WEAPONSTEEL.plateCast(),
         OreDictManager.WEAPONSTEEL.plateCast(),
         ModItems.ducttape
      );
      CraftingManager.addShapelessAuto(
         new ItemStack(ModItems.weapon_mod_generic, 1, GunFactory.EnumModGeneric.WSTEEL_DURA.ordinal()),
         OreDictManager.WEAPONSTEEL.plate(),
         OreDictManager.WEAPONSTEEL.plateCast(),
         ModItems.ducttape
      );
      CraftingManager.addShapelessAuto(
         new ItemStack(ModItems.weapon_mod_generic, 1, GunFactory.EnumModGeneric.FERRO_DAMAGE.ordinal()),
         OreDictManager.WEAPONSTEEL.mechanism(),
         OreDictManager.FERRO.plateCast(),
         OreDictManager.FERRO.plateCast(),
         OreDictManager.FERRO.plateCast(),
         ModItems.ducttape
      );
      CraftingManager.addShapelessAuto(
         new ItemStack(ModItems.weapon_mod_generic, 1, GunFactory.EnumModGeneric.FERRO_DURA.ordinal()),
         OreDictManager.WEAPONSTEEL.plate(),
         OreDictManager.FERRO.plateCast(),
         ModItems.ducttape
      );
      CraftingManager.addShapelessAuto(
         new ItemStack(ModItems.weapon_mod_generic, 1, GunFactory.EnumModGeneric.TCALLOY_DAMAGE.ordinal()),
         OreDictManager.WEAPONSTEEL.mechanism(),
         OreDictManager.ANY_RESISTANTALLOY.plateCast(),
         OreDictManager.ANY_RESISTANTALLOY.plateCast(),
         OreDictManager.ANY_RESISTANTALLOY.plateCast(),
         ModItems.ducttape
      );
      CraftingManager.addShapelessAuto(
         new ItemStack(ModItems.weapon_mod_generic, 1, GunFactory.EnumModGeneric.TCALLOY_DURA.ordinal()),
         OreDictManager.WEAPONSTEEL.plate(),
         OreDictManager.ANY_RESISTANTALLOY.plateCast(),
         ModItems.ducttape
      );
      CraftingManager.addShapelessAuto(
         new ItemStack(ModItems.weapon_mod_generic, 1, GunFactory.EnumModGeneric.BIGMT_DAMAGE.ordinal()),
         OreDictManager.BIGMT.mechanism(),
         OreDictManager.BIGMT.plateCast(),
         OreDictManager.BIGMT.plateCast(),
         OreDictManager.BIGMT.plateCast(),
         ModItems.ducttape
      );
      CraftingManager.addShapelessAuto(
         new ItemStack(ModItems.weapon_mod_generic, 1, GunFactory.EnumModGeneric.BIGMT_DURA.ordinal()),
         OreDictManager.BIGMT.plate(),
         OreDictManager.BIGMT.plateCast(),
         ModItems.ducttape
      );
      CraftingManager.addShapelessAuto(
         new ItemStack(ModItems.weapon_mod_generic, 1, GunFactory.EnumModGeneric.BRONZE_DAMAGE.ordinal()),
         OreDictManager.BIGMT.mechanism(),
         OreDictManager.ANY_BISMOIDBRONZE.plateCast(),
         OreDictManager.ANY_BISMOIDBRONZE.plateCast(),
         OreDictManager.ANY_BISMOIDBRONZE.plateCast(),
         ModItems.ducttape
      );
      CraftingManager.addShapelessAuto(
         new ItemStack(ModItems.weapon_mod_generic, 1, GunFactory.EnumModGeneric.BRONZE_DURA.ordinal()),
         OreDictManager.BIGMT.plate(),
         OreDictManager.ANY_BISMOIDBRONZE.plateCast(),
         ModItems.ducttape
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.weapon_mod_special, 1, GunFactory.EnumModSpecial.SILENCER.ordinal()),
         "P",
         "B",
         "P",
         'P',
         OreDictManager.ANY_PLASTIC.ingot(),
         'B',
         OreDictManager.STEEL.lightBarrel()
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.weapon_mod_special, 1, GunFactory.EnumModSpecial.SCOPE.ordinal()),
         "SPS",
         "G G",
         "SPS",
         'P',
         OreDictManager.ANY_PLASTIC.ingot(),
         'S',
         OreDictManager.STEEL.plate(),
         'G',
         "paneGlass"
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.weapon_mod_special, 1, GunFactory.EnumModSpecial.SAW.ordinal()),
         "BBS",
         "BHS",
         'B',
         OreDictManager.STEEL.bolt(),
         'S',
         "stickWood",
         'H',
         OreDictManager.DURA.plate()
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.weapon_mod_special, 1, GunFactory.EnumModSpecial.SPEEDLOADER.ordinal()),
         " B ",
         "BSB",
         " B ",
         'B',
         OreDictManager.STEEL.bolt(),
         'S',
         OreDictManager.WEAPONSTEEL.plate()
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.weapon_mod_special, 1, GunFactory.EnumModSpecial.SLOWDOWN.ordinal()),
         " I ",
         " M ",
         "I I",
         'I',
         OreDictManager.WEAPONSTEEL.ingot(),
         'M',
         OreDictManager.WEAPONSTEEL.mechanism()
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.weapon_mod_special, 1, GunFactory.EnumModSpecial.SPEEDUP.ordinal()),
         "PIP",
         "WWW",
         "PIP",
         'P',
         OreDictManager.WEAPONSTEEL.plate(),
         'I',
         OreDictManager.GUNMETAL.ingot(),
         'W',
         OreDictManager.GOLD.wireDense()
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.weapon_mod_special, 1, GunFactory.EnumModSpecial.GREASEGUN.ordinal()),
         "BRM",
         "P G",
         'B',
         OreDictManager.WEAPONSTEEL.lightBarrel(),
         'R',
         OreDictManager.WEAPONSTEEL.lightReceiver(),
         'M',
         OreDictManager.WEAPONSTEEL.mechanism(),
         'P',
         OreDictManager.DURA.plate(),
         'G',
         OreDictManager.ANY_PLASTIC.grip()
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.weapon_mod_special, 1, GunFactory.EnumModSpecial.CHOKE.ordinal()),
         "P",
         "B",
         "P",
         'P',
         OreDictManager.WEAPONSTEEL.plate(),
         'B',
         OreDictManager.DURA.lightBarrel()
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.weapon_mod_special, 1, GunFactory.EnumModSpecial.FURNITURE_GREEN.ordinal()),
         "PDS",
         "  G",
         'P',
         OreDictManager.ANY_PLASTIC.ingot(),
         'D',
         "dyeGreen",
         'S',
         OreDictManager.ANY_PLASTIC.stock(),
         'G',
         OreDictManager.ANY_PLASTIC.grip()
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.weapon_mod_special, 1, GunFactory.EnumModSpecial.FURNITURE_BLACK.ordinal()),
         "PDS",
         "  G",
         'P',
         OreDictManager.ANY_PLASTIC.ingot(),
         'D',
         "dyeBlack",
         'S',
         OreDictManager.ANY_PLASTIC.stock(),
         'G',
         OreDictManager.ANY_PLASTIC.grip()
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.weapon_mod_special, 1, GunFactory.EnumModSpecial.SKIN_SATURNITE.ordinal()),
         "BRM",
         " P ",
         'B',
         OreDictManager.BIGMT.lightBarrel(),
         'R',
         OreDictManager.BIGMT.lightReceiver(),
         'M',
         OreDictManager.BIGMT.mechanism(),
         'P',
         OreDictManager.BIGMT.plate()
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.weapon_mod_special, 1, GunFactory.EnumModSpecial.STACK_MAG.ordinal()),
         "P P",
         "P P",
         "PMP",
         'P',
         OreDictManager.WEAPONSTEEL.plate(),
         'M',
         OreDictManager.BIGMT.mechanism()
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.weapon_mod_special, 1, GunFactory.EnumModSpecial.BAYONET.ordinal()),
         "  P",
         "BBB",
         'P',
         OreDictManager.STEEL.plate(),
         'B',
         OreDictManager.STEEL.bolt()
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.weapon_mod_special, 1, GunFactory.EnumModSpecial.LAS_SHOTGUN.ordinal()),
         "PPP",
         "RCR",
         "PPP",
         'P',
         OreDictManager.ANY_HARDPLASTIC.ingot(),
         'R',
         ModItems.crystal_redstone,
         'C',
         OreDictManager.DictFrame.fromOne(ModItems.circuit, ItemCircuit.EnumCircuitType.ADVANCED)
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.weapon_mod_special, 1, GunFactory.EnumModSpecial.LAS_CAPACITOR.ordinal()),
         "CCC",
         "PIP",
         'C',
         OreDictManager.DictFrame.fromOne(ModItems.circuit, ItemCircuit.EnumCircuitType.CAPACITOR_TANTALIUM),
         'P',
         OreDictManager.ANY_HARDPLASTIC.ingot(),
         'I',
         OreDictManager.DictFrame.fromOne(ModItems.circuit, ItemCircuit.EnumCircuitType.CHIP_BISMOID)
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.weapon_mod_special, 1, GunFactory.EnumModSpecial.LAS_AUTO.ordinal()),
         " C ",
         "RFR",
         " C ",
         'C',
         OreDictManager.DictFrame.fromOne(ModItems.circuit, ItemCircuit.EnumCircuitType.CHIP_BISMOID),
         'R',
         ModItems.crystal_redstone,
         'F',
         OreDictManager.ANY_BISMOIDBRONZE.heavyReceiver()
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.weapon_mod_special, 1, GunFactory.EnumModSpecial.DRILL_HSS.ordinal()),
         " IP",
         "IIM",
         " IP",
         'I',
         OreDictManager.DURA.ingot(),
         'P',
         OreDictManager.ANY_PLASTIC.ingot(),
         'M',
         OreDictManager.GUNMETAL.mechanism()
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.weapon_mod_special, 1, GunFactory.EnumModSpecial.DRILL_WEAPONSTEEL.ordinal()),
         " IP",
         "IIM",
         " IP",
         'I',
         OreDictManager.WEAPONSTEEL.ingot(),
         'P',
         OreDictManager.RUBBER.ingot(),
         'M',
         OreDictManager.GUNMETAL.mechanism()
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.weapon_mod_special, 1, GunFactory.EnumModSpecial.DRILL_TCALLOY.ordinal()),
         " IP",
         "IIM",
         " IP",
         'I',
         OreDictManager.ANY_RESISTANTALLOY.ingot(),
         'P',
         OreDictManager.RUBBER.ingot(),
         'M',
         OreDictManager.WEAPONSTEEL.mechanism()
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.weapon_mod_special, 1, GunFactory.EnumModSpecial.DRILL_SATURNITE.ordinal()),
         " IP",
         "IIM",
         " IP",
         'I',
         OreDictManager.BIGMT.ingot(),
         'P',
         OreDictManager.ANY_HARDPLASTIC.ingot(),
         'M',
         OreDictManager.WEAPONSTEEL.mechanism()
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.weapon_mod_special, 1, GunFactory.EnumModSpecial.ENGINE_DIESEL.ordinal()),
         "DSD",
         "PPP",
         "DSD",
         'D',
         OreDictManager.DURA.plate(),
         'P',
         ModItems.piston_selenium,
         'S',
         OreDictManager.STEEL.pipe()
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.weapon_mod_special, 1, GunFactory.EnumModSpecial.ENGINE_AVIATION.ordinal()),
         "DSD",
         "PPP",
         "DSD",
         'D',
         OreDictManager.DURA.plateCast(),
         'P',
         ModItems.piston_selenium,
         'S',
         OreDictManager.GUNMETAL.mechanism()
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.weapon_mod_special, 1, GunFactory.EnumModSpecial.ENGINE_ELECTRIC.ordinal()),
         "DSD",
         "PPP",
         "DSD",
         'D',
         OreDictManager.ANY_PLASTIC.ingot(),
         'P',
         OreDictManager.GOLD.wireDense(),
         'S',
         new ItemStack(ModItems.battery_pack, 1, ItemBatteryPack.EnumBatteryPack.CAPACITOR_GOLD.ordinal())
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.weapon_mod_special, 1, GunFactory.EnumModSpecial.ENGINE_TURBO.ordinal()),
         "DSD",
         "PPP",
         "DSD",
         'D',
         OreDictManager.ANY_BISMOIDBRONZE.plateCast(),
         'P',
         ModItems.piston_selenium,
         'S',
         OreDictManager.WEAPONSTEEL.mechanism()
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.weapon_mod_special, 1, GunFactory.EnumModSpecial.MAGNET.ordinal()),
         "RGR",
         "GBG",
         "RGR",
         'R',
         OreDictManager.RUBBER.ingot(),
         'G',
         OreDictManager.GOLD.wireDense(),
         'B',
         OreDictManager.NB.block()
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.weapon_mod_special, 1, GunFactory.EnumModSpecial.SIFTER.ordinal()),
         "IGI",
         "IGI",
         'I',
         OreDictManager.DURA.ingot(),
         'G',
         ModBlocks.steel_grate
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.weapon_mod_special, 1, GunFactory.EnumModSpecial.CANISTERS.ordinal()),
         " R ",
         "CCC",
         "SSS",
         'R',
         OreDictManager.RUBBER.pipe(),
         'C',
         ModItems.canister_empty,
         'S',
         OreDictManager.STEEL.plate()
      );
      CraftingManager.addShapelessAuto(
         OreDictManager.DictFrame.fromOne(ModItems.ammo_secret, GunFactory.EnumAmmoSecret.M44_EQUESTRIAN, 6),
         OreDictManager.DictFrame.fromOne(ModItems.ammo_standard, GunFactory.EnumAmmo.M44_JHP),
         OreDictManager.DictFrame.fromOne(ModItems.item_secret, ItemEnums.EnumSecretType.SELENIUM_STEEL)
      );
      CraftingManager.addShapelessAuto(
         OreDictManager.DictFrame.fromOne(ModItems.ammo_secret, GunFactory.EnumAmmoSecret.G12_EQUESTRIAN, 6),
         OreDictManager.DictFrame.fromOne(ModItems.ammo_standard, GunFactory.EnumAmmo.G12),
         OreDictManager.DictFrame.fromOne(ModItems.item_secret, ItemEnums.EnumSecretType.SELENIUM_STEEL)
      );
      CraftingManager.addShapelessAuto(
         OreDictManager.DictFrame.fromOne(ModItems.ammo_secret, GunFactory.EnumAmmoSecret.BMG50_EQUESTRIAN, 6),
         OreDictManager.DictFrame.fromOne(ModItems.ammo_standard, GunFactory.EnumAmmo.BMG50_FMJ),
         OreDictManager.DictFrame.fromOne(ModItems.item_secret, ItemEnums.EnumSecretType.SELENIUM_STEEL)
      );
      CraftingManager.addShapelessAuto(
         new ItemStack(ModItems.missile_taint, 1), ModItems.missile_assembly, Fluids.WATZ.getDict(1000), ModItems.powder_spark_mix, ModItems.powder_magic
      );
      CraftingManager.addShapelessAuto(
         new ItemStack(ModItems.missile_micro, 1),
         ModItems.missile_assembly,
         ModItems.ducttape,
         OreDictManager.DictFrame.fromOne(ModItems.ammo_standard, GunFactory.EnumAmmo.NUKE_HIGH)
      );
      CraftingManager.addShapelessAuto(
         new ItemStack(ModItems.missile_bhole, 1),
         ModItems.missile_assembly,
         ModItems.ducttape,
         ModItems.black_hole,
         OreDictManager.DictFrame.fromOne(ModItems.circuit, ItemCircuit.EnumCircuitType.CONTROLLER_ADVANCED)
      );
      CraftingManager.addShapelessAuto(
         new ItemStack(ModItems.missile_schrabidium, 1),
         ModItems.missile_assembly,
         ModItems.ducttape,
         ModItems.cell_anti_schrabidium,
         OreDictManager.DictFrame.fromOne(ModItems.circuit, ItemCircuit.EnumCircuitType.QUANTUM)
      );
      CraftingManager.addShapelessAuto(new ItemStack(ModItems.missile_emp, 1), ModItems.missile_assembly, ModItems.ducttape, ModBlocks.emp_bomb);
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.mp_stability_10_flat, 1), "PSP", "P P", 'P', OreDictManager.STEEL.plate(), 'S', ModBlocks.steel_scaffold
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.mp_stability_10_cruise, 1),
         "ASA",
         " S ",
         "PSP",
         'A',
         OreDictManager.TI.plate(),
         'P',
         OreDictManager.STEEL.plate(),
         'S',
         ModBlocks.steel_scaffold
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.mp_stability_10_space, 1),
         "ASA",
         "PSP",
         'A',
         OreDictManager.AL.plate(),
         'P',
         OreDictManager.STEEL.ingot(),
         'S',
         ModBlocks.steel_scaffold
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.mp_stability_15_flat, 1),
         "ASA",
         "PSP",
         'A',
         OreDictManager.AL.plate(),
         'P',
         OreDictManager.STEEL.plate(),
         'S',
         ModBlocks.steel_scaffold
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.mp_stability_15_thin, 1),
         "A A",
         "PSP",
         "PSP",
         'A',
         OreDictManager.AL.plate(),
         'P',
         OreDictManager.STEEL.plate(),
         'S',
         ModBlocks.steel_scaffold
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.mp_thruster_15_balefire_large_rad, 1),
         "CCC",
         "CTC",
         "CCC",
         'C',
         OreDictManager.CU.plateCast(),
         'T',
         ModItems.mp_thruster_15_balefire_large
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.mp_fuselage_10_kerosene_insulation, 1),
         "CCC",
         "CTC",
         "CCC",
         'C',
         OreDictManager.ANY_RUBBER.ingot(),
         'T',
         ModItems.mp_fuselage_10_kerosene
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.mp_fuselage_10_long_kerosene_insulation, 1),
         "CCC",
         "CTC",
         "CCC",
         'C',
         OreDictManager.ANY_RUBBER.ingot(),
         'T',
         ModItems.mp_fuselage_10_long_kerosene
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.mp_fuselage_15_kerosene_insulation, 1),
         "CCC",
         "CTC",
         "CCC",
         'C',
         OreDictManager.ANY_RUBBER.ingot(),
         'T',
         ModItems.mp_fuselage_15_kerosene
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.mp_fuselage_10_solid_insulation, 1),
         "CCC",
         "CTC",
         "CCC",
         'C',
         OreDictManager.ANY_RUBBER.ingot(),
         'T',
         ModItems.mp_fuselage_10_solid
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.mp_fuselage_10_long_solid_insulation, 1),
         "CCC",
         "CTC",
         "CCC",
         'C',
         OreDictManager.ANY_RUBBER.ingot(),
         'T',
         ModItems.mp_fuselage_10_long_solid
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.mp_fuselage_15_solid_insulation, 1),
         "CCC",
         "CTC",
         "CCC",
         'C',
         OreDictManager.ANY_RUBBER.ingot(),
         'T',
         ModItems.mp_fuselage_15_solid
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.mp_fuselage_15_solid_desh, 1), "CCC", "CTC", "CCC", 'C', OreDictManager.DESH.ingot(), 'T', ModItems.mp_fuselage_15_solid
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.mp_fuselage_10_kerosene_metal, 1),
         "ICI",
         "CTC",
         "ICI",
         'C',
         OreDictManager.STEEL.plate(),
         'I',
         OreDictManager.IRON.plate(),
         'T',
         ModItems.mp_fuselage_10_kerosene
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.mp_fuselage_10_long_kerosene_metal, 1),
         "ICI",
         "CTC",
         "ICI",
         'C',
         OreDictManager.STEEL.plate(),
         'I',
         OreDictManager.IRON.plate(),
         'T',
         ModItems.mp_fuselage_10_long_kerosene
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.mp_fuselage_15_kerosene_metal, 1),
         "ICI",
         "CTC",
         "ICI",
         'C',
         OreDictManager.STEEL.plate(),
         'I',
         OreDictManager.IRON.plate(),
         'T',
         ModItems.mp_fuselage_15_kerosene
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.mp_warhead_15_boxcar, 1),
         "SNS",
         "CBC",
         "SFS",
         'S',
         OreDictManager.STAR.ingot(),
         'N',
         ModBlocks.det_nuke,
         'C',
         OreDictManager.DictFrame.fromOne(ModItems.circuit, ItemCircuit.EnumCircuitType.ADVANCED),
         'B',
         ModBlocks.boxcar,
         'F',
         Fluids.TRITIUM.getDict(16000)
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.mp_chip_1, 1),
         "P",
         "C",
         "S",
         'P',
         OreDictManager.ANY_RUBBER.ingot(),
         'C',
         OreDictManager.DictFrame.fromOne(ModItems.circuit, ItemCircuit.EnumCircuitType.VACUUM_TUBE),
         'S',
         ModBlocks.steel_scaffold
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.mp_chip_2, 1),
         "P",
         "C",
         "S",
         'P',
         OreDictManager.ANY_RUBBER.ingot(),
         'C',
         OreDictManager.DictFrame.fromOne(ModItems.circuit, ItemCircuit.EnumCircuitType.ANALOG),
         'S',
         ModBlocks.steel_scaffold
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.mp_chip_3, 1),
         "P",
         "C",
         "S",
         'P',
         OreDictManager.ANY_RUBBER.ingot(),
         'C',
         OreDictManager.DictFrame.fromOne(ModItems.circuit, ItemCircuit.EnumCircuitType.BASIC),
         'S',
         ModBlocks.steel_scaffold
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.mp_chip_4, 1),
         "P",
         "C",
         "S",
         'P',
         OreDictManager.ANY_RUBBER.ingot(),
         'C',
         OreDictManager.DictFrame.fromOne(ModItems.circuit, ItemCircuit.EnumCircuitType.ADVANCED),
         'S',
         ModBlocks.steel_scaffold
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.mp_chip_5, 1),
         "P",
         "C",
         "S",
         'P',
         OreDictManager.ANY_RUBBER.ingot(),
         'C',
         OreDictManager.DictFrame.fromOne(ModItems.circuit, ItemCircuit.EnumCircuitType.BISMOID),
         'S',
         ModBlocks.steel_scaffold
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModBlocks.turret_sentry, 1),
         "PPL",
         " MD",
         " SC",
         'P',
         OreDictManager.STEEL.plate(),
         'M',
         ModItems.motor,
         'L',
         OreDictManager.GUNMETAL.mechanism(),
         'S',
         ModBlocks.steel_scaffold,
         'C',
         OreDictManager.DictFrame.fromOne(ModItems.circuit, ItemCircuit.EnumCircuitType.BASIC),
         'D',
         ModItems.crt_display
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.gun_b92),
         "DDD",
         "SSC",
         "  R",
         'D',
         ModItems.plate_dineutronium,
         'S',
         OreDictManager.STAR.ingot(),
         'C',
         OreDictManager.DictFrame.fromOne(ModItems.circuit, ItemCircuit.EnumCircuitType.BISMOID),
         'R',
         ModItems.gun_lasrifle
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.gun_b92_ammo, 1),
         "PSP",
         "ESE",
         "PSP",
         'P',
         OreDictManager.STEEL.plate(),
         'S',
         OreDictManager.STAR.ingot(),
         'E',
         ModItems.powder_spark_mix
      );
      CraftingManager.addShapelessAuto(
         new ItemStack(ModItems.weaponized_starblaster_cell, 1),
         new ItemStack(ModItems.fluid_tank_full, 1, Fluids.PEROXIDE.getID()),
         GunB92Cell.getFullCell(),
         OreDictManager.CU.wireFine()
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.gun_fireext, 1), "HB", " T", 'H', OreDictManager.STEEL.pipe(), 'B', OreDictManager.STEEL.bolt(), 'T', ModItems.tank_steel
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.assembly_nuke, 1),
         " WP",
         "SEP",
         " WP",
         'W',
         OreDictManager.GOLD.wireFine(),
         'P',
         OreDictManager.WEAPONSTEEL.plate(),
         'S',
         OreDictManager.WEAPONSTEEL.shell(),
         'E',
         ModItems.ball_tatb
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.ammo_shell, 4),
         " T ",
         "GHG",
         "CCC",
         'T',
         ModBlocks.tnt,
         'G',
         Items.gunpowder,
         'H',
         OreDictManager.STEEL.shell(),
         'C',
         OreDictManager.CU.ingot()
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.ammo_shell, 4),
         " T ",
         "GHG",
         "CCC",
         'T',
         ModBlocks.tnt,
         'G',
         ModItems.ballistite,
         'H',
         OreDictManager.STEEL.shell(),
         'C',
         OreDictManager.CU.ingot()
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.ammo_shell, 6),
         " T ",
         "GHG",
         "CCC",
         'T',
         ModBlocks.tnt,
         'G',
         ModItems.cordite,
         'H',
         OreDictManager.STEEL.shell(),
         'C',
         OreDictManager.CU.ingot()
      );
      CraftingManager.addRecipeAuto(
         ModItems.ammo_shell.stackFromEnum(4, ItemAmmoEnums.Ammo240Shell.EXPLOSIVE),
         " T ",
         "GHG",
         "CCC",
         'T',
         OreDictManager.ANY_PLASTICEXPLOSIVE.ingot(),
         'G',
         Items.gunpowder,
         'H',
         OreDictManager.STEEL.shell(),
         'C',
         OreDictManager.CU.ingot()
      );
      CraftingManager.addRecipeAuto(
         ModItems.ammo_shell.stackFromEnum(4, ItemAmmoEnums.Ammo240Shell.EXPLOSIVE),
         " T ",
         "GHG",
         "CCC",
         'T',
         OreDictManager.ANY_PLASTICEXPLOSIVE.ingot(),
         'G',
         ModItems.ballistite,
         'H',
         OreDictManager.STEEL.shell(),
         'C',
         OreDictManager.CU.ingot()
      );
      CraftingManager.addRecipeAuto(
         ModItems.ammo_shell.stackFromEnum(6, ItemAmmoEnums.Ammo240Shell.EXPLOSIVE),
         " T ",
         "GHG",
         "CCC",
         'T',
         OreDictManager.ANY_PLASTICEXPLOSIVE.ingot(),
         'G',
         ModItems.cordite,
         'H',
         OreDictManager.STEEL.shell(),
         'C',
         OreDictManager.CU.ingot()
      );
      CraftingManager.addRecipeAuto(
         ModItems.ammo_shell.stackFromEnum(4, ItemAmmoEnums.Ammo240Shell.APFSDS_T),
         " I ",
         "GIG",
         "CCC",
         'I',
         OreDictManager.W.ingot(),
         'G',
         Items.gunpowder,
         'C',
         OreDictManager.CU.ingot()
      );
      CraftingManager.addRecipeAuto(
         ModItems.ammo_shell.stackFromEnum(4, ItemAmmoEnums.Ammo240Shell.APFSDS_T),
         " I ",
         "GIG",
         "CCC",
         'I',
         OreDictManager.W.ingot(),
         'G',
         ModItems.ballistite,
         'C',
         OreDictManager.CU.ingot()
      );
      CraftingManager.addRecipeAuto(
         ModItems.ammo_shell.stackFromEnum(6, ItemAmmoEnums.Ammo240Shell.APFSDS_T),
         " I ",
         "GIG",
         "CCC",
         'I',
         OreDictManager.W.ingot(),
         'G',
         ModItems.cordite,
         'C',
         OreDictManager.CU.ingot()
      );
      CraftingManager.addRecipeAuto(
         ModItems.ammo_shell.stackFromEnum(4, ItemAmmoEnums.Ammo240Shell.APFSDS_DU),
         " I ",
         "GIG",
         "CCC",
         'I',
         OreDictManager.U238.ingot(),
         'G',
         Items.gunpowder,
         'C',
         OreDictManager.CU.ingot()
      );
      CraftingManager.addRecipeAuto(
         ModItems.ammo_shell.stackFromEnum(4, ItemAmmoEnums.Ammo240Shell.APFSDS_DU),
         " I ",
         "GIG",
         "CCC",
         'I',
         OreDictManager.U238.ingot(),
         'G',
         ModItems.ballistite,
         'C',
         OreDictManager.CU.ingot()
      );
      CraftingManager.addRecipeAuto(
         ModItems.ammo_shell.stackFromEnum(6, ItemAmmoEnums.Ammo240Shell.APFSDS_DU),
         " I ",
         "GIG",
         "CCC",
         'I',
         OreDictManager.U238.ingot(),
         'G',
         ModItems.cordite,
         'C',
         OreDictManager.CU.ingot()
      );
      CraftingManager.addRecipeAuto(
         ModItems.ammo_shell.stackFromEnum(ItemAmmoEnums.Ammo240Shell.W9),
         " P ",
         "NSN",
         " P ",
         'P',
         OreDictManager.PU239.nugget(),
         'N',
         ModItems.neutron_reflector,
         'S',
         ModItems.ammo_shell.stackFromEnum(ItemAmmoEnums.Ammo240Shell.EXPLOSIVE)
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.ammo_arty, 1, 0), "CIC", "CSC", "CCC", 'C', ModItems.cordite, 'I', OreDictManager.IRON.block(), 'S', OreDictManager.CU.shell()
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.ammo_arty, 1, 1), " D ", "DSD", " D ", 'D', ModItems.ball_dynamite, 'S', new ItemStack(ModItems.ammo_arty, 1, 0)
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.ammo_arty, 1, 2), "TTT", "TST", "TTT", 'T', ModItems.ball_tnt, 'S', new ItemStack(ModItems.ammo_arty, 1, 0)
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.ammo_arty, 1, 5), "D", "S", "D", 'D', OreDictManager.P_WHITE.ingot(), 'S', new ItemStack(ModItems.ammo_arty, 1, 0)
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.ammo_arty, 1, 7),
         "DSD",
         "SCS",
         "DSD",
         'D',
         OreDictManager.P_WHITE.ingot(),
         'S',
         new ItemStack(ModItems.ammo_arty, 1, 5),
         'C',
         ModBlocks.det_cord
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.ammo_arty, 1, 3),
         " P ",
         "NSN",
         " P ",
         'P',
         OreDictManager.PU239.nugget(),
         'N',
         ModItems.neutron_reflector,
         'S',
         new ItemStack(ModItems.ammo_arty, 1, 0)
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.ammo_arty, 1, 6),
         "DSD",
         "SCS",
         "DSD",
         'D',
         ModItems.neutron_reflector,
         'S',
         new ItemStack(ModItems.ammo_arty, 1, 3),
         'C',
         ModBlocks.det_cord
      );
      CraftingManager.addShapelessAuto(
         new ItemStack(ModItems.ammo_arty, 1, 4),
         new ItemStack(ModItems.ammo_arty, 1, 2),
         ModItems.boy_bullet,
         ModItems.boy_target,
         ModItems.boy_shielding,
         OreDictManager.DictFrame.fromOne(ModItems.circuit, ItemCircuit.EnumCircuitType.CONTROLLER),
         ModItems.ducttape
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.ammo_arty, 1, 8), " I ", " S ", "CCC", 'C', ModItems.cordite, 'I', ModItems.sphere_steel, 'S', OreDictManager.CU.shell()
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.ammo_fireext, 1),
         " P ",
         "BDB",
         " P ",
         'P',
         OreDictManager.STEEL.plate(),
         'B',
         OreDictManager.STEEL.bolt(),
         'D',
         new ItemStack(ModItems.fluid_tank_full, 1, Fluids.WATER.getID())
      );
      CraftingManager.addRecipeAuto(
         ModItems.ammo_fireext.stackFromEnum(ItemAmmoEnums.AmmoFireExt.FOAM), " N ", "NFN", " N ", 'N', OreDictManager.KNO.dust(), 'F', ModItems.ammo_fireext
      );
      CraftingManager.addRecipeAuto(
         ModItems.ammo_fireext.stackFromEnum(ItemAmmoEnums.AmmoFireExt.SAND),
         "NNN",
         "NFN",
         "NNN",
         'N',
         new ItemStack(ModBlocks.sand_mix, 1, BlockNTMSand.EnumSandType.BORON.ordinal()),
         'F',
         ModItems.ammo_fireext
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.disperser_canister_empty, 4), " P ", "PGP", " P ", 'P', OreDictManager.ANY_HARDPLASTIC.ingot(), 'G', ModBlocks.glass_boron
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.grenade_shell, 4, ItemGrenadeShell.EnumGrenadeShell.FRAG.ordinal()),
         "B",
         "P",
         "S",
         'B',
         OreDictManager.STEEL.bolt(),
         'P',
         OreDictManager.AL.plate(),
         'S',
         OreDictManager.STEEL.shell()
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.grenade_shell, 4, ItemGrenadeShell.EnumGrenadeShell.STICK.ordinal()),
         "S",
         "B",
         "W",
         'B',
         OreDictManager.STEEL.bolt(),
         'S',
         OreDictManager.STEEL.shell(),
         'W',
         "plankWood"
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.grenade_shell, 4, ItemGrenadeShell.EnumGrenadeShell.TECH.ordinal()),
         "C",
         "M",
         "S",
         'C',
         OreDictManager.DictFrame.fromOne(ModItems.circuit, ItemCircuit.EnumCircuitType.BASIC),
         'M',
         OreDictManager.WEAPONSTEEL.mechanism(),
         'S',
         OreDictManager.WEAPONSTEEL.shell()
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.grenade_shell, 2, ItemGrenadeShell.EnumGrenadeShell.NUKE.ordinal()),
         " S ",
         "CMC",
         " S ",
         'C',
         OreDictManager.DictFrame.fromOne(ModItems.circuit, ItemCircuit.EnumCircuitType.ADVANCED),
         'M',
         OreDictManager.WEAPONSTEEL.mechanism(),
         'S',
         OreDictManager.WEAPONSTEEL.shell()
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.grenade_fuze, 4, ItemGrenadeFuze.EnumGrenadeFuze.S3.ordinal()),
         "S",
         "F",
         'S',
         OreDictManager.STEEL.bolt(),
         'F',
         ModItems.safety_fuse
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.grenade_fuze, 4, ItemGrenadeFuze.EnumGrenadeFuze.S7.ordinal()),
         "S",
         "F",
         "F",
         'S',
         OreDictManager.STEEL.bolt(),
         'F',
         ModItems.safety_fuse
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.grenade_fuze, 4, ItemGrenadeFuze.EnumGrenadeFuze.S15.ordinal()),
         " S ",
         " F ",
         "FFF",
         'S',
         OreDictManager.STEEL.bolt(),
         'F',
         ModItems.safety_fuse
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.grenade_fuze, 4, ItemGrenadeFuze.EnumGrenadeFuze.IMPACT.ordinal()),
         "C",
         "S",
         "F",
         'C',
         OreDictManager.ANY_SMOKELESS.dust(),
         'S',
         OreDictManager.STEEL.bolt(),
         'F',
         ModItems.safety_fuse
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.grenade_fuze, 4, ItemGrenadeFuze.EnumGrenadeFuze.AIRBURST.ordinal()),
         "C",
         "S",
         "F",
         'C',
         OreDictManager.DictFrame.fromOne(ModItems.circuit, ItemCircuit.EnumCircuitType.VACUUM_TUBE),
         'S',
         OreDictManager.STEEL.bolt(),
         'F',
         ModItems.safety_fuse
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.grenade_filling, 4, ItemGrenadeFilling.EnumGrenadeFilling.POWDER.ordinal()),
         "F",
         "I",
         "F",
         'F',
         Items.gunpowder,
         'I',
         ModItems.plate_polymer
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.grenade_filling, 4, ItemGrenadeFilling.EnumGrenadeFilling.HE.ordinal()),
         "F",
         "I",
         "F",
         'F',
         ModItems.ball_dynamite,
         'I',
         ModItems.plate_polymer
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.grenade_filling, 4, ItemGrenadeFilling.EnumGrenadeFilling.DEMO.ordinal()),
         "F",
         "I",
         "F",
         'F',
         OreDictManager.ANY_HIGHEXPLOSIVE.ingot(),
         'I',
         ModItems.plate_polymer
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.grenade_filling, 4, ItemGrenadeFilling.EnumGrenadeFilling.INC.ordinal()),
         "F",
         "I",
         "F",
         'F',
         OreDictManager.P_RED.dust(),
         'I',
         ModItems.plate_polymer
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.grenade_filling, 4, ItemGrenadeFilling.EnumGrenadeFilling.WP.ordinal()),
         "F",
         "I",
         "F",
         'F',
         OreDictManager.P_WHITE.ingot(),
         'I',
         ModItems.plate_polymer
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.grenade_filling, 4, ItemGrenadeFilling.EnumGrenadeFilling.CLUSTER.ordinal()),
         "F",
         "I",
         "F",
         'F',
         ModItems.pellet_cluster,
         'I',
         ModItems.plate_polymer
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.grenade_filling, 1, ItemGrenadeFilling.EnumGrenadeFilling.CLUSTER_HEAVY.ordinal()),
         "F",
         "I",
         "F",
         'F',
         ModItems.pellet_cluster,
         'I',
         OreDictManager.WEAPONSTEEL.plate()
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.grenade_filling, 4, ItemGrenadeFilling.EnumGrenadeFilling.EMP.ordinal()),
         " C ",
         "KWK",
         'C',
         OreDictManager.DictFrame.fromOne(ModItems.circuit, ItemCircuit.EnumCircuitType.BASIC),
         'K',
         ModItems.coil_gold,
         'W',
         OreDictManager.WEAPONSTEEL.plate()
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.grenade_filling, 4, ItemGrenadeFilling.EnumGrenadeFilling.PLASMA.ordinal()),
         " C ",
         "KWK",
         'C',
         OreDictManager.DictFrame.fromOne(ModItems.circuit, ItemCircuit.EnumCircuitType.CAPACITOR_BOARD),
         'K',
         ModItems.cell_tritium,
         'W',
         OreDictManager.WEAPONSTEEL.plate()
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.grenade_filling, 4, ItemGrenadeFilling.EnumGrenadeFilling.LASER.ordinal()),
         " C ",
         "KWK",
         'C',
         OreDictManager.DictFrame.fromOne(ModItems.circuit, ItemCircuit.EnumCircuitType.ATOMIC_CLOCK),
         'K',
         ModItems.crystal_redstone,
         'W',
         OreDictManager.WEAPONSTEEL.plate()
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.grenade_filling, 1, ItemGrenadeFilling.EnumGrenadeFilling.NUCLEAR.ordinal()),
         " T ",
         "CPC",
         " T ",
         'T',
         ModItems.ball_tatb,
         'C',
         OreDictManager.WEAPONSTEEL.plate(),
         'P',
         OreDictManager.PU239.nugget()
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.grenade_filling, 1, ItemGrenadeFilling.EnumGrenadeFilling.NUCLEAR_DEMO.ordinal()),
         "TPT",
         "CPC",
         "TPT",
         'T',
         ModItems.ball_tatb,
         'C',
         ModItems.neutron_reflector,
         'P',
         OreDictManager.PU239.nugget()
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.grenade_filling, 1, ItemGrenadeFilling.EnumGrenadeFilling.SCHRAB.ordinal()),
         "BCB",
         "TST",
         "BCB",
         'B',
         OreDictManager.CMB.plateCast(),
         'C',
         OreDictManager.DictFrame.fromOne(ModItems.circuit, ItemCircuit.EnumCircuitType.CONTROLLER),
         'T',
         ModItems.ball_tatb,
         'S',
         ModItems.cell_sas3
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.grenade_extra, 1, ItemGrenadeExtra.EnumGrenadeExtra.GLUE.ordinal()),
         " P ",
         "PSP",
         " P ",
         'P',
         Items.paper,
         'S',
         Items.slime_ball
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.grenade_extra, 1, ItemGrenadeExtra.EnumGrenadeExtra.PROXY_FUZE.ordinal()),
         "C",
         "F",
         'C',
         OreDictManager.DictFrame.fromOne(ModItems.circuit, ItemCircuit.EnumCircuitType.CHIP),
         'F',
         ModItems.safety_fuse
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.grenade_extra, 1, ItemGrenadeExtra.EnumGrenadeExtra.FRAG_SLEEVE.ordinal()),
         "BBB",
         " T ",
         "BBB",
         'B',
         OreDictManager.STEEL.bolt(),
         'T',
         ModItems.ducttape
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.stick_dynamite, 4), " S ", "PDP", "PDP", 'S', ModItems.safety_fuse, 'P', Items.paper, 'D', ModItems.ball_dynamite
      );
      CraftingManager.addShapelessAuto(
         new ItemStack(ModItems.stick_dynamite_fishing, 1),
         ModItems.stick_dynamite,
         ModItems.stick_dynamite,
         ModItems.stick_dynamite,
         Items.paper,
         OreDictManager.ANY_TAR.any()
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.stick_tnt, 4), " S ", "PDP", "PDP", 'S', ModBlocks.det_cord, 'P', Items.paper, 'D', ModItems.ball_tnt
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.stick_semtex, 4), " S ", "PDP", "PDP", 'S', ModBlocks.det_cord, 'P', Items.paper, 'D', ModItems.ingot_semtex
      );
      CraftingManager.addRecipeAuto(new ItemStack(ModItems.stick_c4, 4), " S ", "PDP", "PDP", 'S', ModBlocks.det_cord, 'P', Items.paper, 'D', ModItems.ingot_c4);
      CraftingManager.addRecipeAuto(new ItemStack(ModBlocks.dynamite, 1), "DDD", "DSD", "DDD", 'D', ModItems.stick_dynamite, 'S', ModItems.safety_fuse);
      CraftingManager.addRecipeAuto(new ItemStack(ModBlocks.tnt, 1), "DDD", "DSD", "DDD", 'D', ModItems.stick_tnt, 'S', ModItems.safety_fuse);
      CraftingManager.addRecipeAuto(new ItemStack(ModBlocks.semtex, 1), "DDD", "DSD", "DDD", 'D', ModItems.stick_semtex, 'S', ModItems.safety_fuse);
      CraftingManager.addRecipeAuto(new ItemStack(ModBlocks.c4, 1), "DDD", "DSD", "DDD", 'D', ModItems.stick_c4, 'S', ModItems.safety_fuse);
      CraftingManager.addRecipeAuto(
         new ItemStack(ModBlocks.fissure_bomb, 1),
         "SUS",
         "RPR",
         "SUS",
         'S',
         ModBlocks.semtex,
         'U',
         OreDictManager.U238.block(),
         'R',
         OreDictManager.TA.ingot(),
         'P',
         OreDictManager.PU239.billet()
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModBlocks.mine_ap, 4),
         "I",
         "C",
         "S",
         'I',
         ModItems.plate_polymer,
         'C',
         OreDictManager.ANY_SMOKELESS.dust(),
         'S',
         OreDictManager.STEEL.ingot()
      );
      CraftingManager.addRecipeAuto(new ItemStack(ModBlocks.mine_shrap, 1), "L", "M", 'M', ModBlocks.mine_ap, 'L', ModItems.pellet_buckshot);
      CraftingManager.addRecipeAuto(
         new ItemStack(ModBlocks.mine_he, 1),
         " C ",
         "PTP",
         'C',
         OreDictManager.DictFrame.fromOne(ModItems.circuit, ItemCircuit.EnumCircuitType.BASIC),
         'P',
         OreDictManager.STEEL.plate(),
         'T',
         OreDictManager.ANY_HIGHEXPLOSIVE.ingot()
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModBlocks.mine_fat, 1),
         "CDN",
         'C',
         OreDictManager.DictFrame.fromOne(ModItems.circuit, ItemCircuit.EnumCircuitType.ANALOG),
         'D',
         ModItems.ducttape,
         'N',
         OreDictManager.DictFrame.fromOne(ModItems.ammo_standard, GunFactory.EnumAmmo.NUKE_DEMO)
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.n2_charge, 1), " D ", "ERE", " D ", 'D', ModItems.ducttape, 'E', ModBlocks.det_charge, 'R', OreDictManager.REDSTONE.block()
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.battery_spark, 1),
         " W ",
         "DSD",
         "DSD",
         'W',
         OreDictManager.MAGTUNG.wireDense(),
         'D',
         ModItems.plate_dineutronium,
         'S',
         ModItems.powder_spark_mix
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.battery_trixite, 1),
         " W ",
         "DSD",
         "DTD",
         'W',
         OreDictManager.MAGTUNG.wireDense(),
         'D',
         OreDictManager.BIGMT.plateCast(),
         'S',
         ModItems.powder_power,
         'T',
         ModItems.crystal_trixite
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.battery_trixite, 1),
         " W ",
         "DTD",
         "DSD",
         'W',
         OreDictManager.MAGTUNG.wireDense(),
         'D',
         OreDictManager.BIGMT.plateCast(),
         'S',
         ModItems.powder_power,
         'T',
         ModItems.crystal_trixite
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.custom_tnt, 1),
         " C ",
         "TIT",
         "TIT",
         'C',
         OreDictManager.CU.plate(),
         'I',
         OreDictManager.IRON.plate(),
         'T',
         OreDictManager.ANY_HIGHEXPLOSIVE.ingot()
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.custom_nuke, 1),
         " C ",
         "LUL",
         "LUL",
         'C',
         OreDictManager.CU.plate(),
         'L',
         OreDictManager.PB.plate(),
         'U',
         OreDictManager.U235.ingot()
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.custom_hydro, 1),
         " C ",
         "LTL",
         "LIL",
         'C',
         OreDictManager.CU.plate(),
         'L',
         OreDictManager.PB.plate(),
         'I',
         OreDictManager.IRON.plate(),
         'T',
         ModItems.cell_tritium
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.custom_amat, 1),
         " C ",
         "MMM",
         "AAA",
         'C',
         OreDictManager.CU.plate(),
         'A',
         OreDictManager.AL.plate(),
         'M',
         ModItems.cell_antimatter
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.custom_dirty, 1),
         " C ",
         "WLW",
         "WLW",
         'C',
         OreDictManager.CU.plate(),
         'L',
         OreDictManager.PB.plate(),
         'W',
         ModItems.nuclear_waste
      );
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.custom_schrab, 1),
         " C ",
         "LUL",
         "LUL",
         'C',
         OreDictManager.CU.plate(),
         'L',
         OreDictManager.PB.plate(),
         'U',
         OreDictManager.SA326.ingot()
      );
      CraftingManager.addRecipeAuto(new ItemStack(ModBlocks.lamp_demon, 1), " D ", "S S", 'D', ModItems.demon_core_closed, 'S', OreDictManager.STEEL.ingot());
      CraftingManager.addRecipeAuto(
         new ItemStack(ModItems.crucible, 1, 3),
         "MEM",
         "YDY",
         "YCY",
         'M',
         ModItems.ingot_meteorite_forged,
         'E',
         OreDictManager.EUPH.ingot(),
         'Y',
         ModItems.billet_yharonite,
         'D',
         ModItems.demon_core_closed,
         'C',
         ModItems.ingot_chainsteel
      );
   }
}

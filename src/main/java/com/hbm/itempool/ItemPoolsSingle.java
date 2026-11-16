package com.hbm.itempool;

import com.hbm.blocks.ModBlocks;
import com.hbm.items.ModItems;
import com.hbm.items.machine.ItemCircuit;
import com.hbm.items.weapon.grenade.ItemGrenadeExtra;
import com.hbm.items.weapon.grenade.ItemGrenadeFilling;
import com.hbm.items.weapon.grenade.ItemGrenadeFuze;
import com.hbm.items.weapon.grenade.ItemGrenadeShell;
import com.hbm.items.weapon.grenade.ItemGrenadeUniversal;
import com.hbm.items.weapon.sedna.factory.GunFactory;
import com.hbm.lib.HbmChestContents;
import net.minecraft.init.Items;
import net.minecraft.util.WeightedRandomChestContent;

public class ItemPoolsSingle {
   public static final String POOL_VAULT_RUSTY = "POOL_VAULT_RUSTY";
   public static final String POOL_VAULT_STANDARD = "POOL_VAULT_STANDARD";
   public static final String POOL_VAULT_REINFORCED = "POOL_VAULT_REINFORCED";
   public static final String POOL_VAULT_UNBREAKABLE = "POOL_VAULT_UNBREAKABLE";
   public static final String POOL_METEORITE_TREASURE = "POOL_METEORITE_TREASURE";
   public static final String POOL_BLUEPRINTS = "POOL_BLUEPRINTS";

   public static void init() {
      new ItemPool("POOL_VAULT_RUSTY") {
         {
            this.pool = new WeightedRandomChestContent[]{
               HbmChestContents.weighted(Items.gold_ingot, 0, 3, 14, 1),
               HbmChestContents.weighted(ModItems.gun_heavy_revolver, 0, 1, 1, 2),
               HbmChestContents.weighted(ModItems.pin, 0, 8, 8, 1),
               HbmChestContents.weighted(ModItems.gun_am180, 0, 1, 1, 1),
               HbmChestContents.weighted(ModItems.bottle_quantum, 0, 1, 3, 1),
               HbmChestContents.weighted(ModItems.ingot_cobalt, 0, 4, 12, 1),
               HbmChestContents.weighted(ModItems.ammo_standard, GunFactory.EnumAmmo.BMG50_FMJ.ordinal(), 24, 48, 1),
               HbmChestContents.weighted(ModItems.ammo_standard, GunFactory.EnumAmmo.P9_JHP.ordinal(), 48, 64, 2),
               HbmChestContents.weighted(ModItems.circuit, ItemCircuit.EnumCircuitType.CHIP.ordinal(), 3, 6, 1),
               HbmChestContents.weighted(ModItems.gas_mask_m65, 0, 1, 1, 1),
               HbmChestContents.weighted(
                  ItemGrenadeUniversal.make(
                     ItemGrenadeShell.EnumGrenadeShell.FRAG, ItemGrenadeFilling.EnumGrenadeFilling.HE, ItemGrenadeFuze.EnumGrenadeFuze.S3
                  ),
                  1,
                  1,
                  1
               ),
               HbmChestContents.weighted(
                  ItemGrenadeUniversal.make(
                     ItemGrenadeShell.EnumGrenadeShell.FRAG, ItemGrenadeFilling.EnumGrenadeFilling.INC, ItemGrenadeFuze.EnumGrenadeFuze.S3
                  ),
                  1,
                  1,
                  1
               ),
               HbmChestContents.weighted(Items.diamond, 0, 1, 2, 1)
            };
         }
      };
      new ItemPool("POOL_VAULT_STANDARD") {
         {
            this.pool = new WeightedRandomChestContent[]{
               HbmChestContents.weighted(ModItems.ingot_desh, 0, 2, 6, 1),
               HbmChestContents.weighted(ModItems.powder_desh_mix, 0, 1, 5, 1),
               HbmChestContents.weighted(Items.diamond, 0, 3, 6, 1),
               HbmChestContents.weighted(ModItems.ammo_standard, GunFactory.EnumAmmo.NUKE_STANDARD.ordinal(), 1, 1, 1),
               HbmChestContents.weighted(ModItems.ammo_container, 0, 1, 1, 1),
               HbmChestContents.weighted(
                  ItemGrenadeUniversal.make(
                     ItemGrenadeShell.EnumGrenadeShell.NUKE, ItemGrenadeFilling.EnumGrenadeFilling.NUCLEAR, ItemGrenadeFuze.EnumGrenadeFuze.S7
                  ),
                  1,
                  1,
                  1
               ),
               HbmChestContents.weighted(
                  ItemGrenadeUniversal.make(
                     ItemGrenadeShell.EnumGrenadeShell.TECH, ItemGrenadeFilling.EnumGrenadeFilling.EMP, ItemGrenadeFuze.EnumGrenadeFuze.S3
                  ),
                  1,
                  6,
                  1
               ),
               HbmChestContents.weighted(ModItems.powder_yellowcake, 0, 16, 24, 1),
               HbmChestContents.weighted(ModItems.gun_uzi, 0, 1, 1, 1),
               HbmChestContents.weighted(ModItems.circuit, ItemCircuit.EnumCircuitType.VACUUM_TUBE.ordinal(), 12, 16, 1),
               HbmChestContents.weighted(ModItems.circuit, ItemCircuit.EnumCircuitType.CHIP.ordinal(), 2, 6, 1)
            };
         }
      };
      new ItemPool("POOL_VAULT_REINFORCED") {
         {
            this.pool = new WeightedRandomChestContent[]{
               HbmChestContents.weighted(ModItems.ingot_desh, 0, 6, 16, 1),
               HbmChestContents.weighted(ModItems.powder_power, 0, 1, 5, 1),
               HbmChestContents.weighted(ModItems.sat_chip, 0, 1, 1, 1),
               HbmChestContents.weighted(Items.diamond, 0, 5, 9, 1),
               HbmChestContents.weighted(ModItems.ammo_standard, GunFactory.EnumAmmo.NUKE_STANDARD.ordinal(), 1, 3, 1),
               HbmChestContents.weighted(ModItems.ammo_container, 0, 1, 4, 1),
               HbmChestContents.weighted(
                  ItemGrenadeUniversal.make(
                     ItemGrenadeShell.EnumGrenadeShell.NUKE, ItemGrenadeFilling.EnumGrenadeFilling.NUCLEAR, ItemGrenadeFuze.EnumGrenadeFuze.S7
                  ),
                  1,
                  2,
                  1
               ),
               HbmChestContents.weighted(
                  ItemGrenadeUniversal.make(
                     ItemGrenadeShell.EnumGrenadeShell.STICK,
                     ItemGrenadeFilling.EnumGrenadeFilling.HE,
                     ItemGrenadeFuze.EnumGrenadeFuze.IMPACT,
                     ItemGrenadeExtra.EnumGrenadeExtra.TRIPLEX
                  ),
                  1,
                  1,
                  1
               ),
               HbmChestContents.weighted(ModItems.powder_yellowcake, 0, 26, 42, 1),
               HbmChestContents.weighted(ModItems.gun_heavy_revolver, 0, 1, 1, 1),
               HbmChestContents.weighted(ModItems.circuit, ItemCircuit.EnumCircuitType.CHIP.ordinal(), 18, 32, 1),
               HbmChestContents.weighted(ModItems.circuit, ItemCircuit.EnumCircuitType.BASIC.ordinal(), 6, 12, 1)
            };
         }
      };
      new ItemPool("POOL_VAULT_UNBREAKABLE") {
         {
            this.pool = new WeightedRandomChestContent[]{
               HbmChestContents.weighted(ModItems.ammo_container, 0, 3, 6, 1),
               HbmChestContents.weighted(ModItems.ammo_standard, GunFactory.EnumAmmo.NUKE_DEMO.ordinal(), 2, 3, 1),
               HbmChestContents.weighted(ModItems.gun_carbine, 0, 1, 1, 1),
               HbmChestContents.weighted(ModItems.ammo_standard, GunFactory.EnumAmmo.R762_DU.ordinal(), 16, 32, 1),
               HbmChestContents.weighted(ModItems.gun_congolake, 0, 1, 1, 1),
               HbmChestContents.weighted(ModItems.circuit, ItemCircuit.EnumCircuitType.ADVANCED.ordinal(), 6, 12, 1)
            };
         }
      };
      new ItemPool("POOL_METEORITE_TREASURE") {
         {
            this.pool = new WeightedRandomChestContent[]{
               HbmChestContents.weighted(ModItems.cobalt_pickaxe, 0, 1, 1, 10),
               HbmChestContents.weighted(ModItems.ingot_zirconium, 0, 1, 16, 10),
               HbmChestContents.weighted(ModItems.ingot_niobium, 0, 1, 16, 10),
               HbmChestContents.weighted(ModItems.ingot_cobalt, 0, 1, 16, 10),
               HbmChestContents.weighted(ModItems.ingot_boron, 0, 1, 16, 10),
               HbmChestContents.weighted(ModItems.ingot_starmetal, 0, 1, 1, 5),
               HbmChestContents.weighted(ModItems.crystal_gold, 0, 1, 4, 10),
               HbmChestContents.weighted(ModItems.circuit, ItemCircuit.EnumCircuitType.VACUUM_TUBE.ordinal(), 4, 8, 10),
               HbmChestContents.weighted(ModItems.circuit, ItemCircuit.EnumCircuitType.CHIP.ordinal(), 2, 4, 10),
               HbmChestContents.weighted(ModItems.definitelyfood, 0, 16, 32, 25),
               HbmChestContents.weighted(ModBlocks.crate_can, 0, 1, 3, 10),
               HbmChestContents.weighted(ModItems.pill_herbal, 0, 1, 2, 10),
               HbmChestContents.weighted(ModItems.serum, 0, 1, 1, 5),
               HbmChestContents.weighted(ModItems.heart_piece, 0, 1, 1, 5),
               HbmChestContents.weighted(ModItems.scrumpy, 0, 1, 1, 5),
               HbmChestContents.weighted(ModItems.launch_code_piece, 0, 1, 1, 5),
               HbmChestContents.weighted(ModItems.egg_glyphid, 0, 1, 1, 5),
               HbmChestContents.weighted(ModItems.gem_alexandrite, 0, 1, 1, 1),
               HbmChestContents.weighted(ModItems.blueprint_folder, 1, 1, 1, 1)
            };
         }
      };
      new ItemPool("POOL_BLUEPRINTS") {
         {
            this.pool = new WeightedRandomChestContent[]{
               HbmChestContents.weighted(ModItems.blueprint_folder, 0, 1, 1, 10),
               HbmChestContents.weighted(ModItems.blueprint_folder, 1, 1, 1, 5),
               HbmChestContents.weighted(ModItems.blueprint_folder, 0, 1, 1, 1)
            };
         }
      };
      new ItemPool("POOL_BLUEPRINTS") {
         {
            this.pool = new WeightedRandomChestContent[]{
               HbmChestContents.weighted(ModItems.blueprint_folder, 0, 1, 1, 10),
               HbmChestContents.weighted(ModItems.blueprint_folder, 1, 1, 1, 5),
               HbmChestContents.weighted(ModItems.blueprint_folder, 0, 1, 1, 1)
            };
         }
      };
   }
}

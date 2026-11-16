package com.hbm.itempool;

import com.hbm.inventory.material.Mats;
import com.hbm.items.ItemEnums;
import com.hbm.items.ModItems;
import com.hbm.items.weapon.grenade.ItemGrenadeExtra;
import com.hbm.items.weapon.grenade.ItemGrenadeFilling;
import com.hbm.items.weapon.grenade.ItemGrenadeFuze;
import com.hbm.items.weapon.grenade.ItemGrenadeShell;
import com.hbm.items.weapon.grenade.ItemGrenadeUniversal;
import com.hbm.items.weapon.sedna.factory.GunFactory;
import com.hbm.lib.HbmChestContents;
import net.minecraft.init.Items;
import net.minecraft.util.WeightedRandomChestContent;

public class ItemPoolsPile {
   public static final String POOL_PILE_HIVE = "POOL_PILE_HIVE";
   public static final String POOL_PILE_BONES = "POOL_PILE_BONES";
   public static final String POOL_PILE_CAPS = "POOL_PILE_CAPS";
   public static final String POOL_PILE_MED_SYRINGE = "POOL_PILE_MED_SYRINGE";
   public static final String POOL_PILE_MED_PILLS = "POOL_PILE_MED_PILLS";
   public static final String POOL_PILE_MAKESHIFT_GUN = "POOL_PILE_MAKESHIFT_GUN";
   public static final String POOL_PILE_MAKESHIFT_WRENCH = "POOL_PILE_MAKESHIFT_WRENCH";
   public static final String POOL_PILE_MAKESHIFT_PLATES = "POOL_PILE_MAKESHIFT_PLATES";
   public static final String POOL_PILE_MAKESHIFT_WIRE = "POOL_PILE_MAKESHIFT_WIRE";
   public static final String POOL_PILE_NUKE_STORAGE = "POOL_PILE_NUKE_STORAGE";
   public static final String POOL_PILE_OF_GARBAGE = "POOL_PILE_OF_GARBAGE";
   public static final String POOL_PILE_MECHANICAL = "POOL_PILE_MECHANICAL";
   public static final String POOL_PILE_GEAR = "POOL_PILE_GEAR";
   public static final String POOL_PILE_SUPPLIES = "POOL_PILE_SUPPLIES";

   public static void init() {
      new ItemPool("POOL_PILE_HIVE") {
         {
            this.pool = new WeightedRandomChestContent[]{
               HbmChestContents.weighted(Items.iron_ingot, 0, 1, 3, 10),
               HbmChestContents.weighted(ModItems.ingot_steel, 0, 1, 2, 10),
               HbmChestContents.weighted(ModItems.ingot_aluminium, 0, 1, 2, 10),
               HbmChestContents.weighted(ModItems.scrap, 0, 3, 6, 10),
               HbmChestContents.weighted(ModItems.gas_mask_m65, 0, 1, 1, 10),
               HbmChestContents.weighted(ModItems.steel_plate, 0, 1, 1, 5),
               HbmChestContents.weighted(ModItems.steel_legs, 0, 1, 1, 5),
               HbmChestContents.weighted(ModItems.steel_pickaxe, 0, 1, 1, 5),
               HbmChestContents.weighted(ModItems.steel_shovel, 0, 1, 1, 5),
               HbmChestContents.weighted(ModItems.gun_maresleg, 0, 1, 1, 5),
               HbmChestContents.weighted(ModItems.gun_light_revolver, 0, 1, 1, 1),
               HbmChestContents.weighted(
                  ItemGrenadeUniversal.make(
                     ItemGrenadeShell.EnumGrenadeShell.FRAG,
                     ItemGrenadeFilling.EnumGrenadeFilling.HE,
                     ItemGrenadeFuze.EnumGrenadeFuze.S3,
                     ItemGrenadeExtra.EnumGrenadeExtra.FRAG_SLEEVE
                  ),
                  1,
                  2,
                  5
               ),
               HbmChestContents.weighted(
                  ItemGrenadeUniversal.make(
                     ItemGrenadeShell.EnumGrenadeShell.STICK, ItemGrenadeFilling.EnumGrenadeFilling.DEMO, ItemGrenadeFuze.EnumGrenadeFuze.IMPACT
                  ),
                  1,
                  2,
                  3
               ),
               HbmChestContents.weighted(ModItems.ammo_standard, GunFactory.EnumAmmo.G12.ordinal(), 4, 4, 10),
               HbmChestContents.weighted(ModItems.ammo_standard, GunFactory.EnumAmmo.M357_SP.ordinal(), 6, 12, 10),
               HbmChestContents.weighted(ModItems.ammo_standard, GunFactory.EnumAmmo.G40_HE.ordinal(), 1, 1, 2),
               HbmChestContents.weighted(ModItems.bottle_nuka, 0, 1, 2, 20),
               HbmChestContents.weighted(ModItems.bottle_quantum, 0, 1, 2, 1),
               HbmChestContents.weighted(ModItems.definitelyfood, 0, 5, 12, 20),
               HbmChestContents.weighted(ModItems.egg_glyphid, 0, 1, 3, 30),
               HbmChestContents.weighted(ModItems.syringe_metal_stimpak, 0, 1, 1, 5),
               HbmChestContents.weighted(ModItems.iv_blood, 0, 1, 1, 10),
               HbmChestContents.weighted(Items.experience_bottle, 0, 1, 3, 5)
            };
         }
      };
      new ItemPool("POOL_PILE_BONES") {
         {
            this.pool = new WeightedRandomChestContent[]{
               HbmChestContents.weighted(Items.bone, 0, 1, 1, 10),
               HbmChestContents.weighted(Items.rotten_flesh, 0, 1, 1, 5),
               HbmChestContents.weighted(ModItems.biomass, 0, 1, 1, 2)
            };
         }
      };
      new ItemPool("POOL_PILE_CAPS") {
         {
            this.pool = new WeightedRandomChestContent[]{
               HbmChestContents.weighted(ModItems.cap_nuka, 0, 4, 4, 20),
               HbmChestContents.weighted(ModItems.cap_quantum, 0, 4, 4, 3),
               HbmChestContents.weighted(ModItems.cap_sparkle, 0, 4, 4, 1)
            };
         }
      };
      new ItemPool("POOL_PILE_MED_SYRINGE") {
         {
            this.pool = new WeightedRandomChestContent[]{
               HbmChestContents.weighted(ModItems.syringe_metal_stimpak, 0, 1, 1, 10),
               HbmChestContents.weighted(ModItems.syringe_metal_medx, 0, 1, 1, 5),
               HbmChestContents.weighted(ModItems.syringe_metal_psycho, 0, 1, 1, 5)
            };
         }
      };
      new ItemPool("POOL_PILE_MED_PILLS") {
         {
            this.pool = new WeightedRandomChestContent[]{
               HbmChestContents.weighted(ModItems.radaway, 0, 1, 1, 10),
               HbmChestContents.weighted(ModItems.radx, 0, 1, 1, 10),
               HbmChestContents.weighted(ModItems.iv_blood, 0, 1, 1, 15),
               HbmChestContents.weighted(ModItems.siox, 0, 1, 1, 5)
            };
         }
      };
      new ItemPool("POOL_PILE_MAKESHIFT_GUN") {
         {
            this.pool = new WeightedRandomChestContent[]{HbmChestContents.weighted(ModItems.gun_maresleg, 0, 1, 1, 10)};
         }
      };
      new ItemPool("POOL_PILE_MAKESHIFT_WRENCH") {
         {
            this.pool = new WeightedRandomChestContent[]{HbmChestContents.weighted(ModItems.wrench, 0, 1, 1, 10)};
         }
      };
      new ItemPool("POOL_PILE_MAKESHIFT_PLATES") {
         {
            this.pool = new WeightedRandomChestContent[]{HbmChestContents.weighted(ModItems.plate_steel, 0, 1, 1, 10)};
         }
      };
      new ItemPool("POOL_PILE_MAKESHIFT_WIRE") {
         {
            this.pool = new WeightedRandomChestContent[]{HbmChestContents.weighted(ModItems.wire_fine, Mats.MAT_ALUMINIUM.id, 1, 1, 10)};
         }
      };
      new ItemPool("POOL_PILE_NUKE_STORAGE") {
         {
            this.pool = new WeightedRandomChestContent[]{
               HbmChestContents.weighted(ModItems.ammo_standard, GunFactory.EnumAmmo.NUKE_STANDARD.ordinal(), 1, 1, 50),
               HbmChestContents.weighted(ModItems.ammo_standard, GunFactory.EnumAmmo.NUKE_HIGH.ordinal(), 1, 1, 10),
               HbmChestContents.weighted(ModItems.ammo_standard, GunFactory.EnumAmmo.NUKE_TOTS.ordinal(), 1, 1, 10)
            };
         }
      };
      new ItemPool("POOL_PILE_OF_GARBAGE") {
         {
            this.pool = new WeightedRandomChestContent[]{
               HbmChestContents.weighted(ModItems.pipe, 2600, 0, 2, 20),
               HbmChestContents.weighted(ModItems.scrap, 0, 1, 5, 20),
               HbmChestContents.weighted(ModItems.dust, 0, 1, 3, 40),
               HbmChestContents.weighted(ModItems.dust_tiny, 0, 1, 7, 40),
               HbmChestContents.weighted(ModItems.powder_cement, 0, 1, 6, 40),
               HbmChestContents.weighted(ModItems.nugget_lead, 0, 0, 3, 20),
               HbmChestContents.weighted(ModItems.wire_fine, Mats.MAT_LEAD.id, 1, 2, 20),
               HbmChestContents.weighted(ModItems.powder_ash, 0, 0, 1, 15),
               HbmChestContents.weighted(ModItems.plate_lead, 0, 0, 1, 15),
               HbmChestContents.weighted(Items.string, 0, 0, 1, 15),
               HbmChestContents.weighted(ModItems.bolt, 8200, 0, 2, 15),
               HbmChestContents.weighted(ModItems.pin, 0, 0, 2, 15),
               HbmChestContents.weighted(ModItems.cap_nuka, 0, 0, 8, 15),
               HbmChestContents.weighted(ModItems.plate_iron, 0, 0, 2, 15),
               HbmChestContents.weighted(ModItems.fallout, 0, 0, 2, 15),
               HbmChestContents.weighted(ModItems.coil_tungsten, 0, 0, 2, 15),
               HbmChestContents.weighted(ModItems.can_empty, 0, 0, 1, 15),
               HbmChestContents.weighted(ModItems.ingot_asbestos, 0, 0, 1, 15),
               HbmChestContents.weighted(ModItems.syringe_metal_empty, 0, 0, 1, 15),
               HbmChestContents.weighted(ModItems.syringe_empty, 0, 0, 1, 15),
               HbmChestContents.weighted(ModItems.pipe_lead, 0, 0, 1, 5),
               HbmChestContents.weighted(ModItems.motor, 0, 0, 1, 5),
               HbmChestContents.weighted(ModItems.canned_conserve, 2, 0, 1, 5)
            };
         }
      };
      new ItemPool("POOL_PILE_MECHANICAL") {
         {
            this.pool = new WeightedRandomChestContent[]{
               HbmChestContents.weighted(ModItems.defuser, 0, 1, 1, 30),
               HbmChestContents.weighted(ModItems.screwdriver, 0, 1, 1, 30),
               HbmChestContents.weighted(ModItems.wire_fine, Mats.MAT_COPPER.id, 8, 12, 120),
               HbmChestContents.weighted(ModItems.plate_steel, 0, 3, 8, 40),
               HbmChestContents.weighted(ModItems.plate_copper, 0, 2, 5, 40),
               HbmChestContents.weighted(ModItems.coil_copper, 0, 2, 5, 40),
               HbmChestContents.weighted(ModItems.coil_tungsten, 0, 2, 5, 40)
            };
         }
      };
      new ItemPool("POOL_PILE_GEAR") {
         {
            this.pool = new WeightedRandomChestContent[]{
               HbmChestContents.weighted(ModItems.defuser, 0, 1, 1, 40),
               HbmChestContents.weighted(ModItems.screwdriver, 0, 1, 1, 30),
               HbmChestContents.weighted(ModItems.canteen_vodka, 0, 1, 1, 40),
               HbmChestContents.weighted(ModItems.casing, ItemEnums.EnumCasingType.SMALL_STEEL.ordinal(), 1, 4, 30),
               HbmChestContents.weighted(ModItems.casing, ItemEnums.EnumCasingType.SMALL.ordinal(), 3, 8, 40),
               HbmChestContents.weighted(ModItems.casing, ItemEnums.EnumCasingType.BUCKSHOT.ordinal(), 3, 8, 40),
               HbmChestContents.weighted(ModItems.canned_conserve, 0, 2, 5, 40),
               HbmChestContents.weighted(ModItems.taurun_helmet, 0, 1, 1, 20),
               HbmChestContents.weighted(ModItems.taurun_plate, 0, 1, 1, 20),
               HbmChestContents.weighted(ModItems.taurun_legs, 0, 1, 1, 20),
               HbmChestContents.weighted(ModItems.taurun_boots, 0, 1, 1, 20)
            };
         }
      };
      new ItemPool("POOL_PILE_SUPPLIES") {
         {
            this.pool = new WeightedRandomChestContent[]{
               HbmChestContents.weighted(
                  ItemGrenadeUniversal.make(
                     ItemGrenadeShell.EnumGrenadeShell.FRAG,
                     ItemGrenadeFilling.EnumGrenadeFilling.HE,
                     ItemGrenadeFuze.EnumGrenadeFuze.S3,
                     ItemGrenadeExtra.EnumGrenadeExtra.FRAG_SLEEVE
                  ),
                  3,
                  5,
                  10
               ),
               HbmChestContents.weighted(
                  ItemGrenadeUniversal.make(
                     ItemGrenadeShell.EnumGrenadeShell.FRAG,
                     ItemGrenadeFilling.EnumGrenadeFilling.HE,
                     ItemGrenadeFuze.EnumGrenadeFuze.S3,
                     ItemGrenadeExtra.EnumGrenadeExtra.FRAG_SLEEVE
                  ),
                  3,
                  5,
                  10
               ),
               HbmChestContents.weighted(
                  ItemGrenadeUniversal.make(
                     ItemGrenadeShell.EnumGrenadeShell.FRAG,
                     ItemGrenadeFilling.EnumGrenadeFilling.HE,
                     ItemGrenadeFuze.EnumGrenadeFuze.S3,
                     ItemGrenadeExtra.EnumGrenadeExtra.FRAG_SLEEVE
                  ),
                  3,
                  5,
                  10
               ),
               HbmChestContents.weighted(ModItems.syringe_metal_stimpak, 0, 3, 5, 30),
               HbmChestContents.weighted(ModItems.syringe_metal_psycho, 0, 3, 5, 30),
               HbmChestContents.weighted(ModItems.syringe_antidote, 0, 1, 2, 30),
               HbmChestContents.weighted(ModItems.ammo_container, 0, 2, 3, 40)
            };
         }
      };
   }
}

package com.hbm.handler;

import com.hbm.blocks.ModBlocks;
import com.hbm.blocks.generic.BlockConcreteColoredExt;
import com.hbm.blocks.generic.BlockNTMFlower;
import com.hbm.blocks.generic.BlockPlushie;
import com.hbm.blocks.generic.BlockSnowglobe;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.gui.GUIScreenBobmazon;
import com.hbm.items.ModItems;
import com.hbm.items.food.ItemConserve;
import com.hbm.items.machine.ItemBattery;
import com.hbm.items.special.ItemKitCustom;
import com.hbm.items.special.ItemKitNBT;
import com.hbm.items.weapon.sedna.factory.GunFactory;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;

public class BobmazonOfferFactory {
   public static List<GUIScreenBobmazon.Offer> standard = new ArrayList<>();
   public static List<GUIScreenBobmazon.Offer> special = new ArrayList<>();

   public static void init() {
      standard.clear();
      special.clear();
      standard.add(new GUIScreenBobmazon.Offer(new ItemStack(Blocks.torch, 64), GUIScreenBobmazon.Requirement.NONE, 2));
      standard.add(new GUIScreenBobmazon.Offer(new ItemStack(ModItems.definitelyfood, 16), GUIScreenBobmazon.Requirement.NONE, 4));
      standard.add(new GUIScreenBobmazon.Offer(new ItemStack(ModItems.nitra, 4), GUIScreenBobmazon.Requirement.CHEMICS, 16));
      standard.add(new GUIScreenBobmazon.Offer(new ItemStack(ModItems.gun_kit_1, 1), GUIScreenBobmazon.Requirement.ASSEMBLY, 16));
      standard.add(new GUIScreenBobmazon.Offer(new ItemStack(ModItems.geiger_counter, 1), GUIScreenBobmazon.Requirement.NONE, 16));
      standard.add(new GUIScreenBobmazon.Offer(new ItemStack(ModItems.matchstick, 16), GUIScreenBobmazon.Requirement.STEEL, 2));
      standard.add(new GUIScreenBobmazon.Offer(new ItemStack(ModItems.blueprint_folder, 1, 0), GUIScreenBobmazon.Requirement.ASSEMBLY, 64));
      standard.add(new GUIScreenBobmazon.Offer(new ItemStack(ModItems.blueprint_folder, 1, 1), GUIScreenBobmazon.Requirement.OIL, 256));
      standard.add(new GUIScreenBobmazon.Offer(new ItemStack(ModBlocks.vending_machine, 1, 0), GUIScreenBobmazon.Requirement.CHEMICS, 64));
      standard.add(new GUIScreenBobmazon.Offer(new ItemStack(ModBlocks.vending_machine, 1, 1), GUIScreenBobmazon.Requirement.CHEMICS, 64));
      standard.add(new GUIScreenBobmazon.Offer(new ItemStack(Blocks.sapling, 1, 3), GUIScreenBobmazon.Requirement.STEEL, 12, 9));
      standard.add(
         new GUIScreenBobmazon.Offer(
            new ItemStack(ModBlocks.plant_flower, 1, BlockNTMFlower.EnumFlowerType.FOXGLOVE.ordinal()), GUIScreenBobmazon.Requirement.STEEL, 16, 5
         )
      );
      standard.add(
         new GUIScreenBobmazon.Offer(
            new ItemStack(ModBlocks.plant_flower, 1, BlockNTMFlower.EnumFlowerType.TOBACCO.ordinal()), GUIScreenBobmazon.Requirement.STEEL, 16, 9
         )
      );
      standard.add(
         new GUIScreenBobmazon.Offer(
            new ItemStack(ModBlocks.plant_flower, 1, BlockNTMFlower.EnumFlowerType.NIGHTSHADE.ordinal()), GUIScreenBobmazon.Requirement.STEEL, 16, 3
         )
      );
      standard.add(
         new GUIScreenBobmazon.Offer(
            new ItemStack(ModBlocks.plant_flower, 1, BlockNTMFlower.EnumFlowerType.WEED.ordinal()), GUIScreenBobmazon.Requirement.STEEL, 4, 10
         )
      );
      standard.add(
         new GUIScreenBobmazon.Offer(
            new ItemStack(ModBlocks.plant_flower, 1, BlockNTMFlower.EnumFlowerType.CD0.ordinal()), GUIScreenBobmazon.Requirement.NUCLEAR, 64, 8
         )
      );

      for (BlockConcreteColoredExt.EnumConcreteType conc : BlockConcreteColoredExt.EnumConcreteType.values()) {
         standard.add(new GUIScreenBobmazon.Offer(new ItemStack(ModBlocks.concrete_colored_ext, 16, conc.ordinal()), GUIScreenBobmazon.Requirement.CHEMICS, 4));
      }

      for (BlockSnowglobe.SnowglobeType globe : BlockSnowglobe.SnowglobeType.values()) {
         standard.add(new GUIScreenBobmazon.Offer(new ItemStack(ModBlocks.snowglobe, 1, globe.ordinal()), GUIScreenBobmazon.Requirement.CHEMICS, 128));
      }

      for (int i = 1; i < BlockPlushie.PlushieType.values().length; i++) {
         standard.add(new GUIScreenBobmazon.Offer(new ItemStack(ModBlocks.plushie, 1, i), GUIScreenBobmazon.Requirement.OIL, 16, i < 3 ? 10 : 0));
      }

      special.add(new GUIScreenBobmazon.Offer(new ItemStack(Items.iron_ingot, 64), GUIScreenBobmazon.Requirement.STEEL, 1));
      special.add(new GUIScreenBobmazon.Offer(new ItemStack(ModItems.ingot_steel, 64), GUIScreenBobmazon.Requirement.STEEL, 1));
      special.add(new GUIScreenBobmazon.Offer(new ItemStack(ModItems.ingot_copper, 64), GUIScreenBobmazon.Requirement.STEEL, 1));
      special.add(new GUIScreenBobmazon.Offer(new ItemStack(ModItems.ingot_red_copper, 64), GUIScreenBobmazon.Requirement.STEEL, 1));
      special.add(new GUIScreenBobmazon.Offer(new ItemStack(ModItems.ingot_titanium, 64), GUIScreenBobmazon.Requirement.STEEL, 1));
      special.add(new GUIScreenBobmazon.Offer(new ItemStack(ModItems.ingot_tungsten, 64), GUIScreenBobmazon.Requirement.STEEL, 1));
      special.add(new GUIScreenBobmazon.Offer(new ItemStack(ModItems.ingot_cobalt, 64), GUIScreenBobmazon.Requirement.STEEL, 1));
      special.add(new GUIScreenBobmazon.Offer(new ItemStack(ModItems.ingot_desh, 64), GUIScreenBobmazon.Requirement.STEEL, 1));
      special.add(new GUIScreenBobmazon.Offer(new ItemStack(ModItems.ingot_tantalium, 64), GUIScreenBobmazon.Requirement.STEEL, 5));
      special.add(new GUIScreenBobmazon.Offer(new ItemStack(ModItems.ingot_bismuth, 16), GUIScreenBobmazon.Requirement.STEEL, 5));
      special.add(new GUIScreenBobmazon.Offer(new ItemStack(ModItems.ingot_schrabidium, 16), GUIScreenBobmazon.Requirement.STEEL, 5));
      special.add(new GUIScreenBobmazon.Offer(new ItemStack(ModItems.ingot_euphemium, 8), GUIScreenBobmazon.Requirement.STEEL, 16));
      special.add(new GUIScreenBobmazon.Offer(new ItemStack(ModItems.ingot_dineutronium, 1), GUIScreenBobmazon.Requirement.STEEL, 16));
      special.add(new GUIScreenBobmazon.Offer(new ItemStack(ModItems.ingot_starmetal, 16), GUIScreenBobmazon.Requirement.STEEL, 8));
      special.add(new GUIScreenBobmazon.Offer(new ItemStack(ModItems.ingot_semtex, 16), GUIScreenBobmazon.Requirement.STEEL, 1));
      special.add(new GUIScreenBobmazon.Offer(new ItemStack(ModItems.ingot_u235, 16), GUIScreenBobmazon.Requirement.STEEL, 1));
      special.add(new GUIScreenBobmazon.Offer(new ItemStack(ModItems.ingot_pu239, 16), GUIScreenBobmazon.Requirement.STEEL, 1));
      special.add(new GUIScreenBobmazon.Offer(new ItemStack(ModItems.ammo_container, 16), GUIScreenBobmazon.Requirement.STEEL, 5));
      special.add(new GUIScreenBobmazon.Offer(new ItemStack(ModItems.nuke_starter_kit), GUIScreenBobmazon.Requirement.STEEL, 5));
      special.add(new GUIScreenBobmazon.Offer(new ItemStack(ModItems.nuke_advanced_kit), GUIScreenBobmazon.Requirement.STEEL, 5));
      special.add(new GUIScreenBobmazon.Offer(new ItemStack(ModItems.nuke_commercially_kit), GUIScreenBobmazon.Requirement.STEEL, 5));
      special.add(new GUIScreenBobmazon.Offer(new ItemStack(ModItems.boy_kit), GUIScreenBobmazon.Requirement.STEEL, 5));
      special.add(new GUIScreenBobmazon.Offer(new ItemStack(ModItems.prototype_kit), GUIScreenBobmazon.Requirement.STEEL, 10));
      special.add(new GUIScreenBobmazon.Offer(new ItemStack(ModItems.missile_kit), GUIScreenBobmazon.Requirement.STEEL, 5));
      special.add(new GUIScreenBobmazon.Offer(new ItemStack(ModItems.jetpack_vector), GUIScreenBobmazon.Requirement.STEEL, 2));
      special.add(new GUIScreenBobmazon.Offer(new ItemStack(ModItems.jetpack_tank), GUIScreenBobmazon.Requirement.STEEL, 2));
      special.add(new GUIScreenBobmazon.Offer(new ItemStack(ModItems.gun_kit_1, 1), GUIScreenBobmazon.Requirement.STEEL, 1));
      special.add(new GUIScreenBobmazon.Offer(new ItemStack(ModItems.gun_kit_2, 1), GUIScreenBobmazon.Requirement.STEEL, 3));
      special.add(new GUIScreenBobmazon.Offer(new ItemStack(ModBlocks.struct_launcher_core, 1), GUIScreenBobmazon.Requirement.STEEL, 3));
      special.add(new GUIScreenBobmazon.Offer(new ItemStack(ModBlocks.struct_launcher_core_large, 1), GUIScreenBobmazon.Requirement.STEEL, 3));
      special.add(new GUIScreenBobmazon.Offer(new ItemStack(ModBlocks.struct_launcher, 40), GUIScreenBobmazon.Requirement.STEEL, 7));
      special.add(new GUIScreenBobmazon.Offer(new ItemStack(ModBlocks.struct_scaffold, 11), GUIScreenBobmazon.Requirement.STEEL, 7));
      special.add(new GUIScreenBobmazon.Offer(new ItemStack(ModItems.loot_10, 1), GUIScreenBobmazon.Requirement.STEEL, 2));
      special.add(new GUIScreenBobmazon.Offer(new ItemStack(ModItems.loot_15, 1), GUIScreenBobmazon.Requirement.STEEL, 2));
      special.add(new GUIScreenBobmazon.Offer(new ItemStack(ModItems.loot_misc, 1), GUIScreenBobmazon.Requirement.STEEL, 2));
      special.add(new GUIScreenBobmazon.Offer(new ItemStack(ModBlocks.crate_can, 1), GUIScreenBobmazon.Requirement.STEEL, 1));
      special.add(new GUIScreenBobmazon.Offer(new ItemStack(ModBlocks.crate_ammo, 1), GUIScreenBobmazon.Requirement.STEEL, 2));
      special.add(new GUIScreenBobmazon.Offer(new ItemStack(ModItems.crucible, 1, 3), GUIScreenBobmazon.Requirement.STEEL, 10));
      special.add(new GUIScreenBobmazon.Offer(new ItemStack(ModItems.spawn_chopper, 1), GUIScreenBobmazon.Requirement.STEEL, 10));
      special.add(new GUIScreenBobmazon.Offer(new ItemStack(ModItems.spawn_worm, 1), GUIScreenBobmazon.Requirement.STEEL, 10));
      special.add(new GUIScreenBobmazon.Offer(new ItemStack(ModItems.spawn_ufo, 1), GUIScreenBobmazon.Requirement.STEEL, 10));
      special.add(new GUIScreenBobmazon.Offer(new ItemStack(ModItems.sat_laser, 1), GUIScreenBobmazon.Requirement.HIDDEN, 8));
      special.add(new GUIScreenBobmazon.Offer(new ItemStack(ModItems.sat_gerald, 1), GUIScreenBobmazon.Requirement.HIDDEN, 32));
      special.add(new GUIScreenBobmazon.Offer(new ItemStack(ModItems.billet_yharonite, 4), GUIScreenBobmazon.Requirement.HIDDEN, 16));
      special.add(new GUIScreenBobmazon.Offer(new ItemStack(ModItems.ingot_chainsteel, 1), GUIScreenBobmazon.Requirement.HIDDEN, 16));
      special.add(new GUIScreenBobmazon.Offer(new ItemStack(ModItems.ingot_electronium, 1), GUIScreenBobmazon.Requirement.HIDDEN, 16));
      special.add(new GUIScreenBobmazon.Offer(new ItemStack(ModItems.book_of_, 1), GUIScreenBobmazon.Requirement.HIDDEN, 16));
      special.add(new GUIScreenBobmazon.Offer(new ItemStack(ModItems.mese_pickaxe, 1), GUIScreenBobmazon.Requirement.HIDDEN, 16));
      special.add(new GUIScreenBobmazon.Offer(new ItemStack(ModItems.mysteryshovel, 1), GUIScreenBobmazon.Requirement.HIDDEN, 16));
      special.add(new GUIScreenBobmazon.Offer(new ItemStack(ModBlocks.ntm_dirt, 1), GUIScreenBobmazon.Requirement.HIDDEN, 16));
      special.add(new GUIScreenBobmazon.Offer(new ItemStack(ModItems.euphemium_kit, 1), GUIScreenBobmazon.Requirement.HIDDEN, 64));
      special.add(
         new GUIScreenBobmazon.Offer(
            ItemKitCustom.create(
               "Fusion Man",
               "For the nuclear physicist on the go",
               16711935,
               8388736,
               new ItemStack(ModBlocks.fusion_klystron),
               new ItemStack(ModBlocks.fusion_torus),
               new ItemStack(ModBlocks.fusion_mhdt),
               new ItemStack(ModBlocks.machine_intake, 3),
               ItemBattery.getFullBattery(ModItems.battery_spark),
               new ItemStack(ModBlocks.machine_chemical_factory, 4),
               new ItemStack(ModBlocks.machine_fluidtank, 8),
               new ItemStack(ModBlocks.red_wire_coated, 64),
               new ItemStack(ModBlocks.red_cable, 64),
               new ItemStack(ModItems.fluid_barrel_full, 64, Fluids.DEUTERIUM.getID()),
               new ItemStack(ModItems.fluid_barrel_full, 64, Fluids.TRITIUM.getID()),
               new ItemStack(ModItems.fluid_barrel_full, 64, Fluids.PERFLUOROMETHYL.getID()),
               new ItemStack(ModBlocks.red_pylon_large, 8),
               new ItemStack(ModBlocks.substation, 4),
               new ItemStack(ModBlocks.red_connector, 64),
               new ItemStack(ModItems.wiring_red_copper, 1),
               new ItemStack(ModBlocks.machine_chungus, 3),
               new ItemStack(ModItems.template_folder, 1),
               new ItemStack(Items.paper, 64),
               new ItemStack(Items.dye, 64)
            ),
            GUIScreenBobmazon.Requirement.HIDDEN,
            64
         )
      );
      special.add(
         new GUIScreenBobmazon.Offer(
            ItemKitCustom.create(
               "Maid's Cleaning Utensils",
               "For the hard to reach spots",
               65280,
               32768,
               new ItemStack(ModItems.gun_m2),
               new ItemStack(ModItems.ammo_standard, 64, GunFactory.EnumAmmo.BMG50_DU.ordinal()),
               new ItemStack(ModItems.ammo_standard, 64, GunFactory.EnumAmmo.BMG50_DU.ordinal()),
               new ItemStack(ModItems.ammo_standard, 64, GunFactory.EnumAmmo.BMG50_DU.ordinal()),
               new ItemStack(ModItems.ammo_standard, 64, GunFactory.EnumAmmo.BMG50_DU.ordinal()),
               new ItemStack(ModItems.ammo_standard, 64, GunFactory.EnumAmmo.BMG50_DU.ordinal()),
               new ItemStack(ModItems.gun_autoshotgun),
               new ItemStack(ModItems.ammo_standard, 64, GunFactory.EnumAmmo.G12_MAGNUM.ordinal()),
               new ItemStack(ModItems.ammo_standard, 64, GunFactory.EnumAmmo.G12_MAGNUM.ordinal()),
               new ItemStack(ModItems.ammo_standard, 64, GunFactory.EnumAmmo.G12_MAGNUM.ordinal()),
               new ItemStack(ModItems.ammo_standard, 64, GunFactory.EnumAmmo.G12_EXPLOSIVE.ordinal()),
               new ItemStack(ModItems.ammo_standard, 64, GunFactory.EnumAmmo.G12_EXPLOSIVE.ordinal())
            ),
            GUIScreenBobmazon.Requirement.HIDDEN,
            64
         )
      );
      special.add(
         new GUIScreenBobmazon.Offer(
            ItemKitNBT.create(
                  new ItemStack(ModItems.rod_of_discord).setStackDisplayName("Cock Joke"),
                  ModItems.canned_conserve.stackFromEnum(64, ItemConserve.EnumFoodType.SLIME).setStackDisplayName("Class A Horse Semen"),
                  new ItemStack(ModItems.pipe_lead).setStackDisplayName("Get Nutted, Dumbass"),
                  new ItemStack(ModItems.gem_alexandrite)
               )
               .setStackDisplayName("The Nut Bucket"),
            GUIScreenBobmazon.Requirement.HIDDEN,
            64
         )
      );
      special.add(
         new GUIScreenBobmazon.Offer(
            ItemKitNBT.create(
                  new ItemStack(ModItems.rpa_helmet),
                  new ItemStack(ModItems.rpa_plate),
                  new ItemStack(ModItems.rpa_legs),
                  new ItemStack(ModItems.rpa_boots),
                  new ItemStack(ModItems.gun_minigun_lacunae),
                  new ItemStack(ModItems.ammo_standard, 64, GunFactory.EnumAmmo.CAPACITOR_OVERCHARGE.ordinal()),
                  new ItemStack(ModItems.ammo_standard, 64, GunFactory.EnumAmmo.CAPACITOR_OVERCHARGE.ordinal()),
                  new ItemStack(ModItems.ammo_standard, 64, GunFactory.EnumAmmo.CAPACITOR_OVERCHARGE.ordinal())
               )
               .setStackDisplayName("Frenchie's Reward"),
            GUIScreenBobmazon.Requirement.HIDDEN,
            32
         )
      );
   }

   public static List<GUIScreenBobmazon.Offer> getOffers(ItemStack stack) {
      if (stack != null) {
         if (stack.getItem() == ModItems.bobmazon) {
            return standard;
         }

         if (stack.getItem() == ModItems.bobmazon_hidden) {
            return special;
         }
      }

      return null;
   }
}

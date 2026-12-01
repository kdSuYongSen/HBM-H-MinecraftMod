// 由 tools/gen_space_parts.py 从 HBM: Space 1.0.27_X5645_H261 的 com/hbm/items/ModItems.java 生成。
// 内容：79 个可组装火箭部件（mp_* 推进器/燃料箱/整流罩、rp_* 部件），定义与上游逐字一致。
package com.hbm.hashup.space.content;

import com.hbm.hashup.space.items.weapon.SpaceItemCustomMissilePart;
import com.hbm.main.MainRegistry;

import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.item.Item;
import net.minecraft.util.ResourceLocation;

/**
 * 可组装火箭的部件物品。
 *
 * <p>主分支只有 ItemCustomMissilePart 的简化版（没有 APOLLO/SATELLITE 弹头、没有部件尺寸分级），
 * 整类复制见 SpaceItemCustomMissilePart。这里把上游 ModItems 里的部件条目 1:1 搬过来，
 * 注册名沿用字段名。</p>
 */
public final class SpaceMissileParts {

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
    public static Item mp_thruster_20_methalox;
    public static Item mp_thruster_20_methalox_dual;
    public static Item mp_thruster_20_methalox_triple;
    public static Item mp_thruster_20_hydrogen;
    public static Item mp_thruster_20_hydrogen_dual;
    public static Item mp_thruster_20_hydrogen_triple;
    public static Item mp_thruster_20_solid;
    public static Item mp_thruster_20_solid_multi;
    public static Item mp_thruster_20_solid_multier;
    public static Item mp_thruster_20_hydrazine;
    public static Item mp_thruster_10_hydrazine;
    public static Item mp_stability_10_flat;
    public static Item mp_stability_10_cruise;
    public static Item mp_stability_10_space;
    public static Item mp_stability_15_flat;
    public static Item mp_stability_15_thin;
    public static Item mp_stability_15_soyuz;
    public static Item mp_stability_20_flat;
    public static Item mp_fuselage_10_kerosene;
    public static Item mp_fuselage_10_solid;
    public static Item mp_fuselage_10_xenon;
    public static Item mp_fuselage_10_hydrazine;
    public static Item rp_fuselage_20_12_hydrazine;
    public static Item mp_fuselage_10_long_kerosene;
    public static Item mp_fuselage_10_long_solid;
    public static Item mp_fuselage_10_15_kerosene;
    public static Item mp_fuselage_10_15_solid;
    public static Item mp_fuselage_10_15_hydrogen;
    public static Item mp_fuselage_10_15_balefire;
    public static Item mp_fuselage_15_kerosene;
    public static Item mp_fuselage_15_solid;
    public static Item mp_fuselage_15_hydrogen;
    public static Item mp_fuselage_15_balefire;
    public static Item mp_fuselage_15_20_kerosene;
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
    public static Item mp_warhead_15_boxcar;
    public static Item mp_warhead_15_n2;
    public static Item mp_warhead_15_balefire;
    public static Item mp_warhead_15_turbine;
    public static Item mp_chip_1;
    public static Item mp_chip_2;
    public static Item mp_chip_3;
    public static Item mp_chip_4;
    public static Item mp_chip_5;
    public static Item rp_fuselage_20_12;
    public static Item rp_fuselage_20_6;
    public static Item rp_fuselage_20_3;
    public static Item rp_fuselage_20_1;
    public static Item rp_legs_20;
    public static Item rp_capsule_20;
    public static Item rp_station_core_20;
    public static Item rp_pod_20;
    private static boolean registered;

    private SpaceMissileParts() {}

    public static void register() {
        if (registered) {
            return;
        }
        registered = true;

        mp_thruster_10_kerosene = mp_thruster_10_kerosene = new SpaceItemCustomMissilePart()
         .makeThruster(SpaceItemCustomMissilePart.FuelType.KEROSENE, 1.0F, 1500.0F, SpaceItemCustomMissilePart.PartSize.SIZE_10, 16000, 180, 308)
         .setHealth(10.0F)
         .setUnlocalizedName("mp_thruster_10_kerosene");
        GameRegistry.registerItem(mp_thruster_10_kerosene, "mp_thruster_10_kerosene");

        mp_thruster_10_solid = mp_thruster_10_solid = new SpaceItemCustomMissilePart()
         .makeThruster(SpaceItemCustomMissilePart.FuelType.SOLID, 1.0F, 1500.0F, SpaceItemCustomMissilePart.PartSize.SIZE_10, 60000, 400, 195)
         .setHealth(15.0F)
         .setUnlocalizedName("mp_thruster_10_solid");
        GameRegistry.registerItem(mp_thruster_10_solid, "mp_thruster_10_solid");

        mp_thruster_10_xenon = mp_thruster_10_xenon = new SpaceItemCustomMissilePart()
         .makeThruster(SpaceItemCustomMissilePart.FuelType.XENON, 1.0F, 1500.0F, SpaceItemCustomMissilePart.PartSize.SIZE_10, 2000, 200, 4200)
         .setHealth(5.0F)
         .setUnlocalizedName("mp_thruster_10_xenon");
        GameRegistry.registerItem(mp_thruster_10_xenon, "mp_thruster_10_xenon");

        mp_thruster_15_kerosene = mp_thruster_15_kerosene = new SpaceItemCustomMissilePart()
         .makeThruster(SpaceItemCustomMissilePart.FuelType.KEROSENE, 1.0F, 7500.0F, SpaceItemCustomMissilePart.PartSize.SIZE_15, 120000, 900, 308)
         .setHealth(15.0F)
         .setUnlocalizedName("mp_thruster_15_kerosene");
        GameRegistry.registerItem(mp_thruster_15_kerosene, "mp_thruster_15_kerosene");

        mp_thruster_15_kerosene_dual = mp_thruster_15_kerosene_dual = new SpaceItemCustomMissilePart()
         .makeThruster(SpaceItemCustomMissilePart.FuelType.KEROSENE, 1.0F, 2500.0F, SpaceItemCustomMissilePart.PartSize.SIZE_15, 200000, 1600, 308)
         .setHealth(15.0F)
         .setUnlocalizedName("mp_thruster_15_kerosene_dual");
        GameRegistry.registerItem(mp_thruster_15_kerosene_dual, "mp_thruster_15_kerosene_dual");

        mp_thruster_15_kerosene_triple = mp_thruster_15_kerosene_triple = new SpaceItemCustomMissilePart()
         .makeThruster(SpaceItemCustomMissilePart.FuelType.KEROSENE, 1.0F, 5000.0F, SpaceItemCustomMissilePart.PartSize.SIZE_15, 280000, 2200, 308)
         .setHealth(15.0F)
         .setUnlocalizedName("mp_thruster_15_kerosene_triple");
        GameRegistry.registerItem(mp_thruster_15_kerosene_triple, "mp_thruster_15_kerosene_triple");

        mp_thruster_15_solid = mp_thruster_15_solid = new SpaceItemCustomMissilePart()
         .makeThruster(SpaceItemCustomMissilePart.FuelType.SOLID, 1.0F, 5000.0F, SpaceItemCustomMissilePart.PartSize.SIZE_15, 220000, 1000, 195)
         .setHealth(20.0F)
         .setUnlocalizedName("mp_thruster_15_solid");
        GameRegistry.registerItem(mp_thruster_15_solid, "mp_thruster_15_solid");

        mp_thruster_15_solid_hexdecuple = mp_thruster_15_solid_hexdecuple = new SpaceItemCustomMissilePart()
         .makeThruster(SpaceItemCustomMissilePart.FuelType.SOLID, 1.0F, 5000.0F, SpaceItemCustomMissilePart.PartSize.SIZE_15, 260000, 1200, 195)
         .setHealth(25.0F)
         .setRarity(SpaceItemCustomMissilePart.Rarity.UNCOMMON)
         .setUnlocalizedName("mp_thruster_15_solid_hexdecuple");
        GameRegistry.registerItem(mp_thruster_15_solid_hexdecuple, "mp_thruster_15_solid_hexdecuple");

        mp_thruster_15_hydrogen = mp_thruster_15_hydrogen = new SpaceItemCustomMissilePart()
         .makeThruster(SpaceItemCustomMissilePart.FuelType.HYDROGEN, 1.0F, 7500.0F, SpaceItemCustomMissilePart.PartSize.SIZE_15, 100000, 800, 380)
         .setHealth(20.0F)
         .setUnlocalizedName("mp_thruster_15_hydrogen");
        GameRegistry.registerItem(mp_thruster_15_hydrogen, "mp_thruster_15_hydrogen");

        mp_thruster_15_hydrogen_dual = mp_thruster_15_hydrogen_dual = new SpaceItemCustomMissilePart()
         .makeThruster(SpaceItemCustomMissilePart.FuelType.HYDROGEN, 1.0F, 2500.0F, SpaceItemCustomMissilePart.PartSize.SIZE_15, 200000, 1400, 380)
         .setHealth(15.0F)
         .setUnlocalizedName("mp_thruster_15_hydrogen_dual");
        GameRegistry.registerItem(mp_thruster_15_hydrogen_dual, "mp_thruster_15_hydrogen_dual");

        mp_thruster_15_balefire_short = mp_thruster_15_balefire_short = new SpaceItemCustomMissilePart()
         .makeThruster(SpaceItemCustomMissilePart.FuelType.BALEFIRE, 1.0F, 5000.0F, SpaceItemCustomMissilePart.PartSize.SIZE_15, 800000, 1600, 666)
         .setHealth(25.0F)
         .setUnlocalizedName("mp_thruster_15_balefire_short");
        GameRegistry.registerItem(mp_thruster_15_balefire_short, "mp_thruster_15_balefire_short");

        mp_thruster_15_balefire = mp_thruster_15_balefire = new SpaceItemCustomMissilePart()
         .makeThruster(SpaceItemCustomMissilePart.FuelType.BALEFIRE, 1.0F, 5000.0F, SpaceItemCustomMissilePart.PartSize.SIZE_15, 1000000, 2000, 666)
         .setHealth(25.0F)
         .setUnlocalizedName("mp_thruster_15_balefire");
        GameRegistry.registerItem(mp_thruster_15_balefire, "mp_thruster_15_balefire");

        mp_thruster_15_balefire_large = mp_thruster_15_balefire_large = new SpaceItemCustomMissilePart()
         .makeThruster(SpaceItemCustomMissilePart.FuelType.BALEFIRE, 1.0F, 7500.0F, SpaceItemCustomMissilePart.PartSize.SIZE_15, 1200000, 2400, 666)
         .setHealth(35.0F)
         .setUnlocalizedName("mp_thruster_15_balefire_large");
        GameRegistry.registerItem(mp_thruster_15_balefire_large, "mp_thruster_15_balefire_large");

        mp_thruster_15_balefire_large_rad = mp_thruster_15_balefire_large_rad = new SpaceItemCustomMissilePart()
         .makeThruster(SpaceItemCustomMissilePart.FuelType.BALEFIRE, 1.0F, 7500.0F, SpaceItemCustomMissilePart.PartSize.SIZE_15, 1200000, 2400, 666)
         .setAuthor("The Master")
         .setHealth(35.0F)
         .setRarity(SpaceItemCustomMissilePart.Rarity.UNCOMMON)
         .setUnlocalizedName("mp_thruster_15_balefire_large_rad");
        GameRegistry.registerItem(mp_thruster_15_balefire_large_rad, "mp_thruster_15_balefire_large_rad");

        mp_thruster_20_kerosene = mp_thruster_20_kerosene = new SpaceItemCustomMissilePart()
         .makeThruster(SpaceItemCustomMissilePart.FuelType.KEROSENE, 1.0F, 100000.0F, SpaceItemCustomMissilePart.PartSize.SIZE_20, 1536000, 2400, 308)
         .setHealth(30.0F)
         .setUnlocalizedName("mp_thruster_20_kerosene");
        GameRegistry.registerItem(mp_thruster_20_kerosene, "mp_thruster_20_kerosene");

        mp_thruster_20_kerosene_dual = mp_thruster_20_kerosene_dual = new SpaceItemCustomMissilePart()
         .makeThruster(SpaceItemCustomMissilePart.FuelType.KEROSENE, 1.0F, 100000.0F, SpaceItemCustomMissilePart.PartSize.SIZE_20, 1934000, 3200, 308)
         .setHealth(30.0F)
         .setUnlocalizedName("mp_thruster_20_kerosene_dual");
        GameRegistry.registerItem(mp_thruster_20_kerosene_dual, "mp_thruster_20_kerosene_dual");

        mp_thruster_20_kerosene_triple = mp_thruster_20_kerosene_triple = new SpaceItemCustomMissilePart()
         .makeThruster(SpaceItemCustomMissilePart.FuelType.KEROSENE, 1.0F, 100000.0F, SpaceItemCustomMissilePart.PartSize.SIZE_20, 2542000, 4400, 308)
         .setHealth(30.0F)
         .setUnlocalizedName("mp_thruster_20_kerosene_triple");
        GameRegistry.registerItem(mp_thruster_20_kerosene_triple, "mp_thruster_20_kerosene_triple");

        mp_thruster_20_methalox = mp_thruster_20_methalox = new SpaceItemCustomMissilePart()
         .makeThruster(SpaceItemCustomMissilePart.FuelType.METHALOX, 1.0F, 100000.0F, SpaceItemCustomMissilePart.PartSize.SIZE_20, 890000, 2400, 320)
         .setHealth(30.0F)
         .setUnlocalizedName("mp_thruster_20_methalox");
        GameRegistry.registerItem(mp_thruster_20_methalox, "mp_thruster_20_methalox");

        mp_thruster_20_methalox_dual = mp_thruster_20_methalox_dual = new SpaceItemCustomMissilePart()
         .makeThruster(SpaceItemCustomMissilePart.FuelType.METHALOX, 1.0F, 100000.0F, SpaceItemCustomMissilePart.PartSize.SIZE_20, 1184000, 3200, 320)
         .setHealth(30.0F)
         .setUnlocalizedName("mp_thruster_20_methalox_dual");
        GameRegistry.registerItem(mp_thruster_20_methalox_dual, "mp_thruster_20_methalox_dual");

        mp_thruster_20_methalox_triple = mp_thruster_20_methalox_triple = new SpaceItemCustomMissilePart()
         .makeThruster(SpaceItemCustomMissilePart.FuelType.METHALOX, 1.0F, 100000.0F, SpaceItemCustomMissilePart.PartSize.SIZE_20, 1456000, 4400, 320)
         .setHealth(30.0F)
         .setUnlocalizedName("mp_thruster_20_methalox_triple");
        GameRegistry.registerItem(mp_thruster_20_methalox_triple, "mp_thruster_20_methalox_triple");

        mp_thruster_20_hydrogen = mp_thruster_20_hydrogen = new SpaceItemCustomMissilePart()
         .makeThruster(SpaceItemCustomMissilePart.FuelType.HYDROGEN, 1.0F, 100000.0F, SpaceItemCustomMissilePart.PartSize.SIZE_20, 480000, 2600, 380)
         .setHealth(30.0F)
         .setUnlocalizedName("mp_thruster_20_hydrogen");
        GameRegistry.registerItem(mp_thruster_20_hydrogen, "mp_thruster_20_hydrogen");

        mp_thruster_20_hydrogen_dual = mp_thruster_20_hydrogen_dual = new SpaceItemCustomMissilePart()
         .makeThruster(SpaceItemCustomMissilePart.FuelType.HYDROGEN, 1.0F, 100000.0F, SpaceItemCustomMissilePart.PartSize.SIZE_20, 640000, 3400, 380)
         .setHealth(30.0F)
         .setUnlocalizedName("mp_thruster_20_hydrogen_dual");
        GameRegistry.registerItem(mp_thruster_20_hydrogen_dual, "mp_thruster_20_hydrogen_dual");

        mp_thruster_20_hydrogen_triple = mp_thruster_20_hydrogen_triple = new SpaceItemCustomMissilePart()
         .makeThruster(SpaceItemCustomMissilePart.FuelType.HYDROGEN, 1.0F, 100000.0F, SpaceItemCustomMissilePart.PartSize.SIZE_20, 938000, 4500, 380)
         .setHealth(30.0F)
         .setUnlocalizedName("mp_thruster_20_hydrogen_triple");
        GameRegistry.registerItem(mp_thruster_20_hydrogen_triple, "mp_thruster_20_hydrogen_triple");

        mp_thruster_20_solid = mp_thruster_20_solid = new SpaceItemCustomMissilePart()
         .makeThruster(SpaceItemCustomMissilePart.FuelType.SOLID, 1.0F, 100000.0F, SpaceItemCustomMissilePart.PartSize.SIZE_20, 1400000, 2400, 195)
         .setHealth(35.0F)
         .setWittyText("It's basically just a big hole at the end of the fuel tank.")
         .setUnlocalizedName("mp_thruster_20_solid");
        GameRegistry.registerItem(mp_thruster_20_solid, "mp_thruster_20_solid");

        mp_thruster_20_solid_multi = mp_thruster_20_solid_multi = new SpaceItemCustomMissilePart()
         .makeThruster(SpaceItemCustomMissilePart.FuelType.SOLID, 1.0F, 100000.0F, SpaceItemCustomMissilePart.PartSize.SIZE_20, 1830000, 3200, 195)
         .setHealth(35.0F)
         .setUnlocalizedName("mp_thruster_20_solid_multi");
        GameRegistry.registerItem(mp_thruster_20_solid_multi, "mp_thruster_20_solid_multi");

        mp_thruster_20_solid_multier = mp_thruster_20_solid_multier = new SpaceItemCustomMissilePart()
         .makeThruster(SpaceItemCustomMissilePart.FuelType.SOLID, 1.0F, 100000.0F, SpaceItemCustomMissilePart.PartSize.SIZE_20, 2320000, 4000, 195)
         .setHealth(35.0F)
         .setWittyText("Did I miscount? Hope not.")
         .setUnlocalizedName("mp_thruster_20_solid_multier");
        GameRegistry.registerItem(mp_thruster_20_solid_multier, "mp_thruster_20_solid_multier");

        mp_thruster_20_hydrazine = mp_thruster_20_hydrazine = new SpaceItemCustomMissilePart()
         .makeThruster(SpaceItemCustomMissilePart.FuelType.HYDRAZINE, 1.0F, 100000.0F, SpaceItemCustomMissilePart.PartSize.SIZE_20, 600000, 1200, 220)
         .setHealth(35.0F)
         .setUnlocalizedName("mp_thruster_20_hydrazine");
        GameRegistry.registerItem(mp_thruster_20_hydrazine, "mp_thruster_20_hydrazine");

        mp_thruster_10_hydrazine = mp_thruster_10_hydrazine = new SpaceItemCustomMissilePart()
         .makeThruster(SpaceItemCustomMissilePart.FuelType.HYDRAZINE, 1.0F, 1500.0F, SpaceItemCustomMissilePart.PartSize.SIZE_10, 14000, 120, 220)
         .setHealth(15.0F)
         .setUnlocalizedName("mp_thruster_10_hydrazine");
        GameRegistry.registerItem(mp_thruster_10_hydrazine, "mp_thruster_10_hydrazine");

        mp_stability_10_flat = mp_stability_10_flat = new SpaceItemCustomMissilePart()
         .makeStability(0.5F, SpaceItemCustomMissilePart.PartSize.SIZE_10)
         .setHealth(10.0F)
         .setMaxStackSize(1)
         .setUnlocalizedName("mp_stability_10_flat");
        GameRegistry.registerItem(mp_stability_10_flat, "mp_stability_10_flat");

        mp_stability_10_cruise = mp_stability_10_cruise = new SpaceItemCustomMissilePart()
         .makeStability(0.25F, SpaceItemCustomMissilePart.PartSize.SIZE_10)
         .setHealth(5.0F)
         .setMaxStackSize(1)
         .setUnlocalizedName("mp_stability_10_cruise");
        GameRegistry.registerItem(mp_stability_10_cruise, "mp_stability_10_cruise");

        mp_stability_10_space = mp_stability_10_space = new SpaceItemCustomMissilePart()
         .makeStability(0.35F, SpaceItemCustomMissilePart.PartSize.SIZE_10)
         .setHealth(5.0F)
         .setRarity(SpaceItemCustomMissilePart.Rarity.COMMON)
         .setWittyText("Standing there alone, the ship is waiting / All systems are go, are you sure?")
         .setMaxStackSize(1)
         .setUnlocalizedName("mp_stability_10_space");
        GameRegistry.registerItem(mp_stability_10_space, "mp_stability_10_space");

        mp_stability_15_flat = mp_stability_15_flat = new SpaceItemCustomMissilePart()
         .makeStability(0.5F, SpaceItemCustomMissilePart.PartSize.SIZE_15)
         .setHealth(10.0F)
         .setMaxStackSize(1)
         .setUnlocalizedName("mp_stability_15_flat");
        GameRegistry.registerItem(mp_stability_15_flat, "mp_stability_15_flat");

        mp_stability_15_thin = mp_stability_15_thin = new SpaceItemCustomMissilePart()
         .makeStability(0.35F, SpaceItemCustomMissilePart.PartSize.SIZE_15)
         .setHealth(5.0F)
         .setMaxStackSize(1)
         .setUnlocalizedName("mp_stability_15_thin");
        GameRegistry.registerItem(mp_stability_15_thin, "mp_stability_15_thin");

        mp_stability_15_soyuz = mp_stability_15_soyuz = new SpaceItemCustomMissilePart()
         .makeStability(0.25F, SpaceItemCustomMissilePart.PartSize.SIZE_15)
         .setHealth(15.0F)
         .setRarity(SpaceItemCustomMissilePart.Rarity.COMMON)
         .setWittyText("\u0421\u043e\u044e\u0437!")
         .setMaxStackSize(1)
         .setUnlocalizedName("mp_stability_15_soyuz");
        GameRegistry.registerItem(mp_stability_15_soyuz, "mp_stability_15_soyuz");

        mp_stability_20_flat = mp_stability_20_flat = new SpaceItemCustomMissilePart()
         .makeStability(0.5F, SpaceItemCustomMissilePart.PartSize.SIZE_20)
         .setMaxStackSize(1)
         .setUnlocalizedName("mp_s_20");
        GameRegistry.registerItem(mp_stability_20_flat, "mp_stability_20_flat");

        mp_fuselage_10_kerosene = mp_fuselage_10_kerosene = new SpaceItemCustomMissilePart()
         .makeFuselage(SpaceItemCustomMissilePart.FuelType.KEROSENE, 2500, 1000, SpaceItemCustomMissilePart.PartSize.SIZE_10, SpaceItemCustomMissilePart.PartSize.SIZE_10)
         .setAuthor("Hoboy")
         .setHealth(20.0F)
         .setUnlocalizedName("mp_fuselage_10_kerosene");
        GameRegistry.registerItem(mp_fuselage_10_kerosene, "mp_fuselage_10_kerosene");

        mp_fuselage_10_solid = mp_fuselage_10_solid = new SpaceItemCustomMissilePart()
         .makeFuselage(SpaceItemCustomMissilePart.FuelType.SOLID, 2500, 1000, SpaceItemCustomMissilePart.PartSize.SIZE_10, SpaceItemCustomMissilePart.PartSize.SIZE_10)
         .setHealth(25.0F)
         .setUnlocalizedName("mp_fuselage_10_solid");
        GameRegistry.registerItem(mp_fuselage_10_solid, "mp_fuselage_10_solid");

        mp_fuselage_10_xenon = mp_fuselage_10_xenon = new SpaceItemCustomMissilePart()
         .makeFuselage(SpaceItemCustomMissilePart.FuelType.XENON, 5000, 1000, SpaceItemCustomMissilePart.PartSize.SIZE_10, SpaceItemCustomMissilePart.PartSize.SIZE_10)
         .setHealth(20.0F)
         .setUnlocalizedName("mp_fuselage_10_xenon");
        GameRegistry.registerItem(mp_fuselage_10_xenon, "mp_fuselage_10_xenon");

        mp_fuselage_10_hydrazine = mp_fuselage_10_hydrazine = new SpaceItemCustomMissilePart()
         .makeFuselage(SpaceItemCustomMissilePart.FuelType.HYDRAZINE, 2000, 1000, SpaceItemCustomMissilePart.PartSize.SIZE_10, SpaceItemCustomMissilePart.PartSize.SIZE_10)
         .setHealth(25.0F)
         .setUnlocalizedName("mp_fuselage_10_hydrazine");
        GameRegistry.registerItem(mp_fuselage_10_hydrazine, "mp_fuselage_10_hydrazine");

        rp_fuselage_20_12_hydrazine = rp_fuselage_20_12_hydrazine = new SpaceItemCustomMissilePart()
         .makeFuselage(SpaceItemCustomMissilePart.FuelType.HYDRAZINE, 12500, 1000, SpaceItemCustomMissilePart.PartSize.SIZE_20, SpaceItemCustomMissilePart.PartSize.SIZE_20)
         .setHealth(25.0F)
         .setUnlocalizedName("mp_fuselage_20_hydrazine");
        GameRegistry.registerItem(rp_fuselage_20_12_hydrazine, "rp_fuselage_20_12_hydrazine");

        mp_fuselage_10_long_kerosene = mp_fuselage_10_long_kerosene = new SpaceItemCustomMissilePart()
         .makeFuselage(SpaceItemCustomMissilePart.FuelType.KEROSENE, 5000, 1000, SpaceItemCustomMissilePart.PartSize.SIZE_10, SpaceItemCustomMissilePart.PartSize.SIZE_10)
         .setAuthor("Hoboy")
         .setHealth(30.0F)
         .setUnlocalizedName("mp_fuselage_10_long_kerosene");
        GameRegistry.registerItem(mp_fuselage_10_long_kerosene, "mp_fuselage_10_long_kerosene");

        mp_fuselage_10_long_solid = mp_fuselage_10_long_solid = new SpaceItemCustomMissilePart()
         .makeFuselage(SpaceItemCustomMissilePart.FuelType.SOLID, 5000, 1000, SpaceItemCustomMissilePart.PartSize.SIZE_10, SpaceItemCustomMissilePart.PartSize.SIZE_10)
         .setHealth(35.0F)
         .setUnlocalizedName("mp_fuselage_10_long_solid");
        GameRegistry.registerItem(mp_fuselage_10_long_solid, "mp_fuselage_10_long_solid");

        mp_fuselage_10_15_kerosene = mp_fuselage_10_15_kerosene = new SpaceItemCustomMissilePart()
         .makeFuselage(SpaceItemCustomMissilePart.FuelType.KEROSENE, 10000, 1000, SpaceItemCustomMissilePart.PartSize.SIZE_10, SpaceItemCustomMissilePart.PartSize.SIZE_15)
         .setHealth(40.0F)
         .setUnlocalizedName("mp_fuselage_10_15_kerosene");
        GameRegistry.registerItem(mp_fuselage_10_15_kerosene, "mp_fuselage_10_15_kerosene");

        mp_fuselage_10_15_solid = mp_fuselage_10_15_solid = new SpaceItemCustomMissilePart()
         .makeFuselage(SpaceItemCustomMissilePart.FuelType.SOLID, 10000, 1000, SpaceItemCustomMissilePart.PartSize.SIZE_10, SpaceItemCustomMissilePart.PartSize.SIZE_15)
         .setHealth(40.0F)
         .setUnlocalizedName("mp_fuselage_10_15_solid");
        GameRegistry.registerItem(mp_fuselage_10_15_solid, "mp_fuselage_10_15_solid");

        mp_fuselage_10_15_hydrogen = mp_fuselage_10_15_hydrogen = new SpaceItemCustomMissilePart()
         .makeFuselage(SpaceItemCustomMissilePart.FuelType.HYDROGEN, 10000, 1000, SpaceItemCustomMissilePart.PartSize.SIZE_10, SpaceItemCustomMissilePart.PartSize.SIZE_15)
         .setHealth(40.0F)
         .setUnlocalizedName("mp_fuselage_10_15_hydrogen");
        GameRegistry.registerItem(mp_fuselage_10_15_hydrogen, "mp_fuselage_10_15_hydrogen");

        mp_fuselage_10_15_balefire = mp_fuselage_10_15_balefire = new SpaceItemCustomMissilePart()
         .makeFuselage(SpaceItemCustomMissilePart.FuelType.BALEFIRE, 10000, 1000, SpaceItemCustomMissilePart.PartSize.SIZE_10, SpaceItemCustomMissilePart.PartSize.SIZE_15)
         .setHealth(40.0F)
         .setUnlocalizedName("mp_fuselage_10_15_balefire");
        GameRegistry.registerItem(mp_fuselage_10_15_balefire, "mp_fuselage_10_15_balefire");

        mp_fuselage_15_kerosene = mp_fuselage_15_kerosene = new SpaceItemCustomMissilePart()
         .makeFuselage(SpaceItemCustomMissilePart.FuelType.KEROSENE, 15000, 1000, SpaceItemCustomMissilePart.PartSize.SIZE_15, SpaceItemCustomMissilePart.PartSize.SIZE_15)
         .setAuthor("Hoboy")
         .setHealth(50.0F)
         .setUnlocalizedName("mp_fuselage_15_kerosene");
        GameRegistry.registerItem(mp_fuselage_15_kerosene, "mp_fuselage_15_kerosene");

        mp_fuselage_15_solid = mp_fuselage_15_solid = new SpaceItemCustomMissilePart()
         .makeFuselage(SpaceItemCustomMissilePart.FuelType.SOLID, 15000, 1000, SpaceItemCustomMissilePart.PartSize.SIZE_15, SpaceItemCustomMissilePart.PartSize.SIZE_15)
         .setHealth(60.0F)
         .setUnlocalizedName("mp_fuselage_15_solid")
         .setTextureName("hbm:mp_fuselage");
        GameRegistry.registerItem(mp_fuselage_15_solid, "mp_fuselage_15_solid");

        mp_fuselage_15_hydrogen = mp_fuselage_15_hydrogen = new SpaceItemCustomMissilePart()
         .makeFuselage(SpaceItemCustomMissilePart.FuelType.HYDROGEN, 15000, 1000, SpaceItemCustomMissilePart.PartSize.SIZE_15, SpaceItemCustomMissilePart.PartSize.SIZE_15)
         .setHealth(50.0F)
         .setUnlocalizedName("mp_fuselage_15_hydrogen")
         .setTextureName("hbm:mp_fuselage");
        GameRegistry.registerItem(mp_fuselage_15_hydrogen, "mp_fuselage_15_hydrogen");

        mp_fuselage_15_balefire = mp_fuselage_15_balefire = new SpaceItemCustomMissilePart()
         .makeFuselage(SpaceItemCustomMissilePart.FuelType.BALEFIRE, 15000, 1000, SpaceItemCustomMissilePart.PartSize.SIZE_15, SpaceItemCustomMissilePart.PartSize.SIZE_15)
         .setHealth(75.0F)
         .setUnlocalizedName("mp_fuselage_15_balefire")
         .setTextureName("hbm:mp_fuselage");
        GameRegistry.registerItem(mp_fuselage_15_balefire, "mp_fuselage_15_balefire");

        mp_fuselage_15_20_kerosene = mp_fuselage_15_20_kerosene = new SpaceItemCustomMissilePart()
         .makeFuselage(SpaceItemCustomMissilePart.FuelType.KEROSENE, 20000, 1000, SpaceItemCustomMissilePart.PartSize.SIZE_15, SpaceItemCustomMissilePart.PartSize.SIZE_20)
         .setAuthor("Hoboy")
         .setHealth(70.0F)
         .setUnlocalizedName("mp_fuselage_15_20_kerosene")
         .setCreativeTab(MainRegistry.missileTab)
         .setTextureName("hbm:mp_fuselage");
        GameRegistry.registerItem(mp_fuselage_15_20_kerosene, "mp_fuselage_15_20_kerosene");

        mp_fuselage_15_20_solid = mp_fuselage_15_20_solid = new SpaceItemCustomMissilePart()
         .makeFuselage(SpaceItemCustomMissilePart.FuelType.SOLID, 20000, 1000, SpaceItemCustomMissilePart.PartSize.SIZE_15, SpaceItemCustomMissilePart.PartSize.SIZE_20)
         .setHealth(70.0F)
         .setUnlocalizedName("mp_fuselage_15_20_solid")
         .setTextureName("hbm:mp_fuselage");
        GameRegistry.registerItem(mp_fuselage_15_20_solid, "mp_fuselage_15_20_solid");

        mp_warhead_10_he = mp_warhead_10_he = new SpaceItemCustomMissilePart()
         .makeWarhead(SpaceItemCustomMissilePart.WarheadType.HE, 15.0F, 1500, SpaceItemCustomMissilePart.PartSize.SIZE_10)
         .setHealth(5.0F)
         .setUnlocalizedName("mp_warhead_10_he")
         .setMaxStackSize(1)
         .setTextureName("hbm:mp_warhead");
        GameRegistry.registerItem(mp_warhead_10_he, "mp_warhead_10_he");

        mp_warhead_10_incendiary = mp_warhead_10_incendiary = new SpaceItemCustomMissilePart()
         .makeWarhead(SpaceItemCustomMissilePart.WarheadType.INC, 15.0F, 1500, SpaceItemCustomMissilePart.PartSize.SIZE_10)
         .setHealth(5.0F)
         .setUnlocalizedName("mp_warhead_10_incendiary")
         .setMaxStackSize(1)
         .setTextureName("hbm:mp_warhead");
        GameRegistry.registerItem(mp_warhead_10_incendiary, "mp_warhead_10_incendiary");

        mp_warhead_10_buster = mp_warhead_10_buster = new SpaceItemCustomMissilePart()
         .makeWarhead(SpaceItemCustomMissilePart.WarheadType.BUSTER, 5.0F, 1500, SpaceItemCustomMissilePart.PartSize.SIZE_10)
         .setHealth(5.0F)
         .setUnlocalizedName("mp_warhead_10_buster")
         .setMaxStackSize(1)
         .setTextureName("hbm:mp_warhead");
        GameRegistry.registerItem(mp_warhead_10_buster, "mp_warhead_10_buster");

        mp_warhead_10_nuclear = mp_warhead_10_nuclear = new SpaceItemCustomMissilePart()
         .makeWarhead(SpaceItemCustomMissilePart.WarheadType.NUCLEAR, 35.0F, 1500, SpaceItemCustomMissilePart.PartSize.SIZE_10)
         .setTitle("Tater Tot")
         .setHealth(10.0F)
         .setUnlocalizedName("mp_warhead_10_nuclear")
         .setMaxStackSize(1)
         .setTextureName("hbm:mp_warhead");
        GameRegistry.registerItem(mp_warhead_10_nuclear, "mp_warhead_10_nuclear");

        mp_warhead_10_nuclear_large = mp_warhead_10_nuclear_large = new SpaceItemCustomMissilePart()
         .makeWarhead(SpaceItemCustomMissilePart.WarheadType.NUCLEAR, 75.0F, 2500, SpaceItemCustomMissilePart.PartSize.SIZE_10)
         .setTitle("Chernobyl Boris")
         .setHealth(15.0F)
         .setUnlocalizedName("mp_warhead_10_nuclear_large")
         .setMaxStackSize(1)
         .setTextureName("hbm:mp_warhead");
        GameRegistry.registerItem(mp_warhead_10_nuclear_large, "mp_warhead_10_nuclear_large");

        mp_warhead_10_taint = mp_warhead_10_taint = new SpaceItemCustomMissilePart()
         .makeWarhead(SpaceItemCustomMissilePart.WarheadType.TAINT, 15.0F, 1500, SpaceItemCustomMissilePart.PartSize.SIZE_10)
         .setHealth(20.0F)
         .setRarity(SpaceItemCustomMissilePart.Rarity.UNCOMMON)
         .setWittyText("Eat my taint! Bureaucracy is dead and we killed it!")
         .setUnlocalizedName("mp_warhead_10_taint")
         .setMaxStackSize(1)
         .setTextureName("hbm:mp_warhead");
        GameRegistry.registerItem(mp_warhead_10_taint, "mp_warhead_10_taint");

        mp_warhead_10_cloud = mp_warhead_10_cloud = new SpaceItemCustomMissilePart()
         .makeWarhead(SpaceItemCustomMissilePart.WarheadType.CLOUD, 15.0F, 1500, SpaceItemCustomMissilePart.PartSize.SIZE_10)
         .setHealth(20.0F)
         .setRarity(SpaceItemCustomMissilePart.Rarity.RARE)
         .setUnlocalizedName("mp_warhead_10_cloud")
         .setMaxStackSize(1)
         .setTextureName("hbm:mp_warhead");
        GameRegistry.registerItem(mp_warhead_10_cloud, "mp_warhead_10_cloud");

        mp_warhead_15_he = mp_warhead_15_he = new SpaceItemCustomMissilePart()
         .makeWarhead(SpaceItemCustomMissilePart.WarheadType.HE, 50.0F, 2500, SpaceItemCustomMissilePart.PartSize.SIZE_15)
         .setHealth(10.0F)
         .setUnlocalizedName("mp_warhead_15_he")
         .setMaxStackSize(1)
         .setTextureName("hbm:mp_warhead");
        GameRegistry.registerItem(mp_warhead_15_he, "mp_warhead_15_he");

        mp_warhead_15_incendiary = mp_warhead_15_incendiary = new SpaceItemCustomMissilePart()
         .makeWarhead(SpaceItemCustomMissilePart.WarheadType.INC, 35.0F, 2500, SpaceItemCustomMissilePart.PartSize.SIZE_15)
         .setHealth(10.0F)
         .setUnlocalizedName("mp_warhead_15_incendiary")
         .setMaxStackSize(1)
         .setTextureName("hbm:mp_warhead");
        GameRegistry.registerItem(mp_warhead_15_incendiary, "mp_warhead_15_incendiary");

        mp_warhead_15_nuclear = mp_warhead_15_nuclear = new SpaceItemCustomMissilePart()
         .makeWarhead(SpaceItemCustomMissilePart.WarheadType.NUCLEAR, 125.0F, 5000, SpaceItemCustomMissilePart.PartSize.SIZE_15)
         .setTitle("Auntie Bertha")
         .setHealth(15.0F)
         .setUnlocalizedName("mp_warhead_15_nuclear")
         .setMaxStackSize(1)
         .setTextureName("hbm:mp_warhead");
        GameRegistry.registerItem(mp_warhead_15_nuclear, "mp_warhead_15_nuclear");

        mp_warhead_15_boxcar = mp_warhead_15_boxcar = new SpaceItemCustomMissilePart()
         .makeWarhead(SpaceItemCustomMissilePart.WarheadType.TX, 250.0F, 7500, SpaceItemCustomMissilePart.PartSize.SIZE_15)
         .setWittyText("?!?!")
         .setHealth(35.0F)
         .setRarity(SpaceItemCustomMissilePart.Rarity.LEGENDARY)
         .setUnlocalizedName("mp_warhead_15_boxcar")
         .setMaxStackSize(1)
         .setTextureName("hbm:mp_warhead");
        GameRegistry.registerItem(mp_warhead_15_boxcar, "mp_warhead_15_boxcar");

        mp_warhead_15_n2 = mp_warhead_15_n2 = new SpaceItemCustomMissilePart()
         .makeWarhead(SpaceItemCustomMissilePart.WarheadType.N2, 100.0F, 5000, SpaceItemCustomMissilePart.PartSize.SIZE_15)
         .setWittyText("[screams geometrically]")
         .setHealth(20.0F)
         .setRarity(SpaceItemCustomMissilePart.Rarity.RARE)
         .setUnlocalizedName("mp_warhead_15_n2")
         .setMaxStackSize(1)
         .setTextureName("hbm:mp_warhead");
        GameRegistry.registerItem(mp_warhead_15_n2, "mp_warhead_15_n2");

        mp_warhead_15_balefire = mp_warhead_15_balefire = new SpaceItemCustomMissilePart()
         .makeWarhead(SpaceItemCustomMissilePart.WarheadType.BALEFIRE, 100.0F, 7500, SpaceItemCustomMissilePart.PartSize.SIZE_15)
         .setRarity(SpaceItemCustomMissilePart.Rarity.LEGENDARY)
         .setAuthor("VT-6/24")
         .setHealth(15.0F)
         .setWittyText("Hightower, never forgetti.")
         .setUnlocalizedName("mp_warhead_15_balefire")
         .setMaxStackSize(1)
         .setTextureName("hbm:mp_warhead");
        GameRegistry.registerItem(mp_warhead_15_balefire, "mp_warhead_15_balefire");

        mp_warhead_15_turbine = mp_warhead_15_turbine = new SpaceItemCustomMissilePart()
         .makeWarhead(SpaceItemCustomMissilePart.WarheadType.TURBINE, 200.0F, 5000, SpaceItemCustomMissilePart.PartSize.SIZE_15)
         .setRarity(SpaceItemCustomMissilePart.Rarity.SEWS_CLOTHES_AND_SUCKS_HORSE_COCK)
         .setHealth(250.0F)
         .setUnlocalizedName("mp_warhead_15_turbine")
         .setMaxStackSize(1)
         .setTextureName("hbm:mp_warhead");
        GameRegistry.registerItem(mp_warhead_15_turbine, "mp_warhead_15_turbine");

        mp_chip_1 = mp_chip_1 = new SpaceItemCustomMissilePart().makeChip(0.1F).setUnlocalizedName("mp_c_1").setMaxStackSize(1).setTextureName("hbm:mp_c_1");
        GameRegistry.registerItem(mp_chip_1, "mp_chip_1");

        mp_chip_2 = mp_chip_2 = new SpaceItemCustomMissilePart().makeChip(0.05F).setUnlocalizedName("mp_c_2").setMaxStackSize(1).setTextureName("hbm:mp_c_2");
        GameRegistry.registerItem(mp_chip_2, "mp_chip_2");

        mp_chip_3 = mp_chip_3 = new SpaceItemCustomMissilePart().makeChip(0.01F).setUnlocalizedName("mp_c_3").setMaxStackSize(1).setTextureName("hbm:mp_c_3");
        GameRegistry.registerItem(mp_chip_3, "mp_chip_3");

        mp_chip_4 = mp_chip_4 = new SpaceItemCustomMissilePart().makeChip(0.005F).setUnlocalizedName("mp_c_4").setMaxStackSize(1).setTextureName("hbm:mp_c_4");
        GameRegistry.registerItem(mp_chip_4, "mp_chip_4");

        mp_chip_5 = mp_chip_5 = new SpaceItemCustomMissilePart().makeChip(0.0F).setUnlocalizedName("mp_c_5").setMaxStackSize(1).setTextureName("hbm:mp_c_5");
        GameRegistry.registerItem(mp_chip_5, "mp_chip_5");

        rp_fuselage_20_12 = rp_fuselage_20_12 = new SpaceItemCustomMissilePart()
         .makeFuselage(SpaceItemCustomMissilePart.FuelType.ANY, 64000, 4000, SpaceItemCustomMissilePart.PartSize.SIZE_20, SpaceItemCustomMissilePart.PartSize.SIZE_20)
         .setUnlocalizedName("rp_f_20_12")
         .setTextureName("hbm:mp_fuselage");
        GameRegistry.registerItem(rp_fuselage_20_12, "rp_fuselage_20_12");

        rp_fuselage_20_6 = rp_fuselage_20_6 = new SpaceItemCustomMissilePart()
         .makeFuselage(SpaceItemCustomMissilePart.FuelType.ANY, 32000, 2100, SpaceItemCustomMissilePart.PartSize.SIZE_20, SpaceItemCustomMissilePart.PartSize.SIZE_20)
         .setUnlocalizedName("rp_f_20_6")
         .setTextureName("hbm:mp_fuselage");
        GameRegistry.registerItem(rp_fuselage_20_6, "rp_fuselage_20_6");

        rp_fuselage_20_3 = rp_fuselage_20_3 = new SpaceItemCustomMissilePart()
         .makeFuselage(SpaceItemCustomMissilePart.FuelType.ANY, 16000, 1200, SpaceItemCustomMissilePart.PartSize.SIZE_20, SpaceItemCustomMissilePart.PartSize.SIZE_20)
         .setUnlocalizedName("rp_f_20_3")
         .setTextureName("hbm:mp_fuselage");
        GameRegistry.registerItem(rp_fuselage_20_3, "rp_fuselage_20_3");

        rp_fuselage_20_1 = rp_fuselage_20_1 = new SpaceItemCustomMissilePart()
         .makeFuselage(SpaceItemCustomMissilePart.FuelType.ANY, 6000, 500, SpaceItemCustomMissilePart.PartSize.SIZE_20, SpaceItemCustomMissilePart.PartSize.SIZE_20)
         .setUnlocalizedName("rp_f_20_1")
         .setTextureName("hbm:mp_fuselage");
        GameRegistry.registerItem(rp_fuselage_20_1, "rp_fuselage_20_1");

        rp_legs_20 = rp_legs_20 = new SpaceItemCustomMissilePart()
         .makeStability(0.0F, SpaceItemCustomMissilePart.PartSize.SIZE_20)
         .setMaxStackSize(1)
         .setUnlocalizedName("rp_l_20")
         .setTextureName("hbm:mp_fuselage");
        GameRegistry.registerItem(rp_legs_20, "rp_legs_20");

        rp_capsule_20 = rp_capsule_20 = new SpaceItemCustomMissilePart()
         .makeWarhead(SpaceItemCustomMissilePart.WarheadType.APOLLO, 15.0F, 8000, SpaceItemCustomMissilePart.PartSize.SIZE_20)
         .setUnlocalizedName("rp_c_20")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.missileTab)
         .setTextureName("hbm:mp_warhead");
        GameRegistry.registerItem(rp_capsule_20, "rp_capsule_20");

        rp_station_core_20 = rp_station_core_20 = new SpaceItemCustomMissilePart()
         .makeWarhead(SpaceItemCustomMissilePart.WarheadType.SATELLITE, 15.0F, 64000, SpaceItemCustomMissilePart.PartSize.SIZE_20)
         .setUnlocalizedName("rp_sc_20")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.missileTab)
         .setTextureName("hbm:mp_warhead");
        GameRegistry.registerItem(rp_station_core_20, "rp_station_core_20");

        rp_pod_20 = rp_pod_20 = new SpaceItemCustomMissilePart()
         .makeWarhead(SpaceItemCustomMissilePart.WarheadType.APOLLO, 15.0F, 4000, SpaceItemCustomMissilePart.PartSize.SIZE_20)
         .setUnlocalizedName("rp_pod_20")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.missileTab)
         .setTextureName("hbm:mp_warhead");
        GameRegistry.registerItem(rp_pod_20, "rp_pod_20");
    }
}

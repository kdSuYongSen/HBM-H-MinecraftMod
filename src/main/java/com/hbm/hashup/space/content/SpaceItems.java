// 手工编写（非反编译产物）：把 Space 分支里 ModItems 新增、且本阶段要用的物品注册到 hbmhashup 命名空间。
// 定义逐条对应 HBM: Space 1.0.27_X5645_H261 的 com/hbm/items/ModItems.java。
package com.hbm.hashup.space.content;

import com.hbm.hashup.space.items.machine.ItemSatellite;
import com.hbm.items.ItemCustomLore;
import com.hbm.items.machine.ItemBattery;
import com.hbm.hashup.space.items.weapon.ItemCustomRocket;
import com.hbm.main.MainRegistry;

import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.item.Item;

/**
 * Space 独有的物品（不含火箭部件，那些在 {@link SpaceMissileParts} 里统一生成）。
 *
 * <p>只收录「已移植的子系统实际用到」的条目；每加一批机器/物品就往下补。
 * 命名沿用上游（{@code rocket_custom}、{@code sat_war} 等）。</p>
 */
public final class SpaceItems {

    /** 可组装的火箭本体（上游 {@code ItemCustomRocket}，主分支没有这个类）。 */
    public static Item rocket_custom;
    /** 戴森中继卫星（Space 新增）。 */
    public static Item sat_dyson_relay;
    /** 军用卫星（Space 新增）。 */
    public static Item sat_war;
    /** 大气扫描仪（Space 新增，配大气工程机器用）。 */
    public static Item atmosphere_scanner;
    /** 铪锭（Space 新增材料，反物质核弹装配件）。 */
    public static Item ingot_hafnium;
    /** 天使核心（BFA 天使掉落，16M RF 电池）。 */
    public static Item core_angel;
    /** 甲壳尾（Scutterfish 掉落，合成材料）。 */
    public static Item scuttertail;

    private static boolean registered;

    private SpaceItems() {}

    public static void register() {
        if (registered) {
            return;
        }
        registered = true;

        rocket_custom = new ItemCustomRocket().setUnlocalizedName("rocket_custom")
            .setMaxStackSize(1)
            .setCreativeTab(null)
            .setTextureName("hbm:missile_custom");

        sat_dyson_relay = new ItemSatellite(32000).setUnlocalizedName("sat_dyson_relay")
            .setMaxStackSize(1)
            .setCreativeTab(MainRegistry.missileTab)
            .setTextureName("hbmhashup:sat_dyson_relay");

        sat_war = new ItemSatellite(128000).setUnlocalizedName("sat_war")
            .setMaxStackSize(1)
            .setCreativeTab(null)
            .setTextureName("hbm:sat_gerald");

        GameRegistry.registerItem(rocket_custom, "rocket_custom");
        GameRegistry.registerItem(sat_dyson_relay, "sat_dyson_relay");
        atmosphere_scanner = new com.hbm.hashup.space.items.tool.ItemAtmosphereScanner()
            .setUnlocalizedName("atmosphere_scanner")
            .setMaxStackSize(1)
            .setCreativeTab(MainRegistry.consumableTab)
            .setTextureName("hbmhashup:atmosphere_scanner");

        GameRegistry.registerItem(sat_war, "sat_war");
        ingot_hafnium = new ItemCustomLore().setUnlocalizedName("ingot_hafnium")
            .setCreativeTab(MainRegistry.partsTab)
            .setTextureName("hbmhashup:ingot_hafnium");

        core_angel = new ItemBattery(16000000L, 16000000L, 800000L)
            .setUnlocalizedName("core_angel")
            .setMaxStackSize(1)
            .setCreativeTab(MainRegistry.controlTab)
            .setTextureName("hbmhashup:core_angel");

        scuttertail = new ItemCustomLore().setUnlocalizedName("scuttertail")
            .setCreativeTab(MainRegistry.partsTab)
            .setTextureName("hbmhashup:scuttertail");

        GameRegistry.registerItem(ingot_hafnium, "ingot_hafnium");
        GameRegistry.registerItem(core_angel, "core_angel");
        GameRegistry.registerItem(scuttertail, "scuttertail");
        GameRegistry.registerItem(atmosphere_scanner, "atmosphere_scanner");
    }
}

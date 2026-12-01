package com.hbm.hashup.invtweaks;

import net.minecraftforge.common.config.Configuration;

/**
 * 背包整理模块的 Forge 配置项（落在主 {@code hbmhashup.cfg} 里）。
 *
 * <p>更细的排序行为（规则集、自动补货、快捷键、按钮显示等）沿用上游 InvTweaks 自己的
 * {@code config/hbmhashup/invtweaks/InvTweaks.cfg}，游戏内可从 GUI 里的「...」按钮进入设置，
 * 这样两套配置各管一段，不会互相覆盖。
 */
public final class InvTweaksOptions {

    private InvTweaksOptions() {}

    /** 总开关：关掉后整套整理功能（按键、中键、按钮、自动补货、快捷键）都不注册。 */
    public static boolean enabled = true;

    /** 中键整理（关闭后只剩 R 键与 GUI 排序按钮）。 */
    public static boolean middleClickSort = true;

    /**
     * 中键复制优先：开启时，创造模式物品栏 / 创造模式下中键指向有物品的槽会让位给原版
     * 「复制物品」，只有其余情况才整理。这是本项目章程里明确要求的优先级。
     */
    public static boolean middleClickCopyPriority = true;

    /** 检测到玩家装了原版 Inventory Tweaks 时整体禁用本模块，避免双份整理。 */
    public static boolean yieldToStandalone = true;

    public static void synchronize(Configuration configuration) {
        String category = "inventory_sorting";

        enabled = configuration.getBoolean(
            "enabled",
            category,
            enabled,
            "Master switch for the inventory sorting module (ported from Inventory Tweaks 1.59).\n"
                + "When disabled, no key binding, middle-click handler, sorting buttons, auto-refill or shortcuts are registered.");

        middleClickSort = configuration.getBoolean(
            "middleClickSort",
            category,
            middleClickSort,
            "Sort the container/inventory on middle click. Disable to keep middle click completely vanilla.");

        middleClickCopyPriority = configuration.getBoolean(
            "middleClickCopyPriority",
            category,
            middleClickCopyPriority,
            "Give vanilla 'copy item' (middle click in the creative inventory) priority over sorting.\n"
                + "When true: the creative inventory screen is left alone, and in creative mode middle-clicking a slot\n"
                + "that holds an item copies it instead of sorting. Sorting still happens on empty slots and in survival.");

        yieldToStandalone = configuration.getBoolean(
            "yieldToStandalone",
            category,
            yieldToStandalone,
            "Disable this module when the standalone 'Inventory Tweaks' mod is installed, so sorting does not run twice.");
    }
}

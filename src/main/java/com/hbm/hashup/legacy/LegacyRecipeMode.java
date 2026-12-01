package com.hbm.hashup.legacy;

/**
 * 历史机器的加工方式。
 *
 * <p>旧版机器的配方系统在当前 HBM 里大多已被重写，这里只复用仍然可用的公共 API：
 * 原版熔炼表、HBM 离心机配方、原版工作台配方，剩下的用一张内置转化表。</p>
 */
public enum LegacyRecipeMode {
    /** 不加工（容器机）。 */
    NONE,
    /** 原版熔炉配方（{@code FurnaceRecipes}）。 */
    SMELT,
    /** 燃料驱动的熔炼（核能熔炉：燃料槽 + 待烧槽 + 输出槽，30 tick/个，不耗电）。 */
    FUEL_SMELT,
    /** HBM 离心机配方（{@code CentrifugeRecipes.getOutput}）。 */
    CENTRIFUGE,
    /** 原版工作台配方，使用 3×3 输入槽。 */
    CRAFT,
    /** 内置转化表：铀锭 → 超镄锭。 */
    TRANSMUTE
}

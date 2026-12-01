package com.hbm.hashup.legacy;

/** 历史机器的功能类别。 */
public enum LegacyMachineKind {
    /** 有输入/输出槽的加工机（配方由 {@link LegacyRecipeMode} 决定）。 */
    PROCESSOR,
    /** 燃烧燃料发电。 */
    GENERATOR,
    /** 太阳能发电（需要露天 + 白天）。 */
    SOLAR,
    /** 只有容器功能，没有加工逻辑。 */
    STORAGE,
    /** 结构/装饰方块，没有 GUI。 */
    STRUCTURE,
    /** 反应堆结构件（舱门/端口）：有 TE、无 GUI，指令转发给附近反应堆核心。 */
    REACTOR_PART
}

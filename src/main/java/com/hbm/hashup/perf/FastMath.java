package com.hbm.hashup.perf;

import com.kdsys.reactionindustry.config.RIOptions;

/**
 * 三角函数运算的统一入口。{@code MixinMathHelper} 把 {@code MathHelper.sin/cos} 的返回值
 * 重定向到这里，算法由设置界面选择（默认 Riven's Half）。
 */
public final class FastMath {

    private static volatile MathAlgorithm algorithm = MathAlgorithm.RIVENS_HALF;

    static {
        refresh();
    }

    private FastMath() {}

    /** 配置变更后调用，重新读取算法选择。 */
    public static void refresh() {
        algorithm = MathAlgorithm.byId(RIOptions.mathAlgorithm());
        com.hbm.hashup.HashUP.LOG.info("[perf] math algorithm = {} ({})", algorithm.name(), algorithm.displayName());
    }

    public static MathAlgorithm algorithm() {
        return algorithm;
    }

    public static float sin(float rad) {
        return algorithm.sin(rad);
    }

    public static float cos(float rad) {
        return algorithm.cos(rad);
    }
}

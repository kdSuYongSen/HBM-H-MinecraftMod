package com.hbm.hashup.fusion;

import com.kdsys.reactionindustry.config.RIOptions;

/**
 * 聚变调速管（Klystron）的能量平衡参数。
 *
 * <p>
 * 原版调速管的输出目标被写死为 {@code 1,000,000 KyU/t}，而 HBM 自己的聚变配方点火需求最高到
 * {@code 10,000,000 KyU}（DHC / 恒星流），要么堆十几个调速管、要么走耦合器链路，非常笨重。
 * </p>
 *
 * <p>
 * 这里把上限放大到 {@code 100 万 × 倍率}（默认 ×4 = 400 万 KyU/t），<b>但电价仍是 1:1</b>：
 * 调速管的电力需求是 {@code powerReq = ceil(outputTarget × 节流系数)}，目标值一提高，它自己就会
 * 按比例多吃电（400 万 KyU 就要 400 万 HE/t，缓存 4 亿 HE），不会凭空多出能量。
 * 换句话说：只是少堆几台机器，总电费并没有变便宜。
 * </p>
 *
 * <p>
 * 压缩空气同样按输出档位放大（见 {@link #airMultiplier(long)}）：原版无论目标多高都是 2500 mB/t，
 * 现在 100 万以内维持原价，往上按 {@code 目标/100 万} 线性加价，400 万就是 10,000 mB/t。
 * </p>
 */
public final class FusionKlystronTuning {

    /** 原版输出上限，KyU/t。 */
    public static final long BASE_MAX_OUTPUT = 1_000_000L;

    /** 原版满速空气消耗，mB/t。 */
    public static final int BASE_AIR_CONSUMPTION = 2_500;

    private FusionKlystronTuning() {}

    /** 当前配置下的输出上限，KyU/t。 */
    public static long maxOutput() {
        return BASE_MAX_OUTPUT * RIOptions.klystronOutputScale();
    }

    /** 把玩家/程序给的目标值夹到 [0, 上限]。 */
    public static long clampTarget(long target) {
        if (target <= 0L) {
            return 0L;
        }
        return Math.min(target, maxOutput());
    }

    /**
     * 空气消耗倍率：{@code max(1, 目标 / 100 万)}。
     *
     * <p>
     * 低于/等于原版上限时保持 1.0（老存档、老机器手感不变），往上线性加价：
     * 200 万 → ×2（5000 mB/t）、400 万 → ×4（10000 mB/t）。上限由 {@link RIOptions#klystronOutputScale()}
     * 决定，所以倍率最大等于该值。
     * </p>
     */
    public static double airMultiplier(long target) {
        if (target <= BASE_MAX_OUTPUT) {
            return 1.0D;
        }
        return Math.min(RIOptions.klystronOutputScale(), (double) target / (double) BASE_MAX_OUTPUT);
    }
}

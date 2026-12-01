package com.hbm.hashup.perf;

/**
 * 三角函数算法集合，移植自 BetterFPS 1.7 分支的 {@code me.guichaguri.betterfps.math}。
 *
 * <p>
 * BetterFPS 通过类转换器把 {@code MathHelper.sin/cos} 换成查表或级数实现，本模组改用 Mixin
 * 注入 {@link net.minecraft.util.MathHelper}，算法逻辑保持一致，方便在设置里切换与测速。
 * </p>
 *
 * <p>
 * 原项目：<a href="https://github.com/Guichaguri/BetterFps">Guichaguri/BetterFps</a>，
 * 许可证 LGPL-2.1，版权归 &copy; 2015 Guilherme Chaguri 所有。本文件为 Java 重排后的衍生版本，
 * 同样以 LGPL-2.1 提供；完整声明见 jar 内 {@code META-INF/THIRD-PARTY-NOTICES.txt}。
 * </p>
 */
public enum MathAlgorithm {

    /** 直接调用 {@link Math#sin(double)}，精度最高、速度最慢。 */
    JAVA("Java Math"),
    /** Riven 的 4096 项 sin/cos 双表。 */
    RIVENS("Riven"),
    /** Riven Half：半表加符号翻转，内存占用减半，通常是最佳折中。 */
    RIVENS_HALF("Riven's Half"),
    /** Riven Full：单表 + 90 度相位偏移求 cos。 */
    RIVENS_FULL("Riven's Full"),
    /** LibGDX 的 16384 项单表。 */
    LIBGDX("LibGDX"),
    /** 17 阶泰勒展开，无查表。 */
    TAYLOR("Taylor"),
    /** 随机数（BetterFPS 的压力测试对照项，不可用于实际渲染）。 */
    RANDOM("Random (test only)");

    private static final int SIN_BITS = 12;
    private static final int SIN_MASK = ~(-1 << SIN_BITS);
    private static final int SIN_COUNT = SIN_MASK + 1;
    private static final float RAD_FULL = (float) (Math.PI * 2.0);
    private static final float DEG_FULL = 360.0F;
    private static final float RAD_TO_INDEX = SIN_COUNT / RAD_FULL;
    private static final float DEG_TO_INDEX = SIN_COUNT / DEG_FULL;
    private static final float SIN_TO_COS = (float) (Math.PI * 0.5F);

    /** RIVENS：sin / cos 各一张 4096 项表。 */
    private static final float[] TABLE_SIN = new float[SIN_COUNT];
    private static final float[] TABLE_COS = new float[SIN_COUNT];
    /** RIVENS_FULL：单张 4096 项表。 */
    private static final float[] TABLE_FULL = new float[SIN_COUNT];
    /** RIVENS_HALF：2048 项半表。 */
    private static final float[] TABLE_HALF = new float[(SIN_MASK >> 1) + 1];
    /** LIBGDX：16384 项单表。 */
    private static final float[] TABLE_LIBGDX;
    private static final int LIBGDX_BITS = 14;
    private static final int LIBGDX_MASK = ~(-1 << LIBGDX_BITS);
    private static final int LIBGDX_COUNT = LIBGDX_MASK + 1;
    private static final float LIBGDX_RAD_TO_INDEX = LIBGDX_COUNT / RAD_FULL;

    static {
        for (int i = 0; i < SIN_COUNT; i++) {
            TABLE_SIN[i] = (float) Math.sin((i + 0.5F) / SIN_COUNT * RAD_FULL);
            TABLE_COS[i] = (float) Math.cos((i + 0.5F) / SIN_COUNT * RAD_FULL);
        }
        // 四个正方向取精确值，避免查表误差导致方块朝向偏移
        for (int i = 0; i < 360; i += 90) {
            TABLE_SIN[(int) (i * DEG_TO_INDEX) & SIN_MASK] = (float) Math.sin(i * Math.PI / 180.0);
            TABLE_COS[(int) (i * DEG_TO_INDEX) & SIN_MASK] = (float) Math.cos(i * Math.PI / 180.0);
        }

        int quarter = SIN_COUNT / 4;
        for (int i = 0; i < SIN_COUNT; i++) {
            TABLE_FULL[i] = (float) Math.sin((i + Math.min(1, i % quarter) * 0.5) / SIN_COUNT * RAD_FULL);
        }
        for (int i = 0; i < TABLE_HALF.length; i++) {
            TABLE_HALF[i] = (float) Math.sin((i + Math.min(1, i % quarter) * 0.5) / SIN_COUNT * RAD_FULL);
        }

        TABLE_LIBGDX = new float[LIBGDX_COUNT];
        float degreesToRadians = (float) Math.PI / 180.0F;
        for (int i = 0; i < LIBGDX_COUNT; i++) {
            TABLE_LIBGDX[i] = (float) Math.sin((i + 0.5F) / LIBGDX_COUNT * RAD_FULL);
        }
        for (int i = 0; i < 360; i += 90) {
            TABLE_LIBGDX[(int) (i * (LIBGDX_COUNT / DEG_FULL)) & LIBGDX_MASK]
                = (float) Math.sin(i * degreesToRadians);
        }
    }

    private final String displayName;

    MathAlgorithm(String displayName) {
        this.displayName = displayName;
    }

    public String displayName() {
        return displayName;
    }

    /** 配置文件里使用的稳定 id。 */
    public String id() {
        return name();
    }

    public static MathAlgorithm byId(String id) {
        if (id == null) {
            return RIVENS_HALF;
        }
        String normalized = id.trim().toUpperCase(java.util.Locale.ROOT).replace(' ', '_');
        for (MathAlgorithm algorithm : values()) {
            if (algorithm.name().equals(normalized)) {
                return algorithm;
            }
        }
        // 兼容 BetterFPS 写进配置的写法
        if (normalized.startsWith("RIVENS_HALF") || normalized.equals("RIVEN_HALF")) {
            return RIVENS_HALF;
        }
        return RIVENS_HALF;
    }

    public MathAlgorithm next() {
        MathAlgorithm[] all = values();
        int index = ordinal();
        for (int i = 0; i < all.length; i++) {
            index = (index + 1) % all.length;
            // RANDOM 只用于基准对照，不进入可选项，否则画面会变成噪点
            if (all[index] != RANDOM) {
                return all[index];
            }
        }
        return RIVENS_HALF;
    }

    /**
     * 注意：这里刻意用常量比较而不是 {@code switch (this)}。
     * 对枚举做 switch 会让 javac 额外生成 {@code MathAlgorithm$1}（$SwitchMap 合成类），
     * 而该方法被 Mixin 覆写进 {@code MathHelper} 后会被极早、极频繁地调用，
     * 多一个类加载依赖没有好处；常量比较编译成同一套分支，且少一次查表。
     */
    public float sin(float rad) {
        if (this == RIVENS) {
            return TABLE_SIN[(int) (rad * RAD_TO_INDEX) & SIN_MASK];
        }
        if (this == RIVENS_HALF) {
            int index1 = (int) (rad * RAD_TO_INDEX) & SIN_MASK;
            int index2 = index1 & (SIN_MASK >> 1);
            // 上半周期取负：用最高位算符号，避免分支
            int mul = 1 - (((index1 >> (SIN_BITS - 1)) & 1) << 1);
            return TABLE_HALF[index2] * mul;
        }
        if (this == RIVENS_FULL) {
            return TABLE_FULL[(int) (rad * RAD_TO_INDEX) & SIN_MASK];
        }
        if (this == LIBGDX) {
            return TABLE_LIBGDX[(int) (rad * LIBGDX_RAD_TO_INDEX) & LIBGDX_MASK];
        }
        if (this == TAYLOR) {
            return taylorSin(rad);
        }
        if (this == RANDOM) {
            return (float) Math.random() * rad;
        }
        return (float) Math.sin(rad);
    }

    public float cos(float rad) {
        if (this == RIVENS) {
            return TABLE_COS[(int) (rad * RAD_TO_INDEX) & SIN_MASK];
        }
        if (this == LIBGDX) {
            return TABLE_LIBGDX[(int) ((rad + (float) Math.PI / 2.0F) * LIBGDX_RAD_TO_INDEX) & LIBGDX_MASK];
        }
        if (this == RANDOM) {
            return (float) Math.random() * rad;
        }
        if (this == RIVENS_HALF || this == RIVENS_FULL || this == TAYLOR) {
            return sin(rad + SIN_TO_COS);
        }
        return (float) Math.cos(rad);
    }

    private static float taylorSin(float rad) {
        // BetterFPS 原版没有做范围归约，角度稍大就会发散（游戏里角度会一直累加）。
        // 这里先折回 [-π, π]，再做 17 阶级数，误差保持在 1e-7 量级。
        double x = rad % 6.283185307179586D;
        if (x > Math.PI) {
            x -= 6.283185307179586D;
        } else if (x < -Math.PI) {
            x += 6.283185307179586D;
        }
        double x2 = x * x;
        double x3 = x2 * x;
        double x5 = x2 * x3;
        double x7 = x2 * x5;
        double x9 = x2 * x7;
        double x11 = x2 * x9;
        double x13 = x2 * x11;
        double x15 = x2 * x13;
        double x17 = x2 * x15;

        double val = x;
        val -= x3 * 0.16666666666666666;
        val += x5 * 0.008333333333333333;
        val -= x7 * 1.984126984126984E-4;
        val += x9 * 2.7557319223985893E-6;
        val -= x11 * 2.505210838544172E-8;
        val += x13 * 1.6059043836821613E-10;
        val -= x15 * 7.647163731819816E-13;
        val += x17 * 2.8114572543455206E-15;
        return (float) val;
    }
}

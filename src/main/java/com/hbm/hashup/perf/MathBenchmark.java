package com.hbm.hashup.perf;

/**
 * 各三角算法的微基准测试，对应 BetterFPS 的「测试并选择最佳算法」功能。
 *
 * <p>
 * 用固定输入避免随机数本身的开销干扰；先预热让 JIT 完成编译，再计时。
 * 结果只用于横向比较，绝对值随 CPU 差异很大。
 * </p>
 */
public final class MathBenchmark {

    private static final int WARMUP_ITERATIONS = 200_000;
    private static final int MEASURE_ITERATIONS = 2_000_000;
    private static final int INPUT_COUNT = 4096;

    private static final float[] INPUT = new float[INPUT_COUNT];

    /** 防止 JIT 把整段计算优化掉。 */
    private static volatile double sink;

    static {
        // 覆盖 -20π..20π，接近游戏里角度累加后的实际范围
        for (int i = 0; i < INPUT_COUNT; i++) {
            INPUT[i] = (i / (float) INPUT_COUNT) * 40.0F * (float) Math.PI;
        }
    }

    private MathBenchmark() {}

    public static final class Result {

        public final MathAlgorithm algorithm;
        public final double nanosPerCall;

        Result(MathAlgorithm algorithm, double nanosPerCall) {
            this.algorithm = algorithm;
            this.nanosPerCall = nanosPerCall;
        }

        public String shortText() {
            return String.format(java.util.Locale.ROOT, "%s %.2f ns", algorithm.displayName(), nanosPerCall);
        }
    }

    public static Result measure(MathAlgorithm algorithm) {
        double blackhole = 0.0D;

        for (int i = 0; i < WARMUP_ITERATIONS; i++) {
            float value = INPUT[i & (INPUT_COUNT - 1)];
            blackhole += algorithm.sin(value) + algorithm.cos(value);
        }

        long start = System.nanoTime();
        for (int i = 0; i < MEASURE_ITERATIONS; i++) {
            float value = INPUT[i & (INPUT_COUNT - 1)];
            blackhole += algorithm.sin(value) + algorithm.cos(value);
        }
        long elapsed = System.nanoTime() - start;

        sink = blackhole;
        return new Result(algorithm, elapsed / (double) (MEASURE_ITERATIONS * 2));
    }

    /** 跑全部算法，按单次调用耗时升序返回。 */
    public static Result[] runAll() {
        MathAlgorithm[] all = MathAlgorithm.values();
        Result[] results = new Result[all.length];
        for (int i = 0; i < all.length; i++) {
            results[i] = measure(all[i]);
        }
        java.util.Arrays.sort(results, new java.util.Comparator<Result>() {

            @Override
            public int compare(Result a, Result b) {
                return Double.compare(a.nanosPerCall, b.nanosPerCall);
            }
        });
        return results;
    }

    /**
     * 选出可实际使用的算法里最快的一个（排除 RANDOM，它只是对照组）。
     */
    public static Result bestUsable() {
        Result best = null;
        for (Result result : runAll()) {
            if (result.algorithm == MathAlgorithm.RANDOM) {
                continue;
            }
            if (best == null || result.nanosPerCall < best.nanosPerCall) {
                best = result;
            }
        }
        return best;
    }
}

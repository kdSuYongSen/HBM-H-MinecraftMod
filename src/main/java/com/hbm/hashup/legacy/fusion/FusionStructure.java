package com.hbm.hashup.legacy.fusion;

import com.hbm.blocks.ModBlocks;

import net.minecraft.block.Block;
import net.minecraft.world.World;

/**
 * 旧版聚变堆（{@code FusionReactor} 结构）的形状与校验。
 *
 * <p>
 * 17×5×17 的塔：中心层是控制器，外面是导体壳、钨内衬、加热器、电机和 4 个舱门。
 * 字符表直接抄自旧版 {@code com/hbm/world/FusionReactor.array}，映射用反编译的生成器逐格核对过：
 * </p>
 * <ul>
 *   <li>{@code H} = 加热器（116 格）</li>
 *   <li>{@code M} = 导体（428 格）</li>
 *   <li>{@code R} = 电机（16 格）</li>
 *   <li>{@code C} = 磁约束中心（4 格）</li>
 *   <li>{@code T} = 钨块（116 格，直接用 HBM 的 {@code block_tungsten}）</li>
 *   <li>{@code A} = 舱门（4 格）</li>
 *   <li>{@code #} = 控制器本体（1 格，即结构中心）</li>
 * </ul>
 *
 * <p>
 * 只校验非空格，原本填空气的位置留空给你布线。
 * </p>
 *
 * <p>
 * <b>结构和涂层是两套校验</b>，这一点和旧版 {@code TileEntityFusionMultiblock} 完全一致：
 * </p>
 * <ul>
 *   <li>结构 = 上面除 {@code T} 以外的 569 格（导体 428 / 加热器 116 / 电机 16 / 磁约束中心 4 / 舱门 4 / 控制器 1）；</li>
 *   <li>涂层 = 116 格钨块，全部就位时每 tick 额外 +100,000 HE（发电量翻倍）。</li>
 * </ul>
 * <p>
 * 也就是说钨块不是「结构必须品」——拆掉几块只会失去翻倍，反应堆照样能跑（旧版行为）。
 * </p>
 */
public final class FusionStructure {

    /** 控制器在模板里的位置：第 2 层、x=8、z=8。 */
    public static final int CORE_LAYER = 2;
    public static final int CORE_X = 8;
    public static final int CORE_Z = 8;

    /** 5 层，每层 17 行、每行 17 字符；行索引对应相对 x，字符索引对应相对 z。 */
    private static final String[][] LAYERS = new String[][] {             {
                "       HHH       ",
                "       HHH       ",
                "                 ",
                "     MMMMMMM     ",
                "    MMMMMMMMM    ",
                "   MMMMMMMMMMM   ",
                "   MMM     MMM   ",
                "HH MMM RRR MMM HH",
                "HH MMM RCR MMM HH",
                "HH MMM RRR MMM HH",
                "   MMM     MMM   ",
                "   MMMMMMMMMMM   ",
                "    MMMMMMMMM    ",
                "     MMMMMMM     ",
                "                 ",
                "       HHH       ",
                "       HHH       "
            },
            {
                "       HHH       ",
                "       HHH       ",
                "     MMMMMMM     ",
                "    MMMMMMMMM    ",
                "   MMTTTTTTTMM   ",
                "  MMTTMMMMMTTMM  ",
                "  MMTMMMMMMMTMM  ",
                "HHMMTMM   MMTMMHH",
                "HHMMTMM C MMTMMHH",
                "HHMMTMM   MMTMMHH",
                "  MMTMMMMMMMTMM  ",
                "  MMTTMMMMMTTMM  ",
                "   MMTTTTTTTMM   ",
                "    MMMMMMMMM    ",
                "     MMMMMMM     ",
                "       HHH       ",
                "       HHH       "
            },
            {
                "       HAH       ",
                "       HHH       ",
                "     MMMMMMM     ",
                "    MTTTTTTTM    ",
                "   MT       TM   ",
                "  MT  TTTTT  TM  ",
                "  MT TMMMMMT TM  ",
                "HHMT TM   MT TMHH",
                "AHMT TM # MT TMHA",
                "HHMT TM   MT TMHH",
                "  MT TMMMMMT TM  ",
                "  MT  TTTTT  TM  ",
                "   MT       TM   ",
                "    MTTTTTTTM    ",
                "     MMMMMMM     ",
                "       HHH       ",
                "       HAH       "
            },
            {
                "       HHH       ",
                "       HHH       ",
                "     MMMMMMM     ",
                "    MMMMMMMMM    ",
                "   MMTTTTTTTMM   ",
                "  MMTTMMMMMTTMM  ",
                "  MMTMMMMMMMTMM  ",
                "HHMMTMM   MMTMMHH",
                "HHMMTMM C MMTMMHH",
                "HHMMTMM   MMTMMHH",
                "  MMTMMMMMMMTMM  ",
                "  MMTTMMMMMTTMM  ",
                "   MMTTTTTTTMM   ",
                "    MMMMMMMMM    ",
                "     MMMMMMM     ",
                "       HHH       ",
                "       HHH       "
            },
            {
                "       HHH       ",
                "       HHH       ",
                "                 ",
                "     MMMMMMM     ",
                "    MMMMMMMMM    ",
                "   MMMMMMMMMMM   ",
                "   MMM     MMM   ",
                "HH MMM RRR MMM HH",
                "HH MMM RCR MMM HH",
                "HH MMM RRR MMM HH",
                "   MMM     MMM   ",
                "   MMMMMMMMMMM   ",
                "    MMMMMMMMM    ",
                "     MMMMMMM     ",
                "                 ",
                "       HHH       ",
                "       HHH       "
            } };

    private FusionStructure() {}

    /** 等离子环：中心层半径 4 的一圈（对应旧版 fillPlasma 里的 32 个坐标）。 */
    public static int[][] plasmaRing() {
        int[][] ring = new int[32][];
        int i = 0;
        for (int d = -3; d <= 3; d++) {
            ring[i++] = new int[] { 4, d };
            ring[i++] = new int[] { -4, d };
            ring[i++] = new int[] { d, 4 };
            ring[i++] = new int[] { d, -4 };
        }
        ring[i++] = new int[] { 3, 3 };
        ring[i++] = new int[] { 3, -3 };
        ring[i++] = new int[] { -3, 3 };
        ring[i++] = new int[] { -3, -3 };
        return ring;
    }

    /** 读模板某一格的字符（自检/结构生成用）。 */
    public static char characterAt(int layer, int dx, int dz) {
        return LAYERS[layer][dx].charAt(dz);
    }

    /** 字符对应的方块；{@code ' '} 返回 {@code null} 表示空气，不校验。 */
    public static Block blockFor(char c) {
        switch (c) {
            case 'H':
                return FusionContent.heater;
            case 'M':
                return FusionContent.conductor;
            case 'R':
                return FusionContent.motor;
            case 'C':
                return FusionContent.center;
            case 'T':
                return ModBlocks.block_tungsten;
            case 'A':
                return FusionContent.hatch;
            case '#':
                return FusionContent.core;
            default:
                return null;
        }
    }

    /** 结构诊断：返回第一个不匹配的位置描述（忽略钨块），全部匹配返回 {@code null}。 */
    public static String describeMismatch(World world, int coreX, int coreY, int coreZ) {
        return describe(world, coreX, coreY, coreZ, false);
    }

    /** 涂层诊断：只看钨块。 */
    public static String describeCoatingMismatch(World world, int coreX, int coreY, int coreZ) {
        return describe(world, coreX, coreY, coreZ, true);
    }

    private static String describe(World world, int coreX, int coreY, int coreZ, boolean coating) {
        for (int layer = 0; layer < LAYERS.length; layer++) {
            for (int dx = 0; dx < 17; dx++) {
                for (int dz = 0; dz < 17; dz++) {
                    char c = LAYERS[layer][dx].charAt(dz);
                    if (c == ' ') {
                        continue;
                    }
                    if (coating != (c == 'T')) {
                        continue;
                    }
                    Block expected = blockFor(c);
                    if (expected == null) {
                        continue;
                    }
                    int wx = coreX + dx - CORE_X;
                    int wy = coreY + layer - CORE_LAYER;
                    int wz = coreZ + dz - CORE_Z;
                    Block got = world.getBlock(wx, wy, wz);
                    if (got != expected) {
                        return "layer=" + layer + " dx=" + dx + " dz=" + dz + " char=" + c + " expected="
                            + Block.blockRegistry.getNameForObject(expected) + " got="
                            + Block.blockRegistry.getNameForObject(got) + " @ " + wx + "," + wy + "," + wz;
                    }
                }
            }
        }
        return null;
    }

    /**
     * 结构校验（569 格，不含钨块）；遇错立刻返回。
     *
     * <p>
     * 与旧版 {@code isStructureValid} 的坐标集合逐格比对过，完全一致。
     * 最坏情况要查 569 格，调用方应限流（TE 里每 10 tick 一次）。
     * </p>
     */
    public static boolean validate(World world, int coreX, int coreY, int coreZ) {
        return check(world, coreX, coreY, coreZ, false);
    }

    /**
     * 涂层校验（116 格钨块）：全部就位时发电量翻倍。
     *
     * <p>与旧版 {@code isCoatingValid} 的坐标集合逐格比对过，完全一致。</p>
     */
    public static boolean isCoatingValid(World world, int coreX, int coreY, int coreZ) {
        return check(world, coreX, coreY, coreZ, true);
    }

    private static boolean check(World world, int coreX, int coreY, int coreZ, boolean coating) {
        for (int layer = 0; layer < LAYERS.length; layer++) {
            int dy = layer - CORE_LAYER;
            String[] rows = LAYERS[layer];
            for (int dx = 0; dx < 17; dx++) {
                String row = rows[dx];
                for (int dz = 0; dz < 17; dz++) {
                    char c = row.charAt(dz);
                    if (c == ' ') {
                        continue;
                    }
                    // coating=true 只查钨块，false 跳过钨块
                    if (coating != (c == 'T')) {
                        continue;
                    }
                    Block expected = blockFor(c);
                    if (expected == null) {
                        continue;
                    }
                    int wx = coreX + dx - CORE_X;
                    int wy = coreY + dy;
                    int wz = coreZ + dz - CORE_Z;
                    if (!world.blockExists(wx, wy, wz)) {
                        return false;
                    }
                    if (world.getBlock(wx, wy, wz) != expected) {
                        return false;
                    }
                }
            }
        }
        return true;
    }
}

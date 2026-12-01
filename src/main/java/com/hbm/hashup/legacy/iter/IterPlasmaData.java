package com.hbm.hashup.legacy.iter;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.items.ModItems;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

/**
 * 旧版 ITER 聚变反应堆的等离子数据表。
 *
 * <p>
 * 这些数值（蒸汽产率 / 增殖通量 / 副产物与产出间隔）原本躺在 X5863 的
 * {@code FusionRecipes} 里，X5523 换掉整台反应堆时一起删了——现在的 {@code FusionRecipes}
 * 是 JSON 驱动的等离子锻造配方，跟 ITER 没关系。所以按 MC百科 350111 的资料重建一张静态表。
 * </p>
 *
 * <p>
 * <b>注意单位</b>：旧版每个 tick 跑 20 次「烧 1 mB 等离子」的循环，所以表里存的是
 * <b>每 1 mB 等离子</b>的产率，实际每 tick 的产量还要 ×20。括号里是对应到的每 tick 值。
 * </p>
 *
 * <table border="1">
 * <tr><th>等离子</th><th>蒸汽（每 mB → 每 tick）</th><th>中子通量</th><th>副产物</th><th>间隔 tick</th></tr>
 * <tr><td>氘氚 DT</td><td>30 → 600 mB/t</td><td>1000</td><td>电离粒子</td><td>900</td></tr>
 * <tr><td>氢氘 HD</td><td>20 → 400 mB/t</td><td>1000</td><td>电离粒子</td><td>1200</td></tr>
 * <tr><td>氢氚 HT</td><td>25 → 500 mB/t</td><td>1000</td><td>电离粒子</td><td>900</td></tr>
 * <tr><td>氘氦3 DH3</td><td>50 → 1000 mB/t</td><td>2000</td><td>电离粒子</td><td>600</td></tr>
 * <tr><td>氦氧 XM</td><td>60 → 1200 mB/t</td><td>3000</td><td>叶绿粉</td><td>1200</td></tr>
 * <tr><td>野火 BF</td><td>160 → 3200 mB/t</td><td>4000</td><td>热核灰烬</td><td>150</td></tr>
 * </table>
 *
 * <p>
 * 「热核灰烬」在 X5863 里已经没有了（随反应堆删除），这里退而用 {@code powder_ash}（灰烬）代替，
 * 若以后补回原物品只需改这一行。
 * </p>
 */
public final class IterPlasmaData {

    /** 单种等离子的一行数据。 */
    public static final class Entry {

        /** 合成这种等离子需要的两种气体（等离子加热器）。 */
        public final FluidType gasA;
        public final FluidType gasB;
        public final int steamPerTick;
        public final int flux;
        public final Item byproduct;
        public final int byproductDelay;

        Entry(FluidType gasA, FluidType gasB, int steamPerTick, int flux, Item byproduct, int byproductDelay) {
            this.gasA = gasA;
            this.gasB = gasB;
            this.steamPerTick = steamPerTick;
            this.flux = flux;
            this.byproduct = byproduct;
            this.byproductDelay = byproductDelay;
        }

        public ItemStack newByproduct() {
            return this.byproduct == null ? null : new ItemStack(this.byproduct);
        }
    }

    private static final Map<FluidType, Entry> TABLE = new LinkedHashMap<FluidType, Entry>();

    static {
        // 每 mB 等离子的蒸汽产率（旧版每 tick 循环 20 次，所以实际是 ×20）
        put(Fluids.PLASMA_DT, Fluids.DEUTERIUM, Fluids.TRITIUM, 30, 1000, ModItems.particle_digamma, 900);
        put(Fluids.PLASMA_HD, Fluids.DEUTERIUM, Fluids.HYDROGEN, 20, 1000, ModItems.particle_digamma, 1200);
        put(Fluids.PLASMA_HT, Fluids.HYDROGEN, Fluids.TRITIUM, 25, 1000, ModItems.particle_digamma, 900);
        put(Fluids.PLASMA_DH3, Fluids.DEUTERIUM, Fluids.HELIUM3, 50, 2000, ModItems.particle_digamma, 600);
        put(Fluids.PLASMA_XM, Fluids.HELIUM4, Fluids.OXYGEN, 60, 3000, ModItems.powder_chlorophyte, 1200);
        put(Fluids.PLASMA_BF, Fluids.BALEFIRE, Fluids.AMAT, 160, 4000, ModItems.powder_ash, 150);
    }

    private static void put(FluidType plasma, FluidType gasA, FluidType gasB, int steam, int flux, Item byproduct,
        int delay) {
        if (plasma != null) {
            TABLE.put(plasma, new Entry(gasA, gasB, steam, flux, byproduct, delay));
        }
    }

    /** 表里的全部条目（NEI 配方页用）。 */
    public static List<Entry> all() {
        return new ArrayList<Entry>(TABLE.values());
    }

    private IterPlasmaData() {}

    /** 按两种气体反查等离子；对不上返回 {@code null}。 */
    public static FluidType plasmaFor(FluidType a, FluidType b) {
        for (Map.Entry<FluidType, Entry> e : TABLE.entrySet()) {
            Entry entry = e.getValue();
            if ((entry.gasA == a && entry.gasB == b) || (entry.gasA == b && entry.gasB == a)) {
                return e.getKey();
            }
        }
        return null;
    }

    /** 表里没有的等离子一律当"不能烧"，返回 {@code null}。 */
    public static Entry get(FluidType type) {
        return type == null ? null : TABLE.get(type);
    }

    public static int steamPerTick(FluidType type) {
        Entry entry = get(type);
        return entry == null ? 0 : entry.steamPerTick;
    }

    public static int flux(FluidType type) {
        Entry entry = get(type);
        return entry == null ? 0 : entry.flux;
    }

    public static int byproductDelay(FluidType type) {
        Entry entry = get(type);
        return entry == null ? 0 : entry.byproductDelay;
    }

    public static ItemStack byproduct(FluidType type) {
        Entry entry = get(type);
        return entry == null ? null : entry.newByproduct();
    }
}

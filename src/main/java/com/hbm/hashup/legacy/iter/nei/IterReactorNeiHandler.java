package com.hbm.hashup.legacy.iter.nei;

import java.util.ArrayList;
import java.util.List;

import com.hbm.handler.nei.NEIUniversalHandler;
import com.hbm.hashup.legacy.iter.IterContent;
import com.hbm.hashup.legacy.iter.IterPlasmaData;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.items.machine.ItemFluidIcon;
import com.hbm.util.Tuple;

import net.minecraft.item.ItemStack;
import net.minecraft.util.StatCollector;

/**
 * ITER 反应堆的 NEI 配方页：等离子 → 超浓密蒸汽（+ 副产物）。
 *
 * <p>
 * 按「1000 mB 等离子」为单位展示：产出 {@code steamPerTick × 1000} mB 蒸汽、
 * 消耗 10 倍的水，副产物按间隔产出一次。中子通量（增殖用）放在页面标题里不好排版，
 * 数值见文档和 {@link IterPlasmaData}。
 * </p>
 */
public class IterReactorNeiHandler extends NEIUniversalHandler {

    public IterReactorNeiHandler() {
        super(
            StatCollector.translateToLocal("tile.hbmhashup.iter.name"),
            new ItemStack[] { new ItemStack(IterContent.machine) },
            buildRecipes());
    }

    @Override
    public String getKey() {
        return "hbmhashup.iterReactor";
    }

    private static List<Tuple.Pair<Object, Object>> buildRecipes() {
        List<Tuple.Pair<Object, Object>> recipes = new ArrayList<Tuple.Pair<Object, Object>>();

        for (IterPlasmaData.Entry entry : IterPlasmaData.all()) {
            FluidType plasma = IterPlasmaData.plasmaFor(entry.gasA, entry.gasB);
            if (plasma == null) {
                continue;
            }

            List<Object> outputs = new ArrayList<Object>();
            outputs.add(ItemFluidIcon.make(Fluids.ULTRAHOTSTEAM, entry.steamPerTick * 1000));
            ItemStack byproduct = entry.newByproduct();
            if (byproduct != null) {
                outputs.add(byproduct);
            }

            recipes.add(
                new Tuple.Pair<Object, Object>(
                    ItemFluidIcon.make(plasma, 1000),
                    outputs.toArray(new Object[0])));
        }

        return recipes;
    }
}

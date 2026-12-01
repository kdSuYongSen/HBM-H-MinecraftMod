package com.hbm.hashup.legacy.iter.nei;

import java.util.ArrayList;
import java.util.List;

import com.hbm.handler.nei.NEIUniversalHandler;
import com.hbm.hashup.legacy.iter.IterContent;
import com.hbm.hashup.legacy.iter.IterPlasmaData;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.items.machine.ItemFluidIcon;
import com.hbm.util.Tuple;

import net.minecraft.item.ItemStack;
import net.minecraft.util.StatCollector;

/**
 * 等离子加热器的 NEI 配方页：两种气体 → 对应等离子。
 *
 * <p>
 * 数据直接来自 {@link IterPlasmaData}（和加热器、反应堆共用同一张表），
 * 所以以后改配对只改一处。催化剂放的是控制器方块，按 R 就能看到全部 6 条。
 * </p>
 */
public class IterPlasmaNeiHandler extends NEIUniversalHandler {

    public IterPlasmaNeiHandler() {
        super(
            StatCollector.translateToLocal("tile.hbmhashup.iter_plasma_heater.name"),
            new ItemStack[] { new ItemStack(IterContent.plasmaHeater) },
            buildRecipes());
    }

    @Override
    public String getKey() {
        return "hbmhashup.iterPlasma";
    }

    private static List<Tuple.Pair<Object, Object>> buildRecipes() {
        List<Tuple.Pair<Object, Object>> recipes = new ArrayList<Tuple.Pair<Object, Object>>();

        for (IterPlasmaData.Entry entry : IterPlasmaData.all()) {
            FluidType plasma = IterPlasmaData.plasmaFor(entry.gasA, entry.gasB);
            if (plasma == null) {
                continue;
            }
            Object[] inputs = new Object[] {
                ItemFluidIcon.make(entry.gasA, 1000),
                ItemFluidIcon.make(entry.gasB, 1000)
            };
            Object[] outputs = new Object[] { ItemFluidIcon.make(plasma, 2000) };
            recipes.add(new Tuple.Pair<Object, Object>(inputs, outputs));
        }

        return recipes;
    }
}

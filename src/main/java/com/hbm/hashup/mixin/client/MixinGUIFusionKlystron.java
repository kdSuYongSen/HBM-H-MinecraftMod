package com.hbm.hashup.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import com.hbm.hashup.fusion.FusionKlystronTuning;
import com.hbm.inventory.gui.GUIFusionKlystron;
import com.hbm.tileentity.machine.fusion.TileEntityFusionKlystron;

/**
 * 调速管 GUI 的 "(max)" 标记修正。
 *
 * <p>
 * 原版写的是 {@code outputTarget == 1000000 → 追加 " (max)"}。上限放大到 400 万之后，
 * 100 万只是普通档位，却仍会被标成「已满」，很容易误判成没生效。
 * 这里把那次比较的目标值换成「当前真实上限」。
 * </p>
 */
@Mixin(value = GUIFusionKlystron.class)
public abstract class MixinGUIFusionKlystron {

    @Redirect(
        method = "drawGuiContainerForegroundLayer",
        at = @At(
            value = "FIELD",
            target = "Lcom/hbm/tileentity/machine/fusion/TileEntityFusionKlystron;outputTarget:J",
            ordinal = 1),
        require = 0)
    private long hashup$maxMarker(TileEntityFusionKlystron klystron) {
        // 比较的常量仍是原版的 1000000，所以只有真的顶到上限时才回传 1000000
        return klystron.outputTarget >= FusionKlystronTuning.maxOutput() ? 1_000_000L : -1L;
    }
}

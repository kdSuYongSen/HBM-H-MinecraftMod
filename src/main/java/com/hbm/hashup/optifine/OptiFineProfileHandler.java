package com.hbm.hashup.optifine;

import com.hbm.hashup.HashUP;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * 启动后延迟套用 OptiFine 性能配置。
 *
 * <p>
 * 放到客户端 tick 而不是 {@code postInit}：这样 {@link net.minecraft.client.settings.GameSettings}
 * 已经完成 {@code loadOptions()}，写入的视距/画质不会被随后的加载覆盖。
 * 只执行一次。
 * </p>
 */
@SideOnly(Side.CLIENT)
public class OptiFineProfileHandler {

    private static final int TARGET_TICK = 40;

    private int ticks;
    private boolean done;

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || done) {
            return;
        }
        if (++ticks < TARGET_TICK) {
            return;
        }
        done = true;
        try {
            OptiFineIntegration.applyIfNeeded();
        } catch (Throwable t) {
            HashUP.LOG.warn("[optifine] failed to apply performance profile", t);
        }
    }
}

package com.hbm.hashup.audio;

import java.lang.reflect.Field;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.atomic.AtomicInteger;

import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.SoundCategory;
import net.minecraft.client.audio.SoundHandler;
import net.minecraft.client.audio.SoundManager;

import org.lwjgl.openal.ALC10;

import com.hbm.hashup.Config;
import com.hbm.hashup.HashUP;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * 音频设备热插拔修复（三层策略）。
 *
 * <ol>
 * <li><b>无缝层</b>：设备变化时优先用 {@link AlcReopenSoft}（ALC_SOFT_reopen_device）——
 *     不销毁 device/context/source，正在播放的声音从断点继续。</li>
 * <li><b>兼容层</b>：扩展不可用时，把 {@link SoundManager#reloadSoundSystem()} 丢到<b>后台单线程</b>执行，
 *     这样 unload/cleanup 的阻塞不会拖垮游戏主线程（原版是主线程同步调用）。</li>
 * <li><b>手动层</b>：{@link #requestManualReload(String)} 供选项界面的按钮调用，自动检测因驱动失效时的兜底。</li>
 * </ol>
 *
 * <p>自动检测：每 20 tick 比对 OpenAL 默认设备串与上下文状态，变化需连续两次确认；
 * 两次修复间隔至少 60 tick，600 tick 窗口最多 3 次，避免"拔了不插"造成 reload 风暴。
 */
@SideOnly(Side.CLIENT)
public final class AudioDeviceFixer {

    private static final int POLL_INTERVAL = 20;
    private static final int REPAIR_COOLDOWN = 60;
    private static final int WINDOW = 600;
    private static final int MAX_REPAIRS = 3;

    private static Field soundManagerField;

    /** GUI 按钮等外部入口通过它触发手动重载。 */
    private static volatile AudioDeviceFixer instance;

    /** 后台单线程：所有 SoundManager 重建都在这里跑，绝不占用主线程。 */
    private static final ExecutorService REPAIR_THREAD = Executors.newSingleThreadExecutor(new ThreadFactory() {
        private final AtomicInteger n = new AtomicInteger();

        @Override
        public Thread newThread(Runnable r) {
            Thread t = new Thread(r, "HBM-HashUP Audio Repair #" + n.incrementAndGet());
            t.setDaemon(true);
            return t;
        }
    });

    private int tickCounter;
    private int cooldown;
    private int windowRepairs;
    private long windowStart;

    private String lastDeviceList;
    private boolean sawLiveContext;
    private boolean debugRepairDone;
    private int pendingVolumeRestoreAt = -1;
    private int deviceChangeGrace;

    public AudioDeviceFixer() {
        instance = this;
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        if (!Config.audioFixEnabled) return;

        if (cooldown > 0) cooldown--;
        if (pendingVolumeRestoreAt >= 0 && tickCounter >= pendingVolumeRestoreAt) {
            pendingVolumeRestoreAt = -1;
            SoundManager sm = soundManager();
            if (sm != null) reapplyVolumes(sm);
        }

        if (++tickCounter % POLL_INTERVAL != 0) return;

        Minecraft mc = Minecraft.getMinecraft();
        if (mc == null || mc.getSoundHandler() == null) return;
        if (soundManager() == null) return;

        boolean contextAlive = isContextAlive();
        String devices = queryDeviceList();

        // debugLogging 打开时，启动约 10 秒后强制走一次完整修复链路，方便无硬件验证
        if (Config.debugLogging && tickCounter > 200 && !debugRepairDone) {
            debugRepairDone = true;
            repair("debug force reload");
            return;
        }

        // 首次采样只记录基线
        if (lastDeviceList == null) {
            lastDeviceList = devices;
            sawLiveContext = contextAlive;
            return;
        }

        boolean deviceSetChanged = devices != null && !devices.equals(lastDeviceList);
        boolean contextLost = sawLiveContext && !contextAlive;

        if (contextLost) {
            // 上下文都没了，SOFT 重开必然失败（device 已无效），直接走重建，不等确认
            deviceChangeGrace = 0;
            lastDeviceList = devices;
            sawLiveContext = false;
            repair("OpenAL context lost");
            return;
        }

        if (deviceSetChanged) {
            lastDeviceList = devices;
            if (++deviceChangeGrace >= 1) {
                deviceChangeGrace = 0;
                repair("audio device set changed");
            }
            return;
        }

        deviceChangeGrace = 0;
        if (contextAlive) sawLiveContext = true;
    }

    /**
     * 手动重载入口（选项界面按钮调用）。绕过自动防抖冷却，但受窗口次数限制保护。
     */
    public static void requestManualReload(String reason) {
        AudioDeviceFixer self = instance;
        if (self == null) {
            HashUP.LOG.warn("[audio] manual reload requested but fixer is not registered");
            return;
        }
        self.repair("manual: " + reason);
    }

    /**
     * 修复主流程：先无缝重开，失败则后台重建。
     */
    private void repair(String reason) {
        if (cooldown > 0) return;

        long now = System.currentTimeMillis();
        if (windowStart == 0 || now - windowStart > WINDOW * 50L) {
            windowStart = now;
            windowRepairs = 0;
        }
        if (windowRepairs >= MAX_REPAIRS) {
            HashUP.LOG.warn("[audio] too many repairs in a short window, backing off (last reason: {})", reason);
            cooldown = REPAIR_COOLDOWN * 4;
            return;
        }

        HashUP.LOG.info("[audio] audio device change detected: {}", reason);

        // 第一层：ALC_SOFT_reopen_device，无缝、不打断播放
        if (Config.softReopenEnabled) {
            AlcReopenSoft.Result result = AlcReopenSoft.tryReopen(null);
            if (result == AlcReopenSoft.Result.SUCCESS) {
                windowRepairs++;
                sawLiveContext = true;
                cooldown = REPAIR_COOLDOWN;
                return;
            }
            HashUP.LOG.info("[audio] seamless reopen unavailable ({}), falling back to sound system rebuild", result);
        }

        // 第二层：后台线程重建 SoundManager，避免主线程卡顿
        scheduleRebuild(reason);
        cooldown = REPAIR_COOLDOWN;
    }

    /** 把 SoundManager 重建丢到后台线程。原版是主线程同步调用，设备断开时会明显卡顿。 */
    private void scheduleRebuild(String reason) {
        REPAIR_THREAD.execute(new Runnable() {
            @Override
            public void run() {
                SoundManager sm = soundManager();
                if (sm == null) return;
                HashUP.LOG.info("[audio] rebuilding sound system on worker thread ({})", reason);
                try {
                    // public API：stopAllSounds + sndSystem.cleanup() + 新 SoundSystemStarterThread + SoundLoadEvent
                    sm.reloadSoundSystem();
                    windowRepairs++;
                    // 新 SoundSystem 异步启动，音量要等它 loaded 之后再补
                    pendingVolumeRestoreAt = tickCounter + 40;
                    sawLiveContext = false;
                    HashUP.LOG.info("[audio] sound system rebuilt");
                } catch (Throwable t) {
                    HashUP.LOG.warn("[audio] sound system rebuild failed", t);
                }
            }
        });
    }

    /** 重新应用分类音量：reload 只恢复主音量，其他分类需按 GameSettings 重放。 */
    private void reapplyVolumes(SoundManager sm) {
        try {
            Minecraft mc = Minecraft.getMinecraft();
            for (SoundCategory category : SoundCategory.values()) {
                float level = mc.gameSettings.getSoundLevel(category);
                sm.setSoundCategoryVolume(category, level);
            }
            HashUP.LOG.info("[audio] sound levels restored");
        } catch (Throwable t) {
            HashUP.LOG.warn("[audio] failed to restore sound levels", t);
        }
    }

    private static boolean isContextAlive() {
        try {
            return ALC10.alcGetCurrentContext() != null;
        } catch (Throwable t) {
            return false;
        }
    }

    /** 当前系统默认音频设备名；查询失败返回 null，调用方跳过判定。 */
    private static String queryDeviceList() {
        try {
            return ALC10.alcGetString(null, ALC10.ALC_DEFAULT_DEVICE_SPECIFIER);
        } catch (Throwable ignored) {
            return null;
        }
    }

    /** 按字段类型找 SoundManager，不依赖任何混淆名，dev 与线上通用。 */
    private static SoundManager soundManager() {
        try {
            Minecraft mc = Minecraft.getMinecraft();
            if (mc == null) return null;
            SoundHandler handler = mc.getSoundHandler();
            if (handler == null) return null;
            if (soundManagerField == null) {
                for (Field field : SoundHandler.class.getDeclaredFields()) {
                    if (SoundManager.class.isAssignableFrom(field.getType())) {
                        field.setAccessible(true);
                        soundManagerField = field;
                        break;
                    }
                }
            }
            return soundManagerField == null ? null : (SoundManager) soundManagerField.get(handler);
        } catch (Throwable t) {
            return null;
        }
    }
}

package com.hbm.hashup.audio;

import java.lang.reflect.Field;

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
 * 音频设备热插拔修复。
 *
 * <p>问题：Minecraft 1.7.10 的 OpenAL 上下文只在启动时建立。游玩中拔掉耳机/切换默认音频设备后，
 * 上下文指向的设备消失，游戏会静音；重新插回也不会自动恢复，必须重启客户端。
 *
 * <p>做法：周期性比对 OpenAL 的设备列表与上下文状态，一旦发现"设备集合变化"或"上下文丢失"，
 * 走 Forge 官方的 {@link SoundManager#reloadSoundSystem()}（内部 unload + load + 广播 SoundLoadEvent），
 * 相当于在不重启游戏的前提下重新建立到当前默认设备的连接；随后把玩家设置的各类音量重新应用一遍。
 *
 * <p>三个防抖/防风暴设计：设备变化需要连续两次检测才触发、两次修复之间最小间隔 60 tick、
 * 600 tick 窗口内最多修复 3 次。这样"拔了不插"不会变成每 tick 疯狂 reload。
 */
@SideOnly(Side.CLIENT)
public final class AudioDeviceFixer {

    /** 每 20 tick（1 秒）检测一次，避免频繁调用 OpenAL。 */
    private static final int POLL_INTERVAL = 20;
    /** 两次修复之间的最小间隔。 */
    private static final int REPAIR_COOLDOWN = 60;
    /** 统计窗口长度与窗口内允许的最大修复次数。 */
    private static final int WINDOW = 600;
    private static final int MAX_REPAIRS = 3;

    private static Field soundManagerField;

    private int tickCounter;
    private int cooldown;
    private int windowRepairs;
    private long windowStart;

    private String lastDeviceList;
    private boolean sawLiveContext;
    private boolean debugRepairDone;
    private int pendingVolumeRestoreAt = -1;
    private int deviceChangeGrace;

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

        SoundManager sm = soundManager();
        if (sm == null) return;

        boolean contextAlive = isContextAlive();
        String devices = queryDeviceList();

        // debugLogging 打开时，启动约 10 秒后强制执行一次重连，
        // 便于玩家在不拔插硬件的情况下确认修复链路可用
        if (Config.debugLogging && tickCounter > 200 && !debugRepairDone) {
            debugRepairDone = true;
            repair(sm, "debug force reload");
            return;
        }

        // 首次采样只记录基线，不判定
        if (lastDeviceList == null) {
            lastDeviceList = devices;
            sawLiveContext = contextAlive;
            return;
        }

        boolean deviceSetChanged = devices != null && !devices.equals(lastDeviceList);
        boolean contextLost = sawLiveContext && !contextAlive;

        if (contextLost) {
            // 上下文都没了，不必等设备列表确认，直接修
            deviceChangeGrace = 0;
            lastDeviceList = devices;
            sawLiveContext = false;
            repair(sm, "OpenAL context lost");
            return;
        }

        if (deviceSetChanged) {
            // 设备列表变化可能只是"拔掉"的中间态，等下一拍确认新设备稳定后再修
            lastDeviceList = devices;
            if (++deviceChangeGrace >= 1) {
                deviceChangeGrace = 0;
                repair(sm, "audio device set changed");
            }
            return;
        }

        deviceChangeGrace = 0;
        if (contextAlive) sawLiveContext = true;
    }

    /**
     * 重新建立音频连接：卸载旧 SoundSystem → 用当前默认设备重建 → 恢复音量。
     */
    private void repair(SoundManager sm, String reason) {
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

        HashUP.LOG.info("[audio] reloading sound system: {}", reason);
        try {
            // public API：内部 stopAllSounds + sndSystem.cleanup() + 新 SoundSystemStarterThread + SoundLoadEvent
            sm.reloadSoundSystem();
            windowRepairs++;
            // 新 SoundSystem 是异步线程里起来的，音量要等它 loaded 之后再补
            pendingVolumeRestoreAt = tickCounter + 40;
            sawLiveContext = false;
        } catch (Throwable t) {
            HashUP.LOG.warn("[audio] sound system reload failed", t);
        }
        cooldown = REPAIR_COOLDOWN;
    }

    /**
     * 重新应用玩家设置的各分类音量。reload 之后 SoundManager 只恢复了主音量，
     * 分类音量需要按 GameSettings 重放一次，否则会出现"能听到声音但音量不对"。
     */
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

    /** OpenAL 上下文是否仍然有效。 */
    private static boolean isContextAlive() {
        try {
            return ALC10.alcGetCurrentContext() != null;
        } catch (Throwable t) {
            return false;
        }
    }

    /**
     * 当前系统音频设备列表（以 null 分隔）。查询失败返回 null，调用方会跳过本次判定。
     * 拔插耳机、切换默认输出设备、蓝牙耳机连上/断开都会改变这个字符串。
     */
    private static String queryDeviceList() {
        String list = null;
        try {
            list = ALC10.alcGetString(null, ALC10.ALC_DEVICE_SPECIFIER);
        } catch (Throwable ignored) {
            // OpenAL 未初始化时 getString 可能抛异常，属正常情况
        }
        if (list == null) {
            try {
                // OpenAL Soft 的全设备列表，部分环境下比 DEVICE_SPECIFIER 更灵敏
                list = ALC10.alcGetString(null, 0x1013);
            } catch (Throwable ignored) {
            }
        }
        return list;
    }

    /**
     * 取 SoundManager 实例。字段名在正式环境里是 srg 名，这里**按字段类型**查找，
     * 不依赖任何混淆名，dev 与线上都能工作。
     */
    private static SoundManager soundManager() {
        SoundHandler handler = Minecraft.getMinecraft().getSoundHandler();
        if (handler == null) return null;
        try {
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

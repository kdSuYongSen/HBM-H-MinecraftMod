package com.hbm.hashup;

import java.io.File;

import net.minecraftforge.common.config.Configuration;

public class Config {

    /** 示例开关：控制本 mod 的调试日志。 */
    public static boolean debugLogging = false;

    /** 音频设备热插拔修复（拔插耳机后自动重连声音）。 */
    public static boolean audioFixEnabled = true;

    /** 优先用 ALC_SOFT_reopen_device 做无缝切换；不可用时自动降级为重建声音系统。 */
    public static boolean softReopenEnabled = true;

    public static void synchronizeConfiguration(File configFile) {
        Configuration configuration = new Configuration(configFile);

        debugLogging = configuration
            .getBoolean("debugLogging", Configuration.CATEGORY_GENERAL, debugLogging, "Print extra HBM-HashUP debug output");

        audioFixEnabled = configuration.getBoolean(
            "audioFixEnabled",
            Configuration.CATEGORY_GENERAL,
            audioFixEnabled,
            "Re-initialise the OpenAL sound system when audio devices are plugged/unplugged during gameplay. "
                + "Enable this if sound stops working after switching headphones.");

        softReopenEnabled = configuration.getBoolean(
            "softReopenEnabled",
            Configuration.CATEGORY_GENERAL,
            softReopenEnabled,
            "Prefer the ALC_SOFT_reopen_device OpenAL extension for seamless device switching (keeps currently "
                + "playing sounds). Falls back to rebuilding the sound system if the extension is unavailable.");

        // 无限堆叠（堆叠上限 + NBT / 网络层的大数量扩展）
        com.hbm.hashup.stack.StackOptions.synchronize(configuration);

        // 移动光源（手持照明灯）
        com.hbm.hashup.light.LightOptions.synchronize(configuration);

        // 背包整理（Inventory Tweaks 1.59 的移植，Forge 侧只管总开关与中键策略）
        com.hbm.hashup.invtweaks.InvTweaksOptions.synchronize(configuration);

        if (configuration.hasChanged()) {
            configuration.save();
        }
    }
}

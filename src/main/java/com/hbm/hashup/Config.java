package com.hbm.hashup;

import java.io.File;

import net.minecraftforge.common.config.Configuration;

public class Config {

    /** 示例开关：控制本 mod 的调试日志。 */
    public static boolean debugLogging = false;

    /** 音频设备热插拔修复（拔插耳机后自动重连声音）。 */
    public static boolean audioFixEnabled = true;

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

        if (configuration.hasChanged()) {
            configuration.save();
        }
    }
}

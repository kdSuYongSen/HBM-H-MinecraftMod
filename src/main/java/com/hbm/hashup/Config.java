package com.hbm.hashup;

import java.io.File;

import net.minecraftforge.common.config.Configuration;

public class Config {

    /** 示例开关：控制本 mod 的调试日志。 */
    public static boolean debugLogging = false;

    public static void synchronizeConfiguration(File configFile) {
        Configuration configuration = new Configuration(configFile);

        debugLogging = configuration
            .getBoolean("debugLogging", Configuration.CATEGORY_GENERAL, debugLogging, "Print extra HBM-HashUP debug output");

        if (configuration.hasChanged()) {
            configuration.save();
        }
    }
}

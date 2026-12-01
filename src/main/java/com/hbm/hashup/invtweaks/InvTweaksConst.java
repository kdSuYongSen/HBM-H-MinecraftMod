package com.hbm.hashup.invtweaks;

import java.io.File;
import java.io.IOException;

import net.minecraft.client.Minecraft;
import net.minecraft.util.ResourceLocation;

import org.apache.logging.log4j.Level;

import com.hbm.hashup.HashUP;

/**
 * 上游 {@code InvTweaksConst} 的移植版。
 *
 * <p>与上游的实质差异只有两点：配置文件路径改到 {@code config/hbmhashup/invtweaks/}，
 * 资源域改成本模组的 {@code hbmhashup}；并且路径常量不再在类初始化时读
 * {@code Minecraft.getMinecraft().mcDataDir}（上游写在 static final 里，专用服务端会 NPE），
 * 改由 {@link #initDirs()} 在客户端初始化时赋值。
 */
public class InvTweaksConst {

    /** 移植来源版本，保留原值便于与上游对照。 */
    public static final String MOD_VERSION = "1.59-dev-152 (HBM-HashUP port)";
    public static final String TREE_VERSION = "1.7.0";

    public static final int RULESET_SWAP_DELAY = 1000;
    public static final int AUTO_REFILL_DELAY = 200;
    public static final int POLLING_DELAY = 3;
    public static final int POLLING_TIMEOUT = 1500;
    public static final int CHEST_ALGORITHM_SWAP_MAX_INTERVAL = 2000;
    public static final int TOOLTIP_DELAY = 800;

    public static final String CONFIG_SUBDIR = "config/hbmhashup/invtweaks";
    public static final String RESOURCE_DOMAIN = "hbmhashup";

    public static final ResourceLocation DEFAULT_CONFIG_FILE = new ResourceLocation(
        RESOURCE_DOMAIN,
        "invtweaks/DefaultConfig.dat");
    public static final ResourceLocation DEFAULT_CONFIG_TREE_FILE = new ResourceLocation(
        RESOURCE_DOMAIN,
        "invtweaks/ItemTree.xml");

    public static final String INGAME_LOG_PREFIX = "InvTweaks: ";
    public static final Level DEFAULT_LOG_LEVEL = Level.WARN;
    public static final Level DEBUG = Level.INFO;

    public static final int JIMEOWAN_ID = 54696386;
    public static final int INVENTORY_SIZE = 36;
    public static final int INVENTORY_ROW_SIZE = 9;
    public static final int CHEST_ROW_SIZE = 9;
    public static final int DISPENSER_ROW_SIZE = 3;
    public static final int INVENTORY_HOTBAR_SIZE = 9;
    public static final int DAMAGE_WILDCARD = 32767;

    // 下面这些在 initDirs() 之前都是 null —— 只有客户端用得到，初始化顺序由 HashUPInvTweaks 保证
    public static File MINECRAFT_DIR;
    public static File MINECRAFT_CONFIG_DIR;
    public static File CONFIG_PROPS_FILE;
    public static File CONFIG_RULES_FILE;
    public static File CONFIG_TREE_FILE;
    public static File OLD_CONFIG_TREE_FILE;
    public static File OLDER_CONFIG_RULES_FILE;
    public static File OLDER_CONFIG_TREE_FILE;

    private static boolean dirsReady = false;

    public static synchronized void initDirs() {
        if (dirsReady) return;
        MINECRAFT_DIR = Minecraft.getMinecraft().mcDataDir;
        MINECRAFT_CONFIG_DIR = new File(MINECRAFT_DIR, CONFIG_SUBDIR);
        if (!MINECRAFT_CONFIG_DIR.exists() && !MINECRAFT_CONFIG_DIR.mkdirs()) {
            HashUP.LOG.warn("[invtweaks] 无法创建配置目录 {}", MINECRAFT_CONFIG_DIR);
        }
        // 与上游同名的三个文件，但落在本模组自己的子目录，不与原版 IT 的配置互相覆盖
        CONFIG_PROPS_FILE = new File(MINECRAFT_CONFIG_DIR, "InvTweaks.cfg");
        CONFIG_RULES_FILE = new File(MINECRAFT_CONFIG_DIR, "InvTweaksRules.txt");
        CONFIG_TREE_FILE = new File(MINECRAFT_CONFIG_DIR, "InvTweaksTree.txt");
        OLD_CONFIG_TREE_FILE = new File(MINECRAFT_CONFIG_DIR, "InvTweaksTree.xml");
        OLDER_CONFIG_RULES_FILE = new File(MINECRAFT_DIR, "config/InvTweaksRules.txt");
        OLDER_CONFIG_TREE_FILE = new File(MINECRAFT_DIR, "config/InvTweaksTree.txt");
        dirsReady = true;
    }

    public static boolean isReady() {
        return dirsReady;
    }

    public static String getMinecraftDir() {
        File dataDir = Minecraft.getMinecraft().mcDataDir;
        try {
            return dataDir.getCanonicalPath();
        } catch (IOException e) {
            return dataDir.getAbsolutePath();
        }
    }
}

package com.kdsys.reactionindustry.config;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.util.Properties;

import net.minecraft.launchwrapper.Launch;

/**
 * HBM-HashUP 内嵌组件（CoreTweaks / Neodymium）的开关配置。
 *
 * <p>
 * CoreTweaks 的 coremod / MixinConfigPlugin 在 Forge 配置系统初始化之前就会执行，
 * 所以这里刻意不用 {@code net.minecraftforge.common.config.Configuration}，
 * 而是用 java.util.Properties 自己读写，保证任何阶段都能读到。
 * </p>
 *
 * <p>
 * 文件位置：{@code config/hbmhashup-integrations.properties}
 * </p>
 */
public final class RIOptions {

    private static final String KEY_CORE_TWEAKS = "enableCoreTweaks";
    private static final String KEY_NEODYMIUM = "enableNeodymium";
    private static final String KEY_RENDER_DISTANCE = "entityRenderDistance";
    private static final String KEY_CHUNK_PRELOAD = "chunkPreloadRadius";
    private static final String KEY_SKIP_NOTICE = "skipStartupNotice";
    private static final String KEY_NOTICE_VERSION = "noticeVersion";
    /** 是否把 HBM 隐藏的方块/物品重新加入创造模式标签页。 */
    private static final String KEY_SHOW_HIDDEN = "showHiddenContent";
    /** 三角/开方运算算法（BetterFPS 风格），见 com.hbm.hashup.perf.MathAlgorithm。 */
    private static final String KEY_MATH_ALGORITHM = "mathAlgorithm";
    /** 是否停用材质动画（CoFHTweaks 风格）。 */
    private static final String KEY_DISABLE_ANIMATIONS = "disableTextureAnimations";
    /** 检测到 OptiFine 时是否自动套用性能向设置。 */
    private static final String KEY_OPTIFINE_AUTO = "optifineAutoConfig";
    /** 已套用的 OptiFine 配置版本，避免每次启动都覆盖玩家手动调整后的设置。 */
    private static final String KEY_OPTIFINE_PROFILE = "optifineProfileVersion";
    /**
     * OptiFine 兼容模式：开启时改用「不破坏模组渲染」的配置（关 Fast Render / VBO），
     * 关闭才套用纯性能向配置。
     */
    private static final String KEY_OPTIFINE_COMPAT = "optifineCompatMode";
    /** 强制/提前生成区块（一次性扫过半径内的所有区块并生成存档）。 */
    private static final String KEY_PREGEN = "preGenerateChunks";
    /** 预生成半径，单位区块。 */
    private static final String KEY_PREGEN_RADIUS = "pregenRadius";
    /** 是否注册历史版本（旧 HBM）里已被移除、但本模组重新实现的方块/机器。 */
    private static final String KEY_LEGACY = "enableLegacyContent";
    /** 聚变调速管输出上限倍率：上限 = 100 万 KyU/t × 倍率，电力消耗按 1:1 同步放大。 */
    private static final String KEY_KLYSTRON_SCALE = "klystronOutputScale";

    /** 提示/预加载改版版本：升级后恢复一次提示，并把旧版无效的预加载 0 迁到 12。 */
    private static final int NOTICE_VERSION = 4;

    /** 原版实体渲染距离大致是 64 格，所以下限保持 64（等于不改变原版行为）。 */
    public static final int MIN_RENDER_DISTANCE = 64;
    public static final int MAX_RENDER_DISTANCE = 256;
    public static final int RENDER_DISTANCE_STEP = 8;

    /** 区块预加载半径，单位是区块（0 = 关闭）。 */
    public static final int MIN_PRELOAD_RADIUS = 0;
    public static final int MAX_PRELOAD_RADIUS = 32;
    public static final int PRELOAD_RADIUS_STEP = 4;

    /** 预生成半径，单位区块。 */
    public static final int MIN_PREGEN_RADIUS = 4;
    public static final int MAX_PREGEN_RADIUS = 64;
    public static final int PREGEN_RADIUS_STEP = 4;

    /** 调速管输出倍率范围：1 = 原版 100 万 KyU/t，16 = 1600 万 KyU/t。 */
    public static final int MIN_KLYSTRON_SCALE = 1;
    public static final int MAX_KLYSTRON_SCALE = 16;

    private static boolean coreTweaks = false;
    private static boolean neodymium = false;
    private static int renderDistance = MIN_RENDER_DISTANCE;
    private static int chunkPreloadRadius = 12;
    private static boolean noticeSkipped = false;
    private static boolean showHiddenContent = false;
    private static String mathAlgorithm = "RIVENS_HALF";
    private static boolean disableTextureAnimations = false;
    private static boolean optifineAutoConfig = true;
    /** 当前性能配置的版本号，调高后升级时会重新套用一次。 */
    public static final int OPTIFINE_PROFILE_VERSION = 2;
    private static int optifineProfileVersion = 0;
    /** 默认开启：先保证画面正确，再谈性能。 */
    private static boolean optifineCompatMode = true;
    private static boolean preGenerateChunks = false;
    private static int pregenRadius = 16;
    private static boolean legacyContent = false;
    /** 默认 ×4：单台调速管最高 400 万 KyU/t，对应最高 400 万 HE/t 的电力输入。 */
    private static int klystronOutputScale = 4;
    private static boolean loaded = false;

    private RIOptions() {}

    private static File file() {
        return new File(Launch.minecraftHome, "config/hbmhashup-integrations.properties");
    }

    /** 只在第一次访问时读盘；开关改变后由 {@link #save()} 写回。 */
    public static synchronized void loadIfNeeded() {
        if (loaded) {
            return;
        }
        loaded = true;

        File f = file();
        if (!f.exists()) {
            save();
            return;
        }

        Properties props = new Properties();
        try (FileReader reader = new FileReader(f)) {
            props.load(reader);
        } catch (Exception e) {
            return;
        }

        coreTweaks = parseBoolean(props.getProperty(KEY_CORE_TWEAKS), coreTweaks);
        neodymium = parseBoolean(props.getProperty(KEY_NEODYMIUM), neodymium);
        noticeSkipped = parseBoolean(props.getProperty(KEY_SKIP_NOTICE), noticeSkipped);
        showHiddenContent = parseBoolean(props.getProperty(KEY_SHOW_HIDDEN), showHiddenContent);
        disableTextureAnimations = parseBoolean(props.getProperty(KEY_DISABLE_ANIMATIONS), disableTextureAnimations);
        optifineAutoConfig = parseBoolean(props.getProperty(KEY_OPTIFINE_AUTO), optifineAutoConfig);
        optifineProfileVersion = parseInt(props.getProperty(KEY_OPTIFINE_PROFILE), optifineProfileVersion);
        optifineCompatMode = parseBoolean(props.getProperty(KEY_OPTIFINE_COMPAT), optifineCompatMode);
        preGenerateChunks = parseBoolean(props.getProperty(KEY_PREGEN), preGenerateChunks);
        pregenRadius = clampPregenRadius(parseInt(props.getProperty(KEY_PREGEN_RADIUS), pregenRadius));
        legacyContent = parseBoolean(props.getProperty(KEY_LEGACY), legacyContent);
        klystronOutputScale = clampKlystronScale(
            parseInt(props.getProperty(KEY_KLYSTRON_SCALE), klystronOutputScale));
        String algorithm = props.getProperty(KEY_MATH_ALGORITHM);
        if (algorithm != null && !algorithm.trim().isEmpty()) {
            mathAlgorithm = algorithm.trim().toUpperCase(java.util.Locale.ROOT);
        }
        renderDistance = clampDistance(parseInt(props.getProperty(KEY_RENDER_DISTANCE), renderDistance));
        chunkPreloadRadius = clampPreloadRadius(parseInt(props.getProperty(KEY_CHUNK_PRELOAD), chunkPreloadRadius));

        // 从旧配置升级：此前 debug/测试可能把 skipStartupNotice 写成 true，
        // 且区块预加载只有配置项没有实现。改版后恢复一次提示，并启用 12 区块预加载。
        int noticeVersion = parseInt(props.getProperty(KEY_NOTICE_VERSION), 0);
        if (noticeVersion < NOTICE_VERSION) {
            noticeSkipped = false;
            if (chunkPreloadRadius <= 0) {
                chunkPreloadRadius = 12;
            }
            save();
        }
    }

    private static boolean parseBoolean(String value, boolean def) {
        if (value == null) {
            return def;
        }
        String trimmed = value.trim();
        if (trimmed.equalsIgnoreCase("true")) {
            return true;
        }
        if (trimmed.equalsIgnoreCase("false")) {
            return false;
        }
        return def;
    }

    private static int parseInt(String value, int def) {
        if (value == null) {
            return def;
        }
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            return def;
        }
    }

    private static int clampDistance(int value) {
        int clamped = Math.max(MIN_RENDER_DISTANCE, Math.min(MAX_RENDER_DISTANCE, value));
        int steps = Math.round((clamped - MIN_RENDER_DISTANCE) / (float) RENDER_DISTANCE_STEP);
        return Math.min(MAX_RENDER_DISTANCE, MIN_RENDER_DISTANCE + steps * RENDER_DISTANCE_STEP);
    }

    private static int clampPreloadRadius(int value) {
        int clamped = Math.max(MIN_PRELOAD_RADIUS, Math.min(MAX_PRELOAD_RADIUS, value));
        int steps = Math.round((clamped - MIN_PRELOAD_RADIUS) / (float) PRELOAD_RADIUS_STEP);
        return Math.min(MAX_PRELOAD_RADIUS, MIN_PRELOAD_RADIUS + steps * PRELOAD_RADIUS_STEP);
    }

    private static int clampPregenRadius(int value) {
        int clamped = Math.max(MIN_PREGEN_RADIUS, Math.min(MAX_PREGEN_RADIUS, value));
        int steps = Math.round((clamped - MIN_PREGEN_RADIUS) / (float) PREGEN_RADIUS_STEP);
        return Math.min(MAX_PREGEN_RADIUS, MIN_PREGEN_RADIUS + steps * PREGEN_RADIUS_STEP);
    }

    private static int clampKlystronScale(int value) {
        return Math.max(MIN_KLYSTRON_SCALE, Math.min(MAX_KLYSTRON_SCALE, value));
    }

    public static boolean coreTweaksEnabled() {
        loadIfNeeded();
        return coreTweaks;
    }

    public static boolean neodymiumEnabled() {
        loadIfNeeded();
        return neodymium;
    }

    public static int renderDistance() {
        loadIfNeeded();
        return renderDistance;
    }

    public static int chunkPreloadRadius() {
        loadIfNeeded();
        return chunkPreloadRadius;
    }

    public static boolean noticeSkipped() {
        loadIfNeeded();
        return noticeSkipped;
    }

    public static boolean showHiddenContent() {
        loadIfNeeded();
        return showHiddenContent;
    }

    public static String mathAlgorithm() {
        loadIfNeeded();
        return mathAlgorithm;
    }

    public static void setMathAlgorithm(String value) {
        loadIfNeeded();
        mathAlgorithm = value == null ? "RIVENS_HALF" : value.trim().toUpperCase(java.util.Locale.ROOT);
        save();
    }

    public static boolean disableTextureAnimations() {
        loadIfNeeded();
        return disableTextureAnimations;
    }

    public static void setDisableTextureAnimations(boolean value) {
        loadIfNeeded();
        disableTextureAnimations = value;
        save();
    }

    public static boolean optifineAutoConfig() {
        loadIfNeeded();
        return optifineAutoConfig;
    }

    public static void setOptifineAutoConfig(boolean value) {
        loadIfNeeded();
        optifineAutoConfig = value;
        save();
    }

    public static int optifineProfileVersion() {
        loadIfNeeded();
        return optifineProfileVersion;
    }

    public static boolean optifineCompatMode() {
        loadIfNeeded();
        return optifineCompatMode;
    }

    public static void setOptifineCompatMode(boolean value) {
        loadIfNeeded();
        optifineCompatMode = value;
        save();
    }

    public static boolean preGenerateChunks() {
        loadIfNeeded();
        return preGenerateChunks;
    }

    public static void setPreGenerateChunks(boolean value) {
        loadIfNeeded();
        preGenerateChunks = value;
        save();
    }

    public static int pregenRadius() {
        loadIfNeeded();
        return pregenRadius;
    }

    public static void setPregenRadius(int value) {
        loadIfNeeded();
        pregenRadius = clampPregenRadius(value);
        save();
    }

    public static boolean legacyContentEnabled() {
        loadIfNeeded();
        return legacyContent;
    }

    public static void setLegacyContentEnabled(boolean value) {
        loadIfNeeded();
        legacyContent = value;
        save();
    }

    /** 调速管输出上限倍率（1 = 原版 100 万 KyU/t）。 */
    public static int klystronOutputScale() {
        loadIfNeeded();
        return klystronOutputScale;
    }

    public static void setKlystronOutputScale(int value) {
        loadIfNeeded();
        klystronOutputScale = clampKlystronScale(value);
        save();
    }

    public static void markOptifineProfileApplied() {
        loadIfNeeded();
        optifineProfileVersion = OPTIFINE_PROFILE_VERSION;
        save();
    }

    public static void setShowHiddenContent(boolean value) {
        loadIfNeeded();
        showHiddenContent = value;
        save();
    }

    public static void setCoreTweaksEnabled(boolean value) {
        loadIfNeeded();
        coreTweaks = value;
        save();
    }

    public static void setNeodymiumEnabled(boolean value) {
        loadIfNeeded();
        neodymium = value;
        save();
    }

    public static void setRenderDistance(int value) {
        loadIfNeeded();
        renderDistance = clampDistance(value);
        save();
    }

    public static void setChunkPreloadRadius(int value) {
        loadIfNeeded();
        chunkPreloadRadius = clampPreloadRadius(value);
        save();
    }

    public static void setNoticeSkipped(boolean value) {
        loadIfNeeded();
        noticeSkipped = value;
        save();
    }

    public static synchronized void save() {
        Properties props = new Properties();
        props.setProperty(KEY_CORE_TWEAKS, Boolean.toString(coreTweaks));
        props.setProperty(KEY_NEODYMIUM, Boolean.toString(neodymium));
        props.setProperty(KEY_RENDER_DISTANCE, Integer.toString(renderDistance));
        props.setProperty(KEY_CHUNK_PRELOAD, Integer.toString(chunkPreloadRadius));
        props.setProperty(KEY_SKIP_NOTICE, Boolean.toString(noticeSkipped));
        props.setProperty(KEY_SHOW_HIDDEN, Boolean.toString(showHiddenContent));
        props.setProperty(KEY_MATH_ALGORITHM, mathAlgorithm);
        props.setProperty(KEY_DISABLE_ANIMATIONS, Boolean.toString(disableTextureAnimations));
        props.setProperty(KEY_OPTIFINE_AUTO, Boolean.toString(optifineAutoConfig));
        props.setProperty(KEY_OPTIFINE_PROFILE, Integer.toString(optifineProfileVersion));
        props.setProperty(KEY_OPTIFINE_COMPAT, Boolean.toString(optifineCompatMode));
        props.setProperty(KEY_PREGEN, Boolean.toString(preGenerateChunks));
        props.setProperty(KEY_PREGEN_RADIUS, Integer.toString(pregenRadius));
        props.setProperty(KEY_LEGACY, Boolean.toString(legacyContent));
        props.setProperty(KEY_KLYSTRON_SCALE, Integer.toString(klystronOutputScale));
        props.setProperty(KEY_NOTICE_VERSION, Integer.toString(NOTICE_VERSION));

        File f = file();
        File dir = f.getParentFile();
        if (dir != null && !dir.exists()) {
            dir.mkdirs();
        }

        try (FileWriter writer = new FileWriter(f)) {
            props.store(
                writer,
                "HBM-HashUP integrated components. CoreTweaks/Neodymium changes take effect after restarting; "
                    + "entity render distance applies immediately.");
        } catch (Exception ignored) {
            // 读不到配置目录时保持内存中的默认值即可
        }
    }
}

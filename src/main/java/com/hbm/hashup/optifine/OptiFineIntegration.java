package com.hbm.hashup.optifine;

import java.io.File;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.hbm.hashup.HashUP;
import com.kdsys.reactionindustry.config.RIOptions;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.launchwrapper.Launch;

/**
 * OptiFine 检测 + 性能向配置套用。
 *
 * <p>
 * OptiFine 是闭源模组，这里不打包任何它的代码，只用反射读写 {@link GameSettings} 上的
 * 扩展字段，并在存在 {@code optionsof.txt} 时同步写入对应的 {@code ofXxx} 键。
 * 未安装 OptiFine 时所有方法都是无操作。
 * </p>
 *
 * <p>
 * 其中「快速渲染 / 快速运算」是启动期类转换开关，运行时修改不会立即生效，必须重启游戏；
 * 其余（图形、平滑光照、粒子、云、渲染距离、VBO、平滑世界等）即时生效。
 * </p>
 */
@SideOnly(Side.CLIENT)
public final class OptiFineIntegration {

    /** 渲染距离上限：按你的要求严格限制在 6–10 区块，配置很低时降到 4。 */
    private static final int MIN_CHUNKS = 6;
    private static final int MAX_CHUNKS = 10;

    private static Boolean installed;
    private static String version = "unknown";

    private OptiFineIntegration() {}

    public static boolean isInstalled() {
        if (installed == null) {
            installed = detect();
        }
        return installed;
    }

    public static String detectedVersion() {
        isInstalled();
        return version;
    }

    private static boolean detect() {
        // "net.minecraft.src.Config" 是开发环境用的重映射版本：
        // OptiFine 的类在默认包里，Forge 把默认包映射到 net.minecraft.src，
        // 见 tools/setup_optifine_devclient.sh。
        String[] candidates = { "optifine.Config", "Config", "net.optifine.Config", "net.minecraft.src.Config" };
        for (String name : candidates) {
            try {
                Class<?> clazz = Class.forName(name, false, OptiFineIntegration.class.getClassLoader());
                version = readVersion(clazz);
                HashUP.LOG.info("[optifine] detected {} (version {})", clazz.getName(), version);
                return true;
            } catch (Throwable ignored) {
                // 继续尝试下一个类名
            }
        }
        // Forge 自己的探测（OptiFine 会往 launchwrapper 里塞 tweaker）
        try {
            Object handler = cpw.mods.fml.client.FMLClientHandler.instance();
            java.lang.reflect.Method method = handler.getClass().getMethod("hasOptifine");
            Object result = method.invoke(handler);
            if (Boolean.TRUE.equals(result)) {
                version = "unknown";
                HashUP.LOG.info("[optifine] detected via FMLClientHandler.hasOptifine()");
                return true;
            }
        } catch (Throwable ignored) {
            // 没有这个方法或没有 OptiFine
        }
        HashUP.LOG.info("[optifine] not installed, OptiFine profile disabled");
        return false;
    }

    private static String readVersion(Class<?> configClass) {
        try {
            Method method = configClass.getMethod("getVersion");
            Object value = method.invoke(null);
            if (value != null) {
                return String.valueOf(value);
            }
        } catch (Throwable ignored) {
            // 部分版本没有这个方法
        }
        String[] fields = { "VERSION", "OF_VERSION", "version" };
        for (String fieldName : fields) {
            try {
                Field field = configClass.getField(fieldName);
                Object value = field.get(null);
                if (value != null) {
                    return String.valueOf(value);
                }
            } catch (Throwable ignored) {
                // 继续
            }
        }
        return "unknown";
    }

    /** 启动时按需套用一次；已套用过同一版本则跳过，避免覆盖玩家后来的手动调整。 */
    public static void applyIfNeeded() {
        if (!isInstalled()) {
            return;
        }
        if (!RIOptions.optifineAutoConfig()) {
            HashUP.LOG.info("[optifine] auto config disabled by user");
            return;
        }
        if (RIOptions.optifineProfileVersion() >= RIOptions.OPTIFINE_PROFILE_VERSION) {
            HashUP.LOG.info("[optifine] performance profile already applied (v{})", RIOptions.optifineProfileVersion());
            return;
        }
        String report = applyProfile();
        RIOptions.markOptifineProfileApplied();
        HashUP.LOG.info("[optifine] performance profile applied: {}", report);
    }

    /**
     * 立即套用配置。返回简短报告，供界面/日志显示。
     *
     * <p>
     * 兼容模式（默认）会关掉 Fast Render 与 VBO：这两项会替换原版的方块渲染路径，
     * HBM 的机器/多结构方块大量使用自定义 ISBRH 与 TESR，开启后容易出现
     * 半透明、缺面、贴图错乱。关闭兼容模式则回到纯性能向的配置。
     * </p>
     */
    public static String applyProfile() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc == null || mc.gameSettings == null) {
            return "Minecraft not ready";
        }
        GameSettings settings = mc.gameSettings;
        boolean compat = RIOptions.optifineCompatMode();
        List<String> applied = new ArrayList<String>();

        // 图形 = 快速；平滑光照 / 环境光遮蔽 = 关；粒子 = 最少；云 = 关
        settings.fancyGraphics = false;
        settings.ambientOcclusion = 0;
        settings.particleSetting = 2;
        settings.clouds = false;
        // 高级 OpenGL = Fancy
        settings.advancedOpengl = true;
        // 各向异性过滤 = 关
        settings.anisotropicFiltering = 0;
        applied.add("graphics=fast");
        applied.add("ao=off");
        applied.add("particles=minimal");
        applied.add("clouds=off");
        applied.add("advancedOpenGL=fancy");

        int chunks = targetChunkDistance();
        settings.renderDistanceChunks = chunks;
        applied.add("renderDistance=" + chunks);

        // 兼容模式下这两个必须关：它们替换方块渲染路径，模组方块会错乱
        boolean fastRender = !compat;
        boolean useVbo = !compat;

        if (setBoolean(settings, fastRender, "fastRender", "ofFastRender")) {
            applied.add("fastRender=" + (fastRender ? "on" : "off(compat)"));
        }
        if (setBoolean(settings, true, "fastMath", "ofFastMath")) {
            applied.add("fastMath=on");
        }
        if (setBoolean(settings, false, "smoothFPS", "smoothFps")) {
            applied.add("smoothFPS=off");
        }
        if (setBoolean(settings, true, "renderRegions", "ofRenderRegions")) {
            applied.add("renderRegions=on");
        }
        if (setBoolean(settings, useVbo, "useVbo", "ofUseVbo")) {
            applied.add("vbo=" + (useVbo ? "on" : "off(compat)"));
        }
        if (setBoolean(settings, true, "smoothWorld", "ofSmoothWorld")) {
            applied.add("smoothWorld=on");
        }
        if (setInt(settings, 0, "aaLevel", "ofAaLevel", "antialiasing")) {
            applied.add("aa=off");
        }
        if (setInt(settings, 0, "afLevel", "ofAfLevel")) {
            applied.add("af=off");
        }

        // 光影会整体替换渲染管线，HBM 的自定义 ISBRH/TESR 基本无法兼容，只能提示
        if (isShadersActive()) {
            applied.add("shaders=on(warning)");
            HashUP.LOG.warn(
                "[optifine] shader pack is enabled. HBM machines and multiblocks will most likely render wrong;"
                    + " turn shaders OFF in Video Settings > Shaders.");
        }

        try {
            settings.saveOptions();
        } catch (Throwable t) {
            HashUP.LOG.warn("[optifine] failed to save options", t);
        }

        persistToOptiFineConfig(fastRender, useVbo);

        // Neodymium 也替换区块渲染器，与 OptiFine 叠加时最不稳，兼容模式下自动停用
        if (compat && RIOptions.neodymiumEnabled()) {
            RIOptions.setNeodymiumEnabled(false);
            applied.add("neodymium=off(restart)");
            HashUP.LOG.warn(
                "[optifine] Neodymium was enabled together with OptiFine; disabled it for rendering compatibility."
                    + " Restart the game to take effect.");
        }

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < applied.size(); i++) {
            if (i > 0) {
                sb.append(", ");
            }
            sb.append(applied.get(i));
        }
        return sb.toString();
    }

    /** OptiFine 光影是否启用；没装 OptiFine 或没有该方法时返回 false。 */
    public static boolean isShadersActive() {
        try {
            Class<?> config = Class.forName("optifine.Config", false, OptiFineIntegration.class.getClassLoader());
            Method method = config.getMethod("isShaders");
            Object value = method.invoke(null);
            return Boolean.TRUE.equals(value);
        } catch (Throwable ignored) {
            return false;
        }
    }

    /** 渲染距离：默认 6–10 区块，玩家把实体渲染距离调到 64 格时降到 4。 */
    public static int targetChunkDistance() {
        int blocks = RIOptions.renderDistance();
        int chunks = Math.round(blocks / 16.0F);
        if (blocks <= RIOptions.MIN_RENDER_DISTANCE) {
            return 4;
        }
        return Math.max(MIN_CHUNKS, Math.min(MAX_CHUNKS, chunks));
    }

    private static boolean setBoolean(GameSettings settings, boolean value, String... names) {
        for (String name : names) {
            Field field = findField(settings.getClass(), name);
            if (field != null && field.getType() == boolean.class) {
                try {
                    field.setBoolean(settings, value);
                    return true;
                } catch (Throwable ignored) {
                    // 继续尝试下一个名字
                }
            }
        }
        return false;
    }

    private static boolean setInt(GameSettings settings, int value, String... names) {
        for (String name : names) {
            Field field = findField(settings.getClass(), name);
            if (field != null && field.getType() == int.class) {
                try {
                    field.setInt(settings, value);
                    return true;
                } catch (Throwable ignored) {
                    // 继续尝试下一个名字
                }
            }
        }
        return false;
    }

    private static Field findField(Class<?> type, String name) {
        Class<?> current = type;
        while (current != null && current != Object.class) {
            try {
                Field field = current.getDeclaredField(name);
                field.setAccessible(true);
                return field;
            } catch (NoSuchFieldException ignored) {
                current = current.getSuperclass();
            } catch (Throwable ignored) {
                return null;
            }
        }
        return null;
    }

    /**
     * 同步到 {@code optionsof.txt}，这样下次启动时 OptiFine 自己也会读到这些值
     * （fastRender/fastMath 只在启动期生效，必须落盘）。
     */
    private static void persistToOptiFineConfig(boolean fastRender, boolean useVbo) {
        File file = new File(Launch.minecraftHome, "optionsof.txt");
        if (!file.isFile()) {
            // 还没生成过说明 OptiFine 尚未初始化，交给它自己处理
            return;
        }

        Map<String, String> wanted = new LinkedHashMap<String, String>();
        wanted.put("ofFastRender", Boolean.toString(fastRender));
        wanted.put("ofFastMath", "true");
        wanted.put("ofSmoothFps", "false");
        wanted.put("ofRenderRegions", "true");
        wanted.put("ofUseVbo", Boolean.toString(useVbo));
        wanted.put("ofSmoothWorld", "true");
        wanted.put("ofAaLevel", "0");
        wanted.put("ofAfLevel", "0");

        try {
            Charset utf8 = Charset.forName("UTF-8");
            List<String> lines = Files.readAllLines(file.toPath(), utf8);
            List<String> output = new ArrayList<String>(lines.size() + wanted.size());
            for (String line : lines) {
                int colon = line.indexOf(':');
                String key = colon > 0 ? line.substring(0, colon) : null;
                if (key != null && wanted.containsKey(key)) {
                    output.add(key + ":" + wanted.remove(key));
                } else {
                    output.add(line);
                }
            }
            for (Map.Entry<String, String> entry : wanted.entrySet()) {
                output.add(entry.getKey() + ":" + entry.getValue());
            }
            Files.write(file.toPath(), output, utf8);
        } catch (Throwable t) {
            HashUP.LOG.warn("[optifine] failed to update optionsof.txt", t);
        }
    }
}

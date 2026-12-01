package com.hbm.hashup.light;

import net.minecraftforge.common.config.Configuration;

/**
 * 「移动光源」的配置。
 *
 * <p>
 * 光照本身是纯客户端的视觉效果（改的是渲染时查询到的方块光 / 实体亮度），
 * 不改服务端的光照数据，所以不会影响刷怪、机器判定之类的服务端逻辑。
 * </p>
 */
public final class LightOptions {

    /** 半径上限，单位方块。 */
    public static final int MAX_RADIUS = 32;

    /** 功能总开关。 */
    private static boolean enabled = true;

    /** 照明半径，单位方块。 */
    private static int radius = 12;

    /** 光源中心的亮度等级（0-15，和原版火把同级）。 */
    private static int level = 15;

    private LightOptions() {}

    public static void synchronize(Configuration configuration) {
        enabled = configuration.getBoolean(
            "portableLightEnabled",
            Configuration.CATEGORY_GENERAL,
            enabled,
            "Let the portable light item illuminate the area around the player holding it (client side visual only).");

        int rawRadius = configuration.getInt(
            "portableLightRadius",
            Configuration.CATEGORY_GENERAL,
            radius,
            1,
            MAX_RADIUS,
            "Light radius in blocks. Range 1-" + MAX_RADIUS + ". The brightness falls off by 1 per block.");

        radius = Math.max(1, Math.min(MAX_RADIUS, rawRadius));

        int rawLevel = configuration.getInt(
            "portableLightLevel",
            Configuration.CATEGORY_GENERAL,
            level,
            0,
            15,
            "Light level at the source (0-15). 15 is the same as a torch.");

        level = Math.max(0, Math.min(15, rawLevel));
    }

    public static boolean enabled() {
        return enabled;
    }

    public static int radius() {
        return radius;
    }

    public static int level() {
        return level;
    }
}

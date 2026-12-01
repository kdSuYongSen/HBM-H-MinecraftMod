// 手工编写（非反编译产物）：访问原版 EntityRenderer 的私有光照贴图字段。
//
// Space 的那份代码直接读 mc.entityRenderer.lightmapColors / lightmapTexture，说明它构建时开了
// 访问转换器。本项目不做 AT，改用反射访问：候选名同时给 MCP 名和 SRG 名，
// 开发环境命中前者、生产环境命中后者。
package com.hbm.hashup.space.render;

import cpw.mods.fml.relauncher.ReflectionHelper;
import net.minecraft.client.renderer.EntityRenderer;
import net.minecraft.client.renderer.texture.DynamicTexture;

import java.lang.reflect.Field;

public final class SpaceRenderAccess {

    private static Field lightmapColors;
    private static Field lightmapTexture;

    /**
     * 上游 {@code ModEventHandlerRenderer.lastFogDensity} 的替身。
     * 渲染事件处理器还没移植，这里先保持 0（不叠加云雾着色）；P5 移植过来后改为写这个字段。
     */
    public static float lastFogDensity;

    private SpaceRenderAccess() {}

    public static int[] lightmapColors(EntityRenderer renderer) {
        if (lightmapColors == null) {
            lightmapColors = ReflectionHelper.findField(EntityRenderer.class, "lightmapColors", "field_78504_Q");
        }
        try {
            return (int[]) lightmapColors.get(renderer);
        } catch (IllegalAccessException e) {
            throw new RuntimeException("无法读取 EntityRenderer.lightmapColors", e);
        }
    }

    public static DynamicTexture lightmapTexture(EntityRenderer renderer) {
        if (lightmapTexture == null) {
            lightmapTexture = ReflectionHelper.findField(EntityRenderer.class, "lightmapTexture", "field_78513_d");
        }
        try {
            return (DynamicTexture) lightmapTexture.get(renderer);
        } catch (IllegalAccessException e) {
            throw new RuntimeException("无法读取 EntityRenderer.lightmapTexture", e);
        }
    }
}

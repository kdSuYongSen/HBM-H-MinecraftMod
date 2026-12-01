package com.hbm.hashup.legacy.iter.nei;

import codechicken.nei.api.API;
import codechicken.nei.recipe.ICraftingHandler;
import codechicken.nei.recipe.IUsageHandler;

/**
 * NEI 配方页注册。
 *
 * <p>
 * 这个类<b>只能在装了 NEI 的客户端加载</b>：它直接引用了 NEI 的类型。
 * 所以调用点写成 {@code if (NEI 在 && 是客户端) IterNeiIntegration.register();}，
 * 没装 NEI 时这个类根本不会被类加载器碰到。
 * </p>
 */
public final class IterNeiIntegration {

    private IterNeiIntegration() {}

    public static void register() {
        // 可选集成：任何一个页面构造/注册失败都只记日志，不能把客户端拖崩
        try {
            registerHandler(new IterPlasmaNeiHandler());
        } catch (Throwable t) {
            com.hbm.hashup.HashUP.LOG.warn("[iter] 等离子加热器 NEI 页注册失败", t);
        }
        try {
            registerHandler(new IterReactorNeiHandler());
        } catch (Throwable t) {
            com.hbm.hashup.HashUP.LOG.warn("[iter] 反应堆 NEI 页注册失败", t);
        }
    }

    private static void registerHandler(Object handler) {
        API.registerRecipeHandler((ICraftingHandler) handler);
        API.registerUsageHandler((IUsageHandler) handler);
    }
}

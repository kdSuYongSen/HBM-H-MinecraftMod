package com.hbm.hashup.integrations;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.event.FMLConstructionEvent;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLLoadCompleteEvent;
import cpw.mods.fml.common.event.FMLPostInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.event.FMLServerAboutToStartEvent;
import cpw.mods.fml.common.event.FMLServerStartedEvent;
import cpw.mods.fml.common.event.FMLServerStartingEvent;
import cpw.mods.fml.common.event.FMLServerStoppedEvent;
import cpw.mods.fml.common.event.FMLServerStoppingEvent;
import makamys.coretweaks.CoreTweaksMod;
import makamys.neodymium.util.Proxy;

import com.kdsys.reactionindustry.config.RIOptions;

/**
 * HBM-HashUP 内嵌的 CoreTweaks / Neodymium 生命周期桥接。
 *
 * <p>原版这两个组件是 ReactionIndustry 的内部部件，没有独立 {@code @Mod} 注解，
 * 生命周期由 ReactionIndustryMod 按 FML 阶段转发。整合进 HashUP 后由本类承担同样的职责，
 * 模组列表不会出现额外条目。</p>
 *
 * <p>两个组件默认关闭（见 {@code config/hbmhashup-integrations.properties}）。
 * Neodymium 是纯客户端渲染组件，用反射隔离，保证专用服务器不加载客户端类。</p>
 */
public final class IntegratedTweaks {

    private static final String NEODYMIUM_BOOTSTRAP = "com.hbm.hashup.integrations.NeodymiumBootstrap";

    private static CoreTweaksMod coreTweaks;
    private static Proxy neodymium = new Proxy.NullProxy();
    private static boolean clientSide;
    private static boolean constructed;

    private IntegratedTweaks() {}

    private static void log(String message) {
        System.out.println("[HashUP/Integrations] " + message);
    }

    /** 在 FMLConstructionEvent 阶段调用，决定要启用哪些内嵌组件。 */
    public static void construct(FMLConstructionEvent event) {
        if (constructed) {
            return;
        }
        constructed = true;

        clientSide = FMLCommonHandler.instance().getSide().isClient();

        if (RIOptions.coreTweaksEnabled()) {
            coreTweaks = new CoreTweaksMod();
            coreTweaks.onConstruction(event);
            log("CoreTweaks enabled");
        } else {
            log("CoreTweaks disabled (config/hbmhashup-integrations.properties)");
        }

        if (clientSide && RIOptions.neodymiumEnabled()) {
            neodymium = createNeodymium();
            if (!(neodymium instanceof Proxy.NullProxy)) {
                neodymium.construct(event);
                log("Neodymium enabled");
            }
        } else if (clientSide) {
            log("Neodymium disabled (config/hbmhashup-integrations.properties)");
        }
    }

    public static void preInit(FMLPreInitializationEvent event) {
        if (coreTweaks != null) {
            coreTweaks.preInit(event);
        }
        neodymium.preInit(event);
    }

    public static void init(FMLInitializationEvent event) {
        if (coreTweaks != null) {
            coreTweaks.init(event);
        }
        neodymium.init(event);
    }

    public static void postInit(FMLPostInitializationEvent event) {
        if (coreTweaks != null) {
            coreTweaks.postInit(event);
        }
        neodymium.postInit(event);
    }

    public static void loadComplete(FMLLoadCompleteEvent event) {
        neodymium.loadComplete(event);
    }

    public static void onServerAboutToStart(FMLServerAboutToStartEvent event) {
        if (coreTweaks != null) {
            coreTweaks.onServerAboutToStart(event);
        }
    }

    public static void onServerStarting(FMLServerStartingEvent event) {
        if (coreTweaks != null) {
            coreTweaks.onServerStarting(event);
        }
    }

    public static void onServerStarted(FMLServerStartedEvent event) {
        if (coreTweaks != null) {
            coreTweaks.onServerStarted(event);
        }
    }

    public static void onServerStopping(FMLServerStoppingEvent event) {
        if (coreTweaks != null) {
            coreTweaks.onServerStopping(event);
        }
    }

    public static void onServerStopped(FMLServerStoppedEvent event) {
        if (coreTweaks != null) {
            coreTweaks.onServerStopped(event);
        }
    }

    /** 反射创建客户端 Neodymium 代理，避免专用服务器加载客户端类。 */
    private static Proxy createNeodymium() {
        try {
            Class<?> bootstrap = Class.forName(NEODYMIUM_BOOTSTRAP);
            return (Proxy) bootstrap.getMethod("create").invoke(null);
        } catch (Throwable t) {
            log("Neodymium 初始化失败，已退回原版渲染：" + t);
            return new Proxy.NullProxy();
        }
    }
}

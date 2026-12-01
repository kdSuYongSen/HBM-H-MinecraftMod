package com.hbm.hashup;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.SidedProxy;
import cpw.mods.fml.common.event.FMLConstructionEvent;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPostInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.event.FMLLoadCompleteEvent;
import cpw.mods.fml.common.event.FMLServerAboutToStartEvent;
import cpw.mods.fml.common.event.FMLServerStartedEvent;
import cpw.mods.fml.common.event.FMLServerStartingEvent;
import cpw.mods.fml.common.event.FMLServerStoppedEvent;
import cpw.mods.fml.common.event.FMLServerStoppingEvent;

/**
 * HBM-HashUP —— HBM's Nuclear Tech 的扩展 mod。
 *
 * <p>本 mod 不包含 HBM 内容，只通过 Mixin / 事件 / API 对 HBM 做增强与调整，
 * 因此可以与原版 HBM 同时安装。HBM 是硬前置（required-after）。
 */
@Mod(
    modid = HashUP.MODID,
    name = HashUP.NAME,
    version = Tags.VERSION,
    dependencies = "required-after:hbm",
    guiFactory = "com.hbm.hashup.gui.HashUPGuiFactory",
    acceptedMinecraftVersions = "[1.7.10]")
public class HashUP {

    public static final String MODID = "hbmhashup";
    public static final String NAME = "HBM-HashUP";
    public static final Logger LOG = LogManager.getLogger(MODID);

    /** Forge 创建的 mod 实例，供 GUI / 网络注册使用。 */
    public static HashUP instance;

    public HashUP() {
        instance = this;
    }

    @SidedProxy(clientSide = "com.hbm.hashup.ClientProxy", serverSide = "com.hbm.hashup.CommonProxy")
    public static CommonProxy proxy;

    @Mod.EventHandler
    public void construct(FMLConstructionEvent event) {
        // 内嵌组件（CoreTweaks / Neodymium）的生命周期转发，默认由各自配置文件控制开关
        com.hbm.hashup.integrations.IntegratedTweaks.construct(event);
    }

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        Config.synchronizeConfiguration(event.getSuggestedConfigurationFile());
        proxy.preInit(event);
        com.hbm.hashup.integrations.IntegratedTweaks.preInit(event);
        LOG.info("HBM-HashUP {} loaded alongside Hbm's Nuclear Tech", Tags.VERSION);
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        proxy.init(event);
        com.hbm.hashup.integrations.IntegratedTweaks.init(event);
    }

    @Mod.EventHandler
    public void postInit(FMLPostInitializationEvent event) {
        proxy.postInit(event);
        com.hbm.hashup.integrations.IntegratedTweaks.postInit(event);
    }

    @Mod.EventHandler
    public void loadComplete(FMLLoadCompleteEvent event) {
        com.hbm.hashup.integrations.IntegratedTweaks.loadComplete(event);
    }

    @Mod.EventHandler
    public void serverAboutToStart(FMLServerAboutToStartEvent event) {
        com.hbm.hashup.integrations.IntegratedTweaks.onServerAboutToStart(event);
    }

    @Mod.EventHandler
    public void serverStarting(FMLServerStartingEvent event) {
        proxy.serverStarting(event);
        com.hbm.hashup.integrations.IntegratedTweaks.onServerStarting(event);
    }

    @Mod.EventHandler
    public void serverStarted(FMLServerStartedEvent event) {
        com.hbm.hashup.integrations.IntegratedTweaks.onServerStarted(event);
    }

    @Mod.EventHandler
    public void serverStopping(FMLServerStoppingEvent event) {
        com.hbm.hashup.integrations.IntegratedTweaks.onServerStopping(event);
    }

    @Mod.EventHandler
    public void serverStopped(FMLServerStoppedEvent event) {
        com.hbm.hashup.integrations.IntegratedTweaks.onServerStopped(event);
    }
}

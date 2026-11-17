package com.hbm.hashup;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.SidedProxy;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPostInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.event.FMLServerStartingEvent;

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
    acceptedMinecraftVersions = "[1.7.10]")
public class HashUP {

    public static final String MODID = "hbmhashup";
    public static final String NAME = "HBM-HashUP";
    public static final Logger LOG = LogManager.getLogger(MODID);

    @SidedProxy(clientSide = "com.hbm.hashup.ClientProxy", serverSide = "com.hbm.hashup.CommonProxy")
    public static CommonProxy proxy;

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        Config.synchronizeConfiguration(event.getSuggestedConfigurationFile());
        proxy.preInit(event);
        LOG.info("HBM-HashUP {} loaded alongside Hbm's Nuclear Tech", Tags.VERSION);
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        proxy.init(event);
    }

    @Mod.EventHandler
    public void postInit(FMLPostInitializationEvent event) {
        proxy.postInit(event);
    }

    @Mod.EventHandler
    public void serverStarting(FMLServerStartingEvent event) {
        proxy.serverStarting(event);
    }
}

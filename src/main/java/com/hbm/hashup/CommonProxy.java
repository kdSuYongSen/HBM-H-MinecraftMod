package com.hbm.hashup;

import com.hbm.hashup.world.ChunkPreGenerator;
import com.kdsys.reactionindustry.world.ChunkPreloader;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPostInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.event.FMLServerStartingEvent;

public class CommonProxy {

    public void preInit(FMLPreInitializationEvent event) {
        // 历史产物（旧版 HBM 中已移除的方块）：开关开启时注册，需重启生效
        com.hbm.hashup.legacy.LegacyContent.register();
        // 旧版聚变堆（17×5×17 多结构）
        com.hbm.hashup.legacy.fusion.FusionContent.register();
        // 旧版 ITER 聚变反应堆（X5523 被移除的那台，单独一套）
        com.hbm.hashup.legacy.iter.IterContent.register();
        // 卫星操作接口（X5768 被删掉的原版物品）
        com.hbm.hashup.satellite.SatelliteContent.register();
        // 移动光源（手持照明灯）
        com.hbm.hashup.light.PortableLightContent.register();
        // Space 内容：先读配置（维度/群系 ID、天体开关），再注册流体/方块/物品
        loadSpaceConfig(event);
        com.hbm.hashup.space.content.SpaceContent.register();
        // 天体表（太阳系结构 + 各星球默认特性）：维度/重力/大气都从这张表取
        com.hbm.hashup.space.dim.SolarSystem.init();
        // Space 新增生物（P5）：id 700 起，渲染在客户端代理里绑
        com.hbm.hashup.space.content.SpaceEntities.register();
        // 卫星面板的遥测通道（面板打开时向服务端要一次数据）
        com.hbm.hashup.satellite.net.SatNetwork.init();
        // Space 内容的网络通道（传送器链接器）
        com.hbm.hashup.space.net.SpaceNetwork.init();
        // Space 的区块票据恢复（传送器落地时会强制加载目标区块）
        net.minecraftforge.common.ForgeChunkManager.setForcedChunkLoadingCallback(
            HashUP.instance,
            new net.minecraftforge.common.ForgeChunkManager.LoadingCallback() {
                @Override
                public void ticketsLoaded(java.util.List<net.minecraftforge.common.ForgeChunkManager.Ticket> tickets, net.minecraft.world.World world) {
                    for (net.minecraftforge.common.ForgeChunkManager.Ticket ticket : tickets) {
                        com.hbm.hashup.space.main.ChunkLoaderManager.loadTicket(world, ticket);
                    }
                }
            });
        // 历史机器的通用 GUI（容器 + 界面）
        cpw.mods.fml.common.network.NetworkRegistry.INSTANCE
            .registerGuiHandler(HashUP.instance, new com.hbm.hashup.legacy.HashUPGuiHandler());
    }

    /**
     * Space 部分的配置单独放 {@code hbmhashup-space.cfg}，不与 HBM 本体的 hbm.cfg 混在一起：
     * 上游把天体开关写在 {@code GeneralConfig}、维度/群系 ID 写在 {@code SpaceConfig}，
     * 这里分别读进 {@code SpaceConfig} 与 {@code SpaceGeneralOptions}。
     */
    private void loadSpaceConfig(FMLPreInitializationEvent event) {
        java.io.File dir = event.getSuggestedConfigurationFile().getParentFile();
        net.minecraftforge.common.config.Configuration cfg =
            new net.minecraftforge.common.config.Configuration(new java.io.File(dir, "hbmhashup-space.cfg"));
        try {
            cfg.load();
            com.hbm.hashup.space.config.SpaceConfig.loadFromConfig(cfg);
            com.hbm.hashup.space.content.SpaceGeneralOptions.loadFromConfig(cfg);
        } catch (RuntimeException e) {
            // BiomeCollisionException 会从这里冒出来：群系 ID 冲突时必须让玩家看到明确提示
            HashUP.LOG.error("[space] 配置读取失败", e);
            throw e;
        } finally {
            if (cfg.hasChanged()) {
                cfg.save();
            }
        }
    }

    public void init(FMLInitializationEvent event) {
        // Space 维度：目前只注册已移植完成的星球（月球），其余随进度补
        com.hbm.hashup.space.world.PlanetGen.init();
        // 区块预加载在服务端的 ServerTickEvent 上分帧执行，客户端与专用服务器都需要注册。
        FMLCommonHandler.instance().bus().register(new ChunkPreloader());
        HashUP.LOG.info("[preload] chunk preloader registered (radius={} chunks)",
            com.kdsys.reactionindustry.config.RIOptions.chunkPreloadRadius());

        // 强制/提前生成区块：WorldEvent.Load 走 Forge 总线，TickEvent 走 FML 总线，
        // 1.7.10 这两条总线是分开的，所以同一个实例要各注册一次。
        ChunkPreGenerator preGenerator = new ChunkPreGenerator();
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(preGenerator);
        FMLCommonHandler.instance().bus().register(preGenerator);
    }

    public void postInit(FMLPostInitializationEvent event) {
        // 配方放到 postInit：此时 HBM 的物品才全部注册完毕（preInit 取 ingot_euphemium 会拿到 null）
        com.hbm.hashup.legacy.LegacyContent.registerRecipes();
        com.hbm.hashup.satellite.SatelliteContent.registerRecipes();
        com.hbm.hashup.light.PortableLightContent.registerRecipes();
        com.hbm.hashup.legacy.fusion.FusionContent.registerRecipes();
        com.hbm.hashup.legacy.iter.IterContent.registerRecipes();
        // NEI 配方页：类里直接引用 NEI 类型，所以只有「装了 NEI 的客户端」才碰它
        if (cpw.mods.fml.common.Loader.isModLoaded("NotEnoughItems")
            && FMLCommonHandler.instance().getSide().isClient()) {
            com.hbm.hashup.legacy.iter.nei.IterNeiIntegration.register();
        }
    }

    public void serverStarting(FMLServerStartingEvent event) {}

    /** 客户端打开指令手册；服务端无操作。 */
    public void openManual() {}
}

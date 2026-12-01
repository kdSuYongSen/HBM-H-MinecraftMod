package com.hbm.hashup;

import com.hbm.hashup.audio.AudioDeviceFixer;
import com.hbm.hashup.audio.AudioReloadGuiHandler;
import com.hbm.hashup.content.HiddenContentRestorer;
import com.hbm.hashup.gui.StartupNoticeHandler;
import com.hbm.hashup.optifine.OptiFineProfileHandler;
import com.hbm.hashup.view.ViewDistanceManager;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.common.MinecraftForge;

import cpw.mods.fml.common.event.FMLPostInitializationEvent;

public class ClientProxy extends CommonProxy {

    @Override
    public void openManual() {
        net.minecraft.client.Minecraft.getMinecraft()
            .displayGuiScreen(new com.hbm.hashup.legacy.GuiLegacyManual());
    }


    @Override
    public void preInit(FMLPreInitializationEvent event) {
        super.preInit(event);

        // 调试用语言补丁探针（仅 debugLogging=true 时输出，不影响正常游玩）
        FMLCommonHandler.instance().bus().register(new LanguagePatchProbe());

        // 音频设备热插拔修复：只在客户端注册（AudioDeviceFixer 标注了 @SideOnly(CLIENT)）
        if (Config.audioFixEnabled) {
            FMLCommonHandler.instance()
                .bus()
                .register(new AudioDeviceFixer());
            // GuiScreenEvent 走 Forge 事件总线，不是 FML bus
            AudioReloadGuiHandler.register();
            HashUP.LOG.info("[audio] device hot-plug fixer + options-screen reload button registered");
        }

        // 进入主菜单时弹出一次功能提示（可滚动的更新说明）：GuiOpenEvent 走 Forge 事件总线
        MinecraftForge.EVENT_BUS.register(new StartupNoticeHandler());
        // 仅当存在 config/hbmhashup/notice-shot.txt 时启用：自动截提示页三张图用于 UI 送审
        if (com.hbm.hashup.gui.NoticeShotTest.requested()) {
            com.hbm.hashup.gui.NoticeShotTest.register();
        }

        // 移动光源：每 tick 扫一遍谁手里拿着灯，供光照 Mixin 查询
        FMLCommonHandler.instance().bus().register(new com.hbm.hashup.light.PortableLightTracker());

        // 检测到 OptiFine 时，启动后延迟套用性能向设置（一次性，版本号控制）
        FMLCommonHandler.instance().bus().register(new OptiFineProfileHandler());
        // 提前初始化 FastMath，避免第一次渲染时才读配置
        com.hbm.hashup.perf.FastMath.refresh();

        // Space 内容的客户端渲染绑定（大气工程机器等）
        com.hbm.hashup.space.client.SpaceClientContent.register();

        // 聚变堆等离子：自定义渲染（双层发光 + 脉动）。渲染 ID 必须在注册前分配，
        // 方块那边通过 FusionRenderIds 读同一个值。
        com.hbm.hashup.legacy.fusion.FusionRenderIds.plasma = cpw.mods.fml.client.registry.RenderingRegistry
            .getNextAvailableRenderId();
        cpw.mods.fml.client.registry.RenderingRegistry
            .registerBlockHandler(new com.hbm.hashup.legacy.fusion.client.RenderLegacyFusionPlasma());
        HashUP.LOG.info(
            "[fusion] 等离子自定义渲染已注册 (renderId={})",
            com.hbm.hashup.legacy.fusion.FusionRenderIds.plasma);

        // 聚变堆 3D 全息预览（投影器右键开关，走 TE 同步）
        cpw.mods.fml.client.registry.ClientRegistry.bindTileEntitySpecialRenderer(
            com.hbm.hashup.legacy.fusion.TileEntityLegacyFusion.class,
            new com.hbm.hashup.legacy.fusion.client.RenderLegacyFusionHologram());
        HashUP.LOG.info("[fusion] 全息预览渲染器已注册");

        // ITER 等离子加热器：复用 ITER 模型里的 Microwave 段
        cpw.mods.fml.client.registry.ClientRegistry.bindTileEntitySpecialRenderer(
            com.hbm.hashup.legacy.iter.TileEntityPlasmaHeater.class,
            new com.hbm.hashup.legacy.iter.client.RenderPlasmaHeater());
        HashUP.LOG.info("[iter] 等离子加热器渲染器已注册");

        // ITER 控制器的物品形态：缩小版 3D 模型（门类同款 ItemRenderBase）
        net.minecraftforge.client.MinecraftForgeClient.registerItemRenderer(
            net.minecraft.item.Item.getItemFromBlock(com.hbm.hashup.legacy.iter.IterContent.machine),
            new com.hbm.hashup.legacy.iter.client.ItemRenderIter());
        net.minecraftforge.client.MinecraftForgeClient.registerItemRenderer(
            net.minecraft.item.Item.getItemFromBlock(com.hbm.hashup.legacy.iter.IterContent.plasmaHeater),
            new com.hbm.hashup.legacy.iter.client.ItemRenderPlasmaHeater());
        HashUP.LOG.info("[iter] 控制器 / 加热器物品渲染器已注册");

        // ITER 本体：整台机器都是模型（壳体方块不可见），转子角度按 TE 插值
        cpw.mods.fml.client.registry.ClientRegistry.bindTileEntitySpecialRenderer(
            com.hbm.hashup.legacy.iter.TileEntityIter.class,
            new com.hbm.hashup.legacy.iter.client.RenderIter());
        HashUP.LOG.info("[iter] 反应堆本体渲染器已注册");

        // ITER 结构核心：15×15×5 壳体的 3D 全息预览（和旧聚变堆同一套 SmallBlockPronter）
        cpw.mods.fml.client.registry.ClientRegistry.bindTileEntitySpecialRenderer(
            com.hbm.hashup.legacy.iter.TileEntityIterStruct.class,
            new com.hbm.hashup.legacy.iter.client.RenderIterHologram());
        HashUP.LOG.info("[iter] 结构核心全息预览渲染器已注册");

        // 背包整理（Inventory Tweaks 移植）：按键、tick、拾取事件在这里挂上，
        // 引擎实例在 init 阶段创建（那时资源包已就绪，能解出默认配置与分类树）
        com.hbm.hashup.invtweaks.HashUPInvTweaks.prepare();
    }

    @Override
    public void init(cpw.mods.fml.common.event.FMLInitializationEvent event) {
        super.init(event);
        com.hbm.hashup.invtweaks.HashUPInvTweaks.init();
    }

    @Override
    public void postInit(FMLPostInitializationEvent event) {
        super.postInit(event);
        // 初次启动时把超视距配置同步到原版区块视距，避免 Mixin 生效但视锥未覆盖
        ViewDistanceManager.apply();

        // 按配置把 HBM 隐藏的方块/物品重新放回创造模式标签页（需重启游戏切换开关）
        HiddenContentRestorer.applyIfEnabled();
    }
}

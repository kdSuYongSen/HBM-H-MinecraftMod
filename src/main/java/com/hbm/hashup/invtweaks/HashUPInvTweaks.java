package com.hbm.hashup.invtweaks;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

import com.hbm.hashup.HashUP;

/**
 * 背包整理模块的引导类（替代上游的 {@code InvTweaksMod} + {@code ForgeClientTick}）。
 *
 * <p>上游是一个独立 mod：自带 {@code @Mod}、coremod（{@code ContainerTransformer}）、
 * 自建网络频道、自己的 GUI 工厂。本移植把这些都去掉，只保留纯客户端的整理引擎，
 * 由本模组的客户端代理在合适的生命周期节点调用：
 * <ul>
 *   <li>{@link #prepare()} —— preInit：路径初始化、按键注册、tick 与事件注册；</li>
 *   <li>{@link #init()} —— init：创建引擎实例（此时资源包已就绪，可以解出默认配置/分类树）。</li>
 * </ul>
 */
@SideOnly(Side.CLIENT)
public final class HashUPInvTweaks {

    private HashUPInvTweaks() {}

    private static InvTweaks core;
    private static boolean prepared;
    private static boolean initFailed;
    private static boolean yielded;
    private static boolean loggedModList;

    /** 原版 Inventory Tweaks 的 modid。 */
    private static final String STANDALONE_MODID = "inventorytweaks";

    /** 是否检测到独立版 Inventory Tweaks。 */
    public static boolean standalonePresent() {
        try {
            return Loader.isModLoaded(STANDALONE_MODID);
        } catch (Throwable t) {
            return false;
        }
    }

    /** 模块是否真正在工作（开关打开、没被独立版顶掉、初始化成功）。 */
    public static boolean isActive() {
        return core != null && !yielded && !initFailed;
    }

    public static InvTweaks core() {
        return core;
    }

    // ------------------------------------------------------------------ lifecycle

    public static void prepare() {
        if (prepared) return;
        prepared = true;

        if (!InvTweaksOptions.enabled) {
            HashUP.LOG.info("[invtweaks] disabled by config (inventory_sorting.enabled=false)");
            return;
        }
        if (InvTweaksOptions.yieldToStandalone && standalonePresent()) {
            yielded = true;
            HashUP.LOG.warn(
                "[invtweaks] 检测到独立的 Inventory Tweaks（modid=inventorytweaks），本模块整体让位，"
                    + "避免 R 键双触发与同一次整理跑两遍。把 inventory_sorting.yieldToStandalone 设为 false 可强制启用。");
            return;
        }

        InvTweaksConst.initDirs();

        try {
            // 上游在自己的 preInit 里把 mod 日志器塞给 InvTweaks.log，这里换成本模组的
            InvTweaks.log = HashUP.LOG;
            SortKeys.register();
            if (InvTweaksSelfTest.requested()) {
                InvTweaksSelfTest.register();
            }
            if (InvTweaksMiddleClickTest.requested()) {
                InvTweaksMiddleClickTest.register();
            }
            FMLCommonHandler.instance()
                .bus()
                .register(new TickHandler());
            HashUP.LOG.info("[invtweaks] 背包整理模块已准备（sort key = R，可在控制里改）");
        } catch (Throwable t) {
            initFailed = true;
            HashUP.LOG.error("[invtweaks] 初始化失败，模块停用", t);
        }
    }

    public static void init() {
        if (!InvTweaksOptions.enabled || yielded || initFailed) return;
        if (core != null) return;
        try {
            Minecraft mc = Minecraft.getMinecraft();
            core = new InvTweaks(mc);
            // 拾取后整理（上游 enableSortingOnPickup 打开时才有意义）
            net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(new PickupHandler());
            HashUP.LOG.info("[invtweaks] 整理引擎已初始化，配置目录 {}", InvTweaksConst.MINECRAFT_CONFIG_DIR);
        } catch (Throwable t) {
            initFailed = true;
            HashUP.LOG.error("[invtweaks] 整理引擎初始化失败，模块停用", t);
        }
    }

    /** 打开整理设置界面（供本模组设置界面 / ModList 调用）。 */
    public static void openSettings(GuiScreen parent) {
        Minecraft mc = Minecraft.getMinecraft();
        if (isActive()) {
            mc.displayGuiScreen(new InvTweaksGuiSettings(mc, parent, InvTweaks.getConfigManager().getConfig()));
        } else {
            mc.displayGuiScreen(
                new InvTweaksGuiModNotWorking(mc, parent, InvTweaks.getConfigManager() == null ? null : InvTweaks.getConfigManager().getConfig()));
        }
    }

    /** 首次进入世界时把容器类的识别结果打一遍，方便排查 modded 容器识别问题。 */
    public static void logContainerSummaryOnce() {
        if (loggedModList) return;
        loggedModList = true;
        HashUP.LOG.info(
            "[invtweaks] ready: standalone={} middleClick={} copyPriority={}",
            standalonePresent(),
            InvTweaksOptions.middleClickSort,
            InvTweaksOptions.middleClickCopyPriority);
    }

    // ------------------------------------------------------------------ handlers

    /** FML 的 ASMEventHandler 通过反射调用监听器，内部类必须是 public，否则 IllegalAccessError 直接崩游戏。 */
    @SideOnly(Side.CLIENT)
    public static final class TickHandler {

        @SubscribeEvent
        public void onTick(TickEvent.ClientTickEvent tick) {
            if (tick.phase != TickEvent.Phase.START) return;
            if (!isActive()) return;
            Minecraft mc = Minecraft.getMinecraft();
            if (mc.theWorld == null) return;

            try {
                if (mc.currentScreen != null) {
                    core.onTickInGUI(mc.currentScreen);
                } else {
                    core.onTickInGame();
                }
            } catch (Throwable t) {
                // 上游把异常直接抛给 FML，会把整局游戏打断；这里降级为记录一次并停用，
                // 避免一个 modded 容器的边界情况毁掉存档
                initFailed = true;
                HashUP.LOG.error("[invtweaks] 运行期异常，模块停用以免影响游戏", t);
            }
        }
    }

    @SideOnly(Side.CLIENT)
    public static final class PickupHandler {

        @SubscribeEvent
        public void onPickup(cpw.mods.fml.common.gameevent.PlayerEvent.ItemPickupEvent event) {
            if (core != null) core.setItemPickupPending(true);
        }
    }
}

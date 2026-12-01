package com.hbm.hashup.gui;

import java.io.File;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.util.ScreenShotHelper;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

import com.hbm.hashup.HashUP;

/**
 * 启动提示页（更新说明）的滚动窗口自检 + 截图。
 *
 * <p>启用：存在 {@code config/hbmhashup/notice-shot.txt}。启动后等主菜单弹出提示页，
 * 依次截「页首 / 滚到中间 / 滚到页尾」三张图，并断言：内容确实超出一屏（{@code maxScroll > 0}）、
 * 滚动被正确夹紧（不会滚过头）。跑完退出游戏。</p>
 */
@SideOnly(Side.CLIENT)
public final class NoticeShotTest {

    private static final int WAIT_LIMIT = 2400;

    private static int ticks = 0;
    private static int step = 0;
    private static boolean done = false;

    private NoticeShotTest() {}

    public static boolean requested() {
        if (Boolean.getBoolean("hashup.notice.shot")) return true;
        // 在 preInit 里被调用，此时 InvTweaksConst 的路径还没初始化，直接用 mcDataDir
        Minecraft mc = Minecraft.getMinecraft();
        if (mc == null || mc.mcDataDir == null) return false;
        return new File(mc.mcDataDir, "config/hbmhashup/notice-shot.txt").isFile();
    }

    public static void register() {
        FMLCommonHandler.instance()
            .bus()
            .register(new Handler());
        HashUP.LOG.warn("[notice/shot] 提示页滚动自检已启用");
    }

    @SideOnly(Side.CLIENT)
    public static final class Handler {

        @SubscribeEvent
        public void onTick(TickEvent.ClientTickEvent event) {
            if (event.phase != TickEvent.Phase.END || done) return;
            Minecraft mc = Minecraft.getMinecraft();
            ticks++;

            if (!(mc.currentScreen instanceof GuiHashUPNotice)) {
                if (ticks > WAIT_LIMIT) {
                    HashUP.LOG.error("[notice/shot] 等待提示页超时，当前界面 {}", mc.currentScreen);
                    finish(mc);
                }
                return;
            }

            GuiHashUPNotice notice = (GuiHashUPNotice) mc.currentScreen;
            // 每步之间隔几帧：截图抓的是当前 framebuffer，同一 tick 连拍三张会得到三张一样的图
            if (ticks < 40) return;

            switch (step) {
                case 0:
                    if (ticks < 40) return;
                    HashUP.LOG.info(
                        "[notice/shot] maxScroll={} scroll={}",
                        notice.getMaxScroll(),
                        notice.getScroll());
                    shot(mc, "hashup-notice-1-top.png");
                    // 先滚动，等若干帧让 framebuffer 重绘，再截下一张
                    notice.scrollBy(7);
                    step = 1;
                    ticks = 0;
                    break;
                case 1:
                    if (ticks < 12) return;
                    shot(mc, "hashup-notice-2-scrolled.png");
                    notice.scrollBy(100000);
                    step = 2;
                    ticks = 0;
                    break;
                case 2:
                    if (ticks < 12) return;
                    shot(mc, "hashup-notice-3-bottom.png");
                    step = 3;
                    ticks = 0;
                    break;
                default:
                    boolean clamped = notice.getScroll() == notice.getMaxScroll();
                    HashUP.LOG.info(
                        "[notice/shot] 滚到底 scroll={} maxScroll={} 夹紧={}",
                        notice.getScroll(),
                        notice.getMaxScroll(),
                        clamped);
                    HashUP.LOG.info(
                        "[notice/shot] RESULT overflow={} clamped={}",
                        notice.getMaxScroll() > 0,
                        clamped);
                    finish(mc);
                    break;
            }
        }
    }

    private static void shot(Minecraft mc, String name) {
        try {
            ScreenShotHelper.saveScreenshot(mc.mcDataDir, name, mc.displayWidth, mc.displayHeight, mc.getFramebuffer());
            HashUP.LOG.info("[notice/shot] 截图 {}", name);
        } catch (Throwable t) {
            HashUP.LOG.warn("[notice/shot] 截图失败 {}", name, t);
        }
    }

    private static void finish(Minecraft mc) {
        done = true;
        try {
            mc.shutdown();
        } catch (Throwable ignored) {
            // 要退出了
        }
    }

    /** 便于别处复用：把当前界面换成提示页（不经过主菜单事件）。 */
    public static void openNow(GuiScreen parent) {
        Minecraft.getMinecraft()
            .displayGuiScreen(new GuiHashUPNotice(parent));
    }
}

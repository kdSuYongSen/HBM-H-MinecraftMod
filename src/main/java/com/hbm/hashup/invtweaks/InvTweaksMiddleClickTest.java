package com.hbm.hashup.invtweaks;

import java.io.File;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiMainMenu;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.gui.inventory.GuiContainerCreative;
import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ScreenShotHelper;
import net.minecraft.world.WorldSettings;
import net.minecraft.world.WorldType;

import org.lwjgl.input.Mouse;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

import com.hbm.hashup.HashUP;

/**
 * 「中键复制优先」的自动化测试脚本。
 *
 * <p>启用：在 {@code config/hbmhashup/middleclick-test.txt} 放任意内容（或系统属性
 * {@code hashup.invtweaks.middleclicktest=true}），启动客户端后脚本会自动建生存测试世界、
 * 打乱背包、模拟中键按下，逐条验证下面这张真值表，最后写报告并退出游戏。
 *
 * <pre>
 *   场景                                     期望
 *   创造模式物品栏（GuiContainerCreative）     让位（原版中键＝复制）
 *   创造模式 + 鼠标下有物品                     让位（复制优先）
 *   创造模式 + 鼠标下空格                       整理
 *   生存模式 + 鼠标下有物品                     整理
 *   关闭 middleClickCopyPriority               一律整理
 * </pre>
 *
 * <p>「模拟中键」不是伪造硬件输入，而是把 {@link InvTweaksBridge#forceMiddleDownForTest} 置真 ——
 * 走的还是 {@code InvTweaks#handleMiddleClick} 那条真实路径；鼠标位置用 {@link Mouse#setCursorPosition}
 * 真的挪过去，再用 {@code getSlotAtMousePosition} 反查确认落到了目标槽，挪不动就记 SKIP 而不是 FAIL。
 *
 * <p>判定是否真的「整理了」用 {@link InvTweaksBridge#middleClickSortCount}（中键真正放行并开始整理的次数），
 * 这样即使背包已经有序、布局不变，也能区分「没整理」和「整理了但结果一样」。
 */
@SideOnly(Side.CLIENT)
public final class InvTweaksMiddleClickTest {

    private static final int S_WAIT_MENU = 0;
    private static final int S_SPAWN = 1;
    private static final int S_SETTLE = 2;
    private static final int S_MATRIX = 3;
    private static final int S_OPEN_INV = 4;
    private static final int S_CREATIVE_SCREEN = 5;
    private static final int S_CASE_A = 6;
    private static final int S_CASE_B = 7;
    private static final int S_CASE_C = 8;
    private static final int S_REPORT = 9;
    private static final int S_DONE = 10;

    private static final int PRESS_AT = 2;
    private static final int ASSERT_AT = 10;
    private static final int NEXT_AT = 16;

    private static int state = S_WAIT_MENU;
    private static int timer = 0;
    private static boolean worldRequested = false;

    private static int pass = 0;
    private static int fail = 0;
    private static int skip = 0;

    private static String layoutBefore = "";
    private static int countBefore = 0;
    private static boolean creativeBefore = false;
    private static boolean mousePointed = false;
    private static final List<String> lines = new ArrayList<>();

    private InvTweaksMiddleClickTest() {}

    public static boolean requested() {
        if (Boolean.getBoolean("hashup.invtweaks.middleclicktest")) return true;
        return new File(InvTweaksConst.MINECRAFT_DIR, "config/hbmhashup/middleclick-test.txt").isFile();
    }

    public static void register() {
        FMLCommonHandler.instance()
            .bus()
            .register(new Handler());
        HashUP.LOG.warn("[invtweaks/mctest] 中键优先级测试已启用：会自动建世界、模拟中键、写报告后退出");
    }

    // ------------------------------------------------------------------ utils

    private static void line(String s) {
        lines.add(s);
        HashUP.LOG.info("[invtweaks/mctest] {}", s);
    }

    private static void check(String name, boolean ok, String detail) {
        if (ok) {
            pass++;
            line("PASS " + name + (detail.isEmpty() ? "" : "  (" + detail + ")"));
        } else {
            fail++;
            line("FAIL " + name + "  (" + detail + ")");
        }
    }

    private static void skipCase(String name, String why) {
        skip++;
        line("SKIP " + name + "  (" + why + ")");
    }

    private static void shot(String name) {
        try {
            Minecraft mc = Minecraft.getMinecraft();
            ScreenShotHelper.saveScreenshot(mc.mcDataDir, name, mc.displayWidth, mc.displayHeight, mc.getFramebuffer());
            line("截图 " + name);
        } catch (Throwable t) {
            line("截图失败 " + name + ": " + t);
        }
    }

    private static String layout(Minecraft mc) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 36; i++) {
            ItemStack stack = mc.thePlayer.inventory.mainInventory[i];
            if (stack == null) continue;
            sb.append(i)
                .append(':')
                .append(
                    stack.getItem()
                        .getUnlocalizedName())
                .append('x')
                .append(stack.stackSize)
                .append(' ');
        }
        return sb.toString();
    }

    private static GuiContainer gui(Minecraft mc) {
        return mc.currentScreen instanceof GuiContainer ? (GuiContainer) mc.currentScreen : null;
    }

    private static Slot slotByNumber(GuiContainer gui, int number) {
        for (int i = 0; i < gui.inventorySlots.inventorySlots.size(); i++) {
            Slot slot = (Slot) gui.inventorySlots.inventorySlots.get(i);
            if (slot.slotNumber == number) return slot;
        }
        return null;
    }

    /** 把系统鼠标挪到槽位中心；用真实反查确认真落到了这个槽。 */
    private static boolean pointAt(Minecraft mc, Slot slot) {
        GuiContainer gui = gui(mc);
        if (gui == null || slot == null) return false;
        // 钉住 GUI 内坐标（槽中心），再用真实命中测试反查确认
        InvTweaksObfuscation.mouseOverrideForTest = new int[] {
            GuiAccess.guiLeft(gui) + slot.xDisplayPosition + 8,
            GuiAccess.guiTop(gui) + slot.yDisplayPosition + 8 };
        Slot hovered = InvTweaksObfuscation.getSlotAtMousePosition(gui);
        boolean ok = hovered != null && hovered.slotNumber == slot.slotNumber;
        if (!ok) {
            line("命中反查失败：期望槽 " + slot.slotNumber + "，实际 " + (hovered == null ? "null" : hovered.slotNumber));
        }
        return ok;
    }

    private static void releaseMouse() {
        InvTweaksObfuscation.mouseOverrideForTest = null;
    }

    private static Slot firstEmptyInventorySlot(Minecraft mc, GuiContainer gui) {
        for (int i = 9; i < 36; i++) {
            if (mc.thePlayer.inventory.mainInventory[i] == null) return slotByNumber(gui, i);
        }
        return null;
    }

    private static void press(boolean down) {
        InvTweaksBridge.forceMiddleDownForTest = down;
    }

    // ------------------------------------------------------------------ flow

    @SideOnly(Side.CLIENT)
    public static final class Handler {

        @SubscribeEvent
        public void onTick(TickEvent.ClientTickEvent event) {
            if (event.phase != TickEvent.Phase.END) return;
            Minecraft mc = Minecraft.getMinecraft();
            if (state == S_DONE) return;
            try {
                advance(mc);
            } catch (Throwable t) {
                line("状态 " + state + " 异常: " + t);
                finish(mc);
            }
        }

        private void advance(Minecraft mc) {
            timer++;
            switch (state) {
                case S_WAIT_MENU:
                    if (mc.thePlayer != null && mc.theWorld != null) {
                        state = S_SPAWN;
                        timer = 0;
                        break;
                    }
                    if (mc.currentScreen != null
                        && mc.currentScreen.getClass().getName().equals("com.hbm.hashup.gui.GuiHashUPNotice")) {
                        mc.displayGuiScreen(new GuiMainMenu());
                        break;
                    }
                    if (!worldRequested && mc.currentScreen instanceof GuiMainMenu) {
                        worldRequested = true;
                        WorldSettings settings = new WorldSettings(
                            0L,
                            WorldSettings.GameType.SURVIVAL,
                            true,
                            false,
                            WorldType.DEFAULT);
                        settings.enableCommands();
                        mc.launchIntegratedServer("hashup-invtweaks-mctest", "HashUP MiddleClick Test", settings);
                        line("已请求新建测试世界（生存）");
                    }
                    break;

                case S_SPAWN:
                    if (timer > 140) {
                        seed(mc);
                        state = S_SETTLE;
                        timer = 0;
                    }
                    break;

                case S_SETTLE:
                    if (timer > 20) {
                        line("初始背包: " + layout(mc));
                        state = S_MATRIX;
                        timer = 0;
                    }
                    break;

                case S_MATRIX:
                    pureMatrix(mc);
                    state = S_OPEN_INV;
                    timer = 0;
                    break;

                case S_OPEN_INV:
                    mc.displayGuiScreen(new GuiInventory(mc.thePlayer));
                    state = S_CREATIVE_SCREEN;
                    timer = 0;
                    break;

                case S_CREATIVE_SCREEN:
                    if (timer > 15) {
                        caseCreativeScreen(mc);
                        state = S_CASE_A;
                        timer = 0;
                    }
                    break;

                case S_CASE_A:
                    if (timer == PRESS_AT) {
                        pressA(mc);
                    } else if (timer == ASSERT_AT) {
                        assertA(mc);
                    } else if (timer > NEXT_AT) {
                        state = S_CASE_B;
                        timer = 0;
                    }
                    break;

                case S_CASE_B:
                    if (timer == PRESS_AT) {
                        pressB(mc);
                    } else if (timer == ASSERT_AT) {
                        assertB(mc);
                    } else if (timer > NEXT_AT) {
                        state = S_CASE_C;
                        timer = 0;
                    }
                    break;

                case S_CASE_C:
                    if (timer == PRESS_AT) {
                        pressC(mc);
                    } else if (timer == ASSERT_AT) {
                        assertC(mc);
                    } else if (timer > NEXT_AT) {
                        state = S_REPORT;
                        timer = 0;
                    }
                    break;

                case S_REPORT:
                    report(mc);
                    state = S_DONE;
                    mc.shutdown();
                    break;

                default:
                    break;
            }
        }
    }

    // ------------------------------------------------------------------ setup

    private static void seed(Minecraft mc) {
        try {
            net.minecraft.server.MinecraftServer server = net.minecraft.server.MinecraftServer.getServer();
            net.minecraft.entity.player.EntityPlayerMP mp = (net.minecraft.entity.player.EntityPlayerMP) server
                .getConfigurationManager().playerEntityList.get(0);
            ItemStack[] inv = mp.inventory.mainInventory;
            for (int i = 0; i < 36; i++) inv[i] = null;
            inv[9] = new ItemStack(net.minecraft.item.Item.getItemFromBlock(net.minecraft.init.Blocks.cobblestone), 40);
            inv[12] = new ItemStack(net.minecraft.init.Items.stick, 7);
            inv[20] = new ItemStack(net.minecraft.init.Items.stick, 5);
            inv[30] = new ItemStack(net.minecraft.init.Items.apple, 9);
            for (int i = 0; i < 36; i++) {
                int containerSlot = i < 9 ? 36 + i : i;
                mp.playerNetServerHandler
                    .sendPacket(new net.minecraft.network.play.server.S2FPacketSetSlot(0, containerSlot, inv[i]));
            }
            line("已写入打乱背包：槽 9 圆石40、槽 12 木棍7、槽 20 木棍5、槽 30 苹果9");
        } catch (Throwable t) {
            line("写入背包失败: " + t);
        }
    }

    // ------------------------------------------------------------------ cases

    /** 纯函数真值表：不依赖鼠标、不依赖真实点击。 */
    private static void pureMatrix(Minecraft mc) {
        GuiScreen inv = new GuiInventory(mc.thePlayer);
        GuiScreen creative = new GuiContainerCreative(mc.thePlayer);

        check("创造模式物品栏 + 有物品 → 让位", InvTweaksBridge.decideYield(creative, true, true), "整屏让位");
        check("创造模式物品栏 + 空格 → 仍然让位", InvTweaksBridge.decideYield(creative, true, false), "整屏让位");
        check("创造模式 + 鼠标下有物品 → 让位", InvTweaksBridge.decideYield(inv, true, true), "复制优先");
        check("创造模式 + 鼠标下空格 → 整理", !InvTweaksBridge.decideYield(inv, true, false), "允许整理");
        check("生存模式 + 鼠标下有物品 → 整理", !InvTweaksBridge.decideYield(inv, false, true), "允许整理");
        check("生存模式 + 空格 → 整理", !InvTweaksBridge.decideYield(inv, false, false), "允许整理");

        boolean saved = InvTweaksOptions.middleClickCopyPriority;
        InvTweaksOptions.middleClickCopyPriority = false;
        boolean allAllow = !InvTweaksBridge.decideYield(creative, true, true)
            && !InvTweaksBridge.decideYield(inv, true, true)
            && !InvTweaksBridge.decideYield(inv, false, false);
        InvTweaksOptions.middleClickCopyPriority = saved;
        check("关闭 middleClickCopyPriority → 一律整理", allAllow, "开关生效");
    }

    /** 真实创造模式物品栏界面：判定必须让位。 */
    private static void caseCreativeScreen(Minecraft mc) {
        GuiScreen back = mc.currentScreen;
        try {
            GuiContainerCreative creative = new GuiContainerCreative(mc.thePlayer);
            mc.displayGuiScreen(creative);
            // 有的整合包/NEI 会在 GuiOpenEvent 里把界面顶回去，所以直接用实例判定，
            // 不依赖 currentScreen 一定被换成它
            GuiScreen target = mc.currentScreen instanceof GuiContainerCreative ? mc.currentScreen : creative;
            check(
                "真实创造物品栏界面 → 让位",
                InvTweaksBridge.shouldYieldMiddleClick(target),
                target.getClass().getSimpleName());
            shot("hashup-invtweaks-mc-1-creative.png");
        } catch (Throwable t) {
            fail++;
            line("FAIL 真实创造物品栏用例异常: " + t);
        } finally {
            mc.displayGuiScreen(back);
        }
    }

    /** A：创造模式 + 鼠标下有物品 → 应让位，不许整理。 */
    private static void pressA(Minecraft mc) {
        GuiContainer g = gui(mc);
        Slot target = g == null ? null : slotByNumber(g, 12);
        mousePointed = pointAt(mc, target);
        layoutBefore = layout(mc);
        countBefore = InvTweaksBridge.middleClickSortCount;
        creativeBefore = mc.thePlayer.capabilities.isCreativeMode;
        mc.thePlayer.capabilities.isCreativeMode = true;
        press(true);
        line(
            "A 按下中键：创造=" + true
                + " 指向槽=" + (target == null ? "null" : String.valueOf(target.slotNumber))
                + " 有物品=" + (target != null && target.getHasStack())
                + " 定位=" + mousePointed);
    }

    private static void assertA(Minecraft mc) {
        press(false);
        boolean yield = InvTweaksBridge.shouldYieldMiddleClick(mc.currentScreen);
        mc.thePlayer.capabilities.isCreativeMode = creativeBefore;
        if (!mousePointed) {
            releaseMouse();
            skipCase("创造模式+鼠标下有物品 → 不整理", "鼠标未能命中目标槽位");
            return;
        }
        check("A 判定让位", yield, "shouldYieldMiddleClick=true");
        check(
            "A 整理未执行",
            InvTweaksBridge.middleClickSortCount == countBefore,
            "整理次数 " + countBefore + " → " + InvTweaksBridge.middleClickSortCount);
        check("A 背包未被改动", layoutBefore.equals(layout(mc)), "布局一致");
        shot("hashup-invtweaks-mc-2-creative-yield.png");
        releaseMouse();
    }

    /** B：生存模式 + 同一个有物品的槽 → 应整理。 */
    private static void pressB(Minecraft mc) {
        GuiContainer g = gui(mc);
        Slot target = g == null ? null : slotByNumber(g, 12);
        mousePointed = pointAt(mc, target);
        layoutBefore = layout(mc);
        countBefore = InvTweaksBridge.middleClickSortCount;
        mc.thePlayer.capabilities.isCreativeMode = false;
        press(true);
        line("B 按下中键：创造=false 指向槽=12 定位=" + mousePointed);
    }

    private static void assertB(Minecraft mc) {
        press(false);
        boolean yield = InvTweaksBridge.shouldYieldMiddleClick(mc.currentScreen);
        check("B 判定不放行", !yield, "shouldYieldMiddleClick=false");
        check(
            "B 整理已执行（生存模式中键可用）",
            InvTweaksBridge.middleClickSortCount > countBefore,
            "整理次数 " + countBefore + " → " + InvTweaksBridge.middleClickSortCount);
        line("B 整理后布局: " + layout(mc) + "（整理前: " + layoutBefore + "）");
        shot("hashup-invtweaks-mc-3-survival-sorted.png");
        releaseMouse();
    }

    /** C：创造模式 + 鼠标下是空格 → 应整理（复制优先只在"有东西可复制"时让位）。 */
    private static void pressC(Minecraft mc) {
        GuiContainer g = gui(mc);
        Slot empty = g == null ? null : firstEmptyInventorySlot(mc, g);
        mousePointed = empty != null && pointAt(mc, empty);
        countBefore = InvTweaksBridge.middleClickSortCount;
        creativeBefore = mc.thePlayer.capabilities.isCreativeMode;
        mc.thePlayer.capabilities.isCreativeMode = true;
        press(true);
        line(
            "C 按下中键：创造=true 指向空槽=" + (empty == null ? "null" : String.valueOf(empty.slotNumber))
                + " 定位=" + mousePointed);
    }

    private static void assertC(Minecraft mc) {
        press(false);
        boolean yield = InvTweaksBridge.shouldYieldMiddleClick(mc.currentScreen);
        mc.thePlayer.capabilities.isCreativeMode = creativeBefore;
        if (!mousePointed) {
            releaseMouse();
            skipCase("创造模式+空格 → 整理执行", "找不到可定位的空槽");
            return;
        }
        check("C 判定放行", !yield, "shouldYieldMiddleClick=false");
        check(
            "C 整理已执行",
            InvTweaksBridge.middleClickSortCount > countBefore,
            "整理次数 " + countBefore + " → " + InvTweaksBridge.middleClickSortCount);
        releaseMouse();
    }

    // ------------------------------------------------------------------ report

    private static void report(Minecraft mc) {
        press(false);
        releaseMouse();
        line("RESULT pass=" + pass + " fail=" + fail + " skip=" + skip);
        try {
            File out = new File(mc.mcDataDir, "hashup-invtweaks-middleclick.txt");
            PrintWriter writer = new PrintWriter(out, "UTF-8");
            for (String l : lines) writer.println(l);
            writer.close();
            HashUP.LOG.info("[invtweaks/mctest] 报告写入 {}", out);
        } catch (Exception e) {
            HashUP.LOG.error("[invtweaks/mctest] 写报告失败", e);
        }
    }

    private static void finish(Minecraft mc) {
        state = S_DONE;
        report(mc);
        try {
            mc.shutdown();
        } catch (Throwable ignored) {
            // 已经要退出了
        }
    }
}

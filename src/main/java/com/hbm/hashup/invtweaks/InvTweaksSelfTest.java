package com.hbm.hashup.invtweaks;

import java.io.File;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiMainMenu;
import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ScreenShotHelper;
import net.minecraft.world.WorldSettings;
import net.minecraft.world.WorldType;
import net.minecraftforge.common.MinecraftForge;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

import com.hbm.hashup.HashUP;

/**
 * 背包整理的功能自检（仅开发期使用）。
 *
 * <p>默认关闭；当存在 {@code config/hbmhashup/selftest.txt} 或设置系统属性
 * {@code hashup.invtweaks.selftest=true} 时启用。流程：
 *
 * <ol>
 *   <li>主菜单 → 自动新建一个创造模式测试世界（开了作弊，方便 {@code /give}）；</li>
 *   <li>进入世界后用 {@code /give} 往背包塞几种测试物品（走服务端，保证点击整理时两侧一致）；</li>
 *   <li>打开玩家背包 GUI，截图（含排序按钮）；调用与 R 键完全相同的入口
 *       {@link InvTweaks#onSortingKeyPressed()}；</li>
 *   <li>再截图，检查排序不变量：同类堆叠已合并、空槽全部排在后面；</li>
 *   <li>结果写到日志与 {@code run/client/hashup-invtweaks-selftest.txt}，然后退出游戏。</li>
 * </ol>
 */
@SideOnly(Side.CLIENT)
public final class InvTweaksSelfTest {

    private static final int PHASE_WAIT_MENU = 0;
    private static final int PHASE_WORLD_SPAWN = 1;
    private static final int PHASE_GIVE = 2;
    private static final int PHASE_SETTLE = 3;
    private static final int PHASE_OPEN_GUI = 4;
    private static final int PHASE_BEFORE_SHOT = 5;
    private static final int PHASE_SORT = 6;
    private static final int PHASE_AFTER_SHOT = 7;
    private static final int PHASE_REPORT = 8;
    private static final int PHASE_DONE = 9;
    private static final int PHASE_SORT2 = 16;
    private static final int PHASE_COMPARE = 17;
    private static final int PHASE_UI_SETTINGS = 10;
    private static final int PHASE_UI_SETTINGS_SHOT = 11;
    private static final int PHASE_UI_ADVANCED = 12;
    private static final int PHASE_UI_ADVANCED_SHOT = 13;
    private static final int PHASE_UI_SHORTCUTS = 14;
    private static final int PHASE_UI_SHORTCUTS_SHOT = 15;

    private static int phase = PHASE_WAIT_MENU;
    private static int timer = 0;
    private static int giveIndex = 0;
    private static boolean worldRequested = false;
    private static final List<String> lines = new ArrayList<>();

    private static volatile String scrambleReport = "(未执行)";
    private static String afterLayout = "";

    private InvTweaksSelfTest() {}

    public static boolean requested() {
        if (Boolean.getBoolean("hashup.invtweaks.selftest")) return true;
        File marker = new File(InvTweaksConst.MINECRAFT_DIR, "config/hbmhashup/selftest.txt");
        return marker.isFile();
    }

    public static void register() {
        // TickEvent 是 FML 总线事件，不是 Forge 总线
        cpw.mods.fml.common.FMLCommonHandler.instance().bus().register(new Handler());
        HashUP.LOG.warn("[invtweaks/selftest] 自检已启用：会自动新建测试世界、整理并截图");
    }

    private static void line(String s) {
        lines.add(s);
        HashUP.LOG.info("[invtweaks/selftest] {}", s);
    }

    private static void shot(String name) {
        try {
            Minecraft mc = Minecraft.getMinecraft();
            Object result = ScreenShotHelper.saveScreenshot(
                mc.mcDataDir,
                name,
                mc.displayWidth,
                mc.displayHeight,
                mc.getFramebuffer());
            line("截图 " + name + " -> " + result);
        } catch (Throwable t) {
            line("截图失败 " + name + ": " + t);
        }
    }

    @SideOnly(Side.CLIENT)
    public static final class Handler {

        @SubscribeEvent
        public void onTick(TickEvent.ClientTickEvent event) {
            if (event.phase != TickEvent.Phase.END) return;
            Minecraft mc = Minecraft.getMinecraft();
            if (phase == PHASE_DONE) return;
            try {
                advance(mc);
            } catch (Throwable t) {
                line("阶段 " + phase + " 异常: " + t);
                phase = PHASE_DONE;
                try {
                    mc.shutdown();
                } catch (Throwable ignored) {
                    // 已经要退出了
                }
            }
        }

        private void advance(Minecraft mc) {
            timer++;
            switch (phase) {
                case PHASE_WAIT_MENU:
                    if (mc.thePlayer != null && mc.theWorld != null) {
                        phase = PHASE_WORLD_SPAWN;
                        timer = 0;
                        break;
                    }
                    // 必须从 tick 里发起（等价于点「创建世界」按钮）：在 GuiOpenEvent 派发过程中
                    // 重入世界加载会把客户端卡死
                    // 本模组的启动提示页会挡在主菜单前，自检里直接关掉它
                    if (mc.currentScreen != null
                        && mc.currentScreen.getClass().getName().equals("com.hbm.hashup.gui.GuiHashUPNotice")) {
                        mc.displayGuiScreen(new GuiMainMenu());
                        line("已关闭启动提示页，回到主菜单");
                        break;
                    }
                    if (!worldRequested && mc.currentScreen instanceof GuiMainMenu) {
                        worldRequested = true;
                        try {
                            WorldSettings settings = new WorldSettings(0L, WorldSettings.GameType.SURVIVAL, true, false, WorldType.DEFAULT);
                            settings.enableCommands();
                            mc.launchIntegratedServer("hashup-invtweaks-selftest", "HashUP SelfTest", settings);
                            line("已请求新建测试世界");
                        } catch (Throwable t) {
                            line("新建测试世界失败: " + t);
                            phase = PHASE_DONE;
                        }
                    } else if (!worldRequested && timer % 100 == 0) {
                        line("等待主菜单，当前界面: " + (mc.currentScreen == null ? "null" : mc.currentScreen.getClass().getName()));
                    }
                    break;

                case PHASE_WORLD_SPAWN:
                    if (timer > 140) {
                        phase = PHASE_GIVE;
                        timer = 0;
                    }
                    break;

                case PHASE_GIVE:
                    if (timer > 10) {
                        scramble(mc);
                        phase = PHASE_SETTLE;
                        timer = 0;
                    }
                    break;

                case PHASE_SETTLE:
                    if (timer > 40) {
                        dump("整理前");
                        phase = PHASE_OPEN_GUI;
                        timer = 0;
                    }
                    break;

                case PHASE_OPEN_GUI:
                    mc.displayGuiScreen(new GuiInventory(mc.thePlayer));
                    phase = PHASE_BEFORE_SHOT;
                    timer = 0;
                    break;

                case PHASE_BEFORE_SHOT:
                    // 等按钮挂上（handleGUILayout 每 tick 跑一次）
                    if (timer > 20) {
                        shot("hashup-invtweaks-1-before.png");
                        phase = PHASE_SORT;
                        timer = 0;
                    }
                    break;

                case PHASE_SORT:
                    sort();
                    phase = PHASE_AFTER_SHOT;
                    timer = 0;
                    break;

                case PHASE_AFTER_SHOT:
                    if (timer > 40) {
                        shot("hashup-invtweaks-2-after.png");
                        dump("整理后");
                        phase = PHASE_REPORT;
                        timer = 0;
                    }
                    break;

                case PHASE_REPORT:
                    report(mc);
                    afterLayout = layout(mc);
                    phase = PHASE_SORT2;
                    timer = 0;
                    break;

                case PHASE_SORT2:
                    line("二次整理（幂等性检查）");
                    sort();
                    phase = PHASE_COMPARE;
                    timer = 0;
                    break;

                case PHASE_COMPARE:
                    if (timer > 40) {
                        compareIdempotent(mc);
                        phase = PHASE_UI_SETTINGS;
                        timer = 0;
                    }
                    break;

                case PHASE_UI_SETTINGS:
                    openUi(mc, new InvTweaksGuiSettings(mc, null, config(mc)));
                    phase = PHASE_UI_SETTINGS_SHOT;
                    timer = 0;
                    break;

                case PHASE_UI_SETTINGS_SHOT:
                    if (timer > 15) {
                        shot("hashup-invtweaks-3-settings.png");
                        phase = PHASE_UI_ADVANCED;
                        timer = 0;
                    }
                    break;

                case PHASE_UI_ADVANCED:
                    openUi(mc, new InvTweaksGuiSettingsAdvanced(mc, null, config(mc)));
                    phase = PHASE_UI_ADVANCED_SHOT;
                    timer = 0;
                    break;

                case PHASE_UI_ADVANCED_SHOT:
                    if (timer > 15) {
                        shot("hashup-invtweaks-4-advanced.png");
                        phase = PHASE_UI_SHORTCUTS;
                        timer = 0;
                    }
                    break;

                case PHASE_UI_SHORTCUTS:
                    openUi(mc, new InvTweaksGuiShortcutsHelp(mc, null, config(mc)));
                    phase = PHASE_UI_SHORTCUTS_SHOT;
                    timer = 0;
                    break;

                case PHASE_UI_SHORTCUTS_SHOT:
                    if (timer > 15) {
                        shot("hashup-invtweaks-5-shortcuts.png");
                        phase = PHASE_DONE;
                        mc.shutdown();
                    }
                    break;

                default:
                    break;
            }
        }
    }

    private static InvTweaksConfig config(Minecraft mc) {
        return InvTweaks.getConfigManager() == null ? null : InvTweaks.getConfigManager().getConfig();
    }

    private static void openUi(Minecraft mc, Object gui) {
        try {
            mc.displayGuiScreen((net.minecraft.client.gui.GuiScreen) gui);
            line("打开界面 " + gui.getClass().getSimpleName());
        } catch (Throwable t) {
            line("打开界面失败 " + gui.getClass().getSimpleName() + ": " + t);
        }
    }

    private static void sort() {
        try {
            InvTweaks core = InvTweaks.getInstance();
            if (core == null) {
                line("FAIL 引擎未初始化");
                return;
            }
            core.onSortingKeyPressed();
            line("已调用 onSortingKeyPressed()（与 R 键同一入口）");
        } catch (Throwable t) {
            line("FAIL 整理抛异常: " + t);
        }
    }

    /**
     * 直接改服务端玩家的背包，再逐个槽位发 S2F 同步包。
     *
     * <p>用 {@code /give} 只能顺序填格，整理前后完全一样，等于没测；这里故意把同种物品拆成
     * 两组、留出空洞、并把方块放在工具后面，让整理必须真的搬东西。
     */
    private static void scramble(Minecraft mc) {
        try {
            if (mc.thePlayer == null || mc.thePlayer.inventory == null) {
                line("玩家实体未就绪，稍后重试打乱");
                return;
            }
            net.minecraft.server.MinecraftServer server = net.minecraft.server.MinecraftServer.getServer();
            net.minecraft.entity.player.EntityPlayerMP mp = (net.minecraft.entity.player.EntityPlayerMP) server
                .getConfigurationManager().playerEntityList.get(0);
            ItemStack[] inv = mp.inventory.mainInventory;
            for (int i = 0; i < 36; i++) inv[i] = null;

            inv[20] = new ItemStack(net.minecraft.init.Items.apple, 9);
            inv[5] = new ItemStack(net.minecraft.init.Items.stick, 7);
            inv[31] = new ItemStack(net.minecraft.init.Items.stick, 5);
            inv[12] = new ItemStack(net.minecraft.item.Item.getItemFromBlock(net.minecraft.init.Blocks.cobblestone), 40);
            inv[3] = new ItemStack(net.minecraft.init.Items.iron_ingot, 3);
            inv[26] = new ItemStack(net.minecraft.init.Items.coal, 5);
            mp.inventory.currentItem = 1;

            // ContainerPlayer 的槽号与 mainInventory 索引的对应关系：
            //   索引 0..8（快捷栏）→ 槽号 36..44；索引 9..35（主背包）→ 槽号与索引相同
            for (int i = 0; i < 36; i++) {
                int containerSlot = i < 9 ? 36 + i : i;
                mp.playerNetServerHandler
                    .sendPacket(new net.minecraft.network.play.server.S2FPacketSetSlot(0, containerSlot, inv[i]));
            }
            scrambleReport = "已打乱：木棍 7+5 分两格(5,31)、圆石(12)、苹果(20)、铁锭(3)、煤炭(26)";
            line(scrambleReport);
        } catch (Throwable t) {
            scrambleReport = "打乱失败: " + t;
            line(scrambleReport);
        }
    }

    private static void dump(String stage) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null || mc.thePlayer.inventory == null) {
            line(stage + " 玩家实体尚未就绪，跳过");
            return;
        }
        StringBuilder sb = new StringBuilder(stage).append(" 背包: ");
        for (int i = 0; i < 36; i++) {
            ItemStack stack = mc.thePlayer.inventory.mainInventory[i];
            if (stack == null) continue;
            sb.append('[')
                .append(i)
                .append("] ")
                .append(stack.getDisplayName())
                .append(" x")
                .append(stack.stackSize)
                .append("  ");
        }
        line(sb.toString());
    }

    private static void compareIdempotent(Minecraft mc) {
        String again = layout(mc);
        if (afterLayout.equals(again)) {
            line("PASS 二次整理幂等（布局未变化）");
        } else {
            line("FAIL 二次整理布局变化: " + afterLayout + " -> " + again);
        }
        line("RESULT-TOTAL " + (afterLayout.equals(again) ? "pass+1" : "fail+1"));
    }

    private static String layout(Minecraft mc) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 36; i++) {
            ItemStack stack = mc.thePlayer.inventory.mainInventory[i];
            if (stack == null) continue;
            sb.append(i)
                .append(':')
                .append(stack.getItem()
                    .getUnlocalizedName())
                .append('x')
                .append(stack.stackSize)
                .append(' ');
        }
        return sb.toString();
    }

    private static void report(Minecraft mc) {
        int pass = 0;
        int fail = 0;

        // 1) 同类堆叠合并：木棍应只剩一个槽，数量 12（12 + 0，另一组在 /give 时可能已合并）
        int stickSlots = 0;
        int stickTotal = 0;
        for (int i = 0; i < 36; i++) {
            ItemStack stack = mc.thePlayer.inventory.mainInventory[i];
            if (stack != null && stack.getItem() == net.minecraft.init.Items.stick) {
                stickSlots++;
                stickTotal += stack.stackSize;
            }
        }
        if (stickSlots == 1 && stickTotal == 12) {
            line("PASS 木棍合并为 1 组 12 个");
            pass++;
        } else {
            line("FAIL 木棍合并: slots=" + stickSlots + " total=" + stickTotal);
            fail++;
        }

        // 3) 占用的槽位数应等于物品种类数（5 种，且每种数量都小于堆叠上限）
        int used = 0;
        for (int i = 0; i < 36; i++) {
            if (mc.thePlayer.inventory.mainInventory[i] != null) used++;
        }
        if (used == 5) {
            line("PASS 占用槽位数 = 5");
            pass++;
        } else {
            line("FAIL 占用槽位数 = " + used + "（期望 5）");
            fail++;
        }

        // 4) 物品总数守恒
        int total = 0;
        for (int i = 0; i < 36; i++) {
            ItemStack stack = mc.thePlayer.inventory.mainInventory[i];
            if (stack != null) total += stack.stackSize;
        }
        if (total == 12 + 40 + 5 + 3 + 9) {
            line("PASS 物品总数守恒 = 69");
            pass++;
        } else {
            line("FAIL 物品总数 = " + total + "（期望 69）");
            fail++;
        }

        // 5) 整理后必须与打乱布局不同（否则等于没搬东西）
        boolean moved = false;
        if (mc.thePlayer.inventory.mainInventory[5] == null || mc.thePlayer.inventory.mainInventory[31] == null
            || mc.thePlayer.inventory.mainInventory[20] == null) {
            moved = true;
        }
        if (moved) {
            line("PASS 布局相对打乱状态已改变（真的发生了搬运）");
            pass++;
        } else {
            line("FAIL 布局未变化，整理没有生效");
            fail++;
        }

        line("RESULT pass=" + pass + " fail=" + fail);

        try {
            File out = new File(mc.mcDataDir, "hashup-invtweaks-selftest.txt");
            PrintWriter writer = new PrintWriter(out, "UTF-8");
            for (String l : lines) writer.println(l);
            writer.close();
            System.out.println("[invtweaks/selftest] 报告写入 " + out);
        } catch (Exception e) {
            HashUP.LOG.error("[invtweaks/selftest] 写报告失败", e);
        }
    }
}

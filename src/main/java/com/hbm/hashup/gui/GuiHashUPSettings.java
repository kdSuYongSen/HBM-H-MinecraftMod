package com.hbm.hashup.gui;

import com.hbm.hashup.optifine.OptiFineIntegration;
import com.hbm.hashup.perf.FastMath;
import com.hbm.hashup.perf.MathAlgorithm;
import com.hbm.hashup.perf.MathBenchmark;
import com.hbm.hashup.view.ViewDistanceManager;
import com.kdsys.reactionindustry.config.RIOptions;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.util.StatCollector;

/**
 * HBM-HashUP 设置界面。
 *
 * <ul>
 *   <li>实体渲染距离 / 区块预加载半径：拖动松手后立即写入并生效</li>
 *   <li>Neodymium / CoreTweaks / 隐藏内容 / 材质动画 / OptiFine 自动配置：开关型</li>
 *   <li>三角运算算法：可循环切换，或跑一次微基准自动选最快的（BetterFPS 风格）</li>
 * </ul>
 */
@SideOnly(Side.CLIENT)
public class GuiHashUPSettings extends GuiScreen {

    private static final int BTN_DISTANCE = 0;
    private static final int BTN_PRELOAD = 1;
    private static final int BTN_PREGEN_RADIUS = 2;
    private static final int BTN_NEODYMIUM = 3;
    private static final int BTN_CORE_TWEAKS = 4;
    private static final int BTN_SHOW_HIDDEN = 5;
    private static final int BTN_ANIMATIONS = 6;
    private static final int BTN_PREGEN = 7;
    private static final int BTN_OPTIFINE_AUTO = 8;
    private static final int BTN_OPTIFINE_COMPAT = 9;
    private static final int BTN_MATH = 10;
    private static final int BTN_BENCH = 11;
    private static final int BTN_OPTIFINE_APPLY = 12;
    private static final int BTN_DONE = 13;
    private static final int BTN_LEGACY = 14;
    private static final int BTN_INVTWEAKS = 15;

    private static final int CONTROL_WIDTH = 240;
    private static final int CONTROL_HEIGHT = 20;
    private static final int ROW_HEIGHT = 22;

    private final GuiScreen parent;
    private GuiHashUPSlider distanceSlider;
    private GuiHashUPSlider preloadSlider;
    private GuiHashUPSlider pregenSlider;

    /** 布局参数：窗口太矮时自动换成两列，避免按钮被挤出屏幕。 */
    private boolean twoColumn;
    private int rowHeight;
    private int columnWidth;
    private int leftX;
    private int rightX;
    private int startY;

    private String statusMessage;
    private long statusUntil;

    public GuiHashUPSettings(GuiScreen parent) {
        this.parent = parent;
    }

    /**
     * 单列 14 行需要 14×22 + 标题 ≈ 360px；GUI 缩放到 2x 时很多玩家的逻辑高度只有 300 出头，
     * 就会像截图那样标题被顶出屏幕、底部按钮看不见。所以高度不足时切两列（各 7 行）。
     */
    private void computeLayout() {
        this.twoColumn = this.height < 400;
        if (this.twoColumn) {
            this.columnWidth = Math.min(230, (this.width - 20) / 2);
            this.rowHeight = 20;
            this.leftX = this.width / 2 - this.columnWidth - 4;
            this.rightX = this.width / 2 + 4;
            this.startY = Math.max(34, this.height / 2 - (8 * this.rowHeight) / 2 + 6);
        } else {
            this.columnWidth = CONTROL_WIDTH;
            this.rowHeight = ROW_HEIGHT;
            this.leftX = this.width / 2 - CONTROL_WIDTH / 2;
            this.rightX = this.leftX;
            this.startY = Math.max(58, this.height / 2 - (16 * ROW_HEIGHT) / 2 + 14);
        }
    }

    private int y(int row) {
        return startY + row * rowHeight;
    }

    @Override
    public void initGui() {
        this.buttonList.clear();
        computeLayout();

        int w = this.columnWidth;
        int x = this.leftX;

        distanceSlider = new GuiHashUPSlider(
            BTN_DISTANCE, x, y(0), w, CONTROL_HEIGHT,
            tr("hbmhashup.settings.viewDistance"),
            RIOptions.MIN_RENDER_DISTANCE, RIOptions.MAX_RENDER_DISTANCE,
            RIOptions.RENDER_DISTANCE_STEP, RIOptions.renderDistance(),
            tr("hbmhashup.settings.unitBlocks"), RIOptions.MIN_RENDER_DISTANCE, null,
            new Runnable() {
                @Override
                public void run() {
                    RIOptions.setRenderDistance(distanceSlider.getValue());
                    ViewDistanceManager.apply();
                }
            });
        this.buttonList.add(distanceSlider);

        preloadSlider = new GuiHashUPSlider(
            BTN_PRELOAD, x, y(1), w, CONTROL_HEIGHT,
            tr("hbmhashup.settings.preloadRadius"),
            RIOptions.MIN_PRELOAD_RADIUS, RIOptions.MAX_PRELOAD_RADIUS,
            RIOptions.PRELOAD_RADIUS_STEP, RIOptions.chunkPreloadRadius(),
            tr("hbmhashup.settings.unitChunks"), RIOptions.MIN_PRELOAD_RADIUS,
            tr("hbmhashup.settings.preloadOff"),
            new Runnable() {
                @Override
                public void run() {
                    RIOptions.setChunkPreloadRadius(preloadSlider.getValue());
                }
            });
        this.buttonList.add(preloadSlider);

        pregenSlider = new GuiHashUPSlider(
            BTN_PREGEN_RADIUS, x, y(2), w, CONTROL_HEIGHT,
            tr("hbmhashup.settings.pregenRadius"),
            RIOptions.MIN_PREGEN_RADIUS, RIOptions.MAX_PREGEN_RADIUS,
            RIOptions.PREGEN_RADIUS_STEP, RIOptions.pregenRadius(),
            tr("hbmhashup.settings.unitChunks"), RIOptions.MIN_PREGEN_RADIUS, null,
            new Runnable() {
                @Override
                public void run() {
                    RIOptions.setPregenRadius(pregenSlider.getValue());
                }
            });
        this.buttonList.add(pregenSlider);

        // 左列：4 个常规开关
        this.buttonList.add(new GuiHashUPButton(BTN_NEODYMIUM, x, y(3), w, CONTROL_HEIGHT,
            toggleLabel("hbmhashup.settings.neodymium", RIOptions.neodymiumEnabled())));
        this.buttonList.add(new GuiHashUPButton(BTN_CORE_TWEAKS, x, y(4), w, CONTROL_HEIGHT,
            toggleLabel("hbmhashup.settings.coreTweaks", RIOptions.coreTweaksEnabled())));
        this.buttonList.add(new GuiHashUPButton(BTN_SHOW_HIDDEN, x, y(5), w, CONTROL_HEIGHT,
            toggleLabel("hbmhashup.settings.showHidden", RIOptions.showHiddenContent())));
        this.buttonList.add(new GuiHashUPButton(BTN_ANIMATIONS, x, y(6), w, CONTROL_HEIGHT,
            toggleLabel("hbmhashup.settings.disableAnimations", RIOptions.disableTextureAnimations())));
        this.buttonList.add(new GuiHashUPButton(BTN_LEGACY, x, y(7), w, CONTROL_HEIGHT,
            toggleLabel("hbmhashup.settings.legacy", RIOptions.legacyContentEnabled())));

        if (twoColumn) {
            // 右列：预生成开关 + OptiFine 两个开关 + 4 个按钮，行号从 0 重新开始
            int rx = this.rightX;
            this.buttonList.add(new GuiHashUPButton(BTN_PREGEN, rx, y(0), w, CONTROL_HEIGHT,
                toggleLabel("hbmhashup.settings.pregen", RIOptions.preGenerateChunks())));
            this.buttonList.add(new GuiHashUPButton(BTN_OPTIFINE_AUTO, rx, y(1), w, CONTROL_HEIGHT,
                toggleLabel("hbmhashup.settings.optifineAuto", RIOptions.optifineAutoConfig())));
            this.buttonList.add(new GuiHashUPButton(BTN_OPTIFINE_COMPAT, rx, y(2), w, CONTROL_HEIGHT,
                toggleLabel("hbmhashup.settings.optifineCompat", RIOptions.optifineCompatMode())));
            this.buttonList.add(new GuiHashUPButton(BTN_MATH, rx, y(3), w, CONTROL_HEIGHT, mathLabel()));
            this.buttonList.add(new GuiHashUPButton(BTN_BENCH, rx, y(4), w, CONTROL_HEIGHT,
                tr("hbmhashup.settings.mathBenchmark")));
            this.buttonList.add(new GuiHashUPButton(BTN_OPTIFINE_APPLY, rx, y(5), w, CONTROL_HEIGHT,
                tr("hbmhashup.settings.applyOptiFine")));
            this.buttonList.add(new GuiHashUPButton(BTN_INVTWEAKS, rx, y(6), w, CONTROL_HEIGHT,
                tr("hbmhashup.settings.invtweaks")));
            this.buttonList.add(new GuiHashUPButton(BTN_DONE, rx, y(7), w, CONTROL_HEIGHT,
                tr("hbmhashup.settings.done")));
        } else {
            this.buttonList.add(new GuiHashUPButton(BTN_PREGEN, x, y(8), w, CONTROL_HEIGHT,
                toggleLabel("hbmhashup.settings.pregen", RIOptions.preGenerateChunks())));
            this.buttonList.add(new GuiHashUPButton(BTN_OPTIFINE_AUTO, x, y(9), w, CONTROL_HEIGHT,
                toggleLabel("hbmhashup.settings.optifineAuto", RIOptions.optifineAutoConfig())));
            this.buttonList.add(new GuiHashUPButton(BTN_OPTIFINE_COMPAT, x, y(10), w, CONTROL_HEIGHT,
                toggleLabel("hbmhashup.settings.optifineCompat", RIOptions.optifineCompatMode())));
            this.buttonList.add(new GuiHashUPButton(BTN_MATH, x, y(11), w, CONTROL_HEIGHT, mathLabel()));
            this.buttonList.add(new GuiHashUPButton(BTN_BENCH, x, y(12), w, CONTROL_HEIGHT,
                tr("hbmhashup.settings.mathBenchmark")));
            this.buttonList.add(new GuiHashUPButton(BTN_OPTIFINE_APPLY, x, y(13), w, CONTROL_HEIGHT,
                tr("hbmhashup.settings.applyOptiFine")));
            this.buttonList.add(new GuiHashUPButton(BTN_INVTWEAKS, x, y(14), w, CONTROL_HEIGHT,
                tr("hbmhashup.settings.invtweaks")));
            this.buttonList.add(new GuiHashUPButton(BTN_DONE, x, y(15), w, CONTROL_HEIGHT,
                tr("hbmhashup.settings.done")));
        }
    }

    /**
     * 开关按钮上的文字。
     *
     * <p>
     * 原来这里拼的是「名称: 状态 (ON)」，末尾那个英文 (ON)/(OFF) 和前面的本地化状态
     * 是重复的，去掉之后每条文案短 28px —— 德语「Neodymium-Renderer: Aus」从 222px
     * 降到 194px，终于塞得进 240px 的按钮里了。
     * </p>
     */
    private static String toggleLabel(String key, boolean enabled) {
        String state = tr(enabled ? "hbmhashup.settings.on" : "hbmhashup.settings.off");
        return tr(key) + ": " + state;
    }

    private static String mathLabel() {
        return tr("hbmhashup.settings.mathAlgorithm") + ": " + FastMath.algorithm().displayName();
    }

    @Override
    protected void actionPerformed(GuiButton button) {
        switch (button.id) {
            case BTN_NEODYMIUM:
                RIOptions.setNeodymiumEnabled(!RIOptions.neodymiumEnabled());
                button.displayString = toggleLabel("hbmhashup.settings.neodymium", RIOptions.neodymiumEnabled());
                break;
            case BTN_CORE_TWEAKS:
                RIOptions.setCoreTweaksEnabled(!RIOptions.coreTweaksEnabled());
                button.displayString = toggleLabel("hbmhashup.settings.coreTweaks", RIOptions.coreTweaksEnabled());
                break;
            case BTN_SHOW_HIDDEN:
                RIOptions.setShowHiddenContent(!RIOptions.showHiddenContent());
                button.displayString = toggleLabel("hbmhashup.settings.showHidden", RIOptions.showHiddenContent());
                // 创造标签页是动态构建的，切换后立即应用（关闭时会恢复原始隐藏状态）
                com.hbm.hashup.content.HiddenContentRestorer.applyIfEnabled();
                break;
            case BTN_ANIMATIONS:
                RIOptions.setDisableTextureAnimations(!RIOptions.disableTextureAnimations());
                button.displayString = toggleLabel("hbmhashup.settings.disableAnimations",
                    RIOptions.disableTextureAnimations());
                break;
            case BTN_LEGACY:
                RIOptions.setLegacyContentEnabled(!RIOptions.legacyContentEnabled());
                button.displayString = toggleLabel("hbmhashup.settings.legacy", RIOptions.legacyContentEnabled());
                status(tr("hbmhashup.settings.legacyHint"), 7000L);
                break;
            case BTN_PREGEN: {
                RIOptions.setPreGenerateChunks(!RIOptions.preGenerateChunks());
                boolean on = RIOptions.preGenerateChunks();
                button.displayString = toggleLabel("hbmhashup.settings.pregen", on);
                status(tr(on ? "hbmhashup.settings.pregenOn" : "hbmhashup.settings.pregenOff"), 7000L);
                break;
            }
            case BTN_OPTIFINE_AUTO:
                RIOptions.setOptifineAutoConfig(!RIOptions.optifineAutoConfig());
                button.displayString = toggleLabel("hbmhashup.settings.optifineAuto", RIOptions.optifineAutoConfig());
                break;
            case BTN_OPTIFINE_COMPAT:
                RIOptions.setOptifineCompatMode(!RIOptions.optifineCompatMode());
                button.displayString = toggleLabel("hbmhashup.settings.optifineCompat",
                    RIOptions.optifineCompatMode());
                if (OptiFineIntegration.isInstalled()) {
                    // 立即按新模式重写一遍配置，省得玩家还要再点一次按钮
                    String report = OptiFineIntegration.applyProfile();
                    RIOptions.markOptifineProfileApplied();
                    status(tr("hbmhashup.settings.optifineApplied") + " (" + report.length() + ")", 8000L);
                } else {
                    status(tr("hbmhashup.settings.optifineCompatHint"), 6000L);
                }
                break;
            case BTN_MATH: {
                MathAlgorithm next = FastMath.algorithm().next();
                RIOptions.setMathAlgorithm(next.id());
                FastMath.refresh();
                button.displayString = mathLabel();
                status(tr("hbmhashup.settings.mathApplied") + " " + next.displayName(), 4000L);
                break;
            }
            case BTN_BENCH: {
                MathBenchmark.Result best = MathBenchmark.bestUsable();
                if (best != null) {
                    RIOptions.setMathAlgorithm(best.algorithm.id());
                    FastMath.refresh();
                    status(StatCollector.translateToLocalFormatted(
                        "hbmhashup.settings.benchResult",
                        best.algorithm.displayName(),
                        String.format(java.util.Locale.ROOT, "%.2f", best.nanosPerCall)), 8000L);
                }
                refreshMathButton();
                break;
            }
            case BTN_OPTIFINE_APPLY:
                if (!OptiFineIntegration.isInstalled()) {
                    status(tr("hbmhashup.settings.optifineMissing"), 5000L);
                } else {
                    String report = OptiFineIntegration.applyProfile();
                    RIOptions.markOptifineProfileApplied();
                    status(tr("hbmhashup.settings.optifineApplied") + " (" + report.length() + ")", 8000L);
                }
                break;
            case BTN_INVTWEAKS:
                // 背包整理（Inventory Tweaks 移植）：打开它自己的设置页，父界面指回本界面
                com.hbm.hashup.invtweaks.HashUPInvTweaks.openSettings(this);
                break;
            case BTN_DONE:
                ViewDistanceManager.apply();
                this.mc.displayGuiScreen(parent);
                break;
            default:
                break;
        }
    }

    private void refreshMathButton() {
        for (Object obj : this.buttonList) {
            GuiButton button = (GuiButton) obj;
            if (button.id == BTN_MATH) {
                button.displayString = mathLabel();
            }
        }
    }

    private void status(String message, long millis) {
        this.statusMessage = message;
        this.statusUntil = System.currentTimeMillis() + millis;
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        this.drawDefaultBackground();
        int cx = this.width / 2;
        int titleY = this.twoColumn ? this.startY - 26 : this.startY - 40;
        this.drawCenteredString(this.fontRendererObj, tr("hbmhashup.settings.title"), cx, titleY, 0xFFD24A);
        if (!this.twoColumn) {
            this.drawCenteredString(this.fontRendererObj, tr("hbmhashup.settings.hintSliders"), cx,
                this.startY - 26, 0xA0A0A0);
        }

        if (this.statusMessage != null) {
            if (System.currentTimeMillis() > this.statusUntil) {
                this.statusMessage = null;
            } else {
                this.drawCenteredString(this.fontRendererObj, this.statusMessage, cx, this.height - 30, 0xFFFF80);
            }
        }

        // 预生成进度（只在运行中显示）
        String pregen = com.hbm.hashup.world.ChunkPreGenerator.statusText();
        if (pregen != null) {
            this.drawCenteredString(this.fontRendererObj,
                tr("hbmhashup.settings.pregenProgress") + " " + pregen,
                cx, this.height - 44, 0x80FF80);
        }

        // 版权与许可声明（底部小字）
        String copyright = tr("hbmhashup.notice.copyright");
        if (copyright != null && !copyright.isEmpty() && !copyright.equals("hbmhashup.notice.copyright")) {
            this.drawCenteredString(this.fontRendererObj, copyright, cx, this.height - 14, 0x808080);
        }
        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    @Override
    protected void mouseClickMove(int mouseX, int mouseY, int clickedMouseButton, long timeSinceLastClick) {
        for (Object b : this.buttonList) {
            if (b instanceof GuiHashUPSlider && ((GuiHashUPSlider) b).isDragging()) {
                ((GuiHashUPSlider) b).mouseDragged(this.mc, mouseX, mouseY);
            }
        }
        super.mouseClickMove(mouseX, mouseY, clickedMouseButton, timeSinceLastClick);
    }

    @Override
    protected void mouseMovedOrUp(int mouseX, int mouseY, int which) {
        for (Object b : this.buttonList) {
            if (b instanceof GuiHashUPSlider) {
                ((GuiHashUPSlider) b).mouseReleased(mouseX, mouseY);
            }
        }
        super.mouseMovedOrUp(mouseX, mouseY, which);
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }

    @Override
    protected void keyTyped(char typedChar, int keyCode) {
        if (keyCode == 1) {
            ViewDistanceManager.apply();
            this.mc.displayGuiScreen(parent);
            return;
        }
        super.keyTyped(typedChar, keyCode);
    }

    static String tr(String key) {
        return StatCollector.translateToLocal(key);
    }
}

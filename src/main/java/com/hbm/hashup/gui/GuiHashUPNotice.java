package com.hbm.hashup.gui;

import java.util.ArrayList;
import java.util.List;

import org.lwjgl.input.Mouse;

import com.hbm.hashup.HashUP;
import com.hbm.hashup.Tags;
import com.kdsys.reactionindustry.config.RIOptions;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.util.StatCollector;

/**
 * 进入主菜单时弹出的功能提示 / 更新说明，**可滚动**。
 *
 * <p>版面固定成三段，滚动只发生在中间：</p>
 * <pre>
 *   ┌──────────────────────────────┐
 *   │ HBM-HashUP  v1.0.0           │  标题（固定）
 *   │ ──────────────────────────── │
 *   │ 正文 …（滚轮 / ↑↓ / PgUp PgDn）│  视口（可滚动 + 右侧滚动条）
 *   │ ▲ 上面还有内容                 │
 *   │ ──────────────────────────── │
 *   │ [x] 不再提示                  │  勾选框（固定）
 *   │ [ 打开设置 ] [ 开始游戏 ]      │  按钮（固定）
 *   │ © 2026 HBM-HashUP …          │  版权（固定）
 *   └──────────────────────────────┘
 * </pre>
 *
 * <p>为什么不再用「整体缩放」：上一版把所有内容按比例压小来塞进屏幕，
 * 内容一多（这次加入了完整的更新说明）就会压到字号看不清。
 * 现在改成固定字号 + 滚动，屏幕再矮也只是需要多滚两下。</p>
 *
 * <p>正文来源两部分：{@code hbmhashup.notice.lineN}（各语言的功能简介）+ {@link Changelog}
 * （{@code assets/hbmhashup/changelog/<语言>.txt} 的本次更新说明）。</p>
 */
@SideOnly(Side.CLIENT)
public class GuiHashUPNotice extends GuiScreen {

    private static final int BTN_SETTINGS = 0;
    private static final int BTN_CONTINUE = 1;
    private static final int BTN_DONT_SHOW = 2;

    private static final int MARGIN = 16;
    /** 1.7.10 的字体高度 9，行距给 10。 */
    private static final int LINE_HEIGHT = 10;
    private static final int CHECKBOX_HEIGHT = 12;
    private static final int BUTTON_HEIGHT = 20;
    private static final int COPYRIGHT_HEIGHT = 14;
    /** 右侧滚动条占用的宽度（含留白）。 */
    private static final int SCROLLBAR_SPACE = 10;
    private static final int SCROLLBAR_WIDTH = 4;
    /** 视口下方那行滚动提示占的高度。 */
    private static final int HINT_HEIGHT = 12;

    private static final int COLOR_TITLE = 0xFFD24A;
    private static final int COLOR_SUBTITLE = 0x9A9A9A;
    private static final int COLOR_HEADER = 0xFFB84D;
    private static final int COLOR_TEXT = 0xDDDDDD;
    private static final int COLOR_BULLET = 0xBFD9F2;
    private static final int COLOR_HINT = 0xFFFF80;
    private static final int COLOR_SCROLLBAR_BG = 0x40FFFFFF;
    private static final int COLOR_SCROLLBAR_FG = 0xCCFFFFFF;

    private final GuiScreen parent;
    private GuiCheckbox dontShowAgain;

    /** 折行后的正文，与 {@link #kinds} 一一对应。 */
    private final List<String> lines = new ArrayList<String>();
    private final List<Changelog.Kind> kinds = new ArrayList<Changelog.Kind>();

    private int contentTop;
    private int contentBottom;
    private int contentLeft;
    private int contentRight;
    private int contentHeight;

    private int scroll;
    private int maxScroll;

    private int titleY;
    private int subtitleY;
    private int checkboxY;
    private int buttonY;

    public GuiHashUPNotice(GuiScreen parent) {
        this.parent = parent;
    }

    @Override
    public void initGui() {
        this.buttonList.clear();
        this.lines.clear();
        this.kinds.clear();
        // 窗口缩放会重跑 initGui，这里必须复位；否则没有提示段时整屏都会被涂成提示色
        this.hintFrom = Integer.MAX_VALUE;

        int usableWidth = Math.max(80, this.width - MARGIN * 2 - SCROLLBAR_SPACE);
        this.contentLeft = MARGIN;
        this.contentRight = MARGIN + usableWidth;

        // 1) 功能简介（各语言，缺哪条停在哪条）
        for (int i = 0; i < 8; i++) {
            String key = "hbmhashup.notice.line" + i;
            String text = StatCollector.translateToLocal(key);
            if (text == null || text.isEmpty() || text.equals(key)) break;
            addWrapped(Changelog.Kind.TEXT, text, usableWidth);
        }

        // 2) 本次更新说明
        List<Changelog.Line> changelog = Changelog.lines();
        if (!changelog.isEmpty()) {
            addWrapped(Changelog.Kind.TEXT, "", usableWidth);
            for (Changelog.Line line : changelog) {
                addWrapped(line.kind, line.text, usableWidth);
            }
        }

        // 3) OptiFine 提示放最后，单独用醒目颜色
        String optifineKey = com.hbm.hashup.optifine.OptiFineIntegration.isInstalled()
            ? "hbmhashup.notice.optifineDetected"
            : "hbmhashup.notice.optifineHint";
        String optifineText = StatCollector.translateToLocal(optifineKey);
        if (optifineText != null && !optifineText.isEmpty() && !optifineText.equals(optifineKey)) {
            addWrapped(Changelog.Kind.TEXT, "", usableWidth);
            List<String> wrapped = GuiTextLayout.wrap(this.fontRendererObj, optifineText, usableWidth);
            // 用 hint 颜色统一标记这一段
            this.hintFrom = this.lines.size();
            for (String part : wrapped) {
                this.lines.add(part);
                this.kinds.add(Changelog.Kind.TEXT);
            }
        }

        layout();
        this.scroll = 0;
        clampScroll();
    }

    /** 提示段从第几行开始（这批行用醒目颜色画）。 */
    private int hintFrom = Integer.MAX_VALUE;

    private void addWrapped(Changelog.Kind kind, String text, int usableWidth) {
        if (text == null || text.isEmpty()) {
            this.lines.add("");
            this.kinds.add(Changelog.Kind.TEXT);
            return;
        }
        String prefix = kind == Changelog.Kind.BULLET ? "· " : "";
        // 标题不折行（保证小节标题总是单独一行），其它按宽度折
        List<String> wrapped = kind == Changelog.Kind.HEADER
            ? java.util.Collections.singletonList(GuiTextLayout.trim(this.fontRendererObj, text, usableWidth - 8))
            : GuiTextLayout.wrap(this.fontRendererObj, prefix + text, usableWidth - 8);
        boolean first = true;
        for (String part : wrapped) {
            this.lines.add(part);
            this.kinds.add(first ? kind : (kind == Changelog.Kind.BULLET ? Changelog.Kind.TEXT : kind));
            first = false;
        }
    }

    private void layout() {
        // 底部固定区（从下往上排）
        int copyrightY = this.height - COPYRIGHT_HEIGHT;
        this.buttonY = copyrightY - 6 - BUTTON_HEIGHT;
        this.checkboxY = this.buttonY - 6 - CHECKBOX_HEIGHT;

        this.titleY = MARGIN;
        this.subtitleY = this.titleY + 12;

        this.contentTop = this.subtitleY + 14;
        // 视口底部留 12px 给「还有内容」提示条，避免提示压住最后一行正文
        this.contentBottom = this.checkboxY - 8 - HINT_HEIGHT;
        if (this.contentBottom - this.contentTop < 40) {
            // 屏幕太矮：牺牲一点底部间距，保证视口至少能显示两行
            this.contentBottom = Math.max(this.contentTop + 40, this.contentBottom);
        }

        this.contentHeight = this.lines.size() * LINE_HEIGHT;
        this.maxScroll = Math.max(0, this.contentHeight - (this.contentBottom - this.contentTop));

        int cx = this.width / 2;
        int buttonGap = 8;
        int buttonWidth = Math.max(80, Math.min(160, (this.width - MARGIN * 2 - buttonGap) / 2));
        int buttonsLeft = cx - buttonWidth - buttonGap / 2;

        this.dontShowAgain = new GuiCheckbox(
            BTN_DONT_SHOW,
            cx - 100,
            this.checkboxY,
            200,
            CHECKBOX_HEIGHT,
            StatCollector.translateToLocal("hbmhashup.notice.dontShowAgain"),
            false);
        this.buttonList.add(this.dontShowAgain);

        this.buttonList.add(
            new GuiHashUPButton(
                BTN_SETTINGS,
                buttonsLeft,
                this.buttonY,
                buttonWidth,
                BUTTON_HEIGHT,
                StatCollector.translateToLocal("hbmhashup.notice.settings")));
        this.buttonList.add(
            new GuiHashUPButton(
                BTN_CONTINUE,
                buttonsLeft + buttonWidth + buttonGap,
                this.buttonY,
                buttonWidth,
                BUTTON_HEIGHT,
                StatCollector.translateToLocal("hbmhashup.notice.continue")));
    }

    private void clampScroll() {
        if (this.scroll < 0) this.scroll = 0;
        if (this.scroll > this.maxScroll) this.scroll = this.maxScroll;
    }

    /** 供自检脚本/按键使用：按行滚动。 */
    public void scrollBy(int lines) {
        this.scroll += lines * LINE_HEIGHT;
        clampScroll();
    }

    public int getScroll() {
        return this.scroll;
    }

    public int getMaxScroll() {
        return this.maxScroll;
    }

    @Override
    protected void actionPerformed(GuiButton button) {
        switch (button.id) {
            case BTN_SETTINGS:
                this.mc.displayGuiScreen(new GuiHashUPSettings(this));
                break;
            case BTN_CONTINUE:
                close();
                break;
            case BTN_DONT_SHOW:
                this.dontShowAgain.toggle();
                RIOptions.setNoticeSkipped(this.dontShowAgain.isChecked());
                break;
            default:
                break;
        }
    }

    private void close() {
        this.mc.displayGuiScreen(this.parent);
    }

    @Override
    public void handleMouseInput() {
        super.handleMouseInput();
        int wheel = Mouse.getEventDWheel();
        if (wheel != 0 && this.maxScroll > 0) {
            scrollBy(-Integer.signum(wheel) * 2);
        }
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        this.drawDefaultBackground();
        int cx = this.width / 2;

        GuiTextLayout.drawCentered(this.fontRendererObj, StatCollector.translateToLocal("hbmhashup.notice.title"),
            cx, this.titleY, COLOR_TITLE, true);
        String subtitle = "v" + Tags.VERSION + "  ·  " + StatCollector.translateToLocal("hbmhashup.notice.subtitle");
        GuiTextLayout.drawCentered(this.fontRendererObj, subtitle, cx, this.subtitleY, COLOR_SUBTITLE, false);

        // 标题和正文之间的分隔线
        drawRect(MARGIN, this.contentTop - 6, this.width - MARGIN, this.contentTop - 5, 0x40FFFFFF);

        drawContent();
        drawScrollbar();
        drawOverflowHints();

        // 版权与许可声明（底部小字）
        String copyright = StatCollector.translateToLocal("hbmhashup.notice.copyright");
        if (copyright != null && !copyright.isEmpty() && !copyright.equals("hbmhashup.notice.copyright")) {
            GuiTextLayout.drawCentered(this.fontRendererObj, copyright, cx, this.height - COPYRIGHT_HEIGHT + 3,
                COLOR_SUBTITLE, false);
        }

        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    private void drawContent() {
        int y = this.contentTop - this.scroll;
        for (int i = 0; i < this.lines.size(); i++) {
            String text = this.lines.get(i);
            // 只画完全落在视口内的行，避免压到标题/按钮上
            if (!text.isEmpty() && y >= this.contentTop - 1 && y + LINE_HEIGHT <= this.contentBottom + 1) {
                Changelog.Kind kind = this.kinds.get(i);
                int color = kind == Changelog.Kind.HEADER ? COLOR_HEADER
                    : kind == Changelog.Kind.BULLET ? COLOR_BULLET : COLOR_TEXT;
                if (i >= this.hintFrom) color = COLOR_HINT;
                this.fontRendererObj.drawString(text, this.contentLeft + 4, y, color, false);
            }
            y += LINE_HEIGHT;
        }
    }

    private void drawScrollbar() {
        if (this.maxScroll <= 0) return;
        int viewport = this.contentBottom - this.contentTop;
        int x = this.contentRight + 3;
        drawRect(x, this.contentTop, x + SCROLLBAR_WIDTH, this.contentBottom, COLOR_SCROLLBAR_BG);

        int thumbHeight = Math.max(16, viewport * viewport / this.contentHeight);
        int travel = viewport - thumbHeight;
        int thumbY = this.contentTop + (this.maxScroll == 0 ? 0 : travel * this.scroll / this.maxScroll);
        drawRect(x, thumbY, x + SCROLLBAR_WIDTH, thumbY + thumbHeight, COLOR_SCROLLBAR_FG);
    }

    private void drawOverflowHints() {
        if (this.maxScroll <= 0) return;
        StringBuilder arrows = new StringBuilder();
        if (this.scroll > 0) arrows.append('▲');
        if (this.scroll < this.maxScroll) arrows.append('▼');
        String hint = arrows + " " + StatCollector.translateToLocal("hbmhashup.notice.scrollHint");
        GuiTextLayout.drawCentered(this.fontRendererObj, hint, this.width / 2, this.contentBottom + 3, 0xFFAA00,
            false);
    }

    @Override
    protected void keyTyped(char typedChar, int keyCode) {
        switch (keyCode) {
            case 1: // ESC
                close();
                break;
            case 200: // ↑
                scrollBy(-1);
                break;
            case 208: // ↓
                scrollBy(1);
                break;
            case 201: // PageUp
                scrollBy(-8);
                break;
            case 209: // PageDown
                scrollBy(8);
                break;
            default:
                break;
        }
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }

    /** 手写勾选框：原版 GuiButton 没有 checkbox 样式。 */
    private static final class GuiCheckbox extends GuiButton {

        private boolean checked;

        private GuiCheckbox(int id, int x, int y, int width, int height, String label, boolean checked) {
            super(id, x, y, width, height, label);
            this.checked = checked;
        }

        private boolean isChecked() {
            return checked;
        }

        private void toggle() {
            checked = !checked;
        }

        @Override
        public int getHoverState(boolean mouseOver) {
            return 0;
        }

        @Override
        public void drawButton(Minecraft mc, int mouseX, int mouseY) {
            if (!visible) {
                return;
            }
            drawRect(xPosition, yPosition, xPosition + 12, yPosition + 12, 0xFF000000);
            drawRect(xPosition + 1, yPosition + 1, xPosition + 11, yPosition + 11, 0xFFE0E0E0);
            if (checked) {
                drawRect(xPosition + 3, yPosition + 3, xPosition + 9, yPosition + 9, 0xFF2F5C8A);
            }
            mc.fontRenderer.drawStringWithShadow(
                displayString, xPosition + 18, yPosition + (height - 8) / 2, 0xE0E0E0);
        }
    }
}

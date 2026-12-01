package com.hbm.hashup.legacy;

import java.util.ArrayList;
import java.util.List;

import com.hbm.hashup.gui.GuiTextLayout;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.util.StatCollector;

/**
 * 反应堆指令手册的界面：HBM 风格的深色面板 + 分页文字。
 *
 * <p>每页文本来自语言键 {@code hbmhashup.manual.pN}，用 {@code |} 分隔换行。</p>
 */
@SideOnly(Side.CLIENT)
public class GuiLegacyManual extends GuiScreen {

    private static final int PAGES = 4;
    private static final int BTN_PREV = 1;
    private static final int BTN_NEXT = 2;
    private static final int BTN_CLOSE = 3;

    private int page;

    @Override
    public void initGui() {
        this.buttonList.clear();
        int y = this.height - 32;
        this.buttonList.add(new GuiButton(BTN_PREV, this.width / 2 - 154, y, 70, 20, tr("hbmhashup.manual.prev")));
        this.buttonList.add(new GuiButton(BTN_NEXT, this.width / 2 - 80, y, 70, 20, tr("hbmhashup.manual.next")));
        this.buttonList.add(new GuiButton(BTN_CLOSE, this.width / 2 + 10, y, 144, 20, tr("gui.done")));
    }

    @Override
    protected void actionPerformed(GuiButton button) {
        if (button.id == BTN_PREV && page > 0) {
            page--;
        } else if (button.id == BTN_NEXT && page < PAGES - 1) {
            page++;
        } else if (button.id == BTN_CLOSE) {
            this.mc.displayGuiScreen(null);
        }
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        this.drawDefaultBackground();

        int panelW = 330;
        int panelH = 190;
        int left = (this.width - panelW) / 2;
        int top = (this.height - panelH) / 2;

        // HBM 风格面板：橄榄底 + 深色描边 + 头部铭牌
        drawRect(left, top, left + panelW, top + panelH, 0xFF3A3A32);
        drawRect(left + 1, top + 1, left + panelW - 1, top + panelH - 1, 0xFF8E8A76);
        drawRect(left + 2, top + 2, left + panelW - 2, top + 14, 0xFF6E6A5A);
        drawRect(left + 2, top + 15, left + panelW - 2, top + panelH - 2, 0xFF7A7768);

        String title = tr("hbmhashup.manual.title");
        this.fontRendererObj.drawString(title, left + 8, top + 4, 0xFFF1EAD0);

        // 正文按面板宽度折行：语言文件里的 | 是「作者想换行」的位置，
        // 但那一行本身可能比面板还宽（中文第一页有一行 337px，面板只有 306px 可用），
        // 所以每一段还要再按像素宽度断一次。
        List<String> lines = pageLines(page, panelW - 24);
        int textX = left + 12;
        int textY = top + 24;
        for (String line : lines) {
            this.fontRendererObj.drawString(line, textX, textY, 0xFF23231C);
            textY += 11;
        }

        String indicator = (page + 1) + " / " + PAGES;
        this.fontRendererObj.drawString(
            indicator,
            left + panelW - 12 - this.fontRendererObj.getStringWidth(indicator),
            top + panelH - 14,
            0xFF3A3628);

        // 按钮可用状态
        for (Object obj : this.buttonList) {
            GuiButton button = (GuiButton) obj;
            if (button.id == BTN_PREV) {
                button.enabled = page > 0;
            }
            if (button.id == BTN_NEXT) {
                button.enabled = page < PAGES - 1;
            }
        }

        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    private List<String> pageLines(int page, int maxWidth) {
        String raw = StatCollector.translateToLocal("hbmhashup.manual.p" + (page + 1));
        List<String> lines = new ArrayList<String>();
        for (String line : raw.split("\\|")) {
            lines.addAll(GuiTextLayout.wrap(this.fontRendererObj, line, maxWidth));
        }
        return lines;
    }

    private static String tr(String key) {
        return StatCollector.translateToLocal(key);
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }
}

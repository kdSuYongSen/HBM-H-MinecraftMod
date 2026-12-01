package com.hbm.hashup.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;

/**
 * 会自动把文字收进按钮宽度的按钮。
 *
 * <p>
 * 原版 {@link GuiButton} 直接把 {@code displayString} 居中画出来，
 * 文字比按钮宽就溢出去 —— 葡萄牙语「Distância de renderização de entidades: Desativado」
 * 有 273px，而按钮只有 240px；双列布局时按钮更窄（230px），
 * 相邻两个按钮的文字会直接撞在一起。
 * </p>
 * <p>
 * 这里把文字按按钮宽度<b>等比缩小</b>（而不是截断），这样信息不会丢：
 * 法语那条 261px 的文案缩到 0.88 倍，既能放下又还看得清。
 * 只有缩到 {@link GuiTextLayout#MIN_SCALE} 以下（已经糊得没法看）才退化为截断加省略号。
 * </p>
 * <p>
 * 按钮贴图、悬停高亮、禁用色全都还是原版那套 —— 这里只是把原版画文字的那一步换成自己的。
 * </p>
 */
public class GuiHashUPButton extends GuiButton {

    /** 文字离按钮边缘的内边距。 */
    private static final int PADDING = 6;

    public GuiHashUPButton(int id, int x, int y, int width, int height, String text) {
        super(id, x, y, width, height, text);
    }

    @Override
    public void drawButton(Minecraft mc, int mouseX, int mouseY) {
        String original = this.displayString;
        // 先把原版的文字清掉，父类就只负责画按钮贴图和状态色
        this.displayString = "";
        super.drawButton(mc, mouseX, mouseY);
        this.displayString = original;

        if (original == null || original.isEmpty()) {
            return;
        }

        // 原版按钮的三种文字颜色（自定义 / 禁用 / 悬停 / 普通），保持一致
        int color = 14737632;
        if (this.packedFGColour != 0) {
            color = this.packedFGColour;
        } else if (!this.enabled) {
            color = 10526880;
        } else if (this.field_146123_n) {
            color = 16777120;
        }

        int maxWidth = this.width - PADDING * 2;
        int textWidth = mc.fontRenderer.getStringWidth(original);
        float scale = 1.0F;
        if (textWidth > maxWidth && textWidth > 0) {
            scale = (float) maxWidth / textWidth;
        }

        GuiTextLayout.drawScaled(mc.fontRenderer, original, this.xPosition + this.width / 2,
            this.yPosition + (this.height - 8) / 2, color, scale, true, maxWidth);
    }
}

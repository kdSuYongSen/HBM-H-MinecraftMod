package com.hbm.hashup.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * 自定义步进滑块：1.7.10 自带的 {@code GuiOptionSlider} 绑定 {@code GameSettings.Options}，
 * 不支持自定义数值范围，所以这里按 ReactionIndustry 原版的控件行为重绘一个。
 *
 * <p>拖动过程中只更新显示值，松手时通过 {@link #onChange} 写回配置。</p>
 */
@SideOnly(Side.CLIENT)
public class GuiHashUPSlider extends GuiButton {

    private final int minValue;
    private final int maxValue;
    private final int step;
    private final String label;
    private final String unit;
    private final int offValue;
    private final String offText;
    private final Runnable onChange;

    private int value;
    private boolean dragging;

    public GuiHashUPSlider(int id, int x, int y, int width, int height, String label,
        int minValue, int maxValue, int step, int initialValue, String unit,
        int offValue, String offText, Runnable onChange) {
        super(id, x, y, width, height, "");
        this.label = label;
        this.minValue = minValue;
        this.maxValue = maxValue;
        this.step = step;
        this.unit = unit;
        this.offValue = offValue;
        this.offText = offText;
        this.onChange = onChange;
        this.value = snap(initialValue);
    }

    public int getValue() {
        return value;
    }

    public boolean isDragging() {
        return dragging;
    }

    private int snap(int raw) {
        int clamped = Math.max(minValue, Math.min(maxValue, raw));
        int steps = Math.round((clamped - minValue) / (float) step);
        return Math.min(maxValue, minValue + steps * step);
    }

    private void updateFromMouse(int mouseX) {
        int inner = width - 8;
        float fraction = inner <= 0 ? 0.0F : (mouseX - (xPosition + 4)) / (float) inner;
        fraction = Math.max(0.0F, Math.min(1.0F, fraction));
        int raw = minValue + Math.round(fraction * (maxValue - minValue));
        value = snap(raw);
    }

    @Override
    public boolean mousePressed(Minecraft mc, int mouseX, int mouseY) {
        if (super.mousePressed(mc, mouseX, mouseY)) {
            dragging = true;
            updateFromMouse(mouseX);
            return true;
        }
        return false;
    }

    @Override
    protected void mouseDragged(Minecraft mc, int mouseX, int mouseY) {
        if (visible && dragging) {
            updateFromMouse(mouseX);
        }
    }

    @Override
    public void mouseReleased(int mouseX, int mouseY) {
        if (dragging) {
            dragging = false;
            if (onChange != null) {
                onChange.run();
            }
        }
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

        boolean hovered = mouseX >= xPosition && mouseY >= yPosition
            && mouseX < xPosition + width && mouseY < yPosition + height;

        drawRect(xPosition, yPosition, xPosition + width, yPosition + height, 0xFF000000);
        drawRect(xPosition + 1, yPosition + 1, xPosition + width - 1, yPosition + height - 1,
            hovered ? 0xFF3C3C3C : 0xFF2B2B2B);

        float fraction = (value - minValue) / (float) (maxValue - minValue);
        int filled = Math.round(fraction * (width - 4));
        if (filled > 0) {
            drawRect(xPosition + 2, yPosition + 2, xPosition + 2 + filled, yPosition + height - 2, 0xFF2F5C8A);
        }

        // 标签文字可能比滑块还宽（葡萄牙语「Distância de renderização de entidades: 256 blocos」
        // 有 262px，而双列布局下滑块只有 230px 宽），所以要按宽度收一下。
        String text = GuiTextLayout.trim(mc.fontRenderer, displayText(), width - 8);
        int textX = xPosition + (width - mc.fontRenderer.getStringWidth(text)) / 2;
        mc.fontRenderer.drawStringWithShadow(text, textX, yPosition + (height - 8) / 2, 0xFFFFFF);
    }

    private String displayText() {
        if (offText != null && value == offValue) {
            return label + ": " + offText;
        }
        return label + ": " + value + " " + unit;
    }
}

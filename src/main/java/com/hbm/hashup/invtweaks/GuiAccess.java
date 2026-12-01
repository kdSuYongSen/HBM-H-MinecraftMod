package com.hbm.hashup.invtweaks;

import java.util.List;

import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.inventory.GuiContainer;

import com.hbm.hashup.mixin.client.MixinGuiContainerAccessor;
import com.hbm.hashup.mixin.client.MixinGuiScreenAccessor;

/**
 * GUI 受保护字段的读取入口。
 *
 * <p>上游 Inventory Tweaks 通过访问转换器（{@code invtweaks_at.cfg}）把
 * {@code GuiContainer.guiLeft/guiTop/xSize/ySize} 与 {@code GuiScreen.buttonList}
 * 开成 public；本模组用两个 Mixin 访问器实现同样的事，这里做一层强转封装，
 * 让移植过来的代码改动最小。
 */
public final class GuiAccess {

    private GuiAccess() {}

    public static int guiLeft(GuiContainer gui) {
        return ((MixinGuiContainerAccessor) (Object) gui).hashup$getGuiLeft();
    }

    public static int guiTop(GuiContainer gui) {
        return ((MixinGuiContainerAccessor) (Object) gui).hashup$getGuiTop();
    }

    public static int xSize(GuiContainer gui) {
        return ((MixinGuiContainerAccessor) (Object) gui).hashup$getXSize();
    }

    public static int ySize(GuiContainer gui) {
        return ((MixinGuiContainerAccessor) (Object) gui).hashup$getYSize();
    }

    @SuppressWarnings("unchecked")
    public static List<GuiButton> buttonList(GuiScreen screen) {
        return (List<GuiButton>) ((MixinGuiScreenAccessor) (Object) screen).hashup$getButtonList();
    }

    public static void setButtonList(GuiScreen screen, List<GuiButton> buttons) {
        ((MixinGuiScreenAccessor) (Object) screen).hashup$setButtonList(buttons);
    }
}

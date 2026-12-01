package com.hbm.hashup.mixin.client;

import net.minecraft.client.gui.inventory.GuiContainer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * {@code guiLeft/guiTop/xSize/ySize} 是 GuiContainer 的 protected 字段，
 * 排序按钮要按它们定位。上游靠访问转换器，这里用 Mixin 访问器。
 */
@Mixin(GuiContainer.class)
public interface MixinGuiContainerAccessor {

    @Accessor("guiLeft")
    int hashup$getGuiLeft();

    @Accessor("guiTop")
    int hashup$getGuiTop();

    @Accessor("xSize")
    int hashup$getXSize();

    @Accessor("ySize")
    int hashup$getYSize();
}

package com.hbm.hashup.mixin.client;

import java.util.List;

import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * {@link GuiScreen#buttonList} 是 protected，上游 Inventory Tweaks 用访问转换器
 * （{@code invtweaks_at.cfg}）把它开成 public。本模组不引入访问转换器，改用 Mixin 访问器。
 */
@Mixin(GuiScreen.class)
public interface MixinGuiScreenAccessor {

    @Accessor("buttonList")
    @SuppressWarnings("rawtypes")
    List hashup$getButtonList();

    @Accessor("buttonList")
    @SuppressWarnings("rawtypes")
    void hashup$setButtonList(List buttons);
}

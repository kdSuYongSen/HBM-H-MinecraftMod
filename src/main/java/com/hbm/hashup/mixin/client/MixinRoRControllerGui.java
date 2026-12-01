package com.hbm.hashup.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/**
 * 中文化 RoR 控制器面板的提示标题（截图：Usable functions: setfreqfreq 等）。
 *
 * <p>标题 "Usable functions:" 是硬编码字符串；下方 FUN: 功能名是协议指令名，
 * 保持英文原样。</p>
 */
@Mixin(value = com.hbm.inventory.gui.GUIScreenRadioTorchController.class, remap = false)
public abstract class MixinRoRControllerGui {

    @ModifyConstant(method = "func_73863_a", constant = @Constant(stringValue = "Usable functions:"), remap = false)
    private String hbmhashup$localizeUsableTitle(String original) {
        return "可用指令:";
    }
}

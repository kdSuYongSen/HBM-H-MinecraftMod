package com.hbm.hashup.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/**
 * 中文化 RoR 读数器面板的提示标题（截图：Readable values: connected/freq/rx/type）。
 *
 * <p>标题 "Readable values:" 是硬编码字符串；下方 VAL: 功能名（connected/freq/rx/type）
 * 是协议指令名，保持英文原样以免玩家无法据此输入命令。</p>
 *
 * <p>HBM 自有类，remap=false；drawScreen 的混淆名 func_73863_a 在 deobf 环境同样可解析。</p>
 */
@Mixin(value = com.hbm.inventory.gui.GUIScreenRadioTorchReader.class, remap = false)
public abstract class MixinRoRReaderGui {

    @ModifyConstant(method = "func_73863_a", constant = @Constant(stringValue = "Readable values:"), remap = false)
    private String hbmhashup$localizeReadableTitle(String original) {
        return "可读数值:";
    }
}

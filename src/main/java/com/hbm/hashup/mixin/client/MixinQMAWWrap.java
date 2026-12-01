package com.hbm.hashup.mixin.client;

import com.hbm.hashup.manual.CjkWrapper;
import com.hbm.qmaw.GuiQMAW;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 修复 HBM 手册正文在中文/日文等无空格语言下的溢出。
 *
 * <p>{@code GuiQMAW} 只在空格、{@code [[}、{@code <br>} 处断行；中文整段无空格，
 * 会被当成一行绘制，超出窗口。这里在 {@code compose}（模板替换完成、正文最终成形）
 * 返回前调用 {@link CjkWrapper}，按 {@code xSize - 29} 像素宽度预先插入 {@code <br>}。</p>
 *
 * <p>目标为 HBM 自有方法，故 {@code remap = false}；为避免在未重映射的 Mixin 中
 * 直接引用 MC 成员，字体渲染器的获取放在普通类 {@link CjkWrapper} 里完成。</p>
 */
@Mixin(value = GuiQMAW.class, remap = false)
public abstract class MixinQMAWWrap {

    @Shadow
    protected int xSize;

    @Inject(method = "compose", at = @At("RETURN"), cancellable = true)
    private void hbmhashup$wrapCjk(String contents, CallbackInfoReturnable<String> cir) {
        String result = cir.getReturnValue();
        if (result == null || result.isEmpty()) {
            return;
        }
        try {
            cir.setReturnValue(CjkWrapper.wrap(result, this.xSize - 29));
        } catch (Throwable ignored) {
            // 换行失败时保留原文，避免影响手册正常显示
        }
    }
}

package com.hbm.hashup.mixin.client;

import com.hbm.hashup.optifine.GlStateGuard;
import com.hbm.hashup.optifine.OptiFineIntegration;

import net.minecraft.client.renderer.tileentity.TileEntityRendererDispatcher;
import net.minecraft.tileentity.TileEntity;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 每个方块实体渲染完之后把 GL 状态恢复成原版期望值。
 *
 * <p>
 * 只在检测到 OptiFine 时生效：原版对这些状态泄漏比较宽容，装 OptiFine 后
 * 会缓存渲染状态，泄漏就会变成可见的「半透明 / 缺面 / 贴图错乱」。
 * 放在 TAIL 而不是 HEAD：上一个 TESR 结束时已经清理，下一个自然从干净状态开始。
 * </p>
 */
@Mixin(TileEntityRendererDispatcher.class)
public class MixinTesrStateGuard {

    @Inject(method = "renderTileEntityAt", at = @At("RETURN"))
    private void hashup$restoreGlState(TileEntity tile, double x, double y, double z, float partialTicks,
        CallbackInfo ci) {
        if (OptiFineIntegration.isInstalled()) {
            GlStateGuard.restoreAfterTesr();
        }
    }
}

package com.hbm.hashup.mixin.client;

import com.kdsys.reactionindustry.config.RIOptions;

import net.minecraft.client.renderer.texture.TextureMap;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * CoFHTweaks 风格的「禁用材质动画」开关。
 *
 * <p>
 * 原版每 tick 会为水、熔岩、火焰、传送门等动画贴图逐帧上传纹理，
 * 在集显/低端机上是一笔固定开销。关闭后这些贴图停在第一帧，画面不再流动。
 * </p>
 */
@Mixin(TextureMap.class)
public class MixinTextureMapAnimations {

    @Inject(method = "updateAnimations", at = @At("HEAD"), cancellable = true)
    private void hashup$skipAnimations(CallbackInfo ci) {
        if (RIOptions.disableTextureAnimations()) {
            ci.cancel();
        }
    }
}

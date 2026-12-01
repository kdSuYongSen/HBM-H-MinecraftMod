package com.hbm.hashup.mixin.light;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.hbm.hashup.light.PortableLightTracker;

import net.minecraft.world.World;

/**
 * 移动光源：抬高实体亮度。
 *
 * <p>
 * 实体（怪物、掉落物、其他玩家）的渲染亮度走的是
 * {@code Render#getWorldFromRenderManager().getLightBrightness(x, y, z)}，
 * 最终返回 {@code WorldProvider.lightBrightnessTable[方块光]}，
 * 也就是 0-1 的浮点亮度。
 * </p>
 *
 * <p>
 * 这里把方块光抬上去之后取同一张亮度表里的值，
 * 让实体和方块的明暗保持一致（不会出现「方块很亮但怪物黑得像剪影」）。
 * </p>
 */
@Mixin(World.class)
public class MixinWorldEntityLight {

    @Inject(method = "getLightBrightness", at = @At("RETURN"))
    private void hbmhashup$portableLight(int x, int y, int z, CallbackInfoReturnable<Float> cir) {
        int boost = PortableLightTracker.levelAt(x + 0.5D, y + 0.5D, z + 0.5D);
        if (boost <= 0) {
            return;
        }
        World self = (World) (Object) this;
        float brightness = self.provider.lightBrightnessTable[boost];
        if (brightness > cir.getReturnValue()) {
            cir.setReturnValue(brightness);
        }
    }
}

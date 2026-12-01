package com.hbm.hashup.mixin.light;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.hbm.hashup.light.PortableLightTracker;

import net.minecraft.world.EnumSkyBlock;
import net.minecraft.world.World;

/**
 * 移动光源：抬高方块光照。
 *
 * <p>
 * 1.7.10 里方块的最终亮度走的是
 * {@code Block.getMixedBrightnessForBlock(world, x, y, z)} →
 * {@code world.getLightBrightnessForSkyBlocks(x, y, z, blockLight)} →
 * {@code world.getSkyBlockTypeBrightness(EnumSkyBlock.Block, x, y, z)}。
 * </p>
 *
 * <p>
 * 所以只要在最后这一步把方块光抬上去，
 * 方块、树叶、水面、TESR 渲染的机器（HBM 的多结构方块）都会一起被照亮，
 * 而且完全不用往世界里真的放光源方块。
 * </p>
 */
@Mixin(World.class)
public class MixinWorldBlockLight {

    @Inject(method = "getSkyBlockTypeBrightness", at = @At("RETURN"))
    private void hbmhashup$portableLight(EnumSkyBlock type, int x, int y, int z,
        CallbackInfoReturnable<Integer> cir) {
        if (type != EnumSkyBlock.Block) {
            // 天空光不动，手持灯不应该把白天也照成白天之外的样子
            return;
        }
        int boost = PortableLightTracker.levelAt(x + 0.5D, y + 0.5D, z + 0.5D);
        if (boost > cir.getReturnValue()) {
            cir.setReturnValue(boost);
        }
    }
}

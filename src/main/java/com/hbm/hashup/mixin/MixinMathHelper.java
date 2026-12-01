package com.hbm.hashup.mixin;

import com.hbm.hashup.perf.FastMath;

import net.minecraft.util.MathHelper;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;

/**
 * 把 {@link MathHelper#sin(float)} / {@link MathHelper#cos(float)} 换成可配置算法。
 *
 * <p>
 * 这里用 {@link Overwrite} 而不是 {@code @Inject}：这两个方法每秒被调用几十万次，
 * 可取消注入每次都会分配 {@code CallbackInfoReturnable}，反而比原版更慢。
 * BetterFPS 用 ASM 直接替换方法体，这里用 Overwrite 达到同样效果。
 * </p>
 *
 * <p>
 * 算法实现在 {@link com.hbm.hashup.perf.MathAlgorithm}，默认 Riven's Half；
 * 选 Java Math 时等价于原版（都基于 {@link Math#sin(double)}）。
 * </p>
 */
@Mixin(MathHelper.class)
public class MixinMathHelper {

    @Overwrite
    public static float sin(float value) {
        return FastMath.sin(value);
    }

    @Overwrite
    public static float cos(float value) {
        return FastMath.cos(value);
    }
}

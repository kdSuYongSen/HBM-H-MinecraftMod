package com.hbm.hashup.mixin;

import com.hbm.hashup.HashUP;
import com.hbm.render.loader.HFRWavefrontObject;

import net.minecraft.util.ResourceLocation;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * 把 HBM 聚变环模型的加载重定向到本模组的修改版。
 *
 * <p>等离子体需要「内径更大、外径略小」的径向重映射（只缩厚度），这无法用
 * {@code glScaled} 这类线性变换实现——等比缩放会连内径一起缩小，反而更贴内圈。
 * 因此直接改写 OBJ 顶点：{@code assets/hbmhashup/models/fusion/torus.obj} 里
 * {@code o Plasma} 段的径向由 {@code 5.0..6.0} 重映射为 {@code 5.2..5.85}，
 * 其余部件与原文完全一致。</p>
 *
 * <p>拦截 {@link HFRWavefrontObject} 的 {@code (ResourceLocation, boolean)} 构造
 * （真正的加载入口；单参数构造只是委托到这里），只匹配
 * {@code hbm:models/fusion/torus.obj}，不影响其它模型。</p>
 *
 * <p>注意：本 Mixin 为 {@code remap = false}，因此不能用
 * {@code ResourceLocation.getResourceDomain()/getResourcePath()} 这类会被混淆的 MC 方法，
 * 改用不受混淆影响的 {@code toString()} 比较。</p>
 */
@Mixin(value = HFRWavefrontObject.class, remap = false)
public abstract class MixinFusionModelRedirect {

    private static final String TARGET = "hbm:models/fusion/torus.obj";
    private static final String REPLACEMENT_DOMAIN = "hbmhashup";
    private static final String REPLACEMENT_PATH = "models/fusion/torus.obj";

    @ModifyVariable(
        method = "<init>(Lnet/minecraft/util/ResourceLocation;Z)V",
        at = @At("HEAD"),
        argsOnly = true,
        ordinal = 0)
    private static ResourceLocation hbmhashup$redirectFusionModel(ResourceLocation original) {
        if (original == null) {
            return null;
        }
        if (TARGET.equals(original.toString())) {
            HashUP.LOG.info("[fusion-model] redirecting {} -> {}:{}", original, REPLACEMENT_DOMAIN, REPLACEMENT_PATH);
            return new ResourceLocation(REPLACEMENT_DOMAIN, REPLACEMENT_PATH);
        }
        return original;
    }
}

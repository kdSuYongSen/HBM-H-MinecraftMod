package com.hbm.hashup.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

import com.kdsys.reactionindustry.config.RIOptions;

import net.minecraft.entity.Entity;

/**
 * 超视距：把实体可见距离因子从原版硬编码的 64.0D 改为可配置值。
 *
 * <p>原版 {@code Entity.isInRangeToRenderDist} 用
 * {@code 平均边长 × 64 × renderDistanceWeight} 判定实体是否渲染，
 * 结果大多数实体超过约 64 格就被裁掉，即使区块视距更大也看不到远处的生物 / 载具 / HBM 实体。</p>
 *
 * <p>这里把 64.0D 替换成 {@link RIOptions#renderDistance()}（默认 64 = 原版行为，
 * 可调到 256）。视锥远平面由原版的 {@code 视距chunk × 32} 提供，
 * 配合设置界面同步区块视距后可完整覆盖该距离，因此远处的模型与贴图都能正常渲染。</p>
 *
 * <p>注意：HBM 中大量大型实体（黑洞、导弹、核弹、Boss 等）覆写了
 * {@code isInRangeToRenderDist} 并返回固定超大值或放大了 renderDistanceWeight，
 * 它们不经过本注入点，原本就能超视距渲染，逻辑保持不变。</p>
 */
@Mixin(Entity.class)
public abstract class MixinEntityRenderDistance {

    @ModifyConstant(method = "isInRangeToRenderDist", constant = @Constant(doubleValue = 64.0D))
    private double hbmhashup$superViewRenderDistance(double original) {
        return RIOptions.renderDistance();
    }
}

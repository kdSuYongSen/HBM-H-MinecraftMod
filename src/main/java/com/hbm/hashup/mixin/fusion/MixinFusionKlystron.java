package com.hbm.hashup.mixin.fusion;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.hbm.hashup.fusion.FusionKlystronTuning;
import com.hbm.tileentity.machine.fusion.TileEntityFusionKlystron;

import net.minecraft.util.MathHelper;

/**
 * 聚变调速管的输出上限放大（默认 100 万 → 400 万 KyU/t），并让压缩空气消耗随输出一起涨。
 *
 * <p>
 * 只改「目标值上限」这一处入口，<b>不动</b> {@code updateEntity} 里的换算：
 * {@code powerReq = ceil(outputTarget × 节流系数)} 依旧是 1 KyU = 1 HE，
 * 所以目标提到 400 万时电力输入（以及 100 倍的电力缓存）会自动跟着涨到 400 万 HE/t / 4 亿 HE。
 * </p>
 *
 * <p>
 * 空气同理：原版固定 {@code ceil(2500 × 节流系数)} mB/t，与输出多少无关，等于越往上调越「白嫖」空气。
 * 这里把这次 ceil 重定向成 {@code 2500 × 节流系数 × max(1, 目标/100 万)}：100 万及以下仍是 2500 mB/t，
 * 400 万就是 10,000 mB/t。<b>需求判定和扣除用的是同一个值</b>，所以空气不够会直接降速/停机，不会出现
 * 「按旧价判定、按新价扣费」的错位。
 * </p>
 *
 * <p>
 * 这个类只挂原版方法（tick 收口 + OpenComputers 的 setOutput clamp + 空气消耗），走 refmap 重映射，
 * dev 环境（MCP 名）和生产环境（srg 名）都能生效；模组自身的方法（GUI 输入、红石指令）
 * 由 {@link MixinFusionKlystronControl} 处理，因为那些方法名不在混淆表里。
 * </p>
 */
@Mixin(value = TileEntityFusionKlystron.class)
public abstract class MixinFusionKlystron {

    @Shadow
    public long outputTarget;

    /**
     * 本 tick 正在计算的调速管目标值。
     *
     * <p>
     * 重定向 {@code Math.ceil} 时拿不到局部变量，而 tile entity 的 tick 是服务端单线程逐个跑的，
     * 所以在 tick 开头记一份给重定向用就够了（静态字段、按目标类共享，不会串到别的方块）。
     * </p>
     */
    @Unique
    private static long hashup$tickTarget;

    /** 读档 / 其它途径塞进来的超限目标值统一收口，避免先按超限值算一帧电费。 */
    @Inject(method = "updateEntity", at = @At("HEAD"), require = 0)
    private void hashup$clampTargetEachTick(CallbackInfo ci) {
        long max = FusionKlystronTuning.maxOutput();
        if (this.outputTarget > max) {
            this.outputTarget = max;
        }
        hashup$tickTarget = this.outputTarget;
    }

    /**
     * 空气消耗：原版 {@code int airReq = (int)Math.ceil(2500.0 × factor)}（本方法里第二次 Math.ceil）。
     * 判定和扣费都引用这个局部变量，所以改这里一次就同时改了两边。
     */
    @Redirect(
        method = "updateEntity",
        at = @At(value = "INVOKE", target = "Ljava/lang/Math;ceil(D)D", ordinal = 1),
        require = 0)
    private static double hashup$scaleAirCost(double baseCost) {
        return Math.ceil(baseCost * FusionKlystronTuning.airMultiplier(hashup$tickTarget));
    }

    /**
     * OpenComputers 的 setOutput：原版是 {@code MathHelper.clamp_double(arg, 0, 1000000)}。
     * 这里重定向那次 clamp，避免在 Mixin 里引用 li.cil.oc 的类（未装 OC 时会验证失败）。
     */
    @Redirect(
        method = "setOutput",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/util/MathHelper;clamp_double(DDD)D"),
        require = 0)
    private static double hashup$ocSetTarget(double value, double min, double max) {
        return MathHelper.clamp_double(value, min, FusionKlystronTuning.maxOutput());
    }
}

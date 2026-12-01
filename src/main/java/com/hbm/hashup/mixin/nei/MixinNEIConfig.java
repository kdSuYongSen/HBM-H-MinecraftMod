package com.hbm.hashup.mixin.nei;

import com.hbm.hashup.HashUP;
import com.kdsys.reactionindustry.config.RIOptions;

import net.minecraft.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 让「显示隐藏内容」开关同时作用于 NEI。
 *
 * <p>HBM 的 {@code NEIConfig.loadConfig()} 里有一批 {@code API.hideItem(...)} 调用，
 * 把秘密枪械、{@code ingot_metal}、开启状态的机器、{@code dummy_*}、{@code conveyor}、
 * 粉木系列等从 NEI 物品面板彻底移除——即使它们在创造标签页里可见，NEI 也搜不到。</p>
 *
 * <p>这里拦截这些 {@code hideItem} 调用：开关开启时直接跳过（NEI 保持显示，
 * 现有配方与图标随之可见）；关闭时通过反射恢复原行为，避免对 NEI 产生编译期依赖。</p>
 *
 * <p>目标类用字符串 {@code targets} 指定：NEI 未安装时 {@code com.hbm.main.NEIConfig}
 * 不会被加载，本 Mixin 由独立的 {@code required:false} 配置承载，会自动跳过而不影响启动。</p>
 */
@Mixin(targets = "com.hbm.main.NEIConfig", remap = false)
public abstract class MixinNEIConfig {

    /** 本次 loadConfig 里被跳过的 hideItem 次数，仅用于日志确认拦截生效。 */
    private static int hashup$skippedHides;

    /**
     * NEI 2.6+ 的 {@code IConfigureNEI} 多了 {@code getName()} / {@code getVersion()}，
     * 而 HBM 1.0.27 是针对老版 NEI 编译的，只实现了 {@code loadConfig()}。
     * 结果就是新版 NEI 发现这个插件后一调用就 {@code AbstractMethodError}，整个配置被跳过
     * （HBM 的配方分类、隐藏规则全都不生效）。这里补上两个方法，让老插件在新 NEI 上继续工作。
     */
    public String getName() {
        return "Hbm's Nuclear Tech (HBM-HashUP compat)";
    }

    public String getVersion() {
        return "1.0";
    }

    @Redirect(
        method = "loadConfig",
        at = @At(
            value = "INVOKE",
            target = "Lcodechicken/nei/api/API;hideItem(Lnet/minecraft/item/ItemStack;)V"))
    private void hbmhashup$keepNeiVisible(ItemStack stack) {
        if (RIOptions.showHiddenContent()) {
            hashup$skippedHides++;
            return;
        }
        // 保持 HBM 原行为：反射调用，避免编译期依赖 NEI
        try {
            Class.forName("codechicken.nei.api.API")
                .getMethod("hideItem", ItemStack.class)
                .invoke(null, stack);
        } catch (Throwable ignored) {
            // NEI 未安装或 API 变更时忽略
        }
    }

    @Inject(method = "loadConfig", at = @At("RETURN"))
    private void hashup$logHideSummary(CallbackInfo ci) {
        if (RIOptions.showHiddenContent()) {
            HashUP.LOG.info("[nei] suppressed {} hideItem calls (showHiddenContent=true)", hashup$skippedHides);
        }
    }
}

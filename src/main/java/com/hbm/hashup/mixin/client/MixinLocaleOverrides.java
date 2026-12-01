package com.hbm.hashup.mixin.client;

import java.util.List;
import java.util.Map;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.hbm.hashup.lang.LangOverrides;

import net.minecraft.client.resources.IResourceManager;
import net.minecraft.client.resources.Locale;

/**
 * 在 MC 加载完所有资源域的语言文件后，用 HashUP 的覆盖表修正 HBM 自带的未翻译键。
 *
 * <p>背景：资源域按 mod 加载顺序覆盖，hbm 在 hbmhashup 之后加载，
 * 所以放在 {@code assets/hbmhashup/lang/} 的修正键会被 HBM 自带的英文原文覆盖。
 * 通过在本方法 TAIL 注入，可在所有域加载完毕后做最终覆盖，确保中文玩家看到译文。</p>
 *
 * <p>只对真正需要翻译的描述性键做覆盖（见 {@link LangOverrides}），
 * 专有名词 / 枪械型号 / 歌曲名等保持原样。</p>
 */
@Mixin(Locale.class)
public abstract class MixinLocaleOverrides {

    @Shadow
    Map<String, String> field_135032_a;

    @Inject(method = "loadLocaleDataFiles", at = @At("TAIL"))
    private void hbmhashup$applyLangOverrides(IResourceManager manager, List<String> languages, CallbackInfo ci) {
        LangOverrides.applyTo(field_135032_a, languages);
    }
}

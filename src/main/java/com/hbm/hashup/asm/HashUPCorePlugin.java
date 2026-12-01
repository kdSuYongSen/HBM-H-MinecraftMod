package com.hbm.hashup.asm;

import java.util.Map;

import cpw.mods.fml.relauncher.IFMLLoadingPlugin;

import com.kdsys.reactionindustry.config.RIOptions;

import makamys.coretweaks.CoreTweaksPlugin;

/**
 * HBM-HashUP 的 coremod 入口（FMLCorePlugin）。
 *
 * <p>这是一个薄包装：把内嵌 CoreTweaks 的早期 ASM 变换能力接入 HashUP 的 jar。
 * 当 CoreTweaks 在 config/hbmhashup-integrations.properties 中关闭时，不注册任何
 * ASM transformer、也不触发 CoreTweaks 的早期初始化，等价于未安装该组件。</p>
 *
 * <p>Mixin 仍由 MANIFEST 中的 TweakClass(MixinTweaker) 独立引导，与本 coremod 共存。</p>
 */
@IFMLLoadingPlugin.MCVersion("1.7.10")
public class HashUPCorePlugin implements IFMLLoadingPlugin {

    private final CoreTweaksPlugin delegate;

    public HashUPCorePlugin() {
        if (RIOptions.coreTweaksEnabled()) {
            delegate = new CoreTweaksPlugin();
        } else {
            delegate = null;
        }
    }

    @Override
    public String[] getASMTransformerClass() {
        return delegate != null ? delegate.getASMTransformerClass() : new String[0];
    }

    @Override
    public String getModContainerClass() {
        return null;
    }

    @Override
    public String getSetupClass() {
        return null;
    }

    @Override
    public void injectData(Map<String, Object> data) {
        // CoreTweaks 原有实现不使用 injectData
    }

    @Override
    public String getAccessTransformerClass() {
        return null;
    }
}

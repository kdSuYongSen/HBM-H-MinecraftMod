package com.hbm.hashup.integrations;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import makamys.neodymium.Neodymium;
import makamys.neodymium.util.Proxy;

/**
 * 只在客户端加载 Neodymium 的入口；由 {@link IntegratedTweaks} 通过反射调用，
 * 保证专用服务器不会碰到任何客户端渲染类。
 * 原逻辑来自 ReactionIndustry 的 com.kdsys.reactionindustry.client.NeodymiumBootstrap。
 */
@SideOnly(Side.CLIENT)
public final class NeodymiumBootstrap {

    private NeodymiumBootstrap() {}

    public static Proxy create() {
        return new Neodymium();
    }
}

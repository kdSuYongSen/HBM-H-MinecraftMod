package com.hbm.hashup.view;

import com.kdsys.reactionindustry.config.RIOptions;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.util.MathHelper;

/**
 * 超视距的运行时桥接：把 RIOptions 中的「实体渲染距离（格）」同步到客户端区块视距，
 * 保证实体可见距离、视锥远平面与区块渲染范围三者一致。
 *
 * <p>原理：原版 {@code EntityRenderer.setupCameraTransform} 里
 * {@code farPlaneDistance = renderDistanceChunks * 16}，实际投影用
 * {@code farPlaneDistance * 2}（即 chunks * 32）。因此只要
 * {@code chunks >= renderDistance / 16}，视锥就一定覆盖实体渲染距离。</p>
 *
 * <p>服务端下发的区块范围同样由 C15 包里的 renderDistanceChunks 决定（上限 16 chunks），
 * 与 RIOptions 的 MAX=256 格正好一致，所以本实现不越界、不会让区块缺失，
 * HBM 的方块实体模型与贴图都能正常加载渲染。</p>
 */
@SideOnly(Side.CLIENT)
public final class ViewDistanceManager {

    private ViewDistanceManager() {}

    /** 把当前配置的实体渲染距离应用为原版区块视距，并重建区块渲染器。 */
    public static void apply() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc == null || mc.gameSettings == null) {
            return;
        }

        int blocks = RIOptions.renderDistance();
        int wanted = MathHelper.clamp_int(Math.round(blocks / 16.0F), 2, 16);
        // 区块预加载半径也要覆盖到视锥里，否则预加载的区块客户端根本收不到。
        int preload = RIOptions.chunkPreloadRadius();
        if (preload > 0) {
            wanted = Math.max(wanted, Math.min(preload, 16));
        }
        // 只升不降：避免玩家在设置里点「完成」时把原有视距（可能高于配置值）意外调低。
        int chunks = Math.max(mc.gameSettings.renderDistanceChunks, wanted);

        if (mc.gameSettings.renderDistanceChunks != chunks) {
            mc.gameSettings.renderDistanceChunks = chunks;
            mc.gameSettings.saveOptions();
        }

        // 重建 worldRenderer 网格，使新的 renderDistanceChunks 立即生效
        if (mc.renderGlobal != null) {
            mc.renderGlobal.loadRenderers();
        }
    }
}

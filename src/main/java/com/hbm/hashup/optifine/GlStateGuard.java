package com.hbm.hashup.optifine;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

import net.minecraft.client.renderer.OpenGlHelper;

import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL15;

/**
 * 把 GL 状态恢复到「原版继续渲染时所期望的样子」。
 *
 * <p>
 * HBM 的 TESR（机器、聚变环、多结构方块等）只 push/pop 矩阵，不保存 GL 状态，
 * 常见会留下：混合开启、深度写入关闭、光照开启、平滑着色、VBO 绑定未解绑、
 * 顶点数组客户端状态未关。原版对状态比较宽容，但 OptiFine 会缓存/复用渲染状态，
 * 于是表现为后续方块半透明、缺面、贴图错乱。
 * </p>
 *
 * <p>
 * 这里只做「恢复默认值」，不改变 HBM 自己在渲染期间设置的状态。
 * </p>
 */
@SideOnly(Side.CLIENT)
public final class GlStateGuard {

    private GlStateGuard() {}

    public static void restoreAfterTesr() {
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);

        // 混合：世界渲染默认关闭，只有特定 pass 才开
        GL11.glDisable(GL11.GL_BLEND);
        // HBM 有些渲染器会把混合函数改成奇怪的组合，恢复原版默认
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        // Alpha 测试：原版默认开启，阈值 0.1（HBM 有渲染器会把它设成 0.0 且不还原，
        // 之后所有带 alpha 的方块都会「透出来」）
        GL11.glEnable(GL11.GL_ALPHA_TEST);
        GL11.glAlphaFunc(GL11.GL_GREATER, 0.1F);
        // 深度写入 / 深度比较
        GL11.glDepthMask(true);
        GL11.glDepthFunc(GL11.GL_LEQUAL);
        // 多边形偏移：HBM 的覆盖层会用，默认关闭
        GL11.glDisable(GL11.GL_POLYGON_OFFSET_FILL);
        // 背面剔除：原版实体/方块 pass 默认开启
        GL11.glEnable(GL11.GL_CULL_FACE);
        // 光照：TESR pass 默认关闭，HBM 会临时开启
        GL11.glDisable(GL11.GL_LIGHTING);
        GL11.glShadeModel(GL11.GL_SMOOTH);

        // 解除 HBM 自定义 VBO 的绑定，避免 OptiFine 的 VBO 渲染器读到错误的 buffer
        GL15.glBindBuffer(GL15.GL_ARRAY_BUFFER, 0);

        // 关闭可能被遗留的客户端数组状态
        GL11.glDisableClientState(GL11.GL_VERTEX_ARRAY);
        GL11.glDisableClientState(GL11.GL_TEXTURE_COORD_ARRAY);
        GL11.glDisableClientState(GL11.GL_NORMAL_ARRAY);
        GL11.glDisableClientState(GL11.GL_COLOR_ARRAY);

        // 纹理单元回到默认，避免影响后续 GUI/实体渲染
        OpenGlHelper.setActiveTexture(OpenGlHelper.defaultTexUnit);
    }
}

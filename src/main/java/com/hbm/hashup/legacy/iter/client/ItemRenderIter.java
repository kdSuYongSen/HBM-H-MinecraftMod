package com.hbm.hashup.legacy.iter.client;

import org.lwjgl.opengl.GL11;

import com.hbm.render.item.ItemRenderBase;

import net.minecraft.client.Minecraft;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

/**
 * ITER 控制器的物品形态：直接把 3D 模型缩小塞进物品栏 / 手上。
 *
 * <p>
 * 和 HBM 的门类一个做法——继承 {@link ItemRenderBase}，它已经帮我们处理好
 * 物品栏那套「平移 (8,10) + 俯仰 -30° + 偏转 45° + 三轴镜像」的变换，
 * 我们只要把模型居中、按尺寸缩放再逐部件画一遍。
 * </p>
 *
 * <p>
 * 模型本体 x/z 各 ±7.07、y 0~5.06（原点在结构底面），所以先按 y 方向下移 2.5 居中。
 * 物品栏用 0.9 倍（约 12.7 像素宽，16×16 的格子放得下），手持/掉落用 0.35 倍。
 * </p>
 */
public class ItemRenderIter extends ItemRenderBase {

    private void bind(ResourceLocation texture) {
        Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
    }

    /** 画一遍整机（不含等离子体）。 */
    private void renderModel() {
        this.bind(IterRenderResources.GLASS);
        IterRenderResources.ITER_MODEL.renderPart("Windows");
        this.bind(IterRenderResources.MOTOR);
        IterRenderResources.ITER_MODEL.renderPart("Motors");
        this.bind(IterRenderResources.RAILS);
        IterRenderResources.ITER_MODEL.renderPart("Rails");
        this.bind(IterRenderResources.TOROIDAL);
        IterRenderResources.ITER_MODEL.renderPart("Toroidal");
        this.bind(IterRenderResources.TORUS);
        IterRenderResources.ITER_MODEL.renderPart("Torus");
        this.bind(IterRenderResources.SOLENOID);
        IterRenderResources.ITER_MODEL.renderPart("Solenoid");
    }

    /**
     * 物品栏里的摆位，参数照 HBM 自己那批大机器（太阳能锅炉 / 导弹装配台）：
     * **先平移再缩放**（这样 -2.5 是模型坐标里的半高，不会被缩放放大或缩小）。
     *
     * <p>
     * 缩放 1.15：模型宽 14.14，0.95 倍只有 13.4 像素，在一堆贴满格子的方块中间显得又小又"浮"；
     * 1.15 倍约 16.3 像素，和相邻方块一样饱满（-30° 俯视会把竖直方向压扁，不会真的溢出）。
     * </p>
     */
    @Override
    public void renderInventory() {
        GL11.glTranslated(0.0, -2.5, 0.0);
        GL11.glScaled(1.15, 1.15, 1.15);
    }

    @Override
    public void renderNonInv() {
        GL11.glTranslated(0.0, -2.5, 0.0);
        GL11.glScaled(0.35, 0.35, 0.35);
    }

    @Override
    public void renderCommon() {
        this.renderModel();
    }

    @Override
    public void renderCommonWithStack(ItemStack item) {
        // 模型在 renderCommon 里一次性画完
    }
}

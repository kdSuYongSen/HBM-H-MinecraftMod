package com.hbm.hashup.legacy.iter.client;

import org.lwjgl.opengl.GL11;

import com.hbm.render.item.ItemRenderBase;

import net.minecraft.client.Minecraft;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

/**
 * 等离子加热器的物品形态：只画模型里的 {@code Microwave} 段。
 *
 * <p>
 * 这一段在模型里的包围盒是 x ±2.25、y 0~4.75、z -19.75~-6，中心在 z≈-12.9，
 * 所以物品栏里要先平移回原点再缩放，不然会偏出去。
 * </p>
 */
public class ItemRenderPlasmaHeater extends ItemRenderBase {

    private void bind(ResourceLocation texture) {
        Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
    }

    /**
     * 摆位同 {@link ItemRenderIter}：先平移再缩放，平移量是模型坐标（Microwave 段的中心
     * 在 z=-12.875、半高 2.375）。
     *
     * <p>
     * 缩放 1.25：这一段本身只有 4.5 宽 × 4.75 高（长 13.75），0.95 倍在格子里就是一小截
     * 悬着的东西；放大到 1.25 才和旁边的方块一个量级。
     * </p>
     */
    @Override
    public void renderInventory() {
        GL11.glTranslated(0.0, -2.375, 12.875);
        GL11.glScaled(1.25, 1.25, 1.25);
    }

    @Override
    public void renderNonInv() {
        GL11.glTranslated(0.0, -2.375, 12.875);
        GL11.glScaled(0.3, 0.3, 0.3);
    }

    @Override
    public void renderCommon() {
        this.bind(IterRenderResources.MICROWAVE_TEXTURE);
        IterRenderResources.ITER_MODEL.renderPart("Microwave");
    }

    @Override
    public void renderCommonWithStack(ItemStack item) {}
}

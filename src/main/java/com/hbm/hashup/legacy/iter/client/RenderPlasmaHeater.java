package com.hbm.hashup.legacy.iter.client;

import org.lwjgl.opengl.GL11;

import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;

/**
 * 等离子加热器的外观：直接渲染 ITER 模型里的 {@code Microwave} 组。
 *
 * <p>
 * 模型文件 {@code models/reactors/iter.obj} 里，微波加热段位于 z = -19.75 ~ -6，
 * 而机器本体（控制器）在 z = 0，所以先按朝向转，再往前推 18 格，
 * 让梁头正好罩住 11 格外的反应堆注入环——这段偏移和上游 {@code RenderPlasmaHeater} 一致。
 * </p>
 */
public class RenderPlasmaHeater extends TileEntitySpecialRenderer {

    @Override
    public void renderTileEntityAt(TileEntity te, double x, double y, double z, float partialTicks) {
        GL11.glPushMatrix();
        GL11.glTranslatef((float) x + 0.5F, (float) y, (float) z + 0.5F);
        GL11.glEnable(GL11.GL_CULL_FACE);
        GL11.glEnable(GL11.GL_LIGHTING);
        GL11.glShadeModel(GL11.GL_SMOOTH);

        switch (te.getBlockMetadata() - 10) {
            case 2:
                GL11.glRotatef(0.0F, 0.0F, 1.0F, 0.0F);
                break;
            case 3:
                GL11.glRotatef(180.0F, 0.0F, 1.0F, 0.0F);
                break;
            case 4:
                GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
                break;
            case 5:
                GL11.glRotatef(270.0F, 0.0F, 1.0F, 0.0F);
                break;
            default:
                break;
        }

        GL11.glTranslatef(0.0F, 0.0F, 18.0F);
        this.bindTexture(IterRenderResources.MICROWAVE_TEXTURE);
        IterRenderResources.ITER_MODEL.renderPart("Microwave");

        GL11.glShadeModel(GL11.GL_FLAT);
        GL11.glPopMatrix();
    }
}

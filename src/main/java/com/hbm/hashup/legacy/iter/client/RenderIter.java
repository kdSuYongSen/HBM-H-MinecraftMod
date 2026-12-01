package com.hbm.hashup.legacy.iter.client;

import org.lwjgl.opengl.GL11;

import com.hbm.hashup.legacy.iter.TileEntityIter;

import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;

/**
 * ITER 本体渲染（X5491 的 {@code RenderITER}，1:1）。
 *
 * <p>
 * 壳体方块本身设成不可见（{@code getRenderType() = -1}），整台机器都是这个模型画出来的：
 * 玻璃窗、电机、导轨、环向场线圈、包层（torus）、螺线管（Solenoid，跟着转子转）、以及等离子体。
 * </p>
 *
 * <p>
 * 模型原点在结构底面中心，所以要先 {@code y - 2}（控制器在中间层 iy=2）。
 * 转子角度用 {@code lastRotor → rotor} 按 {@code partialTicks} 插值，等离子体整圈自转 +
 * 按罐内液位缩放，颜色取等离子种类。
 * </p>
 */
public class RenderIter extends TileEntitySpecialRenderer {

    @Override
    public void renderTileEntityAt(TileEntity te, double x, double y, double z, float partialTicks) {
        TileEntityIter iter = (TileEntityIter) te;

        GL11.glPushMatrix();
        GL11.glTranslatef((float) x + 0.5F, (float) y - 2.0F, (float) z + 0.5F);
        GL11.glEnable(GL11.GL_CULL_FACE);
        GL11.glEnable(GL11.GL_LIGHTING);
        GL11.glShadeModel(GL11.GL_SMOOTH);

        this.bindTexture(IterRenderResources.GLASS);
        IterRenderResources.ITER_MODEL.renderPart("Windows");
        this.bindTexture(IterRenderResources.MOTOR);
        IterRenderResources.ITER_MODEL.renderPart("Motors");
        this.bindTexture(IterRenderResources.RAILS);
        IterRenderResources.ITER_MODEL.renderPart("Rails");
        this.bindTexture(IterRenderResources.TOROIDAL);
        IterRenderResources.ITER_MODEL.renderPart("Toroidal");

        switch (iter.blanket) {
            case 1:
                this.bindTexture(IterRenderResources.TORUS_TUNGSTEN);
                break;
            case 2:
                this.bindTexture(IterRenderResources.TORUS_DESH);
                break;
            case 3:
                this.bindTexture(IterRenderResources.TORUS_CHLOROPHYTE);
                break;
            case 4:
                this.bindTexture(IterRenderResources.TORUS_VAPORWAVE);
                break;
            default:
                this.bindTexture(IterRenderResources.TORUS);
                break;
        }
        IterRenderResources.ITER_MODEL.renderPart("Torus");

        GL11.glPushMatrix();
        GL11.glRotated(iter.lastRotor + (iter.rotor - iter.lastRotor) * partialTicks, 0.0D, 1.0D, 0.0D);
        this.bindTexture(IterRenderResources.SOLENOID);
        IterRenderResources.ITER_MODEL.renderPart("Solenoid");
        GL11.glPopMatrix();

        if (iter.plasma.getFill() > 0) {
            GL11.glPushMatrix();
            GL11.glRotated(System.currentTimeMillis() / 50D % 360D, 0.0D, 1.0D, 0.0D);

            GL11.glDisable(GL11.GL_LIGHTING);
            GL11.glDisable(GL11.GL_ALPHA_TEST);
            GL11.glEnable(GL11.GL_BLEND);
            GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE);
            GL11.glDepthMask(false);

            int color = iter.plasma.getTankType().getColor();
            double alpha = (double) iter.plasma.getFill() / (double) iter.plasma.getMaxFill();

            int r = (int) (((color & 0xFF0000) >> 16) / 2 * alpha);
            int g = (int) (((color & 0xFF00) >> 8) / 2 * alpha);
            int b = (int) ((color & 0xFF) / 2 * alpha);

            GL11.glColor3b((byte) r, (byte) g, (byte) b);

            GL11.glTranslatef(0.0F, 2.5F, 0.0F);
            GL11.glScaled(1.0D, alpha, 1.0D);
            GL11.glTranslatef(0.0F, -2.5F, 0.0F);

            this.bindTexture(IterRenderResources.PLASMA);
            IterRenderResources.ITER_MODEL.renderPart("Plasma");

            GL11.glEnable(GL11.GL_LIGHTING);
            GL11.glEnable(GL11.GL_ALPHA_TEST);
            GL11.glDisable(GL11.GL_BLEND);
            GL11.glDepthMask(true);

            GL11.glPopMatrix();
        }

        GL11.glShadeModel(GL11.GL_FLAT);
        GL11.glPopMatrix();
    }
}

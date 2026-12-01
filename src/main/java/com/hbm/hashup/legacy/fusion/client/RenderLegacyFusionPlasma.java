package com.hbm.hashup.legacy.fusion.client;

import org.lwjgl.opengl.GL11;

import com.hbm.hashup.legacy.fusion.BlockLegacyFusionPlasma;
import com.hbm.hashup.legacy.fusion.FusionRenderIds;

import cpw.mods.fml.client.registry.ISimpleBlockRenderingHandler;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.IIcon;
import net.minecraft.util.MathHelper;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

/**
 * 聚变堆等离子方块的自定义渲染。
 *
 * <p>
 * 旧版的等离子其实就是一块「满亮度 + 动画贴图 + 无碰撞」的方块，视觉上比较平。这里用
 * {@link ISimpleBlockRenderingHandler} 画两层：
 * </p>
 * <ul>
 *   <li><b>外壳</b>：整格大小的半透明立方体，用 {@code plasma.png} 的动画帧（贴图自带
 *       {@code .mcmeta}，20 帧乒乓循环），颜色偏品红、alpha 随时间与方块坐标脉动；</li>
 *   <li><b>内核</b>：0.28~0.72 的小立方体，颜色更白、alpha 更高，隔着外壳能看出一团发亮的核心。</li>
 * </ul>
 *
 * <p>
 * 两个细节：</p>
 * <ul>
 *   <li>相邻格也是等离子时跳过那一面——32 格环上大量面是互相贴着的，不跳过会重叠出硬边；</li>
 *   <li>亮度固定 0xF000F0（满亮），所以关灯也看得见；相位用坐标哈希，环上每一格脉动不同步。</li>
 * </ul>
 */
public class RenderLegacyFusionPlasma implements ISimpleBlockRenderingHandler {

    /** 面亮度近似原版的方向衰减，避免看起来是一坨平色。 */
    private static final float SHADE_TOP = 1.0F;
    private static final float SHADE_BOTTOM = 0.62F;
    private static final float SHADE_Z = 0.86F;
    private static final float SHADE_X = 0.74F;

    @Override
    public void renderInventoryBlock(Block block, int metadata, int modelId, RenderBlocks renderer) {
        IIcon icon = block.getIcon(0, 0);
        Tessellator tess = Tessellator.instance;

        GL11.glPushMatrix();
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
        GL11.glTranslatef(-0.5F, -0.5F, -0.5F);

        renderer.setRenderBounds(0.0D, 0.0D, 0.0D, 1.0D, 1.0D, 1.0D);
        tess.startDrawingQuads();
        tess.setColorRGBA_F(1.0F, 0.72F, 0.98F, 0.85F);
        tess.setNormal(0.0F, -1.0F, 0.0F);
        renderer.renderFaceYNeg(block, 0.0D, 0.0D, 0.0D, icon);
        tess.setNormal(0.0F, 1.0F, 0.0F);
        renderer.renderFaceYPos(block, 0.0D, 0.0D, 0.0D, icon);
        tess.setNormal(0.0F, 0.0F, -1.0F);
        renderer.renderFaceZNeg(block, 0.0D, 0.0D, 0.0D, icon);
        tess.setNormal(0.0F, 0.0F, 1.0F);
        renderer.renderFaceZPos(block, 0.0D, 0.0D, 0.0D, icon);
        tess.setNormal(-1.0F, 0.0F, 0.0F);
        renderer.renderFaceXNeg(block, 0.0D, 0.0D, 0.0D, icon);
        tess.setNormal(1.0F, 0.0F, 0.0F);
        renderer.renderFaceXPos(block, 0.0D, 0.0D, 0.0D, icon);
        tess.draw();

        GL11.glDisable(GL11.GL_BLEND);
        GL11.glPopMatrix();
        renderer.setRenderBounds(0.0D, 0.0D, 0.0D, 1.0D, 1.0D, 1.0D);
    }

    @Override
    public boolean renderWorldBlock(IBlockAccess world, int x, int y, int z, Block block, int modelId,
        RenderBlocks renderer) {
        Tessellator tess = Tessellator.instance;
        IIcon icon = block.getIcon(0, 0);
        if (icon == null) {
            return false;
        }
        tess.setBrightness(0xF000F0);

        float time = hashup$time();
        int hash = (x * 73856093) ^ (y * 19349663) ^ (z * 83492791);
        float phase = (hash & 0xFF) / 255.0F;
        // sin 的相位差让环上每一格错开，看起来像等离子在流动
        float wave = MathHelper.sin(time * 0.08F + phase * 6.2831855F);

        // 外壳：整格半透明
        float outerAlpha = 0.36F + 0.12F * wave;
        renderer.setRenderBounds(0.0D, 0.0D, 0.0D, 1.0D, 1.0D, 1.0D);
        hashup$faces(world, renderer, tess, block, x, y, z, icon, 1.0F, 0.52F, 0.95F, outerAlpha, true);

        // 内核：小立方体，更亮
        renderer.setRenderBounds(0.28D, 0.28D, 0.28D, 0.72D, 0.72D, 0.72D);
        hashup$faces(
            world,
            renderer,
            tess,
            block,
            x,
            y,
            z,
            icon,
            1.0F,
            0.86F,
            1.0F,
            Math.min(0.95F, outerAlpha + 0.32F),
            false);

        renderer.setRenderBounds(0.0D, 0.0D, 0.0D, 1.0D, 1.0D, 1.0D);
        // 复位颜色，避免把品红"漏"给后面渲染的方块
        tess.setColorOpaque_F(1.0F, 1.0F, 1.0F);
        return true;
    }

    private static void hashup$faces(IBlockAccess world, RenderBlocks renderer, Tessellator tess, Block block, int x,
        int y, int z, IIcon icon, float r, float g, float b, float a, boolean skipNeighbours) {
        boolean negY = !skipNeighbours || world.getBlock(x, y - 1, z) != block;
        boolean posY = !skipNeighbours || world.getBlock(x, y + 1, z) != block;
        boolean negZ = !skipNeighbours || world.getBlock(x, y, z - 1) != block;
        boolean posZ = !skipNeighbours || world.getBlock(x, y, z + 1) != block;
        boolean negX = !skipNeighbours || world.getBlock(x - 1, y, z) != block;
        boolean posX = !skipNeighbours || world.getBlock(x + 1, y, z) != block;

        if (negY) {
            tess.setColorRGBA_F(r * SHADE_BOTTOM, g * SHADE_BOTTOM, b * SHADE_BOTTOM, a);
            tess.setNormal(0.0F, -1.0F, 0.0F);
            renderer.renderFaceYNeg(block, x, y, z, icon);
        }
        if (posY) {
            tess.setColorRGBA_F(r * SHADE_TOP, g * SHADE_TOP, b * SHADE_TOP, a);
            tess.setNormal(0.0F, 1.0F, 0.0F);
            renderer.renderFaceYPos(block, x, y, z, icon);
        }
        if (negZ) {
            tess.setColorRGBA_F(r * SHADE_Z, g * SHADE_Z, b * SHADE_Z, a);
            tess.setNormal(0.0F, 0.0F, -1.0F);
            renderer.renderFaceZNeg(block, x, y, z, icon);
        }
        if (posZ) {
            tess.setColorRGBA_F(r * SHADE_Z, g * SHADE_Z, b * SHADE_Z, a);
            tess.setNormal(0.0F, 0.0F, 1.0F);
            renderer.renderFaceZPos(block, x, y, z, icon);
        }
        if (negX) {
            tess.setColorRGBA_F(r * SHADE_X, g * SHADE_X, b * SHADE_X, a);
            tess.setNormal(-1.0F, 0.0F, 0.0F);
            renderer.renderFaceXNeg(block, x, y, z, icon);
        }
        if (posX) {
            tess.setColorRGBA_F(r * SHADE_X, g * SHADE_X, b * SHADE_X, a);
            tess.setNormal(1.0F, 0.0F, 0.0F);
            renderer.renderFaceXPos(block, x, y, z, icon);
        }
    }

    /** 世界时间 + 半 tick 级插值（{@code mc.timer} 在 1.7.10 是 private，这里自己补）。 */
    private static float hashup$time() {
        Minecraft mc = Minecraft.getMinecraft();
        World world = mc.theWorld;
        long ticks = world == null ? 0L : world.getTotalWorldTime();
        float subTick = (System.currentTimeMillis() % 50L) / 50.0F;
        return (float) (ticks % 100000L) + subTick;
    }

    @Override
    public boolean shouldRender3DInInventory(int modelId) {
        return true;
    }

    @Override
    public int getRenderId() {
        return FusionRenderIds.plasma;
    }
}

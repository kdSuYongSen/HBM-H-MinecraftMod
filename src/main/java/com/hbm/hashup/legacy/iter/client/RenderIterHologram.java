package com.hbm.hashup.legacy.iter.client;

import org.lwjgl.opengl.GL11;

import com.hbm.hashup.legacy.iter.IterBuilder;
import com.hbm.hashup.legacy.iter.TileEntityIterStruct;
import com.hbm.render.util.SmallBlockPronter;

import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

/**
 * ITER 壳体的 3D 全息预览，和旧聚变堆的 {@code RenderLegacyFusionHologram} 是同一套做法。
 *
 * <p>
 * 挂在**结构核心**上（本体成型后核心就没了，全息也就不需要了）：玩家拿投影器右键核心开/关，
 * 潜行 + 右键则直接一键组装。
 * </p>
 *
 * <ul>
 *   <li>已经摆对的格子 → 暗青色，缓慢呼吸；</li>
 *   <li>缺失 / 摆错 / 被占用的格子 → **红色闪烁**，波浪从下往上扫；</li>
 *   <li>结构核心自己那一格不画（它本来就在那儿，20 tick 后会变成机器本体）。</li>
 * </ul>
 *
 * <p>
 * 368 格逐帧 {@code getBlock}，只在打开时渲染，玩家离得远（&gt; 96 格）直接跳过。
 * </p>
 */
public class RenderIterHologram extends TileEntitySpecialRenderer {

    private static final double MAX_DISTANCE_SQ = 96.0D * 96.0D;
    private static final int WIDTH = IterBuilder.WIDTH;

    @Override
    public void renderTileEntityAt(TileEntity tile, double x, double y, double z, float partial) {
        if (!(tile instanceof TileEntityIterStruct)) {
            return;
        }
        TileEntityIterStruct core = (TileEntityIterStruct) tile;
        if (!core.hologram) {
            return;
        }
        World world = core.getWorldObj();
        if (world == null) {
            return;
        }

        EntityPlayer player = Minecraft.getMinecraft().thePlayer;
        if (player != null
            && player.getDistanceSq(tile.xCoord + 0.5D, tile.yCoord + 0.5D, tile.zCoord + 0.5D) > MAX_DISTANCE_SQ) {
            return;
        }

        float time = (float) (world.getTotalWorldTime() % 100000L) + partial;

        GL11.glPushMatrix();
        GL11.glTranslated(x, y, z);
        GL11.glDisable(GL11.GL_LIGHTING);
        OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240.0F, 240.0F);
        this.bindTexture(TextureMap.locationBlocksTexture);

        SmallBlockPronter.startDrawing();
        Tessellator tess = Tessellator.instance;

        for (int iy = 0; iy < 5; iy++) {
            int layer = IterBuilder.layerIndex(iy);
            for (int dx = 0; dx < 15; dx++) {
                for (int dz = 0; dz < 15; dz++) {
                    // 结构核心自己那一格：不画
                    if (dx == WIDTH && iy == IterBuilder.CORE_Y && dz == WIDTH) {
                        continue;
                    }
                    Block expected = IterBuilder.blockFor(TileEntityIterStruct.layout[layer][dx][dz]);
                    if (expected == null) {
                        continue;
                    }
                    int wx = tile.xCoord + dx - WIDTH;
                    int wy = tile.yCoord + iy;
                    int wz = tile.zCoord + dz - WIDTH;

                    if (world.getBlock(wx, wy, wz) == expected) {
                        // 已就位：青色呼吸
                        float breathe = 0.14F + 0.06F * MathHelper.sin(time * 0.06F + (dx + dz) * 0.15F);
                        tess.setColorRGBA_F(0.30F, 0.90F, 1.0F, breathe);
                    } else {
                        // 缺失/错误：红色闪烁，波浪从下往上扫
                        float pulse = 0.45F
                            + 0.35F * MathHelper.sin(time * 0.18F + iy * 1.1F + (dx + dz) * 0.25F);
                        tess.setColorRGBA_F(1.0F, 0.15F, 0.12F, pulse);
                    }

                    SmallBlockPronter.drawSmolBlockAt(expected, 0, (float) (dx - WIDTH), (float) iy, (float) (dz - WIDTH));
                }
            }
        }

        SmallBlockPronter.draw();
        GL11.glEnable(GL11.GL_LIGHTING);
        GL11.glPopMatrix();
    }
}

package com.hbm.hashup.legacy.fusion.client;

import org.lwjgl.opengl.GL11;

import com.hbm.hashup.legacy.fusion.FusionBuilder;
import com.hbm.hashup.legacy.fusion.FusionStructure;
import com.hbm.hashup.legacy.fusion.TileEntityLegacyFusion;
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
 * 聚变堆的 3D 全息预览（"3D 提示器"），照着新聚变堆/ICF 的 {@code SmallBlockPronter} 那套做的：
 * 把整座 17×5×17 的结构按模板画成一格一格的小方块。
 *
 * <ul>
 *   <li>已经摆对的格子 → 暗青色，缓慢呼吸；</li>
 *   <li>缺失 / 摆错 / 被占用的格子 → **红色闪烁**，这就是"报错"的部分，和 ICF 激光器那套 3D 报错同款；</li>
 *   <li>舱门按位置推算朝向，正面贴图也能对上。</li>
 * </ul>
 *
 * <p>
 * 开关由 {@link TileEntityLegacyFusion#hologram} 控制（投影器右键切换，走 TE 同步）。
 * 685 格每帧 685 次 {@code getBlock}，比 HBM 自己的 ICF 预览多一点，但只在打开时渲染，
 * 且玩家离得远（&gt; 96 格）就直接跳过。
 * </p>
 */
public class RenderLegacyFusionHologram extends TileEntitySpecialRenderer {

    private static final double MAX_DISTANCE_SQ = 96.0D * 96.0D;

    @Override
    public void renderTileEntityAt(TileEntity tile, double x, double y, double z, float partial) {
        if (!(tile instanceof TileEntityLegacyFusion)) {
            return;
        }
        TileEntityLegacyFusion fusion = (TileEntityLegacyFusion) tile;
        if (!fusion.hologram) {
            return;
        }
        World world = fusion.getWorldObj();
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

        for (int layer = 0; layer < 5; layer++) {
            for (int dx = 0; dx < 17; dx++) {
                for (int dz = 0; dz < 17; dz++) {
                    char c = FusionStructure.characterAt(layer, dx, dz);
                    if (c == ' ') {
                        continue;
                    }
                    Block expected = FusionStructure.blockFor(c);
                    if (expected == null) {
                        continue;
                    }
                    int wx = tile.xCoord + dx - FusionStructure.CORE_X;
                    int wy = tile.yCoord + layer - FusionStructure.CORE_LAYER;
                    int wz = tile.zCoord + dz - FusionStructure.CORE_Z;

                    if (world.getBlock(wx, wy, wz) == expected) {
                        // 已就位：青色呼吸
                        float breathe = 0.14F + 0.06F * MathHelper.sin(time * 0.06F + (dx + dz) * 0.15F);
                        tess.setColorRGBA_F(0.30F, 0.90F, 1.0F, breathe);
                    } else {
                        // 缺失/错误：红色闪烁，波浪从下往上扫
                        float pulse = 0.45F
                            + 0.35F * MathHelper.sin(time * 0.18F + layer * 1.1F + (dx + dz) * 0.25F);
                        tess.setColorRGBA_F(1.0F, 0.15F, 0.12F, pulse);
                    }

                    int meta = c == 'A' ? FusionBuilder.hatchMeta(dx, dz) : 0;
                    SmallBlockPronter.drawSmolBlockAt(
                        expected,
                        meta,
                        (float) (dx - FusionStructure.CORE_X),
                        (float) (layer - FusionStructure.CORE_LAYER),
                        (float) (dz - FusionStructure.CORE_Z));
                }
            }
        }

        SmallBlockPronter.draw();
        GL11.glEnable(GL11.GL_LIGHTING);
        GL11.glPopMatrix();
    }
}

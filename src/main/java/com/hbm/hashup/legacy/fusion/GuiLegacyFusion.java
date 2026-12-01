package com.hbm.hashup.legacy.fusion;

import java.util.ArrayList;
import java.util.List;

import org.lwjgl.opengl.GL11;

import com.hbm.hashup.gui.GuiTextLayout;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.resources.I18n;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StatCollector;

/**
 * 旧聚变堆控制器的界面，贴图直接沿用旧版 {@code gui_fusion_multiblock.png}（176×222）。
 *
 * <p>
 * 布局和原版一致：左边水罐、右边氘/氚罐、中间 4 个聚变核心槽 + 保险丝槽、左下电池槽与能量条。
 * 顶部中间的「运行中」指示灯用贴图里的 (240,0) 图元。
 * </p>
 *
 * <p>
 * 这里刻意不继承 HBM 的 {@code GuiInfoContainer}：它实现了 NEI 的 {@code INEIGuiHandler}，
 * 而本工程编译期没有 NEI，会直接编译不过。所以液体条/能量条都自己画，tooltip 用原版的
 * {@link #drawHoveringText}。
 * </p>
 */
@SideOnly(Side.CLIENT)
public class GuiLegacyFusion extends GuiContainer {

    private static final ResourceLocation TEXTURE = new ResourceLocation(
        "hbmhashup:textures/gui/gui_fusion_multiblock.png");

    private static final int TANK_W = 16;
    private static final int TANK_H = 70;
    private static final int ENERGY_X = 26;
    private static final int TANK_WATER_X = 8;
    private static final int TANK_DEUTERIUM_X = 134;
    private static final int TANK_TRITIUM_X = 152;
    /** 罐子 / 能量条的底边（贴图里 88 那一行）。 */
    private static final int BAR_BOTTOM = 88;

    /**
     * 状态文字的可用区域。
     *
     * <p>
     * 面板顶部中间 x=79..96、y=17..34 是上游的「运行中」指示灯插座（贴图里烘死的白框），
     * 状态文字放在那儿会直接压在灯上；而顶部那条带子只有 170px 宽，
     * 德语「BESCHICHTUNG BESCHÄDIGT」这类文案根本放不下。
     * </p>
     *
     * <p>
     * 所以状态文字挪到机器主体下方的空档：x=44..132、y=99..138，
     * 这一片在贴图里是纯背景色（198,198,198），实测一个非背景像素都没有。
     * 宽度取 88 是因为槽位边框画到 x=43。
     * </p>
     */
    private static final int STATUS_CENTER_X = 88;
    private static final int STATUS_MAX_WIDTH = 88;
    private static final int STATUS_Y_STATE = 101;
    private static final int STATUS_Y_COATING = 113;

    private final TileEntityLegacyFusion fusion;

    public GuiLegacyFusion(ContainerLegacyFusion container) {
        super(container);
        this.fusion = container.getFusion();
        this.xSize = 176;
        this.ySize = 222;
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partial) {
        super.drawScreen(mouseX, mouseY, partial);

        hashup$tankTooltip(mouseX, mouseY, TANK_WATER_X, 0, "hbmhashup.fusion.water");
        hashup$tankTooltip(mouseX, mouseY, TANK_DEUTERIUM_X, 1, "hbmhashup.fusion.deuterium");
        hashup$tankTooltip(mouseX, mouseY, TANK_TRITIUM_X, 2, "hbmhashup.fusion.tritium");

        // 能量条
        int x0 = this.guiLeft + ENERGY_X;
        int y0 = this.guiTop + BAR_BOTTOM - TANK_H;
        if (mouseX >= x0 && mouseX < x0 + TANK_W && mouseY >= y0 && mouseY < this.guiTop + BAR_BOTTOM) {
            List<String> lines = new ArrayList<String>();
            lines.add(StatCollector.translateToLocal("hbmhashup.fusion.energy"));
            lines.add(String.format("%,d / %,d HE", this.fusion.getPower(), this.fusion.getMaxPower()));
            this.drawHoveringText(lines, mouseX, mouseY, this.fontRendererObj);
        }
    }

    private void hashup$tankTooltip(int mouseX, int mouseY, int localX, int index, String labelKey) {
        int x0 = this.guiLeft + localX;
        int y0 = this.guiTop + BAR_BOTTOM - TANK_H;
        if (mouseX < x0 || mouseX >= x0 + TANK_W || mouseY < y0 || mouseY >= this.guiTop + BAR_BOTTOM) {
            return;
        }
        List<String> lines = new ArrayList<String>();
        // 罐子本身知道自己装的是什么，优先显示液体自己的名字（能看出装错液体）
        String own = null;
        try {
            own = this.fusion.tanks[index].getTankType()
                .getLocalizedName();
        } catch (Throwable ignored) {
            // 极端情况下拿不到就退回标签
        }
        lines.add(own == null || own.isEmpty() ? StatCollector.translateToLocal(labelKey) : own);
        lines.add(String.format(
            "%,d / %,d mB",
            this.fusion.tanks[index].getFill(),
            this.fusion.tanks[index].getMaxFill()));
        this.drawHoveringText(lines, mouseX, mouseY, this.fontRendererObj);
    }

    @Override
    protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
        // 上游用 I18n.format(getInventoryName())，默认键是 container.fusionMultiblock
        // （HBM 自己还留着这个语言条目，zh_CN 就是「大型聚变反应堆」）
        String name = this.fusion.hasCustomInventoryName()
            ? this.fusion.getInventoryName()
            : I18n.format(this.fusion.getInventoryName());
        this.fontRendererObj.drawString(name, this.xSize / 2 - this.fontRendererObj.getStringWidth(name) / 2, 6,
            4210752);
        this.fontRendererObj.drawString(I18n.format("container.inventory"), 8, this.ySize - 96 + 2, 4210752);

        // 第一行：结构 / 运行状态（旧版就是靠界面上的红字提示结构不完整）
        String state;
        if (!this.fusion.structureOk) {
            state = "§c" + StatCollector.translateToLocal("hbmhashup.fusion.badStructure");
        } else if (this.fusion.running) {
            state = "§a" + StatCollector.translateToLocal("hbmhashup.fusion.running");
        } else {
            state = "§7" + StatCollector.translateToLocal("hbmhashup.fusion.idle");
        }

        // 第二行：涂层（116 格钨块）是否完好 —— 决定发电量是 100k 还是 200k
        String coating = StatCollector.translateToLocal(
            this.fusion.coatingOk ? "hbmhashup.fusion.coatingOn" : "hbmhashup.fusion.coatingOff");
        String coatingText = (this.fusion.coatingOk ? "§e" : "§8") + coating;

        // 两行一起算缩放系数，保证字号一致（不会一行大一行小）。
        // 各语言长度差异很大（德语「BESCHICHTUNG FEHLT」有 104px），
        // 超宽时按比例缩小，缩到看不清就截断加省略号 —— 无论如何都不会画出面板。
        List<String> lines = new ArrayList<String>();
        lines.add(state);
        lines.add(coatingText);
        float scale = GuiTextLayout.fitScale(this.fontRendererObj, lines, STATUS_MAX_WIDTH);

        GuiTextLayout.drawScaled(this.fontRendererObj, state, STATUS_CENTER_X, STATUS_Y_STATE, 0xFFFFFF, scale,
            false, STATUS_MAX_WIDTH);
        GuiTextLayout.drawScaled(this.fontRendererObj, coatingText, STATUS_CENTER_X, STATUS_Y_COATING, 0xFFFFFF,
            scale, false, STATUS_MAX_WIDTH);
    }

    @Override
    protected void drawGuiContainerBackgroundLayer(float partial, int mouseX, int mouseY) {
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.mc.getTextureManager()
            .bindTexture(TEXTURE);
        this.drawTexturedModalRect(this.guiLeft, this.guiTop, 0, 0, this.xSize, this.ySize);

        // 能量条用贴图里自带的那一段（原版就是从 (192, 0) 起的高度条），比纯色矩形好看
        int energy = (int) (this.fusion.getPower() * TANK_H / this.fusion.getMaxPower());
        if (energy > 0) {
            this.drawTexturedModalRect(
                this.guiLeft + ENERGY_X,
                this.guiTop + BAR_BOTTOM - energy,
                192,
                TANK_H - energy,
                TANK_W,
                energy);
        }

        if (this.fusion.running) {
            this.drawTexturedModalRect(this.guiLeft + 80, this.guiTop + 18, 240, 0, 16, 16);
        }

        // 三个罐子必须最后画：renderTank 会自己绑定液体的贴图，之后不能再画本界面贴图
        this.fusion.tanks[0].renderTank(this.guiLeft + TANK_WATER_X, this.guiTop + BAR_BOTTOM, this.zLevel, TANK_W, TANK_H);
        this.fusion.tanks[1]
            .renderTank(this.guiLeft + TANK_DEUTERIUM_X, this.guiTop + BAR_BOTTOM, this.zLevel, TANK_W, TANK_H);
        this.fusion.tanks[2]
            .renderTank(this.guiLeft + TANK_TRITIUM_X, this.guiTop + BAR_BOTTOM, this.zLevel, TANK_W, TANK_H);
    }
}

package com.hbm.hashup.legacy;

import org.lwjgl.opengl.GL11;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.inventory.Slot;
import net.minecraft.util.IIcon;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StatCollector;

/**
 * 历史机器的通用界面，外观参考 HBM 原版机器 GUI：
 * 橄榄色金属面板 + 深色槽位边框 + 红色进度条 + 右侧竖向能量条。
 *
 * <p>底图 {@code assets/hbmhashup/textures/gui/legacy_machine.png}，
 * 槽位边框直接取自 HBM 装配机 GUI 的 18×18 图元，保证和原版一致；
 * 面板其余部分按 HBM 的配色（{@code 148,143,121} / {@code 120,119,112} / {@code 199,193,163}）重绘。</p>
 */
@SideOnly(Side.CLIENT)
public class GuiLegacyMachine extends GuiContainer {

    private static final ResourceLocation TEXTURE = new ResourceLocation(
        "hbmhashup:textures/gui/legacy_machine.png");

    /** 底图：机器面板 0..82、背包区 82..166。 */
    private static final int BASE_U = 0;
    private static final int BASE_V = 0;
    /** 18×18 槽位边框图元。 */
    private static final int SLOT_U = 176;
    private static final int SLOT_V = 0;
    /** 32×14 进度条轨道。 */
    private static final int TRACK_U = 176;
    private static final int TRACK_V = 20;
    /** 14×38 能量条外框。 */
    private static final int ENERGY_U = 176;
    private static final int ENERGY_V = 40;

    private static final int TRACK_X = 72;
    private static final int TRACK_Y = 38;
    private static final int TRACK_W = 36;
    private static final int TRACK_H = 10;

    private static final int ENERGY_X = 152;
    private static final int ENERGY_Y = 16;
    private static final int ENERGY_W = 14;
    private static final int ENERGY_H = 38;

    private final TileEntityLegacyMachine te;

    public GuiLegacyMachine(ContainerLegacyMachine container) {
        super(container);
        this.te = container.getTileEntity();
        this.xSize = 176;
        this.ySize = 166;
    }

    @Override
    protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.mc.getTextureManager()
            .bindTexture(TEXTURE);

        int left = this.guiLeft;
        int top = this.guiTop;
        this.drawTexturedModalRect(left, top, BASE_U, BASE_V, 176, 166);

        // 槽位：用 HBM 原版的 18×18 边框逐个套在容器槽位上
        for (Object obj : this.inventorySlots.inventorySlots) {
            Slot slot = (Slot) obj;
            this.drawTexturedModalRect(
                left + slot.xDisplayPosition - 1,
                top + slot.yDisplayPosition - 1,
                SLOT_U,
                SLOT_V,
                18,
                18);
        }

        drawMachineIcon(left, top);
        drawProgress(left, top);
        drawEnergy(left, top);
    }

    /** 右上角画机器本体贴图，和 HBM 机器 GUI 的「方块预览」一致。 */
    private void drawMachineIcon(int left, int top) {
        BlockLegacyMachine block = LegacyContent.machine(te.getDef().id);
        if (block == null) {
            return;
        }
        IIcon icon = block.getIcon(0, 0);
        if (icon == null) {
            return;
        }
        this.mc.getTextureManager()
            .bindTexture(TextureMap.locationBlocksTexture);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.drawTexturedModelRectFromIcon(left + 154, top + 1, icon, 16, 16);
        this.mc.getTextureManager()
            .bindTexture(TEXTURE);
    }

    private void drawProgress(int left, int top) {
        if (te.getDef()
            .kind != LegacyMachineKind.PROCESSOR) {
            return;
        }
        this.drawTexturedModalRect(left + TRACK_X, top + TRACK_Y, TRACK_U, TRACK_V, TRACK_W, TRACK_H);

        int inner = TRACK_W - 4;
        int filled = (int) (inner * (te.getProgress() / (float) te.getProcessTicks()));
        if (filled > 0) {
            // HBM 的进度条是红色刻度条：底色 + 顶部高光 + 每 4px 一道暗刻线
            int x0 = left + TRACK_X + 2;
            int y0 = top + TRACK_Y + 2;
            drawRect(x0, y0, x0 + filled, y0 + TRACK_H - 4, 0xFF8C1F1F);
            drawRect(x0, y0, x0 + filled, y0 + 1, 0xFFD94A3A);
            for (int sx = 0; sx < filled; sx += 4) {
                drawRect(x0 + sx, y0, x0 + sx + 1, y0 + TRACK_H - 4, 0xFF6E1414);
            }
        }
    }

    private void drawEnergy(int left, int top) {
        if (te.getMaxPower() <= 0) {
            return;
        }
        this.drawTexturedModalRect(left + ENERGY_X, top + ENERGY_Y, ENERGY_U, ENERGY_V, ENERGY_W, ENERGY_H);

        int innerX = left + ENERGY_X + 2;
        int innerY = top + ENERGY_Y + 2;
        int innerW = ENERGY_W - 4;
        int innerH = ENERGY_H - 4;
        int filled = (int) (innerH * (te.getPower() / (double) te.getMaxPower()));
        if (filled > 0) {
            drawRect(innerX, innerY + innerH - filled, innerX + innerW, innerY + innerH, 0xFF2E5FBF);
            drawRect(innerX, innerY + innerH - filled, innerX + innerW, innerY + innerH - filled + 1, 0xFF7FB2FF);
        }
    }

    @Override
    protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
        String title = StatCollector.translateToLocal(te.getName());
        this.fontRendererObj.drawString(title, 8, 4, 0xFFF1EAD0);

        if (te.getDef().waterSlot >= 0) {
            String water = StatCollector.translateToLocal("hbmhashup.gui.water") + ": "
                + te.getWater()
                + " / "
                + TileEntityLegacyMachine.WATER_CAPACITY
                + " mB";
            this.fontRendererObj.drawString(water, 8, 62, 0xFF2E4A6E);
        }

        if (te.getMaxPower() > 0) {
            String energy = String.format("%,d / %,d HE", te.getPower(), te.getMaxPower());
            this.fontRendererObj.drawString(energy, 8, 73, 0xFF3A3628);
        }

        if (te.getDef()
            .kind == LegacyMachineKind.GENERATOR && te.getBurnMax() > 0) {
            int percent = (int) (100 * (te.getBurnTime() / (float) te.getBurnMax()));
            this.fontRendererObj.drawString("Fuel " + percent + "%", 78, 22, 0xFF3A3628);
        }
        if (te.getDef().mode == LegacyRecipeMode.FUEL_SMELT) {
            this.fontRendererObj.drawString("Heat " + te.getHeat(), 78, 22, 0xFF5A2A14);
        }
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        super.drawScreen(mouseX, mouseY, partialTicks);

        int relX = mouseX - this.guiLeft;
        int relY = mouseY - this.guiTop;

        if (te.getMaxPower() > 0 && relX >= ENERGY_X && relX < ENERGY_X + ENERGY_W
            && relY >= ENERGY_Y
            && relY < ENERGY_Y + ENERGY_H) {
            String tip = String.format("%,d / %,d HE", te.getPower(), te.getMaxPower());
            this.drawCreativeTabHoveringText(tip, mouseX, mouseY);
        } else if (te.getDef()
            .kind == LegacyMachineKind.PROCESSOR
            && relX >= TRACK_X
            && relX < TRACK_X + TRACK_W
            && relY >= TRACK_Y
            && relY < TRACK_Y + TRACK_H) {
                int percent = (int) (100 * (te.getProgress() / (float) te.getProcessTicks()));
                String tip = percent + "%";
                if (te.getPower() < te.getDef().consumption) {
                    tip += " (no power)";
                }
                this.drawCreativeTabHoveringText(tip, mouseX, mouseY);
            }
    }
}

package com.hbm.hashup.legacy.iter;

import org.lwjgl.opengl.GL11;

import com.hbm.inventory.gui.GuiInfoContainer;
import com.hbm.packet.PacketDispatcher;
import com.hbm.packet.toserver.AuxButtonPacket;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.util.ResourceLocation;

/**
 * ITER 控制器界面（X5491 的 {@code GUIITER}，1:1）。
 *
 * <p>
 * 贴图沿用旧版的 {@code reactors/gui_fusion_multiblock.png}（176×222）：
 * 左边水罐、右边超浓密蒸汽罐、中间 34×34 的等离子罐，
 * 顶部一排是增殖进料/产物、覆层、副产物四个槽，左下是电池槽与能量条。
 * </p>
 *
 * <p>
 * 交互照原版：左下角的绿/灰按钮 = 磁体开关（发包给服务端翻转 {@code isOn}），
 * 鼠标悬停在磁体状态条上会显示 "Magnets are ON/OFF"，覆层温度不够时右上角闪警示图标。
 * </p>
 */
@SideOnly(Side.CLIENT)
public class GuiIter extends GuiInfoContainer {

    private static final ResourceLocation TEXTURE = new ResourceLocation(
        "hbmhashup:textures/gui/reactors/gui_fusion_multiblock.png");

    private final TileEntityIter iter;

    public GuiIter(InventoryPlayer invPlayer, TileEntityIter iter) {
        super(new ContainerIter(invPlayer, iter));
        this.iter = iter;
        this.xSize = 176;
        this.ySize = 222;
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        super.drawScreen(mouseX, mouseY, partialTicks);

        this.drawElectricityInfo(
            this,
            mouseX,
            mouseY,
            this.guiLeft + 71,
            this.guiTop + 108,
            34,
            16,
            this.iter.power,
            TileEntityIter.MAX_POWER);

        // 水 / 超浓密蒸汽 / 等离子
        this.iter.tanks[0].renderTankInfo(this, mouseX, mouseY, this.guiLeft + 26, this.guiTop + 54, 16, 52);
        this.iter.tanks[1].renderTankInfo(this, mouseX, mouseY, this.guiLeft + 134, this.guiTop + 54, 16, 52);
        this.iter.plasma.renderTankInfo(this, mouseX, mouseY, this.guiLeft + 71, this.guiTop + 54, 34, 34);

        String text = I18n.format(
            this.iter.isOn && this.iter.power >= TileEntityIter.POWER_REQ ? "hbmhashup.iter.magnets.on"
                : "hbmhashup.iter.magnets.off");
        this.drawCustomInfoStat(
            mouseX,
            mouseY,
            this.guiLeft + 76,
            this.guiTop + 94,
            24,
            12,
            mouseX,
            mouseY,
            new String[] { text });
    }

    @Override
    protected void mouseClicked(int x, int y, int button) {
        super.mouseClicked(x, y, button);

        // 磁体开关按钮
        if (this.guiLeft + 52 <= x && this.guiLeft + 52 + 18 > x
            && this.guiTop + 107 < y && this.guiTop + 107 + 18 >= y) {
            this.mc.getSoundHandler().playSound(
                PositionedSoundRecord.func_147674_a(new ResourceLocation("gui.button.press"), 1.0F));
            PacketDispatcher.wrapper.sendToServer(
                new AuxButtonPacket(this.iter.xCoord, this.iter.yCoord, this.iter.zCoord, 0, 0));
        }
    }

    @Override
    protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
        String name = this.iter.hasCustomInventoryName() ? this.iter.getInventoryName()
            : I18n.format(this.iter.getInventoryName());
        this.fontRendererObj.drawString(name, this.xSize / 2 - this.fontRendererObj.getStringWidth(name) / 2, 6,
            4210752);
        this.fontRendererObj.drawString(I18n.format("container.inventory"), 8, this.ySize - 96 + 2, 4210752);
    }

    @Override
    protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        Minecraft.getMinecraft().getTextureManager().bindTexture(TEXTURE);
        this.drawTexturedModalRect(this.guiLeft, this.guiTop, 0, 0, this.xSize, this.ySize);

        // 磁体按钮的按下态
        if (this.iter.isOn) {
            this.drawTexturedModalRect(this.guiLeft + 52, this.guiTop + 107, 176, 0, 18, 18);
        }

        // 磁体状态条
        if (this.iter.isOn && this.iter.power >= TileEntityIter.POWER_REQ) {
            this.drawTexturedModalRect(this.guiLeft + 76, this.guiTop + 94, 194, 0, 24, 12);
        }

        // 覆层耐温 ≥ 等离子温度才不显示警示
        if (this.iter.getShieldTemp() >= this.iter.plasma.getTankType().temperature) {
            this.drawTexturedModalRect(this.guiLeft + 97, this.guiTop + 17, 218, 0, 18, 18);
        }

        int energy = (int) this.iter.getPowerScaled(34L);
        this.drawTexturedModalRect(this.guiLeft + 71, this.guiTop + 108, 176, 25, energy, 16);

        int progress = (int) this.iter.getProgressScaled(17L);
        this.drawTexturedModalRect(this.guiLeft + 44, this.guiTop + 22, 176, 18, progress, 7);

        for (int t = 0; t < 2; t++) {
            this.iter.tanks[t].renderTank(this.guiLeft + 26 + 108 * t, this.guiTop + 106, this.zLevel, 16, 52);
        }

        this.iter.plasma.renderTank(this.guiLeft + 71, this.guiTop + 88, this.zLevel, 34, 34);
    }
}

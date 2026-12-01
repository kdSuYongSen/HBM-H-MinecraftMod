package com.hbm.hashup.legacy.iter;

import org.lwjgl.opengl.GL11;

import com.hbm.inventory.gui.GuiInfoContainer;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.util.ResourceLocation;

/**
 * 等离子加热器界面（176×168）。
 *
 * <p>
 * 贴图直接用旧版的 {@code gui_fusion_heater.png}：左边电池槽 + 能量条，
 * 中间三根竖罐（甲气体 / 等离子 / 乙气体），两侧上下各一个进气槽和空罐回收槽。
 * </p>
 */
@SideOnly(Side.CLIENT)
public class GuiPlasmaHeater extends GuiInfoContainer {

    private static final ResourceLocation TEXTURE = new ResourceLocation(
        "hbmhashup:textures/gui/reactors/gui_fusion_heater.png");

    private final TileEntityPlasmaHeater heater;

    public GuiPlasmaHeater(InventoryPlayer invPlayer, TileEntityPlasmaHeater heater) {
        super(new ContainerPlasmaHeater(invPlayer, heater));
        this.heater = heater;
        this.xSize = 176;
        this.ySize = 168;
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        super.drawScreen(mouseX, mouseY, partialTicks);

        this.heater.tanks[0].renderTankInfo(this, mouseX, mouseY, this.guiLeft + 62, this.guiTop + 17, 16, 52);
        this.heater.tanks[1].renderTankInfo(this, mouseX, mouseY, this.guiLeft + 134, this.guiTop + 17, 16, 52);
        this.heater.plasma.renderTankInfo(this, mouseX, mouseY, this.guiLeft + 98, this.guiTop + 17, 16, 52);
        this.drawElectricityInfo(
            this,
            mouseX,
            mouseY,
            this.guiLeft + 8,
            this.guiTop + 17,
            16,
            34,
            this.heater.power,
            TileEntityPlasmaHeater.MAX_POWER);
    }

    @Override
    protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
        String name = this.heater.hasCustomInventoryName() ? this.heater.getInventoryName()
            : I18n.format(this.heater.getInventoryName());
        this.fontRendererObj.drawString(name, this.xSize / 2 - this.fontRendererObj.getStringWidth(name) / 2, 6,
            4210752);
        this.fontRendererObj.drawString(I18n.format("container.inventory"), 8, this.ySize - 96 + 2, 4210752);
    }

    @Override
    protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        Minecraft.getMinecraft().getTextureManager().bindTexture(TEXTURE);
        this.drawTexturedModalRect(this.guiLeft, this.guiTop, 0, 0, this.xSize, this.ySize);

        int energy = (int) this.heater.getPowerScaled(34);
        this.drawTexturedModalRect(this.guiLeft + 8, this.guiTop + 51 - energy, 176, 34 - energy, 16, energy);

        this.heater.tanks[0].renderTank(this.guiLeft + 62, this.guiTop + 69, this.zLevel, 16, 52);
        this.heater.tanks[1].renderTank(this.guiLeft + 134, this.guiTop + 69, this.zLevel, 16, 52);
        this.heater.plasma.renderTank(this.guiLeft + 98, this.guiTop + 69, this.zLevel, 16, 52);
    }
}

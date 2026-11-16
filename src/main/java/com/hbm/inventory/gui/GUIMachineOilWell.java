package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerMachineOilWell;
import com.hbm.tileentity.machine.oil.TileEntityOilDrillBase;
import com.hbm.util.i18n.I18nUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class GUIMachineOilWell extends GuiInfoContainer {
   private static ResourceLocation texture = new ResourceLocation("hbm:textures/gui/machine/gui_well.png");
   private TileEntityOilDrillBase derrick;

   public GUIMachineOilWell(InventoryPlayer invPlayer, TileEntityOilDrillBase tedf) {
      super(new ContainerMachineOilWell(invPlayer, tedf));
      this.derrick = tedf;
      this.xSize = 184;
      this.ySize = 190;
   }

   public void drawScreen(int mouseX, int mouseY, float f) {
      super.drawScreen(mouseX, mouseY, f);
      this.derrick.tanks[0].renderTankInfo(this, mouseX, mouseY, this.guiLeft + 76, this.guiTop + 74 - 52, 16, 52);
      this.derrick.tanks[1].renderTankInfo(this, mouseX, mouseY, this.guiLeft + 112, this.guiTop + 74 - 52, 16, 52);
      if (this.derrick.tanks.length >= 3) {
         this.derrick.tanks[2].renderTankInfo(this, mouseX, mouseY, this.guiLeft + 54, this.guiTop + 45, 6, 32);
      }

      String[] upgradeText = new String[]{
         I18nUtil.resolveKey("desc.gui.upgrade"),
         I18nUtil.resolveKey("desc.gui.upgrade.speed"),
         I18nUtil.resolveKey("desc.gui.upgrade.power"),
         I18nUtil.resolveKey("desc.gui.upgrade.afterburner"),
         I18nUtil.resolveKey("desc.gui.upgrade.overdrive")
      };
      this.drawCustomInfoStat(mouseX, mouseY, this.guiLeft + 160, this.guiTop + 21, 8, 8, mouseX, mouseY, upgradeText);
      this.drawElectricityInfo(this, mouseX, mouseY, this.guiLeft + 8, this.guiTop + 22, 16, 34, this.derrick.power, this.derrick.getMaxPower());
   }

   protected void drawGuiContainerForegroundLayer(int i, int j) {
      String name = this.derrick.hasCustomInventoryName() ? this.derrick.getInventoryName() : I18n.format(this.derrick.getInventoryName(), new Object[0]);
      this.fontRendererObj.drawString(name, 126 - this.fontRendererObj.getStringWidth(name) / 2, 10, 4210752);
      this.fontRendererObj.drawString(I18n.format("container.inventory", new Object[0]), 12, this.ySize - 96 + 2, 4210752);
   }

   protected void drawGuiContainerBackgroundLayer(float p_146976_1_, int p_146976_2_, int p_146976_3_) {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
      this.drawTexturedModalRect(this.guiLeft, this.guiTop, 0, 0, this.xSize, this.ySize);
      int i = (int)(this.derrick.getPower() * 34L / this.derrick.getMaxPower());
      this.drawTexturedModalRect(this.guiLeft + 8, this.guiTop + 56 - i, 184, 34 - i, 16, i);
      int k = this.derrick.indicator;
      if (k != 0) {
         this.drawTexturedModalRect(this.guiLeft + 50, this.guiTop + 19, 184 + (k - 1) * 14, 34, 14, 14);
      }

      if (this.derrick.tanks.length < 3) {
         this.drawTexturedModalRect(this.guiLeft + 48, this.guiTop + 44, 200, 0, 18, 34);
      }

      this.derrick.tanks[0].renderTank(this.guiLeft + 76, this.guiTop + 74, this.zLevel, 16, 52);
      this.derrick.tanks[1].renderTank(this.guiLeft + 112, this.guiTop + 74, this.zLevel, 16, 52);
      if (this.derrick.tanks.length > 2) {
         this.derrick.tanks[2].renderTank(this.guiLeft + 54, this.guiTop + 77, this.zLevel, 6, 32);
      }

      this.drawInfoPanel(this.guiLeft + 160, this.guiTop + 21, 8, 8, 8);
   }
}

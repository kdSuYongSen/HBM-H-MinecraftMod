// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/inventory/gui/GUIMachineCryoDistill.java（1:1，仅重写包名）
package com.hbm.hashup.space.inventory.gui;

import com.hbm.hashup.space.inventory.container.ContainerMachineCryoDistill;
import com.hbm.hashup.space.tileentity.machine.TileEntityMachineCryoDistill;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;
import com.hbm.inventory.gui.GuiInfoContainer;

public class GUIMachineCryoDistill extends GuiInfoContainer {
   private static ResourceLocation texture = new ResourceLocation("hbmhashup:textures/gui/processing/gui_cryodistill.png");
   private TileEntityMachineCryoDistill cryo;

   public GUIMachineCryoDistill(InventoryPlayer invPlayer, TileEntityMachineCryoDistill tedf) {
      super(new ContainerMachineCryoDistill(invPlayer, tedf));
      this.cryo = tedf;
      this.xSize = 176;
      this.ySize = 238;
   }

   public void drawScreen(int mouseX, int mouseY, float f) {
      super.drawScreen(mouseX, mouseY, f);
      this.cryo.tanks[0].renderTankInfo(this, mouseX, mouseY, this.guiLeft + 44, this.guiTop + 70 - 52, 16, 52);
      this.cryo.tanks[1].renderTankInfo(this, mouseX, mouseY, this.guiLeft + 80, this.guiTop + 70 - 52, 16, 52);
      this.cryo.tanks[2].renderTankInfo(this, mouseX, mouseY, this.guiLeft + 98, this.guiTop + 70 - 52, 16, 52);
      this.cryo.tanks[3].renderTankInfo(this, mouseX, mouseY, this.guiLeft + 116, this.guiTop + 70 - 52, 16, 52);
      this.cryo.tanks[4].renderTankInfo(this, mouseX, mouseY, this.guiLeft + 134, this.guiTop + 70 - 52, 16, 52);
      this.drawElectricityInfo(this, mouseX, mouseY, this.guiLeft + 26, this.guiTop + 70 - 52, 16, 52, this.cryo.power, 1000000L);
   }

   protected void drawGuiContainerForegroundLayer(int i, int j) {
      String name = this.cryo.hasCustomInventoryName() ? this.cryo.getInventoryName() : I18n.format(this.cryo.getInventoryName(), new Object[0]);
      this.fontRendererObj.drawString(name, this.xSize / 2 - this.fontRendererObj.getStringWidth(name) / 2, 5, 16777215);
      this.fontRendererObj.drawString(I18n.format("container.inventory", new Object[0]), 8, this.ySize - 96 + 2, 4210752);
   }

   protected void drawGuiContainerBackgroundLayer(float p_146976_1_, int p_146976_2_, int p_146976_3_) {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
      this.drawTexturedModalRect(this.guiLeft, this.guiTop, 0, 0, this.xSize, this.ySize);
      int j = (int)(this.cryo.power * 54L / 1000000L);
      this.drawTexturedModalRect(this.guiLeft + 26, this.guiTop + 70 - j, 176, 52 - j, 16, j);
      this.cryo.tanks[0].renderTank(this.guiLeft + 44, this.guiTop + 70, this.zLevel, 16, 52);
      this.cryo.tanks[1].renderTank(this.guiLeft + 80, this.guiTop + 70, this.zLevel, 16, 52);
      this.cryo.tanks[2].renderTank(this.guiLeft + 98, this.guiTop + 70, this.zLevel, 16, 52);
      this.cryo.tanks[3].renderTank(this.guiLeft + 116, this.guiTop + 70, this.zLevel, 16, 52);
      this.cryo.tanks[4].renderTank(this.guiLeft + 134, this.guiTop + 70, this.zLevel, 16, 52);
   }
}

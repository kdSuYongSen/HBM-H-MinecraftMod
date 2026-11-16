package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerCore;
import com.hbm.tileentity.machine.TileEntityCore;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class GUICore extends GuiInfoContainer {
   private static ResourceLocation texture = new ResourceLocation("hbm:textures/gui/dfc/gui_core.png");
   private TileEntityCore core;

   public GUICore(InventoryPlayer invPlayer, TileEntityCore tedf) {
      super(new ContainerCore(invPlayer, tedf));
      this.core = tedf;
      this.xSize = 176;
      this.ySize = 166;
   }

   public void drawScreen(int mouseX, int mouseY, float f) {
      super.drawScreen(mouseX, mouseY, f);
      this.core.tanks[0].renderTankInfo(this, mouseX, mouseY, this.guiLeft + 26, this.guiTop + 17, 16, 52);
      this.core.tanks[1].renderTankInfo(this, mouseX, mouseY, this.guiLeft + 134, this.guiTop + 17, 16, 52);
      String[] text = new String[]{"Restriction Field: " + this.core.field + "%"};
      String[] text1 = new String[]{"Heat Saturation: " + this.core.heat + "%"};
      this.drawCustomInfoStat(mouseX, mouseY, this.guiLeft + 8, this.guiTop + 17, 16, 52, mouseX, mouseY, text);
      this.drawCustomInfoStat(mouseX, mouseY, this.guiLeft + 152, this.guiTop + 17, 16, 52, mouseX, mouseY, text1);
   }

   protected void drawGuiContainerForegroundLayer(int i, int j) {
      String name = this.core.hasCustomInventoryName() ? this.core.getInventoryName() : I18n.format(this.core.getInventoryName(), new Object[0]);
      this.fontRendererObj.drawString(name, this.xSize / 2 - this.fontRendererObj.getStringWidth(name) / 2, 6, 4210752);
      this.fontRendererObj.drawString(I18n.format("container.inventory", new Object[0]), 8, this.ySize - 96 + 2, 4210752);
   }

   protected void drawGuiContainerBackgroundLayer(float p_146976_1_, int p_146976_2_, int p_146976_3_) {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
      this.drawTexturedModalRect(this.guiLeft, this.guiTop, 0, 0, this.xSize, this.ySize);
      int i = this.core.getFieldScaled(52);
      this.drawTexturedModalRect(this.guiLeft + 8, this.guiTop + 69 - i, 176, 52 - i, 16, i);
      int j = this.core.getHeatScaled(52);
      this.drawTexturedModalRect(this.guiLeft + 152, this.guiTop + 69 - j, 192, 52 - j, 16, j);
      this.core.tanks[0].renderTank(this.guiLeft + 26, this.guiTop + 69, this.zLevel, 16, 52);
      this.core.tanks[1].renderTank(this.guiLeft + 134, this.guiTop + 69, this.zLevel, 16, 52);
   }
}

package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerPyroOven;
import com.hbm.tileentity.machine.oil.TileEntityMachinePyroOven;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class GUIPyroOven extends GuiInfoContainer {
   private static ResourceLocation texture = new ResourceLocation("hbm:textures/gui/processing/gui_pyrooven.png");
   private TileEntityMachinePyroOven pyro;

   public GUIPyroOven(InventoryPlayer playerInv, TileEntityMachinePyroOven tile) {
      super(new ContainerPyroOven(playerInv, tile));
      this.pyro = tile;
      this.xSize = 176;
      this.ySize = 204;
   }

   public void drawScreen(int x, int y, float interp) {
      super.drawScreen(x, y, interp);
      this.pyro.tanks[0].renderTankInfo(this, x, y, this.guiLeft + 8, this.guiTop + 18, 16, 52);
      this.pyro.tanks[1].renderTankInfo(this, x, y, this.guiLeft + 116, this.guiTop + 18, 16, 52);
      this.drawElectricityInfo(this, x, y, this.guiLeft + 152, this.guiTop + 18, 16, 52, this.pyro.getPower(), this.pyro.getMaxPower());
      this.drawCustomInfoStat(x, y, this.guiLeft + 108, this.guiTop + 76, 8, 8, this.guiLeft + 108, this.guiTop + 76, this.getUpgradeInfo(this.pyro));
   }

   protected void drawGuiContainerForegroundLayer(int i, int j) {
      String name = this.pyro.hasCustomInventoryName() ? this.pyro.getInventoryName() : I18n.format(this.pyro.getInventoryName(), new Object[0]);
      this.fontRendererObj.drawString(name, this.xSize / 2 - this.fontRendererObj.getStringWidth(name) / 2 - 18, 6, 4210752);
      this.fontRendererObj.drawString(I18n.format("container.inventory", new Object[0]), 8, this.ySize - 96 + 2, 4210752);
   }

   protected void drawGuiContainerBackgroundLayer(float interp, int x, int y) {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
      this.drawTexturedModalRect(this.guiLeft, this.guiTop, 0, 0, this.xSize, this.ySize);
      int i = (int)(this.pyro.power * 52L / 10000000L);
      this.drawTexturedModalRect(this.guiLeft + 152, this.guiTop + 70 - i, 176, 64 - i, 16, i);
      int p = (int)(this.pyro.progress * 27.0F);
      this.drawTexturedModalRect(this.guiLeft + 57, this.guiTop + 47, 176, 0, p, 12);
      this.pyro.tanks[0].renderTank(this.guiLeft + 8, this.guiTop + 70, this.zLevel, 16, 52);
      this.pyro.tanks[1].renderTank(this.guiLeft + 116, this.guiTop + 70, this.zLevel, 16, 52);
      this.drawInfoPanel(this.guiLeft + 108, this.guiTop + 76, 8, 8, 8);
   }
}

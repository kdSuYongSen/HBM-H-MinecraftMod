// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/inventory/gui/GUIVacuumCircuit.java（1:1，仅重写包名）
package com.hbm.hashup.space.inventory.gui;

import com.hbm.hashup.space.inventory.container.ContainerVacuumCircuit;
import com.hbm.hashup.space.tileentity.machine.TileEntityMachineVacuumCircuit;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;
import com.hbm.inventory.gui.GuiInfoContainer;

public class GUIVacuumCircuit extends GuiInfoContainer {
   private static ResourceLocation texture = new ResourceLocation("hbmhashup:textures/gui/processing/gui_vac_cir_station.png");
   private TileEntityMachineVacuumCircuit sucker;

   public GUIVacuumCircuit(InventoryPlayer playerInv, TileEntityMachineVacuumCircuit tile) {
      super(new ContainerVacuumCircuit(playerInv, tile));
      this.sucker = tile;
      this.xSize = 176;
      this.ySize = 204;
   }

   public void drawScreen(int x, int y, float interp) {
      super.drawScreen(x, y, interp);
      this.drawElectricityInfo(this, x, y, this.guiLeft + 143, this.guiTop + 18, 16, 52, this.sucker.getPower(), this.sucker.getMaxPower());
      this.drawCustomInfoStat(x, y, this.guiLeft + 78, this.guiTop + 76, 8, 8, this.guiLeft + 78, this.guiTop + 76, this.getUpgradeInfo(this.sucker));
   }

   protected void drawGuiContainerForegroundLayer(int i, int j) {
      String name = this.sucker.hasCustomInventoryName() ? this.sucker.getInventoryName() : I18n.format(this.sucker.getInventoryName(), new Object[0]);
      this.fontRendererObj.drawString(name, this.xSize / 2 - this.fontRendererObj.getStringWidth(name) / 2 - 18, 6, 4210752);
      this.fontRendererObj.drawString(I18n.format("container.inventory", new Object[0]), 8, this.ySize - 96 + 2, 4210752);
   }

   protected void drawGuiContainerBackgroundLayer(float interp, int x, int y) {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
      this.drawTexturedModalRect(this.guiLeft, this.guiTop, 0, 0, this.xSize, this.ySize);
      int p = (int)(this.sucker.power * 52L / Math.max(this.sucker.maxPower, 1L));
      this.drawTexturedModalRect(this.guiLeft + 143, this.guiTop + 70 - p, 176, 52 - p, 16, p);
      int i = this.sucker.progress * 33 / Math.max(this.sucker.processTime, 1);
      this.drawTexturedModalRect(this.guiLeft + 63, this.guiTop + 28, 192, 0, i, 14);
      if (this.sucker.power >= this.sucker.consumption) {
         this.drawTexturedModalRect(this.guiLeft + 146, this.guiTop + 4, 176, 52, 9, 12);
      }

      this.drawInfoPanel(this.guiLeft + 78, this.guiTop + 76, 8, 8, 8);
   }
}

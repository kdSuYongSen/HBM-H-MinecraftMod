package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerMachineArcWelder;
import com.hbm.tileentity.machine.TileEntityMachineArcWelder;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class GUIMachineArcWelder extends GuiInfoContainer {
   private static ResourceLocation texture = new ResourceLocation("hbm:textures/gui/processing/gui_arc_welder.png");
   private TileEntityMachineArcWelder welder;

   public GUIMachineArcWelder(InventoryPlayer playerInv, TileEntityMachineArcWelder tile) {
      super(new ContainerMachineArcWelder(playerInv, tile));
      this.welder = tile;
      this.xSize = 176;
      this.ySize = 204;
   }

   public void drawScreen(int x, int y, float interp) {
      super.drawScreen(x, y, interp);
      this.welder.tank.renderTankInfo(this, x, y, this.guiLeft + 35, this.guiTop + 63, 34, 16);
      this.drawElectricityInfo(this, x, y, this.guiLeft + 152, this.guiTop + 18, 16, 52, this.welder.getPower(), this.welder.getMaxPower());
      this.drawCustomInfoStat(x, y, this.guiLeft + 78, this.guiTop + 67, 8, 8, this.guiLeft + 78, this.guiTop + 67, this.getUpgradeInfo(this.welder));
   }

   protected void drawGuiContainerForegroundLayer(int i, int j) {
      String name = this.welder.hasCustomInventoryName() ? this.welder.getInventoryName() : I18n.format(this.welder.getInventoryName(), new Object[0]);
      this.fontRendererObj.drawString(name, this.xSize / 2 - this.fontRendererObj.getStringWidth(name) / 2 - 18, 6, 4210752);
      this.fontRendererObj.drawString(I18n.format("container.inventory", new Object[0]), 8, this.ySize - 96 + 2, 4210752);
   }

   protected void drawGuiContainerBackgroundLayer(float interp, int x, int y) {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
      this.drawTexturedModalRect(this.guiLeft, this.guiTop, 0, 0, this.xSize, this.ySize);
      int p = (int)(this.welder.power * 52L / Math.max(this.welder.maxPower, 1L));
      this.drawTexturedModalRect(this.guiLeft + 152, this.guiTop + 70 - p, 176, 52 - p, 16, p);
      int i = this.welder.progress * 33 / Math.max(this.welder.processTime, 1);
      this.drawTexturedModalRect(this.guiLeft + 72, this.guiTop + 37, 192, 0, i, 14);
      if (this.welder.power >= this.welder.consumption) {
         this.drawTexturedModalRect(this.guiLeft + 156, this.guiTop + 4, 176, 52, 9, 12);
      }

      this.drawInfoPanel(this.guiLeft + 78, this.guiTop + 67, 8, 8, 8);
      this.welder.tank.renderTank(this.guiLeft + 35, this.guiTop + 79, this.zLevel, 34, 16, 1);
   }
}

package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerICF;
import com.hbm.inventory.gui.element.GUIElements;
import com.hbm.tileentity.machine.TileEntityICF;
import com.hbm.util.BobMathUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.util.ResourceLocation;

public class GUIICF extends GuiInfoContainer {
   private static ResourceLocation texture = new ResourceLocation("hbm:textures/gui/reactors/gui_icf.png");
   private TileEntityICF icf;

   public GUIICF(InventoryPlayer invPlayer, TileEntityICF icf) {
      super(new ContainerICF(invPlayer, icf));
      this.icf = icf;
      this.xSize = 248;
      this.ySize = 222;
   }

   public void drawScreen(int x, int y, float interp) {
      super.drawScreen(x, y, interp);
      this.icf.tanks[0].renderTankInfo(this, x, y, this.guiLeft + 44, this.guiTop + 18, 16, 70);
      this.icf.tanks[1].renderTankInfo(this, x, y, this.guiLeft + 188, this.guiTop + 18, 16, 70);
      this.icf.tanks[2].renderTankInfo(this, x, y, this.guiLeft + 224, this.guiTop + 18, 16, 70);
      this.drawCustomInfoStat(
         x,
         y,
         this.guiLeft + 8,
         this.guiTop + 18,
         16,
         70,
         x,
         y,
         new String[]{
            this.icf.maxLaser <= 0L
               ? "OFFLINE"
               : BobMathUtil.getShortNumber(this.icf.laser) + "TU/t - " + this.icf.laser * 1000L / this.icf.maxLaser / 10.0 + "%"
         }
      );
      this.drawCustomInfoStat(
         x,
         y,
         this.guiLeft + 187,
         this.guiTop + 89,
         18,
         18,
         x,
         y,
         new String[]{BobMathUtil.getShortNumber(this.icf.heat) + " / " + BobMathUtil.getShortNumber(1000000000000L) + "TU"}
      );
   }

   protected void drawGuiContainerForegroundLayer(int i, int j) {
      String name = this.icf.hasCustomInventoryName() ? this.icf.getInventoryName() : I18n.format(this.icf.getInventoryName(), new Object[0]);
      this.fontRendererObj.drawString(name, this.xSize / 2 - this.fontRendererObj.getStringWidth(name) / 2, 6, 4210752);
      this.fontRendererObj.drawString(I18n.format("container.inventory", new Object[0]), 44, this.ySize - 93, 4210752);
   }

   protected void drawGuiContainerBackgroundLayer(float interp, int x, int y) {
      Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
      this.drawTexturedModalRect(this.guiLeft, this.guiTop, 0, 0, this.xSize, 114);
      this.drawTexturedModalRect(this.guiLeft + 36, this.guiTop + 122, 36, 122, 176, 108);
      if (this.icf.maxLaser > 0L) {
         int p = (int)(this.icf.laser * 70L / this.icf.maxLaser);
         this.drawTexturedModalRect(this.guiLeft + 8, this.guiTop + 88 - p, 212, 192 - p, 16, p);
      }

      GUIElements.drawSmoothGauge(this.guiLeft + 196, this.guiTop + 98, this.zLevel, this.icf.heat / 1.0E12, 5.0, 2.0, 1.0, 16711855);
      this.icf.tanks[0].renderTank(this.guiLeft + 44, this.guiTop + 88, this.zLevel, 16, 70);
      this.icf.tanks[1].renderTank(this.guiLeft + 188, this.guiTop + 88, this.zLevel, 16, 70);
      this.icf.tanks[2].renderTank(this.guiLeft + 224, this.guiTop + 88, this.zLevel, 16, 70);
   }
}

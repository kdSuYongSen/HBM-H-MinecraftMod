package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerCentrifuge;
import com.hbm.tileentity.machine.TileEntityMachineCentrifuge;
import com.hbm.util.i18n.I18nUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class GUIMachineCentrifuge extends GuiInfoContainer {
   public static ResourceLocation texture = new ResourceLocation("hbm:textures/gui/processing/gui_centrifuge.png");
   private TileEntityMachineCentrifuge centrifuge;

   public GUIMachineCentrifuge(InventoryPlayer invPlayer, TileEntityMachineCentrifuge tedf) {
      super(new ContainerCentrifuge(invPlayer, tedf));
      this.centrifuge = tedf;
      this.xSize = 182;
      this.ySize = 189;
   }

   public void drawScreen(int mouseX, int mouseY, float f) {
      super.drawScreen(mouseX, mouseY, f);
      this.drawElectricityInfo(this, mouseX, mouseY, this.guiLeft + 8, this.guiTop + 18, 16, 37, this.centrifuge.power, TileEntityMachineCentrifuge.maxPower);
      String[] upgradeText = new String[]{
         I18nUtil.resolveKey("desc.gui.upgrade"),
         I18nUtil.resolveKey("desc.gui.upgrade.speed"),
         I18nUtil.resolveKey("desc.gui.upgrade.power"),
         I18nUtil.resolveKey("desc.gui.upgrade.overdrive")
      };
      this.drawCustomInfoStat(mouseX, mouseY, this.guiLeft + 160, this.guiTop + 16, 8, 8, mouseX, mouseY, upgradeText);
   }

   protected void drawGuiContainerForegroundLayer(int i, int j) {
      String name = this.centrifuge.hasCustomInventoryName()
         ? this.centrifuge.getInventoryName()
         : I18n.format(this.centrifuge.getInventoryName(), new Object[0]);
      this.fontRendererObj.drawString(name, this.xSize / 2 + 18 - this.fontRendererObj.getStringWidth(name) / 2, 6, 16777215);
      this.fontRendererObj.drawString(I18n.format("container.inventory", new Object[0]), 11, this.ySize - 96 + 2, 4210752);
   }

   protected void drawGuiContainerBackgroundLayer(float p_146976_1_, int p_146976_2_, int p_146976_3_) {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
      this.drawTexturedModalRect(this.guiLeft, this.guiTop, 0, 0, this.xSize, this.ySize);
      if (this.centrifuge.hasPower()) {
         int i1 = (int)this.centrifuge.getPowerRemainingScaled(37);
         this.drawTexturedModalRect(this.guiLeft + 8, this.guiTop + 55 - i1, 182, 37 - i1, 16, i1);
      }

      if (this.centrifuge.isProcessing()) {
         int p = this.centrifuge.getCentrifugeProgressScaled(145);

         for (int i = 0; i < 4; i++) {
            int h = Math.min(p, 36);
            this.drawTexturedModalRect(this.guiLeft + 72 + i * 20, this.guiTop + 57 - h, 182, 73 - h, 12, h);
            p -= h;
            if (p <= 0) {
               break;
            }
         }
      }

      this.drawInfoPanel(this.guiLeft + 160, this.guiTop + 16, 8, 8, 8);
   }
}

package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerMachineCyclotron;
import com.hbm.tileentity.machine.TileEntityMachineCyclotron;
import com.hbm.util.i18n.I18nUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class GUIMachineCyclotron extends GuiInfoContainer {
   private static ResourceLocation texture = new ResourceLocation("hbm:textures/gui/machine/gui_cyclotron.png");
   private TileEntityMachineCyclotron cyclotron;

   public GUIMachineCyclotron(InventoryPlayer invPlayer, TileEntityMachineCyclotron tile) {
      super(new ContainerMachineCyclotron(invPlayer, tile));
      this.cyclotron = tile;
      this.xSize = 190;
      this.ySize = 215;
   }

   public void drawScreen(int mouseX, int mouseY, float f) {
      super.drawScreen(mouseX, mouseY, f);
      this.drawElectricityInfo(this, mouseX, mouseY, this.guiLeft + 168, this.guiTop + 18, 16, 63, this.cyclotron.power, 100000000L);
      this.cyclotron.tanks[0].renderTankInfo(this, mouseX, mouseY, this.guiLeft + 11, this.guiTop + 81, 34, 7);
      this.cyclotron.tanks[1].renderTankInfo(this, mouseX, mouseY, this.guiLeft + 11, this.guiTop + 90, 34, 7);
      this.cyclotron.tanks[2].renderTankInfo(this, mouseX, mouseY, this.guiLeft + 107, this.guiTop + 81, 34, 16);
      String[] upgradeText = new String[]{
         I18nUtil.resolveKey("desc.gui.upgrade"),
         I18nUtil.resolveKey("desc.gui.upgrade.speed"),
         I18nUtil.resolveKey("desc.gui.upgrade.effectiveness"),
         I18nUtil.resolveKey("desc.gui.upgrade.power")
      };
      this.drawCustomInfoStat(mouseX, mouseY, this.guiLeft + 49, this.guiTop + 85, 8, 8, mouseX, mouseY, upgradeText);
   }

   protected void drawGuiContainerForegroundLayer(int i, int j) {
      String name = this.cyclotron.hasCustomInventoryName() ? this.cyclotron.getInventoryName() : I18n.format(this.cyclotron.getInventoryName(), new Object[0]);
      this.fontRendererObj.drawString(name, 79 - this.fontRendererObj.getStringWidth(name) / 2, 6, 4210752);
      this.fontRendererObj.drawString(I18n.format("container.inventory", new Object[0]), 15, this.ySize - 96 + 2, 4210752);
   }

   protected void drawGuiContainerBackgroundLayer(float interp, int x, int y) {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
      this.drawTexturedModalRect(this.guiLeft, this.guiTop, 0, 0, this.xSize, this.ySize);
      int k = (int)this.cyclotron.getPowerScaled(63L);
      this.drawTexturedModalRect(this.guiLeft + 168, this.guiTop + 80 - k, 190, 62 - k, 16, k);
      int l = this.cyclotron.getProgressScaled(34);
      this.drawTexturedModalRect(this.guiLeft + 48, this.guiTop + 27, 206, 0, l, 34);
      if (l > 0) {
         this.drawTexturedModalRect(this.guiLeft + 172, this.guiTop + 4, 190, 63, 9, 12);
      }

      this.drawInfoPanel(this.guiLeft + 49, this.guiTop + 85, 8, 8, 8);
      this.cyclotron.tanks[0].renderTank(this.guiLeft + 11, this.guiTop + 88, this.zLevel, 34, 7, 1);
      this.cyclotron.tanks[1].renderTank(this.guiLeft + 11, this.guiTop + 97, this.zLevel, 34, 7, 1);
      this.cyclotron.tanks[2].renderTank(this.guiLeft + 107, this.guiTop + 97, this.zLevel, 34, 16, 1);
   }
}

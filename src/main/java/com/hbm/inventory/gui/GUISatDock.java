package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerSatDock;
import com.hbm.tileentity.machine.TileEntityMachineSatDock;
import com.hbm.util.i18n.I18nUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class GUISatDock extends GuiInfoContainer {
   public static final ResourceLocation texture = new ResourceLocation("hbm:textures/gui/storage/gui_sat_dock.png");
   private final TileEntityMachineSatDock tileSatelliteDock;

   public GUISatDock(InventoryPlayer invPlayer, TileEntityMachineSatDock tesd) {
      super(new ContainerSatDock(invPlayer, tesd));
      this.tileSatelliteDock = tesd;
      this.xSize = 176;
      this.ySize = 186;
   }

   public void drawScreen(int mouseX, int mouseY, float f) {
      super.drawScreen(mouseX, mouseY, f);
      String[] text = I18nUtil.resolveKeyArray("desc.gui.satdock.desc");
      this.drawCustomInfoStat(mouseX, mouseY, this.guiLeft - 7, this.guiTop + 36, 16, 16, this.guiLeft + 1, this.guiTop + 36 + 16, text);
   }

   protected void drawGuiContainerForegroundLayer(int i, int j) {
      String name = this.tileSatelliteDock.hasCustomInventoryName()
         ? this.tileSatelliteDock.getInventoryName()
         : I18n.format(this.tileSatelliteDock.getInventoryName(), new Object[0]);
      this.fontRendererObj.drawString(name, 115 - this.fontRendererObj.getStringWidth(name) / 2, 6, 4210752);
      this.fontRendererObj.drawString(I18n.format("container.inventory", new Object[0]), 8, this.ySize - 96 + 2, 4210752);
   }

   protected void drawGuiContainerBackgroundLayer(float p_146976_1_, int p_146976_2_, int p_146976_3_) {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
      this.drawTexturedModalRect(this.guiLeft, this.guiTop, 0, 0, this.xSize, this.ySize);
      this.drawInfoPanel(this.guiLeft - 7, this.guiTop + 36, 16, 16, 2);
   }
}

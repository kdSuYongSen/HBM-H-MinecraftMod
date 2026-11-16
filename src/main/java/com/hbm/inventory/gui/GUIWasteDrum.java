package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerWasteDrum;
import com.hbm.tileentity.machine.TileEntityWasteDrum;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class GUIWasteDrum extends GuiInfoContainer {
   private static ResourceLocation texture = new ResourceLocation("hbm:textures/gui/gui_waste_drum.png");
   private TileEntityWasteDrum diFurnace;

   public GUIWasteDrum(InventoryPlayer invPlayer, TileEntityWasteDrum tedf) {
      super(new ContainerWasteDrum(invPlayer, tedf));
      this.diFurnace = tedf;
      this.xSize = 176;
      this.ySize = 189;
   }

   public void drawScreen(int mouseX, int mouseY, float f) {
      super.drawScreen(mouseX, mouseY, f);
      String[] text = new String[]{"The drum will cool down hot nuclear", "waste when submerged in water. More", "water speeds up the process."};
      this.drawCustomInfoStat(mouseX, mouseY, this.guiLeft - 16, this.guiTop + 36, 16, 16, this.guiLeft - 8, this.guiTop + 36 + 16, text);
   }

   protected void drawGuiContainerForegroundLayer(int i, int j) {
      String name = this.diFurnace.hasCustomInventoryName() ? this.diFurnace.getInventoryName() : I18n.format(this.diFurnace.getInventoryName(), new Object[0]);
      this.fontRendererObj.drawString(name, this.xSize / 2 - this.fontRendererObj.getStringWidth(name) / 2, 6, 4210752);
      this.fontRendererObj.drawString(I18n.format("container.inventory", new Object[0]), 8, this.ySize - 96 + 5, 4210752);
   }

   protected void drawGuiContainerBackgroundLayer(float p_146976_1_, int p_146976_2_, int p_146976_3_) {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
      this.drawTexturedModalRect(this.guiLeft, this.guiTop, 0, 0, this.xSize, this.ySize);
      this.drawInfoPanel(this.guiLeft - 16, this.guiTop + 36, 16, 16, 2);
   }
}

package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerMachineEPress;
import com.hbm.tileentity.machine.TileEntityMachineEPress;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class GUIMachineEPress extends GuiInfoContainer {
   private static ResourceLocation texture = new ResourceLocation("hbm:textures/gui/processing/gui_electric_press.png");
   private TileEntityMachineEPress press;

   public GUIMachineEPress(InventoryPlayer invPlayer, TileEntityMachineEPress tedf) {
      super(new ContainerMachineEPress(invPlayer, tedf));
      this.press = tedf;
      this.xSize = 176;
      this.ySize = 186;
   }

   public void drawScreen(int mouseX, int mouseY, float f) {
      super.drawScreen(mouseX, mouseY, f);
      this.drawElectricityInfo(this, mouseX, mouseY, this.guiLeft + 152, this.guiTop + 52 - 34, 16, 34, this.press.power, 50000L);
   }

   protected void drawGuiContainerForegroundLayer(int i, int j) {
      String name = this.press.hasCustomInventoryName() ? this.press.getInventoryName() : I18n.format(this.press.getInventoryName(), new Object[0]);
      this.fontRendererObj.drawString(name, 89 - this.fontRendererObj.getStringWidth(name) / 2, 6, 4210752);
      this.fontRendererObj.drawString(I18n.format("container.inventory", new Object[0]), 8, this.ySize - 96 + 2, 4210752);
   }

   protected void drawGuiContainerBackgroundLayer(float p_146976_1_, int p_146976_2_, int p_146976_3_) {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
      this.drawTexturedModalRect(this.guiLeft, this.guiTop, 0, 0, this.xSize, this.ySize);
      int i = (int)(this.press.power * 34L / 50000L);
      this.drawTexturedModalRect(this.guiLeft + 152, this.guiTop + 52 - i, 176, 34 - i, 16, i);
      int k = (int)(this.press.renderPress * 16.0 / 200.0);
      this.drawTexturedModalRect(this.guiLeft + 18, this.guiTop + 33, 192, 0, 18, k);
   }
}

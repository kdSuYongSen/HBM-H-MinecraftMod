package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerMachinePress;
import com.hbm.inventory.gui.element.GUIElements;
import com.hbm.tileentity.machine.TileEntityMachinePress;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class GUIMachinePress extends GuiInfoContainer {
   private static ResourceLocation texture = new ResourceLocation("hbm:textures/gui/processing/gui_press.png");
   private TileEntityMachinePress press;

   public GUIMachinePress(InventoryPlayer invPlayer, TileEntityMachinePress tedf) {
      super(new ContainerMachinePress(invPlayer, tedf));
      this.press = tedf;
      this.xSize = 176;
      this.ySize = 214;
   }

   public void drawScreen(int mouseX, int mouseY, float f) {
      super.drawScreen(mouseX, mouseY, f);
      this.drawCustomInfoStat(mouseX, mouseY, this.guiLeft + 25, this.guiTop + 16, 18, 18, mouseX, mouseY, new String[]{this.press.speed * 100 / 400 + "%"});
      this.drawCustomInfoStat(
         mouseX, mouseY, this.guiLeft + 25, this.guiTop + 34, 18, 18, mouseX, mouseY, new String[]{this.press.burnTime / 200 + " operations left"}
      );
   }

   protected void drawGuiContainerForegroundLayer(int i, int j) {
      String name = this.press.hasCustomInventoryName() ? this.press.getInventoryName() : I18n.format(this.press.getInventoryName(), new Object[0]);
      this.fontRendererObj.drawString(name, this.xSize / 2 - this.fontRendererObj.getStringWidth(name) / 2, 5, 16777215);
      this.fontRendererObj.drawString(I18n.format("container.inventory", new Object[0]), 8, this.ySize - 96 + 2, 4210752);
   }

   protected void drawGuiContainerBackgroundLayer(float p_146976_1_, int p_146976_2_, int p_146976_3_) {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
      this.drawTexturedModalRect(this.guiLeft, this.guiTop, 0, 0, this.xSize, this.ySize);
      if (this.press.burnTime >= 20) {
         this.drawTexturedModalRect(this.guiLeft + 26, this.guiTop + 36, 0, 214, 14, 14);
      }

      int k = (int)(this.press.renderPress * 16.0 / 200.0);
      this.drawTexturedModalRect(this.guiLeft + 79, this.guiTop + 35, 15, 214, 18, k);
      double i = this.press.speed / 400.0;
      GUIElements.drawSmoothGauge(this.guiLeft + 34, this.guiTop + 25, this.zLevel, i, 5.0, 2.0, 1.0, 8323072);
   }
}

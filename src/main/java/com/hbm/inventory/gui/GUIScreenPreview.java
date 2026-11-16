package com.hbm.inventory.gui;

import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

public class GUIScreenPreview extends GuiScreen {
   protected static final ResourceLocation texture = new ResourceLocation("hbm:textures/gui/nei/gui_nei.png");
   protected ItemStack preview;
   protected int zoom = 1;

   public GUIScreenPreview(ItemStack stack) {
      this.preview = stack;
   }

   public void drawScreen(int mouseX, int mouseY, float f) {
      if (this.mc.theWorld != null) {
         drawRect(0, 0, this.width, this.height, -3750202);
      } else {
         this.drawBackground(0);
      }

      if (!Mouse.isButtonDown(0) && !Mouse.isButtonDown(1) && Mouse.next()) {
         int scroll = Mouse.getEventDWheel();
         if (scroll < 0 && this.zoom > 1) {
            this.zoom--;
         }

         if (scroll > 0 && this.zoom < 15) {
            this.zoom++;
         }
      }

      this.drawGuiContainerBackgroundLayer(f, mouseX, mouseY);
      GL11.glDisable(2896);
      this.drawGuiContainerForegroundLayer(mouseX, mouseY);
      GL11.glEnable(2896);
   }

   protected void drawGuiContainerBackgroundLayer(float f, int mouseX, int mouseY) {
      GL11.glPushMatrix();
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      this.mc.getTextureManager().bindTexture(texture);
      ScaledResolution res = new ScaledResolution(this.mc, this.mc.displayWidth, this.mc.displayHeight);
      GL11.glScaled(this.zoom, this.zoom, this.zoom);
      this.drawTexturedModalRect(res.getScaledWidth_double() / 2.0 / this.zoom - 9.0, res.getScaledHeight_double() / 2.0 / this.zoom - 9.0, 5, 87, 18, 18);
      GL11.glPopMatrix();
      String nameString = Item.itemRegistry.getNameForObject(this.preview.getItem()) + ", " + this.preview.getItemDamage();
      String zoomString = "Zoom: " + this.zoom;
      String scaleString = "Windows Scale: " + res.getScaleFactor();
      GL11.glPushMatrix();
      GL11.glScaled(0.5, 0.5, 1.0);
      this.fontRendererObj.drawString(zoomString, this.width * 2 - this.fontRendererObj.getStringWidth(zoomString) - 2, this.height * 2 - 35, 16711680);
      this.fontRendererObj.drawString(scaleString, this.width * 2 - this.fontRendererObj.getStringWidth(scaleString) - 2, this.height * 2 - 25, 16711680);
      this.fontRendererObj.drawString(nameString, this.width * 2 - this.fontRendererObj.getStringWidth(nameString) - 2, this.height * 2 - 15, 16711680);
      GL11.glPopMatrix();
   }

   public void drawTexturedModalRect(double x, double y, int sourceX, int sourceY, int sizeX, int sizeY) {
      double f = 0.00390625;
      double f1 = 0.00390625;
      Tessellator tessellator = Tessellator.instance;
      tessellator.startDrawingQuads();
      tessellator.addVertexWithUV(x + 0.0, y + sizeY, this.zLevel, (sourceX + 0) * f, (sourceY + sizeY) * f1);
      tessellator.addVertexWithUV(x + sizeX, y + sizeY, this.zLevel, (sourceX + sizeX) * f, (sourceY + sizeY) * f1);
      tessellator.addVertexWithUV(x + sizeX, y + 0.0, this.zLevel, (sourceX + sizeX) * f, (sourceY + 0) * f1);
      tessellator.addVertexWithUV(x + 0.0, y + 0.0, this.zLevel, (sourceX + 0) * f, (sourceY + 0) * f1);
      tessellator.draw();
   }

   protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
      if (this.preview != null) {
         GL11.glPushMatrix();
         RenderHelper.enableGUIStandardItemLighting();
         OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240.0F, 240.0F);
         GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
         GL11.glEnable(32826);
         GL11.glEnable(2896);
         GL11.glEnable(2929);
         GL11.glScaled(this.zoom, this.zoom, this.zoom);
         ScaledResolution res = new ScaledResolution(this.mc, this.mc.displayWidth, this.mc.displayHeight);
         GL11.glTranslated(res.getScaledWidth_double() / 2.0 / this.zoom, res.getScaledHeight_double() / 2.0 / this.zoom, -200.0);
         this.zLevel = 200.0F;
         itemRender.zLevel = 200.0F;
         GL11.glEnable(2929);
         itemRender.renderItemAndEffectIntoGUI(this.fontRendererObj, this.mc.getTextureManager(), this.preview, -8, -8);
         itemRender.renderItemOverlayIntoGUI(this.fontRendererObj, this.mc.getTextureManager(), this.preview, -8, -8, null);
         itemRender.zLevel = 0.0F;
         this.zLevel = 0.0F;
         GL11.glPopMatrix();
      }
   }

   protected void keyTyped(char c, int key) {
      if (key == 1 || key == this.mc.gameSettings.keyBindInventory.getKeyCode()) {
         this.mc.thePlayer.closeScreen();
      }
   }
}

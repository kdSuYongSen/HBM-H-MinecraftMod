package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerFEL;
import com.hbm.items.machine.ItemFELCrystal;
import com.hbm.packet.PacketDispatcher;
import com.hbm.packet.toserver.AuxButtonPacket;
import com.hbm.tileentity.machine.TileEntityFEL;
import java.awt.Color;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class GUIFEL extends GuiInfoContainer {
   public static ResourceLocation texture = new ResourceLocation("hbm:textures/gui/machine/gui_fel.png");
   private TileEntityFEL fel;

   public GUIFEL(InventoryPlayer invPlayer, TileEntityFEL laser) {
      super(new ContainerFEL(invPlayer, laser));
      this.fel = laser;
      this.xSize = 203;
      this.ySize = 169;
   }

   public void drawScreen(int mouseX, int mouseY, float f) {
      super.drawScreen(mouseX, mouseY, f);
      this.drawElectricityInfo(this, mouseX, mouseY, this.guiLeft + 182, this.guiTop + 27, 16, 113, this.fel.power, 20000000L);
   }

   protected void mouseClicked(int x, int y, int i) {
      super.mouseClicked(x, y, i);
      if (this.guiLeft + 142 <= x && this.guiLeft + 142 + 29 > x && this.guiTop + 41 < y && this.guiTop + 41 + 17 >= y) {
         this.mc.getSoundHandler().playSound(PositionedSoundRecord.func_147674_a(new ResourceLocation("gui.button.press"), 1.0F));
         PacketDispatcher.wrapper.sendToServer(new AuxButtonPacket(this.fel.xCoord, this.fel.yCoord, this.fel.zCoord, 0, 2));
      }
   }

   protected void drawGuiContainerForegroundLayer(int i, int j) {
      String name = this.fel.hasCustomInventoryName() ? this.fel.getInventoryName() : I18n.format(this.fel.getInventoryName(), new Object[0]);
      this.fontRendererObj.drawString(name, 90 + this.xSize / 2 - this.fontRendererObj.getStringWidth(name) / 2, 7, 16777215);
      this.fontRendererObj.drawString(I18n.format("container.inventory", new Object[0]), 8, this.ySize - 98, 4210752);
      if (this.fel.missingValidSilex && this.fel.isOn) {
         this.fontRendererObj.drawString(I18n.format("ERR.", new Object[0]), 55 + this.xSize / 2 - this.fontRendererObj.getStringWidth(name) / 2, 9, 16711680);
      } else if (this.fel.isOn) {
         this.fontRendererObj.drawString(I18n.format("LIVE", new Object[0]), 54 + this.xSize / 2 - this.fontRendererObj.getStringWidth(name) / 2, 9, 65280);
      }
   }

   protected void drawGuiContainerBackgroundLayer(float p_146976_1_, int p_146976_2_, int p_146976_3_) {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
      this.drawTexturedModalRect(this.guiLeft, this.guiTop, 0, 0, this.xSize, this.ySize);
      if (this.fel.isOn) {
         this.drawTexturedModalRect(this.guiLeft + 142, this.guiTop + 41, 203, 0, 29, 17);
      }

      int k = (int)this.fel.getPowerScaled(114L);
      this.drawTexturedModalRect(this.guiLeft + 182, this.guiTop + 27 + 113 - k, 203, 130 - k, 16, k);
      int color = this.fel.mode != ItemFELCrystal.EnumWavelengths.VISIBLE
         ? this.fel.mode.guiColor
         : Color.HSBtoRGB((float)this.fel.getWorldObj().getTotalWorldTime() / 50.0F, 0.5F, 1.0F) & 16777215;
      if (this.fel.power > 1250.0 * Math.pow(2.0, this.fel.mode.ordinal())
         && this.fel.isOn
         && this.fel.mode != ItemFELCrystal.EnumWavelengths.NULL
         && this.fel.distance > 0) {
         GL11.glPushMatrix();
         GL11.glDisable(3553);
         GL11.glDisable(2896);
         GL11.glLineWidth(5.0F);
         Tessellator tessellator = Tessellator.instance;
         tessellator.startDrawing(1);
         tessellator.setColorOpaque_I(color);
         tessellator.addVertex(this.guiLeft + 113, this.guiTop + 31.5F, this.zLevel);
         tessellator.addVertex(this.guiLeft + 135, this.guiTop + 31.5F, this.zLevel);
         tessellator.draw();
         tessellator.startDrawing(1);
         tessellator.setColorOpaque_I(color);
         tessellator.addVertex(0.0, this.guiTop + 31.5F, this.zLevel);
         tessellator.addVertex(this.guiLeft + 4, this.guiTop + 31.5F, this.zLevel);
         tessellator.draw();
         GL11.glEnable(3553);
         GL11.glPopMatrix();
      }
   }
}

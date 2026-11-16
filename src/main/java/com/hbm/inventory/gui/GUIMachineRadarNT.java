package com.hbm.inventory.gui;

import api.hbm.entity.RadarEntry;
import com.hbm.packet.PacketDispatcher;
import com.hbm.packet.toserver.NBTControlPacket;
import com.hbm.tileentity.machine.TileEntityMachineRadarNT;
import com.hbm.util.BobMathUtil;
import com.hbm.util.i18n.I18nUtil;
import java.util.Arrays;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Vec3;
import org.lwjgl.opengl.GL11;

public class GUIMachineRadarNT extends GuiScreen {
   public static final ResourceLocation texture = new ResourceLocation("hbm:textures/gui/machine/gui_radar_nt.png");
   protected TileEntityMachineRadarNT radar;
   protected int xSize = 216;
   protected int ySize = 234;
   protected int guiLeft;
   protected int guiTop;
   public int lastMouseX;
   public int lastMouseY;

   public GUIMachineRadarNT(TileEntityMachineRadarNT tile) {
      this.radar = tile;
   }

   public void initGui() {
      super.initGui();
      this.guiLeft = (this.width - this.xSize) / 2;
      this.guiTop = (this.height - this.ySize) / 2;
   }

   protected void mouseClicked(int x, int y, int i) {
      super.mouseClicked(x, y, i);
      String cmd = null;
      if (this.checkClick(x, y, -10, 88, 8, 8)) {
         cmd = "missiles";
      }

      if (this.checkClick(x, y, -10, 98, 8, 8)) {
         cmd = "shells";
      }

      if (this.checkClick(x, y, -10, 108, 8, 8)) {
         cmd = "players";
      }

      if (this.checkClick(x, y, -10, 118, 8, 8)) {
         cmd = "smart";
      }

      if (this.checkClick(x, y, -10, 128, 8, 8)) {
         cmd = "red";
      }

      if (this.checkClick(x, y, -10, 138, 8, 8)) {
         cmd = "map";
      }

      if (this.checkClick(x, y, -10, 158, 8, 8)) {
         cmd = "gui1";
      }

      if (this.checkClick(x, y, -10, 178, 8, 8)) {
         cmd = "clear";
      }

      if (cmd != null) {
         this.mc.getSoundHandler().playSound(PositionedSoundRecord.func_147674_a(new ResourceLocation("gui.button.press"), 1.0F));
         NBTTagCompound data = new NBTTagCompound();
         data.setBoolean(cmd, true);
         PacketDispatcher.wrapper.sendToServer(new NBTControlPacket(data, this.radar.xCoord, this.radar.yCoord, this.radar.zCoord));
      }
   }

   public void drawScreen(int mouseX, int mouseY, float f) {
      this.drawDefaultBackground();
      this.drawGuiContainerBackgroundLayer(f, mouseX, mouseY);
      GL11.glDisable(2896);
      this.drawGuiContainerForegroundLayer(mouseX, mouseY);
      GL11.glEnable(2896);
      this.lastMouseX = mouseX;
      this.lastMouseY = mouseY;
   }

   private void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
      if (this.checkClick(mouseX, mouseY, 8, 221, 200, 7)) {
         this.func_146283_a(
            Arrays.asList(BobMathUtil.getShortNumber(this.radar.power) + "/" + BobMathUtil.getShortNumber(TileEntityMachineRadarNT.maxPower) + "HE"),
            mouseX,
            mouseY
         );
      }

      if (this.checkClick(mouseX, mouseY, -10, 88, 8, 8)) {
         this.func_146283_a(Arrays.asList(I18nUtil.resolveKeyArray("radar.detectMissiles")), mouseX, mouseY);
      }

      if (this.checkClick(mouseX, mouseY, -10, 98, 8, 8)) {
         this.func_146283_a(Arrays.asList(I18nUtil.resolveKeyArray("radar.detectShells")), mouseX, mouseY);
      }

      if (this.checkClick(mouseX, mouseY, -10, 108, 8, 8)) {
         this.func_146283_a(Arrays.asList(I18nUtil.resolveKeyArray("radar.detectPlayers")), mouseX, mouseY);
      }

      if (this.checkClick(mouseX, mouseY, -10, 118, 8, 8)) {
         this.func_146283_a(Arrays.asList(I18nUtil.resolveKeyArray("radar.smartMode")), mouseX, mouseY);
      }

      if (this.checkClick(mouseX, mouseY, -10, 128, 8, 8)) {
         this.func_146283_a(Arrays.asList(I18nUtil.resolveKeyArray("radar.redMode")), mouseX, mouseY);
      }

      if (this.checkClick(mouseX, mouseY, -10, 138, 8, 8)) {
         this.func_146283_a(Arrays.asList(I18nUtil.resolveKeyArray("radar.showMap")), mouseX, mouseY);
      }

      if (this.checkClick(mouseX, mouseY, -10, 158, 8, 8)) {
         this.func_146283_a(Arrays.asList(I18nUtil.resolveKeyArray("radar.toggleGui")), mouseX, mouseY);
      }

      if (this.checkClick(mouseX, mouseY, -10, 178, 8, 8)) {
         this.func_146283_a(Arrays.asList(I18nUtil.resolveKeyArray("radar.clearMap")), mouseX, mouseY);
      }

      if (!this.radar.entries.isEmpty()) {
         for (RadarEntry m : this.radar.entries) {
            int x = this.guiLeft + (int)((m.posX - this.radar.xCoord) / (this.radar.getRange() * 2.0 + 1.0) * 192.0) + 108;
            int z = this.guiTop + (int)((m.posZ - this.radar.zCoord) / (this.radar.getRange() * 2.0 + 1.0) * 192.0) + 117;
            if (mouseX + 5 > x && mouseX - 4 <= x && mouseY + 5 > z && mouseY - 4 <= z) {
               String[] text = new String[]{I18nUtil.resolveKey(m.unlocalizedName), m.posX + " / " + m.posZ, "Alt.: " + m.posY};
               this.func_146283_a(Arrays.asList(text), x, z);
               return;
            }
         }
      }

      if (this.checkClick(mouseX, mouseY, 8, 17, 200, 200)) {
         int tX = (int)((this.lastMouseX - this.guiLeft - 108) * (this.radar.getRange() * 2.0 + 1.0) / 192.0 + this.radar.xCoord);
         int tZ = (int)((this.lastMouseY - this.guiTop - 117) * (this.radar.getRange() * 2.0 + 1.0) / 192.0 + this.radar.zCoord);
         this.func_146283_a(Arrays.asList(tX + " / " + tZ), this.lastMouseX, this.lastMouseY);
      }
   }

   private void drawGuiContainerBackgroundLayer(float f, int mouseX, int mouseY) {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
      this.drawTexturedModalRect(this.guiLeft, this.guiTop, 0, 0, this.xSize, this.ySize);
      this.drawTexturedModalRect(this.guiLeft - 14, this.guiTop + 84, 224, 0, 14, 66);
      this.drawTexturedModalRect(this.guiLeft - 14, this.guiTop + 154, 224, 66, 14, 36);
      if (this.radar.power > 0L) {
         int i = (int)(this.radar.power * 200L / TileEntityMachineRadarNT.maxPower);
         this.drawTexturedModalRect(this.guiLeft + 8, this.guiTop + 221, 0, 234, i, 16);
      }

      if (this.radar.scanMissiles ^ (this.radar.jammed && this.radar.getWorldObj().rand.nextBoolean())) {
         this.drawTexturedModalRect(this.guiLeft - 10, this.guiTop + 88, 238, 4, 8, 8);
      }

      if (this.radar.scanShells ^ (this.radar.jammed && this.radar.getWorldObj().rand.nextBoolean())) {
         this.drawTexturedModalRect(this.guiLeft - 10, this.guiTop + 98, 238, 14, 8, 8);
      }

      if (this.radar.scanPlayers ^ (this.radar.jammed && this.radar.getWorldObj().rand.nextBoolean())) {
         this.drawTexturedModalRect(this.guiLeft - 10, this.guiTop + 108, 238, 24, 8, 8);
      }

      if (this.radar.smartMode ^ (this.radar.jammed && this.radar.getWorldObj().rand.nextBoolean())) {
         this.drawTexturedModalRect(this.guiLeft - 10, this.guiTop + 118, 238, 34, 8, 8);
      }

      if (this.radar.redMode ^ (this.radar.jammed && this.radar.getWorldObj().rand.nextBoolean())) {
         this.drawTexturedModalRect(this.guiLeft - 10, this.guiTop + 128, 238, 44, 8, 8);
      }

      if (this.radar.showMap ^ (this.radar.jammed && this.radar.getWorldObj().rand.nextBoolean())) {
         this.drawTexturedModalRect(this.guiLeft - 10, this.guiTop + 138, 238, 54, 8, 8);
      }

      if (this.radar.power >= TileEntityMachineRadarNT.consumption) {
         if (this.radar.jammed) {
            for (int i = 0; i < 5; i++) {
               for (int j = 0; j < 5; j++) {
                  this.drawTexturedModalRect(this.guiLeft + 8 + i * 40, this.guiTop + 17 + j * 40, 216, 118 + this.radar.getWorldObj().rand.nextInt(81), 40, 40);
               }
            }
         } else {
            if (this.radar.showMap) {
               Tessellator tess = Tessellator.instance;
               GL11.glDisable(3553);
               tess.startDrawingQuads();

               for (int i = 0; i < 40000; i++) {
                  int iX = i % 200;
                  int iZ = i / 200;
                  byte b = this.radar.map[i];
                  if (b > 0) {
                     int color = (b - 50) * 255 / 78 << 8;
                     tess.setColorOpaque_I(color);
                     tess.addVertex(this.guiLeft + 8 + iX, this.guiTop + 18 + iZ, this.zLevel);
                     tess.addVertex(this.guiLeft + 9 + iX, this.guiTop + 18 + iZ, this.zLevel);
                     tess.addVertex(this.guiLeft + 9 + iX, this.guiTop + 17 + iZ, this.zLevel);
                     tess.addVertex(this.guiLeft + 8 + iX, this.guiTop + 17 + iZ, this.zLevel);
                  }
               }

               tess.draw();
               GL11.glEnable(3553);
            }

            Vec3 tr = Vec3.createVectorHelper(100.0, 0.0, 0.0);
            Vec3 tl = Vec3.createVectorHelper(100.0, 0.0, 0.0);
            Vec3 bl = Vec3.createVectorHelper(0.0, -5.0, 0.0);
            float rot = (float)(-Math.toRadians(this.radar.prevRotation + (this.radar.rotation - this.radar.prevRotation) * f + 180.0F));
            tr.rotateAroundZ(rot);
            tl.rotateAroundZ(rot + 0.25F);
            bl.rotateAroundZ(rot);
            GL11.glDisable(3553);
            GL11.glEnable(3042);
            GL11.glDisable(3008);
            GL11.glShadeModel(7425);
            Tessellator tess = Tessellator.instance;
            tess.startDrawingQuads();
            tess.setColorRGBA_I(65280, 0);
            tess.addVertex(this.guiLeft + 108, this.guiTop + 117, this.zLevel);
            tess.setColorRGBA_I(65280, 255);
            tess.addVertex(this.guiLeft + 108 + tr.xCoord, this.guiTop + 117 + tr.yCoord, this.zLevel);
            tess.setColorRGBA_I(65280, 0);
            tess.addVertex(this.guiLeft + 108 + tl.xCoord, this.guiTop + 117 + tl.yCoord, this.zLevel);
            tess.setColorRGBA_I(65280, 0);
            tess.addVertex(this.guiLeft + 108 + bl.xCoord, this.guiTop + 117 + bl.yCoord, this.zLevel);
            tess.draw();
            GL11.glEnable(3553);
            GL11.glDisable(3042);
            GL11.glEnable(3008);
            GL11.glShadeModel(7424);
            if (!this.radar.entries.isEmpty()) {
               for (RadarEntry m : this.radar.entries) {
                  double x = (m.posX - this.radar.xCoord) / (this.radar.getRange() * 2.0 + 1.0) * 192.0 - 4.0;
                  double z = (m.posZ - this.radar.zCoord) / (this.radar.getRange() * 2.0 + 1.0) * 192.0 - 4.0;
                  int t = m.blipLevel;
                  this.drawTexturedModalRectDouble(this.guiLeft + 108 + x, this.guiTop + 117 + z, 216, 8 * t, 8, 8);
               }
            }
         }
      }
   }

   public void drawTexturedModalRectDouble(double x, double y, int sourceX, int sourceY, int sizeX, int sizeY) {
      float f = 0.00390625F;
      float f1 = 0.00390625F;
      Tessellator tessellator = Tessellator.instance;
      tessellator.startDrawingQuads();
      tessellator.addVertexWithUV(x, y + sizeY, this.zLevel, (sourceX + 0) * f, (sourceY + sizeY) * f1);
      tessellator.addVertexWithUV(x + sizeX, y + sizeY, this.zLevel, (sourceX + sizeX) * f, (sourceY + sizeY) * f1);
      tessellator.addVertexWithUV(x + sizeX, y, this.zLevel, (sourceX + sizeX) * f, (sourceY + 0) * f1);
      tessellator.addVertexWithUV(x, y, this.zLevel, (sourceX + 0) * f, (sourceY + 0) * f1);
      tessellator.draw();
   }

   protected boolean checkClick(int x, int y, int left, int top, int sizeX, int sizeY) {
      return this.guiLeft + left <= x && this.guiLeft + left + sizeX > x && this.guiTop + top < y && this.guiTop + top + sizeY >= y;
   }

   protected void keyTyped(char c, int key) {
      if (key == 1 || key == this.mc.gameSettings.keyBindInventory.getKeyCode()) {
         this.mc.thePlayer.closeScreen();
      }

      if (this.checkClick(this.lastMouseX, this.lastMouseY, 8, 17, 200, 200) && c >= '1' && c <= '8') {
         int id = c - '1';
         if (!this.radar.entries.isEmpty()) {
            for (RadarEntry m : this.radar.entries) {
               int x = this.guiLeft + (int)((m.posX - this.radar.xCoord) / (this.radar.getRange() * 2.0 + 1.0) * 192.0) + 108;
               int z = this.guiTop + (int)((m.posZ - this.radar.zCoord) / (this.radar.getRange() * 2.0 + 1.0) * 192.0) + 117;
               if (this.lastMouseX + 5 > x && this.lastMouseX - 4 <= x && this.lastMouseY + 5 > z && this.lastMouseY - 4 <= z) {
                  NBTTagCompound data = new NBTTagCompound();
                  data.setInteger("launchEntity", m.entityID);
                  data.setInteger("link", id);
                  PacketDispatcher.wrapper.sendToServer(new NBTControlPacket(data, this.radar.xCoord, this.radar.yCoord, this.radar.zCoord));
                  return;
               }
            }
         }

         int tX = (int)((this.lastMouseX - this.guiLeft - 108) * (this.radar.getRange() * 2.0 + 1.0) / 192.0 + this.radar.xCoord);
         int tZ = (int)((this.lastMouseY - this.guiTop - 117) * (this.radar.getRange() * 2.0 + 1.0) / 192.0 + this.radar.zCoord);
         NBTTagCompound data = new NBTTagCompound();
         data.setInteger("launchPosX", tX);
         data.setInteger("launchPosZ", tZ);
         data.setInteger("link", id);
         PacketDispatcher.wrapper.sendToServer(new NBTControlPacket(data, this.radar.xCoord, this.radar.yCoord, this.radar.zCoord));
      }
   }

   public boolean doesGuiPauseGame() {
      return false;
   }

   public void updateScreen() {
      super.updateScreen();
      if (!this.mc.thePlayer.isEntityAlive() || this.mc.thePlayer.isDead) {
         this.mc.thePlayer.closeScreen();
      }
   }
}

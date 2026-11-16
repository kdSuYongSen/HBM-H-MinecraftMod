package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerSoyuzLauncher;
import com.hbm.packet.PacketDispatcher;
import com.hbm.packet.toserver.AuxButtonPacket;
import com.hbm.tileentity.machine.TileEntitySoyuzLauncher;
import com.hbm.util.i18n.I18nUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

@Deprecated
public class GUISoyuzLauncher extends GuiInfoContainer {
   private static ResourceLocation texture = new ResourceLocation("hbm:textures/gui/machine/gui_soyuz.png");
   private TileEntitySoyuzLauncher launcher;

   public GUISoyuzLauncher(InventoryPlayer invPlayer, TileEntitySoyuzLauncher tedf) {
      super(new ContainerSoyuzLauncher(invPlayer, tedf));
      this.launcher = tedf;
      this.xSize = 194;
      this.ySize = 244;
   }

   public void drawScreen(int mouseX, int mouseY, float f) {
      super.drawScreen(mouseX, mouseY, f);
      this.launcher.tanks[0].renderTankInfo(this, mouseX, mouseY, this.guiLeft + 152, this.guiTop + 44, 16, 52);
      this.launcher.tanks[1].renderTankInfo(this, mouseX, mouseY, this.guiLeft + 170, this.guiTop + 44, 16, 52);
      this.drawElectricityInfo(this, mouseX, mouseY, this.guiLeft + 134, this.guiTop + 44, 16, 52, this.launcher.power, 1000000L);
      String[] descText = I18nUtil.resolveKeyArray("desc.gui.soyuz.desc");
      this.drawCustomInfoStat(mouseX, mouseY, this.guiLeft - 16, this.guiTop + 53, 16, 16, this.guiLeft - 8, this.guiTop + 53 + 16, descText);
      String[] cargoText = I18nUtil.resolveKeyArray("desc.gui.soyuz.cargo");
      this.drawCustomInfoStat(mouseX, mouseY, this.guiLeft + 79, this.guiTop + 52, 18, 18, mouseX, mouseY, cargoText);
      String[] satelliteText = I18nUtil.resolveKeyArray("desc.gui.soyuz.satellite");
      this.drawCustomInfoStat(mouseX, mouseY, this.guiLeft + 97, this.guiTop + 52, 18, 18, mouseX, mouseY, satelliteText);
   }

   protected void mouseClicked(int x, int y, int i) {
      super.mouseClicked(x, y, i);
      if (this.guiLeft + 97 <= x && this.guiLeft + 97 + 18 > x && this.guiTop + 52 < y && this.guiTop + 52 + 18 >= y) {
         this.mc.getSoundHandler().playSound(PositionedSoundRecord.func_147674_a(new ResourceLocation("gui.button.press"), 1.0F));
         PacketDispatcher.wrapper.sendToServer(new AuxButtonPacket(this.launcher.xCoord, this.launcher.yCoord, this.launcher.zCoord, 0, 0));
      }

      if (this.guiLeft + 79 <= x && this.guiLeft + 79 + 18 > x && this.guiTop + 52 < y && this.guiTop + 52 + 18 >= y) {
         this.mc.getSoundHandler().playSound(PositionedSoundRecord.func_147674_a(new ResourceLocation("gui.button.press"), 1.0F));
         PacketDispatcher.wrapper.sendToServer(new AuxButtonPacket(this.launcher.xCoord, this.launcher.yCoord, this.launcher.zCoord, 1, 0));
      }

      if (this.guiLeft + 88 <= x && this.guiLeft + 88 + 18 > x && this.guiTop + 97 < y && this.guiTop + 97 + 18 >= y) {
         this.mc.getSoundHandler().playSound(PositionedSoundRecord.func_147674_a(new ResourceLocation("gui.button.press"), 1.0F));
         PacketDispatcher.wrapper.sendToServer(new AuxButtonPacket(this.launcher.xCoord, this.launcher.yCoord, this.launcher.zCoord, 0, 1));
      }
   }

   protected void drawGuiContainerForegroundLayer(int i, int j) {
      String name = this.launcher.hasCustomInventoryName() ? this.launcher.getInventoryName() : I18n.format(this.launcher.getInventoryName(), new Object[0]);
      this.fontRendererObj.drawString(name, this.xSize / 2 - this.fontRendererObj.getStringWidth(name) / 2, 4, 16777215);
      this.fontRendererObj.drawString(I18n.format("container.inventory", new Object[0]), 17, this.ySize - 96 + 2, 4210752);
      String secs = "" + this.launcher.countdown / 20;
      String cents = "" + this.launcher.countdown % 20 * 5;
      if (secs.length() == 1) {
         secs = "0" + secs;
      }

      if (cents.length() == 1) {
         cents = cents + "0";
      }

      float scale = 1.0F;
      GL11.glScalef(scale, scale, 1.0F);
      this.fontRendererObj.drawString(secs + ":" + cents, (int)(85.0F / scale), (int)(121.0F / scale), 16711680);
      GL11.glScalef(1.0F / scale, 1.0F / scale, 1.0F);
   }

   protected void drawGuiContainerBackgroundLayer(float p_146976_1_, int p_146976_2_, int p_146976_3_) {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
      this.drawTexturedModalRect(this.guiLeft, this.guiTop, 0, 0, this.xSize, this.ySize);
      int i = (int)this.launcher.getPowerScaled(52L);
      this.drawTexturedModalRect(this.guiLeft + 134, this.guiTop + 96 - i, 194, 52 - i, 16, i);
      this.drawTexturedModalRect(this.guiLeft + 97, this.guiTop + 79, 210 + (this.launcher.hasRocket() ? 18 : 0), 8, 18, 18);
      int j = this.launcher.designator();
      if (j > 0) {
         this.drawTexturedModalRect(this.guiLeft + 79, this.guiTop + 79, 210 + (j - 1) * 18, 8, 18, 18);
      }

      int k = this.launcher.mode;
      this.drawTexturedModalRect(this.guiLeft + 97 - k * 18, this.guiTop + 52, 228 - k * 18, 26, 18, 18);
      int l = this.launcher.orbital();
      if (l > 0) {
         this.drawTexturedModalRect(this.guiLeft + 79, this.guiTop + 25, 210 + (l - 1) * 18, 8, 18, 18);
      }

      int m = this.launcher.satellite();
      if (m > 0) {
         this.drawTexturedModalRect(this.guiLeft + 97, this.guiTop + 25, 210 + (m - 1) * 18, 8, 18, 18);
      }

      if (this.launcher.starting) {
         this.drawTexturedModalRect(this.guiLeft + 88, this.guiTop + 97, 210, 44, 18, 18);
      }

      if (this.launcher.hasFuel()) {
         this.drawTexturedModalRect(this.guiLeft + 157, this.guiTop + 31, 210, 0, 6, 8);
      } else {
         this.drawTexturedModalRect(this.guiLeft + 157, this.guiTop + 31, 216, 0, 6, 8);
      }

      if (this.launcher.hasOxy()) {
         this.drawTexturedModalRect(this.guiLeft + 175, this.guiTop + 31, 210, 0, 6, 8);
      } else {
         this.drawTexturedModalRect(this.guiLeft + 175, this.guiTop + 31, 216, 0, 6, 8);
      }

      if (this.launcher.hasPower()) {
         this.drawTexturedModalRect(this.guiLeft + 139, this.guiTop + 31, 210, 0, 6, 8);
      } else {
         this.drawTexturedModalRect(this.guiLeft + 139, this.guiTop + 31, 216, 0, 6, 8);
      }

      this.launcher.tanks[0].renderTank(this.guiLeft + 152, this.guiTop + 96, this.zLevel, 16, 52);
      this.launcher.tanks[1].renderTank(this.guiLeft + 170, this.guiTop + 96, this.zLevel, 16, 52);
      this.drawInfoPanel(this.guiLeft - 16, this.guiTop + 53, 16, 16, 2);
   }
}

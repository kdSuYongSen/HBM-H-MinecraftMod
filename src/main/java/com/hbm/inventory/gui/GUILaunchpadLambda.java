package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerLaunchpadLambda;
import com.hbm.packet.PacketDispatcher;
import com.hbm.packet.toserver.NBTControlPacket;
import com.hbm.tileentity.machine.TileEntityLaunchpadLambda;
import com.hbm.tileentity.machine.TileEntityLaunchpadSoyuz;
import com.hbm.util.i18n.I18nUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class GUILaunchpadLambda extends GuiInfoContainer {
   private static ResourceLocation texture = new ResourceLocation("hbm:textures/gui/machine/gui_launchpad_lambda.png");
   private TileEntityLaunchpadLambda launcher;

   public GUILaunchpadLambda(InventoryPlayer invPlayer, TileEntityLaunchpadLambda tedf) {
      super(new ContainerLaunchpadLambda(invPlayer, tedf));
      this.launcher = tedf;
      this.xSize = 176;
      this.ySize = 226;
   }

   public void drawScreen(int mouseX, int mouseY, float f) {
      super.drawScreen(mouseX, mouseY, f);
      this.launcher.tanks[0].renderTankInfo(this, mouseX, mouseY, this.guiLeft + 107, this.guiTop + 26, 16, 52);
      this.launcher.tanks[1].renderTankInfo(this, mouseX, mouseY, this.guiLeft + 125, this.guiTop + 26, 16, 52);
      this.drawElectricityInfo(this, mouseX, mouseY, this.guiLeft + 89, this.guiTop + 26, 16, 52, this.launcher.power, 1000000L);
      this.drawCustomInfoStat(mouseX, mouseY, this.guiLeft + 34, this.guiTop + 43, 18, 18, mouseX, mouseY, I18nUtil.resolveKeyArray("desc.gui.lambda.manual"));
      this.drawCustomInfoStat(mouseX, mouseY, this.guiLeft + 52, this.guiTop + 43, 18, 18, mouseX, mouseY, I18nUtil.resolveKeyArray("desc.gui.lambda.auto"));
   }

   protected void mouseClicked(int x, int y, int i) {
      super.mouseClicked(x, y, i);
      NBTTagCompound data = null;
      if (this.checkClick(x, y, 34, 43, 18, 18)) {
         data = new NBTTagCompound();
         data.setBoolean("auto", false);
      }

      if (this.checkClick(x, y, 52, 43, 18, 18)) {
         data = new NBTTagCompound();
         data.setBoolean("auto", true);
      }

      if (this.checkClick(x, y, 43, 70, 18, 18) && this.launcher.erected) {
         data = new NBTTagCompound();
         data.setBoolean("launch", true);
      }

      if (data != null) {
         this.click();
         PacketDispatcher.wrapper.sendToServer(new NBTControlPacket(data, this.launcher.xCoord, this.launcher.yCoord, this.launcher.zCoord));
      }
   }

   protected void drawGuiContainerForegroundLayer(int i, int j) {
      this.fontRendererObj.drawString(I18n.format("container.inventory", new Object[0]), 8, this.ySize - 96 + 2, 4210752);
      if (this.launcher.erected && this.launcher.countdown > 0) {
         int countdown = this.launcher.countdown;
         String secs = "" + countdown / 20;
         String cents = "" + countdown % 20 * 5;
         if (secs.length() == 1) {
            secs = "0" + secs;
         }

         if (cents.length() == 1) {
            cents = cents + "0";
         }

         float scale = 1.0F;
         GL11.glScalef(scale, scale, 1.0F);
         this.fontRendererObj.drawString(secs + ":" + cents, (int)(40.0F / scale), (int)(103.0F / scale), 16711680);
         GL11.glScalef(1.0F / scale, 1.0F / scale, 1.0F);
      } else if (!this.launcher.hasRocketLoaded()) {
         this.drawConstrainedLabel(I18nUtil.resolveKey("desc.gui.soyuz.idle"), 53, 107, 16711680, 1.0F, 22.0F);
      } else if (!this.launcher.erected) {
         this.drawConstrainedLabel(I18nUtil.resolveKey("desc.gui.soyuz.loading"), 53, 107, 16744448, 1.0F, 22.0F);
      } else {
         this.drawConstrainedLabel(I18nUtil.resolveKey("desc.gui.soyuz.ready"), 53, 107, 65280, 1.0F, 22.0F);
      }
   }

   protected void drawGuiContainerBackgroundLayer(float interp, int x, int y) {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
      this.drawTexturedModalRect(this.guiLeft, this.guiTop, 0, 0, this.xSize, this.ySize);
      int power = (int)(this.launcher.power * 52L / 1000000L);
      this.drawTexturedModalRect(this.guiLeft + 89, this.guiTop + 78 - power, 194, 52 - power, 16, power);
      this.drawTexturedModalRect(
         this.guiLeft + 34 + (this.launcher.autolaunch ? 18 : 0), this.guiTop + 43, 210 + (this.launcher.autolaunch ? 18 : 0), 26, 18, 18
      );
      this.drawTexturedModalRect(this.guiLeft + 112, this.guiTop + 13, this.launcher.hasJetFuel() ? 210 : 216, 0, 6, 8);
      this.drawTexturedModalRect(this.guiLeft + 130, this.guiTop + 13, this.launcher.hasOxidizer() ? 210 : 216, 0, 6, 8);
      this.drawTexturedModalRect(this.guiLeft + 94, this.guiTop + 13, this.launcher.power >= 10000L ? 210 : 216, 0, 6, 8);
      if (this.launcher.countdown > 0) {
         this.drawTexturedModalRect(this.guiLeft + 43, this.guiTop + 70, 210, 44, 18, 18);
      }

      if (!this.launcher.hasRocketLoaded()) {
         this.drawTexturedModalRect(this.guiLeft + 34, this.guiTop + 16, 210, 8, 18, 18);
      } else {
         this.drawTexturedModalRect(this.guiLeft + 34, this.guiTop + 16, 228, 8, 18, 18);
      }

      if (this.launcher.slots[1] != null && !TileEntityLaunchpadSoyuz.needsOrbiter(this.launcher.slots[1])) {
         this.drawTexturedModalRect(this.guiLeft + 52, this.guiTop + 16, 228, 8, 18, 18);
      } else {
         this.drawTexturedModalRect(this.guiLeft + 52, this.guiTop + 16, 210, 8, 18, 18);
      }

      this.launcher.tanks[0].renderTank(this.guiLeft + 107, this.guiTop + 78, this.zLevel, 16, 52);
      this.launcher.tanks[1].renderTank(this.guiLeft + 125, this.guiTop + 78, this.zLevel, 16, 52);
   }
}

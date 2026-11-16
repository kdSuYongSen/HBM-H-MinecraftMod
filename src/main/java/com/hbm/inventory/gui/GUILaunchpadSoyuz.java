package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerLaunchpadSoyuz;
import com.hbm.packet.PacketDispatcher;
import com.hbm.packet.toserver.NBTControlPacket;
import com.hbm.tileentity.machine.TileEntityLaunchpadSoyuz;
import com.hbm.util.i18n.I18nUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class GUILaunchpadSoyuz extends GuiInfoContainer {
   private static ResourceLocation texture = new ResourceLocation("hbm:textures/gui/machine/gui_launchpad_soyuz.png");
   private TileEntityLaunchpadSoyuz launcher;

   public GUILaunchpadSoyuz(InventoryPlayer invPlayer, TileEntityLaunchpadSoyuz tedf) {
      super(new ContainerLaunchpadSoyuz(invPlayer, tedf));
      this.launcher = tedf;
      this.xSize = 194;
      this.ySize = 244;
   }

   public void drawScreen(int mouseX, int mouseY, float f) {
      super.drawScreen(mouseX, mouseY, f);
      this.launcher.tanks[0].renderTankInfo(this, mouseX, mouseY, this.guiLeft + 152, this.guiTop + 44, 16, 52);
      this.launcher.tanks[1].renderTankInfo(this, mouseX, mouseY, this.guiLeft + 170, this.guiTop + 44, 16, 52);
      this.drawElectricityInfo(this, mouseX, mouseY, this.guiLeft + 134, this.guiTop + 44, 16, 52, this.launcher.power, 1000000L);
      this.drawCustomInfoStat(mouseX, mouseY, this.guiLeft + 79, this.guiTop + 52, 18, 18, mouseX, mouseY, I18nUtil.resolveKeyArray("desc.gui.soyuz.cargo"));
      this.drawCustomInfoStat(mouseX, mouseY, this.guiLeft + 97, this.guiTop + 52, 18, 18, mouseX, mouseY, I18nUtil.resolveKeyArray("desc.gui.soyuz.satellite"));
   }

   protected void mouseClicked(int x, int y, int i) {
      super.mouseClicked(x, y, i);
      NBTTagCompound data = null;
      if (this.guiLeft + 79 <= x && this.guiLeft + 79 + 18 > x && this.guiTop + 52 < y && this.guiTop + 52 + 18 >= y) {
         data = new NBTTagCompound();
         data.setBoolean("cargo", true);
      }

      if (this.guiLeft + 97 <= x && this.guiLeft + 97 + 18 > x && this.guiTop + 52 < y && this.guiTop + 52 + 18 >= y) {
         data = new NBTTagCompound();
         data.setBoolean("cargo", false);
      }

      if (this.guiLeft + 88 <= x
         && this.guiLeft + 88 + 18 > x
         && this.guiTop + 97 < y
         && this.guiTop + 97 + 18 >= y
         && this.launcher.soyuzStatus == TileEntityLaunchpadSoyuz.SoyuzStatus.READY) {
         data = new NBTTagCompound();
         data.setBoolean("launch", true);
      }

      if (data != null) {
         this.click();
         PacketDispatcher.wrapper.sendToServer(new NBTControlPacket(data, this.launcher.xCoord, this.launcher.yCoord, this.launcher.zCoord));
      }
   }

   protected void drawGuiContainerForegroundLayer(int i, int j) {
      String name = this.launcher.hasCustomInventoryName() ? this.launcher.getInventoryName() : I18n.format(this.launcher.getInventoryName(), new Object[0]);
      this.fontRendererObj.drawString(name, this.xSize / 2 - this.fontRendererObj.getStringWidth(name) / 2, 4, 16777215);
      this.fontRendererObj.drawString(I18n.format("container.inventory", new Object[0]), 17, this.ySize - 96 + 2, 4210752);
      if (this.launcher.soyuzStatus == TileEntityLaunchpadSoyuz.SoyuzStatus.LAUNCHING) {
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
         this.fontRendererObj.drawString(secs + ":" + cents, (int)(85.0F / scale), (int)(121.0F / scale), 16711680);
         GL11.glScalef(1.0F / scale, 1.0F / scale, 1.0F);
      } else if (this.launcher.soyuzStatus == TileEntityLaunchpadSoyuz.SoyuzStatus.ABSENT) {
         this.drawConstrainedLabel(I18nUtil.resolveKey("desc.gui.soyuz.idle"), 97, 125, 16711680, 1.0F, 22.0F);
      } else if (this.launcher.soyuzStatus == TileEntityLaunchpadSoyuz.SoyuzStatus.LOADING) {
         this.drawConstrainedLabel(I18nUtil.resolveKey("desc.gui.soyuz.loading"), 97, 125, 16744448, 1.0F, 22.0F);
      } else if (this.launcher.soyuzStatus == TileEntityLaunchpadSoyuz.SoyuzStatus.FUELING) {
         this.drawConstrainedLabel(I18nUtil.resolveKey("desc.gui.soyuz.fueling"), 97, 125, 16776960, 1.0F, 22.0F);
      } else if (this.launcher.soyuzStatus == TileEntityLaunchpadSoyuz.SoyuzStatus.READY) {
         this.drawConstrainedLabel(I18nUtil.resolveKey("desc.gui.soyuz.ready"), 97, 125, 65280, 1.0F, 22.0F);
      }
   }

   protected void drawGuiContainerBackgroundLayer(float interp, int x, int y) {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
      this.drawTexturedModalRect(this.guiLeft, this.guiTop, 0, 0, this.xSize, this.ySize);
      int power = (int)(this.launcher.power * 52L / 1000000L);
      this.drawTexturedModalRect(this.guiLeft + 134, this.guiTop + 96 - power, 194, 52 - power, 16, power);
      this.drawTexturedModalRect(this.guiLeft + 97 - (this.launcher.cargoMode ? 18 : 0), this.guiTop + 52, 228 - (this.launcher.cargoMode ? 18 : 0), 26, 18, 18);
      this.drawTexturedModalRect(this.guiLeft + 157, this.guiTop + 31, this.launcher.hasJetFuel() ? 210 : 216, 0, 6, 8);
      this.drawTexturedModalRect(this.guiLeft + 175, this.guiTop + 31, this.launcher.hasOxidizer() ? 210 : 216, 0, 6, 8);
      this.drawTexturedModalRect(this.guiLeft + 139, this.guiTop + 31, this.launcher.power >= 10000L ? 210 : 216, 0, 6, 8);
      int l = this.launcher.orbital();
      if (l > 0) {
         this.drawTexturedModalRect(this.guiLeft + 79, this.guiTop + 25, 210 + (l - 1) * 18, 8, 18, 18);
      }

      if (this.launcher.loadedType == -1) {
         this.drawTexturedModalRect(this.guiLeft + 97, this.guiTop + 79, 210, 8, 18, 18);
      } else {
         this.drawTexturedModalRect(this.guiLeft + 97, this.guiTop + 79, 228, 8, 18, 18);
      }

      if (!this.launcher.cargoMode) {
         if (this.launcher.slots[2] == null) {
            this.drawTexturedModalRect(this.guiLeft + 97, this.guiTop + 25, 210, 8, 18, 18);
         } else {
            this.drawTexturedModalRect(this.guiLeft + 97, this.guiTop + 25, 228, 8, 18, 18);
         }
      } else if (this.launcher.slots[1] == null) {
         this.drawTexturedModalRect(this.guiLeft + 79, this.guiTop + 79, 210, 8, 18, 18);
      } else {
         this.drawTexturedModalRect(this.guiLeft + 79, this.guiTop + 79, 228, 8, 18, 18);
      }

      if (this.launcher.soyuzStatus == TileEntityLaunchpadSoyuz.SoyuzStatus.LAUNCHING) {
         this.drawTexturedModalRect(this.guiLeft + 88, this.guiTop + 97, 210, 44, 18, 18);
      }

      this.launcher.tanks[0].renderTank(this.guiLeft + 152, this.guiTop + 96, this.zLevel, 16, 52);
      this.launcher.tanks[1].renderTank(this.guiLeft + 170, this.guiTop + 96, this.zLevel, 16, 52);
   }
}

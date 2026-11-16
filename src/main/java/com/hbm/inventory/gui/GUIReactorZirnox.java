package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerReactorZirnox;
import com.hbm.inventory.gui.element.GUIElements;
import com.hbm.packet.PacketDispatcher;
import com.hbm.packet.toserver.NBTControlPacket;
import com.hbm.tileentity.machine.TileEntityReactorZirnox;
import com.hbm.util.i18n.I18nUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class GUIReactorZirnox extends GuiInfoContainer {
   private static final ResourceLocation texture = new ResourceLocation("hbm", "textures/gui/reactors/gui_zirnox.png");
   private TileEntityReactorZirnox zirnox;

   public GUIReactorZirnox(InventoryPlayer invPlayer, TileEntityReactorZirnox tile) {
      super(new ContainerReactorZirnox(invPlayer, tile));
      this.zirnox = tile;
      this.xSize = 203;
      this.ySize = 256;
   }

   public void drawScreen(int mouseX, int mouseY, float f) {
      super.drawScreen(mouseX, mouseY, f);
      this.zirnox.steam.renderTankInfo(this, mouseX, mouseY, this.guiLeft + 160, this.guiTop + 108, 18, 12);
      this.zirnox.carbonDioxide.renderTankInfo(this, mouseX, mouseY, this.guiLeft + 142, this.guiTop + 108, 18, 12);
      this.zirnox.water.renderTankInfo(this, mouseX, mouseY, this.guiLeft + 178, this.guiTop + 108, 18, 12);
      this.drawCustomInfo(
         this,
         mouseX,
         mouseY,
         this.guiLeft + 160,
         this.guiTop + 33,
         18,
         17,
         new String[]{"Temperature:", "   " + Math.round(this.zirnox.heat * 1.0E-5 * 780.0 + 20.0) + "\u00b0C"}
      );
      this.drawCustomInfo(
         this,
         mouseX,
         mouseY,
         this.guiLeft + 178,
         this.guiTop + 33,
         18,
         17,
         new String[]{"Pressure:", "   " + Math.round(this.zirnox.pressure * 1.0E-5 * 30.0) + " bar"}
      );
      String[] coolantText = I18nUtil.resolveKeyArray("desc.gui.zirnox.coolant");
      this.drawCustomInfoStat(mouseX, mouseY, this.guiLeft - 16, this.guiTop + 36, 16, 16, this.guiLeft - 8, this.guiTop + 36 + 16, coolantText);
      String[] pressureText = I18nUtil.resolveKeyArray("desc.gui.zirnox.pressure");
      this.drawCustomInfoStat(mouseX, mouseY, this.guiLeft - 16, this.guiTop + 36 + 16, 16, 16, this.guiLeft - 8, this.guiTop + 36 + 16 + 16, pressureText);
      if (this.zirnox.water.getFill() <= 0) {
         String[] warning1 = I18nUtil.resolveKeyArray("desc.gui.zirnox.warning1");
         this.drawCustomInfoStat(mouseX, mouseY, this.guiLeft - 16, this.guiTop + 36 + 32, 16, 16, this.guiLeft - 8, this.guiTop + 36 + 32 + 16, warning1);
      }

      if (this.zirnox.carbonDioxide.getFill() < 4000) {
         String[] warning2 = I18nUtil.resolveKeyArray("desc.gui.zirnox.warning2");
         this.drawCustomInfoStat(
            mouseX, mouseY, this.guiLeft - 16, this.guiTop + 36 + 32 + 16, 16, 16, this.guiLeft - 8, this.guiTop + 36 + 32 + 16 + 16, warning2
         );
      }
   }

   protected void mouseClicked(int x, int y, int i) {
      super.mouseClicked(x, y, i);
      NBTTagCompound control = new NBTTagCompound();
      if (this.guiLeft + 144 <= x && this.guiLeft + 144 + 14 > x && this.guiTop + 35 < y && this.guiTop + 35 + 14 >= y) {
         control.setBoolean("control", true);
         PacketDispatcher.wrapper.sendToServer(new NBTControlPacket(control, this.zirnox.xCoord, this.zirnox.yCoord, this.zirnox.zCoord));
         this.mc.getSoundHandler().playSound(PositionedSoundRecord.func_147674_a(new ResourceLocation("hbm:block.rbmk_az5_cover"), 0.5F));
      }

      if (this.guiLeft + 151 <= x && this.guiLeft + 151 + 36 > x && this.guiTop + 51 < y && this.guiTop + 51 + 36 >= y) {
         control.setBoolean("vent", true);
         PacketDispatcher.wrapper.sendToServer(new NBTControlPacket(control, this.zirnox.xCoord, this.zirnox.yCoord, this.zirnox.zCoord));
         this.mc.getSoundHandler().playSound(PositionedSoundRecord.func_147674_a(new ResourceLocation("hbm:block.rbmk_az5_cover"), 0.5F));
      }
   }

   protected void drawGuiContainerForegroundLayer(int i, int j) {
      String name = this.zirnox.hasCustomInventoryName() ? this.zirnox.getInventoryName() : I18n.format(this.zirnox.getInventoryName(), new Object[0]);
      this.fontRendererObj.drawString(name, this.xSize / 2 - this.fontRendererObj.getStringWidth(name) / 2, 6, 4210752);
      this.fontRendererObj.drawString(I18n.format("container.inventory", new Object[0]), 8, this.ySize - 96, 4210752);
   }

   protected void drawGuiContainerBackgroundLayer(float p_146976_1_, int p_146976_2_, int p_146976_3_) {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
      this.drawTexturedModalRect(this.guiLeft, this.guiTop, 0, 0, this.xSize, this.ySize);
      GUIElements.drawSmoothLinearGauge(
         this.guiLeft + 162,
         this.guiTop + 114,
         this.zLevel,
         (double)this.zirnox.steam.getFill() / this.zirnox.steam.getMaxFill(),
         2.0,
         5.0,
         0.75,
         14.0,
         0.0F,
         8323072
      );
      GUIElements.drawSmoothLinearGauge(
         this.guiLeft + 144,
         this.guiTop + 114,
         this.zLevel,
         (double)this.zirnox.carbonDioxide.getFill() / this.zirnox.carbonDioxide.getMaxFill(),
         2.0,
         5.0,
         0.75,
         14.0,
         0.0F,
         8323072
      );
      GUIElements.drawSmoothLinearGauge(
         this.guiLeft + 180,
         this.guiTop + 114,
         this.zLevel,
         (double)this.zirnox.water.getFill() / this.zirnox.water.getMaxFill(),
         2.0,
         5.0,
         0.75,
         14.0,
         0.0F,
         8323072
      );
      GUIElements.drawSmoothGauge(this.guiLeft + 169, this.guiTop + 42, this.zLevel, this.zirnox.heat / 100000.0, 5.0, 2.0, 1.0, 8323072);
      GUIElements.drawSmoothGauge(this.guiLeft + 187, this.guiTop + 42, this.zLevel, this.zirnox.pressure / 100000.0, 5.0, 2.0, 1.0, 8323072);
      if (this.zirnox.isOn) {
         for (int x = 0; x < 4; x++) {
            for (int y = 0; y < 4; y++) {
               this.drawTexturedModalRect(this.guiLeft + 7 + 36 * x, this.guiTop + 15 + 36 * y, 238, 238, 18, 18);
            }
         }

         for (int x = 0; x < 3; x++) {
            for (int y = 0; y < 3; y++) {
               this.drawTexturedModalRect(this.guiLeft + 25 + 36 * x, this.guiTop + 33 + 36 * y, 238, 238, 18, 18);
            }
         }

         this.drawTexturedModalRect(this.guiLeft + 142, this.guiTop + 15, 220, 238, 18, 18);
      }

      this.drawInfoPanel(this.guiLeft - 16, this.guiTop + 36, 16, 16, 2);
      this.drawInfoPanel(this.guiLeft - 16, this.guiTop + 36 + 16, 16, 16, 3);
      if (this.zirnox.water.getFill() <= 0) {
         this.drawInfoPanel(this.guiLeft - 16, this.guiTop + 36 + 32, 16, 16, 6);
      }

      if (this.zirnox.carbonDioxide.getFill() <= 4000) {
         this.drawInfoPanel(this.guiLeft - 16, this.guiTop + 36 + 32 + 16, 16, 16, 6);
      }
   }
}

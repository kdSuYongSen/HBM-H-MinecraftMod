package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerPneumoStorageMono;
import com.hbm.inventory.gui.element.GUIElements;
import com.hbm.tileentity.network.pneumatic.TileEntityPneumoStorageMono;
import com.hbm.tileentity.network.pneumatic.TileEntityPneumoTube;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class GUIPneumoStorageMono extends GuiInfoContainer {
   private static ResourceLocation texture = new ResourceLocation("hbm:textures/gui/storage/gui_pneumatic_mono.png");
   protected TileEntityPneumoStorageMono storage;

   public GUIPneumoStorageMono(InventoryPlayer invPlayer, TileEntityPneumoStorageMono storage) {
      super(new ContainerPneumoStorageMono(invPlayer, storage));
      this.storage = storage;
      this.xSize = 200;
      this.ySize = 181;
   }

   public void drawScreen(int x, int y, float interp) {
      super.drawScreen(x, y, interp);
      this.drawCustomInfoStat(
         x,
         y,
         this.guiLeft + 174,
         this.guiTop + 36,
         20,
         8,
         x,
         y,
         new String[]{
            "Compressor: " + this.storage.compair.getPressure() + " PU",
            "Max range: " + TileEntityPneumoTube.getRangeFromPressure(this.storage.compair.getPressure()) + "m"
         }
      );
   }

   protected void mouseClicked(int x, int y, int i) {
      super.mouseClicked(x, y, i);
      this.clickSendFlag(this.storage, x, y, 174, 36, 20, 8, "pressure");
   }

   protected void drawGuiContainerForegroundLayer(int i, int j) {
      String name = this.storage.hasCustomInventoryName() ? this.storage.getInventoryName() : I18n.format(this.storage.getInventoryName(), new Object[0]);
      this.fontRendererObj.drawString(name, 88 - this.fontRendererObj.getStringWidth(name) / 2, 5, 4210752);
      this.fontRendererObj.drawString(I18n.format("container.inventory", new Object[0]), 8, this.ySize - 96 + 2, 4210752);

      for (int k = 0; k < 3; k++) {
         if (this.storage.slots[k] != null) {
            int amount = this.storage.amounts[k];
            String percent = " (" + (int)(amount * 1000.0 / 100000.0) / 10.0 + "%)";
            this.fontRendererObj.drawString(String.format(Locale.US, "%,d", amount) + percent, 50, 22 + k * 18, 0);
         }
      }
   }

   protected void drawGuiContainerBackgroundLayer(float p_146976_1_, int p_146976_2_, int p_146976_3_) {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
      this.drawTexturedModalRect(this.guiLeft, this.guiTop, 0, 0, this.xSize, this.ySize);

      for (int i = 0; i < 3; i++) {
         if (this.storage.slots[i] != null) {
            int bar = this.storage.amounts[i] * 124 / 100000;
            this.drawTexturedModalRect(this.guiLeft + 44, this.guiTop + 17 + i * 18, 0, 181, bar, 16);
         }
      }

      this.drawTexturedModalRect(this.guiLeft + 174 + 4 * (this.storage.compair.getPressure() - 1), this.guiTop + 36, 200, 0, 4, 8);
      GUIElements.drawSmoothGauge(
         this.guiLeft + 184,
         this.guiTop + 25,
         this.zLevel,
         (double)this.storage.compair.getFill() / this.storage.compair.getMaxFill(),
         5.0,
         2.0,
         1.0,
         13265987,
         11223587
      );
   }
}

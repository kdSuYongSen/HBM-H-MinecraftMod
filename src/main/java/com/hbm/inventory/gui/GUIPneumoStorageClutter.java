package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerPneumoStorageClutter;
import com.hbm.inventory.gui.element.GUIElements;
import com.hbm.tileentity.network.pneumatic.TileEntityPneumoStorageClutter;
import com.hbm.tileentity.network.pneumatic.TileEntityPneumoTube;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class GUIPneumoStorageClutter extends GuiInfoContainer {
   private static ResourceLocation texture = new ResourceLocation("hbm:textures/gui/storage/gui_pneumatic_clutter.png");
   protected TileEntityPneumoStorageClutter storage;

   public GUIPneumoStorageClutter(InventoryPlayer invPlayer, TileEntityPneumoStorageClutter storage) {
      super(new ContainerPneumoStorageClutter(invPlayer, storage));
      this.storage = storage;
      this.xSize = 200;
      this.ySize = 235;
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
   }

   protected void drawGuiContainerBackgroundLayer(float p_146976_1_, int p_146976_2_, int p_146976_3_) {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
      this.drawTexturedModalRect(this.guiLeft, this.guiTop, 0, 0, this.xSize, this.ySize);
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

package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerDroneProvider;
import com.hbm.tileentity.network.TileEntityDroneProvider;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class GUIDroneProvider extends GuiContainer {
   private static ResourceLocation texture = new ResourceLocation("hbm:textures/gui/storage/gui_drone_provider.png");
   private TileEntityDroneProvider diFurnace;

   public GUIDroneProvider(InventoryPlayer invPlayer, TileEntityDroneProvider tedf) {
      super(new ContainerDroneProvider(invPlayer, tedf));
      this.diFurnace = tedf;
      this.xSize = 176;
      this.ySize = 186;
   }

   protected void drawGuiContainerForegroundLayer(int i, int j) {
      String name = this.diFurnace.hasCustomInventoryName() ? this.diFurnace.getInventoryName() : I18n.format(this.diFurnace.getInventoryName(), new Object[0]);
      this.fontRendererObj.drawString(name, this.xSize / 2 - this.fontRendererObj.getStringWidth(name) / 2, 6, 4210752);
      this.fontRendererObj.drawString(I18n.format("container.inventory", new Object[0]), 8, this.ySize - 96 + 2, 4210752);
   }

   protected void drawGuiContainerBackgroundLayer(float p_146976_1_, int p_146976_2_, int p_146976_3_) {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
      this.drawTexturedModalRect(this.guiLeft, this.guiTop, 0, 0, this.xSize, this.ySize);
   }
}

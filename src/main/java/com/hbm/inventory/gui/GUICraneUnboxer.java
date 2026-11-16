package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerCraneUnboxer;
import com.hbm.tileentity.network.TileEntityCraneUnboxer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class GUICraneUnboxer extends GuiInfoContainer {
   private static ResourceLocation texture = new ResourceLocation("hbm:textures/gui/storage/gui_crane_unboxer.png");
   private TileEntityCraneUnboxer boxer;

   public GUICraneUnboxer(InventoryPlayer invPlayer, TileEntityCraneUnboxer tedf) {
      super(new ContainerCraneUnboxer(invPlayer, tedf));
      this.boxer = tedf;
      this.xSize = 176;
      this.ySize = 185;
   }

   public void drawScreen(int x, int y, float interp) {
      super.drawScreen(x, y, interp);
   }

   protected void mouseClicked(int x, int y, int i) {
      super.mouseClicked(x, y, i);
   }

   protected void drawGuiContainerForegroundLayer(int i, int j) {
      String name = this.boxer.hasCustomInventoryName() ? this.boxer.getInventoryName() : I18n.format(this.boxer.getInventoryName(), new Object[0]);
      this.fontRendererObj.drawString(name, this.xSize / 2 - this.fontRendererObj.getStringWidth(name) / 2, 6, 4210752);
      this.fontRendererObj.drawString(I18n.format("container.inventory", new Object[0]), 8, this.ySize - 96 + 2, 4210752);
   }

   protected void drawGuiContainerBackgroundLayer(float interp, int i, int j) {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
      this.drawTexturedModalRect(this.guiLeft, this.guiTop, 0, 0, this.xSize, this.ySize);
   }
}

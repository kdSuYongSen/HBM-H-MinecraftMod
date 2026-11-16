package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerCrateDesh;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class GUICrateDesh extends GuiCrateBase {
   private static ResourceLocation texture = new ResourceLocation("hbm:textures/gui/storage/gui_crate_desh.png");
   private IInventory crate;

   public GUICrateDesh(InventoryPlayer invPlayer, IInventory inv) {
      super(new ContainerCrateDesh(invPlayer, inv));
      this.crate = inv;
      this.xSize = 248;
      this.ySize = 256;
   }

   protected void drawGuiContainerForegroundLayer(int i, int j) {
      String name = this.crate.hasCustomInventoryName() ? this.crate.getInventoryName() : I18n.format(this.crate.getInventoryName(), new Object[0]);
      this.fontRendererObj.drawString(name, this.xSize / 2 - this.fontRendererObj.getStringWidth(name) / 2, 6, 4210752);
      this.fontRendererObj.drawString(I18n.format("container.inventory", new Object[0]), 44, this.ySize - 96 + 3, 4210752);
   }

   protected void drawGuiContainerBackgroundLayer(float p_146976_1_, int p_146976_2_, int p_146976_3_) {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
      this.drawTexturedModalRect(this.guiLeft, this.guiTop, 0, 0, this.xSize, this.ySize);
   }
}

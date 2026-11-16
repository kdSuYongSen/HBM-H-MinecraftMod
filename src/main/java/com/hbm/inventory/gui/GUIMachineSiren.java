package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerMachineSiren;
import com.hbm.items.machine.ItemCassette;
import com.hbm.tileentity.machine.TileEntityMachineSiren;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class GUIMachineSiren extends GuiContainer {
   private static ResourceLocation texture = new ResourceLocation("hbm:textures/gui/gui_siren.png");
   private TileEntityMachineSiren siren;

   public GUIMachineSiren(InventoryPlayer invPlayer, TileEntityMachineSiren tedf) {
      super(new ContainerMachineSiren(invPlayer, tedf));
      this.siren = tedf;
      this.xSize = 176;
      this.ySize = 166;
   }

   protected void drawGuiContainerForegroundLayer(int i, int j) {
      String name = this.siren.hasCustomInventoryName() ? this.siren.getInventoryName() : I18n.format(this.siren.getInventoryName(), new Object[0]);
      this.fontRendererObj.drawString(name, this.xSize / 2 - this.fontRendererObj.getStringWidth(name) / 2, 6, 4210752);
      this.fontRendererObj.drawString(I18n.format("container.inventory", new Object[0]), 8, this.ySize - 96 + 2, 4210752);
      if (!this.siren.getCurrentType().name().equals(ItemCassette.TrackType.NULL.name())) {
         int color = this.siren.getCurrentType().getColor();
         this.fontRendererObj.drawString(this.siren.getCurrentType().getTrackTitle(), 46, 28, color);
         this.fontRendererObj.drawString("Type: " + this.siren.getCurrentType().getType().name(), 46, 40, color);
         this.fontRendererObj.drawString("Volume: " + this.siren.getCurrentType().getVolume(), 46, 52, color);
      }
   }

   protected void drawGuiContainerBackgroundLayer(float p_146976_1_, int p_146976_2_, int p_146976_3_) {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
      this.drawTexturedModalRect(this.guiLeft, this.guiTop, 0, 0, this.xSize, this.ySize);
   }
}

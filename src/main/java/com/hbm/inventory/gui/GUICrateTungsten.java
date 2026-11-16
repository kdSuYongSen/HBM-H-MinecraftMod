package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerCrateTungsten;
import com.hbm.tileentity.machine.storage.TileEntityCrateTungsten;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class GUICrateTungsten extends GuiCrateBase {
   private static ResourceLocation texture = new ResourceLocation("hbm:textures/gui/storage/gui_crate_tungsten.png");
   private static ResourceLocation texture_hot = new ResourceLocation("hbm:textures/gui/storage/gui_crate_tungsten_hot.png");
   private IInventory diFurnace;

   public GUICrateTungsten(InventoryPlayer invPlayer, IInventory tedf) {
      super(new ContainerCrateTungsten(invPlayer, tedf));
      this.setupGUI(tedf);
   }

   private void setupGUI(IInventory tedf) {
      this.diFurnace = tedf;
      this.xSize = 176;
      this.ySize = 168;
   }

   protected void drawGuiContainerForegroundLayer(int i, int j) {
      String name = this.diFurnace.hasCustomInventoryName() ? this.diFurnace.getInventoryName() : I18n.format(this.diFurnace.getInventoryName(), new Object[0]);
      this.fontRendererObj.drawString(name, this.xSize / 2 - this.fontRendererObj.getStringWidth(name) / 2, 6, 16777215);
      this.fontRendererObj.drawString(I18n.format("container.inventory", new Object[0]), 8, this.ySize - 96 + 2, 16777215);
   }

   protected void drawGuiContainerBackgroundLayer(float p_146976_1_, int p_146976_2_, int p_146976_3_) {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      if (this.diFurnace instanceof TileEntityCrateTungsten) {
         TileEntityCrateTungsten crate = (TileEntityCrateTungsten)this.diFurnace;
         if (crate.getWorldObj().getBlockMetadata(crate.xCoord, crate.yCoord, crate.zCoord) == 0) {
            Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
         } else {
            Minecraft.getMinecraft().getTextureManager().bindTexture(texture_hot);
         }
      } else {
         Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
      }

      this.drawTexturedModalRect(this.guiLeft, this.guiTop, 0, 0, this.xSize, this.ySize);
   }
}

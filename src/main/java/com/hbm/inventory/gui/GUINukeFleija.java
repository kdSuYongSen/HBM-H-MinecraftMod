package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerNukeFleija;
import com.hbm.items.ModItems;
import com.hbm.tileentity.bomb.TileEntityNukeFleija;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class GUINukeFleija extends GuiContainer {
   private static ResourceLocation texture = new ResourceLocation("hbm:textures/gui/weapon/fleijaSchematic.png");
   private TileEntityNukeFleija testNuke;

   public GUINukeFleija(InventoryPlayer invPlayer, TileEntityNukeFleija tedf) {
      super(new ContainerNukeFleija(invPlayer, tedf));
      this.testNuke = tedf;
      this.xSize = 176;
      this.ySize = 222;
   }

   protected void drawGuiContainerForegroundLayer(int i, int j) {
      String name = this.testNuke.hasCustomInventoryName() ? this.testNuke.getInventoryName() : I18n.format(this.testNuke.getInventoryName(), new Object[0]);
      this.fontRendererObj.drawString(name, this.xSize / 2 - this.fontRendererObj.getStringWidth(name) / 2, 6, 4210752);
      this.fontRendererObj.drawString(I18n.format("container.inventory", new Object[0]), 8, this.ySize - 96 + 2, 4210752);
   }

   protected void drawGuiContainerBackgroundLayer(float p_146976_1_, int p_146976_2_, int p_146976_3_) {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
      this.drawTexturedModalRect(this.guiLeft, this.guiTop, 0, 0, this.xSize, this.ySize);
      if (this.testNuke.slots[0] != null && this.testNuke.slots[0].getItem() == ModItems.fleija_igniter) {
         this.drawTexturedModalRect(this.guiLeft + 7, this.guiTop + 88, 176, 0, 30, 20);
      }

      if (this.testNuke.slots[1] != null && this.testNuke.slots[1].getItem() == ModItems.fleija_igniter) {
         this.drawTexturedModalRect(this.guiLeft + 139, this.guiTop + 88, 206, 0, 30, 20);
      }

      if (this.testNuke.slots[2] != null && this.testNuke.slots[2].getItem() == ModItems.fleija_propellant) {
         this.drawTexturedModalRect(this.guiLeft + 57, this.guiTop + 77, 176, 62, 18, 14);
      }

      if (this.testNuke.slots[3] != null && this.testNuke.slots[3].getItem() == ModItems.fleija_propellant) {
         this.drawTexturedModalRect(this.guiLeft + 57, this.guiTop + 91, 176, 76, 18, 14);
      }

      if (this.testNuke.slots[4] != null && this.testNuke.slots[4].getItem() == ModItems.fleija_propellant) {
         this.drawTexturedModalRect(this.guiLeft + 57, this.guiTop + 105, 176, 90, 18, 14);
      }

      if (this.testNuke.slots[5] != null && this.testNuke.slots[5].getItem() == ModItems.fleija_core) {
         this.drawTexturedModalRect(this.guiLeft + 85, this.guiTop + 77, 176, 20, 18, 15);
      }

      if (this.testNuke.slots[6] != null && this.testNuke.slots[6].getItem() == ModItems.fleija_core) {
         this.drawTexturedModalRect(this.guiLeft + 103, this.guiTop + 77, 194, 20, 18, 15);
      }

      if (this.testNuke.slots[7] != null && this.testNuke.slots[7].getItem() == ModItems.fleija_core) {
         this.drawTexturedModalRect(this.guiLeft + 85, this.guiTop + 92, 176, 35, 18, 12);
      }

      if (this.testNuke.slots[8] != null && this.testNuke.slots[8].getItem() == ModItems.fleija_core) {
         this.drawTexturedModalRect(this.guiLeft + 103, this.guiTop + 92, 194, 35, 18, 12);
      }

      if (this.testNuke.slots[9] != null && this.testNuke.slots[9].getItem() == ModItems.fleija_core) {
         this.drawTexturedModalRect(this.guiLeft + 85, this.guiTop + 104, 176, 47, 18, 15);
      }

      if (this.testNuke.slots[10] != null && this.testNuke.slots[10].getItem() == ModItems.fleija_core) {
         this.drawTexturedModalRect(this.guiLeft + 103, this.guiTop + 104, 194, 47, 18, 15);
      }
   }
}

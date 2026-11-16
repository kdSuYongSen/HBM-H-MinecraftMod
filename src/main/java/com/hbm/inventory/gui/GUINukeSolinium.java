package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerNukeSolinium;
import com.hbm.items.ModItems;
import com.hbm.tileentity.bomb.TileEntityNukeSolinium;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class GUINukeSolinium extends GuiContainer {
   private static ResourceLocation texture = new ResourceLocation("hbm:textures/gui/weapon/soliniumSchematic.png");
   private TileEntityNukeSolinium testNuke;

   public GUINukeSolinium(InventoryPlayer invPlayer, TileEntityNukeSolinium tedf) {
      super(new ContainerNukeSolinium(invPlayer, tedf));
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
      if (this.testNuke.slots[0] != null && this.testNuke.slots[0].getItem() == ModItems.solinium_igniter) {
         this.drawTexturedModalRect(this.guiLeft + 24, this.guiTop + 84, 0, 222, 22, 14);
      }

      if (this.testNuke.slots[1] != null && this.testNuke.slots[1].getItem() == ModItems.solinium_propellant) {
         this.drawTexturedModalRect(this.guiLeft + 46, this.guiTop + 84, 22, 222, 18, 14);
      }

      if (this.testNuke.slots[2] != null && this.testNuke.slots[2].getItem() == ModItems.solinium_propellant) {
         this.drawTexturedModalRect(this.guiLeft + 76, this.guiTop + 84, 52, 222, 18, 14);
      }

      if (this.testNuke.slots[3] != null && this.testNuke.slots[3].getItem() == ModItems.solinium_igniter) {
         this.drawTexturedModalRect(this.guiLeft + 94, this.guiTop + 84, 70, 222, 22, 14);
      }

      if (this.testNuke.slots[4] != null && this.testNuke.slots[4].getItem() == ModItems.solinium_core) {
         this.drawTexturedModalRect(this.guiLeft + 64, this.guiTop + 84, 40, 222, 12, 28);
      }

      if (this.testNuke.slots[5] != null && this.testNuke.slots[5].getItem() == ModItems.solinium_igniter) {
         this.drawTexturedModalRect(this.guiLeft + 24, this.guiTop + 98, 0, 236, 22, 14);
      }

      if (this.testNuke.slots[6] != null && this.testNuke.slots[6].getItem() == ModItems.solinium_propellant) {
         this.drawTexturedModalRect(this.guiLeft + 46, this.guiTop + 98, 22, 236, 18, 14);
      }

      if (this.testNuke.slots[7] != null && this.testNuke.slots[7].getItem() == ModItems.solinium_propellant) {
         this.drawTexturedModalRect(this.guiLeft + 76, this.guiTop + 98, 52, 236, 18, 14);
      }

      if (this.testNuke.slots[8] != null && this.testNuke.slots[8].getItem() == ModItems.solinium_igniter) {
         this.drawTexturedModalRect(this.guiLeft + 94, this.guiTop + 98, 70, 236, 22, 14);
      }

      if (this.testNuke.isReady()) {
         this.drawTexturedModalRect(this.guiLeft + 134, this.guiTop + 90, 176, 0, 16, 16);
      }
   }
}

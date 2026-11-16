package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerBombMulti;
import com.hbm.tileentity.bomb.TileEntityBombMulti;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class GUIBombMulti extends GuiContainer {
   private static ResourceLocation texture = new ResourceLocation("hbm:textures/gui/weapon/bombGeneric.png");
   private TileEntityBombMulti testNuke;

   public GUIBombMulti(InventoryPlayer invPlayer, TileEntityBombMulti tedf) {
      super(new ContainerBombMulti(invPlayer, tedf));
      this.testNuke = tedf;
      this.xSize = 176;
      this.ySize = 166;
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
      if (this.testNuke.return2type() == this.testNuke.return5type()) {
         switch (this.testNuke.return2type()) {
            case 1:
               this.drawTexturedModalRect(this.guiLeft + 124, this.guiTop + 34, 176, 0, 18, 18);
               break;
            case 2:
               this.drawTexturedModalRect(this.guiLeft + 124, this.guiTop + 34, 176, 18, 18, 18);
               break;
            case 3:
               this.drawTexturedModalRect(this.guiLeft + 124, this.guiTop + 34, 176, 36, 18, 18);
               break;
            case 4:
               this.drawTexturedModalRect(this.guiLeft + 124, this.guiTop + 34, 176, 54, 18, 18);
               break;
            case 5:
               this.drawTexturedModalRect(this.guiLeft + 124, this.guiTop + 34, 176, 72, 18, 18);
               break;
            case 6:
               this.drawTexturedModalRect(this.guiLeft + 124, this.guiTop + 34, 176, 90, 18, 18);
         }
      }

      if (this.testNuke.return2type() != this.testNuke.return5type()) {
         this.drawTexturedModalRect(this.guiLeft + 124, this.guiTop + 34, 176, 126, 18, 18);
      }
   }
}

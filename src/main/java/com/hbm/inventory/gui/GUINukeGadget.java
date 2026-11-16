package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerNukeGadget;
import com.hbm.tileentity.bomb.TileEntityNukeGadget;
import com.hbm.util.i18n.I18nUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class GUINukeGadget extends GuiInfoContainer {
   private static ResourceLocation texture = new ResourceLocation("hbm:textures/gui/weapon/gadgetSchematic.png");
   private TileEntityNukeGadget testNuke;

   public GUINukeGadget(InventoryPlayer invPlayer, TileEntityNukeGadget tedf) {
      super(new ContainerNukeGadget(invPlayer, tedf));
      this.testNuke = tedf;
      this.xSize = 176;
      this.ySize = 166;
   }

   public void drawScreen(int mouseX, int mouseY, float f) {
      super.drawScreen(mouseX, mouseY, f);
      String[] descText = I18nUtil.resolveKeyArray("desc.gui.nukeGadget.desc");
      this.drawCustomInfoStat(mouseX, mouseY, this.guiLeft - 16, this.guiTop + 16, 16, 16, this.guiLeft - 8, this.guiTop + 16 + 16, descText);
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
      if (this.testNuke.exp1()) {
         this.drawTexturedModalRect(this.guiLeft + 82, this.guiTop + 19, 176, 0, 24, 24);
      }

      if (this.testNuke.exp2()) {
         this.drawTexturedModalRect(this.guiLeft + 106, this.guiTop + 19, 200, 0, 24, 24);
      }

      if (this.testNuke.exp3()) {
         this.drawTexturedModalRect(this.guiLeft + 82, this.guiTop + 43, 176, 24, 24, 24);
      }

      if (this.testNuke.exp4()) {
         this.drawTexturedModalRect(this.guiLeft + 106, this.guiTop + 43, 200, 24, 24, 24);
      }

      if (this.testNuke.isReady()) {
         this.drawTexturedModalRect(this.guiLeft + 134, this.guiTop + 35, 176, 48, 16, 16);
      }

      this.drawInfoPanel(this.guiLeft - 16, this.guiTop + 16, 16, 16, 2);
   }
}

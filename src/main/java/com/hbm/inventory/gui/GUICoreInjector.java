package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerCoreInjector;
import com.hbm.tileentity.machine.TileEntityCoreInjector;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class GUICoreInjector extends GuiInfoContainer {
   private static ResourceLocation texture = new ResourceLocation("hbm:textures/gui/dfc/gui_injector.png");
   private TileEntityCoreInjector injector;

   public GUICoreInjector(InventoryPlayer invPlayer, TileEntityCoreInjector tedf) {
      super(new ContainerCoreInjector(invPlayer, tedf));
      this.injector = tedf;
      this.xSize = 176;
      this.ySize = 166;
   }

   public void drawScreen(int mouseX, int mouseY, float f) {
      super.drawScreen(mouseX, mouseY, f);
      this.injector.tanks[0].renderTankInfo(this, mouseX, mouseY, this.guiLeft + 44, this.guiTop + 17, 16, 52);
      this.injector.tanks[1].renderTankInfo(this, mouseX, mouseY, this.guiLeft + 116, this.guiTop + 17, 16, 52);
   }

   protected void drawGuiContainerForegroundLayer(int i, int j) {
      String name = this.injector.hasCustomInventoryName() ? this.injector.getInventoryName() : I18n.format(this.injector.getInventoryName(), new Object[0]);
      this.fontRendererObj.drawString(name, this.xSize / 2 - this.fontRendererObj.getStringWidth(name) / 2, 6, 4210752);
      this.fontRendererObj.drawString(I18n.format("container.inventory", new Object[0]), 8, this.ySize - 96 + 2, 4210752);
   }

   protected void drawGuiContainerBackgroundLayer(float p_146976_1_, int p_146976_2_, int p_146976_3_) {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
      this.drawTexturedModalRect(this.guiLeft, this.guiTop, 0, 0, this.xSize, this.ySize);
      this.injector.tanks[0].renderTank(this.guiLeft + 44, this.guiTop + 69, this.zLevel, 16, 52);
      this.injector.tanks[1].renderTank(this.guiLeft + 116, this.guiTop + 69, this.zLevel, 16, 52);
   }
}

package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerMachineReactorBreeding;
import com.hbm.tileentity.machine.TileEntityMachineReactorBreeding;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class GUIMachineReactorBreeding extends GuiInfoContainer {
   public static ResourceLocation texture = new ResourceLocation("hbm:textures/gui/processing/gui_breeder.png");
   private TileEntityMachineReactorBreeding breeder;

   public GUIMachineReactorBreeding(InventoryPlayer invPlayer, TileEntityMachineReactorBreeding tedf) {
      super(new ContainerMachineReactorBreeding(invPlayer, tedf));
      this.breeder = tedf;
      this.xSize = 176;
      this.ySize = 166;
   }

   public void drawScreen(int mouseX, int mouseY, float f) {
      super.drawScreen(mouseX, mouseY, f);
      String[] text = new String[]{"The reactor has to recieve", "neutron flux from adjacent", "research reactors to breed."};
      this.drawCustomInfoStat(mouseX, mouseY, this.guiLeft - 16, this.guiTop + 16, 16, 16, this.guiLeft - 8, this.guiTop + 16 + 16, text);
   }

   protected void drawGuiContainerForegroundLayer(int i, int j) {
      String name = this.breeder.hasCustomInventoryName() ? this.breeder.getInventoryName() : I18n.format(this.breeder.getInventoryName(), new Object[0]);
      this.fontRendererObj.drawString(name, this.xSize / 2 - this.fontRendererObj.getStringWidth(name) / 2, 6, 4210752);
      this.fontRendererObj.drawString(I18n.format("container.inventory", new Object[0]), 8, this.ySize - 96 + 2, 4210752);
      this.fontRendererObj.drawString(this.breeder.flux + "", 88 - this.fontRendererObj.getStringWidth(this.breeder.flux + "") / 2, 21, 589568);
   }

   protected void drawGuiContainerBackgroundLayer(float p_146976_1_, int p_146976_2_, int p_146976_3_) {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
      this.drawTexturedModalRect(this.guiLeft, this.guiTop, 0, 0, this.xSize, this.ySize);
      int i = this.breeder.getProgressScaled(70);
      this.drawTexturedModalRect(this.guiLeft + 53, this.guiTop + 32, 176, 0, i, 20);
      this.drawInfoPanel(this.guiLeft - 16, this.guiTop + 16, 16, 16, 3);
   }
}

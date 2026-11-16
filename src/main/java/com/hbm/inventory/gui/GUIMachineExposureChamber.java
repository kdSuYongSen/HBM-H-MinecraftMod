package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerMachineExposureChamber;
import com.hbm.tileentity.machine.TileEntityMachineExposureChamber;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class GUIMachineExposureChamber extends GuiInfoContainer {
   public static ResourceLocation texture = new ResourceLocation("hbm:textures/gui/processing/gui_exposure_chamber.png");
   private TileEntityMachineExposureChamber chamber;

   public GUIMachineExposureChamber(InventoryPlayer invPlayer, TileEntityMachineExposureChamber chamber) {
      super(new ContainerMachineExposureChamber(invPlayer, chamber));
      this.chamber = chamber;
      this.xSize = 176;
      this.ySize = 186;
   }

   public void drawScreen(int mouseX, int mouseY, float f) {
      super.drawScreen(mouseX, mouseY, f);
      this.drawElectricityInfo(this, mouseX, mouseY, this.guiLeft + 152, this.guiTop + 18, 16, 34, this.chamber.power, 1000000L);
      this.drawCustomInfoStat(mouseX, mouseY, this.guiLeft + 26, this.guiTop + 36, 9, 16, mouseX, mouseY, new String[]{this.chamber.savedParticles + " / " + 8});
   }

   protected void drawGuiContainerForegroundLayer(int i, int j) {
      String name = this.chamber.hasCustomInventoryName() ? this.chamber.getInventoryName() : I18n.format(this.chamber.getInventoryName(), new Object[0]);
      this.fontRendererObj.drawString(name, 70 - this.fontRendererObj.getStringWidth(name) / 2, 6, 4210752);
      this.fontRendererObj.drawString(I18n.format("container.inventory", new Object[0]), 8, this.ySize - 96 + 2, 4210752);
   }

   protected void drawGuiContainerBackgroundLayer(float p_146976_1_, int p_146976_2_, int p_146976_3_) {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
      this.drawTexturedModalRect(this.guiLeft, this.guiTop, 0, 0, this.xSize, this.ySize);
      int p = this.chamber.progress * 42 / (this.chamber.processTime + 1);
      this.drawTexturedModalRect(this.guiLeft + 36, this.guiTop + 39, 192, 0, p, 10);
      int c = this.chamber.savedParticles * 16 / 8;
      this.drawTexturedModalRect(this.guiLeft + 26, this.guiTop + 52 - c, 192, 26 - c, 9, c);
      int e = (int)(this.chamber.power * 34L / 1000000L);
      this.drawTexturedModalRect(this.guiLeft + 152, this.guiTop + 52 - e, 176, 34 - e, 16, e);
      if (this.chamber.consumption <= this.chamber.power) {
         this.drawTexturedModalRect(this.guiLeft + 156, this.guiTop + 4, 176, 34, 9, 12);
      }
   }
}

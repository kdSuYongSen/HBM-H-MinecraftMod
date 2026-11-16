package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerMachineVacuumDistill;
import com.hbm.tileentity.machine.oil.TileEntityMachineVacuumDistill;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class GUIMachineVacuumDistill extends GuiInfoContainer {
   private static ResourceLocation texture = new ResourceLocation("hbm:textures/gui/processing/gui_vacuum_distill.png");
   private TileEntityMachineVacuumDistill refinery;

   public GUIMachineVacuumDistill(InventoryPlayer invPlayer, TileEntityMachineVacuumDistill tedf) {
      super(new ContainerMachineVacuumDistill(invPlayer, tedf));
      this.refinery = tedf;
      this.xSize = 176;
      this.ySize = 238;
   }

   public void drawScreen(int mouseX, int mouseY, float f) {
      super.drawScreen(mouseX, mouseY, f);
      this.refinery.tanks[0].renderTankInfo(this, mouseX, mouseY, this.guiLeft + 44, this.guiTop + 70 - 52, 16, 52);
      this.refinery.tanks[1].renderTankInfo(this, mouseX, mouseY, this.guiLeft + 80, this.guiTop + 70 - 52, 16, 52);
      this.refinery.tanks[2].renderTankInfo(this, mouseX, mouseY, this.guiLeft + 98, this.guiTop + 70 - 52, 16, 52);
      this.refinery.tanks[3].renderTankInfo(this, mouseX, mouseY, this.guiLeft + 116, this.guiTop + 70 - 52, 16, 52);
      this.refinery.tanks[4].renderTankInfo(this, mouseX, mouseY, this.guiLeft + 134, this.guiTop + 70 - 52, 16, 52);
      this.drawElectricityInfo(this, mouseX, mouseY, this.guiLeft + 26, this.guiTop + 70 - 52, 16, 52, this.refinery.power, 1000000L);
   }

   protected void drawGuiContainerForegroundLayer(int i, int j) {
      String name = this.refinery.hasCustomInventoryName() ? this.refinery.getInventoryName() : I18n.format(this.refinery.getInventoryName(), new Object[0]);
      this.fontRendererObj.drawString(name, this.xSize / 2 - this.fontRendererObj.getStringWidth(name) / 2, 5, 16777215);
      this.fontRendererObj.drawString(I18n.format("container.inventory", new Object[0]), 8, this.ySize - 96 + 2, 4210752);
   }

   protected void drawGuiContainerBackgroundLayer(float p_146976_1_, int p_146976_2_, int p_146976_3_) {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
      this.drawTexturedModalRect(this.guiLeft, this.guiTop, 0, 0, this.xSize, this.ySize);
      int j = (int)(this.refinery.power * 54L / 1000000L);
      this.drawTexturedModalRect(this.guiLeft + 26, this.guiTop + 70 - j, 176, 52 - j, 16, j);
      this.refinery.tanks[0].renderTank(this.guiLeft + 44, this.guiTop + 70, this.zLevel, 16, 52);
      this.refinery.tanks[1].renderTank(this.guiLeft + 80, this.guiTop + 70, this.zLevel, 16, 52);
      this.refinery.tanks[2].renderTank(this.guiLeft + 98, this.guiTop + 70, this.zLevel, 16, 52);
      this.refinery.tanks[3].renderTank(this.guiLeft + 116, this.guiTop + 70, this.zLevel, 16, 52);
      this.refinery.tanks[4].renderTank(this.guiLeft + 134, this.guiTop + 70, this.zLevel, 16, 52);
   }
}

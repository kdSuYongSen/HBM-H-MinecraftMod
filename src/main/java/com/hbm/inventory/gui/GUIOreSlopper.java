package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerOreSlopper;
import com.hbm.tileentity.machine.TileEntityMachineOreSlopper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class GUIOreSlopper extends GuiInfoContainer {
   private static ResourceLocation texture = new ResourceLocation("hbm:textures/gui/processing/gui_ore_slopper.png");
   private TileEntityMachineOreSlopper slopper;

   public GUIOreSlopper(InventoryPlayer player, TileEntityMachineOreSlopper slopper) {
      super(new ContainerOreSlopper(player, slopper));
      this.slopper = slopper;
      this.xSize = 176;
      this.ySize = 204;
   }

   public void drawScreen(int mouseX, int mouseY, float f) {
      super.drawScreen(mouseX, mouseY, f);
      this.slopper.tanks[0].renderTankInfo(this, mouseX, mouseY, this.guiLeft + 26, this.guiTop + 18, 16, 52);
      this.slopper.tanks[1].renderTankInfo(this, mouseX, mouseY, this.guiLeft + 116, this.guiTop + 18, 16, 52);
      this.drawElectricityInfo(this, mouseX, mouseY, this.guiLeft + 8, this.guiTop + 18, 16, 52, this.slopper.power, 100000L);
   }

   protected void drawGuiContainerForegroundLayer(int i, int j) {
      String name = this.slopper.hasCustomInventoryName() ? this.slopper.getInventoryName() : I18n.format(this.slopper.getInventoryName(), new Object[0]);
      this.fontRendererObj.drawString(name, this.xSize / 2 - this.fontRendererObj.getStringWidth(name) / 2 - 9, 6, 4210752);
      this.fontRendererObj.drawString(I18n.format("container.inventory", new Object[0]), 8, this.ySize - 96 + 2, 4210752);
   }

   protected void drawGuiContainerBackgroundLayer(float interp, int x, int y) {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
      this.drawTexturedModalRect(this.guiLeft, this.guiTop, 0, 0, this.xSize, this.ySize);
      int i = (int)(this.slopper.progress * 35.0F);
      this.drawTexturedModalRect(this.guiLeft + 62, this.guiTop + 52 - i, 176, 34 - i, 34, i);
      int j = (int)(this.slopper.power * 52L / 100000L);
      this.drawTexturedModalRect(this.guiLeft + 8, this.guiTop + 70 - j, 176, 86 - j, 16, j);
      if (this.slopper.power >= this.slopper.consumption) {
         this.drawTexturedModalRect(this.guiLeft + 12, this.guiTop + 4, 202, 34, 9, 12);
      }

      this.slopper.tanks[0].renderTank(this.guiLeft + 26, this.guiTop + 70, this.zLevel, 16, 52);
      this.slopper.tanks[1].renderTank(this.guiLeft + 116, this.guiTop + 70, this.zLevel, 16, 52);
   }
}

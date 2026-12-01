// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/inventory/gui/GUIMilkReformer.java（1:1，仅重写包名）
package com.hbm.hashup.space.inventory.gui;

import com.hbm.hashup.space.inventory.container.ContainerMachineMilkReformer;
import com.hbm.hashup.space.tileentity.machine.TileEntityMachineMilkReformer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;
import com.hbm.inventory.gui.GuiInfoContainer;

public class GUIMilkReformer extends GuiInfoContainer {
   private static ResourceLocation texture = new ResourceLocation("hbmhashup:textures/gui/processing/gui_milk_reformer.png");
   private TileEntityMachineMilkReformer refinery;

   public GUIMilkReformer(InventoryPlayer invPlayer, TileEntityMachineMilkReformer tedf) {
      super(new ContainerMachineMilkReformer(invPlayer, tedf));
      this.refinery = tedf;
      this.xSize = 176;
      this.ySize = 238;
   }

   public void drawScreen(int mouseX, int mouseY, float f) {
      super.drawScreen(mouseX, mouseY, f);
      this.refinery.tanks[0].renderTankInfo(this, mouseX, mouseY, this.guiLeft + 45, this.guiTop + 90 - 52, 16, 29);
      this.refinery.tanks[1].renderTankInfo(this, mouseX, mouseY, this.guiLeft + 90, this.guiTop + 70 - 15, 21, 10);
      this.refinery.tanks[2].renderTankInfo(this, mouseX, mouseY, this.guiLeft + 117, this.guiTop + 70 - 15, 21, 10);
      this.refinery.tanks[3].renderTankInfo(this, mouseX, mouseY, this.guiLeft + 143, this.guiTop + 70 - 15, 21, 10);
      this.drawElectricityInfo(this, mouseX, mouseY, this.guiLeft + 98, this.guiTop + 60 - 52, 70, 20, this.refinery.power, 100000000L);
   }

   protected void drawGuiContainerForegroundLayer(int i, int j) {
      this.fontRendererObj.drawString(I18n.format("container.inventory", new Object[0]), 8, this.ySize - 96 + 2, 4210752);
   }

   protected void drawGuiContainerBackgroundLayer(float p_146976_1_, int p_146976_2_, int p_146976_3_) {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
      this.drawTexturedModalRect(this.guiLeft, this.guiTop, 0, 0, this.xSize, this.ySize);
      int j = (int)(this.refinery.power * 63L / 100000000L);
      this.drawTexturedModalRect(this.guiLeft + 98, this.guiTop + 13, 176, 6, j, 6);
      this.refinery.tanks[0].renderTank(this.guiLeft + 50, this.guiTop + 62, this.zLevel, 5, 30);
      this.refinery.tanks[1].renderTank(this.guiLeft + 101, this.guiTop + 63, this.zLevel, 3, 10);
      this.refinery.tanks[2].renderTank(this.guiLeft + 128, this.guiTop + 63, this.zLevel, 3, 10);
      this.refinery.tanks[3].renderTank(this.guiLeft + 155, this.guiTop + 63, this.zLevel, 3, 10);
   }
}

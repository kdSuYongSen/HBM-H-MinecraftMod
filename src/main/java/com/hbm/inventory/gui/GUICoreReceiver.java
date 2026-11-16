package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerCoreReceiver;
import com.hbm.tileentity.machine.TileEntityCoreReceiver;
import com.hbm.util.BobMathUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class GUICoreReceiver extends GuiInfoContainer {
   private static ResourceLocation texture = new ResourceLocation("hbm:textures/gui/dfc/gui_receiver.png");
   private TileEntityCoreReceiver receiver;

   public GUICoreReceiver(InventoryPlayer invPlayer, TileEntityCoreReceiver tedf) {
      super(new ContainerCoreReceiver(invPlayer, tedf));
      this.receiver = tedf;
      this.xSize = 176;
      this.ySize = 166;
   }

   public void drawScreen(int mouseX, int mouseY, float f) {
      super.drawScreen(mouseX, mouseY, f);
      this.receiver.tank.renderTankInfo(this, mouseX, mouseY, this.guiLeft + 8, this.guiTop + 17, 16, 52);
   }

   protected void drawGuiContainerForegroundLayer(int i, int j) {
      String name = this.receiver.hasCustomInventoryName() ? this.receiver.getInventoryName() : I18n.format(this.receiver.getInventoryName(), new Object[0]);
      this.fontRendererObj.drawString(name, this.xSize / 2 - this.fontRendererObj.getStringWidth(name) / 2, 6, 4210752);
      this.fontRendererObj.drawString("Input:", 40, 25, 16744319);
      this.fontRendererObj.drawString(BobMathUtil.getShortNumber(this.receiver.joules) + "Spk", 50, 35, 16744319);
      this.fontRendererObj.drawString("Output:", 40, 45, 16744319);
      this.fontRendererObj.drawString(BobMathUtil.getShortNumber(this.receiver.joules * 5000L) + "HE", 50, 55, 16744319);
      this.fontRendererObj.drawString(I18n.format("container.inventory", new Object[0]), 8, this.ySize - 96 + 2, 4210752);
   }

   protected void drawGuiContainerBackgroundLayer(float p_146976_1_, int p_146976_2_, int p_146976_3_) {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
      this.drawTexturedModalRect(this.guiLeft, this.guiTop, 0, 0, this.xSize, this.ySize);
      this.receiver.tank.renderTank(this.guiLeft + 8, this.guiTop + 69, this.zLevel, 16, 52);
   }
}

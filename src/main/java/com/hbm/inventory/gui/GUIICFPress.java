package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerICFPress;
import com.hbm.tileentity.machine.TileEntityICFPress;
import java.util.Arrays;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class GUIICFPress extends GuiInfoContainer {
   private static ResourceLocation texture = new ResourceLocation("hbm:textures/gui/processing/gui_icf_press.png");
   private TileEntityICFPress press;

   public GUIICFPress(InventoryPlayer invPlayer, TileEntityICFPress tedf) {
      super(new ContainerICFPress(invPlayer, tedf));
      this.press = tedf;
      this.xSize = 176;
      this.ySize = 179;
   }

   public void drawScreen(int mouseX, int mouseY, float f) {
      super.drawScreen(mouseX, mouseY, f);
      this.press.tanks[0].renderTankInfo(this, mouseX, mouseY, this.guiLeft + 44, this.guiTop + 18, 16, 52);
      this.press.tanks[1].renderTankInfo(this, mouseX, mouseY, this.guiLeft + 152, this.guiTop + 18, 16, 52);
      if (this.isMouseOverSlot(this.inventorySlots.getSlot(4), mouseX, mouseY) && !this.inventorySlots.getSlot(4).getHasStack()) {
         this.func_146283_a(Arrays.asList(EnumChatFormatting.YELLOW + "Item input: Top/Bottom"), mouseX, mouseY);
      }

      if (this.isMouseOverSlot(this.inventorySlots.getSlot(5), mouseX, mouseY) && !this.inventorySlots.getSlot(5).getHasStack()) {
         this.func_146283_a(Arrays.asList(EnumChatFormatting.YELLOW + "Item input: Sides"), mouseX, mouseY);
      }
   }

   protected void drawGuiContainerForegroundLayer(int i, int j) {
      String name = this.press.hasCustomInventoryName() ? this.press.getInventoryName() : I18n.format(this.press.getInventoryName(), new Object[0]);
      this.fontRendererObj.drawString(name, this.xSize / 2 - this.fontRendererObj.getStringWidth(name) / 2, 6, 4210752);
      this.fontRendererObj.drawString(I18n.format("container.inventory", new Object[0]), 8, this.ySize - 96 + 2, 4210752);
   }

   protected void drawGuiContainerBackgroundLayer(float p_146976_1_, int p_146976_2_, int p_146976_3_) {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
      this.drawTexturedModalRect(this.guiLeft, this.guiTop, 0, 0, this.xSize, this.ySize);
      int m = this.press.muon * 52 / 16;
      this.drawTexturedModalRect(this.guiLeft + 28, this.guiTop + 70 - m, 176, 52 - m, 4, m);
      this.press.tanks[0].renderTank(this.guiLeft + 44, this.guiTop + 70, this.zLevel, 16, 52);
      this.press.tanks[1].renderTank(this.guiLeft + 152, this.guiTop + 70, this.zLevel, 16, 52);
   }
}

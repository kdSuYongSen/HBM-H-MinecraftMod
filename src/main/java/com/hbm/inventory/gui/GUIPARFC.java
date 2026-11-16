package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerPARFC;
import com.hbm.tileentity.machine.albion.TileEntityPARFC;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class GUIPARFC extends GuiInfoContainer {
   private static ResourceLocation texture = new ResourceLocation("hbm:textures/gui/particleaccelerator/gui_rfc.png");
   private TileEntityPARFC quadrupole;

   public GUIPARFC(InventoryPlayer player, TileEntityPARFC slopper) {
      super(new ContainerPARFC(player, slopper));
      this.quadrupole = slopper;
      this.xSize = 176;
      this.ySize = 204;
   }

   public void drawScreen(int mouseX, int mouseY, float f) {
      super.drawScreen(mouseX, mouseY, f);
      this.quadrupole.coolantTanks[0].renderTankInfo(this, mouseX, mouseY, this.guiLeft + 89, this.guiTop + 36, 16, 52);
      this.quadrupole.coolantTanks[1].renderTankInfo(this, mouseX, mouseY, this.guiLeft + 107, this.guiTop + 36, 16, 52);
      this.drawElectricityInfo(this, mouseX, mouseY, this.guiLeft + 53, this.guiTop + 18, 16, 52, this.quadrupole.power, this.quadrupole.getMaxPower());
   }

   protected void drawGuiContainerForegroundLayer(int i, int j) {
      this.fontRendererObj.drawString(I18n.format("container.inventory", new Object[0]), 8, this.ySize - 96 + 2, 4210752);
      this.fontRendererObj.drawString(EnumChatFormatting.AQUA + "/123K", 91, 22, 4210752);
      int heat = (int)Math.ceil(this.quadrupole.temperature);
      String label = (heat > 123 ? EnumChatFormatting.RED : EnumChatFormatting.AQUA) + "" + heat + "K";
      this.fontRendererObj.drawString(label, 121 - this.fontRendererObj.getStringWidth(label), 12, 4210752);
   }

   protected void drawGuiContainerBackgroundLayer(float interp, int x, int y) {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
      this.drawTexturedModalRect(this.guiLeft, this.guiTop, 0, 0, this.xSize, this.ySize);
      int j = (int)(this.quadrupole.power * 52L / this.quadrupole.getMaxPower());
      this.drawTexturedModalRect(this.guiLeft + 53, this.guiTop + 70 - j, 184, 52 - j, 16, j);
      this.quadrupole.coolantTanks[0].renderTank(this.guiLeft + 89, this.guiTop + 88, this.zLevel, 16, 52);
      this.quadrupole.coolantTanks[1].renderTank(this.guiLeft + 107, this.guiTop + 88, this.zLevel, 16, 52);
   }
}

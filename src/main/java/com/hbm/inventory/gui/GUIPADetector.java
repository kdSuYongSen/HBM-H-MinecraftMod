package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerPADetector;
import com.hbm.tileentity.machine.albion.TileEntityPADetector;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class GUIPADetector extends GuiInfoContainer {
   private static ResourceLocation texture = new ResourceLocation("hbm:textures/gui/particleaccelerator/gui_detector.png");
   private TileEntityPADetector source;

   public GUIPADetector(InventoryPlayer player, TileEntityPADetector source) {
      super(new ContainerPADetector(player, source));
      this.source = source;
      this.xSize = 176;
      this.ySize = 204;
   }

   public void drawScreen(int mouseX, int mouseY, float f) {
      super.drawScreen(mouseX, mouseY, f);
      this.source.coolantTanks[0].renderTankInfo(this, mouseX, mouseY, this.guiLeft + 134, this.guiTop + 36, 16, 52);
      this.source.coolantTanks[1].renderTankInfo(this, mouseX, mouseY, this.guiLeft + 152, this.guiTop + 36, 16, 52);
      this.drawElectricityInfo(this, mouseX, mouseY, this.guiLeft + 8, this.guiTop + 18, 16, 52, this.source.power, this.source.getMaxPower());
   }

   protected void drawGuiContainerForegroundLayer(int i, int j) {
      String name = this.source.hasCustomInventoryName() ? this.source.getInventoryName() : I18n.format(this.source.getInventoryName(), new Object[0]);
      this.fontRendererObj.drawString(name, this.xSize / 2 - this.fontRendererObj.getStringWidth(name) / 2 - 8, 5, 16777215);
      this.fontRendererObj.drawString(I18n.format("container.inventory", new Object[0]), 8, this.ySize - 96 + 2, 4210752);
      this.fontRendererObj.drawString(EnumChatFormatting.AQUA + "/123K", 136, 22, 4210752);
      int heat = (int)Math.ceil(this.source.temperature);
      String label = (heat > 123 ? EnumChatFormatting.RED : EnumChatFormatting.AQUA) + "" + heat + "K";
      this.fontRendererObj.drawString(label, 166 - this.fontRendererObj.getStringWidth(label), 12, 4210752);
   }

   protected void drawGuiContainerBackgroundLayer(float interp, int x, int y) {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
      this.drawTexturedModalRect(this.guiLeft, this.guiTop, 0, 0, this.xSize, this.ySize);
      int j = (int)(this.source.power * 52L / this.source.getMaxPower());
      this.drawTexturedModalRect(this.guiLeft + 8, this.guiTop + 70 - j, 184, 52 - j, 16, j);
      int heat = (int)Math.ceil(this.source.temperature);
      if (heat <= 123) {
         this.drawTexturedModalRect(this.guiLeft + 43, this.guiTop + 18, 176, 8, 8, 8);
      }

      if (this.source.power >= 100000L) {
         this.drawTexturedModalRect(this.guiLeft + 43, this.guiTop + 43, 176, 8, 8, 8);
      }

      this.source.coolantTanks[0].renderTank(this.guiLeft + 134, this.guiTop + 88, this.zLevel, 16, 52);
      this.source.coolantTanks[1].renderTank(this.guiLeft + 152, this.guiTop + 88, this.zLevel, 16, 52);
   }
}

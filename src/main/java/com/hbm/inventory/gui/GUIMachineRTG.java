package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerMachineRTG;
import com.hbm.items.machine.ItemRTGPellet;
import com.hbm.tileentity.machine.TileEntityMachineRTG;
import com.hbm.util.i18n.I18nUtil;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class GUIMachineRTG extends GuiInfoContainer {
   private static ResourceLocation texture = new ResourceLocation("hbm:textures/gui/gui_rtg.png");
   private TileEntityMachineRTG rtg;

   public GUIMachineRTG(InventoryPlayer invPlayer, TileEntityMachineRTG tedf) {
      super(new ContainerMachineRTG(invPlayer, tedf));
      this.rtg = tedf;
      this.xSize = 176;
      this.ySize = 188;
   }

   public void drawScreen(int mouseX, int mouseY, float f) {
      super.drawScreen(mouseX, mouseY, f);
      this.drawElectricityInfo(this, mouseX, mouseY, this.guiLeft + 146, this.guiTop + 9, 16, 51, this.rtg.power, 100000L);
      String[] heatText = I18nUtil.resolveKeyArray("desc.gui.rtg.heat", this.rtg.heat);
      this.drawCustomInfoStat(mouseX, mouseY, this.guiLeft + 124, this.guiTop + 9, 16, 51, mouseX, mouseY, heatText);
      List<ItemRTGPellet> pellets = ItemRTGPellet.pelletList;
      String[] pelletText = new String[pellets.size() + 1];
      pelletText[0] = I18nUtil.resolveKey("desc.gui.rtg.pellets");

      for (int i = 0; i < pellets.size(); i++) {
         ItemRTGPellet pellet = pellets.get(i);
         pelletText[i + 1] = I18nUtil.resolveKey("desc.gui.rtg.pelletPower", I18nUtil.resolveKey(pellet.getUnlocalizedName() + ".name"), pellet.getHeat() * 5);
      }

      this.drawCustomInfoStat(mouseX, mouseY, this.guiLeft - 12, this.guiTop + 25, 16, 16, this.guiLeft - 8, this.guiTop + 36 + 16, pelletText);
   }

   protected void drawGuiContainerForegroundLayer(int i, int j) {
      String name = this.rtg.hasCustomInventoryName() ? this.rtg.getInventoryName() : I18n.format(this.rtg.getInventoryName(), new Object[0]);
      this.fontRendererObj.drawString(name, 60 - this.fontRendererObj.getStringWidth(name) / 2, 7, 10925486);
      this.fontRendererObj.drawString(I18n.format("container.inventory", new Object[0]), 8, this.ySize - 96 + 2, 4210752);
   }

   protected void drawGuiContainerBackgroundLayer(float p_146976_1_, int p_146976_2_, int p_146976_3_) {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
      this.drawTexturedModalRect(this.guiLeft, this.guiTop, 0, 0, this.xSize, this.ySize);
      if (this.rtg.hasHeat()) {
         int i = this.rtg.getHeatScaled(51);
         this.drawTexturedModalRect(this.guiLeft + 124, this.guiTop + 61 - i, 176, 10 + (51 - i), 16, i);
      }

      if (this.rtg.hasPower()) {
         int i = (int)this.rtg.getPowerScaled(51L);
         this.drawTexturedModalRect(this.guiLeft + 146, this.guiTop + 61 - i, 192, 10 + (51 - i), 16, i);
      }

      this.drawInfoPanel(this.guiLeft - 12, this.guiTop + 25, 16, 16, 2);
   }
}

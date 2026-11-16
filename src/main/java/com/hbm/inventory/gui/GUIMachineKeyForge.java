package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerMachineKeyForge;
import com.hbm.tileentity.machine.TileEntityMachineKeyForge;
import com.hbm.util.i18n.I18nUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class GUIMachineKeyForge extends GuiInfoContainer {
   private static ResourceLocation texture = new ResourceLocation("hbm:textures/gui/machine/gui_keyforge.png");
   private TileEntityMachineKeyForge siren;

   public GUIMachineKeyForge(InventoryPlayer invPlayer, TileEntityMachineKeyForge tedf) {
      super(new ContainerMachineKeyForge(invPlayer, tedf));
      this.siren = tedf;
      this.xSize = 176;
      this.ySize = 186;
   }

   public void drawScreen(int mouseX, int mouseY, float f) {
      super.drawScreen(mouseX, mouseY, f);
      String[] keyText = I18nUtil.resolveKeyArray("desc.gui.keyforge.key");
      this.drawCustomInfoStat(mouseX, mouseY, this.guiLeft + 12, this.guiTop + 28, 16, 16, this.guiLeft + 20, this.guiTop + 28 + 16, keyText);
      String[] randomText = I18nUtil.resolveKeyArray("desc.gui.keyforge.random");
      this.drawCustomInfoStat(mouseX, mouseY, this.guiLeft + 12, this.guiTop + 28 + 16, 16, 16, this.guiLeft + 20, this.guiTop + 28 + 32, randomText);
   }

   protected void drawGuiContainerForegroundLayer(int i, int j) {
      String name = this.siren.hasCustomInventoryName() ? this.siren.getInventoryName() : I18n.format(this.siren.getInventoryName(), new Object[0]);
      this.fontRendererObj.drawString(name, this.xSize / 2 - this.fontRendererObj.getStringWidth(name) / 2, 6, 16777215);
      this.fontRendererObj.drawString(I18n.format("container.inventory", new Object[0]), 8, this.ySize - 96 + 2, 4210752);
   }

   protected void drawGuiContainerBackgroundLayer(float p_146976_1_, int p_146976_2_, int p_146976_3_) {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
      this.drawTexturedModalRect(this.guiLeft, this.guiTop, 0, 0, this.xSize, this.ySize);
      this.drawInfoPanel(this.guiLeft + 12, this.guiTop + 28, 16, 16, 2);
      this.drawInfoPanel(this.guiLeft + 12, this.guiTop + 28 + 16, 16, 16, 3);
   }
}

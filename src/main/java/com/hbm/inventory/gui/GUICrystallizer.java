package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerCrystallizer;
import com.hbm.tileentity.machine.TileEntityMachineCrystallizer;
import com.hbm.util.i18n.I18nUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class GUICrystallizer extends GuiInfoContainer {
   public static ResourceLocation texture = new ResourceLocation("hbm:textures/gui/processing/gui_crystallizer_alt.png");
   private TileEntityMachineCrystallizer acidomatic;

   public GUICrystallizer(InventoryPlayer invPlayer, TileEntityMachineCrystallizer acidomatic) {
      super(new ContainerCrystallizer(invPlayer, acidomatic));
      this.acidomatic = acidomatic;
      this.xSize = 176;
      this.ySize = 204;
   }

   public void drawScreen(int mouseX, int mouseY, float f) {
      super.drawScreen(mouseX, mouseY, f);
      this.drawElectricityInfo(this, mouseX, mouseY, this.guiLeft + 152, this.guiTop + 18, 16, 52, this.acidomatic.power, 1000000L);
      this.acidomatic.tank.renderTankInfo(this, mouseX, mouseY, this.guiLeft + 35, this.guiTop + 18, 16, 52);
      String[] upgradeText = new String[]{
         I18nUtil.resolveKey("desc.gui.upgrade"),
         I18nUtil.resolveKey("desc.gui.upgrade.speed"),
         I18nUtil.resolveKey("desc.gui.upgrade.effectiveness"),
         I18nUtil.resolveKey("desc.gui.upgrade.overdrive")
      };
      this.drawCustomInfoStat(mouseX, mouseY, this.guiLeft + 117, this.guiTop + 22, 8, 8, this.guiLeft + 200, this.guiTop + 45, upgradeText);
   }

   protected void drawGuiContainerForegroundLayer(int i, int j) {
      String name = this.acidomatic.hasCustomInventoryName()
         ? this.acidomatic.getInventoryName()
         : I18n.format(this.acidomatic.getInventoryName(), new Object[0]);
      this.fontRendererObj.drawString(name, 70 - this.fontRendererObj.getStringWidth(name) / 2, 6, 4210752);
      this.fontRendererObj.drawString(I18n.format("container.inventory", new Object[0]), 8, this.ySize - 96 + 2, 4210752);
   }

   protected void drawGuiContainerBackgroundLayer(float p_146976_1_, int p_146976_2_, int p_146976_3_) {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
      this.drawTexturedModalRect(this.guiLeft, this.guiTop, 0, 0, this.xSize, this.ySize);
      int i = (int)this.acidomatic.getPowerScaled(52);
      this.drawTexturedModalRect(this.guiLeft + 152, this.guiTop + 70 - i, 176, 64 - i, 16, i);
      int j = this.acidomatic.getProgressScaled(28);
      this.drawTexturedModalRect(this.guiLeft + 80, this.guiTop + 47, 176, 0, j, 12);
      this.drawInfoPanel(this.guiLeft + 117, this.guiTop + 22, 8, 8, 8);
      this.acidomatic.tank.renderTank(this.guiLeft + 35, this.guiTop + 70, this.zLevel, 16, 52);
   }
}

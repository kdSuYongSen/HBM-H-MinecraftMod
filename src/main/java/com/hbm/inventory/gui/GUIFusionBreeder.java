package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerFusionBreeder;
import com.hbm.inventory.gui.element.GUIElements;
import com.hbm.tileentity.machine.fusion.TileEntityFusionBreeder;
import com.hbm.util.BobMathUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.ResourceLocation;

public class GUIFusionBreeder extends GuiInfoContainer {
   private static ResourceLocation texture = new ResourceLocation("hbm:textures/gui/reactors/gui_fusion_breeder.png");
   public TileEntityFusionBreeder breeder;

   public GUIFusionBreeder(InventoryPlayer invPlayer, TileEntityFusionBreeder breeder) {
      super(new ContainerFusionBreeder(invPlayer, breeder));
      this.breeder = breeder;
      this.xSize = 176;
      this.ySize = 200;
   }

   public void drawScreen(int mouseX, int mouseY, float interp) {
      super.drawScreen(mouseX, mouseY, interp);
      this.drawCustomInfoStat(
         mouseX,
         mouseY,
         this.guiLeft + 79,
         this.guiTop + 23,
         18,
         18,
         mouseX,
         mouseY,
         new String[]{EnumChatFormatting.GREEN + "-> " + EnumChatFormatting.RESET + (int)Math.ceil(this.breeder.neutronEnergy) + " flux/t"}
      );
      this.drawCustomInfoStat(
         mouseX,
         mouseY,
         this.guiLeft + 67,
         this.guiTop + 46,
         42,
         14,
         mouseX,
         mouseY,
         new String[]{BobMathUtil.format((int)Math.ceil(this.breeder.progress)) + " / " + BobMathUtil.format((int)Math.ceil(10000.0)) + " flux"}
      );
      this.breeder.tanks[0].renderTankInfo(this, mouseX, mouseY, this.guiLeft + 26, this.guiTop + 18, 16, 52);
      this.breeder.tanks[1].renderTankInfo(this, mouseX, mouseY, this.guiLeft + 134, this.guiTop + 18, 16, 52);
   }

   protected void drawGuiContainerForegroundLayer(int i, int j) {
      String name = this.breeder.hasCustomInventoryName() ? this.breeder.getInventoryName() : I18n.format(this.breeder.getInventoryName(), new Object[0]);
      this.fontRendererObj.drawString(name, this.xSize / 2 - this.fontRendererObj.getStringWidth(name) / 2, 6, 4210752);
      this.fontRendererObj.drawString(I18n.format("container.inventory", new Object[0]), 35, this.ySize - 93, 4210752);
   }

   protected void drawGuiContainerBackgroundLayer(float interp, int x, int y) {
      Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
      this.drawTexturedModalRect(this.guiLeft, this.guiTop, 0, 0, this.xSize, this.ySize);
      int p = (int)Math.ceil(this.breeder.progress * 42.0 / 10000.0);
      if (p > 0) {
         this.drawTexturedModalRect(this.guiLeft + 67, this.guiTop + 48, 176, 0, p, 10);
      }

      double gauge = 1.0 - Math.pow(Math.E, -this.breeder.neutronEnergy * 10.0 / 10000.0);
      GUIElements.drawSmoothGauge(this.guiLeft + 88, this.guiTop + 32, this.zLevel, gauge, 5.0, 2.0, 1.0, 10485760);
      this.breeder.tanks[0].renderTank(this.guiLeft + 26, this.guiTop + 70, this.zLevel, 16, 52);
      this.breeder.tanks[1].renderTank(this.guiLeft + 134, this.guiTop + 70, this.zLevel, 16, 52);
   }
}

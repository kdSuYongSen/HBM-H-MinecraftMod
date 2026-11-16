package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerMachineRefinery;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.inventory.recipes.RefineryRecipes;
import com.hbm.tileentity.machine.oil.TileEntityMachineRefinery;
import java.awt.Color;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class GUIMachineRefinery extends GuiInfoContainer {
   private static ResourceLocation texture = new ResourceLocation("hbm:textures/gui/processing/gui_refinery.png");
   private TileEntityMachineRefinery refinery;

   public GUIMachineRefinery(InventoryPlayer invPlayer, TileEntityMachineRefinery tedf) {
      super(new ContainerMachineRefinery(invPlayer, tedf));
      this.refinery = tedf;
      this.xSize = 182;
      this.ySize = 240;
   }

   public void drawScreen(int mouseX, int mouseY, float f) {
      super.drawScreen(mouseX, mouseY, f);
      this.refinery.tanks[0].renderTankInfo(this, mouseX, mouseY, this.guiLeft + 12, this.guiTop + 17, 16, 70);
      this.refinery.tanks[1].renderTankInfo(this, mouseX, mouseY, this.guiLeft + 64, this.guiTop + 35, 16, 52);
      this.refinery.tanks[2].renderTankInfo(this, mouseX, mouseY, this.guiLeft + 82, this.guiTop + 35, 16, 52);
      this.refinery.tanks[3].renderTankInfo(this, mouseX, mouseY, this.guiLeft + 100, this.guiTop + 35, 16, 52);
      this.refinery.tanks[4].renderTankInfo(this, mouseX, mouseY, this.guiLeft + 118, this.guiTop + 35, 16, 52);
      this.drawElectricityInfo(this, mouseX, mouseY, this.guiLeft + 158, this.guiTop + 18, 16, 88, this.refinery.power, 1000L);
   }

   protected void drawGuiContainerForegroundLayer(int i, int j) {
      String name = this.refinery.hasCustomInventoryName() ? this.refinery.getInventoryName() : I18n.format(this.refinery.getInventoryName(), new Object[0]);
      this.fontRendererObj.drawString(name, this.xSize / 2 - 18 - this.fontRendererObj.getStringWidth(name) / 2, 6, 4210752);
      this.fontRendererObj.drawString(I18n.format("container.inventory", new Object[0]), 11, this.ySize - 96 + 2, 4210752);
   }

   protected void drawGuiContainerBackgroundLayer(float p_146976_1_, int p_146976_2_, int p_146976_3_) {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
      this.drawTexturedModalRect(this.guiLeft, this.guiTop, 0, 0, this.xSize, this.ySize);
      int j = (int)this.refinery.getPowerScaled(88L);
      this.drawTexturedModalRect(this.guiLeft + 158, this.guiTop + 106 - j, 182, 88 - j, 16, j);
      OpenGlHelper.glBlendFunc(770, 771, 1, 0);
      FluidTank inputOil = this.refinery.tanks[0];
      if (inputOil.getFill() != 0) {
         this.refinery.tanks[0].renderTank(this.guiLeft + 12, this.guiTop + 88, this.zLevel, 16, 70);
         Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
      }

      RefineryRecipes.RefineryRecipe recipe = RefineryRecipes.getRefinery(inputOil.getTankType());
      if (recipe == null) {
         func_146110_a(this.guiLeft + 30, this.guiTop + 30, 0.0F, 248.0F, 43, 4, 256.0F, 256.0F);
         func_146110_a(this.guiLeft + 30, this.guiTop + 26, 0.0F, 240.0F, 61, 8, 256.0F, 256.0F);
         func_146110_a(this.guiLeft + 30, this.guiTop + 22, 61.0F, 240.0F, 79, 12, 256.0F, 256.0F);
         func_146110_a(this.guiLeft + 30, this.guiTop + 18, 140.0F, 240.0F, 97, 16, 256.0F, 256.0F);
      } else {
         Color color = new Color(recipe.outputs[0].type.getColor());
         GL11.glEnable(3042);
         GL11.glColor4f(color.getRed() / 255.0F, color.getGreen() / 255.0F, color.getBlue() / 255.0F, 1.0F);
         func_146110_a(this.guiLeft + 30, this.guiTop + 30, 0.0F, 248.0F, 43, 4, 256.0F, 256.0F);
         color = new Color(recipe.outputs[1].type.getColor());
         GL11.glColor4f(color.getRed() / 255.0F, color.getGreen() / 255.0F, color.getBlue() / 255.0F, 1.0F);
         func_146110_a(this.guiLeft + 30, this.guiTop + 26, 0.0F, 240.0F, 61, 8, 256.0F, 256.0F);
         color = new Color(recipe.outputs[2].type.getColor());
         GL11.glColor4f(color.getRed() / 255.0F, color.getGreen() / 255.0F, color.getBlue() / 255.0F, 1.0F);
         func_146110_a(this.guiLeft + 30, this.guiTop + 22, 61.0F, 240.0F, 79, 12, 256.0F, 256.0F);
         color = new Color(recipe.outputs[3].type.getColor());
         GL11.glColor4f(color.getRed() / 255.0F, color.getGreen() / 255.0F, color.getBlue() / 255.0F, 1.0F);
         func_146110_a(this.guiLeft + 30, this.guiTop + 18, 140.0F, 240.0F, 97, 16, 256.0F, 256.0F);
         GL11.glDisable(3042);
         GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      }

      this.refinery.tanks[1].renderTank(this.guiLeft + 64, this.guiTop + 88, this.zLevel, 16, 52);
      this.refinery.tanks[2].renderTank(this.guiLeft + 82, this.guiTop + 88, this.zLevel, 16, 52);
      this.refinery.tanks[3].renderTank(this.guiLeft + 100, this.guiTop + 88, this.zLevel, 16, 52);
      this.refinery.tanks[4].renderTank(this.guiLeft + 118, this.guiTop + 88, this.zLevel, 16, 52);
   }
}

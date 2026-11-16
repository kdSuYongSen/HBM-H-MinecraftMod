package com.hbm.inventory.gui;

import com.hbm.interfaces.IControlReceiver;
import com.hbm.inventory.container.ContainerMachineSuperComputer;
import com.hbm.inventory.recipes.loader.GenericRecipe;
import com.hbm.module.machine.ModuleMachineBase;
import com.hbm.tileentity.machine.TileEntityMachineSuperComputer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class GUIMachineSuperComputer extends GuiInfoContainerProcessor {
   private static ResourceLocation texture = new ResourceLocation("hbm:textures/gui/processing/gui_supercomputer.png");
   private TileEntityMachineSuperComputer computer;

   public GUIMachineSuperComputer(InventoryPlayer invPlayer, TileEntityMachineSuperComputer tedf) {
      super(new ContainerMachineSuperComputer(invPlayer, tedf));
      this.computer = tedf;
      this.processorModule = new ModuleMachineBase[1];
      this.processorModule[0] = this.computer.computerModule;
      this.xSize = 176;
      this.ySize = 211;
   }

   @Override
   public int[][] getSelectorPositions() {
      return new int[][]{{7, 80, 1}};
   }

   @Override
   public IControlReceiver getControlReceiver() {
      return this.computer;
   }

   @Override
   public ResourceLocation getTexture() {
      return texture;
   }

   @Override
   public void drawScreen(int mouseX, int mouseY, float f) {
      super.drawScreen(mouseX, mouseY, f);
      this.computer.inputTank.renderTankInfo(this, mouseX, mouseY, this.guiLeft + 8, this.guiTop + 54, 52, 16);
      this.computer.outputTank.renderTankInfo(this, mouseX, mouseY, this.guiLeft + 80, this.guiTop + 54, 52, 16);
      this.drawElectricityInfo(this, mouseX, mouseY, this.guiLeft + 152, this.guiTop + 18, 16, 61, this.computer.power, this.computer.maxPower);
   }

   protected void drawGuiContainerForegroundLayer(int i, int j) {
      String name = this.computer.hasCustomInventoryName() ? this.computer.getInventoryName() : I18n.format(this.computer.getInventoryName(), new Object[0]);
      this.fontRendererObj.drawString(name, 70 - this.fontRendererObj.getStringWidth(name) / 2, 6, 4210752);
      this.fontRendererObj.drawString(I18n.format("container.inventory", new Object[0]), 8, this.ySize - 96 + 2, 4210752);
   }

   protected void drawGuiContainerBackgroundLayer(float p_146976_1_, int p_146976_2_, int p_146976_3_) {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
      this.drawTexturedModalRect(this.guiLeft, this.guiTop, 0, 0, this.xSize, this.ySize);
      int p = (int)(this.computer.power * 61L / this.computer.maxPower);
      this.drawTexturedModalRect(this.guiLeft + 152, this.guiTop + 79 - p, 176, 61 - p, 16, p);
      if (this.computer.computerModule.progress > 0.0) {
         int j = (int)Math.ceil(70.0 * this.computer.computerModule.progress);
         this.drawTexturedModalRect(this.guiLeft + 62, this.guiTop + 81, 176, 61, j, 16);
      }

      GenericRecipe recipe = this.computer.computerModule.getRecipe();
      this.renderStandardLEDs(this.computer.didProcess, recipe, this.computer.power, 51, 76, 195, 0);
      this.renderRecipeIcons();
      this.computer.inputTank.renderTank(this.guiLeft + 8, this.guiTop + 70, this.zLevel, 52, 16, 1);
      this.computer.outputTank.renderTank(this.guiLeft + 80, this.guiTop + 70, this.zLevel, 52, 16, 1);
   }
}

package com.hbm.inventory.gui;

import com.hbm.interfaces.IControlReceiver;
import com.hbm.inventory.container.ContainerMachineAssemblyMachine;
import com.hbm.inventory.recipes.loader.GenericRecipe;
import com.hbm.module.machine.ModuleMachineBase;
import com.hbm.tileentity.machine.TileEntityMachineAssemblyMachine;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class GUIMachineAssemblyMachine extends GuiInfoContainerProcessor {
   private static ResourceLocation texture = new ResourceLocation("hbm:textures/gui/processing/gui_assembler.png");
   private TileEntityMachineAssemblyMachine assembler;

   public GUIMachineAssemblyMachine(InventoryPlayer invPlayer, TileEntityMachineAssemblyMachine tedf) {
      super(new ContainerMachineAssemblyMachine(invPlayer, tedf));
      this.assembler = tedf;
      this.processorModule = new ModuleMachineBase[1];
      this.processorModule[0] = this.assembler.assemblerModule;
      this.xSize = 176;
      this.ySize = 256;
   }

   @Override
   public int[][] getSelectorPositions() {
      return new int[][]{{7, 125, 1}};
   }

   @Override
   public IControlReceiver getControlReceiver() {
      return this.assembler;
   }

   @Override
   public ResourceLocation getTexture() {
      return texture;
   }

   @Override
   public void drawScreen(int mouseX, int mouseY, float f) {
      super.drawScreen(mouseX, mouseY, f);
      this.assembler.inputTank.renderTankInfo(this, mouseX, mouseY, this.guiLeft + 8, this.guiTop + 99, 52, 16);
      this.assembler.outputTank.renderTankInfo(this, mouseX, mouseY, this.guiLeft + 80, this.guiTop + 99, 52, 16);
      this.drawElectricityInfo(this, mouseX, mouseY, this.guiLeft + 152, this.guiTop + 18, 16, 61, this.assembler.power, this.assembler.maxPower);
   }

   protected void drawGuiContainerForegroundLayer(int i, int j) {
      String name = this.assembler.hasCustomInventoryName() ? this.assembler.getInventoryName() : I18n.format(this.assembler.getInventoryName(), new Object[0]);
      this.fontRendererObj.drawString(name, 70 - this.fontRendererObj.getStringWidth(name) / 2, 6, 4210752);
      this.fontRendererObj.drawString(I18n.format("container.inventory", new Object[0]), 8, this.ySize - 96 + 2, 4210752);
   }

   protected void drawGuiContainerBackgroundLayer(float p_146976_1_, int p_146976_2_, int p_146976_3_) {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
      this.drawTexturedModalRect(this.guiLeft, this.guiTop, 0, 0, this.xSize, this.ySize);
      int p = (int)(this.assembler.power * 61L / this.assembler.maxPower);
      this.drawTexturedModalRect(this.guiLeft + 152, this.guiTop + 79 - p, 176, 61 - p, 16, p);
      if (this.assembler.assemblerModule.progress > 0.0) {
         int j = (int)Math.ceil(70.0 * this.assembler.assemblerModule.progress);
         this.drawTexturedModalRect(this.guiLeft + 62, this.guiTop + 126, 176, 61 + (this.assembler.assemblerModule.restrictedMode ? 16 : 0), j, 16);
      }

      GenericRecipe recipe = this.assembler.assemblerModule.getRecipe();
      this.renderStandardLEDs(this.assembler.didProcess, recipe, this.assembler.power, 51, 121, 195, 0);
      this.renderRecipeIcons();
      this.assembler.inputTank.renderTank(this.guiLeft + 8, this.guiTop + 115, this.zLevel, 52, 16, 1);
      this.assembler.outputTank.renderTank(this.guiLeft + 80, this.guiTop + 115, this.zLevel, 52, 16, 1);
   }
}

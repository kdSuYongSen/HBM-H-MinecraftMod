package com.hbm.inventory.gui;

import com.hbm.interfaces.IControlReceiver;
import com.hbm.inventory.container.ContainerMachineChemicalPlant;
import com.hbm.inventory.recipes.loader.GenericRecipe;
import com.hbm.module.machine.ModuleMachineBase;
import com.hbm.tileentity.machine.TileEntityMachineChemicalPlant;
import com.hbm.util.i18n.I18nUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class GUIMachineChemicalPlant extends GuiInfoContainerProcessor {
   private static ResourceLocation texture = new ResourceLocation("hbm:textures/gui/processing/gui_chemplant.png");
   private TileEntityMachineChemicalPlant chemplant;

   public GUIMachineChemicalPlant(InventoryPlayer invPlayer, TileEntityMachineChemicalPlant tedf) {
      super(new ContainerMachineChemicalPlant(invPlayer, tedf));
      this.chemplant = tedf;
      this.processorModule = new ModuleMachineBase[1];
      this.processorModule[0] = this.chemplant.chemplantModule;
      this.xSize = 176;
      this.ySize = 256;
   }

   @Override
   public int[][] getSelectorPositions() {
      return new int[][]{{7, 125, 1}};
   }

   @Override
   public IControlReceiver getControlReceiver() {
      return this.chemplant;
   }

   @Override
   public ResourceLocation getTexture() {
      return texture;
   }

   @Override
   public void drawScreen(int mouseX, int mouseY, float f) {
      super.drawScreen(mouseX, mouseY, f);

      for (int i = 0; i < 3; i++) {
         this.chemplant.inputTanks[i].renderTankInfo(this, mouseX, mouseY, this.guiLeft + 8 + i * 18, this.guiTop + 18, 16, 34);
         this.chemplant.outputTanks[i].renderTankInfo(this, mouseX, mouseY, this.guiLeft + 80 + i * 18, this.guiTop + 18, 16, 34);
      }

      this.drawElectricityInfo(this, mouseX, mouseY, this.guiLeft + 152, this.guiTop + 18, 16, 61, this.chemplant.power, this.chemplant.maxPower);
   }

   protected void drawGuiContainerForegroundLayer(int i, int j) {
      String name = this.chemplant.hasCustomInventoryName() ? this.chemplant.getInventoryName() : I18nUtil.resolveKey(this.chemplant.getInventoryName());
      this.fontRendererObj.drawString(name, 70 - this.fontRendererObj.getStringWidth(name) / 2, 6, 4210752);
      this.fontRendererObj.drawString(I18nUtil.resolveKey("container.inventory"), 8, this.ySize - 96 + 2, 4210752);
   }

   protected void drawGuiContainerBackgroundLayer(float p_146976_1_, int p_146976_2_, int p_146976_3_) {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
      this.drawTexturedModalRect(this.guiLeft, this.guiTop, 0, 0, this.xSize, this.ySize);
      int p = (int)(this.chemplant.power * 61L / this.chemplant.maxPower);
      this.drawTexturedModalRect(this.guiLeft + 152, this.guiTop + 79 - p, 176, 61 - p, 16, p);
      if (this.chemplant.chemplantModule.progress > 0.0) {
         int j = (int)Math.ceil(70.0 * this.chemplant.chemplantModule.progress);
         this.drawTexturedModalRect(this.guiLeft + 62, this.guiTop + 126, 176, 61 + (this.chemplant.chemplantModule.restrictedMode ? 16 : 0), j, 16);
      }

      GenericRecipe recipe = this.chemplant.chemplantModule.getRecipe();
      this.renderStandardLEDs(this.chemplant.didProcess, recipe, this.chemplant.power, 51, 121, 195, 0);
      this.renderRecipeIcons();

      for (int i = 0; i < 3; i++) {
         this.chemplant.inputTanks[i].renderTank(this.guiLeft + 8 + i * 18, this.guiTop + 52, this.zLevel, 16, 34);
         this.chemplant.outputTanks[i].renderTank(this.guiLeft + 80 + i * 18, this.guiTop + 52, this.zLevel, 16, 34);
      }
   }
}

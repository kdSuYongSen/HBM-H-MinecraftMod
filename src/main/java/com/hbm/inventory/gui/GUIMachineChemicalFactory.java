package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerMachineChemicalFactory;
import com.hbm.inventory.gui.element.GUIElements;
import com.hbm.inventory.recipes.ChemicalPlantRecipes;
import com.hbm.inventory.recipes.loader.GenericRecipe;
import com.hbm.items.machine.ItemBlueprints;
import com.hbm.tileentity.machine.TileEntityMachineChemicalFactory;
import com.hbm.util.i18n.I18nUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Slot;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class GUIMachineChemicalFactory extends GuiInfoContainer {
   private static ResourceLocation texture = new ResourceLocation("hbm:textures/gui/processing/gui_chemical_factory.png");
   private TileEntityMachineChemicalFactory chemplant;

   public GUIMachineChemicalFactory(InventoryPlayer invPlayer, TileEntityMachineChemicalFactory tedf) {
      super(new ContainerMachineChemicalFactory(invPlayer, tedf));
      this.chemplant = tedf;
      this.xSize = 248;
      this.ySize = 216;
   }

   public void drawScreen(int mouseX, int mouseY, float f) {
      super.drawScreen(mouseX, mouseY, f);

      for (int i = 0; i < 3; i++) {
         for (int j = 0; j < 4; j++) {
            this.chemplant.inputTanks[i + j * 3].renderTankInfo(this, mouseX, mouseY, this.guiLeft + 60 + i * 5, this.guiTop + 20 + j * 22, 3, 16);
            this.chemplant.outputTanks[i + j * 3].renderTankInfo(this, mouseX, mouseY, this.guiLeft + 189 + i * 5, this.guiTop + 20 + j * 22, 3, 16);
         }
      }

      this.chemplant.water.renderTankInfo(this, mouseX, mouseY, this.guiLeft + 224, this.guiTop + 125, 7, 52);
      this.chemplant.lps.renderTankInfo(this, mouseX, mouseY, this.guiLeft + 233, this.guiTop + 125, 7, 52);
      this.drawElectricityInfo(this, mouseX, mouseY, this.guiLeft + 224, this.guiTop + 18, 16, 68, this.chemplant.power, this.chemplant.maxPower);

      for (int i = 0; i < 4; i++) {
         if (this.guiLeft + 74 <= mouseX && this.guiLeft + 74 + 18 > mouseX && this.guiTop + 19 + i * 22 < mouseY && this.guiTop + 19 + i * 22 + 18 >= mouseY) {
            if (this.chemplant.chemplantModule[i].getRecipeName() != null
               && ChemicalPlantRecipes.INSTANCE.recipeNameMap.containsKey(this.chemplant.chemplantModule[i].getRecipeName())) {
               GenericRecipe recipe = this.chemplant.chemplantModule[i].getRecipe();
               GUIElements.drawHoveringTextRecipe(recipe.print(), mouseX, mouseY, this.fontRendererObj, itemRender, this.width, this.height);
            } else {
               this.drawCreativeTabHoveringText(EnumChatFormatting.YELLOW + I18nUtil.resolveKey("gui.recipe.setRecipe"), mouseX, mouseY);
            }
         }
      }
   }

   protected void mouseClicked(int x, int y, int button) {
      super.mouseClicked(x, y, button);

      for (int i = 0; i < 4; i++) {
         if (this.checkClick(x, y, 74, 19 + i * 22, 18, 18)) {
            GUIScreenRecipeSelector.openSelector(
               ChemicalPlantRecipes.INSTANCE,
               this.chemplant,
               this.chemplant.chemplantModule[i].getRecipeName(),
               i,
               ItemBlueprints.grabPool(this.chemplant.slots[4 + i * 7]),
               this
            );
         }
      }
   }

   protected void drawGuiContainerForegroundLayer(int i, int j) {
      String name = this.chemplant.hasCustomInventoryName() ? this.chemplant.getInventoryName() : I18n.format(this.chemplant.getInventoryName(), new Object[0]);
      this.fontRendererObj.drawString(name, 106 - this.fontRendererObj.getStringWidth(name) / 2, 6, 4210752);
      this.fontRendererObj.drawString(I18n.format("container.inventory", new Object[0]), 26, this.ySize - 96 + 2, 4210752);
   }

   protected void drawGuiContainerBackgroundLayer(float p_146976_1_, int p_146976_2_, int p_146976_3_) {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
      this.drawTexturedModalRect(this.guiLeft, this.guiTop, 0, 0, 248, 116);
      this.drawTexturedModalRect(this.guiLeft + 18, this.guiTop + 116, 18, 116, 230, 100);
      int p = (int)(this.chemplant.power * 68L / this.chemplant.maxPower);
      this.drawTexturedModalRect(this.guiLeft + 224, this.guiTop + 86 - p, 0, 184 - p, 16, p);

      for (int i = 0; i < 4; i++) {
         if (this.chemplant.chemplantModule[i].progress > 0.0) {
            int j = (int)Math.ceil(22.0 * this.chemplant.chemplantModule[i].progress);
            this.drawTexturedModalRect(this.guiLeft + 113, this.guiTop + 29 + i * 22, 0, 216, j, 6);
         }
      }

      for (int g = 0; g < 4; g++) {
         GenericRecipe recipe = this.chemplant.chemplantModule[g].getRecipe();
         if (this.chemplant.didProcess[g]) {
            this.drawTexturedModalRect(this.guiLeft + 113, this.guiTop + 21 + g * 22, 4, 222, 4, 4);
         } else if (recipe != null) {
            this.drawTexturedModalRect(this.guiLeft + 113, this.guiTop + 21 + g * 22, 0, 222, 4, 4);
         }

         if (this.chemplant.didProcess[g]) {
            this.drawTexturedModalRect(this.guiLeft + 121, this.guiTop + 21 + g * 22, 4, 222, 4, 4);
         } else if (recipe != null && this.chemplant.power >= recipe.power && this.chemplant.canCool()) {
            this.drawTexturedModalRect(this.guiLeft + 121, this.guiTop + 21 + g * 22, 0, 222, 4, 4);
         }
      }

      for (int g = 0; g < 4; g++) {
         GenericRecipe recipex = this.chemplant.chemplantModule[g].getRecipe();
         this.renderItem(recipex != null ? recipex.getIcon() : TEMPLATE_FOLDER, 75, 20 + g * 22);
         if (recipex != null && recipex.inputItem != null) {
            for (int ix = 0; ix < recipex.inputItem.length; ix++) {
               Slot slot = (Slot)this.inventorySlots.inventorySlots.get(this.chemplant.chemplantModule[g].inputSlots[ix]);
               if (!slot.getHasStack()) {
                  this.renderItem(recipex.inputItem[ix].extractForCyclingDisplay(20), slot.xDisplayPosition, slot.yDisplayPosition, 10.0F);
               }
            }

            Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
            OpenGlHelper.glBlendFunc(770, 771, 1, 0);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 0.5F);
            GL11.glEnable(3042);
            this.zLevel = 300.0F;

            for (int ixx = 0; ixx < recipex.inputItem.length; ixx++) {
               Slot slot = (Slot)this.inventorySlots.inventorySlots.get(this.chemplant.chemplantModule[g].inputSlots[ixx]);
               if (!slot.getHasStack()) {
                  this.drawTexturedModalRect(
                     this.guiLeft + slot.xDisplayPosition, this.guiTop + slot.yDisplayPosition, slot.xDisplayPosition, slot.yDisplayPosition, 16, 16
                  );
               }
            }

            this.zLevel = 0.0F;
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            GL11.glDisable(3042);
         }
      }

      for (int ixxx = 0; ixxx < 3; ixxx++) {
         for (int j = 0; j < 4; j++) {
            this.chemplant.inputTanks[ixxx + j * 3].renderTank(this.guiLeft + 60 + ixxx * 5, this.guiTop + 36 + j * 22, this.zLevel, 3, 16);
            this.chemplant.outputTanks[ixxx + j * 3].renderTank(this.guiLeft + 189 + ixxx * 5, this.guiTop + 36 + j * 22, this.zLevel, 3, 16);
         }
      }

      this.chemplant.water.renderTank(this.guiLeft + 224, this.guiTop + 177, this.zLevel, 7, 52);
      this.chemplant.lps.renderTank(this.guiLeft + 233, this.guiTop + 177, this.zLevel, 7, 52);
   }
}

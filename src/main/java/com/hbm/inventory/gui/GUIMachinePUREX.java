package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerMachinePUREX;
import com.hbm.inventory.gui.element.GUIElements;
import com.hbm.inventory.recipes.PUREXRecipes;
import com.hbm.inventory.recipes.loader.GenericRecipe;
import com.hbm.items.machine.ItemBlueprints;
import com.hbm.tileentity.machine.TileEntityMachinePUREX;
import com.hbm.util.i18n.I18nUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Slot;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class GUIMachinePUREX extends GuiInfoContainer {
   private static ResourceLocation texture = new ResourceLocation("hbm:textures/gui/processing/gui_purex.png");
   private TileEntityMachinePUREX purex;

   public GUIMachinePUREX(InventoryPlayer invPlayer, TileEntityMachinePUREX tedf) {
      super(new ContainerMachinePUREX(invPlayer, tedf));
      this.purex = tedf;
      this.xSize = 176;
      this.ySize = 256;
   }

   public void drawScreen(int mouseX, int mouseY, float f) {
      super.drawScreen(mouseX, mouseY, f);

      for (int i = 0; i < 3; i++) {
         this.purex.inputTanks[i].renderTankInfo(this, mouseX, mouseY, this.guiLeft + 8 + i * 18, this.guiTop + 18, 16, 52);
      }

      this.purex.outputTanks[0].renderTankInfo(this, mouseX, mouseY, this.guiLeft + 116, this.guiTop + 36, 16, 52);
      this.drawElectricityInfo(this, mouseX, mouseY, this.guiLeft + 152, this.guiTop + 18, 16, 61, this.purex.power, this.purex.maxPower);
      if (this.guiLeft + 7 <= mouseX && this.guiLeft + 7 + 18 > mouseX && this.guiTop + 125 < mouseY && this.guiTop + 125 + 18 >= mouseY) {
         if (this.purex.purexModule.getRecipe() != null && PUREXRecipes.INSTANCE.recipeNameMap.containsKey(this.purex.purexModule.getRecipe())) {
            GenericRecipe recipe = this.purex.purexModule.getRecipe();
            GUIElements.drawHoveringTextRecipe(recipe.print(), mouseX, mouseY, this.fontRendererObj, itemRender, this.width, this.height);
         } else {
            this.drawCreativeTabHoveringText(EnumChatFormatting.YELLOW + I18nUtil.resolveKey("gui.recipe.setRecipe"), mouseX, mouseY);
         }
      }
   }

   protected void mouseClicked(int x, int y, int button) {
      super.mouseClicked(x, y, button);
      if (this.checkClick(x, y, 7, 125, 18, 18)) {
         GUIScreenRecipeSelector.openSelector(
            PUREXRecipes.INSTANCE, this.purex, this.purex.purexModule.getRecipeName(), 0, ItemBlueprints.grabPool(this.purex.slots[1]), this
         );
      }
   }

   protected void drawGuiContainerForegroundLayer(int i, int j) {
      String name = this.purex.hasCustomInventoryName() ? this.purex.getInventoryName() : I18n.format(this.purex.getInventoryName(), new Object[0]);
      this.fontRendererObj.drawString(name, 70 - this.fontRendererObj.getStringWidth(name) / 2, 6, 4210752);
      this.fontRendererObj.drawString(I18n.format("container.inventory", new Object[0]), 8, this.ySize - 96 + 2, 4210752);
   }

   protected void drawGuiContainerBackgroundLayer(float p_146976_1_, int p_146976_2_, int p_146976_3_) {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
      this.drawTexturedModalRect(this.guiLeft, this.guiTop, 0, 0, this.xSize, this.ySize);
      int p = (int)(this.purex.power * 61L / this.purex.maxPower);
      this.drawTexturedModalRect(this.guiLeft + 152, this.guiTop + 79 - p, 176, 61 - p, 16, p);
      if (this.purex.purexModule.progress > 0.0) {
         int j = (int)Math.ceil(70.0 * this.purex.purexModule.progress);
         this.drawTexturedModalRect(this.guiLeft + 62, this.guiTop + 126, 176, 61, j, 16);
      }

      GenericRecipe recipe = this.purex.purexModule.getRecipe();
      if (this.purex.didProcess) {
         this.drawTexturedModalRect(this.guiLeft + 51, this.guiTop + 121, 195, 0, 3, 6);
      } else if (recipe != null) {
         this.drawTexturedModalRect(this.guiLeft + 51, this.guiTop + 121, 192, 0, 3, 6);
      }

      if (this.purex.didProcess) {
         this.drawTexturedModalRect(this.guiLeft + 56, this.guiTop + 121, 195, 0, 3, 6);
      } else if (recipe != null && this.purex.power >= recipe.power) {
         this.drawTexturedModalRect(this.guiLeft + 56, this.guiTop + 121, 192, 0, 3, 6);
      }

      this.renderItem(recipe != null ? recipe.getIcon() : TEMPLATE_FOLDER, 8, 126);
      if (recipe != null && recipe.inputItem != null) {
         for (int i = 0; i < recipe.inputItem.length; i++) {
            Slot slot = (Slot)this.inventorySlots.inventorySlots.get(this.purex.purexModule.inputSlots[i]);
            if (!slot.getHasStack()) {
               this.renderItem(recipe.inputItem[i].extractForCyclingDisplay(20), slot.xDisplayPosition, slot.yDisplayPosition, 10.0F);
            }
         }

         Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
         OpenGlHelper.glBlendFunc(770, 771, 1, 0);
         GL11.glColor4f(1.0F, 1.0F, 1.0F, 0.5F);
         GL11.glEnable(3042);
         this.zLevel = 300.0F;

         for (int ix = 0; ix < recipe.inputItem.length; ix++) {
            Slot slot = (Slot)this.inventorySlots.inventorySlots.get(this.purex.purexModule.inputSlots[ix]);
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

      for (int ixx = 0; ixx < 3; ixx++) {
         this.purex.inputTanks[ixx].renderTank(this.guiLeft + 8 + ixx * 18, this.guiTop + 70, this.zLevel, 16, 52);
      }

      this.purex.outputTanks[0].renderTank(this.guiLeft + 116, this.guiTop + 88, this.zLevel, 16, 52);
   }
}

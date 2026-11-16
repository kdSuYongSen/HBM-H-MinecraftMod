package com.hbm.inventory.gui;

import com.hbm.interfaces.IControlReceiver;
import com.hbm.inventory.gui.element.GUIElements;
import com.hbm.inventory.recipes.loader.GenericRecipe;
import com.hbm.items.machine.ItemBlueprints;
import com.hbm.module.machine.ModuleMachineBase;
import com.hbm.util.i18n.I18nUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.Slot;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public abstract class GuiInfoContainerProcessor extends GuiInfoContainer {
   protected ModuleMachineBase[] processorModule;

   public GuiInfoContainerProcessor(Container container) {
      super(container);
   }

   public abstract int[][] getSelectorPositions();

   public abstract IControlReceiver getControlReceiver();

   public abstract ResourceLocation getTexture();

   public void drawScreen(int mouseX, int mouseY, float f) {
      super.drawScreen(mouseX, mouseY, f);
      int[][] selectors = this.getSelectorPositions();

      for (int i = 0; i < selectors.length; i++) {
         int x = selectors[i][0];
         int y = selectors[i][1];
         if (this.guiLeft + x <= mouseX && this.guiLeft + x + 18 > mouseX && this.guiTop + y < mouseY && this.guiTop + y + 18 >= mouseY) {
            ModuleMachineBase module = this.processorModule[i];
            GenericRecipe recipe = module.getRecipe();
            if (recipe != null) {
               GUIElements.drawHoveringTextRecipe(recipe.print(), mouseX, mouseY, this.fontRendererObj, itemRender, this.width, this.height);
            } else {
               this.drawCreativeTabHoveringText(EnumChatFormatting.YELLOW + I18nUtil.resolveKey("gui.recipe.setRecipe"), mouseX, mouseY);
            }
         }
      }
   }

   protected void mouseClicked(int x, int y, int button) {
      super.mouseClicked(x, y, button);
      int[][] selectors = this.getSelectorPositions();

      for (int i = 0; i < selectors.length; i++) {
         int ix = selectors[i][0];
         int iy = selectors[i][1];
         int slot = selectors[i][2];
         if (this.checkClick(x, y, ix, iy, 18, 18)) {
            this.click();
            ModuleMachineBase module = this.processorModule[i];
            GUIScreenRecipeSelector.openSelector(
               module.getRecipeSet(),
               this.getControlReceiver(),
               module.getRecipeName(),
               0,
               ItemBlueprints.grabPool(this.inventorySlots.getSlot(slot).getStack()),
               this
            );
         }
      }
   }

   protected void renderStandardLEDs(boolean didProcess, GenericRecipe recipe, long power, int lX, int lY, int sX, int sY) {
      if (didProcess) {
         this.drawTexturedModalRect(this.guiLeft + lX, this.guiTop + lY, sX, sY, 3, 6);
      } else if (recipe != null) {
         this.drawTexturedModalRect(this.guiLeft + lX, this.guiTop + lY, sX - 3, sY, 3, 6);
      }

      if (didProcess) {
         this.drawTexturedModalRect(this.guiLeft + lX + 5, this.guiTop + lY, sX, sY, 3, 6);
      } else if (recipe != null && power >= recipe.power) {
         this.drawTexturedModalRect(this.guiLeft + lX + 5, this.guiTop + lY, sX - 3, sY, 3, 6);
      }
   }

   protected void renderRecipeIcons() {
      int[][] selectors = this.getSelectorPositions();

      for (int i = 0; i < selectors.length; i++) {
         int ix = selectors[i][0] + 1;
         int iy = selectors[i][1] + 1;
         ModuleMachineBase module = this.processorModule[i];
         GenericRecipe recipe = module.getRecipe();
         this.renderItem(recipe != null ? recipe.getIcon() : TEMPLATE_FOLDER, ix, iy);
         if (recipe != null && recipe.inputItem != null) {
            for (int j = 0; j < recipe.inputItem.length; j++) {
               Slot slot = (Slot)this.inventorySlots.inventorySlots.get(module.inputSlots[j]);
               if (!slot.getHasStack()) {
                  this.renderItem(recipe.inputItem[j].extractForCyclingDisplay(20), slot.xDisplayPosition, slot.yDisplayPosition, 10.0F);
               }
            }

            Minecraft.getMinecraft().getTextureManager().bindTexture(this.getTexture());
            OpenGlHelper.glBlendFunc(770, 771, 1, 0);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 0.5F);
            GL11.glEnable(3042);
            this.zLevel = 300.0F;

            for (int jx = 0; jx < recipe.inputItem.length; jx++) {
               Slot slot = (Slot)this.inventorySlots.inventorySlots.get(module.inputSlots[jx]);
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
   }
}

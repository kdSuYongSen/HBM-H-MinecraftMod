package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerMachineRockMill;
import com.hbm.inventory.gui.element.GUIElements;
import com.hbm.inventory.recipes.RockMillRecipes;
import com.hbm.inventory.recipes.loader.GenericRecipe;
import com.hbm.items.machine.ItemBlueprints;
import com.hbm.tileentity.machine.TileEntityMachineRockMill;
import com.hbm.util.i18n.I18nUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Slot;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class GUIMachineRockMill extends GuiInfoContainer {
   private static ResourceLocation texture = new ResourceLocation("hbm:textures/gui/processing/gui_rockmill.png");
   private TileEntityMachineRockMill rockMill;

   public GUIMachineRockMill(InventoryPlayer invPlayer, TileEntityMachineRockMill tedf) {
      super(new ContainerMachineRockMill(invPlayer, tedf));
      this.rockMill = tedf;
      this.xSize = 176;
      this.ySize = 220;
   }

   public void drawScreen(int mouseX, int mouseY, float f) {
      super.drawScreen(mouseX, mouseY, f);
      this.rockMill.inputTanks[0].renderTankInfo(this, mouseX, mouseY, this.guiLeft + 8, this.guiTop + 63, 52, 16);
      this.rockMill.outputTanks[0].renderTankInfo(this, mouseX, mouseY, this.guiLeft + 80, this.guiTop + 63, 52, 16);
      this.drawElectricityInfo(this, mouseX, mouseY, this.guiLeft + 152, this.guiTop + 18, 16, 71, this.rockMill.power, this.rockMill.maxPower);
      if (this.guiLeft + 7 <= mouseX && this.guiLeft + 7 + 18 > mouseX && this.guiTop + 89 < mouseY && this.guiTop + 89 + 18 >= mouseY) {
         if (this.rockMill.rockMillModule.getRecipe() != null) {
            GenericRecipe recipe = this.rockMill.rockMillModule.getRecipe();
            GUIElements.drawHoveringTextRecipe(recipe.print(), mouseX, mouseY, this.fontRendererObj, itemRender, this.width, this.height);
         } else {
            this.drawCreativeTabHoveringText(EnumChatFormatting.YELLOW + I18nUtil.resolveKey("gui.recipe.setRecipe"), mouseX, mouseY);
         }
      }
   }

   protected void mouseClicked(int x, int y, int button) {
      super.mouseClicked(x, y, button);
      if (this.checkClick(x, y, 7, 89, 18, 18)) {
         GUIScreenRecipeSelector.openSelector(
            RockMillRecipes.INSTANCE, this.rockMill, this.rockMill.rockMillModule.getRecipeName(), 0, ItemBlueprints.grabPool(this.rockMill.slots[1]), this
         );
      }
   }

   protected void drawGuiContainerForegroundLayer(int i, int j) {
      String name = this.rockMill.hasCustomInventoryName() ? this.rockMill.getInventoryName() : I18n.format(this.rockMill.getInventoryName(), new Object[0]);
      this.fontRendererObj.drawString(name, 70 - this.fontRendererObj.getStringWidth(name) / 2, 6, 4210752);
      this.fontRendererObj.drawString(I18n.format("container.inventory", new Object[0]), 8, this.ySize - 96 + 2, 4210752);
   }

   protected void drawGuiContainerBackgroundLayer(float p_146976_1_, int p_146976_2_, int p_146976_3_) {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
      this.drawTexturedModalRect(this.guiLeft, this.guiTop, 0, 0, this.xSize, this.ySize);
      int p = (int)(this.rockMill.power * 71L / this.rockMill.maxPower);
      this.drawTexturedModalRect(this.guiLeft + 152, this.guiTop + 89 - p, 176, 71 - p, 16, p);
      if (this.rockMill.rockMillModule.progress > 0.0) {
         int j = (int)Math.ceil(70.0 * this.rockMill.rockMillModule.progress);
         this.drawTexturedModalRect(this.guiLeft + 62, this.guiTop + 90, 176, 71, j, 16);
      }

      GenericRecipe recipe = this.rockMill.rockMillModule.getRecipe();
      if (this.rockMill.didProcess) {
         this.drawTexturedModalRect(this.guiLeft + 51, this.guiTop + 85, 195, 0, 3, 6);
      } else if (recipe != null) {
         this.drawTexturedModalRect(this.guiLeft + 51, this.guiTop + 85, 192, 0, 3, 6);
      }

      if (this.rockMill.didProcess) {
         this.drawTexturedModalRect(this.guiLeft + 56, this.guiTop + 85, 195, 0, 3, 6);
      } else if (recipe != null && this.rockMill.power >= recipe.power) {
         this.drawTexturedModalRect(this.guiLeft + 56, this.guiTop + 85, 192, 0, 3, 6);
      }

      this.renderItem(recipe != null ? recipe.getIcon() : TEMPLATE_FOLDER, 8, 90);
      if (recipe != null && recipe.inputItem != null) {
         for (int i = 0; i < recipe.inputItem.length; i++) {
            Slot slot = (Slot)this.inventorySlots.inventorySlots.get(this.rockMill.rockMillModule.inputSlots[i]);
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
            Slot slot = (Slot)this.inventorySlots.inventorySlots.get(this.rockMill.rockMillModule.inputSlots[ix]);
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

      this.rockMill.inputTanks[0].renderTank(this.guiLeft + 8, this.guiTop + 79, this.zLevel, 52, 16, 1);
      this.rockMill.outputTanks[0].renderTank(this.guiLeft + 80, this.guiTop + 79, this.zLevel, 52, 16, 1);
   }
}

package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerMachineAssemblyFactory;
import com.hbm.inventory.gui.element.GUIElements;
import com.hbm.inventory.recipes.AssemblyMachineRecipes;
import com.hbm.inventory.recipes.loader.GenericRecipe;
import com.hbm.items.machine.ItemBlueprints;
import com.hbm.tileentity.machine.TileEntityMachineAssemblyFactory;
import com.hbm.util.i18n.I18nUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Slot;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class GUIMachineAssemblyFactory extends GuiInfoContainer {
   private static ResourceLocation texture = new ResourceLocation("hbm:textures/gui/processing/gui_assembly_factory.png");
   private TileEntityMachineAssemblyFactory assembler;

   public GUIMachineAssemblyFactory(InventoryPlayer invPlayer, TileEntityMachineAssemblyFactory tedf) {
      super(new ContainerMachineAssemblyFactory(invPlayer, tedf));
      this.assembler = tedf;
      this.xSize = 256;
      this.ySize = 240;
   }

   public void drawScreen(int mouseX, int mouseY, float f) {
      super.drawScreen(mouseX, mouseY, f);

      for (int j = 0; j < 4; j++) {
         this.assembler.inputTanks[j].renderTankInfo(this, mouseX, mouseY, this.guiLeft + 105 + j % 2 * 109, this.guiTop + 20 + j / 2 * 56, 5, 32);
         this.assembler.outputTanks[j].renderTankInfo(this, mouseX, mouseY, this.guiLeft + 105 + j % 2 * 109, this.guiTop + 54 + j / 2 * 56, 5, 16);
      }

      this.assembler.water.renderTankInfo(this, mouseX, mouseY, this.guiLeft + 232, this.guiTop + 149, 7, 52);
      this.assembler.lps.renderTankInfo(this, mouseX, mouseY, this.guiLeft + 241, this.guiTop + 149, 7, 52);
      this.drawElectricityInfo(this, mouseX, mouseY, this.guiLeft + 234, this.guiTop + 18, 16, 92, this.assembler.power, this.assembler.maxPower);

      for (int i = 0; i < 4; i++) {
         if (this.guiLeft + 6 + i % 2 * 109 <= mouseX
            && this.guiLeft + 6 + i % 2 * 109 + 18 > mouseX
            && this.guiTop + 53 + i / 2 * 56 < mouseY
            && this.guiTop + 53 + i / 2 * 56 + 18 >= mouseY) {
            if (this.assembler.assemblerModule[i].getRecipeName() != null
               && AssemblyMachineRecipes.INSTANCE.recipeNameMap.containsKey(this.assembler.assemblerModule[i].getRecipeName())) {
               GenericRecipe recipe = this.assembler.assemblerModule[i].getRecipe();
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
         if (this.checkClick(x, y, 6 + i % 2 * 109, 53 + i / 2 * 56, 18, 18)) {
            GUIScreenRecipeSelector.openSelector(
               AssemblyMachineRecipes.INSTANCE,
               this.assembler,
               this.assembler.assemblerModule[i].getRecipeName(),
               i,
               ItemBlueprints.grabPool(this.assembler.slots[4 + i * 14]),
               this
            );
         }
      }
   }

   protected void drawGuiContainerForegroundLayer(int i, int j) {
      String name = this.assembler.hasCustomInventoryName() ? this.assembler.getInventoryName() : I18n.format(this.assembler.getInventoryName(), new Object[0]);
      this.fontRendererObj.drawString(name, 113 - this.fontRendererObj.getStringWidth(name) / 2, 6, 4210752);
      this.fontRendererObj.drawString(I18n.format("container.inventory", new Object[0]), 33, this.ySize - 96 + 2, 4210752);
   }

   protected void drawGuiContainerBackgroundLayer(float p_146976_1_, int p_146976_2_, int p_146976_3_) {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
      this.drawTexturedModalRect(this.guiLeft, this.guiTop, 0, 0, 256, 140);
      this.drawTexturedModalRect(this.guiLeft + 25, this.guiTop + 140, 25, 140, 231, 100);
      int p = (int)(this.assembler.power * 92L / this.assembler.maxPower);
      this.drawTexturedModalRect(this.guiLeft + 234, this.guiTop + 110 - p, 0, 232 - p, 16, p);

      for (int i = 0; i < 4; i++) {
         if (this.assembler.assemblerModule[i].progress > 0.0) {
            int j = (int)Math.ceil(37.0 * this.assembler.assemblerModule[i].progress);
            this.drawTexturedModalRect(this.guiLeft + 45 + i % 2 * 109, this.guiTop + 63 + i / 2 * 56, 0, 240, j, 6);
         }
      }

      for (int g = 0; g < 4; g++) {
         GenericRecipe recipe = this.assembler.assemblerModule[g].getRecipe();
         if (this.assembler.didProcess[g]) {
            this.drawTexturedModalRect(this.guiLeft + 45 + g % 2 * 109, this.guiTop + 55 + g / 2 * 56, 4, 236, 4, 4);
         } else if (recipe != null) {
            this.drawTexturedModalRect(this.guiLeft + 45 + g % 2 * 109, this.guiTop + 55 + g / 2 * 56, 0, 236, 4, 4);
         }

         if (this.assembler.didProcess[g]) {
            this.drawTexturedModalRect(this.guiLeft + 53 + g % 2 * 109, this.guiTop + 55 + g / 2 * 56, 4, 236, 4, 4);
         } else if (recipe != null && this.assembler.power >= recipe.power && this.assembler.canCool()) {
            this.drawTexturedModalRect(this.guiLeft + 53 + g % 2 * 109, this.guiTop + 55 + g / 2 * 56, 0, 236, 4, 4);
         }
      }

      for (int g = 0; g < 4; g++) {
         GenericRecipe recipex = this.assembler.assemblerModule[g].getRecipe();
         this.renderItem(recipex != null ? recipex.getIcon() : TEMPLATE_FOLDER, 7 + g % 2 * 109, 54 + g / 2 * 56);
         if (recipex != null && recipex.inputItem != null) {
            for (int ix = 0; ix < recipex.inputItem.length; ix++) {
               Slot slot = (Slot)this.inventorySlots.inventorySlots.get(this.assembler.assemblerModule[g].inputSlots[ix]);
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
               Slot slot = (Slot)this.inventorySlots.inventorySlots.get(this.assembler.assemblerModule[g].inputSlots[ixx]);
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

      for (int j = 0; j < 4; j++) {
         this.assembler.inputTanks[j].renderTank(this.guiLeft + 105 + j % 2 * 109, this.guiTop + 52 + j / 2 * 56, this.zLevel, 5, 32);
         this.assembler.outputTanks[j].renderTank(this.guiLeft + 105 + j % 2 * 109, this.guiTop + 70 + j / 2 * 56, this.zLevel, 5, 16);
      }

      this.assembler.water.renderTank(this.guiLeft + 232, this.guiTop + 201, this.zLevel, 7, 52);
      this.assembler.lps.renderTank(this.guiLeft + 241, this.guiTop + 201, this.zLevel, 7, 52);
   }
}

package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerCrucible;
import com.hbm.inventory.gui.element.GUIElements;
import com.hbm.inventory.material.Mats;
import com.hbm.inventory.material.NTMMaterial;
import com.hbm.inventory.recipes.CrucibleRecipe;
import com.hbm.inventory.recipes.CrucibleRecipes;
import com.hbm.inventory.recipes.loader.GenericRecipe;
import com.hbm.tileentity.machine.TileEntityCrucible;
import com.hbm.util.i18n.I18nUtil;
import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;

public class GUICrucible extends GuiInfoContainer {
   private static ResourceLocation texture = new ResourceLocation("hbm:textures/gui/processing/gui_crucible.png");
   private TileEntityCrucible crucible;

   public GUICrucible(InventoryPlayer invPlayer, TileEntityCrucible tedf) {
      super(new ContainerCrucible(invPlayer, tedf));
      this.crucible = tedf;
      this.xSize = 176;
      this.ySize = 214;
   }

   public void drawScreen(int x, int y, float interp) {
      super.drawScreen(x, y, interp);
      this.drawStackInfo(this.crucible.wasteStack, x, y, 16, 17);
      this.drawStackInfo(this.crucible.recipeStack, x, y, 61, 17);
      this.drawCustomInfoStat(
         x,
         y,
         this.guiLeft + 125,
         this.guiTop + 81,
         34,
         7,
         x,
         y,
         new String[]{String.format(Locale.US, "%,d", this.crucible.progress) + " / " + String.format(Locale.US, "%,d", TileEntityCrucible.processTime) + "TU"}
      );
      this.drawCustomInfoStat(
         x,
         y,
         this.guiLeft + 125,
         this.guiTop + 90,
         34,
         7,
         x,
         y,
         new String[]{String.format(Locale.US, "%,d", this.crucible.heat) + " / " + String.format(Locale.US, "%,d", TileEntityCrucible.maxHeat) + "TU"}
      );
      if (this.guiLeft + 106 <= x && this.guiLeft + 106 + 18 > x && this.guiTop + 80 < y && this.guiTop + 80 + 18 >= y) {
         if (this.crucible.recipe != null && CrucibleRecipes.INSTANCE.recipeNameMap.containsKey(this.crucible.recipe)) {
            CrucibleRecipe recipe = CrucibleRecipes.INSTANCE.recipeNameMap.get(this.crucible.recipe);
            GUIElements.drawHoveringTextRecipe(recipe.print(), x, y, this.fontRendererObj, itemRender, this.width, this.height);
         } else {
            this.drawCreativeTabHoveringText(EnumChatFormatting.YELLOW + I18nUtil.resolveKey("gui.recipe.setRecipe"), x, y);
         }
      }
   }

   protected void mouseClicked(int x, int y, int button) {
      super.mouseClicked(x, y, button);
      if (this.checkClick(x, y, 106, 80, 18, 18)) {
         GUIScreenRecipeSelector.openSelector(CrucibleRecipes.INSTANCE, this.crucible, this.crucible.recipe, 0, null, this);
      }
   }

   protected void drawGuiContainerForegroundLayer(int i, int j) {
      String name = this.crucible.hasCustomInventoryName() ? this.crucible.getInventoryName() : I18n.format(this.crucible.getInventoryName(), new Object[0]);
      this.fontRendererObj.drawString(name, this.xSize / 2 - this.fontRendererObj.getStringWidth(name) / 2, 6, 16777215);
      this.fontRendererObj.drawString(I18n.format("container.inventory", new Object[0]), 8, this.ySize - 96 + 2, 4210752);
   }

   protected void drawGuiContainerBackgroundLayer(float p_146976_1_, int p_146976_2_, int p_146976_3_) {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
      this.drawTexturedModalRect(this.guiLeft, this.guiTop, 0, 0, this.xSize, this.ySize);
      int pGauge = this.crucible.progress * 33 / TileEntityCrucible.processTime;
      if (pGauge > 0) {
         this.drawTexturedModalRect(this.guiLeft + 126, this.guiTop + 82, 176, 0, pGauge, 5);
      }

      int hGauge = this.crucible.heat * 33 / TileEntityCrucible.maxHeat;
      if (hGauge > 0) {
         this.drawTexturedModalRect(this.guiLeft + 126, this.guiTop + 91, 176, 5, hGauge, 5);
      }

      GenericRecipe recipe = CrucibleRecipes.INSTANCE.recipeNameMap.get(this.crucible.recipe);
      this.renderItem(recipe != null ? recipe.getIcon() : TEMPLATE_FOLDER, 107, 81);
      Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
      if (!this.crucible.recipeStack.isEmpty()) {
         this.drawStack(this.crucible.recipeStack, TileEntityCrucible.recipeZCapacity, 62, 97);
      }

      if (!this.crucible.wasteStack.isEmpty()) {
         this.drawStack(this.crucible.wasteStack, TileEntityCrucible.wasteZCapacity, 17, 97);
      }
   }

   protected void drawStackInfo(List<Mats.MaterialStack> stack, int mouseX, int mouseY, int x, int y) {
      List<String> list = new ArrayList<>();
      if (stack.isEmpty()) {
         list.add(EnumChatFormatting.RED + "Empty");
      }

      for (Mats.MaterialStack sta : stack) {
         list.add(
            EnumChatFormatting.YELLOW + I18nUtil.resolveKey(sta.material.getUnlocalizedName()) + ": " + Mats.formatAmount(sta.amount, Keyboard.isKeyDown(42))
         );
      }

      this.drawCustomInfoStat(mouseX, mouseY, this.guiLeft + x, this.guiTop + y, 36, 81, mouseX, mouseY, list);
   }

   protected void drawStack(List<Mats.MaterialStack> stack, int capacity, int x, int y) {
      if (!stack.isEmpty()) {
         int lastHeight = 0;
         int lastQuant = 0;
         GL11.glBlendFunc(770, 1);

         for (Mats.MaterialStack sta : stack) {
            int targetHeight = (lastQuant + sta.amount) * 79 / capacity;
            if (lastHeight != targetHeight) {
               int offset = sta.material.smeltable == NTMMaterial.SmeltingBehavior.ADDITIVE ? 34 : 0;
               int hex = sta.material.moltenColor;
               Color color = new Color(hex);
               GL11.glColor3f(color.getRed() / 255.0F, color.getGreen() / 255.0F, color.getBlue() / 255.0F);
               this.drawTexturedModalRect(this.guiLeft + x, this.guiTop + y - targetHeight, 176 + offset, 89 - targetHeight, 34, targetHeight - lastHeight);
               GL11.glEnable(3042);
               GL11.glColor4f(1.0F, 1.0F, 1.0F, 0.3F);
               this.drawTexturedModalRect(this.guiLeft + x, this.guiTop + y - targetHeight, 176 + offset, 89 - targetHeight, 34, targetHeight - lastHeight);
               GL11.glDisable(3042);
               lastQuant += sta.amount;
               lastHeight = targetHeight;
            }
         }

         OpenGlHelper.glBlendFunc(770, 771, 1, 0);
         GL11.glColor3f(255.0F, 255.0F, 255.0F);
      }
   }
}

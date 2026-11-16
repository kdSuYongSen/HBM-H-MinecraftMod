package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerMachinePlasmaForge;
import com.hbm.inventory.gui.element.GUIElements;
import com.hbm.inventory.recipes.PlasmaForgeRecipe;
import com.hbm.inventory.recipes.PlasmaForgeRecipes;
import com.hbm.inventory.recipes.loader.GenericRecipe;
import com.hbm.items.machine.ItemBlueprints;
import com.hbm.tileentity.machine.fusion.TileEntityFusionPlasmaForge;
import com.hbm.util.BobMathUtil;
import com.hbm.util.i18n.I18nUtil;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class GUIMachinePlasmaForge extends GuiInfoContainer {
   private static ResourceLocation texture = new ResourceLocation("hbm:textures/gui/reactors/gui_fusion_plasmaforge.png");
   private TileEntityFusionPlasmaForge forge;

   public GUIMachinePlasmaForge(InventoryPlayer invPlayer, TileEntityFusionPlasmaForge tedf) {
      super(new ContainerMachinePlasmaForge(invPlayer, tedf));
      this.forge = tedf;
      this.xSize = 176;
      this.ySize = 244;
   }

   public void drawScreen(int mouseX, int mouseY, float f) {
      super.drawScreen(mouseX, mouseY, f);
      this.forge.inputTank.renderTankInfo(this, mouseX, mouseY, this.guiLeft + 80, this.guiTop + 18, 16, 52);
      this.drawElectricityInfo(this, mouseX, mouseY, this.guiLeft + 152, this.guiTop + 18, 16, 62, this.forge.power, this.forge.maxPower);
      if (this.guiLeft + 7 <= mouseX && this.guiLeft + 7 + 18 > mouseX && this.guiTop + 80 < mouseY && this.guiTop + 80 + 18 >= mouseY) {
         if (this.forge.plasmaModule.getRecipeName() != null && PlasmaForgeRecipes.INSTANCE.recipeNameMap.containsKey(this.forge.plasmaModule.getRecipeName())) {
            GenericRecipe recipe = this.forge.plasmaModule.getRecipe();
            GUIElements.drawHoveringTextRecipe(recipe.print(), mouseX, mouseY, this.fontRendererObj, itemRender, this.width, this.height);
         } else {
            this.drawCreativeTabHoveringText(EnumChatFormatting.YELLOW + I18nUtil.resolveKey("gui.recipe.setRecipe"), mouseX, mouseY);
         }
      }

      PlasmaForgeRecipe recipe = (PlasmaForgeRecipe)this.forge.plasmaModule.getRecipe();
      if (recipe != null) {
         this.drawCustomInfoStat(
            mouseX,
            mouseY,
            this.guiLeft + 25,
            this.guiTop + 115,
            18,
            18,
            mouseX,
            mouseY,
            new String[]{
               EnumChatFormatting.GREEN
                  + "-> "
                  + EnumChatFormatting.RESET
                  + BobMathUtil.getShortNumber(this.forge.plasmaEnergySync)
                  + "TU / "
                  + BobMathUtil.getShortNumber(recipe.ignitionTemp)
                  + "TU"
            }
         );
      } else {
         this.drawCustomInfoStat(mouseX, mouseY, this.guiLeft + 25, this.guiTop + 115, 18, 18, mouseX, mouseY, new String[]{"0TU / 0TU"});
      }

      if (this.isMouseOverSlot(this.inventorySlots.getSlot(2), mouseX, mouseY)
         && this.forge.slots[2] == null
         && this.mc.thePlayer.inventory.getItemStack() == null) {
         List<ItemStack> list = new ArrayList<>();
         TileEntityFusionPlasmaForge.boosters.forEach(pair -> list.addAll(pair.getKey().extractForNEI()));
         List<Object[]> lines = new ArrayList<>();
         ItemStack selected = list.get(0);
         if (list.size() > 1) {
            int cycle = (int)(System.currentTimeMillis() % (1000 * list.size()) / 1000L);
            selected = list.get(cycle).copy();
            selected.stackSize = 0;
            list.set(cycle, selected);
         }

         lines.add(new Object[]{"Booster Isotope:"});
         if (list.size() < 10) {
            lines.add(list.toArray());
         } else if (list.size() < 24) {
            lines.add(list.subList(0, list.size() / 2).toArray());
            lines.add(list.subList(list.size() / 2, list.size()).toArray());
         } else {
            int bound0 = (int)Math.ceil(list.size() / 3.0);
            int bound1 = (int)Math.ceil(list.size() / 3.0 * 2.0);
            lines.add(list.subList(0, bound0).toArray());
            lines.add(list.subList(bound0, bound1).toArray());
            lines.add(list.subList(bound1, list.size()).toArray());
         }

         lines.add(new Object[]{I18nUtil.resolveKey(selected.getDisplayName())});
         this.drawStackText(lines, mouseX, mouseY, this.fontRendererObj);
      }
   }

   protected void mouseClicked(int x, int y, int button) {
      super.mouseClicked(x, y, button);
      if (this.checkClick(x, y, 7, 80, 18, 18)) {
         GUIScreenRecipeSelector.openSelector(
            PlasmaForgeRecipes.INSTANCE, this.forge, this.forge.plasmaModule.getRecipeName(), 0, ItemBlueprints.grabPool(this.forge.slots[1]), this
         );
      }
   }

   protected void drawGuiContainerForegroundLayer(int i, int j) {
      String name = this.forge.hasCustomInventoryName() ? this.forge.getInventoryName() : I18n.format(this.forge.getInventoryName(), new Object[0]);
      this.fontRendererObj.drawString(name, 70 - this.fontRendererObj.getStringWidth(name) / 2, 6, 4210752);
      this.fontRendererObj.drawString(I18n.format("container.inventory", new Object[0]), 8, this.ySize - 96 + 2, 4210752);
   }

   protected void drawGuiContainerBackgroundLayer(float p_146976_1_, int p_146976_2_, int p_146976_3_) {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
      this.drawTexturedModalRect(this.guiLeft, this.guiTop, 0, 0, this.xSize, this.ySize);
      int p = (int)(this.forge.power * 62L / this.forge.maxPower);
      this.drawTexturedModalRect(this.guiLeft + 152, this.guiTop + 80 - p, 176, 62 - p, 16, p);
      if (this.forge.plasmaModule.progress > 0.0) {
         int j = (int)Math.ceil(70.0 * this.forge.plasmaModule.progress);
         this.drawTexturedModalRect(this.guiLeft + 62, this.guiTop + 81, 176, 62, j, 16);
      }

      PlasmaForgeRecipe recipe = (PlasmaForgeRecipe)this.forge.plasmaModule.getRecipe();
      if (this.forge.didProcess) {
         this.drawTexturedModalRect(this.guiLeft + 51, this.guiTop + 76, 195, 0, 3, 6);
      } else if (recipe != null) {
         this.drawTexturedModalRect(this.guiLeft + 51, this.guiTop + 76, 192, 0, 3, 6);
      }

      if (this.forge.didProcess) {
         this.drawTexturedModalRect(this.guiLeft + 56, this.guiTop + 76, 195, 0, 3, 6);
      } else if (recipe != null && this.forge.power >= recipe.power) {
         this.drawTexturedModalRect(this.guiLeft + 56, this.guiTop + 76, 192, 0, 3, 6);
      }

      double inputGauge = recipe == null ? 0.0 : Math.min((double)this.forge.plasmaEnergySync / recipe.ignitionTemp, 1.5) / 1.5;
      double boosterGauge = this.forge.maxBooster <= 0 ? 0.0 : (double)this.forge.booster / this.forge.maxBooster;
      GUIElements.drawSmoothGauge(this.guiLeft + 34, this.guiTop + 124, this.zLevel, inputGauge, 5.0, 2.0, 1.0, 10485760);
      GUIElements.drawSmoothGauge(this.guiLeft + 70, this.guiTop + 124, this.zLevel, boosterGauge, 5.0, 2.0, 1.0, 10485760);
      this.renderItem(recipe != null ? recipe.getIcon() : TEMPLATE_FOLDER, 8, 81);
      if (recipe != null && recipe.inputItem != null) {
         for (int i = 0; i < recipe.inputItem.length; i++) {
            Slot slot = (Slot)this.inventorySlots.inventorySlots.get(this.forge.plasmaModule.inputSlots[i]);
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
            Slot slot = (Slot)this.inventorySlots.inventorySlots.get(this.forge.plasmaModule.inputSlots[ix]);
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

      this.forge.inputTank.renderTank(this.guiLeft + 80, this.guiTop + 70, this.zLevel, 16, 52);
   }
}

package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerFusionTorus;
import com.hbm.inventory.gui.element.GUIElements;
import com.hbm.inventory.recipes.FusionRecipe;
import com.hbm.inventory.recipes.FusionRecipes;
import com.hbm.items.machine.ItemBlueprints;
import com.hbm.tileentity.machine.fusion.TileEntityFusionTorus;
import com.hbm.util.BobMathUtil;
import com.hbm.util.i18n.I18nUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.ResourceLocation;

public class GUIFusionTorus extends GuiInfoContainer {
   private static ResourceLocation texture = new ResourceLocation("hbm:textures/gui/reactors/gui_fusion_torus.png");
   private TileEntityFusionTorus torus;

   public GUIFusionTorus(InventoryPlayer invPlayer, TileEntityFusionTorus torus) {
      super(new ContainerFusionTorus(invPlayer, torus));
      this.torus = torus;
      this.xSize = 230;
      this.ySize = 244;
   }

   public void drawScreen(int mouseX, int mouseY, float interp) {
      super.drawScreen(mouseX, mouseY, interp);
      this.drawElectricityInfo(this, mouseX, mouseY, this.guiLeft + 8, this.guiTop + 18, 16, 62, this.torus.power, this.torus.getMaxPower());
      this.torus.tanks[0].renderTankInfo(this, mouseX, mouseY, this.guiLeft + 44, this.guiTop + 18, 16, 52);
      this.torus.tanks[1].renderTankInfo(this, mouseX, mouseY, this.guiLeft + 62, this.guiTop + 18, 16, 52);
      this.torus.tanks[2].renderTankInfo(this, mouseX, mouseY, this.guiLeft + 80, this.guiTop + 18, 16, 52);
      this.torus.tanks[3].renderTankInfo(this, mouseX, mouseY, this.guiLeft + 152, this.guiTop + 18, 16, 52);
      this.torus.coolantTanks[0].renderTankInfo(this, mouseX, mouseY, this.guiLeft + 188, this.guiTop + 46, 16, 52);
      this.torus.coolantTanks[1].renderTankInfo(this, mouseX, mouseY, this.guiLeft + 206, this.guiTop + 46, 16, 52);
      FusionRecipe recipe = (FusionRecipe)this.torus.fusionModule.getRecipe();
      if (recipe != null) {
         this.drawCustomInfoStat(
            mouseX,
            mouseY,
            this.guiLeft + 43,
            this.guiTop + 115,
            18,
            18,
            mouseX,
            mouseY,
            new String[]{
               EnumChatFormatting.GREEN
                  + "-> "
                  + EnumChatFormatting.RESET
                  + BobMathUtil.getShortNumber(this.torus.klystronEnergy)
                  + "KyU / "
                  + BobMathUtil.getShortNumber(recipe.ignitionTemp)
                  + "KyU"
            }
         );
         this.drawCustomInfoStat(
            mouseX,
            mouseY,
            this.guiLeft + 79,
            this.guiTop + 115,
            18,
            18,
            mouseX,
            mouseY,
            new String[]{
               EnumChatFormatting.RED
                  + "<- "
                  + EnumChatFormatting.RESET
                  + BobMathUtil.getShortNumber(this.torus.plasmaEnergy)
                  + "TU / "
                  + BobMathUtil.getShortNumber(recipe.outputTemp)
                  + "TU"
            }
         );
         String[] lines = new String[recipe.inputFluid.length];

         for (int i = 0; i < lines.length; i++) {
            int consumption = (int)Math.ceil(recipe.inputFluid[i].fill * this.torus.fuelConsumption);
            lines[i] = EnumChatFormatting.GREEN + "-> " + EnumChatFormatting.RESET + consumption + "mB/t " + recipe.inputFluid[i].type.getLocalizedName();
         }

         this.drawCustomInfoStat(mouseX, mouseY, this.guiLeft + 115, this.guiTop + 115, 18, 18, mouseX, mouseY, lines);
      } else {
         this.drawCustomInfoStat(mouseX, mouseY, this.guiLeft + 43, this.guiTop + 115, 18, 18, mouseX, mouseY, new String[]{"0KyU / 0KyU"});
         this.drawCustomInfoStat(mouseX, mouseY, this.guiLeft + 79, this.guiTop + 115, 18, 18, mouseX, mouseY, new String[]{"0TU / 0TU"});
      }

      if (this.guiLeft + 43 <= mouseX && this.guiLeft + 43 + 18 > mouseX && this.guiTop + 80 < mouseY && this.guiTop + 80 + 18 >= mouseY) {
         if (recipe != null) {
            GUIElements.drawHoveringTextRecipe(recipe.print(), mouseX, mouseY, this.fontRendererObj, itemRender, this.width, this.height);
         } else {
            this.drawCreativeTabHoveringText(EnumChatFormatting.YELLOW + I18nUtil.resolveKey("gui.recipe.setRecipe"), mouseX, mouseY);
         }
      }
   }

   protected void mouseClicked(int x, int y, int button) {
      super.mouseClicked(x, y, button);
      if (this.checkClick(x, y, 43, 80, 18, 18)) {
         GUIScreenRecipeSelector.openSelector(
            FusionRecipes.INSTANCE, this.torus, this.torus.fusionModule.getRecipeName(), 0, ItemBlueprints.grabPool(this.torus.slots[1]), this
         );
      }
   }

   protected void drawGuiContainerForegroundLayer(int i, int j) {
      String name = this.torus.hasCustomInventoryName() ? this.torus.getInventoryName() : I18n.format(this.torus.getInventoryName(), new Object[0]);
      this.fontRendererObj.drawString(name, 106 - this.fontRendererObj.getStringWidth(name) / 2, 6, 4210752);
      this.fontRendererObj.drawString(I18n.format("container.inventory", new Object[0]), 35, this.ySize - 93, 4210752);
      this.fontRendererObj.drawString(EnumChatFormatting.AQUA + "/123K", 190, 32, 4210752);
      int heat = (int)Math.ceil(this.torus.temperature);
      String label = (heat > 123 ? EnumChatFormatting.RED : EnumChatFormatting.AQUA) + "" + heat + "K";
      this.fontRendererObj.drawString(label, 220 - this.fontRendererObj.getStringWidth(label), 22, 4210752);
   }

   protected void drawGuiContainerBackgroundLayer(float interp, int x, int y) {
      Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
      this.drawTexturedModalRect(this.guiLeft, this.guiTop, 0, 0, this.xSize, this.ySize);
      int p = (int)(this.torus.power * 62L / this.torus.getMaxPower());
      this.drawTexturedModalRect(this.guiLeft + 8, this.guiTop + 80 - p, 230, 62 - p, 16, p);
      if (this.torus.fusionModule.progress > 0.0) {
         int j = (int)Math.ceil(70.0 * this.torus.fusionModule.progress);
         this.drawTexturedModalRect(this.guiLeft + 98, this.guiTop + 81, 0, 244, j, 6);
      }

      if (this.torus.fusionModule.bonus > 0.0) {
         int j = (int)Math.min(Math.ceil(70.0 * this.torus.fusionModule.bonus), 70.0);
         this.drawTexturedModalRect(this.guiLeft + 98, this.guiTop + 91, 0, 250, j, 6);
      }

      FusionRecipe recipe = (FusionRecipe)this.torus.fusionModule.getRecipe();
      if (recipe != null && this.torus.power >= recipe.power) {
         this.drawTexturedModalRect(this.guiLeft + 160, this.guiTop + 115, 246, 14, 8, 8);
      }

      int heat = (int)Math.ceil(this.torus.temperature);
      if (heat <= 123) {
         this.drawTexturedModalRect(this.guiLeft + 170, this.guiTop + 115, 246, 14, 8, 8);
      }

      if (this.torus.didProcess) {
         this.drawTexturedModalRect(this.guiLeft + 180, this.guiTop + 115, 246, 14, 8, 8);
      }

      if (this.torus.didProcess) {
         this.drawTexturedModalRect(this.guiLeft + 87, this.guiTop + 76, 249, 0, 3, 6);
      } else if (recipe != null) {
         this.drawTexturedModalRect(this.guiLeft + 87, this.guiTop + 76, 246, 0, 3, 6);
      }

      if (this.torus.didProcess) {
         this.drawTexturedModalRect(this.guiLeft + 92, this.guiTop + 76, 249, 0, 3, 6);
      } else if (recipe != null && this.torus.power >= this.torus.power) {
         this.drawTexturedModalRect(this.guiLeft + 92, this.guiTop + 76, 246, 0, 3, 6);
      }

      double inputGauge = recipe == null ? 0.0 : Math.min((double)this.torus.klystronEnergy / recipe.ignitionTemp, 1.5) / 1.5;
      double outputGauge = recipe == null ? 0.0 : Math.min((double)this.torus.plasmaEnergy / recipe.outputTemp, 1.0);
      GUIElements.drawSmoothGauge(this.guiLeft + 52, this.guiTop + 124, this.zLevel, inputGauge, 5.0, 2.0, 1.0, 10485760);
      GUIElements.drawSmoothGauge(this.guiLeft + 88, this.guiTop + 124, this.zLevel, outputGauge, 5.0, 2.0, 1.0, 10485760);
      GUIElements.drawSmoothGauge(this.guiLeft + 124, this.guiTop + 124, this.zLevel, this.torus.fuelConsumption, 5.0, 2.0, 1.0, 10485760);
      this.renderItem(recipe != null ? recipe.getIcon() : TEMPLATE_FOLDER, 44, 81);
      this.torus.tanks[0].renderTank(this.guiLeft + 44, this.guiTop + 70, this.zLevel, 16, 52);
      this.torus.tanks[1].renderTank(this.guiLeft + 62, this.guiTop + 70, this.zLevel, 16, 52);
      this.torus.tanks[2].renderTank(this.guiLeft + 80, this.guiTop + 70, this.zLevel, 16, 52);
      this.torus.tanks[3].renderTank(this.guiLeft + 152, this.guiTop + 70, this.zLevel, 16, 52);
      this.torus.coolantTanks[0].renderTank(this.guiLeft + 188, this.guiTop + 98, this.zLevel, 16, 52);
      this.torus.coolantTanks[1].renderTank(this.guiLeft + 206, this.guiTop + 98, this.zLevel, 16, 52);
   }
}

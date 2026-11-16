package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerRBMKRod;
import com.hbm.items.machine.ItemRBMKRod;
import com.hbm.tileentity.machine.rbmk.TileEntityRBMKRod;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class GUIRBMKRod extends GuiInfoContainer {
   private static ResourceLocation texture = new ResourceLocation("hbm:textures/gui/reactors/gui_rbmk_element.png");
   private TileEntityRBMKRod rod;

   public GUIRBMKRod(InventoryPlayer invPlayer, TileEntityRBMKRod tedf) {
      super(new ContainerRBMKRod(invPlayer, tedf));
      this.rod = tedf;
      this.xSize = 176;
      this.ySize = 186;
   }

   public void drawScreen(int mouseX, int mouseY, float f) {
      super.drawScreen(mouseX, mouseY, f);
      if (!this.rod.coldEnoughForAutoloader()) {
         this.drawCustomInfoStat(
            mouseX,
            mouseY,
            this.guiLeft - 16,
            this.guiTop + 20,
            16,
            16,
            this.guiLeft - 8,
            this.guiTop + 20 + 16,
            new String[]{"Fuel skin temperature has exceeded 1,000\u00b0C,", "autoloaders can no longer cycle fuel!"}
         );
      }

      if (!this.rod.coldEnoughForManual()) {
         this.drawCustomInfoStat(
            mouseX,
            mouseY,
            this.guiLeft - 16,
            this.guiTop + 36,
            16,
            16,
            this.guiLeft - 8,
            this.guiTop + 36 + 16,
            new String[]{"Fuel skin temperature has exceeded 200\u00b0C,", "fuel can no longer be removed by hand!"}
         );
      }
   }

   protected void drawGuiContainerForegroundLayer(int i, int j) {
      String name = this.rod.hasCustomInventoryName() ? this.rod.getInventoryName() : I18n.format(this.rod.getInventoryName(), new Object[0]);
      this.fontRendererObj.drawString(name, this.xSize / 2 - this.fontRendererObj.getStringWidth(name) / 2, 6, 4210752);
      this.fontRendererObj.drawString(I18n.format("container.inventory", new Object[0]), 8, this.ySize - 96 + 2, 4210752);
   }

   protected void drawGuiContainerBackgroundLayer(float p_146976_1_, int p_146976_2_, int p_146976_3_) {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
      this.drawTexturedModalRect(this.guiLeft, this.guiTop, 0, 0, this.xSize, this.ySize);
      if (this.rod.slots[0] != null && this.rod.slots[0].getItem() instanceof ItemRBMKRod) {
         this.drawTexturedModalRect(this.guiLeft + 34, this.guiTop + 21, 176, 0, 18, 67);
         double depletion = 1.0 - ItemRBMKRod.getEnrichment(this.rod.slots[0]);
         int d = (int)(depletion * 67.0);
         this.drawTexturedModalRect(this.guiLeft + 34, this.guiTop + 21, 194, 0, 18, d);
         double xenon = ItemRBMKRod.getPoisonLevel(this.rod.slots[0]);
         int x = (int)(xenon * 58.0);
         this.drawTexturedModalRect(this.guiLeft + 126, this.guiTop + 82 - x, 212, 58 - x, 14, x);
      }

      if (!this.rod.coldEnoughForAutoloader()) {
         this.drawInfoPanel(this.guiLeft - 16, this.guiTop + 20, 16, 16, 6);
      }

      if (!this.rod.coldEnoughForManual()) {
         this.drawInfoPanel(this.guiLeft - 16, this.guiTop + 36, 16, 16, 7);
      }
   }
}

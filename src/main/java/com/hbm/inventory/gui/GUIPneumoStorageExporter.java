package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerPneumoStorageExporter;
import com.hbm.tileentity.network.pneumatic.TileEntityPneumoStorageExporter;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class GUIPneumoStorageExporter extends GuiInfoContainer {
   private static ResourceLocation texture = new ResourceLocation("hbm:textures/gui/storage/gui_pneumatic_exporter.png");
   private TileEntityPneumoStorageExporter importer;

   public GUIPneumoStorageExporter(InventoryPlayer invPlayer, TileEntityPneumoStorageExporter importer) {
      super(new ContainerPneumoStorageExporter(invPlayer, importer));
      this.importer = importer;
      this.xSize = 176;
      this.ySize = 185;
   }

   public void drawScreen(int x, int y, float interp) {
      super.drawScreen(x, y, interp);
      this.drawCustomInfoStat(
         x,
         y,
         this.guiLeft + 142,
         this.guiTop + 16,
         18,
         18,
         x,
         y,
         new String[]{"Request mode: " + EnumChatFormatting.YELLOW + (this.importer.continuousRequest ? "Continuous" : "By request")}
      );
      this.drawCustomInfoStat(
         x,
         y,
         this.guiLeft + 142,
         this.guiTop + 34,
         18,
         18,
         x,
         y,
         new String[]{
            "Request type: "
               + EnumChatFormatting.YELLOW
               + (this.importer.requestMode == 0 ? "As much as possible" : (this.importer.requestMode == 1 ? "Only full stacks" : "Only full requests"))
         }
      );
      if (this.importer.rorConfiguredMode) {
         String[] label = new String[10];
         label[0] = "Filter type: " + EnumChatFormatting.YELLOW + "RoR configured";

         for (int i = 0; i < 9; i++) {
            boolean hasFilter = this.importer.rorFilters[i][0] != 0 && this.importer.rorFilters[i][2] > 0;
            label[i + 1] = "Slot "
               + (i + 1)
               + ": "
               + (
                  !hasFilter
                     ? "None"
                     : "Item #" + this.importer.rorFilters[i][0] + " with Meta " + this.importer.rorFilters[i][1] + " x" + this.importer.rorFilters[i][2]
               );
         }

         this.drawCustomInfoStat(x, y, this.guiLeft + 142, this.guiTop + 52, 18, 18, x, y, label);
      } else {
         this.drawCustomInfoStat(
            x, y, this.guiLeft + 142, this.guiTop + 52, 18, 18, x, y, new String[]{"Filter type: " + EnumChatFormatting.YELLOW + "Manually configured"}
         );
      }
   }

   protected void mouseClicked(int x, int y, int i) {
      super.mouseClicked(x, y, i);
      this.clickSendFlag(this.importer, x, y, 142, 16, 18, 18, "continuous");
      this.clickSendFlag(this.importer, x, y, 142, 34, 18, 18, "request");
      this.clickSendFlag(this.importer, x, y, 142, 52, 18, 18, "ror");
   }

   protected void drawGuiContainerForegroundLayer(int i, int j) {
      String name = this.importer.hasCustomInventoryName() ? this.importer.getInventoryName() : I18n.format(this.importer.getInventoryName(), new Object[0]);
      this.fontRendererObj.drawString(name, this.xSize / 2 - this.fontRendererObj.getStringWidth(name) / 2, 5, 4210752);
      this.fontRendererObj.drawString(I18n.format("container.inventory", new Object[0]), 8, this.ySize - 96 + 2, 4210752);
   }

   protected void drawGuiContainerBackgroundLayer(float p_146976_1_, int p_146976_2_, int p_146976_3_) {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
      this.drawTexturedModalRect(this.guiLeft, this.guiTop, 0, 0, this.xSize, this.ySize);
      if (this.importer.rorConfiguredMode) {
         this.drawTexturedModalRect(this.guiLeft + 142, this.guiTop + 52, this.xSize, 18, 18, 18);
         this.drawTexturedModalRect(this.guiLeft + 14, this.guiTop + 14, 77, 14, 58, 58);
      }

      if (!this.importer.continuousRequest) {
         this.drawTexturedModalRect(this.guiLeft + 142, this.guiTop + 16, this.xSize, 0, 18, 18);
      }

      if (this.importer.requestMode == 1) {
         this.drawTexturedModalRect(this.guiLeft + 142, this.guiTop + 34, this.xSize + 18, 0, 18, 18);
      }

      if (this.importer.requestMode == 2) {
         this.drawTexturedModalRect(this.guiLeft + 142, this.guiTop + 34, this.xSize + 18, 18, 18, 18);
      }
   }
}

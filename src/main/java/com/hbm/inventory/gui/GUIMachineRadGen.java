package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerMachineRadGen;
import com.hbm.tileentity.machine.TileEntityMachineRadGen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class GUIMachineRadGen extends GuiInfoContainer {
   private static ResourceLocation texture = new ResourceLocation("hbm:textures/gui/reactors/gui_radgen.png");
   private TileEntityMachineRadGen radgen;

   public GUIMachineRadGen(InventoryPlayer invPlayer, TileEntityMachineRadGen tedf) {
      super(new ContainerMachineRadGen(invPlayer, tedf));
      this.radgen = tedf;
      this.xSize = 176;
      this.ySize = 184;
   }

   public void drawScreen(int mouseX, int mouseY, float f) {
      super.drawScreen(mouseX, mouseY, f);
      this.drawElectricityInfo(this, mouseX, mouseY, this.guiLeft + 64, this.guiTop + 83, 48, 4, this.radgen.power, 1000000L);

      for (int i = 0; i < 12; i++) {
         if (this.radgen.maxProgress[i] > 0) {
            this.drawCustomInfo(
               this,
               mouseX,
               mouseY,
               this.guiLeft + 65,
               this.guiTop + 18 + i * 5,
               46,
               5,
               new String[]{
                  "Slot " + (i + 1) + ":",
                  this.radgen.production[i] + "HE/t for",
                  this.radgen.maxProgress[i]
                     - this.radgen.progress[i]
                     + " ticks ("
                     + (this.radgen.maxProgress[i] - this.radgen.progress[i]) * 100 / this.radgen.maxProgress[i]
                     + "%)"
               }
            );
         }
      }
   }

   protected void drawGuiContainerForegroundLayer(int i, int j) {
      String name = this.radgen.hasCustomInventoryName() ? this.radgen.getInventoryName() : I18n.format(this.radgen.getInventoryName(), new Object[0]);
      this.fontRendererObj.drawString(name, this.xSize / 2 - this.fontRendererObj.getStringWidth(name) / 2, 6, 4210752);
      this.fontRendererObj.drawString(I18n.format("container.inventory", new Object[0]), 8, this.ySize - 96 + 2, 4210752);
   }

   protected void drawGuiContainerBackgroundLayer(float p_146976_1_, int p_146976_2_, int p_146976_3_) {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
      this.drawTexturedModalRect(this.guiLeft, this.guiTop, 0, 0, this.xSize, this.ySize);

      for (int i = 0; i < 12; i++) {
         if (this.radgen.maxProgress[i] > 0) {
            int j = this.radgen.progress[i] * 44 / this.radgen.maxProgress[i];
            this.drawTexturedModalRect(this.guiLeft + 66, this.guiTop + 19 + i * 5, 176, 0, j, 3);
         }
      }

      int j = (int)(this.radgen.power * 48L / 1000000L);
      this.drawTexturedModalRect(this.guiLeft + 64, this.guiTop + 83, 176, 3, j, 4);
   }
}

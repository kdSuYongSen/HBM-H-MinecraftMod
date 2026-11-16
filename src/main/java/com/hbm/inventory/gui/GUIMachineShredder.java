package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerMachineShredder;
import com.hbm.tileentity.machine.TileEntityMachineShredder;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class GUIMachineShredder extends GuiInfoContainer {
   private static ResourceLocation texture = new ResourceLocation("hbm:textures/gui/processing/gui_shredder.png");
   private TileEntityMachineShredder diFurnace;

   public GUIMachineShredder(InventoryPlayer invPlayer, TileEntityMachineShredder tedf) {
      super(new ContainerMachineShredder(invPlayer, tedf));
      this.diFurnace = tedf;
      this.xSize = 176;
      this.ySize = 233;
   }

   public void drawScreen(int mouseX, int mouseY, float f) {
      super.drawScreen(mouseX, mouseY, f);
      this.drawElectricityInfo(this, mouseX, mouseY, this.guiLeft + 8, this.guiTop + 106 - 88, 16, 88, this.diFurnace.power, 10000L);
      boolean flag = false;
      if (this.diFurnace.getGearLeft() == 0 || this.diFurnace.getGearLeft() == 3) {
         flag = true;
      }

      if (this.diFurnace.getGearRight() == 0 || this.diFurnace.getGearRight() == 3) {
         flag = true;
      }

      if (flag) {
         String[] text = new String[]{"Error: Shredder blades are broken or missing!"};
         this.drawCustomInfoStat(mouseX, mouseY, this.guiLeft - 16, this.guiTop + 36, 16, 16, this.guiLeft - 8, this.guiTop + 36 + 16, text);
      }
   }

   protected void drawGuiContainerForegroundLayer(int i, int j) {
      String name = this.diFurnace.hasCustomInventoryName() ? this.diFurnace.getInventoryName() : I18n.format(this.diFurnace.getInventoryName(), new Object[0]);
      this.fontRendererObj.drawString(name, 106 - this.fontRendererObj.getStringWidth(name) / 2, 6, 4210752);
      this.fontRendererObj.drawString(I18n.format("container.inventory", new Object[0]), 8, this.ySize - 96 + 2, 4210752);
   }

   protected void drawGuiContainerBackgroundLayer(float p_146976_1_, int p_146976_2_, int p_146976_3_) {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
      this.drawTexturedModalRect(this.guiLeft, this.guiTop, 0, 0, this.xSize, this.ySize);
      if (this.diFurnace.power > 0L) {
         int i = (int)this.diFurnace.getPowerScaled(88L);
         this.drawTexturedModalRect(this.guiLeft + 8, this.guiTop + 106 - i, 176, 160 - i, 16, i);
      }

      int j1 = this.diFurnace.getDiFurnaceProgressScaled(34);
      this.drawTexturedModalRect(this.guiLeft + 63, this.guiTop + 89, 176, 54, j1 + 1, 18);
      boolean flag = false;
      if (this.diFurnace.getGearLeft() != 0) {
         int i = this.diFurnace.getGearLeft();
         if (i == 1) {
            this.drawTexturedModalRect(this.guiLeft + 43, this.guiTop + 71, 176, 0, 18, 18);
         }

         if (i == 2) {
            this.drawTexturedModalRect(this.guiLeft + 43, this.guiTop + 71, 176, 18, 18, 18);
         }

         if (i == 3) {
            this.drawTexturedModalRect(this.guiLeft + 43, this.guiTop + 71, 176, 36, 18, 18);
            flag = true;
         }
      } else {
         flag = true;
      }

      if (this.diFurnace.getGearRight() != 0) {
         int ix = this.diFurnace.getGearRight();
         if (ix == 1) {
            this.drawTexturedModalRect(this.guiLeft + 79, this.guiTop + 71, 194, 0, 18, 18);
         }

         if (ix == 2) {
            this.drawTexturedModalRect(this.guiLeft + 79, this.guiTop + 71, 194, 18, 18, 18);
         }

         if (ix == 3) {
            this.drawTexturedModalRect(this.guiLeft + 79, this.guiTop + 71, 194, 36, 18, 18);
            flag = true;
         }
      } else {
         flag = true;
      }

      if (flag) {
         this.drawInfoPanel(this.guiLeft - 16, this.guiTop + 36, 16, 16, 6);
      }
   }
}

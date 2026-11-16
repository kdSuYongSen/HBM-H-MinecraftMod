package com.hbm.inventory.gui;

import com.hbm.blocks.ModBlocks;
import com.hbm.inventory.container.ContainerElectricFurnace;
import com.hbm.tileentity.machine.TileEntityMachineElectricFurnace;
import com.hbm.util.i18n.I18nUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class GUIMachineElectricFurnace extends GuiInfoContainer {
   private static ResourceLocation texture = new ResourceLocation("hbm:textures/gui/processing/gui_electric_furnace.png");
   private TileEntityMachineElectricFurnace furnace;

   public GUIMachineElectricFurnace(InventoryPlayer invPlayer, TileEntityMachineElectricFurnace furnace) {
      super(new ContainerElectricFurnace(invPlayer, furnace));
      this.furnace = furnace;
      this.xSize = 176;
      this.ySize = 186;
   }

   public void drawScreen(int mouseX, int mouseY, float f) {
      super.drawScreen(mouseX, mouseY, f);
      this.drawElectricityInfo(this, mouseX, mouseY, this.guiLeft + 152, this.guiTop + 52 - 34, 16, 34, this.furnace.power, 100000L);
      String[] upgradeText = new String[]{
         I18nUtil.resolveKey("desc.gui.upgrade"), I18nUtil.resolveKey("desc.gui.upgrade.speed"), I18nUtil.resolveKey("desc.gui.upgrade.power")
      };
      this.drawCustomInfoStat(mouseX, mouseY, this.guiLeft + 115, this.guiTop + 19, 8, 8, mouseX, mouseY, upgradeText);
   }

   protected void drawGuiContainerForegroundLayer(int i, int j) {
      String name = this.furnace.hasCustomInventoryName() ? this.furnace.getInventoryName() : I18n.format(this.furnace.getInventoryName(), new Object[0]);
      this.fontRendererObj.drawString(name, 70 - this.fontRendererObj.getStringWidth(name) / 2, 6, 4210752);
      this.fontRendererObj.drawString(I18n.format("container.inventory", new Object[0]), 8, this.ySize - 96 + 2, 4210752);
   }

   protected void drawGuiContainerBackgroundLayer(float p_146976_1_, int p_146976_2_, int p_146976_3_) {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
      this.drawTexturedModalRect(this.guiLeft, this.guiTop, 0, 0, this.xSize, this.ySize);
      if (this.furnace.isInvalid()
         && this.furnace.getWorldObj().getTileEntity(this.furnace.xCoord, this.furnace.yCoord, this.furnace.zCoord) instanceof TileEntityMachineElectricFurnace
         )
       {
         this.furnace = (TileEntityMachineElectricFurnace)this.furnace
            .getWorldObj()
            .getTileEntity(this.furnace.xCoord, this.furnace.yCoord, this.furnace.zCoord);
      }

      if (this.furnace.hasPower()) {
         int p = (int)this.furnace.getPowerScaled(34L);
         this.drawTexturedModalRect(this.guiLeft + 152, this.guiTop + 52 - p, 176, 64 - p, 16, p);
      }

      if (this.furnace.getWorldObj().getBlock(this.furnace.xCoord, this.furnace.yCoord, this.furnace.zCoord) == ModBlocks.machine_electric_furnace_on) {
         this.drawTexturedModalRect(this.guiLeft + 45, this.guiTop + 20, 192, 12, 18, 16);
         this.drawTexturedModalRect(this.guiLeft + 46, this.guiTop + 47, 192, 28, 18, 16);
      }

      int p = this.furnace.getProgressScaled(28);
      this.drawTexturedModalRect(this.guiLeft + 43, this.guiTop + 36, 176, 0, p, 12);
      this.drawInfoPanel(this.guiLeft + 115, this.guiTop + 19, 8, 8, 8);
   }
}

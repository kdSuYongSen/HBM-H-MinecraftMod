package com.hbm.inventory.gui;

import com.hbm.inventory.SlotPattern;
import com.hbm.inventory.container.ContainerMachineCustom;
import com.hbm.inventory.gui.element.GUIElements;
import com.hbm.main.MainRegistry;
import com.hbm.module.ModulePatternMatcher;
import com.hbm.tileentity.machine.TileEntityCustomMachine;
import java.util.Arrays;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Slot;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class GUIMachineCustom extends GuiInfoContainer {
   private static ResourceLocation texture = new ResourceLocation("hbm:textures/gui/processing/gui_custom.png");
   private TileEntityCustomMachine custom;

   public GUIMachineCustom(InventoryPlayer invPlayer, TileEntityCustomMachine tedf) {
      super(new ContainerMachineCustom(invPlayer, tedf));
      this.custom = tedf;
      this.xSize = 176;
      this.ySize = 256;
   }

   public void drawScreen(int x, int y, float interp) {
      super.drawScreen(x, y, interp);
      this.drawElectricityInfo(this, x, y, this.guiLeft + 150, this.guiTop + 18, 16, 52, this.custom.power, this.custom.config.maxPower);
      if (this.custom.config.maxHeat > 0) {
         this.drawCustomInfoStat(
            x,
            y,
            this.guiLeft + 61,
            this.guiTop + 53,
            18,
            18,
            x,
            y,
            new String[]{"Heat:" + String.format(Locale.US, "%,d", this.custom.heat) + " / " + String.format(Locale.US, "%,d", this.custom.config.maxHeat)}
         );
      }

      if (this.mc.thePlayer.inventory.getItemStack() == null) {
         for (int i = 0; i < this.inventorySlots.inventorySlots.size(); i++) {
            Slot slot = (Slot)this.inventorySlots.inventorySlots.get(i);
            int tileIndex = slot.getSlotIndex();
            if (this.isMouseOverSlot(slot, x, y) && slot instanceof SlotPattern && this.custom.matcher.modes[tileIndex - 10] != null) {
               this.func_146283_a(
                  Arrays.asList(EnumChatFormatting.RED + "Right click to change", ModulePatternMatcher.getLabel(this.custom.matcher.modes[tileIndex - 10])),
                  x,
                  y - 30
               );
            }
         }
      }

      for (int ix = 0; ix < this.custom.inputTanks.length; ix++) {
         this.custom.inputTanks[ix].renderTankInfo(this, x, y, this.guiLeft + 8 + 18 * ix, this.guiTop + 18, 16, 34);
      }

      for (int ix = 0; ix < this.custom.outputTanks.length; ix++) {
         this.custom.outputTanks[ix].renderTankInfo(this, x, y, this.guiLeft + 78 + 18 * ix, this.guiTop + 18, 16, 34);
      }
   }

   protected void drawGuiContainerForegroundLayer(int i, int j) {
      String name = this.custom.getInventoryName();
      String localizedName = this.custom.config.localization.get(MainRegistry.proxy.getLanguageCode());
      if (localizedName != null) {
         name = localizedName;
      }

      this.fontRendererObj.drawString(name, 68 - this.fontRendererObj.getStringWidth(name) / 2, 6, 4210752);
      this.fontRendererObj.drawString(I18n.format("container.inventory", new Object[0]), 8, this.ySize - 96 + 2, 4210752);
      if (this.custom.config.fluxMode) {
         this.fontRendererObj.drawString("Flux:" + this.custom.flux, 83, 57, 589568);
      }
   }

   protected void drawGuiContainerBackgroundLayer(float interp, int x, int y) {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
      this.drawTexturedModalRect(this.guiLeft, this.guiTop, 0, 0, this.xSize, this.ySize);
      if (this.custom.config.fluxMode) {
         this.drawTexturedModalRect(this.guiLeft + 78, this.guiTop + 54, 192, 122, 51, 15);
      }

      if (this.custom.maxHeat > 0) {
         this.drawTexturedModalRect(this.guiLeft + 61, this.guiTop + 53, 236, 0, 18, 18);
         GUIElements.drawSmoothGauge(
            this.guiLeft + 70, this.guiTop + 62, this.zLevel, (double)this.custom.heat / this.custom.config.maxHeat, 5.0, 2.0, 1.0, 8323072
         );
      }

      int p = this.custom.progress * 90 / this.custom.maxProgress;
      this.drawTexturedModalRect(this.guiLeft + 78, this.guiTop + 119, 192, 0, Math.min(p, 44), 16);
      if (p > 44) {
         p -= 44;
         this.drawTexturedModalRect(this.guiLeft + 78 + 44, this.guiTop + 119, 192, 16, p, 16);
      }

      int e = (int)(this.custom.power * 52L / this.custom.config.maxPower);
      this.drawTexturedModalRect(this.guiLeft + 150, this.guiTop + 70 - e, 176, 52 - e, 16, e);

      for (int i = 0; i < 2; i++) {
         for (int j = 0; j < 3; j++) {
            int index = i * 3 + j;
            if (this.custom.config.itemInCount <= index) {
               this.drawTexturedModalRect(this.guiLeft + 7 + j * 18, this.guiTop + 71 + i * 18, 192 + j * 18, 86 + i * 18, 18, 18);
               this.drawTexturedModalRect(this.guiLeft + 7 + j * 18, this.guiTop + 107 + i * 18, 192 + j * 18, 86 + i * 18, 18, 18);
            }

            if (this.custom.config.itemOutCount <= index) {
               this.drawTexturedModalRect(this.guiLeft + 77 + j * 18, this.guiTop + 71 + i * 18, 192 + j * 18, 86 + i * 18, 18, 18);
            }
         }
      }

      for (int i = 0; i < 3; i++) {
         if (this.custom.config.fluidInCount <= i) {
            this.drawTexturedModalRect(this.guiLeft + 7 + i * 18, this.guiTop + 17, 192 + i * 18, 32, 18, 54);
         }

         if (this.custom.config.fluidOutCount <= i) {
            this.drawTexturedModalRect(this.guiLeft + 77 + i * 18, this.guiTop + 17, 192 + i * 18, 32, 18, 36);
         }
      }

      for (int i = 0; i < this.custom.inputTanks.length; i++) {
         this.custom.inputTanks[i].renderTank(this.guiLeft + 8 + 18 * i, this.guiTop + 52, this.zLevel, 16, 34);
      }

      for (int i = 0; i < this.custom.outputTanks.length; i++) {
         this.custom.outputTanks[i].renderTank(this.guiLeft + 78 + 18 * i, this.guiTop + 52, this.zLevel, 16, 34);
      }
   }
}

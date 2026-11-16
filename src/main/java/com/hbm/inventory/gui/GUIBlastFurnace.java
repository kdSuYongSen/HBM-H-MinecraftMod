package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerBlastFurnace;
import com.hbm.inventory.gui.element.GUIElements;
import com.hbm.tileentity.machine.TileEntityMachineBlastFurnace;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Slot;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class GUIBlastFurnace extends GuiInfoContainer {
   private static ResourceLocation texture = new ResourceLocation("hbm:textures/gui/processing/gui_blast_furnace.png");
   private TileEntityMachineBlastFurnace furnace;

   public GUIBlastFurnace(InventoryPlayer invPlayer, TileEntityMachineBlastFurnace tedf) {
      super(new ContainerBlastFurnace(invPlayer, tedf));
      this.furnace = tedf;
      this.xSize = 176;
      this.ySize = 222;
   }

   public void drawScreen(int x, int y, float interp) {
      super.drawScreen(x, y, interp);
      if (this.mc.thePlayer.inventory.getItemStack() == null) {
         Slot slot = (Slot)this.inventorySlots.inventorySlots.get(0);
         if (this.isMouseOverSlot(slot, x, y) && !slot.getHasStack()) {
            List<String> bonuses = this.furnace.burnModule.getHeatDesc();
            if (!bonuses.isEmpty()) {
               this.func_146283_a(bonuses, x, y);
            }
         }
      }

      String label = "Speed: " + (int)(this.furnace.speed * 100.0F) + "%";
      this.drawCustomInfoStat(x, y, this.guiLeft + 79, this.guiTop + 62, 18, 18, x, y, new String[]{label});
      this.furnace.tanks[0].renderTankInfo(this, x, y, this.guiLeft + 25, this.guiTop + 71, 18, 18);
      this.furnace.tanks[1].renderTankInfo(this, x, y, this.guiLeft + 25, this.guiTop + 17, 18, 18);
   }

   protected void drawGuiContainerForegroundLayer(int i, int j) {
      String name = this.furnace.hasCustomInventoryName() ? this.furnace.getInventoryName() : I18n.format(this.furnace.getInventoryName(), new Object[0]);
      this.fontRendererObj.drawString(name, this.xSize / 2 - this.fontRendererObj.getStringWidth(name) / 2, 6, 4210752);
      this.fontRendererObj.drawString(I18n.format("container.inventory", new Object[0]), 8, this.ySize - 96 + 2, 4210752);
   }

   protected void drawGuiContainerBackgroundLayer(float p_146976_1_, int p_146976_2_, int p_146976_3_) {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
      this.drawTexturedModalRect(this.guiLeft, this.guiTop, 0, 0, this.xSize, this.ySize);
      int fuel = (int)Math.round(this.furnace.fuel * 26.0 / 38400.0);
      int prog = (int)Math.round(this.furnace.progress * (88.0 - fuel));
      this.drawTexturedModalRect(this.guiLeft + 62, this.guiTop + 106 - prog - fuel, 176, 102 - prog - fuel, 56, prog);
      this.drawTexturedModalRect(this.guiLeft + 62, this.guiTop + 106 - fuel, 176, 128 - fuel, 56, fuel);
      if (this.furnace.isProgressing) {
         this.drawTexturedModalRect(this.guiLeft + 81, this.guiTop + 64, 176, 0, 14, 14);
      }

      GUIElements.drawSmoothGauge(
         this.guiLeft + 34, this.guiTop + 80, this.zLevel, (double)this.furnace.tanks[0].getFill() / this.furnace.tanks[0].getMaxFill(), 5.0, 2.0, 1.0, 8388608
      );
      GUIElements.drawSmoothGauge(
         this.guiLeft + 34, this.guiTop + 26, this.zLevel, (double)this.furnace.tanks[1].getFill() / this.furnace.tanks[1].getMaxFill(), 5.0, 2.0, 1.0, 8388608
      );
   }
}

package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerFirebox;
import com.hbm.tileentity.machine.TileEntityFireboxBase;
import com.hbm.tileentity.machine.TileEntityHeaterOven;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Slot;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class GUIFirebox extends GuiInfoContainer {
   private TileEntityFireboxBase firebox;
   private final ResourceLocation texture;

   public GUIFirebox(InventoryPlayer invPlayer, TileEntityFireboxBase tedf, ResourceLocation texture) {
      super(new ContainerFirebox(invPlayer, tedf));
      this.firebox = tedf;
      this.texture = texture;
      this.xSize = 176;
      this.ySize = 168;
   }

   public void drawScreen(int x, int y, float interp) {
      super.drawScreen(x, y, interp);
      if (this.mc.thePlayer.inventory.getItemStack() == null) {
         for (int i = 0; i < 2; i++) {
            Slot slot = (Slot)this.inventorySlots.inventorySlots.get(i);
            if (this.isMouseOverSlot(slot, x, y) && !slot.getHasStack()) {
               List<String> bonuses = this.firebox.getModule().getDesc();
               if (!bonuses.isEmpty()) {
                  this.func_146283_a(bonuses, x, y);
               }
            }
         }
      }

      this.drawCustomInfoStat(
         x,
         y,
         this.guiLeft + 80,
         this.guiTop + 27,
         71,
         7,
         x,
         y,
         new String[]{String.format(Locale.US, "%,d", this.firebox.heatEnergy) + " / " + String.format(Locale.US, "%,d", this.firebox.getMaxHeat()) + "TU"}
      );
      this.drawCustomInfoStat(
         x, y, this.guiLeft + 80, this.guiTop + 36, 71, 7, x, y, new String[]{this.firebox.burnHeat + "TU/t", this.firebox.burnTime / 20 + "s"}
      );
   }

   protected void drawGuiContainerForegroundLayer(int i, int j) {
      String name = this.firebox.hasCustomInventoryName() ? this.firebox.getInventoryName() : I18n.format(this.firebox.getInventoryName(), new Object[0]);
      int color = this.firebox instanceof TileEntityHeaterOven ? 16777215 : 4210752;
      this.fontRendererObj.drawString(name, this.xSize / 2 - this.fontRendererObj.getStringWidth(name) / 2, 6, color);
      this.fontRendererObj.drawString(I18n.format("container.inventory", new Object[0]), 8, this.ySize - 96 + 2, 4210752);
   }

   protected void drawGuiContainerBackgroundLayer(float p_146976_1_, int p_146976_2_, int p_146976_3_) {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      Minecraft.getMinecraft().getTextureManager().bindTexture(this.texture);
      this.drawTexturedModalRect(this.guiLeft, this.guiTop, 0, 0, this.xSize, this.ySize);
      int i = this.firebox.heatEnergy * 69 / this.firebox.getMaxHeat();
      this.drawTexturedModalRect(this.guiLeft + 81, this.guiTop + 28, 176, 0, i, 5);
      int j = this.firebox.burnTime * 70 / Math.max(this.firebox.maxBurnTime, 1);
      this.drawTexturedModalRect(this.guiLeft + 81, this.guiTop + 37, 176, 5, j, 5);
      if (this.firebox.wasOn) {
         this.drawTexturedModalRect(this.guiLeft + 25, this.guiTop + 26, 176, 10, 18, 18);
      }
   }
}

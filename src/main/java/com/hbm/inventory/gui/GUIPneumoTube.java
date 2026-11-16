package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerPneumoTube;
import com.hbm.inventory.gui.element.GUIElements;
import com.hbm.module.ModulePatternMatcher;
import com.hbm.tileentity.network.pneumatic.TileEntityPneumoTube;
import java.util.Arrays;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Slot;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class GUIPneumoTube extends GuiInfoContainer {
   private static ResourceLocation texture = new ResourceLocation("hbm:textures/gui/storage/gui_pneumatic_pipe.png");
   private static ResourceLocation texture_endpoint = new ResourceLocation("hbm:textures/gui/storage/gui_pneumatic_endpoint.png");
   public TileEntityPneumoTube tube;
   public boolean endpointOnly;

   public GUIPneumoTube(InventoryPlayer invPlayer, TileEntityPneumoTube tedf, boolean endpointOnly) {
      super(new ContainerPneumoTube(invPlayer, tedf));
      this.tube = tedf;
      this.endpointOnly = endpointOnly;
      this.xSize = 176;
      this.ySize = 185;
   }

   public void drawScreen(int x, int y, float interp) {
      super.drawScreen(x, y, interp);
      if (!this.endpointOnly) {
         this.tube.compair.renderTankInfo(this, x, y, this.guiLeft + 7, this.guiTop + 16, 18, 18);
         this.drawCustomInfoStat(
            x,
            y,
            this.guiLeft + 7,
            this.guiTop + 52,
            18,
            18,
            x,
            y,
            new String[]{
               (this.tube.redstone ? EnumChatFormatting.GREEN + "ON " : EnumChatFormatting.RED + "OFF ") + EnumChatFormatting.RESET + "with Redstone"
            }
         );
         this.drawCustomInfoStat(
            x,
            y,
            this.guiLeft + 6,
            this.guiTop + 36,
            20,
            8,
            x,
            y,
            new String[]{
               "Compressor: " + this.tube.compair.getPressure() + " PU",
               "Max range: " + TileEntityPneumoTube.getRangeFromPressure(this.tube.compair.getPressure()) + "m"
            }
         );
         this.drawCustomInfoStat(
            x,
            y,
            this.guiLeft + 151,
            this.guiTop + 16,
            18,
            18,
            x,
            y,
            new String[]{EnumChatFormatting.YELLOW + "Receiver order:", this.tube.receiveOrder == 0 ? "Round robin" : "Random"}
         );
         this.drawCustomInfoStat(
            x,
            y,
            this.guiLeft + 151,
            this.guiTop + 52,
            18,
            18,
            x,
            y,
            new String[]{
               EnumChatFormatting.YELLOW + "Provider slot order:",
               this.tube.sendOrder == 0 ? "First to last" : (this.tube.sendOrder == 1 ? "Last to first" : "Random")
            }
         );
      }

      if (this.mc.thePlayer.inventory.getItemStack() == null) {
         for (int i = 0; i < 15; i++) {
            Slot slot = (Slot)this.inventorySlots.inventorySlots.get(i);
            if (this.isMouseOverSlot(slot, x, y) && this.tube.pattern.modes[i] != null) {
               this.func_146283_a(
                  Arrays.asList(EnumChatFormatting.RED + "Right click to change", ModulePatternMatcher.getLabel(this.tube.pattern.modes[i])), x, y - 30
               );
            }
         }
      }
   }

   protected void mouseClicked(int x, int y, int i) {
      super.mouseClicked(x, y, i);
      if (!this.endpointOnly) {
         this.clickSendFlag(this.tube, x, y, 7, 52, 18, 18, "redstone");
         this.clickSendFlag(this.tube, x, y, 6, 36, 20, 8, "pressure");
         this.clickSendFlag(this.tube, x, y, 151, 16, 18, 18, "receive");
         this.clickSendFlag(this.tube, x, y, 151, 52, 18, 18, "send");
      }

      this.clickSendFlag(this.tube, x, y, 128, 30, 14, 26, "whitelist");
   }

   protected void drawGuiContainerForegroundLayer(int i, int j) {
      String name = this.tube.hasCustomInventoryName() ? this.tube.getInventoryName() : I18n.format(this.tube.getInventoryName(), new Object[0]);
      this.fontRendererObj.drawString(name, this.xSize / 2 - this.fontRendererObj.getStringWidth(name) / 2, 5, 4210752);
      this.fontRendererObj.drawString(I18n.format("container.inventory", new Object[0]), 8, this.ySize - 96 + 2, 4210752);
   }

   protected void drawGuiContainerBackgroundLayer(float p_146976_1_, int p_146976_2_, int p_146976_3_) {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      Minecraft.getMinecraft().getTextureManager().bindTexture(this.endpointOnly ? texture_endpoint : texture);
      this.drawTexturedModalRect(this.guiLeft, this.guiTop, 0, 0, this.xSize, this.ySize);
      if (this.tube.whitelist) {
         this.drawTexturedModalRect(this.guiLeft + 139, this.guiTop + 33, 176, 0, 3, 6);
      } else {
         this.drawTexturedModalRect(this.guiLeft + 139, this.guiTop + 47, 176, 0, 3, 6);
      }

      if (!this.endpointOnly) {
         if (this.tube.redstone) {
            this.drawTexturedModalRect(this.guiLeft + 7, this.guiTop + 52, 179, 0, 18, 18);
         }

         this.drawTexturedModalRect(this.guiLeft + 151, this.guiTop + 16, 197, 18 * this.tube.receiveOrder, 18, 18);
         this.drawTexturedModalRect(this.guiLeft + 151, this.guiTop + 52, 215, 18 * this.tube.sendOrder, 18, 18);
         this.drawTexturedModalRect(this.guiLeft + 6 + 4 * (this.tube.compair.getPressure() - 1), this.guiTop + 36, 179, 18, 4, 8);
         GUIElements.drawSmoothGauge(
            this.guiLeft + 16,
            this.guiTop + 25,
            this.zLevel,
            (double)this.tube.compair.getFill() / this.tube.compair.getMaxFill(),
            5.0,
            2.0,
            1.0,
            13265987,
            11223587
         );
      }
   }
}

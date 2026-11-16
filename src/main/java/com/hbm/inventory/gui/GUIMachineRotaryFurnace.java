package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerMachineRotaryFurnace;
import com.hbm.inventory.material.Mats;
import com.hbm.tileentity.machine.TileEntityMachineRotaryFurnace;
import com.hbm.util.i18n.I18nUtil;
import java.awt.Color;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Slot;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;

public class GUIMachineRotaryFurnace extends GuiInfoContainer {
   private static ResourceLocation texture = new ResourceLocation("hbm:textures/gui/processing/gui_rotary_furnace.png");
   private TileEntityMachineRotaryFurnace furnace;

   public GUIMachineRotaryFurnace(InventoryPlayer playerInv, TileEntityMachineRotaryFurnace tile) {
      super(new ContainerMachineRotaryFurnace(playerInv, tile));
      this.furnace = tile;
      this.xSize = 176;
      this.ySize = 186;
   }

   public void drawScreen(int x, int y, float interp) {
      super.drawScreen(x, y, interp);
      this.furnace.tanks[0].renderTankInfo(this, x, y, this.guiLeft + 8, this.guiTop + 36, 52, 16);
      this.furnace.tanks[1].renderTankInfo(this, x, y, this.guiLeft + 134, this.guiTop + 18, 16, 52);
      this.furnace.tanks[2].renderTankInfo(this, x, y, this.guiLeft + 152, this.guiTop + 18, 16, 52);
      Slot slot = (Slot)this.inventorySlots.inventorySlots.get(4);
      if (this.isMouseOverSlot(slot, x, y) && !slot.getHasStack()) {
         List<String> bonuses = TileEntityMachineRotaryFurnace.burnModule.getDesc();
         if (!bonuses.isEmpty()) {
            this.func_146283_a(bonuses, x, y);
         }
      }

      if (this.furnace.output == null) {
         this.drawCustomInfoStat(x, y, this.guiLeft + 98, this.guiTop + 18, 16, 52, x, y, new String[]{EnumChatFormatting.RED + "Empty"});
      } else {
         this.drawCustomInfoStat(
            x,
            y,
            this.guiLeft + 98,
            this.guiTop + 18,
            16,
            52,
            x,
            y,
            new String[]{
               EnumChatFormatting.YELLOW
                  + I18nUtil.resolveKey(this.furnace.output.material.getUnlocalizedName())
                  + ": "
                  + Mats.formatAmount(this.furnace.output.amount, Keyboard.isKeyDown(42))
            }
         );
      }
   }

   protected void drawGuiContainerForegroundLayer(int i, int j) {
      String name = this.furnace.hasCustomInventoryName() ? this.furnace.getInventoryName() : I18n.format(this.furnace.getInventoryName(), new Object[0]);
      this.fontRendererObj.drawString(name, (this.xSize - 54) / 2 - this.fontRendererObj.getStringWidth(name) / 2, 6, 4210752);
      this.fontRendererObj.drawString(I18n.format("container.inventory", new Object[0]), 8, this.ySize - 96 + 2, 4210752);
   }

   protected void drawGuiContainerBackgroundLayer(float interp, int x, int y) {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
      this.drawTexturedModalRect(this.guiLeft, this.guiTop, 0, 0, this.xSize, this.ySize);
      int p = (int)Math.ceil(this.furnace.progress * 33.0F);
      this.drawTexturedModalRect(this.guiLeft + 63, this.guiTop + 30, 176, 0, p, 10);
      if (this.furnace.maxBurnTime > 0) {
         int b = this.furnace.burnTime * 14 / this.furnace.maxBurnTime;
         this.drawTexturedModalRect(this.guiLeft + 26, this.guiTop + 69 - b, 176, 24 - b, 14, b);
      }

      if (this.furnace.output != null) {
         GL11.glBlendFunc(770, 1);
         int hex = this.furnace.output.material.moltenColor;
         int amount = this.furnace.output.amount * 52 / TileEntityMachineRotaryFurnace.maxOutput;
         Color color = new Color(hex);
         GL11.glColor3f(color.getRed() / 255.0F, color.getGreen() / 255.0F, color.getBlue() / 255.0F);
         this.drawTexturedModalRect(this.guiLeft + 98, this.guiTop + 70 - amount, 176, 76 - amount, 16, amount);
         GL11.glEnable(3042);
         GL11.glColor4f(1.0F, 1.0F, 1.0F, 0.3F);
         this.drawTexturedModalRect(this.guiLeft + 98, this.guiTop + 70 - amount, 176, 76 - amount, 16, amount);
         GL11.glDisable(3042);
         OpenGlHelper.glBlendFunc(770, 771, 1, 0);
         GL11.glColor3f(255.0F, 255.0F, 255.0F);
      }

      this.furnace.tanks[0].renderTank(this.guiLeft + 8, this.guiTop + 52, this.zLevel, 52, 16, 1);
      this.furnace.tanks[1].renderTank(this.guiLeft + 134, this.guiTop + 70, this.zLevel, 16, 52);
      this.furnace.tanks[2].renderTank(this.guiLeft + 152, this.guiTop + 70, this.zLevel, 16, 52);
   }
}

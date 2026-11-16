package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerLeadBox;
import com.hbm.items.tool.ItemLeadBox;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class GUILeadBox extends GuiContainer {
   private static ResourceLocation texture = new ResourceLocation("hbm:textures/gui/gui_containment.png");
   private final ItemLeadBox.InventoryLeadBox inventory;
   private ItemStack firstHeld;

   public GUILeadBox(InventoryPlayer invPlayer, ItemLeadBox.InventoryLeadBox box) {
      super(new ContainerLeadBox(invPlayer, box));
      this.inventory = box;
      this.xSize = 176;
      this.ySize = 186;
   }

   public void drawScreen(int x, int y, float interp) {
      if (this.firstHeld == null) {
         this.firstHeld = this.mc.thePlayer.getHeldItem();
      } else if (this.mc.thePlayer.getHeldItem() != this.firstHeld) {
      }

      super.drawScreen(x, y, interp);
   }

   protected void drawGuiContainerForegroundLayer(int i, int j) {
      String name = I18n.format(this.inventory.getInventoryName(), new Object[0]);
      if (this.inventory.hasCustomInventoryName()) {
         name = this.inventory.target.getDisplayName();
      }

      this.fontRendererObj.drawString(name, this.xSize / 2 - this.fontRendererObj.getStringWidth(name) / 2, 6, 4210752);
      this.fontRendererObj.drawString(I18n.format("container.inventory", new Object[0]), 8, this.ySize - 96 + 2, 4210752);
   }

   protected void drawGuiContainerBackgroundLayer(float p_146976_1_, int p_146976_2_, int p_146976_3_) {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
      this.drawTexturedModalRect(this.guiLeft, this.guiTop, 0, 0, this.xSize, this.ySize);
   }
}

package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerToolBox;
import com.hbm.items.tool.ItemToolBox;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class GUIToolBox extends GuiContainer {
   private static final ResourceLocation texture = new ResourceLocation("hbm:textures/gui/gui_toolbox.png");
   private final ItemToolBox.InventoryToolBox inventory;
   private ItemStack firstHeld;

   public GUIToolBox(InventoryPlayer invPlayer, ItemToolBox.InventoryToolBox box) {
      super(new ContainerToolBox(invPlayer, box));
      this.inventory = box;
      this.xSize = 176;
      this.ySize = 211;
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

      this.fontRendererObj.drawString(name, this.xSize / 2 - this.fontRendererObj.getStringWidth(name) / 2, 37, 4210752);
      this.fontRendererObj.drawString(I18n.format("container.inventory", new Object[0]), 8, this.ySize - 96 + 2, 4210752);
   }

   protected void drawGuiContainerBackgroundLayer(float p_146976_1_, int p_146976_2_, int p_146976_3_) {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
      this.drawTexturedModalRect(this.guiLeft, this.guiTop, 0, 0, this.xSize, this.ySize);
   }
}

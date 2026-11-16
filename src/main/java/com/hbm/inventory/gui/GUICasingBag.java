package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerCasingBag;
import com.hbm.items.tool.ItemCasingBag;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class GUICasingBag extends GuiContainer {
   private static ResourceLocation texture = new ResourceLocation("hbm:textures/gui/gui_casing_bag.png");
   private final ItemCasingBag.InventoryCasingBag inventory;

   public GUICasingBag(InventoryPlayer invPlayer, ItemCasingBag.InventoryCasingBag bag) {
      super(new ContainerCasingBag(invPlayer, bag));
      this.inventory = bag;
      this.xSize = 176;
      this.ySize = 186;
   }

   public void drawScreen(int x, int y, float interp) {
      super.drawScreen(x, y, interp);
   }

   protected void drawGuiContainerForegroundLayer(int i, int j) {
      String name = I18n.format(this.inventory.getInventoryName(), new Object[0]);
      if (this.inventory.hasCustomInventoryName()) {
         name = this.inventory.box.getDisplayName();
      }

      this.fontRendererObj.drawString(name, this.xSize / 2 - this.fontRendererObj.getStringWidth(name) / 2, 6, 16777215);
      this.fontRendererObj.drawString(I18n.format("container.inventory", new Object[0]), 8, this.ySize - 98, 4210752);
   }

   protected void drawGuiContainerBackgroundLayer(float p_146976_1_, int p_146976_2_, int p_146976_3_) {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
      this.drawTexturedModalRect(this.guiLeft, this.guiTop, 0, 0, this.xSize, this.ySize);
   }
}

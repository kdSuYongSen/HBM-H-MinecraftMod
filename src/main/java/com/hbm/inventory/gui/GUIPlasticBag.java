package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerPlasticBag;
import com.hbm.items.tool.ItemPlasticBag;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class GUIPlasticBag extends GuiContainer {
   private static ResourceLocation texture = new ResourceLocation("hbm:textures/gui/storage/gui_plastic_bag.png");
   private ItemStack firstHeld;

   public GUIPlasticBag(InventoryPlayer invPlayer, ItemPlasticBag.InventoryPlasticBag box) {
      super(new ContainerPlasticBag(invPlayer, box));
      this.xSize = 176;
      this.ySize = 216;
   }

   public void drawScreen(int x, int y, float interp) {
      if (this.firstHeld == null) {
         this.firstHeld = this.mc.thePlayer.getHeldItem();
      }

      super.drawScreen(x, y, interp);
   }

   protected void drawGuiContainerForegroundLayer(int i, int j) {
      this.fontRendererObj.drawString(I18n.format("container.inventory", new Object[0]), 8, this.ySize - 96 + 2, 4210752);
   }

   protected void drawGuiContainerBackgroundLayer(float p_146976_1_, int p_146976_2_, int p_146976_3_) {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
      this.drawTexturedModalRect(this.guiLeft, this.guiTop, 0, 0, this.xSize, this.ySize);
   }
}

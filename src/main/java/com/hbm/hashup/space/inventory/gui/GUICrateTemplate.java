// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/inventory/gui/GUICrateTemplate.java（1:1，仅重写包名）
package com.hbm.hashup.space.inventory.gui;

import com.hbm.hashup.space.inventory.container.ContainerCrateTemplate;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;
import com.hbm.inventory.gui.GuiCrateBase;

public class GUICrateTemplate extends GuiCrateBase {
   private static ResourceLocation texture = new ResourceLocation("hbmhashup:textures/gui/storage/gui_crate_template.png");
   private IInventory diFurnace;

   public GUICrateTemplate(InventoryPlayer invPlayer, IInventory tedf) {
      super(new ContainerCrateTemplate(invPlayer, tedf));
      this.diFurnace = tedf;
      this.xSize = 176;
      this.ySize = 168;
   }

   protected void drawGuiContainerForegroundLayer(int i, int j) {
      String name = this.diFurnace.hasCustomInventoryName() ? this.diFurnace.getInventoryName() : I18n.format(this.diFurnace.getInventoryName(), new Object[0]);
      this.fontRendererObj.drawString(name, this.xSize / 2 - this.fontRendererObj.getStringWidth(name) / 2, 6, 4210752);
      this.fontRendererObj.drawString(I18n.format("container.inventory", new Object[0]), 8, this.ySize - 96 + 2, 4210752);
   }

   protected void drawGuiContainerBackgroundLayer(float p_146976_1_, int p_146976_2_, int p_146976_3_) {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
      this.drawTexturedModalRect(this.guiLeft, this.guiTop, 0, 0, this.xSize, this.ySize);
   }
}

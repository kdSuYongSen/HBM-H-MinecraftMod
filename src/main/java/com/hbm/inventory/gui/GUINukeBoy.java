package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerNukeBoy;
import com.hbm.items.ModItems;
import com.hbm.tileentity.bomb.TileEntityNukeBoy;
import com.hbm.util.i18n.I18nUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class GUINukeBoy extends GuiInfoContainer {
   private static ResourceLocation texture = new ResourceLocation("hbm:textures/gui/weapon/lilBoySchematic.png");
   private TileEntityNukeBoy testNuke;

   public GUINukeBoy(InventoryPlayer invPlayer, TileEntityNukeBoy tedf) {
      super(new ContainerNukeBoy(invPlayer, tedf));
      this.testNuke = tedf;
      this.xSize = 176;
      this.ySize = 222;
   }

   public void drawScreen(int mouseX, int mouseY, float f) {
      super.drawScreen(mouseX, mouseY, f);
      String[] descText = I18nUtil.resolveKeyArray("desc.gui.nukeBoy.desc");
      this.drawCustomInfoStat(mouseX, mouseY, this.guiLeft - 16, this.guiTop + 16, 16, 16, this.guiLeft - 8, this.guiTop + 16 + 16, descText);
   }

   protected void drawGuiContainerForegroundLayer(int i, int j) {
      String name = this.testNuke.hasCustomInventoryName() ? this.testNuke.getInventoryName() : I18n.format(this.testNuke.getInventoryName(), new Object[0]);
      this.fontRendererObj.drawString(name, this.xSize / 2 - this.fontRendererObj.getStringWidth(name) / 2, 6, 4210752);
      this.fontRendererObj.drawString(I18n.format("container.inventory", new Object[0]), 8, this.ySize - 96 + 2, 4210752);
   }

   protected void drawGuiContainerBackgroundLayer(float p_146976_1_, int p_146976_2_, int p_146976_3_) {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
      this.drawTexturedModalRect(this.guiLeft, this.guiTop, 0, 0, this.xSize, this.ySize);
      if (this.testNuke.isReady()) {
         this.drawTexturedModalRect(this.guiLeft + 142, this.guiTop + 90, 176, 0, 16, 16);
      }

      if (this.testNuke.getStackInSlot(0) != null && this.testNuke.getStackInSlot(0).getItem() == ModItems.boy_shielding) {
         this.drawTexturedModalRect(this.guiLeft + 27, this.guiTop + 87, 176, 16, 21, 22);
      }

      if (this.testNuke.getStackInSlot(1) != null && this.testNuke.getStackInSlot(1).getItem() == ModItems.boy_target) {
         this.drawTexturedModalRect(this.guiLeft + 27, this.guiTop + 89, 176, 38, 21, 18);
      }

      if (this.testNuke.getStackInSlot(2) != null && this.testNuke.getStackInSlot(2).getItem() == ModItems.boy_bullet) {
         this.drawTexturedModalRect(this.guiLeft + 74, this.guiTop + 94, 176, 57, 19, 8);
      }

      if (this.testNuke.getStackInSlot(3) != null && this.testNuke.getStackInSlot(3).getItem() == ModItems.boy_propellant) {
         this.drawTexturedModalRect(this.guiLeft + 92, this.guiTop + 95, 176, 66, 12, 6);
      }

      if (this.testNuke.getStackInSlot(4) != null && this.testNuke.getStackInSlot(4).getItem() == ModItems.boy_igniter) {
         this.drawTexturedModalRect(this.guiLeft + 107, this.guiTop + 91, 176, 75, 16, 14);
      }

      this.drawInfoPanel(this.guiLeft - 16, this.guiTop + 16, 16, 16, 2);
   }
}

package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerMachineStrandCaster;
import com.hbm.inventory.material.Mats;
import com.hbm.tileentity.machine.TileEntityMachineStrandCaster;
import com.hbm.util.i18n.I18nUtil;
import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;

public class GUIMachineStrandCaster extends GuiInfoContainer {
   private static ResourceLocation texture = new ResourceLocation("hbm:textures/gui/processing/gui_strand_caster.png");
   private TileEntityMachineStrandCaster caster;

   public GUIMachineStrandCaster(InventoryPlayer invPlayer, TileEntityMachineStrandCaster tedf) {
      super(new ContainerMachineStrandCaster(invPlayer, tedf));
      this.caster = tedf;
      this.xSize = 176;
      this.ySize = 214;
   }

   public void drawScreen(int x, int y, float interp) {
      super.drawScreen(x, y, interp);
      this.drawStackInfo(x, y, 16, 17);
      this.caster.water.renderTankInfo(this, x, y, this.guiLeft + 82, this.guiTop + 14, 16, 24);
      this.caster.steam.renderTankInfo(this, x, y, this.guiLeft + 82, this.guiTop + 65, 16, 24);
   }

   protected void drawGuiContainerForegroundLayer(int i, int j) {
      String name = this.caster.hasCustomInventoryName() ? this.caster.getInventoryName() : I18n.format(this.caster.getInventoryName(), new Object[0]);
      this.fontRendererObj.drawString(name, this.xSize / 2 - this.fontRendererObj.getStringWidth(name) / 2, 4, 16777215);
      this.fontRendererObj.drawString(I18n.format("container.inventory", new Object[0]), 8, this.ySize - 96 + 2, 4210752);
   }

   protected void drawGuiContainerBackgroundLayer(float p_146976_1_, int p_146976_2_, int p_146976_3_) {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
      this.drawTexturedModalRect(this.guiLeft, this.guiTop, 0, 0, this.xSize, this.ySize);
      if (this.caster.amount != 0) {
         GL11.glBlendFunc(770, 1);
         int targetHeight = Math.min(this.caster.amount * 79 / this.caster.getCapacity(), 92);
         int hex = this.caster.type.moltenColor;
         Color color = new Color(hex);
         GL11.glColor3f(color.getRed() / 255.0F, color.getGreen() / 255.0F, color.getBlue() / 255.0F);
         this.drawTexturedModalRect(this.guiLeft + 17, this.guiTop + 93 - targetHeight, 176, 89 - targetHeight, 34, targetHeight);
         GL11.glEnable(3042);
         GL11.glColor4f(1.0F, 1.0F, 1.0F, 0.3F);
         this.drawTexturedModalRect(this.guiLeft + 17, this.guiTop + 93 - targetHeight, 176, 89 - targetHeight, 34, targetHeight);
         GL11.glDisable(3042);
      }

      OpenGlHelper.glBlendFunc(770, 771, 1, 0);
      GL11.glColor3f(255.0F, 255.0F, 255.0F);
      this.caster.water.renderTank(this.guiLeft + 82, this.guiTop + 38, this.zLevel, 16, 24);
      this.caster.steam.renderTank(this.guiLeft + 82, this.guiTop + 89, this.zLevel, 16, 24);
   }

   protected void drawStackInfo(int mouseX, int mouseY, int x, int y) {
      List<String> list = new ArrayList<>();
      if (this.caster.type == null) {
         list.add(EnumChatFormatting.RED + "Empty");
      } else {
         list.add(
            EnumChatFormatting.YELLOW
               + I18nUtil.resolveKey(this.caster.type.getUnlocalizedName())
               + ": "
               + Mats.formatAmount(this.caster.amount, Keyboard.isKeyDown(42))
         );
      }

      this.drawCustomInfoStat(mouseX, mouseY, this.guiLeft + x, this.guiTop + y, 36, 81, mouseX, mouseY, list);
   }
}

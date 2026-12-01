// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/inventory/gui/GUIITER.java（1:1，仅重写包名）
package com.hbm.hashup.space.inventory.gui;

import com.hbm.hashup.space.inventory.container.ContainerITER;
import com.hbm.packet.PacketDispatcher;
import com.hbm.packet.toserver.AuxButtonPacket;
import com.hbm.hashup.space.tileentity.machine.TileEntityITER;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;
import com.hbm.inventory.gui.GuiInfoContainer;

public class GUIITER extends GuiInfoContainer {
   public static ResourceLocation texture = new ResourceLocation("hbmhashup:textures/gui/reactors/gui_fusion_multiblock.png");
   private TileEntityITER iter;

   public GUIITER(InventoryPlayer invPlayer, TileEntityITER laser) {
      super(new ContainerITER(invPlayer, laser));
      this.iter = laser;
      this.xSize = 176;
      this.ySize = 222;
   }

   public void drawScreen(int mouseX, int mouseY, float f) {
      super.drawScreen(mouseX, mouseY, f);
      this.drawElectricityInfo(this, mouseX, mouseY, this.guiLeft + 71, this.guiTop + 108, 34, 16, this.iter.power, 10000000L);
      this.iter.tanks[0].renderTankInfo(this, mouseX, mouseY, this.guiLeft + 26, this.guiTop + 54, 16, 52);
      this.iter.tanks[1].renderTankInfo(this, mouseX, mouseY, this.guiLeft + 134, this.guiTop + 54, 16, 52);
      this.iter.tanks[2].renderTankInfo(this, mouseX, mouseY, this.guiLeft + 12 + 4, this.guiTop + 54, 16, 52);
      this.iter.tanks[3].renderTankInfo(this, mouseX, mouseY, this.guiLeft + 26 + 128, this.guiTop + 54, 16, 52);
      this.iter.plasma.renderTankInfo(this, mouseX, mouseY, this.guiLeft + 71, this.guiTop + 54, 34, 34);
      String text = "Magnets are " + (this.iter.isOn && this.iter.power >= 100000L ? "ON" : "OFF");
      this.drawCustomInfoStat(mouseX, mouseY, this.guiLeft + 76, this.guiTop + 94, 24, 12, mouseX, mouseY, new String[]{text});
   }

   protected void mouseClicked(int x, int y, int i) {
      super.mouseClicked(x, y, i);
      if (this.guiLeft + 52 <= x && this.guiLeft + 52 + 18 > x && this.guiTop + 107 < y && this.guiTop + 107 + 18 >= y) {
         this.mc.getSoundHandler().playSound(PositionedSoundRecord.func_147674_a(new ResourceLocation("gui.button.press"), 1.0F));
         PacketDispatcher.wrapper.sendToServer(new AuxButtonPacket(this.iter.xCoord, this.iter.yCoord, this.iter.zCoord, 0, 0));
      }
   }

   protected void drawGuiContainerForegroundLayer(int i, int j) {
      String name = this.iter.hasCustomInventoryName() ? this.iter.getInventoryName() : I18n.format(this.iter.getInventoryName(), new Object[0]);
      this.fontRendererObj.drawString(name, this.xSize / 2 - this.fontRendererObj.getStringWidth(name) / 2, 6, 4210752);
      this.fontRendererObj.drawString(I18n.format("container.inventory", new Object[0]), 8, this.ySize - 96 + 2, 4210752);
   }

   protected void drawGuiContainerBackgroundLayer(float p_146976_1_, int p_146976_2_, int p_146976_3_) {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
      this.drawTexturedModalRect(this.guiLeft, this.guiTop, 0, 0, this.xSize, this.ySize);
      if (this.iter.isOn) {
         this.drawTexturedModalRect(this.guiLeft + 52, this.guiTop + 107, 176, 0, 18, 18);
      }

      if (this.iter.isOn && this.iter.power >= 100000L) {
         this.drawTexturedModalRect(this.guiLeft + 76, this.guiTop + 94, 194, 0, 24, 12);
      }

      if (this.iter.getShield() >= this.iter.plasma.getTankType().temperature) {
         this.drawTexturedModalRect(this.guiLeft + 97, this.guiTop + 17, 218, 0, 18, 18);
      }

      int i = (int)this.iter.getPowerScaled(34L);
      this.drawTexturedModalRect(this.guiLeft + 71, this.guiTop + 108, 176, 25, i, 16);
      int j = (int)this.iter.getProgressScaled(17L);
      this.drawTexturedModalRect(this.guiLeft + 44, this.guiTop + 22, 176, 18, j, 7);

      for (int t = 0; t < 2; t++) {
         this.iter.tanks[t].renderTank(this.guiLeft + 26 + 108 * t, this.guiTop + 106, this.zLevel, 16, 52);
      }

      this.iter.tanks[2].renderTank(this.guiLeft + 12 + 4, this.guiTop + 86, this.zLevel, 6, 32);
      this.iter.tanks[3].renderTank(this.guiLeft + 26 + 128, this.guiTop + 86, this.zLevel, 6, 32);
      this.iter.plasma.renderTank(this.guiLeft + 71, this.guiTop + 88, this.zLevel, 34, 34);
   }
}

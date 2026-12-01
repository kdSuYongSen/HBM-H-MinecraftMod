// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/inventory/gui/GUINukeAntimatter.java（1:1，仅重写包名）
package com.hbm.hashup.space.inventory.gui;

import com.hbm.hashup.space.inventory.container.ContainerNukeAntimatter;
import com.hbm.packet.PacketDispatcher;
import com.hbm.packet.toserver.AuxButtonPacket;
import com.hbm.hashup.space.tileentity.bomb.TileEntityAntimatter;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import org.apache.commons.lang3.math.NumberUtils;
import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;
import com.hbm.inventory.gui.GuiInfoContainer;

public class GUINukeAntimatter extends GuiInfoContainer {
   public static ResourceLocation texture = new ResourceLocation("hbmhashup:textures/gui/weapon/BlombSchematic.png");
   private TileEntityAntimatter bomb;
   private GuiTextField timer;

   public GUINukeAntimatter(InventoryPlayer invPlayer, TileEntityAntimatter tileEntityAntimatter) {
      super(new ContainerNukeAntimatter(invPlayer, tileEntityAntimatter));
      this.bomb = tileEntityAntimatter;
      this.xSize = 176;
      this.ySize = 222;
   }

   public void initGui() {
      super.initGui();
      Keyboard.enableRepeatEvents(true);
      this.timer = new GuiTextField(this.fontRendererObj, this.guiLeft + 80, this.guiTop + 108, 29, 12);
      this.timer.setTextColor(16711680);
      this.timer.setDisabledTextColour(8388608);
      this.timer.setEnableBackgroundDrawing(false);
      this.timer.setMaxStringLength(3);
      this.timer.setText(String.valueOf(this.bomb.timer / 20));
   }

   public void drawScreen(int mouseX, int mouseY, float f) {
      super.drawScreen(mouseX, mouseY, f);
   }

   protected void mouseClicked(int x, int y, int i) {
      super.mouseClicked(x, y, i);
      this.timer.mouseClicked(x, y, i);
      if (!this.bomb.started && this.guiLeft + 80 <= x && this.guiLeft + 80 + 18 > x && this.guiTop + 85 < y && this.guiTop + 85 + 18 >= y) {
         PacketDispatcher.wrapper.sendToServer(new AuxButtonPacket(this.bomb.xCoord, this.bomb.yCoord, this.bomb.zCoord, 0, 0));
      }
   }

   protected void drawGuiContainerForegroundLayer(int i, int j) {
      String name = this.bomb.hasCustomInventoryName() ? this.bomb.getInventoryName() : I18n.format(this.bomb.getInventoryName(), new Object[0]);
      this.fontRendererObj.drawString(name, this.xSize / 2 - this.fontRendererObj.getStringWidth(name) / 2, 6, 4210752);
      this.fontRendererObj.drawString(I18n.format("container.inventory", new Object[0]), 8, this.ySize - 96 + 2, 4210752);
      if (this.bomb.hasAmatCore()) {
         String timer = this.bomb.getMinutes() + ":" + this.bomb.getSeconds();
         double scale = 0.6;
         GL11.glScaled(scale, scale, scale);
         this.fontRendererObj
            .drawString(timer, (int)((95 - this.fontRendererObj.getStringWidth(timer) / 2) * (1.0 / scale)), (int)(66.0 * (1.0 / scale)), 16711680);
         GL11.glScaled(1.0 / scale, 1.0 / scale, 1.0 / scale);
      }
   }

   protected void drawGuiContainerBackgroundLayer(float p_146976_1_, int p_146976_2_, int p_146976_3_) {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
      this.drawTexturedModalRect(this.guiLeft, this.guiTop, 0, 0, this.xSize, this.ySize);
      if (this.bomb.started) {
         this.drawTexturedModalRect(this.guiLeft + 80, this.guiTop + 85, 176, 26, 18, 18);
      }

      this.timer.drawTextBox();
   }

   protected void keyTyped(char p_73869_1_, int p_73869_2_) {
      if (this.timer.textboxKeyTyped(p_73869_1_, p_73869_2_)) {
         if (NumberUtils.isNumber(this.timer.getText())) {
            int j = MathHelper.clamp_int((int)Double.parseDouble(this.timer.getText()), 1, 999);
            PacketDispatcher.wrapper.sendToServer(new AuxButtonPacket(this.bomb.xCoord, this.bomb.yCoord, this.bomb.zCoord, j, 1));
         }
      } else {
         super.keyTyped(p_73869_1_, p_73869_2_);
      }
   }

   public void onGuiClosed() {
      Keyboard.enableRepeatEvents(false);
   }
}

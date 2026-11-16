package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerCoreEmitter;
import com.hbm.packet.PacketDispatcher;
import com.hbm.packet.toserver.AuxButtonPacket;
import com.hbm.tileentity.machine.TileEntityCoreEmitter;
import com.hbm.util.BobMathUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import org.apache.commons.lang3.math.NumberUtils;
import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;

public class GUICoreEmitter extends GuiInfoContainer {
   private static ResourceLocation texture = new ResourceLocation("hbm:textures/gui/dfc/gui_emitter.png");
   private TileEntityCoreEmitter emitter;
   private GuiTextField field;

   public GUICoreEmitter(InventoryPlayer invPlayer, TileEntityCoreEmitter tedf) {
      super(new ContainerCoreEmitter(invPlayer, tedf));
      this.emitter = tedf;
      this.xSize = 176;
      this.ySize = 166;
   }

   public void initGui() {
      super.initGui();
      Keyboard.enableRepeatEvents(true);
      this.field = new GuiTextField(this.fontRendererObj, this.guiLeft + 57, this.guiTop + 57, 29, 12);
      this.field.setTextColor(-1);
      this.field.setDisabledTextColour(-1);
      this.field.setEnableBackgroundDrawing(false);
      this.field.setMaxStringLength(3);
      this.field.setText(String.valueOf(this.emitter.watts));
   }

   public void drawScreen(int mouseX, int mouseY, float f) {
      super.drawScreen(mouseX, mouseY, f);
      this.emitter.tank.renderTankInfo(this, mouseX, mouseY, this.guiLeft + 8, this.guiTop + 17, 16, 52);
      this.drawElectricityInfo(this, mouseX, mouseY, this.guiLeft + 26, this.guiTop + 17, 16, 52, this.emitter.power, 1000000000L);
   }

   protected void mouseClicked(int x, int y, int i) {
      super.mouseClicked(x, y, i);
      this.field.mouseClicked(x, y, i);
      if (this.guiLeft + 97 <= x
         && this.guiLeft + 97 + 18 > x
         && this.guiTop + 52 < y
         && this.guiTop + 52 + 18 >= y
         && NumberUtils.isNumber(this.field.getText())) {
         int j = MathHelper.clamp_int((int)Double.parseDouble(this.field.getText()), 1, 100);
         this.field.setText(j + "");
         this.mc.getSoundHandler().playSound(PositionedSoundRecord.func_147674_a(new ResourceLocation("gui.button.press"), 1.0F));
         PacketDispatcher.wrapper.sendToServer(new AuxButtonPacket(this.emitter.xCoord, this.emitter.yCoord, this.emitter.zCoord, j, 0));
      }

      if (this.guiLeft + 133 <= x && this.guiLeft + 133 + 18 > x && this.guiTop + 52 < y && this.guiTop + 52 + 18 >= y) {
         this.mc.getSoundHandler().playSound(PositionedSoundRecord.func_147674_a(new ResourceLocation("gui.button.press"), 1.0F));
         PacketDispatcher.wrapper.sendToServer(new AuxButtonPacket(this.emitter.xCoord, this.emitter.yCoord, this.emitter.zCoord, 0, 1));
      }
   }

   protected void drawGuiContainerForegroundLayer(int i, int j) {
      String name = I18n.format(this.emitter.getInventoryName(), new Object[0]);
      this.fontRendererObj.drawString(name, this.xSize / 2 - this.fontRendererObj.getStringWidth(name) / 2, 6, 4210752);
      this.fontRendererObj.drawString("Output: " + BobMathUtil.getShortNumber(this.emitter.prev) + "Spk", 50, 30, 16744319);
      this.fontRendererObj.drawString(I18n.format("container.inventory", new Object[0]), 8, this.ySize - 96 + 2, 4210752);
   }

   protected void drawGuiContainerBackgroundLayer(float p_146976_1_, int p_146976_2_, int p_146976_3_) {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
      this.drawTexturedModalRect(this.guiLeft, this.guiTop, 0, 0, this.xSize, this.ySize);
      if (this.field.isFocused()) {
         this.drawTexturedModalRect(this.guiLeft + 53, this.guiTop + 53, 210, 4, 34, 16);
      }

      if (this.emitter.isOn) {
         this.drawTexturedModalRect(this.guiLeft + 133, this.guiTop + 52, 192, 0, 18, 18);
      }

      this.drawTexturedModalRect(this.guiLeft + 53, this.guiTop + 45, 210, 0, this.emitter.watts * 34 / 100, 4);
      int i = (int)this.emitter.getPowerScaled(52L);
      this.drawTexturedModalRect(this.guiLeft + 26, this.guiTop + 69 - i, 176, 52 - i, 16, i);
      this.field.drawTextBox();
      this.emitter.tank.renderTank(this.guiLeft + 8, this.guiTop + 69, this.zLevel, 16, 52);
   }

   protected void keyTyped(char p_73869_1_, int p_73869_2_) {
      if (!this.field.textboxKeyTyped(p_73869_1_, p_73869_2_)) {
         super.keyTyped(p_73869_1_, p_73869_2_);
      }
   }

   public void onGuiClosed() {
      Keyboard.enableRepeatEvents(false);
   }
}

package com.hbm.inventory.gui;

import com.hbm.packet.PacketDispatcher;
import com.hbm.packet.toserver.NBTControlPacket;
import com.hbm.tileentity.machine.rbmk.TileEntityRBMKGauge;
import com.hbm.util.i18n.I18nUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;

public class GUIScreenRBMKGauge extends GuiScreen {
   private static ResourceLocation texture = new ResourceLocation("hbm:textures/gui/machine/gui_rbmk_gauge.png");
   public TileEntityRBMKGauge gauge;
   protected int xSize = 256;
   protected int ySize = 204;
   protected int guiLeft;
   protected int guiTop;
   protected GuiTextField[] color = new GuiTextField[4];
   protected GuiTextField[] label = new GuiTextField[4];
   protected GuiTextField[] rtty = new GuiTextField[4];
   protected GuiTextField[] min = new GuiTextField[4];
   protected GuiTextField[] max = new GuiTextField[4];
   protected boolean[] active = new boolean[4];
   protected boolean[] polling = new boolean[4];

   public GUIScreenRBMKGauge(TileEntityRBMKGauge gauge) {
      this.gauge = gauge;
   }

   public void initGui() {
      super.initGui();
      this.guiLeft = (this.width - this.xSize) / 2;
      this.guiTop = (this.height - this.ySize) / 2;
      Keyboard.enableRepeatEvents(true);
      int oX = 4;
      int oY = 4;

      for (int i = 0; i < 4; i++) {
         String col = Integer.toHexString(this.gauge.gauges[i].color);

         while (col.length() < 6) {
            col = "0" + col;
         }

         this.color[i] = new GuiTextField(this.fontRendererObj, this.guiLeft + 27 + oX, this.guiTop + 55 + oY + i * 36, 72 - oX * 2, 14);
         GUIScreenRBMKKeyPad.setupTextFieldStandard(this.color[i], 6, col);
         this.label[i] = new GuiTextField(this.fontRendererObj, this.guiLeft + 175 + oX, this.guiTop + 55 + oY + i * 36, 72 - oX * 2, 14);
         GUIScreenRBMKKeyPad.setupTextFieldStandard(this.label[i], 15, this.gauge.gauges[i].label);
         this.rtty[i] = new GuiTextField(this.fontRendererObj, this.guiLeft + 27 + oX, this.guiTop + 73 + oY + i * 36, 72 - oX * 2, 14);
         GUIScreenRBMKKeyPad.setupTextFieldStandard(this.rtty[i], 15, this.gauge.gauges[i].rtty);
         this.min[i] = new GuiTextField(this.fontRendererObj, this.guiLeft + 121 + oX, this.guiTop + 73 + oY + i * 36, 52 - oX * 2, 14);
         GUIScreenRBMKKeyPad.setupTextFieldStandard(this.min[i], 32, this.gauge.gauges[i].min + "");
         this.max[i] = new GuiTextField(this.fontRendererObj, this.guiLeft + 195 + oX, this.guiTop + 73 + oY + i * 36, 52 - oX * 2, 14);
         GUIScreenRBMKKeyPad.setupTextFieldStandard(this.max[i], 32, this.gauge.gauges[i].max + "");
         this.active[i] = this.gauge.gauges[i].active;
         this.polling[i] = this.gauge.gauges[i].polling;
      }
   }

   public void drawScreen(int mouseX, int mouseY, float f) {
      this.drawDefaultBackground();
      this.drawGuiContainerBackgroundLayer(f, mouseX, mouseY);
      GL11.glDisable(2896);
      this.drawGuiContainerForegroundLayer(mouseX, mouseY);
      GL11.glEnable(2896);
   }

   private void drawGuiContainerForegroundLayer(int x, int y) {
      String name = I18nUtil.resolveKey("container.rbmkGauge");
      this.fontRendererObj.drawString(name, this.guiLeft + this.xSize / 2 - this.fontRendererObj.getStringWidth(name) / 2, this.guiTop + 6, 4210752);
   }

   private void drawGuiContainerBackgroundLayer(float f, int mouseX, int mouseY) {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
      this.drawTexturedModalRect(this.guiLeft, this.guiTop, 0, 0, this.xSize, this.ySize);

      for (int i = 0; i < 4; i++) {
         if (this.active[i]) {
            this.drawTexturedModalRect(this.guiLeft + 111, this.guiTop + i * 36 + 54, 18, 204, 16, 16);
         }

         if (this.polling[i]) {
            this.drawTexturedModalRect(this.guiLeft + 128, this.guiTop + i * 36 + 53, 0, 204, 18, 18);
         }
      }

      for (int i = 0; i < 4; i++) {
         this.color[i].drawTextBox();
         this.label[i].drawTextBox();
         this.rtty[i].drawTextBox();
         this.min[i].drawTextBox();
         this.max[i].drawTextBox();
      }
   }

   protected void mouseClicked(int x, int y, int b) {
      super.mouseClicked(x, y, b);

      for (int i = 0; i < 4; i++) {
         if (this.guiLeft + 111 <= x && this.guiLeft + 111 + 16 > x && this.guiTop + i * 36 + 54 < y && this.guiTop + i * 36 + 54 + 16 >= y) {
            this.active[i] = !this.active[i];
            this.mc
               .getSoundHandler()
               .playSound(PositionedSoundRecord.func_147674_a(new ResourceLocation("gui.button.press"), 0.5F + (this.active[i] ? 0.25F : 0.0F)));
            return;
         }

         if (this.guiLeft + 128 <= x && this.guiLeft + 128 + 18 > x && this.guiTop + i * 36 + 53 < y && this.guiTop + i * 36 + 53 + 18 >= y) {
            this.polling[i] = !this.polling[i];
            this.mc
               .getSoundHandler()
               .playSound(PositionedSoundRecord.func_147674_a(new ResourceLocation("gui.button.press"), 0.5F + (this.polling[i] ? 0.25F : 0.0F)));
            return;
         }
      }

      if (this.guiLeft + 209 <= x && this.guiLeft + 209 + 18 > x && this.guiTop + 17 < y && this.guiTop + 17 + 18 >= y) {
         this.mc.getSoundHandler().playSound(PositionedSoundRecord.func_147674_a(new ResourceLocation("gui.button.press"), 1.0F));
         NBTTagCompound data = new NBTTagCompound();
         byte active = 0;
         byte polling = 0;

         for (int i = 0; i < 4; i++) {
            if (this.active[i]) {
               active = (byte)(active | 1 << i);
            }

            if (this.polling[i]) {
               polling = (byte)(polling | 1 << i);
            }
         }

         data.setByte("active", active);
         data.setByte("polling", polling);

         for (int i = 0; i < 4; i++) {
            try {
               data.setInteger("color" + i, Integer.parseInt(this.color[i].getText(), 16));
            } catch (Exception var11) {
            }

            data.setString("label" + i, this.label[i].getText());
            data.setString("rtty" + i, this.rtty[i].getText());

            try {
               data.setInteger("min" + i, Integer.parseInt(this.min[i].getText()));
            } catch (Exception var10) {
            }

            try {
               data.setInteger("max" + i, Integer.parseInt(this.max[i].getText()));
            } catch (Exception var9) {
            }
         }

         PacketDispatcher.wrapper.sendToServer(new NBTControlPacket(data, this.gauge.xCoord, this.gauge.yCoord, this.gauge.zCoord));
      } else {
         for (int i = 0; i < 4; i++) {
            this.color[i].mouseClicked(x, y, b);
            this.label[i].mouseClicked(x, y, b);
            this.rtty[i].mouseClicked(x, y, b);
            this.min[i].mouseClicked(x, y, b);
            this.max[i].mouseClicked(x, y, b);
         }
      }
   }

   protected void keyTyped(char c, int b) {
      for (int i = 0; i < 4; i++) {
         if (this.color[i].textboxKeyTyped(c, b)) {
            return;
         }

         if (this.label[i].textboxKeyTyped(c, b)) {
            return;
         }

         if (this.rtty[i].textboxKeyTyped(c, b)) {
            return;
         }

         if (this.min[i].textboxKeyTyped(c, b)) {
            return;
         }

         if (this.max[i].textboxKeyTyped(c, b)) {
            return;
         }
      }

      if (b == 1 || b == this.mc.gameSettings.keyBindInventory.getKeyCode()) {
         this.mc.thePlayer.closeScreen();
         this.mc.setIngameFocus();
      }
   }

   public void onGuiClosed() {
      Keyboard.enableRepeatEvents(false);
   }

   public boolean doesGuiPauseGame() {
      return false;
   }
}

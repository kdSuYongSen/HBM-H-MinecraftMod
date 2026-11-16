package com.hbm.inventory.gui;

import com.hbm.packet.PacketDispatcher;
import com.hbm.packet.toserver.NBTControlPacket;
import com.hbm.tileentity.machine.rbmk.TileEntityRBMKKeyPad;
import com.hbm.util.i18n.I18nUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;

public class GUIScreenRBMKKeyPad extends GuiScreen {
   private static ResourceLocation texture = new ResourceLocation("hbm:textures/gui/machine/gui_rbmk_keypad.png");
   public TileEntityRBMKKeyPad keypad;
   protected int xSize = 256;
   protected int ySize = 204;
   protected int guiLeft;
   protected int guiTop;
   protected GuiTextField[] color = new GuiTextField[4];
   protected GuiTextField[] label = new GuiTextField[4];
   protected GuiTextField[] rtty = new GuiTextField[4];
   protected GuiTextField[] cmd = new GuiTextField[4];
   protected boolean[] active = new boolean[4];
   protected boolean[] polling = new boolean[4];

   public GUIScreenRBMKKeyPad(TileEntityRBMKKeyPad keypad) {
      this.keypad = keypad;
      this.xSize = 256;
      this.ySize = 204;
   }

   public static void setupTextFieldStandard(GuiTextField field, int length, String def) {
      field.setTextColor(65280);
      field.setDisabledTextColour(65280);
      field.setEnableBackgroundDrawing(false);
      field.setMaxStringLength(length);
      field.setText(def != null ? def : "");
   }

   public void initGui() {
      super.initGui();
      this.guiLeft = (this.width - this.xSize) / 2;
      this.guiTop = (this.height - this.ySize) / 2;
      Keyboard.enableRepeatEvents(true);
      int oX = 4;
      int oY = 4;

      for (int i = 0; i < 4; i++) {
         String col = Integer.toHexString(this.keypad.keys[i].color);

         while (col.length() < 6) {
            col = "0" + col;
         }

         this.color[i] = new GuiTextField(this.fontRendererObj, this.guiLeft + 27 + oX, this.guiTop + 55 + oY + i * 36, 72 - oX * 2, 14);
         setupTextFieldStandard(this.color[i], 6, col);
         this.label[i] = new GuiTextField(this.fontRendererObj, this.guiLeft + 175 + oX, this.guiTop + 55 + oY + i * 36, 72 - oX * 2, 14);
         setupTextFieldStandard(this.label[i], 15, this.keypad.keys[i].label);
         this.rtty[i] = new GuiTextField(this.fontRendererObj, this.guiLeft + 27 + oX, this.guiTop + 73 + oY + i * 36, 72 - oX * 2, 14);
         setupTextFieldStandard(this.rtty[i], 15, this.keypad.keys[i].rtty);
         this.cmd[i] = new GuiTextField(this.fontRendererObj, this.guiLeft + 121 + oX, this.guiTop + 73 + oY + i * 36, 126 - oX * 2, 14);
         setupTextFieldStandard(this.cmd[i], 32, this.keypad.keys[i].command);
         this.active[i] = this.keypad.keys[i].active;
         this.polling[i] = this.keypad.keys[i].polling;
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
      String name = I18nUtil.resolveKey("container.rbmkKeyPad");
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
         this.cmd[i].drawTextBox();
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
            } catch (Exception var9) {
            }

            data.setString("label" + i, this.label[i].getText());
            data.setString("rtty" + i, this.rtty[i].getText());
            data.setString("cmd" + i, this.cmd[i].getText());
         }

         PacketDispatcher.wrapper.sendToServer(new NBTControlPacket(data, this.keypad.xCoord, this.keypad.yCoord, this.keypad.zCoord));
      } else {
         for (int i = 0; i < 4; i++) {
            this.color[i].mouseClicked(x, y, b);
            this.label[i].mouseClicked(x, y, b);
            this.rtty[i].mouseClicked(x, y, b);
            this.cmd[i].mouseClicked(x, y, b);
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

         if (this.cmd[i].textboxKeyTyped(c, b)) {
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

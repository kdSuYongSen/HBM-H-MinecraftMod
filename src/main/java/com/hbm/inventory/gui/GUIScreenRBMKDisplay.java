package com.hbm.inventory.gui;

import com.hbm.packet.PacketDispatcher;
import com.hbm.packet.toserver.NBTControlPacket;
import com.hbm.tileentity.machine.rbmk.TileEntityRBMKNumitron;
import com.hbm.util.i18n.I18nUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;

public class GUIScreenRBMKDisplay extends GuiScreen {
   private static ResourceLocation texture = new ResourceLocation("hbm:textures/gui/machine/gui_rbmk_numitron.png");
   public TileEntityRBMKNumitron display;
   protected int xSize = 256;
   protected int ySize = 150;
   protected int guiLeft;
   protected int guiTop;
   protected GuiTextField[] label = new GuiTextField[2];
   protected GuiTextField[] rtty = new GuiTextField[2];
   protected boolean[] active = new boolean[2];
   protected boolean[] polling = new boolean[2];
   protected boolean[] shorten_number = new boolean[2];
   protected boolean[] leading_zeroes = new boolean[2];

   public GUIScreenRBMKDisplay(TileEntityRBMKNumitron display) {
      this.display = display;
   }

   public void initGui() {
      super.initGui();
      this.guiLeft = (this.width - this.xSize) / 2;
      this.guiTop = (this.height - this.ySize) / 2;
      Keyboard.enableRepeatEvents(true);
      int oX = 4;
      int oY = 4;

      for (int i = 0; i < 2; i++) {
         this.label[i] = new GuiTextField(this.fontRendererObj, this.guiLeft + 27 + oX, this.guiTop + 73 + oY + i * 54, 85 - oX * 2, 14);
         GUIScreenRBMKKeyPad.setupTextFieldStandard(this.label[i], 30, this.display.displays[i].label);
         this.rtty[i] = new GuiTextField(this.fontRendererObj, this.guiLeft + 27 + oX, this.guiTop + 55 + oY + i * 54, 85 - oX * 2, 14);
         GUIScreenRBMKKeyPad.setupTextFieldStandard(this.rtty[i], 15, this.display.displays[i].rtty);
         this.active[i] = this.display.displays[i].active;
         this.polling[i] = this.display.displays[i].polling;
         this.shorten_number[i] = this.display.displays[i].shorten_number;
         this.leading_zeroes[i] = this.display.displays[i].leading_zeroes;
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
      String name = I18nUtil.resolveKey("container.rbmkNumitron");
      this.fontRendererObj.drawString(name, this.guiLeft + this.xSize / 2 - this.fontRendererObj.getStringWidth(name) / 2, this.guiTop + 6, 4210752);
   }

   private void drawGuiContainerBackgroundLayer(float f, int mouseX, int mouseY) {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
      this.drawTexturedModalRect(this.guiLeft, this.guiTop, 0, 0, this.xSize, this.ySize);

      for (int i = 0; i < 2; i++) {
         if (this.active[i]) {
            this.drawTexturedModalRect(this.guiLeft + 124, this.guiTop + i * 54 + 54, 18, 150, 16, 16);
         }

         if (this.polling[i]) {
            this.drawTexturedModalRect(this.guiLeft + 159, this.guiTop + i * 54 + 53, 0, 150, 18, 18);
         }

         if (this.shorten_number[i]) {
            this.drawTexturedModalRect(this.guiLeft + 195, this.guiTop + i * 54 + 53, 34, 150, 18, 18);
         }

         if (this.leading_zeroes[i]) {
            this.drawTexturedModalRect(this.guiLeft + 231, this.guiTop + i * 54 + 53, 52, 150, 18, 18);
         }
      }

      for (int i = 0; i < 2; i++) {
         this.label[i].drawTextBox();
         this.rtty[i].drawTextBox();
      }
   }

   protected void mouseClicked(int x, int y, int b) {
      super.mouseClicked(x, y, b);

      for (int i = 0; i < 2; i++) {
         if (this.guiLeft + 124 <= x && this.guiLeft + 124 + 16 > x && this.guiTop + i * 54 + 54 < y && this.guiTop + i * 54 + 54 + 16 >= y) {
            this.active[i] = !this.active[i];
            this.mc
               .getSoundHandler()
               .playSound(PositionedSoundRecord.func_147674_a(new ResourceLocation("gui.button.press"), 0.5F + (this.active[i] ? 0.25F : 0.0F)));
            return;
         }

         if (this.guiLeft + 159 <= x && this.guiLeft + 159 + 18 > x && this.guiTop + i * 54 + 53 < y && this.guiTop + i * 54 + 53 + 18 >= y) {
            this.polling[i] = !this.polling[i];
            this.mc
               .getSoundHandler()
               .playSound(PositionedSoundRecord.func_147674_a(new ResourceLocation("gui.button.press"), 0.5F + (this.polling[i] ? 0.25F : 0.0F)));
            return;
         }

         if (this.guiLeft + 195 <= x && this.guiLeft + 195 + 18 > x && this.guiTop + i * 54 + 53 < y && this.guiTop + i * 54 + 53 + 18 >= y) {
            this.shorten_number[i] = !this.shorten_number[i];
            this.mc
               .getSoundHandler()
               .playSound(PositionedSoundRecord.func_147674_a(new ResourceLocation("gui.button.press"), 0.5F + (this.shorten_number[i] ? 0.25F : 0.0F)));
            return;
         }

         if (this.guiLeft + 231 <= x && this.guiLeft + 231 + 18 > x && this.guiTop + i * 54 + 53 < y && this.guiTop + i * 54 + 53 + 18 >= y) {
            this.leading_zeroes[i] = !this.leading_zeroes[i];
            this.mc
               .getSoundHandler()
               .playSound(PositionedSoundRecord.func_147674_a(new ResourceLocation("gui.button.press"), 0.5F + (this.leading_zeroes[i] ? 0.25F : 0.0F)));
            return;
         }
      }

      if (this.guiLeft + 209 <= x && this.guiLeft + 209 + 18 > x && this.guiTop + 17 < y && this.guiTop + 17 + 18 >= y) {
         this.mc.getSoundHandler().playSound(PositionedSoundRecord.func_147674_a(new ResourceLocation("gui.button.press"), 1.0F));
         NBTTagCompound data = new NBTTagCompound();
         byte active = 0;
         byte polling = 0;
         byte shorten_number = 0;
         byte leading_zeroes = 0;

         for (int i = 0; i < 2; i++) {
            if (this.active[i]) {
               active = (byte)(active | 1 << i);
            }

            if (this.polling[i]) {
               polling = (byte)(polling | 1 << i);
            }

            if (this.shorten_number[i]) {
               shorten_number = (byte)(shorten_number | 1 << i);
            }

            if (this.leading_zeroes[i]) {
               leading_zeroes = (byte)(leading_zeroes | 1 << i);
            }
         }

         data.setByte("active", active);
         data.setByte("polling", polling);
         data.setByte("shorten_number", shorten_number);
         data.setByte("leading_zeroes", leading_zeroes);

         for (int i = 0; i < 2; i++) {
            data.setString("label" + i, this.label[i].getText());
            data.setString("rtty" + i, this.rtty[i].getText());
         }

         PacketDispatcher.wrapper.sendToServer(new NBTControlPacket(data, this.display.xCoord, this.display.yCoord, this.display.zCoord));
      } else {
         for (int i = 0; i < 2; i++) {
            this.label[i].mouseClicked(x, y, b);
            this.rtty[i].mouseClicked(x, y, b);
         }
      }
   }

   protected void keyTyped(char c, int b) {
      for (int i = 0; i < 2; i++) {
         if (this.label[i].textboxKeyTyped(c, b)) {
            return;
         }

         if (this.rtty[i].textboxKeyTyped(c, b)) {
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

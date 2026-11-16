package com.hbm.inventory.gui;

import com.hbm.packet.PacketDispatcher;
import com.hbm.packet.toserver.NBTControlPacket;
import com.hbm.tileentity.network.TileEntityRadioTelex;
import java.util.Arrays;
import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ChatAllowedCharacters;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;

public class GUIScreenRadioTelex extends GuiScreen {
   protected static final ResourceLocation texture = new ResourceLocation("hbm:textures/gui/machine/gui_telex.png");
   protected TileEntityRadioTelex telex;
   protected int xSize = 256;
   protected int ySize = 244;
   protected int guiLeft;
   protected int guiTop;
   protected GuiTextField txFrequency;
   protected GuiTextField rxFrequency;
   protected boolean textFocus = false;
   protected String[] txBuffer;
   protected int cursorPos = 0;

   public GUIScreenRadioTelex(TileEntityRadioTelex tile) {
      this.telex = tile;
      this.txBuffer = new String[tile.txBuffer.length];

      for (int i = 0; i < this.txBuffer.length; i++) {
         this.txBuffer[i] = tile.txBuffer[i];
      }

      for (int i = 4; i > 0; i--) {
         if (!this.txBuffer[i].isEmpty()) {
            this.cursorPos = i;
            break;
         }
      }
   }

   public void initGui() {
      super.initGui();
      this.guiLeft = (this.width - this.xSize) / 2;
      this.guiTop = (this.height - this.ySize) / 2;
      Keyboard.enableRepeatEvents(true);
      this.txFrequency = new GuiTextField(this.fontRendererObj, this.guiLeft + 29, this.guiTop + 110, 90, 14);
      this.txFrequency.setTextColor(65280);
      this.txFrequency.setDisabledTextColour(65280);
      this.txFrequency.setEnableBackgroundDrawing(false);
      this.txFrequency.setMaxStringLength(10);
      this.txFrequency.setText(this.telex.txChannel == null ? "" : this.telex.txChannel);
      this.rxFrequency = new GuiTextField(this.fontRendererObj, this.guiLeft + 29, this.guiTop + 224, 90, 14);
      this.rxFrequency.setTextColor(65280);
      this.rxFrequency.setDisabledTextColour(65280);
      this.rxFrequency.setEnableBackgroundDrawing(false);
      this.rxFrequency.setMaxStringLength(10);
      this.rxFrequency.setText(this.telex.rxChannel == null ? "" : this.telex.rxChannel);
   }

   public void drawScreen(int mouseX, int mouseY, float f) {
      this.drawDefaultBackground();
      this.drawGuiContainerBackgroundLayer(f, mouseX, mouseY);
      GL11.glDisable(2896);
      this.drawGuiContainerForegroundLayer(mouseX, mouseY);
      GL11.glEnable(2896);
   }

   private void drawGuiContainerForegroundLayer(int x, int y) {
      if (this.checkClick(x, y, 7, 85, 18, 18)) {
         this.func_146283_a(Arrays.asList(EnumChatFormatting.GOLD + "BELL", "Plays a bell when this character is received"), x, y);
      }

      if (this.checkClick(x, y, 27, 85, 18, 18)) {
         this.func_146283_a(Arrays.asList(EnumChatFormatting.GOLD + "PRINT", "Forces recipient to print message after transmission ends"), x, y);
      }

      if (this.checkClick(x, y, 47, 85, 18, 18)) {
         this.func_146283_a(Arrays.asList(EnumChatFormatting.GOLD + "CLEAR SCREEN", "Wipes message buffer when this character is received"), x, y);
      }

      if (this.checkClick(x, y, 67, 85, 18, 18)) {
         this.func_146283_a(Arrays.asList(EnumChatFormatting.GOLD + "FORMAT", "Inserts format character for message formatting"), x, y);
      }

      if (this.checkClick(x, y, 87, 85, 18, 18)) {
         this.func_146283_a(Arrays.asList(EnumChatFormatting.GOLD + "PAUSE", "Pauses message transmission for one second"), x, y);
      }

      if (this.checkClick(x, y, 127, 105, 18, 18)) {
         this.func_146283_a(Arrays.asList(EnumChatFormatting.GREEN + "SAVE ID"), x, y);
      }

      if (this.checkClick(x, y, 147, 105, 18, 18)) {
         this.func_146283_a(Arrays.asList(EnumChatFormatting.YELLOW + "SEND MESSAGE"), x, y);
      }

      if (this.checkClick(x, y, 167, 105, 18, 18)) {
         this.func_146283_a(Arrays.asList(EnumChatFormatting.RED + "DELETE MESSAGE BUFFER"), x, y);
      }

      if (this.checkClick(x, y, 127, 219, 18, 18)) {
         this.func_146283_a(Arrays.asList(EnumChatFormatting.GREEN + "SAVE ID"), x, y);
      }

      if (this.checkClick(x, y, 147, 219, 18, 18)) {
         this.func_146283_a(Arrays.asList(EnumChatFormatting.AQUA + "PRINT MESSAGE"), x, y);
      }

      if (this.checkClick(x, y, 167, 219, 18, 18)) {
         this.func_146283_a(Arrays.asList(EnumChatFormatting.RED + "CLEAR SCREEN"), x, y);
      }
   }

   private void drawGuiContainerBackgroundLayer(float f, int mouseX, int mouseY) {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
      this.drawTexturedModalRect(this.guiLeft, this.guiTop, 0, 0, this.xSize, this.ySize);
      this.txFrequency.drawTextBox();
      this.rxFrequency.drawTextBox();

      for (int line = 0; line < 5; line++) {
         String text = this.txBuffer[line];
         int y = 11 + 14 * line;
         String format = EnumChatFormatting.RESET + "";

         for (int index = 0; index < text.length(); index++) {
            int x = 11 + 7 * index;
            char c = text.charAt(index);
            x += (7 - this.fontRendererObj.getCharWidth(c)) / 2;
            if (c == 167 && text.length() > index + 1) {
               format = "\u00a7" + text.charAt(index + 1);
               x -= 3;
            }

            String glyph = format + c;
            if (c == 7) {
               glyph = EnumChatFormatting.RED + "B";
            }

            if (c == '\f') {
               glyph = EnumChatFormatting.RED + "P";
            }

            if (c == 127) {
               glyph = EnumChatFormatting.RED + "<";
            }

            if (c == 22) {
               glyph = EnumChatFormatting.RED + "W";
            }

            this.fontRendererObj.drawString(glyph, this.guiLeft + x, this.guiTop + y, 65280);
         }

         if (System.currentTimeMillis() % 1000L < 500L && this.textFocus) {
            int xx = Math.max(11 + 7 * (text.length() - 1) + 7, 11);
            if (this.cursorPos == line) {
               this.fontRendererObj.drawString("|", this.guiLeft + xx, this.guiTop + y, 65280);
            }
         }
      }

      for (int line = 0; line < 5; line++) {
         String text = this.telex.rxBuffer[line];
         int y = 145 + 14 * line;
         String format = EnumChatFormatting.RESET + "";
         int xx = 11;

         for (int index = 0; index < text.length(); index++) {
            char cx = text.charAt(index);
            xx += (7 - this.fontRendererObj.getCharWidth(cx)) / 2;
            if (cx == 167 && text.length() > index + 1) {
               format = "\u00a7" + text.charAt(index + 1);
               cx = ' ';
            } else if (cx == 167) {
               cx = ' ';
            } else if (index > 0 && text.charAt(index - 1) == 167) {
               cx = ' ';
               xx -= 14;
            }

            String glyphx = format + cx;
            this.fontRendererObj.drawString(glyphx, this.guiLeft + xx, this.guiTop + y, 65280);
            xx += 7;
         }
      }

      GL11.glDisable(3553);
      GL11.glDisable(2896);
      GL11.glLineWidth(3.0F);
      Random rand = new Random(this.telex.sendingChar);
      Tessellator tess = Tessellator.instance;
      tess.startDrawing(1);
      tess.setColorOpaque_I(65280);
      double offset = 0.0;

      for (int i = 0; i < 48; i++) {
         tess.addVertex(this.guiLeft + 199 + i, this.guiTop + 93.5 + offset, this.zLevel + 10.0F);
         if (this.telex.sendingChar != ' ' && i > 4 && i < 43) {
            offset = rand.nextGaussian() * 7.0;
         } else {
            offset = 0.0;
         }

         offset = MathHelper.clamp_double(offset, -7.0, 7.0);
         tess.addVertex(this.guiLeft + 199 + i + 1, this.guiTop + 93.5 + offset, this.zLevel + 10.0F);
      }

      tess.draw();
      GL11.glEnable(3553);
   }

   protected void mouseClicked(int x, int y, int i) {
      super.mouseClicked(x, y, i);
      this.txFrequency.mouseClicked(x, y, i);
      this.rxFrequency.mouseClicked(x, y, i);
      if (this.guiLeft + 7 <= x && this.guiLeft + 7 + 242 > x && this.guiTop + 7 < y && this.guiTop + 7 + 74 >= y) {
         this.textFocus = true;
      } else {
         this.textFocus = false;
      }

      char character = 0;
      String cmd = null;
      if (this.checkClick(x, y, 7, 85, 18, 18)) {
         character = 7;
      }

      if (this.checkClick(x, y, 27, 85, 18, 18)) {
         character = '\f';
      }

      if (this.checkClick(x, y, 47, 85, 18, 18)) {
         character = 127;
      }

      if (this.checkClick(x, y, 67, 85, 18, 18)) {
         character = 167;
      }

      if (this.checkClick(x, y, 87, 85, 18, 18)) {
         character = 22;
      }

      if (this.checkClick(x, y, 127, 105, 18, 18) || this.checkClick(x, y, 127, 219, 18, 18)) {
         cmd = "sve";
      }

      if (this.checkClick(x, y, 147, 105, 18, 18)) {
         cmd = "snd";
      }

      if (this.checkClick(x, y, 167, 105, 18, 18)) {
         cmd = "rxdel";

         for (int j = 0; j < 5; j++) {
            this.txBuffer[j] = "";
         }

         NBTTagCompound data = new NBTTagCompound();

         for (int j = 0; j < 5; j++) {
            data.setString("tx" + j, this.txBuffer[j]);
         }

         PacketDispatcher.wrapper.sendToServer(new NBTControlPacket(data, this.telex.xCoord, this.telex.yCoord, this.telex.zCoord));
      }

      if (this.checkClick(x, y, 147, 219, 18, 18)) {
         cmd = "rxprt";
      }

      if (this.checkClick(x, y, 167, 219, 18, 18)) {
         cmd = "rxcls";
      }

      if (cmd != null) {
         this.mc.getSoundHandler().playSound(PositionedSoundRecord.func_147674_a(new ResourceLocation("gui.button.press"), 1.0F));
         NBTTagCompound data = new NBTTagCompound();
         data.setString("cmd", cmd);
         if ("snd".equals(cmd)) {
            for (int j = 0; j < 5; j++) {
               data.setString("tx" + j, this.txBuffer[j]);
            }
         }

         if ("sve".equals(cmd)) {
            data.setString("txChan", this.txFrequency.getText());
            data.setString("rxChan", this.rxFrequency.getText());
         }

         PacketDispatcher.wrapper.sendToServer(new NBTControlPacket(data, this.telex.xCoord, this.telex.yCoord, this.telex.zCoord));
      }

      if (character != 0) {
         this.mc.getSoundHandler().playSound(PositionedSoundRecord.func_147674_a(new ResourceLocation("gui.button.press"), 1.0F));
         this.setTextFocus();
         this.submitChar(character);
      }
   }

   protected boolean checkClick(int x, int y, int left, int top, int sizeX, int sizeY) {
      return this.guiLeft + left <= x && this.guiLeft + left + sizeX > x && this.guiTop + top < y && this.guiTop + top + sizeY >= y;
   }

   protected void setTextFocus() {
      this.textFocus = true;
      this.txFrequency.setFocused(false);
      this.rxFrequency.setFocused(false);
   }

   protected void keyTyped(char c, int i) {
      if (!this.txFrequency.textboxKeyTyped(c, i)) {
         if (!this.rxFrequency.textboxKeyTyped(c, i)) {
            if (this.textFocus) {
               if (i == 1) {
                  this.textFocus = false;
                  return;
               }

               if (i == 200) {
                  this.cursorPos--;
               }

               if (i == 208) {
                  this.cursorPos++;
               }

               this.cursorPos = MathHelper.clamp_int(this.cursorPos, 0, 4);
               if (ChatAllowedCharacters.isAllowedCharacter(c)) {
                  this.submitChar(c);
                  return;
               }

               if (i == 14 && this.txBuffer[this.cursorPos].length() > 0) {
                  this.txBuffer[this.cursorPos] = this.txBuffer[this.cursorPos].substring(0, this.txBuffer[this.cursorPos].length() - 1);
               }
            }

            if (i == 1 || i == this.mc.gameSettings.keyBindInventory.getKeyCode()) {
               this.mc.thePlayer.closeScreen();
               this.mc.setIngameFocus();
            }
         }
      }
   }

   protected void submitChar(char c) {
      String line = this.txBuffer[this.cursorPos];
      if (line.length() < 33) {
         this.txBuffer[this.cursorPos] = line + c;
      }
   }

   public void onGuiClosed() {
      Keyboard.enableRepeatEvents(false);
      NBTTagCompound data = new NBTTagCompound();

      for (int j = 0; j < 5; j++) {
         data.setString("tx" + j, this.txBuffer[j]);
      }

      PacketDispatcher.wrapper.sendToServer(new NBTControlPacket(data, this.telex.xCoord, this.telex.yCoord, this.telex.zCoord));
   }

   public boolean doesGuiPauseGame() {
      return false;
   }
}

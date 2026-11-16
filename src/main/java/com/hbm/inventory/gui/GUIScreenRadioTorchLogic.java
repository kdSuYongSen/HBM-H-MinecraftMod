package com.hbm.inventory.gui;

import com.hbm.packet.PacketDispatcher;
import com.hbm.packet.toserver.NBTControlPacket;
import com.hbm.tileentity.network.TileEntityRadioTorchLogic;
import com.hbm.util.i18n.I18nUtil;
import java.util.Arrays;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

public class GUIScreenRadioTorchLogic extends GuiScreen {
   protected static final ResourceLocation texture = new ResourceLocation("hbm:textures/gui/machine/gui_rtty_logic_receiver.png");
   protected TileEntityRadioTorchLogic logic;
   protected GuiTextField frequency;
   protected GuiTextField[] map;
   protected int[] conditions;
   protected static final int xSize = 256;
   protected static final int ySize = 204;
   protected int guiLeft;
   protected int guiTop;

   public GUIScreenRadioTorchLogic(TileEntityRadioTorchLogic logic) {
      this.logic = logic;
   }

   public void initGui() {
      super.initGui();
      this.guiLeft = (this.width - 256) / 2;
      this.guiTop = (this.height - 204) / 2;
      Keyboard.enableRepeatEvents(true);
      int oX = 4;
      int oY = 4;
      this.frequency = new GuiTextField(this.fontRendererObj, this.guiLeft + 25 + oX, this.guiTop + 17 + oY, 90 - oX * 2, 14);
      this.frequency.setTextColor(65280);
      this.frequency.setDisabledTextColour(65280);
      this.frequency.setEnableBackgroundDrawing(false);
      this.frequency.setMaxStringLength(15);
      this.frequency.setText(this.logic.channel == null ? "" : this.logic.channel);
      this.map = new GuiTextField[16];
      this.conditions = new int[16];

      for (int i = 0; i < 16; i++) {
         this.map[i] = new GuiTextField(this.fontRendererObj, this.guiLeft + 7 + 130 * (i / 8) + oX + 18, this.guiTop + 53 + 18 * (i % 8) + oY, 54 - oX * 2, 14);
         this.map[i].setTextColor(65280);
         this.map[i].setDisabledTextColour(65280);
         this.map[i].setEnableBackgroundDrawing(false);
         this.map[i].setMaxStringLength(15);
         this.map[i].setText(this.logic.mapping[i] == null ? "" : this.logic.mapping[i]);
         this.conditions[i] = this.logic.conditions[i];
      }
   }

   public void drawScreen(int x, int y, float f) {
      this.drawDefaultBackground();
      this.drawGuiContainerBackgroundLayer(f, x, y);
      GL11.glDisable(2896);
      this.drawGuiContainerForegroundLayer(x, y);
      GL11.glEnable(2896);
      if (this.guiLeft <= x || this.guiLeft + 256 > x || this.guiTop <= y || this.guiTop + 204 > y) {
         if (!Mouse.isButtonDown(0) && !Mouse.isButtonDown(1) && Mouse.next()) {
            for (int j = 0; j < 16; j++) {
               if (this.guiLeft + 7 + 130 * (j / 8) <= x
                  && this.guiLeft + 7 + 18 + 130 * (j / 8) > x
                  && this.guiTop + 53 + 18 * (j % 8) <= y
                  && this.guiTop + 53 + 18 + 18 * (j % 8) > y) {
                  int scroll = Mouse.getEventDWheel();
                  if (scroll > 0) {
                     this.conditions[j] = (this.conditions[j] + 1) % 10;
                  }

                  if (scroll < 0) {
                     this.conditions[j] = (this.conditions[j] + 9) % 10;
                  }

                  return;
               }
            }
         }
      }
   }

   private void drawGuiContainerForegroundLayer(int x, int y) {
      String name = I18nUtil.resolveKey("container.rttyLogic");
      this.fontRendererObj.drawString(name, this.guiLeft + 256 / 2 - this.fontRendererObj.getStringWidth(name) / 2, this.guiTop + 6, 4210752);
      if (this.guiLeft + 137 <= x && this.guiLeft + 137 + 18 > x && this.guiTop + 17 < y && this.guiTop + 17 + 18 >= y) {
         this.func_146283_a(Arrays.asList(this.logic.descending ? "Descending Order" : "Ascending Order"), x, y);
      }

      if (this.guiLeft + 173 <= x && this.guiLeft + 173 + 18 > x && this.guiTop + 17 < y && this.guiTop + 17 + 18 >= y) {
         this.func_146283_a(Arrays.asList(this.logic.polling ? "Polling" : "State Change"), x, y);
      }

      if (this.guiLeft + 209 <= x && this.guiLeft + 209 + 18 > x && this.guiTop + 17 < y && this.guiTop + 17 + 18 >= y) {
         this.func_146283_a(Arrays.asList("Save Settings"), x, y);
      }

      for (int j = 0; j < 16; j++) {
         if (this.guiLeft + 7 + 130 * (j / 8) <= x
            && this.guiLeft + 7 + 18 + 130 * (j / 8) > x
            && this.guiTop + 53 + 18 * (j % 8) <= y
            && this.guiTop + 53 + 18 + 18 * (j % 8) > y) {
            this.func_146283_a(Arrays.asList(I18nUtil.resolveKey("desc.gui.rttyLogic.cond" + this.conditions[j])), x, y);
            break;
         }
      }
   }

   private void drawGuiContainerBackgroundLayer(float f, int mouseX, int mouseY) {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
      this.drawTexturedModalRect(this.guiLeft, this.guiTop, 0, 0, 256, 204);
      if (this.logic.descending) {
         this.drawTexturedModalRect(this.guiLeft + 137, this.guiTop + 17, 0, 204, 18, 18);
      }

      if (this.logic.polling) {
         this.drawTexturedModalRect(this.guiLeft + 173, this.guiTop + 17, 0, 222, 18, 18);
      }

      for (int i = 0; i < 16; i++) {
         if (this.logic.mapping[i].isEmpty()) {
            if (this.conditions[i] != 0) {
               this.drawTexturedModalRect(this.guiLeft + 7 + 130 * (i / 8), this.guiTop + 53 + 18 * (i % 8), 18 + this.conditions[i] * 18, 222, 18, 18);
            }
         } else {
            this.drawTexturedModalRect(this.guiLeft + 7 + 130 * (i / 8), this.guiTop + 53 + 18 * (i % 8), 18 + this.conditions[i] * 18, 204, 18, 18);
            this.drawTexturedModalRect(this.guiLeft + 85 + 130 * (i / 8), this.guiTop + 57 + 18 * (i % 8), 198, 204, 14, 10);
         }
      }

      for (int ix = 0; ix < 16; ix++) {
         this.map[ix].drawTextBox();
      }

      this.frequency.drawTextBox();
   }

   protected void mouseClicked(int x, int y, int i) {
      super.mouseClicked(x, y, i);
      this.frequency.mouseClicked(x, y, i);

      for (int j = 0; j < 16; j++) {
         this.map[j].mouseClicked(x, y, i);
      }

      if (this.guiLeft + 137 <= x && this.guiLeft + 137 + 18 > x && this.guiTop + 17 < y && this.guiTop + 17 + 18 >= y) {
         this.mc.getSoundHandler().playSound(PositionedSoundRecord.func_147674_a(new ResourceLocation("gui.button.press"), 1.0F));
         NBTTagCompound data = new NBTTagCompound();
         data.setBoolean("d", !this.logic.descending);
         PacketDispatcher.wrapper.sendToServer(new NBTControlPacket(data, this.logic.xCoord, this.logic.yCoord, this.logic.zCoord));
      }

      if (this.guiLeft + 173 <= x && this.guiLeft + 173 + 18 > x && this.guiTop + 17 < y && this.guiTop + 17 + 18 >= y) {
         this.mc.getSoundHandler().playSound(PositionedSoundRecord.func_147674_a(new ResourceLocation("gui.button.press"), 1.0F));
         NBTTagCompound data = new NBTTagCompound();
         data.setBoolean("p", !this.logic.polling);
         PacketDispatcher.wrapper.sendToServer(new NBTControlPacket(data, this.logic.xCoord, this.logic.yCoord, this.logic.zCoord));
      }

      if (this.guiLeft + 209 <= x && this.guiLeft + 209 + 18 > x && this.guiTop + 17 < y && this.guiTop + 17 + 18 >= y) {
         this.mc.getSoundHandler().playSound(PositionedSoundRecord.func_147674_a(new ResourceLocation("gui.button.press"), 1.0F));
         NBTTagCompound data = new NBTTagCompound();
         data.setString("c", this.frequency.getText());

         for (int j = 0; j < 16; j++) {
            data.setString("m" + j, this.map[j].getText().isEmpty() ? "" : this.map[j].getText());
         }

         for (int j = 0; j < 16; j++) {
            data.setInteger("c" + j, this.conditions[j]);
         }

         PacketDispatcher.wrapper.sendToServer(new NBTControlPacket(data, this.logic.xCoord, this.logic.yCoord, this.logic.zCoord));
      }

      for (int j = 0; j < 16; j++) {
         if (this.guiLeft + 7 + 130 * (j / 8) <= x
            && this.guiLeft + 7 + 18 + 130 * (j / 8) > x
            && this.guiTop + 53 + 18 * (j % 8) <= y
            && this.guiTop + 53 + 18 + 18 * (j % 8) > y) {
            this.mc.getSoundHandler().playSound(PositionedSoundRecord.func_147674_a(new ResourceLocation("gui.button.press"), 1.0F));
            this.conditions[j] = (this.conditions[j] + 1) % 10;
         }
      }
   }

   protected void keyTyped(char c, int i) {
      if (!this.frequency.textboxKeyTyped(c, i)) {
         for (int j = 0; j < 16; j++) {
            if (this.map[j].textboxKeyTyped(c, i)) {
               return;
            }
         }

         if (i == 1 || i == this.mc.gameSettings.keyBindInventory.getKeyCode()) {
            this.mc.thePlayer.closeScreen();
            this.mc.setIngameFocus();
         }
      }
   }

   public void onGuiClosed() {
      Keyboard.enableRepeatEvents(false);
   }

   public boolean doesGuiPauseGame() {
      return false;
   }
}

package com.hbm.inventory.gui;

import com.hbm.packet.PacketDispatcher;
import com.hbm.packet.toserver.NBTControlPacket;
import com.hbm.tileentity.machine.rbmk.TileEntityRBMKIndicator;
import com.hbm.util.i18n.I18nUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;

public class GUIScreenRBMKIndicator extends GuiScreen {
   private static ResourceLocation texture = new ResourceLocation("hbm:textures/gui/machine/gui_rbmk_indicator.png");
   public TileEntityRBMKIndicator indicator;
   protected int xSize = 256;
   protected int ySize = 258;
   protected int guiLeft;
   protected int guiTop;
   protected GuiTextField[] color = new GuiTextField[6];
   protected GuiTextField[] label = new GuiTextField[6];
   protected GuiTextField[] rtty = new GuiTextField[6];
   protected GuiTextField[] min = new GuiTextField[6];
   protected GuiTextField[] max = new GuiTextField[6];
   protected boolean[] active = new boolean[6];
   protected boolean[] polling = new boolean[6];

   public GUIScreenRBMKIndicator(TileEntityRBMKIndicator indicator) {
      this.indicator = indicator;
   }

   public void initGui() {
      super.initGui();
      this.guiLeft = (this.width - this.xSize) / 2;
      this.guiTop = (this.height - this.ySize) / 2;
      Keyboard.enableRepeatEvents(true);
      int oX = 4;
      int oY = 4;

      for (int i = 0; i < 6; i++) {
         String col = Integer.toHexString(this.indicator.indicators[i].color);

         while (col.length() < 6) {
            col = "0" + col;
         }

         this.color[i] = new GuiTextField(this.fontRendererObj, this.guiLeft + 27 + oX, this.guiTop + 37 + oY + i * 36, 72 - oX * 2, 14);
         GUIScreenRBMKKeyPad.setupTextFieldStandard(this.color[i], 6, col);
         this.label[i] = new GuiTextField(this.fontRendererObj, this.guiLeft + 175 + oX, this.guiTop + 37 + oY + i * 36, 72 - oX * 2, 14);
         GUIScreenRBMKKeyPad.setupTextFieldStandard(this.label[i], 15, this.indicator.indicators[i].label);
         this.rtty[i] = new GuiTextField(this.fontRendererObj, this.guiLeft + 27 + oX, this.guiTop + 55 + oY + i * 36, 72 - oX * 2, 14);
         GUIScreenRBMKKeyPad.setupTextFieldStandard(this.rtty[i], 15, this.indicator.indicators[i].rtty);
         this.min[i] = new GuiTextField(this.fontRendererObj, this.guiLeft + 121 + oX, this.guiTop + 55 + oY + i * 36, 52 - oX * 2, 14);
         GUIScreenRBMKKeyPad.setupTextFieldStandard(this.min[i], 32, this.indicator.indicators[i].min + "");
         this.max[i] = new GuiTextField(this.fontRendererObj, this.guiLeft + 195 + oX, this.guiTop + 55 + oY + i * 36, 52 - oX * 2, 14);
         GUIScreenRBMKKeyPad.setupTextFieldStandard(this.max[i], 32, this.indicator.indicators[i].max + "");
         this.active[i] = this.indicator.indicators[i].active;
         this.polling[i] = this.indicator.indicators[i].polling;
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
      String name = I18nUtil.resolveKey("container.rbmkIndicator");
      this.fontRendererObj.drawString(name, this.guiLeft + this.xSize / 2 - this.fontRendererObj.getStringWidth(name) / 2, this.guiTop + 6, 4210752);
   }

   private void drawGuiContainerBackgroundLayer(float f, int mouseX, int mouseY) {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
      this.drawTexturedModalRect(this.guiLeft, this.guiTop, 0, 0, 256, 143);
      this.drawTexturedModalRect(this.guiLeft, this.guiTop + 143, 0, 35, 256, 115);

      for (int i = 0; i < 6; i++) {
         this.drawTexturedModalRect(this.guiLeft + 102, this.guiTop + 112 + 36 + i * 36, 34 + 8 * i, 150, 8, 8);
         if (this.active[i]) {
            this.drawTexturedModalRect(this.guiLeft + 111, this.guiTop + i * 36 + 36, 18, 150, 16, 16);
         }

         if (this.polling[i]) {
            this.drawTexturedModalRect(this.guiLeft + 128, this.guiTop + i * 36 + 35, 0, 150, 18, 18);
         }
      }

      for (int i = 0; i < 6; i++) {
         this.color[i].drawTextBox();
         this.label[i].drawTextBox();
         this.rtty[i].drawTextBox();
         this.min[i].drawTextBox();
         this.max[i].drawTextBox();
      }
   }

   protected void mouseClicked(int x, int y, int b) {
      super.mouseClicked(x, y, b);

      for (int i = 0; i < 6; i++) {
         if (this.guiLeft + 111 <= x && this.guiLeft + 111 + 16 > x && this.guiTop + i * 36 + 36 < y && this.guiTop + i * 36 + 36 + 16 >= y) {
            this.active[i] = !this.active[i];
            this.mc
               .getSoundHandler()
               .playSound(PositionedSoundRecord.func_147674_a(new ResourceLocation("gui.button.press"), 0.5F + (this.active[i] ? 0.25F : 0.0F)));
            return;
         }

         if (this.guiLeft + 128 <= x && this.guiLeft + 128 + 18 > x && this.guiTop + i * 36 + 35 < y && this.guiTop + i * 36 + 35 + 18 >= y) {
            this.polling[i] = !this.polling[i];
            this.mc
               .getSoundHandler()
               .playSound(PositionedSoundRecord.func_147674_a(new ResourceLocation("gui.button.press"), 0.5F + (this.polling[i] ? 0.25F : 0.0F)));
            return;
         }
      }

      if (this.guiLeft + 209 <= x && this.guiLeft + 209 + 18 > x && this.guiTop + 8 < y && this.guiTop + 8 + 18 >= y) {
         this.mc.getSoundHandler().playSound(PositionedSoundRecord.func_147674_a(new ResourceLocation("gui.button.press"), 1.0F));
         NBTTagCompound data = new NBTTagCompound();
         byte active = 0;
         byte polling = 0;

         for (int i = 0; i < 6; i++) {
            if (this.active[i]) {
               active = (byte)(active | 1 << i);
            }

            if (this.polling[i]) {
               polling = (byte)(polling | 1 << i);
            }
         }

         data.setByte("active", active);
         data.setByte("polling", polling);

         for (int i = 0; i < 6; i++) {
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

         PacketDispatcher.wrapper.sendToServer(new NBTControlPacket(data, this.indicator.xCoord, this.indicator.yCoord, this.indicator.zCoord));
      } else {
         for (int i = 0; i < 6; i++) {
            this.color[i].mouseClicked(x, y, b);
            this.label[i].mouseClicked(x, y, b);
            this.rtty[i].mouseClicked(x, y, b);
            this.min[i].mouseClicked(x, y, b);
            this.max[i].mouseClicked(x, y, b);
         }
      }
   }

   protected void keyTyped(char c, int b) {
      for (int i = 0; i < 6; i++) {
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

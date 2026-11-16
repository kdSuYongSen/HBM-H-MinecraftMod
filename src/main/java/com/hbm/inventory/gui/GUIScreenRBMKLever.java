package com.hbm.inventory.gui;

import com.hbm.packet.PacketDispatcher;
import com.hbm.packet.toserver.NBTControlPacket;
import com.hbm.tileentity.machine.rbmk.TileEntityRBMKLever;
import com.hbm.util.i18n.I18nUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;

public class GUIScreenRBMKLever extends GuiScreen {
   private static ResourceLocation texture = new ResourceLocation("hbm:textures/gui/machine/gui_rbmk_lever.png");
   public TileEntityRBMKLever lever;
   protected int xSize;
   protected int ySize;
   protected int guiLeft;
   protected int guiTop;
   protected GuiTextField[] label = new GuiTextField[4];
   protected GuiTextField[] rtty = new GuiTextField[4];
   protected GuiTextField[] cmdOn = new GuiTextField[4];
   protected GuiTextField[] cmdOff = new GuiTextField[4];
   protected boolean[] active = new boolean[2];
   protected boolean[] polling = new boolean[2];

   public GUIScreenRBMKLever(TileEntityRBMKLever lever) {
      this.lever = lever;
      this.xSize = 256;
      this.ySize = 150;
   }

   public void initGui() {
      super.initGui();
      this.guiLeft = (this.width - this.xSize) / 2;
      this.guiTop = (this.height - this.ySize) / 2;
      Keyboard.enableRepeatEvents(true);
      int oX = 4;
      int oY = 4;

      for (int i = 0; i < 2; i++) {
         this.rtty[i] = new GuiTextField(this.fontRendererObj, this.guiLeft + 27 + oX, this.guiTop + 55 + oY + i * 54, 72 - oX * 2, 14);
         GUIScreenRBMKKeyPad.setupTextFieldStandard(this.rtty[i], 15, this.lever.levers[i].rtty);
         this.label[i] = new GuiTextField(this.fontRendererObj, this.guiLeft + 175 + oX, this.guiTop + 55 + oY + i * 54, 72 - oX * 2, 14);
         GUIScreenRBMKKeyPad.setupTextFieldStandard(this.label[i], 15, this.lever.levers[i].label);
         this.cmdOn[i] = new GuiTextField(this.fontRendererObj, this.guiLeft + 45 + oX, this.guiTop + 73 + oY + i * 54, 81 - oX * 2, 14);
         GUIScreenRBMKKeyPad.setupTextFieldStandard(this.cmdOn[i], 32, this.lever.levers[i].commandOn);
         this.cmdOff[i] = new GuiTextField(this.fontRendererObj, this.guiLeft + 166 + oX, this.guiTop + 73 + oY + i * 54, 81 - oX * 2, 14);
         GUIScreenRBMKKeyPad.setupTextFieldStandard(this.cmdOff[i], 32, this.lever.levers[i].commandOff);
         this.active[i] = this.lever.levers[i].active;
         this.polling[i] = this.lever.levers[i].polling;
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
      String name = I18nUtil.resolveKey("container.rbmkLever");
      this.fontRendererObj.drawString(name, this.guiLeft + this.xSize / 2 - this.fontRendererObj.getStringWidth(name) / 2, this.guiTop + 6, 4210752);
   }

   private void drawGuiContainerBackgroundLayer(float f, int mouseX, int mouseY) {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
      this.drawTexturedModalRect(this.guiLeft, this.guiTop, 0, 0, this.xSize, this.ySize);

      for (int i = 0; i < 2; i++) {
         if (this.active[i]) {
            this.drawTexturedModalRect(this.guiLeft + 111, this.guiTop + i * 54 + 54, 18, 150, 16, 16);
         }

         if (this.polling[i]) {
            this.drawTexturedModalRect(this.guiLeft + 128, this.guiTop + i * 54 + 53, 0, 150, 18, 18);
         }
      }

      for (int i = 0; i < 2; i++) {
         this.label[i].drawTextBox();
         this.rtty[i].drawTextBox();
         this.cmdOn[i].drawTextBox();
         this.cmdOff[i].drawTextBox();
      }
   }

   protected void mouseClicked(int x, int y, int b) {
      super.mouseClicked(x, y, b);

      for (int i = 0; i < 2; i++) {
         if (this.guiLeft + 111 <= x && this.guiLeft + 111 + 16 > x && this.guiTop + i * 54 + 54 < y && this.guiTop + i * 54 + 54 + 16 >= y) {
            this.active[i] = !this.active[i];
            this.mc
               .getSoundHandler()
               .playSound(PositionedSoundRecord.func_147674_a(new ResourceLocation("gui.button.press"), 0.5F + (this.active[i] ? 0.25F : 0.0F)));
            return;
         }

         if (this.guiLeft + 128 <= x && this.guiLeft + 128 + 18 > x && this.guiTop + i * 54 + 53 < y && this.guiTop + i * 54 + 53 + 18 >= y) {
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

         for (int i = 0; i < 2; i++) {
            if (this.active[i]) {
               active = (byte)(active | 1 << i);
            }

            if (this.polling[i]) {
               polling = (byte)(polling | 1 << i);
            }
         }

         data.setByte("active", active);
         data.setByte("polling", polling);

         for (int i = 0; i < 2; i++) {
            data.setString("label" + i, this.label[i].getText());
            data.setString("rtty" + i, this.rtty[i].getText());
            data.setString("cmdOn" + i, this.cmdOn[i].getText());
            data.setString("cmdOff" + i, this.cmdOff[i].getText());
         }

         PacketDispatcher.wrapper.sendToServer(new NBTControlPacket(data, this.lever.xCoord, this.lever.yCoord, this.lever.zCoord));
      } else {
         for (int i = 0; i < 2; i++) {
            this.label[i].mouseClicked(x, y, b);
            this.rtty[i].mouseClicked(x, y, b);
            this.cmdOn[i].mouseClicked(x, y, b);
            this.cmdOff[i].mouseClicked(x, y, b);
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

         if (this.cmdOn[i].textboxKeyTyped(c, b)) {
            return;
         }

         if (this.cmdOff[i].textboxKeyTyped(c, b)) {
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

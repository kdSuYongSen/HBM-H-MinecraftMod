package com.hbm.inventory.gui;

import com.hbm.packet.PacketDispatcher;
import com.hbm.packet.toserver.NBTItemControlPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;
import org.apache.commons.lang3.math.NumberUtils;
import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;

public class GUIScreenSatCoord extends GuiScreen {
   protected static final ResourceLocation texture = new ResourceLocation("hbm:textures/gui/satellites/gui_sat_coord.png");
   protected int xSize = 176;
   protected int ySize = 126;
   protected int guiLeft;
   protected int guiTop;
   private final EntityPlayer player;
   protected ItemStack device;
   private GuiTextField xField;
   private GuiTextField yField;
   private GuiTextField zField;

   public GUIScreenSatCoord(EntityPlayer player) {
      this.player = player;
      this.device = player.getHeldItem();
   }

   public void initGui() {
      super.initGui();
      this.guiLeft = (this.width - this.xSize) / 2;
      this.guiTop = (this.height - this.ySize) / 2;
      Keyboard.enableRepeatEvents(true);
      this.xField = new GuiTextField(this.fontRendererObj, this.guiLeft + 66, this.guiTop + 21, 48, 12);
      this.xField.setTextColor(-1);
      this.xField.setDisabledTextColour(-1);
      this.xField.setEnableBackgroundDrawing(false);
      this.xField.setMaxStringLength(7);
      this.yField = new GuiTextField(this.fontRendererObj, this.guiLeft + 66, this.guiTop + 56, 48, 12);
      this.yField.setTextColor(-1);
      this.yField.setDisabledTextColour(-1);
      this.yField.setEnableBackgroundDrawing(false);
      this.yField.setMaxStringLength(7);
      this.zField = new GuiTextField(this.fontRendererObj, this.guiLeft + 66, this.guiTop + 92, 48, 12);
      this.zField.setTextColor(-1);
      this.zField.setDisabledTextColour(-1);
      this.zField.setEnableBackgroundDrawing(false);
      this.zField.setMaxStringLength(7);
   }

   protected void mouseClicked(int i, int j, int k) {
      super.mouseClicked(i, j, k);
      if (this.device.hasTagCompound() && this.device.stackTagCompound.getBoolean("connected")) {
         this.xField.mouseClicked(i, j, k);
         this.yField.mouseClicked(i, j, k);
         this.zField.mouseClicked(i, j, k);
         if (i >= this.guiLeft + 133
            && i < this.guiLeft + 133 + 18
            && j >= this.guiTop + 52
            && j < this.guiTop + 52 + 18
            && this.player != null
            && NumberUtils.isNumber(this.xField.getText())
            && NumberUtils.isNumber(this.zField.getText())) {
            this.mc.getSoundHandler().playSound(PositionedSoundRecord.func_147674_a(new ResourceLocation("gui.button.press"), 1.0F));
            NBTTagCompound data = new NBTTagCompound();
            data.setInteger("x", (int)Double.parseDouble(this.xField.getText()));
            data.setInteger("z", (int)Double.parseDouble(this.zField.getText()));
            if (NumberUtils.isNumber(this.yField.getText())) {
               data.setInteger("y", (int)Double.parseDouble(this.yField.getText()));
            }

            PacketDispatcher.wrapper.sendToServer(new NBTItemControlPacket(data));
            this.mc.thePlayer.closeScreen();
         }
      }
   }

   public void drawScreen(int mouseX, int mouseY, float f) {
      this.drawDefaultBackground();
      this.drawGuiContainerBackgroundLayer(f, mouseX, mouseY);
      GL11.glEnable(2896);
      GL11.glDisable(2896);
      this.drawGuiContainerForegroundLayer(mouseX, mouseY);
      GL11.glEnable(2896);
   }

   protected void drawGuiContainerForegroundLayer(int i, int j) {
      this.xField.drawTextBox();
      this.yField.drawTextBox();
      this.zField.drawTextBox();
   }

   protected void drawGuiContainerBackgroundLayer(float f, int i, int j) {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
      this.drawTexturedModalRect(this.guiLeft, this.guiTop, 0, 0, this.xSize, this.ySize);
      if (this.xField.isFocused()) {
         this.drawTexturedModalRect(this.guiLeft + 61, this.guiTop + 16, 0, 126, 54, 18);
      }

      if (this.yField.isFocused()) {
         this.drawTexturedModalRect(this.guiLeft + 61, this.guiTop + 52, 0, 126, 54, 18);
      }

      if (this.zField.isFocused()) {
         this.drawTexturedModalRect(this.guiLeft + 61, this.guiTop + 88, 0, 126, 54, 18);
      }

      if (this.device.hasTagCompound() && this.device.stackTagCompound.getBoolean("connected")) {
         this.drawTexturedModalRect(this.guiLeft + 120, this.guiTop + 17, 194, 0, 7, 7);
         this.drawTexturedModalRect(this.guiLeft + 120, this.guiTop + 25, 194, 0, 7, 7);
      }
   }

   protected void keyTyped(char c, int k) {
      if (!this.xField.textboxKeyTyped(c, k)) {
         if (!this.yField.textboxKeyTyped(c, k)) {
            if (!this.zField.textboxKeyTyped(c, k)) {
               super.keyTyped(c, k);
            }
         }
      }
   }

   public boolean doesGuiPauseGame() {
      return false;
   }

   public void onGuiClosed() {
      Keyboard.enableRepeatEvents(false);
   }
}

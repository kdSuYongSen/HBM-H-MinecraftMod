package com.hbm.inventory.gui;

import com.hbm.packet.PacketDispatcher;
import com.hbm.packet.toserver.NBTItemControlPacket;
import com.hbm.util.i18n.I18nUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;

public class GUIRTTYDesignator extends GuiScreen {
   private static ResourceLocation texture = new ResourceLocation("hbm:textures/gui/machine/gui_rtty_designator.png");
   public ItemStack designator;
   public String startingChannel;
   protected int xSize = 184;
   protected int ySize = 42;
   protected int guiLeft;
   protected int guiTop;
   protected GuiTextField chan;

   public GUIRTTYDesignator(ItemStack designator) {
      this.designator = designator;
      if (designator != null && designator.hasTagCompound()) {
         this.startingChannel = designator.stackTagCompound.getString("chan");
      }

      if (this.startingChannel == null) {
         this.startingChannel = "";
      }
   }

   public void initGui() {
      super.initGui();
      this.guiLeft = (this.width - this.xSize) / 2;
      this.guiTop = (this.height - this.ySize) / 2;
      Keyboard.enableRepeatEvents(true);
      int oX = 4;
      int oY = 4;
      this.chan = new GuiTextField(this.fontRendererObj, this.guiLeft + 27 + oX, this.guiTop + 19 + oY, 90 - oX * 2, 14);
      GUIScreenRBMKKeyPad.setupTextFieldStandard(this.chan, 15, this.startingChannel);
   }

   public void drawScreen(int mouseX, int mouseY, float f) {
      this.drawDefaultBackground();
      this.drawGuiContainerBackgroundLayer(f, mouseX, mouseY);
      GL11.glDisable(2896);
      this.drawGuiContainerForegroundLayer(mouseX, mouseY);
      GL11.glEnable(2896);
   }

   private void drawGuiContainerForegroundLayer(int x, int y) {
      String name = I18nUtil.resolveKey("container.rttyDesignator");
      this.fontRendererObj.drawString(name, this.guiLeft + this.xSize / 2 - this.fontRendererObj.getStringWidth(name) / 2, this.guiTop + 6, 4210752);
   }

   private void drawGuiContainerBackgroundLayer(float f, int mouseX, int mouseY) {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
      this.drawTexturedModalRect(this.guiLeft, this.guiTop, 0, 0, this.xSize, this.ySize);
      this.chan.drawTextBox();
   }

   protected void mouseClicked(int x, int y, int b) {
      super.mouseClicked(x, y, b);
      if (this.guiLeft + 137 <= x && this.guiLeft + 137 + 18 > x && this.guiTop + 17 < y && this.guiTop + 17 + 18 >= y) {
         this.mc.getSoundHandler().playSound(PositionedSoundRecord.func_147674_a(new ResourceLocation("gui.button.press"), 1.0F));
         NBTTagCompound data = new NBTTagCompound();
         data.setString("chan", this.chan.getText());
         PacketDispatcher.wrapper.sendToServer(new NBTItemControlPacket(data));
      } else {
         this.chan.mouseClicked(x, y, b);
      }
   }

   protected void keyTyped(char c, int b) {
      if (!this.chan.textboxKeyTyped(c, b)) {
         if (b == 1 || b == this.mc.gameSettings.keyBindInventory.getKeyCode()) {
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

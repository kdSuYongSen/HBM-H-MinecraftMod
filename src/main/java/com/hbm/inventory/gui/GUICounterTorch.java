package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerCounterTorch;
import com.hbm.module.ModulePatternMatcher;
import com.hbm.packet.PacketDispatcher;
import com.hbm.packet.toserver.NBTControlPacket;
import com.hbm.tileentity.network.TileEntityRadioTorchCounter;
import com.hbm.util.i18n.I18nUtil;
import java.util.Arrays;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Slot;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;

public class GUICounterTorch extends GuiInfoContainer {
   protected static final ResourceLocation texture = new ResourceLocation("hbm:textures/gui/machine/gui_rtty_counter.png");
   protected TileEntityRadioTorchCounter counter;
   protected GuiTextField[] frequency;

   public GUICounterTorch(InventoryPlayer invPlayer, TileEntityRadioTorchCounter counter) {
      super(new ContainerCounterTorch(invPlayer, counter));
      this.counter = counter;
      this.xSize = 218;
      this.ySize = 238;
   }

   public void initGui() {
      super.initGui();
      Keyboard.enableRepeatEvents(true);
      this.frequency = new GuiTextField[3];

      for (int i = 0; i < 3; i++) {
         this.frequency[i] = new GuiTextField(this.fontRendererObj, this.guiLeft + 29, this.guiTop + 21 + 44 * i, 86, 14);
         this.frequency[i].setTextColor(65280);
         this.frequency[i].setDisabledTextColour(65280);
         this.frequency[i].setEnableBackgroundDrawing(false);
         this.frequency[i].setMaxStringLength(10);
         this.frequency[i].setText(this.counter.channel[i] == null ? "" : this.counter.channel[i]);
      }
   }

   public void drawScreen(int x, int y, float interp) {
      super.drawScreen(x, y, interp);
      if (this.guiLeft + 193 <= x && this.guiLeft + 193 + 18 > x && this.guiTop + 8 < y && this.guiTop + 8 + 18 >= y) {
         this.func_146283_a(Arrays.asList(this.counter.polling ? "Polling" : "State Change"), x, y);
      }

      if (this.guiLeft + 193 <= x && this.guiLeft + 193 + 18 > x && this.guiTop + 30 < y && this.guiTop + 30 + 18 >= y) {
         this.func_146283_a(Arrays.asList("Save Settings"), x, y);
      }

      if (this.mc.thePlayer.inventory.getItemStack() == null) {
         for (int i = 0; i < 3; i++) {
            Slot slot = (Slot)this.inventorySlots.inventorySlots.get(i);
            if (this.isMouseOverSlot(slot, x, y) && this.counter.matcher.modes[i] != null) {
               this.func_146283_a(
                  Arrays.asList(EnumChatFormatting.RED + "Right click to change", ModulePatternMatcher.getLabel(this.counter.matcher.modes[i])), x, y - 30
               );
            }
         }
      }
   }

   protected void mouseClicked(int x, int y, int i) {
      super.mouseClicked(x, y, i);

      for (int j = 0; j < 3; j++) {
         this.frequency[j].mouseClicked(x, y, i);
      }

      if (this.guiLeft + 193 <= x && this.guiLeft + 193 + 18 > x && this.guiTop + 8 < y && this.guiTop + 8 + 18 >= y) {
         this.mc.getSoundHandler().playSound(PositionedSoundRecord.func_147674_a(new ResourceLocation("gui.button.press"), 1.0F));
         NBTTagCompound data = new NBTTagCompound();
         data.setBoolean("polling", true);
         PacketDispatcher.wrapper.sendToServer(new NBTControlPacket(data, this.counter.xCoord, this.counter.yCoord, this.counter.zCoord));
      }

      if (this.guiLeft + 193 <= x && this.guiLeft + 193 + 18 > x && this.guiTop + 30 < y && this.guiTop + 30 + 18 >= y) {
         this.mc.getSoundHandler().playSound(PositionedSoundRecord.func_147674_a(new ResourceLocation("gui.button.press"), 1.0F));
         NBTTagCompound data = new NBTTagCompound();

         for (int j = 0; j < 3; j++) {
            data.setString("c" + j, this.frequency[j].getText());
         }

         PacketDispatcher.wrapper.sendToServer(new NBTControlPacket(data, this.counter.xCoord, this.counter.yCoord, this.counter.zCoord));
      }
   }

   protected void drawGuiContainerForegroundLayer(int x, int y) {
      String name = I18nUtil.resolveKey(this.counter.getInventoryName());
      this.fontRendererObj.drawString(name, 92 - this.fontRendererObj.getStringWidth(name) / 2, 6, 4210752);
      this.fontRendererObj.drawString(I18n.format("container.inventory", new Object[0]), 16, this.ySize - 96 + 2, 4210752);
   }

   protected void drawGuiContainerBackgroundLayer(float interp, int x, int y) {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
      this.drawTexturedModalRect(this.guiLeft, this.guiTop, 0, 0, this.xSize, this.ySize);
      if (this.counter.polling) {
         this.drawTexturedModalRect(this.guiLeft + 193, this.guiTop + 8, 218, 0, 18, 18);
      }

      for (int i = 0; i < 3; i++) {
         this.frequency[i].drawTextBox();
      }
   }

   protected void keyTyped(char c, int i) {
      for (int j = 0; j < 3; j++) {
         if (this.frequency[j].textboxKeyTyped(c, i)) {
            return;
         }
      }

      super.keyTyped(c, i);
   }

   public void onGuiClosed() {
      super.onGuiClosed();
      Keyboard.enableRepeatEvents(false);
   }

   public boolean doesGuiPauseGame() {
      return false;
   }
}

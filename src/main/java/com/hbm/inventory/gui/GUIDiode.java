package com.hbm.inventory.gui;

import api.hbm.energymk2.IEnergyReceiverMK2;
import com.hbm.blocks.network.BlockNetworkSeparator;
import com.hbm.packet.PacketDispatcher;
import com.hbm.packet.toserver.NBTControlPacket;
import com.hbm.util.EnumUtil;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.input.Keyboard;

@SideOnly(Side.CLIENT)
public class GUIDiode extends GuiScreen {
   protected final BlockNetworkSeparator.TileEntityNetworkSeparator diode;
   private GuiTextField textThroughput;
   private GuiButton buttonPriority;
   private int priority;

   public GUIDiode(BlockNetworkSeparator.TileEntityNetworkSeparator diode) {
      this.diode = diode;
      this.priority = diode.priority.ordinal();
   }

   public void initGui() {
      Keyboard.enableRepeatEvents(true);
      this.textThroughput = new GuiTextField(this.fontRendererObj, this.width / 2 - 150, 100, 90, 20);
      this.textThroughput.setText("" + this.diode.configuredLimit);
      this.textThroughput.setMaxStringLength(11);
      this.buttonPriority = new GuiButton(0, this.width / 2 + 20, 100, 90, 20, this.diode.priority.name());
   }

   public void drawScreen(int mouseX, int mouseY, float partialTicks) {
      this.drawDefaultBackground();
      this.drawString(this.fontRendererObj, "Throughput:", this.width / 2 - 150, 80, 10526880);
      this.drawString(this.fontRendererObj, "(max. 10,000,000,000 HE)", this.width / 2 - 150, 90, 10526880);
      this.textThroughput.drawTextBox();
      this.drawString(this.fontRendererObj, "Priority:", this.width / 2 + 20, 80, 10526880);
      this.buttonPriority.drawButton(this.mc, mouseX, mouseY);
      super.drawScreen(mouseX, mouseY, partialTicks);
   }

   public void onGuiClosed() {
      Keyboard.enableRepeatEvents(false);
      NBTTagCompound data = new NBTTagCompound();
      data.setByte("priority", (byte)this.priority);

      try {
         data.setLong("limit", Long.parseLong(this.textThroughput.getText()));
      } catch (Exception var3) {
      }

      PacketDispatcher.wrapper.sendToServer(new NBTControlPacket(data, this.diode.xCoord, this.diode.yCoord, this.diode.zCoord));
   }

   protected void keyTyped(char typedChar, int keyCode) {
      super.keyTyped(typedChar, keyCode);
      if (!this.textThroughput.textboxKeyTyped(typedChar, keyCode)) {
         if (keyCode == 1 || keyCode == this.mc.gameSettings.keyBindInventory.getKeyCode()) {
            this.mc.thePlayer.closeScreen();
         }
      }
   }

   protected void mouseClicked(int mouseX, int mouseY, int mouseButton) {
      super.mouseClicked(mouseX, mouseY, mouseButton);
      this.textThroughput.mouseClicked(mouseX, mouseY, mouseButton);
      if (this.buttonPriority.mousePressed(this.mc, mouseX, mouseY)) {
         this.priority++;
         if (this.priority >= IEnergyReceiverMK2.ConnectionPriority.values().length) {
            this.priority = 0;
         }

         this.buttonPriority.displayString = EnumUtil.<Enum>grabEnumSafely(IEnergyReceiverMK2.ConnectionPriority.class, this.priority).name();
         this.mc.getSoundHandler().playSound(PositionedSoundRecord.func_147674_a(new ResourceLocation("gui.button.press"), 1.0F));
      }
   }

   public boolean doesGuiPauseGame() {
      return false;
   }
}

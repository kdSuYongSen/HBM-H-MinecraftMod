package com.hbm.inventory.gui;

import api.hbm.energymk2.IEnergyReceiverMK2;
import com.hbm.blocks.network.FlowControlPump;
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
public class GUIPump extends GuiScreen {
   protected final FlowControlPump.TileEntityFlowControlPump pump;
   private GuiTextField textPlacementPriority;
   private GuiButton buttonPressure;
   private GuiButton buttonPriority;
   private int pressure;
   private int priority;

   public GUIPump(FlowControlPump.TileEntityFlowControlPump pump) {
      this.pump = pump;
      this.pressure = pump.tank[0].getPressure();
      this.priority = pump.priority.ordinal();
   }

   public void initGui() {
      Keyboard.enableRepeatEvents(true);
      this.textPlacementPriority = new GuiTextField(this.fontRendererObj, this.width / 2 - 150, 100, 90, 20);
      this.textPlacementPriority.setText("" + this.pump.bufferSize);
      this.textPlacementPriority.setMaxStringLength(5);
      this.buttonPressure = new GuiButton(0, this.width / 2 - 50, 100, 90, 20, this.pressure + " PU");
      this.buttonPriority = new GuiButton(1, this.width / 2 + 50, 100, 90, 20, this.pump.priority.name());
   }

   public void drawScreen(int mouseX, int mouseY, float partialTicks) {
      this.drawDefaultBackground();
      this.drawString(this.fontRendererObj, "Throughput:", this.width / 2 - 150, 80, 10526880);
      this.drawString(this.fontRendererObj, "(max. 10,000mB)", this.width / 2 - 150, 90, 10526880);
      this.textPlacementPriority.drawTextBox();
      this.drawString(this.fontRendererObj, "Pressure:", this.width / 2 - 50, 80, 10526880);
      this.buttonPressure.drawButton(this.mc, mouseX, mouseY);
      this.drawString(this.fontRendererObj, "Priority:", this.width / 2 + 50, 80, 10526880);
      this.buttonPriority.drawButton(this.mc, mouseX, mouseY);
      super.drawScreen(mouseX, mouseY, partialTicks);
   }

   public void onGuiClosed() {
      Keyboard.enableRepeatEvents(false);
      NBTTagCompound data = new NBTTagCompound();
      data.setByte("pressure", (byte)this.pressure);
      data.setByte("priority", (byte)this.priority);

      try {
         data.setInteger("capacity", Integer.parseInt(this.textPlacementPriority.getText()));
      } catch (Exception var3) {
      }

      PacketDispatcher.wrapper.sendToServer(new NBTControlPacket(data, this.pump.xCoord, this.pump.yCoord, this.pump.zCoord));
   }

   protected void keyTyped(char typedChar, int keyCode) {
      super.keyTyped(typedChar, keyCode);
      if (!this.textPlacementPriority.textboxKeyTyped(typedChar, keyCode)) {
         if (keyCode == 1 || keyCode == this.mc.gameSettings.keyBindInventory.getKeyCode()) {
            this.mc.thePlayer.closeScreen();
         }
      }
   }

   protected void mouseClicked(int mouseX, int mouseY, int mouseButton) {
      super.mouseClicked(mouseX, mouseY, mouseButton);
      this.textPlacementPriority.mouseClicked(mouseX, mouseY, mouseButton);
      if (this.buttonPressure.mousePressed(this.mc, mouseX, mouseY)) {
         this.pressure++;
         if (this.pressure > 5) {
            this.pressure = 0;
         }

         this.buttonPressure.displayString = this.pressure + " PU";
         this.mc.getSoundHandler().playSound(PositionedSoundRecord.func_147674_a(new ResourceLocation("gui.button.press"), 1.0F));
      }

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

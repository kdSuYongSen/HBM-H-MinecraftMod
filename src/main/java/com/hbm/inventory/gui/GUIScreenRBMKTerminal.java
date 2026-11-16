package com.hbm.inventory.gui;

import com.hbm.packet.PacketDispatcher;
import com.hbm.packet.toserver.NBTControlPacket;
import com.hbm.tileentity.machine.rbmk.TileEntityRBMKTerminal;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.nbt.NBTTagCompound;
import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;

public class GUIScreenRBMKTerminal extends GuiScreen {
   protected GuiTextField line;
   public static TileEntityRBMKTerminal lastTerminal;

   public GUIScreenRBMKTerminal(TileEntityRBMKTerminal terminal) {
      lastTerminal = terminal;
   }

   public void initGui() {
      super.initGui();
      Keyboard.enableRepeatEvents(true);
      this.line = new GuiTextField(this.fontRendererObj, 0, 0, 0, 0);
      this.line.setMaxStringLength(50);
      this.line.setFocused(true);
   }

   public void drawScreen(int x, int y, float f) {
      if (lastTerminal.isInvalid()) {
         this.mc.displayGuiScreen((GuiScreen)null);
         this.mc.setIngameFocus();
      } else {
         GL11.glScaled(0.5, 0.5, 1.0);
         this.fontRendererObj.drawString("[Esc] - Quit", 2, 2, 16777215);
         this.fontRendererObj.drawString("chan <channel> - Set selected channel", 2, 12, 16777215);
         this.fontRendererObj.drawString("send <cmd> - Send single signal over selected channel", 2, 22, 16777215);
         this.fontRendererObj.drawString("start <cmd> - Continuously send signal over selected channel", 2, 32, 16777215);
         this.fontRendererObj.drawString("stop - Stop continuous sending", 2, 42, 16777215);
         this.fontRendererObj.drawString("clear - Delete command history", 2, 52, 16777215);
      }
   }

   protected void keyTyped(char c, int b) {
      if (b == 1) {
         this.mc.displayGuiScreen((GuiScreen)null);
         this.mc.setIngameFocus();
      } else if (b == 28) {
         NBTTagCompound data = new NBTTagCompound();
         data.setString("cmd", this.line.getText());
         PacketDispatcher.wrapper.sendToServer(new NBTControlPacket(data, lastTerminal.xCoord, lastTerminal.yCoord, lastTerminal.zCoord));
         this.line.setText("");
      } else if (b != 199) {
         if (b != 203) {
            if (b != 205) {
               if (b != 207) {
                  this.line.setCursorPositionEnd();
                  if (!this.line.textboxKeyTyped(c, b)) {
                     ;
                  }
               }
            }
         }
      }
   }

   public static String getWorkingLine(TileEntityRBMKTerminal terminal) {
      if (terminal != lastTerminal) {
         return "";
      } else if (Minecraft.getMinecraft().currentScreen instanceof GUIScreenRBMKTerminal) {
         GUIScreenRBMKTerminal gui = (GUIScreenRBMKTerminal)Minecraft.getMinecraft().currentScreen;
         return gui.line.getText();
      } else {
         return "";
      }
   }

   public void onGuiClosed() {
      Keyboard.enableRepeatEvents(false);
   }

   public boolean doesGuiPauseGame() {
      return false;
   }
}

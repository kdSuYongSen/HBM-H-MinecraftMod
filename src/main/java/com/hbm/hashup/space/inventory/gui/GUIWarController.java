// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/inventory/gui/GUIWarController.java（1:1，仅重写包名）
package com.hbm.hashup.space.inventory.gui;

import com.hbm.hashup.space.inventory.container.ContainerMachineWarController;
import com.hbm.items.ISatChip;
import com.hbm.packet.PacketDispatcher;
import com.hbm.packet.toserver.NBTControlPacket;
import com.hbm.hashup.space.packet.toserver.SatActivatePacket;
import com.hbm.hashup.space.saveddata.SpaceSatelliteSavedData;
import com.hbm.hashup.space.saveddata.satellites.Satellite;
import com.hbm.hashup.space.saveddata.satellites.SatelliteWar;
import com.hbm.hashup.space.tileentity.machine.TileEntityMachineWarController;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ChatStyle;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;
import com.hbm.inventory.gui.GuiInfoContainer;

public class GUIWarController extends GuiInfoContainer {
   private List<String> commandHistory = new ArrayList<>();
   private static final int MAX_HISTORY = 6;
   private GuiTextField textField;
   private static ResourceLocation texture = new ResourceLocation("hbmhashup:textures/gui/machine/gui_controlpanel.png");
   private TileEntityMachineWarController sucker;

   public GUIWarController(InventoryPlayer playerInv, TileEntityMachineWarController tile) {
      super(new ContainerMachineWarController(playerInv, tile));
      this.sucker = tile;
      this.xSize = 176;
      this.ySize = 204;
   }

   public void drawScreen(int x, int y, float interp) {
      super.drawScreen(x, y, interp);
      this.drawElectricityInfo(this, x, y, this.guiLeft + 132, this.guiTop + 18, 16, 52, this.sucker.getPower(), this.sucker.getMaxPower());
      this.drawCustomInfoStat(x, y, this.guiLeft + 52, this.guiTop + 19, 8, 8, this.guiLeft + 52, this.guiTop + 19, this.getUpgradeInfo(this.sucker));
   }

   protected void drawGuiContainerForegroundLayer(int i, int j) {
      int yOffset = 15;

      for (int x = Math.max(0, this.commandHistory.size() - 6); x < this.commandHistory.size(); x++) {
         String text = this.commandHistory.get(x);
         float scale = 0.5F;
         GL11.glPushMatrix();
         GL11.glScalef(scale, scale, scale);
         this.fontRendererObj.drawString(text, (int)(78.0F / scale), (int)(yOffset / scale), 65280);
         GL11.glPopMatrix();
         yOffset = (int)(yOffset + 12.0F * scale);
      }

      String typedText = this.textField.getText();
      float textScale = 0.5F;
      GL11.glPushMatrix();
      GL11.glScalef(textScale, textScale, textScale);
      this.fontRendererObj
         .drawString(
            "> " + typedText + (this.textField.isFocused() && this.mc.theWorld.getTotalWorldTime() % 20L < 10L ? "_" : ""),
            (int)(78.0F / textScale),
            (int)(57.0F / textScale),
            65280
         );
      GL11.glPopMatrix();
   }

   protected void keyTyped(char typedChar, int keyCode) {
      if (!this.textField.textboxKeyTyped(typedChar, keyCode)) {
         if (keyCode == 28) {
            this.processCommand(this.textField.getText().trim());
            this.textField.setText("");
         }

         super.keyTyped(typedChar, keyCode);
      }
   }

   private void processCommand(String command) {
      if (!command.isEmpty()) {
         int satId = ISatChip.getFreqS(this.sucker.slots[2]);
         Satellite sat = SpaceSatelliteSavedData.getClientSats().get(satId);
         String[] parts = command.split(" ");
         String cmd = parts[0].toLowerCase();
         NBTTagCompound data = new NBTTagCompound();
         switch (cmd) {
            case "setpos":
               if (parts.length < 3) {
                  this.addCommandHistory("> " + command);
                  this.addCommandHistory("Error, invalid args", EnumChatFormatting.RED);
                  return;
               }

               String xValueStr = parts[1];
               String zValueStr = parts[2];
               if (this.sucker.slots[1] == null) {
                  this.addCommandHistory("> " + command);
                  this.addCommandHistory("No drive.", EnumChatFormatting.RED);
                  return;
               }

               if (!xValueStr.matches("-?\\d+") || !zValueStr.matches("-?\\d+")) {
                  this.addCommandHistory("> " + command);
                  this.addCommandHistory("Invalid number format.", EnumChatFormatting.RED);
                  return;
               }

               int xValue = Integer.parseInt(xValueStr);
               int zValue = Integer.parseInt(zValueStr);
               this.addCommandHistory("> " + command);
               this.addCommandHistory("Set to: X=" + xValue + ", Z=" + zValue);
               data.setInteger("xcoord", xValue);
               data.setInteger("zcoord", zValue);
               PacketDispatcher.wrapper.sendToServer(new NBTControlPacket(data, this.sucker.xCoord, this.sucker.yCoord, this.sucker.zCoord));
               break;
            case "health":
               this.addCommandHistory("> " + command);
               this.addCommandHistory("Requesting " + cmd + "...");
               if (sat == null) {
                  this.addCommandHistory("Satellite not in orbit!", EnumChatFormatting.RED);
               } else if (sat instanceof SatelliteWar) {
                  this.addCommandHistory("health: " + sat.getInterp());
               }
               break;
            case "fire":
               if (sat == null) {
                  this.addCommandHistory("Satellite not in orbit!", EnumChatFormatting.RED);
               } else if (sat instanceof SatelliteWar) {
                  this.addCommandHistory("Firing!");
                  PacketDispatcher.wrapper.sendToServer(new SatActivatePacket(satId));
               } else {
                  this.addCommandHistory("Wrong satellite" + EnumChatFormatting.RED);
               }
               break;
            case "getsat":
               this.addCommandHistory("> " + command);
               if (this.sucker.slots[2] == null) {
                  this.addCommandHistory("No satellite chip in slot 2.", EnumChatFormatting.RED);
               } else {
                  this.addCommandHistory("Requesting Satellite ID: " + satId);
                  if (sat == null) {
                     this.addCommandHistory("Satellite not in orbit!", EnumChatFormatting.RED);
                  } else {
                     this.addCommandHistory("Satellite: " + sat.getClass().getSimpleName());
                  }
               }
               break;
            default:
               this.addCommandHistory("> " + command);
               this.addCommandHistory("Unknown command.", EnumChatFormatting.RED);
         }
      }
   }

   private void addCommandHistory(String text) {
      this.addToHistory(text, null);
   }

   private void addCommandHistory(String text, EnumChatFormatting color) {
      this.addToHistory(text, color);
   }

   private void addToHistory(String text, EnumChatFormatting color) {
      if (color != null) {
         ChatComponentText chatComponent = new ChatComponentText(text);
         chatComponent.setChatStyle(new ChatStyle().setColor(color));
         this.commandHistory.add(chatComponent.getFormattedText());
      } else {
         this.commandHistory.add(text);
      }

      if (this.commandHistory.size() > 12) {
         this.commandHistory = this.commandHistory.subList(this.commandHistory.size() - 12, this.commandHistory.size());
      }
   }

   protected void drawGuiContainerBackgroundLayer(float interp, int x, int y) {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
      this.drawTexturedModalRect(this.guiLeft, this.guiTop, 0, 0, this.xSize, this.ySize);
   }

   public void initGui() {
      super.initGui();
      Keyboard.enableRepeatEvents(true);
      this.textField = new GuiTextField(this.fontRendererObj, this.guiLeft - 74, this.guiTop + 28, 100, 20);
      this.textField.setMaxStringLength(100);
      this.textField.setFocused(true);
      this.textField.setEnableBackgroundDrawing(false);
   }

   public void onGuiClosed() {
      Keyboard.enableRepeatEvents(false);
   }

    public void pushScissor(int x, int y, int width, int height) {
        net.minecraft.client.gui.ScaledResolution res =
            new net.minecraft.client.gui.ScaledResolution(this.mc, this.mc.displayWidth, this.mc.displayHeight);
        int scale = res.getScaleFactor();
        org.lwjgl.opengl.GL11.glEnable(3089);
        org.lwjgl.opengl.GL11.glScissor((this.guiLeft + x) * scale, (this.guiTop + this.ySize - y - height) * scale, width * scale, height * scale);
    }

    public void popScissor() {
        org.lwjgl.opengl.GL11.glDisable(3089);
    }

}

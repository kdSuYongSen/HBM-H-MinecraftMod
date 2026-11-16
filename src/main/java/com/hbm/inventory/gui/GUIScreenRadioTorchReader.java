package com.hbm.inventory.gui;

import api.hbm.redstoneoverradio.IRORValueProvider;
import com.hbm.packet.PacketDispatcher;
import com.hbm.packet.toserver.NBTControlPacket;
import com.hbm.tileentity.network.TileEntityRadioTorchReader;
import com.hbm.util.Compat;
import com.hbm.util.i18n.I18nUtil;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.util.ForgeDirection;
import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;

public class GUIScreenRadioTorchReader extends GuiScreen {
   protected static final ResourceLocation texture = new ResourceLocation("hbm:textures/gui/machine/gui_rtty_reader.png");
   public TileEntityRadioTorchReader rtty;
   protected int xSize = 256;
   protected int ySize = 204;
   protected int guiLeft;
   protected int guiTop;
   protected GuiTextField[] frequencies;
   protected GuiTextField[] names;

   public GUIScreenRadioTorchReader(TileEntityRadioTorchReader rtty) {
      this.rtty = rtty;
   }

   public void initGui() {
      super.initGui();
      this.guiLeft = (this.width - this.xSize) / 2;
      this.guiTop = (this.height - this.ySize) / 2;
      Keyboard.enableRepeatEvents(true);
      int oX = 4;
      int oY = 4;
      this.frequencies = new GuiTextField[8];
      this.names = new GuiTextField[8];

      for (int i = 0; i < 8; i++) {
         this.frequencies[i] = new GuiTextField(this.fontRendererObj, this.guiLeft + 25 + oX, this.guiTop + 53 + i * 18 + oY, 72 - oX * 2, 14);
         this.frequencies[i].setTextColor(65280);
         this.frequencies[i].setDisabledTextColour(65280);
         this.frequencies[i].setEnableBackgroundDrawing(false);
         this.frequencies[i].setMaxStringLength(15);
         this.frequencies[i].setText(this.rtty.channels[i] == null ? "" : this.rtty.channels[i]);
         this.names[i] = new GuiTextField(this.fontRendererObj, this.guiLeft + 119 + oX, this.guiTop + 53 + i * 18 + oY, 126 - oX * 2, 14);
         this.names[i].setTextColor(65280);
         this.names[i].setDisabledTextColour(65280);
         this.names[i].setEnableBackgroundDrawing(false);
         this.names[i].setMaxStringLength(25);
         this.names[i].setText(this.rtty.names[i] == null ? "" : this.rtty.names[i]);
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
      String name = I18nUtil.resolveKey("container.rttyReader");
      this.fontRendererObj.drawString(name, this.guiLeft + this.xSize / 2 - this.fontRendererObj.getStringWidth(name) / 2, this.guiTop + 6, 4210752);
      if (this.guiLeft + 173 <= x && this.guiLeft + 173 + 18 > x && this.guiTop + 17 < y && this.guiTop + 17 + 18 >= y) {
         this.func_146283_a(Arrays.asList(this.rtty.polling ? "Polling" : "State Change"), x, y);
      }

      if (this.guiLeft + 209 <= x && this.guiLeft + 209 + 18 > x && this.guiTop + 17 < y && this.guiTop + 17 + 18 >= y) {
         this.func_146283_a(Arrays.asList("Save Settings"), x, y);
      }

      if (this.guiLeft + 29 <= x && this.guiLeft + 29 + 18 > x && this.guiTop + 17 < y && this.guiTop + 17 + 18 >= y) {
         ForgeDirection dir = ForgeDirection.getOrientation(this.rtty.getBlockMetadata()).getOpposite();
         TileEntity tile = Compat.getTileStandard(
            this.rtty.getWorldObj(), this.rtty.xCoord + dir.offsetX, this.rtty.yCoord + dir.offsetY, this.rtty.zCoord + dir.offsetZ
         );
         if (tile instanceof IRORValueProvider) {
            IRORValueProvider prov = (IRORValueProvider)tile;
            String[] info = prov.getFunctionInfo();
            List<String> lines = new ArrayList<>();
            lines.add("Readable values:");

            for (String s : info) {
               if (s.startsWith("VAL:")) {
                  lines.add(EnumChatFormatting.LIGHT_PURPLE + s.substring(4));
               }
            }

            this.func_146283_a(lines, x, y);
         }
      }
   }

   private void drawGuiContainerBackgroundLayer(float f, int mouseX, int mouseY) {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
      this.drawTexturedModalRect(this.guiLeft, this.guiTop, 0, 0, this.xSize, this.ySize);
      if (this.rtty.polling) {
         this.drawTexturedModalRect(this.guiLeft + 173, this.guiTop + 17, 0, 204, 18, 18);
      }

      for (GuiTextField field : this.frequencies) {
         field.drawTextBox();
      }

      for (GuiTextField field : this.names) {
         field.drawTextBox();
      }
   }

   protected void mouseClicked(int x, int y, int i) {
      super.mouseClicked(x, y, i);

      for (GuiTextField field : this.frequencies) {
         field.mouseClicked(x, y, i);
      }

      for (GuiTextField field : this.names) {
         field.mouseClicked(x, y, i);
      }

      if (this.guiLeft + 173 <= x && this.guiLeft + 173 + 18 > x && this.guiTop + 17 < y && this.guiTop + 17 + 18 >= y) {
         this.mc.getSoundHandler().playSound(PositionedSoundRecord.func_147674_a(new ResourceLocation("gui.button.press"), 1.0F));
         NBTTagCompound data = new NBTTagCompound();
         data.setBoolean("p", !this.rtty.polling);
         PacketDispatcher.wrapper.sendToServer(new NBTControlPacket(data, this.rtty.xCoord, this.rtty.yCoord, this.rtty.zCoord));
      }

      if (this.guiLeft + 209 <= x && this.guiLeft + 209 + 18 > x && this.guiTop + 17 < y && this.guiTop + 17 + 18 >= y) {
         this.mc.getSoundHandler().playSound(PositionedSoundRecord.func_147674_a(new ResourceLocation("gui.button.press"), 1.0F));
         NBTTagCompound data = new NBTTagCompound();

         for (int j = 0; j < 8; j++) {
            data.setString("c" + j, this.frequencies[j].getText());
         }

         for (int j = 0; j < 8; j++) {
            data.setString("n" + j, this.names[j].getText());
         }

         PacketDispatcher.wrapper.sendToServer(new NBTControlPacket(data, this.rtty.xCoord, this.rtty.yCoord, this.rtty.zCoord));
      }
   }

   protected void keyTyped(char c, int i) {
      for (GuiTextField field : this.frequencies) {
         if (field.textboxKeyTyped(c, i)) {
            return;
         }
      }

      for (GuiTextField fieldx : this.names) {
         if (fieldx.textboxKeyTyped(c, i)) {
            return;
         }
      }

      if (i == 1 || i == this.mc.gameSettings.keyBindInventory.getKeyCode()) {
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

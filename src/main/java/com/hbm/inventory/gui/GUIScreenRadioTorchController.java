package com.hbm.inventory.gui;

import api.hbm.redstoneoverradio.IRORInfo;
import com.hbm.packet.PacketDispatcher;
import com.hbm.packet.toserver.NBTControlPacket;
import com.hbm.tileentity.network.TileEntityRadioTorchController;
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

public class GUIScreenRadioTorchController extends GuiScreen {
   private static ResourceLocation texture = new ResourceLocation("hbm:textures/gui/machine/gui_rtty_controller.png");
   protected TileEntityRadioTorchController rtty;
   protected int xSize = 256;
   protected int ySize = 204;
   protected int guiLeft;
   protected int guiTop;
   protected GuiTextField frequency;

   public GUIScreenRadioTorchController(TileEntityRadioTorchController radio) {
      this.rtty = radio;
      this.xSize = 256;
      this.ySize = 42;
   }

   public void initGui() {
      super.initGui();
      this.guiLeft = (this.width - this.xSize) / 2;
      this.guiTop = (this.height - this.ySize) / 2;
      Keyboard.enableRepeatEvents(true);
      int oX = 4;
      int oY = 4;
      this.frequency = new GuiTextField(this.fontRendererObj, this.guiLeft + 25 + oX, this.guiTop + 17 + oY, 90 - oX * 2, 14);
      this.frequency.setTextColor(65280);
      this.frequency.setDisabledTextColour(65280);
      this.frequency.setEnableBackgroundDrawing(false);
      this.frequency.setMaxStringLength(15);
      this.frequency.setText(this.rtty.channel == null ? "" : this.rtty.channel);
   }

   public void drawScreen(int mouseX, int mouseY, float f) {
      this.drawDefaultBackground();
      this.drawGuiContainerBackgroundLayer(f, mouseX, mouseY);
      GL11.glDisable(2896);
      this.drawGuiContainerForegroundLayer(mouseX, mouseY);
      GL11.glEnable(2896);
   }

   private void drawGuiContainerForegroundLayer(int x, int y) {
      String name = I18nUtil.resolveKey("container.rttyController");
      this.fontRendererObj.drawString(name, this.guiLeft + this.xSize / 2 - this.fontRendererObj.getStringWidth(name) / 2, this.guiTop + 6, 4210752);
      if (this.guiLeft + 173 <= x && this.guiLeft + 173 + 18 > x && this.guiTop + 17 < y && this.guiTop + 17 + 18 >= y) {
         this.func_146283_a(Arrays.asList(this.rtty.polling ? "Polling" : "State Change"), x, y);
      }

      if (this.guiLeft + 209 <= x && this.guiLeft + 209 + 18 > x && this.guiTop + 17 < y && this.guiTop + 17 + 18 >= y) {
         this.func_146283_a(Arrays.asList("Save Settings"), x, y);
      }

      if (this.guiLeft + 137 <= x && this.guiLeft + 137 + 18 > x && this.guiTop + 17 < y && this.guiTop + 17 + 18 >= y) {
         ForgeDirection dir = ForgeDirection.getOrientation(this.rtty.getBlockMetadata()).getOpposite();
         TileEntity tile = Compat.getTileStandard(
            this.rtty.getWorldObj(), this.rtty.xCoord + dir.offsetX, this.rtty.yCoord + dir.offsetY, this.rtty.zCoord + dir.offsetZ
         );
         if (tile instanceof IRORInfo) {
            IRORInfo prov = (IRORInfo)tile;
            String[] info = prov.getFunctionInfo();
            List<String> lines = new ArrayList<>();
            lines.add("Usable functions:");

            for (String s : info) {
               if (s.startsWith("FUN:")) {
                  lines.add(EnumChatFormatting.AQUA + s.substring(4));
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
         this.drawTexturedModalRect(this.guiLeft + 173, this.guiTop + 17, 0, 42, 18, 18);
      }

      this.frequency.drawTextBox();
   }

   protected void mouseClicked(int x, int y, int i) {
      super.mouseClicked(x, y, i);
      this.frequency.mouseClicked(x, y, i);
      if (this.guiLeft + 173 <= x && this.guiLeft + 173 + 18 > x && this.guiTop + 17 < y && this.guiTop + 17 + 18 >= y) {
         this.mc.getSoundHandler().playSound(PositionedSoundRecord.func_147674_a(new ResourceLocation("gui.button.press"), 1.0F));
         NBTTagCompound data = new NBTTagCompound();
         data.setBoolean("p", !this.rtty.polling);
         PacketDispatcher.wrapper.sendToServer(new NBTControlPacket(data, this.rtty.xCoord, this.rtty.yCoord, this.rtty.zCoord));
      }

      if (this.guiLeft + 209 <= x && this.guiLeft + 209 + 18 > x && this.guiTop + 17 < y && this.guiTop + 17 + 18 >= y) {
         this.mc.getSoundHandler().playSound(PositionedSoundRecord.func_147674_a(new ResourceLocation("gui.button.press"), 1.0F));
         NBTTagCompound data = new NBTTagCompound();
         data.setString("c", this.frequency.getText());
         PacketDispatcher.wrapper.sendToServer(new NBTControlPacket(data, this.rtty.xCoord, this.rtty.yCoord, this.rtty.zCoord));
      }
   }

   protected void keyTyped(char c, int i) {
      if (!this.frequency.textboxKeyTyped(c, i)) {
         if (i == 1 || i == this.mc.gameSettings.keyBindInventory.getKeyCode()) {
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

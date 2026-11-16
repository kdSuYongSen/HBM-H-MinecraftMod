package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerReactorControl;
import com.hbm.module.NumberDisplay;
import com.hbm.packet.PacketDispatcher;
import com.hbm.packet.toserver.NBTControlPacket;
import com.hbm.tileentity.machine.TileEntityReactorControl;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import org.apache.commons.lang3.math.NumberUtils;
import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;

public class GUIReactorControl extends GuiInfoContainer {
   private static ResourceLocation texture = new ResourceLocation("hbm:textures/gui/gui_reactor_control.png");
   private TileEntityReactorControl control;
   private final NumberDisplay[] displays = new NumberDisplay[3];
   private GuiTextField[] fields;

   public GUIReactorControl(InventoryPlayer invPlayer, TileEntityReactorControl tedf) {
      super(new ContainerReactorControl(invPlayer, tedf));
      this.control = tedf;
      this.displays[0] = new NumberDisplay(this, 6, 20, 589568).setDigitLength(3);
      this.displays[1] = new NumberDisplay(this, 66, 20, 589568).setDigitLength(4);
      this.displays[2] = new NumberDisplay(this, 126, 20, 589568).setDigitLength(3);
      this.fields = new GuiTextField[4];
      this.xSize = 176;
      this.ySize = 166;
   }

   public void initGui() {
      super.initGui();
      Keyboard.enableRepeatEvents(true);

      for (byte i = 0; i < 2; i++) {
         this.fields[i] = new GuiTextField(this.fontRendererObj, this.guiLeft + 35 + 30 * i, this.guiTop + 38, 26, 7);
         this.fields[i].setTextColor(589568);
         this.fields[i].setDisabledTextColour(-1);
         this.fields[i].setEnableBackgroundDrawing(false);
         this.fields[i].setMaxStringLength(3);
      }

      for (byte i = 0; i < 2; i++) {
         this.fields[i + 2] = new GuiTextField(this.fontRendererObj, this.guiLeft + 35 + 30 * i, this.guiTop + 49, 26, 7);
         this.fields[i + 2].setTextColor(589568);
         this.fields[i + 2].setDisabledTextColour(-1);
         this.fields[i + 2].setEnableBackgroundDrawing(false);
         this.fields[i + 2].setMaxStringLength(4);
      }

      this.fields[0].setText(String.valueOf((int)this.control.levelUpper));
      this.fields[1].setText(String.valueOf((int)this.control.levelLower));
      this.fields[2].setText(String.valueOf((int)this.control.heatUpper / 50));
      this.fields[3].setText(String.valueOf((int)this.control.heatLower / 50));
   }

   public void drawScreen(int mouseX, int mouseY, float f) {
      super.drawScreen(mouseX, mouseY, f);
   }

   protected void mouseClicked(int x, int y, int i) {
      super.mouseClicked(x, y, i);

      for (int j = 0; j < 4; j++) {
         this.fields[j].mouseClicked(x, y, i);
      }

      if (this.guiLeft + 33 <= x && this.guiLeft + 33 + 58 > x && this.guiTop + 59 < y && this.guiTop + 59 + 10 >= y) {
         this.mc.getSoundHandler().playSound(PositionedSoundRecord.func_147674_a(new ResourceLocation("gui.button.press"), 1.0F));
         NBTTagCompound data = new NBTTagCompound();
         double[] vals = new double[]{0.0, 0.0, 0.0, 0.0};

         for (int k = 0; k < 4; k++) {
            double clamp = k < 2 ? 100.0 : 1000.0;
            int mod = k < 2 ? 1 : 50;
            if (NumberUtils.isDigits(this.fields[k].getText())) {
               int j = (int)MathHelper.clamp_double(Double.parseDouble(this.fields[k].getText()), 0.0, clamp);
               this.fields[k].setText(j + "");
               vals[k] = j * mod;
            } else {
               this.fields[k].setText("0");
            }
         }

         data.setDouble("levelUpper", vals[0]);
         data.setDouble("levelLower", vals[1]);
         data.setDouble("heatUpper", vals[2]);
         data.setDouble("heatLower", vals[3]);
         PacketDispatcher.wrapper.sendToServer(new NBTControlPacket(data, this.control.xCoord, this.control.yCoord, this.control.zCoord));
      }

      for (int kx = 0; kx < 3; kx++) {
         if (this.guiLeft + 7 <= x && this.guiLeft + 7 + 22 > x && this.guiTop + 37 + kx * 11 < y && this.guiTop + 37 + 10 + kx * 11 >= y) {
            this.mc.getSoundHandler().playSound(PositionedSoundRecord.func_147674_a(new ResourceLocation("gui.button.press"), 1.0F));
            NBTTagCompound data = new NBTTagCompound();
            data.setInteger("function", kx);
            PacketDispatcher.wrapper.sendToServer(new NBTControlPacket(data, this.control.xCoord, this.control.yCoord, this.control.zCoord));
         }
      }
   }

   protected void drawGuiContainerForegroundLayer(int i, int j) {
      String name = this.control.hasCustomInventoryName() ? this.control.getInventoryName() : I18n.format(this.control.getInventoryName(), new Object[0]);
      this.fontRendererObj.drawString(name, this.xSize / 2 - this.fontRendererObj.getStringWidth(name) / 2, 6, 4210752);
      this.fontRendererObj.drawString(I18n.format("container.inventory", new Object[0]), 8, this.ySize - 96 + 2, 4210752);
   }

   protected void drawGuiContainerBackgroundLayer(float p_146976_1_, int p_146976_2_, int p_146976_3_) {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
      this.drawTexturedModalRect(this.guiLeft, this.guiTop, 0, 0, this.xSize, this.ySize);
      GL11.glPushMatrix();
      Tessellator tess = Tessellator.instance;
      GL11.glDisable(3553);
      GL11.glLineWidth(3.0F);
      tess.startDrawing(3);
      tess.setColorOpaque_I(589568);

      for (int i = 0; i < 40; i++) {
         tess.addVertex(
            this.guiLeft + 128 + i,
            this.guiTop + 39 + MathHelper.clamp_double(this.control.getTargetLevel(this.control.function, i * 1250) / 100.0 * 28.0, 0.0, 28.0),
            this.zLevel
         );
      }

      tess.draw();
      GL11.glEnable(3553);
      GL11.glPopMatrix();

      for (byte i = 0; i < 3; i++) {
         this.displays[i].drawNumber(this.control.getDisplayData()[i]);
      }

      for (int i = 0; i < 4; i++) {
         this.fields[i].drawTextBox();
      }
   }

   protected void keyTyped(char c, int i) {
      for (byte j = 0; j < 4; j++) {
         if (this.fields[j].textboxKeyTyped(c, i)) {
            return;
         }
      }

      if (i != 1 && i != this.mc.gameSettings.keyBindInventory.getKeyCode()) {
         super.keyTyped(c, i);
      } else {
         this.mc.thePlayer.closeScreen();
      }
   }

   public void onGuiClosed() {
      Keyboard.enableRepeatEvents(false);
   }
}

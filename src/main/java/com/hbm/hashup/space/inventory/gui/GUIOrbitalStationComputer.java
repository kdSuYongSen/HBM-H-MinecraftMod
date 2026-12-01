// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/inventory/gui/GUIOrbitalStationComputer.java（1:1，仅重写包名）
package com.hbm.hashup.space.inventory.gui;

import com.hbm.hashup.space.dim.orbit.OrbitalStation;
import com.hbm.hashup.space.inventory.container.ContainerOrbitalStationComputer;
import com.hbm.packet.PacketDispatcher;
import com.hbm.packet.toserver.NBTControlPacket;
import com.hbm.hashup.space.tileentity.machine.TileEntityOrbitalStationComputer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;
import com.hbm.inventory.gui.GuiInfoContainer;

public class GUIOrbitalStationComputer extends GuiInfoContainer {
   private static ResourceLocation texture = new ResourceLocation("hbmhashup:textures/gui/machine/gui_ship_computer.png");
   private TileEntityOrbitalStationComputer computer;
   private GuiTextField stationName;

   public GUIOrbitalStationComputer(TileEntityOrbitalStationComputer station) {
      super(new ContainerOrbitalStationComputer());
      this.computer = station;
      this.xSize = 198;
      this.ySize = 135;
   }

   public void initGui() {
      super.initGui();
      Keyboard.enableRepeatEvents(true);
      this.stationName = new GuiTextField(this.fontRendererObj, this.guiLeft + 52, this.guiTop + 26, 136, 12);
      this.stationName.setTextColor(16777215);
      this.stationName.setDisabledTextColour(14540253);
      this.stationName.setEnableBackgroundDrawing(false);
      this.stationName.setText(OrbitalStation.clientStation.name);
      this.stationName.setFocused(true);
   }

   public void onGuiClosed() {
      Keyboard.enableRepeatEvents(false);
   }

   protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
      this.drawTexturedModalRect(this.guiLeft, this.guiTop, 0, 0, this.xSize, this.ySize);
      if (OrbitalStation.clientStation.gravityMultiplier > 0.0F) {
         this.drawTexturedModalRect(this.guiLeft + 36, this.guiTop + 84, this.xSize, 0, 29, 5);
      }

      this.stationName.drawTextBox();
   }

   protected void mouseClicked(int x, int y, int i) {
      super.mouseClicked(x, y, i);
      if (this.checkClick(x, y, 36, 84, 29, 5)) {
         this.mc.getSoundHandler().playSound(PositionedSoundRecord.func_147674_a(new ResourceLocation("gui.button.press"), 1.0F));
         this.setGravity(OrbitalStation.clientStation.gravityMultiplier == 0.0F);
      }
   }

   protected void keyTyped(char c, int key) {
      if (this.stationName.textboxKeyTyped(c, key)) {
         this.setName(this.stationName.getText());
      } else {
         super.keyTyped(c, key);
      }

      if (key == 1) {
         this.mc.thePlayer.closeScreen();
      }
   }

   private void setName(String name) {
      NBTTagCompound data = new NBTTagCompound();
      data.setString("name", name);
      PacketDispatcher.wrapper.sendToServer(new NBTControlPacket(data, this.computer.xCoord, this.computer.yCoord, this.computer.zCoord));
   }

   private void setGravity(boolean enabled) {
      NBTTagCompound data = new NBTTagCompound();
      data.setBoolean("gravity", enabled);
      PacketDispatcher.wrapper.sendToServer(new NBTControlPacket(data, this.computer.xCoord, this.computer.yCoord, this.computer.zCoord));
   }
}

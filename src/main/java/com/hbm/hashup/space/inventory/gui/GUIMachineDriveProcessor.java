// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/inventory/gui/GUIMachineDriveProcessor.java（1:1，仅重写包名）
package com.hbm.hashup.space.inventory.gui;

import com.hbm.hashup.space.inventory.container.ContainerDriveProcessor;
import com.hbm.packet.PacketDispatcher;
import com.hbm.packet.toserver.NBTControlPacket;
import com.hbm.hashup.space.tileentity.machine.TileEntityMachineDriveProcessor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;
import com.hbm.inventory.gui.GuiInfoContainer;

public class GUIMachineDriveProcessor extends GuiInfoContainer {
   private static final ResourceLocation texture = new ResourceLocation("hbmhashup:textures/gui/processing/gui_drive_processor.png");
   private TileEntityMachineDriveProcessor machine;

   public GUIMachineDriveProcessor(InventoryPlayer invPlayer, TileEntityMachineDriveProcessor machine) {
      super(new ContainerDriveProcessor(invPlayer, machine));
      this.machine = machine;
      this.xSize = 176;
      this.ySize = 207;
   }

   public void drawScreen(int mouseX, int mouseY, float f) {
      super.drawScreen(mouseX, mouseY, f);
      this.drawElectricityInfo(this, mouseX, mouseY, this.guiLeft + 134, this.guiTop + 18, 16, 52, this.machine.power, this.machine.maxPower);
      this.drawCustomInfoStat(mouseX, mouseY, this.guiLeft + 49, this.guiTop + 17, 18, 18, mouseX, mouseY, new String[]{"Clone drive"});
      this.drawCustomInfoStat(mouseX, mouseY, this.guiLeft + 38, this.guiTop + 61, 18, 18, mouseX, mouseY, new String[]{"Start drive processing"});
   }

   protected void drawGuiContainerBackgroundLayer(float interp, int mX, int mY) {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
      this.drawTexturedModalRect(this.guiLeft, this.guiTop, 0, 0, this.xSize, this.ySize);
      if (this.machine.isProcessing) {
         this.drawTexturedModalRect(this.guiLeft + 38, this.guiTop + 61, 192, 28, 18, 18);
      }

      int p = (int)(this.machine.power * 52L / this.machine.maxPower);
      this.drawTexturedModalRect(this.guiLeft + 134, this.guiTop + 18 + 52 - p, this.xSize, 52 - p, 16, p);
      if (this.machine.isProcessing) {
         p = this.machine.progress * 44 / this.machine.maxProgress;
         this.drawTexturedModalRect(this.guiLeft + 59, this.guiTop + 63, 192, 14, p, 14);
      }

      this.fontRendererObj.drawString(this.machine.status, this.guiLeft + 41, this.guiTop + 86, 16777215);
   }

   protected void drawGuiContainerForegroundLayer(int mx, int my) {
   }

   protected void mouseClicked(int x, int y, int i) {
      super.mouseClicked(x, y, i);
      if (this.checkClick(x, y, 38, 61, 18, 18)) {
         this.mc.getSoundHandler().playSound(PositionedSoundRecord.func_147674_a(new ResourceLocation("gui.button.press"), 1.0F));
         NBTTagCompound data = new NBTTagCompound();
         data.setBoolean("process", !this.machine.isProcessing);
         PacketDispatcher.wrapper.sendToServer(new NBTControlPacket(data, this.machine.xCoord, this.machine.yCoord, this.machine.zCoord));
      }

      if (this.checkClick(x, y, 49, 17, 18, 18)) {
         this.mc.getSoundHandler().playSound(PositionedSoundRecord.func_147674_a(new ResourceLocation("gui.button.press"), 1.0F));
         NBTTagCompound data = new NBTTagCompound();
         data.setBoolean("clone", true);
         PacketDispatcher.wrapper.sendToServer(new NBTControlPacket(data, this.machine.xCoord, this.machine.yCoord, this.machine.zCoord));
      }
   }
}

// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/inventory/gui/GUITransporterRocket.java（1:1，仅重写包名）
package com.hbm.hashup.space.inventory.gui;

import com.hbm.hashup.space.inventory.container.ContainerTransporterRocket;
import com.hbm.packet.PacketDispatcher;
import com.hbm.packet.toserver.NBTControlPacket;
import com.hbm.hashup.space.tileentity.machine.TileEntityTransporterRocket;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;
import com.hbm.inventory.gui.GuiInfoContainer;

public class GUITransporterRocket extends GuiInfoContainer {
   protected static final ResourceLocation texture = new ResourceLocation("hbmhashup:textures/gui/machine/gui_transporter.png");
   private GuiTextField transporterName;
   private TileEntityTransporterRocket transporter;

   public GUITransporterRocket(InventoryPlayer invPlayer, TileEntityTransporterRocket transporter) {
      super(new ContainerTransporterRocket(invPlayer, transporter));
      this.transporter = transporter;
      this.xSize = 230;
      this.ySize = 236;
   }

   public void initGui() {
      super.initGui();
      Keyboard.enableRepeatEvents(true);
      this.transporterName = new GuiTextField(this.fontRendererObj, this.guiLeft + 8, this.guiTop + 12, 122, 12);
      this.transporterName.setTextColor(65280);
      this.transporterName.setDisabledTextColour(65280);
      this.transporterName.setEnableBackgroundDrawing(false);
      this.transporterName.setText(this.transporter.getTransporterName());
   }

   public void onGuiClosed() {
      Keyboard.enableRepeatEvents(false);
   }

   public void drawScreen(int mouseX, int mouseY, float f) {
      super.drawScreen(mouseX, mouseY, f);
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);

      for (int i = 0; i < 4; i++) {
         int x = this.guiLeft + 8 + i * 18;
         int y = this.guiTop + 70;
         this.transporter.tanks[i].renderTank(x, y + 34, this.zLevel, 16, 34);
      }

      for (int i = 0; i < 4; i++) {
         int x = this.guiLeft + 98 + i * 18;
         int y = this.guiTop + 70;
         this.transporter.tanks[i + 4].renderTank(x, y + 34, this.zLevel, 16, 34);
      }

      for (int i = 0; i < 2; i++) {
         int x = this.guiLeft + 188 + i * 18;
         int y = this.guiTop + 18;
         this.transporter.tanks[i + 8].renderTank(x, y + 70, this.zLevel, 16, 70);
      }

      for (int i = 0; i < 4; i++) {
         int x = this.guiLeft + 8 + i * 18;
         int y = this.guiTop + 70;
         this.transporter.tanks[i].renderTankInfo(this, mouseX, mouseY, x, y, 16, 34);
      }

      for (int i = 0; i < 4; i++) {
         int x = this.guiLeft + 98 + i * 18;
         int y = this.guiTop + 70;
         this.transporter.tanks[i + 4].renderTankInfo(this, mouseX, mouseY, x, y, 16, 34);
      }

      for (int i = 0; i < 2; i++) {
         int x = this.guiLeft + 188 + i * 18;
         int y = this.guiTop + 18;
         this.transporter.tanks[i + 8].renderTankInfo(this, mouseX, mouseY, x, y, 16, 70);
      }
   }

   protected void drawGuiContainerBackgroundLayer(float f, int mouseX, int mouseY) {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
      this.drawTexturedModalRect(this.guiLeft, this.guiTop, 0, 0, this.xSize, this.ySize);
      this.drawTexturedModalRect(this.guiLeft + 100 + (int)(this.transporter.threshold * 6.78), this.guiTop + 122, this.xSize, 0, 4, 15);
      int threshold = this.transporter.getThreshold();
      int width = this.fontRendererObj.getStringWidth("x" + threshold);
      this.fontRendererObj.drawStringWithShadow("x" + threshold, this.guiLeft + 167 - width, this.guiTop + 12, -1);
      this.transporterName.drawTextBox();
   }

   protected void mouseClicked(int mouseX, int mouseY, int button) {
      super.mouseClicked(mouseX, mouseY, button);
      this.transporterName.mouseClicked(mouseX, mouseY, button);
   }

   protected void mouseClickMove(int mouseX, int mouseY, int lastButtonClicked, long timeSinceLastClick) {
      super.mouseClickMove(mouseX, mouseY, lastButtonClicked, timeSinceLastClick);
      int slidPos = this.transporter.threshold;
      if (this.isInAABB(mouseX, mouseY, this.guiLeft + 98, this.guiTop + 120, 74, 20)) {
         slidPos = (int)((mouseX - (this.guiLeft + 98)) / 6.78);
         slidPos = MathHelper.clamp_int(slidPos, 0, 10);
         NBTTagCompound data = new NBTTagCompound();
         data.setDouble("threshold", slidPos);
         PacketDispatcher.wrapper.sendToServer(new NBTControlPacket(data, this.transporter.xCoord, this.transporter.yCoord, this.transporter.zCoord));
      }
   }

   protected void keyTyped(char c, int key) {
      if (this.transporterName.textboxKeyTyped(c, key)) {
         this.setName();
      } else {
         super.keyTyped(c, key);
      }

      if (key == 1) {
         this.mc.thePlayer.closeScreen();
      }
   }

   private void setName() {
      this.transporter.setTransporterName(this.transporterName.getText());
   }

   private boolean isInAABB(int mouseX, int mouseY, int x, int y, int width, int height) {
      return x <= mouseX && x + width > mouseX && y <= mouseY && y + height > mouseY;
   }
}

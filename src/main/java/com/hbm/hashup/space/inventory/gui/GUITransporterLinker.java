// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/inventory/gui/GUITransporterLinker.java（1:1，仅重写包名）
package com.hbm.hashup.space.inventory.gui;

import com.hbm.items.ModItems;
import com.hbm.hashup.space.items.tool.ItemTransporterLinker;
import com.hbm.packet.PacketDispatcher;
import com.hbm.packet.toserver.NBTControlPacket;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;
import com.hbm.hashup.space.content.SpaceMiscItems;

public class GUITransporterLinker extends GuiScreen {
   protected static final ResourceLocation texture = new ResourceLocation("hbmhashup:textures/gui/tool/gui_transport_linker.png");
   protected int xSize = 218;
   protected int ySize = 201;
   protected int guiLeft;
   protected int guiTop;
   private GuiTextField search;
   private int index = 0;
   protected ItemTransporterLinker.TransporterInfo linkFromTransporter;
   protected ItemTransporterLinker.TransporterInfo linkToTransporter;
   protected List<ItemTransporterLinker.TransporterInfo> transporters;
   private List<ItemTransporterLinker.TransporterInfo> visibleTransporters;
   private final EntityPlayer player;

   public GUITransporterLinker(
      EntityPlayer player, List<ItemTransporterLinker.TransporterInfo> transporters, ItemTransporterLinker.TransporterInfo linkFromTransporter
   ) {
      this.player = player;
      this.linkFromTransporter = linkFromTransporter;
      if (linkFromTransporter != null) {
         this.linkToTransporter = linkFromTransporter.linkedTo;
      }

      this.transporters = transporters;
   }

   public void drawScreen(int mouseX, int mouseY, float f) {
      this.drawDefaultBackground();
      this.drawGuiContainerBackgroundLayer(mouseX, mouseY);
      this.drawGuiContainerForegroundLayer(mouseX, mouseY);
      if (!Mouse.isButtonDown(0) && !Mouse.isButtonDown(1) && Mouse.next()) {
         int scroll = Mouse.getEventDWheel();
         if (scroll > 0 && this.index > 0) {
            this.index--;
         }

         if (scroll < 0 && this.index < this.visibleTransporters.size() - 5) {
            this.index++;
         }
      }
   }

   public void updateScreen() {
      if (this.player.getHeldItem() == null || this.player.getHeldItem().getItem() != SpaceMiscItems.transporter_linker) {
         this.player.closeScreen();
      }
   }

   public void initGui() {
      this.guiLeft = (this.width - this.xSize) / 2;
      this.guiTop = (this.height - this.ySize) / 2;
      Keyboard.enableRepeatEvents(true);
      this.search = new GuiTextField(this.fontRendererObj, this.guiLeft + 59, this.guiTop + 46, 86, 12);
      this.search.setTextColor(-1);
      this.search.setDisabledTextColour(-1);
      this.search.setEnableBackgroundDrawing(false);
      this.search.setFocused(true);
      this.updateSearch();
   }

   public void onGuiClosed() {
      Keyboard.enableRepeatEvents(false);
   }

   protected void drawGuiContainerBackgroundLayer(int mouseX, int mouseY) {
      int hideScroll = this.visibleTransporters.size() <= 5 ? 20 : 0;
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
      this.drawTexturedModalRect(this.guiLeft, this.guiTop, 0, 0, this.xSize - hideScroll, this.ySize);
      if (this.search.isFocused()) {
         this.drawTexturedModalRect(this.guiLeft + 55, this.guiTop + 41, 0, this.ySize, 107, 18);
      }

      this.search.drawTextBox();
      int x = this.guiLeft + 37;
      int textLeftX = this.guiLeft + 62;
      int textRightX = this.guiLeft + 188;
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      Minecraft.getMinecraft().getTextureManager().bindTexture(this.linkFromTransporter.planet);
      func_146110_a(x, this.guiTop + 14, 0.0F, 0.0F, 16, 16, 16.0F, 16.0F);
      String coordinates = "x: " + this.linkFromTransporter.x + ", z: " + this.linkFromTransporter.z;
      int width = this.fontRendererObj.getStringWidth(coordinates);
      this.fontRendererObj.drawStringWithShadow(this.linkFromTransporter.name, textLeftX, this.guiTop + 13, 65280);
      this.fontRendererObj.drawStringWithShadow(coordinates, textRightX - width, this.guiTop + 23, 65280);

      for (int i = this.index; i < Math.min(this.index + 5, this.visibleTransporters.size()); i++) {
         ItemTransporterLinker.TransporterInfo transporter = this.visibleTransporters.get(i);
         int y = this.guiTop + 70 + (i - this.index) * 26;
         GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
         Minecraft.getMinecraft().getTextureManager().bindTexture(transporter.planet);
         func_146110_a(x, y, 0.0F, 0.0F, 16, 16, 16.0F, 16.0F);
         coordinates = "x: " + transporter.x + ", z: " + transporter.z;
         width = this.fontRendererObj.getStringWidth(coordinates);
         this.fontRendererObj.drawStringWithShadow(transporter.name, textLeftX, y - 1, 65280);
         this.fontRendererObj.drawStringWithShadow(coordinates, textRightX - width, y + 9, 65280);
      }
   }

   protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
      int x = this.guiLeft + 10;
      if (this.isInAABB(mouseX, mouseY, x, this.guiTop + 13, 18, 18)) {
         this.drawTexturedModalRect(x, this.guiTop + 13, this.xSize + 18, 0, 18, 18);
      }

      for (int i = this.index; i < Math.min(this.index + 5, this.visibleTransporters.size()); i++) {
         ItemTransporterLinker.TransporterInfo transporter = this.visibleTransporters.get(i);
         int y = this.guiTop + 69 + (i - this.index) * 26;
         if (this.linkToTransporter != null && this.linkToTransporter.equals(transporter)) {
            this.drawTexturedModalRect(x, y, this.xSize, 18, 18, 18);
            if (this.isInAABB(mouseX, mouseY, x, y, 18, 18)) {
               this.drawTexturedModalRect(x, y, this.xSize + 18, 0, 18, 18);
            }
         } else if (this.isInAABB(mouseX, mouseY, x, y, 18, 18)) {
            this.drawTexturedModalRect(x, y, this.xSize, 0, 18, 18);
         }
      }

      if (this.visibleTransporters.size() > 5) {
         x = this.guiLeft + 202;
         int y = this.guiTop + 68 + MathHelper.floor_float((float)this.index / (this.visibleTransporters.size() - 5) * 114.0F);
         this.drawTexturedModalRect(x, y, this.xSize, 54, 14, 15);
      }
   }

   protected void mouseClicked(int mouseX, int mouseY, int button) {
      this.search.mouseClicked(mouseX, mouseY, button);
      int x = this.guiLeft + 10;
      if (this.isInAABB(mouseX, mouseY, x, this.guiTop + 13, 18, 18) && this.selectTransporter(null)) {
         this.player.closeScreen();
      }

      for (int i = this.index; i < Math.min(this.index + 5, this.visibleTransporters.size()); i++) {
         int y = this.guiTop + 69 + (i - this.index) * 26;
         if (this.isInAABB(mouseX, mouseY, x, y, 18, 18) && this.selectTransporter(this.visibleTransporters.get(i))) {
            this.player.closeScreen();
         }
      }
   }

   protected void mouseClickMove(int mouseX, int mouseY, int lastButtonClicked, long timeSinceLastClick) {
      super.mouseClickMove(mouseX, mouseY, lastButtonClicked, timeSinceLastClick);
      if (this.isInAABB(mouseX, mouseY, this.guiLeft + 198, this.guiTop + 64, 22, 137)) {
         this.index = MathHelper.floor_float((mouseY - (this.guiTop + 68)) / 114.0F * (this.visibleTransporters.size() - 5));
         this.index = MathHelper.clamp_int(this.index, 0, this.visibleTransporters.size() - 5);
      }
   }

   private boolean selectTransporter(ItemTransporterLinker.TransporterInfo transporter) {
      if (this.linkFromTransporter.equals(transporter)) {
         return false;
      } else {
         if (this.linkToTransporter != null && this.linkToTransporter.equals(transporter)) {
            this.linkTransporters(this.linkFromTransporter, null);
         } else {
            this.linkTransporters(this.linkFromTransporter, transporter);
         }

         return true;
      }
   }

   private void linkTransporters(ItemTransporterLinker.TransporterInfo from, ItemTransporterLinker.TransporterInfo to) {
      if (from != null || to != null) {
         if (to == null) {
            NBTTagCompound data = new NBTTagCompound();
            data.setBoolean("unlink", true);
            PacketDispatcher.wrapper.sendToServer(new NBTControlPacket(data, from.x, from.y, from.z));
         } else if (from == null) {
            NBTTagCompound data = new NBTTagCompound();
            data.setBoolean("unlink", true);
            PacketDispatcher.wrapper.sendToServer(new NBTControlPacket(data, to.x, to.y, to.z));
         } else {
            NBTTagCompound data = new NBTTagCompound();
            data.setInteger("dimensionId", to.dimensionId);
            data.setIntArray("linkedTo", new int[]{to.x, to.y, to.z});
            PacketDispatcher.wrapper.sendToServer(new NBTControlPacket(data, from.x, from.y, from.z));
         }
      }
   }

   protected void keyTyped(char c, int key) {
      if (this.search.textboxKeyTyped(c, key)) {
         this.updateSearch();
      } else {
         super.keyTyped(c, key);
      }

      if (key == 1) {
         this.mc.thePlayer.closeScreen();
      }
   }

   private void updateSearch() {
      this.visibleTransporters = new ArrayList<>();
      this.index = 0;
      String subs = this.search.getText().toLowerCase(Locale.US);

      for (ItemTransporterLinker.TransporterInfo transporter : this.transporters) {
         if (!transporter.equals(this.linkFromTransporter)
            && (transporter.linkedTo == null || transporter.linkedTo.equals(this.linkFromTransporter))
            && transporter.name.toLowerCase(Locale.US).contains(subs)) {
            this.visibleTransporters.add(transporter);
         }
      }
   }

   public boolean doesGuiPauseGame() {
      return false;
   }

   private boolean isInAABB(int mouseX, int mouseY, int x, int y, int width, int height) {
      return x <= mouseX && x + width > mouseX && y <= mouseY && y + height > mouseY;
   }
}

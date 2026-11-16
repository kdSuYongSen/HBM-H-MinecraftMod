package com.hbm.inventory.gui;

import api.hbm.energymk2.IBatteryItem;
import com.hbm.inventory.container.ContainerBatterySocket;
import com.hbm.packet.PacketDispatcher;
import com.hbm.packet.toserver.NBTControlPacket;
import com.hbm.tileentity.machine.storage.TileEntityBatterySocket;
import com.hbm.util.BobMathUtil;
import com.hbm.util.i18n.I18nUtil;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class GUIBatterySocket extends GuiInfoContainer {
   private static ResourceLocation texture = new ResourceLocation("hbm:textures/gui/storage/gui_battery_socket.png");
   private TileEntityBatterySocket battery;

   public GUIBatterySocket(InventoryPlayer invPlayer, TileEntityBatterySocket tedf) {
      super(new ContainerBatterySocket(invPlayer, tedf));
      this.battery = tedf;
      this.xSize = 176;
      this.ySize = 181;
   }

   public void drawScreen(int mouseX, int mouseY, float f) {
      super.drawScreen(mouseX, mouseY, f);
      if (this.battery.slots[0] != null && this.battery.slots[0].getItem() instanceof IBatteryItem) {
         IBatteryItem item = (IBatteryItem)this.battery.slots[0].getItem();
         String deltaText = BobMathUtil.getShortNumber(Math.abs(this.battery.delta)) + "HE/s";
         if (this.battery.delta > 0L) {
            deltaText = EnumChatFormatting.GREEN + "+" + deltaText;
         } else if (this.battery.delta < 0L) {
            deltaText = EnumChatFormatting.RED + "-" + deltaText;
         } else {
            deltaText = EnumChatFormatting.YELLOW + "+" + deltaText;
         }

         String[] info = new String[]{
            BobMathUtil.getShortNumber(item.getCharge(this.battery.slots[0]))
               + "/"
               + BobMathUtil.getShortNumber(item.getMaxCharge(this.battery.slots[0]))
               + "HE",
            deltaText
         };
         this.drawCustomInfoStat(mouseX, mouseY, this.guiLeft + 62, this.guiTop + 69 - 52, 34, 52, mouseX, mouseY, info);
      }

      String lang = null;
      switch (this.battery.priority) {
         case LOW:
            lang = "low";
            break;
         case HIGH:
            lang = "high";
            break;
         default:
            lang = "normal";
      }

      List<String> priority = new ArrayList<>();
      priority.add(I18nUtil.resolveKey("battery.priority." + lang));
      priority.add(I18nUtil.resolveKey("battery.priority.recommended"));
      String[] desc = I18nUtil.resolveKeyArray("battery.priority." + lang + ".desc");

      for (String s : desc) {
         priority.add(s);
      }

      this.drawCustomInfoStat(mouseX, mouseY, this.guiLeft + 125, this.guiTop + 35, 16, 16, mouseX, mouseY, priority);
   }

   protected void mouseClicked(int x, int y, int i) {
      super.mouseClicked(x, y, i);
      NBTTagCompound data = new NBTTagCompound();
      if (this.checkClick(x, y, 106, 16, 18, 18)) {
         this.click();
         data.setBoolean("low", true);
      }

      if (this.checkClick(x, y, 106, 52, 18, 18)) {
         this.click();
         data.setBoolean("high", true);
      }

      if (this.checkClick(x, y, 125, 35, 16, 16)) {
         this.click();
         data.setBoolean("priority", true);
      }

      if (!data.hasNoTags()) {
         PacketDispatcher.wrapper.sendToServer(new NBTControlPacket(data, this.battery.xCoord, this.battery.yCoord, this.battery.zCoord));
      }
   }

   protected void drawGuiContainerForegroundLayer(int i, int j) {
      String name = this.battery.hasCustomInventoryName() ? this.battery.getInventoryName() : I18n.format(this.battery.getInventoryName(), new Object[0]);
      this.fontRendererObj.drawString(name, this.xSize / 2 - this.fontRendererObj.getStringWidth(name) / 2, 6, 4210752);
      this.fontRendererObj.drawString(I18n.format("container.inventory", new Object[0]), 8, this.ySize - 96 + 2, 4210752);
   }

   protected void drawGuiContainerBackgroundLayer(float p_146976_1_, int p_146976_2_, int p_146976_3_) {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
      this.drawTexturedModalRect(this.guiLeft, this.guiTop, 0, 0, this.xSize, this.ySize);
      if (this.battery.slots[0] != null && this.battery.slots[0].getItem() instanceof IBatteryItem) {
         IBatteryItem item = (IBatteryItem)this.battery.slots[0].getItem();
         long power = item.getCharge(this.battery.slots[0]);
         long maxPower = item.getMaxCharge(this.battery.slots[0]);
         if (power > 92233720368547758L) {
            power /= 100L;
            maxPower /= 100L;
         }

         if (maxPower <= 1L) {
            maxPower = 1L;
         }

         int p = (int)(power * 52L / maxPower);
         this.drawTexturedModalRect(this.guiLeft + 62, this.guiTop + 69 - p, 176, 52 - p, 34, p);
      }

      this.drawTexturedModalRect(this.guiLeft + 106, this.guiTop + 16, 176, 52 + this.battery.redLow * 18, 18, 18);
      this.drawTexturedModalRect(this.guiLeft + 106, this.guiTop + 52, 176, 52 + this.battery.redHigh * 18, 18, 18);
      this.drawTexturedModalRect(this.guiLeft + 125, this.guiTop + 35, 194, 52 + this.battery.priority.ordinal() * 16 - 16, 16, 16);
   }
}

// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/inventory/gui/GUIMachineBattery.java（1:1，仅重写包名）
package com.hbm.hashup.space.inventory.gui;

import com.hbm.hashup.space.inventory.container.SpaceContainerMachineBattery;
import com.hbm.packet.PacketDispatcher;
import com.hbm.packet.toserver.AuxButtonPacket;
import com.hbm.hashup.space.tileentity.machine.storage.SpaceTileEntityMachineBattery;
import com.hbm.hashup.space.util.SpaceMath;
import com.hbm.util.i18n.I18nUtil;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;
import com.hbm.inventory.gui.GuiInfoContainer;

public class SpaceGUIMachineBattery extends GuiInfoContainer {
   private static ResourceLocation texture = new ResourceLocation("hbm:textures/gui/storage/gui_battery.png");
   private SpaceTileEntityMachineBattery battery;

   public SpaceGUIMachineBattery(InventoryPlayer invPlayer, SpaceTileEntityMachineBattery tedf) {
      super(new SpaceContainerMachineBattery(invPlayer, tedf));
      this.battery = tedf;
      this.xSize = 176;
      this.ySize = 166;
   }

   public void drawScreen(int mouseX, int mouseY, float f) {
      super.drawScreen(mouseX, mouseY, f);
      this.drawElectricityInfo(this, mouseX, mouseY, this.guiLeft + 62, this.guiTop + 69 - 52, 52, 52, this.battery.power, this.battery.getMaxPower());
      String deltaText = SpaceMath.getShortNumber(Math.abs(this.battery.delta)) + "HE/s";
      if (this.battery.delta > 0L) {
         deltaText = EnumChatFormatting.GREEN + "+" + deltaText;
      } else if (this.battery.delta < 0L) {
         deltaText = EnumChatFormatting.RED + "-" + deltaText;
      } else {
         deltaText = EnumChatFormatting.YELLOW + "+" + deltaText;
      }

      String[] info = new String[]{
         SpaceMath.getShortNumber(this.battery.power) + "/" + SpaceMath.getShortNumber(this.battery.getMaxPower()) + "HE", deltaText
      };
      this.drawCustomInfoStat(mouseX, mouseY, this.guiLeft + 62, this.guiTop + 69 - 52, 52, 52, mouseX, mouseY, info);
      String lang = null;
      switch (this.battery.priority) {
         case LOW:
            lang = "low";
            break;
         case NORMAL:
            lang = "normal";
            break;
         case HIGH:
            lang = "high";
      }

      List<String> priority = new ArrayList<>();
      priority.add(I18nUtil.resolveKey("battery.priority." + lang));
      priority.add(I18nUtil.resolveKey("battery.priority.recommended"));
      String[] desc = I18nUtil.resolveKeyArray("battery.priority." + lang + ".desc");

      for (String s : desc) {
         priority.add(s);
      }

      this.drawCustomInfoStat(mouseX, mouseY, this.guiLeft + 152, this.guiTop + 35, 16, 16, mouseX, mouseY, priority);
   }

   protected void mouseClicked(int x, int y, int i) {
      super.mouseClicked(x, y, i);
      if (this.guiLeft + 133 <= x && this.guiLeft + 133 + 18 > x && this.guiTop + 16 < y && this.guiTop + 16 + 18 >= y) {
         this.mc.getSoundHandler().playSound(PositionedSoundRecord.func_147674_a(new ResourceLocation("gui.button.press"), 1.0F));
         PacketDispatcher.wrapper.sendToServer(new AuxButtonPacket(this.battery.xCoord, this.battery.yCoord, this.battery.zCoord, 0, 0));
      }

      if (this.guiLeft + 133 <= x && this.guiLeft + 133 + 18 > x && this.guiTop + 52 < y && this.guiTop + 52 + 18 >= y) {
         this.mc.getSoundHandler().playSound(PositionedSoundRecord.func_147674_a(new ResourceLocation("gui.button.press"), 1.0F));
         PacketDispatcher.wrapper.sendToServer(new AuxButtonPacket(this.battery.xCoord, this.battery.yCoord, this.battery.zCoord, 0, 1));
      }

      if (this.guiLeft + 152 <= x && this.guiLeft + 152 + 16 > x && this.guiTop + 35 < y && this.guiTop + 35 + 16 >= y) {
         this.mc.getSoundHandler().playSound(PositionedSoundRecord.func_147674_a(new ResourceLocation("gui.button.press"), 1.0F));
         PacketDispatcher.wrapper.sendToServer(new AuxButtonPacket(this.battery.xCoord, this.battery.yCoord, this.battery.zCoord, 0, 2));
      }
   }

   protected void drawGuiContainerForegroundLayer(int i, int j) {
      String name = this.battery.hasCustomInventoryName() ? this.battery.getInventoryName() : I18n.format(this.battery.getInventoryName(), new Object[0]);
      name = name + " (" + this.battery.power + " HE)";
      this.fontRendererObj.drawString(name, this.xSize / 2 - this.fontRendererObj.getStringWidth(name) / 2, 6, 4210752);
      this.fontRendererObj.drawString(I18n.format("container.inventory", new Object[0]), 8, this.ySize - 96 + 2, 4210752);
   }

   protected void drawGuiContainerBackgroundLayer(float p_146976_1_, int p_146976_2_, int p_146976_3_) {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
      this.drawTexturedModalRect(this.guiLeft, this.guiTop, 0, 0, this.xSize, this.ySize);
      if (this.battery.power > 0L) {
         int i = (int)this.battery.getPowerRemainingScaled(52L);
         this.drawTexturedModalRect(this.guiLeft + 62, this.guiTop + 69 - i, 176, 52 - i, 52, i);
      }

      int i = this.battery.redLow;
      this.drawTexturedModalRect(this.guiLeft + 133, this.guiTop + 16, 176, 52 + i * 18, 18, 18);
      int j = this.battery.redHigh;
      this.drawTexturedModalRect(this.guiLeft + 133, this.guiTop + 52, 176, 52 + j * 18, 18, 18);
      this.drawTexturedModalRect(this.guiLeft + 152, this.guiTop + 35, 194, 52 + this.battery.priority.ordinal() * 16 - 16, 16, 16);
   }
}

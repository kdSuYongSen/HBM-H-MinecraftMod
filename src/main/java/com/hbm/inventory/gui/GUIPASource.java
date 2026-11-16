package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerPASource;
import com.hbm.packet.PacketDispatcher;
import com.hbm.packet.toserver.NBTControlPacket;
import com.hbm.tileentity.machine.albion.TileEntityPASource;
import com.hbm.util.i18n.I18nUtil;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class GUIPASource extends GuiInfoContainer {
   private static ResourceLocation texture = new ResourceLocation("hbm:textures/gui/particleaccelerator/gui_source.png");
   private TileEntityPASource source;

   public GUIPASource(InventoryPlayer player, TileEntityPASource source) {
      super(new ContainerPASource(player, source));
      this.source = source;
      this.xSize = 176;
      this.ySize = 204;
   }

   public void drawScreen(int mouseX, int mouseY, float f) {
      super.drawScreen(mouseX, mouseY, f);
      this.source.coolantTanks[0].renderTankInfo(this, mouseX, mouseY, this.guiLeft + 134, this.guiTop + 36, 16, 52);
      this.source.coolantTanks[1].renderTankInfo(this, mouseX, mouseY, this.guiLeft + 152, this.guiTop + 36, 16, 52);
      this.drawElectricityInfo(this, mouseX, mouseY, this.guiLeft + 8, this.guiTop + 18, 16, 52, this.source.power, this.source.getMaxPower());
      List<String> info = new ArrayList<>();
      info.add(EnumChatFormatting.BLUE + "Last momentum: " + EnumChatFormatting.RESET + String.format(Locale.US, "%,d", this.source.lastSpeed));
      String[] message = I18nUtil.resolveKeyArray("pa." + this.source.state.name().toLowerCase(Locale.US) + ".desc");

      for (String s : message) {
         info.add(EnumChatFormatting.YELLOW + s);
      }

      this.drawCustomInfoStat(mouseX, mouseY, this.guiLeft + 105, this.guiTop + 16, 10, 10, mouseX, mouseY, info);
      this.drawCustomInfoStat(
         mouseX, mouseY, this.guiLeft + 105, this.guiTop + 28, 10, 10, mouseX, mouseY, new String[]{EnumChatFormatting.RED + "Cancel operation"}
      );
   }

   protected void mouseClicked(int x, int y, int i) {
      super.mouseClicked(x, y, i);
      if (this.guiLeft + 105 <= x && this.guiLeft + 105 + 10 > x && this.guiTop + 28 < y && this.guiTop + 28 + 10 >= y) {
         this.mc.getSoundHandler().playSound(PositionedSoundRecord.func_147674_a(new ResourceLocation("gui.button.press"), 1.0F));
         NBTTagCompound data = new NBTTagCompound();
         data.setBoolean("cancel", true);
         PacketDispatcher.wrapper.sendToServer(new NBTControlPacket(data, this.source.xCoord, this.source.yCoord, this.source.zCoord));
      }
   }

   protected void drawGuiContainerForegroundLayer(int i, int j) {
      String name = this.source.hasCustomInventoryName() ? this.source.getInventoryName() : I18n.format(this.source.getInventoryName(), new Object[0]);
      this.fontRendererObj.drawString(name, this.xSize / 2 - this.fontRendererObj.getStringWidth(name) / 2 - 9, 4, 16777215);
      this.fontRendererObj.drawString(I18n.format("container.inventory", new Object[0]), 8, this.ySize - 96 + 2, 4210752);
      this.fontRendererObj.drawString(EnumChatFormatting.AQUA + "/123K", 136, 22, 4210752);
      int heat = (int)Math.ceil(this.source.temperature);
      String label = (heat > 123 ? EnumChatFormatting.RED : EnumChatFormatting.AQUA) + "" + heat + "K";
      this.fontRendererObj.drawString(label, 166 - this.fontRendererObj.getStringWidth(label), 12, 4210752);
      String state = I18n.format("pa." + this.source.state.name().toLowerCase(Locale.US), new Object[0]);
      this.fontRendererObj.drawString(state, 79 - this.fontRendererObj.getStringWidth(state) / 2, 76, this.source.state.color);
   }

   protected void drawGuiContainerBackgroundLayer(float interp, int x, int y) {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
      this.drawTexturedModalRect(this.guiLeft, this.guiTop, 0, 0, this.xSize, this.ySize);
      int j = (int)(this.source.power * 52L / this.source.getMaxPower());
      this.drawTexturedModalRect(this.guiLeft + 8, this.guiTop + 70 - j, 184, 52 - j, 16, j);
      int heat = (int)Math.ceil(this.source.temperature);
      if (heat <= 123) {
         this.drawTexturedModalRect(this.guiLeft + 44, this.guiTop + 16, 176, 8, 8, 8);
      }

      if (this.source.power >= 100000L) {
         this.drawTexturedModalRect(this.guiLeft + 44, this.guiTop + 41, 176, 8, 8, 8);
      }

      int color = this.source.state.color;
      float red = (color & 0xFF0000) >> 16;
      float green = (color & 0xFF00) >> 8;
      float blue = color & 0xFF;
      GL11.glColor4f(red, green, blue, 1.0F);
      this.drawTexturedModalRect(this.guiLeft + 45, this.guiTop + 73, 176, 52, 68, 14);
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      this.source.coolantTanks[0].renderTank(this.guiLeft + 134, this.guiTop + 88, this.zLevel, 16, 52);
      this.source.coolantTanks[1].renderTank(this.guiLeft + 152, this.guiTop + 88, this.zLevel, 16, 52);
   }
}

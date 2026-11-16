package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerOilburner;
import com.hbm.inventory.fluid.trait.FT_Flammable;
import com.hbm.packet.PacketDispatcher;
import com.hbm.packet.toserver.NBTControlPacket;
import com.hbm.tileentity.machine.TileEntityHeaterOilburner;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class GUIOilburner extends GuiInfoContainer {
   private static ResourceLocation texture = new ResourceLocation("hbm:textures/gui/machine/gui_oilburner.png");
   private TileEntityHeaterOilburner diFurnace;
   private int burnRate;
   private boolean usingSlider = false;

   public GUIOilburner(InventoryPlayer invPlayer, TileEntityHeaterOilburner tedf) {
      super(new ContainerOilburner(invPlayer, tedf));
      this.diFurnace = tedf;
      this.burnRate = tedf.burnRate;
      this.xSize = 176;
      this.ySize = 203;
   }

   public void drawScreen(int x, int y, float interp) {
      super.drawScreen(x, y, interp);
      this.drawCustomInfoStat(
         x,
         y,
         this.guiLeft + 116,
         this.guiTop + 17,
         16,
         52,
         x,
         y,
         new String[]{
            String.format(Locale.US, "%,d", this.diFurnace.heatEnergy) + " / " + String.format(Locale.US, "%,d", this.diFurnace.maxHeatEnergy) + " TU"
         }
      );
      if (this.usingSlider || this.guiLeft + 70 <= x && this.guiLeft + 70 + 36 > x && this.guiTop + 23 < y && this.guiTop + 23 + 8 >= y) {
         this.drawInfo(
            MathHelper.clamp_int(x, this.guiLeft + 70, this.guiLeft + 106),
            MathHelper.clamp_int(y, this.guiTop + 23, this.guiTop + 31),
            new String[]{this.burnRate + " mB/t"}
         );
      }

      if (this.diFurnace.tank.getTankType().hasTrait(FT_Flammable.class)) {
         int heat = (int)(this.diFurnace.tank.getTankType().getTrait(FT_Flammable.class).getHeatEnergy() * this.burnRate / 1000L);
         String c = EnumChatFormatting.YELLOW + "";
         this.drawCustomInfoStat(
            x,
            y,
            this.guiLeft + 79,
            this.guiTop + 34,
            18,
            18,
            x,
            y,
            new String[]{c + String.format(Locale.US, "%,d", heat) + " TU/t", c + String.format(Locale.US, "%,d", heat * 20) + " TU/s"}
         );
      }

      this.drawCustomInfoStat(x, y, this.guiLeft + 70, this.guiTop + 54, 35, 15, x, y, new String[]{"Ignition"});
      this.diFurnace.tank.renderTankInfo(this, x, y, this.guiLeft + 44, this.guiTop + 17, 16, 52);
      if (this.usingSlider) {
         int burnRate = MathHelper.clamp_int((x - this.guiLeft - 70) * this.diFurnace.maxBurnRate / 32, 1, this.diFurnace.maxBurnRate);
         if (burnRate != this.burnRate) {
            this.burnRate = burnRate;
            NBTTagCompound data = new NBTTagCompound();
            data.setInteger("burnRate", burnRate);
            PacketDispatcher.wrapper.sendToServer(new NBTControlPacket(data, this.diFurnace.xCoord, this.diFurnace.yCoord, this.diFurnace.zCoord));
         }
      }
   }

   protected void mouseClicked(int x, int y, int i) {
      super.mouseClicked(x, y, i);
      if (this.guiLeft + 80 <= x && this.guiLeft + 80 + 16 > x && this.guiTop + 54 < y && this.guiTop + 54 + 14 >= y) {
         this.mc.getSoundHandler().playSound(PositionedSoundRecord.func_147674_a(new ResourceLocation("gui.button.press"), 1.0F));
         NBTTagCompound data = new NBTTagCompound();
         data.setBoolean("toggle", true);
         PacketDispatcher.wrapper.sendToServer(new NBTControlPacket(data, this.diFurnace.xCoord, this.diFurnace.yCoord, this.diFurnace.zCoord));
      }

      if (this.guiLeft + 70 <= x && this.guiLeft + 70 + 36 > x && this.guiTop + 23 < y && this.guiTop + 23 + 8 >= y) {
         this.mc.getSoundHandler().playSound(PositionedSoundRecord.func_147674_a(new ResourceLocation("gui.button.press"), 1.0F));
         this.usingSlider = true;
      }
   }

   protected void mouseMovedOrUp(int x, int y, int i) {
      super.mouseMovedOrUp(x, y, i);
      if (this.usingSlider && (i == 0 || i == 1)) {
         this.usingSlider = false;
      }
   }

   protected void drawGuiContainerForegroundLayer(int i, int j) {
      String name = this.diFurnace.hasCustomInventoryName() ? this.diFurnace.getInventoryName() : I18n.format(this.diFurnace.getInventoryName(), new Object[0]);
      this.fontRendererObj.drawString(name, this.xSize / 2 - this.fontRendererObj.getStringWidth(name) / 2, 6, 4210752);
      this.fontRendererObj.drawString(I18n.format("container.inventory", new Object[0]), 8, this.ySize - 96 + 2, 4210752);
   }

   protected void drawGuiContainerBackgroundLayer(float p_146976_1_, int p_146976_2_, int p_146976_3_) {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
      this.drawTexturedModalRect(this.guiLeft, this.guiTop, 0, 0, this.xSize, this.ySize);
      int i = this.diFurnace.heatEnergy * 52 / this.diFurnace.maxHeatEnergy;
      this.drawTexturedModalRect(this.guiLeft + 116, this.guiTop + 69 - i, 194, 52 - i, 16, i);
      int j = (this.burnRate - 1) * 32 / (this.diFurnace.maxBurnRate - 1);
      if (j > 32) {
         j = 32;
         this.burnRate = this.diFurnace.burnRate;
      }

      this.drawTexturedModalRect(this.guiLeft + 71 + j, this.guiTop + 23, 210, 14, 4, 8);
      if (this.diFurnace.isOn) {
         this.drawTexturedModalRect(this.guiLeft + 70, this.guiTop + 54, 210, 0, 35, 14);
         if (this.diFurnace.tank.getFill() > 0 && this.diFurnace.tank.getTankType().hasTrait(FT_Flammable.class)) {
            this.drawTexturedModalRect(this.guiLeft + 79, this.guiTop + 34, 176, 0, 18, 18);
         }
      }

      this.diFurnace.tank.renderTank(this.guiLeft + 44, this.guiTop + 69, this.zLevel, 16, 52);
   }
}

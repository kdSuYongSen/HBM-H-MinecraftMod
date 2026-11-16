package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerElectrolyserFluid;
import com.hbm.packet.PacketDispatcher;
import com.hbm.packet.toserver.NBTControlPacket;
import com.hbm.tileentity.machine.TileEntityElectrolyser;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class GUIElectrolyserFluid extends GuiInfoContainer {
   public static ResourceLocation texture = new ResourceLocation("hbm:textures/gui/processing/gui_electrolyser_fluid.png");
   private TileEntityElectrolyser electrolyser;

   public GUIElectrolyserFluid(InventoryPlayer invPlayer, TileEntityElectrolyser electrolyser) {
      super(new ContainerElectrolyserFluid(invPlayer, electrolyser));
      this.electrolyser = electrolyser;
      this.xSize = 210;
      this.ySize = 204;
   }

   public void drawScreen(int mouseX, int mouseY, float f) {
      super.drawScreen(mouseX, mouseY, f);
      this.electrolyser.tanks[0].renderTankInfo(this, mouseX, mouseY, this.guiLeft + 42, this.guiTop + 18, 16, 52);
      this.electrolyser.tanks[1].renderTankInfo(this, mouseX, mouseY, this.guiLeft + 96, this.guiTop + 18, 16, 52);
      this.electrolyser.tanks[2].renderTankInfo(this, mouseX, mouseY, this.guiLeft + 116, this.guiTop + 18, 16, 52);
      this.drawElectricityInfo(this, mouseX, mouseY, this.guiLeft + 186, this.guiTop + 18, 16, 89, this.electrolyser.power, 20000000L);
   }

   protected void mouseClicked(int x, int y, int i) {
      super.mouseClicked(x, y, i);
      if (this.guiLeft + 8 <= x && this.guiLeft + 8 + 54 > x && this.guiTop + 82 < y && this.guiTop + 82 + 12 >= y) {
         this.mc.getSoundHandler().playSound(PositionedSoundRecord.func_147674_a(new ResourceLocation("gui.button.press"), 1.0F));
         NBTTagCompound data = new NBTTagCompound();
         data.setBoolean("sgm", true);
         PacketDispatcher.wrapper.sendToServer(new NBTControlPacket(data, this.electrolyser.xCoord, this.electrolyser.yCoord, this.electrolyser.zCoord));
      }
   }

   protected void drawGuiContainerForegroundLayer(int i, int j) {
      String name = this.electrolyser.hasCustomInventoryName()
         ? this.electrolyser.getInventoryName()
         : I18n.format(this.electrolyser.getInventoryName(), new Object[0]);
      this.fontRendererObj.drawString(name, this.xSize / 2 - this.fontRendererObj.getStringWidth(name) / 2 - 16, 7, 16777215);
      this.fontRendererObj.drawString(I18n.format("container.inventory", new Object[0]), 8, this.ySize - 94, 4210752);
   }

   protected void drawGuiContainerBackgroundLayer(float p_146976_1_, int p_146976_2_, int p_146976_3_) {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
      this.drawTexturedModalRect(this.guiLeft, this.guiTop, 0, 0, this.xSize, this.ySize);
      int p = (int)(this.electrolyser.power * 89L / 20000000L);
      this.drawTexturedModalRect(this.guiLeft + 186, this.guiTop + 107 - p, 210, 89 - p, 16, p);
      if (this.electrolyser.power >= this.electrolyser.usageFluid) {
         this.drawTexturedModalRect(this.guiLeft + 190, this.guiTop + 4, 226, 40, 9, 12);
      }

      int e = this.electrolyser.progressFluid * 41 / this.electrolyser.processFluidTime;
      this.drawTexturedModalRect(this.guiLeft + 62, this.guiTop + 26, 226, 0, 12, e);
      this.electrolyser.tanks[0].renderTank(this.guiLeft + 42, this.guiTop + 70, this.zLevel, 16, 52);
      this.electrolyser.tanks[1].renderTank(this.guiLeft + 96, this.guiTop + 70, this.zLevel, 16, 52);
      this.electrolyser.tanks[2].renderTank(this.guiLeft + 116, this.guiTop + 70, this.zLevel, 16, 52);
   }
}

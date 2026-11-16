package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerMachineDiesel;
import com.hbm.packet.PacketDispatcher;
import com.hbm.packet.toserver.NBTControlPacket;
import com.hbm.tileentity.machine.TileEntityMachineDiesel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class GUIMachineDiesel extends GuiInfoContainer {
   private static ResourceLocation texture = new ResourceLocation("hbm:textures/gui/generators/gui_diesel.png");
   private TileEntityMachineDiesel diesel;

   public GUIMachineDiesel(InventoryPlayer invPlayer, TileEntityMachineDiesel tedf) {
      super(new ContainerMachineDiesel(invPlayer, tedf));
      this.diesel = tedf;
      this.xSize = 176;
      this.ySize = 203;
   }

   public void drawScreen(int mouseX, int mouseY, float f) {
      super.drawScreen(mouseX, mouseY, f);
      this.diesel.tank.renderTankInfo(this, mouseX, mouseY, this.guiLeft + 35, this.guiTop + 69 - 52, 16, 52);
      this.drawElectricityInfo(this, mouseX, mouseY, this.guiLeft + 141, this.guiTop + 69 - 52, 16, 52, this.diesel.power, this.diesel.powerCap);
      String[] text = new String[]{"Fuel consumption rate:", "  1 mB/t", "  20 mB/s", "(Consumption rate is constant)"};
      this.drawCustomInfoStat(mouseX, mouseY, this.guiLeft - 8, this.guiTop + 36, 16, 16, this.guiLeft, this.guiTop + 36 + 16, text);
      if (!this.diesel.hasAcceptableFuel()) {
         String[] text2 = new String[]{"Error: The currently set fuel type", "is not supported by this engine!"};
         this.drawCustomInfoStat(mouseX, mouseY, this.guiLeft - 8, this.guiTop + 36 + 32, 16, 16, this.guiLeft, this.guiTop + 36 + 16 + 32, text2);
      }
   }

   protected void mouseClicked(int x, int y, int i) {
      super.mouseClicked(x, y, i);
      if (this.guiLeft + 89 <= x && this.guiLeft + 89 + 16 > x && this.guiTop + 61 < y && this.guiTop + 61 + 14 >= y) {
         this.mc.getSoundHandler().playSound(PositionedSoundRecord.func_147674_a(new ResourceLocation("gui.button.press"), 1.0F));
         NBTTagCompound data = new NBTTagCompound();
         data.setBoolean("turnOn", true);
         PacketDispatcher.wrapper.sendToServer(new NBTControlPacket(data, this.diesel.xCoord, this.diesel.yCoord, this.diesel.zCoord));
      }
   }

   protected void drawGuiContainerForegroundLayer(int i, int j) {
      this.fontRendererObj.drawString(I18n.format("container.inventory", new Object[0]), 8, this.ySize - 96 + 2, 4210752);
   }

   protected void drawGuiContainerBackgroundLayer(float p_146976_1_, int p_146976_2_, int p_146976_3_) {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
      this.drawTexturedModalRect(this.guiLeft, this.guiTop, 0, 0, this.xSize, this.ySize);
      if (this.diesel.power > 0L) {
         int i = (int)this.diesel.getPowerScaled(52L);
         this.drawTexturedModalRect(this.guiLeft + 141, this.guiTop + 69 - i, 176, 52 - i, 16, i);
      }

      if (this.diesel.isOn) {
         this.drawTexturedModalRect(this.guiLeft + 79, this.guiTop + 61, 192, 16, 35, 14);
      }

      if (this.diesel.wasOn) {
         this.drawTexturedModalRect(this.guiLeft + 89, this.guiTop + 42, 192, 0, 16, 16);
      }

      this.drawInfoPanel(this.guiLeft - 8, this.guiTop + 36, 16, 16, 2);
      if (!this.diesel.hasAcceptableFuel()) {
         this.drawInfoPanel(this.guiLeft - 8, this.guiTop + 36 + 32, 16, 16, 6);
      }

      this.diesel.tank.renderTank(this.guiLeft + 35, this.guiTop + 69, this.zLevel, 16, 52);
   }
}

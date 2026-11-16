package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerDroneCrate;
import com.hbm.packet.PacketDispatcher;
import com.hbm.packet.toserver.NBTControlPacket;
import com.hbm.tileentity.network.TileEntityDroneCrate;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class GUIDroneCrate extends GuiInfoContainer {
   private static ResourceLocation texture = new ResourceLocation("hbm:textures/gui/storage/gui_crate_drone.png");
   private TileEntityDroneCrate crate;

   public GUIDroneCrate(InventoryPlayer invPlayer, TileEntityDroneCrate crate) {
      super(new ContainerDroneCrate(invPlayer, crate));
      this.crate = crate;
      this.xSize = 176;
      this.ySize = 185;
   }

   public void drawScreen(int x, int y, float interp) {
      super.drawScreen(x, y, interp);
      this.crate.tank.renderTankInfo(this, x, y, this.guiLeft + 125, this.guiTop + 17, 16, 34);
   }

   protected void mouseClicked(int x, int y, int i) {
      super.mouseClicked(x, y, i);
      String op = null;
      if (this.guiLeft + 151 <= x && this.guiLeft + 151 + 18 > x && this.guiTop + 16 < y && this.guiTop + 16 + 18 >= y) {
         op = "type";
      }

      if (this.guiLeft + 151 <= x && this.guiLeft + 151 + 18 > x && this.guiTop + 52 < y && this.guiTop + 52 + 18 >= y) {
         op = "mode";
      }

      if (op != null) {
         this.mc.getSoundHandler().playSound(PositionedSoundRecord.func_147674_a(new ResourceLocation("gui.button.press"), 1.0F));
         NBTTagCompound data = new NBTTagCompound();
         data.setBoolean(op, true);
         PacketDispatcher.wrapper.sendToServer(new NBTControlPacket(data, this.crate.xCoord, this.crate.yCoord, this.crate.zCoord));
      }
   }

   protected void drawGuiContainerForegroundLayer(int i, int j) {
      String name = this.crate.hasCustomInventoryName() ? this.crate.getInventoryName() : I18n.format(this.crate.getInventoryName(), new Object[0]);
      this.fontRendererObj.drawString(name, this.xSize / 2 - this.fontRendererObj.getStringWidth(name) / 2, 6, 4210752);
      this.fontRendererObj.drawString(I18n.format("container.inventory", new Object[0]), 8, this.ySize - 96 + 2, 4210752);
   }

   protected void drawGuiContainerBackgroundLayer(float interp, int x, int y) {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
      this.drawTexturedModalRect(this.guiLeft, this.guiTop, 0, 0, this.xSize, this.ySize);
      this.drawTexturedModalRect(this.guiLeft + 151, this.guiTop + 16, 194, this.crate.itemType ? 0 : 18, 18, 18);
      this.drawTexturedModalRect(this.guiLeft + 151, this.guiTop + 52, 176, this.crate.sendingMode ? 18 : 0, 18, 18);
      this.crate.tank.renderTank(this.guiLeft + 125, this.guiTop + 51, this.zLevel, 16, 34);
   }
}

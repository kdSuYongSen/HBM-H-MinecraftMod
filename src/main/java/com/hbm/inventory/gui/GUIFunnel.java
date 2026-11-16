package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerFunnel;
import com.hbm.packet.PacketDispatcher;
import com.hbm.packet.toserver.NBTControlPacket;
import com.hbm.tileentity.machine.TileEntityMachineFunnel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class GUIFunnel extends GuiInfoContainer {
   private static ResourceLocation texture = new ResourceLocation("hbm:textures/gui/processing/gui_funnel.png");
   private TileEntityMachineFunnel funnel;

   public GUIFunnel(InventoryPlayer invPlayer, TileEntityMachineFunnel tedf) {
      super(new ContainerFunnel(invPlayer, tedf));
      this.funnel = tedf;
      this.xSize = 176;
      this.ySize = 168;
   }

   public void drawScreen(int mouseX, int mouseY, float f) {
      super.drawScreen(mouseX, mouseY, f);
      this.drawCustomInfoStat(
         mouseX,
         mouseY,
         this.guiLeft + 159,
         this.guiTop + 73,
         10,
         10,
         mouseX,
         mouseY,
         new String[]{"Mode: " + (this.funnel.mode == 1 ? "3x3 only" : (this.funnel.mode == 2 ? "2x2 only" : "3x3 then 2x2"))}
      );
   }

   protected void mouseClicked(int x, int y, int i) {
      super.mouseClicked(x, y, i);
      if (this.checkClick(x, y, 159, 73, 10, 10)) {
         this.mc.getSoundHandler().playSound(PositionedSoundRecord.func_147674_a(new ResourceLocation("gui.button.press"), 1.0F));
         NBTTagCompound data = new NBTTagCompound();
         data.setBoolean("toggle", true);
         PacketDispatcher.wrapper.sendToServer(new NBTControlPacket(data, this.funnel.xCoord, this.funnel.yCoord, this.funnel.zCoord));
      }
   }

   protected void drawGuiContainerForegroundLayer(int i, int j) {
      String name = this.funnel.hasCustomInventoryName() ? this.funnel.getInventoryName() : I18n.format(this.funnel.getInventoryName(), new Object[0]);
      this.fontRendererObj.drawString(name, this.xSize / 2 - this.fontRendererObj.getStringWidth(name) / 2, 6, 4210752);
      this.fontRendererObj.drawString(I18n.format("container.inventory", new Object[0]), 8, this.ySize - 96 + 2, 4210752);
   }

   protected void drawGuiContainerBackgroundLayer(float p_146976_1_, int p_146976_2_, int p_146976_3_) {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
      this.drawTexturedModalRect(this.guiLeft, this.guiTop, 0, 0, this.xSize, this.ySize);
      this.drawTexturedModalRect(this.guiLeft + 159, this.guiTop + 73, 176, this.funnel.mode * 10, 10, 10);
   }
}

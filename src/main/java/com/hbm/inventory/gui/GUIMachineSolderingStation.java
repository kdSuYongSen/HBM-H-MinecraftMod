package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerMachineSolderingStation;
import com.hbm.packet.PacketDispatcher;
import com.hbm.packet.toserver.NBTControlPacket;
import com.hbm.tileentity.machine.TileEntityMachineSolderingStation;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class GUIMachineSolderingStation extends GuiInfoContainer {
   private static ResourceLocation texture = new ResourceLocation("hbm:textures/gui/processing/gui_soldering_station.png");
   private TileEntityMachineSolderingStation solderer;

   public GUIMachineSolderingStation(InventoryPlayer playerInv, TileEntityMachineSolderingStation tile) {
      super(new ContainerMachineSolderingStation(playerInv, tile));
      this.solderer = tile;
      this.xSize = 176;
      this.ySize = 204;
   }

   public void drawScreen(int x, int y, float interp) {
      super.drawScreen(x, y, interp);
      this.solderer.tank.renderTankInfo(this, x, y, this.guiLeft + 35, this.guiTop + 63, 34, 16);
      this.drawElectricityInfo(this, x, y, this.guiLeft + 152, this.guiTop + 18, 16, 52, this.solderer.getPower(), this.solderer.getMaxPower());
      this.drawCustomInfoStat(x, y, this.guiLeft + 78, this.guiTop + 67, 8, 8, this.guiLeft + 78, this.guiTop + 67, this.getUpgradeInfo(this.solderer));
      this.drawCustomInfoStat(
         x,
         y,
         this.guiLeft + 5,
         this.guiTop + 66,
         10,
         10,
         x,
         y,
         new String[]{
            "Recipe Collision Prevention: " + (this.solderer.collisionPrevention ? EnumChatFormatting.GREEN + "ON" : EnumChatFormatting.RED + "OFF"),
            "Prevents no-fluid recipes from being processed",
            "when fluid is present."
         }
      );
   }

   protected void mouseClicked(int x, int y, int i) {
      super.mouseClicked(x, y, i);
      if (this.guiLeft + 5 <= x && this.guiLeft + 5 + 10 > x && this.guiTop + 66 < y && this.guiTop + 66 + 10 >= y) {
         this.mc.getSoundHandler().playSound(PositionedSoundRecord.func_147674_a(new ResourceLocation("gui.button.press"), 1.0F));
         NBTTagCompound data = new NBTTagCompound();
         data.setBoolean("collision", true);
         PacketDispatcher.wrapper.sendToServer(new NBTControlPacket(data, this.solderer.xCoord, this.solderer.yCoord, this.solderer.zCoord));
      }
   }

   protected void drawGuiContainerForegroundLayer(int i, int j) {
      String name = this.solderer.hasCustomInventoryName() ? this.solderer.getInventoryName() : I18n.format(this.solderer.getInventoryName(), new Object[0]);
      this.fontRendererObj.drawString(name, this.xSize / 2 - this.fontRendererObj.getStringWidth(name) / 2 - 18, 6, 4210752);
      this.fontRendererObj.drawString(I18n.format("container.inventory", new Object[0]), 8, this.ySize - 96 + 2, 4210752);
   }

   protected void drawGuiContainerBackgroundLayer(float interp, int x, int y) {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
      this.drawTexturedModalRect(this.guiLeft, this.guiTop, 0, 0, this.xSize, this.ySize);
      if (this.solderer.collisionPrevention) {
         this.drawTexturedModalRect(this.guiLeft + 5, this.guiTop + 66, 192, 14, 10, 10);
      }

      int p = (int)(this.solderer.power * 52L / Math.max(this.solderer.maxPower, 1L));
      this.drawTexturedModalRect(this.guiLeft + 152, this.guiTop + 70 - p, 176, 52 - p, 16, p);
      int i = this.solderer.progress * 33 / Math.max(this.solderer.processTime, 1);
      this.drawTexturedModalRect(this.guiLeft + 72, this.guiTop + 28, 192, 0, i, 14);
      if (this.solderer.power >= this.solderer.consumption) {
         this.drawTexturedModalRect(this.guiLeft + 156, this.guiTop + 4, 176, 52, 9, 12);
      }

      this.drawInfoPanel(this.guiLeft + 78, this.guiTop + 67, 8, 8, 8);
      this.solderer.tank.renderTank(this.guiLeft + 35, this.guiTop + 79, this.zLevel, 34, 16, 1);
   }
}

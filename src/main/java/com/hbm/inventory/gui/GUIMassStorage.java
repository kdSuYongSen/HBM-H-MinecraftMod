package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerMassStorage;
import com.hbm.packet.PacketDispatcher;
import com.hbm.packet.toserver.NBTControlPacket;
import com.hbm.tileentity.machine.storage.TileEntityMassStorage;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;

public class GUIMassStorage extends GuiInfoContainer {
   private static ResourceLocation texture = new ResourceLocation("hbm:textures/gui/storage/gui_mass_storage.png");
   private TileEntityMassStorage storage;

   public GUIMassStorage(InventoryPlayer invPlayer, TileEntityMassStorage tile) {
      super(new ContainerMassStorage(invPlayer, tile));
      this.storage = tile;
      this.xSize = 176;
      this.ySize = 221;
   }

   public void drawScreen(int mouseX, int mouseY, float f) {
      super.drawScreen(mouseX, mouseY, f);
      String percent = (int)(this.storage.getStockpile() * 1000.0 / this.storage.getCapacity()) / 10.0 + "%";
      this.drawCustomInfoStat(
         mouseX,
         mouseY,
         this.guiLeft + 96,
         this.guiTop + 16,
         18,
         90,
         mouseX,
         mouseY,
         new String[]{
            String.format(Locale.US, "%,d", this.storage.getStockpile()) + " / " + String.format(Locale.US, "%,d", this.storage.getCapacity()), percent
         }
      );
      this.drawCustomInfoStat(
         mouseX, mouseY, this.guiLeft + 62, this.guiTop + 72, 14, 14, mouseX, mouseY, new String[]{"Click: Provide one", "Shift-click: Provide stack"}
      );
      this.drawCustomInfoStat(mouseX, mouseY, this.guiLeft + 80, this.guiTop + 72, 14, 14, mouseX, mouseY, new String[]{"Toggle output"});
   }

   protected void mouseClicked(int x, int y, int i) {
      super.mouseClicked(x, y, i);
      if (this.guiLeft + 62 <= x && this.guiLeft + 62 + 14 > x && this.guiTop + 72 < y && this.guiTop + 72 + 14 >= y) {
         this.mc.getSoundHandler().playSound(PositionedSoundRecord.func_147674_a(new ResourceLocation("gui.button.press"), 1.0F));
         NBTTagCompound data = new NBTTagCompound();
         data.setBoolean("provide", Keyboard.isKeyDown(42));
         PacketDispatcher.wrapper.sendToServer(new NBTControlPacket(data, this.storage.xCoord, this.storage.yCoord, this.storage.zCoord));
      }

      if (this.guiLeft + 80 <= x && this.guiLeft + 80 + 14 > x && this.guiTop + 72 < y && this.guiTop + 72 + 14 >= y) {
         this.mc.getSoundHandler().playSound(PositionedSoundRecord.func_147674_a(new ResourceLocation("gui.button.press"), 1.0F));
         NBTTagCompound data = new NBTTagCompound();
         data.setBoolean("toggle", false);
         PacketDispatcher.wrapper.sendToServer(new NBTControlPacket(data, this.storage.xCoord, this.storage.yCoord, this.storage.zCoord));
      }
   }

   protected void drawGuiContainerForegroundLayer(int i, int j) {
      String name = this.storage.hasCustomInventoryName() ? this.storage.getInventoryName() : I18n.format(this.storage.getInventoryName(), new Object[0]);
      this.fontRendererObj.drawString(name, this.xSize / 2 - this.fontRendererObj.getStringWidth(name) / 2, 6, 4210752);
      this.fontRendererObj.drawString(I18n.format("container.inventory", new Object[0]), 8, this.ySize - 96 + 2, 4210752);
   }

   protected void drawGuiContainerBackgroundLayer(float p_146976_1_, int p_146976_2_, int p_146976_3_) {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
      this.drawTexturedModalRect(this.guiLeft, this.guiTop, 0, 0, this.xSize, this.ySize);
      int gauge = this.storage.getStockpile() * 88 / this.storage.getCapacity();
      this.drawTexturedModalRect(this.guiLeft + 97, this.guiTop + 105 - gauge, 176, 88 - gauge, 16, gauge);
      if (this.storage.output) {
         this.drawTexturedModalRect(this.guiLeft + 80, this.guiTop + 72, 192, 0, 14, 14);
      }
   }
}

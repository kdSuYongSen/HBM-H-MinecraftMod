package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerCraneGrabber;
import com.hbm.module.ModulePatternMatcher;
import com.hbm.packet.PacketDispatcher;
import com.hbm.packet.toserver.NBTControlPacket;
import com.hbm.tileentity.network.TileEntityCraneGrabber;
import java.util.Arrays;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Slot;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class GUICraneGrabber extends GuiInfoContainer {
   private static ResourceLocation texture = new ResourceLocation("hbm:textures/gui/storage/gui_crane_grabber.png");
   private TileEntityCraneGrabber grabber;

   public GUICraneGrabber(InventoryPlayer invPlayer, TileEntityCraneGrabber tedf) {
      super(new ContainerCraneGrabber(invPlayer, tedf));
      this.grabber = tedf;
      this.xSize = 176;
      this.ySize = 185;
   }

   public void drawScreen(int x, int y, float interp) {
      super.drawScreen(x, y, interp);
      if (this.mc.thePlayer.inventory.getItemStack() == null) {
         for (int i = 0; i < 9; i++) {
            Slot slot = (Slot)this.inventorySlots.inventorySlots.get(i);
            if (this.isMouseOverSlot(slot, x, y) && this.grabber.matcher.modes[i] != null) {
               this.func_146283_a(
                  Arrays.asList(EnumChatFormatting.RED + "Right click to change", ModulePatternMatcher.getLabel(this.grabber.matcher.modes[i])), x, y - 30
               );
            }
         }
      }
   }

   protected void mouseClicked(int x, int y, int i) {
      super.mouseClicked(x, y, i);
      if (this.guiLeft + 97 <= x && this.guiLeft + 97 + 14 > x && this.guiTop + 30 < y && this.guiTop + 30 + 26 >= y) {
         this.mc.getSoundHandler().playSound(PositionedSoundRecord.func_147674_a(new ResourceLocation("gui.button.press"), 1.0F));
         NBTTagCompound data = new NBTTagCompound();
         data.setBoolean("whitelist", true);
         PacketDispatcher.wrapper.sendToServer(new NBTControlPacket(data, this.grabber.xCoord, this.grabber.yCoord, this.grabber.zCoord));
      }
   }

   protected void drawGuiContainerForegroundLayer(int i, int j) {
      String name = this.grabber.hasCustomInventoryName() ? this.grabber.getInventoryName() : I18n.format(this.grabber.getInventoryName(), new Object[0]);
      this.fontRendererObj.drawString(name, this.xSize / 2 - this.fontRendererObj.getStringWidth(name) / 2, 6, 4210752);
      this.fontRendererObj.drawString(I18n.format("container.inventory", new Object[0]), 8, this.ySize - 96 + 2, 4210752);
   }

   protected void drawGuiContainerBackgroundLayer(float p_146976_1_, int p_146976_2_, int p_146976_3_) {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
      this.drawTexturedModalRect(this.guiLeft, this.guiTop, 0, 0, this.xSize, this.ySize);
      if (this.grabber.isWhitelist) {
         this.drawTexturedModalRect(this.guiLeft + 108, this.guiTop + 33, 176, 0, 3, 6);
      } else {
         this.drawTexturedModalRect(this.guiLeft + 108, this.guiTop + 47, 176, 0, 3, 6);
      }
   }
}

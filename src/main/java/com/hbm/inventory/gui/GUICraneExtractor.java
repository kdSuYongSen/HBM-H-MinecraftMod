package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerCraneExtractor;
import com.hbm.module.ModulePatternMatcher;
import com.hbm.packet.PacketDispatcher;
import com.hbm.packet.toserver.NBTControlPacket;
import com.hbm.tileentity.network.TileEntityCraneExtractor;
import java.util.Arrays;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Slot;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class GUICraneExtractor extends GuiInfoContainer {
   private static ResourceLocation texture = new ResourceLocation("hbm:textures/gui/storage/gui_crane_ejector.png");
   private TileEntityCraneExtractor ejector;

   public GUICraneExtractor(InventoryPlayer invPlayer, TileEntityCraneExtractor tedf) {
      super(new ContainerCraneExtractor(invPlayer, tedf));
      this.ejector = tedf;
      this.xSize = 212;
      this.ySize = 185;
   }

   public void drawScreen(int x, int y, float interp) {
      super.drawScreen(x, y, interp);
      if (this.mc.thePlayer.inventory.getItemStack() == null) {
         for (int i = 0; i < 9; i++) {
            Slot slot = (Slot)this.inventorySlots.inventorySlots.get(i);
            if (this.isMouseOverSlot(slot, x, y) && this.ejector.matcher.modes[i] != null) {
               this.func_146283_a(
                  Arrays.asList(EnumChatFormatting.RED + "Right click to change", ModulePatternMatcher.getLabel(this.ejector.matcher.modes[i])), x, y - 30
               );
            }
         }
      }

      if (this.guiLeft + 187 <= x && this.guiLeft + 187 + 18 > x && this.guiTop + 34 < y && this.guiTop + 34 + 18 >= y) {
         this.func_146283_a(
            Arrays.asList("Only take maximum possible: " + (this.ejector.maxEject ? EnumChatFormatting.GREEN + "ON" : EnumChatFormatting.RED + "OFF")), x, y
         );
      }
   }

   protected void mouseClicked(int x, int y, int i) {
      super.mouseClicked(x, y, i);
      if (this.guiLeft + 187 <= x && this.guiLeft + 187 + 18 > x && this.guiTop + 34 < y && this.guiTop + 34 + 18 >= y) {
         this.click();
         NBTTagCompound data = new NBTTagCompound();
         data.setBoolean("maxEject", true);
         PacketDispatcher.wrapper.sendToServer(new NBTControlPacket(data, this.ejector.xCoord, this.ejector.yCoord, this.ejector.zCoord));
      }

      if (this.guiLeft + 128 <= x && this.guiLeft + 128 + 14 > x && this.guiTop + 30 < y && this.guiTop + 30 + 26 >= y) {
         this.click();
         NBTTagCompound data = new NBTTagCompound();
         data.setBoolean("whitelist", true);
         PacketDispatcher.wrapper.sendToServer(new NBTControlPacket(data, this.ejector.xCoord, this.ejector.yCoord, this.ejector.zCoord));
      }
   }

   protected void drawGuiContainerForegroundLayer(int i, int j) {
      String name = this.ejector.hasCustomInventoryName() ? this.ejector.getInventoryName() : I18n.format(this.ejector.getInventoryName(), new Object[0]);
      this.fontRendererObj.drawString(name, this.xSize / 2 - this.fontRendererObj.getStringWidth(name) / 2, 6, 4210752);
      this.fontRendererObj.drawString(I18n.format("container.inventory", new Object[0]), 26, this.ySize - 96 + 2, 4210752);
   }

   protected void drawGuiContainerBackgroundLayer(float p_146976_1_, int p_146976_2_, int p_146976_3_) {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
      this.drawTexturedModalRect(this.guiLeft, this.guiTop, 0, 0, this.xSize, this.ySize);
      if (this.ejector.maxEject) {
         this.drawTexturedModalRect(this.guiLeft + 187, this.guiTop + 34, 212, 0, 18, 18);
      }

      if (this.ejector.isWhitelist) {
         this.drawTexturedModalRect(this.guiLeft + 139, this.guiTop + 33, 212, 18, 3, 6);
      } else {
         this.drawTexturedModalRect(this.guiLeft + 139, this.guiTop + 47, 212, 18, 3, 6);
      }
   }
}

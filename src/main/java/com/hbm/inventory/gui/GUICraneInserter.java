package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerCraneInserter;
import com.hbm.packet.PacketDispatcher;
import com.hbm.packet.toserver.NBTControlPacket;
import com.hbm.tileentity.network.TileEntityCraneInserter;
import java.util.Arrays;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class GUICraneInserter extends GuiInfoContainer {
   private static ResourceLocation texture = new ResourceLocation("hbm:textures/gui/storage/gui_crane_inserter.png");
   private TileEntityCraneInserter inserter;

   public GUICraneInserter(InventoryPlayer invPlayer, TileEntityCraneInserter tedf) {
      super(new ContainerCraneInserter(invPlayer, tedf));
      this.inserter = tedf;
      this.xSize = 176;
      this.ySize = 185;
   }

   public void drawScreen(int x, int y, float interp) {
      super.drawScreen(x, y, interp);
      if (this.guiLeft + 151 <= x && this.guiLeft + 151 + 18 > x && this.guiTop + 34 < y && this.guiTop + 34 + 18 >= y) {
         this.func_146283_a(
            Arrays.asList("Destroy overflow: " + (this.inserter.destroyer ? EnumChatFormatting.GREEN + "ON" : EnumChatFormatting.RED + "OFF")), x, y
         );
      }
   }

   protected void mouseClicked(int x, int y, int i) {
      super.mouseClicked(x, y, i);
      if (this.guiLeft + 151 <= x && this.guiLeft + 151 + 18 > x && this.guiTop + 34 < y && this.guiTop + 34 + 18 >= y) {
         this.mc.getSoundHandler().playSound(PositionedSoundRecord.func_147674_a(new ResourceLocation("gui.button.press"), 1.0F));
         NBTTagCompound data = new NBTTagCompound();
         data.setBoolean("destroyer", true);
         PacketDispatcher.wrapper.sendToServer(new NBTControlPacket(data, this.inserter.xCoord, this.inserter.yCoord, this.inserter.zCoord));
      }
   }

   protected void drawGuiContainerForegroundLayer(int i, int j) {
      String name = this.inserter.hasCustomInventoryName() ? this.inserter.getInventoryName() : I18n.format(this.inserter.getInventoryName(), new Object[0]);
      this.fontRendererObj.drawString(name, this.xSize / 2 - this.fontRendererObj.getStringWidth(name) / 2 - 18, 5, 4210752);
      this.fontRendererObj.drawString(I18n.format("container.inventory", new Object[0]), 8, this.ySize - 96 + 2, 4210752);
   }

   protected void drawGuiContainerBackgroundLayer(float p_146976_1_, int p_146976_2_, int p_146976_3_) {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
      this.drawTexturedModalRect(this.guiLeft, this.guiTop, 0, 0, this.xSize, this.ySize);
      if (this.inserter.destroyer) {
         this.drawTexturedModalRect(this.guiLeft + 151, this.guiTop + 34, 176, 0, 18, 18);
      }
   }
}

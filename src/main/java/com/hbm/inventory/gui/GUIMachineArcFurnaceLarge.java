package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerMachineArcFurnaceLarge;
import com.hbm.inventory.material.Mats;
import com.hbm.packet.PacketDispatcher;
import com.hbm.packet.toserver.NBTControlPacket;
import com.hbm.tileentity.machine.TileEntityMachineArcFurnaceLarge;
import com.hbm.util.i18n.I18nUtil;
import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;

public class GUIMachineArcFurnaceLarge extends GuiInfoContainer {
   private static ResourceLocation texture = new ResourceLocation("hbm:textures/gui/processing/gui_arc_furnace.png");
   private TileEntityMachineArcFurnaceLarge arc;

   public GUIMachineArcFurnaceLarge(InventoryPlayer invPlayer, TileEntityMachineArcFurnaceLarge arc) {
      super(new ContainerMachineArcFurnaceLarge(invPlayer, arc));
      this.arc = arc;
      this.xSize = 176;
      this.ySize = 256;
   }

   public void drawScreen(int x, int y, float interp) {
      super.drawScreen(x, y, interp);
      this.drawStackInfo(this.arc.liquids, x, y, 152, 36);
      this.drawElectricityInfo(this, x, y, this.guiLeft + 8, this.guiTop + 36, 7, 70, this.arc.getPower(), this.arc.getMaxPower());
   }

   protected void mouseClicked(int x, int y, int k) {
      super.mouseClicked(x, y, k);
      if (this.checkClick(x, y, 151, 17, 18, 18)) {
         this.mc.getSoundHandler().playSound(PositionedSoundRecord.func_147674_a(new ResourceLocation("gui.button.press"), 1.0F));
         NBTTagCompound data = new NBTTagCompound();
         data.setBoolean("liquid", true);
         PacketDispatcher.wrapper.sendToServer(new NBTControlPacket(data, this.arc.xCoord, this.arc.yCoord, this.arc.zCoord));
      }
   }

   protected void drawGuiContainerForegroundLayer(int i, int j) {
      String name = this.arc.hasCustomInventoryName() ? this.arc.getInventoryName() : I18n.format(this.arc.getInventoryName(), new Object[0]);
      this.fontRendererObj.drawString(name, this.xSize / 2 - this.fontRendererObj.getStringWidth(name) / 2, 6, 16777215);
      this.fontRendererObj.drawString(I18n.format("container.inventory", new Object[0]), 8, this.ySize - 96 + 2, 4210752);
   }

   protected void drawGuiContainerBackgroundLayer(float interp, int x, int y) {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
      this.drawTexturedModalRect(this.guiLeft, this.guiTop, 0, 0, this.xSize, this.ySize);
      if (this.arc.liquidMode) {
         this.drawTexturedModalRect(this.guiLeft + 151, this.guiTop + 17, 190, 18, 18, 18);
      }

      if (this.arc.isProgressing) {
         this.drawTexturedModalRect(this.guiLeft + 7, this.guiTop + 17, 190, 0, 18, 18);
      }

      int p = (int)(this.arc.power * 70L / 2500000L);
      this.drawTexturedModalRect(this.guiLeft + 8, this.guiTop + 106 - p, 176, 70 - p, 7, p);
      int o = (int)(this.arc.progress * 70.0F);
      this.drawTexturedModalRect(this.guiLeft + 17, this.guiTop + 106 - o, 183, 70 - o, 7, o);
      this.drawStack(this.arc.liquids, TileEntityMachineArcFurnaceLarge.maxLiquid, 152, 106);
   }

   protected void drawStackInfo(List<Mats.MaterialStack> stack, int mouseX, int mouseY, int x, int y) {
      List<String> list = new ArrayList<>();
      if (stack.isEmpty()) {
         list.add(EnumChatFormatting.RED + "Empty");
      }

      for (Mats.MaterialStack sta : stack) {
         list.add(
            EnumChatFormatting.YELLOW + I18nUtil.resolveKey(sta.material.getUnlocalizedName()) + ": " + Mats.formatAmount(sta.amount, Keyboard.isKeyDown(42))
         );
      }

      this.drawCustomInfoStat(mouseX, mouseY, this.guiLeft + x, this.guiTop + y, 16, 70, mouseX, mouseY, list);
   }

   protected void drawStack(List<Mats.MaterialStack> stack, int capacity, int x, int y) {
      if (!stack.isEmpty()) {
         int lastHeight = 0;
         int lastQuant = 0;
         GL11.glBlendFunc(770, 1);

         for (Mats.MaterialStack sta : stack) {
            int targetHeight = (lastQuant + sta.amount) * 70 / capacity;
            if (lastHeight != targetHeight) {
               int hex = sta.material.moltenColor;
               Color color = new Color(hex);
               GL11.glColor3f(color.getRed() / 255.0F, color.getGreen() / 255.0F, color.getBlue() / 255.0F);
               this.drawTexturedModalRect(this.guiLeft + x, this.guiTop + y - targetHeight, 208, 70 - targetHeight, 16, targetHeight - lastHeight);
               GL11.glEnable(3042);
               GL11.glColor4f(1.0F, 1.0F, 1.0F, 0.3F);
               this.drawTexturedModalRect(this.guiLeft + x, this.guiTop + y - targetHeight, 208, 70 - targetHeight, 16, targetHeight - lastHeight);
               GL11.glDisable(3042);
               lastQuant += sta.amount;
               lastHeight = targetHeight;
            }
         }

         OpenGlHelper.glBlendFunc(770, 771, 1, 0);
         GL11.glColor3f(255.0F, 255.0F, 255.0F);
      }
   }
}

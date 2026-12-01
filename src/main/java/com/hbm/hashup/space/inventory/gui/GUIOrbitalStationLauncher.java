// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/inventory/gui/GUIOrbitalStationLauncher.java（1:1，仅重写包名）
package com.hbm.hashup.space.inventory.gui;

import com.hbm.hashup.space.inventory.container.ContainerOrbitalStationLauncher;
import com.hbm.hashup.space.items.ItemVOTVdrive;
import com.hbm.packet.PacketDispatcher;
import com.hbm.packet.toserver.NBTControlPacket;
import com.hbm.hashup.space.render.util.SpaceMissilePronter;
import com.hbm.hashup.space.tileentity.machine.TileEntityOrbitalStationLauncher;
import com.hbm.util.i18n.I18nUtil;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class GUIOrbitalStationLauncher extends GuiInfoContainerLayered {
   private static ResourceLocation texture = new ResourceLocation("hbmhashup:textures/gui/machine/gui_orbital_launcher.png");
   private TileEntityOrbitalStationLauncher machine;
   private double currentOffset = 0.0;
   private double currentScale = 1.0;
   private long lastTime = 0L;

   public GUIOrbitalStationLauncher(InventoryPlayer invPlayer, TileEntityOrbitalStationLauncher machine) {
      super(new ContainerOrbitalStationLauncher(invPlayer, machine));
      this.machine = machine;
      this.xSize = 192;
      this.ySize = 224;
   }

   public void initGui() {
      super.initGui();
      this.lastTime = System.nanoTime();
   }

   protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
      this.drawTexturedModalRect(this.guiLeft, this.guiTop, 0, 0, this.xSize, this.ySize);
      int stage = Math.max(this.machine.rocket.stages.size() - 1 - this.getLayer(), -1);
      this.drawTexturedModalRect(this.guiLeft + 47, this.guiTop + 39, this.xSize + 18 + (stage + 1) * 6, 0, 6, 8);
      stage = Math.max(stage, 0);
      double dt = (System.nanoTime() - this.lastTime) / 1.0E9;
      this.lastTime = System.nanoTime();
      if (this.machine.hasDocked) {
         this.fontRendererObj.drawString("Ready for launch!", this.guiLeft + 74, this.guiTop + 11, 65280);
      } else {
         GL11.glPushMatrix();
         this.pushScissor(65, 5, 90, 106);
         GL11.glTranslatef(this.guiLeft + 116, this.guiTop + 103, 100.0F);
         GL11.glRotatef((float)(System.currentTimeMillis() / 10L % 360L), 0.0F, -1.0F, 0.0F);
         double size = 86.0;
         double height = this.machine.rocket.getHeight(stage);
         double targetScale = size / Math.max(height, 6.0);
         this.currentScale = this.currentScale + (targetScale - this.currentScale) * dt * 4.0;
         double targetOffset = this.machine.rocket.getOffset(stage);
         this.currentOffset = this.currentOffset + (targetOffset - this.currentOffset) * dt * 4.0;
         GL11.glScaled(-this.currentScale, -this.currentScale, -this.currentScale);
         GL11.glTranslated(0.0, -this.currentOffset, 0.0);
         SpaceMissilePronter.prontRocket(this.machine.rocket, Minecraft.getMinecraft().getTextureManager());
         this.popScissor();
         GL11.glPopMatrix();
         GL11.glPushMatrix();
         GL11.glTranslatef(0.0F, 0.0F, 150.0F);
         GL11.glScalef(0.5F, 0.5F, 0.5F);
         ItemStack fromStack = this.machine.slots[this.machine.slots.length - (5 - this.currentLayer) * 2];
         ItemStack toStack = this.machine.slots[this.machine.slots.length - (5 - this.currentLayer) * 2 + 1];
         ItemVOTVdrive.Target from = ItemVOTVdrive.getTarget(fromStack, this.machine.getWorldObj());
         ItemVOTVdrive.Target to = ItemVOTVdrive.getTarget(toStack, this.machine.getWorldObj());
         List<String> issues = this.machine.rocket.findIssues(stage, from.body, to.body, from.inOrbit, to.inOrbit);

         for (int i = 0; i < issues.size(); i++) {
            String issue = issues.get(i);
            this.fontRendererObj.drawStringWithShadow(issue, (this.guiLeft + 65) * 2, (this.guiTop + 5) * 2 + i * 8, 16777215);
         }

         if (from.body != null) {
            this.fontRendererObj.drawString(I18nUtil.resolveKey("body." + from.body.name), (this.guiLeft + 162) * 2, (this.guiTop + 75) * 2, 65280);
         }

         if (to.body != null) {
            this.fontRendererObj.drawString(I18nUtil.resolveKey("body." + to.body.name), (this.guiLeft + 162) * 2, (this.guiTop + 108) * 2, 65280);
         }

         GL11.glPopMatrix();
         GL11.glPushMatrix();
         GL11.glTranslatef(0.0F, 0.0F, 150.0F);
         GL11.glScalef(0.5F, 0.5F, 0.5F);
         List<String> issuesx = this.machine.findIssues();

         for (int i = 0; i < issuesx.size(); i++) {
            String issue = issuesx.get(i);
            this.fontRendererObj.drawString(issue, (this.guiLeft + 65) * 2, (this.guiTop + 111) * 2 + i * 8 - issuesx.size() * 8, 16777215);
         }

         GL11.glPopMatrix();
      }
   }

   protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
      if (this.checkClick(mouseX, mouseY, 17, 34, 18, 8)) {
         this.drawTexturedModalRect(17, 34, this.xSize, 36, 18, 8);
      }

      if (this.checkClick(mouseX, mouseY, 17, 98, 18, 8)) {
         this.drawTexturedModalRect(17, 98, this.xSize, 44, 18, 8);
      }
   }

   protected void mouseClicked(int x, int y, int i) {
      super.mouseClicked(x, y, i);
      if (this.checkClick(x, y, 17, 34, 18, 8)) {
         this.mc.getSoundHandler().playSound(PositionedSoundRecord.func_147674_a(new ResourceLocation("gui.button.press"), 1.0F));
         if (this.getLayer() > 0) {
            this.setLayer(this.getLayer() - 1);
         }
      }

      if (this.checkClick(x, y, 17, 98, 18, 8)) {
         this.mc.getSoundHandler().playSound(PositionedSoundRecord.func_147674_a(new ResourceLocation("gui.button.press"), 1.0F));
         if (this.getLayer() < Math.min(this.machine.rocket.stages.size(), 4)) {
            this.setLayer(this.getLayer() + 1);
         }
      }

      if (this.machine.rocket.validate() && this.checkClick(x, y, 41, 12, 18, 17)) {
         this.mc.getSoundHandler().playSound(PositionedSoundRecord.func_147674_a(new ResourceLocation("gui.button.press"), 1.0F));
         NBTTagCompound data = new NBTTagCompound();
         data.setBoolean("launch", true);
         PacketDispatcher.wrapper.sendToServer(new NBTControlPacket(data, this.machine.xCoord, this.machine.yCoord, this.machine.zCoord));
      }
   }
}

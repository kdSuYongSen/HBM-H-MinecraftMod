// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/inventory/gui/GUILaunchPadRocket.java（1:1，仅重写包名）
package com.hbm.hashup.space.inventory.gui;

import com.hbm.hashup.space.inventory.container.ContainerLaunchPadRocket;
import com.hbm.packet.PacketDispatcher;
import com.hbm.packet.toserver.NBTControlPacket;
import com.hbm.hashup.space.render.util.SpaceMissilePronter;
import com.hbm.hashup.space.tileentity.bomb.TileEntityLaunchPadRocket;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;
import com.hbm.inventory.gui.GuiInfoContainer;

public class GUILaunchPadRocket extends GuiInfoContainer {
   private static ResourceLocation texture = new ResourceLocation("hbmhashup:textures/gui/machine/gui_launchpad_rocket.png");
   private TileEntityLaunchPadRocket machine;

   public GUILaunchPadRocket(InventoryPlayer invPlayer, TileEntityLaunchPadRocket machine) {
      super(new ContainerLaunchPadRocket(invPlayer, machine));
      this.machine = machine;
      this.xSize = 188;
      this.ySize = 236;
   }

   public void drawScreen(int mouseX, int mouseY, float f) {
      super.drawScreen(mouseX, mouseY, f);
      this.drawElectricityInfo(this, mouseX, mouseY, this.guiLeft + 167, this.guiTop + 36, 16, 52, this.machine.power, 100000L);
      this.drawCustomInfoStat(mouseX, mouseY, this.guiLeft + 56, this.guiTop + 20, 18, 17, mouseX, mouseY, new String[]{"COMMIT TO LAUNCH"});
   }

   protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
      this.drawTexturedModalRect(this.guiLeft, this.guiTop, 0, 0, this.xSize, this.ySize);
      int p = (int)(this.machine.power * 52L / 100000L);
      this.drawTexturedModalRect(this.guiLeft + 167, this.guiTop + 36 + 52 - p, this.xSize, 60 - p, 16, p);
      if (this.machine.rocket != null) {
         int ox = this.machine.canLaunch() ? 12 : 0;
         this.drawTexturedModalRect(this.guiLeft + 59, this.guiTop + 43, this.xSize + ox, 0, 12, 8);
         ox = this.machine.power > 100000.0 * 0.75 ? 0 : 6;
         this.drawTexturedModalRect(this.guiLeft + 172, this.guiTop + 23, this.xSize + 16 + ox, 8, 6, 8);
         GL11.glPushMatrix();
         this.pushScissor(97, 18, 50, 106);
         GL11.glTranslatef(this.guiLeft + 122, this.guiTop + 119, 100.0F);
         GL11.glRotatef((float)(System.currentTimeMillis() / 10L % 360L), 0.0F, -1.0F, 0.0F);
         double size = 86.0;
         double height = this.machine.rocket.getHeight();
         double targetScale = size / Math.max(height, 6.0);
         GL11.glScaled(-targetScale, -targetScale, -targetScale);
         SpaceMissilePronter.prontRocket(this.machine.rocket, Minecraft.getMinecraft().getTextureManager());
         this.popScissor();
         GL11.glPopMatrix();
         GL11.glPushMatrix();
         GL11.glScalef(0.5F, 0.5F, 0.5F);
         List<String> issues = this.machine.findIssues();

         for (int i = 0; i < issues.size(); i++) {
            String issue = issues.get(i);
            this.fontRendererObj.drawString(issue, (this.guiLeft + 6) * 2, (this.guiTop + 66) * 2 + i * 8, 16777215);
         }

         GL11.glPopMatrix();
      }
   }

   protected void mouseClicked(int x, int y, int i) {
      super.mouseClicked(x, y, i);
      if (this.machine.rocket != null && this.machine.rocket.validate() && this.checkClick(x, y, 56, 20, 18, 17)) {
         this.mc.getSoundHandler().playSound(PositionedSoundRecord.func_147674_a(new ResourceLocation("gui.button.press"), 1.0F));
         NBTTagCompound data = new NBTTagCompound();
         data.setBoolean("launch", true);
         PacketDispatcher.wrapper.sendToServer(new NBTControlPacket(data, this.machine.xCoord, this.machine.yCoord, this.machine.zCoord));
      }
   }

    public void pushScissor(int x, int y, int width, int height) {
        net.minecraft.client.gui.ScaledResolution res =
            new net.minecraft.client.gui.ScaledResolution(this.mc, this.mc.displayWidth, this.mc.displayHeight);
        int scale = res.getScaleFactor();
        org.lwjgl.opengl.GL11.glEnable(3089);
        org.lwjgl.opengl.GL11.glScissor((this.guiLeft + x) * scale, (this.guiTop + this.ySize - y - height) * scale, width * scale, height * scale);
    }

    public void popScissor() {
        org.lwjgl.opengl.GL11.glDisable(3089);
    }

}

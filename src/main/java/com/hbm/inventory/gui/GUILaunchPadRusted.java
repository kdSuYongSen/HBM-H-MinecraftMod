package com.hbm.inventory.gui;

import com.hbm.inventory.RecipesCommon;
import com.hbm.inventory.container.ContainerLaunchPadRusted;
import com.hbm.items.ModItems;
import com.hbm.packet.PacketDispatcher;
import com.hbm.packet.toserver.NBTControlPacket;
import com.hbm.render.item.ItemRenderMissileGeneric;
import com.hbm.tileentity.bomb.TileEntityLaunchPadRusted;
import java.util.Random;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class GUILaunchPadRusted extends GuiInfoContainer {
   private static ResourceLocation texture = new ResourceLocation("hbm:textures/gui/weapon/gui_launch_pad_rusted.png");
   private TileEntityLaunchPadRusted launchpad;

   public GUILaunchPadRusted(InventoryPlayer invPlayer, TileEntityLaunchPadRusted tedf) {
      super(new ContainerLaunchPadRusted(invPlayer, tedf));
      this.launchpad = tedf;
      this.xSize = 176;
      this.ySize = 236;
   }

   public void drawScreen(int mouseX, int mouseY, float f) {
      super.drawScreen(mouseX, mouseY, f);
      this.drawCustomInfoStat(
         mouseX,
         mouseY,
         this.guiLeft + 26,
         this.guiTop + 36,
         16,
         16,
         mouseX,
         mouseY,
         new String[]{
            EnumChatFormatting.YELLOW + "Release Missile",
            "Missile is locked in lauch position,",
            "releasing may cause damage to the missile.",
            "Damaged missile can not be put back",
            "into launching position."
         }
      );
   }

   protected void mouseClicked(int x, int y, int i) {
      super.mouseClicked(x, y, i);
      if (this.guiLeft + 26 <= x && this.guiLeft + 26 + 16 > x && this.guiTop + 36 < y && this.guiTop + 36 + 16 >= y) {
         this.mc.getSoundHandler().playSound(PositionedSoundRecord.func_147674_a(new ResourceLocation("gui.button.press"), 1.0F));
         NBTTagCompound data = new NBTTagCompound();
         data.setBoolean("release", true);
         PacketDispatcher.wrapper.sendToServer(new NBTControlPacket(data, this.launchpad.xCoord, this.launchpad.yCoord, this.launchpad.zCoord));
      }
   }

   protected void drawGuiContainerForegroundLayer(int i, int j) {
      String name = this.launchpad.hasCustomInventoryName() ? this.launchpad.getInventoryName() : I18n.format(this.launchpad.getInventoryName(), new Object[0]);
      this.fontRendererObj.drawString(name, this.xSize / 2 - this.fontRendererObj.getStringWidth(name) / 2, 4, 4210752);
      this.fontRendererObj.drawString(I18n.format("container.inventory", new Object[0]), 8, this.ySize - 96 + 2, 4210752);
   }

   protected void drawGuiContainerBackgroundLayer(float p_146976_1_, int p_146976_2_, int p_146976_3_) {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
      this.drawTexturedModalRect(this.guiLeft, this.guiTop, 0, 0, this.xSize, this.ySize);
      boolean hasCodes = this.launchpad.slots[1] != null && this.launchpad.slots[1].getItem() == ModItems.launch_code;
      boolean hasKey = this.launchpad.slots[2] != null && this.launchpad.slots[2].getItem() == ModItems.launch_key;
      if (hasCodes) {
         this.drawTexturedModalRect(this.guiLeft + 121, this.guiTop + 32, 192, 0, 6, 8);
      }

      if (hasKey) {
         this.drawTexturedModalRect(this.guiLeft + 139, this.guiTop + 32, 192, 0, 6, 8);
      }

      if (hasCodes && hasKey && this.launchpad.missileLoaded) {
         Random rand = new Random(this.launchpad.xCoord * 131071 + this.launchpad.zCoord);
         int launchCodes = rand.nextInt(100000000);

         for (int i = 0; i < 8; i++) {
            int magnitude = (int)Math.pow(10.0, i);
            int digit = launchCodes % (magnitude * 10) / magnitude;
            this.drawTexturedModalRect(this.guiLeft + 109 + 6 * i, this.guiTop + 85, 192 + 6 * digit, 8, 6, 8);
         }
      }

      if (this.launchpad.missileLoaded) {
         Consumer<TextureManager> renderer = ItemRenderMissileGeneric.renderers
            .get(new RecipesCommon.ComparableStack(ModItems.missile_doomsday_rusted).makeSingular());
         if (renderer != null) {
            GL11.glPushMatrix();
            GL11.glTranslatef(this.guiLeft + 70, this.guiTop + 120, 100.0F);
            double scale = 0.875;
            GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
            GL11.glScaled(scale, scale, scale);
            GL11.glScalef(-8.0F, -8.0F, -8.0F);
            GL11.glPushMatrix();
            GL11.glRotatef(75.0F, 0.0F, 1.0F, 0.0F);
            RenderHelper.enableStandardItemLighting();
            GL11.glPopMatrix();
            GL11.glEnable(32826);
            renderer.accept(Minecraft.getMinecraft().getTextureManager());
            GL11.glEnable(32826);
            GL11.glPopMatrix();
         }
      }
   }
}

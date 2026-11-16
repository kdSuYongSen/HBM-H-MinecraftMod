package com.hbm.wiaj;

import com.hbm.util.i18n.I18nUtil;
import com.hbm.wiaj.actors.ActorFancyPanel;
import com.hbm.wiaj.actors.ISpecialActor;
import com.hbm.wiaj.cannery.CanneryBase;
import cpw.mods.fml.common.FMLCommonHandler;
import java.util.ArrayList;
import java.util.List;
import java.util.Map.Entry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;

public class GuiWorldInAJar extends GuiScreen {
   private static final ResourceLocation guiUtil = new ResourceLocation("hbm:textures/gui/gui_utility.png");
   RenderBlocks renderer;
   JarScript jarScript;
   ItemStack icon;
   ActorFancyPanel titlePanel;
   CanneryBase[] seeAlso;
   ActorFancyPanel[] seeAlsoTitles;

   public GuiWorldInAJar(JarScript script, String title, ItemStack icon, CanneryBase... seeAlso) {
      this.fontRendererObj = Minecraft.getMinecraft().fontRenderer;
      this.jarScript = script;
      this.icon = icon;
      this.seeAlso = seeAlso;
      this.renderer = new RenderBlocks(this.jarScript.world);
      this.renderer.enableAO = true;
      this.titlePanel = new ActorFancyPanel(this.fontRendererObj, 40, 27, new Object[][]{{I18nUtil.resolveKey(title)}}, 0)
         .setColors(CanneryBase.colorGold)
         .setOrientation(ActorFancyPanel.Orientation.LEFT);
      this.seeAlsoTitles = new ActorFancyPanel[seeAlso.length];

      for (int i = 0; i < seeAlso.length; i++) {
         this.seeAlsoTitles[i] = new ActorFancyPanel(
               this.fontRendererObj, 40, 27 + 36 * (i + 1), new Object[][]{{I18nUtil.resolveKey(seeAlso[i].getName())}}, 0
            )
            .setColors(CanneryBase.colorGrey)
            .setOrientation(ActorFancyPanel.Orientation.LEFT);
      }
   }

   public void drawScreen(int mouseX, int mouseY, float f) {
      this.drawDefaultBackground();

      try {
         if (this.jarScript != null) {
            this.jarScript.run();
         }

         this.drawGuiContainerBackgroundLayer(f, mouseX, mouseY);
         GL11.glDisable(2896);
         this.drawGuiContainerForegroundLayer(mouseX, mouseY);
         GL11.glEnable(2896);
      } catch (Exception var9) {
         for (StackTraceElement line : var9.getStackTrace()) {
            this.mc.thePlayer.addChatComponentMessage(new ChatComponentText(EnumChatFormatting.RED + line.toString()));
         }

         this.mc.displayGuiScreen((GuiScreen)null);
         this.mc.setIngameFocus();
      }
   }

   protected void mouseClicked(int mouseX, int mouseY, int button) {
      if (this.width / 2 - 12 <= mouseX && this.width / 2 - 12 + 24 > mouseX && this.height - 36 < mouseY && this.height - 36 + 24 >= mouseY) {
         this.mc.getSoundHandler().playSound(PositionedSoundRecord.func_147674_a(new ResourceLocation("gui.button.press"), 1.0F));
         if (this.jarScript.isPaused()) {
            this.jarScript.unpause();
         } else {
            this.jarScript.pause();
         }
      }

      if (this.width / 2 - 12 - 36 <= mouseX
         && this.width / 2 - 12 - 36 + 24 > mouseX
         && this.height - 36 < mouseY
         && this.height - 36 + 24 >= mouseY
         && this.jarScript.sceneNumber > 0) {
         this.jarScript.rewindOne();
         this.mc.getSoundHandler().playSound(PositionedSoundRecord.func_147674_a(new ResourceLocation("gui.button.press"), 1.0F));
      }

      if (this.width / 2 - 12 + 36 <= mouseX
         && this.width / 2 - 12 + 36 + 24 > mouseX
         && this.height - 36 < mouseY
         && this.height - 36 + 24 >= mouseY
         && this.jarScript.sceneNumber < this.jarScript.scenes.size()) {
         this.jarScript.forwardOne();
         this.mc.getSoundHandler().playSound(PositionedSoundRecord.func_147674_a(new ResourceLocation("gui.button.press"), 1.0F));
      }

      for (int i = 0; i < this.seeAlso.length; i++) {
         if (15 <= mouseX && 39 > mouseX && 15 + 36 * (i + 1) < mouseY && 39 + 36 * (i + 1) >= mouseY) {
            CanneryBase cannery = this.seeAlso[i];
            this.mc.getSoundHandler().playSound(PositionedSoundRecord.func_147674_a(new ResourceLocation("gui.button.press"), 1.0F));
            Minecraft.getMinecraft().thePlayer.closeScreen();
            FMLCommonHandler.instance().showGuiScreen(new GuiWorldInAJar(cannery.createScript(), cannery.getName(), cannery.getIcon(), cannery.seeAlso()));
            return;
         }
      }
   }

   private void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
      for (Entry<Integer, ISpecialActor> actor : this.jarScript.actors.entrySet()) {
         GL11.glPushMatrix();
         actor.getValue().drawForegroundComponent(this.width, this.height, this.jarScript.ticksElapsed, this.jarScript.interp);
         GL11.glPopMatrix();
      }

      if (Keyboard.isKeyDown(56)) {
         List<Object[]> list = new ArrayList<>();
         list.add(new Object[]{mouseX - this.width / 2 + " / " + (mouseY - this.height / 2)});
         this.drawStackText(list, mouseX - this.width / 2, mouseY - this.height / 2, this.fontRendererObj);
      }

      Minecraft.getMinecraft().getTextureManager().bindTexture(guiUtil);
      RenderHelper.disableStandardItemLighting();
      GL11.glDisable(2929);
      int playButton = this.jarScript.isPaused() ? 64 : 40;
      if (this.width / 2 - 12 <= mouseX && this.width / 2 - 12 + 24 > mouseX && this.height - 36 < mouseY && this.height - 36 + 24 >= mouseY) {
         this.drawTexturedModalRect(this.width / 2 - 12, this.height - 36, playButton, 24, 24, 24);
      } else {
         this.drawTexturedModalRect(this.width / 2 - 12, this.height - 36, playButton, 48, 24, 24);
      }

      if (this.jarScript.sceneNumber == 0) {
         this.drawTexturedModalRect(this.width / 2 - 12 - 36, this.height - 36, 88, 72, 24, 24);
      } else if (this.width / 2 - 12 - 36 <= mouseX && this.width / 2 - 12 - 36 + 24 > mouseX && this.height - 36 < mouseY && this.height - 36 + 24 >= mouseY) {
         this.drawTexturedModalRect(this.width / 2 - 12 - 36, this.height - 36, 88, 24, 24, 24);
      } else {
         this.drawTexturedModalRect(this.width / 2 - 12 - 36, this.height - 36, 88, 48, 24, 24);
      }

      if (this.jarScript.sceneNumber >= this.jarScript.scenes.size()) {
         this.drawTexturedModalRect(this.width / 2 - 12 + 36, this.height - 36, 112, 72, 24, 24);
      } else if (this.width / 2 - 12 + 36 <= mouseX && this.width / 2 - 12 + 36 + 24 > mouseX && this.height - 36 < mouseY && this.height - 36 + 24 >= mouseY) {
         this.drawTexturedModalRect(this.width / 2 - 12 + 36, this.height - 36, 112, 24, 24, 24);
      } else {
         this.drawTexturedModalRect(this.width / 2 - 12 + 36, this.height - 36, 112, 48, 24, 24);
      }

      GL11.glEnable(2929);
      this.drawTexturedModalRect(15, 15, 136, 48, 24, 24);
      RenderHelper.enableGUIStandardItemLighting();
      itemRender.renderItemAndEffectIntoGUI(this.fontRendererObj, this.mc.renderEngine, this.icon, 19, 19);
      itemRender.renderItemOverlayIntoGUI(this.fontRendererObj, this.mc.renderEngine, this.icon, 19, 19, null);
      RenderHelper.disableStandardItemLighting();
      if (15 <= mouseX && 39 > mouseX && 15 < mouseY && 39 >= mouseY) {
         this.titlePanel.drawForegroundComponent(0, 0, this.jarScript.ticksElapsed, this.jarScript.interp);
      }

      for (int i = 0; i < this.seeAlso.length; i++) {
         CanneryBase also = this.seeAlso[i];
         Minecraft.getMinecraft().getTextureManager().bindTexture(guiUtil);
         GL11.glDisable(2896);
         this.drawTexturedModalRect(15, 15 + 36 * (i + 1), 136, 72, 24, 24);
         RenderHelper.enableGUIStandardItemLighting();
         itemRender.renderItemAndEffectIntoGUI(this.fontRendererObj, this.mc.renderEngine, also.getIcon(), 19, 19 + 36 * (i + 1));
         itemRender.renderItemOverlayIntoGUI(this.fontRendererObj, this.mc.renderEngine, also.getIcon(), 19, 19 + 36 * (i + 1), null);
         RenderHelper.disableStandardItemLighting();
         if (15 <= mouseX && 39 > mouseX && 15 + 36 * (i + 1) < mouseY && 39 + 36 * (i + 1) >= mouseY) {
            this.seeAlsoTitles[i].drawForegroundComponent(0, 0, this.jarScript.ticksElapsed, this.jarScript.interp);
         }
      }
   }

   private void drawGuiContainerBackgroundLayer(float f, int mouseX, int mouseY) {
      GL11.glPushMatrix();
      this.setupRotation();
      Minecraft.getMinecraft().getTextureManager().bindTexture(TextureMap.locationBlocksTexture);
      GL11.glShadeModel(7425);
      Tessellator.instance.startDrawingQuads();

      for (int x = 0; x < this.jarScript.world.sizeX; x++) {
         for (int y = 0; y < this.jarScript.world.sizeY; y++) {
            for (int z = 0; z < this.jarScript.world.sizeZ; z++) {
               this.renderer.renderBlockByRenderType(this.jarScript.world.getBlock(x, y, z), x, y, z);
            }
         }
      }

      Tessellator.instance.draw();
      GL11.glShadeModel(7424);
      GL11.glPopMatrix();
      GL11.glEnable(32826);
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      GL11.glPushMatrix();
      this.setupRotation();
      RenderHelper.enableStandardItemLighting();
      OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240.0F, 240.0F);

      for (Entry<Integer, ISpecialActor> actor : this.jarScript.actors.entrySet()) {
         GL11.glPushMatrix();
         actor.getValue().drawBackgroundComponent(this.jarScript.world, this.jarScript.ticksElapsed, this.jarScript.interp);
         GL11.glPopMatrix();
      }

      GL11.glPopMatrix();
   }

   private void setupRotation() {
      double scale = -10.0;
      GL11.glTranslated(this.width / 2, this.height / 2, 400.0);
      GL11.glScaled(scale, scale, scale);
      GL11.glScaled(1.0, 1.0, 0.5);
      double zoom = this.jarScript.zoom();
      GL11.glScaled(zoom, zoom, zoom);
      GL11.glRotated(this.jarScript.pitch(), 1.0, 0.0, 0.0);
      GL11.glRotated(this.jarScript.yaw(), 0.0, 1.0, 0.0);
      GL11.glTranslated(this.jarScript.world.sizeX / -2.0, -this.jarScript.world.sizeY / 2.0, this.jarScript.world.sizeZ / -2.0);
      GL11.glTranslated(this.jarScript.offsetX(), this.jarScript.offsetY(), this.jarScript.offsetZ());
   }

   public boolean doesGuiPauseGame() {
      return false;
   }

   public void drawStackText(List<Object[]> lines, int x, int y, FontRenderer font) {
      x += this.width / 2;
      y += this.height / 2;
      if (!lines.isEmpty()) {
         GL11.glDisable(32826);
         RenderHelper.disableStandardItemLighting();
         GL11.glDisable(2896);
         GL11.glDisable(2929);
         int height = 0;
         int longestline = 0;

         for (Object[] line : lines) {
            int lineWidth = 0;
            boolean hasStack = false;

            for (Object o : line) {
               if (o instanceof String) {
                  lineWidth += font.getStringWidth((String)o);
               } else {
                  lineWidth += 18;
                  hasStack = true;
               }
            }

            if (hasStack) {
               height += 18;
            } else {
               height += 10;
            }

            if (lineWidth > longestline) {
               longestline = lineWidth;
            }
         }

         int minX = x + 12;
         int minY = y - 12;
         if (minX + longestline > this.width) {
            minX -= 28 + longestline;
         }

         if (minY + height + 6 > this.height) {
            minY = this.height - height - 6;
         }

         this.zLevel = 300.0F;
         itemRender.zLevel = 300.0F;
         int colorBg = -267386864;
         this.drawGradientRect(minX - 3, minY - 4, minX + longestline + 3, minY - 3, colorBg, colorBg);
         this.drawGradientRect(minX - 3, minY + height + 3, minX + longestline + 3, minY + height + 4, colorBg, colorBg);
         this.drawGradientRect(minX - 3, minY - 3, minX + longestline + 3, minY + height + 3, colorBg, colorBg);
         this.drawGradientRect(minX - 4, minY - 3, minX - 3, minY + height + 3, colorBg, colorBg);
         this.drawGradientRect(minX + longestline + 3, minY - 3, minX + longestline + 4, minY + height + 3, colorBg, colorBg);
         int color0 = 1347420415;
         int color1 = (color0 & 16711422) >> 1 | color0 & 0xFF000000;
         this.drawGradientRect(minX - 3, minY - 3 + 1, minX - 3 + 1, minY + height + 3 - 1, color0, color1);
         this.drawGradientRect(minX + longestline + 2, minY - 3 + 1, minX + longestline + 3, minY + height + 3 - 1, color0, color1);
         this.drawGradientRect(minX - 3, minY - 3, minX + longestline + 3, minY - 3 + 1, color0, color0);
         this.drawGradientRect(minX - 3, minY + height + 2, minX + longestline + 3, minY + height + 3, color1, color1);

         for (int index = 0; index < lines.size(); index++) {
            Object[] line = lines.get(index);
            int indent = 0;
            boolean hasStack = false;

            for (Object ox : line) {
               if (!(ox instanceof String)) {
                  hasStack = true;
               }
            }

            for (Object oxx : line) {
               if (oxx instanceof String) {
                  font.drawStringWithShadow((String)oxx, minX + indent, minY + (hasStack ? 4 : 0), -1);
                  indent += font.getStringWidth((String)oxx) + 2;
               } else {
                  ItemStack stack = (ItemStack)oxx;
                  GL11.glColor3f(1.0F, 1.0F, 1.0F);
                  if (stack.stackSize == 0) {
                     this.drawGradientRect(minX + indent - 1, minY - 1, minX + indent + 17, minY + 17, -65536, -65536);
                     this.drawGradientRect(minX + indent, minY, minX + indent + 16, minY + 16, -5197648, -5197648);
                  }

                  itemRender.renderItemAndEffectIntoGUI(this.fontRendererObj, this.mc.getTextureManager(), stack, minX + indent, minY);
                  itemRender.renderItemOverlayIntoGUI(this.fontRendererObj, this.mc.getTextureManager(), stack, minX + indent, minY, null);
                  RenderHelper.disableStandardItemLighting();
                  GL11.glDisable(2929);
                  indent += 18;
               }
            }

            if (index == 0) {
               minY += 2;
            }

            minY += hasStack ? 18 : 10;
         }

         this.zLevel = 0.0F;
         itemRender.zLevel = 0.0F;
         GL11.glEnable(2896);
         GL11.glEnable(2929);
         RenderHelper.enableStandardItemLighting();
         GL11.glEnable(32826);
      }
   }
}

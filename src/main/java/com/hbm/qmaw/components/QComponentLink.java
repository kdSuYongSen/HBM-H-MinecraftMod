package com.hbm.qmaw.components;

import com.hbm.qmaw.GuiQMAW;
import com.hbm.qmaw.ManualElement;
import com.hbm.qmaw.QMAWLoader;
import com.hbm.qmaw.QuickManualAndWiki;
import cpw.mods.fml.common.FMLCommonHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class QComponentLink extends ManualElement {
   protected String link;
   protected ItemStack icon;
   protected String text;
   protected FontRenderer font;
   protected int color = 38143;
   protected int hoverColor = 16766976;
   protected int occupiedColor = 10526880;
   protected static RenderItem itemRender = new RenderItem();

   public QComponentLink(String link, String text) {
      this.text = text;
      this.link = link;
      QuickManualAndWiki qmaw = QMAWLoader.qmaw.get(link);
      if (qmaw == null) {
         this.color = this.hoverColor = 16744319;
      } else {
         this.icon = qmaw.icon;
      }

      this.font = Minecraft.getMinecraft().fontRenderer;
   }

   public QComponentLink setColor(int color, int hoverColor) {
      this.color = color;
      this.hoverColor = hoverColor;
      return this;
   }

   @Override
   public int getWidth() {
      return this.font.getStringWidth(this.text) + (this.icon != null ? 18 : 0);
   }

   @Override
   public int getHeight() {
      return Math.max(this.font.FONT_HEIGHT, this.icon != null ? 16 : 0);
   }

   @Override
   public void render(boolean isMouseOver, int x, int y, int mouseX, int mouseY, GuiQMAW parent) {
      if (this.icon != null) {
         GL11.glPushMatrix();
         GL11.glEnable(2929);
         GL11.glEnable(32826);
         Minecraft mc = Minecraft.getMinecraft();
         GL11.glRotated(180.0, 1.0, 0.0, 0.0);
         RenderHelper.enableStandardItemLighting();
         GL11.glRotated(-180.0, 1.0, 0.0, 0.0);
         itemRender.renderItemAndEffectIntoGUI(this.font, mc.renderEngine, this.icon, x, y - 1);
         itemRender.renderItemOverlayIntoGUI(this.font, mc.renderEngine, this.icon, x, y - 1, null);
         RenderHelper.disableStandardItemLighting();
         GL11.glDisable(32826);
         GL11.glDisable(2929);
         GL11.glPopMatrix();
         x += 18;
         y += (16 - this.font.FONT_HEIGHT) / 2;
      }

      int color = this.color;
      if (isMouseOver) {
         color = this.hoverColor;
      }

      if (parent.qmawID.equals(this.link)) {
         color = this.occupiedColor;
      }

      this.font.drawString(this.text, x, y, color);
   }

   @Override
   public void onClick(GuiQMAW gui) {
      if (!gui.qmawID.equals(this.link)) {
         QuickManualAndWiki qmaw = QMAWLoader.qmaw.get(this.link);
         if (qmaw != null) {
            Minecraft.getMinecraft().getSoundHandler().playSound(PositionedSoundRecord.func_147674_a(new ResourceLocation("gui.button.press"), 1.0F));
            GuiQMAW screen = new GuiQMAW(qmaw);
            screen.back.addAll(gui.back);
            screen.back.add(gui.qmawID);
            FMLCommonHandler.instance().showGuiScreen(screen);
         }
      }
   }
}

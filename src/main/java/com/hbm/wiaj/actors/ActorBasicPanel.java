package com.hbm.wiaj.actors;

import com.hbm.wiaj.JarScene;
import com.hbm.wiaj.WorldInAJar;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import org.lwjgl.opengl.GL11;

public class ActorBasicPanel implements ISpecialActor {
   int x;
   int y;
   List<Object[]> lines;

   public ActorBasicPanel(int x, int y, Object[]... objects) {
      this.x = x;
      this.y = y;
      this.lines = new ArrayList<>();

      for (Object[] o : objects) {
         this.lines.add(o);
      }
   }

   @Override
   public void drawForegroundComponent(int w, int h, int ticks, float interp) {
      this.drawStackText(this.lines, this.x, this.y, Minecraft.getMinecraft().fontRenderer, RenderItem.getInstance(), w, h);
   }

   @Override
   public void drawBackgroundComponent(WorldInAJar world, int ticks, float interp) {
   }

   @Override
   public void updateActor(JarScene scene) {
   }

   @Override
   public void setActorData(NBTTagCompound data) {
   }

   @Override
   public void setDataPoint(String tag, Object o) {
   }

   protected void drawStackText(List lines, int x, int y, FontRenderer font, RenderItem itemRender, int w, int h) {
      x += w / 2;
      y += h / 2;
      if (!lines.isEmpty()) {
         GL11.glDisable(32826);
         RenderHelper.disableStandardItemLighting();
         GL11.glDisable(2896);
         GL11.glDisable(2929);
         int height = 0;
         int longestline = 0;

         for (Object[] line : (List<Object[]>) lines) {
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
         if (minX + longestline > w) {
            minX -= 28 + longestline;
         }

         if (minY + height + 6 > h) {
            minY = h - height - 6;
         }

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
            Object[] line = (Object[])lines.get(index);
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

                  itemRender.renderItemAndEffectIntoGUI(font, Minecraft.getMinecraft().getTextureManager(), stack, minX + indent, minY);
                  itemRender.renderItemOverlayIntoGUI(font, Minecraft.getMinecraft().getTextureManager(), stack, minX + indent, minY, null);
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

         itemRender.zLevel = 0.0F;
         GL11.glEnable(2896);
         GL11.glEnable(2929);
         RenderHelper.enableStandardItemLighting();
         GL11.glEnable(32826);
      }
   }

   protected void drawGradientRect(int p_73733_1_, int p_73733_2_, int p_73733_3_, int p_73733_4_, int p_73733_5_, int p_73733_6_) {
      float zLevel = 300.0F;
      float f = (p_73733_5_ >> 24 & 0xFF) / 255.0F;
      float f1 = (p_73733_5_ >> 16 & 0xFF) / 255.0F;
      float f2 = (p_73733_5_ >> 8 & 0xFF) / 255.0F;
      float f3 = (p_73733_5_ & 0xFF) / 255.0F;
      float f4 = (p_73733_6_ >> 24 & 0xFF) / 255.0F;
      float f5 = (p_73733_6_ >> 16 & 0xFF) / 255.0F;
      float f6 = (p_73733_6_ >> 8 & 0xFF) / 255.0F;
      float f7 = (p_73733_6_ & 0xFF) / 255.0F;
      GL11.glDisable(3553);
      GL11.glEnable(3042);
      GL11.glDisable(3008);
      OpenGlHelper.glBlendFunc(770, 771, 1, 0);
      GL11.glShadeModel(7425);
      Tessellator tessellator = Tessellator.instance;
      tessellator.startDrawingQuads();
      tessellator.setColorRGBA_F(f1, f2, f3, f);
      tessellator.addVertex(p_73733_3_, p_73733_2_, zLevel);
      tessellator.addVertex(p_73733_1_, p_73733_2_, zLevel);
      tessellator.setColorRGBA_F(f5, f6, f7, f4);
      tessellator.addVertex(p_73733_1_, p_73733_4_, zLevel);
      tessellator.addVertex(p_73733_3_, p_73733_4_, zLevel);
      tessellator.draw();
      GL11.glShadeModel(7424);
      GL11.glDisable(3042);
      GL11.glEnable(3008);
      GL11.glEnable(3553);
   }
}

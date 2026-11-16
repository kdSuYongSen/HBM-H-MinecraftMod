package com.hbm.wiaj.actors;

import com.hbm.util.i18n.I18nUtil;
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
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class ActorFancyPanel implements ISpecialActor {
   static final ResourceLocation guiUtil = new ResourceLocation("hbm:textures/gui/gui_utility.png");
   List<Object[]> lines = new ArrayList<>();
   RenderItem itemRender = new RenderItem();
   TextureManager texman = Minecraft.getMinecraft().getTextureManager();
   FontRenderer font;
   int x;
   int y;
   boolean consistentHeight = false;
   int lineDist = 2;
   int tallestElement = 0;
   static final int STACK_HEIGHT = 18;
   ActorFancyPanel.Orientation o = ActorFancyPanel.Orientation.CENTER;
   int colorBrighter = -3355444;
   int colorDarker = -8553091;
   int colorFrame = -6250336;
   int colorBg = -13619658;
   int blockHeight = 0;
   int blockWidth = 0;

   public ActorFancyPanel(FontRenderer font, int x, int y, Object[][] raw, int autowrap) {
      this.font = font;
      this.x = x;
      this.y = y;
      if (autowrap <= 0) {
         for (Object[] o : raw) {
            this.lines.add(o);
         }
      } else {
         for (Object[] line : raw) {
            if (line.length == 1 && line[0] instanceof String) {
               for (String s : I18nUtil.autoBreak(font, (String)line[0], autowrap)) {
                  this.lines.add(new Object[]{s});
               }
            } else {
               this.lines.add(line);
            }
         }
      }
   }

   public ActorFancyPanel enforceConsistentHeight() {
      this.consistentHeight = true;
      return this;
   }

   public ActorFancyPanel setLineDist(int dist) {
      this.lineDist = dist;
      return this;
   }

   public ActorFancyPanel setOrientation(ActorFancyPanel.Orientation o) {
      this.o = o;
      return this;
   }

   public ActorFancyPanel setColors(int brighter, int frame, int darker, int background) {
      this.colorBrighter = brighter;
      this.colorFrame = frame;
      this.colorDarker = darker;
      this.colorBg = background;
      return this;
   }

   public ActorFancyPanel setColors(int[] colors) {
      return this.setColors(colors[0], colors[1], colors[2], colors[3]);
   }

   public int getTallestElement() {
      if (this.tallestElement > 0) {
         return this.tallestElement;
      } else {
         for (Object[] line : this.lines) {
            for (Object element : line) {
               int height = this.getElementHeight(element);
               if (height > this.tallestElement) {
                  this.tallestElement = height;
               }
            }
         }

         return this.tallestElement;
      }
   }

   public int getElementHeight(Object element) {
      if (element instanceof String) {
         return this.font.FONT_HEIGHT;
      } else if (element instanceof ItemStack) {
         return 18;
      } else if (element instanceof Object[]) {
         Object[] scaledStack = (Object[])element;
         return (int)Math.ceil(18.0 * (Double)scaledStack[1]);
      } else {
         return 0;
      }
   }

   public int getElementWidth(Object element) {
      if (element instanceof String) {
         return this.font.getStringWidth((String)element);
      } else if (element instanceof ItemStack) {
         return 18;
      } else if (element instanceof Object[]) {
         Object[] scaledStack = (Object[])element;
         return (int)Math.ceil(18.0 * (Double)scaledStack[1]);
      } else {
         return 0;
      }
   }

   private int getBlockHeight() {
      if (this.blockHeight > 0) {
         return this.blockHeight;
      } else {
         for (Object[] line : this.lines) {
            if (this.blockHeight > 0) {
               this.blockHeight = this.blockHeight + this.lineDist;
            }

            int lineHeight = this.font.FONT_HEIGHT;
            if (this.consistentHeight) {
               lineHeight = Math.max(lineHeight, this.getTallestElement());
            } else {
               for (Object o : line) {
                  lineHeight = Math.max(lineHeight, this.getElementHeight(o));
               }
            }

            this.blockHeight += lineHeight;
         }

         return this.blockHeight;
      }
   }

   private int getBlockWidth() {
      if (this.blockWidth > 0) {
         return this.blockWidth;
      } else {
         for (Object[] line : this.lines) {
            int lineWidth = 0;

            for (Object o : line) {
               if (lineWidth > 0) {
                  lineWidth += 2;
               }

               lineWidth += this.getElementWidth(o);
            }

            if (lineWidth > this.blockWidth) {
               this.blockWidth = lineWidth;
            }
         }

         return this.blockWidth;
      }
   }

   @Override
   public void drawForegroundComponent(int w, int h, int ticks, float interp) {
      int height = this.getBlockHeight();
      int width = this.getBlockWidth();
      int posX = w / 2 + this.x;
      int posY = h / 2 + this.y;
      switch (this.o) {
         case TOP:
            posX -= width / 2;
            posY += 15;
            break;
         case BOTTOM:
            posX -= width / 2;
            posY -= height + 15;
            break;
         case LEFT:
            posX += 15;
            posY -= height / 2;
            break;
         case RIGHT:
            posX -= width + 15;
            posY -= height / 2;
            break;
         case CENTER:
            posX -= width / 2;
            posY -= height / 2;
      }

      GL11.glDisable(32826);
      RenderHelper.disableStandardItemLighting();
      GL11.glDisable(2896);
      GL11.glDisable(2929);
      this.drawRect(posX - 5, posY - 5, posX + width + 5, posY + height + 5, this.colorFrame);
      this.drawRect(posX - 5, posY - 5, posX - 4, posY + height + 4, this.colorBrighter);
      this.drawRect(posX - 5, posY - 5, posX + width + 4, posY - 4, this.colorBrighter);
      this.drawRect(posX + width + 2, posY - 2, posX + width + 3, posY + height + 3, this.colorBrighter);
      this.drawRect(posX - 2, posY + height + 2, posX + width + 3, posY + height + 3, this.colorBrighter);
      this.drawRect(posX - 3, posY - 3, posX - 2, posY + height + 2, this.colorDarker);
      this.drawRect(posX - 3, posY - 3, posX + width + 2, posY - 2, this.colorDarker);
      this.drawRect(posX + width + 4, posY - 4, posX + width + 5, posY + height + 5, this.colorDarker);
      this.drawRect(posX - 4, posY + height + 4, posX + width + 5, posY + height + 5, this.colorDarker);
      this.drawRect(posX - 2, posY - 2, posX + width + 2, posY + height + 2, this.colorBg);
      Minecraft.getMinecraft().getTextureManager().bindTexture(guiUtil);
      switch (this.o) {
         case TOP:
            this.drawArrow(posX + width / 2 - 7, posY - 15, 40, 14, 14, 10);
            break;
         case BOTTOM:
            this.drawArrow(posX + width / 2 - 7, posY + height + 5, 54, 14, 14, 10);
            break;
         case LEFT:
            this.drawArrow(posX - 15, posY + height / 2 - 7, 40, 0, 10, 14);
            break;
         case RIGHT:
            this.drawArrow(posX + width + 5, posY + height / 2 - 7, 50, 0, 10, 14);
         case CENTER:
      }

      int offsetY = 0;

      for (Object[] line : this.lines) {
         if (offsetY > 0) {
            offsetY += this.lineDist;
         }

         int lineHeight = 0;

         for (Object element : line) {
            lineHeight = Math.max(lineHeight, this.getElementHeight(element));
         }

         int indent = 0;

         for (Object element : line) {
            if (indent > 0) {
               indent += 2;
            }

            this.drawElement(posX + indent, posY + offsetY + lineHeight / 2, element);
            indent += this.getElementWidth(element);
         }

         offsetY += lineHeight;
      }

      this.itemRender.zLevel = 0.0F;
      GL11.glEnable(2896);
      GL11.glEnable(2929);
      RenderHelper.enableStandardItemLighting();
      GL11.glEnable(32826);
   }

   private void drawArrow(int posX, int posY, int sourceX, int sourceY, int sizeX, int sizeY) {
      this.drawTexturedModalRect(posX, posY, sourceX + 0, sourceY, sizeX, sizeY, this.colorBrighter);
      this.drawTexturedModalRect(posX, posY, sourceX + 28, sourceY, sizeX, sizeY, this.colorFrame);
      this.drawTexturedModalRect(posX, posY, sourceX + 56, sourceY, sizeX, sizeY, this.colorDarker);
      this.drawTexturedModalRect(posX, posY, sourceX + 84, sourceY, sizeX, sizeY, this.colorBg);
   }

   private void drawElement(int x, int y, Object element) {
      if (element instanceof String) {
         String text = (String)element;
         this.font.drawString(text, x, y - this.font.FONT_HEIGHT / 2, 16777215);
      } else if (element instanceof ItemStack) {
         ItemStack stack = (ItemStack)element;
         GL11.glColor3f(1.0F, 1.0F, 1.0F);
         if (stack.stackSize == 0) {
            this.drawGradientRect(x - 1, y - 1 - 8, x + 17, y + 17, -65536, -65536);
            this.drawGradientRect(x, y - 8, x + 16, y + 16, -5197648, -5197648);
         }

         this.itemRender.renderItemAndEffectIntoGUI(this.font, this.texman, stack, x, y - 8);
         this.itemRender.renderItemOverlayIntoGUI(this.font, this.texman, stack, x, y - 8, null);
         RenderHelper.disableStandardItemLighting();
         GL11.glColor3f(1.0F, 1.0F, 1.0F);
         GL11.glDisable(2929);
      }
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

   protected void drawRect(int minX, int minY, int maxX, int maxY, int color) {
      this.drawGradientRect(minX, minY, maxX, maxY, color, color);
   }

   protected void drawGradientRect(int minX, int minY, int maxX, int maxY, int color1, int color2) {
      double zLevel = 300.0;
      float a1 = (color1 >> 24 & 0xFF) / 255.0F;
      float r1 = (color1 >> 16 & 0xFF) / 255.0F;
      float g1 = (color1 >> 8 & 0xFF) / 255.0F;
      float b1 = (color1 & 0xFF) / 255.0F;
      float a2 = (color2 >> 24 & 0xFF) / 255.0F;
      float r2 = (color2 >> 16 & 0xFF) / 255.0F;
      float g2 = (color2 >> 8 & 0xFF) / 255.0F;
      float b2 = (color2 & 0xFF) / 255.0F;
      GL11.glDisable(3553);
      GL11.glEnable(3042);
      GL11.glDisable(3008);
      GL11.glShadeModel(7425);
      OpenGlHelper.glBlendFunc(770, 771, 1, 0);
      Tessellator tessellator = Tessellator.instance;
      tessellator.startDrawingQuads();
      tessellator.setColorRGBA_F(r1, g1, b1, a1);
      tessellator.addVertex(maxX, minY, zLevel);
      tessellator.addVertex(minX, minY, zLevel);
      tessellator.setColorRGBA_F(r2, g2, b2, a2);
      tessellator.addVertex(minX, maxY, zLevel);
      tessellator.addVertex(maxX, maxY, zLevel);
      tessellator.draw();
      GL11.glShadeModel(7424);
      GL11.glDisable(3042);
      GL11.glEnable(3008);
      GL11.glEnable(3553);
   }

   public void drawTexturedModalRect(int posX, int posY, int u, int v, int sizeX, int sizeY) {
      this.drawTexturedModalRect(posX, posY, u, v, sizeX, sizeY, 16777215);
   }

   public void drawTexturedModalRect(int posX, int posY, int u, int v, int sizeX, int sizeY, int color) {
      double zLevel = 300.0;
      float a = (color >> 24 & 0xFF) / 255.0F;
      float r = (color >> 16 & 0xFF) / 255.0F;
      float g = (color >> 8 & 0xFF) / 255.0F;
      float b = (color & 0xFF) / 255.0F;
      float f = 0.00390625F;
      float f1 = 0.00390625F;
      Tessellator tessellator = Tessellator.instance;
      tessellator.startDrawingQuads();
      tessellator.setColorRGBA_F(r, g, b, a);
      tessellator.addVertexWithUV(posX + 0, posY + sizeY, zLevel, (u + 0) * f, (v + sizeY) * f1);
      tessellator.addVertexWithUV(posX + sizeX, posY + sizeY, zLevel, (u + sizeX) * f, (v + sizeY) * f1);
      tessellator.addVertexWithUV(posX + sizeX, posY + 0, zLevel, (u + sizeX) * f, (v + 0) * f1);
      tessellator.addVertexWithUV(posX + 0, posY + 0, zLevel, (u + 0) * f, (v + 0) * f);
      tessellator.draw();
   }

   public static enum Orientation {
      TOP,
      BOTTOM,
      LEFT,
      RIGHT,
      CENTER;
   }
}

package com.hbm.inventory.gui;

import com.hbm.items.tool.ItemGuideBook;
import com.hbm.util.i18n.I18nUtil;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ResourceLocation;
import org.apache.commons.lang3.math.NumberUtils;
import org.lwjgl.opengl.GL11;

public class GUIScreenGuide extends GuiScreen {
   private static final ResourceLocation texture = new ResourceLocation("hbm:textures/gui/book/book.png");
   private static final ResourceLocation texture_cover = new ResourceLocation("hbm:textures/gui/book/book_cover.png");
   protected int xSize;
   protected int ySize;
   protected int guiLeft;
   protected int guiTop;
   private ItemGuideBook.BookType type;
   int page;
   int maxPage;

   public GUIScreenGuide(EntityPlayer player) {
      this.type = ItemGuideBook.BookType.getType(player.getHeldItem().getItemDamage());
      this.page = -1;
      this.maxPage = (int)Math.ceil(this.type.pages.size() / 2.0) - 1;
      this.xSize = 272;
      this.ySize = 182;
   }

   public void initGui() {
      super.initGui();
      this.guiLeft = (this.width - this.xSize) / 2;
      this.guiTop = (this.height - this.ySize) / 2;
   }

   public void drawScreen(int mouseX, int mouseY, float f) {
      this.drawDefaultBackground();
      this.drawGuiContainerBackgroundLayer(f, mouseX, mouseY);
      GL11.glDisable(2896);
      this.drawGuiContainerForegroundLayer(mouseX, mouseY);
      GL11.glEnable(2896);
   }

   protected void drawGuiContainerBackgroundLayer(float f, int i, int j) {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      if (this.page < 0) {
         Minecraft.getMinecraft().getTextureManager().bindTexture(texture_cover);
         func_146110_a(this.guiLeft, this.guiTop, 0.0F, 0.0F, this.xSize, this.ySize, 512.0F, 512.0F);
      } else {
         Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
         func_146110_a(this.guiLeft, this.guiTop, 0.0F, 0.0F, this.xSize, this.ySize, 512.0F, 512.0F);
         boolean overLeft = i >= this.guiLeft + 24 && i < this.guiLeft + 42 && j >= this.guiTop + 155 && j < this.guiTop + 165;
         boolean overRight = i >= this.guiLeft + 230 && i < this.guiLeft + 248 && j >= this.guiTop + 155 && j < this.guiTop + 165;
         if (this.page > 0) {
            if (!overLeft) {
               func_146110_a(this.guiLeft + 24, this.guiTop + 155, 3.0F, 207.0F, 18, 10, 512.0F, 512.0F);
            } else {
               func_146110_a(this.guiLeft + 24, this.guiTop + 155, 26.0F, 207.0F, 18, 10, 512.0F, 512.0F);
            }
         }

         if (this.page < this.maxPage) {
            if (!overRight) {
               func_146110_a(this.guiLeft + 230, this.guiTop + 155, 3.0F, 194.0F, 18, 10, 512.0F, 512.0F);
            } else {
               func_146110_a(this.guiLeft + 230, this.guiTop + 155, 26.0F, 194.0F, 18, 10, 512.0F, 512.0F);
            }
         }
      }
   }

   public static void drawImage(int x, int y, int dimX, int dimY) {
      Tessellator tessellator = Tessellator.instance;
      tessellator.setBrightness(240);
      tessellator.setColorRGBA_F(1.0F, 1.0F, 1.0F, 1.0F);
      tessellator.startDrawingQuads();
      tessellator.addVertexWithUV(x, y + dimY, 0.0, 0.0, 1.0);
      tessellator.addVertexWithUV(x + dimX, y + dimY, 0.0, 1.0, 1.0);
      tessellator.addVertexWithUV(x + dimX, y, 0.0, 1.0, 0.0);
      tessellator.addVertexWithUV(x, y, 0.0, 0.0, 0.0);
      tessellator.draw();
   }

   protected void drawGuiContainerForegroundLayer(int x, int y) {
      if (this.page < 0) {
         float scale = this.type.titleScale;
         String[] coverLines = I18nUtil.resolveKeyArray(this.type.title);

         for (int i = 0; i < coverLines.length; i++) {
            String cover = coverLines[i];
            GL11.glPushMatrix();
            GL11.glScalef(scale, scale, 1.0F);
            this.fontRendererObj
               .drawString(
                  cover,
                  (int)((this.guiLeft + (this.xSize / 2 - this.fontRendererObj.getStringWidth(cover) / 2 * scale)) / scale),
                  (int)((this.guiTop + 50 + i * 10 * scale) / scale),
                  16698880
               );
            GL11.glPopMatrix();
         }
      } else {
         int sideOffset = 130;

         for (int i = 0; i < 2; i++) {
            int defacto = this.page * 2 + i;
            if (defacto < this.type.pages.size()) {
               ItemGuideBook.GuidePage page = this.type.pages.get(defacto);

               for (ItemGuideBook.GuideText textBox : page.texts) {
                  float scale = textBox.scale;
                  String text = I18nUtil.resolveKey(textBox.text);
                  int width = textBox.width;
                  int widthScaled = (int)(width * scale);
                  List<String> lines = new ArrayList<>();
                  String[] words = text.split(" ");
                  lines.add(words[0]);
                  int indent = this.fontRendererObj.getStringWidth(words[0]);

                  for (int w = 1; w < words.length; w++) {
                     indent += this.fontRendererObj.getStringWidth(" " + words[w]);
                     if (indent <= widthScaled) {
                        String last = lines.get(lines.size() - 1);
                        lines.set(lines.size() - 1, last + " " + words[w]);
                     } else {
                        lines.add(words[w]);
                        indent = this.fontRendererObj.getStringWidth(words[w]);
                     }
                  }

                  float titleScale = this.getOverrideScale(page.titleScale, page.title + ".scale");
                  GL11.glPushMatrix();
                  GL11.glScalef(1.0F / scale, 1.0F / scale, 1.0F);
                  float topOffset;
                  if (textBox.yOffset == -1) {
                     topOffset = page.title == null ? -10.0F : 6.0F / titleScale;
                  } else {
                     topOffset = textBox.yOffset;
                  }

                  for (int l = 0; l < lines.size(); l++) {
                     this.fontRendererObj
                        .drawString(
                           lines.get(l),
                           (int)((this.guiLeft + 20 + i * sideOffset + textBox.xOffset) * scale),
                           (int)((this.guiTop + 30 + topOffset) * scale + 12 * l),
                           4210752
                        );
                  }

                  GL11.glPopMatrix();
               }

               if (page.title != null) {
                  float tScale = page.titleScale;
                  String titleLoc = I18nUtil.resolveKey(page.title);
                  GL11.glPushMatrix();
                  GL11.glScalef(1.0F / tScale, 1.0F / tScale, 1.0F);
                  this.fontRendererObj
                     .drawString(
                        titleLoc,
                        (int)((this.guiLeft + 20 + i * sideOffset + (50.0F - this.fontRendererObj.getStringWidth(titleLoc) / 2 / tScale)) * tScale),
                        (int)((this.guiTop + 20) * tScale),
                        page.titleColor
                     );
                  GL11.glPopMatrix();
               }

               if (!page.images.isEmpty()) {
                  for (ItemGuideBook.GuideImage image : page.images) {
                     GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
                     Minecraft.getMinecraft().getTextureManager().bindTexture(image.image);
                     int ix = image.x;
                     if (ix == -1) {
                        ix = 50 - image.sizeX / 2;
                     }

                     drawImage(this.guiLeft + 20 + ix + sideOffset * i, this.guiTop + image.y, image.sizeX, image.sizeY);
                  }
               }

               String pageLabel = defacto + 1 + "/" + this.type.pages.size();
               this.fontRendererObj
                  .drawString(pageLabel, this.guiLeft + 44 + i * 185 - i * this.fontRendererObj.getStringWidth(pageLabel), this.guiTop + 156, 4210752);
            }
         }
      }
   }

   private float getOverrideScale(float def, String tag) {
      String scale = I18nUtil.resolveKey(tag);
      return NumberUtils.isNumber(scale) ? 1.0F / NumberUtils.toFloat(scale) : def;
   }

   protected void mouseClicked(int i, int j, int k) {
      if (this.page < 0) {
         this.page = 0;
         this.mc.getSoundHandler().playSound(PositionedSoundRecord.func_147674_a(new ResourceLocation("gui.button.press"), 1.0F));
      } else {
         boolean overLeft = i >= this.guiLeft + 24 && i < this.guiLeft + 42 && j >= this.guiTop + 155 && j < this.guiTop + 165;
         boolean overRight = i >= this.guiLeft + 230 && i < this.guiLeft + 248 && j >= this.guiTop + 155 && j < this.guiTop + 165;
         if (overLeft && this.page > 0) {
            this.page--;
            this.mc.getSoundHandler().playSound(PositionedSoundRecord.func_147674_a(new ResourceLocation("gui.button.press"), 1.0F));
         }

         if (overRight && this.page < this.maxPage) {
            this.page++;
            this.mc.getSoundHandler().playSound(PositionedSoundRecord.func_147674_a(new ResourceLocation("gui.button.press"), 1.0F));
         }
      }
   }

   protected void keyTyped(char p_73869_1_, int p_73869_2_) {
      if (p_73869_2_ == 1 || p_73869_2_ == Minecraft.getMinecraft().gameSettings.keyBindInventory.getKeyCode()) {
         Minecraft.getMinecraft().thePlayer.closeScreen();
      }
   }
}

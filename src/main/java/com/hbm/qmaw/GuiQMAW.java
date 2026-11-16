package com.hbm.qmaw;

import com.hbm.qmaw.components.QComponentLink;
import com.hbm.qmaw.components.QComponentText;
import cpw.mods.fml.common.FMLCommonHandler;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.resources.LanguageManager;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

public class GuiQMAW extends GuiScreen {
   protected static final ResourceLocation texture = new ResourceLocation("hbm:textures/gui/gui_wiki.png");
   protected static final ResourceLocation the_man = new ResourceLocation("hbm:textures/gui/gui_wiki_flix.png");
   public String title;
   public String qmawID;
   public ItemStack icon;
   public List<List<ManualElement>> lines = new ArrayList<>();
   public List<String> back = new ArrayList<>();
   public List<String> forward = new ArrayList<>();
   protected int xSize = 340;
   protected int ySize = 224;
   protected int guiLeft;
   protected int guiTop;
   protected boolean isDragging = false;
   protected int scrollProgress = 0;
   protected int lastClickX = 0;
   protected int lastClickY = 0;
   public static final String EN_US = "en_US";

   public GuiQMAW(QuickManualAndWiki qmaw) {
      this.qmawID = qmaw.name;
      this.parseQMAW(qmaw);
   }

   protected String compose(String contents) {
      LanguageManager lang = Minecraft.getMinecraft().getLanguageManager();
      String langCode = lang.getCurrentLanguage().getLanguageCode();

      for (int recursionBrake = 100; contents.contains("{{") && recursionBrake > 0; recursionBrake--) {
         int begin = contents.indexOf("{{");
         int end = contents.indexOf("}}");
         if (end < begin) {
            break;
         }

         String composeTag = contents.substring(begin + 2, end);
         QuickManualAndWiki qmaw = QMAWLoader.qmaw.get(composeTag);
         String substitute = composeTag;
         if (qmaw != null) {
            if (qmaw.contents.containsKey(langCode)) {
               substitute = qmaw.contents.get(langCode);
            } else if (qmaw.contents.containsKey("en_US")) {
               substitute = qmaw.contents.get("en_US");
            }
         }

         contents = contents.replace("{{" + composeTag + "}}", substitute);
      }

      return contents;
   }

   protected void parseQMAW(QuickManualAndWiki qmaw) {
      LanguageManager lang = Minecraft.getMinecraft().getLanguageManager();
      this.title = qmaw.getTitle(lang);
      this.icon = qmaw.icon;
      String toParse = qmaw.contents.get(lang.getCurrentLanguage().getLanguageCode());
      if (toParse == null) {
         toParse = qmaw.contents.get("en_US");
      }

      if (toParse == null) {
         toParse = "Missing Localization!";
      }

      toParse = this.compose(toParse);
      int maxLineLength = this.xSize - 29;
      String prevToParse = "" + toParse;
      int maxIterations = 1000;
      int currentLineWidth = 0;

      while (!toParse.isEmpty() && maxIterations > 0) {
         if (this.lines.isEmpty()) {
            this.lines.add(new ArrayList<>());
         }

         List<ManualElement> currentLine = this.lines.get(this.lines.size() - 1);
         toParse = toParse.trim();
         maxIterations--;
         if (toParse.startsWith("<br>")) {
            toParse = toParse.substring(4);
            List<ManualElement> var18 = new ArrayList();
            this.lines.add(var18);
            currentLineWidth = 0;
         } else {
            if (toParse.startsWith("[[")) {
               int end = toParse.indexOf("]]");
               if (end != -1) {
                  String link = toParse.substring(2, end);
                  toParse = toParse.substring(end + 2);
                  int pipe = link.indexOf("|");
                  String suffix = toParse.startsWith(" ") ? " " : "";
                  QComponentLink linkComponent;
                  if (pipe == -1) {
                     linkComponent = new QComponentLink(link, link + suffix);
                  } else {
                     linkComponent = new QComponentLink(link.substring(pipe + 1, link.length()), link.substring(0, pipe) + suffix);
                  }

                  int width = linkComponent.getWidth();
                  if (width + currentLineWidth <= maxLineLength) {
                     currentLine.add(linkComponent);
                     currentLineWidth += width;
                  } else {
                     List<ManualElement> var17 = new ArrayList();
                     this.lines.add(var17);
                     var17.add(linkComponent);
                     currentLineWidth = width;
                  }

                  prevToParse = "" + toParse;
                  continue;
               }
            }

            int delimit = toParse.length();
            int spaceIndex = toParse.indexOf(" ");
            if (spaceIndex != -1) {
               delimit = Math.min(delimit, spaceIndex);
            }

            int linkIndex = toParse.indexOf("[[");
            if (linkIndex != -1) {
               delimit = Math.min(delimit, linkIndex);
            }

            int brIndex = toParse.indexOf("<br>");
            if (brIndex != -1) {
               delimit = Math.min(delimit, brIndex);
            }

            if (delimit > 0) {
               QComponentText textComponent = new QComponentText(toParse.substring(0, delimit) + (spaceIndex == delimit ? " " : ""));
               toParse = toParse.substring(delimit);
               int width = textComponent.getWidth();
               if (width + currentLineWidth <= maxLineLength) {
                  currentLine.add(textComponent);
                  currentLineWidth += width;
               } else {
                  List<ManualElement> var16 = new ArrayList();
                  this.lines.add(var16);
                  var16.add(textComponent);
                  currentLineWidth = width;
               }

               prevToParse = "" + toParse;
            } else {
               if (toParse.equals(prevToParse)) {
                  break;
               }

               prevToParse = "" + toParse;
            }
         }
      }
   }

   public void initGui() {
      super.initGui();
      this.guiLeft = (this.width - this.xSize) / 2;
      this.guiTop = (this.height - this.ySize) / 2;
   }

   protected void mouseClicked(int x, int y, int key) {
      super.mouseClicked(x, y, key);
      if (key == 0) {
         this.lastClickX = x;
         this.lastClickY = y;
      }

      if (this.guiLeft + 3 <= x && this.guiLeft + 3 + 18 > x && this.guiTop + 3 < y && this.guiTop + 3 + 18 >= y) {
         this.back();
      }

      if (this.guiLeft + 21 <= x && this.guiLeft + 21 + 18 > x && this.guiTop + 3 < y && this.guiTop + 3 + 18 >= y) {
         this.forward();
      }

      if (this.lines.size() > 1
         && this.scrollProgress == this.lines.size() - 1
         && this.guiLeft + 60 <= x
         && this.guiLeft + 60 + 80 > x
         && this.guiTop + this.ySize - 84 < y
         && this.guiTop + this.ySize - 4 >= y) {
         Minecraft.getMinecraft().getSoundHandler().playSound(PositionedSoundRecord.func_147674_a(new ResourceLocation("hbm:alarm.singer"), 1.0F));
      }
   }

   public void back() {
      if (!this.back.isEmpty()) {
         String prev = this.back.get(this.back.size() - 1);
         QuickManualAndWiki qmaw = QMAWLoader.qmaw.get(prev);
         if (qmaw != null) {
            Minecraft.getMinecraft().getSoundHandler().playSound(PositionedSoundRecord.func_147674_a(new ResourceLocation("gui.button.press"), 1.0F));
            GuiQMAW screen = new GuiQMAW(qmaw);
            screen.back.addAll(this.back);
            screen.back.remove(screen.back.size() - 1);
            screen.forward.addAll(this.forward);
            screen.forward.add(this.qmawID);
            FMLCommonHandler.instance().showGuiScreen(screen);
         }
      }
   }

   public void forward() {
      if (!this.forward.isEmpty()) {
         String next = this.forward.get(this.forward.size() - 1);
         QuickManualAndWiki qmaw = QMAWLoader.qmaw.get(next);
         if (qmaw != null) {
            Minecraft.getMinecraft().getSoundHandler().playSound(PositionedSoundRecord.func_147674_a(new ResourceLocation("gui.button.press"), 1.0F));
            GuiQMAW screen = new GuiQMAW(qmaw);
            screen.back.addAll(this.back);
            screen.back.add(this.qmawID);
            screen.forward.addAll(this.forward);
            screen.forward.remove(screen.forward.size() - 1);
            FMLCommonHandler.instance().showGuiScreen(screen);
         }
      }
   }

   public int getSliderPosition() {
      double progress = (double)this.scrollProgress / (this.lines.size() - 1);
      return 25 + (int)(progress * 180.0);
   }

   public void drawScreen(int mouseX, int mouseY, float f) {
      if (Mouse.isButtonDown(0)
         && this.guiLeft + this.xSize - 15 <= mouseX
         && this.guiLeft + this.xSize - 15 + 12 > mouseX
         && this.guiTop + 25 < mouseY
         && this.guiTop + 25 + 191 >= mouseY) {
         this.isDragging = true;
      }

      if (!Mouse.isButtonDown(0)) {
         this.isDragging = false;
      }

      if (this.isDragging) {
         int min = this.guiTop + 25 + 8;
         int max = this.guiTop + 25 + 191 - 8;
         int span = max - min;
         double progress = MathHelper.clamp_double((double)(mouseY - min) / span, 0.0, 1.0);
         this.scrollProgress = MathHelper.clamp_int((int)Math.round((this.lines.size() - 1) * progress), 0, this.lines.size() - 1);
      }

      this.handleScroll();
      drawRect(0, 0, this.width, this.height, -536870912);
      this.drawGuiContainerBackgroundLayer(f, mouseX, mouseY);
      GL11.glDisable(2896);
      this.drawGuiContainerForegroundLayer(mouseX, mouseY);
      GL11.glEnable(2896);
      this.lastClickX = 0;
      this.lastClickY = 0;
   }

   protected void handleScroll() {
      if (!Mouse.isButtonDown(0) && !Mouse.isButtonDown(1) && Mouse.next()) {
         int scroll = Mouse.getEventDWheel();
         if (scroll > 0 && this.scrollProgress > 0) {
            this.scrollProgress--;
         }

         if (scroll < 0 && this.scrollProgress < this.lines.size() - 1) {
            this.scrollProgress++;
         }
      }
   }

   private void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
      int x = 43;
      int y = 4;
      if (this.icon != null) {
         GL11.glPushMatrix();
         GL11.glEnable(2929);
         GL11.glEnable(32826);
         Minecraft mc = Minecraft.getMinecraft();
         GL11.glRotated(180.0, 1.0, 0.0, 0.0);
         RenderHelper.enableStandardItemLighting();
         GL11.glRotated(-180.0, 1.0, 0.0, 0.0);
         itemRender.renderItemAndEffectIntoGUI(this.fontRendererObj, mc.renderEngine, this.icon, this.guiLeft + x, this.guiTop + y);
         itemRender.renderItemOverlayIntoGUI(this.fontRendererObj, mc.renderEngine, this.icon, this.guiLeft + x, this.guiTop + y, null);
         RenderHelper.disableStandardItemLighting();
         GL11.glDisable(32826);
         GL11.glDisable(2929);
         GL11.glPopMatrix();
         x += 18;
         y += (16 - this.fontRendererObj.FONT_HEIGHT) / 2;
      }

      this.fontRendererObj.drawString(this.title, this.guiLeft + x, this.guiTop + ++y, 16777215);
   }

   private void drawGuiContainerBackgroundLayer(float f, int mouseX, int mouseY) {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
      this.drawTexturedModalRect(this.guiLeft, this.guiTop, 0, 0, 170, this.ySize);
      this.drawTexturedModalRect(this.guiLeft + 170, this.guiTop, 52, 0, 30, this.ySize);
      this.drawTexturedModalRect(this.guiLeft + 200, this.guiTop, 52, 0, 140, this.ySize);
      if (!this.back.isEmpty()) {
         this.drawTexturedModalRect(this.guiLeft + 3, this.guiTop + 3, 204, 0, 18, 18);
      }

      if (!this.forward.isEmpty()) {
         this.drawTexturedModalRect(this.guiLeft + 21, this.guiTop + 3, 222, 0, 18, 18);
      }

      this.drawTexturedModalRect(this.guiLeft + this.xSize - 15, this.guiTop + this.getSliderPosition(), 192, 0, 12, 16);
      int x = this.guiLeft + 7;
      int y = this.guiTop + 30;
      int lineNum = 0;
      if (this.lines.size() > 1 && this.scrollProgress == this.lines.size() - 1) {
         Minecraft.getMinecraft().getTextureManager().bindTexture(the_man);
         this.drawTexturedModalRect(this.guiLeft + 60, this.guiTop + this.ySize - 84, 0, 0, 80, 80);
         this.drawTexturedModalRect(this.guiLeft + 140, this.guiTop + this.ySize - 60, 0, 80, 77, 39);
      } else {
         for (List<ManualElement> line : this.lines) {
            if (++lineNum > this.scrollProgress) {
               int maxHeight = 0;
               int inset = 0;

               for (ManualElement element : line) {
                  maxHeight = Math.max(maxHeight, element.getHeight());
               }

               if (y + maxHeight > this.guiTop + 219) {
                  break;
               }

               if (line.isEmpty()) {
                  y += this.fontRendererObj.FONT_HEIGHT;
               }

               for (ManualElement element : line) {
                  int elementX = x + inset;
                  int elementY = y + (maxHeight - element.getHeight()) / 2;
                  boolean mouseOver = elementX <= mouseX
                     && elementX + element.getWidth() > mouseX
                     && elementY < mouseY
                     && elementY + element.getHeight() >= mouseY;
                  element.render(mouseOver, elementX, elementY, mouseX, mouseY, this);
                  if (elementX <= this.lastClickX
                     && elementX + element.getWidth() > this.lastClickX
                     && elementY < this.lastClickY
                     && elementY + element.getHeight() >= this.lastClickY) {
                     element.onClick(this);
                  }

                  inset += element.getWidth();
               }

               y += maxHeight + 2;
            }
         }
      }
   }

   protected void keyTyped(char typedChar, int keyCode) {
      if (keyCode == 203) {
         this.back();
      }

      if (keyCode == 205) {
         this.forward();
      }

      if (keyCode == 1 || keyCode == this.mc.gameSettings.keyBindInventory.getKeyCode()) {
         this.mc.displayGuiScreen((GuiScreen)null);
         this.mc.setIngameFocus();
      }
   }
}

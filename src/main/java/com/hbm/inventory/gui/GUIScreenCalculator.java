package com.hbm.inventory.gui;

import com.hbm.qmaw.GuiQMAW;
import com.hbm.qmaw.QMAWLoader;
import com.hbm.qmaw.QuickManualAndWiki;
import com.hbm.util.Calculator;
import com.hbm.util.Tuple;
import com.hbm.util.i18n.I18nUtil;
import cpw.mods.fml.common.FMLCommonHandler;
import java.math.BigDecimal;
import java.math.MathContext;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.resources.LanguageManager;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

public class GUIScreenCalculator extends GuiScreen {
   private static final int xSize = 220;
   private static final int ySize = 50;
   private static final int borderWidth = 2;
   private GuiTextField inputField;
   private int selectedHist = -1;
   private static final int maxHistory = 6;
   private static final List<Tuple.Pair<String, Double>> calcHistory = new ArrayList<>(6);
   private static final List<String> qmawHistory = new ArrayList<>(6);
   private final List<String> qmawResults = new ArrayList<>();
   private static boolean qmawMode = false;
   private String latestResult = "?";
   private String lastInput = "";
   private static final int BORDER_COLOR = -13816531;
   private static final int FILL_COLOR = -12763843;
   private static final int SELECT_COLOR = -15658735;
   private static final int QMAW_ENTRY_Y_SPACING = 7;
   private static final byte MOUSE_LEFT = 0;
   private static final byte MOUSE_MIDDLE = 2;

   public void initGui() {
      Keyboard.enableRepeatEvents(true);
      int x = this.startX();
      int y = this.startY();
      this.inputField = new GuiTextField(this.fontRendererObj, x + 5, y + 14, 210, 13);
      this.inputField.setTextColor(-1);
      this.inputField.setCanLoseFocus(false);
      this.inputField.setFocused(true);
      this.inputField.setMaxStringLength(1000);
   }

   private int startX() {
      return (this.width - 220) / 2;
   }

   private int startY() {
      return (this.height - (50 + (this.fontRendererObj.FONT_HEIGHT + 4) * 6)) / 2;
   }

   public void onGuiClosed() {
      Keyboard.enableRepeatEvents(false);
   }

   private boolean isInputEmpty() {
      return this.inputField.getText().isEmpty();
   }

   protected void keyTyped(char typedChar, int keyCode) {
      if (!this.inputField.textboxKeyTyped(typedChar, keyCode)) {
         super.keyTyped(typedChar, keyCode);
      }

      if (typedChar == '\t') {
         qmawMode = !qmawMode;
      }

      if (qmawMode) {
         this.trySearchForQMAW(typedChar, keyCode);
      } else {
         this.handleCalculator(typedChar, keyCode);
      }
   }

   private void handleCalculator(char typedChar, int keyCode) {
      String input = this.inputField.getText().replaceAll("[^\\d+\\-*/%^!.()\\sA-Za-z]+", "");
      this.selectedHistSanityCheck();
      if (typedChar == '\r' || typedChar == '\n') {
         if (this.selectedHist == -1) {
            try {
               double result = Calculator.evaluateExpression(input);
               calcHistory.add(0, new Tuple.Pair<>(input, result));
               if (calcHistory.size() > 6) {
                  calcHistory.remove(calcHistory.size() - 1);
               }

               String plainStringRepresentation = new BigDecimal(result, MathContext.DECIMAL64).toPlainString();
               GuiScreen.setClipboardString(plainStringRepresentation);
               this.inputField.setText(plainStringRepresentation);
               this.inputField.setCursorPositionEnd();
               this.inputField.setSelectionPos(0);
            } catch (Exception var8) {
            }

            return;
         }

         input = (String)calcHistory.get(this.selectedHist).key;
         this.inputField.setText(input);
         this.selectedHist = -1;
      }

      if (typedChar == 127 && input.isEmpty()) {
         this.deleteCalcHistoryEntry();
      }

      if (keyCode == 200) {
         this.selectedHist = this.selectedHist < 0 ? Math.min(calcHistory.size(), 6) - 1 : Math.max(this.selectedHist - 1, -1);
      } else if (keyCode == 208) {
         this.selectedHist = this.selectedHist >= calcHistory.size() - 1 ? -1 : Math.min(this.selectedHist + 1, calcHistory.size() - 1);
      } else {
         this.selectedHist = -1;
      }

      if (input.isEmpty()) {
         this.latestResult = "?";
      } else {
         try {
            this.latestResult = Double.toString(Calculator.evaluateExpression(input));
         } catch (Exception var7) {
            this.latestResult = var7.toString();
         }
      }
   }

   private void deleteCalcHistoryEntry() {
      this.selectedHistSanityCheck();
      if (this.selectedHist >= 0) {
         calcHistory.remove(this.selectedHist);
      }
   }

   private static void sortQMAWResults(String search, List<String> results) {
      LanguageManager lang = Minecraft.getMinecraft().getLanguageManager();
      results.sort((s1, s2) -> {
         String title1 = QMAWLoader.qmaw.get(s1).getTitle(lang);
         String title2 = QMAWLoader.qmaw.get(s2).getTitle(lang);
         boolean starts1 = title1.toLowerCase(Locale.ROOT).startsWith(search);
         boolean starts2 = title2.toLowerCase(Locale.ROOT).startsWith(search);
         return starts1 && !starts2 ? -1 : (!starts1 && starts2 ? 1 : title1.compareTo(title2));
      });
   }

   protected void trySearchForQMAW(char typedChar, int keyCode) {
      boolean history = this.isInputEmpty();
      String query = this.inputField.getText().toLowerCase(Locale.ROOT);
      if (!this.inputField.getText().equalsIgnoreCase(this.lastInput)) {
         this.qmawResults.clear();
         this.lastInput = this.inputField.getText();
         LanguageManager lang = Minecraft.getMinecraft().getLanguageManager();

         for (QuickManualAndWiki qmaw : QMAWLoader.sortedPages) {
            if (qmaw.getTitle(lang).toLowerCase(Locale.ROOT).contains(query)) {
               this.qmawResults.add(qmaw.name);
            }
         }
      }

      sortQMAWResults(query, this.qmawResults);
      if (typedChar == '\r' || typedChar == '\n') {
         this.executeQMAW(history);
      }

      if (typedChar == 127 && history) {
         this.deleteQMAWHistoryEntry();
      }

      if (keyCode == 200) {
         this.selectedHist = this.selectedHist < 0
            ? (history ? qmawHistory.size() : Math.min(this.qmawResults.size(), 6)) - 1
            : Math.max(this.selectedHist - 1, -1);
      } else if (keyCode == 208) {
         this.selectedHist = this.selectedHist >= (history ? qmawHistory.size() : this.qmawResults.size()) - 1
            ? -1
            : (this.selectedHist >= 5 ? -1 : this.selectedHist + 1);
      } else {
         this.selectedHist = -1;
      }
   }

   private void executeQMAW(boolean historyMode) {
      this.selectedHistSanityCheck();
      if (this.selectedHist >= 0) {
         String key = new ArrayList<>(historyMode ? qmawHistory : this.qmawResults).get(this.selectedHist);
         QuickManualAndWiki qmaw = QMAWLoader.qmaw.get(key);
         qmawHistory.remove(key);
         qmawHistory.add(0, key);
         if (qmawHistory.size() > 6) {
            qmawHistory.remove(qmawHistory.size() - 1);
         }

         this.inputField.setText(qmaw.getTitle(Minecraft.getMinecraft().getLanguageManager()));
         this.selectedHist = -1;
         Minecraft.getMinecraft().getSoundHandler().playSound(PositionedSoundRecord.func_147674_a(new ResourceLocation("gui.button.press"), 1.0F));
         GuiQMAW screen = new GuiQMAW(qmaw);
         FMLCommonHandler.instance().showGuiScreen(screen);
      }
   }

   private void deleteQMAWHistoryEntry() {
      this.selectedHistSanityCheck();
      if (this.selectedHist >= 0) {
         qmawHistory.remove(this.selectedHist);
      }
   }

   public void drawScreen(int mouseX, int mouseY, float partialTicks) {
      super.drawScreen(mouseX, mouseY, partialTicks);
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      int x = this.startX();
      int y = this.startY();
      int histHeight = (this.fontRendererObj.FONT_HEIGHT + 4) * 6;
      int histStart = y + 30 + this.fontRendererObj.FONT_HEIGHT + 8;
      drawRect(x, y, x + 220, y + 50 + histHeight, -13816531);
      drawRect(x + 2, y + 2, x + 220 - 2, y + 50 - 2 + histHeight, -12763843);
      if (!qmawMode) {
         drawRect(x, histStart - 5, x + 220, histStart - 3, -13816531);
      }

      this.inputField.drawTextBox();
      String headerText = qmawMode ? I18nUtil.resolveKey("gui.calc.qmawResult") : I18nUtil.resolveKey("gui.calc.calculatorResult");
      this.fontRendererObj.drawString(headerText, x + 4, y + 4, -1);
      this.handleScrolling();
      if (qmawMode) {
         this.drawQMAW(mouseX, mouseY, x, y);
      } else {
         this.drawCalc(mouseX, mouseY, x, y);
      }
   }

   private void handleScrolling() {
      if (!Mouse.isButtonDown(0) && !Mouse.isButtonDown(2) && Mouse.next()) {
         int scroll = Mouse.getEventDWheel();
         if (scroll > 0) {
            if (qmawMode) {
               this.selectedHist = this.selectedHist < 0
                  ? (this.isInputEmpty() ? qmawHistory.size() : Math.min(this.qmawResults.size(), 6)) - 1
                  : Math.max(this.selectedHist - 1, -1);
            } else {
               this.selectedHist = this.selectedHist < 0 ? Math.min(calcHistory.size(), 6) - 1 : Math.max(this.selectedHist - 1, -1);
            }
         } else if (scroll < 0) {
            if (qmawMode) {
               this.selectedHist = this.selectedHist >= (this.isInputEmpty() ? qmawHistory.size() : this.qmawResults.size()) - 1
                  ? -1
                  : (this.selectedHist >= 5 ? -1 : this.selectedHist + 1);
            } else {
               this.selectedHist = this.selectedHist >= calcHistory.size() - 1 ? -1 : Math.min(this.selectedHist + 1, calcHistory.size() - 1);
            }
         }
      }
   }

   private void drawCalc(int mouseX, int mouseY, int x, int y) {
      this.fontRendererObj.drawString("=" + this.latestResult, x + 5, y + 32, -1);
      int i = 0;

      for (Tuple.Pair<String, Double> prevInput : calcHistory) {
         int hy = y + 50 + (this.fontRendererObj.FONT_HEIGHT + 1) * i;
         if (i == this.selectedHist) {
            drawRect(x + 4, hy - 1, x + 4 + 220 - 9, hy + this.fontRendererObj.FONT_HEIGHT, -15658735);
         }

         this.fontRendererObj.drawString(prevInput.key + " = " + prevInput.value, x + 5, hy, -1);
         i++;
      }
   }

   private void drawQMAW(int mouseX, int mouseY, int x, int y) {
      LanguageManager lang = Minecraft.getMinecraft().getLanguageManager();
      int i = 0;

      for (String r : this.isInputEmpty() ? qmawHistory : this.qmawResults) {
         if (i > 5) {
            break;
         }

         QuickManualAndWiki qmaw = QMAWLoader.qmaw.get(r);
         int hy = y + 35 + (this.fontRendererObj.FONT_HEIGHT + 7) * i;
         if (i == this.selectedHist) {
            drawRect(x + 4, hy - 3, x + 4 + 220 - 9, hy + this.fontRendererObj.FONT_HEIGHT + 3, -15658735);
         }

         int hover = this.mouseEntrySelected(mouseX, mouseY);
         this.fontRendererObj.drawString(qmaw.getTitle(lang), x + 25, hy, hover == i ? 16776960 : -1);
         ItemStack qmawIcon = qmaw.icon;
         if (qmawIcon != null) {
            GL11.glPushMatrix();
            GL11.glEnable(2929);
            GL11.glEnable(32826);
            Minecraft mc = Minecraft.getMinecraft();
            GL11.glRotated(180.0, 1.0, 0.0, 0.0);
            RenderHelper.enableStandardItemLighting();
            GL11.glRotated(-180.0, 1.0, 0.0, 0.0);
            itemRender.renderItemAndEffectIntoGUI(this.fontRendererObj, mc.renderEngine, qmawIcon, x + 5, hy - 7 + 2);
            itemRender.renderItemOverlayIntoGUI(this.fontRendererObj, mc.renderEngine, qmawIcon, x + 5, hy - 7 + 2, null);
            RenderHelper.disableStandardItemLighting();
            GL11.glDisable(32826);
            GL11.glDisable(2929);
            GL11.glPopMatrix();
         }

         i++;
      }
   }

   private boolean isMouseInSegment(int mouseX, int mouseY) {
      int x = this.startX();
      int y = this.startY();
      return mouseX > x && mouseX < x + 220 && mouseY > y && mouseY < y + 50 + (this.fontRendererObj.FONT_HEIGHT + 4) * 6;
   }

   private int mouseEntrySelected(int mouseX, int mouseY) {
      int entry = -1;
      if (this.isMouseInSegment(mouseX, mouseY)) {
         int x = this.startX();
         int y = this.startY();

         for (int i = 0; i < 6; i++) {
            int hy = qmawMode ? y + 35 + (this.fontRendererObj.FONT_HEIGHT + 7) * i : y + 50 + (this.fontRendererObj.FONT_HEIGHT + 1) * i;
            if (qmawMode) {
               if (mouseX > x + 4 && mouseY > hy - 3 && mouseX < x + 4 + 220 - 9 && mouseY < hy + this.fontRendererObj.FONT_HEIGHT + 3) {
                  entry = i;
                  break;
               }
            } else if (mouseX > x + 4 && mouseY > hy - 1 && mouseX < x + 4 + 220 - 9 && mouseY < hy + this.fontRendererObj.FONT_HEIGHT) {
               entry = i;
               break;
            }
         }
      }

      boolean history = this.isInputEmpty();
      if (entry >= (qmawMode ? (history ? qmawHistory.size() : this.qmawResults.size()) : calcHistory.size())) {
         entry = -1;
      }

      return entry;
   }

   protected void mouseClicked(int mouseX, int mouseY, int key) {
      super.mouseClicked(mouseX, mouseY, key);
      if (this.isMouseInSegment(mouseX, mouseY)) {
         if ((this.selectedHist = this.mouseEntrySelected(mouseX, mouseY)) >= 0) {
            if (qmawMode) {
               if (key == 0) {
                  this.executeQMAW(this.isInputEmpty());
               } else if (key == 2 && this.isInputEmpty()) {
                  this.deleteQMAWHistoryEntry();
               }
            } else if (key == 0) {
               this.handleCalculator('\n', 0);
            } else if (key == 2) {
               this.deleteCalcHistoryEntry();
            }
         }
      }
   }

   private void selectedHistSanityCheck() {
      this.selectedHist = MathHelper.clamp_int(
         this.selectedHist, -1, (qmawMode ? (this.isInputEmpty() ? qmawHistory.size() : this.qmawResults.size()) : calcHistory.size()) - 1
      );
   }
}

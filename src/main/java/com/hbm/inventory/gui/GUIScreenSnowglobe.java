package com.hbm.inventory.gui;

import com.hbm.blocks.generic.BlockSnowglobe;
import com.hbm.util.i18n.I18nUtil;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class GUIScreenSnowglobe extends GuiScreen {
   BlockSnowglobe.TileEntitySnowglobe snowglobe;

   public GUIScreenSnowglobe(BlockSnowglobe.TileEntitySnowglobe bobble) {
      this.snowglobe = bobble;
   }

   public void initGui() {
      this.mc.getSoundHandler().playSound(PositionedSoundRecord.func_147674_a(new ResourceLocation("hbm:block.bobble"), 1.0F));
   }

   public void drawScreen(int mouseX, int mouseY, float f) {
      this.drawDefaultBackground();
      GL11.glDisable(2896);
      GL11.glEnable(3042);
      GL11.glDisable(3008);
      OpenGlHelper.glBlendFunc(770, 771, 1, 0);
      GL11.glDisable(3553);
      double sizeX = 300.0;
      double sizeY = 150.0;
      double left = (this.width - sizeX) / 2.0;
      double top = (this.height - sizeY) / 2.0;
      Tessellator tess = Tessellator.instance;
      tess.startDrawingQuads();
      tess.setColorRGBA_F(0.0F, 0.2F, 0.0F, 0.8F);
      tess.addVertex(left + sizeX, top, this.zLevel);
      tess.addVertex(left, top, this.zLevel);
      tess.addVertex(left, top + sizeY, this.zLevel);
      tess.addVertex(left + sizeX, top + sizeY, this.zLevel);
      tess.draw();
      GL11.glEnable(3553);
      GL11.glEnable(3008);
      GL11.glDisable(3042);
      int nextLevel = (int)top + 10;
      String bobbleTitle = "Nuclear Tech Commemorative Snowglobe";
      this.fontRendererObj
         .drawStringWithShadow(bobbleTitle, (int)(left + sizeX / 2.0 - this.fontRendererObj.getStringWidth(bobbleTitle) / 2), nextLevel, 65280);
      nextLevel += 10;
      String bobbleName = this.snowglobe.type.label;
      this.fontRendererObj.drawStringWithShadow(bobbleName, (int)(left + sizeX / 2.0 - this.fontRendererObj.getStringWidth(bobbleName) / 2), nextLevel, 39168);
      nextLevel += 20;
      if (this.snowglobe.type.inscription != null) {
         String title = "On the bottom is the following inscription:";
         this.fontRendererObj.drawStringWithShadow(title, (int)(left + sizeX / 2.0 - this.fontRendererObj.getStringWidth(title) / 2), nextLevel, 65280);
         nextLevel += 10;

         for (String text : I18nUtil.autoBreakWithParagraphs(this.fontRendererObj, this.snowglobe.type.inscription, 280)) {
            this.fontRendererObj.drawStringWithShadow(text, (int)(left + sizeX / 2.0 - this.fontRendererObj.getStringWidth(text) / 2), nextLevel, 39168);
            nextLevel += 10;
         }

         nextLevel += 10;
      }

      GL11.glEnable(2896);
   }

   protected void keyTyped(char c, int key) {
      if (key == 1 || key == this.mc.gameSettings.keyBindInventory.getKeyCode()) {
         this.mc.thePlayer.closeScreen();
      }
   }

   public boolean doesGuiPauseGame() {
      return false;
   }
}

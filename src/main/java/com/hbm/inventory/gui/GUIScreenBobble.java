package com.hbm.inventory.gui;

import com.hbm.blocks.generic.BlockBobble;
import com.hbm.util.Tuple;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class GUIScreenBobble extends GuiScreen {
   BlockBobble.TileEntityBobble bobble;

   public GUIScreenBobble(BlockBobble.TileEntityBobble bobble) {
      this.bobble = bobble;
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
      String bobbleTitle = "Nuclear Tech Commemorative Bobblehead";
      this.fontRendererObj
         .drawStringWithShadow(bobbleTitle, (int)(left + sizeX / 2.0 - this.fontRendererObj.getStringWidth(bobbleTitle) / 2), nextLevel, 65280);
      nextLevel += 10;
      String bobbleName = this.bobble.type.name;
      if (this.bobble.type == BlockBobble.BobbleType.MELLOW) {
         bobbleName = this.anagramIt(bobbleName, "GEORGEWILLIAMPATON");
      }

      this.fontRendererObj.drawStringWithShadow(bobbleName, (int)(left + sizeX / 2.0 - this.fontRendererObj.getStringWidth(bobbleName) / 2), nextLevel, 39168);
      nextLevel += 20;
      if (this.bobble.type.contribution != null) {
         String title = "Has contributed";
         this.fontRendererObj.drawStringWithShadow(title, (int)(left + sizeX / 2.0 - this.fontRendererObj.getStringWidth(title) / 2), nextLevel, 65280);
         nextLevel += 10;
         String[] list = this.bobble.type.contribution.split("\\$");

         for (String text : list) {
            this.fontRendererObj.drawStringWithShadow(text, (int)(left + sizeX / 2.0 - this.fontRendererObj.getStringWidth(text) / 2), nextLevel, 39168);
            nextLevel += 10;
         }

         nextLevel += 10;
      }

      if (this.bobble.type.inscription != null) {
         String title = "On the bottom is the following inscription:";
         this.fontRendererObj.drawStringWithShadow(title, (int)(left + sizeX / 2.0 - this.fontRendererObj.getStringWidth(title) / 2), nextLevel, 65280);
         nextLevel += 10;
         String[] list = this.bobble.type.inscription.split("\\$");

         for (String text : list) {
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

   private String anagramIt(String from, String to) {
      double t = Math.sin(System.currentTimeMillis() / 1500.0) * 0.75 + 0.5;
      char[] lettersFrom = from.toCharArray();
      char[] lettersTo = to.toCharArray();
      boolean[] hasPairedLetter = new boolean[lettersFrom.length];
      List<Tuple.Pair<Double, Character>> letterTargets = new ArrayList<>();

      for (int i = 0; i < lettersFrom.length; i++) {
         char letterFrom = lettersFrom[i];

         for (int o = 0; o < lettersTo.length; o++) {
            char letterTo = lettersTo[o];
            if (letterFrom == letterTo && !hasPairedLetter[o]) {
               double v = this.lerp(i, o, t);
               letterTargets.add(new Tuple.Pair<>(v, lettersFrom[i]));
               hasPairedLetter[o] = true;
               break;
            }
         }
      }

      for (int i = 0; i < letterTargets.size(); i++) {
         for (int j = i + 1; j < letterTargets.size(); j++) {
            if ((Double)letterTargets.get(i).key > (Double)letterTargets.get(j).key) {
               Tuple.Pair<Double, Character> temp = letterTargets.get(i);
               letterTargets.set(i, letterTargets.get(j));
               letterTargets.set(j, temp);
            }
         }
      }

      String anagrammedText = "";

      for (Tuple.Pair<Double, Character> in : letterTargets) {
         anagrammedText = anagrammedText + in.value;
      }

      return anagrammedText;
   }

   private double lerp(double a, double b, double t) {
      t = Math.max(Math.min(t, 1.0), 0.0);
      return a * (1.0 - t) + b * t;
   }
}

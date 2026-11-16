package com.hbm.inventory.gui;

import com.hbm.items.ModItems;
import com.hbm.items.special.ItemHolotapeImage;
import com.hbm.util.EnumUtil;
import com.hbm.util.i18n.I18nUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class GUIScreenHolotape extends GuiScreen {
   ItemHolotapeImage.EnumHoloImage holo;

   public void initGui() {
      this.mc.getSoundHandler().playSound(PositionedSoundRecord.func_147674_a(new ResourceLocation("hbm:block.bobble"), 1.0F));
      ItemStack stack = Minecraft.getMinecraft().thePlayer.getHeldItem();
      if (stack != null && stack.getItem() == ModItems.holotape_image) {
         this.holo = EnumUtil.grabEnumSafely(ItemHolotapeImage.EnumHoloImage.class, stack.getItemDamage());
      } else {
         this.mc.thePlayer.closeScreen();
      }
   }

   public void drawScreen(int mouseX, int mouseY, float f) {
      if (this.holo != null) {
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
         int nextLevel = (int)top + 30;
         if (this.holo.getText() != null) {
            for (String text : I18nUtil.autoBreak(this.fontRendererObj, this.holo.getText(), 275)) {
               this.fontRendererObj.drawStringWithShadow(text, (int)(left + sizeX / 2.0 - this.fontRendererObj.getStringWidth(text) / 2), nextLevel, 39168);
               nextLevel += 10;
            }

            nextLevel += 10;
         }

         GL11.glEnable(2896);
      }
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

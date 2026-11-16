package com.hbm.inventory.gui;

import com.hbm.util.i18n.I18nUtil;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class GUIBookLore extends GuiScreen {
   private static ResourceLocation texture = new ResourceLocation("hbm:textures/gui/book/book_lore.png");
   protected int guiLeft;
   protected int guiTop;
   protected static int sizeX = 272;
   protected static int sizeY = 182;
   protected String key;
   protected NBTTagCompound tag;
   protected int color;
   protected int page;
   protected int maxPage;

   public GUIBookLore(EntityPlayer player) {
      ItemStack stack = player.getHeldItem();
      if (stack.hasTagCompound()) {
         this.tag = stack.getTagCompound();
         this.key = this.tag.getString("k");
         if (!this.key.isEmpty()) {
            this.color = this.tag.getInteger("cov_col");
            if (this.color <= 0) {
               this.color = 3158064;
            }

            this.maxPage = (int)Math.ceil(this.tag.getInteger("p") / 2.0) - 1;
         }
      }
   }

   public void initGui() {
      if (this.key == null || this.key.isEmpty()) {
         this.mc.thePlayer.closeScreen();
      }

      this.guiLeft = (this.width - sizeX) / 2;
      this.guiTop = (this.height - sizeY) / 2;
   }

   public void drawScreen(int i, int j, float f) {
      this.drawDefaultBackground();
      this.drawGuiContainerBackgroundLayer(f, i, j);
      GL11.glDisable(2896);
      this.drawGuiContainerForegroundLayer(i, j);
      GL11.glEnable(2896);
   }

   protected void drawGuiContainerBackgroundLayer(float f, int i, int j) {
      Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
      float r = (this.color >> 16 & 0xFF) / 255.0F;
      float g = (this.color >> 8 & 0xFF) / 255.0F;
      float b = (this.color & 0xFF) / 255.0F;
      GL11.glColor4f(r, g, b, 1.0F);
      func_146110_a(this.guiLeft, this.guiTop, 0.0F, 0.0F, sizeX, sizeY, 512.0F, 512.0F);
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      func_146110_a(this.guiLeft + 7, this.guiTop + 7, 0.0F, 182.0F, 258, 165, 512.0F, 512.0F);
      boolean overY = j >= this.guiTop + 155 && j < this.guiTop + 165;
      if (this.page > 0) {
         if (overY && i >= this.guiLeft + 24 && i <= this.guiLeft + 42) {
            func_146110_a(this.guiLeft + 24, this.guiTop + 155, 295.0F, 13.0F, 18, 10, 512.0F, 512.0F);
         } else {
            func_146110_a(this.guiLeft + 24, this.guiTop + 155, 272.0F, 13.0F, 18, 10, 512.0F, 512.0F);
         }
      }

      if (this.page < this.maxPage) {
         if (overY && i >= this.guiLeft + 230 && i <= this.guiLeft + 248) {
            func_146110_a(this.guiLeft + 230, this.guiTop + 155, 295.0F, 0.0F, 18, 10, 512.0F, 512.0F);
         } else {
            func_146110_a(this.guiLeft + 230, this.guiTop + 155, 272.0F, 0.0F, 18, 10, 512.0F, 512.0F);
         }
      }
   }

   protected void drawGuiContainerForegroundLayer(int x, int y) {
      String k = "book_lore." + this.key + ".page.";

      for (int i = 0; i < 2; i++) {
         int defacto = this.page * 2 + i;
         if (defacto < this.tag.getInteger("p")) {
            NBTTagCompound argTag = this.tag.getCompoundTag("p" + defacto);
            String text;
            if (argTag.hasNoTags()) {
               text = I18nUtil.resolveKey(k + defacto);
            } else {
               List<String> args = new ArrayList<>();
               int index = 1;

               for (String arg = argTag.getString("a1"); !arg.isEmpty(); arg = argTag.getString("a" + ++index)) {
                  args.add(arg);
               }

               text = I18nUtil.resolveKey(k + defacto, args.toArray());
            }

            float scale = 1.0F;
            int width = 100;
            int widthScaled = (int)(width * scale);
            List<String> lines = new ArrayList<>();
            String[] words = text.split(" ");
            lines.add(words[0]);
            int indent = this.fontRendererObj.getStringWidth(words[0]);

            for (int w = 1; w < words.length; w++) {
               if (words[w].equals("$")) {
                  if (w + 1 < words.length && !words[w + 1].equals("$")) {
                     lines.add(words[++w]);
                     indent = this.fontRendererObj.getStringWidth(words[w]);
                  } else {
                     lines.add("");
                  }
               } else {
                  indent += this.fontRendererObj.getStringWidth(" " + words[w]);
                  if (indent <= widthScaled) {
                     String last = lines.get(lines.size() - 1);
                     lines.set(lines.size() - 1, last + " " + words[w]);
                  } else {
                     lines.add(words[w]);
                     indent = this.fontRendererObj.getStringWidth(words[w]);
                  }
               }
            }

            GL11.glPushMatrix();
            GL11.glScalef(1.0F / scale, 1.0F / scale, 1.0F);

            for (int l = 0; l < lines.size(); l++) {
               this.fontRendererObj.drawString(lines.get(l), (int)((this.guiLeft + 20 + i * 130) * scale), (int)((this.guiTop + 20) * scale + 9 * l), 986895);
            }

            GL11.glPopMatrix();
         }
      }
   }

   protected void mouseClicked(int i, int j, int k) {
      if (j >= this.guiTop + 155 && j < this.guiTop + 165) {
         if (this.page > 0 && i >= this.guiLeft + 24 && i <= this.guiLeft + 42) {
            this.page--;
            this.mc.getSoundHandler().playSound(PositionedSoundRecord.func_147674_a(new ResourceLocation("gui.button.press"), 1.0F));
         }

         if (this.page < this.maxPage && i >= this.guiLeft + 230 && i <= this.guiLeft + 248) {
            this.page++;
            this.mc.getSoundHandler().playSound(PositionedSoundRecord.func_147674_a(new ResourceLocation("gui.button.press"), 1.0F));
         }
      }
   }

   protected void keyTyped(char c, int key) {
      if (key == 1 || key == this.mc.gameSettings.keyBindInventory.getKeyCode()) {
         this.mc.thePlayer.closeScreen();
      }
   }
}

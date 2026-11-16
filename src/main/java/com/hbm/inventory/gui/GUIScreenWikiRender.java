package com.hbm.inventory.gui;

import com.hbm.main.MainRegistry;
import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.Buffer;
import java.nio.IntBuffer;
import java.util.function.Function;
import javax.imageio.ImageIO;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.texture.TextureUtil;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;

public class GUIScreenWikiRender extends GuiScreen {
   protected static final ResourceLocation texture = new ResourceLocation("hbm:textures/gui/nei/gui_nei.png");
   protected ItemStack[] preview;
   protected int index = 0;
   protected int scale = 1;
   protected String saveLocation = "wiki-screenshots";
   protected String prefix = "";
   protected Function<ItemStack, String> getStackName = stack -> stack.getDisplayName();
   private static IntBuffer pixelBuffer;
   private static int[] pixelValues;

   public GUIScreenWikiRender(ItemStack[] stacks, String prefix, String directory, int scale) {
      this.preview = stacks;
      this.prefix = prefix;
      this.saveLocation = directory;
      this.scale = scale;
   }

   public GUIScreenWikiRender(ItemStack[] stacks, String prefix, String directory, int scale, Function<ItemStack, String> getStackName) {
      this(stacks, prefix, directory, scale);
      this.getStackName = getStackName;
   }

   public void drawScreen(int mouseX, int mouseY, float f) {
      GuiScreen.drawRect(0, 0, this.width, this.height, -65281);
      if (this.index >= this.preview.length) {
         this.mc.thePlayer.closeScreen();
      } else {
         GL11.glDisable(2896);
         this.drawGuiContainerForegroundLayer(this.preview[this.index]);
         GL11.glEnable(2896);
         ScaledResolution res = new ScaledResolution(this.mc, this.mc.displayWidth, this.mc.displayHeight);
         int zoom = this.scale * res.getScaleFactor();

         try {
            String slotName = this.getStackName.apply(this.preview[this.index]).replaceAll("\u00a7.", "").replaceAll("[^\\w ().-]+", "");
            if (!slotName.endsWith(".name")) {
               saveScreenshot(Minecraft.getMinecraft().mcDataDir, this.saveLocation, this.prefix + slotName + ".png", zoom, zoom, zoom * 16, zoom * 16, -65281);
            }
         } catch (Exception var7) {
         }

         this.index++;
      }
   }

   protected void drawGuiContainerForegroundLayer(ItemStack preview) {
      if (preview != null) {
         GL11.glPushMatrix();
         RenderHelper.enableGUIStandardItemLighting();
         OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240.0F, 240.0F);
         GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
         GL11.glEnable(32826);
         GL11.glEnable(2896);
         GL11.glEnable(2929);
         GL11.glScaled(this.scale, this.scale, this.scale);
         ScaledResolution res = new ScaledResolution(this.mc, this.mc.displayWidth, this.mc.displayHeight);
         GL11.glTranslated(9.0, res.getScaledHeight_double() / this.scale - 9.0, -200.0);
         this.zLevel = 200.0F;
         itemRender.zLevel = 200.0F;
         GL11.glEnable(2929);
         itemRender.renderItemAndEffectIntoGUI(this.fontRendererObj, this.mc.getTextureManager(), preview, -8, -8);
         itemRender.renderItemOverlayIntoGUI(this.fontRendererObj, this.mc.getTextureManager(), preview, -8, -8, null);
         itemRender.zLevel = 0.0F;
         this.zLevel = 0.0F;
         GL11.glPopMatrix();
      }
   }

   public static void saveScreenshot(File dataDir, String ssDir, String fileName, int x, int y, int width, int height, int transparentColor) {
      try {
         File screenshotDirectory = new File(dataDir, ssDir);
         screenshotDirectory.mkdir();
         int bufferSize = width * height;
         if (pixelBuffer == null || pixelBuffer.capacity() < bufferSize) {
            pixelBuffer = BufferUtils.createIntBuffer(bufferSize);
            pixelValues = new int[bufferSize];
         }

         GL11.glPixelStorei(3333, 1);
         GL11.glPixelStorei(3317, 1);
         ((Buffer)pixelBuffer).clear();
         GL11.glReadPixels(x, y, width, height, 32993, 33639, pixelBuffer);
         pixelBuffer.get(pixelValues);
         TextureUtil.func_147953_a(pixelValues, width, height);
         BufferedImage imageBuffer = new BufferedImage(width, height, 2);
         imageBuffer.setRGB(0, 0, width, height, pixelValues, 0, width);
         if (transparentColor != 0) {
            for (int iy = 0; iy < imageBuffer.getHeight(); iy++) {
               for (int ix = 0; ix < imageBuffer.getWidth(); ix++) {
                  if (imageBuffer.getRGB(ix, iy) == transparentColor) {
                     imageBuffer.setRGB(ix, iy, 0);
                  }
               }
            }
         }

         if (fileName == null) {
            throw new IllegalArgumentException("fileName must not be null");
         }

         File imageFile = new File(screenshotDirectory, fileName);
         ImageIO.write(imageBuffer, "png", imageFile);
      } catch (Exception var13) {
         MainRegistry.logger.warn("Failed to save NTM screenshot", var13);
      }
   }
}

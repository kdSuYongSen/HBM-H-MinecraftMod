package com.hbm.render.util;

import com.hbm.main.ResourceManager;
import com.hbm.render.loader.HmfController;
import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureManager;
import org.lwjgl.opengl.GL11;

public class TomPronter {
   public static void prontTom() {
      GL11.glPushMatrix();
      GL11.glDisable(2884);
      GL11.glDisable(2896);
      GL11.glScalef(100.0F, 100.0F, 100.0F);
      TextureManager tex = Minecraft.getMinecraft().getTextureManager();
      tex.bindTexture(ResourceManager.tom_main_tex);
      ResourceManager.tom_main.renderAll();
      HmfController.setMod(50000.0, 2500.0);
      GL11.glEnable(3042);
      GL11.glBlendFunc(770, 1);
      GL11.glDisable(3008);
      float rot = (float)(-System.currentTimeMillis() / 10L % 360L);
      GL11.glScalef(0.8F, 5.0F, 0.8F);
      Random rand = new Random(0L);

      for (int i = 0; i < 20; i++) {
         tex.bindTexture(ResourceManager.tom_flame_tex);
         int r = rand.nextInt(90);
         GL11.glRotatef(rot + r, 0.0F, 1.0F, 0.0F);
         ResourceManager.tom_flame.renderAll();
         GL11.glRotatef(rot, 0.0F, -1.0F, 0.0F);
         GL11.glScalef(-1.015F, 0.9F, 1.015F);
      }

      GL11.glDisable(3042);
      GL11.glEnable(3008);
      GL11.glEnable(2884);
      GL11.glEnable(2896);
      HmfController.resetMod();
      GL11.glPopMatrix();
   }
}

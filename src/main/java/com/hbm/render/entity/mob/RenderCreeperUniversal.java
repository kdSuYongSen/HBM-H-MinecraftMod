package com.hbm.render.entity.mob;

import net.minecraft.client.renderer.entity.RenderCreeper;
import net.minecraft.entity.monster.EntityCreeper;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class RenderCreeperUniversal extends RenderCreeper {
   private final ResourceLocation creeperTextures;
   private final ResourceLocation armoredCreeperTextures;
   private float swellMod = 1.0F;

   public RenderCreeperUniversal(String texture, String overlay) {
      this.creeperTextures = new ResourceLocation(texture);
      this.armoredCreeperTextures = new ResourceLocation(overlay);
   }

   public RenderCreeperUniversal setSwellMod(float mod) {
      this.swellMod = mod;
      return this;
   }

   protected void preRenderCallback(EntityCreeper creeper, float interp) {
      float swell = creeper.getCreeperFlashIntensity(interp);
      float flash = 1.0F + MathHelper.sin(swell * 100.0F) * swell * 0.01F;
      if (swell < 0.0F) {
         swell = 0.0F;
      }

      if (swell > 1.0F) {
         swell = 1.0F;
      }

      swell *= swell;
      swell *= swell;
      swell *= this.swellMod;
      float scaleHorizontal = (1.0F + swell * 0.4F) * flash;
      float scaleVertical = (1.0F + swell * 0.1F) / flash;
      GL11.glScalef(scaleHorizontal, scaleVertical, scaleHorizontal);
   }

   protected int shouldRenderPass(EntityCreeper creeper, int pass, float interp) {
      if (creeper.getPowered()) {
         if (creeper.isInvisible()) {
            GL11.glDepthMask(false);
         } else {
            GL11.glDepthMask(true);
         }

         if (pass == 1) {
            float time = creeper.ticksExisted + interp;
            this.bindTexture(this.armoredCreeperTextures);
            GL11.glMatrixMode(5890);
            GL11.glLoadIdentity();
            float x = time * 0.01F;
            float y = time * 0.01F;
            GL11.glTranslatef(x, y, 0.0F);
            this.setRenderPassModel(this.creeperModel);
            GL11.glMatrixMode(5888);
            GL11.glEnable(3042);
            float flashColor = 0.5F;
            GL11.glColor4f(flashColor, flashColor, flashColor, 1.0F);
            GL11.glDisable(2896);
            GL11.glBlendFunc(1, 1);
            return 1;
         }

         if (pass == 2) {
            GL11.glMatrixMode(5890);
            GL11.glLoadIdentity();
            GL11.glMatrixMode(5888);
            GL11.glEnable(2896);
            GL11.glDisable(3042);
         }
      }

      return -1;
   }

   protected ResourceLocation getEntityTexture(EntityCreeper p_110775_1_) {
      return this.creeperTextures;
   }
}

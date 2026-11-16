package com.hbm.render.entity.effect;

import net.minecraft.client.renderer.Tessellator;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class RenderQuasar extends RenderBlackHole {
   protected ResourceLocation quasar = new ResourceLocation("hbm", "textures/entity/bholeD.png");

   @Override
   public void doRender(Entity entity, double p_76986_2_, double p_76986_4_, double p_76986_6_, float p_76986_8_, float interp) {
      GL11.glPushMatrix();
      GL11.glTranslatef((float)p_76986_2_, (float)p_76986_4_, (float)p_76986_6_);
      GL11.glDisable(2896);
      GL11.glDisable(2884);
      float size = entity.getDataWatcher().getWatchableObjectFloat(16);
      GL11.glScalef(size, size, size);
      this.bindTexture(this.hole);
      this.blastModel.renderAll();
      this.renderDisc(entity, interp);
      this.renderJets(entity, interp);
      GL11.glEnable(2884);
      GL11.glEnable(2896);
      GL11.glPopMatrix();
   }

   @Override
   protected ResourceLocation discTex() {
      return this.quasar;
   }

   @Override
   protected void setColorFromIteration(Tessellator tess, int iteration, float alpha) {
      float r = 1.0F;
      float g = (float)Math.pow(iteration / 15.0F, 2.0);
      float b = (float)Math.pow(iteration / 15.0F, 2.0);
      tess.setColorRGBA_F(r, g, b, alpha);
   }

   @Override
   protected int steps() {
      return 15;
   }

   @Override
   protected ResourceLocation getEntityTexture(Entity entity) {
      return super.getEntityTexture(entity);
   }
}

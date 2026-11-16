package com.hbm.render.entity.projectile;

import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class RenderMeteor extends Render {
   public void doRender(Entity meteor, double x, double y, double z, float p_76986_8_, float interp) {
      GL11.glPushMatrix();
      GL11.glTranslated(x, y, z);
      GL11.glScalef(1.0F, 1.0F, 1.0F);
      GL11.glRotatef(180.0F, 1.0F, 0.0F, 0.0F);
      GL11.glRotatef((meteor.ticksExisted % 360 + interp) * 10.0F, 1.0F, 1.0F, 1.0F);
      GL11.glDisable(2884);
      GL11.glDisable(2896);
      GL11.glScalef(5.0F, 5.0F, 5.0F);
      this.renderBlock(this.getEntityTexture(meteor), 0.0, 0.0, 0.0);
      GL11.glEnable(2896);
      GL11.glEnable(2884);
      GL11.glPopMatrix();
   }

   public void renderBlock(ResourceLocation loc1, double x, double y, double z) {
      GL11.glPushMatrix();
      GL11.glTranslated(x, y, z);
      GL11.glRotatef(180.0F, 0.0F, 0.0F, 1.0F);
      Tessellator tesseract = Tessellator.instance;
      this.bindTexture(loc1);
      tesseract.startDrawingQuads();
      tesseract.addVertexWithUV(-0.5, -0.5, -0.5, 1.0, 0.0);
      tesseract.addVertexWithUV(0.5, -0.5, -0.5, 0.0, 0.0);
      tesseract.addVertexWithUV(0.5, 0.5, -0.5, 0.0, 1.0);
      tesseract.addVertexWithUV(-0.5, 0.5, -0.5, 1.0, 1.0);
      tesseract.addVertexWithUV(-0.5, -0.5, 0.5, 1.0, 0.0);
      tesseract.addVertexWithUV(-0.5, -0.5, -0.5, 0.0, 0.0);
      tesseract.addVertexWithUV(-0.5, 0.5, -0.5, 0.0, 1.0);
      tesseract.addVertexWithUV(-0.5, 0.5, 0.5, 1.0, 1.0);
      tesseract.addVertexWithUV(0.5, -0.5, 0.5, 1.0, 0.0);
      tesseract.addVertexWithUV(-0.5, -0.5, 0.5, 0.0, 0.0);
      tesseract.addVertexWithUV(-0.5, 0.5, 0.5, 0.0, 1.0);
      tesseract.addVertexWithUV(0.5, 0.5, 0.5, 1.0, 1.0);
      tesseract.addVertexWithUV(0.5, -0.5, -0.5, 1.0, 0.0);
      tesseract.addVertexWithUV(0.5, -0.5, 0.5, 0.0, 0.0);
      tesseract.addVertexWithUV(0.5, 0.5, 0.5, 0.0, 1.0);
      tesseract.addVertexWithUV(0.5, 0.5, -0.5, 1.0, 1.0);
      tesseract.addVertexWithUV(-0.5, -0.5, 0.5, 1.0, 0.0);
      tesseract.addVertexWithUV(0.5, -0.5, 0.5, 0.0, 0.0);
      tesseract.addVertexWithUV(0.5, -0.5, -0.5, 0.0, 1.0);
      tesseract.addVertexWithUV(-0.5, -0.5, -0.5, 1.0, 1.0);
      tesseract.addVertexWithUV(0.5, 0.5, 0.5, 1.0, 0.0);
      tesseract.addVertexWithUV(-0.5, 0.5, 0.5, 0.0, 0.0);
      tesseract.addVertexWithUV(-0.5, 0.5, -0.5, 0.0, 1.0);
      tesseract.addVertexWithUV(0.5, 0.5, -0.5, 1.0, 1.0);
      tesseract.draw();
      GL11.glPopMatrix();
   }

   protected ResourceLocation getEntityTexture(Entity p_110775_1_) {
      return new ResourceLocation("hbm:textures/blocks/block_meteor_molten.png");
   }
}

package com.hbm.render.entity.effect;

import com.hbm.entity.effect.EntityRagingVortex;
import com.hbm.entity.effect.EntityVortex;
import java.util.Random;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Vec3;
import net.minecraftforge.client.model.AdvancedModelLoader;
import net.minecraftforge.client.model.IModelCustom;
import org.lwjgl.opengl.GL11;

public class RenderBlackHole extends Render {
   protected static final ResourceLocation objTesterModelRL = new ResourceLocation("hbm", "models/Sphere.obj");
   protected IModelCustom blastModel;
   protected ResourceLocation hole = new ResourceLocation("hbm", "textures/models/BlackHole.png");
   protected ResourceLocation swirl = new ResourceLocation("hbm", "textures/entity/bhole.png");
   protected ResourceLocation disc = new ResourceLocation("hbm", "textures/entity/bholeDisc.png");

   public RenderBlackHole() {
      this.blastModel = AdvancedModelLoader.loadModel(objTesterModelRL);
   }

   public void doRender(Entity entity, double p_76986_2_, double p_76986_4_, double p_76986_6_, float p_76986_8_, float interp) {
      GL11.glPushMatrix();
      GL11.glTranslatef((float)p_76986_2_, (float)p_76986_4_, (float)p_76986_6_);
      GL11.glDisable(2896);
      GL11.glDisable(2884);
      float size = entity.getDataWatcher().getWatchableObjectFloat(16);
      GL11.glScalef(size, size, size);
      this.bindTexture(this.hole);
      this.blastModel.renderAll();
      if (entity instanceof EntityVortex) {
         this.renderSwirl(entity, interp);
      } else if (entity instanceof EntityRagingVortex) {
         this.renderSwirl(entity, interp);
         this.renderJets(entity, interp);
      } else {
         this.renderDisc(entity, interp);
         this.renderJets(entity, interp);
      }

      GL11.glEnable(2884);
      GL11.glEnable(2896);
      GL11.glPopMatrix();
   }

   protected ResourceLocation discTex() {
      return this.disc;
   }

   protected void renderDisc(Entity entity, float interp) {
      float glow = 0.75F;
      this.bindTexture(this.discTex());
      GL11.glPushMatrix();
      GL11.glRotatef(entity.getEntityId() % 90 - 45, 1.0F, 0.0F, 0.0F);
      GL11.glRotatef(entity.getEntityId() % 360, 0.0F, 1.0F, 0.0F);
      GL11.glShadeModel(7425);
      GL11.glEnable(3042);
      GL11.glDisable(3008);
      GL11.glDepthMask(false);
      GL11.glAlphaFunc(518, 0.0F);
      OpenGlHelper.glBlendFunc(770, 771, 1, 0);
      Tessellator tess = Tessellator.instance;
      int count = 16;
      Vec3 vec = Vec3.createVectorHelper(1.0, 0.0, 0.0);

      for (int k = 0; k < this.steps(); k++) {
         GL11.glPushMatrix();
         GL11.glRotatef((entity.ticksExisted + interp % 360.0F) * -((float)Math.pow(k + 1, 1.25)), 0.0F, 1.0F, 0.0F);
         OpenGlHelper.glBlendFunc(770, 771, 1, 0);
         double s = 3.0 - k * 0.175;

         for (int j = 0; j < 2; j++) {
            tess.startDrawingQuads();

            for (int i = 0; i < count; i++) {
               if (j == 0) {
                  this.setColorFromIteration(tess, k, 1.0F);
               } else {
                  tess.setColorRGBA_F(1.0F, 1.0F, 1.0F, glow);
               }

               tess.addVertexWithUV(vec.xCoord * s, 0.0, vec.zCoord * s, 0.5 + vec.xCoord * 0.25, 0.5 + vec.zCoord * 0.25);
               this.setColorFromIteration(tess, k, 0.0F);
               tess.addVertexWithUV(vec.xCoord * s * 2.0, 0.0, vec.zCoord * s * 2.0, 0.5 + vec.xCoord * 0.5, 0.5 + vec.zCoord * 0.5);
               vec.rotateAroundY((float)((Math.PI * 2) / count));
               this.setColorFromIteration(tess, k, 0.0F);
               tess.addVertexWithUV(vec.xCoord * s * 2.0, 0.0, vec.zCoord * s * 2.0, 0.5 + vec.xCoord * 0.5, 0.5 + vec.zCoord * 0.5);
               if (j == 0) {
                  this.setColorFromIteration(tess, k, 1.0F);
               } else {
                  tess.setColorRGBA_F(1.0F, 1.0F, 1.0F, glow);
               }

               tess.addVertexWithUV(vec.xCoord * s, 0.0, vec.zCoord * s, 0.5 + vec.xCoord * 0.25, 0.5 + vec.zCoord * 0.25);
            }

            tess.draw();
            GL11.glBlendFunc(770, 1);
         }

         GL11.glPopMatrix();
      }

      GL11.glShadeModel(7424);
      GL11.glDisable(3042);
      GL11.glAlphaFunc(516, 0.1F);
      GL11.glDepthMask(true);
      GL11.glEnable(3008);
      GL11.glPopMatrix();
   }

   protected int steps() {
      return 15;
   }

   protected void setColorFromIteration(Tessellator tess, int iteration, float alpha) {
      if (iteration < 5) {
         float g = 0.125F + iteration * 0.1F;
         tess.setColorRGBA_F(1.0F, g, 0.0F, alpha);
      } else if (iteration == 5) {
         tess.setColorRGBA_F(1.0F, 1.0F, 0.0F, alpha);
      } else {
         if (iteration > 5) {
            int i = iteration - 6;
            float r = 1.0F - i * 0.11111111F;
            float g = 1.0F - i * 0.11111111F;
            float b = i * 0.2F;
            tess.setColorRGBA_F(r, g, b, alpha);
         }
      }
   }

   protected void renderSwirl(Entity entity, float interp) {
      float glow = 0.75F;
      if (entity instanceof EntityRagingVortex) {
         glow = 0.25F;
      }

      this.bindTexture(this.swirl);
      GL11.glPushMatrix();
      GL11.glRotatef(entity.getEntityId() % 90 - 45, 1.0F, 0.0F, 0.0F);
      GL11.glRotatef(entity.getEntityId() % 360, 0.0F, 1.0F, 0.0F);
      GL11.glRotatef((entity.ticksExisted + interp % 360.0F) * -5.0F, 0.0F, 1.0F, 0.0F);
      GL11.glShadeModel(7425);
      GL11.glEnable(3042);
      GL11.glDisable(3008);
      GL11.glDepthMask(false);
      GL11.glAlphaFunc(518, 0.0F);
      OpenGlHelper.glBlendFunc(770, 771, 1, 0);
      Vec3 vec = Vec3.createVectorHelper(1.0, 0.0, 0.0);
      Tessellator tess = Tessellator.instance;
      double s = 3.0;
      int count = 16;

      for (int j = 0; j < 2; j++) {
         tess.startDrawingQuads();

         for (int i = 0; i < count; i++) {
            tess.setColorRGBA_F(0.0F, 0.0F, 0.0F, 1.0F);
            tess.addVertexWithUV(vec.xCoord * 0.9, 0.0, vec.zCoord * 0.9, 0.5 + vec.xCoord * 0.25 / s * 0.9, 0.5 + vec.zCoord * 0.25 / s * 0.9);
            if (j == 0) {
               this.setColorFull(entity, tess);
            } else {
               tess.setColorRGBA_F(1.0F, 1.0F, 1.0F, glow);
            }

            tess.addVertexWithUV(vec.xCoord * s, 0.0, vec.zCoord * s, 0.5 + vec.xCoord * 0.25, 0.5 + vec.zCoord * 0.25);
            vec.rotateAroundY((float)((Math.PI * 2) / count));
            if (j == 0) {
               this.setColorFull(entity, tess);
            } else {
               tess.setColorRGBA_F(1.0F, 1.0F, 1.0F, glow);
            }

            tess.addVertexWithUV(vec.xCoord * s, 0.0, vec.zCoord * s, 0.5 + vec.xCoord * 0.25, 0.5 + vec.zCoord * 0.25);
            tess.setColorRGBA_F(0.0F, 0.0F, 0.0F, 1.0F);
            tess.addVertexWithUV(vec.xCoord * 0.9, 0.0, vec.zCoord * 0.9, 0.5 + vec.xCoord * 0.25 / s * 0.9, 0.5 + vec.zCoord * 0.25 / s * 0.9);
         }

         tess.draw();
         GL11.glBlendFunc(770, 1);
      }

      OpenGlHelper.glBlendFunc(770, 771, 1, 0);

      for (int j = 0; j < 2; j++) {
         tess.startDrawingQuads();

         for (int i = 0; i < count; i++) {
            if (j == 0) {
               this.setColorFull(entity, tess);
            } else {
               tess.setColorRGBA_F(1.0F, 1.0F, 1.0F, glow);
            }

            tess.addVertexWithUV(vec.xCoord * s, 0.0, vec.zCoord * s, 0.5 + vec.xCoord * 0.25, 0.5 + vec.zCoord * 0.25);
            this.setColorNone(entity, tess);
            tess.addVertexWithUV(vec.xCoord * s * 2.0, 0.0, vec.zCoord * s * 2.0, 0.5 + vec.xCoord * 0.5, 0.5 + vec.zCoord * 0.5);
            vec.rotateAroundY((float)((Math.PI * 2) / count));
            this.setColorNone(entity, tess);
            tess.addVertexWithUV(vec.xCoord * s * 2.0, 0.0, vec.zCoord * s * 2.0, 0.5 + vec.xCoord * 0.5, 0.5 + vec.zCoord * 0.5);
            if (j == 0) {
               this.setColorFull(entity, tess);
            } else {
               tess.setColorRGBA_F(1.0F, 1.0F, 1.0F, glow);
            }

            tess.addVertexWithUV(vec.xCoord * s, 0.0, vec.zCoord * s, 0.5 + vec.xCoord * 0.25, 0.5 + vec.zCoord * 0.25);
         }

         tess.draw();
         GL11.glBlendFunc(770, 1);
      }

      GL11.glShadeModel(7424);
      GL11.glDisable(3042);
      GL11.glAlphaFunc(516, 0.1F);
      GL11.glDepthMask(true);
      GL11.glEnable(3008);
      GL11.glPopMatrix();
   }

   protected void renderJets(Entity entity, float interp) {
      Tessellator tess = Tessellator.instance;
      GL11.glPushMatrix();
      GL11.glRotatef(entity.getEntityId() % 90 - 45, 1.0F, 0.0F, 0.0F);
      GL11.glRotatef(entity.getEntityId() % 360, 0.0F, 1.0F, 0.0F);
      GL11.glDisable(3008);
      GL11.glDepthMask(false);
      GL11.glAlphaFunc(518, 0.0F);
      GL11.glEnable(3042);
      GL11.glBlendFunc(770, 1);
      GL11.glShadeModel(7425);
      GL11.glDisable(3553);

      for (int j = -1; j <= 1; j += 2) {
         tess.startDrawing(6);
         tess.setColorRGBA_F(1.0F, 1.0F, 1.0F, 0.35F);
         tess.addVertex(0.0, 0.0, 0.0);
         tess.setColorRGBA_F(1.0F, 1.0F, 1.0F, 0.0F);
         Vec3 jet = Vec3.createVectorHelper(0.5, 0.0, 0.0);

         for (int i = 0; i <= 12; i++) {
            tess.addVertex(jet.xCoord, 10 * j, jet.zCoord);
            jet.rotateAroundY((float)((Math.PI / 6) * -j));
         }

         tess.draw();
      }

      GL11.glEnable(3553);
      GL11.glShadeModel(7424);
      GL11.glDisable(3042);
      GL11.glAlphaFunc(516, 0.1F);
      GL11.glDepthMask(true);
      GL11.glEnable(3008);
      GL11.glPopMatrix();
   }

   protected void renderFlare(Entity entity) {
      GL11.glPushMatrix();
      GL11.glScalef(0.2F, 0.2F, 0.2F);
      Tessellator tessellator = Tessellator.instance;
      RenderHelper.disableStandardItemLighting();
      int j = 75;
      float f1 = (j + 2.0F) / 200.0F;
      float f2 = 0.0F;
      int count = 250;
      count = j;
      if (f1 > 0.8F) {
         f2 = (f1 - 0.8F) / 0.2F;
      }

      Random random = new Random(432L);
      GL11.glDisable(3553);
      GL11.glShadeModel(7425);
      GL11.glEnable(3042);
      GL11.glBlendFunc(770, 1);
      GL11.glDisable(3008);
      GL11.glEnable(2884);
      GL11.glDepthMask(false);

      for (int i = 0; i < count; i++) {
         GL11.glRotatef(random.nextFloat() * 360.0F, 1.0F, 0.0F, 0.0F);
         GL11.glRotatef(random.nextFloat() * 360.0F, 0.0F, 1.0F, 0.0F);
         GL11.glRotatef(random.nextFloat() * 360.0F, 0.0F, 0.0F, 1.0F);
         GL11.glRotatef(random.nextFloat() * 360.0F, 1.0F, 0.0F, 0.0F);
         GL11.glRotatef(random.nextFloat() * 360.0F, 0.0F, 1.0F, 0.0F);
         GL11.glRotatef(random.nextFloat() * 360.0F + f1 * 90.0F, 0.0F, 0.0F, 1.0F);
         tessellator.startDrawing(6);
         float f3 = random.nextFloat() * 20.0F + 5.0F + f2 * 10.0F;
         float f4 = random.nextFloat() * 2.0F + 1.0F + f2 * 2.0F;
         this.setColorFull(entity, tessellator);
         tessellator.addVertex(0.0, 0.0, 0.0);
         this.setColorNone(entity, tessellator);
         tessellator.addVertex(-0.866 * f4, f3, -0.5F * f4);
         tessellator.addVertex(0.866 * f4, f3, -0.5F * f4);
         tessellator.addVertex(0.0, f3, 1.0F * f4);
         tessellator.addVertex(-0.866 * f4, f3, -0.5F * f4);
         tessellator.draw();
      }

      GL11.glDepthMask(true);
      GL11.glDisable(2884);
      GL11.glDisable(3042);
      GL11.glShadeModel(7424);
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      GL11.glEnable(3553);
      GL11.glEnable(3008);
      RenderHelper.enableStandardItemLighting();
      GL11.glPopMatrix();
   }

   protected void setColorFull(Entity e, Tessellator tessellator) {
      if (e instanceof EntityVortex) {
         tessellator.setColorRGBA_I(3709107, 255);
      } else if (e instanceof EntityRagingVortex) {
         tessellator.setColorRGBA_I(15218957, 255);
      } else {
         tessellator.setColorRGBA_I(16759040, 255);
      }
   }

   protected void setColorNone(Entity e, Tessellator tessellator) {
      if (e instanceof EntityVortex) {
         tessellator.setColorRGBA_I(3709107, 0);
      } else if (e instanceof EntityRagingVortex) {
         tessellator.setColorRGBA_I(15218957, 0);
      } else {
         tessellator.setColorRGBA_I(16759040, 0);
      }
   }

   protected ResourceLocation getEntityTexture(Entity p_110775_1_) {
      return null;
   }
}

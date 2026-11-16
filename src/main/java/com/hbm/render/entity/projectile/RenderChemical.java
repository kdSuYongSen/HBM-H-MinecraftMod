package com.hbm.render.entity.projectile;

import com.hbm.entity.projectile.EntityChemical;
import java.awt.Color;
import java.util.Random;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Vec3;
import org.lwjgl.opengl.GL11;

public class RenderChemical extends Render {
   private static ResourceLocation gas = new ResourceLocation("hbm:textures/particle/particle_base.png");

   public void doRender(Entity entity, double x, double y, double z, float f0, float f1) {
      GL11.glPushMatrix();
      GL11.glTranslated(x, y, z);
      EntityChemical chem = (EntityChemical)entity;
      EntityChemical.ChemicalStyle style = chem.getStyle();
      if (style == EntityChemical.ChemicalStyle.AMAT || style == EntityChemical.ChemicalStyle.LIGHTNING) {
         this.renderAmatBeam(chem, f1);
      }

      if (style == EntityChemical.ChemicalStyle.GAS) {
         this.bindEntityTexture(chem);
         this.renderGasCloud(chem, f1);
      }

      if (style == EntityChemical.ChemicalStyle.GASFLAME) {
         this.bindEntityTexture(chem);
         this.renderGasFire(chem, f1);
      }

      GL11.glPopMatrix();
   }

   private void renderGasFire(EntityChemical chem, float interp) {
      float exp = (chem.ticksExisted + interp) / chem.getMaxAge();
      double size = 0.0 + exp * 2.0F;
      Color color = Color.getHSBColor(Math.max((60.0F - exp * 100.0F) / 360.0F, 0.0F), 1.0F - exp * 0.25F, 1.0F - exp * 0.5F);
      GL11.glEnable(3042);
      GL11.glAlphaFunc(516, 0.0F);
      OpenGlHelper.glBlendFunc(770, 771, 1, 0);
      GL11.glDisable(3008);
      GL11.glDepthMask(false);
      Tessellator tess = Tessellator.instance;
      GL11.glRotatef(180.0F - this.renderManager.playerViewY, 0.0F, 1.0F, 0.0F);
      GL11.glRotatef(-this.renderManager.playerViewX, 1.0F, 0.0F, 0.0F);
      tess.startDrawingQuads();
      tess.setNormal(0.0F, 1.0F, 0.0F);
      tess.setColorRGBA_I(color.getRGB(), (int)Math.max(255.0F * (1.0F - exp), 0.0F));
      tess.addVertexWithUV(-size, -size, 0.0, 1.0, 1.0);
      tess.addVertexWithUV(size, -size, 0.0, 0.0, 1.0);
      tess.addVertexWithUV(size, size, 0.0, 0.0, 0.0);
      tess.addVertexWithUV(-size, size, 0.0, 1.0, 0.0);
      tess.draw();
      GL11.glDepthMask(true);
      GL11.glEnable(3008);
      GL11.glDisable(3042);
      GL11.glAlphaFunc(518, 0.1F);
   }

   private void renderGasCloud(EntityChemical chem, float interp) {
      double exp = (double)(chem.ticksExisted + interp) / chem.getMaxAge();
      double size = 0.0 + exp * 10.0;
      int color = chem.getType().getColor();
      GL11.glEnable(3042);
      GL11.glAlphaFunc(516, 0.0F);
      OpenGlHelper.glBlendFunc(770, 771, 1, 0);
      GL11.glDisable(3008);
      GL11.glDepthMask(false);
      Tessellator tess = Tessellator.instance;
      GL11.glRotatef(180.0F - this.renderManager.playerViewY, 0.0F, 1.0F, 0.0F);
      GL11.glRotatef(-this.renderManager.playerViewX, 1.0F, 0.0F, 0.0F);
      Random rand = new Random(chem.getEntityId());
      int i = rand.nextInt(2);
      int j = rand.nextInt(2);
      tess.startDrawingQuads();
      tess.setNormal(0.0F, 1.0F, 0.0F);
      tess.setColorRGBA_I(color, (int)Math.max(127.0 * (1.0 - exp), 0.0));
      tess.addVertexWithUV(-size, -size, 0.0, 1 - i, 1 - j);
      tess.addVertexWithUV(size, -size, 0.0, i, 1 - j);
      tess.addVertexWithUV(size, size, 0.0, i, j);
      tess.addVertexWithUV(-size, size, 0.0, 1 - i, j);
      tess.draw();
      GL11.glDepthMask(true);
      GL11.glEnable(3008);
      GL11.glDisable(3042);
      GL11.glAlphaFunc(518, 0.1F);
   }

   private void renderAmatBeam(EntityChemical chem, float interp) {
      float yaw = chem.prevRotationYaw + (chem.rotationYaw - chem.prevRotationYaw) * interp;
      float pitch = chem.prevRotationPitch + (chem.rotationPitch - chem.prevRotationPitch) * interp;
      GL11.glRotatef(yaw, 0.0F, 1.0F, 0.0F);
      GL11.glRotatef(-pitch - 90.0F, 1.0F, 0.0F, 0.0F);
      GL11.glDisable(3553);
      GL11.glDisable(2884);
      GL11.glEnable(3042);
      GL11.glBlendFunc(770, 1);
      GL11.glDisable(3008);
      GL11.glShadeModel(7425);
      GL11.glDepthMask(false);
      double length = Vec3.createVectorHelper(chem.motionX, chem.motionY, chem.motionZ).lengthVector() * (chem.ticksExisted + interp) * 0.75;
      double size = 0.0625;
      float o = 0.2F;
      Tessellator tess = Tessellator.instance;
      tess.startDrawingQuads();
      tess.setColorRGBA_F(1.0F, 1.0F, 1.0F, o);
      tess.addVertex(-size, 0.0, -size);
      tess.addVertex(size, 0.0, -size);
      tess.setColorRGBA_F(1.0F, 1.0F, 1.0F, 0.0F);
      tess.addVertex(size, length, -size);
      tess.addVertex(-size, length, -size);
      tess.setColorRGBA_F(1.0F, 1.0F, 1.0F, o);
      tess.addVertex(-size, 0.0, size);
      tess.addVertex(size, 0.0, size);
      tess.setColorRGBA_F(1.0F, 1.0F, 1.0F, 0.0F);
      tess.addVertex(size, length, size);
      tess.addVertex(-size, length, size);
      tess.setColorRGBA_F(1.0F, 1.0F, 1.0F, o);
      tess.addVertex(-size, 0.0, -size);
      tess.addVertex(-size, 0.0, size);
      tess.setColorRGBA_F(1.0F, 1.0F, 1.0F, 0.0F);
      tess.addVertex(-size, length, size);
      tess.addVertex(-size, length, -size);
      tess.setColorRGBA_F(1.0F, 1.0F, 1.0F, o);
      tess.addVertex(size, 0.0, -size);
      tess.addVertex(size, 0.0, size);
      tess.setColorRGBA_F(1.0F, 1.0F, 1.0F, 0.0F);
      tess.addVertex(size, length, size);
      tess.addVertex(size, length, -size);
      tess.draw();
      GL11.glDepthMask(true);
      GL11.glShadeModel(7424);
      GL11.glDisable(3042);
      GL11.glEnable(3553);
      GL11.glEnable(3008);
   }

   protected ResourceLocation getEntityTexture(Entity entity) {
      return gas;
   }
}

// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/render/entity/mob/RenderBFA.java（1:1，仅重写包名）
package com.hbm.hashup.space.render.entity.mob;

import com.hbm.hashup.space.entity.mob.EntityBFAngel;
import com.hbm.main.ResourceManager;
import com.hbm.hashup.space.render.util.SpaceBeamPronter;
import java.util.Random;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.entity.Entity;
import net.minecraft.entity.boss.BossStatus;
import net.minecraft.entity.boss.IBossDisplayData;
import net.minecraft.init.Blocks;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Vec3;
import org.lwjgl.opengl.GL11;
import com.hbm.hashup.space.content.SpaceResources;

public class RenderBFA extends Render {
   public void doRender(Entity entity, double x, double y, double z, float f0, float f1) {
      BossStatus.setBossStatus((IBossDisplayData)entity, false);
      EntityBFAngel ufo = (EntityBFAngel)entity;
      float yaw = ufo.prevRotationYaw + (ufo.rotationYaw - ufo.prevRotationYaw) * f1;
      float pitch = ufo.prevRotationPitch + (ufo.rotationPitch - ufo.prevRotationPitch) * f1;
      GL11.glPushMatrix();
      GL11.glTranslated(x, y + 1.0, z);
      GL11.glRotatef(-yaw, 0.0F, 1.0F, 0.0F);
      GL11.glRotatef(pitch, 1.0F, 0.0F, 0.0F);
      double time = entity.ticksExisted + f1;
      double cy0 = Math.sin(time * 0.3 % (Math.PI * 2));
      double cy1 = Math.sin(time * 0.25 % (Math.PI * 2) - (Math.PI / 5));
      double cy2 = Math.sin(time * 0.3 % (Math.PI * 2) - (Math.PI * 2.0 / 5.0));
      double scale = 2.0;
      this.bindTexture(this.getEntityTexture(entity));
      this.renderFlash(0.4, (float)(time + f1) * 0.06F);
      GL11.glPushMatrix();
      GL11.glScalef(2.0F, 2.0F, 2.0F);
      GL11.glTranslated(0.5, 0.2, 0.5);
      GL11.glDisable(2884);
      GL11.glTranslatef(0.0F, 0.5F, 0.0F);
      this.bindTexture(SpaceResources.bfangel_tex);
      SpaceResources.bfangel.renderPart("eye");
      SpaceResources.bfangel.renderPart("body");
      RenderHelper.disableStandardItemLighting();
      GL11.glPushMatrix();
      GL11.glRotated(cy0 * 2.0, 0.0, 0.0, 1.0);
      GL11.glRotated(cy0 * 20.0, 0.0, 1.0, 0.0);
      SpaceResources.bfangel.renderPart("wingL1");
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      GL11.glRotated(cy0 * -2.0, 0.0, 0.0, 1.0);
      GL11.glRotated(cy0 * -20.0, 0.0, 1.0, 0.0);
      SpaceResources.bfangel.renderPart("wingR1");
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      GL11.glRotated(cy1 * 5.0, 0.0, 0.0, 1.0);
      GL11.glRotated(cy1 * 20.0, 0.0, 1.0, 0.0);
      SpaceResources.bfangel.renderPart("wingL2");
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      GL11.glRotated(cy1 * -5.0, 0.0, 0.0, 1.0);
      GL11.glRotated(cy1 * -20.0, 0.0, 1.0, 0.0);
      SpaceResources.bfangel.renderPart("wingR2");
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      GL11.glRotated(cy1 * 5.0, 1.0, 0.0, 0.0);
      GL11.glRotated(cy2 * 20.0, 0.0, 1.0, 0.0);
      SpaceResources.bfangel.renderPart("wingL3");
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      GL11.glRotated(cy1 * -5.0, 1.0, 0.0, 0.0);
      GL11.glRotated(cy2 * -20.0, 0.0, 1.0, 0.0);
      SpaceResources.bfangel.renderPart("wingR3");
      RenderHelper.enableStandardItemLighting();
      GL11.glPopMatrix();
      GL11.glPopMatrix();
      if (ufo.getBeam()) {
         int ix = (int)Math.floor(entity.posX);
         int iz = (int)Math.floor(entity.posZ);
         int iy = 0;

         for (int i = (int)Math.ceil(entity.posY); i >= 0; i--) {
            if (entity.worldObj.getBlock(ix, i, iz) != Blocks.air) {
               iy = i;
               break;
            }
         }

         double length = entity.posY - iy;
         if (length > 0.0) {
            SpaceBeamPronter.prontBeam(
               Vec3.createVectorHelper(0.0, -length, 0.0),
               SpaceBeamPronter.EnumWaveType.SPIRAL,
               SpaceBeamPronter.EnumBeamType.SOLID,
               1052704,
               1052704,
               0,
               (int)(length + 1.0),
               0.0F,
               6,
               (float)scale * 0.75F,
               256.0F
            );
            SpaceBeamPronter.prontBeam(
               Vec3.createVectorHelper(0.0, -length, 0.0),
               SpaceBeamPronter.EnumWaveType.RANDOM,
               SpaceBeamPronter.EnumBeamType.SOLID,
               2105440,
               2105440,
               entity.ticksExisted / 2,
               (int)(length / 2.0 + 1.0),
               (float)scale * 1.5F,
               2,
               0.0625F,
               256.0F
            );
            SpaceBeamPronter.prontBeam(
               Vec3.createVectorHelper(0.0, -length, 0.0),
               SpaceBeamPronter.EnumWaveType.RANDOM,
               SpaceBeamPronter.EnumBeamType.SOLID,
               2105440,
               2105440,
               entity.ticksExisted / 4,
               (int)(length / 2.0 + 1.0),
               (float)scale * 1.5F,
               2,
               0.0625F,
               256.0F
            );
         }
      }

      GL11.glPopMatrix();
   }

   private void renderFlash(double intensity, float seed) {
      Tessellator tessellator = Tessellator.instance;
      RenderHelper.disableStandardItemLighting();
      Random random = new Random(425L);
      GL11.glDisable(3553);
      GL11.glShadeModel(7425);
      GL11.glEnable(3042);
      GL11.glBlendFunc(770, 1);
      GL11.glDisable(3008);
      GL11.glEnable(2884);
      GL11.glDepthMask(false);
      GL11.glPushMatrix();
      GL11.glTranslated(1.0, 2.2, 1.0);
      float scale = 2.0F;

      for (int i = 0; i < 64; i++) {
         GL11.glRotatef(random.nextFloat() * 360.0F + seed, 1.0F, 0.0F, 0.0F);
         GL11.glRotatef(random.nextFloat() * 360.0F + seed, 0.0F, 1.0F, 0.0F);
         GL11.glRotatef(random.nextFloat() * 360.0F + seed, 0.0F, 0.0F, 1.0F);
         GL11.glRotatef(random.nextFloat() * 360.0F + seed, 1.0F, 0.0F, 0.0F);
         GL11.glRotatef(random.nextFloat() * 360.0F + seed, 0.0F, 1.0F, 0.0F);
         float vert1 = (random.nextFloat() * 20.0F + 5.0F + 10.0F) * (float)(intensity * intensity * scale);
         float vert2 = (random.nextFloat() * 2.0F + 1.0F + 2.0F) * (float)(intensity * intensity * scale);
         tessellator.startDrawing(6);
         tessellator.setColorRGBA_F(1.0F, 0.6F, 0.6F, (float)(intensity * intensity) * 2.0F);
         tessellator.addVertex(0.0, 0.0, 0.0);
         tessellator.setColorRGBA_F(0.1F, 0.6F, 0.1F, 0.0F);
         tessellator.addVertex(-0.866 * vert2, vert1, -0.5F * vert2);
         tessellator.addVertex(0.866 * vert2, vert1, -0.5F * vert2);
         tessellator.addVertex(0.0, vert1, 1.0F * vert2);
         tessellator.addVertex(-0.866 * vert2, vert1, -0.5F * vert2);
         tessellator.draw();
      }

      GL11.glPopMatrix();
      GL11.glDepthMask(true);
      GL11.glDisable(2884);
      GL11.glDisable(3042);
      GL11.glShadeModel(7424);
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      GL11.glEnable(3553);
      GL11.glEnable(3008);
      RenderHelper.enableStandardItemLighting();
   }

   protected ResourceLocation getEntityTexture(Entity entity) {
      return SpaceResources.bfangel_tex;
   }
}

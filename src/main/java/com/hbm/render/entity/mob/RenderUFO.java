package com.hbm.render.entity.mob;

import com.hbm.entity.mob.EntityUFO;
import com.hbm.main.ResourceManager;
import com.hbm.render.util.BeamPronter;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.entity.Entity;
import net.minecraft.entity.boss.BossStatus;
import net.minecraft.entity.boss.IBossDisplayData;
import net.minecraft.init.Blocks;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Vec3;
import org.lwjgl.opengl.GL11;

public class RenderUFO extends Render {
   public void doRender(Entity entity, double x, double y, double z, float f0, float f1) {
      BossStatus.setBossStatus((IBossDisplayData)entity, false);
      GL11.glPushMatrix();
      GL11.glTranslated(x, y + 1.0, z);
      EntityUFO ufo = (EntityUFO)entity;
      if (!ufo.isEntityAlive()) {
         float tilt = ufo.deathTime + 30 + f1;
         GL11.glRotatef(tilt, 1.0F, 0.0F, 1.0F);
      }

      double scale = 2.0;
      this.bindTexture(this.getEntityTexture(entity));
      GL11.glPushMatrix();
      double rot = (entity.ticksExisted + f1) * 5.0F % 360.0;
      GL11.glRotated(rot, 0.0, 1.0, 0.0);
      GL11.glScaled(scale, scale, scale);
      GL11.glShadeModel(7425);
      ResourceManager.ufo.renderAll();
      GL11.glShadeModel(7424);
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
            BeamPronter.prontBeam(
               Vec3.createVectorHelper(0.0, -length, 0.0),
               BeamPronter.EnumWaveType.SPIRAL,
               BeamPronter.EnumBeamType.SOLID,
               1052704,
               1052704,
               0,
               (int)(length + 1.0),
               0.0F,
               6,
               (float)scale * 0.75F
            );
            BeamPronter.prontBeam(
               Vec3.createVectorHelper(0.0, -length, 0.0),
               BeamPronter.EnumWaveType.RANDOM,
               BeamPronter.EnumBeamType.SOLID,
               2105440,
               2105440,
               entity.ticksExisted / 2,
               (int)(length / 2.0 + 1.0),
               (float)scale * 1.5F,
               2,
               0.0625F
            );
            BeamPronter.prontBeam(
               Vec3.createVectorHelper(0.0, -length, 0.0),
               BeamPronter.EnumWaveType.RANDOM,
               BeamPronter.EnumBeamType.SOLID,
               2105440,
               2105440,
               entity.ticksExisted / 4,
               (int)(length / 2.0 + 1.0),
               (float)scale * 1.5F,
               2,
               0.0625F
            );
         }
      }

      GL11.glPopMatrix();
   }

   protected ResourceLocation getEntityTexture(Entity entity) {
      return ResourceManager.ufo_tex;
   }
}

package com.hbm.render.entity.mob;

import com.hbm.entity.mob.siege.EntitySiegeCraft;
import com.hbm.entity.mob.siege.SiegeTier;
import com.hbm.main.ResourceManager;
import com.hbm.render.util.BeamPronter;
import com.hbm.render.util.RenderMiscEffects;
import java.util.Random;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Vec3;
import org.lwjgl.opengl.GL11;

public class RenderSiegeCraft extends Render {
   public void doRender(Entity entity, double x, double y, double z, float f0, float f1) {
      GL11.glPushMatrix();
      GL11.glTranslated(x, y + 0.5, z);
      GL11.glPushMatrix();
      EntitySiegeCraft ufo = (EntitySiegeCraft)entity;
      this.bindTexture(this.getEntityTexture(entity));
      double rot = (entity.ticksExisted + f1) * 5.0F % 360.0;
      GL11.glRotated(rot, 0.0, 1.0, 0.0);
      if (!ufo.isEntityAlive()) {
         float tilt = ufo.deathTime + f1;
         GL11.glRotatef(tilt * 5.0F, 1.0F, 0.0F, 1.0F);
      }

      GL11.glShadeModel(7425);
      GL11.glDisable(2884);
      ResourceManager.siege_ufo.renderPart("UFO");
      GL11.glEnable(2884);
      GL11.glShadeModel(7424);
      GL11.glDisable(3553);
      GL11.glPushAttrib(64);
      GL11.glDisable(2896);
      OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240.0F, 240.0F);
      float health = ufo.getHealth() / ufo.getMaxHealth();
      GL11.glColor3f(1.0F - health, health, 0.0F);
      ResourceManager.siege_ufo.renderPart("Coils");
      GL11.glEnable(2896);
      GL11.glPopAttrib();
      GL11.glEnable(3553);
      if (ufo.getBeam()) {
         this.bindTexture(new ResourceLocation("hbm:textures/misc/glintBF.png"));
         RenderMiscEffects.renderClassicGlint(ufo.worldObj, f1, ResourceManager.siege_ufo, "UFO", 0.5F, 1.0F, 1.0F, 5.0F, 1.0F);
      }

      GL11.glColor3f(1.0F, 1.0F, 1.0F);
      Random rand = new Random(entity.ticksExisted / 4);
      GL11.glPushMatrix();

      for (int i = 0; i < 8; i++) {
         GL11.glRotated(45.0, 0.0, 1.0, 0.0);
         if (rand.nextInt(5) == 0 || ufo.getBeam()) {
            GL11.glPushMatrix();
            GL11.glTranslated(4.0, 0.0, 0.0);
            BeamPronter.prontBeam(
               Vec3.createVectorHelper(-1.125, 0.0, 2.875),
               BeamPronter.EnumWaveType.RANDOM,
               BeamPronter.EnumBeamType.LINE,
               8442111,
               16777215,
               (int)(System.currentTimeMillis() % 1000L) / 50,
               15,
               0.125F,
               1,
               0.0F
            );
            GL11.glPopMatrix();
         }
      }

      GL11.glPopMatrix();
      GL11.glPopMatrix();
      if (ufo.getBeam()) {
         GL11.glPushMatrix();
         Vec3 delta = ufo.getLockon().addVector(-ufo.posX, -ufo.posY, -ufo.posZ);
         double length = delta.lengthVector();
         double scale = 0.1;
         BeamPronter.prontBeam(
            delta,
            BeamPronter.EnumWaveType.RANDOM,
            BeamPronter.EnumBeamType.SOLID,
            1052704,
            1052704,
            entity.ticksExisted / 6,
            (int)(length / 2.0 + 1.0),
            (float)scale * 1.0F,
            4,
            0.25F
         );
         BeamPronter.prontBeam(
            delta,
            BeamPronter.EnumWaveType.RANDOM,
            BeamPronter.EnumBeamType.SOLID,
            2105440,
            2105440,
            entity.ticksExisted / 2,
            (int)(length / 2.0 + 1.0),
            (float)scale * 7.0F,
            2,
            0.0625F
         );
         BeamPronter.prontBeam(
            delta,
            BeamPronter.EnumWaveType.RANDOM,
            BeamPronter.EnumBeamType.SOLID,
            2105440,
            2105440,
            entity.ticksExisted / 4,
            (int)(length / 2.0 + 1.0),
            (float)scale * 7.0F,
            2,
            0.0625F
         );
         GL11.glPopMatrix();
      }

      GL11.glPopMatrix();
   }

   protected ResourceLocation getEntityTexture(Entity entity) {
      return this.getEntityTexture((EntitySiegeCraft)entity);
   }

   protected ResourceLocation getEntityTexture(EntitySiegeCraft entity) {
      SiegeTier tier = entity.getTier();
      return new ResourceLocation("hbm:textures/entity/siege_craft_" + tier.name + ".png");
   }
}

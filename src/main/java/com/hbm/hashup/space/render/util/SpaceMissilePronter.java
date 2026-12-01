// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/render/util/MissilePronter.java（1:1，仅重写包名）
package com.hbm.hashup.space.render.util;

import com.hbm.hashup.space.entity.missile.EntityRideableRocket;
import com.hbm.hashup.space.handler.RocketStruct;
import com.hbm.hashup.space.items.weapon.SpaceItemCustomMissilePart;
import com.hbm.main.ResourceManager;
import java.nio.Buffer;
import java.nio.DoubleBuffer;
import net.minecraft.client.renderer.GLAllocation;
import net.minecraft.client.renderer.texture.TextureManager;
import org.lwjgl.opengl.GL11;
import com.hbm.render.util.MissileMultipart;

public class SpaceMissilePronter {
   private static DoubleBuffer buffer;

   public static void prontMissile(MissileMultipart missile, TextureManager tex) {
      GL11.glPushMatrix();
      if (missile.thruster != null && missile.thruster.type.name().equals(SpaceItemCustomMissilePart.PartType.THRUSTER.name())) {
         tex.bindTexture(missile.thruster.texture);
         missile.thruster.model.renderAll();
         GL11.glTranslated(0.0, missile.thruster.height, 0.0);
      }

      if (missile.fuselage != null && missile.fuselage.type.name().equals(SpaceItemCustomMissilePart.PartType.FUSELAGE.name())) {
         if (missile.fins != null && missile.fins.type.name().equals(SpaceItemCustomMissilePart.PartType.FINS.name())) {
            tex.bindTexture(missile.fins.texture);
            missile.fins.model.renderAll();
         }

         tex.bindTexture(missile.fuselage.texture);
         missile.fuselage.model.renderAll();
         GL11.glTranslated(0.0, missile.fuselage.height, 0.0);
      }

      if (missile.warhead != null && missile.warhead.type.name().equals(SpaceItemCustomMissilePart.PartType.WARHEAD.name())) {
         tex.bindTexture(missile.warhead.texture);
         missile.warhead.model.renderAll();
      }

      GL11.glPopMatrix();
   }

   public static void prontRocket(RocketStruct rocket, TextureManager tex) {
      prontRocket(rocket, null, tex, true, 0, 0, 0.0F);
   }

   public static void prontRocket(RocketStruct rocket, TextureManager tex, boolean isDeployed) {
      prontRocket(rocket, null, tex, isDeployed, 0, 0, 0.0F);
   }

   public static void prontRocket(
      RocketStruct rocket, EntityRideableRocket entity, TextureManager tex, boolean isDeployed, int decoupleTimer, int shroudTimer, float interp
   ) {
      GL11.glPushMatrix();
      GL11.glShadeModel(7425);
      boolean hasShroud = false;
      if (buffer == null) {
         buffer = GLAllocation.createDirectByteBuffer(32).asDoubleBuffer();
      }

      for (RocketStruct.RocketStage stage : rocket.stages) {
         int stack = stage.getStack();
         int cluster = stage.getCluster();
         if (isDeployed && stage.thruster != null && stage.fins != null && stage.fins.height > stage.thruster.height) {
            GL11.glTranslated(0.0, stage.fins.height - stage.thruster.height, 0.0);
         }

         for (int c = 0; c < cluster; c++) {
            GL11.glPushMatrix();
            if (decoupleTimer > 0) {
               float decoupleLerp = decoupleTimer + interp;
               GL11.glTranslated(0.0, -decoupleLerp, 0.0);
               GL11.glRotated(decoupleLerp, 1.0, 0.0, 0.0);
            }

            if (c > 0) {
               float spin = (float)c / (cluster - 1);
               GL11.glRotatef(360.0F * spin, 0.0F, 1.0F, 0.0F);
               if (stage.fuselage != null) {
                  GL11.glTranslated(stage.fuselage.part.bottom.radius, 0.0, 0.0);
               } else if (stage.thruster != null) {
                  GL11.glTranslated(stage.thruster.part.top.radius, 0.0, 0.0);
               }
            }

            if (stage.thruster != null) {
               if (hasShroud && stage.fuselage != null) {
                  if (shroudTimer > 0) {
                     float shroudLerp = shroudTimer + interp;
                     GL11.glPushMatrix();
                     GL11.glTranslated(0.0, -shroudLerp, 0.0);
                     GL11.glRotated(shroudLerp * 0.5, 1.0, 0.0, 0.0);
                  }

                  tex.bindTexture(ResourceManager.universal);
                  buffer.put(new double[]{0.0, -1.0, 0.0, stage.thruster.height});
                  ((Buffer)buffer).rewind();
                  GL11.glEnable(12288);
                  GL11.glClipPlane(12288, buffer);
                  stage.fuselage.getShroud().renderAll();
                  GL11.glDisable(12288);
                  if (shroudTimer > 0) {
                     GL11.glPopMatrix();
                  }
               }

               if (!hasShroud || shroudTimer > 0) {
                  tex.bindTexture(stage.thruster.texture);
                  stage.thruster.getModel(isDeployed).renderAll();
               }

               GL11.glTranslated(0.0, stage.thruster.height, 0.0);
            }

            if (stage.fuselage != null) {
               if (stage.fins != null) {
                  tex.bindTexture(stage.fins.texture);
                  stage.fins.getModel(isDeployed).renderAll();
               }

               for (int s = 0; s < stack; s++) {
                  tex.bindTexture(stage.fuselage.texture);
                  stage.fuselage.getModel(isDeployed).renderAll();
                  GL11.glTranslated(0.0, stage.fuselage.height, 0.0);
               }
            }

            GL11.glPopMatrix();
         }

         if (stage.thruster != null) {
            GL11.glTranslated(0.0, stage.thruster.height, 0.0);
         }

         if (stage.fuselage != null) {
            GL11.glTranslated(0.0, stage.fuselage.height * stack, 0.0);
         }

         isDeployed = false;
         decoupleTimer = 0;
         if (hasShroud) {
            shroudTimer = 0;
         }

         hasShroud = true;
      }

      if (rocket.capsule != null) {
         if (entity != null && rocket.capsule.renderer != null) {
            rocket.capsule.renderer.render(tex, entity, interp);
         } else {
            tex.bindTexture(rocket.capsule.texture);
            rocket.capsule.model.renderAll();
         }
      }

      GL11.glShadeModel(7424);
      GL11.glPopMatrix();
   }
}

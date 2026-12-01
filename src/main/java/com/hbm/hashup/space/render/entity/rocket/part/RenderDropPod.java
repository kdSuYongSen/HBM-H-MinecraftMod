// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/render/entity/rocket/part/RenderDropPod.java（1:1，仅重写包名）
package com.hbm.hashup.space.render.entity.rocket.part;

import com.hbm.hashup.space.dim.CelestialBody;
import com.hbm.hashup.space.entity.missile.EntityRideableRocket;
import com.hbm.main.ResourceManager;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.util.MathHelper;
import org.lwjgl.opengl.GL11;
import com.hbm.hashup.space.content.SpaceResources;

public class RenderDropPod extends RenderRocketPart {
   private boolean brakes;
   private long brakeStart;

   @Override
   public void render(TextureManager tex, EntityRideableRocket rocket, float interp) {
      tex.bindTexture(SpaceResources.drop_pod_tex);
      if (CelestialBody.inOrbit(rocket.worldObj)) {
         SpaceResources.drop_pod.renderAll();
      } else {
         EntityRideableRocket.RocketState state = rocket.getState();
         int timer = rocket.getStateTimer();
         float lerpTimer = timer + interp;
         SpaceResources.drop_pod.renderPart("DropPod");
         GL11.glPushMatrix();
         float doorRotation = 0.0F;
         if (state == EntityRideableRocket.RocketState.LANDED) {
            doorRotation = MathHelper.clamp_float(lerpTimer * 2.0F, 0.0F, 90.0F);
         } else if (state == EntityRideableRocket.RocketState.AWAITING) {
            doorRotation = MathHelper.clamp_float(90.0F - lerpTimer * 2.0F, 0.0F, 90.0F);
         }

         GL11.glTranslatef(0.69291F, 2.8333F, 0.0F);
         GL11.glRotatef(doorRotation, 0.0F, 0.0F, 1.0F);
         GL11.glTranslatef(-0.69291F, -2.8333F, 0.0F);
         SpaceResources.drop_pod.renderPart("Door");
         GL11.glPopMatrix();
         GL11.glPushMatrix();
         doorRotation = 0.0F;
         if (state == EntityRideableRocket.RocketState.LANDING) {
            if (rocket.motionY > -0.4F) {
               if (this.brakes) {
                  this.brakes = false;
                  this.brakeStart = System.currentTimeMillis();
               }
            } else {
               this.brakes = true;
            }

            if (!this.brakes) {
               float t = MathHelper.clamp_float((float)(System.currentTimeMillis() - this.brakeStart) / 1000.0F, 0.0F, 1.0F);
               doorRotation = (1.0F - t) * 65.0F;
            } else {
               doorRotation = 65.0F;
            }
         }

         for (int i = 0; i < 4; i++) {
            GL11.glPushMatrix();
            GL11.glRotatef(i * 90 - 45, 0.0F, 1.0F, 0.0F);
            GL11.glTranslated(0.46194, 3.5, 0.0);
            GL11.glRotatef(doorRotation, 0.0F, 0.0F, 1.0F);
            GL11.glTranslated(-0.46194, -3.5, 0.0);
            GL11.glRotatef(45.0F, 0.0F, 1.0F, 0.0F);
            SpaceResources.drop_pod.renderPart("Airbrake0");
            GL11.glPopMatrix();
         }

         GL11.glPopMatrix();
         GL11.glPushMatrix();
         double legExtension = 1.0;
         if (state == EntityRideableRocket.RocketState.LAUNCHING) {
            legExtension = 0.0;
         }

         GL11.glTranslated(0.0, -legExtension * 0.5, 0.0);
         SpaceResources.drop_pod.renderPart("Legs");
         GL11.glPopMatrix();
      }
   }
}

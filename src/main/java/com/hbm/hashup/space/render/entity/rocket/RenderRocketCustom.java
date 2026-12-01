// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/render/entity/rocket/RenderRocketCustom.java（1:1，仅重写包名）
package com.hbm.hashup.space.render.entity.rocket;

import com.hbm.hashup.space.dim.CelestialBody;
import com.hbm.hashup.space.entity.missile.EntityRideableRocket;
import com.hbm.hashup.space.handler.RocketStruct;
import com.hbm.main.ResourceManager;
import com.hbm.hashup.space.render.util.SpaceMissilePronter;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class RenderRocketCustom extends Render {
   public void doRender(Entity entity, double x, double y, double z, float f, float interp) {
      if (entity instanceof EntityRideableRocket) {
         EntityRideableRocket rocketEntity = (EntityRideableRocket)entity;
         RocketStruct rocket = rocketEntity.getRocket();
         GL11.glPushMatrix();
         GL11.glTranslated(x, y, z);
         GL11.glRotatef(entity.prevRotationYaw + (entity.rotationYaw - entity.prevRotationYaw) * interp - 90.0F, 0.0F, 1.0F, 0.0F);
         GL11.glRotatef(entity.prevRotationPitch + (entity.rotationPitch - entity.prevRotationPitch) * interp, 0.0F, 0.0F, 1.0F);
         GL11.glRotatef(entity.prevRotationYaw + (entity.rotationYaw - entity.prevRotationYaw) * interp - 90.0F, 0.0F, -1.0F, 0.0F);
         SpaceMissilePronter.prontRocket(
            rocket,
            rocketEntity,
            Minecraft.getMinecraft().getTextureManager(),
            !CelestialBody.inOrbit(entity.worldObj),
            rocketEntity.decoupleTimer,
            rocketEntity.shroudTimer,
            interp
         );
         GL11.glPopMatrix();
      }
   }

   protected ResourceLocation getEntityTexture(Entity entity) {
      return ResourceManager.universal;
   }
}

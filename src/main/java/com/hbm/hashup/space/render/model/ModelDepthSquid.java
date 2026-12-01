// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/render/model/ModelDepthSquid.java（1:1，仅重写包名）
package com.hbm.hashup.space.render.model;

import com.hbm.main.ResourceManager;
import net.minecraft.client.model.ModelBase;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.passive.EntitySquid;
import org.lwjgl.opengl.GL11;
import com.hbm.hashup.space.content.SpaceResources;

public class ModelDepthSquid extends ModelBase {
   private float interp;

   public void setLivingAnimations(EntityLivingBase entity, float limbSwing, float limbSwingAmount, float interp) {
      this.interp = interp;
   }

   public void render(Entity entity, float limbSwing, float limbSwingAmount, float rotationYaw, float rotationHeadYaw, float rotationPitch, float scale) {
      super.render(entity, limbSwing, limbSwingAmount, rotationYaw, rotationHeadYaw, rotationPitch, scale);
      float tentacleAngle = 0.0F;
      float squidPitch = 0.0F;
      if (entity instanceof EntitySquid) {
         EntitySquid squid = (EntitySquid)entity;
         tentacleAngle = squid.lastTentacleAngle + (squid.tentacleAngle - squid.lastTentacleAngle) * this.interp;
         squidPitch = squid.prevSquidPitch + (squid.squidPitch - squid.prevSquidPitch) * this.interp;
      }

      GL11.glPushMatrix();
      double cy0 = Math.sin(limbSwing % (Math.PI * 2));
      double cy1 = Math.sin(limbSwing % (Math.PI * 2) - (Math.PI * 2.0 / 5.0));
      GL11.glTranslatef(0.0F, 1.0F, 0.0F);
      GL11.glRotatef(squidPitch, 1.0F, 0.0F, 0.0F);
      SpaceResources.depthsquid.renderPart("Body");
      GL11.glPushMatrix();
      GL11.glRotated(cy1 * 20.0, 1.0, 0.0, 0.0);
      GL11.glRotated(cy0 * 10.0, 0.0, 1.0, 0.0);
      SpaceResources.depthsquid.renderPart("FinL");
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      GL11.glRotated(cy1 * 20.0, 1.0, 0.0, 0.0);
      GL11.glRotated(cy0 * -10.0, 0.0, 1.0, 0.0);
      SpaceResources.depthsquid.renderPart("FinR");
      GL11.glPopMatrix();

      for (int i = 0; i < 8; i++) {
         GL11.glPushMatrix();
         GL11.glTranslated(0.0, -0.9, 0.0);
         GL11.glRotatef(i * -45.0F, 0.0F, 1.0F, 0.0F);
         GL11.glRotatef(tentacleAngle * (180.0F / (float)Math.PI), 1.0F, 0.0F, 0.0F);
         GL11.glTranslated(0.0, 0.9, 0.0);
         SpaceResources.depthsquid.renderPart("T0");
         GL11.glPopMatrix();
      }

      GL11.glPopMatrix();
   }
}

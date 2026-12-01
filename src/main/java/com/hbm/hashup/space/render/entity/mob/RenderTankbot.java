// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/render/entity/mob/RenderTankbot.java（1:1，仅重写包名）
package com.hbm.hashup.space.render.entity.mob;

import com.hbm.hashup.space.entity.mob.EntityTankbot;
import com.hbm.main.ResourceManager;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;
import com.hbm.hashup.space.content.SpaceResources;

public class RenderTankbot extends RenderLiving {
   public static final ResourceLocation glyphid_infested_tex = new ResourceLocation("hbm", "textures/entity/glyphid_infestation.png");

   public RenderTankbot() {
      super(new RenderTankbot.ModelTankbot(), 1.0F);
      this.shadowOpaque = 0.0F;
      this.setRenderPassModel(this.mainModel);
   }

   protected ResourceLocation getEntityTexture(Entity entity) {
      return SpaceResources.tankbot_tex;
   }

   protected int shouldRenderPass(EntityLivingBase entity, int pass, float interp) {
      return pass != 0 ? -1 : -1;
   }

   public static class ModelTankbot extends ModelBase {
      double bite = 0.0;

      public void setLivingAnimations(EntityLivingBase entity, float limbSwing, float limbSwingAmount, float interp) {
         if (entity instanceof EntityTankbot) {
            EntityTankbot tankbot = (EntityTankbot)entity;
            this.bite = tankbot.getSwingProgress(interp);
            int targetId = tankbot.getDataWatcher().getWatchableObjectInt(20);
            EntityLivingBase targetBase = (EntityLivingBase)tankbot.worldObj.getEntityByID(targetId);
            if (tankbot.worldObj != null && targetBase != null) {
               double dx = targetBase.posX - tankbot.posX;
               double dz = targetBase.posZ - tankbot.posZ;
               double targetYaw = Math.atan2(dz, dx) * (180.0 / Math.PI) - 90.0;
               double deltaYaw = MathHelper.wrapAngleTo180_double(targetYaw - tankbot.headTargetYaw);
               tankbot.headTargetYaw += deltaYaw * 0.1;
            }
         }
      }

      public void render(Entity entity, float limbSwing, float limbSwingAmount, float rotationYaw, float rotationHeadYaw, float rotationPitch, float scale) {
         GL11.glPushMatrix();
         GL11.glRotatef(180.0F, 1.0F, 0.0F, 0.0F);
         GL11.glTranslatef(0.0F, -1.5F, 0.0F);
         GL11.glEnable(2896);
         GL11.glDisable(2884);
         this.renderModel(entity, limbSwing);
         GL11.glPopMatrix();
      }

      public void renderModel(Entity entity, float limbSwing) {
         GL11.glPushMatrix();
         double s = 2.0;
         GL11.glScaled(s, s, s);
         EntityLivingBase living = (EntityLivingBase)entity;
         EntityTankbot tankbot = (EntityTankbot)entity;
         double walkCycle = limbSwing;
         double cy0 = Math.sin(walkCycle % (Math.PI * 2) * 2.0);
         double cy1 = Math.sin(walkCycle % (Math.PI * 2) - 1.9477874452256718);
         double cy2 = Math.sin(walkCycle % (Math.PI * 2) - Math.PI);
         double cy3 = Math.sin(walkCycle % (Math.PI * 2) - (Math.PI * 3.0 / 4.0));
         double cy4 = Math.sin(walkCycle % (Math.PI * 2) - (Math.PI * 5.0 / 4.0));
         double bite = tankbot.headTargetYaw;
         double headTilt = Math.sin(this.bite * Math.PI) * 30.0;
         SpaceResources.tankbot.renderPart("body");
         GL11.glPushMatrix();
         GL11.glPushMatrix();
         GL11.glTranslated(0.25, 0.625, 0.0625);
         GL11.glRotated(10.0, 0.0, 1.0, 0.0);
         GL11.glRotated(-cy3 * 10.0, 0.0, 1.0, 0.0);
         GL11.glRotated(cy2 * -2.0, 0.0, 0.0, 1.0);
         GL11.glTranslated(-0.25, -0.625, -0.0625);
         SpaceResources.tankbot.renderPart("front2foot");
         SpaceResources.tankbot.renderPart("front2leg");
         SpaceResources.tankbot.renderPart("front2knee");
         GL11.glPopMatrix();
         GL11.glPushMatrix();
         GL11.glTranslated(0.25, 0.625, 0.4375);
         GL11.glRotated(cy3 - cy2 * 10.0, 0.0, 1.0, 0.0);
         GL11.glRotated(cy2 - cy3 * -2.0, 0.0, 0.0, 1.0);
         GL11.glTranslated(-0.25, -0.625, -0.4375);
         SpaceResources.tankbot.renderPart("front1foot");
         SpaceResources.tankbot.renderPart("front1leg");
         SpaceResources.tankbot.renderPart("front1knee");
         GL11.glPopMatrix();
         GL11.glPushMatrix();
         GL11.glTranslated(0.25, 0.625, 0.9375);
         GL11.glRotated(cy3 - cy2 * 10.0, 0.0, 1.0, 0.0);
         GL11.glRotated(cy2 - cy3 * -2.0, 0.0, 0.0, 1.0);
         GL11.glTranslated(-0.25, -0.625, -0.9375);
         SpaceResources.tankbot.renderPart("back1foot");
         SpaceResources.tankbot.renderPart("back1leg");
         SpaceResources.tankbot.renderPart("back1knee");
         GL11.glPopMatrix();
         GL11.glPushMatrix();
         GL11.glTranslated(0.25, 0.625, 0.9375);
         GL11.glRotated(cy2 - cy3 * 5.0, 0.0, 1.0, 0.0);
         GL11.glRotated(cy2 * 2.0, 1.0, 0.0, 0.0);
         GL11.glTranslated(-0.25, -0.625, -0.9375);
         SpaceResources.tankbot.renderPart("back2foot");
         SpaceResources.tankbot.renderPart("back2leg");
         SpaceResources.tankbot.renderPart("back2knee");
         GL11.glPopMatrix();
         GL11.glPopMatrix();
         GL11.glPushMatrix();
         double bier = entity.getRotationYawHead();
         GL11.glRotated(-bite + bier, 0.0, 1.0, 0.0);
         GL11.glRotated(-90.0, 0.0, 1.0, 0.0);
         SpaceResources.tankbot.renderPart("head");
         SpaceResources.tankbot.renderPart("barrelbottom");
         SpaceResources.tankbot.renderPart("barreltop");
         GL11.glPopMatrix();
         GL11.glPopMatrix();
      }
   }
}

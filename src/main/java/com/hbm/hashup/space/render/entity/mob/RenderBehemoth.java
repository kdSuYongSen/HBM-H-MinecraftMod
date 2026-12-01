// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/render/entity/mob/RenderBehemoth.java（1:1，仅重写包名）
package com.hbm.hashup.space.render.entity.mob;

import com.hbm.hashup.space.entity.mob.EntityWarBehemoth;
import com.hbm.main.ResourceManager;
import cpw.mods.fml.client.FMLClientHandler;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;
import com.hbm.hashup.space.content.SpaceResources;

public class RenderBehemoth extends RenderLiving {
   public static final ResourceLocation glyphid_infested_tex = new ResourceLocation("hbm", "textures/entity/glyphid_infestation.png");

   public RenderBehemoth() {
      super(new RenderBehemoth.ModelBehemoth(), 1.0F);
      this.shadowOpaque = 0.0F;
      this.setRenderPassModel(this.mainModel);
   }

   protected ResourceLocation getEntityTexture(Entity entity) {
      return SpaceResources.behemoth_body_tex;
   }

   protected int shouldRenderPass(EntityLivingBase entity, int pass, float interp) {
      return pass != 0 ? -1 : -1;
   }

   public static class ModelBehemoth extends ModelBase {
      double bite = 0.0;

      public void setLivingAnimations(EntityLivingBase entity, float limbSwing, float limbSwingAmount, float interp) {
         if (entity instanceof EntityWarBehemoth) {
            EntityWarBehemoth behemoth = (EntityWarBehemoth)entity;
            this.bite = behemoth.getSwingProgress(interp);
            int targetId = behemoth.getDataWatcher().getWatchableObjectInt(19);
            EntityLivingBase targetBase = (EntityLivingBase)behemoth.worldObj.getEntityByID(targetId);
            if (behemoth.worldObj != null && targetBase != null) {
               double dx = targetBase.posX - behemoth.posX;
               double dy = targetBase.posY - targetBase.getEyeHeight() - (behemoth.posY + behemoth.getEyeHeight());
               double dz = targetBase.posZ - behemoth.posZ;
               double horizontalDistance = Math.sqrt(dx * dx + dz * dz);
               double targetPitch = Math.atan2(dy, horizontalDistance) * (-180.0 / Math.PI);
               double deltaPitch = MathHelper.wrapAngleTo180_double(targetPitch - behemoth.rotationPitch);
               behemoth.rotationPitch = (float)(behemoth.rotationPitch + deltaPitch * 0.1);
               double targetYaw = Math.atan2(dz, dx) * (180.0 / Math.PI) - 90.0;
               double deltaYaw = MathHelper.wrapAngleTo180_double(targetYaw - behemoth.newRotationYaw);
               behemoth.newRotationYaw += deltaYaw * 0.1;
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
         double s = 1.2;
         GL11.glScaled(s, s, s);
         EntityLivingBase living = (EntityLivingBase)entity;
         EntityWarBehemoth behemoth = (EntityWarBehemoth)entity;
         double walkCycle = limbSwing;
         double cy0 = Math.sin(walkCycle % (Math.PI * 2) * 2.0);
         double cy1 = Math.sin(walkCycle % (Math.PI * 2) - 1.9477874452256718);
         double cy2 = Math.sin(walkCycle % (Math.PI * 2) - Math.PI);
         double cy3 = Math.sin(walkCycle % (Math.PI * 2) - (Math.PI * 3.0 / 4.0));
         double cy4 = Math.sin(walkCycle % (Math.PI * 2) - (Math.PI * 5.0 / 4.0));
         GL11.glTranslatef(0.0F, -0.5F, 0.0F);
         double bite = behemoth.rotationYawHead;
         double headTilt = Math.sin(this.bite * Math.PI) * 30.0;
         GL11.glDisable(2884);
         GL11.glRotated(-180.0, 0.0, 1.0, 0.0);
         GL11.glPushMatrix();
         GL11.glTranslatef(0.0F, 8.6F, 0.5F);
         GL11.glRotated(-behemoth.rotationPitch, 1.0, 0.0, 0.0);
         GL11.glTranslatef(0.0F, -8.7F, -0.5F);
         FMLClientHandler.instance().getClient().renderEngine.bindTexture(SpaceResources.behemoth_body_tex);
         SpaceResources.behemoth.renderPart("body");
         SpaceResources.behemoth.renderPart("hatch1");
         SpaceResources.behemoth.renderPart("hatch2");
         SpaceResources.behemoth.renderPart("gun");
         FMLClientHandler.instance().getClient().renderEngine.bindTexture(SpaceResources.behemoth_helmet_tex);
         SpaceResources.behemoth.renderPart("helmet");
         GL11.glPushMatrix();
         FMLClientHandler.instance().getClient().renderEngine.bindTexture(SpaceResources.behemoth_eye_tex);
         SpaceResources.behemoth.renderPart("eye");
         GL11.glPopMatrix();
         GL11.glTranslatef(0.0F, 8.7F, 0.5F);
         GL11.glPopMatrix();
         double stepHeight = 5.5;
         double stepLength = 2.5;
         double stepTime = walkCycle * 0.25;
         double leftFootY = Math.sin(stepTime) * stepHeight - 2.0;
         double leftFootX = Math.sin(stepTime) * stepLength + 5.0;
         double leftFootZ = Math.cos(stepTime) * stepLength + 1.5;
         double rightFootY = Math.sin(stepTime + Math.PI) * stepHeight - 4.0;
         double rightFootX = Math.sin(stepTime + Math.PI) * stepLength + 5.0;
         double rightFootZ = Math.cos(stepTime + Math.PI) * stepLength + 1.5;
         leftFootY = Math.max(leftFootY, 7.0);
         rightFootY = Math.max(rightFootY, 7.0);
         GL11.glPushMatrix();
         this.renderLegIK("right", rightFootX, rightFootY, rightFootZ);
         GL11.glPopMatrix();
         GL11.glPushMatrix();
         this.renderLegIK("left", leftFootX, leftFootY, leftFootZ);
         GL11.glPopMatrix();
         GL11.glEnable(2884);
         GL11.glEnable(2884);
         GL11.glPopMatrix();
      }

      public void renderLegIK(String leg, double targetFootX, double targetFootY, double targetFootZ) {
         double thighLength = 6.0;
         double shinLength = 8.0;
         double deltaY = targetFootY - 8.5;
         double deltaZ = targetFootZ - 1.5;
         double distanceToTarget = Math.sqrt(targetFootX * targetFootX + deltaY * deltaY + deltaZ * deltaZ);
         double cosKneeAngle = (thighLength * thighLength + shinLength * shinLength - distanceToTarget * distanceToTarget) / (2.0 * thighLength * shinLength);
         double kneeAngle = Math.acos(cosKneeAngle);
         double hipAngle = Math.atan2(deltaY, targetFootX) - Math.atan2(shinLength * Math.sin(kneeAngle), thighLength + shinLength * Math.cos(kneeAngle));
         if (leg.equals("right")) {
            GL11.glTranslatef(0.0F, 8.5F, 0.5F);
            GL11.glRotated(hipAngle * (180.0 / Math.PI), 1.0, 0.0, 0.0);
            FMLClientHandler.instance().getClient().renderEngine.bindTexture(SpaceResources.behemoth_hip_tex);
            GL11.glTranslatef(0.0F, -8.6F, -0.5F);
            SpaceResources.behemoth.renderPart("hip_right");
            GL11.glTranslatef(0.0F, 8.6F, 0.5F);
         } else {
            GL11.glTranslatef(0.0F, 8.5F, 0.5F);
            GL11.glRotated(hipAngle * (180.0 / Math.PI), 1.0, 0.0, 0.0);
            FMLClientHandler.instance().getClient().renderEngine.bindTexture(SpaceResources.behemoth_hip_tex);
            GL11.glTranslatef(0.0F, -8.6F, -0.5F);
            SpaceResources.behemoth.renderPart("hip_left");
            GL11.glTranslatef(0.0F, 8.6F, 0.5F);
         }

         GL11.glPushMatrix();
         GL11.glTranslatef(0.0F, -1.8F, -0.0F);
         GL11.glRotated(kneeAngle * (180.0 / Math.PI), 1.0, 0.0, 0.0);
         GL11.glTranslatef(0.0F, -6.7F, -0.5F);
         FMLClientHandler.instance().getClient().renderEngine.bindTexture(SpaceResources.behemoth_knee_tex);
         SpaceResources.behemoth.renderPart(leg.equals("right") ? "knee_right" : "knee_left");
         GL11.glTranslatef(0.0F, 6.7F, 0.5F);
         GL11.glTranslatef(0.0F, -5.6F, 0.0F);
         GL11.glRotated(cosKneeAngle * -28.64788975654116, 1.0, 0.0, 0.0);
         GL11.glTranslatef(0.0F, -1.0F, -0.5F);
         FMLClientHandler.instance().getClient().renderEngine.bindTexture(SpaceResources.behemoth_leg_tex);
         SpaceResources.behemoth.renderPart(leg.equals("right") ? "leg_right" : "leg_left");
         GL11.glTranslatef(0.0F, 1.0F, 0.5F);
         GL11.glPopMatrix();
      }
   }
}

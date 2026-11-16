package com.hbm.render.entity.mob;

import com.hbm.entity.mob.glyphid.EntityGlyphid;
import com.hbm.main.ResourceManager;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class RenderGlyphid extends RenderLiving {
   public static final ResourceLocation glyphid_infested_tex = new ResourceLocation("hbm", "textures/entity/glyphid_infestation.png");

   public RenderGlyphid() {
      super(new RenderGlyphid.ModelGlyphid(), 1.0F);
      this.shadowOpaque = 0.0F;
      this.setRenderPassModel(this.mainModel);
   }

   protected ResourceLocation getEntityTexture(Entity entity) {
      EntityGlyphid glyphid = (EntityGlyphid)entity;
      return glyphid.getSkin();
   }

   protected int shouldRenderPass(EntityLivingBase entity, int pass, float interp) {
      if (pass != 0) {
         return -1;
      } else if (entity.getDataWatcher().getWatchableObjectByte(18) == 1) {
         this.bindTexture(glyphid_infested_tex);
         GL11.glEnable(3042);
         GL11.glDisable(3008);
         return 1;
      } else {
         return -1;
      }
   }

   public static class ModelGlyphid extends ModelBase {
      double bite = 0.0;

      public void setLivingAnimations(EntityLivingBase entity, float limbSwing, float limbSwingAmount, float interp) {
         this.bite = entity.getSwingProgress(interp);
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
         double s = ((EntityGlyphid)entity).getScale();
         GL11.glScaled(s, s, s);
         EntityLivingBase living = (EntityLivingBase)entity;
         byte armor = living.getDataWatcher().getWatchableObjectByte(17);
         double walkCycle = limbSwing;
         double cy0 = Math.sin(walkCycle % (Math.PI * 2));
         double cy1 = Math.sin(walkCycle % (Math.PI * 2) - (Math.PI / 2));
         double cy2 = Math.sin(walkCycle % (Math.PI * 2) - Math.PI);
         double cy3 = Math.sin(walkCycle % (Math.PI * 2) - (Math.PI * 3.0 / 4.0));
         double bite = MathHelper.clamp_double(Math.sin(this.bite * Math.PI * 2.0 - (Math.PI / 2)), 0.0, 1.0) * 20.0;
         double headTilt = Math.sin(this.bite * Math.PI) * 30.0;
         ResourceManager.glyphid.renderPart("Body");
         if ((armor & 1) > 0) {
            ResourceManager.glyphid.renderPart("ArmorFront");
         }

         if ((armor & 2) > 0) {
            ResourceManager.glyphid.renderPart("ArmorLeft");
         }

         if ((armor & 4) > 0) {
            ResourceManager.glyphid.renderPart("ArmorRight");
         }

         GL11.glPushMatrix();
         GL11.glTranslated(0.25, 0.625, 0.0625);
         GL11.glRotated(10.0, 0.0, 1.0, 0.0);
         GL11.glRotated(35.0 + cy1 * 20.0, 1.0, 0.0, 0.0);
         GL11.glTranslated(-0.25, -0.625, -0.0625);
         ResourceManager.glyphid.renderPart("ArmLeftUpper");
         GL11.glTranslated(0.25, 0.625, 0.4375);
         GL11.glRotated(-75.0 - cy1 * 20.0 + cy0 * 20.0, 1.0, 0.0, 0.0);
         GL11.glTranslated(-0.25, -0.625, -0.4375);
         ResourceManager.glyphid.renderPart("ArmLeftMid");
         GL11.glTranslated(0.25, 0.625, 0.9375);
         GL11.glRotated(90.0 - cy0 * 45.0, 1.0, 0.0, 0.0);
         GL11.glTranslated(-0.25, -0.625, -0.9375);
         ResourceManager.glyphid.renderPart("ArmLeftLower");
         if ((armor & 8) > 0) {
            ResourceManager.glyphid.renderPart("ArmLeftArmor");
         }

         GL11.glPopMatrix();
         GL11.glPushMatrix();
         GL11.glTranslated(-0.25, 0.625, 0.0625);
         GL11.glRotated(-10.0, 0.0, 1.0, 0.0);
         GL11.glRotated(35.0 + cy2 * 20.0, 1.0, 0.0, 0.0);
         GL11.glTranslated(0.25, -0.625, -0.0625);
         ResourceManager.glyphid.renderPart("ArmRightUpper");
         GL11.glTranslated(-0.25, 0.625, 0.4375);
         GL11.glRotated(-75.0 - cy2 * 20.0 + cy3 * 20.0, 1.0, 0.0, 0.0);
         GL11.glTranslated(0.25, -0.625, -0.4375);
         ResourceManager.glyphid.renderPart("ArmRightMid");
         GL11.glTranslated(-0.25, 0.625, 0.9375);
         GL11.glRotated(90.0 - cy3 * 45.0, 1.0, 0.0, 0.0);
         GL11.glTranslated(0.25, -0.625, -0.9375);
         ResourceManager.glyphid.renderPart("ArmRightLower");
         if ((armor & 16) > 0) {
            ResourceManager.glyphid.renderPart("ArmRightArmor");
         }

         GL11.glPopMatrix();
         GL11.glPushMatrix();
         GL11.glTranslated(0.0, 0.5, 0.25);
         GL11.glRotated(headTilt, 0.0, 0.0, 1.0);
         GL11.glTranslated(0.0, -0.5, -0.25);
         GL11.glPushMatrix();
         GL11.glTranslated(0.0, 0.5, 0.25);
         GL11.glRotated(-bite, 1.0, 0.0, 0.0);
         GL11.glTranslated(0.0, -0.5, -0.25);
         ResourceManager.glyphid.renderPart("JawTop");
         GL11.glPopMatrix();
         GL11.glPushMatrix();
         GL11.glTranslated(0.0, 0.5, 0.25);
         GL11.glRotated(bite, 0.0, 1.0, 0.0);
         GL11.glRotated(bite, 1.0, 0.0, 0.0);
         GL11.glTranslated(0.0, -0.5, -0.25);
         ResourceManager.glyphid.renderPart("JawLeft");
         GL11.glPopMatrix();
         GL11.glPushMatrix();
         GL11.glTranslated(0.0, 0.5, 0.25);
         GL11.glRotated(-bite, 0.0, 1.0, 0.0);
         GL11.glRotated(bite, 1.0, 0.0, 0.0);
         GL11.glTranslated(0.0, -0.5, -0.25);
         ResourceManager.glyphid.renderPart("JawRight");
         GL11.glPopMatrix();
         GL11.glPopMatrix();
         double steppy = 15.0;
         double bend = 60.0;

         for (int i = 0; i < 3; i++) {
            double c0 = cy0 * (i == 1 ? -1 : 1);
            double c1 = cy1 * (i == 1 ? -1 : 1);
            GL11.glPushMatrix();
            GL11.glTranslated(0.0, 0.25, 0.0);
            GL11.glRotated(i * 30 - 15 + c0 * 7.5, 0.0, 1.0, 0.0);
            GL11.glRotated(steppy + c1 * steppy, 0.0, 0.0, 1.0);
            GL11.glTranslated(0.0, -0.25, 0.0);
            ResourceManager.glyphid.renderPart("LegLeftUpper");
            GL11.glTranslated(0.5625, 0.25, 0.0);
            GL11.glRotated(-bend - c1 * steppy, 0.0, 0.0, 1.0);
            GL11.glTranslated(-0.5625, -0.25, 0.0);
            ResourceManager.glyphid.renderPart("LegLeftLower");
            GL11.glPopMatrix();
            GL11.glPushMatrix();
            GL11.glTranslated(0.0, 0.25, 0.0);
            GL11.glRotated(i * 30 - 45 + c0 * 7.5, 0.0, 1.0, 0.0);
            GL11.glRotated(-steppy + c1 * steppy, 0.0, 0.0, 1.0);
            GL11.glTranslated(0.0, -0.25, 0.0);
            ResourceManager.glyphid.renderPart("LegRightUpper");
            GL11.glTranslated(-0.5625, 0.25, 0.0);
            GL11.glRotated(bend - c1 * steppy, 0.0, 0.0, 1.0);
            GL11.glTranslated(0.5625, -0.25, 0.0);
            ResourceManager.glyphid.renderPart("LegRightLower");
            GL11.glPopMatrix();
         }

         GL11.glPopMatrix();
      }
   }
}

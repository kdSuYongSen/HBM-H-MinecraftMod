package com.hbm.render.model;

import com.hbm.main.ResourceManager;
import com.hbm.render.loader.ModelRendererObj;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.entity.Entity;
import org.lwjgl.opengl.GL11;

public class ModelArmorEnvsuit extends ModelArmorBase {
   ModelRendererObj lamps;

   public ModelArmorEnvsuit(int type) {
      super(type);
      this.head = new ModelRendererObj(ResourceManager.armor_envsuit, "Helmet");
      this.lamps = new ModelRendererObj(ResourceManager.armor_envsuit, "Lamps");
      this.body = new ModelRendererObj(ResourceManager.armor_envsuit, "Chest");
      this.leftArm = new ModelRendererObj(ResourceManager.armor_envsuit, "LeftArm").setRotationPoint(5.0F, 2.0F, 0.0F);
      this.rightArm = new ModelRendererObj(ResourceManager.armor_envsuit, "RightArm").setRotationPoint(-5.0F, 2.0F, 0.0F);
      this.leftLeg = new ModelRendererObj(ResourceManager.armor_envsuit, "LeftLeg").setRotationPoint(1.9F, 12.0F, 0.0F);
      this.rightLeg = new ModelRendererObj(ResourceManager.armor_envsuit, "RightLeg").setRotationPoint(-1.9F, 12.0F, 0.0F);
      this.leftFoot = new ModelRendererObj(ResourceManager.armor_envsuit, "LeftFoot").setRotationPoint(1.9F, 12.0F, 0.0F);
      this.rightFoot = new ModelRendererObj(ResourceManager.armor_envsuit, "RightFoot").setRotationPoint(-1.9F, 12.0F, 0.0F);
   }

   public void render(Entity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch, float scaleFactor) {
      super.setRotationAngles(limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, scaleFactor, entity);
      this.head.copyTo(this.lamps);
      GL11.glPushMatrix();
      if (this.type == 0) {
         bindTexture(ResourceManager.envsuit_helmet);
         GL11.glEnable(3042);
         OpenGlHelper.glBlendFunc(770, 771, 1, 0);
         this.head.render(scaleFactor);
         GL11.glDisable(3042);
         float lastX = OpenGlHelper.lastBrightnessX;
         float lastY = OpenGlHelper.lastBrightnessY;
         GL11.glPushAttrib(64);
         OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240.0F, 240.0F);
         GL11.glDisable(2896);
         GL11.glDisable(3553);
         GL11.glColor3f(1.0F, 1.0F, 0.8F);
         this.lamps.render(scaleFactor);
         GL11.glColor3f(1.0F, 1.0F, 1.0F);
         GL11.glEnable(3553);
         GL11.glEnable(2896);
         GL11.glPopAttrib();
         OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, lastX, lastY);
      }

      if (this.type == 1) {
         bindTexture(ResourceManager.envsuit_chest);
         this.body.render(scaleFactor);
         bindTexture(ResourceManager.envsuit_arm);
         this.leftArm.render(scaleFactor);
         this.rightArm.render(scaleFactor);
      }

      if (this.type == 2) {
         bindTexture(ResourceManager.envsuit_leg);
         this.leftLeg.render(scaleFactor);
         this.rightLeg.render(scaleFactor);
      }

      if (this.type == 3) {
         bindTexture(ResourceManager.envsuit_leg);
         this.leftFoot.render(scaleFactor);
         this.rightFoot.render(scaleFactor);
      }

      GL11.glPopMatrix();
   }
}

package com.hbm.render.model;

import com.hbm.main.ResourceManager;
import net.minecraft.client.model.ModelBase;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;
import org.lwjgl.opengl.GL11;

public class ModelTaintCrab extends ModelBase {
   public void render(Entity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch, float scaleFactor) {
      super.render(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, scaleFactor);
      GL11.glPushMatrix();
      GL11.glRotatef(90.0F, 0.0F, -1.0F, 0.0F);
      GL11.glRotatef(180.0F, 0.0F, 0.0F, 1.0F);
      GL11.glTranslatef(0.0F, -1.5F, 0.0F);
      float rot = -(MathHelper.cos(limbSwing * 0.6662F * 2.0F + 0.0F) * 0.4F) * limbSwingAmount * 57.3F;
      ResourceManager.taintcrab.renderPart("Body");
      GL11.glPushMatrix();
      GL11.glRotatef(rot, 0.0F, 1.0F, 0.0F);
      ResourceManager.taintcrab.renderPart("Legs1");
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      GL11.glRotatef(rot, 0.0F, -1.0F, 0.0F);
      ResourceManager.taintcrab.renderPart("Legs2");
      GL11.glPopMatrix();
      GL11.glPopMatrix();
   }
}

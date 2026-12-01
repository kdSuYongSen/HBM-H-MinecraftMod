// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/render/model/ModelScuttlecrab.java（1:1，仅重写包名）
package com.hbm.hashup.space.render.model;

import com.hbm.main.ResourceManager;
import net.minecraft.client.model.ModelBase;
import net.minecraft.entity.Entity;
import org.lwjgl.opengl.GL11;
import com.hbm.hashup.space.content.SpaceResources;

public class ModelScuttlecrab extends ModelBase {
   public void render(Entity entity, float limbSwing, float limbSwingAmount, float rotationYaw, float rotationHeadYaw, float rotationPitch, float scale) {
      super.render(entity, limbSwing, limbSwingAmount, rotationYaw, rotationHeadYaw, rotationPitch, scale);
      GL11.glPushMatrix();
      double cy0 = Math.sin(limbSwing * 6.0F % (Math.PI * 2));
      double cy1 = Math.sin(limbSwing * 6.0F % (Math.PI * 2) - (Math.PI * 2.0 / 5.0));
      double cy2 = Math.sin(limbSwing * 6.0F % (Math.PI * 2) - (Math.PI * 4.0 / 5.0));
      double cy3 = Math.sin(limbSwing * 6.0F % (Math.PI * 2) - (Math.PI * 6.0 / 5.0));
      double cy4 = Math.sin(limbSwing * 6.0F % (Math.PI * 2) - (Math.PI * 8.0 / 5.0));
      GL11.glRotatef(180.0F, 0.0F, 0.0F, 1.0F);
      GL11.glTranslatef(0.0F, -1.5F, 0.0F);
      SpaceResources.scuttlecrab.renderPart("Body");
      GL11.glPushMatrix();
      GL11.glTranslatef(-0.125F, 0.5625F, -0.3125F);
      GL11.glRotatef(rotationPitch, 1.0F, 0.0F, 0.0F);
      GL11.glRotatef(rotationHeadYaw, 0.0F, 1.0F, 0.0F);
      GL11.glTranslatef(0.125F, -0.5625F, 0.3125F);
      SpaceResources.scuttlecrab.renderPart("EyeL");
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      GL11.glTranslatef(0.125F, 0.5625F, -0.3125F);
      GL11.glRotatef(rotationPitch, 1.0F, 0.0F, 0.0F);
      GL11.glRotatef(rotationHeadYaw, 0.0F, 1.0F, 0.0F);
      GL11.glTranslatef(-0.125F, -0.5625F, 0.3125F);
      SpaceResources.scuttlecrab.renderPart("EyeR");
      GL11.glPopMatrix();
      SpaceResources.scuttlecrab.renderPart("ClawL");
      SpaceResources.scuttlecrab.renderPart("ClawR");
      GL11.glPushMatrix();
      GL11.glRotated(cy0 * 8.0, 0.0, 0.0, 1.0);
      SpaceResources.scuttlecrab.renderPart("LegL1");
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      GL11.glRotated(cy1 * 8.0, 0.0, 0.0, 1.0);
      SpaceResources.scuttlecrab.renderPart("LegL2");
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      GL11.glRotated(cy2 * 8.0, 0.0, 0.0, 1.0);
      SpaceResources.scuttlecrab.renderPart("LegL3");
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      GL11.glRotated(cy3 * 8.0, 0.0, 0.0, 1.0);
      SpaceResources.scuttlecrab.renderPart("LegL4");
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      GL11.glRotated(cy1 * -8.0, 0.0, 0.0, 1.0);
      SpaceResources.scuttlecrab.renderPart("LegR1");
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      GL11.glRotated(cy2 * -8.0, 0.0, 0.0, 1.0);
      SpaceResources.scuttlecrab.renderPart("LegR2");
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      GL11.glRotated(cy3 * -8.0, 0.0, 0.0, 1.0);
      SpaceResources.scuttlecrab.renderPart("LegR3");
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      GL11.glRotated(cy4 * -8.0, 0.0, 0.0, 1.0);
      SpaceResources.scuttlecrab.renderPart("LegR4");
      GL11.glPopMatrix();
      GL11.glPopMatrix();
   }
}

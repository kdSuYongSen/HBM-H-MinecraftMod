// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/render/model/ModelScutter.java（1:1，仅重写包名）
package com.hbm.hashup.space.render.model;

import com.hbm.main.ResourceManager;
import net.minecraft.client.model.ModelBase;
import net.minecraft.entity.Entity;
import org.lwjgl.opengl.GL11;
import com.hbm.hashup.space.content.SpaceResources;

public class ModelScutter extends ModelBase {
   public void render(Entity entity, float limbSwing, float limbSwingAmount, float rotationYaw, float rotationHeadYaw, float rotationPitch, float scale) {
      super.render(entity, limbSwing, limbSwingAmount, rotationYaw, rotationHeadYaw, rotationPitch, scale);
      GL11.glPushMatrix();
      double cy0 = Math.sin(limbSwing % (Math.PI * 2));
      double cy1 = Math.sin(limbSwing % (Math.PI * 2) - (Math.PI / 5));
      double cy2 = Math.sin(limbSwing % (Math.PI * 2) - (Math.PI * 2.0 / 5.0));
      double cy3 = Math.sin(limbSwing % (Math.PI * 2) - (Math.PI * 3.0 / 5.0));
      GL11.glRotatef(180.0F, 0.0F, 0.0F, 1.0F);
      GL11.glTranslatef(0.0F, -1.5F, 0.0F);
      SpaceResources.scutterfish.renderPart("body");
      GL11.glPushMatrix();
      GL11.glRotatef(rotationPitch, 1.0F, 0.0F, 0.0F);
      GL11.glRotatef(rotationHeadYaw, 0.0F, 1.0F, 0.0F);
      SpaceResources.scutterfish.renderPart("head");
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      GL11.glRotated(cy0 * 20.0, 0.0, 0.0, 1.0);
      SpaceResources.scutterfish.renderPart("leftfin1");
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      GL11.glRotated(cy0 * -20.0, 0.0, 0.0, 1.0);
      SpaceResources.scutterfish.renderPart("rightfin1");
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      GL11.glRotated(cy1 * 20.0, 0.0, 0.0, 1.0);
      SpaceResources.scutterfish.renderPart("leftfin2");
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      GL11.glRotated(cy1 * -20.0, 0.0, 0.0, 1.0);
      SpaceResources.scutterfish.renderPart("rightfin2");
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      GL11.glRotated(cy2 * 20.0, 0.0, 0.0, 1.0);
      SpaceResources.scutterfish.renderPart("leftfin3");
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      GL11.glRotated(cy2 * -20.0, 0.0, 0.0, 1.0);
      SpaceResources.scutterfish.renderPart("rightfin3");
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      GL11.glRotated(cy1 * 10.0, 0.0, 0.0, 1.0);
      GL11.glRotated(cy2 * -5.0, 1.0, 0.0, 0.0);
      SpaceResources.scutterfish.renderPart("tailmeat");
      GL11.glRotated(cy3 * -5.0, 1.0, 0.0, 0.0);
      SpaceResources.scutterfish.renderPart("tailthin");
      GL11.glPopMatrix();
      GL11.glPopMatrix();
   }
}

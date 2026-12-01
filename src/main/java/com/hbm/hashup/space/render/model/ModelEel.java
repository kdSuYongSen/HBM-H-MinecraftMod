// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/render/model/ModelEel.java（1:1，仅重写包名）
package com.hbm.hashup.space.render.model;

import com.hbm.main.ResourceManager;
import net.minecraft.client.model.ModelBase;
import net.minecraft.entity.Entity;
import org.lwjgl.opengl.GL11;
import com.hbm.hashup.space.content.SpaceResources;

public class ModelEel extends ModelBase {
   public void render(Entity entity, float limbSwing, float limbSwingAmount, float rotationYaw, float rotationHeadYaw, float rotationPitch, float scale) {
      super.render(entity, limbSwing, limbSwingAmount, rotationYaw, rotationHeadYaw, rotationPitch, scale);
      GL11.glPushMatrix();
      double cy0 = Math.sin(limbSwing % (Math.PI * 2));
      double cy1 = Math.sin(limbSwing % (Math.PI * 2) - (Math.PI / 5));
      double cy2 = Math.sin(limbSwing % (Math.PI * 2) - (Math.PI * 2.0 / 5.0));
      double cy3 = Math.sin(limbSwing % (Math.PI * 2) - (Math.PI * 3.0 / 5.0));
      GL11.glTranslatef(0.0F, 1.5F, 0.0F);
      GL11.glRotatef(180.0F, 0.0F, 0.0F, 1.0F);
      GL11.glPushMatrix();
      GL11.glRotatef(rotationPitch * 0.2F, -1.0F, 0.0F, 0.0F);
      GL11.glRotatef(0.0F, 0.0F, 0.0F, 0.0F);
      SpaceResources.sifter_eel.renderPart("head");
      SpaceResources.sifter_eel.renderPart("jaw");
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      GL11.glRotated(cy0 * 20.0, 1.0, 0.0, 0.0);
      SpaceResources.sifter_eel.renderPart("finL");
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      GL11.glRotated(cy0 * -20.0, 1.0, 0.0, 0.0);
      SpaceResources.sifter_eel.renderPart("finR");
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      SpaceResources.sifter_eel.renderPart("frontbodyseg");
      GL11.glRotated(cy1 * 10.0, 0.0, 1.0, 0.0);
      GL11.glRotated(cy2 * -2.0, 0.0, 1.0, 0.0);
      SpaceResources.sifter_eel.renderPart("topfinfront");
      SpaceResources.sifter_eel.renderPart("midbodyseg");
      GL11.glRotated(cy3 * -2.0, 0.0, 1.0, 0.0);
      SpaceResources.sifter_eel.renderPart("topfinmid");
      SpaceResources.sifter_eel.renderPart("topfinmidlast");
      GL11.glRotated(cy1 * -6.0, 0.0, 1.0, 0.0);
      SpaceResources.sifter_eel.renderPart("midbodysegtwo");
      SpaceResources.sifter_eel.renderPart("bottomfinfront");
      SpaceResources.sifter_eel.renderPart("bottomfinmid");
      SpaceResources.sifter_eel.renderPart("bottomfinmidlast");
      GL11.glRotated(cy2 * -4.0, 0.0, 1.0, 0.0);
      SpaceResources.sifter_eel.renderPart("topfinlast");
      SpaceResources.sifter_eel.renderPart("bottomfinlast");
      SpaceResources.sifter_eel.renderPart("endbodyseg");
      GL11.glRotated(cy3 * -6.0, 0.0, 1.0, 0.0);
      SpaceResources.sifter_eel.renderPart("tail");
      SpaceResources.sifter_eel.renderPart("tailbodyseg");
      GL11.glRotated(cy1 * -3.0, 0.0, 1.0, 0.0);
      SpaceResources.sifter_eel.renderPart("tailtipseg");
      GL11.glPopMatrix();
      GL11.glPopMatrix();
   }
}

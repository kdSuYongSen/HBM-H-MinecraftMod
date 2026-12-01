// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/render/model/ModelSifterEel.java（1:1，仅重写包名）
package com.hbm.hashup.space.render.model;

import com.hbm.main.ResourceManager;
import net.minecraft.client.model.ModelBase;
import net.minecraft.entity.Entity;
import org.lwjgl.opengl.GL11;
import com.hbm.hashup.space.content.SpaceResources;

public class ModelSifterEel extends ModelBase {
   public void render(Entity entity, float limbSwing, float limbSwingAmount, float rotationYaw, float rotationHeadYaw, float rotationPitch, float scale) {
      super.render(entity, limbSwing, limbSwingAmount, rotationYaw, rotationHeadYaw, rotationPitch, scale);
      GL11.glPushMatrix();
      double cy0 = Math.sin(limbSwing % (Math.PI * 2));
      double cy1 = Math.sin(limbSwing % (Math.PI * 2) - (Math.PI / 5));
      double cy2 = Math.sin(limbSwing % (Math.PI * 2) - (Math.PI * 2.0 / 5.0));
      double cy3 = Math.sin(limbSwing % (Math.PI * 2) - (Math.PI * 3.0 / 5.0));
      double cy4 = Math.sin(limbSwing % (Math.PI * 2) - (Math.PI * 9.0 / 10.0));
      double cy5 = Math.sin(limbSwing % (Math.PI * 2) - (Math.PI * 6.0 / 5.0));
      double cy6 = Math.sin(limbSwing % (Math.PI * 2) - (Math.PI * 3.0 / 2.0));
      double cy7 = Math.sin(limbSwing % (Math.PI * 2) - 5.969026041820607);
      GL11.glRotatef(180.0F, 0.0F, 0.0F, 1.0F);
      GL11.glTranslatef(0.0F, -1.5F, 0.0F);
      GL11.glPushMatrix();
      GL11.glTranslatef(0.0F, 0.0F, -0.5F);
      GL11.glRotatef(rotationPitch, 1.0F, 0.0F, 0.0F);
      GL11.glRotatef(rotationHeadYaw, 0.0F, 1.0F, 0.0F);
      GL11.glTranslatef(0.0F, 0.0F, 0.5F);
      SpaceResources.sifter_eel.renderPart("Head");
      SpaceResources.sifter_eel.renderPart("Jaw");
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      GL11.glRotated(cy0 * 20.0, 1.0, 0.0, 0.0);
      SpaceResources.sifter_eel.renderPart("FinL");
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      GL11.glRotated(cy0 * -20.0, 1.0, 0.0, 0.0);
      SpaceResources.sifter_eel.renderPart("FinR");
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      SpaceResources.sifter_eel.renderPart("Body1");
      GL11.glRotated(cy1 * 10.0, 0.0, 1.0, 0.0);
      GL11.glRotated(cy2 * -2.0, 0.0, 1.0, 0.0);
      SpaceResources.sifter_eel.renderPart("Dorsal1");
      SpaceResources.sifter_eel.renderPart("Body2");
      GL11.glRotated(cy3 * -2.0, 0.0, 1.0, 0.0);
      SpaceResources.sifter_eel.renderPart("Dorsal2");
      SpaceResources.sifter_eel.renderPart("Dorsal3");
      GL11.glRotated(cy4 * -6.0, 0.0, 1.0, 0.0);
      SpaceResources.sifter_eel.renderPart("Body3");
      SpaceResources.sifter_eel.renderPart("Ventral1");
      SpaceResources.sifter_eel.renderPart("Ventral2");
      SpaceResources.sifter_eel.renderPart("Ventral3");
      GL11.glRotated(cy5 * -4.0, 0.0, 1.0, 0.0);
      SpaceResources.sifter_eel.renderPart("Dorsal4");
      SpaceResources.sifter_eel.renderPart("Ventral4");
      SpaceResources.sifter_eel.renderPart("Body4");
      GL11.glRotated(cy6 * -6.0, 0.0, 1.0, 0.0);
      SpaceResources.sifter_eel.renderPart("Body5");
      SpaceResources.sifter_eel.renderPart("Body6");
      GL11.glRotated(cy7 * -5.0, 0.0, 1.0, 0.0);
      SpaceResources.sifter_eel.renderPart("Tail");
      GL11.glPopMatrix();
      GL11.glPopMatrix();
   }
}

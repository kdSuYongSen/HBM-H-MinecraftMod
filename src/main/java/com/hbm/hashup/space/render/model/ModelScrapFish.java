// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/render/model/ModelScrapFish.java（1:1，仅重写包名）
package com.hbm.hashup.space.render.model;

import com.hbm.main.ResourceManager;
import net.minecraft.client.model.ModelBase;
import net.minecraft.entity.Entity;
import org.lwjgl.opengl.GL11;
import com.hbm.hashup.space.content.SpaceResources;

public class ModelScrapFish extends ModelBase {
   public void render(Entity entity, float limbSwing, float limbSwingAmount, float rotationYaw, float rotationHeadYaw, float rotationPitch, float scale) {
      super.render(entity, limbSwing, limbSwingAmount, rotationYaw, rotationHeadYaw, rotationPitch, scale);
      GL11.glPushMatrix();
      double cy0 = Math.sin(limbSwing % (Math.PI * 2));
      double cy1 = Math.sin(limbSwing % (Math.PI * 2) - (Math.PI / 5));
      double cy2 = Math.sin(limbSwing % (Math.PI * 2) - (Math.PI * 2.0 / 5.0));
      double cy3 = Math.sin(limbSwing % (Math.PI * 2) - (Math.PI * 3.0 / 5.0));
      double cy4 = Math.sin(limbSwing % (Math.PI * 2) - (Math.PI * 4.0 / 5.0));
      double cy5 = Math.sin(limbSwing % (Math.PI * 2) - Math.PI);
      GL11.glRotatef(180.0F, 0.0F, 0.0F, 1.0F);
      GL11.glTranslatef(0.0F, -1.5F, 0.0F);
      SpaceResources.scrapfish.renderPart("Body");
      GL11.glPushMatrix();
      GL11.glTranslatef(0.0F, 0.0F, -0.3125F);
      GL11.glRotatef(rotationPitch, 1.0F, 0.0F, 0.0F);
      GL11.glRotatef(rotationHeadYaw, 0.0F, 1.0F, 0.0F);
      GL11.glTranslatef(0.0F, 0.0F, 0.3125F);
      SpaceResources.scrapfish.renderPart("Head");
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      GL11.glRotated(cy0 * 20.0, 1.0, 0.0, 0.0);
      SpaceResources.scrapfish.renderPart("FinL");
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      GL11.glRotated(cy0 * -20.0, 1.0, 0.0, 0.0);
      SpaceResources.scrapfish.renderPart("FinR");
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      GL11.glRotated(cy1 * 20.0, 1.0, 0.0, 0.0);
      SpaceResources.scrapfish.renderPart("VentralFL");
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      GL11.glRotated(cy1 * -20.0, 1.0, 0.0, 0.0);
      SpaceResources.scrapfish.renderPart("VentralFR");
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      GL11.glRotated(cy2 * 20.0, 1.0, 0.0, 0.0);
      SpaceResources.scrapfish.renderPart("VentralBL");
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      GL11.glRotated(cy2 * -20.0, 1.0, 0.0, 0.0);
      SpaceResources.scrapfish.renderPart("VentralBR");
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      GL11.glRotated(cy3 * 10.0, 0.0, 1.0, 0.0);
      SpaceResources.scrapfish.renderPart("Dorsal");
      GL11.glRotated(cy4 * 6.0, 0.0, 1.0, 0.0);
      SpaceResources.scrapfish.renderPart("Tail");
      GL11.glRotated(cy5 * 4.0, 0.0, 1.0, 0.0);
      SpaceResources.scrapfish.renderPart("TailFin");
      GL11.glPopMatrix();
      GL11.glPopMatrix();
   }
}

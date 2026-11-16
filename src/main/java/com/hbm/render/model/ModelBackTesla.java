package com.hbm.render.model;

import com.hbm.main.ResourceManager;
import com.hbm.render.loader.ModelRendererObj;
import net.minecraft.entity.Entity;
import org.lwjgl.opengl.GL11;

public class ModelBackTesla extends ModelArmorBase {
   public ModelBackTesla() {
      super(1);
      this.body = new ModelRendererObj(ResourceManager.armor_mod_tesla);
   }

   public void render(Entity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch, float scaleFactor) {
      super.setRotationAngles(limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, scaleFactor, entity);
      GL11.glPushMatrix();
      GL11.glShadeModel(7425);
      bindTexture(ResourceManager.mod_tesla);
      this.body.render(scaleFactor);
      GL11.glShadeModel(7424);
      GL11.glPopMatrix();
   }
}

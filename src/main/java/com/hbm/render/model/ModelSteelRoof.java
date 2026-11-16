package com.hbm.render.model;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;

public class ModelSteelRoof extends ModelBase {
   ModelRenderer Shape1;
   ModelRenderer Shape2;
   ModelRenderer Shape3;

   public ModelSteelRoof() {
      this.textureWidth = 64;
      this.textureHeight = 32;
      this.Shape1 = new ModelRenderer(this, 0, 0);
      this.Shape1.addBox(0.0F, 0.0F, 0.0F, 16, 1, 16);
      this.Shape1.setRotationPoint(-8.0F, 23.0F, -8.0F);
      this.Shape1.setTextureSize(64, 32);
      this.Shape1.mirror = true;
      setRotation(this.Shape1, 0.0F, 0.0F, 0.0F);
      this.Shape2 = new ModelRenderer(this, 30, 15);
      this.Shape2.addBox(0.0F, 0.0F, 0.0F, 1, 1, 16);
      this.Shape2.setRotationPoint(-3.0F, 22.0F, -8.0F);
      this.Shape2.setTextureSize(64, 32);
      this.Shape2.mirror = true;
      setRotation(this.Shape2, 0.0F, 0.0F, 0.0F);
      this.Shape3 = new ModelRenderer(this, 0, 17);
      this.Shape3.addBox(0.0F, 0.0F, 0.0F, 16, 2, 2);
      this.Shape3.setRotationPoint(-8.0F, 21.0F, 2.0F);
      this.Shape3.setTextureSize(64, 32);
      this.Shape3.mirror = true;
      setRotation(this.Shape3, 0.0F, 0.0F, 0.0F);
   }

   public void render(Entity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch, float scaleFactor) {
      this.renderModel(scaleFactor);
   }

   public void renderModel(float scaleFactor) {
      this.Shape1.render(scaleFactor);
      this.Shape2.render(scaleFactor);
      this.Shape3.render(scaleFactor);
   }

   private static void setRotation(ModelRenderer model, float x, float y, float z) {
      model.rotateAngleX = x;
      model.rotateAngleY = y;
      model.rotateAngleZ = z;
   }
}

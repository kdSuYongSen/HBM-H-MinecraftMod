package com.hbm.render.model;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;

public class ModelPoleTop extends ModelBase {
   ModelRenderer Shape1;
   ModelRenderer Shape2;
   ModelRenderer Shape3;
   ModelRenderer Shape4;
   ModelRenderer Shape5;
   ModelRenderer Shape6;

   public ModelPoleTop() {
      this.textureWidth = 64;
      this.textureHeight = 64;
      this.Shape1 = new ModelRenderer(this, 0, 1);
      this.Shape1.addBox(0.0F, 0.0F, 0.0F, 12, 8, 12);
      this.Shape1.setRotationPoint(-6.0F, 16.0F, -6.0F);
      this.Shape1.setTextureSize(64, 64);
      this.Shape1.mirror = true;
      setRotation(this.Shape1, 0.0F, 0.0F, 0.0F);
      this.Shape2 = new ModelRenderer(this, 0, 23);
      this.Shape2.addBox(0.0F, 0.0F, 0.0F, 4, 16, 4);
      this.Shape2.setRotationPoint(4.0F, 4.0F, -8.0F);
      this.Shape2.setTextureSize(64, 64);
      this.Shape2.mirror = true;
      setRotation(this.Shape2, 0.0F, 0.0F, 0.0F);
      this.Shape3 = new ModelRenderer(this, 0, 23);
      this.Shape3.addBox(0.0F, 0.0F, 0.0F, 4, 16, 4);
      this.Shape3.setRotationPoint(4.0F, 4.0F, 4.0F);
      this.Shape3.setTextureSize(64, 64);
      this.Shape3.mirror = true;
      setRotation(this.Shape3, 0.0F, 0.0F, 0.0F);
      this.Shape4 = new ModelRenderer(this, 0, 23);
      this.Shape4.addBox(0.0F, 0.0F, 0.0F, 4, 16, 4);
      this.Shape4.setRotationPoint(-8.0F, 4.0F, -8.0F);
      this.Shape4.setTextureSize(64, 64);
      this.Shape4.mirror = true;
      setRotation(this.Shape4, 0.0F, 0.0F, 0.0F);
      this.Shape5 = new ModelRenderer(this, 0, 23);
      this.Shape5.addBox(0.0F, 0.0F, 0.0F, 4, 16, 4);
      this.Shape5.setRotationPoint(-8.0F, 4.0F, 4.0F);
      this.Shape5.setTextureSize(64, 64);
      this.Shape5.mirror = true;
      setRotation(this.Shape5, 0.0F, 0.0F, 0.0F);
      this.Shape6 = new ModelRenderer(this, 0, 47);
      this.Shape6.addBox(0.0F, 0.0F, 0.0F, 4, 2, 4);
      this.Shape6.setRotationPoint(-2.0F, 14.0F, -2.0F);
      this.Shape6.setTextureSize(64, 64);
      this.Shape6.mirror = true;
      setRotation(this.Shape6, 0.0F, 0.0F, 0.0F);
   }

   public void render(Entity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch, float scaleFactor) {
      this.renderModel(scaleFactor);
   }

   public void renderModel(float scaleFactor) {
      this.Shape1.render(scaleFactor);
      this.Shape2.render(scaleFactor);
      this.Shape3.render(scaleFactor);
      this.Shape4.render(scaleFactor);
      this.Shape5.render(scaleFactor);
      this.Shape6.render(scaleFactor);
   }

   private static void setRotation(ModelRenderer model, float x, float y, float z) {
      model.rotateAngleX = x;
      model.rotateAngleY = y;
      model.rotateAngleZ = z;
   }
}

package com.hbm.render.model;

import com.hbm.entity.mob.EntityPigeon;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;

public class ModelPigeon extends ModelBase {
   public ModelRenderer head = new ModelRenderer(this, 0, 0);
   public ModelRenderer beak;
   public ModelRenderer body;
   public ModelRenderer bodyFat;
   public ModelRenderer leftLeg;
   public ModelRenderer rightLeg;
   public ModelRenderer leftWing;
   public ModelRenderer rightWing;
   public ModelRenderer ass;
   public ModelRenderer feathers;

   public ModelPigeon() {
      this.head.addBox(-2.0F, -6.0F, -2.0F, 4, 6, 4);
      this.head.setRotationPoint(0.0F, 16.0F, -2.0F);
      this.beak = new ModelRenderer(this, 14, 0);
      this.beak.addBox(-1.0F, -4.0F, -4.0F, 2, 2, 2);
      this.beak.setRotationPoint(0.0F, 16.0F, -2.0F);
      this.body = new ModelRenderer(this, 0, 10);
      this.body.addBox(-3.0F, -3.0F, -4.0F, 6, 6, 8, 0.0F);
      this.body.setRotationPoint(0.0F, 17.0F, 0.0F);
      this.bodyFat = new ModelRenderer(this, 0, 10);
      this.bodyFat.addBox(-3.0F, -3.0F, -4.0F, 6, 6, 8, 1.0F);
      this.bodyFat.setRotationPoint(0.0F, 17.0F, 0.0F);
      this.ass = new ModelRenderer(this, 0, 24);
      this.ass.addBox(-2.0F, -2.0F, -2.0F, 4, 4, 4);
      this.ass.setRotationPoint(0.0F, 20.0F, 4.0F);
      this.feathers = new ModelRenderer(this, 16, 24);
      this.feathers.addBox(-1.0F, -0.5F, -2.0F, 2, 1, 4);
      this.feathers.setRotationPoint(0.0F, 21.5F, 7.5F);
      this.leftLeg = new ModelRenderer(this, 20, 0);
      this.leftLeg.addBox(-1.0F, 0.0F, 0.0F, 2, 4, 2);
      this.leftLeg.setRotationPoint(1.0F, 20.0F, -1.0F);
      this.rightLeg = new ModelRenderer(this, 20, 0);
      this.rightLeg.addBox(-1.0F, 0.0F, 0.0F, 2, 4, 2);
      this.rightLeg.setRotationPoint(-1.0F, 20.0F, -1.0F);
      this.leftWing = new ModelRenderer(this, 28, 0);
      this.leftWing.addBox(0.0F, 0.0F, -3.0F, 1, 4, 6);
      this.leftWing.setRotationPoint(3.0F, -2.0F, 0.0F);
      this.rightWing = new ModelRenderer(this, 28, 10);
      this.rightWing.addBox(-1.0F, 0.0F, -3.0F, 1, 4, 6);
      this.rightWing.setRotationPoint(-3.0F, -2.0F, 0.0F);
      this.body.addChild(this.leftWing);
      this.body.addChild(this.rightWing);
      this.bodyFat.addChild(this.leftWing);
      this.bodyFat.addChild(this.rightWing);
   }

   public void setRotationAngles(float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch, float scaleFactor, Entity entity) {
      this.head.rotateAngleX = this.beak.rotateAngleX = headPitch / (180.0F / (float)Math.PI);
      this.head.rotateAngleY = this.beak.rotateAngleY = netHeadYaw / (180.0F / (float)Math.PI);
      this.body.rotateAngleX = this.bodyFat.rotateAngleX = this.ass.rotateAngleX = (float) (-Math.PI / 4);
      this.feathers.rotateAngleX = (float) (-Math.PI / 8);
      this.rightLeg.rotateAngleX = MathHelper.cos(limbSwing * 0.6662F) * 1.4F * limbSwingAmount;
      this.leftLeg.rotateAngleX = MathHelper.cos(limbSwing * 0.6662F + (float) Math.PI) * 1.4F * limbSwingAmount;
      this.rightWing.rotateAngleZ = ageInTicks;
      this.leftWing.rotateAngleZ = -ageInTicks;
      if (((EntityPigeon)entity).isFat()) {
         this.head.rotationPointZ = -4.0F;
         this.beak.rotationPointZ = -4.0F;
         this.ass.rotationPointZ = 5.0F;
         this.feathers.rotationPointZ = 8.5F;
         this.leftWing.rotationPointX = 4.0F;
         this.rightWing.rotationPointX = -4.0F;
      } else {
         this.head.rotationPointZ = -2.0F;
         this.beak.rotationPointZ = -2.0F;
         this.ass.rotationPointZ = 4.0F;
         this.feathers.rotationPointZ = 7.5F;
         this.leftWing.rotationPointX = 3.0F;
         this.rightWing.rotationPointX = -3.0F;
      }
   }

   public void render(Entity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch, float scaleFactor) {
      this.setRotationAngles(limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, scaleFactor, entity);
      this.head.render(scaleFactor);
      this.beak.render(scaleFactor);
      if (((EntityPigeon)entity).isFat()) {
         this.bodyFat.render(scaleFactor);
      } else {
         this.body.render(scaleFactor);
      }

      this.rightLeg.render(scaleFactor);
      this.leftLeg.render(scaleFactor);
      this.ass.render(scaleFactor);
      this.feathers.render(scaleFactor);
   }
}

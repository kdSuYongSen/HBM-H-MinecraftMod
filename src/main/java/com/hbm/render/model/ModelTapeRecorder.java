package com.hbm.render.model;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;

public class ModelTapeRecorder extends ModelBase {
   ModelRenderer Base;
   ModelRenderer Tape;
   ModelRenderer Part1;
   ModelRenderer Part2;

   public ModelTapeRecorder() {
      this.textureWidth = 128;
      this.textureHeight = 64;
      this.Base = new ModelRenderer(this, 0, 0);
      this.Base.addBox(0.0F, 0.0F, 0.0F, 16, 16, 12);
      this.Base.setRotationPoint(-8.0F, 8.0F, -4.0F);
      this.Base.setTextureSize(128, 64);
      this.Base.mirror = true;
      setRotation(this.Base, 0.0F, 0.0F, 0.0F);
      this.Tape = new ModelRenderer(this, 0, 28);
      this.Tape.addBox(0.0F, 0.0F, 0.0F, 8, 0, 2);
      this.Tape.setRotationPoint(-4.0F, 11.0F, -6.0F);
      this.Tape.setTextureSize(128, 64);
      this.Tape.mirror = true;
      setRotation(this.Tape, 0.0F, 0.0F, 0.0F);
      this.Part1 = new ModelRenderer(this, 9, 42);
      this.Part1.addBox(0.0F, 0.0F, 0.0F, 6, 6, 2);
      this.Part1.setRotationPoint(-7.0F, 11.0F, -6.0F);
      this.Part1.setTextureSize(128, 64);
      this.Part1.mirror = true;
      setRotation(this.Part1, 0.0F, 0.0F, 0.0F);
      this.Part2 = new ModelRenderer(this, 44, 42);
      this.Part2.addBox(0.0F, 0.0F, 0.0F, 6, 6, 2);
      this.Part2.setRotationPoint(1.0F, 11.0F, -6.0F);
      this.Part2.setTextureSize(128, 64);
      this.Part2.mirror = true;
      setRotation(this.Part2, 0.0F, 0.0F, 0.0F);
   }

   public void render(Entity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch, float scaleFactor) {
      this.renderModel(scaleFactor);
   }

   public void renderModel(float scaleFactor) {
      this.Base.render(scaleFactor);
      this.Tape.render(scaleFactor);
      this.Part1.render(scaleFactor);
      this.Part2.render(scaleFactor);
   }

   private static void setRotation(ModelRenderer model, float x, float y, float z) {
      model.rotateAngleX = x;
      model.rotateAngleY = y;
      model.rotateAngleZ = z;
   }
}

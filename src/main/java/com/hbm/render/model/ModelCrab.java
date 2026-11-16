package com.hbm.render.model;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;
import org.lwjgl.opengl.GL11;

public class ModelCrab extends ModelBase {
   public ModelRenderer[] crabModel;

   public ModelCrab() {
      this.textureWidth = 64;
      this.textureHeight = 32;
      this.crabModel = new ModelRenderer[20];
      this.crabModel[0] = new ModelRenderer(this, 1, 1);
      this.crabModel[1] = new ModelRenderer(this, 17, 1);
      this.crabModel[2] = new ModelRenderer(this, 33, 1);
      this.crabModel[3] = new ModelRenderer(this, 49, 1);
      this.crabModel[4] = new ModelRenderer(this, 1, 9);
      this.crabModel[5] = new ModelRenderer(this, 25, 9);
      this.crabModel[6] = new ModelRenderer(this, 41, 9);
      this.crabModel[7] = new ModelRenderer(this, 1, 17);
      this.crabModel[8] = new ModelRenderer(this, 17, 17);
      this.crabModel[9] = new ModelRenderer(this, 57, 9);
      this.crabModel[10] = new ModelRenderer(this, 33, 17);
      this.crabModel[11] = new ModelRenderer(this, 41, 17);
      this.crabModel[12] = new ModelRenderer(this, 49, 17);
      this.crabModel[13] = new ModelRenderer(this, 17, 1);
      this.crabModel[14] = new ModelRenderer(this, 33, 9);
      this.crabModel[15] = new ModelRenderer(this, 49, 9);
      this.crabModel[16] = new ModelRenderer(this, 9, 17);
      this.crabModel[17] = new ModelRenderer(this, 1, 25);
      this.crabModel[18] = new ModelRenderer(this, 17, 25);
      this.crabModel[19] = new ModelRenderer(this, 33, 25);
      this.crabModel[0].addBox(0.0F, 0.0F, 0.0F, 4, 1, 4, 0.0F);
      this.crabModel[0].setRotationPoint(-2.0F, -3.0F, -2.0F);
      this.crabModel[1].addBox(0.0F, 0.0F, 0.0F, 4, 1, 6, 0.0F);
      this.crabModel[1].setRotationPoint(-2.0F, -4.0F, -3.0F);
      this.crabModel[2].addBox(0.0F, 0.0F, 0.0F, 3, 1, 3, 0.0F);
      this.crabModel[2].setRotationPoint(-1.5F, -5.0F, -1.5F);
      this.crabModel[3].addBox(0.0F, 0.0F, 0.0F, 4, 1, 2, 0.0F);
      this.crabModel[3].setRotationPoint(-2.0F, -4.5F, -1.0F);
      this.crabModel[4].addBox(0.0F, 0.0F, 0.0F, 6, 1, 4, 0.0F);
      this.crabModel[4].setRotationPoint(-3.0F, -4.0F, -2.0F);
      this.crabModel[5].addBox(-0.5F, 0.0F, 2.0F, 1, 1, 3, 0.0F);
      this.crabModel[5].setRotationPoint(0.0F, -3.0F, 0.0F);
      this.crabModel[5].rotateAngleX = -0.17453294F;
      this.crabModel[5].rotateAngleY = (float) (Math.PI / 4);
      this.crabModel[10].addBox(-0.5F, 1.0F, 4.0F, 1, 3, 1, 0.0F);
      this.crabModel[10].setRotationPoint(0.0F, -3.0F, 0.0F);
      this.crabModel[10].rotateAngleX = 0.17453294F;
      this.crabModel[10].rotateAngleY = (float) (Math.PI / 4);
      this.crabModel[6].addBox(-0.5F, 0.0F, 2.0F, 1, 1, 3, 0.0F);
      this.crabModel[6].setRotationPoint(0.0F, -3.0F, 0.0F);
      this.crabModel[6].rotateAngleX = -0.17453294F;
      this.crabModel[6].rotateAngleY = (float) (-Math.PI / 4);
      this.crabModel[9].addBox(-0.5F, 1.0F, 4.0F, 1, 3, 1, 0.0F);
      this.crabModel[9].setRotationPoint(0.0F, -3.0F, 0.0F);
      this.crabModel[9].rotateAngleX = 0.17453294F;
      this.crabModel[9].rotateAngleY = (float) (-Math.PI / 4);
      this.crabModel[7].addBox(-0.5F, 0.0F, 2.0F, 1, 1, 3, 0.0F);
      this.crabModel[7].setRotationPoint(0.0F, -3.0F, 0.0F);
      this.crabModel[7].rotateAngleX = -0.17453294F;
      this.crabModel[7].rotateAngleY = (float) (-Math.PI * 3.0 / 4.0);
      this.crabModel[11].addBox(-0.5F, 1.0F, 4.0F, 1, 3, 1, 0.0F);
      this.crabModel[11].setRotationPoint(0.0F, -3.0F, 0.0F);
      this.crabModel[11].rotateAngleX = 0.17453294F;
      this.crabModel[11].rotateAngleY = (float) (-Math.PI * 3.0 / 4.0);
      this.crabModel[8].addBox(-0.5F, 0.0F, 2.0F, 1, 1, 3, 0.0F);
      this.crabModel[8].setRotationPoint(0.0F, -3.0F, 0.0F);
      this.crabModel[8].rotateAngleX = -0.17453294F;
      this.crabModel[8].rotateAngleY = (float) (Math.PI * 3.0 / 4.0);
      this.crabModel[12].addBox(-0.5F, 1.0F, 4.0F, 1, 3, 1, 0.0F);
      this.crabModel[12].setRotationPoint(0.0F, -3.0F, 0.0F);
      this.crabModel[12].rotateAngleX = 0.17453294F;
      this.crabModel[12].rotateAngleY = (float) (Math.PI * 3.0 / 4.0);
      this.crabModel[13].addBox(-0.5F, 0.0F, 1.5F, 1, 1, 1, 0.0F);
      this.crabModel[13].setRotationPoint(0.0F, -3.0F, 0.0F);
      this.crabModel[13].rotateAngleX = -0.43633232F;
      this.crabModel[13].rotateAngleY = (float) (-Math.PI * 2.0 / 9.0);
      this.crabModel[14].addBox(-0.5F, 0.0F, 1.5F, 1, 1, 1, 0.0F);
      this.crabModel[14].setRotationPoint(0.0F, -3.0F, 0.0F);
      this.crabModel[14].rotateAngleX = -0.43633232F;
      this.crabModel[14].rotateAngleY = 0.87266463F;
      this.crabModel[15].addBox(-0.5F, 0.0F, 1.5F, 1, 1, 1, 0.0F);
      this.crabModel[15].setRotationPoint(0.0F, -3.0F, 0.0F);
      this.crabModel[15].rotateAngleX = -0.43633232F;
      this.crabModel[15].rotateAngleY = -2.268928F;
      this.crabModel[16].addBox(-0.5F, 0.0F, 1.5F, 1, 1, 1, 0.0F);
      this.crabModel[16].setRotationPoint(0.0F, -3.0F, 0.0F);
      this.crabModel[16].rotateAngleX = -0.43633232F;
      this.crabModel[16].rotateAngleY = (float) (Math.PI * 7.0 / 9.0);
      this.crabModel[17].addBox(0.0F, 0.0F, 0.0F, 2, 1, 4, 0.0F);
      this.crabModel[17].setRotationPoint(-1.0F, -4.5F, -2.0F);
      this.crabModel[18].addBox(0.0F, 0.0F, 0.0F, 5, 1, 3, 0.0F);
      this.crabModel[18].setRotationPoint(-2.5F, -3.5F, -1.5F);
      this.crabModel[19].addBox(0.0F, 0.0F, 0.0F, 3, 1, 5, 0.0F);
      this.crabModel[19].setRotationPoint(-1.5F, -3.5F, -2.5F);

      for (int i = 0; i < 20; i++) {
         this.crabModel[i].setTextureSize(this.textureWidth, this.textureHeight);
         this.crabModel[i].mirror = true;
      }
   }

   public void setRotationAngles(float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch, float scaleFactor, Entity entity) {
      this.crabModel[10].rotateAngleY = (float) (Math.PI / 4);
      this.crabModel[9].rotateAngleY = (float) (-Math.PI / 4);
      this.crabModel[11].rotateAngleY = (float) (-Math.PI * 3.0 / 4.0);
      this.crabModel[12].rotateAngleY = (float) (Math.PI * 3.0 / 4.0);
      this.crabModel[5].rotateAngleY = this.crabModel[10].rotateAngleY;
      this.crabModel[6].rotateAngleY = this.crabModel[9].rotateAngleY;
      this.crabModel[7].rotateAngleY = this.crabModel[11].rotateAngleY;
      this.crabModel[8].rotateAngleY = this.crabModel[12].rotateAngleY;
      float f9 = -(MathHelper.cos(limbSwing * 0.6662F * 2.0F + 0.0F) * 0.4F) * limbSwingAmount * 1.5F;
      this.crabModel[10].rotateAngleY += f9;
      this.crabModel[9].rotateAngleY -= f9;
      this.crabModel[11].rotateAngleY -= f9;
      this.crabModel[12].rotateAngleY += f9;
      this.crabModel[5].rotateAngleY = this.crabModel[10].rotateAngleY;
      this.crabModel[6].rotateAngleY = this.crabModel[9].rotateAngleY;
      this.crabModel[7].rotateAngleY = this.crabModel[11].rotateAngleY;
      this.crabModel[8].rotateAngleY = this.crabModel[12].rotateAngleY;
   }

   public void render(Entity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch, float scaleFactor) {
      this.renderAll(scaleFactor);
   }

   public void renderAll(float scaleFactor) {
      GL11.glPushMatrix();
      GL11.glTranslatef(0.0F, 1.5F, 0.0F);
      GL11.glRotatef(-90.0F, 0.0F, 1.0F, 0.0F);

      for (int i = 0; i < 20; i++) {
         this.crabModel[i].render(scaleFactor);
      }

      GL11.glPopMatrix();
   }
}

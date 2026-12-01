// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/render/model/ModelPylon.java（1:1，仅重写包名）
package com.hbm.hashup.space.render.model;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;

public class ModelPylon extends ModelBase {
   public ModelRenderer[] pylonModel;

   public ModelPylon() {
      this.textureWidth = 64;
      this.textureHeight = 128;
      this.pylonModel = new ModelRenderer[4];
      this.pylonModel[0] = new ModelRenderer(this, 0, 96);
      this.pylonModel[1] = new ModelRenderer(this, 1, 1);
      this.pylonModel[2] = new ModelRenderer(this, 24, 1);
      this.pylonModel[3] = new ModelRenderer(this, 25, 17);
      this.pylonModel[0].addBox(0.0F, 0.0F, 0.0F, 16, 16, 16, 0.0F);
      this.pylonModel[0].setRotationPoint(-8.0F, -6.0F, -8.0F);
      this.pylonModel[1].addBox(0.0F, 0.0F, 0.0F, 4, 73, 4, 0.0F);
      this.pylonModel[1].setRotationPoint(-2.0F, -79.0F, -2.0F);
      this.pylonModel[2].addBox(0.0F, 0.0F, 0.0F, 6, 4, 6, 0.0F);
      this.pylonModel[2].setRotationPoint(-3.0F, -74.0F, -3.0F);
      this.pylonModel[3].addBox(0.0F, 0.0F, 0.0F, 6, 2, 6, 0.0F);
      this.pylonModel[3].setRotationPoint(-3.0F, -78.0F, -3.0F);

      for (ModelRenderer modelRenderer : this.pylonModel) {
         modelRenderer.setTextureSize(this.textureWidth, this.textureHeight);
         modelRenderer.mirror = true;
      }
   }

   public void render(Entity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch, float scaleFactor) {
      for (int i = 0; i < 4; i++) {
         this.pylonModel[i].render(scaleFactor);
      }
   }

   public void renderAll(float scaleFactor) {
      for (int i = 0; i < 4; i++) {
         this.pylonModel[i].render(scaleFactor);
      }
   }
}

// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/render/model/ModelMoonCow.java（1:1，仅重写包名）
package com.hbm.hashup.space.render.model;

import com.hbm.hashup.space.util.SpaceRenderUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelCow;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class ModelMoonCow extends ModelCow {
   private static ResourceLocation glass = new ResourceLocation("hbm", "textures/blocks/glass_boron.png");

   public void render(Entity entity, float f, float f1, float f2, float f3, float f4, float f5) {
      super.render(entity, f, f1, f2, f3, f4, f5);
      GL11.glPushMatrix();
      Minecraft.getMinecraft().renderEngine.bindTexture(glass);
      if (this.isChild) {
         GL11.glTranslatef(0.0F, this.field_78145_g * f5, this.field_78151_h * f5);
      }

      GL11.glTranslatef(this.head.offsetX, this.head.offsetY, this.head.offsetZ);
      GL11.glTranslatef(this.head.rotationPointX * f5, this.head.rotationPointY * f5, this.head.rotationPointZ * f5);
      GL11.glRotatef(this.head.rotateAngleZ * (180.0F / (float)Math.PI), 0.0F, 0.0F, 1.0F);
      GL11.glRotatef(this.head.rotateAngleY * (180.0F / (float)Math.PI), 0.0F, 1.0F, 0.0F);
      GL11.glRotatef(this.head.rotateAngleX * (180.0F / (float)Math.PI), 1.0F, 0.0F, 0.0F);
      GL11.glTranslatef(0.0F, 0.0F, -0.25F);
      GL11.glScalef(0.7F, 0.7F, 0.7F);
      SpaceRenderUtil.renderBlock(Tessellator.instance);
      GL11.glPopMatrix();
   }
}

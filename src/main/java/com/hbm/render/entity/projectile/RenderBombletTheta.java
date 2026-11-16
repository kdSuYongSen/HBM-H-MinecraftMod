package com.hbm.render.entity.projectile;

import com.hbm.entity.projectile.EntityBombletZeta;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.model.AdvancedModelLoader;
import net.minecraftforge.client.model.IModelCustom;
import org.lwjgl.opengl.GL11;

public class RenderBombletTheta extends Render {
   private static final ResourceLocation objTesterModelRL = new ResourceLocation("hbm", "models/bombletTheta.obj");
   private IModelCustom boyModel = AdvancedModelLoader.loadModel(objTesterModelRL);
   private ResourceLocation boyTexture = new ResourceLocation("hbm", "textures/models/bombletThetaTexture.png");

   public void doRender(Entity p_76986_1_, double p_76986_2_, double p_76986_4_, double p_76986_6_, float p_76986_8_, float p_76986_9_) {
      GL11.glPushMatrix();
      GL11.glTranslatef((float)p_76986_2_, (float)p_76986_4_, (float)p_76986_6_);
      GL11.glRotatef(p_76986_1_.prevRotationYaw + (p_76986_1_.rotationYaw - p_76986_1_.prevRotationYaw) * p_76986_9_ - 90.0F, 0.0F, 1.0F, 0.0F);
      GL11.glRotatef(p_76986_1_.prevRotationPitch + (p_76986_1_.rotationPitch - p_76986_1_.prevRotationPitch) * p_76986_9_, 0.0F, 0.0F, 1.0F);
      if (p_76986_1_ instanceof EntityBombletZeta) {
         GL11.glScaled(0.5, 0.5, 0.5);
         this.bindTexture(new ResourceLocation("hbm", "textures/models/bombletZetaTexture.png"));
      } else {
         this.bindTexture(this.boyTexture);
      }

      this.boyModel.renderAll();
      GL11.glPopMatrix();
   }

   protected ResourceLocation getEntityTexture(Entity p_110775_1_) {
      return new ResourceLocation("hbm:textures/models/bombletThetaTexture.png");
   }
}

package com.hbm.render.entity.projectile;

import net.minecraft.client.renderer.entity.Render;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.model.AdvancedModelLoader;
import net.minecraftforge.client.model.IModelCustom;
import org.lwjgl.opengl.GL11;

public class RenderFallingNuke extends Render {
   private static final ResourceLocation objTesterModelRL = new ResourceLocation("hbm", "models/LilBoy1.obj");
   private IModelCustom boyModel = AdvancedModelLoader.loadModel(objTesterModelRL);
   private ResourceLocation boyTexture = new ResourceLocation("hbm", "textures/models/CustomNuke.png");

   public void doRender(Entity p_76986_1_, double p_76986_2_, double p_76986_4_, double p_76986_6_, float p_76986_8_, float p_76986_9_) {
      GL11.glPushMatrix();
      GL11.glTranslatef((float)p_76986_2_, (float)p_76986_4_, (float)p_76986_6_);
      switch (p_76986_1_.getDataWatcher().getWatchableObjectByte(20)) {
         case 2:
            GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
            GL11.glTranslated(-2.0, 0.0, 0.0);
            break;
         case 3:
            GL11.glRotatef(270.0F, 0.0F, 1.0F, 0.0F);
            GL11.glTranslated(-2.0, 0.0, 0.0);
            break;
         case 4:
            GL11.glRotatef(180.0F, 0.0F, 1.0F, 0.0F);
            GL11.glTranslated(-2.0, 0.0, 0.0);
            break;
         case 5:
            GL11.glRotatef(0.0F, 0.0F, 1.0F, 0.0F);
            GL11.glTranslated(-2.0, 0.0, 0.0);
      }

      float f = p_76986_1_.prevRotationPitch + (p_76986_1_.rotationPitch - p_76986_1_.prevRotationPitch) * p_76986_9_;
      if (f < -80.0F) {
         f = 0.0F;
      }

      GL11.glRotatef(f, 0.0F, 0.0F, 1.0F);
      this.bindTexture(this.boyTexture);
      this.boyModel.renderAll();
      GL11.glPopMatrix();
   }

   protected ResourceLocation getEntityTexture(Entity p_110775_1_) {
      return new ResourceLocation("hbm:textures/models/TheGadget3_.png");
   }
}

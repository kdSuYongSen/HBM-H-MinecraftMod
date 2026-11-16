package com.hbm.render.entity.effect;

import com.hbm.entity.effect.EntityEMPBlast;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.model.AdvancedModelLoader;
import net.minecraftforge.client.model.IModelCustom;
import org.lwjgl.opengl.GL11;

public class RenderEMPBlast extends Render {
   private static final ResourceLocation ringModelRL = new ResourceLocation("hbm", "models/Ring.obj");
   private IModelCustom ringModel = AdvancedModelLoader.loadModel(ringModelRL);
   private ResourceLocation ringTexture = new ResourceLocation("hbm", "textures/models/EMPBlast.png");

   public void doRender(Entity p_76986_1_, double p_76986_2_, double p_76986_4_, double p_76986_6_, float p_76986_8_, float p_76986_9_) {
      this.renderRing((EntityEMPBlast)p_76986_1_, p_76986_2_, p_76986_4_, p_76986_6_, p_76986_8_, p_76986_9_);
   }

   public void renderRing(EntityEMPBlast p_76986_1_, double p_76986_2_, double p_76986_4_, double p_76986_6_, float p_76986_8_, float p_76986_9_) {
      GL11.glPushMatrix();
      GL11.glTranslatef((float)p_76986_2_, (float)p_76986_4_, (float)p_76986_6_);
      GL11.glDisable(2896);
      GL11.glDisable(2884);
      GL11.glScalef(p_76986_1_.scale, 1.0F, p_76986_1_.scale);
      this.bindTexture(this.ringTexture);
      this.ringModel.renderAll();
      GL11.glPopMatrix();
   }

   protected ResourceLocation getEntityTexture(Entity p_110775_1_) {
      return null;
   }
}

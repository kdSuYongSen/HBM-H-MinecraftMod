package com.hbm.render.entity.effect;

import com.hbm.entity.effect.EntityCloudFleijaRainbow;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.model.AdvancedModelLoader;
import net.minecraftforge.client.model.IModelCustom;
import org.lwjgl.opengl.GL11;

public class RenderCloudRainbow extends Render {
   private static final ResourceLocation objTesterModelRL = new ResourceLocation("hbm", "models/Sphere.obj");
   private IModelCustom blastModel;
   public float scale = 0.0F;
   public float ring = 0.0F;

   public RenderCloudRainbow() {
      this.blastModel = AdvancedModelLoader.loadModel(objTesterModelRL);
      this.scale = 0.0F;
   }

   public void doRender(Entity p_76986_1_, double p_76986_2_, double p_76986_4_, double p_76986_6_, float p_76986_8_, float p_76986_9_) {
      this.render((EntityCloudFleijaRainbow)p_76986_1_, p_76986_2_, p_76986_4_, p_76986_6_, p_76986_8_, p_76986_9_);
   }

   public void render(EntityCloudFleijaRainbow cloud, double p_76986_2_, double p_76986_4_, double p_76986_6_, float p_76986_8_, float p_76986_9_) {
      GL11.glPushMatrix();
      GL11.glTranslatef((float)p_76986_2_, (float)p_76986_4_, (float)p_76986_6_);
      GL11.glDisable(2896);
      GL11.glEnable(2884);
      GL11.glDisable(3553);
      GL11.glScalef(cloud.age, cloud.age, cloud.age);
      GL11.glColor3ub((byte)cloud.worldObj.rand.nextInt(256), (byte)cloud.worldObj.rand.nextInt(256), (byte)cloud.worldObj.rand.nextInt(256));
      GL11.glScalef(0.5F, 0.5F, 0.5F);
      this.blastModel.renderAll();
      GL11.glScalef(2.0F, 2.0F, 2.0F);
      GL11.glEnable(3042);
      GL11.glBlendFunc(770, 1);

      for (float i = 0.6F; i <= 1.0F; i += 0.1F) {
         GL11.glColor3ub((byte)cloud.worldObj.rand.nextInt(256), (byte)cloud.worldObj.rand.nextInt(256), (byte)cloud.worldObj.rand.nextInt(256));
         GL11.glScalef(i, i, i);
         this.blastModel.renderAll();
         GL11.glScalef(1.0F / i, 1.0F / i, 1.0F / i);
      }

      GL11.glDisable(3042);
      GL11.glEnable(2896);
      GL11.glEnable(3553);
      GL11.glDisable(2884);
      GL11.glPopMatrix();
   }

   protected ResourceLocation getEntityTexture(Entity p_110775_1_) {
      return null;
   }
}

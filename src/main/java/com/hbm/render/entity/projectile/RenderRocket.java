package com.hbm.render.entity.projectile;

import com.hbm.entity.projectile.EntityBullet;
import com.hbm.render.model.ModelBullet;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.Random;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

@SideOnly(Side.CLIENT)
public class RenderRocket extends Render {
   private ModelBullet miniNuke = new ModelBullet();

   public void doRender(Entity rocket, double p_76986_2_, double p_76986_4_, double p_76986_6_, float p_76986_8_, float p_76986_9_) {
      GL11.glPushMatrix();
      GL11.glTranslatef((float)p_76986_2_, (float)p_76986_4_, (float)p_76986_6_);
      GL11.glRotatef(rocket.prevRotationYaw + (rocket.rotationYaw - rocket.prevRotationYaw) * p_76986_9_ - 90.0F, 0.0F, 1.0F, 0.0F);
      GL11.glRotatef(rocket.prevRotationPitch + (rocket.rotationPitch - rocket.prevRotationPitch) * p_76986_9_ + 180.0F, 0.0F, 0.0F, 1.0F);
      GL11.glScalef(1.5F, 1.5F, 1.5F);
      GL11.glRotatef(new Random(rocket.getEntityId()).nextInt(360), 1.0F, 0.0F, 0.0F);
      if (rocket instanceof EntityBullet && ((EntityBullet)rocket).getIsChopper()) {
         this.bindTexture(new ResourceLocation("hbm:textures/models/emplacer.png"));
      } else if (rocket instanceof EntityBullet && ((EntityBullet)rocket).getIsCritical()) {
         this.bindTexture(new ResourceLocation("hbm:textures/models/tau.png"));
      } else if (rocket instanceof EntityBullet) {
         this.bindTexture(new ResourceLocation("hbm:textures/models/bullet.png"));
      }

      this.miniNuke.renderAll(0.0625F);
      GL11.glPopMatrix();
   }

   protected ResourceLocation getEntityTexture(Entity p_110775_1_) {
      if (p_110775_1_ instanceof EntityBullet && ((EntityBullet)p_110775_1_).getIsChopper()) {
         return new ResourceLocation("hbm:textures/models/emplacer.png");
      } else if (p_110775_1_ instanceof EntityBullet && ((EntityBullet)p_110775_1_).getIsCritical()) {
         return new ResourceLocation("hbm:textures/models/tau.png");
      } else {
         return p_110775_1_ instanceof EntityBullet ? new ResourceLocation("hbm:textures/models/bullet.png") : null;
      }
   }
}

package com.hbm.render.entity.item;

import com.hbm.entity.train.EntityRailCarBase;
import com.hbm.main.ResourceManager;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class RenderTrainCargoTram extends Render {
   public void doRender(Entity entity, double x, double y, double z, float swing, float interp) {
      GL11.glPushMatrix();
      EntityRailCarBase train = (EntityRailCarBase)entity;
      double iX = train.prevPosX + (train.posX - train.prevPosX) * interp;
      double iY = train.prevPosY + (train.posY - train.prevPosY) * interp;
      double iZ = train.prevPosZ + (train.posZ - train.prevPosZ) * interp;
      double rX = train.lastRenderX + (train.renderX - train.lastRenderX) * interp;
      double rY = train.lastRenderY + (train.renderY - train.lastRenderY) * interp;
      double rZ = train.lastRenderZ + (train.renderZ - train.lastRenderZ) * interp;
      x -= iX - rX;
      y -= iY - rY;
      z -= iZ - rZ;
      GL11.glTranslated(x, y, z);
      float yaw = entity.rotationYaw;
      float prevYaw = entity.prevRotationYaw;
      if (yaw - prevYaw > 180.0F) {
         yaw -= 360.0F;
      }

      if (prevYaw - yaw > 180.0F) {
         prevYaw -= 360.0F;
      }

      float yawInterp = prevYaw + (yaw - prevYaw) * interp - 720.0F;
      GL11.glRotated(-yawInterp, 0.0, 1.0, 0.0);
      float pitch = entity.rotationPitch;
      float prevPitch = entity.prevRotationPitch;
      float pitchInterp = prevPitch + (pitch - prevPitch) * interp;
      GL11.glRotated(-pitchInterp, 1.0, 0.0, 0.0);
      GL11.glDisable(2884);
      this.bindTexture(ResourceManager.train_tram);
      ResourceManager.train_cargo_tram.renderAll();
      GL11.glEnable(2884);
      GL11.glPopMatrix();
   }

   protected ResourceLocation getEntityTexture(Entity entity) {
      return ResourceManager.train_tram;
   }
}

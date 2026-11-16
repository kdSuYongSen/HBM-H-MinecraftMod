package com.hbm.particle;

import net.minecraft.client.particle.EntityFX;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.world.World;
import org.lwjgl.opengl.GL11;

public class ParticleDebugLine extends EntityFX {
   int color;

   public ParticleDebugLine(World world, double x, double y, double z, double lx, double ly, double lz, int color) {
      super(world, x, y, z, lx, ly, lz);
      this.motionX = lx;
      this.motionY = ly;
      this.motionZ = lz;
      this.color = color;
      this.particleMaxAge = 60;
   }

   public void onUpdate() {
      this.prevPosX = this.posX;
      this.prevPosY = this.posY;
      this.prevPosZ = this.posZ;
      if (this.particleAge++ >= this.particleMaxAge) {
         this.setDead();
      }
   }

   public int getFXLayer() {
      return 3;
   }

   public void renderParticle(Tessellator tess, float interp, float x, float y, float z, float tx, float tz) {
      double pX = this.prevPosX + (this.posX - this.prevPosX) * interp - interpPosX;
      double pY = this.prevPosY + (this.posY - this.prevPosY) * interp - interpPosY;
      double pZ = this.prevPosZ + (this.posZ - this.prevPosZ) * interp - interpPosZ;
      double mX = pX + this.motionX;
      double mY = pY + this.motionY;
      double mZ = pZ + this.motionZ;
      GL11.glPushMatrix();
      GL11.glDisable(2903);
      GL11.glDisable(3553);
      GL11.glDisable(2896);
      GL11.glEnable(2832);
      GL11.glEnable(3042);
      GL11.glDisable(2929);
      GL11.glBlendFunc(770, 771);
      tess.startDrawing(1);
      tess.setBrightness((int)(240.0F - 240.0F * (this.particleAge + interp) / this.particleMaxAge));
      tess.setColorOpaque_I(this.color);
      tess.addVertex(pX, pY, pZ);
      tess.addVertex(mX, mY, mZ);
      tess.draw();
      GL11.glEnable(2903);
      GL11.glEnable(3553);
      GL11.glDisable(2832);
      GL11.glDisable(3042);
      GL11.glEnable(2929);
      GL11.glPopMatrix();
   }
}

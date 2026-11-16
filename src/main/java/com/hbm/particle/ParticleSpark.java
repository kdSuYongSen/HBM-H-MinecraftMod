package com.hbm.particle;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.particle.EntityFX;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.world.World;
import org.lwjgl.opengl.GL11;

public class ParticleSpark extends EntityFX {
   List<double[]> steps = new ArrayList<>();
   int thresh = 4 + this.rand.nextInt(3);

   public ParticleSpark(World world, double x, double y, double z, double mX, double mY, double mZ) {
      super(world, x, y, z, mX, mY, mZ);
      this.steps.add(new double[]{this.motionX, this.motionY, this.motionZ});
      this.particleMaxAge = 20 + this.rand.nextInt(10);
      this.particleGravity = 0.5F;
   }

   public int getFXLayer() {
      return 3;
   }

   public ParticleSpark makeSmall(boolean small) {
      if (!small) {
         return this;
      } else {
         this.setSize(0.01F, 0.01F);
         this.thresh = 3;
         this.particleMaxAge = 2 + this.rand.nextInt(3);
         this.motionY = -Math.abs(this.motionY);
         return this;
      }
   }

   public void onUpdate() {
      this.prevPosX = this.posX;
      this.prevPosY = this.posY;
      this.prevPosZ = this.posZ;
      if (this.particleAge++ >= this.particleMaxAge) {
         this.setDead();
      }

      this.steps.add(new double[]{this.motionX, this.motionY, this.motionZ});

      while (this.steps.size() > this.thresh) {
         this.steps.remove(0);
      }

      this.motionY = this.motionY - 0.04 * this.particleGravity;
      double lastY = this.motionY;
      this.moveEntity(this.motionX, this.motionY, this.motionZ);
      if (this.onGround) {
         this.onGround = false;
         this.motionY = -lastY * 0.8;
      }
   }

   public void renderParticle(Tessellator tess, float interp, float x, float y, float z, float tx, float tz) {
      if (this.steps.size() >= 2) {
         GL11.glPushMatrix();
         GL11.glDisable(3553);
         GL11.glDisable(2896);
         GL11.glLineWidth(3.0F);
         float pX = (float)(this.prevPosX + (this.posX - this.prevPosX) * interp - interpPosX);
         float pY = (float)(this.prevPosY + (this.posY - this.prevPosY) * interp - interpPosY);
         float pZ = (float)(this.prevPosZ + (this.posZ - this.prevPosZ) * interp - interpPosZ);
         tess.startDrawing(3);
         tess.setBrightness(240);
         tess.setColorOpaque_I(16777215);
         double[] prev = new double[]{pX, pY, pZ};

         for (int i = 1; i < this.steps.size(); i++) {
            double[] curr = new double[]{prev[0] + this.steps.get(i)[0], prev[1] + this.steps.get(i)[1], prev[2] + this.steps.get(i)[2]};
            tess.addVertex(prev[0], prev[1], prev[2]);
            prev = curr;
         }

         tess.draw();
         GL11.glEnable(2896);
         GL11.glEnable(3553);
         GL11.glPopMatrix();
      }
   }
}

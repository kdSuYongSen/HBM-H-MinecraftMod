package com.hbm.particle;

import com.hbm.main.ModEventHandlerClient;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.awt.Color;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

@SideOnly(Side.CLIENT)
public class ParticleBlackPowderSmoke extends EntityFXRotating {
   public float hue;

   public ParticleBlackPowderSmoke(World world, double x, double y, double z, float scale) {
      super(world, x, y, z);
      this.particleIcon = ModEventHandlerClient.particleBase;
      this.particleMaxAge = 30 + this.rand.nextInt(15);
      this.particleScale = scale * 0.9F + this.rand.nextFloat() * 0.2F;
      this.particleGravity = 0.0F;
      this.hue = 20.0F + this.rand.nextFloat() * 20.0F;
      Color color = Color.getHSBColor(this.hue / 255.0F, 1.0F, 1.0F);
      this.particleRed = color.getRed() / 255.0F;
      this.particleGreen = color.getGreen() / 255.0F;
      this.particleBlue = color.getBlue() / 255.0F;
      this.noClip = true;
   }

   public void onUpdate() {
      this.prevPosX = this.posX;
      this.prevPosY = this.posY;
      this.prevPosZ = this.posZ;
      this.particleAge++;
      if (this.particleAge >= this.particleMaxAge) {
         this.setDead();
      }

      this.motionY = this.motionY - this.particleGravity;
      this.prevRotationPitch = this.rotationPitch;
      float ageScaled = (float)this.particleAge / this.particleMaxAge;
      this.rotationPitch = (float)(this.rotationPitch + (1.0F - ageScaled) * 2.0F * (this.getEntityId() % 2 - 0.5));
      this.motionX *= 0.65;
      this.motionY *= 0.65;
      this.motionZ *= 0.65;
      this.moveEntity(this.motionX, this.motionY, this.motionZ);
   }

   public void renderParticle(Tessellator tess, float interp, float sX, float sY, float sZ, float dX, float dZ) {
      double ageScaled = (double)(this.particleAge + interp) / this.particleMaxAge;
      Color color = Color.getHSBColor(
         this.hue / 255.0F, Math.max(1.0F - (float)ageScaled * 4.0F, 0.0F), MathHelper.clamp_float(1.25F - (float)ageScaled * 2.0F, 0.7F, 1.0F)
      );
      this.particleRed = color.getRed() / 255.0F;
      this.particleGreen = color.getGreen() / 255.0F;
      this.particleBlue = color.getBlue() / 255.0F;
      this.particleAlpha = (float)Math.pow(1.0 - Math.min(ageScaled, 1.0), 0.25);
      tess.setColorRGBA_F(this.particleRed, this.particleGreen, this.particleBlue, this.particleAlpha * 0.25F);
      tess.setNormal(0.0F, 1.0F, 0.0F);
      double scale = (0.25 + ageScaled + (this.particleAge + interp) * 0.025) * this.particleScale;
      this.renderParticleRotated(tess, interp, sX, sY, sZ, dX, dZ, scale);
   }
}

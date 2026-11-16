package com.hbm.particle;

import com.hbm.main.ModEventHandlerClient;
import com.hbm.particle.helper.FlameCreator;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.awt.Color;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.world.World;

@SideOnly(Side.CLIENT)
public class ParticleFlamethrower extends EntityFXRotating {
   public int type;

   public ParticleFlamethrower(World world, double x, double y, double z, int type) {
      super(world, x, y, z);
      this.particleIcon = ModEventHandlerClient.particleBase;
      this.particleMaxAge = 20 + this.rand.nextInt(10);
      this.particleScale = 0.5F;
      this.type = type;
      this.motionX = world.rand.nextGaussian() * 0.02;
      this.motionZ = world.rand.nextGaussian() * 0.02;
      float initialColor = 15.0F + this.rand.nextFloat() * 25.0F;
      if (type == FlameCreator.META_BALEFIRE) {
         initialColor = 65.0F + this.rand.nextFloat() * 35.0F;
      }

      if (type == FlameCreator.META_DIGAMMA) {
         initialColor = 0.0F - this.rand.nextFloat() * 15.0F;
      }

      Color color = Color.getHSBColor(initialColor / 255.0F, 1.0F, 1.0F);
      this.particleRed = color.getRed() / 255.0F;
      this.particleGreen = color.getGreen() / 255.0F;
      this.particleBlue = color.getBlue() / 255.0F;
      if (type == FlameCreator.META_OXY) {
         this.particleRed = this.particleGreen = this.particleBlue = 1.0F;
      }

      if (type == FlameCreator.META_BLACK) {
         this.particleRed = this.particleGreen = this.particleBlue = 1.0F;
      }
   }

   public void onUpdate() {
      this.prevPosX = this.posX;
      this.prevPosY = this.posY;
      this.prevPosZ = this.posZ;
      this.particleAge++;
      if (this.particleAge >= this.particleMaxAge) {
         this.setDead();
      }

      this.motionX *= 0.91;
      this.motionY *= 0.91;
      this.motionZ *= 0.91;
      this.motionY += 0.01;
      this.prevRotationPitch = this.rotationPitch;
      this.rotationPitch = (float)(this.rotationPitch + 30.0 * (this.getEntityId() % 2 - 0.5));
      this.moveEntity(this.motionX, this.motionY, this.motionZ);
   }

   public void renderParticle(Tessellator tess, float interp, float sX, float sY, float sZ, float dX, float dZ) {
      double ageScaled = (double)this.particleAge / this.particleMaxAge;
      if (this.type == FlameCreator.META_OXY) {
         this.particleAlpha = (float)(1.0 - ageScaled);
         float add = (float)ageScaled * 1.25F - 0.25F;
         tess.setColorRGBA_F(this.particleRed - add, this.particleGreen - add * 0.75F, this.particleBlue, this.particleAlpha);
      } else if (this.type == FlameCreator.META_BLACK) {
         this.particleAlpha = (float)(1.0 - ageScaled);
         float add = (float)ageScaled * 2.0F - 0.25F;
         tess.setColorRGBA_F(this.particleRed - add * 0.75F, this.particleGreen - add, this.particleBlue - add * 0.5F, this.particleAlpha);
      } else {
         this.particleAlpha = (float)Math.pow(1.0 - Math.min(ageScaled, 1.0), 0.5);
         float add = 0.75F - (float)ageScaled;
         tess.setColorRGBA_F(this.particleRed + add, this.particleGreen + add, this.particleBlue + add, this.particleAlpha * 0.5F);
      }

      tess.setNormal(0.0F, 1.0F, 0.0F);
      tess.setBrightness(240);
      double scale = (ageScaled * 1.25 + 0.25) * this.particleScale;
      this.renderParticleRotated(tess, interp, sX, sY, sZ, dX, dZ, scale);
   }

   @SideOnly(Side.CLIENT)
   public int getBrightnessForRender(float p_70070_1_) {
      return 15728880;
   }
}

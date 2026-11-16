package com.hbm.particle;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.awt.Color;
import net.minecraft.client.particle.EntitySmokeFX;
import net.minecraft.world.World;

public class ParticleGasFlame extends EntitySmokeFX {
   float colorMod = 1.0F;

   public ParticleGasFlame(World world, double x, double y, double z, double mX, double mY, double mZ, float scale) {
      super(world, x, y, z, mX, mY * 1.5, mZ, scale);
      this.updateColor();
      this.particleScale = scale;
      this.colorMod = 0.8F + this.rand.nextFloat() * 0.2F;
      this.noClip = true;
      this.particleMaxAge = 30 + this.rand.nextInt(13);
   }

   public void onUpdate() {
      double prevMo = this.motionY;
      super.onUpdate();
      this.updateColor();
      this.motionY = prevMo;
      this.motionX *= 0.75;
      this.motionY += 0.005;
      this.motionZ *= 0.75;
   }

   protected void updateColor() {
      float time = (float)this.particleAge / this.particleMaxAge;
      Color color = Color.getHSBColor(Math.max((60.0F - time * 100.0F) / 360.0F, 0.0F), 1.0F - time * 0.25F, 1.0F - time * 0.5F);
      this.particleRed = color.getRed() / 255.0F;
      this.particleGreen = color.getGreen() / 255.0F;
      this.particleBlue = color.getBlue() / 255.0F;
      this.particleRed = this.particleRed * this.colorMod;
      this.particleGreen = this.particleGreen * this.colorMod;
      this.particleBlue = this.particleBlue * this.colorMod;
   }

   @SideOnly(Side.CLIENT)
   public int getBrightnessForRender(float p_70070_1_) {
      return 15728880;
   }
}

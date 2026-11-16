package com.hbm.entity.particle;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.entity.Entity;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.IIcon;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class EntityModFX extends Entity {
   public int particleTextureIndexX;
   public int particleTextureIndexY;
   public float particleTextureJitterX;
   public float particleTextureJitterY;
   public int particleMaxAge;
   public float particleScale;
   public float particleGravity;
   public float particleRed;
   public float particleGreen;
   public float particleBlue;
   public float particleAlpha;
   public IIcon particleIcon;
   public static double interpPosX;
   public static double interpPosY;
   public static double interpPosZ;
   float smokeParticleScale;
   public int particleAge;
   public int maxAge;

   public EntityModFX(World world) {
      super(world);
   }

   protected EntityModFX(World p_i1218_1_, double p_i1218_2_, double p_i1218_4_, double p_i1218_6_) {
      super(p_i1218_1_);
      this.particleAlpha = 1.0F;
      this.setSize(0.2F, 0.2F);
      this.yOffset = this.height / 2.0F;
      this.setPosition(p_i1218_2_, p_i1218_4_, p_i1218_6_);
      this.lastTickPosX = p_i1218_2_;
      this.lastTickPosY = p_i1218_4_;
      this.lastTickPosZ = p_i1218_6_;
      this.particleRed = this.particleGreen = this.particleBlue = 1.0F;
      this.particleTextureJitterX = this.rand.nextFloat() * 3.0F;
      this.particleTextureJitterY = this.rand.nextFloat() * 3.0F;
      this.particleScale = (this.rand.nextFloat() * 0.5F + 0.5F) * 2.0F;
      this.particleAge = 0;
      this.ignoreFrustumCheck = true;
   }

   public EntityModFX(World p_i1219_1_, double p_i1219_2_, double p_i1219_4_, double p_i1219_6_, double p_i1219_8_, double p_i1219_10_, double p_i1219_12_) {
      this(p_i1219_1_, p_i1219_2_, p_i1219_4_, p_i1219_6_);
      this.motionX = p_i1219_8_ + (float)(Math.random() * 2.0 - 1.0) * 0.4F;
      this.motionY = p_i1219_10_ + (float)(Math.random() * 2.0 - 1.0) * 0.4F;
      this.motionZ = p_i1219_12_ + (float)(Math.random() * 2.0 - 1.0) * 0.4F;
      float f = (float)(Math.random() + Math.random() + 1.0) * 0.15F;
      float f1 = MathHelper.sqrt_double(this.motionX * this.motionX + this.motionY * this.motionY + this.motionZ * this.motionZ);
      this.motionX = this.motionX / f1 * f * 0.4F;
      this.motionY = this.motionY / f1 * f * 0.4F + 0.1F;
      this.motionZ = this.motionZ / f1 * f * 0.4F;
   }

   public EntityModFX multiplyVelocity(float p_70543_1_) {
      this.motionX *= p_70543_1_;
      this.motionY = (this.motionY - 0.1F) * p_70543_1_ + 0.1F;
      this.motionZ *= p_70543_1_;
      return this;
   }

   public EntityModFX multipleParticleScaleBy(float p_70541_1_) {
      this.setSize(0.2F * p_70541_1_, 0.2F * p_70541_1_);
      this.particleScale *= p_70541_1_;
      return this;
   }

   public void setRBGColorF(float p_70538_1_, float p_70538_2_, float p_70538_3_) {
      this.particleRed = p_70538_1_;
      this.particleGreen = p_70538_2_;
      this.particleBlue = p_70538_3_;
   }

   public void setAlphaF(float p_82338_1_) {
      this.particleAlpha = p_82338_1_;
   }

   public float getRedColorF() {
      return this.particleRed;
   }

   public float getGreenColorF() {
      return this.particleGreen;
   }

   public float getBlueColorF() {
      return this.particleBlue;
   }

   protected boolean canTriggerWalking() {
      return false;
   }

   protected void entityInit() {
   }

   public void onUpdate() {
      this.prevPosX = this.posX;
      this.prevPosY = this.posY;
      this.prevPosZ = this.posZ;
      this.motionY = this.motionY - 0.04 * this.particleGravity;
      this.moveEntity(this.motionX, this.motionY, this.motionZ);
      this.motionX *= 0.98F;
      this.motionY *= 0.98F;
      this.motionZ *= 0.98F;
      if (this.onGround) {
         this.motionX *= 0.7F;
         this.motionZ *= 0.7F;
      }
   }

   public void renderParticle(
      Tessellator p_70539_1_, float p_70539_2_, float p_70539_3_, float p_70539_4_, float p_70539_5_, float p_70539_6_, float p_70539_7_
   ) {
      float f6 = this.particleTextureIndexX / 16.0F;
      float f7 = f6 + 0.0624375F;
      float f8 = this.particleTextureIndexY / 16.0F;
      float f9 = f8 + 0.0624375F;
      float f10 = 0.1F * this.particleScale;
      if (this.particleIcon != null) {
         f6 = this.particleIcon.getMinU();
         f7 = this.particleIcon.getMaxU();
         f8 = this.particleIcon.getMinV();
         f9 = this.particleIcon.getMaxV();
      }

      float f11 = (float)(this.prevPosX + (this.posX - this.prevPosX) * p_70539_2_ - interpPosX);
      float f12 = (float)(this.prevPosY + (this.posY - this.prevPosY) * p_70539_2_ - interpPosY);
      float f13 = (float)(this.prevPosZ + (this.posZ - this.prevPosZ) * p_70539_2_ - interpPosZ);
      p_70539_1_.setColorRGBA_F(this.particleRed, this.particleGreen, this.particleBlue, this.particleAlpha);
      p_70539_1_.addVertexWithUV(f11 - p_70539_3_ * f10 - p_70539_6_ * f10, f12 - p_70539_4_ * f10, f13 - p_70539_5_ * f10 - p_70539_7_ * f10, f7, f9);
      p_70539_1_.addVertexWithUV(f11 - p_70539_3_ * f10 + p_70539_6_ * f10, f12 + p_70539_4_ * f10, f13 - p_70539_5_ * f10 + p_70539_7_ * f10, f7, f8);
      p_70539_1_.addVertexWithUV(f11 + p_70539_3_ * f10 + p_70539_6_ * f10, f12 + p_70539_4_ * f10, f13 + p_70539_5_ * f10 + p_70539_7_ * f10, f6, f8);
      p_70539_1_.addVertexWithUV(f11 + p_70539_3_ * f10 - p_70539_6_ * f10, f12 - p_70539_4_ * f10, f13 + p_70539_5_ * f10 - p_70539_7_ * f10, f6, f9);
   }

   public int getFXLayer() {
      return 0;
   }

   public void writeEntityToNBT(NBTTagCompound p_70014_1_) {
      p_70014_1_.setShort("age", (short)this.particleAge);
   }

   public void readEntityFromNBT(NBTTagCompound p_70037_1_) {
      this.particleAge = p_70037_1_.getShort("age");
   }

   public void setParticleIcon(IIcon p_110125_1_) {
      if (this.getFXLayer() == 1) {
         this.particleIcon = p_110125_1_;
      } else {
         if (this.getFXLayer() != 2) {
            throw new RuntimeException("Invalid call to Particle.setTex, use coordinate methods");
         }

         this.particleIcon = p_110125_1_;
      }
   }

   public void setParticleTextureIndex(int p_70536_1_) {
      if (this.getFXLayer() != 0) {
         throw new RuntimeException("Invalid call to Particle.setMiscTex");
      } else {
         this.particleTextureIndexX = p_70536_1_ % 16;
         this.particleTextureIndexY = p_70536_1_ / 16;
      }
   }

   public void nextTextureIndexX() {
      this.particleTextureIndexX++;
   }

   public boolean canAttackWithItem() {
      return false;
   }

   public String toString() {
      return this.getClass().getSimpleName()
         + ", Pos ("
         + this.posX
         + ","
         + this.posY
         + ","
         + this.posZ
         + "), RGBA ("
         + this.particleRed
         + ","
         + this.particleGreen
         + ","
         + this.particleBlue
         + ","
         + this.particleAlpha
         + "), Age "
         + this.particleAge;
   }

   @SideOnly(Side.CLIENT)
   public boolean isInRangeToRenderDist(double distance) {
      return distance < 25000.0;
   }
}

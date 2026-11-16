package com.hbm.particle;

import com.hbm.main.MainRegistry;
import com.hbm.particle.helper.SkeletonCreator;
import com.hbm.render.loader.HFRWavefrontObject;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.EntityFX;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import net.minecraftforge.client.model.IModelCustom;
import org.lwjgl.opengl.GL11;

@SideOnly(Side.CLIENT)
public class ParticleSkeleton extends EntityFX {
   public static final ResourceLocation texture = new ResourceLocation("hbm:textures/particle/skeleton.png");
   public static final ResourceLocation texture_ext = new ResourceLocation("hbm:textures/particle/skoilet.png");
   public static final ResourceLocation texture_blood = new ResourceLocation("hbm:textures/particle/skeleton_blood.png");
   public static final ResourceLocation texture_blood_ext = new ResourceLocation("hbm:textures/particle/skoilet_blood.png");
   public static final IModelCustom skeleton = new HFRWavefrontObject(new ResourceLocation("hbm", "models/effect/skeleton.obj"), false).asVBO();
   protected SkeletonCreator.EnumSkeletonType type;
   public ResourceLocation useTexture;
   public ResourceLocation useTextureExt;
   private float momentumYaw;
   private float momentumPitch;
   private int initialDelay;
   private final TextureManager textureManager;

   public ParticleSkeleton(
      TextureManager textureManager, World world, double x, double y, double z, float r, float g, float b, SkeletonCreator.EnumSkeletonType type
   ) {
      super(world, x, y, z);
      this.textureManager = textureManager;
      this.type = type;
      this.particleMaxAge = 1200 + this.rand.nextInt(20);
      this.particleRed = r;
      this.particleGreen = g;
      this.particleBlue = b;
      this.particleGravity = 0.02F;
      this.initialDelay = 20;
      this.momentumPitch = this.rand.nextFloat() * 5.0F * (this.rand.nextBoolean() ? 1 : -1);
      this.momentumYaw = this.rand.nextFloat() * 5.0F * (this.rand.nextBoolean() ? 1 : -1);
      this.useTexture = texture;
      this.useTextureExt = texture_ext;
   }

   public ParticleSkeleton makeGib() {
      this.initialDelay = -2;
      this.useTexture = texture_blood;
      this.useTextureExt = texture_blood_ext;
      this.particleGravity = 0.04F;
      this.particleMaxAge = 600 + this.rand.nextInt(20);
      return this;
   }

   public void onUpdate() {
      this.prevPosX = this.posX;
      this.prevPosY = this.posY;
      this.prevPosZ = this.posZ;
      this.prevRotationPitch = this.rotationPitch;
      this.prevRotationYaw = this.rotationYaw;
      if (this.initialDelay-- <= 0) {
         if (this.initialDelay == -1) {
            this.motionX = this.rand.nextGaussian() * 0.025;
            this.motionZ = this.rand.nextGaussian() * 0.025;
         }

         if (this.particleAge++ >= this.particleMaxAge) {
            this.setDead();
         }

         boolean wasOnGround = this.onGround;
         this.motionY = this.motionY - this.particleGravity;
         this.moveEntity(this.motionX, this.motionY, this.motionZ);
         this.motionX *= 0.98;
         this.motionY *= 0.98;
         this.motionZ *= 0.98;
         if (!this.onGround) {
            this.rotationPitch = this.rotationPitch + this.momentumPitch;
            this.rotationYaw = this.rotationYaw + this.momentumYaw;
         } else {
            this.motionX = 0.0;
            this.motionY = 0.0;
            this.motionZ = 0.0;
            if (!wasOnGround) {
               MainRegistry.proxy.playSoundClient(this.posX, this.posY, this.posZ, "mob.skeleton.hurt", 0.25F, 0.8F + this.rand.nextFloat() * 0.4F);
            }
         }
      }
   }

   public int getFXLayer() {
      return 3;
   }

   public void renderParticle(Tessellator tess, float interp, float x, float y, float z, float tx, float tz) {
      GL11.glPushMatrix();
      GL11.glEnable(2896);
      GL11.glEnable(2884);
      GL11.glEnable(3042);
      GL11.glAlphaFunc(516, 0.0F);
      OpenGlHelper.glBlendFunc(770, 771, 1, 0);
      RenderHelper.enableStandardItemLighting();
      double pX = this.prevPosX + (this.posX - this.prevPosX) * interp;
      double pY = this.prevPosY + (this.posY - this.prevPosY) * interp;
      double pZ = this.prevPosZ + (this.posZ - this.prevPosZ) * interp;
      EntityPlayer player = Minecraft.getMinecraft().thePlayer;
      double dX = player.lastTickPosX + (player.posX - player.lastTickPosX) * interp;
      double dY = player.lastTickPosY + (player.posY - player.lastTickPosY) * interp;
      double dZ = player.lastTickPosZ + (player.posZ - player.lastTickPosZ) * interp;
      GL11.glTranslated(pX - dX, pY - dY, pZ - dZ);
      GL11.glRotated(this.prevRotationYaw + (this.rotationYaw - this.prevRotationYaw) * interp, 0.0, 1.0, 0.0);
      GL11.glRotated(this.prevRotationPitch + (this.rotationPitch - this.prevRotationPitch) * interp, 1.0, 0.0, 0.0);
      float timeLeft = this.particleMaxAge - (this.particleAge + interp);
      if (timeLeft < 40.0F) {
         this.particleAlpha = timeLeft / 40.0F;
      } else {
         this.particleAlpha = 1.0F;
      }

      int brightness = this.worldObj.getLightBrightnessForSkyBlocks(MathHelper.floor_double(pX), MathHelper.floor_double(pY), MathHelper.floor_double(pZ), 0);
      int lX = brightness % 65536;
      int lY = brightness / 65536;
      OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, lX / 1.0F, lY / 1.0F);
      GL11.glColor4f(this.particleRed, this.particleGreen, this.particleBlue, this.particleAlpha);
      GL11.glRotated(-90.0, 0.0, 1.0, 0.0);
      switch (this.type) {
         case SKULL:
            this.textureManager.bindTexture(this.useTexture);
            skeleton.renderPart("Skull");
            break;
         case TORSO:
            this.textureManager.bindTexture(this.useTexture);
            skeleton.renderPart("Torso");
            break;
         case LIMB:
            this.textureManager.bindTexture(this.useTexture);
            skeleton.renderPart("Limb");
            break;
         case SKULL_VILLAGER:
            this.textureManager.bindTexture(this.useTextureExt);
            skeleton.renderPart("SkullVillager");
      }

      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      GL11.glAlphaFunc(516, 0.1F);
      GL11.glDisable(2884);
      GL11.glPopMatrix();
   }
}

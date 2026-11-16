package com.hbm.particle;

import cpw.mods.fml.relauncher.ReflectionHelper;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.EntityBlockDustFX;
import net.minecraft.client.particle.EntityFX;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import org.lwjgl.opengl.GL11;

@SideOnly(Side.CLIENT)
public class ParticleGiblet extends EntityFX {
   private static final ResourceLocation textureMeat = new ResourceLocation("hbm:textures/particle/meat.png");
   private static final ResourceLocation textureSlime = new ResourceLocation("hbm:textures/particle/slime.png");
   private static final ResourceLocation textureMetal = new ResourceLocation("hbm:textures/particle/metal.png");
   private TextureManager theRenderEngine;
   private float momentumYaw;
   private float momentumPitch;
   private int gibType;

   public ParticleGiblet(TextureManager texman, World world, double x, double y, double z, double mX, double mY, double mZ, int gibType) {
      super(world, x, y, z);
      this.motionX = mX;
      this.motionY = mY;
      this.motionZ = mZ;
      this.theRenderEngine = texman;
      this.particleMaxAge = 140 + this.rand.nextInt(20);
      this.particleGravity = 2.0F;
      this.gibType = gibType;
      if (gibType == 2) {
         this.particleGravity *= 2.0F;
      }

      this.momentumYaw = (float)this.rand.nextGaussian() * 15.0F;
      this.momentumPitch = (float)this.rand.nextGaussian() * 15.0F;
   }

   public int getFXLayer() {
      return 3;
   }

   public void onUpdate() {
      super.onUpdate();
      this.prevRotationPitch = this.rotationPitch;
      this.prevRotationYaw = this.rotationYaw;
      if (!this.onGround) {
         this.rotationPitch = this.rotationPitch + this.momentumPitch;
         this.rotationYaw = this.rotationYaw + this.momentumYaw;
         if (this.gibType == 2) {
            return;
         }

         EntityFX fx = new EntityBlockDustFX(
            this.worldObj, this.posX, this.posY, this.posZ, 0.0, 0.0, 0.0, this.gibType == 1 ? Blocks.melon_block : Blocks.redstone_block, 0
         );
         ReflectionHelper.setPrivateValue(EntityFX.class, fx, 20 + this.rand.nextInt(20), new String[]{"particleMaxAge", "field_70547_e"});
         Minecraft.getMinecraft().effectRenderer.addEffect(fx);
      }
   }

   public void renderParticle(Tessellator tess, float interp, float x, float y, float z, float tx, float tz) {
      GL11.glPushMatrix();
      GL11.glDisable(2896);
      GL11.glDisable(3042);
      this.theRenderEngine.bindTexture(this.gibType == 2 ? textureMetal : (this.gibType == 1 ? textureSlime : textureMeat));
      EntityPlayer player = Minecraft.getMinecraft().thePlayer;
      double dX = player.lastTickPosX + (player.posX - player.lastTickPosX) * interp;
      double dY = player.lastTickPosY + (player.posY - player.lastTickPosY) * interp;
      double dZ = player.lastTickPosZ + (player.posZ - player.lastTickPosZ) * interp;
      float f10 = this.particleScale * 0.1F;
      float f11 = (float)(this.prevPosX + (this.posX - this.prevPosX) * interp - dX);
      float f12 = (float)(this.prevPosY + (this.posY - this.prevPosY) * interp - dY);
      float f13 = (float)(this.prevPosZ + (this.posZ - this.prevPosZ) * interp - dZ);
      double pX = this.prevPosX + (this.posX - this.prevPosX) * interp;
      double pY = this.prevPosY + (this.posY - this.prevPosY) * interp;
      double pZ = this.prevPosZ + (this.posZ - this.prevPosZ) * interp;
      int brightness = this.worldObj.getLightBrightnessForSkyBlocks(MathHelper.floor_double(pX), MathHelper.floor_double(pY), MathHelper.floor_double(pZ), 0);
      int lX = brightness % 65536;
      int lY = brightness / 65536;
      OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, lX / 1.0F, lY / 1.0F);
      tess.startDrawingQuads();
      tess.setNormal(0.0F, 1.0F, 0.0F);
      tess.setColorRGBA_F(this.particleRed, this.particleGreen, this.particleBlue, this.particleAlpha);
      tess.addVertexWithUV(f11 - x * f10 - tx * f10, f12 - y * f10, f13 - z * f10 - tz * f10, 0.0, 0.0);
      tess.addVertexWithUV(f11 - x * f10 + tx * f10, f12 + y * f10, f13 - z * f10 + tz * f10, 0.0, 1.0);
      tess.addVertexWithUV(f11 + x * f10 + tx * f10, f12 + y * f10, f13 + z * f10 + tz * f10, 1.0, 1.0);
      tess.addVertexWithUV(f11 + x * f10 - tx * f10, f12 - y * f10, f13 + z * f10 - tz * f10, 1.0, 0.0);
      tess.draw();
      GL11.glPopMatrix();
   }
}

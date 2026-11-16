package com.hbm.particle;

import com.hbm.wiaj.WorldInAJar;
import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.EntityFX;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;
import org.lwjgl.opengl.GL11;

public class ParticleDebris extends EntityFX {
   private RenderBlocks renderer;
   public WorldInAJar world;
   public static Random rng = new Random();

   public ParticleDebris(World world, double x, double y, double z) {
      super(world, x, y, z);
   }

   public ParticleDebris(World world, double x, double y, double z, double mx, double my, double mz) {
      super(world, x, y, z);
      double mult = 3.0;
      this.motionX = mx * mult;
      this.motionY = my * mult;
      this.motionZ = mz * mult;
      this.particleMaxAge = 100;
      this.particleGravity = 0.15F;
      this.noClip = true;
   }

   public int getFXLayer() {
      return 3;
   }

   public void onUpdate() {
      this.prevPosX = this.posX;
      this.prevPosY = this.posY;
      this.prevPosZ = this.posZ;
      if (this.particleAge > 5) {
         this.noClip = false;
      }

      rng.setSeed(this.getEntityId());
      this.prevRotationPitch = this.rotationPitch;
      this.prevRotationYaw = this.rotationYaw;
      this.rotationPitch = this.rotationPitch + rng.nextFloat() * 10.0F;
      this.rotationYaw = this.rotationYaw + rng.nextFloat() * 10.0F;
      if (this.getEntityId() % 3 == 0) {
         TextureManager man = Minecraft.getMinecraft().renderEngine;
         ParticleRocketFlame fx = new ParticleRocketFlame(man, this.worldObj, this.posX, this.posY, this.posZ)
            .setScale(1.0F * Math.max(this.world.sizeY, 6) / 16.0F);
         fx.prevPosX = fx.posX;
         fx.prevPosY = fx.posY;
         fx.prevPosZ = fx.posZ;
         fx.setMaxAge(50);
         Minecraft.getMinecraft().effectRenderer.addEffect(fx);
      }

      this.motionY = this.motionY - this.particleGravity;
      this.moveEntity(this.motionX, this.motionY, this.motionZ);
      this.particleAge++;
      if (this.onGround || this.isInWeb) {
         this.setDead();
      }
   }

   public void renderParticle(Tessellator tess, float interp, float fX, float fY, float fZ, float sX, float sZ) {
      if (this.world != null) {
         if (this.renderer == null) {
            this.renderer = new RenderBlocks(this.world);
         }

         EntityPlayer player = Minecraft.getMinecraft().thePlayer;
         double dX = player.lastTickPosX + (player.posX - player.lastTickPosX) * interp;
         double dY = player.lastTickPosY + (player.posY - player.lastTickPosY) * interp;
         double dZ = player.lastTickPosZ + (player.posZ - player.lastTickPosZ) * interp;
         float pX = (float)(this.prevPosX + (this.posX - this.prevPosX) * interp - dX);
         float pY = (float)(this.prevPosY + (this.posY - this.prevPosY) * interp - dY);
         float pZ = (float)(this.prevPosZ + (this.posZ - this.prevPosZ) * interp - dZ);
         this.renderer.enableAO = true;
         this.world.lightlevel = this.worldObj
            .getLightBrightnessForSkyBlocks((int)Math.floor(this.posX), (int)Math.floor(this.posY), (int)Math.floor(this.posZ), 0);
         RenderHelper.disableStandardItemLighting();
         GL11.glDisable(3042);
         GL11.glPushMatrix();
         GL11.glTranslatef(pX, pY, pZ);
         GL11.glRotated(this.prevRotationPitch + (this.rotationPitch - this.prevRotationPitch) * interp, 0.0, 1.0, 0.0);
         GL11.glRotated(this.prevRotationYaw + (this.rotationYaw - this.prevRotationYaw) * interp, 0.0, 0.0, 1.0);
         GL11.glTranslated(-this.world.sizeX / 2.0, -this.world.sizeY / 2.0, -this.world.sizeZ / 2.0);
         Minecraft.getMinecraft().getTextureManager().bindTexture(TextureMap.locationBlocksTexture);
         GL11.glShadeModel(7425);
         Tessellator.instance.startDrawingQuads();

         for (int ix = 0; ix < this.world.sizeX; ix++) {
            for (int iy = 0; iy < this.world.sizeY; iy++) {
               for (int iz = 0; iz < this.world.sizeZ; iz++) {
                  try {
                     this.renderer.renderBlockByRenderType(this.world.getBlock(ix, iy, iz), ix, iy, iz);
                  } catch (Exception var22) {
                  }
               }
            }
         }

         Tessellator.instance.draw();
         GL11.glShadeModel(7424);
         GL11.glPopMatrix();
      }
   }
}

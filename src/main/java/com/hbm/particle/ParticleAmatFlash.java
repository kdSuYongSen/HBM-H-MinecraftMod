package com.hbm.particle;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.EntityFX;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;
import org.lwjgl.opengl.GL11;

@SideOnly(Side.CLIENT)
public class ParticleAmatFlash extends EntityFX {
   public ParticleAmatFlash(World world, double x, double y, double z, float scale) {
      super(world, x, y, z);
      this.particleMaxAge = 10;
      this.particleScale = scale;
   }

   public int getFXLayer() {
      return 3;
   }

   public void renderParticle(Tessellator tess, float interp, float x, float y, float z, float tx, float tz) {
      EntityPlayer player = Minecraft.getMinecraft().thePlayer;
      double dX = player.lastTickPosX + (player.posX - player.lastTickPosX) * interp;
      double dY = player.lastTickPosY + (player.posY - player.lastTickPosY) * interp;
      double dZ = player.lastTickPosZ + (player.posZ - player.lastTickPosZ) * interp;
      float pX = (float)(this.prevPosX + (this.posX - this.prevPosX) * interp - dX);
      float pY = (float)(this.prevPosY + (this.posY - this.prevPosY) * interp - dY);
      float pZ = (float)(this.prevPosZ + (this.posZ - this.prevPosZ) * interp - dZ);
      GL11.glPushMatrix();
      GL11.glTranslatef(pX, pY, pZ);
      GL11.glScalef(0.2F * this.particleScale, 0.2F * this.particleScale, 0.2F * this.particleScale);
      double intensity = (double)(this.particleAge + interp) / this.particleMaxAge;
      double inverse = 1.0 - intensity;
      Tessellator tessellator = Tessellator.instance;
      RenderHelper.disableStandardItemLighting();
      Random random = new Random(432L);
      GL11.glDisable(3553);
      GL11.glShadeModel(7425);
      GL11.glEnable(3042);
      GL11.glBlendFunc(770, 1);
      GL11.glDisable(3008);
      GL11.glEnable(2884);
      GL11.glDepthMask(false);
      float scale = 0.5F;

      for (int i = 0; i < 100; i++) {
         GL11.glRotatef(random.nextFloat() * 360.0F, 1.0F, 0.0F, 0.0F);
         GL11.glRotatef(random.nextFloat() * 360.0F, 0.0F, 1.0F, 0.0F);
         GL11.glRotatef(random.nextFloat() * 360.0F, 0.0F, 0.0F, 1.0F);
         GL11.glRotatef(random.nextFloat() * 360.0F, 1.0F, 0.0F, 0.0F);
         GL11.glRotatef(random.nextFloat() * 360.0F, 0.0F, 1.0F, 0.0F);
         float vert1 = (random.nextFloat() * 20.0F + 5.0F + 10.0F) * (float)(intensity * scale);
         float vert2 = (random.nextFloat() * 2.0F + 1.0F + 2.0F) * (float)(intensity * scale);
         tessellator.startDrawing(6);
         tessellator.setColorRGBA_F(1.0F, 1.0F, 1.0F, (float)inverse);
         tessellator.addVertex(0.0, 0.0, 0.0);
         tessellator.setColorRGBA_F(1.0F, 1.0F, 1.0F, 0.0F);
         tessellator.addVertex(-0.866 * vert2, vert1, -0.5F * vert2);
         tessellator.addVertex(0.866 * vert2, vert1, -0.5F * vert2);
         tessellator.addVertex(0.0, vert1, 1.0F * vert2);
         tessellator.addVertex(-0.866 * vert2, vert1, -0.5F * vert2);
         tessellator.draw();
      }

      GL11.glPopMatrix();
      GL11.glDepthMask(true);
      GL11.glDisable(2884);
      GL11.glDisable(3042);
      GL11.glShadeModel(7424);
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      GL11.glEnable(3553);
      GL11.glEnable(3008);
      RenderHelper.enableStandardItemLighting();
   }
}

package com.hbm.particle;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.awt.Color;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.EntityFX;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;
import org.lwjgl.opengl.GL11;

@SideOnly(Side.CLIENT)
public class ParticleFoundry extends EntityFX {
   protected int color;
   protected ForgeDirection dir;
   protected double length;
   protected double base;
   protected double offset;
   public static final ResourceLocation lava = new ResourceLocation("hbm:textures/blocks/lava_gray.png");
   private TextureManager theRenderEngine;

   public ParticleFoundry(TextureManager texan, World world, double x, double y, double z, int color, int direction, double length, double base, double offset) {
      super(world, x, y, z);
      this.color = color;
      this.dir = ForgeDirection.getOrientation(direction);
      this.theRenderEngine = texan;
      this.length = length;
      this.base = base;
      this.offset = offset;
      this.particleMaxAge = 20;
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

   public void renderParticle(Tessellator tess, float interp, float x, float y, float z, float oX, float oZ) {
      EntityPlayer player = Minecraft.getMinecraft().thePlayer;
      double dX = player.lastTickPosX + (player.posX - player.lastTickPosX) * interp;
      double dY = player.lastTickPosY + (player.posY - player.lastTickPosY) * interp;
      double dZ = player.lastTickPosZ + (player.posZ - player.lastTickPosZ) * interp;
      float pX = (float)(this.prevPosX + (this.posX - this.prevPosX) * interp - dX);
      float pY = (float)(this.prevPosY + (this.posY - this.prevPosY) * interp - dY);
      float pZ = (float)(this.prevPosZ + (this.posZ - this.prevPosZ) * interp - dZ);
      ForgeDirection rot = this.dir.getRotation(ForgeDirection.UP);
      double width = 0.0625 + (this.particleAge + interp) / this.particleMaxAge * 0.0625;
      double girth = 0.125 * (1.0F - (this.particleAge + interp) / this.particleMaxAge);
      Color color = new Color(this.color).brighter();
      double brightener = 0.7;
      int r = (int)(255.0 - (255.0 - color.getRed()) * brightener);
      int g = (int)(255.0 - (255.0 - color.getGreen()) * brightener);
      int b = (int)(255.0 - (255.0 - color.getBlue()) * brightener);
      GL11.glColor3f(r / 255.0F, g / 255.0F, b / 255.0F);
      GL11.glPushMatrix();
      GL11.glDisable(2884);
      GL11.glDisable(3042);
      GL11.glTranslatef(pX, pY, pZ);
      this.theRenderEngine.bindTexture(lava);
      tess.startDrawingQuads();
      tess.setNormal(0.0F, 1.0F, 0.0F);
      tess.setBrightness(240);
      double dirXG = this.dir.offsetX * girth;
      double dirZG = this.dir.offsetZ * girth;
      double rotXW = rot.offsetX * width;
      double rotZW = rot.offsetZ * width;
      double uMin = 0.5 - width;
      double uMax = 0.5 + width;
      double vMin = 0.0;
      double vMax = this.length;
      double add = (int)(System.currentTimeMillis() / 100L % 16L) / 16.0;
      tess.addVertexWithUV(rotXW, girth, rotZW, uMax, vMax + add + girth);
      tess.addVertexWithUV(-rotXW, girth, -rotZW, uMin, vMax + add + girth);
      tess.addVertexWithUV(-rotXW, -this.length, -rotZW, uMin, vMin + add);
      tess.addVertexWithUV(rotXW, -this.length, rotZW, uMax, vMin + add);
      tess.addVertexWithUV(dirXG + rotXW, 0.0, dirZG + rotZW, uMax, vMax + add);
      tess.addVertexWithUV(dirXG - rotXW, 0.0, dirZG - rotZW, uMin, vMax + add);
      tess.addVertexWithUV(dirXG - rotXW, -this.length, dirZG - rotZW, uMin, vMin + add);
      tess.addVertexWithUV(dirXG + rotXW, -this.length, dirZG + rotZW, uMax, vMin + add);
      double wMin = 0.0;
      tess.addVertexWithUV(rotXW, girth, rotZW, wMin, vMax + add + girth);
      tess.addVertexWithUV(dirXG + rotXW, 0.0, dirZG + rotZW, girth, vMax + add);
      tess.addVertexWithUV(dirXG + rotXW, -this.length, dirZG + rotZW, girth, vMin + add);
      tess.addVertexWithUV(rotXW, -this.length, rotZW, wMin, vMin + add);
      tess.addVertexWithUV(-rotXW, girth, -rotZW, wMin, vMax + add + girth);
      tess.addVertexWithUV(dirXG - rotXW, 0.0, dirZG - rotZW, girth, vMax + add);
      tess.addVertexWithUV(dirXG - rotXW, -this.length, dirZG - rotZW, girth, vMin + add);
      tess.addVertexWithUV(-rotXW, -this.length, -rotZW, wMin, vMin + add);
      double dirOX = this.dir.offsetX * this.offset;
      double dirOZ = this.dir.offsetZ * this.offset;
      vMax = this.offset;
      tess.addVertexWithUV(rotXW, 0.0, rotZW, uMax, vMax - add);
      tess.addVertexWithUV(-rotXW, 0.0, -rotZW, uMin, vMax - add);
      tess.addVertexWithUV(-rotXW - dirOX, this.base, -rotZW - dirOZ, uMin, vMin - add);
      tess.addVertexWithUV(rotXW - dirOX, this.base, rotZW - dirOZ, uMax, vMin - add);
      tess.addVertexWithUV(rotXW, girth, rotZW, uMax, vMax - add + 0.25);
      tess.addVertexWithUV(-rotXW, girth, -rotZW, uMin, vMax - add + 0.25);
      tess.addVertexWithUV(-rotXW - dirOX, this.base + girth, -rotZW - dirOZ, uMin, vMin - add + 0.25);
      tess.addVertexWithUV(rotXW - dirOX, this.base + girth, rotZW - dirOZ, uMax, vMin - add + 0.25);
      tess.addVertexWithUV(rotXW, 0.0, rotZW, girth, vMax - add + 0.75);
      tess.addVertexWithUV(rotXW, girth, rotZW, wMin, vMax - add + 0.75);
      tess.addVertexWithUV(rotXW - dirOX, this.base + girth, rotZW - dirOZ, wMin, vMin - add + 0.75);
      tess.addVertexWithUV(rotXW - dirOX, this.base, rotZW - dirOZ, girth, vMin - add + 0.75);
      tess.addVertexWithUV(-rotXW, 0.0, -rotZW, girth, vMax - add + 0.75);
      tess.addVertexWithUV(-rotXW, girth, -rotZW, wMin, vMax - add + 0.75);
      tess.addVertexWithUV(-rotXW - dirOX, this.base + girth, -rotZW - dirOZ, wMin, vMin - add + 0.75);
      tess.addVertexWithUV(-rotXW - dirOX, this.base, -rotZW - dirOZ, girth, vMin - add + 0.75);
      vMax = 0.125;
      tess.addVertexWithUV(dirXG + rotXW, 0.0, dirZG + rotZW, uMax, vMin + add + 0.75);
      tess.addVertexWithUV(dirXG - rotXW, 0.0, dirZG - rotZW, uMin, vMin + add + 0.75);
      tess.addVertexWithUV(-rotXW, girth, -rotZW, uMin, vMax + add + 0.75);
      tess.addVertexWithUV(rotXW, girth, rotZW, uMax, vMax + add + 0.75);
      tess.draw();
      GL11.glColor3f(1.0F, 1.0F, 1.0F);
      GL11.glEnable(2884);
      GL11.glPopMatrix();
   }
}

// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/dim/thatmo/SkyProviderThatmo.java（1:1，仅重写包名）
package com.hbm.hashup.space.dim.thatmo;

import com.hbm.hashup.space.dim.CelestialBody;
import com.hbm.hashup.space.dim.SkyProviderCelestial;
import com.hbm.hashup.space.dim.trait.CelestialBodyTrait;
import com.hbm.interfaces.Spaghetti;
import com.hbm.main.ResourceManager;
import com.hbm.hashup.space.render.util.SpaceBeamPronter;
import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Vec3;
import org.lwjgl.opengl.GL11;
import com.hbm.hashup.space.content.SpaceResources;

public class SkyProviderThatmo extends SkyProviderCelestial {
   private static final ResourceLocation texture = new ResourceLocation("hbm:textures/particle/shockwave.png");
   private static final ResourceLocation ThatmoShield = new ResourceLocation("hbmhashup:textures/particle/cens.png");
   private static final ResourceLocation flash = new ResourceLocation("hbmhashup:textures/misc/space/flare.png");

   @Spaghetti("jesus christ man please refactor this")
   @Override
   public void renderSpecialEffects(float partialTicks, WorldClient world, Minecraft mc) {
      float alpha = WorldProviderThatmo.flashd <= 0.0F ? 0.0F : 1.0F - Math.min(1.0F, WorldProviderThatmo.flashd / 100.0F);
      GL11.glPushMatrix();
      float var14 = WorldProviderThatmo.flashd * 2.0F + partialTicks;
      GL11.glEnable(3042);
      GL11.glRotated(180.0, 0.0, 5.0, 0.0);
      GL11.glRotated(90.0, -12.0, 7.3F, -4.0);
      mc.renderEngine.bindTexture(texture);
      GL11.glColor4f(1.0F, 1.0F, 1.0F, alpha);
      Tessellator tessellator = Tessellator.instance;
      tessellator.startDrawingQuads();
      tessellator.addVertexWithUV(-var14, 100.0, -var14, 0.0, 0.0);
      tessellator.addVertexWithUV(var14, 100.0, -var14, 1.0, 0.0);
      tessellator.addVertexWithUV(var14, 100.0, var14, 1.0, 1.0);
      tessellator.addVertexWithUV(-var14, 100.0, var14, 0.0, 1.0);
      tessellator.draw();
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      GL11.glRotated(180.0, 0.0, 5.0, 0.0);
      GL11.glRotated(90.0, -12.0, 7.3F, -4.0);
      var14 *= 0.5F;
      mc.renderEngine.bindTexture(flash);
      GL11.glColor4f(1.0F, 1.0F, 1.0F, alpha);
      tessellator.startDrawingQuads();
      tessellator.addVertexWithUV(-var14, 100.0, -var14, 0.0, 0.0);
      tessellator.addVertexWithUV(var14, 100.0, -var14, 1.0, 0.0);
      tessellator.addVertexWithUV(var14, 100.0, var14, 1.0, 1.0);
      tessellator.addVertexWithUV(-var14, 100.0, var14, 0.0, 1.0);
      tessellator.draw();
      GL11.glPopMatrix();
      Random random = new Random(42L);
      float alt = WorldProviderThatmo.altitude + partialTicks;
      float rnd = WorldProviderThatmo.randPos;
      float beamscale = WorldProviderThatmo.scale;
      float shieldscale = WorldProviderThatmo.shield;
      float waveinterp = WorldProviderThatmo.nmass;
      float shieldinterp = WorldProviderThatmo.shielde;
      float shielalpha = WorldProviderThatmo.csyw + partialTicks;
      GL11.glShadeModel(7424);
      GL11.glEnable(3553);
      float alphad = 1.0F - Math.min(1.0F, waveinterp / 100.0F);
      float alpd = 1.0F - Math.min(1.0F, shielalpha / 100.0F);
      GL11.glPushMatrix();
      GL11.glTranslated(21.5, 33.0, -28.0);
      GL11.glScaled(0.0F + shieldscale, 0.0F + shieldscale, 0.0F + shieldscale);
      GL11.glRotated(90.0, -10.0, -1.0, 50.0);
      GL11.glRotated(20.0, -0.0, -1.0, 1.0);
      GL11.glColor4d(1.0, 1.0, 1.0, alphad);
      mc.renderEngine.bindTexture(texture);
      SpaceResources.plane.renderAll();
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      GL11.glTranslated(21.5, 33.0, -28.0);
      GL11.glScaled(0.0F + shieldinterp, 0.0F + shieldinterp, 0.0F + shieldinterp);
      GL11.glRotated(90.0, -10.0, -1.0, 50.0);
      GL11.glRotated(20.0, -0.0, -1.0, 1.0);
      GL11.glColor4d(1.0, 1.0, 1.0, alpd);
      mc.renderEngine.bindTexture(ThatmoShield);
      SpaceResources.plane.renderAll();
      GL11.glPopMatrix();

      for (WorldProviderThatmo.Meteor meteor : WorldProviderThatmo.meteors) {
         GL11.glPushMatrix();
         GL11.glDisable(2912);
         GL11.glEnable(3553);
         double dx = mc.thePlayer.prevPosX + (mc.thePlayer.posX - mc.thePlayer.prevPosX) * partialTicks;
         double dy = mc.thePlayer.prevPosY + (mc.thePlayer.posY - mc.thePlayer.prevPosY) * partialTicks;
         double dz = mc.thePlayer.prevPosZ + (mc.thePlayer.posZ - mc.thePlayer.prevPosZ) * partialTicks;
         Vec3 vec = Vec3.createVectorHelper(meteor.posX - dx, meteor.posY - dy, meteor.posZ - dz);
         Vec3 vec2 = Vec3.createVectorHelper(meteor.posX - dx, meteor.posY - dy, meteor.posZ - dz);
         double l = Math.min((double)(Minecraft.getMinecraft().gameSettings.renderDistanceChunks * 16), vec.lengthVector());
         vec = vec.normalize();
         Vec3 vecd = Vec3.createVectorHelper(vec.xCoord * l, vec.yCoord * l, vec.zCoord * l);
         GL11.glTranslated(vecd.xCoord, vecd.yCoord, vecd.zCoord);
         double descent = 2017.0 - meteor.posY;
         double quadratic = (-1.0 * Math.pow(descent, 2.0) + 1517.0 * descent) / 41.0;
         float scalar = (float)(quadratic / vec2.lengthVector());
         GL11.glScaled(scalar, scalar, scalar);
         this.renderGlow(new ResourceLocation("hbm:textures/particle/flare.png"), 1.0, 1.0, 1.0, partialTicks);
         GL11.glDisable(3553);
         GL11.glEnable(2912);
         GL11.glPopMatrix();
      }

      for (WorldProviderThatmo.Meteor fragment : WorldProviderThatmo.fragments) {
         GL11.glPushMatrix();
         GL11.glDisable(2912);
         GL11.glEnable(3553);
         double dx = mc.thePlayer.prevPosX + (mc.thePlayer.posX - mc.thePlayer.prevPosX) * partialTicks;
         double dy = mc.thePlayer.prevPosY + (mc.thePlayer.posY - mc.thePlayer.prevPosY) * partialTicks;
         double dz = mc.thePlayer.prevPosZ + (mc.thePlayer.posZ - mc.thePlayer.prevPosZ) * partialTicks;
         Vec3 vec = Vec3.createVectorHelper(fragment.posX - dx, fragment.posY - dy, fragment.posZ - dz);
         Vec3 vec2 = Vec3.createVectorHelper(fragment.posX - dx, fragment.posY - dy, fragment.posZ - dz);
         double l = Math.min((double)(Minecraft.getMinecraft().gameSettings.renderDistanceChunks * 16), vec.lengthVector());
         vec = vec.normalize();
         Vec3 vecd = Vec3.createVectorHelper(vec.xCoord * l, vec.yCoord * l, vec.zCoord * l);
         GL11.glTranslated(vecd.xCoord, vecd.yCoord, vecd.zCoord);
         double descent = 2017.0 - fragment.posY;
         double quadratic = (-1.0 * Math.pow(descent, 2.0) + 1517.0 * descent) / 82.0;
         float scalar = (float)(quadratic / vec2.lengthVector());
         GL11.glScaled(scalar, scalar, scalar);
         this.renderGlow(new ResourceLocation("hbm:textures/particle/flare.png"), 1.0, 1.0, 1.0, partialTicks);
         GL11.glDisable(3553);
         GL11.glEnable(2912);
         GL11.glPopMatrix();
      }

      for (WorldProviderThatmo.Meteor smoke : WorldProviderThatmo.smoke) {
         GL11.glPushMatrix();
         GL11.glDisable(2912);
         GL11.glEnable(3553);
         double dx = mc.thePlayer.prevPosX + (mc.thePlayer.posX - mc.thePlayer.prevPosX) * partialTicks;
         double dy = mc.thePlayer.prevPosY + (mc.thePlayer.posY - mc.thePlayer.prevPosY) * partialTicks;
         double dz = mc.thePlayer.prevPosZ + (mc.thePlayer.posZ - mc.thePlayer.prevPosZ) * partialTicks;
         Vec3 vec = Vec3.createVectorHelper(smoke.posX - dx, smoke.posY - dy, smoke.posZ - dz);
         Vec3 vec2 = Vec3.createVectorHelper(smoke.posX - dx, smoke.posY - dy, smoke.posZ - dz);
         double l = Math.min((double)(Minecraft.getMinecraft().gameSettings.renderDistanceChunks * 16), vec.lengthVector());
         vec = vec.normalize();
         Vec3 vecd = Vec3.createVectorHelper(vec.xCoord * l, vec.yCoord * l, vec.zCoord * l);
         GL11.glTranslated(vecd.xCoord, vecd.yCoord, vecd.zCoord);
         double descent = 2017.0 - smoke.posY;
         double quadratic = (-1.0 * Math.pow(descent, 2.0) + 1517.0 * descent) / 82.0;
         float scalar = (float)(quadratic / vec2.lengthVector());
         GL11.glColor4d(1.0, 0.0, 0.0, 1.0);
         GL11.glScaled(scalar, scalar, scalar);
         this.renderSmoke(new ResourceLocation("hbm:textures/particle/particle_base.png"), smoke.age);
         GL11.glDisable(3553);
         GL11.glEnable(2912);
         GL11.glPopMatrix();
      }

      GL11.glPushMatrix();
      GL11.glTranslated(16.5, 28.5, 100.0);
      GL11.glScaled(10.0, 10.0, 10.0);
      GL11.glRotated(-63.5, 0.0, 0.0, 1.0);
      SpaceBeamPronter.prontBeam(
         Vec3.createVectorHelper(0.0, WorldProviderThatmo.flashd * 0.5, 0.0),
         SpaceBeamPronter.EnumWaveType.SPIRAL,
         SpaceBeamPronter.EnumBeamType.SOLID,
         2105440,
         2105440,
         0,
         1,
         0.0F,
         6,
         0.040000003F,
         alpha
      );
      SpaceBeamPronter.prontBeam(
         Vec3.createVectorHelper(0.0, WorldProviderThatmo.flashd * 0.5, 0.0),
         SpaceBeamPronter.EnumWaveType.SPIRAL,
         SpaceBeamPronter.EnumBeamType.SOLID,
         2105440,
         2105440,
         0,
         1,
         0.0F,
         6,
         0.120000005F,
         alpha
      );
      SpaceBeamPronter.prontBeam(
         Vec3.createVectorHelper(0.0, WorldProviderThatmo.flashd * 0.5, 0.0),
         SpaceBeamPronter.EnumWaveType.RANDOM,
         SpaceBeamPronter.EnumBeamType.SOLID,
         2105440,
         2105440,
         (int)(world.getTotalWorldTime() / 5L) % 1000,
         25,
         0.2F,
         6,
         0.020000001F,
         alpha
      );
      GL11.glRotated(27.0, 0.0, 80.0, 0.0);
      GL11.glColor4f(1.0F, 1.0F, 1.0F, alpha);
      GL11.glPopMatrix();
      GL11.glEnable(3553);
      GL11.glDepthMask(true);
      GL11.glPushMatrix();
      GL11.glTranslated(145.0, 75.5, -15.0);
      GL11.glRotated(90.0, -10.0, -1.0, 50.0);
      GL11.glRotated(20.0, -0.0, -1.0, 1.0);
      GL11.glScaled(6.0, 6.0, 6.0);
      GL11.glColor4d(1.0, 1.0, 1.0, 1.0);
      SpaceBeamPronter.prontBeam(
         Vec3.createVectorHelper(0.0, beamscale, 0.0),
         SpaceBeamPronter.EnumWaveType.SPIRAL,
         SpaceBeamPronter.EnumBeamType.SOLID,
         16748544,
         16748544,
         0,
         2,
         0.0F,
         2,
         alphad * 0.1F,
         0.5F
      );
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      GL11.glRotated(25.0 * rnd, -12.0, 5.0 + rnd, 2.0 + rnd);
      GL11.glRotated(15.0 * rnd, -11.0, 20.0 + rnd, 1.0 + rnd);
      GL11.glTranslated(50.0F - rnd, alt - rnd * rnd, -10.0F * rnd);

      for (int i = 0; i < 17; i++) {
         GL11.glTranslated(-rnd, 0 - random.nextInt(20), rnd);
         SpaceBeamPronter.prontBeam(
            Vec3.createVectorHelper(0.0, 5.0, 0.0),
            SpaceBeamPronter.EnumWaveType.SPIRAL,
            SpaceBeamPronter.EnumBeamType.SOLID,
            16748544,
            16748544,
            0,
            1,
            0.0F,
            6,
            0.040000003F,
            0.5F
         );
      }

      GL11.glPopMatrix();
      GL11.glPushMatrix();
      GL11.glRotated(45.0 * rnd, -12.0, 5.0, 0.0);
      GL11.glTranslated(-40.0F + rnd, alt - 50.0F * rnd, -90.0F * rnd);

      for (int i = 0; i < 17; i++) {
         GL11.glTranslated(-rnd, 0 - random.nextInt(20), -1.0F - rnd);
         SpaceBeamPronter.prontBeam(
            Vec3.createVectorHelper(0.0, 5.0, 0.0),
            SpaceBeamPronter.EnumWaveType.SPIRAL,
            SpaceBeamPronter.EnumBeamType.SOLID,
            16748544,
            16748544,
            0,
            1,
            0.0F,
            6,
            0.040000003F,
            0.5F
         );
      }

      GL11.glPopMatrix();
      GL11.glPushMatrix();
      GL11.glRotated(-90.0 * rnd, -12.0, 5.0, -65.0);
      GL11.glTranslated(-10.0F * rnd, rnd + alt - 110.0F, -80.0F + rnd);

      for (int i = 0; i < 17; i++) {
         GL11.glTranslated(-rnd, 0 - random.nextInt(20), -1.0F - rnd);
         SpaceBeamPronter.prontBeam(
            Vec3.createVectorHelper(0.0, 5.0, 0.0),
            SpaceBeamPronter.EnumWaveType.SPIRAL,
            SpaceBeamPronter.EnumBeamType.SOLID,
            16748544,
            16748544,
            0,
            1,
            0.0F,
            6,
            0.040000003F,
            0.5F
         );
      }

      GL11.glPopMatrix();
      GL11.glPushMatrix();
      GL11.glRotated(-53.649297, -11.0, 5.0, -65.0);
      GL11.glTranslated(80.0F * rnd, rnd + alt - 110.0F, 55.0F + rnd);

      for (int i = 0; i < 17; i++) {
         GL11.glTranslated(-rnd, 0 - random.nextInt(20), -1.0F - rnd);
         SpaceBeamPronter.prontBeam(
            Vec3.createVectorHelper(0.0, 5.0, 0.0),
            SpaceBeamPronter.EnumWaveType.SPIRAL,
            SpaceBeamPronter.EnumBeamType.SOLID,
            16748544,
            16748544,
            0,
            1,
            0.0F,
            6,
            0.040000003F,
            0.5F
         );
      }

      GL11.glPopMatrix();
      GL11.glPushMatrix();
      GL11.glRotated(-25.0 - rnd, -16.0, 5.0, 0.0);
      GL11.glTranslated(-60.0F - rnd, alt - 150.0F * rnd, 20.0F * rnd);

      for (int i = 0; i < 17; i++) {
         GL11.glTranslated(-rnd, 0 - random.nextInt(15), rnd);
         SpaceBeamPronter.prontBeam(
            Vec3.createVectorHelper(0.0, 5.0, 0.0),
            SpaceBeamPronter.EnumWaveType.SPIRAL,
            SpaceBeamPronter.EnumBeamType.SOLID,
            16748544,
            16748544,
            0,
            1,
            0.0F,
            6,
            0.040000003F,
            0.5F
         );
      }

      GL11.glPopMatrix();
      GL11.glPushMatrix();
      GL11.glRotated(-65.0 - rnd, -12.0, 5.0, 0.0);
      GL11.glTranslated(50.0F + rnd, alt - 150.0F * rnd, -80.0F * rnd);

      for (int i = 0; i < 17; i++) {
         GL11.glTranslated(rnd, 0 - random.nextInt(15), -rnd);
         SpaceBeamPronter.prontBeam(
            Vec3.createVectorHelper(0.0, 5.0, 0.0),
            SpaceBeamPronter.EnumWaveType.SPIRAL,
            SpaceBeamPronter.EnumBeamType.SOLID,
            16748544,
            16748544,
            0,
            1,
            0.0F,
            6,
            0.040000003F,
            0.5F
         );
      }

      GL11.glPopMatrix();
      GL11.glEnable(2884);
      GL11.glDepthMask(false);
   }

   @Override
   public void renderSmoke(ResourceLocation loc1, long age) {
      GL11.glPushMatrix();
      GL11.glEnable(3042);
      float f4 = 1.0F;
      float f5 = 0.5F;
      float f6 = 0.25F;
      float dark = 1.0F - Math.min((float)age / 35.0F, 1.0F);
      GL11.glRotatef(180.0F - RenderManager.instance.playerViewY, 0.0F, 1.0F, 0.0F);
      GL11.glRotatef(-RenderManager.instance.playerViewX, 1.0F, 0.0F, 0.0F);
      GL11.glColor4d(0.6 * dark + 0.0, 0.6 * dark + 0.0, 1.0F * dark + 0.0, 1.0);
      Tessellator tess = Tessellator.instance;
      TextureManager tex = Minecraft.getMinecraft().getTextureManager();
      tess.startDrawingQuads();
      tess.setNormal(0.0F, 1.0F, 0.0F);
      tess.addVertexWithUV(0.0F - f5, 0.0F - f6, 0.0, 1.0, 0.0);
      tess.addVertexWithUV(f4 - f5, 0.0F - f6, 0.0, 0.0, 0.0);
      tess.addVertexWithUV(f4 - f5, f4 - f6, 0.0, 0.0, 1.0);
      tess.addVertexWithUV(0.0F - f5, f4 - f6, 0.0, 1.0, 1.0);
      tex.bindTexture(loc1);
      tess.draw();
      GL11.glDisable(3042);
      GL11.glPopMatrix();
   }

   @Override
   public void renderGlow(ResourceLocation loc1, double x, double y, double z, float partialTicks) {
      GL11.glPushMatrix();
      GL11.glEnable(3042);
      float f4 = 1.0F;
      float f5 = 0.5F;
      float f6 = 0.25F;
      GL11.glRotatef(180.0F - RenderManager.instance.playerViewY, 0.0F, 1.0F, 0.0F);
      GL11.glRotatef(-RenderManager.instance.playerViewX, 1.0F, 0.0F, 0.0F);
      double near = 0.51 * (Math.min(40000.0, Math.max(0.0, y - 35000.0)) / 40000.0);
      double entry = near * (1.0 - Minecraft.getMinecraft().thePlayer.worldObj.getRainStrength(partialTicks))
         + (1.0 - Math.min(200.0, Math.max(0.0, x - 2017.0)) / 200.0);
      GL11.glColor4d(entry, entry, entry, entry);
      Tessellator tess = Tessellator.instance;
      TextureManager tex = Minecraft.getMinecraft().getTextureManager();
      tess.startDrawingQuads();
      tess.setNormal(0.0F, 1.0F, 0.0F);
      tess.addVertexWithUV(0.0F - f5, 0.0F - f6, 0.0, 1.0, 0.0);
      tess.addVertexWithUV(f4 - f5, 0.0F - f6, 0.0, 0.0, 0.0);
      tess.addVertexWithUV(f4 - f5, f4 - f6, 0.0, 0.0, 1.0);
      tess.addVertexWithUV(0.0F - f5, f4 - f6, 0.0, 1.0, 1.0);
      tex.bindTexture(loc1);
      tess.draw();
      GL11.glDisable(3042);
      GL11.glPopMatrix();
   }

   @Override
   public void render3DModel(float partialTicks, WorldClient world, Minecraft mc) {
      CelestialBody body = CelestialBody.getBody(world);
      CelestialBodyTrait.CBT_BATTLEFIELD wared = body.getTrait(CelestialBodyTrait.CBT_BATTLEFIELD.class);
      if (wared != null) {
         GL11.glPushMatrix();
         GL11.glEnable(2929);
         GL11.glDisable(3042);
         GL11.glTranslated(-35.0, 4.5, 100.0);
         GL11.glScaled(10.0, 10.0, 10.0);
         GL11.glRotated(180.0, 0.0, 5.0, 0.0);
         GL11.glRotated(90.0, -12.0, 5.0, 0.0);
         GL11.glDisable(2912);
         GL11.glColor4f(0.0F, 0.0F, 0.0F, 1.0F);
         GL11.glDepthRange(0.0, 1.0);
         mc.renderEngine.bindTexture(SpaceResources.sat_rail_tex);
         SpaceResources.sat_rail.renderAll();
         GL11.glClear(256);
         GL11.glEnable(3042);
         GL11.glPopMatrix();
      }
   }
}

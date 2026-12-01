// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/dim/SkyProviderCelestial.java（1:1，仅重写包名）
package com.hbm.hashup.space.dim;

import com.hbm.hashup.space.dim.orbit.OrbitalStation;
import com.hbm.hashup.space.dim.trait.CBT_Atmosphere;
import com.hbm.hashup.space.dim.trait.CBT_Destroyed;
import com.hbm.hashup.space.dim.trait.CBT_Dyson;
import com.hbm.hashup.space.dim.trait.CBT_Impact;
import com.hbm.hashup.space.dim.trait.CBT_Lights;
import com.hbm.hashup.space.dim.trait.CBT_War;
import com.hbm.hashup.space.dim.trait.CelestialBodyTrait;
import com.hbm.extprop.HbmLivingProps;
import com.hbm.main.ModEventHandlerClient;
import com.hbm.main.ModEventHandlerRenderer;
import com.hbm.main.ResourceManager;
import com.hbm.hashup.space.render.shader.SpaceShader;
import com.hbm.hashup.space.saveddata.SpaceSatelliteSavedData;
import com.hbm.hashup.space.saveddata.satellites.Satellite;
import com.hbm.hashup.space.util.SpaceMath;
import cpw.mods.fml.client.FMLClientHandler;
import cpw.mods.fml.relauncher.ReflectionHelper;
import java.util.List;
import java.util.Random;
import java.util.Map.Entry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderGlobal;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Vec3;
import net.minecraftforge.client.IRenderHandler;
import org.lwjgl.opengl.ContextCapabilities;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;
import org.lwjgl.opengl.GLContext;
import com.hbm.hashup.space.content.SpaceResources;
import com.hbm.hashup.space.render.SpaceRenderAccess;

public class SkyProviderCelestial extends IRenderHandler {
   private static final ResourceLocation planetTexture = new ResourceLocation("hbmhashup", "textures/misc/space/planet.png");
   private static final ResourceLocation flareTexture = new ResourceLocation("hbmhashup", "textures/misc/space/sunspike.png");
   private static final ResourceLocation nightTexture = new ResourceLocation("hbmhashup", "textures/misc/space/night.png");
   private static final ResourceLocation digammaStar = new ResourceLocation("hbmhashup", "textures/misc/space/star_digamma.png");
   private static final ResourceLocation lodeStar = new ResourceLocation("hbm", "textures/misc/star_lode.png");
   private static final ResourceLocation stationTexture = new ResourceLocation("hbmhashup", "textures/misc/space/station.png");
   private static final ResourceLocation impactTexture = new ResourceLocation("hbmhashup", "textures/misc/space/impact.png");
   private static final ResourceLocation shockwaveTexture = new ResourceLocation("hbm", "textures/particle/shockwave.png");
   private static final ResourceLocation shockFlareTexture = new ResourceLocation("hbm", "textures/particle/flare.png");
   private static final ResourceLocation ringTexture = new ResourceLocation("hbmhashup", "textures/misc/space/rings.png");
   private static final ResourceLocation destroyedBody = new ResourceLocation("hbmhashup", "textures/misc/space/destroyed.png");
   private static final ResourceLocation thatmoShield = new ResourceLocation("hbmhashup", "textures/particle/cens.png");
   private static final SpaceShader fleshShader = new SpaceShader(new ResourceLocation("hbmhashup", "shaders/fle.frag"));
   private static final ResourceLocation noise = new ResourceLocation("hbmhashup", "shaders/iChannel1.png");
   protected static final SpaceShader planetShader = new SpaceShader(new ResourceLocation("hbmhashup", "shaders/crescent.frag"));
   protected static final SpaceShader swarmShader = new SpaceShader(new ResourceLocation("hbmhashup", "shaders/swarm.vert"), new ResourceLocation("hbmhashup", "shaders/swarm.frag"));
   private static final ResourceLocation particleBase = new ResourceLocation("hbm:textures/particle/particle_base.png");
   private static final ResourceLocation[] citylights = new ResourceLocation[]{
      new ResourceLocation("hbmhashup", "textures/misc/space/citylights_0.png"),
      new ResourceLocation("hbmhashup", "textures/misc/space/citylights_1.png"),
      new ResourceLocation("hbmhashup", "textures/misc/space/citylights_2.png"),
      new ResourceLocation("hbmhashup", "textures/misc/space/citylights_3.png")
   };
   private static final ResourceLocation defaultMask = new ResourceLocation("hbmhashup", "textures/misc/space/default_mask.png");
   private static final String[] GL_SKY_LIST = new String[]{"glSkyList", "field_72771_w", "G"};
   private static final String[] GL_SKY_LIST2 = new String[]{"glSkyList2", "field_72781_x", "H"};
   public static boolean displayListsInitialized = false;
   public static int glSkyList;
   public static int glSkyList2;
   private static boolean gl13;
   private static int lastBrightestPixel = 0;

   public SkyProviderCelestial() {
      if (!displayListsInitialized) {
         this.initializeDisplayLists();
      }
   }

   private void initializeDisplayLists() {
      ContextCapabilities contextcapabilities = GLContext.getCapabilities();
      Minecraft mc = Minecraft.getMinecraft();
      glSkyList = (Integer)ReflectionHelper.getPrivateValue(RenderGlobal.class, mc.renderGlobal, GL_SKY_LIST);
      glSkyList2 = (Integer)ReflectionHelper.getPrivateValue(RenderGlobal.class, mc.renderGlobal, GL_SKY_LIST2);
      gl13 = contextcapabilities.OpenGL13;
      displayListsInitialized = true;
   }

   public void render(float partialTicks, WorldClient world, Minecraft mc) {
      if (world.provider instanceof WorldProviderCelestial) {
         WorldProviderCelestial celestialProvider = (WorldProviderCelestial)world.provider;
         if (lastBrightestPixel != SpaceRenderAccess.lightmapColors(mc.entityRenderer)[255] + SpaceRenderAccess.lightmapColors(mc.entityRenderer)[250]) {
            if (celestialProvider.updateLightmap(SpaceRenderAccess.lightmapColors(mc.entityRenderer))) {
               SpaceRenderAccess.lightmapTexture(mc.entityRenderer).updateDynamicTexture();
            }

            lastBrightestPixel = SpaceRenderAccess.lightmapColors(mc.entityRenderer)[255] + SpaceRenderAccess.lightmapColors(mc.entityRenderer)[250];
         }

         float fogIntensity = SpaceRenderAccess.lastFogDensity * 30.0F;
         CelestialBody body = CelestialBody.getBody(world);
         CelestialBody sun = body.getStar();
         CBT_Atmosphere atmosphere = body.getTrait(CBT_Atmosphere.class);
         boolean hasAtmosphere = atmosphere != null;
         float pressure = hasAtmosphere ? (float)atmosphere.getPressure() : 0.0F;
         float visibility = hasAtmosphere ? MathHelper.clamp_float(2.0F - pressure, 0.1F, 1.0F) : 1.0F;
         GL11.glDisable(3553);
         Vec3 skyColor = world.getSkyColor(mc.renderViewEntity, partialTicks);
         float skyR = (float)skyColor.xCoord;
         float skyG = (float)skyColor.yCoord;
         float skyB = (float)skyColor.zCoord;
         if (mc.renderViewEntity.posY > 300.0) {
            double curvature = MathHelper.clamp_float((800.0F - (float)mc.renderViewEntity.posY) / 500.0F, 0.0F, 1.0F);
            skyR = (float)(skyR * curvature);
            skyG = (float)(skyG * curvature);
            skyB = (float)(skyB * curvature);
         }

         if (mc.gameSettings.anaglyph) {
            float[] anaglyphColor = this.applyAnaglyph(skyR, skyG, skyB);
            skyR = anaglyphColor[0];
            skyG = anaglyphColor[1];
            skyB = anaglyphColor[2];
         }

         float planetR = skyR;
         float planetG = skyG;
         float planetB = skyB;
         if (fogIntensity > 0.01F) {
            Vec3 fogColor = world.getFogColor(partialTicks);
            planetR = (float)SpaceMath.clampedLerp(skyR, fogColor.xCoord, fogIntensity);
            planetG = (float)SpaceMath.clampedLerp(skyG, fogColor.yCoord, fogIntensity);
            planetB = (float)SpaceMath.clampedLerp(skyB, fogColor.zCoord, fogIntensity);
         }

         Vec3 planetTint = Vec3.createVectorHelper(planetR, planetG, planetB);
         Tessellator tessellator = Tessellator.instance;
         GL11.glDepthMask(false);
         GL11.glEnable(2912);
         GL11.glColor3f(skyR, skyG, skyB);
         GL11.glPushAttrib(128);
         GL11.glFogf(2915, 0.0F);
         GL11.glFogf(2916, Math.min(12.0F, (float)mc.gameSettings.renderDistanceChunks) * 16.0F);
         GL11.glCallList(glSkyList);
         GL11.glPopAttrib();
         GL11.glDisable(2912);
         GL11.glDisable(3008);
         GL11.glEnable(3553);
         GL11.glEnable(3042);
         RenderHelper.disableStandardItemLighting();
         OpenGlHelper.glBlendFunc(770, 771, 1, 0);
         float starBrightness = world.getStarBrightness(partialTicks) * visibility;
         float solarAngle = world.getCelestialAngle(partialTicks);
         float siderealAngle = (float)SolarSystem.calculateSiderealAngle(world, partialTicks, body);
         this.renderSunset(partialTicks, world, mc, solarAngle, pressure, body.surfaceTexture);
         this.renderStars(partialTicks, world, mc, starBrightness, solarAngle + siderealAngle, body.axialTilt);
         GL11.glPushMatrix();
         GL11.glRotatef(body.axialTilt, 1.0F, 0.0F, 0.0F);
         GL11.glRotatef(-90.0F, 0.0F, 1.0F, 0.0F);
         GL11.glRotatef(solarAngle * 360.0F, 1.0F, 0.0F, 0.0F);
         this.renderDigamma(partialTicks, world, mc, solarAngle);
         OpenGlHelper.glBlendFunc(770, 1, 1, 0);
         double sunSize = SolarSystem.calculateSunSize(body) * 4.0;
         double coronaSize = sunSize * (3.0F - MathHelper.clamp_float(pressure, 0.0F, 1.0F));
         this.renderSun(partialTicks, world, mc, sun, sunSize, coronaSize, visibility, pressure);
         float blendAmount = hasAtmosphere ? MathHelper.clamp_float(1.0F - world.getSunBrightnessFactor(partialTicks), 0.25F, 1.0F) : 1.0F;
         this.renderCelestials(partialTicks, world, mc, celestialProvider.metrics, solarAngle, null, planetTint, visibility, blendAmount, null, 24.0F);
         GL11.glEnable(3042);
         if (visibility > 0.2F) {
            if (world.provider.dimensionId == 0) {
               Satellite.renderDefault(partialTicks, world, mc, solarAngle, 1916169L, new float[]{1.0F, 0.534F, 0.385F, 1.0F});
            }

            for (Entry<Integer, Satellite> satelliteEntry : SpaceSatelliteSavedData.getClientSats().entrySet()) {
               satelliteEntry.getValue().render(partialTicks, world, mc, solarAngle, satelliteEntry.getKey().intValue());
            }

            for (OrbitalStation station : OrbitalStation.orbitingStations) {
               this.renderStation(partialTicks, world, mc, station, solarAngle);
            }
         }

         GL11.glPopMatrix();
         this.render3DModel(partialTicks, world, mc);
         CBT_War war = body.getTrait(CBT_War.class);
         if (war != null) {
            for (int i = 0; i < war.getProjectiles().size(); i++) {
               CBT_War.Projectile projectile = war.getProjectiles().get(i);
               float thing = projectile.getFlashtime() + partialTicks;
               if (projectile.getTravel() <= 0.0F) {
                  blendAmount = 1.0F - Math.min(1.0F, thing / 100.0F);
                  GL11.glPushMatrix();
                  this.render3DModel(partialTicks, world, mc);
                  GL11.glTranslated(projectile.getTranslateX() + 70.0, projectile.getTranslateY(), projectile.getTranslateZ() + 50.0);
                  GL11.glScaled(thing, thing, thing);
                  GL11.glRotated(90.0, -10.0, -1.0, 50.0);
                  GL11.glRotated(20.0, -0.0, -1.0, 1.0);
                  GL11.glColor4d(1.0, 1.0, 1.0, blendAmount);
                  mc.renderEngine.bindTexture(shockwaveTexture);
                  SpaceResources.plane.renderAll();
                  GL11.glPopMatrix();
                  GL11.glPushMatrix();
                  GL11.glTranslated(projectile.getTranslateX() + 70.0, projectile.getTranslateY(), projectile.getTranslateZ() + 50.0);
                  GL11.glScaled(thing * 0.4F, thing * 0.4F, thing * 0.4F);
                  GL11.glRotated(90.0, -10.0, -1.0, 50.0);
                  GL11.glRotated(20.0, -0.0, -1.0, 1.0);
                  GL11.glColor4d(1.0, 1.0, 1.0, blendAmount);
                  mc.renderEngine.bindTexture(thatmoShield);
                  SpaceResources.plane.renderAll();
                  GL11.glPopMatrix();
               }
            }
         }

         double playerX = mc.thePlayer.prevPosX + (mc.thePlayer.posX - mc.thePlayer.prevPosX) * partialTicks;
         double playerY = mc.thePlayer.prevPosY + (mc.thePlayer.posY - mc.thePlayer.prevPosY) * partialTicks;
         double playerZ = mc.thePlayer.prevPosZ + (mc.thePlayer.posZ - mc.thePlayer.prevPosZ) * partialTicks;

         for (WorldProviderCelestial.Meteor meteor : WorldProviderCelestial.meteors) {
            GL11.glPushMatrix();
            Vec3 offset = Vec3.createVectorHelper(meteor.posX - playerX, meteor.posY - playerY, meteor.posZ - playerZ);
            double offsetLength = offset.lengthVector();
            double distance = Math.min((double)(Minecraft.getMinecraft().gameSettings.renderDistanceChunks * 16), offsetLength);
            Vec3 offsetNormal = offsetLength >= 1.0E-4
               ? Vec3.createVectorHelper(offset.xCoord / offsetLength, offset.yCoord / offsetLength, offset.zCoord / offsetLength)
               : offset;
            Vec3 renderOffset = Vec3.createVectorHelper(offsetNormal.xCoord * distance, offsetNormal.yCoord * distance, offsetNormal.zCoord * distance);
            GL11.glTranslated(renderOffset.xCoord, renderOffset.yCoord, renderOffset.zCoord);
            double descent = 2017.0 - meteor.posY;
            double quadratic = (-(descent * descent) + 1517.0 * descent) / 41.0;
            float scalar = (float)(quadratic / offsetLength);
            GL11.glScaled(scalar, scalar, scalar);
            if (meteor.type == WorldProviderCelestial.MeteorType.SMOKE) {
               GL11.glColor4d(1.0, 0.0, 0.0, 1.0);
               this.renderSmoke(particleBase, meteor.age);
            } else {
               GL11.glColor4d(1.0, 1.0, 1.0, 1.0);
               this.renderGlow(shockFlareTexture, 1.0, 1.0, 1.0, partialTicks);
            }

            GL11.glPopMatrix();
         }

         if (body.hasRings) {
            GL11.glPushMatrix();
            GL11.glRotatef(body.axialTilt - body.ringTilt, 1.0F, 0.0F, 0.0F);
            GL11.glTranslatef(0.0F, -100.0F, 0.0F);
            GL11.glRotatef(-90.0F, 0.0F, 1.0F, 0.0F);
            this.renderRings(partialTicks, world, mc, body.ringTilt, body.ringColor, 200.0F, visibility);
            GL11.glPopMatrix();
         }

         this.renderSpecialEffects(partialTicks, world, mc);
         CelestialBodyTrait.CBT_COMPROMISED compromised = body.getTrait(CelestialBodyTrait.CBT_COMPROMISED.class);
         if (compromised != null) {
            GL11.glPushMatrix();
            float time = ((float)world.getWorldTime() + partialTicks) * 0.2F;
            GL11.glBlendFunc(770, 771);
            GL11.glDisable(2884);
            fleshShader.use();
            GL11.glScaled(194.5, 70.5, 94.5);
            GL11.glRotated(90.0, 0.0, 0.0, 1.0);
            mc.renderEngine.bindTexture(noise);
            SpaceResources.sphere_v2.renderAll();
            GL11.glRotatef(-90.0F, 0.0F, 1.0F, 0.0F);
            fleshShader.setUniform1f("iTime", time * 0.05F);
            fleshShader.setUniform1i("iChannel1", 0);
            fleshShader.stop();
            OpenGlHelper.glBlendFunc(770, 1, 1, 0);
            GL11.glPopMatrix();
         }

         GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
         GL11.glDisable(3042);
         GL11.glEnable(3008);
         GL11.glEnable(2912);
         GL11.glDisable(3553);
         GL11.glColor3f(0.0F, 0.0F, 0.0F);
         Vec3 pos = mc.thePlayer.getPosition(partialTicks);
         double heightAboveHorizon = pos.yCoord - world.getHorizon();
         if (heightAboveHorizon < 0.0) {
            GL11.glPushMatrix();
            GL11.glTranslatef(0.0F, 12.0F, 0.0F);
            GL11.glCallList(glSkyList2);
            GL11.glPopMatrix();
            float f8 = 1.0F;
            float f9 = -((float)(heightAboveHorizon + 65.0));
            float opposite = -f8;
            tessellator.startDrawingQuads();
            tessellator.setColorRGBA_I(0, 255);
            tessellator.addVertex(-f8, f9, f8);
            tessellator.addVertex(f8, f9, f8);
            tessellator.addVertex(f8, opposite, f8);
            tessellator.addVertex(-f8, opposite, f8);
            tessellator.addVertex(-f8, opposite, -f8);
            tessellator.addVertex(f8, opposite, -f8);
            tessellator.addVertex(f8, f9, -f8);
            tessellator.addVertex(-f8, f9, -f8);
            tessellator.addVertex(f8, opposite, -f8);
            tessellator.addVertex(f8, opposite, f8);
            tessellator.addVertex(f8, f9, f8);
            tessellator.addVertex(f8, f9, -f8);
            tessellator.addVertex(-f8, f9, -f8);
            tessellator.addVertex(-f8, f9, f8);
            tessellator.addVertex(-f8, opposite, f8);
            tessellator.addVertex(-f8, opposite, -f8);
            tessellator.addVertex(-f8, opposite, -f8);
            tessellator.addVertex(-f8, opposite, f8);
            tessellator.addVertex(f8, opposite, f8);
            tessellator.addVertex(f8, opposite, -f8);
            tessellator.draw();
         }

         if (world.provider.isSkyColored()) {
            GL11.glColor3f(skyR * 0.2F + 0.04F, skyG * 0.2F + 0.04F, skyB * 0.6F + 0.1F);
         } else {
            GL11.glColor3f(skyR, skyG, skyB);
         }

         GL11.glPushMatrix();
         GL11.glTranslatef(0.0F, -((float)(heightAboveHorizon - 16.0)), 0.0F);
         GL11.glCallList(glSkyList2);
         GL11.glPopMatrix();
         double sc = 1.0 / (pos.yCoord / 1000.0);
         double uvOffset = pos.xCoord / 1024.0 % 1.0;
         GL11.glPushMatrix();
         GL11.glEnable(3553);
         GL11.glDisable(3008);
         GL11.glDisable(2912);
         GL11.glEnable(3042);
         GL11.glBlendFunc(770, 771);
         float sunBrightness = world.getSunBrightness(partialTicks);
         GL11.glColor4f(sunBrightness, sunBrightness, sunBrightness, ((float)pos.yCoord - 200.0F) / 300.0F);
         mc.renderEngine.bindTexture(body.texture);
         GL11.glRotated(180.0, 1.0, 0.0, 0.0);
         tessellator.startDrawingQuads();
         tessellator.addVertexWithUV(-115.0 * sc, 100.0, -115.0 * sc, 0.0 + uvOffset, 0.0);
         tessellator.addVertexWithUV(115.0 * sc, 100.0, -115.0 * sc, 1.0 + uvOffset, 0.0);
         tessellator.addVertexWithUV(115.0 * sc, 100.0, 115.0 * sc, 1.0 + uvOffset, 1.0);
         tessellator.addVertexWithUV(-115.0 * sc, 100.0, 115.0 * sc, 0.0 + uvOffset, 1.0);
         tessellator.draw();
         GL11.glDisable(3553);
         GL11.glEnable(3008);
         GL11.glEnable(2912);
         GL11.glDisable(3042);
         OpenGlHelper.glBlendFunc(770, 1, 1, 0);
         GL11.glPopMatrix();
         GL11.glEnable(3553);
         GL11.glDepthMask(true);
      }
   }

   protected void renderSunset(float partialTicks, WorldClient world, Minecraft mc, float solarAngle, float pressure, ResourceLocation surfaceTexture) {
      Tessellator tessellator = Tessellator.instance;
      float[] sunsetColor = this.calcSunriseSunsetColors(partialTicks, world, mc, solarAngle, pressure);
      if (sunsetColor != null) {
         float[] anaglyphColor = mc.gameSettings.anaglyph ? this.applyAnaglyph(sunsetColor) : sunsetColor;
         float sunsetDirection = MathHelper.sin(world.getCelestialAngleRadians(partialTicks)) < 0.0F ? 180.0F : 0.0F;
         GL11.glDisable(3553);
         GL11.glShadeModel(7425);
         GL11.glPushMatrix();
         GL11.glRotatef(90.0F, 1.0F, 0.0F, 0.0F);
         GL11.glRotatef(sunsetDirection, 0.0F, 0.0F, 1.0F);
         GL11.glRotatef(90.0F, 0.0F, 0.0F, 1.0F);
         tessellator.startDrawing(6);
         tessellator.setColorRGBA_F(anaglyphColor[0], anaglyphColor[1], anaglyphColor[2], sunsetColor[3]);
         tessellator.addVertex(0.0, 100.0, 0.0);
         tessellator.setColorRGBA_F(sunsetColor[0], sunsetColor[1], sunsetColor[2], 0.0F);
         byte segments = 16;

         for (int j = 0; j <= segments; j++) {
            float angle = j * (float) Math.PI * 2.0F / segments;
            float sinAngle = MathHelper.sin(angle);
            float cosAngle = MathHelper.cos(angle);
            tessellator.addVertex(sinAngle * 120.0F, cosAngle * 120.0F, -cosAngle * 40.0F * sunsetColor[3]);
         }

         tessellator.draw();
         GL11.glPopMatrix();
         GL11.glShadeModel(7424);
         GL11.glEnable(3553);
         if (pressure < 0.05F) {
            Random rand = new Random(0L);
            GL11.glPushMatrix();
            double time = ((double)world.provider.getWorldTime() + partialTicks) * 0.002;
            GL11.glRotatef(90.0F, 1.0F, 0.0F, 0.0F);
            GL11.glRotatef(sunsetDirection, 0.0F, 0.0F, 1.0F);
            GL11.glRotatef(90.0F, 0.0F, 0.0F, 1.0F);
            mc.renderEngine.bindTexture(surfaceTexture);
            GL11.glColor4f(
               0.5F + rand.nextFloat() * 0.5F, 0.5F + rand.nextFloat() * 0.5F, 0.5F + rand.nextFloat() * 0.5F, rand.nextFloat() * sunsetColor[3] * 4.0F
            );
            OpenGlHelper.glBlendFunc(770, 32772, 1, 0);
            tessellator.startDrawing(0);

            for (int i = 0; i < 1024; i++) {
               tessellator.addVertex(rand.nextGaussian() * 50.0, 100.0, -((Math.abs(rand.nextGaussian() * 20.0) + time) % Math.abs(rand.nextGaussian()) * 20.0));
            }

            tessellator.draw();
            GL11.glPopMatrix();
         }
      }
   }

   protected float[] calcSunriseSunsetColors(float partialTicks, WorldClient world, Minecraft mc, float solarAngle, float pressure) {
      if (pressure < 0.05F) {
         float cutoff = 0.4F;
         float angle = MathHelper.cos(solarAngle * (float) Math.PI * 2.0F) - 0.0F;
         if (!(angle < -cutoff) && !(angle > cutoff)) {
            float colorIntensity = angle / cutoff * 0.5F + 0.5F;
            float alpha = 1.0F - (1.0F - MathHelper.sin(colorIntensity * (float) Math.PI)) * 0.99F;
            alpha *= alpha;
            return new float[]{0.9F, 1.0F, 1.0F, alpha * 0.2F};
         } else {
            return null;
         }
      } else {
         return world.provider.calcSunriseSunsetColors(world.getCelestialAngle(partialTicks), partialTicks);
      }
   }

   protected void renderStars(float partialTicks, WorldClient world, Minecraft mc, float starBrightness, float siderealAngle, float axialTilt) {
      Tessellator tessellator = Tessellator.instance;
      if (starBrightness > 0.0F) {
         GL11.glPushMatrix();
         GL11.glRotatef(axialTilt, 1.0F, 0.0F, 0.0F);
         mc.renderEngine.bindTexture(nightTexture);
         GL11.glBlendFunc(770, 1);
         float starBrightnessAlpha = starBrightness * 0.6F;
         GL11.glColor4f(1.0F, 1.0F, 1.0F, starBrightnessAlpha);
         GL11.glRotatef(-90.0F, 0.0F, 1.0F, 0.0F);
         GL11.glRotatef(siderealAngle * 360.0F, 1.0F, 0.0F, 0.0F);
         GL11.glRotatef(-90.0F, 1.0F, 0.0F, 0.0F);
         GL11.glColor4f(1.0F, 1.0F, 1.0F, starBrightnessAlpha);
         GL11.glRotatef(90.0F, 1.0F, 0.0F, 0.0F);
         GL11.glRotatef(-90.0F, 0.0F, 0.0F, 1.0F);
         this.renderSkyboxSide(tessellator, 4);
         GL11.glPushMatrix();
         GL11.glRotatef(90.0F, 1.0F, 0.0F, 0.0F);
         this.renderSkyboxSide(tessellator, 1);
         GL11.glPopMatrix();
         GL11.glPushMatrix();
         GL11.glRotatef(-90.0F, 1.0F, 0.0F, 0.0F);
         this.renderSkyboxSide(tessellator, 0);
         GL11.glPopMatrix();
         GL11.glRotatef(90.0F, 0.0F, 0.0F, 1.0F);
         this.renderSkyboxSide(tessellator, 5);
         GL11.glRotatef(90.0F, 0.0F, 0.0F, 1.0F);
         this.renderSkyboxSide(tessellator, 2);
         GL11.glRotatef(90.0F, 0.0F, 0.0F, 1.0F);
         this.renderSkyboxSide(tessellator, 3);
         OpenGlHelper.glBlendFunc(770, 771, 1, 0);
         GL11.glPopMatrix();
      }
   }

   protected void renderSun(
      float partialTicks, WorldClient world, Minecraft mc, CelestialBody sun, double sunSize, double coronaSize, float visibility, float pressure
   ) {
      Tessellator tessellator = Tessellator.instance;
      CBT_Dyson dyson = sun.getTrait(CBT_Dyson.class);
      int swarmCount = dyson != null ? dyson.size() : 0;
      if (sun.shader != null && sun.hasTrait(CBT_Destroyed.class)) {
         SpaceShader shader = sun.shader;
         double shaderSize = sunSize * sun.shaderScale;
         GL11.glBlendFunc(770, 771);
         shader.use();
         float time = ((float)world.getWorldTime() + partialTicks) / 20.0F;
         mc.renderEngine.bindTexture(noise);
         GL11.glPushMatrix();
         GL11.glRotatef(-90.0F, 0.0F, 1.0F, 0.0F);
         shader.setUniform1f("iTime", time);
         shader.setUniform1i("iChannel1", 0);
         tessellator.startDrawingQuads();
         tessellator.addVertexWithUV(-shaderSize, 100.0, -shaderSize, 0.0, 0.0);
         tessellator.addVertexWithUV(shaderSize, 100.0, -shaderSize, 1.0, 0.0);
         tessellator.addVertexWithUV(shaderSize, 100.0, shaderSize, 1.0, 1.0);
         tessellator.addVertexWithUV(-shaderSize, 100.0, shaderSize, 0.0, 1.0);
         tessellator.draw();
         shader.stop();
         GL11.glPopMatrix();
         OpenGlHelper.glBlendFunc(770, 1, 1, 0);
      } else {
         GL11.glDisable(3553);
         GL11.glColor4f(0.0F, 0.0F, 0.0F, 1.0F);
         tessellator.startDrawingQuads();
         tessellator.addVertex(-sunSize, 99.9, -sunSize);
         tessellator.addVertex(sunSize, 99.9, -sunSize);
         tessellator.addVertex(sunSize, 99.9, sunSize);
         tessellator.addVertex(-sunSize, 99.9, sunSize);
         tessellator.draw();
         GL11.glDepthMask(true);
         GL11.glColor4f(0.0F, 0.0F, 0.0F, 0.0F);
         tessellator.startDrawingQuads();
         tessellator.addVertexWithUV(-sunSize * 0.25, 100.1, -sunSize * 0.25, 0.0, 0.0);
         tessellator.addVertexWithUV(sunSize * 0.25, 100.1, -sunSize * 0.25, 1.0, 0.0);
         tessellator.addVertexWithUV(sunSize * 0.25, 100.1, sunSize * 0.25, 1.0, 1.0);
         tessellator.addVertexWithUV(-sunSize * 0.25, 100.1, sunSize * 0.25, 0.0, 1.0);
         tessellator.draw();
         GL11.glDepthMask(false);
         GL11.glEnable(3553);
         GL11.glColor4f(1.0F, 1.0F, 1.0F, visibility);
         mc.renderEngine.bindTexture(SolarSystem.kerbol.texture);
         float[] sunColor = world.provider instanceof WorldProviderCelestial
            ? ((WorldProviderCelestial)world.provider).getSunColor()
            : new float[]{1.0F, 1.0F, 1.0F};
         GL11.glColor4f(sunColor[0], sunColor[1], sunColor[2], visibility);
         tessellator.startDrawingQuads();
         tessellator.addVertexWithUV(-sunSize, 100.0, -sunSize, 0.0, 0.0);
         tessellator.addVertexWithUV(sunSize, 100.0, -sunSize, 1.0, 0.0);
         tessellator.addVertexWithUV(sunSize, 100.0, sunSize, 1.0, 1.0);
         tessellator.addVertexWithUV(-sunSize, 100.0, sunSize, 0.0, 1.0);
         tessellator.draw();
         GL11.glColor4f(sunColor[0], sunColor[1], sunColor[2], 1.0F - MathHelper.clamp_float(pressure, 0.0F, 1.0F) * 0.75F);
         mc.renderEngine.bindTexture(flareTexture);
         tessellator.startDrawingQuads();
         tessellator.addVertexWithUV(-coronaSize, 99.9, -coronaSize, 0.0, 0.0);
         tessellator.addVertexWithUV(coronaSize, 99.9, -coronaSize, 1.0, 0.0);
         tessellator.addVertexWithUV(coronaSize, 99.9, coronaSize, 1.0, 1.0);
         tessellator.addVertexWithUV(-coronaSize, 99.9, coronaSize, 0.0, 1.0);
         tessellator.draw();
         this.renderSwarm(partialTicks, world, mc, sunSize * 0.5, swarmCount);
         GL11.glDepthMask(true);
         GL11.glClear(256);
         GL11.glDepthMask(false);
      }
   }

   private void renderSwarm(float partialTicks, WorldClient world, Minecraft mc, double swarmRadius, int swarmCount) {
      Tessellator tessellator = Tessellator.instance;
      swarmShader.use();
      float swarmScreenSize = (float)(mc.displayHeight / mc.gameSettings.fovSetting * swarmRadius * 0.002);
      float time = ((float)world.getWorldTime() + partialTicks) / 800.0F;
      swarmShader.setUniform1f("iTime", time);
      int offsetLocation = swarmShader.getUniformLocation("iOffset");
      GL11.glBlendFunc(770, 771);
      GL11.glColor4f(0.0F, 0.0F, 0.0F, MathHelper.clamp_float(swarmScreenSize, 0.0F, 1.0F));
      GL11.glPushMatrix();
      GL11.glTranslatef(0.0F, 100.0F, 0.0F);
      GL11.glScaled(swarmRadius, swarmRadius, swarmRadius);
      GL11.glPushMatrix();
      GL11.glRotatef(80.0F, 1.0F, 0.0F, 0.0F);
      tessellator.startDrawing(0);

      for (int i = 0; i < swarmCount; i += 3) {
         swarmShader.setUniform1f(offsetLocation, i);
         float t = i + time;
         double x = Math.cos(t);
         double z = Math.sin(t);
         tessellator.addVertex(x, 0.0, z);
      }

      tessellator.draw();
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      GL11.glRotatef(60.0F, 0.0F, 1.0F, 0.0F);
      GL11.glRotatef(80.0F, 1.0F, 0.0F, 0.0F);
      tessellator.startDrawing(0);

      for (int i = 1; i < swarmCount; i += 3) {
         swarmShader.setUniform1f(offsetLocation, i);
         float t = i + time;
         double x = Math.cos(t);
         double z = Math.sin(t);
         tessellator.addVertex(x, 0.0, z);
      }

      tessellator.draw();
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      GL11.glRotatef(-60.0F, 0.0F, 1.0F, 0.0F);
      GL11.glRotatef(80.0F, 1.0F, 0.0F, 0.0F);
      tessellator.startDrawing(0);

      for (int i = 2; i < swarmCount; i += 3) {
         swarmShader.setUniform1f(offsetLocation, i);
         float t = i + time;
         double x = Math.cos(t);
         double z = Math.sin(t);
         tessellator.addVertex(x, 0.0, z);
      }

      tessellator.draw();
      GL11.glPopMatrix();
      GL11.glPopMatrix();
      swarmShader.stop();
      OpenGlHelper.glBlendFunc(770, 1, 1, 0);
   }

   protected void renderCelestials(
      float partialTicks,
      WorldClient world,
      Minecraft mc,
      List<SolarSystem.AstroMetric> metrics,
      float solarAngle,
      CelestialBody tidalLockedBody,
      Vec3 planetTint,
      float visibility,
      float blendAmount,
      CelestialBody orbiting,
      float maxSize
   ) {
      Tessellator tessellator = Tessellator.instance;
      float blendDarken = 0.1F;
      double transitionMinSize = 0.1;
      double transitionMaxSize = 0.5;

      for (SolarSystem.AstroMetric metric : metrics) {
         if (metric.distance != 0.0) {
            boolean orbitingThis = metric.body == orbiting;
            double uvOffset = orbitingThis ? 1.0 - ((double)world.getWorldTime() + partialTicks) / 1024.0 % 1.0 : 0.0;
            float axialTilt = orbitingThis ? 0.0F : metric.body.axialTilt;
            GL11.glPushMatrix();
            double size = MathHelper.clamp_double(metric.apparentSize, 0.0, maxSize);
            boolean renderPoint = size < transitionMaxSize;
            boolean renderBody = size > transitionMinSize;
            GL11.glRotated(metric.angle, 1.0, 0.0, 0.0);
            GL11.glRotated(metric.inclination, 0.0, 0.0, 1.0);
            GL11.glRotatef(axialTilt + 90.0F, 0.0F, 1.0F, 0.0F);
            if (renderBody) {
               if (metric.body.hasRings) {
                  GL11.glPushMatrix();
                  GL11.glColor4f(metric.body.ringColor[0], metric.body.ringColor[1], metric.body.ringColor[2], visibility);
                  mc.renderEngine.bindTexture(ringTexture);
                  GL11.glDisable(2884);
                  double ringSize = size * metric.body.ringSize;
                  GL11.glTranslatef(0.0F, 100.0F, 0.0F);
                  GL11.glRotated(-metric.angle, 0.0, 0.0, 1.0);
                  GL11.glRotatef(90.0F - metric.body.ringTilt, 1.0F, 0.0F, 0.0F);
                  GL11.glRotated(metric.angle, 0.0, 1.0, 0.0);
                  tessellator.startDrawingQuads();
                  tessellator.addVertexWithUV(-ringSize, 0.0, -ringSize, 0.0, 0.0);
                  tessellator.addVertexWithUV(ringSize, 0.0, -ringSize, 1.0, 0.0);
                  tessellator.addVertexWithUV(ringSize, 0.0, 0.0, 1.0, 0.5);
                  tessellator.addVertexWithUV(-ringSize, 0.0, 0.0, 0.0, 0.5);
                  tessellator.draw();
                  GL11.glEnable(2884);
                  GL11.glPopMatrix();
               }

               CBT_Destroyed d = metric.body.getTrait(CBT_Destroyed.class);
               if (d != null) {
                  double destroyedProgressClientInterpolation = d.destProgress + size * 0.5;
                  float alpha = (float)(1.0 - Math.min(1.0, destroyedProgressClientInterpolation / 100.0));
                  Random random = new Random(12L);
                  int numQuads = 30;

                  for (int i = 0; i < numQuads; i++) {
                     double radius = random.nextDouble() * size * d.destProgress;
                     double randomTheta = random.nextDouble() * Math.PI * 2.0;
                     double randomPhi = random.nextDouble() * Math.PI;
                     double randomX = radius * Math.sin(randomPhi) * Math.cos(randomTheta) * 0.7;
                     double randomY = radius * Math.sin(randomPhi) * Math.sin(randomTheta);
                     double randomZ = radius * Math.cos(randomPhi) * 0.7;
                     float randomRotation = random.nextFloat() * 360.0F;
                     double uMin = random.nextDouble();
                     double vMin = random.nextDouble();
                     double uMax = Math.min(uMin + random.nextDouble() * 0.2, 1.0);
                     double vMax = Math.min(vMin + random.nextDouble() * 0.2, 1.0);
                     GL11.glPushMatrix();
                     GL11.glTranslated(randomX * -0.05, randomY * 0.0, randomZ * -0.05);
                     GL11.glRotatef(randomRotation * d.destProgress * 0.05F, 0.0F, 1.0F, 0.0F);
                     mc.renderEngine.bindTexture(metric.body.texture);
                     GL11.glColor4d(1.0, 1.0, 1.0, 1.0);
                     tessellator.startDrawingQuads();
                     double qsize = size * random.nextDouble() * 0.1;
                     tessellator.addVertexWithUV(-qsize, 100.0, -qsize, uMin, vMin);
                     tessellator.addVertexWithUV(qsize, 100.0, -qsize, uMax, vMin);
                     tessellator.addVertexWithUV(qsize, 100.0, qsize, uMax, vMax);
                     tessellator.addVertexWithUV(-qsize, 100.0, qsize, uMin, vMax);
                     tessellator.draw();
                     GL11.glPopMatrix();
                     GL11.glPushMatrix();
                     GL11.glTranslated(randomX * 0.04, randomY * 0.0, randomZ * 0.04);
                     GL11.glRotatef(randomRotation * d.destProgress * 0.05F, 0.0F, 1.0F, 0.0F);
                     mc.renderEngine.bindTexture(destroyedBody);
                     GL11.glColor4d(1.0, 1.0, 1.0, 1.0);
                     tessellator.startDrawingQuads();
                     qsize = size * random.nextDouble() * 0.07;
                     tessellator.addVertexWithUV(-qsize, 100.0, -qsize, uMin, vMin);
                     tessellator.addVertexWithUV(qsize, 100.0, -qsize, uMax, vMin);
                     tessellator.addVertexWithUV(qsize, 100.0, qsize, uMax, vMax);
                     tessellator.addVertexWithUV(-qsize, 100.0, qsize, uMin, vMax);
                     tessellator.draw();
                     GL11.glPopMatrix();
                  }

                  GL11.glColor4f(1.0F, 1.0F, 1.0F, alpha);
                  mc.renderEngine.bindTexture(shockwaveTexture);
                  double interpe = d.destProgress * 0.5 * size * 0.1;
                  tessellator.startDrawingQuads();
                  tessellator.addVertexWithUV(-interpe, 100.0, -interpe, 0.0 + uvOffset, 0.0);
                  tessellator.addVertexWithUV(interpe, 100.0, -interpe, 1.0 + uvOffset, 0.0);
                  tessellator.addVertexWithUV(interpe, 100.0, interpe, 1.0 + uvOffset, 1.0);
                  tessellator.addVertexWithUV(-interpe, 100.0, interpe, 0.0 + uvOffset, 1.0);
                  tessellator.draw();
                  GL11.glColor4f(1.0F, 1.0F, 1.0F, alpha * 2.0F);
                  mc.renderEngine.bindTexture(shockFlareTexture);
                  destroyedProgressClientInterpolation = size * 3.0;
                  tessellator.startDrawingQuads();
                  tessellator.addVertexWithUV(-destroyedProgressClientInterpolation, 100.0, -destroyedProgressClientInterpolation, 0.0 + uvOffset, 0.0);
                  tessellator.addVertexWithUV(destroyedProgressClientInterpolation, 100.0, -destroyedProgressClientInterpolation, 1.0 + uvOffset, 0.0);
                  tessellator.addVertexWithUV(destroyedProgressClientInterpolation, 100.0, destroyedProgressClientInterpolation, 1.0 + uvOffset, 1.0);
                  tessellator.addVertexWithUV(-destroyedProgressClientInterpolation, 100.0, destroyedProgressClientInterpolation, 0.0 + uvOffset, 1.0);
                  tessellator.draw();
               } else {
                  GL11.glDisable(3042);
                  GL11.glColor4f(1.0F, 1.0F, 1.0F, visibility);
                  mc.renderEngine.bindTexture(metric.body.texture);
                  tessellator.startDrawingQuads();
                  tessellator.addVertexWithUV(-size, 100.0, -size, 0.0 + uvOffset, 0.0);
                  tessellator.addVertexWithUV(size, 100.0, -size, 1.0 + uvOffset, 0.0);
                  tessellator.addVertexWithUV(size, 100.0, size, 1.0 + uvOffset, 1.0);
                  tessellator.addVertexWithUV(-size, 100.0, size, 0.0 + uvOffset, 1.0);
                  tessellator.draw();
                  CBT_Impact impact = metric.body.getTrait(CBT_Impact.class);
                  CBT_Lights light = metric.body.getTrait(CBT_Lights.class);
                  double impactTime = impact != null ? (float)(world.getTotalWorldTime() - impact.time) + partialTicks : 0.0;
                  int lightIntensity = light != null && impactTime < 40.0 ? light.getIntensity() : 0;
                  int blackoutInterval = 8;
                  int maxBlackouts = 5;
                  int activeBlackouts = Math.min((int)(impactTime / blackoutInterval), maxBlackouts);
                  GL11.glEnable(3042);
                  OpenGlHelper.glBlendFunc(770, 771, 1, 0);
                  GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
                  planetShader.use();
                  planetShader.setUniform1f("phase", (float)(-metric.phase));
                  planetShader.setUniform1f("offset", (float)uvOffset);
                  planetShader.setUniform1i("lights", 0);
                  planetShader.setUniform1i("cityMask", 1);
                  planetShader.setUniform1i("blackouts", activeBlackouts);
                  mc.renderEngine.bindTexture(citylights[lightIntensity]);
                  if (gl13) {
                     GL13.glActiveTexture(33985);
                     mc.renderEngine.bindTexture(metric.body.cityMask != null ? metric.body.cityMask : defaultMask);
                     GL13.glActiveTexture(33984);
                  }

                  tessellator.startDrawingQuads();
                  tessellator.addVertexWithUV(-size, 100.0, -size, 0.0, 0.0);
                  tessellator.addVertexWithUV(size, 100.0, -size, 1.0, 0.0);
                  tessellator.addVertexWithUV(size, 100.0, size, 1.0, 1.0);
                  tessellator.addVertexWithUV(-size, 100.0, size, 0.0, 1.0);
                  tessellator.draw();
                  GL11.glEnable(3553);
                  planetShader.stop();
                  OpenGlHelper.glBlendFunc(770, 1, 1, 0);
                  if (impact != null) {
                     double lavaAlpha = Math.min(impactTime * 0.1, 1.0);
                     double impactSize = impactTime * 0.1 * size * 0.035;
                     double impactAlpha = 1.0 - Math.min(1.0, impactTime * 0.0015);
                     double flareSize = size * 1.5;
                     double flareAlpha = 1.0 - Math.min(1.0, impactTime * 0.002);
                     if (lavaAlpha > 0.0) {
                        GL11.glColor4d(1.0, 1.0, 1.0, lavaAlpha);
                        mc.renderEngine.bindTexture(impactTexture);
                        tessellator.startDrawingQuads();
                        tessellator.addVertexWithUV(-size, 100.0, -size, 0.0 + uvOffset, 0.0);
                        tessellator.addVertexWithUV(size, 100.0, -size, 1.0 + uvOffset, 0.0);
                        tessellator.addVertexWithUV(size, 100.0, size, 1.0 + uvOffset, 1.0);
                        tessellator.addVertexWithUV(-size, 100.0, size, 0.0 + uvOffset, 1.0);
                        tessellator.draw();
                     }

                     GL11.glPushMatrix();
                     GL11.glTranslated(-size * 0.5, 0.0, size * 0.4);
                     if (impactAlpha > 0.0) {
                        GL11.glColor4d(1.0, 1.0, 1.0, impactAlpha);
                        mc.renderEngine.bindTexture(shockwaveTexture);
                        tessellator.startDrawingQuads();
                        tessellator.addVertexWithUV(-impactSize, 100.0, -impactSize, 0.0, 0.0);
                        tessellator.addVertexWithUV(impactSize, 100.0, -impactSize, 1.0, 0.0);
                        tessellator.addVertexWithUV(impactSize, 100.0, impactSize, 1.0, 1.0);
                        tessellator.addVertexWithUV(-impactSize, 100.0, impactSize, 0.0, 1.0);
                        tessellator.draw();
                     }

                     if (flareAlpha > 0.0) {
                        GL11.glColor4d(1.0, 1.0, 1.0, flareAlpha);
                        mc.renderEngine.bindTexture(shockFlareTexture);
                        tessellator.startDrawingQuads();
                        tessellator.addVertexWithUV(-flareSize, 100.0, -flareSize, 0.0, 0.0);
                        tessellator.addVertexWithUV(flareSize, 100.0, -flareSize, 1.0, 0.0);
                        tessellator.addVertexWithUV(flareSize, 100.0, flareSize, 1.0, 1.0);
                        tessellator.addVertexWithUV(-flareSize, 100.0, flareSize, 0.0, 1.0);
                        tessellator.draw();
                     }

                     GL11.glPopMatrix();
                  }

                  GL11.glDisable(3553);
                  GL11.glColor4d(
                     planetTint.xCoord - blendDarken, planetTint.yCoord - blendDarken, planetTint.zCoord - blendDarken, 1.0F - blendAmount * visibility
                  );
                  tessellator.startDrawingQuads();
                  tessellator.addVertexWithUV(-size, 100.0, -size, 0.0, 0.0);
                  tessellator.addVertexWithUV(size, 100.0, -size, 1.0, 0.0);
                  tessellator.addVertexWithUV(size, 100.0, size, 1.0, 1.0);
                  tessellator.addVertexWithUV(-size, 100.0, size, 0.0, 1.0);
                  tessellator.draw();
                  GL11.glEnable(3553);
               }

               if (metric.body.hasRings) {
                  GL11.glColor4f(metric.body.ringColor[0], metric.body.ringColor[1], metric.body.ringColor[2], visibility);
                  mc.renderEngine.bindTexture(ringTexture);
                  double ringSize = size * metric.body.ringSize;
                  GL11.glDisable(2884);
                  GL11.glTranslatef(0.0F, 100.0F, 0.0F);
                  GL11.glRotated(-metric.angle, 0.0, 0.0, 1.0);
                  GL11.glRotatef(90.0F - metric.body.ringTilt, 1.0F, 0.0F, 0.0F);
                  GL11.glRotated(metric.angle, 0.0, 1.0, 0.0);
                  tessellator.startDrawingQuads();
                  tessellator.addVertexWithUV(-ringSize, 0.0, 0.0, 0.0, 0.5);
                  tessellator.addVertexWithUV(ringSize, 0.0, 0.0, 1.0, 0.5);
                  tessellator.addVertexWithUV(ringSize, 0.0, ringSize, 1.0, 1.0);
                  tessellator.addVertexWithUV(-ringSize, 0.0, ringSize, 0.0, 1.0);
                  tessellator.draw();
                  GL11.glEnable(2884);
               }
            }

            if (renderPoint) {
               float alpha = MathHelper.clamp_float((float)size * 100.0F, 0.0F, 1.0F);
               alpha *= 1.0F - SpaceMath.remap01_clamp((float)size, (float)transitionMinSize, (float)transitionMaxSize);
               GL11.glColor4f(metric.body.color[0], metric.body.color[1], metric.body.color[2], alpha * visibility);
               mc.renderEngine.bindTexture(planetTexture);
               tessellator.startDrawingQuads();
               tessellator.addVertexWithUV(-1.0, 100.0, -1.0, 0.0, 0.0);
               tessellator.addVertexWithUV(1.0, 100.0, -1.0, 1.0, 0.0);
               tessellator.addVertexWithUV(1.0, 100.0, 1.0, 1.0, 1.0);
               tessellator.addVertexWithUV(-1.0, 100.0, 1.0, 0.0, 1.0);
               tessellator.draw();
            }

            GL11.glPopMatrix();
         }
      }
   }

   protected void renderRings(float partialTicks, WorldClient world, Minecraft mc, float ringTilt, float[] ringColor, float ringSize, float visibility) {
      Tessellator tessellator = Tessellator.instance;
      GL11.glColor4f(ringColor[0], ringColor[1], ringColor[2], visibility);
      mc.renderEngine.bindTexture(ringTexture);
      double offset = -20.0;
      tessellator.startDrawingQuads();
      tessellator.addVertexWithUV(offset, -ringSize, -ringSize, 0.0, 0.0);
      tessellator.addVertexWithUV(offset, ringSize, -ringSize, 1.0, 0.0);
      tessellator.addVertexWithUV(offset, ringSize, ringSize, 1.0, 1.0);
      tessellator.addVertexWithUV(offset, -ringSize, ringSize, 0.0, 1.0);
      tessellator.draw();
   }

   protected void renderDigamma(float partialTicks, WorldClient world, Minecraft mc, float solarAngle) {
      Tessellator tessellator = Tessellator.instance;
      GL11.glPushMatrix();
      float var12 = 1.0F + world.rand.nextFloat() * 0.5F;
      double dist = 100.0;
      if (ModEventHandlerClient.renderLodeStar) {
         GL11.glPushMatrix();
         GL11.glRotatef(-75.0F, 1.0F, 0.0F, 0.0F);
         GL11.glRotatef(10.0F, 0.0F, 1.0F, 0.0F);
         FMLClientHandler.instance().getClient().renderEngine.bindTexture(lodeStar);
         tessellator.startDrawingQuads();
         tessellator.addVertexWithUV(-var12, dist, -var12, 0.0, 0.0);
         tessellator.addVertexWithUV(var12, dist, -var12, 0.0, 1.0);
         tessellator.addVertexWithUV(var12, dist, var12, 1.0, 1.0);
         tessellator.addVertexWithUV(-var12, dist, var12, 1.0, 0.0);
         tessellator.draw();
         GL11.glPopMatrix();
      }

      OpenGlHelper.glBlendFunc(770, 1, 1, 0);
      float brightness = (float)Math.sin(solarAngle * Math.PI);
      brightness *= brightness;
      GL11.glColor4f(brightness, brightness, brightness, brightness);
      GL11.glRotatef(-90.0F, 0.0F, 1.0F, 0.0F);
      GL11.glRotatef(solarAngle * 360.0F, 1.0F, 0.0F, 0.0F);
      GL11.glRotatef(140.0F, 1.0F, 0.0F, 0.0F);
      GL11.glRotatef(-40.0F, 0.0F, 0.0F, 1.0F);
      mc.renderEngine.bindTexture(digammaStar);
      float digamma = HbmLivingProps.getDigamma(Minecraft.getMinecraft().thePlayer);
      var12 = 1.0F * (1.0F + digamma * 0.25F);
      dist = 100.0 - digamma * 2.5;
      tessellator.startDrawingQuads();
      tessellator.addVertexWithUV(-var12, dist, -var12, 0.0, 0.0);
      tessellator.addVertexWithUV(var12, dist, -var12, 0.0, 1.0);
      tessellator.addVertexWithUV(var12, dist, var12, 1.0, 1.0);
      tessellator.addVertexWithUV(-var12, dist, var12, 1.0, 0.0);
      tessellator.draw();
      GL11.glPopMatrix();
   }

   protected float[] applyAnaglyph(float... colors) {
      float r = (colors[0] * 30.0F + colors[1] * 59.0F + colors[2] * 11.0F) / 100.0F;
      float g = (colors[0] * 30.0F + colors[1] * 70.0F) / 100.0F;
      float b = (colors[0] * 30.0F + colors[2] * 70.0F) / 100.0F;
      return new float[]{r, g, b};
   }

   private void renderSkyboxSide(Tessellator tessellator, int side) {
      double u = side % 3 / 3.0;
      double v = side / 3 / 2.0;
      tessellator.startDrawingQuads();
      tessellator.addVertexWithUV(-100.0, -100.0, -100.0, u, v);
      tessellator.addVertexWithUV(-100.0, -100.0, 100.0, u, v + 0.5);
      tessellator.addVertexWithUV(100.0, -100.0, 100.0, u + 0.3333333333333333, v + 0.5);
      tessellator.addVertexWithUV(100.0, -100.0, -100.0, u + 0.3333333333333333, v);
      tessellator.draw();
   }

   protected void renderSpecialEffects(float partialTicks, WorldClient world, Minecraft mc) {
   }

   protected void render3DModel(float partialTicks, WorldClient world, Minecraft mc) {
   }

   protected void renderStation(float partialTicks, WorldClient world, Minecraft mc, OrbitalStation station, float solarAngle) {
      Tessellator tessellator = Tessellator.instance;
      long seed = station.dX * 1024 + station.dZ;
      double ticks = System.currentTimeMillis() % 80000L / 50.0;
      GL11.glPushMatrix();
      GL11.glRotatef(solarAngle * -360.0F, 1.0F, 0.0F, 0.0F);
      GL11.glRotatef(-40.0F + (float)(seed % 800L) * 0.1F - 5.0F, 1.0F, 0.0F, 0.0F);
      GL11.glRotatef((float)(seed % 50L) * 0.1F - 20.0F, 0.0F, 1.0F, 0.0F);
      GL11.glRotatef((float)(seed % 80L) * 0.1F - 2.5F, 0.0F, 0.0F, 1.0F);
      GL11.glRotated(ticks / 1600.0 * -360.0, 1.0, 0.0, 0.0);
      GL11.glColor4f(0.8F, 1.0F, 1.0F, 1.0F);
      mc.renderEngine.bindTexture(stationTexture);
      float size = 0.8F;
      tessellator.startDrawingQuads();
      tessellator.addVertexWithUV(-size, 100.0, -size, 0.0, 0.0);
      tessellator.addVertexWithUV(size, 100.0, -size, 0.0, 1.0);
      tessellator.addVertexWithUV(size, 100.0, size, 1.0, 1.0);
      tessellator.addVertexWithUV(-size, 100.0, size, 1.0, 0.0);
      tessellator.draw();
      GL11.glPopMatrix();
   }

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
}

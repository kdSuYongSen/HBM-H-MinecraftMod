// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/dim/WorldProviderCelestial.java（1:1，仅重写包名）
package com.hbm.hashup.space.dim;

import com.hbm.config.GeneralConfig;
import com.hbm.hashup.space.dim.trait.CBT_Atmosphere;
import com.hbm.hashup.space.dim.trait.CBT_Destroyed;
import com.hbm.hashup.space.dim.trait.CBT_Invasion;
import com.hbm.hashup.space.dim.trait.CBT_War;
import com.hbm.handler.ImpactWorldHandler;
import com.hbm.hashup.space.handler.atmosphere.ChunkAtmosphereManager;
import com.hbm.inventory.FluidStack;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.main.MainRegistry;
import com.hbm.hashup.space.saveddata.SpaceSatelliteSavedData;
import com.hbm.hashup.space.saveddata.satellites.Satellite;
import com.hbm.hashup.space.saveddata.satellites.SatelliteWar;
import cpw.mods.fml.common.Loader;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Map.Entry;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.util.WeightedRandomFishable;
import net.minecraft.world.WorldProviderSurface;
import net.minecraft.world.chunk.Chunk;
import net.minecraftforge.client.IRenderHandler;
import net.minecraftforge.client.event.EntityViewRenderEvent.FogDensity;
import com.hbm.hashup.space.content.SpaceFluids;
import com.hbm.hashup.space.content.SpaceGeneralOptions;

public abstract class WorldProviderCelestial extends WorldProviderSurface {
   public List<SolarSystem.AstroMetric> metrics;
   private double eclipseAmount;
   private long localTime = -1L;
   public static ArrayList<WorldProviderCelestial.Meteor> meteors = new ArrayList<>();
   public static boolean attemptingSleep = false;
   private IRenderHandler skyProvider;
   private static ArrayList<WeightedRandomFishable> junk;

   public abstract void registerWorldChunkManager();

   public Block getStone() {
      return Blocks.stone;
   }

   public FluidStack getBedrockAcid() {
      return null;
   }

   public boolean hasIce() {
      return CelestialBody.getBody(this.worldObj).hasIce;
   }

   public boolean hasLife() {
      return false;
   }

   public int getWaterOpacity() {
      return 3;
   }

   public void updateWeather() {
      CBT_Atmosphere atmosphere = CelestialBody.getTrait(this.worldObj, CBT_Atmosphere.class);
      double pressure = atmosphere != null ? atmosphere.getPressure() : 0.0;
      this.isHellWorld = !this.worldObj.isRemote && pressure <= 0.2F && !Loader.isModLoaded("CoFHCore");
      Random rand = new Random();
      CBT_Invasion invasion = CelestialBody.getTrait(this.worldObj, CBT_Invasion.class);
      if (this.worldObj.isRemote) {
         EntityPlayer player = MainRegistry.proxy.me();
         if (invasion != null) {
            for (int i = 0; i < meteors.size(); i++) {
               meteors.get(i).update();
            }

            if (rand.nextInt(Math.max(1, 5 - invasion.wave)) == 0 && invasion.isInvading) {
               WorldProviderCelestial.Meteor meteor = new WorldProviderCelestial.Meteor(
                  player.posX + rand.nextInt(16000) - 8000.0, 2017.0, player.posZ + rand.nextInt(16000) - 8000.0
               );
               meteors.add(meteor);
            }

            meteors.removeIf(x -> x.isDead);
         } else {
            meteors.removeAll(meteors);
         }
      }

      if (pressure > 0.5) {
         super.updateWeather();
      } else {
         this.worldObj.prevRainingStrength = 0.0F;
         this.worldObj.rainingStrength = 0.0F;
         this.worldObj.prevThunderingStrength = 0.0F;
         this.worldObj.thunderingStrength = 0.0F;
      }
   }

   public float fogDensity(FogDensity event) {
      CBT_Atmosphere atmosphere = CelestialBody.getTrait(this.worldObj, CBT_Atmosphere.class);
      if (atmosphere == null) {
         return 0.0F;
      } else {
         float pressure = (float)atmosphere.getPressure();
         return pressure <= 2.0F ? 0.0F : pressure * pressure * 0.002F;
      }
   }

   public void writeToNBT(NBTTagCompound nbt) {
   }

   public void readFromNBT(NBTTagCompound nbt) {
   }

   public void serialize(ByteBuf buf) {
      buf.writeLong(this.getWorldTime());
   }

   public void deserialize(ByteBuf buf) {
      long time = buf.readLong();
      if (Math.abs(time - this.getWorldTime()) > 10L) {
         this.setWorldTime(time);
      }
   }

   public boolean updateLightmap(int[] lightmap) {
      return false;
   }

   protected final int packColor(int[] colors) {
      return this.packColor(colors[0], colors[1], colors[2]);
   }

   protected final int packColor(int r, int g, int b) {
      return 0xFF000000 | r << 16 | g << 8 | b;
   }

   protected final int[] unpackColor(int color) {
      return new int[]{color >> 16 & 0xFF, color >> 8 & 0xFF, color & 0xFF};
   }

   @SideOnly(Side.CLIENT)
   protected void updateSky(float partialTicks) {
      CelestialBody body = CelestialBody.getBody(this.worldObj);
      double sunSize = SolarSystem.calculateSunSize(body);
      float solarAngle = this.worldObj.getCelestialAngle(partialTicks);
      this.metrics = SolarSystem.calculateMetricsFromBody(this.worldObj, partialTicks, body, solarAngle);
      this.eclipseAmount = getEclipseFactor(this.metrics, sunSize, 24.0);
   }

   public static double getEclipseFactor(List<SolarSystem.AstroMetric> metrics, double sunSize, double maxSize) {
      double factor = 0.0;
      double sunArc = getArc(sunSize);

      for (SolarSystem.AstroMetric metric : metrics) {
         if (!(metric.apparentSize < 1.0)) {
            double planetArc = getArc(MathHelper.clamp_double(metric.apparentSize, 0.0, maxSize));
            double minPhase = 1.0 - (planetArc + sunArc);
            double maxPhase = 1.0 - (planetArc - sunArc);
            if (!(metric.phaseObscure < minPhase)) {
               double thisFactor = 1.0 - (metric.phaseObscure - maxPhase) / (minPhase - maxPhase);
               factor = Math.min(Math.max(factor, thisFactor), 1.0);
            }
         }
      }

      return factor;
   }

   private static double getArc(double apparentSize) {
      return apparentSize * 0.0017 + Math.sqrt(apparentSize * 3.0E-5);
   }

   @SideOnly(Side.CLIENT)
   public Vec3 getFogColor(float solarAngle, float y) {
      CBT_Atmosphere atmosphere = CelestialBody.getTrait(this.worldObj, CBT_Atmosphere.class);
      if (atmosphere == null) {
         return Vec3.createVectorHelper(0.0, 0.0, 0.0);
      } else {
         float sun = MathHelper.clamp_float(MathHelper.cos(solarAngle * (float) Math.PI * 2.0F) * 2.0F + 0.5F, 0.0F, 1.0F);
         float sunR = sun;
         float sunG = sun;
         float sunB = sun;
         if (!SpaceGeneralOptions.enableHardcoreDarkness) {
            sunR = sun * 0.94F;
            sunG = sun * 0.94F;
            sunB = sun * 0.91F;
         }

         float totalPressure = (float)atmosphere.getPressure();
         Vec3 color = Vec3.createVectorHelper(0.0, 0.0, 0.0);

         for (int i = 0; i < atmosphere.fluids.size(); i++) {
            CBT_Atmosphere.FluidEntry entry = atmosphere.fluids.get(i);
            Vec3 fluidColor;
            if (entry.fluid == SpaceFluids.EVEAIR) {
               fluidColor = Vec3.createVectorHelper(0.20784314F * sunR, 0.1254902F * sunG, 0.2901961F * sunB);
            } else if (entry.fluid == SpaceFluids.DUNAAIR || entry.fluid == Fluids.CARBONDIOXIDE) {
               fluidColor = Vec3.createVectorHelper(0.83137256F * sunR, 0.4392157F * sunG, 0.30588236F * sunB);
            } else if (entry.fluid != SpaceFluids.EARTHAIR && entry.fluid != Fluids.OXYGEN && entry.fluid != SpaceFluids.NITROGEN) {
               fluidColor = this.getColorFromHex(entry.fluid.getColor());
               fluidColor.xCoord *= sunR * 1.4F;
               fluidColor.yCoord *= sunG * 1.4F;
               fluidColor.zCoord *= sunB * 1.4F;
            } else {
               fluidColor = Vec3.createVectorHelper(0.7529412F * sunR, 0.84705883F * sunG, 1.0F * sunB);
            }

            float percentage = (float)entry.pressure / totalPressure;
            color = Vec3.createVectorHelper(
               color.xCoord + fluidColor.xCoord * percentage, color.yCoord + fluidColor.yCoord * percentage, color.zCoord + fluidColor.zCoord * percentage
            );
         }

         if (!SpaceGeneralOptions.enableHardcoreDarkness) {
            float nightDensity = MathHelper.clamp_float(totalPressure, 0.0F, 1.0F);
            color.xCoord += 0.06F * nightDensity;
            color.yCoord += 0.06F * nightDensity;
            color.zCoord += 0.09F * nightDensity;
         }

         float pressureFactor = MathHelper.clamp_float(totalPressure * 10.0F, 0.0F, 1.0F);
         color.xCoord *= pressureFactor;
         color.yCoord *= pressureFactor;
         color.zCoord *= pressureFactor;
         if (Minecraft.getMinecraft().renderViewEntity.posY > 600.0) {
            double curvature = MathHelper.clamp_float((1000.0F - (float)Minecraft.getMinecraft().renderViewEntity.posY) / 400.0F, 0.0F, 1.0F);
            color.xCoord *= curvature;
            color.yCoord *= curvature;
            color.zCoord *= curvature;
         }

         if (this.eclipseAmount > 0.0) {
            color.xCoord = color.xCoord * (1.0 - this.eclipseAmount * 0.3);
            color.yCoord = color.yCoord * (1.0 - this.eclipseAmount * 0.3);
            color.zCoord = color.zCoord * (1.0 - this.eclipseAmount * 0.3);
            float[] sunsetFog = this.calcSunriseSunsetColors(0.25F, 0.0F);
            if (sunsetFog != null) {
               double sunsetAmount = MathHelper.clamp_double(this.eclipseAmount * 0.5 - (1.0F - sun), 0.0, 1.0);
               color.xCoord = color.xCoord * (1.0 - sunsetAmount) + sunsetFog[0] * sunsetAmount;
               color.yCoord = color.yCoord * (1.0 - sunsetAmount) + sunsetFog[1] * sunsetAmount;
               color.zCoord = color.zCoord * (1.0 - sunsetAmount) + sunsetFog[2] * sunsetAmount;
            }
         }

         float dust = ImpactWorldHandler.getDustForClient(this.worldObj);
         float fire = ImpactWorldHandler.getFireForClient(this.worldObj);
         color.yCoord *= 1.0F - dust * 0.5F;
         color.zCoord *= 1.0F - dust;
         if (fire > 0.0F) {
            color.xCoord = color.xCoord * Math.max(1.0F - dust * 2.0F, 0.0F);
            color.yCoord = color.yCoord * Math.max(1.0F - dust * 2.0F, 0.0F);
            color.zCoord = color.zCoord * Math.max(1.0F - dust * 2.0F, 0.0F);
         } else {
            color.xCoord *= 1.0F - dust;
            color.yCoord *= 1.0F - dust;
            color.zCoord *= 1.0F - dust;
         }

         return color;
      }
   }

   @SideOnly(Side.CLIENT)
   public Vec3 getSkyColor(Entity camera, float partialTicks) {
      this.updateSky(partialTicks);
      CBT_Atmosphere atmosphere = CelestialBody.getTrait(this.worldObj, CBT_Atmosphere.class);
      Vec3 color = Vec3.createVectorHelper(0.0, 0.0, 0.0);

      for (Entry<Integer, Satellite> entry : SpaceSatelliteSavedData.getClientSats().entrySet()) {
         if (entry instanceof SatelliteWar) {
            SatelliteWar war = (SatelliteWar)entry.getValue();
            float flame = war.getInterp();
            float alpd = 1.0F - Math.min(1.0F, flame / 100.0F);
            color.xCoord += alpd * 1.5;
            color.yCoord += alpd * 1.5;
            color.zCoord += alpd * 1.5;
         }
      }

      if (atmosphere == null) {
         return color;
      } else {
         float sun = this.getSunBrightnessFactor(1.0F);
         float totalPressure = (float)atmosphere.getPressure();

         for (int i = 0; i < atmosphere.fluids.size(); i++) {
            CBT_Atmosphere.FluidEntry entryx = atmosphere.fluids.get(i);
            Vec3 fluidColor;
            if (entryx.fluid == SpaceFluids.EVEAIR) {
               fluidColor = Vec3.createVectorHelper(0.20784314F * sun, 0.1254902F * sun, 0.2901961F * sun);
            } else if (entryx.fluid == SpaceFluids.DUNAAIR || entryx.fluid == Fluids.CARBONDIOXIDE) {
               fluidColor = Vec3.createVectorHelper(0.83137256F * sun, 0.4392157F * sun, 0.30588236F * sun);
            } else if (entryx.fluid != SpaceFluids.EARTHAIR && entryx.fluid != Fluids.OXYGEN && entryx.fluid != SpaceFluids.NITROGEN) {
               fluidColor = this.getColorFromHex(entryx.fluid.getColor());
               fluidColor.xCoord *= sun;
               fluidColor.yCoord *= sun;
               fluidColor.zCoord *= sun;
            } else {
               fluidColor = super.getSkyColor(camera, partialTicks);
            }

            float percentage = (float)entryx.pressure / totalPressure;
            color = Vec3.createVectorHelper(
               color.xCoord + fluidColor.xCoord * percentage, color.yCoord + fluidColor.yCoord * percentage, color.zCoord + fluidColor.zCoord * percentage
            );
         }

         if (CelestialBody.getBody(this.worldObj).hasTrait(CBT_War.class)) {
            CBT_War wardat = CelestialBody.getTrait(this.worldObj, CBT_War.class);

            for (int i = 0; i < wardat.getProjectiles().size(); i++) {
               CBT_War.Projectile projectile = wardat.getProjectiles().get(i);
               float flash = projectile.getFlashtime();
               if (projectile.getAnimtime() > 0) {
                  float invertedFlash = 100.0F - flash;
                  color.xCoord += invertedFlash * 0.5;
                  color.yCoord += invertedFlash * 0.5;
                  color.zCoord += invertedFlash * 0.5;
               }
            }
         }

         for (Entry<Integer, Satellite> entryx : SpaceSatelliteSavedData.getClientSats().entrySet()) {
            if (entryx instanceof SatelliteWar) {
               SatelliteWar war = (SatelliteWar)entryx.getValue();
               float flame = war.getInterp();
               float alpd = 1.0F - Math.min(1.0F, flame / 100.0F);
               color.xCoord += alpd * 1.5;
               color.yCoord += alpd * 1.5;
               color.zCoord += alpd * 1.5;
            }
         }

         float pressureFactor = MathHelper.clamp_float(totalPressure, 0.0F, 1.0F);
         color.xCoord *= pressureFactor;
         color.yCoord *= pressureFactor;
         color.zCoord *= pressureFactor;
         if (this.eclipseAmount > 0.0) {
            color.xCoord = color.xCoord * (1.0 - this.eclipseAmount * 0.6);
            color.yCoord = color.yCoord * (1.0 - this.eclipseAmount * 0.6);
            color.zCoord = color.zCoord * (1.0 - this.eclipseAmount * 0.5);
         }

         float dust = ImpactWorldHandler.getDustForClient(this.worldObj);
         float fire = ImpactWorldHandler.getFireForClient(this.worldObj);
         if (dust > 0.0F) {
            if (fire > 0.0F) {
               color.xCoord *= 1.3;
               color.yCoord = color.yCoord * Math.max(1.0F - dust * 1.4F, 0.0F);
               color.zCoord = color.zCoord * Math.max(1.0F - dust * 4.0F, 0.0F);
            } else {
               color.yCoord *= 1.0F - dust * 0.5F;
               color.zCoord = color.zCoord * Math.max(1.0F - dust * 4.0F, 0.0F);
            }

            color.xCoord *= fire + (1.0F - dust);
            color.yCoord *= fire + (1.0F - dust);
            color.zCoord *= fire + (1.0F - dust);
         }

         return color;
      }
   }

   private Vec3 getColorFromHex(int hexColor) {
      float red = (hexColor >> 16 & 0xFF) / 255.0F;
      float green = (hexColor >> 8 & 0xFF) / 255.0F;
      float blue = (hexColor & 0xFF) / 255.0F;
      return Vec3.createVectorHelper(red, green, blue);
   }

   @SideOnly(Side.CLIENT)
   public float[] calcSunriseSunsetColors(float solarAngle, float partialTicks) {
      CBT_Atmosphere atmosphere = CelestialBody.getTrait(this.worldObj, CBT_Atmosphere.class);
      if (atmosphere != null && !(atmosphere.getPressure() < 0.05F)) {
         float[] colors = super.calcSunriseSunsetColors(solarAngle, partialTicks);
         if (colors == null) {
            return null;
         } else {
            if (atmosphere.hasFluid(SpaceFluids.DUNAAIR) || atmosphere.hasFluid(Fluids.CARBONDIOXIDE)) {
               float tmp = colors[0];
               colors[0] = colors[2];
               colors[2] = tmp;
            } else if (atmosphere.hasFluid(SpaceFluids.EVEAIR)) {
               float f2 = 0.4F;
               float f3 = MathHelper.cos(solarAngle * (float) Math.PI * 2.0F) - 0.0F;
               float f4 = -0.0F;
               if (f3 >= f4 - f2 && f3 <= f4 + f2) {
                  float f5 = (f3 - f4) / f2 * 0.5F + 0.5F;
                  float f6 = 1.0F - (1.0F - MathHelper.sin(f5 * (float) Math.PI)) * 0.99F;
                  f6 *= f6;
                  colors[0] = f5 * 0.01F;
                  colors[1] = f5 * f5 * 0.9F + 0.3F;
                  colors[2] = f5 * f5;
                  colors[3] = f6;
               }
            } else if (atmosphere.hasFluid(SpaceFluids.TEKTOAIR) || atmosphere.hasFluid(SpaceFluids.JOOLGAS) || atmosphere.hasFluid(Fluids.CHLORINE)) {
               float tmp = colors[1];
               colors[1] = colors[2];
               colors[2] = tmp;
            }

            float dustFactor = 1.0F - ImpactWorldHandler.getDustForClient(this.worldObj);
            colors[0] *= dustFactor;
            colors[1] *= dustFactor;
            colors[2] *= dustFactor;
            colors[3] *= dustFactor;
            return colors;
         }
      } else {
         return null;
      }
   }

   @SideOnly(Side.CLIENT)
   public Vec3 drawClouds(float partialTicks) {
      return super.drawClouds(partialTicks);
   }

   public boolean canDoLightning(Chunk chunk) {
      CBT_Atmosphere atmosphere = CelestialBody.getTrait(this.worldObj, CBT_Atmosphere.class);
      return atmosphere != null && atmosphere.getPressure() > 0.5;
   }

   public boolean canDoRainSnowIce(Chunk chunk) {
      CBT_Atmosphere atmosphere = CelestialBody.getTrait(this.worldObj, CBT_Atmosphere.class);
      return atmosphere != null && atmosphere.getPressure() > 0.5;
   }

   @SideOnly(Side.CLIENT)
   public float getStarBrightness(float par1) {
      float distanceStart = 2.0E7F;
      float distanceEnd = 8.0E7F;
      float semiMajorAxisKm = CelestialBody.getPlanet(this.worldObj).semiMajorAxisKm;
      float distanceFactor = MathHelper.clamp_float((semiMajorAxisKm - distanceStart) / (distanceEnd - distanceStart), 0.0F, 1.0F);
      float starBrightness = super.getStarBrightness(par1);
      float dust = ImpactWorldHandler.getDustForClient(this.worldObj);
      return MathHelper.clamp_float(starBrightness, distanceFactor, 1.0F) * (1.0F - dust);
   }

   @SideOnly(Side.CLIENT)
   public float getSunBrightness(float par1) {
      if (CelestialBody.getStar(this.worldObj).hasTrait(CBT_Destroyed.class)) {
         return 0.0F;
      } else {
         CBT_Atmosphere atmosphere = CelestialBody.getTrait(this.worldObj, CBT_Atmosphere.class);
         float sunBrightness = super.getSunBrightness(par1);
         sunBrightness = (float)(sunBrightness * (1.0 - this.eclipseAmount * 0.6));
         float dust = ImpactWorldHandler.getDustForClient(this.worldObj);
         sunBrightness *= 1.0F - dust;
         float insideBrightness = 0.0F;

         for (Entry<Integer, Satellite> entry : SpaceSatelliteSavedData.getClientSats().entrySet()) {
            if (entry instanceof SatelliteWar) {
               SatelliteWar war = (SatelliteWar)entry.getValue();
               float flame = war.getInterp();
               float alpd = 1.0F - Math.min(1.0F, flame / 100.0F);
               insideBrightness += alpd;
            }
         }

         if (CelestialBody.getBody(this.worldObj).hasTrait(CBT_War.class)) {
            CBT_War wardat = CelestialBody.getTrait(this.worldObj, CBT_War.class);

            for (int i = 0; i < wardat.getProjectiles().size(); i++) {
               CBT_War.Projectile projectile = wardat.getProjectiles().get(i);
               float flash = projectile.getFlashtime();
               if (projectile.getAnimtime() > 0) {
                  insideBrightness += 100.0F - flash;
               }
            }
         }

         return atmosphere == null
            ? sunBrightness + insideBrightness
            : sunBrightness * MathHelper.clamp_float(1.0F - ((float)atmosphere.getPressure() - 1.5F) * 0.2F, 0.25F, 1.0F) + insideBrightness;
      }
   }

   public float[] getSunColor() {
      CBT_Atmosphere atmosphere = CelestialBody.getTrait(this.worldObj, CBT_Atmosphere.class);
      if (atmosphere == null) {
         return new float[]{1.0F, 1.0F, 1.0F};
      } else {
         float[] sunColor = new float[]{1.0F, 1.0F, 1.0F};

         for (CBT_Atmosphere.FluidEntry entry : atmosphere.fluids) {
            if (entry.fluid == SpaceFluids.TEKTOAIR
               || entry.fluid == Fluids.CHLORINE
               || entry.fluid == SpaceFluids.CHLOROMETHANE
               || entry.fluid == Fluids.RADIOSOLVENT
               || entry.fluid == SpaceFluids.CCL) {
               float absorption = MathHelper.clamp_float(1.0F - (float)entry.pressure * 0.5F, 0.0F, 1.0F);
               sunColor[1] *= absorption;
               sunColor[2] *= absorption;
            }
         }

         return sunColor;
      }
   }

   public int getRespawnDimension(EntityPlayerMP player) {
      ChunkCoordinates coords = player.getBedLocation(this.dimensionId);
      if (coords == null) {
         return 0;
      } else {
         CBT_Atmosphere atmosphere = ChunkAtmosphereManager.proxy.getAtmosphere(this.worldObj, coords.posX, coords.posY, coords.posZ);
         return !ChunkAtmosphereManager.proxy.canBreathe(atmosphere) ? 0 : this.dimensionId;
      }
   }

   public boolean canRespawnHere() {
      if (attemptingSleep) {
         attemptingSleep = false;
         return true;
      } else {
         return false;
      }
   }

   public void resetRainAndThunder() {
      super.resetRainAndThunder();
      if (this.dimensionId != 0) {
         if (this.worldObj.getGameRules().getGameRuleBooleanValue("doDaylightCycle")) {
            long dayLength = (long)this.getDayLength();
            long i = this.getWorldTime() % dayLength;
            this.setWorldTime(i - i % dayLength);
         }
      }
   }

   public long getWorldTime() {
      if (this.dimensionId == 0) {
         return super.getWorldTime();
      } else {
         if (!this.worldObj.isRemote) {
            this.localTime = CelestialBodyWorldSavedData.get(this).getLocalTime();
         }

         return this.localTime;
      }
   }

   public void setWorldTime(long time) {
      if (this.dimensionId == 0) {
         super.setWorldTime(time);
      } else {
         if (!this.worldObj.isRemote) {
            CelestialBodyWorldSavedData.get(this).setLocalTime(time);
         }

         this.localTime = time;
      }
   }

   @SideOnly(Side.CLIENT)
   public float getCloudHeight() {
      CBT_Atmosphere atmosphere = CelestialBody.getTrait(this.worldObj, CBT_Atmosphere.class);
      return atmosphere != null && !(atmosphere.getPressure() < 0.5) ? super.getCloudHeight() : -99999.0F;
   }

   @SideOnly(Side.CLIENT)
   public IRenderHandler getSkyRenderer() {
      if (this.skyProvider == null) {
         this.skyProvider = new SkyProviderCelestial();
      }

      return this.skyProvider;
   }

   protected double getDayLength() {
      CelestialBody body = CelestialBody.getBody(this.worldObj);
      return body.getRotationalPeriod() / (1.0 - 1.0 / body.getPlanet().getOrbitalPeriod());
   }

   public float calculateCelestialAngle(long worldTime, float partialTicks) {
      worldTime = this.getWorldTime();
      double dayLength = this.getDayLength();
      double j = worldTime % dayLength;
      double f1 = (j + partialTicks) / dayLength - 0.25;
      if (f1 < 0.0) {
         f1++;
      }

      if (f1 > 1.0) {
         f1--;
      }

      double var13 = 0.5 - Math.cos(f1 * Math.PI) / 2.0;
      return (float)(f1 + (var13 - f1) / 3.0);
   }

   public int getMoonPhase(long worldTime) {
      CelestialBody body = CelestialBody.getBody(this.worldObj);
      if (body.satellites.size() == 0) {
         return 2;
      } else {
         int phase = Math.round(8.0F - ((float)SolarSystem.calculateSingleAngle(this.worldObj, body, body.satellites.get(0)) / 45.0F + 4.0F));
         return phase >= 8 ? 0 : phase;
      }
   }

   public boolean isEclipse() {
      CelestialBody body = CelestialBody.getBody(this.worldObj);
      double sunSize = SolarSystem.calculateSunSize(body);
      float solarAngle = this.worldObj.getCelestialAngle(0.0F);
      this.metrics = SolarSystem.calculateMetricsFromBody(this.worldObj, 0.0F, body, solarAngle);
      return getEclipseFactor(this.metrics, sunSize, 24.0) > 0.0;
   }

   public double getHorizon() {
      return this.dimensionId == 0 ? super.getHorizon() : 63.0;
   }

   public ArrayList<WeightedRandomFishable> getFish() {
      if (junk == null) {
         junk = new ArrayList<>();
         junk.add(new WeightedRandomFishable(new ItemStack(Items.potionitem), 10));
         junk.add(new WeightedRandomFishable(new ItemStack(Items.string), 5));
         junk.add(new WeightedRandomFishable(new ItemStack(Items.fishing_rod), 2).func_150709_a(0.9F));
         junk.add(new WeightedRandomFishable(new ItemStack(Items.bowl), 10));
         junk.add(new WeightedRandomFishable(new ItemStack(Items.stick), 5));
         junk.add(new WeightedRandomFishable(new ItemStack(Items.dye, 10, 0), 1));
         junk.add(new WeightedRandomFishable(new ItemStack(Blocks.tripwire_hook), 10));
      }

      return junk;
   }

   public ArrayList<WeightedRandomFishable> getJunk() {
      return null;
   }

   public ArrayList<WeightedRandomFishable> getTreasure() {
      return null;
   }

   public class Meteor {
      public double posX;
      public double posY;
      public double posZ;
      public double prevPosX;
      public double prevPosY;
      public double prevPosZ;
      public double motionX;
      public double motionY;
      public double motionZ;
      public boolean isDead = false;
      public long age;
      public WorldProviderCelestial.MeteorType type;

      public Meteor(double posX, double posY, double posZ) {
         this(posX, posY, posZ, WorldProviderCelestial.MeteorType.STANDARD, -31.2, -20.8, 20.0);
      }

      public Meteor(double posX, double posY, double posZ, WorldProviderCelestial.MeteorType type, double motionX, double motionY, double motionZ) {
         this.posX = posX;
         this.posY = posY;
         this.posZ = posZ;
         this.type = type;
         this.motionX = motionX;
         this.motionY = motionY;
         this.motionZ = motionZ;
      }

      private void update() {
         Random rand = new Random();
         if (this.type != WorldProviderCelestial.MeteorType.SMOKE && this.type != WorldProviderCelestial.MeteorType.FRAGMENT) {
            WorldProviderCelestial.Meteor meteor = WorldProviderCelestial.this.new Meteor(
               this.posX + rand.nextInt(16) - 8.0,
               this.posY + rand.nextInt(16),
               this.posZ + rand.nextInt(16) - 8.0,
               WorldProviderCelestial.MeteorType.SMOKE,
               0.0,
               0.0,
               0.0
            );
            WorldProviderCelestial.meteors.add(meteor);
         }

         if (this.posY <= 500.0 && this.type != WorldProviderCelestial.MeteorType.SMOKE) {
            this.isDead = true;
         }

         if (this.type == WorldProviderCelestial.MeteorType.SMOKE) {
            this.age++;
            if (this.age >= 60L) {
               this.isDead = true;
            }
         }

         this.prevPosX = this.posX;
         this.prevPosY = this.posY;
         this.prevPosZ = this.posZ;
         this.posX = this.posX + this.motionX;
         this.posY = this.posY + this.motionY;
         this.posZ = this.posZ + this.motionZ;
      }
   }

   public static enum MeteorType {
      STANDARD,
      FRAGMENT,
      SMOKE;
   }
}

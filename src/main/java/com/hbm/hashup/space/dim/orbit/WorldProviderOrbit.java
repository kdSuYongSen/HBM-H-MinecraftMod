// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/dim/orbit/WorldProviderOrbit.java（1:1，仅重写包名）
package com.hbm.hashup.space.dim.orbit;

import com.hbm.hashup.space.dim.CelestialBody;
import com.hbm.hashup.space.dim.SolarSystem;
import com.hbm.hashup.space.dim.WorldProviderCelestial;
import com.hbm.hashup.space.dim.trait.CBT_Atmosphere;
import com.hbm.hashup.space.dim.trait.CBT_Destroyed;
import com.hbm.hashup.space.handler.atmosphere.ChunkAtmosphereManager;
import com.hbm.hashup.space.util.SpaceMath;
import cpw.mods.fml.common.Loader;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.WorldProvider;
import net.minecraft.world.biome.WorldChunkManagerHell;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraftforge.client.IRenderHandler;

public class WorldProviderOrbit extends WorldProvider {
   private static final float ORBITAL_PERIOD = 7200.0F;
   public List<SolarSystem.AstroMetric> metrics;
   private double eclipseAmount;
   private float celestialAngle;

   protected float getOrbitalAltitude(CelestialBody body) {
      return this.getAltitudeForPeriod(body.massKg, 7200.0F);
   }

   private float getAltitudeForPeriod(float massKg, float period) {
      return (float)Math.cbrt(6.6743014E-11F * massKg * (period * period) / 39.47841760435743);
   }

   public float getSunPower() {
      double progress = OrbitalStation.clientStation.getTransferProgress(0.0F);
      float sunPower = OrbitalStation.clientStation.orbiting.getSunPower();
      return progress > 0.0 ? (float)SpaceMath.lerp(progress, sunPower, OrbitalStation.clientStation.target.getSunPower()) : sunPower;
   }

   public void registerWorldChunkManager() {
      this.worldChunkMgr = new WorldChunkManagerHell(BiomeGenOrbit.biome, 0.0F);
   }

   public String getDimensionName() {
      return "Orbit";
   }

   public IChunkProvider createChunkGenerator() {
      return new ChunkProviderOrbit(this.worldObj);
   }

   public void updateWeather() {
      this.isHellWorld = !this.worldObj.isRemote && !Loader.isModLoaded("CoFHCore");
      this.worldObj.prevRainingStrength = 0.0F;
      this.worldObj.rainingStrength = 0.0F;
      this.worldObj.prevThunderingStrength = 0.0F;
      this.worldObj.thunderingStrength = 0.0F;
   }

   @SideOnly(Side.CLIENT)
   protected void updateSky(float partialTicks) {
      CelestialBody body = CelestialBody.getBody(this.worldObj);
      OrbitalStation station = OrbitalStation.clientStation;
      double sunSize = SolarSystem.calculateSunSize(body);
      double progress = station.getTransferProgress(partialTicks);
      if (station.state == OrbitalStation.StationState.ORBIT) {
         double altitude = this.getOrbitalAltitude(station.orbiting);
         this.metrics = SolarSystem.calculateMetricsFromSatellite(this.worldObj, partialTicks, station.orbiting, altitude);
      } else {
         double fromAlt = this.getOrbitalAltitude(station.orbiting);
         double toAlt = this.getOrbitalAltitude(station.target);
         this.metrics = SolarSystem.calculateMetricsBetweenSatelliteOrbits(
            this.worldObj, partialTicks, station.orbiting, station.target, fromAlt, toAlt, progress
         );
      }

      float angle = (float)SolarSystem.calculateSingleAngle(
         this.worldObj, partialTicks, this.metrics, station.orbiting, this.getOrbitalAltitude(station.orbiting)
      );
      if (progress > 0.0) {
         angle = (float)SpaceMath.clerp(
            progress,
            angle,
            (float)SolarSystem.calculateSingleAngle(this.worldObj, partialTicks, this.metrics, station.target, this.getOrbitalAltitude(station.target))
         );
      }

      this.celestialAngle = 0.5F - angle / 360.0F;
      this.eclipseAmount = WorldProviderCelestial.getEclipseFactor(this.metrics, sunSize, 160.0);
   }

   @SideOnly(Side.CLIENT)
   public Vec3 getFogColor(float x, float y) {
      return Vec3.createVectorHelper(0.0, 0.0, 0.0);
   }

   @SideOnly(Side.CLIENT)
   public Vec3 getSkyColor(Entity camera, float partialTicks) {
      this.updateSky(partialTicks);
      return Vec3.createVectorHelper(0.0, 0.0, 0.0);
   }

   @SideOnly(Side.CLIENT)
   public float[] calcSunriseSunsetColors(float solarAngle, float partialTicks) {
      return null;
   }

   @SideOnly(Side.CLIENT)
   public float getStarBrightness(float par1) {
      float distanceStart = 9000000.0F;
      float distanceEnd = 3.0E7F;
      double progress = OrbitalStation.clientStation.getTransferProgress(par1);
      float semiMajorAxisKm = OrbitalStation.clientStation.orbiting.getPlanet().semiMajorAxisKm;
      if (progress > 0.0) {
         semiMajorAxisKm = (float)SpaceMath.lerp(progress, semiMajorAxisKm, OrbitalStation.clientStation.target.getPlanet().semiMajorAxisKm);
      }

      float distanceFactor = MathHelper.clamp_float((semiMajorAxisKm - distanceStart) / (distanceEnd - distanceStart), 0.0F, 1.0F);
      float starBrightness = (float)this.eclipseAmount;
      return MathHelper.clamp_float(starBrightness, distanceFactor, 1.0F);
   }

   @SideOnly(Side.CLIENT)
   public float getSunBrightness(float par1) {
      return SolarSystem.kerbol.hasTrait(CBT_Destroyed.class) ? 0.0F : 1.0F - (float)this.eclipseAmount;
   }

   public boolean canDoLightning(Chunk chunk) {
      return false;
   }

   public boolean canDoRainSnowIce(Chunk chunk) {
      return false;
   }

   @SideOnly(Side.CLIENT)
   public float getCloudHeight() {
      return -99999.0F;
   }

   @SideOnly(Side.CLIENT)
   public IRenderHandler getSkyRenderer() {
      return new SkyProviderOrbit();
   }

   public float calculateCelestialAngle(long worldTime, float partialTicks) {
      return this.celestialAngle;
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
      if (WorldProviderCelestial.attemptingSleep) {
         WorldProviderCelestial.attemptingSleep = false;
         return true;
      } else {
         return false;
      }
   }
}

// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/dim/noise/NoiseCaveGenerator.java（1:1，仅重写包名）
package com.hbm.hashup.space.dim.noise;

import com.hbm.hashup.space.util.SpaceMath;
import java.util.Random;

public final class NoiseCaveGenerator {
   private final DoublePerlinNoiseSampler terrainAdditionNoise;
   private final DoublePerlinNoiseSampler pillarNoise;
   private final DoublePerlinNoiseSampler pillarFalloffNoise;
   private final DoublePerlinNoiseSampler pillarScaleNoise;
   private final DoublePerlinNoiseSampler caveNoise;
   private final DoublePerlinNoiseSampler horizontalCaveNoise;
   private final DoublePerlinNoiseSampler caveScaleNoise;
   private final DoublePerlinNoiseSampler caveFalloffNoise;
   private final DoublePerlinNoiseSampler tunnelNoise1;
   private final DoublePerlinNoiseSampler tunnelNoise2;
   private final DoublePerlinNoiseSampler tunnelScaleNoise;
   private final DoublePerlinNoiseSampler tunnelFalloffNoise;
   private final DoublePerlinNoiseSampler offsetNoise;
   private final DoublePerlinNoiseSampler offsetScaleNoise;
   private final DoublePerlinNoiseSampler caveDensityNoise;

   public NoiseCaveGenerator(Random random) {
      this.pillarNoise = DoublePerlinNoiseSampler.create(new Random(random.nextLong()), -7, 1.0, 1.0);
      this.pillarFalloffNoise = DoublePerlinNoiseSampler.create(new Random(random.nextLong()), -8, 1.0);
      this.pillarScaleNoise = DoublePerlinNoiseSampler.create(new Random(random.nextLong()), -8, 1.0);
      this.caveNoise = DoublePerlinNoiseSampler.create(new Random(random.nextLong()), -7, 1.0);
      this.horizontalCaveNoise = DoublePerlinNoiseSampler.create(new Random(random.nextLong()), -8, 1.0);
      this.caveScaleNoise = DoublePerlinNoiseSampler.create(new Random(random.nextLong()), -11, 1.0);
      this.caveFalloffNoise = DoublePerlinNoiseSampler.create(new Random(random.nextLong()), -11, 1.0);
      this.tunnelNoise1 = DoublePerlinNoiseSampler.create(new Random(random.nextLong()), -7, 1.0);
      this.tunnelNoise2 = DoublePerlinNoiseSampler.create(new Random(random.nextLong()), -7, 1.0);
      this.tunnelScaleNoise = DoublePerlinNoiseSampler.create(new Random(random.nextLong()), -11, 1.0);
      this.tunnelFalloffNoise = DoublePerlinNoiseSampler.create(new Random(random.nextLong()), -8, 1.0);
      this.offsetNoise = DoublePerlinNoiseSampler.create(new Random(random.nextLong()), -5, 1.0);
      this.offsetScaleNoise = DoublePerlinNoiseSampler.create(new Random(random.nextLong()), -8, 1.0);
      this.terrainAdditionNoise = DoublePerlinNoiseSampler.create(new Random(random.nextLong()), -8, 1.0);
      this.caveDensityNoise = DoublePerlinNoiseSampler.create(new Random(random.nextLong()), -8, 0.5, 1.0, 2.0, 1.0, 2.0, 1.0, 0.0, 2.0, 0.0);
   }

   public double sample(double noise, int y, int z, int x) {
      boolean generateLimited = noise < 170.0;
      double tunnelOffset = this.getTunnelOffsetNoise(x, y, z);
      double tunnel = this.getTunnelNoise(x, y, z);
      if (generateLimited) {
         return Math.min(noise, (tunnel + tunnelOffset) * 128.0 * 5.0);
      } else {
         double caveDensity = this.caveDensityNoise.sample(x, y / 1.5, z);
         double scaledCaveDensity = SpaceMath.clamp(caveDensity + 0.25, -1.0, 1.0);
         double yScale = (30 - y) / 8.0F;
         double caveOffset = scaledCaveDensity + SpaceMath.clampedLerp(0.5, 0.0, yScale);
         double terrainAddition = this.getTerrainAdditionNoise(x, y, z);
         double caveNoise = this.getCaveNoise(x, y, z);
         double offset = caveOffset + terrainAddition;
         double smallerNoise = Math.min(offset, Math.min(tunnel, caveNoise) + tunnelOffset);
         double finalNoise = Math.max(smallerNoise, this.getPillarNoise(x, y, z));
         return 128.0 * SpaceMath.clamp(finalNoise, -1.0, 1.0);
      }
   }

   private double getPillarNoise(int x, int y, int z) {
      double pillarFalloff = lerpFromProgress(this.pillarFalloffNoise, x, y, z, 0.0, 2.0);
      double pillarScale = lerpFromProgress(this.pillarScaleNoise, x, y, z, 0.0, 1.1);
      pillarScale = Math.pow(pillarScale, 3.0);
      double pillarNoise = this.pillarNoise.sample(x * 25.0, y * 0.3, z * 25.0);
      pillarNoise = pillarScale * (pillarNoise * 2.0 - pillarFalloff);
      return pillarNoise > 0.03 ? pillarNoise : Double.NEGATIVE_INFINITY;
   }

   private double getTerrainAdditionNoise(int x, int y, int z) {
      double addition = this.terrainAdditionNoise.sample(x, y * 8, z);
      return addition * addition * 4.0;
   }

   private double getTunnelNoise(int x, int y, int z) {
      double tunnelScaleNoise = this.tunnelScaleNoise.sample(x * 2, y, z * 2);
      double tunnelScale = scaleTunnels(tunnelScaleNoise);
      double tunnelFalloff = lerpFromProgress(this.tunnelFalloffNoise, x, y, z, 0.065, 0.088);
      double tunnelNoise1 = sample(this.tunnelNoise1, x, y, z, tunnelScale);
      double scaledTunnelNoise1 = Math.abs(tunnelScale * tunnelNoise1) - tunnelFalloff;
      double tunnelNoise2 = sample(this.tunnelNoise2, x, y, z, tunnelScale);
      double scaledTunnelNoise2 = Math.abs(tunnelScale * tunnelNoise2) - tunnelFalloff;
      return clamp(Math.max(scaledTunnelNoise1, scaledTunnelNoise2));
   }

   private double getCaveNoise(int x, int y, int z) {
      double caveScaleNoise = this.caveScaleNoise.sample(x * 2, y, z * 2);
      double caveScale = scaleCaves(caveScaleNoise);
      double caveFalloff = lerpFromProgress(this.caveFalloffNoise, x * 2, y, z * 2, 0.6, 1.3);
      double caveNoise = sample(this.caveNoise, x, y, z, caveScale);
      double scaledCaveNoise = Math.abs(caveScale * caveNoise) - 0.083 * caveFalloff;
      int yStart = -4;
      double horizontalCaveNoise = lerpFromProgress(this.horizontalCaveNoise, x, 0.0, z, yStart, 4.0) + 4.0;
      double caveFalloffNoise = Math.abs(horizontalCaveNoise - y / 8.0) - 2.0 * caveFalloff;
      caveFalloffNoise = caveFalloffNoise * caveFalloffNoise * caveFalloffNoise;
      return clamp(Math.max(caveFalloffNoise, scaledCaveNoise));
   }

   private double getTunnelOffsetNoise(int x, int y, int z) {
      double scale = lerpFromProgress(this.offsetScaleNoise, x, y, z, 0.0, 0.1);
      return (0.4 - Math.abs(this.offsetNoise.sample(x, y, z))) * scale;
   }

   private static double clamp(double value) {
      return SpaceMath.clamp(value, -1.0, 1.0);
   }

   private static double sample(DoublePerlinNoiseSampler sampler, double x, double y, double z, double scale) {
      return sampler.sample(x / scale, y / scale, z / scale);
   }

   public static double lerpFromProgress(DoublePerlinNoiseSampler sampler, double x, double y, double z, double start, double end) {
      double value = sampler.sample(x, y, z);
      return SpaceMath.lerpFromProgress(value, -1.0, 1.0, start, end);
   }

   private static double scaleCaves(double value) {
      if (value < -0.75) {
         return 0.5;
      } else if (value < -0.5) {
         return 0.75;
      } else if (value < 0.5) {
         return 1.0;
      } else {
         return value < 0.75 ? 2.0 : 3.0;
      }
   }

   private static double scaleTunnels(double value) {
      if (value < -0.5) {
         return 0.75;
      } else if (value < 0.0) {
         return 1.0;
      } else {
         return value < 0.5 ? 1.5 : 2.0;
      }
   }
}

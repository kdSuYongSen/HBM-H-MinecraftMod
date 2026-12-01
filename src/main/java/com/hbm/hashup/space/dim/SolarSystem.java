// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/dim/SolarSystem.java（1:1，仅重写包名）
package com.hbm.hashup.space.dim;

import com.hbm.hashup.space.config.SpaceConfig;
import com.hbm.hashup.space.dim.trait.CBT_Atmosphere;
import com.hbm.hashup.space.dim.trait.CBT_Temperature;
import com.hbm.hashup.space.dim.trait.CBT_Water;
import com.hbm.hashup.space.dim.trait.CelestialBodyTrait;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.main.MainRegistry;
import com.hbm.hashup.space.tileentity.machine.TileEntityDysonReceiver;
import com.hbm.hashup.space.util.AstronomyUtil;
import com.hbm.hashup.space.util.SpaceMath;
import java.security.InvalidParameterException;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import org.apache.commons.lang3.NotImplementedException;
import com.hbm.hashup.space.content.SpaceFluids;

public class SolarSystem {
   public static CelestialBody kerbol;
   public static final double RENDER_SCALE = 180.0;
   public static final double SUN_RENDER_SCALE = 4.0;
   public static final float MAX_APPARENT_SIZE_SURFACE = 24.0F;
   public static final float MAX_APPARENT_SIZE_ORBIT = 160.0F;
   public static final double ORRERY_MAX_RADIUS = 20000.0;
   public static final double ORRERY_MIN_RADIUS = 2000.0;
   private static final int ECCENTRICITY_ITERATION_COUNT = 4;

   public static void init() {
      kerbol = new CelestialBody("kerbol")
         .withMassRadius(1.757E28F, 261600.0F)
         .withRotationalPeriod(432000)
         .withTexture(new ResourceLocation("textures/environment/sun.png"))
         .withShader(new ResourceLocation("hbmhashup", "shaders/blackhole.frag"), 3.0F)
         .withSatellites(
            new CelestialBody("moho", SpaceConfig.mohoDimension, SolarSystem.Body.MOHO)
               .withMassRadius(2.526E21F, 250.0F)
               .withOrbitalParameters(5263138.0F, 0.2F, 15.0F, 7.0F, 70.0F)
               .withRotationalPeriod(210000)
               .withColor(0.4863F, 0.4F, 0.3456F)
               .withBlockTextures("hbmhashup:textures/blocks/moho_stone.png", "hbmhashup:textures/blocks/moho_regolith.png")
               .withAxialTilt(30.0F)
               .withTraits(new CBT_Temperature(200.0F)),
            new CelestialBody("eve", SpaceConfig.eveDimension, SolarSystem.Body.EVE)
               .withMassRadius(1.224E23F, 700.0F)
               .withOrbitalParameters(9832684.0F, 0.01F, 0.0F, 2.1F, 15.0F)
               .withRotationalPeriod(80500)
               .withColor(0.408F, 0.298F, 0.553F)
               .withBlockTextures("hbmhashup:textures/blocks/eve_stone_2.png", "hbmhashup:textures/blocks/eve_silt.png")
               .withMinProcessingLevel(2)
               .withTraits(new CBT_Atmosphere(SpaceFluids.EVEAIR, 5.0), new CBT_Temperature(400.0F), new CBT_Water(Fluids.MERCURY))
               .withSatellites(
                  new CelestialBody("gilly")
                     .withMassRadius(1.242E17F, 13.0F)
                     .withOrbitalParameters(31500.0F, 0.55F, 10.0F, 12.0F, 80.0F)
                     .withRotationalPeriod(28255)
                     .withTexture(new ResourceLocation("hbmhashup", "textures/misc/space/planet.png"))
               ),
            new CelestialBody("kerbin", 0, SolarSystem.Body.KERBIN)
               .withMassRadius(5.292E22F, 600.0F)
               .withOrbitalParameters(1.359984E7F, 0.0F, 0.0F, 0.0F, 0.0F)
               .withRotationalPeriod(21549)
               .withColor(0.608F, 0.914F, 1.0F)
               .withTraits(new CBT_Atmosphere(SpaceFluids.EARTHAIR, 1.0), new CBT_Water())
               .withBlockTextures("textures/blocks/stone.png", "textures/blocks/dirt.png")
               .withCityMask(new ResourceLocation("hbmhashup", "textures/misc/space/kerbin_mask.png"))
               .withBiomeMask(new ResourceLocation("hbmhashup", "textures/misc/space/kerbin_biomes.png"))
               .withSatellites(
                  new CelestialBody("mun", SpaceConfig.moonDimension, SolarSystem.Body.MUN)
                     .withMassRadius(9.76E20F, 200.0F)
                     .withOrbitalParameters(12000.0F, 0.054F, 0.0F, 5.15F, 17.0F)
                     .withRotationalPeriod(138984)
                     .withTidalLockingTo("kerbin")
                     .withBlockTextures("hbmhashup:textures/blocks/moon_rock.png", "hbm:textures/blocks/moon_turf.png")
                     .withIce(true),
                  new CelestialBody("minmus", SpaceConfig.minmusDimension, SolarSystem.Body.MINMUS)
                     .withMassRadius(2.646E19F, 60.0F)
                     .withOrbitalParameters(47000.0F, 0.0F, 38.0F, 6.0F, 78.0F)
                     .withRotationalPeriod(40400)
                     .withBlockTextures("hbmhashup:textures/blocks/minmus_stone.png", "hbmhashup:textures/blocks/minmus_regolith.png")
                     .withTraits(new CBT_Water(SpaceFluids.MILK))
                     .withIce(true)
               ),
            new CelestialBody("duna", SpaceConfig.dunaDimension, SolarSystem.Body.DUNA)
               .withMassRadius(4.515E21F, 320.0F)
               .withOrbitalParameters(2.0726156E7F, 0.05F, 0.0F, 0.06F, 135.5F)
               .withRotationalPeriod(65518)
               .withTidalLockingTo("ike")
               .withColor(0.6471F, 0.2824F, 0.1608F)
               .withBlockTextures("hbmhashup:textures/blocks/duna_rock.png", "hbmhashup:textures/blocks/duna_sands.png")
               .withTraits(new CBT_Atmosphere(SpaceFluids.DUNAAIR, 0.1))
               .withCityMask(new ResourceLocation("hbmhashup", "textures/misc/space/duna_mask.png"))
               .withIce(true)
               .withSatellites(
                  new CelestialBody("ike", SpaceConfig.ikeDimension, SolarSystem.Body.IKE)
                     .withMassRadius(2.782E20F, 130.0F)
                     .withOrbitalParameters(3200.0F, 0.03F, 0.0F, 0.2F, 0.0F)
                     .withBlockTextures("hbmhashup:textures/blocks/ike_stone.png", "hbmhashup:textures/blocks/ike_regolith.png")
                     .withRotationalPeriod(65518)
                     .withTidalLockingTo("duna")
                     .withTraits(new CBT_Water(SpaceFluids.BROMINE))
                     .withIce(true)
               ),
            new CelestialBody("dres", SpaceConfig.dresDimension, SolarSystem.Body.DRES)
               .withMassRadius(3.219E20F, 138.0F)
               .withOrbitalParameters(4.0839348E7F, 0.145F, 90.0F, 5.0F, 280.0F)
               .withRotationalPeriod(34800)
               .withBlockTextures("hbmhashup:textures/blocks/dresbase.png", "hbm:textures/blocks/sellafield_slaked.png")
               .withRings(10.0F, 3.0F, 0.4F, 0.4F, 0.4F)
               .withMinProcessingLevel(2)
               .withIce(true),
            new CelestialBody("jool")
               .withMassRadius(4.233E24F, 6000.0F)
               .withOrbitalParameters(6.877356E7F, 0.05F, 0.0F, 1.304F, 52.0F)
               .withRotationalPeriod(36000)
               .withColor(0.4588F, 0.6784F, 0.3059F)
               .withGas(SpaceFluids.JOOLGAS)
               .withSatellites(
                  new CelestialBody("laythe", SpaceConfig.laytheDimension, SolarSystem.Body.LAYTHE)
                     .withMassRadius(2.94E22F, 500.0F)
                     .withOrbitalParameters(27184.0F, 0.0288F, 0.0F, 0.348F, 0.0F)
                     .withRotationalPeriod(52981)
                     .withTidalLockingTo("jool")
                     .withMinProcessingLevel(3)
                     .withTraits(new CBT_Atmosphere(SpaceFluids.EARTHAIR, 0.45).and(Fluids.XENON, 0.15), new CBT_Water())
                     .withBlockTextures("textures/blocks/stone.png", "hbmhashup:textures/blocks/laythe_silt.png")
                     .withCityMask(new ResourceLocation("hbmhashup", "textures/misc/space/laythe_mask.png")),
                  new CelestialBody("vall")
                     .withMassRadius(3.109E21F, 300.0F)
                     .withOrbitalParameters(43152.0F, 0.111F, 342.9F, 7.48F, 128.0F)
                     .withRotationalPeriod(105962),
                  new CelestialBody("tylo")
                     .withMassRadius(4.233E22F, 600.0F)
                     .withOrbitalParameters(68500.0F, 0.002F, 0.0F, 0.3F, 0.0F)
                     .withRotationalPeriod(211926),
                  new CelestialBody("bop")
                     .withMassRadius(3.726E19F, 65.0F)
                     .withOrbitalParameters(128500.0F, 0.235F, 25.0F, 15.0F, 10.0F)
                     .withRotationalPeriod(544507),
                  new CelestialBody("pol")
                     .withMassRadius(1.081E19F, 44.0F)
                     .withOrbitalParameters(179890.0F, 0.171F, 15.0F, 4.25F, 2.0F)
                     .withRotationalPeriod(901902)
               ),
            new CelestialBody("sarnus")
               .withMassRadius(1.223E24F, 5300.0F)
               .withOrbitalParameters(1.2579852E8F, 0.0534F, 0.0F, 2.02F, 184.0F)
               .withRotationalPeriod(28500)
               .withColor(1.0F, 0.6862F, 0.5882F)
               .withRings(10.0F, 3.0F, 0.6F, 0.4F, 0.3F)
               .withGas(SpaceFluids.SARNUSGAS)
               .withSatellites(
                  new CelestialBody("hale")
                     .withMassRadius(1.2166E16F, 6.0F)
                     .withOrbitalParameters(10488.0F, 0.0F, 0.0F, 1.0F, 55.0F)
                     .withRotationalPeriod(23555),
                  new CelestialBody("ovok")
                     .withMassRadius(4.233E17F, 26.0F)
                     .withOrbitalParameters(12169.0F, 0.01F, 0.0F, 1.5F, 55.0F)
                     .withRotationalPeriod(29440),
                  new CelestialBody("eeloo")
                     .withMassRadius(1.115E21F, 210.0F)
                     .withOrbitalParameters(19106.0F, 0.0034F, 0.0F, 2.3F, 55.0F)
                     .withRotationalPeriod(57915),
                  new CelestialBody("slate")
                     .withMassRadius(2.965E22F, 540.0F)
                     .withOrbitalParameters(42593.0F, 0.04F, 0.0F, 2.3F, 55.0F)
                     .withRotationalPeriod(192771),
                  new CelestialBody("tekto", SpaceConfig.tektoDimension, SolarSystem.Body.TEKTO)
                     .withMassRadius(2.883E21F, 480.0F)
                     .withOrbitalParameters(67355.0F, 0.028F, 0.0F, 9.4F, 55.0F)
                     .withRotationalPeriod(57915)
                     .withAxialTilt(25.0F)
                     .withMinProcessingLevel(3)
                     .withTraits(new CBT_Atmosphere(SpaceFluids.TEKTOAIR, 1.5), new CBT_Water(SpaceFluids.CCL))
                     .withBlockTextures("hbm:textures/blocks/basalt.png", "hbmhashup:textures/blocks/rubber_silt.png")
               ),
            new CelestialBody("neidon")
               .withMassRadius(2.1228E23F, 2145.0F)
               .withOrbitalParameters(4.093552E8F, 0.0534F, 0.0F, 2.02F, 184.0F)
               .withRotationalPeriod(40250)
               .withColor(1.0F, 0.6862F, 0.5882F)
               .withSatellites(
                  new CelestialBody("thatmo")
                     .withMassRadius(2.788E21F, 286.0F)
                     .withOrbitalParameters(32301.0F, 0.0534F, 0.0F, 4.02F, 284.0F)
                     .withRotationalPeriod(306443)
                     .withTraits(new CBT_Atmosphere(SpaceFluids.NITROGEN, 0.005F), new CelestialBodyTrait.CBT_BATTLEFIELD())
                     .withIce(true),
                  new CelestialBody("nissee")
                     .withMassRadius(5.951E18F, 30.0F)
                     .withOrbitalParameters(487744.0F, 0.0534F, 0.0F, 45.02F, 84.0F)
                     .withRotationalPeriod(27924)
                     .withMinProcessingLevel(3)
               )
         );
      runTests();
   }

   public static List<SolarSystem.OrreryMetric> calculatePositionsOrrery(World world, float partialTicks) {
      List<SolarSystem.OrreryMetric> metrics = new ArrayList<>();
      double ticks = ((double)world.getTotalWorldTime() + partialTicks) * AstronomyUtil.TIME_MULTIPLIER;
      calculatePositionsRecursiveOrrery(metrics, null, CelestialBody.getBody(world).getStar(), ticks, 0);
      return metrics;
   }

   public static List<SolarSystem.AstroMetric> calculateMetricsFromBody(World world, float partialTicks, CelestialBody body, float solarAngle) {
      List<SolarSystem.AstroMetric> metrics = new ArrayList<>();
      double rotOffset = -120.0;
      CelestialBody tidalLockedBody = body.tidallyLockedTo != null ? CelestialBody.getBody(body.tidallyLockedTo) : null;
      if (tidalLockedBody != null && tidalLockedBody.getPlanet() != body) {
         tidalLockedBody = body;
         rotOffset += 180.0;
      }

      double ticks = ((double)world.getTotalWorldTime() + partialTicks) * AstronomyUtil.TIME_MULTIPLIER;
      calculatePositionsRecursive(metrics, null, body.getStar(), ticks, tidalLockedBody, solarAngle * 360.0, rotOffset);
      calculateMetricsFromBody(metrics, body);
      metrics.sort((a, b) -> (int)(b.distance - a.distance));
      return metrics;
   }

   public static List<SolarSystem.AstroMetric> calculateMetricsFromSatellite(World world, float partialTicks, CelestialBody orbiting, double altitude) {
      List<SolarSystem.AstroMetric> metrics = new ArrayList<>();
      double ticks = ((double)world.getTotalWorldTime() + partialTicks) * AstronomyUtil.TIME_MULTIPLIER;
      calculatePositionsRecursive(metrics, null, orbiting.getStar(), ticks);
      Vec3 position = calculatePositionSatellite(orbiting, altitude, ticks);

      for (SolarSystem.AstroMetric metric : metrics) {
         if (metric.body == orbiting) {
            position = position.addVector(metric.position.xCoord, metric.position.yCoord, metric.position.zCoord);
            break;
         }
      }

      calculateMetricsFromPosition(metrics, position);
      metrics.sort((a, b) -> (int)(b.distance - a.distance));
      return metrics;
   }

   public static List<SolarSystem.AstroMetric> calculateMetricsBetweenSatelliteOrbits(
      World world, float partialTicks, CelestialBody from, CelestialBody to, double fromAltitude, double toAltitude, double t
   ) {
      List<SolarSystem.AstroMetric> metrics = new ArrayList<>();
      double ticks = ((double)world.getTotalWorldTime() + partialTicks) * AstronomyUtil.TIME_MULTIPLIER;
      calculatePositionsRecursive(metrics, null, from.getStar(), ticks);
      Vec3 fromPos = calculatePositionSatellite(from, fromAltitude, ticks);
      Vec3 toPos = calculatePositionSatellite(to, toAltitude, ticks);

      for (SolarSystem.AstroMetric metric : metrics) {
         if (metric.body == from) {
            fromPos = fromPos.addVector(metric.position.xCoord, metric.position.yCoord, metric.position.zCoord);
         }

         if (metric.body == to) {
            toPos = toPos.addVector(metric.position.xCoord, metric.position.yCoord, metric.position.zCoord);
         }
      }

      Vec3 position = lerp(fromPos, toPos, t);
      calculateMetricsFromPosition(metrics, position);
      metrics.sort((a, b) -> (int)(b.distance - a.distance));
      return metrics;
   }

   public static double calculateDistanceBetweenTwoBodies(World world, CelestialBody from, CelestialBody to) {
      List<SolarSystem.AstroMetric> metrics = new ArrayList<>();
      double ticks = (double)world.getTotalWorldTime() * AstronomyUtil.TIME_MULTIPLIER;
      calculatePositionsRecursive(metrics, null, from.getStar(), ticks);
      Vec3 fromPos = Vec3.createVectorHelper(0.0, 0.0, 0.0);
      Vec3 toPos = Vec3.createVectorHelper(0.0, 0.0, 0.0);

      for (SolarSystem.AstroMetric metric : metrics) {
         if (metric.body == from) {
            fromPos = metric.position;
         }

         if (metric.body == to) {
            toPos = metric.position;
         }
      }

      return fromPos.distanceTo(toPos);
   }

   private static Vec3 lerp(Vec3 from, Vec3 to, double t) {
      double x = SpaceMath.clampedLerp(from.xCoord, to.xCoord, t);
      double y = SpaceMath.clampedLerp(from.yCoord, to.yCoord, t);
      double z = SpaceMath.clampedLerp(from.zCoord, to.zCoord, t);
      return Vec3.createVectorHelper(x, y, z);
   }

   private static void calculatePositionsRecursive(
      List<SolarSystem.AstroMetric> metrics, SolarSystem.AstroMetric parentMetric, CelestialBody body, double ticks
   ) {
      calculatePositionsRecursive(metrics, parentMetric, body, ticks, null, 0.0, 0.0);
   }

   private static void calculatePositionsRecursive(
      List<SolarSystem.AstroMetric> metrics,
      SolarSystem.AstroMetric parentMetric,
      CelestialBody body,
      double ticks,
      CelestialBody lockBody,
      double solarAngle,
      double rotOffset
   ) {
      Vec3 parentPosition = parentMetric != null ? parentMetric.position : Vec3.createVectorHelper(0.0, 0.0, 0.0);

      for (CelestialBody satellite : body.satellites) {
         Vec3 position = satellite == lockBody
            ? calculatePositionFromAngle(
               satellite,
               solarAngle
                  + calculateSiderealAngle(satellite, ticks)
                  - Math.toDegrees(satellite.argumentPeriapsis)
                  - Math.toDegrees(satellite.ascendingNode)
                  + rotOffset
            )
            : calculatePositionFromTime(satellite, ticks);
         position = position.addVector(parentPosition.xCoord, parentPosition.yCoord, parentPosition.zCoord);
         SolarSystem.AstroMetric metric = new SolarSystem.AstroMetric(satellite, position);
         metrics.add(metric);
         calculatePositionsRecursive(metrics, metric, satellite, ticks, lockBody, solarAngle, rotOffset);
      }
   }

   private static void calculatePositionsRecursiveOrrery(
      List<SolarSystem.OrreryMetric> metrics, SolarSystem.OrreryMetric parentMetric, CelestialBody body, double ticks, int depth
   ) {
      Vec3 parentPosition = parentMetric != null ? parentMetric.position : Vec3.createVectorHelper(0.0, 0.0, 0.0);
      double distance = Math.min((double)body.radiusKm, 20000.0) * 1.42;

      for (CelestialBody satellite : body.satellites) {
         double extraDistance = MathHelper.clamp_double(satellite.radiusKm, 2000.0, 20000.0) * ((1.0F + satellite.eccentricity) * 2.0F) * 1.42;

         for (CelestialBody inner : satellite.satellites) {
            extraDistance += MathHelper.clamp_double(inner.radiusKm, 2000.0, 20000.0) * ((1.0F + inner.eccentricity) * 2.0F) * 2.0;
         }

         distance += extraDistance;
         Vec3 position = calculatePositionFromTime(satellite, ticks, distance);
         position = position.addVector(parentPosition.xCoord, parentPosition.yCoord, parentPosition.zCoord);
         SolarSystem.OrreryMetric metric = new SolarSystem.OrreryMetric(satellite, position);

         for (int i = 0; i < metric.orbitalPath.length; i++) {
            metric.orbitalPath[i] = calculatePositionFromAngle(satellite, (float)i / metric.orbitalPath.length * 360.0F, distance)
               .addVector(parentPosition.xCoord, parentPosition.yCoord, parentPosition.zCoord);
         }

         metrics.add(metric);
         distance += extraDistance;
         calculatePositionsRecursiveOrrery(metrics, metric, satellite, ticks, depth + 1);
      }
   }

   private static Vec3 calculatePositionFromTime(CelestialBody body, double ticks) {
      return calculatePositionFromTime(body, ticks, body.semiMajorAxisKm);
   }

   private static Vec3 calculatePositionFromTime(CelestialBody body, double ticks, double semiMajorAxis) {
      double yearTicks = body.getOrbitalPeriod() * 24000.0;
      double meanAnomaly = (Math.PI * 2) * (ticks / yearTicks);
      return calculatePosition(body, meanAnomaly, semiMajorAxis);
   }

   private static Vec3 calculatePositionFromAngle(CelestialBody body, double angle) {
      return calculatePosition(body, Math.toRadians(angle), body.semiMajorAxisKm);
   }

   private static Vec3 calculatePositionFromAngle(CelestialBody body, double angle, double semiMajorAxis) {
      return calculatePosition(body, Math.toRadians(angle), semiMajorAxis);
   }

   private static Vec3 calculatePosition(CelestialBody body, double meanAnomaly, double semiMajorAxis) {
      double eccentricAnomaly = calculateEccentricAnomaly(meanAnomaly, body.eccentricity);
      double x = semiMajorAxis * (Math.cos(eccentricAnomaly) - body.eccentricity);
      double y = semiMajorAxis * body.semiMinorAxisFactor * Math.sin(eccentricAnomaly);
      double z = 0.0;
      double var15 = Math.cos(body.argumentPeriapsis) * x - Math.sin(body.argumentPeriapsis) * y;
      y = Math.sin(body.argumentPeriapsis) * x + Math.cos(body.argumentPeriapsis) * y;
      z = Math.sin(body.inclination) * y;
      y = Math.cos(body.inclination) * y;
      x = Math.cos(body.ascendingNode) * var15 - Math.sin(body.ascendingNode) * y;
      y = Math.sin(body.ascendingNode) * var15 + Math.cos(body.ascendingNode) * y;
      return Vec3.createVectorHelper(x, y, z);
   }

   private static Vec3 calculatePositionSatellite(CelestialBody body, double altitude, double ticks) {
      double orbitalPeriod = (Math.PI * 2) * Math.sqrt(altitude * altitude * altitude / (6.6743014E-11F * body.massKg));
      orbitalPeriod /= 21600.0;
      double orbitTicks = orbitalPeriod * 24000.0;
      double meanAnomaly = (Math.PI * 2) * (ticks / orbitTicks);
      double x = altitude / 1000.0 * Math.cos(meanAnomaly);
      double y = altitude / 1000.0 * Math.sin(meanAnomaly);
      return Vec3.createVectorHelper(x, y, 0.0);
   }

   private static double calculateEccentricAnomaly(double meanAnomaly, float eccentricity) {
      double eccentricAnomaly = meanAnomaly;

      for (int i = 0; i < 4; i++) {
         eccentricAnomaly = meanAnomaly + eccentricity * Math.sin(eccentricAnomaly);
      }

      return eccentricAnomaly;
   }

   private static void calculateMetricsFromBody(List<SolarSystem.AstroMetric> metrics, CelestialBody body) {
      SolarSystem.AstroMetric from = null;

      for (SolarSystem.AstroMetric metric : metrics) {
         if (metric.body == body) {
            from = metric;
            break;
         }
      }

      for (SolarSystem.AstroMetric to : metrics) {
         if (from != to) {
            calculateMetric(to, from.position);
         }
      }
   }

   private static void calculateMetricsFromPosition(List<SolarSystem.AstroMetric> metrics, Vec3 position) {
      for (SolarSystem.AstroMetric to : metrics) {
         calculateMetric(to, position);
      }
   }

   private static void calculateMetric(SolarSystem.AstroMetric metric, Vec3 position) {
      metric.distance = position.distanceTo(metric.position);
      metric.apparentSize = getApparentSize(Math.min(metric.body.radiusKm, 3000.0F), metric.distance);
      metric.angle = getApparentAngleDegrees(position, metric.position);
      metric.inclination = getApparentInclinationDegrees(position, metric.position);
      metric.phase = getPhase(position, metric.position);
      metric.phaseObscure = getPhaseObscure(position, metric.position);
   }

   private static double getApparentSize(double radius, double distance) {
      return 2.0 * (float)Math.atan(2.0 * radius / (2.0 * distance)) * 180.0;
   }

   private static double getApparentAngleDegrees(Vec3 from, Vec3 to) {
      double angleToOrigin = Math.atan2(-from.yCoord, -from.xCoord);
      double angleToTarget = Math.atan2(to.yCoord - from.yCoord, to.xCoord - from.xCoord);
      return MathHelper.wrapAngleTo180_double(Math.toDegrees(angleToOrigin - angleToTarget));
   }

   private static double getApparentInclinationDegrees(Vec3 from, Vec3 to) {
      double x = from.xCoord - to.xCoord;
      double y = from.yCoord - to.yCoord;
      double planeDistance = Math.sqrt(x * x + y * y);
      double offsetDistance = from.zCoord - to.zCoord;
      return MathHelper.wrapAngleTo180_double(Math.toDegrees(Math.atan2(offsetDistance, planeDistance)));
   }

   private static double getPhase(Vec3 from, Vec3 to) {
      return getApparentAngleDegrees(to, from) / 180.0;
   }

   private static double getPhaseObscure(Vec3 from, Vec3 to) {
      return Math.min(Math.abs(getPhase(from, to)), 1.0 - Math.abs(getApparentInclinationDegrees(from, to) / 180.0));
   }

   public static double calculateSunSize(CelestialBody from) {
      if (from.parent == null) {
         return 0.0;
      } else {
         return from.parent.parent != null ? calculateSunSize(from.parent) : getApparentSize(from.parent.radiusKm, from.semiMajorAxisKm);
      }
   }

   public static double calculateSingleAngle(List<SolarSystem.AstroMetric> metrics, CelestialBody from, CelestialBody to) {
      SolarSystem.AstroMetric metricFrom = null;
      SolarSystem.AstroMetric metricTo = null;

      for (SolarSystem.AstroMetric metric : metrics) {
         if (metric.body == from) {
            metricFrom = metric;
         } else if (metric.body == to) {
            metricTo = metric;
         }
      }

      return metricFrom != null && metricTo != null ? getApparentAngleDegrees(metricFrom.position, metricTo.position) : 0.0;
   }

   public static double calculateSingleAngle(World world, double partialTicks, List<SolarSystem.AstroMetric> metrics, CelestialBody orbiting, double altitude) {
      double ticks = (world.getTotalWorldTime() + partialTicks) * AstronomyUtil.TIME_MULTIPLIER;
      Vec3 from = calculatePositionSatellite(orbiting, altitude, ticks);
      Vec3 to = Vec3.createVectorHelper(0.0, 0.0, 0.0);

      for (SolarSystem.AstroMetric metric : metrics) {
         if (metric.body == orbiting) {
            to = metric.position;
            from = from.addVector(to.xCoord, to.yCoord, to.zCoord);
            break;
         }
      }

      return getApparentAngleDegrees(from, to);
   }

   public static double calculateSingleAngle(World world, CelestialBody from, CelestialBody to) {
      List<SolarSystem.AstroMetric> metrics = new ArrayList<>();
      double ticks = (double)world.getTotalWorldTime() * AstronomyUtil.TIME_MULTIPLIER;
      calculatePositionsRecursive(metrics, null, from.getStar(), ticks);
      SolarSystem.AstroMetric metricFrom = null;
      SolarSystem.AstroMetric metricTo = null;

      for (SolarSystem.AstroMetric metric : metrics) {
         if (metric.body == from) {
            metricFrom = metric;
         } else if (metric.body == to) {
            metricTo = metric;
         }
      }

      return getApparentAngleDegrees(metricFrom.position, metricTo.position);
   }

   public static double calculateSiderealAngle(World world, float partialTicks, CelestialBody body) {
      double ticks = ((double)world.getTotalWorldTime() + partialTicks) * AstronomyUtil.TIME_MULTIPLIER;
      return calculateSiderealAngle(body, ticks);
   }

   public static double calculateSiderealAngle(CelestialBody body, double ticks) {
      body = body.getPlanet();
      Vec3 position = calculatePositionFromTime(body, ticks);
      return Math.toDegrees(Math.atan2(position.yCoord, position.xCoord));
   }

   public static int getCostBetween(CelestialBody from, CelestialBody to, int mass, int thrust, int isp, boolean fromOrbit, boolean toOrbit) {
      double fromDrag = getAtmosphericDrag(from.getTrait(CBT_Atmosphere.class));
      double toDrag = getAtmosphericDrag(to.getTrait(CBT_Atmosphere.class));
      double launchDV = fromOrbit ? 0.0 : getLiftoffDeltaV(from, mass, thrust, fromDrag);
      double travelDV = getDeltaVBetween(from, to);
      double landerDV = toOrbit ? 0.0 : getLandingDeltaV(to, mass, thrust, toDrag);
      double totalDV = launchDV + travelDV + landerDV;
      return getFuelCost(totalDV, mass, isp);
   }

   public static int getFuelCost(double deltaV, int mass, int isp) {
      double g0 = 9.81;
      double exhaustVelocity = isp * g0;
      double massFraction = 1.0 - Math.exp(-(deltaV / exhaustVelocity));
      double totalMass = mass / (1.0 - massFraction);
      double propellantMass = totalMass - mass;
      double propellantVolume = propellantMass / 2.0;
      return propellantVolume + 100.0 > 2.147483647E9 ? Integer.MAX_VALUE : MathHelper.ceiling_double_int(propellantVolume * 0.01) * 100;
   }

   private static double getAtmosphericDrag(CBT_Atmosphere atmosphere) {
      if (atmosphere == null) {
         return 0.0;
      } else {
         double pressure = atmosphere.getPressure();
         return Math.log(pressure + 1.0) / 10.0;
      }
   }

   public static double getLiftoffDeltaV(CelestialBody body, float craftMassKg, float craftThrustN, double atmosphericDrag) {
      return calculateSurfaceToOrbitDeltaV(body, craftMassKg, craftThrustN, atmosphericDrag, false);
   }

   public static double getLandingDeltaV(CelestialBody body, float craftMassKg, float craftThrustN, double atmosphericDrag) {
      return calculateSurfaceToOrbitDeltaV(body, craftMassKg, craftThrustN, atmosphericDrag, atmosphericDrag > 0.006);
   }

   private static double calculateSurfaceToOrbitDeltaV(CelestialBody body, float craftMassKg, float craftThrustN, double atmosphericDrag, boolean lossesOnly) {
      float gravity = body.getSurfaceGravity();
      double orbitalDeltaV = Math.sqrt(6.6743014E-11F * body.massKg / (body.radiusKm * 1000.0F));
      double thrustToWeightRatio = craftThrustN / (craftMassKg * gravity);
      if (thrustToWeightRatio < 1.0) {
         return Double.MAX_VALUE;
      } else {
         double acceleration = (thrustToWeightRatio - 1.0) * gravity;
         double timeToOrbit = orbitalDeltaV / acceleration;
         double gravityLosses = gravity * timeToOrbit * 2.0;
         return lossesOnly ? gravityLosses * (1.0 - atmosphericDrag) : orbitalDeltaV + gravityLosses * (1.0 + atmosphericDrag);
      }
   }

   public static double getDeltaVBetween(CelestialBody start, CelestialBody end) {
      return calculateHohmannTransfer(start, end);
   }

   private static double calculateHohmannTransfer(CelestialBody start, CelestialBody end) {
      if (start == end) {
         return 0.0;
      } else if (start.parent == null || end.parent == null) {
         throw new NotImplementedException("Transfers to and from solar bodies not supported");
      } else if (start.parent == end.parent) {
         double firstBurnCost = calculateSingleHohmannTransfer(
            start.parent.massKg, start.semiMajorAxisKm, end.semiMajorAxisKm, start.massKg, start.radiusKm + 100.0F
         );
         double secondBurnCost = calculateSingleHohmannTransfer(
            start.parent.massKg, end.semiMajorAxisKm, start.semiMajorAxisKm, end.massKg, end.radiusKm + 100.0F
         );
         return firstBurnCost + secondBurnCost;
      } else if (start == end.parent) {
         double firstBurnCost = calculateSingleHohmannTransfer(start.massKg, start.radiusKm + 100.0F, end.semiMajorAxisKm);
         double secondBurnCost = calculateSingleHohmannTransfer(start.massKg, end.semiMajorAxisKm, start.radiusKm + 100.0F, end.massKg, end.radiusKm + 100.0F);
         return firstBurnCost + secondBurnCost;
      } else if (start.parent == end) {
         double firstBurnCost = calculateSingleHohmannTransfer(end.massKg, start.semiMajorAxisKm, end.radiusKm + 100.0F, start.massKg, start.radiusKm + 100.0F);
         double secondBurnCost = calculateSingleHohmannTransfer(end.massKg, end.radiusKm + 100.0F, start.semiMajorAxisKm);
         return firstBurnCost + secondBurnCost;
      } else {
         CelestialBody commonParent = getCommonParent(start, end);
         CelestialBody fromBody = start;
         CelestialBody toBody = end;
         float currentFromOrbitRadius = start.semiMajorAxisKm;
         float currentToOrbitRadius = end.semiMajorAxisKm;

         double burnCost;
         for (burnCost = 0.0; fromBody.parent != commonParent; fromBody = fromBody.parent) {
            burnCost += calculateSingleHohmannTransfer(
               fromBody.parent.massKg, fromBody.semiMajorAxisKm, fromBody.semiMajorAxisKm, fromBody.massKg, fromBody.semiMajorAxisKm
            );
            currentFromOrbitRadius = fromBody.semiMajorAxisKm;
         }

         while (toBody.parent != commonParent) {
            burnCost += calculateSingleHohmannTransfer(
               toBody.parent.massKg, toBody.semiMajorAxisKm, toBody.semiMajorAxisKm, toBody.massKg, toBody.semiMajorAxisKm
            );
            currentToOrbitRadius = toBody.semiMajorAxisKm;
            toBody = toBody.parent;
         }

         burnCost += calculateSingleHohmannTransfer(
            commonParent.massKg, fromBody.semiMajorAxisKm, toBody.semiMajorAxisKm, fromBody.massKg, currentFromOrbitRadius
         );
         return burnCost
            + calculateSingleHohmannTransfer(commonParent.massKg, toBody.semiMajorAxisKm, fromBody.semiMajorAxisKm, toBody.massKg, currentToOrbitRadius);
      }
   }

   private static CelestialBody getCommonParent(CelestialBody start, CelestialBody end) {
      for (CelestialBody startParent = start.parent; startParent != null; startParent = startParent.parent) {
         for (CelestialBody endParent = end.parent; endParent != null; endParent = endParent.parent) {
            if (startParent == endParent) {
               return startParent;
            }
         }
      }

      throw new InvalidParameterException("Bodies aren't in the same solar system");
   }

   private static double calculateSingleHohmannTransfer(float parentMassKg, float fromRadiusKm, float toRadiusKm) {
      double parentGravitationalParameter = parentMassKg * 6.6743014E-11F;
      double startOrbitalRadius = fromRadiusKm * 1000.0F;
      double endOrbitalRadius = toRadiusKm * 1000.0F;
      double transferSemiMajorAxis = (startOrbitalRadius + endOrbitalRadius) / 2.0;
      double currentOrbitalVelocity = Math.sqrt(parentGravitationalParameter / startOrbitalRadius);
      double requiredVelocity = Math.sqrt(parentGravitationalParameter * (2.0 / startOrbitalRadius - 1.0 / transferSemiMajorAxis));
      return Math.abs(requiredVelocity - currentOrbitalVelocity);
   }

   private static double calculateSingleHohmannTransfer(float parentMassKg, float fromRadiusKm, float toRadiusKm, float fromMassKg, float parkingOrbitRadiusKm) {
      double hyperbolicVelocity = calculateSingleHohmannTransfer(parentMassKg, fromRadiusKm, toRadiusKm);
      double fromGravitationalParameter = fromMassKg * 6.6743014E-11F;
      double parkingOrbitRadius = parkingOrbitRadiusKm * 1000.0F;
      double parkingOrbitVelocity = Math.sqrt(fromGravitationalParameter / parkingOrbitRadius);
      double escapeVelocity = Math.sqrt(2.0 * fromGravitationalParameter / parkingOrbitRadius);
      double escapeHyperVelocity = Math.sqrt(hyperbolicVelocity * hyperbolicVelocity + escapeVelocity * escapeVelocity);
      return escapeHyperVelocity - parkingOrbitVelocity;
   }

   public static void runTests() {
      CelestialBody kerbin = CelestialBody.getBody("kerbin");
      CelestialBody eve = CelestialBody.getBody("eve");
      CelestialBody duna = CelestialBody.getBody("duna");
      CelestialBody mun = CelestialBody.getBody("mun");
      CelestialBody minmus = CelestialBody.getBody("minmus");
      CelestialBody ike = CelestialBody.getBody("ike");
      float deltaIVMass = 500000.0F;
      float RD180RocketThrust = 7887000.0F;
      MainRegistry.logger.info("Kerbin launch cost: " + getLiftoffDeltaV(kerbin, deltaIVMass, RD180RocketThrust, 0.0));
      MainRegistry.logger.info("Eve launch cost: " + getLiftoffDeltaV(eve, deltaIVMass, RD180RocketThrust, 0.0));
      MainRegistry.logger.info("Duna launch cost: " + getLiftoffDeltaV(duna, deltaIVMass, RD180RocketThrust, 0.0));
      MainRegistry.logger.info("Mun launch cost: " + getLiftoffDeltaV(mun, deltaIVMass, RD180RocketThrust, 0.0));
      MainRegistry.logger.info("Minmus launch cost: " + getLiftoffDeltaV(minmus, deltaIVMass, RD180RocketThrust, 0.0));
      MainRegistry.logger.info("Ike launch cost: " + getLiftoffDeltaV(ike, deltaIVMass, RD180RocketThrust, 0.0));
      MainRegistry.logger.info("Kerbin -> Eve cost: " + getDeltaVBetween(kerbin, eve) + " - should be: " + 2450);
      MainRegistry.logger.info("Kerbin -> Duna cost: " + getDeltaVBetween(kerbin, duna) + " - should be: " + 1690);
      MainRegistry.logger.info("Kerbin -> Ike cost: " + getDeltaVBetween(kerbin, ike) + " - should be: " + 1540);
      MainRegistry.logger.info("Eve -> Duna cost: " + getDeltaVBetween(eve, duna));
      MainRegistry.logger.info("Kerbin -> Mun cost: " + getDeltaVBetween(kerbin, mun) + " - should be: " + 1170);
      MainRegistry.logger.info("Kerbin -> Minmus cost: " + getDeltaVBetween(kerbin, minmus) + " - should be: " + 1090);
      MainRegistry.logger.info("Mun -> Kerbin cost: " + getDeltaVBetween(mun, kerbin) + " - should be: " + 1170);
      MainRegistry.logger.info("Minmus -> Kerbin cost: " + getDeltaVBetween(minmus, kerbin) + " - should be: " + 1090);
      MainRegistry.logger.info("Minmus -> Ike cost: " + getDeltaVBetween(minmus, ike));
      MainRegistry.logger.info("Kerbin orbital period: " + kerbin.getOrbitalPeriod() + " - should be: " + 426);
      MainRegistry.logger.info("Eve orbital period: " + eve.getOrbitalPeriod() + " - should be: " + 261);
      MainRegistry.logger.info("Mun orbital period: " + mun.getOrbitalPeriod() + " - should be: " + 6);
      TileEntityDysonReceiver.runTests();
   }

   public static class AstroMetric {
      public double distance;
      public double angle;
      public double inclination;
      public double apparentSize;
      public double phase;
      public double phaseObscure;
      protected Vec3 position;
      public CelestialBody body;

      public AstroMetric(CelestialBody body, Vec3 position) {
         this.body = body;
         this.position = position;
      }
   }

   public static enum Body {
      ORBIT(""),
      KERBIN("kerbin"),
      MUN("mun"),
      MINMUS("minmus"),
      DUNA("duna"),
      MOHO("moho"),
      DRES("dres"),
      EVE("eve"),
      IKE("ike"),
      LAYTHE("laythe"),
      TEKTO("tekto");

      public String name;
      private CelestialBody body;

      private Body(String name) {
         this.name = name;
      }

      public CelestialBody getBody() {
         if (this == ORBIT) {
            return null;
         } else {
            if (this.body == null) {
               this.body = CelestialBody.getBody(this.name);
            }

            return this.body;
         }
      }

      public int getProcessingLevel(CelestialBody from) {
         return this == ORBIT ? 0 : this.getBody().getProcessingLevel(from);
      }

      public ResourceLocation getStoneTexture() {
         return this == ORBIT ? null : this.getBody().stoneTexture;
      }

      public ResourceLocation getSurfaceTexture() {
         return this == ORBIT ? null : this.getBody().surfaceTexture;
      }

      public int getDimensionId() {
         return this == ORBIT ? SpaceConfig.orbitDimension : this.getBody().dimensionId;
      }
   }

   public static class OrreryMetric {
      public Vec3 position;
      public Vec3[] orbitalPath;
      public CelestialBody body;
      private static final int PATH_RESOLUTION = 32;

      public OrreryMetric(CelestialBody body, Vec3 position) {
         this.body = body;
         this.position = position;
         this.orbitalPath = new Vec3[32];
      }
   }
}

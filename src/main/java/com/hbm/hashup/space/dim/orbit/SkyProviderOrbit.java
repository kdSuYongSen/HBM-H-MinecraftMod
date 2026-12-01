// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/dim/orbit/SkyProviderOrbit.java（1:1，仅重写包名）
package com.hbm.hashup.space.dim.orbit;

import com.hbm.hashup.space.dim.CelestialBody;
import com.hbm.hashup.space.dim.SkyProviderCelestial;
import com.hbm.hashup.space.dim.SolarSystem;
import com.hbm.lib.Library;
import com.hbm.hashup.space.util.SpaceMath;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import org.lwjgl.opengl.GL11;

public class SkyProviderOrbit extends SkyProviderCelestial {
   private static CelestialBody lastBody;

   @Override
   public void render(float partialTicks, WorldClient world, Minecraft mc) {
      WorldProviderOrbit provider = (WorldProviderOrbit)world.provider;
      OrbitalStation station = OrbitalStation.clientStation;
      double progress = station.getTransferProgress(partialTicks);
      float orbitalTilt = 80.0F;
      GL11.glDepthMask(false);
      GL11.glDisable(2912);
      GL11.glDisable(3008);
      GL11.glEnable(3553);
      GL11.glEnable(3042);
      RenderHelper.disableStandardItemLighting();
      OpenGlHelper.glBlendFunc(770, 771, 1, 0);
      float solarAngle = this.getCelestialAngle(world, provider.metrics, partialTicks, station);
      float siderealAngle = (float)SolarSystem.calculateSiderealAngle(world, partialTicks, station.orbiting);
      float celestialPhase = (1.0F - (solarAngle + 0.5F) % 1.0F) * 2.0F - 1.0F;
      float starBrightness = world.getStarBrightness(partialTicks);
      this.renderStars(partialTicks, world, mc, starBrightness, solarAngle + siderealAngle, orbitalTilt);
      GL11.glPushMatrix();
      GL11.glRotatef(orbitalTilt, 1.0F, 0.0F, 0.0F);
      GL11.glRotatef(-90.0F, 0.0F, 1.0F, 0.0F);
      GL11.glRotatef(solarAngle * 360.0F, 1.0F, 0.0F, 0.0F);
      this.renderDigamma(partialTicks, world, mc, solarAngle);
      OpenGlHelper.glBlendFunc(770, 1, 1, 0);
      double sunSize = SolarSystem.calculateSunSize(station.orbiting) * 4.0;
      if (station.state != OrbitalStation.StationState.ORBIT) {
         double sunTargetSize = SolarSystem.calculateSunSize(station.target) * 4.0;
         sunSize = SpaceMath.lerp(progress, sunSize, sunTargetSize);
      }

      double coronaSize = sunSize * (3.0 - Library.smoothstep((double)Math.abs(celestialPhase), 0.7, 0.8));
      this.renderSun(partialTicks, world, mc, station.orbiting.getStar(), sunSize, coronaSize, 1.0F, 0.0F);
      CelestialBody orbiting = station.orbiting;
      if (station.state != OrbitalStation.StationState.ORBIT && progress > 0.5) {
         orbiting = station.target;
      }

      this.renderCelestials(partialTicks, world, mc, provider.metrics, solarAngle, null, Vec3.createVectorHelper(0.0, 0.0, 0.0), 1.0F, 1.0F, orbiting, 160.0F);
      GL11.glPopMatrix();
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      GL11.glDisable(3042);
      GL11.glEnable(3008);
      GL11.glEnable(2912);
      GL11.glEnable(3553);
      GL11.glDepthMask(true);
   }

   private float getCelestialAngle(WorldClient world, List<SolarSystem.AstroMetric> metrics, float partialTicks, OrbitalStation station) {
      float solarAngle = world.getCelestialAngle(partialTicks);
      if (station.state == OrbitalStation.StationState.ORBIT) {
         return solarAngle;
      } else {
         solarAngle = solarAngle * 360.0F - 180.0F;
         if (station.state != OrbitalStation.StationState.ARRIVING) {
            lastBody = station.orbiting;
         }

         double progress = station.getUnscaledProgress(partialTicks);
         float travelAngle = -((float)SolarSystem.calculateSingleAngle(metrics, lastBody, station.target));
         travelAngle = MathHelper.wrapAngleTo180_float(travelAngle + 90.0F);
         if (station.state == OrbitalStation.StationState.TRANSFER) {
            return (travelAngle + 180.0F) / 360.0F;
         } else {
            return station.state == OrbitalStation.StationState.LEAVING
               ? ((float)SpaceMath.clerp(progress, solarAngle, travelAngle) + 180.0F) / 360.0F
               : ((float)SpaceMath.clerp(progress, travelAngle, solarAngle) + 180.0F) / 360.0F;
         }
      }
   }
}

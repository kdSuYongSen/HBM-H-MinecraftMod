// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/render/util/OrreryPronter.java（1:1，仅重写包名）
package com.hbm.hashup.space.render.util;

import com.hbm.hashup.space.dim.CelestialBody;
import com.hbm.hashup.space.dim.SolarSystem;
import com.hbm.hashup.space.util.SpaceRenderUtil;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import org.lwjgl.opengl.GL11;

public class OrreryPronter {
   private static long lastTick;
   private static float lastPartial;
   private static List<SolarSystem.OrreryMetric> metrics;

   public static void render(Minecraft mc, World world, float partialTicks) {
      Tessellator tessellator = Tessellator.instance;
      CelestialBody sun = CelestialBody.getStar(world);
      if (metrics == null || lastTick != world.getTotalWorldTime() || lastPartial != partialTicks) {
         metrics = SolarSystem.calculatePositionsOrrery(world, partialTicks);
         lastTick = world.getTotalWorldTime();
         lastPartial = partialTicks;
      }

      GL11.glPushAttrib(64);
      OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240.0F, 240.0F);
      GL11.glEnable(3042);
      GL11.glBlendFunc(770, 1);
      GL11.glPushMatrix();
      GL11.glPushMatrix();
      mc.renderEngine.bindTexture(sun.texture);
      tessellator.disableColor();
      SpaceRenderUtil.renderBlock(tessellator, 0.375, 0.625);
      GL11.glPopMatrix();
      double scale = 1.0 / Math.min((double)sun.radiusKm, 20000.0);
      GL11.glScaled(scale, scale, scale);

      for (SolarSystem.OrreryMetric metric : metrics) {
         mc.renderEngine.bindTexture(metric.body.texture);
         GL11.glPushMatrix();
         double bodyScale = metric.body.radiusKm;
         if (bodyScale < 2000.0) {
            bodyScale = bodyScale / 63.0 * (bodyScale / 63.0) + 1000.0;
         }

         GL11.glTranslated(metric.position.xCoord, metric.position.zCoord, metric.position.yCoord);
         GL11.glScaled(bodyScale, bodyScale, bodyScale);
         tessellator.disableColor();
         SpaceRenderUtil.renderBlock(tessellator);
         GL11.glPopMatrix();
         GL11.glDisable(3553);
         GL11.glColor3f(metric.body.color[0], metric.body.color[1], metric.body.color[2]);
         tessellator.startDrawing(3);

         for (int i = 1; i < metric.orbitalPath.length; i++) {
            Vec3 from = metric.orbitalPath[i - 1];
            Vec3 to = metric.orbitalPath[i];
            tessellator.addVertex(from.xCoord, from.zCoord, from.yCoord);
            tessellator.addVertex(to.xCoord, to.zCoord, to.yCoord);
         }

         Vec3 first = metric.orbitalPath[0];
         Vec3 last = metric.orbitalPath[metric.orbitalPath.length - 1];
         tessellator.addVertex(last.xCoord, last.zCoord, last.yCoord);
         tessellator.addVertex(first.xCoord, first.zCoord, first.yCoord);
         tessellator.draw();
         GL11.glEnable(3553);
         GL11.glColor3f(1.0F, 1.0F, 1.0F);
      }

      GL11.glPopMatrix();
      GL11.glDisable(3042);
      GL11.glPopAttrib();
   }
}

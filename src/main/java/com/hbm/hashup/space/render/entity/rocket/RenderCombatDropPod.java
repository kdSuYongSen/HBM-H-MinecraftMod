// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/render/entity/rocket/RenderCombatDropPod.java（1:1，仅重写包名）
package com.hbm.hashup.space.render.entity.rocket;

import com.hbm.hashup.space.entity.missile.EntityCombatDropPod;
import com.hbm.main.ResourceManager;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;
import com.hbm.hashup.space.content.SpaceResources;

public class RenderCombatDropPod extends Render {
   public void doRender(Entity entity, double x, double y, double z, float i, float j) {
      GL11.glPushMatrix();
      GL11.glTranslated(x, y, z);
      EntityCombatDropPod pod = (EntityCombatDropPod)entity;
      int color = pod.getColor();
      double time = entity.worldObj.getTotalWorldTime();
      int height = 7;
      GL11.glTranslated(0.0, height, 0.0);
      GL11.glTranslated(0.0, -height, 0.0);
      GL11.glEnable(2884);
      GL11.glShadeModel(7425);
      switch (color) {
         case 0:
            this.bindTexture(SpaceResources.combat_pod_skin_white);
            break;
         case 1:
            this.bindTexture(SpaceResources.combat_pod_skin_red);
            break;
         case 2:
            this.bindTexture(SpaceResources.combat_pod_skin_yellow);
            break;
         default:
            this.bindTexture(SpaceResources.combat_pod_skin_white);
      }

      SpaceResources.combat_pod.renderAll();
      GL11.glShadeModel(7424);
      GL11.glPopMatrix();
   }

   protected ResourceLocation getEntityTexture(Entity p_110775_1_) {
      return SpaceResources.combat_pod_skin_yellow;
   }
}

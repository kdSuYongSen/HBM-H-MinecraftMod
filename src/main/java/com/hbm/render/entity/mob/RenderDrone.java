package com.hbm.render.entity.mob;

import com.hbm.entity.mob.EntityFBIDrone;
import com.hbm.main.ResourceManager;
import java.util.Random;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class RenderDrone extends Render {
   public void doRender(Entity entity, double x, double y, double z, float f0, float f1) {
      GL11.glPushMatrix();
      GL11.glTranslated(x, y + 0.25, z);
      this.bindTexture(this.getEntityTexture(entity));
      Random rand = new Random(entity.getEntityId());
      GL11.glRotated(rand.nextDouble() * 360.0, 0.0, 1.0, 0.0);
      GL11.glShadeModel(7425);
      GL11.glDisable(2884);
      ResourceManager.drone.renderAll();
      GL11.glEnable(2884);
      GL11.glShadeModel(7424);
      GL11.glPopMatrix();
   }

   protected ResourceLocation getEntityTexture(Entity entity) {
      return this.getEntityTexture((EntityFBIDrone)entity);
   }

   protected ResourceLocation getEntityTexture(EntityFBIDrone entity) {
      return new ResourceLocation("hbm:textures/entity/quadcopter.png");
   }
}

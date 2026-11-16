package com.hbm.render.entity.mob;

import com.hbm.entity.mob.siege.EntitySiegeTunneler;
import com.hbm.entity.mob.siege.SiegeTier;
import com.hbm.render.loader.HFRWavefrontObject;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.model.IModelCustom;
import org.lwjgl.opengl.GL11;

public class RenderSiegeTunneler extends Render {
   public static final IModelCustom body = new HFRWavefrontObject(new ResourceLocation("hbm", "models/mobs/tunneler.obj"));

   public RenderSiegeTunneler() {
      this.shadowOpaque = 0.0F;
   }

   public void doRender(Entity entity, double x, double y, double z, float f0, float f1) {
      GL11.glPushMatrix();
      GL11.glTranslated(x, y, z);
      GL11.glRotatef(entity.prevRotationYaw + (entity.rotationYaw - entity.prevRotationYaw) * f1 - 90.0F, 0.0F, 1.0F, 0.0F);
      GL11.glRotatef(entity.prevRotationPitch + (entity.rotationPitch - entity.prevRotationPitch) * f1 - 90.0F, 0.0F, 0.0F, 1.0F);
      this.bindEntityTexture(entity);
      GL11.glShadeModel(7425);
      GL11.glDisable(2884);
      body.renderPart("Body");
      GL11.glRotated(System.currentTimeMillis() / 3L % 360L, 0.0, -1.0, 0.0);
      body.renderPart("Drill");
      GL11.glEnable(2884);
      GL11.glShadeModel(7424);
      GL11.glPopMatrix();
   }

   protected ResourceLocation getEntityTexture(Entity entity) {
      return this.getEntityTexture((EntitySiegeTunneler)entity);
   }

   protected ResourceLocation getEntityTexture(EntitySiegeTunneler entity) {
      SiegeTier tier = entity.getTier();
      return new ResourceLocation("hbm:textures/entity/siege_drill_" + tier.name + ".png");
   }
}

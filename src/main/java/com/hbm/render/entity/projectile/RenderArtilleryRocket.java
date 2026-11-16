package com.hbm.render.entity.projectile;

import com.hbm.entity.projectile.EntityArtilleryRocket;
import com.hbm.items.weapon.ItemAmmoHIMARS;
import com.hbm.main.ResourceManager;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class RenderArtilleryRocket extends Render {
   public void doRender(Entity entity, double x, double y, double z, float f0, float f1) {
      GL11.glPushMatrix();
      GL11.glTranslated(x, y, z);
      GL11.glRotatef(entity.prevRotationYaw + (entity.rotationYaw - entity.prevRotationYaw) * f1 - 90.0F, 0.0F, 1.0F, 0.0F);
      GL11.glRotatef(entity.prevRotationPitch + (entity.rotationPitch - entity.prevRotationPitch) * f1 - 90.0F, 0.0F, 0.0F, 1.0F);
      GL11.glRotated(90.0, 0.0, 1.0, 0.0);
      GL11.glRotated(90.0, 1.0, 0.0, 0.0);
      this.bindEntityTexture(entity);
      boolean fog = GL11.glIsEnabled(2912);
      if (fog) {
         GL11.glDisable(2912);
      }

      GL11.glShadeModel(7425);
      EntityArtilleryRocket rocket = (EntityArtilleryRocket)entity;
      ItemAmmoHIMARS.HIMARSRocket type = rocket.getType();
      if (type.modelType == 0) {
         ResourceManager.turret_himars.renderPart("RocketStandard");
      }

      if (type.modelType == 1) {
         ResourceManager.turret_himars.renderPart("RocketSingle");
      }

      GL11.glShadeModel(7424);
      if (fog) {
         GL11.glEnable(2912);
      }

      ((EntityArtilleryRocket)entity).onRenderTick(f1);
      GL11.glPopMatrix();
   }

   protected ResourceLocation getEntityTexture(Entity entity) {
      EntityArtilleryRocket rocket = (EntityArtilleryRocket)entity;
      return ItemAmmoHIMARS.itemTypes[rocket.getDataWatcher().getWatchableObjectInt(10)].texture;
   }
}

package com.hbm.render.entity.rocket;

import com.hbm.entity.missile.EntityMissileBaseNT;
import com.hbm.entity.missile.EntityMissileTier3;
import com.hbm.main.ResourceManager;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class RenderMissileHuge extends Render {
   public void doRender(Entity entity, double x, double y, double z, float p_76986_8_, float interp) {
      GL11.glPushMatrix();
      GL11.glTranslatef((float)x, (float)y, (float)z);
      GL11.glRotatef(entity.prevRotationYaw + (entity.rotationYaw - entity.prevRotationYaw) * interp - 90.0F, 0.0F, 1.0F, 0.0F);
      GL11.glRotatef(entity.prevRotationPitch + (entity.rotationPitch - entity.prevRotationPitch) * interp, 0.0F, 0.0F, 1.0F);
      GL11.glRotatef(entity.prevRotationYaw + (entity.rotationYaw - entity.prevRotationYaw) * interp - 90.0F, 0.0F, -1.0F, 0.0F);
      if (entity instanceof EntityMissileBaseNT) {
         switch (entity.getDataWatcher().getWatchableObjectByte(3)) {
            case 2:
               GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
               break;
            case 3:
               GL11.glRotatef(270.0F, 0.0F, 1.0F, 0.0F);
               break;
            case 4:
               GL11.glRotatef(180.0F, 0.0F, 1.0F, 0.0F);
               break;
            case 5:
               GL11.glRotatef(0.0F, 0.0F, 1.0F, 0.0F);
         }
      }

      if (entity instanceof EntityMissileTier3.EntityMissileBurst) {
         this.bindTexture(ResourceManager.missileHuge_HE_tex);
      }

      if (entity instanceof EntityMissileTier3.EntityMissileInferno) {
         this.bindTexture(ResourceManager.missileHuge_IN_tex);
      }

      if (entity instanceof EntityMissileTier3.EntityMissileRain) {
         this.bindTexture(ResourceManager.missileHuge_CL_tex);
      }

      if (entity instanceof EntityMissileTier3.EntityMissileDrill) {
         this.bindTexture(ResourceManager.missileHuge_BU_tex);
      }

      GL11.glShadeModel(7425);
      ResourceManager.missileHuge.renderAll();
      GL11.glShadeModel(7424);
      GL11.glPopMatrix();
   }

   protected ResourceLocation getEntityTexture(Entity p_110775_1_) {
      return ResourceManager.missileHuge_HE_tex;
   }
}

package com.hbm.render.entity.rocket;

import com.hbm.entity.missile.EntityMissileBaseNT;
import com.hbm.entity.missile.EntityMissileTier0;
import com.hbm.main.ResourceManager;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class RenderMissileTaint extends Render {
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

      GL11.glEnable(2884);
      this.bindTexture(this.getEntityTexture(entity));
      GL11.glShadeModel(7425);
      ResourceManager.missileMicro.renderAll();
      GL11.glShadeModel(7424);
      GL11.glPopMatrix();
   }

   protected ResourceLocation getEntityTexture(Entity p_110775_1_) {
      if (p_110775_1_ instanceof EntityMissileTier0.EntityMissileTaint) {
         return ResourceManager.missileMicroTaint_tex;
      } else if (p_110775_1_ instanceof EntityMissileTier0.EntityMissileBHole) {
         return ResourceManager.missileMicroBHole_tex;
      } else if (p_110775_1_ instanceof EntityMissileTier0.EntityMissileSchrabidium) {
         return ResourceManager.missileMicroSchrab_tex;
      } else if (p_110775_1_ instanceof EntityMissileTier0.EntityMissileEMP) {
         return ResourceManager.missileMicroEMP_tex;
      } else {
         return p_110775_1_ instanceof EntityMissileTier0.EntityMissileTest ? ResourceManager.missileMicroTest_tex : ResourceManager.missileMicro_tex;
      }
   }
}

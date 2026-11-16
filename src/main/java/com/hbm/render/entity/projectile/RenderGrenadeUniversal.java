package com.hbm.render.entity.projectile;

import com.hbm.entity.grenade.EntityGrenadeUniversal;
import com.hbm.main.ResourceManager;
import com.hbm.render.item.ItemRenderGrenade;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.entity.Entity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class RenderGrenadeUniversal extends Render {
   public void doRender(Entity entity, double x, double y, double z, float f0, float interp) {
      GL11.glPushMatrix();
      GL11.glTranslated(x, y, z);
      GL11.glEnable(2896);
      GL11.glEnable(2884);
      GL11.glEnable(32826);
      GL11.glShadeModel(7425);
      EntityGrenadeUniversal grenade = (EntityGrenadeUniversal)entity;
      double scale = 0.0625;
      GL11.glScaled(scale, scale, scale);
      double yaw = grenade.prevRotationYaw + (grenade.rotationYaw - grenade.prevRotationYaw) * interp;
      GL11.glRotated(yaw, 0.0, 1.0, 0.0);
      double spin = grenade.prevSpin + (grenade.spin - grenade.prevSpin) * interp;
      GL11.glRotated(spin, 1.0, 0.0, 0.0);
      if (grenade.getBounces() > 0) {
         GL11.glRotated(-80.0, 0.0, 0.0, 1.0);
      }

      ItemStack stack = grenade.getGrenadeItem();
      ItemRenderGrenade.renderGrenade(stack, null);
      GL11.glShadeModel(7424);
      GL11.glPopMatrix();
   }

   protected ResourceLocation getEntityTexture(Entity entity) {
      return ResourceManager.grenade_frag_tex;
   }
}

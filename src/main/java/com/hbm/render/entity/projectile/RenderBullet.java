package com.hbm.render.entity.projectile;

import com.hbm.items.ModItems;
import com.hbm.main.ResourceManager;
import com.hbm.render.util.RenderSparks;
import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

@Deprecated
public class RenderBullet extends Render {
   public void doRender(Entity bullet, double x, double y, double z, float f0, float f1) {
      GL11.glPushMatrix();
      GL11.glTranslatef((float)x, (float)y, (float)z);
      GL11.glRotatef(bullet.prevRotationYaw + (bullet.rotationYaw - bullet.prevRotationYaw) * f1 - 90.0F, 0.0F, 1.0F, 0.0F);
      GL11.glRotatef(bullet.prevRotationPitch + (bullet.rotationPitch - bullet.prevRotationPitch) * f1 + 180.0F, 0.0F, 0.0F, 1.0F);
      GL11.glScalef(1.5F, 1.5F, 1.5F);
      int style = bullet.getDataWatcher().getWatchableObjectByte(16);
      int trail = bullet.getDataWatcher().getWatchableObjectByte(17);
      if (style != 15) {
         GL11.glRotatef(new Random(bullet.getEntityId()).nextInt(90) - 45, 1.0F, 0.0F, 0.0F);
      }

      GL11.glEnable(2884);
      switch (style) {
         case 0:
            this.renderBullet(trail);
            break;
         case 1:
         case 3:
         case 5:
         case 7:
         case 8:
         case 9:
         case 11:
         case 14:
         default:
            this.renderBullet(trail);
            break;
         case 2:
            this.renderFlechette();
            break;
         case 4:
            this.renderDart(trail, bullet.getEntityId());
            break;
         case 6:
            this.renderRocket(trail);
            break;
         case 10:
            this.renderGrenade(trail);
            break;
         case 12:
            this.renderOrb(trail);
            break;
         case 13:
            this.renderMeteor(trail);
            break;
         case 15:
            this.renderBlade();
      }

      GL11.glPopMatrix();
   }

   private void renderBullet(int type) {
      GL11.glScaled(0.5, 0.5, 0.5);
      GL11.glRotated(90.0, 0.0, 0.0, 1.0);
      GL11.glRotated(90.0, 0.0, 1.0, 0.0);
      GL11.glShadeModel(7425);
      this.bindTexture(ResourceManager.bullet_rifle_tex);
      ResourceManager.projectiles.renderPart("BulletRifle");
      GL11.glShadeModel(7424);
   }

   private void renderRocket(int type) {
      GL11.glScaled(0.5, 0.5, 0.5);
      GL11.glRotated(90.0, 0.0, 0.0, 1.0);
      GL11.glRotated(90.0, 0.0, 1.0, 0.0);
      GL11.glShadeModel(7425);
      this.bindTexture(ResourceManager.rocket_tex);
      ResourceManager.projectiles.renderPart("Rocket");
      GL11.glShadeModel(7424);
   }

   private void renderGrenade(int type) {
      GL11.glScalef(0.25F, 0.25F, 0.25F);
      GL11.glRotated(90.0, 0.0, 0.0, 1.0);
      GL11.glRotated(90.0, 0.0, 1.0, 0.0);
      GL11.glShadeModel(7425);
      this.bindTexture(ResourceManager.grenade_tex);
      ResourceManager.projectiles.renderPart("Grenade");
      GL11.glShadeModel(7424);
   }

   private void renderOrb(int type) {
      GL11.glEnable(2884);
      GL11.glDisable(2896);
      GL11.glShadeModel(7425);
      GL11.glEnable(3042);
      GL11.glBlendFunc(770, 1);
      GL11.glDepthMask(false);
      switch (type) {
         case 0:
            this.bindTexture(ResourceManager.tom_flame_tex);
            ResourceManager.sphere_uv.renderAll();
            GL11.glScalef(0.3F, 0.3F, 0.3F);
            ResourceManager.sphere_uv.renderAll();
            GL11.glScalef(3.3333333F, 3.3333333F, 3.3333333F);

            for (int i = 0; i < 5; i++) {
               RenderSparks.renderSpark((int)(System.currentTimeMillis() / 100L + 100 * i), 0.0, 0.0, 0.0, 0.5F, 2, 2, 8421631, 16777215);
            }
            break;
         case 1:
            GL11.glScalef(0.5F, 0.5F, 0.5F);
            GL11.glDisable(3553);
            GL11.glColor4f(0.5F, 0.0F, 0.0F, 0.5F);
            ResourceManager.sphere_uv.renderAll();
            GL11.glScalef(0.75F, 0.75F, 0.75F);
            ResourceManager.sphere_uv.renderAll();
            GL11.glScalef(1.3333334F, 1.3333334F, 1.3333334F);
            GL11.glEnable(3553);

            for (int i = 0; i < 3; i++) {
               RenderSparks.renderSpark((int)(System.currentTimeMillis() / 100L + 100 * i), 0.0, 0.0, 0.0, 1.0F, 2, 3, 16711680, 16744576);
            }
      }

      GL11.glDisable(3042);
      GL11.glEnable(2896);
      GL11.glDepthMask(true);
   }

   private void renderMeteor(int type) {
      GL11.glEnable(2884);
      GL11.glDisable(2896);
      switch (type) {
         case 0:
            this.bindTexture(new ResourceLocation("hbm:textures/blocks/block_meteor_molten.png"));
            break;
         case 1:
            this.bindTexture(new ResourceLocation("textures/blocks/obsidian.png"));
      }

      ResourceManager.meteor.renderAll();
      GL11.glEnable(2896);
   }

   private void renderFlechette() {
      GL11.glScaled(0.5, 0.5, 0.5);
      GL11.glRotated(90.0, 0.0, 0.0, 1.0);
      GL11.glRotated(90.0, 0.0, 1.0, 0.0);
      GL11.glShadeModel(7425);
      this.bindTexture(ResourceManager.flechette_tex);
      ResourceManager.projectiles.renderPart("Flechette");
      GL11.glShadeModel(7424);
   }

   private void renderDart(int style, int eID) {
      float red = 1.0F;
      float green = 1.0F;
      float blue = 1.0F;
      switch (style) {
         case 0:
            red = 0.25F;
            green = 0.0F;
            blue = 0.75F;
            break;
         case 1:
            red = 1.0F;
            green = 1.0F;
            blue = 0.0F;
            break;
         case 2:
            red = 1.0F;
            green = 0.0F;
            blue = 0.0F;
         case 3:
         default:
            break;
         case 4:
            red = 0.0F;
            green = 1.0F;
            blue = 0.0F;
      }

      GL11.glPushMatrix();
      GL11.glDisable(3553);
      GL11.glDisable(2884);
      GL11.glDisable(2896);
      GL11.glShadeModel(7425);
      GL11.glEnable(3042);
      GL11.glBlendFunc(770, 1);
      GL11.glDepthMask(false);
      GL11.glScalef(0.25F, 0.125F, 0.125F);
      GL11.glScalef(-1.0F, 1.0F, 1.0F);
      GL11.glScalef(2.0F, 2.0F, 2.0F);
      Tessellator tess = Tessellator.instance;
      tess.startDrawing(4);
      tess.setColorRGBA_F(red, green, blue, 1.0F);
      tess.addVertex(6.0, 0.0, 0.0);
      tess.setColorRGBA_F(red, green, blue, 0.0F);
      tess.addVertex(3.0, -1.0, -1.0);
      tess.addVertex(3.0, 1.0, -1.0);
      tess.draw();
      tess.startDrawing(4);
      tess.setColorRGBA_F(red, green, blue, 0.0F);
      tess.addVertex(3.0, -1.0, 1.0);
      tess.setColorRGBA_F(red, green, blue, 1.0F);
      tess.addVertex(6.0, 0.0, 0.0);
      tess.setColorRGBA_F(red, green, blue, 0.0F);
      tess.addVertex(3.0, 1.0, 1.0);
      tess.draw();
      tess.startDrawing(4);
      tess.setColorRGBA_F(red, green, blue, 0.0F);
      tess.addVertex(3.0, -1.0, -1.0);
      tess.setColorRGBA_F(red, green, blue, 1.0F);
      tess.addVertex(6.0, 0.0, 0.0);
      tess.setColorRGBA_F(red, green, blue, 0.0F);
      tess.addVertex(3.0, -1.0, 1.0);
      tess.draw();
      tess.startDrawing(4);
      tess.setColorRGBA_F(red, green, blue, 1.0F);
      tess.addVertex(6.0, 0.0, 0.0);
      tess.setColorRGBA_F(red, green, blue, 0.0F);
      tess.addVertex(3.0, 1.0, -1.0);
      tess.setColorRGBA_F(red, green, blue, 0.0F);
      tess.addVertex(3.0, 1.0, 1.0);
      tess.draw();
      tess.startDrawing(4);
      tess.setColorRGBA_F(red, green, blue, 1.0F);
      tess.addVertex(6.0, 0.0, 0.0);
      tess.addVertex(4.0, -0.5, -0.5);
      tess.addVertex(4.0, 0.5, -0.5);
      tess.draw();
      tess.startDrawing(4);
      tess.setColorRGBA_F(red, green, blue, 1.0F);
      tess.addVertex(4.0, -0.5, 0.5);
      tess.addVertex(6.0, 0.0, 0.0);
      tess.addVertex(4.0, 0.5, 0.5);
      tess.draw();
      tess.startDrawing(4);
      tess.setColorRGBA_F(red, green, blue, 1.0F);
      tess.addVertex(4.0, -0.5, -0.5);
      tess.addVertex(6.0, 0.0, 0.0);
      tess.addVertex(4.0, -0.5, 0.5);
      tess.draw();
      tess.startDrawing(4);
      tess.setColorRGBA_F(red, green, blue, 1.0F);
      tess.addVertex(6.0, 0.0, 0.0);
      tess.addVertex(4.0, 0.5, -0.5);
      tess.addVertex(4.0, 0.5, 0.5);
      tess.draw();
      tess.startDrawingQuads();
      tess.setColorRGBA_F(red, green, blue, 1.0F);
      tess.addVertex(4.0, 0.5, -0.5);
      tess.addVertex(4.0, 0.5, 0.5);
      tess.setColorRGBA_F(red, green, blue, 0.0F);
      tess.addVertex(0.0, 0.5, 0.5);
      tess.addVertex(0.0, 0.5, -0.5);
      tess.draw();
      tess.startDrawingQuads();
      tess.setColorRGBA_F(red, green, blue, 1.0F);
      tess.addVertex(4.0, -0.5, -0.5);
      tess.addVertex(4.0, -0.5, 0.5);
      tess.setColorRGBA_F(red, green, blue, 0.0F);
      tess.addVertex(0.0, -0.5, 0.5);
      tess.addVertex(0.0, -0.5, -0.5);
      tess.draw();
      tess.startDrawingQuads();
      tess.setColorRGBA_F(red, green, blue, 1.0F);
      tess.addVertex(4.0, -0.5, 0.5);
      tess.addVertex(4.0, 0.5, 0.5);
      tess.setColorRGBA_F(red, green, blue, 0.0F);
      tess.addVertex(0.0, 0.5, 0.5);
      tess.addVertex(0.0, -0.5, 0.5);
      tess.draw();
      tess.startDrawingQuads();
      tess.setColorRGBA_F(red, green, blue, 1.0F);
      tess.addVertex(4.0, -0.5, -0.5);
      tess.addVertex(4.0, 0.5, -0.5);
      tess.setColorRGBA_F(red, green, blue, 0.0F);
      tess.addVertex(0.0, 0.5, -0.5);
      tess.addVertex(0.0, -0.5, -0.5);
      tess.draw();
      GL11.glEnable(3553);
      GL11.glDisable(3042);
      GL11.glEnable(2896);
      GL11.glEnable(2884);
      GL11.glDepthMask(true);
      GL11.glPopMatrix();
   }

   private void renderBlade() {
      GL11.glPushMatrix();
      EntityItem dummy = new EntityItem(Minecraft.getMinecraft().theWorld, 0.0, 0.0, 0.0, new ItemStack(ModItems.blade_titanium));
      dummy.getEntityItem().stackSize = 1;
      dummy.hoverStart = 0.0F;
      GL11.glRotated(90.0, 0.0, 0.0, 1.0);
      GL11.glTranslated(0.0, 0.5, 0.0);
      GL11.glRotated(System.currentTimeMillis() % 360L, 1.0, 0.0, 0.0);
      GL11.glTranslated(0.0, -0.5, 0.0);
      GL11.glRotated(90.0, 0.0, 1.0, 0.0);
      GL11.glScaled(1.0, 2.0, 1.0);
      RenderItem.renderInFrame = true;
      RenderManager.instance.renderEntityWithPosYaw(dummy, 0.0, 0.0, 0.0, 0.0F, 0.0F);
      RenderItem.renderInFrame = false;
      GL11.glPopMatrix();
   }

   protected ResourceLocation getEntityTexture(Entity p_110775_1_) {
      return new ResourceLocation("hbm:textures/models/bullet.png");
   }
}

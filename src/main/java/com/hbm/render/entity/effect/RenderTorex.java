package com.hbm.render.entity.effect;

import com.hbm.entity.effect.EntityNukeTorex;
import com.hbm.main.MainRegistry;
import com.hbm.main.ModEventHandlerClient;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Random;
import net.minecraft.client.renderer.ActiveRenderInfo;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Vec3;
import org.lwjgl.opengl.GL11;

public class RenderTorex extends Render {
   private static final ResourceLocation cloudlet = new ResourceLocation("hbm:textures/particle/particle_base.png");
   private static final ResourceLocation flash = new ResourceLocation("hbm:textures/particle/flare.png");
   private Comparator cloudSorter = new Comparator() {
      @Override
      public int compare(Object arg0, Object arg1) {
         EntityNukeTorex.Cloudlet first = (EntityNukeTorex.Cloudlet)arg0;
         EntityNukeTorex.Cloudlet second = (EntityNukeTorex.Cloudlet)arg1;
         EntityPlayer player = MainRegistry.proxy.me();
         double dist1 = player.getDistanceSq(first.posX, first.posY, first.posZ);
         double dist2 = player.getDistanceSq(second.posX, second.posY, second.posZ);
         return dist1 > dist2 ? -1 : (dist1 == dist2 ? 0 : 1);
      }
   };

   public void doRender(Entity entity, double x, double y, double z, float f0, float interp) {
      GL11.glPushMatrix();
      GL11.glTranslated(x, y, z);
      boolean fog = GL11.glIsEnabled(2912);
      if (fog) {
         GL11.glDisable(2912);
      }

      EntityNukeTorex cloud = (EntityNukeTorex)entity;
      this.cloudletWrapper(cloud, interp);
      if (cloud.ticksExisted < 101) {
         this.flashWrapper(cloud, interp);
      }

      if (cloud.ticksExisted < 10 && System.currentTimeMillis() - ModEventHandlerClient.flashTimestamp > 1000L) {
         ModEventHandlerClient.flashTimestamp = System.currentTimeMillis();
      }

      if (cloud.didPlaySound && !cloud.didShake && System.currentTimeMillis() - ModEventHandlerClient.shakeTimestamp > 1000L) {
         ModEventHandlerClient.shakeTimestamp = System.currentTimeMillis();
         cloud.didShake = true;
         EntityPlayer player = MainRegistry.proxy.me();
         player.hurtTime = 15;
         player.maxHurtTime = 15;
         player.attackedAtYaw = 0.0F;
      }

      if (fog) {
         GL11.glEnable(2912);
      }

      GL11.glPopMatrix();
   }

   private void cloudletWrapper(EntityNukeTorex cloud, float interp) {
      GL11.glPushMatrix();
      GL11.glEnable(3042);
      OpenGlHelper.glBlendFunc(770, 771, 1, 0);
      GL11.glAlphaFunc(516, 0.0F);
      GL11.glDisable(3008);
      GL11.glDepthMask(false);
      RenderHelper.disableStandardItemLighting();
      this.bindTexture(RenderTorex.cloudlet);
      Tessellator tess = Tessellator.instance;
      tess.startDrawingQuads();
      ArrayList<EntityNukeTorex.Cloudlet> cloudlets = new ArrayList<>(cloud.cloudlets);
      cloudlets.sort(this.cloudSorter);

      for (EntityNukeTorex.Cloudlet cloudlet : cloudlets) {
         Vec3 vec = cloudlet.getInterpPos(interp);
         double x = vec.xCoord - cloud.posX;
         double y = vec.yCoord - cloud.posY;
         double z = vec.zCoord - cloud.posZ;
         this.tessellateCloudlet(tess, x, y, z, cloudlet, interp);
      }

      tess.draw();
      GL11.glDepthMask(true);
      GL11.glEnable(3008);
      RenderHelper.enableStandardItemLighting();
      GL11.glAlphaFunc(516, 0.1F);
      GL11.glDisable(3042);
      GL11.glPopMatrix();
   }

   private void flashWrapper(EntityNukeTorex cloud, float interp) {
      GL11.glPushMatrix();
      GL11.glEnable(3042);
      GL11.glBlendFunc(770, 1);
      GL11.glAlphaFunc(516, 0.0F);
      GL11.glDisable(3008);
      GL11.glDepthMask(false);
      RenderHelper.disableStandardItemLighting();
      this.bindTexture(flash);
      Tessellator tess = Tessellator.instance;
      tess.startDrawingQuads();
      double age = Math.min(cloud.ticksExisted + interp, 100.0F);
      float alpha = (float)((100.0 - age) / 100.0);
      Random rand = new Random(cloud.getEntityId());

      for (int i = 0; i < 3; i++) {
         float x = (float)(rand.nextGaussian() * 0.5 * cloud.rollerSize);
         float y = (float)(rand.nextGaussian() * 0.5 * cloud.rollerSize);
         float z = (float)(rand.nextGaussian() * 0.5 * cloud.rollerSize);
         this.tessellateFlash(tess, x, y + cloud.coreHeight, z, (float)(25.0 * cloud.rollerSize), alpha, interp);
      }

      tess.draw();
      GL11.glDepthMask(true);
      GL11.glEnable(3008);
      RenderHelper.enableStandardItemLighting();
      GL11.glAlphaFunc(516, 0.1F);
      GL11.glDisable(3042);
      GL11.glPopMatrix();
   }

   private void tessellateCloudlet(Tessellator tess, double posX, double posY, double posZ, EntityNukeTorex.Cloudlet cloud, float interp) {
      float alpha = cloud.getAlpha();
      float scale = cloud.getScale();
      float f1 = ActiveRenderInfo.rotationX;
      float f2 = ActiveRenderInfo.rotationZ;
      float f3 = ActiveRenderInfo.rotationYZ;
      float f4 = ActiveRenderInfo.rotationXY;
      float f5 = ActiveRenderInfo.rotationXZ;
      float brightness = cloud.type == EntityNukeTorex.TorexType.CONDENSATION ? 0.9F : 0.75F * cloud.colorMod;
      Vec3 color = cloud.getInterpColor(interp);
      tess.setColorRGBA_F((float)color.xCoord * brightness, (float)color.yCoord * brightness, (float)color.zCoord * brightness, alpha);
      tess.addVertexWithUV(posX - f1 * scale - f3 * scale, posY - f5 * scale, posZ - f2 * scale - f4 * scale, 1.0, 1.0);
      tess.addVertexWithUV(posX - f1 * scale + f3 * scale, posY + f5 * scale, posZ - f2 * scale + f4 * scale, 1.0, 0.0);
      tess.addVertexWithUV(posX + f1 * scale + f3 * scale, posY + f5 * scale, posZ + f2 * scale + f4 * scale, 0.0, 0.0);
      tess.addVertexWithUV(posX + f1 * scale - f3 * scale, posY - f5 * scale, posZ + f2 * scale - f4 * scale, 0.0, 1.0);
   }

   private void tessellateFlash(Tessellator tess, double posX, double posY, double posZ, float scale, float alpha, float interp) {
      float f1 = ActiveRenderInfo.rotationX;
      float f2 = ActiveRenderInfo.rotationZ;
      float f3 = ActiveRenderInfo.rotationYZ;
      float f4 = ActiveRenderInfo.rotationXY;
      float f5 = ActiveRenderInfo.rotationXZ;
      tess.setColorRGBA_F(1.0F, 1.0F, 1.0F, alpha);
      tess.addVertexWithUV(posX - f1 * scale - f3 * scale, posY - f5 * scale, posZ - f2 * scale - f4 * scale, 1.0, 1.0);
      tess.addVertexWithUV(posX - f1 * scale + f3 * scale, posY + f5 * scale, posZ - f2 * scale + f4 * scale, 1.0, 0.0);
      tess.addVertexWithUV(posX + f1 * scale + f3 * scale, posY + f5 * scale, posZ + f2 * scale + f4 * scale, 0.0, 0.0);
      tess.addVertexWithUV(posX + f1 * scale - f3 * scale, posY - f5 * scale, posZ + f2 * scale - f4 * scale, 0.0, 1.0);
   }

   protected ResourceLocation getEntityTexture(Entity p_110775_1_) {
      return null;
   }
}

package com.hbm.render.util;

import com.hbm.util.Clock;
import com.hbm.util.fauxpointtwelve.BlockPos;
import com.hbm.wiaj.WorldInAJar;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map.Entry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.entity.RendererLivingEntity;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.boss.IBossDisplayData;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.item.EntityXPOrb;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.Vec3;
import org.lwjgl.opengl.GL11;

public class RenderOverhead {
   public static final HashMap<BlockPos, RenderOverhead.Marker> queuedMarkers = new HashMap<>();
   private static final HashMap<BlockPos, RenderOverhead.Marker> markers = new HashMap<>();
   private static WorldInAJar actionPreviewWorld;
   private static int offsetX;
   private static int offsetY;
   private static int offsetZ;
   private static boolean actionPreviewSuccess;
   private static boolean clearPreview;

   public static void renderTag(EntityLivingBase living, double x, double y, double z, RendererLivingEntity renderer, String name, boolean depthTest) {
      EntityPlayer thePlayer = Minecraft.getMinecraft().thePlayer;
      GL11.glAlphaFunc(516, 0.1F);
      if (shouldRenderTag(living)) {
         double distSq = living.getDistanceSqToEntity(thePlayer);
         float range = living.isSneaking() ? RendererLivingEntity.NAME_TAG_RANGE_SNEAK : RendererLivingEntity.NAME_TAG_RANGE;
         if (distSq < range * range) {
            drawTagAware(living, x, y, z, name, depthTest);
         }
      }
   }

   public static boolean shouldRenderTag(EntityLivingBase p_110813_1_) {
      return Minecraft.isGuiEnabled()
         && p_110813_1_ != RenderManager.instance.livingPlayer
         && !p_110813_1_.isInvisibleToPlayer(Minecraft.getMinecraft().thePlayer)
         && p_110813_1_.riddenByEntity == null;
   }

   public static void drawTagAware(EntityLivingBase entity, double x, double y, double z, String string, boolean depthTest) {
      if (entity.isPlayerSleeping()) {
         drawTag(entity, string, x, y - 1.5, z, 64, depthTest);
      } else {
         drawTag(entity, string, x, y, z, 64, depthTest);
      }
   }

   public static void drawTag(Entity entity, String name, double x, double y, double z, int dist, boolean depthTest) {
      drawTag(entity.height + 0.75F, entity.getDistanceSqToEntity(RenderManager.instance.livingPlayer), name, x, y, z, dist, depthTest, -1, 553648127);
   }

   public static void drawTag(float offset, double distsq, String name, double x, double y, double z, int dist, boolean depthTest, int color, int shadowColor) {
      if (distsq <= dist * dist) {
         FontRenderer fontrenderer = Minecraft.getMinecraft().fontRenderer;
         float f = 1.6F;
         float scale = 0.016666668F * f;
         GL11.glPushMatrix();
         GL11.glTranslatef((float)x + 0.0F, (float)y + offset, (float)z);
         GL11.glNormal3f(0.0F, 1.0F, 0.0F);
         GL11.glRotatef(-RenderManager.instance.playerViewY, 0.0F, 1.0F, 0.0F);
         GL11.glRotatef(RenderManager.instance.playerViewX, 1.0F, 0.0F, 0.0F);
         GL11.glScalef(-scale, -scale, scale);
         GL11.glDisable(2896);
         GL11.glDepthMask(false);
         if (depthTest) {
            GL11.glDisable(2929);
         }

         GL11.glEnable(3042);
         OpenGlHelper.glBlendFunc(770, 771, 1, 0);
         Tessellator tessellator = Tessellator.instance;
         byte heightOffset = 0;
         if (name.equals("deadmau5")) {
            heightOffset = -10;
         }

         GL11.glDisable(3553);
         tessellator.startDrawingQuads();
         int center = fontrenderer.getStringWidth(name) / 2;
         tessellator.setColorRGBA_F(0.0F, 0.0F, 0.0F, 0.25F);
         tessellator.addVertex(-center - 1, -1 + heightOffset, 0.0);
         tessellator.addVertex(-center - 1, 8 + heightOffset, 0.0);
         tessellator.addVertex(center + 1, 8 + heightOffset, 0.0);
         tessellator.addVertex(center + 1, -1 + heightOffset, 0.0);
         tessellator.draw();
         GL11.glEnable(3553);
         fontrenderer.drawString(name, -fontrenderer.getStringWidth(name) / 2, heightOffset, shadowColor);
         GL11.glEnable(2929);
         GL11.glDepthMask(true);
         fontrenderer.drawString(name, -fontrenderer.getStringWidth(name) / 2, heightOffset, color);
         GL11.glEnable(2896);
         GL11.glDisable(3042);
         GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
         GL11.glPopMatrix();
      }
   }

   public static void renderThermalSight(float partialTicks) {
      EntityPlayer player = Minecraft.getMinecraft().thePlayer;
      double x = player.prevPosX + (player.posX - player.prevPosX) * partialTicks;
      double y = player.prevPosY + (player.posY - player.prevPosY) * partialTicks;
      double z = player.prevPosZ + (player.posZ - player.prevPosZ) * partialTicks;
      GL11.glPushMatrix();
      GL11.glDisable(2903);
      GL11.glDisable(3553);
      GL11.glDisable(2896);
      GL11.glEnable(2832);
      GL11.glEnable(3042);
      GL11.glDisable(2929);
      GL11.glBlendFunc(770, 771);
      Tessellator tess = Tessellator.instance;
      tess.startDrawing(1);

      for (Object o : player.worldObj.loadedEntityList) {
         Entity ent = (Entity)o;
         if (ent != player && !(ent.getDistanceSqToEntity(player) > 4096.0)) {
            if (ent instanceof IBossDisplayData) {
               tess.setColorOpaque_F(1.0F, 0.5F, 0.0F);
            } else if (ent instanceof IMob) {
               tess.setColorOpaque_F(1.0F, 0.0F, 0.0F);
            } else if (ent instanceof EntityPlayer) {
               tess.setColorOpaque_F(1.0F, 0.0F, 1.0F);
            } else if (ent instanceof EntityLiving) {
               tess.setColorOpaque_F(0.0F, 1.0F, 0.0F);
            } else if (ent instanceof EntityItem) {
               tess.setColorOpaque_F(1.0F, 1.0F, 0.5F);
            } else {
               if (!(ent instanceof EntityXPOrb)) {
                  continue;
               }

               if (player.ticksExisted % 10 < 5) {
                  tess.setColorOpaque_F(1.0F, 1.0F, 0.5F);
               } else {
                  tess.setColorOpaque_F(0.5F, 1.0F, 0.5F);
               }
            }

            if (ent instanceof EntityLivingBase && ((EntityLivingBase)ent).getHealth() <= 0.0F) {
               tess.setColorOpaque_F(0.0F, 0.0F, 0.0F);
            }

            AxisAlignedBB bb = ent.boundingBox;
            tess.addVertex(bb.minX - x, bb.maxY - y, bb.minZ - z);
            tess.addVertex(bb.minX - x, bb.minY - y, bb.minZ - z);
            tess.addVertex(bb.minX - x, bb.maxY - y, bb.minZ - z);
            tess.addVertex(bb.maxX - x, bb.maxY - y, bb.minZ - z);
            tess.addVertex(bb.maxX - x, bb.maxY - y, bb.minZ - z);
            tess.addVertex(bb.maxX - x, bb.minY - y, bb.minZ - z);
            tess.addVertex(bb.minX - x, bb.minY - y, bb.minZ - z);
            tess.addVertex(bb.maxX - x, bb.minY - y, bb.minZ - z);
            tess.addVertex(bb.maxX - x, bb.minY - y, bb.minZ - z);
            tess.addVertex(bb.maxX - x, bb.minY - y, bb.maxZ - z);
            tess.addVertex(bb.maxX - x, bb.maxY - y, bb.maxZ - z);
            tess.addVertex(bb.maxX - x, bb.maxY - y, bb.minZ - z);
            tess.addVertex(bb.maxX - x, bb.maxY - y, bb.maxZ - z);
            tess.addVertex(bb.maxX - x, bb.minY - y, bb.maxZ - z);
            tess.addVertex(bb.minX - x, bb.maxY - y, bb.minZ - z);
            tess.addVertex(bb.minX - x, bb.maxY - y, bb.maxZ - z);
            tess.addVertex(bb.minX - x, bb.maxY - y, bb.maxZ - z);
            tess.addVertex(bb.minX - x, bb.minY - y, bb.maxZ - z);
            tess.addVertex(bb.minX - x, bb.maxY - y, bb.maxZ - z);
            tess.addVertex(bb.maxX - x, bb.maxY - y, bb.maxZ - z);
            tess.addVertex(bb.minX - x, bb.minY - y, bb.maxZ - z);
            tess.addVertex(bb.maxX - x, bb.minY - y, bb.maxZ - z);
            tess.addVertex(bb.minX - x, bb.minY - y, bb.minZ - z);
            tess.addVertex(bb.minX - x, bb.minY - y, bb.maxZ - z);
         }
      }

      tess.draw();
      tess.setColorOpaque_F(1.0F, 1.0F, 1.0F);
      GL11.glEnable(2903);
      GL11.glEnable(3553);
      GL11.glDisable(2832);
      GL11.glDisable(3042);
      GL11.glEnable(2929);
      GL11.glPopMatrix();
   }

   public static void renderMarkers(float partialTicks) {
      markers.putAll(queuedMarkers);
      queuedMarkers.clear();
      if (!markers.isEmpty()) {
         EntityPlayer player = Minecraft.getMinecraft().thePlayer;
         double x = player.prevPosX + (player.posX - player.prevPosX) * partialTicks;
         double y = player.prevPosY + (player.posY - player.prevPosY) * partialTicks;
         double z = player.prevPosZ + (player.posZ - player.prevPosZ) * partialTicks;
         GL11.glPushMatrix();
         GL11.glDisable(2903);
         GL11.glDisable(3553);
         GL11.glDisable(2896);
         GL11.glEnable(2832);
         GL11.glEnable(3042);
         GL11.glDisable(2929);
         GL11.glBlendFunc(770, 771);
         Tessellator tess = Tessellator.instance;
         tess.startDrawing(1);
         Iterator<Entry<BlockPos, RenderOverhead.Marker>> it = markers.entrySet().iterator();
         List<Entry<BlockPos, RenderOverhead.Marker>> tagList = new ArrayList<>();

         while (it.hasNext()) {
            Entry<BlockPos, RenderOverhead.Marker> entry = it.next();
            BlockPos pos = entry.getKey();
            RenderOverhead.Marker marker = entry.getValue();
            int pX = pos.getX();
            int pY = pos.getY();
            int pZ = pos.getZ();
            double minX = marker.minX;
            double minY = marker.minY;
            double minZ = marker.minZ;
            double maxX = marker.maxX;
            double maxY = marker.maxY;
            double maxZ = marker.maxZ;
            tess.setColorOpaque_I(marker.color);
            tess.addVertex(pX + minX - x, pY + maxY - y, pZ + minZ - z);
            tess.addVertex(pX + minX - x, pY + minY - y, pZ + minZ - z);
            tess.addVertex(pX + minX - x, pY + maxY - y, pZ + minZ - z);
            tess.addVertex(pX + maxX - x, pY + maxY - y, pZ + minZ - z);
            tess.addVertex(pX + maxX - x, pY + maxY - y, pZ + minZ - z);
            tess.addVertex(pX + maxX - x, pY + minY - y, pZ + minZ - z);
            tess.addVertex(pX + minX - x, pY + minY - y, pZ + minZ - z);
            tess.addVertex(pX + maxX - x, pY + minY - y, pZ + minZ - z);
            tess.addVertex(pX + maxX - x, pY + minY - y, pZ + minZ - z);
            tess.addVertex(pX + maxX - x, pY + minY - y, pZ + maxZ - z);
            tess.addVertex(pX + maxX - x, pY + maxY - y, pZ + maxZ - z);
            tess.addVertex(pX + maxX - x, pY + maxY - y, pZ + minZ - z);
            tess.addVertex(pX + maxX - x, pY + maxY - y, pZ + maxZ - z);
            tess.addVertex(pX + maxX - x, pY + minY - y, pZ + maxZ - z);
            tess.addVertex(pX + minX - x, pY + maxY - y, pZ + minZ - z);
            tess.addVertex(pX + minX - x, pY + maxY - y, pZ + maxZ - z);
            tess.addVertex(pX + minX - x, pY + maxY - y, pZ + maxZ - z);
            tess.addVertex(pX + minX - x, pY + minY - y, pZ + maxZ - z);
            tess.addVertex(pX + minX - x, pY + maxY - y, pZ + maxZ - z);
            tess.addVertex(pX + maxX - x, pY + maxY - y, pZ + maxZ - z);
            tess.addVertex(pX + minX - x, pY + minY - y, pZ + maxZ - z);
            tess.addVertex(pX + maxX - x, pY + minY - y, pZ + maxZ - z);
            tess.addVertex(pX + minX - x, pY + minY - y, pZ + minZ - z);
            tess.addVertex(pX + minX - x, pY + minY - y, pZ + maxZ - z);
            tagList.add(entry);
            if (marker.expire > 0L && Clock.get_ms() > marker.expire) {
               it.remove();
            } else if (marker.maxDist > 0.0) {
               double aX = pX + (maxX - minX) / 2.0;
               double aY = pY + (maxY - minY) / 2.0;
               double aZ = pZ + (maxZ - minZ) / 2.0;
               Vec3 vec = Vec3.createVectorHelper(x - aX, y - aY, z - aZ);
               if (vec.lengthVector() > marker.maxDist) {
                  it.remove();
               }
            }
         }

         tess.draw();
         tess.setColorOpaque_F(1.0F, 1.0F, 1.0F);
         GL11.glEnable(2903);
         GL11.glEnable(3553);
         GL11.glDisable(2832);
         GL11.glDisable(3042);
         GL11.glEnable(2929);

         for (Entry<BlockPos, RenderOverhead.Marker> entry : tagList) {
            BlockPos pos = entry.getKey();
            RenderOverhead.Marker marker = entry.getValue();
            int pX = pos.getX();
            int pY = pos.getY();
            int pZ = pos.getZ();
            double minX = marker.minX;
            double minY = marker.minY;
            double minZ = marker.minZ;
            double maxX = marker.maxX;
            double maxY = marker.maxY;
            double maxZ = marker.maxZ;
            double aX = pX + (maxX - minX) / 2.0;
            double aY = pY + (maxY - minY) / 2.0;
            double aZ = pZ + (maxZ - minZ) / 2.0;
            Vec3 vec = Vec3.createVectorHelper(aX - x, aY - y, aZ - z);
            double len = vec.xCoord * vec.xCoord + vec.yCoord * vec.yCoord + vec.zCoord * vec.zCoord;
            double sqrt = Math.sqrt(len);
            double mult = Math.min(sqrt, 16.0);
            vec.xCoord *= mult / sqrt;
            vec.yCoord *= mult / sqrt;
            vec.zCoord *= mult / sqrt;
            Vec3 look = player.getLookVec();
            Vec3 diff = vec.normalize();
            String label = marker.label;
            if (label == null) {
               label = "";
            }

            if (Math.abs(look.xCoord - diff.xCoord) + Math.abs(look.yCoord - diff.yCoord) + Math.abs(look.zCoord - diff.zCoord) < 0.15) {
               label = label + (!label.isEmpty() ? " " : "") + (int)sqrt + "m";
            }

            if (!label.isEmpty()) {
               drawTag(1.0F, len, label, vec.xCoord, vec.yCoord, vec.zCoord, 100, true, marker.color, marker.color);
            }
         }

         GL11.glPopMatrix();
      }
   }

   public static void setActionPreview(WorldInAJar wiaj, int x, int y, int z, boolean canAction) {
      actionPreviewWorld = wiaj;
      offsetX = x;
      offsetY = y;
      offsetZ = z;
      actionPreviewSuccess = canAction;
   }

   public static void clearActionPreview() {
      clearPreview = true;
   }

   public static void renderActionPreview(float partialTicks) {
      if (clearPreview) {
         actionPreviewWorld = null;
         clearPreview = false;
      }

      if (actionPreviewWorld != null) {
         RenderBlocks renderer = new RenderBlocks(actionPreviewWorld);
         renderer.enableAO = true;
         actionPreviewWorld.lightlevel = 15;
         RenderHelper.disableStandardItemLighting();
         GL11.glDisable(3042);
         GL11.glPushMatrix();
         EntityPlayer player = Minecraft.getMinecraft().thePlayer;
         double x = player.prevPosX + (player.posX - player.prevPosX) * partialTicks;
         double y = player.prevPosY + (player.posY - player.prevPosY) * partialTicks;
         double z = player.prevPosZ + (player.posZ - player.prevPosZ) * partialTicks;
         GL11.glTranslated(offsetX - x, offsetY - y, offsetZ - z);
         Minecraft.getMinecraft().getTextureManager().bindTexture(TextureMap.locationBlocksTexture);
         GL11.glShadeModel(7425);
         Tessellator.instance.startDrawingQuads();
         Tessellator.instance.disableColor();
         if (actionPreviewSuccess) {
            GL11.glColor3f(0.0F, 1.0F, 1.0F);
         } else {
            GL11.glColor3f(1.0F, 0.0F, 0.0F);
         }

         for (int ix = 0; ix < actionPreviewWorld.sizeX; ix++) {
            for (int iy = 0; iy < actionPreviewWorld.sizeY; iy++) {
               for (int iz = 0; iz < actionPreviewWorld.sizeZ; iz++) {
                  try {
                     renderer.renderBlockByRenderType(actionPreviewWorld.getBlock(ix, iy, iz), ix, iy, iz);
                  } catch (Exception var13) {
                  }
               }
            }
         }

         Tessellator.instance.draw();
         GL11.glShadeModel(7424);
         GL11.glPopMatrix();
      }
   }

   public static class Marker {
      double minX = 0.0;
      double minY = 0.0;
      double minZ = 0.0;
      double maxX = 1.0;
      double maxY = 1.0;
      double maxZ = 1.0;
      int color;
      String label;
      long expire;
      double maxDist;

      public Marker(int color) {
         this.color = color;
      }

      public RenderOverhead.Marker setExpire(long expire) {
         this.expire = expire;
         return this;
      }

      public RenderOverhead.Marker setDist(double maxDist) {
         this.maxDist = maxDist;
         return this;
      }

      public RenderOverhead.Marker withLabel(String label) {
         this.label = label;
         return this;
      }
   }
}

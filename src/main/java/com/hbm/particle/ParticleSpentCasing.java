package com.hbm.particle;

import com.hbm.main.MainRegistry;
import com.hbm.main.ResourceManager;
import com.hbm.util.BobMathUtil;
import com.hbm.util.Tuple;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.EntityFX;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import org.lwjgl.opengl.GL11;

@SideOnly(Side.CLIENT)
public class ParticleSpentCasing extends EntityFX {
   public static final Random rand = new Random();
   private static float dScale = 0.05F;
   private static float smokeJitter = 0.001F;
   private int maxSmokeGen = 120;
   private double smokeLift = 0.5;
   private int nodeLife = 30;
   private final List<Tuple.Pair<Vec3, Double>> smokeNodes = new ArrayList<>();
   private final TextureManager textureManager;
   private final SpentCasing config;
   private boolean isSmoking;
   private float momentumPitch;
   private float momentumYaw;
   private boolean setupDeltas = false;
   private double prevRenderX;
   private double prevRenderY;
   private double prevRenderZ;

   public ParticleSpentCasing(
      TextureManager textureManager,
      World world,
      double x,
      double y,
      double z,
      double mx,
      double my,
      double mz,
      float momentumPitch,
      float momentumYaw,
      SpentCasing config,
      boolean smoking,
      int smokeLife,
      double smokeLift,
      int nodeLife
   ) {
      super(world, x, y, z, 0.0, 0.0, 0.0);
      this.textureManager = textureManager;
      this.momentumPitch = momentumPitch;
      this.momentumYaw = momentumYaw;
      this.config = config;
      this.particleMaxAge = config.getMaxAge();
      this.setSize(2.0F * dScale * Math.max(config.getScaleX(), config.getScaleZ()), dScale * config.getScaleY());
      this.yOffset = this.height / 2.0F;
      this.isSmoking = smoking;
      this.maxSmokeGen = smokeLife;
      this.smokeLift = smokeLift;
      this.nodeLife = nodeLife;
      this.prevPosX = x;
      this.prevPosY = y;
      this.prevPosZ = z;
      this.motionX = mx;
      this.motionY = my;
      this.motionZ = mz;
      this.setPosition(x, y, z);
      this.particleGravity = 1.0F;
   }

   public int getFXLayer() {
      return 3;
   }

   public void onUpdate() {
      this.prevPosX = this.posX;
      this.prevPosY = this.posY;
      this.prevPosZ = this.posZ;
      if (this.particleAge++ >= this.particleMaxAge) {
         this.setDead();
      }

      this.motionY = this.motionY - 0.04 * this.particleGravity;
      this.moveEntity(this.motionX, this.motionY, this.motionZ);
      this.motionX *= 0.98;
      this.motionY *= 0.98;
      this.motionZ *= 0.98;
      if (this.onGround) {
         this.motionX *= 0.7;
         this.motionZ *= 0.7;
         this.rotationPitch = (float)Math.floor(this.rotationPitch / 180.0F + 0.5F) * 180.0F;
         this.momentumYaw *= 0.7F;
         this.onGround = false;
      }

      if (this.particleAge > this.maxSmokeGen && !this.smokeNodes.isEmpty()) {
         this.smokeNodes.clear();
      }

      if (this.isSmoking && this.particleAge <= this.maxSmokeGen) {
         for (Tuple.Pair<Vec3, Double> pair : this.smokeNodes) {
            Vec3 node = pair.getKey();
            node.xCoord = node.xCoord + rand.nextGaussian() * smokeJitter;
            node.zCoord = node.zCoord + rand.nextGaussian() * smokeJitter;
            node.yCoord = node.yCoord + this.smokeLift * dScale;
            pair.value = Math.max(0.0, pair.value - 1.0 / this.nodeLife);
         }

         if (this.particleAge < this.maxSmokeGen || this.inWater) {
            this.smokeNodes.add(new Tuple.Pair<>(Vec3.createVectorHelper(0.0, 0.0, 0.0), this.smokeNodes.isEmpty() ? 0.0 : 1.0));
         }
      }

      this.prevRotationPitch = this.rotationPitch;
      this.prevRotationYaw = this.rotationYaw;
      this.rotationPitch = this.rotationPitch + this.momentumPitch;
      this.rotationYaw = this.rotationYaw + this.momentumYaw;
      if (Math.abs(this.prevRotationPitch - this.rotationPitch) > 180.0F) {
         if (this.prevRotationPitch < this.rotationPitch) {
            this.prevRotationPitch += 360.0F;
         }

         if (this.prevRotationPitch > this.rotationPitch) {
            this.prevRotationPitch -= 360.0F;
         }
      }

      if (Math.abs(this.prevRotationYaw - this.rotationYaw) > 180.0F) {
         if (this.prevRotationYaw < this.rotationYaw) {
            this.prevRotationYaw += 360.0F;
         }

         if (this.prevRotationYaw > this.rotationYaw) {
            this.prevRotationYaw -= 360.0F;
         }
      }
   }

   public void moveEntity(double motionX, double motionY, double motionZ) {
      this.worldObj.theProfiler.startSection("move");
      this.ySize *= 0.4F;
      if (this.isInWeb) {
         this.isInWeb = false;
         motionX *= 0.25;
         motionY *= 0.05;
         motionZ *= 0.25;
         this.motionX = 0.0;
         this.motionY = 0.0;
         this.motionZ = 0.0;
      }

      double initMoX = motionX;
      double initMoY = motionY;
      double initMoZ = motionZ;
      List list = this.worldObj.getCollidingBoundingBoxes(this, this.boundingBox.addCoord(motionX, motionY, motionZ));

      for (int i = 0; i < list.size(); i++) {
         motionY = ((AxisAlignedBB)list.get(i)).calculateYOffset(this.boundingBox, motionY);
      }

      this.boundingBox.offset(0.0, motionY, 0.0);

      for (int j = 0; j < list.size(); j++) {
         motionX = ((AxisAlignedBB)list.get(j)).calculateXOffset(this.boundingBox, motionX);
      }

      this.boundingBox.offset(motionX, 0.0, 0.0);

      for (int var18 = 0; var18 < list.size(); var18++) {
         motionZ = ((AxisAlignedBB)list.get(var18)).calculateZOffset(this.boundingBox, motionZ);
      }

      this.boundingBox.offset(0.0, 0.0, motionZ);
      this.worldObj.theProfiler.endSection();
      this.worldObj.theProfiler.startSection("rest");
      this.posX = (this.boundingBox.minX + this.boundingBox.maxX) / 2.0;
      this.posY = this.boundingBox.minY + this.yOffset - this.ySize;
      this.posZ = (this.boundingBox.minZ + this.boundingBox.maxZ) / 2.0;
      this.isCollidedHorizontally = initMoX != motionX || initMoZ != motionZ;
      this.isCollidedVertically = initMoY != motionY;
      this.onGround = initMoY != motionY && initMoY < 0.0;
      this.isCollided = this.isCollidedHorizontally || this.isCollidedVertically;
      this.updateFallState(motionY, this.onGround);
      if (initMoX != motionX) {
         this.motionX *= -0.25;
         if (Math.abs(this.momentumYaw) > 1.0E-7) {
            this.momentumYaw *= -0.75F;
         } else {
            this.momentumYaw = (float)rand.nextGaussian() * 10.0F * this.config.getBounceYaw();
         }
      }

      if (initMoY != motionY) {
         this.motionY *= -0.5;
         boolean rotFromSpeed = Math.abs(this.motionY) > 0.04;
         if (rotFromSpeed || Math.abs(this.momentumPitch) > 1.0E-7) {
            this.momentumPitch *= -0.75F;
            if (rotFromSpeed) {
               float mult = (float)BobMathUtil.safeClamp(initMoY / 0.2F, -1.0, 1.0);
               this.momentumPitch = (float)(this.momentumPitch + rand.nextGaussian() * 10.0 * this.config.getBouncePitch() * mult);
               this.momentumYaw = this.momentumYaw + (float)rand.nextGaussian() * 10.0F * this.config.getBounceYaw() * mult;
            }
         }
      }

      if (initMoZ != motionZ) {
         this.motionZ *= -0.25;
         if (Math.abs(this.momentumYaw) > 1.0E-7) {
            this.momentumYaw *= -0.75F;
         } else {
            this.momentumYaw = (float)rand.nextGaussian() * 10.0F * this.config.getBounceYaw();
         }
      }

      if (this.config.getSound() != null && this.isCollidedVertically && Math.abs(initMoY) >= 0.2) {
         MainRegistry.proxy
            .playSoundClient(
               this.posX,
               this.posY,
               this.posZ,
               this.config.getSound(),
               "hbm:weapon.casing.large".equals(this.config.getSound()) ? 1.0F : 0.5F,
               1.0F + rand.nextFloat() * 0.2F
            );
      }

      this.worldObj.theProfiler.endSection();
   }

   public void renderParticle(Tessellator tessellator, float interp, float x, float y, float z, float tx, float tz) {
      GL11.glPushMatrix();
      RenderHelper.enableStandardItemLighting();
      GL11.glDisable(3042);
      GL11.glEnable(2884);
      GL11.glShadeModel(7425);
      GL11.glEnable(32826);
      GL11.glDepthMask(true);
      double pX = this.prevPosX + (this.posX - this.prevPosX) * interp;
      double pY = this.prevPosY + (this.posY - this.prevPosY) * interp;
      double pZ = this.prevPosZ + (this.posZ - this.prevPosZ) * interp;
      if (!this.setupDeltas) {
         this.prevRenderX = pX;
         this.prevRenderY = pY;
         this.prevRenderZ = pZ;
         this.setupDeltas = true;
      }

      int brightness = this.worldObj.getLightBrightnessForSkyBlocks(MathHelper.floor_double(pX), MathHelper.floor_double(pY), MathHelper.floor_double(pZ), 0);
      int lX = brightness % 65536;
      int lY = brightness / 65536;
      OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, lX / 1.0F, lY / 1.0F);
      this.textureManager.bindTexture(ResourceManager.casings_tex);
      EntityPlayer player = Minecraft.getMinecraft().thePlayer;
      double dX = player.lastTickPosX + (player.posX - player.lastTickPosX) * interp;
      double dY = player.lastTickPosY + (player.posY - player.lastTickPosY) * interp;
      double dZ = player.lastTickPosZ + (player.posZ - player.lastTickPosZ) * interp;
      GL11.glTranslated(pX - dX, pY - dY - this.height / 4.0F + this.config.getScaleY() * 0.01, pZ - dZ);
      GL11.glScalef(dScale, dScale, dScale);
      GL11.glRotatef(180.0F - (float)BobMathUtil.interp((double)this.prevRotationYaw, (double)this.rotationYaw, interp), 0.0F, 1.0F, 0.0F);
      GL11.glRotatef((float)(-BobMathUtil.interp((double)this.prevRotationPitch, (double)this.rotationPitch, interp)), 1.0F, 0.0F, 0.0F);
      GL11.glScalef(this.config.getScaleX(), this.config.getScaleY(), this.config.getScaleZ());
      int index = 0;

      for (String name : this.config.getType().partNames) {
         int col = this.config.getColors()[index];
         Color color = new Color(col);
         GL11.glColor3f(color.getRed() / 255.0F, color.getGreen() / 255.0F, color.getBlue() / 255.0F);
         ResourceManager.casings.renderPart(name);
         index++;
      }

      GL11.glColor3f(1.0F, 1.0F, 1.0F);
      GL11.glDisable(32826);
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      GL11.glTranslated(pX - dX, pY - dY - this.height / 4.0F, pZ - dZ);
      if (!this.smokeNodes.isEmpty()) {
         tessellator.startDrawingQuads();
         tessellator.setNormal(0.0F, 1.0F, 0.0F);
         float scale = this.config.getScaleX() * 0.5F * dScale;
         Vec3 vec = Vec3.createVectorHelper(scale, 0.0, 0.0);
         float yaw = player.prevRotationYaw + (player.rotationYaw - player.prevRotationYaw) * interp;
         vec.rotateAroundY((float)Math.toRadians(-yaw));
         double deltaX = this.prevRenderX - pX;
         double deltaY = this.prevRenderY - pY;
         double deltaZ = this.prevRenderZ - pZ;

         for (Tuple.Pair<Vec3, Double> pair : this.smokeNodes) {
            Vec3 pos = pair.getKey();
            double mult = 1.0;
            pos.xCoord += deltaX * mult;
            pos.yCoord += deltaY * mult;
            pos.zCoord += deltaZ * mult;
         }

         for (int i = 0; i < this.smokeNodes.size() - 1; i++) {
            Tuple.Pair<Vec3, Double> node = this.smokeNodes.get(i);
            Tuple.Pair<Vec3, Double> past = this.smokeNodes.get(i + 1);
            Vec3 nodeLoc = node.getKey();
            Vec3 pastLoc = past.getKey();
            float nodeAlpha = node.getValue().floatValue();
            float pastAlpha = past.getValue().floatValue();
            double timeAlpha = 1.0 - (double)this.particleAge / this.maxSmokeGen;
            nodeAlpha = (float)(nodeAlpha * timeAlpha);
            pastAlpha = (float)(pastAlpha * timeAlpha);
            tessellator.setNormal(0.0F, 1.0F, 0.0F);
            tessellator.setColorRGBA_F(1.0F, 1.0F, 1.0F, nodeAlpha);
            tessellator.addVertex(nodeLoc.xCoord, nodeLoc.yCoord, nodeLoc.zCoord);
            tessellator.setColorRGBA_F(1.0F, 1.0F, 1.0F, 0.0F);
            tessellator.addVertex(nodeLoc.xCoord + vec.xCoord, nodeLoc.yCoord, nodeLoc.zCoord + vec.zCoord);
            tessellator.setColorRGBA_F(1.0F, 1.0F, 1.0F, 0.0F);
            tessellator.addVertex(pastLoc.xCoord + vec.xCoord, pastLoc.yCoord, pastLoc.zCoord + vec.zCoord);
            tessellator.setColorRGBA_F(1.0F, 1.0F, 1.0F, pastAlpha);
            tessellator.addVertex(pastLoc.xCoord, pastLoc.yCoord, pastLoc.zCoord);
            tessellator.setColorRGBA_F(1.0F, 1.0F, 1.0F, nodeAlpha);
            tessellator.addVertex(nodeLoc.xCoord, nodeLoc.yCoord, nodeLoc.zCoord);
            tessellator.setColorRGBA_F(1.0F, 1.0F, 1.0F, 0.0F);
            tessellator.addVertex(nodeLoc.xCoord - vec.xCoord, nodeLoc.yCoord, nodeLoc.zCoord - vec.zCoord);
            tessellator.setColorRGBA_F(1.0F, 1.0F, 1.0F, 0.0F);
            tessellator.addVertex(pastLoc.xCoord - vec.xCoord, pastLoc.yCoord, pastLoc.zCoord - vec.zCoord);
            tessellator.setColorRGBA_F(1.0F, 1.0F, 1.0F, pastAlpha);
            tessellator.addVertex(pastLoc.xCoord, pastLoc.yCoord, pastLoc.zCoord);
         }

         GL11.glAlphaFunc(516, 0.0F);
         GL11.glEnable(3042);
         GL11.glDisable(3553);
         GL11.glDisable(2884);
         tessellator.draw();
         GL11.glEnable(2884);
         GL11.glEnable(3553);
         GL11.glDisable(3042);
         GL11.glAlphaFunc(518, 0.1F);
      }

      GL11.glShadeModel(7424);
      GL11.glPopMatrix();
      RenderHelper.disableStandardItemLighting();
      this.prevRenderX = pX;
      this.prevRenderY = pY;
      this.prevRenderZ = pZ;
   }

   @SideOnly(Side.CLIENT)
   public int getBrightnessForRender(float p_70070_1_) {
      int x = MathHelper.floor_double(this.posX);
      int z = MathHelper.floor_double(this.posZ);
      if (this.worldObj.blockExists(x, 0, z)) {
         double d0 = (this.boundingBox.maxY - this.boundingBox.minY) * 0.66;
         int y = MathHelper.floor_double(this.posY - this.yOffset + d0);
         return this.worldObj.getLightBrightnessForSkyBlocks(x, y, z, 0);
      } else {
         return 0;
      }
   }
}

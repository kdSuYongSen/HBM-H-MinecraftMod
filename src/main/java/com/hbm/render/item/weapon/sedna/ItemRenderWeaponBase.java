package com.hbm.render.item.weapon.sedna;

import com.hbm.config.ClientConfig;
import com.hbm.items.weapon.sedna.ItemGunBaseNT;
import java.util.HashMap;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.renderer.ActiveRenderInfo;
import net.minecraft.client.renderer.EntityRenderer;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.IItemRenderer;
import net.minecraftforge.client.IItemRenderer.ItemRenderType;
import net.minecraftforge.client.IItemRenderer.ItemRendererHelper;
import org.lwjgl.opengl.GL11;
import org.lwjgl.util.glu.Project;

public abstract class ItemRenderWeaponBase implements IItemRenderer {
   public static final ResourceLocation flash_plume = new ResourceLocation("hbm", "textures/models/weapons/lilmac_plume.png");
   public static final ResourceLocation laser_flash = new ResourceLocation("hbm", "textures/models/weapons/laser_flash.png");
   public static float interp;
   public static HashMap<EntityLivingBase, Long> flashMap = new HashMap<>();

   public boolean isAkimbo(EntityLivingBase entity) {
      return false;
   }

   public boolean isLeftHanded() {
      return false;
   }

   public boolean handleRenderType(ItemStack item, ItemRenderType type) {
      return type != ItemRenderType.FIRST_PERSON_MAP;
   }

   public boolean shouldUseRenderHelper(ItemRenderType type, ItemStack item, ItemRendererHelper helper) {
      return helper == ItemRendererHelper.ENTITY_BOBBING || helper == ItemRendererHelper.ENTITY_ROTATION;
   }

   public void renderItem(ItemRenderType type, ItemStack item, Object... data) {
      GL11.glPushMatrix();
      GL11.glEnable(2884);
      switch (type) {
         case EQUIPPED_FIRST_PERSON:
            this.setupFirstPerson(item);
            this.renderFirstPerson(item);
            break;
         case EQUIPPED:
            if (!this.isLeftHanded()) {
               this.setupThirdPerson(item);
               this.renderEquipped(item, data);
            }
            break;
         case INVENTORY:
            this.setupInv(item);
            this.renderInv(item);
            break;
         case ENTITY:
            this.setupEntity(item);
            this.renderEntity(item);
      }

      GL11.glPopMatrix();
   }

   public void renderEquipped(ItemStack stack, Object... data) {
      this.renderOther(stack, ItemRenderType.EQUIPPED, data);
   }

   public void renderEquippedAkimbo(ItemStack stack, EntityLivingBase entity) {
      this.renderOther(stack, ItemRenderType.EQUIPPED);
   }

   public void renderInv(ItemStack stack) {
      this.renderOther(stack, ItemRenderType.INVENTORY);
   }

   public void renderEntity(ItemStack stack) {
      this.renderOther(stack, ItemRenderType.ENTITY);
   }

   public void setPerspectiveAndRender(ItemStack stack, float interp) {
      ItemRenderWeaponBase.interp = interp;
      Minecraft mc = Minecraft.getMinecraft();
      EntityRenderer entityRenderer = mc.entityRenderer;
      float farPlaneDistance = mc.gameSettings.renderDistanceChunks * 16;
      GL11.glClear(256);
      GL11.glMatrixMode(5889);
      GL11.glLoadIdentity();
      Project.gluPerspective(
         this.getFOVModifier(interp, ClientConfig.GUN_MODEL_FOV.get()), (float)mc.displayWidth / mc.displayHeight, 0.05F, farPlaneDistance * 2.0F
      );
      GL11.glMatrixMode(5888);
      GL11.glLoadIdentity();
      GL11.glPushMatrix();
      if (mc.gameSettings.thirdPersonView == 0
         && !mc.renderViewEntity.isPlayerSleeping()
         && !mc.gameSettings.hideGUI
         && !mc.playerController.enableEverythingIsScrewedUpMode()) {
         entityRenderer.enableLightmap(interp);
         this.setupTransformsAndRender(stack);
         entityRenderer.disableLightmap(interp);
      }

      GL11.glPopMatrix();
      if (mc.gameSettings.thirdPersonView == 0 && !mc.renderViewEntity.isPlayerSleeping()) {
         entityRenderer.itemRenderer.renderOverlays(interp);
      }
   }

   private float getFOVModifier(float interp, boolean useFOVSetting) {
      Minecraft mc = Minecraft.getMinecraft();
      EntityLivingBase entityplayer = mc.renderViewEntity;
      float fov = this.getBaseFOV(entityplayer.getHeldItem());
      if (useFOVSetting) {
         fov = mc.gameSettings.fovSetting;
      }

      if (entityplayer.getHealth() <= 0.0F) {
         float f2 = entityplayer.deathTime + interp;
         fov /= (1.0F - 500.0F / (f2 + 500.0F)) * 2.0F + 1.0F;
      }

      Block block = ActiveRenderInfo.getBlockAtEntityViewpoint(mc.theWorld, entityplayer, interp);
      if (block.getMaterial() == Material.water) {
         fov = fov * 60.0F / 70.0F;
      }

      return fov;
   }

   protected float getBaseFOV(ItemStack stack) {
      return 70.0F;
   }

   public float getViewFOV(ItemStack stack, float fov) {
      return fov;
   }

   protected float getSwayMagnitude(ItemStack stack) {
      return ItemGunBaseNT.getIsAiming(stack) ? 0.1F : 0.5F;
   }

   protected float getSwayPeriod(ItemStack stack) {
      return 0.75F;
   }

   protected float getTurnMagnitude(ItemStack stack) {
      return 2.75F;
   }

   protected void setupTransformsAndRender(ItemStack stack) {
      Minecraft mc = Minecraft.getMinecraft();
      EntityPlayer player = mc.thePlayer;
      float swayMagnitude = this.getSwayMagnitude(stack);
      float swayPeriod = this.getSwayPeriod(stack);
      float turnMagnitude = this.getTurnMagnitude(stack);
      float pitch = player.prevRotationPitch + (player.rotationPitch - player.prevRotationPitch) * interp;
      float yaw = player.prevRotationYaw + (player.rotationYaw - player.prevRotationYaw) * interp;
      GL11.glPushMatrix();
      GL11.glRotatef(pitch, 1.0F, 0.0F, 0.0F);
      GL11.glRotatef(yaw, 0.0F, 1.0F, 0.0F);
      RenderHelper.enableStandardItemLighting();
      GL11.glPopMatrix();
      EntityPlayerSP entityplayersp = (EntityPlayerSP)player;
      float armPitch = entityplayersp.prevRenderArmPitch + (entityplayersp.renderArmPitch - entityplayersp.prevRenderArmPitch) * interp;
      float armYaw = entityplayersp.prevRenderArmYaw + (entityplayersp.renderArmYaw - entityplayersp.prevRenderArmYaw) * interp;
      GL11.glRotatef((player.rotationPitch - armPitch) * 0.1F * turnMagnitude, 1.0F, 0.0F, 0.0F);
      GL11.glRotatef((player.rotationYaw - armYaw) * 0.1F * turnMagnitude, 0.0F, 1.0F, 0.0F);
      int brightness = mc.theWorld
         .getLightBrightnessForSkyBlocks(MathHelper.floor_double(player.posX), MathHelper.floor_double(player.posY), MathHelper.floor_double(player.posZ), 0);
      int j = brightness % 65536;
      int k = brightness / 65536;
      OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, j / 1.0F, k / 1.0F);
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      int color = stack.getItem().getColorFromItemStack(stack, 0);
      float r = (color >> 16 & 0xFF) / 255.0F;
      float g = (color >> 8 & 0xFF) / 255.0F;
      float b = (color & 0xFF) / 255.0F;
      GL11.glColor4f(r, g, b, 1.0F);
      GL11.glPushMatrix();
      GL11.glEnable(32826);
      GL11.glRotated(180.0, 0.0, 1.0, 0.0);
      if (mc.renderViewEntity instanceof EntityPlayer) {
         EntityPlayer entityplayer = (EntityPlayer)mc.renderViewEntity;
         float distanceDelta = entityplayer.distanceWalkedModified - entityplayer.prevDistanceWalkedModified;
         float distanceInterp = -(entityplayer.distanceWalkedModified + distanceDelta * interp);
         float camYaw = entityplayer.prevCameraYaw + (entityplayer.cameraYaw - entityplayer.prevCameraYaw) * interp;
         float camPitch = entityplayer.prevCameraPitch + (entityplayer.cameraPitch - entityplayer.prevCameraPitch) * interp;
         GL11.glTranslatef(
            MathHelper.sin(distanceInterp * (float) Math.PI * swayPeriod) * camYaw * 0.5F * swayMagnitude,
            -Math.abs(MathHelper.cos(distanceInterp * (float) Math.PI * swayPeriod) * camYaw) * swayMagnitude,
            0.0F
         );
         GL11.glRotatef(MathHelper.sin(distanceInterp * (float) Math.PI * swayPeriod) * camYaw * 3.0F, 0.0F, 0.0F, 1.0F);
         GL11.glRotatef(Math.abs(MathHelper.cos(distanceInterp * (float) Math.PI * swayPeriod - 0.2F) * camYaw) * 5.0F, 1.0F, 0.0F, 0.0F);
         GL11.glRotatef(camPitch, 1.0F, 0.0F, 0.0F);
      }

      this.renderItem(ItemRenderType.EQUIPPED_FIRST_PERSON, stack, null, player);
      GL11.glPopMatrix();
      GL11.glDisable(32826);
      RenderHelper.disableStandardItemLighting();
   }

   public void setupFirstPerson(ItemStack stack) {
      GL11.glTranslated(0.0, 0.0, 1.0);
      if (Minecraft.getMinecraft().thePlayer.isSneaking()) {
         GL11.glTranslated(0.0, -0.484375, 0.0);
      } else {
         float offset = 0.8F;
         GL11.glRotated(180.0, 0.0, 1.0, 0.0);
         GL11.glTranslatef(1.0F * offset, -0.75F * offset, -0.5F * offset);
         GL11.glRotated(180.0, 0.0, 1.0, 0.0);
      }
   }

   public void setupThirdPerson(ItemStack stack) {
      double scale = 0.125;
      GL11.glScaled(scale, scale, scale);
      GL11.glRotatef(15.0F, 0.0F, 0.0F, 1.0F);
      GL11.glRotatef(12.5F, 0.0F, 1.0F, 0.0F);
      GL11.glRotatef(15.0F, 1.0F, 0.0F, 0.0F);
      GL11.glTranslated(3.5, 0.0, 0.0);
   }

   public void setupThirdPersonAkimbo(ItemStack stack) {
      double scale = 0.125;
      GL11.glScaled(scale, scale, scale);
      GL11.glRotatef(15.0F, 0.0F, 0.0F, 1.0F);
      GL11.glRotatef(12.5F, 0.0F, 1.0F, 0.0F);
      GL11.glRotatef(10.0F, 1.0F, 0.0F, 0.0F);
      GL11.glTranslated(5.0, 0.0, 0.0);
   }

   public void setupInv(ItemStack stack) {
      GL11.glAlphaFunc(516, 0.0F);
      GL11.glEnable(3008);
      GL11.glScaled(1.0, 1.0, -1.0);
      GL11.glTranslated(8.0, 8.0, 0.0);
      GL11.glRotated(225.0, 0.0, 0.0, 1.0);
      GL11.glRotated(90.0, 0.0, 1.0, 0.0);
   }

   public void setupEntity(ItemStack stack) {
      double scale = 0.125;
      GL11.glScaled(scale, scale, scale);
      GL11.glRotated(-90.0, 0.0, 1.0, 0.0);
   }

   public void setupModTable(ItemStack stack) {
      double scale = -5.0;
      GL11.glScaled(scale, scale, scale);
      GL11.glRotated(90.0, 0.0, 1.0, 0.0);
   }

   public void renderModTable(ItemStack stack, int index) {
      this.renderOther(stack, ItemRenderType.INVENTORY);
   }

   public abstract void renderFirstPerson(ItemStack var1);

   public void renderOther(ItemStack stack, ItemRenderType type, Object... data) {
   }

   public static void standardAimingTransform(ItemStack stack, double sX, double sY, double sZ, double aX, double aY, double aZ) {
      float aimingProgress = ItemGunBaseNT.prevAimingProgress + (ItemGunBaseNT.aimingProgress - ItemGunBaseNT.prevAimingProgress) * interp;
      double x = sX + (aX - sX) * aimingProgress;
      double y = sY + (aY - sY) * aimingProgress;
      double z = sZ + (aZ - sZ) * aimingProgress;
      GL11.glTranslated(x, y, z);
   }

   public static void renderSmokeNodes(List<ItemGunBaseNT.SmokeNode> nodes, double scale) {
      Tessellator tess = Tessellator.instance;
      if (nodes.size() > 1) {
         GL11.glEnable(3042);
         GL11.glDisable(3553);
         GL11.glDisable(2884);
         GL11.glAlphaFunc(516, 0.0F);
         OpenGlHelper.glBlendFunc(770, 771, 1, 0);
         GL11.glDepthMask(false);
         tess.startDrawingQuads();
         tess.setNormal(0.0F, 1.0F, 0.0F);

         for (int i = 0; i < nodes.size() - 1; i++) {
            ItemGunBaseNT.SmokeNode node = nodes.get(i);
            ItemGunBaseNT.SmokeNode past = nodes.get(i + 1);
            tess.setColorRGBA_F(1.0F, 1.0F, 1.0F, (float)node.alpha);
            tess.addVertex(node.forward, node.lift, node.side);
            tess.setColorRGBA_F(1.0F, 1.0F, 1.0F, 0.0F);
            tess.addVertex(node.forward, node.lift, node.side + node.width * scale);
            tess.setColorRGBA_F(1.0F, 1.0F, 1.0F, 0.0F);
            tess.addVertex(past.forward, past.lift, past.side + past.width * scale);
            tess.setColorRGBA_F(1.0F, 1.0F, 1.0F, (float)past.alpha);
            tess.addVertex(past.forward, past.lift, past.side);
            tess.setColorRGBA_F(1.0F, 1.0F, 1.0F, (float)node.alpha);
            tess.addVertex(node.forward, node.lift, node.side);
            tess.setColorRGBA_F(1.0F, 1.0F, 1.0F, 0.0F);
            tess.addVertex(node.forward, node.lift, node.side - node.width * scale);
            tess.setColorRGBA_F(1.0F, 1.0F, 1.0F, 0.0F);
            tess.addVertex(past.forward, past.lift, past.side - past.width * scale);
            tess.setColorRGBA_F(1.0F, 1.0F, 1.0F, (float)past.alpha);
            tess.addVertex(past.forward, past.lift, past.side);
         }

         tess.draw();
         GL11.glDepthMask(true);
         GL11.glAlphaFunc(518, 0.1F);
         GL11.glEnable(3553);
         GL11.glEnable(2884);
         GL11.glDisable(3042);
      }
   }

   public static void renderMuzzleFlash(long lastShot) {
      renderMuzzleFlash(lastShot, 75, 15.0);
   }

   public static void renderMuzzleFlash(long lastShot, int duration, double l) {
      Tessellator tess = Tessellator.instance;
      if (System.currentTimeMillis() - lastShot < duration) {
         GL11.glEnable(3042);
         GL11.glBlendFunc(770, 1);
         GL11.glDepthMask(false);
         GL11.glDisable(2884);
         GL11.glPushMatrix();
         double fire = (double)(System.currentTimeMillis() - lastShot) / duration;
         double width = 6.0 * fire;
         double length = l * fire;
         double inset = 2.0;
         Minecraft.getMinecraft().renderEngine.bindTexture(flash_plume);
         tess.startDrawingQuads();
         tess.setBrightness(240);
         tess.setNormal(0.0F, 1.0F, 0.0F);
         tess.setColorRGBA_F(1.0F, 1.0F, 1.0F, 1.0F);
         tess.addVertexWithUV(0.0, -width, -inset, 1.0, 1.0);
         tess.addVertexWithUV(0.0, width, -inset, 0.0, 1.0);
         tess.addVertexWithUV(0.1, width, length - inset, 0.0, 0.0);
         tess.addVertexWithUV(0.1, -width, length - inset, 1.0, 0.0);
         tess.addVertexWithUV(0.0, width, inset, 0.0, 1.0);
         tess.addVertexWithUV(0.0, -width, inset, 1.0, 1.0);
         tess.addVertexWithUV(0.1, -width, -length + inset, 1.0, 0.0);
         tess.addVertexWithUV(0.1, width, -length + inset, 0.0, 0.0);
         tess.addVertexWithUV(0.0, -inset, width, 0.0, 1.0);
         tess.addVertexWithUV(0.0, -inset, -width, 1.0, 1.0);
         tess.addVertexWithUV(0.1, length - inset, -width, 1.0, 0.0);
         tess.addVertexWithUV(0.1, length - inset, width, 0.0, 0.0);
         tess.addVertexWithUV(0.0, inset, -width, 1.0, 1.0);
         tess.addVertexWithUV(0.0, inset, width, 0.0, 1.0);
         tess.addVertexWithUV(0.1, -length + inset, width, 0.0, 0.0);
         tess.addVertexWithUV(0.1, -length + inset, -width, 1.0, 0.0);
         tess.draw();
         GL11.glPopMatrix();
         GL11.glDepthMask(true);
         GL11.glDisable(3042);
         GL11.glEnable(2884);
      }
   }

   public static void renderGapFlash(long lastShot) {
      Tessellator tess = Tessellator.instance;
      int flash = 75;
      if (System.currentTimeMillis() - lastShot < flash) {
         GL11.glEnable(3042);
         GL11.glBlendFunc(770, 1);
         GL11.glDisable(2884);
         GL11.glPushMatrix();
         double fire = (double)(System.currentTimeMillis() - lastShot) / flash;
         double height = 4.0 * fire;
         double length = 15.0 * fire;
         double lift = 3.0 * fire;
         double offset = 1.0 * fire;
         double lengthOffset = 0.125;
         Minecraft.getMinecraft().renderEngine.bindTexture(flash_plume);
         tess.startDrawingQuads();
         tess.setBrightness(240);
         tess.setNormal(0.0F, 1.0F, 0.0F);
         tess.setColorRGBA_F(1.0F, 1.0F, 1.0F, 1.0F);
         tess.addVertexWithUV(0.0, -height, -offset, 1.0, 1.0);
         tess.addVertexWithUV(0.0, height, -offset, 0.0, 1.0);
         tess.addVertexWithUV(0.0, height + lift, length - offset, 0.0, 0.0);
         tess.addVertexWithUV(0.0, -height + lift, length - offset, 1.0, 0.0);
         tess.addVertexWithUV(0.0, height, offset, 0.0, 1.0);
         tess.addVertexWithUV(0.0, -height, offset, 1.0, 1.0);
         tess.addVertexWithUV(0.0, -height + lift, -length + offset, 1.0, 0.0);
         tess.addVertexWithUV(0.0, height + lift, -length + offset, 0.0, 0.0);
         tess.addVertexWithUV(0.0, -height, -offset, 1.0, 1.0);
         tess.addVertexWithUV(0.0, height, -offset, 0.0, 1.0);
         tess.addVertexWithUV(lengthOffset, height, length - offset, 0.0, 0.0);
         tess.addVertexWithUV(lengthOffset, -height, length - offset, 1.0, 0.0);
         tess.addVertexWithUV(0.0, height, offset, 0.0, 1.0);
         tess.addVertexWithUV(0.0, -height, offset, 1.0, 1.0);
         tess.addVertexWithUV(lengthOffset, -height, -length + offset, 1.0, 0.0);
         tess.addVertexWithUV(lengthOffset, height, -length + offset, 0.0, 0.0);
         tess.draw();
         GL11.glPopMatrix();
         GL11.glDisable(3042);
         GL11.glEnable(2884);
      }
   }

   public static void renderLaserFlash(long lastShot, int flash, double scale, int color) {
      Tessellator tess = Tessellator.instance;
      if (System.currentTimeMillis() - lastShot < flash) {
         GL11.glEnable(3042);
         GL11.glBlendFunc(770, 1);
         GL11.glDepthMask(false);
         GL11.glDisable(2884);
         GL11.glPushMatrix();
         double fire = (double)(System.currentTimeMillis() - lastShot) / flash;
         double size = 4.0 * fire * scale;
         Minecraft.getMinecraft().renderEngine.bindTexture(laser_flash);
         tess.startDrawingQuads();
         tess.setBrightness(240);
         tess.setNormal(0.0F, 1.0F, 0.0F);
         tess.setColorRGBA_I(color, 255);
         tess.addVertexWithUV(0.0, -size, -size, 1.0, 1.0);
         tess.addVertexWithUV(0.0, size, -size, 0.0, 1.0);
         tess.addVertexWithUV(0.0, size, size, 0.0, 0.0);
         tess.addVertexWithUV(0.0, -size, size, 1.0, 0.0);
         tess.draw();
         GL11.glPopMatrix();
         GL11.glDepthMask(true);
         GL11.glDisable(3042);
         GL11.glEnable(2884);
      }
   }
}

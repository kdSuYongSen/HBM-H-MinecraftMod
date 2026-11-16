package com.hbm.items.weapon.sedna.factory;

import com.hbm.entity.projectile.EntityBulletBaseMK4;
import com.hbm.entity.projectile.EntityBulletBeamBase;
import com.hbm.items.ModItems;
import com.hbm.items.weapon.sedna.hud.HUDComponentAmmoCounter;
import com.hbm.items.weapon.sedna.hud.HUDComponentDurabilityBar;
import com.hbm.items.weapon.sedna.impl.ItemGunChargeThrower;
import com.hbm.main.ResourceManager;
import com.hbm.render.entity.projectile.RenderRBMKDebris;
import com.hbm.render.item.weapon.sedna.ItemRenderFatMan;
import com.hbm.render.tileentity.RenderArcFurnace;
import com.hbm.render.util.BeamPronter;
import java.util.function.BiConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ActiveRenderInfo;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Vec3;
import org.lwjgl.opengl.GL11;

public class LegoClient {
   public static HUDComponentDurabilityBar HUD_COMPONENT_DURABILITY = new HUDComponentDurabilityBar();
   public static HUDComponentDurabilityBar HUD_COMPONENT_DURABILITY_MIRROR = new HUDComponentDurabilityBar(true);
   public static HUDComponentAmmoCounter HUD_COMPONENT_AMMO = new HUDComponentAmmoCounter(0);
   public static HUDComponentAmmoCounter HUD_COMPONENT_AMMO_MIRROR = new HUDComponentAmmoCounter(0).mirror();
   public static HUDComponentAmmoCounter HUD_COMPONENT_AMMO_NOCOUNTER = new HUDComponentAmmoCounter(0).noCounter();
   public static HUDComponentAmmoCounter HUD_COMPONENT_AMMO_SECOND = new HUDComponentAmmoCounter(1);
   public static BiConsumer<EntityBulletBaseMK4, Float> RENDER_STANDARD_BULLET = (bullet, interp) -> {
      double length = bullet.prevVelocity + (bullet.velocity - bullet.prevVelocity) * interp.floatValue();
      if (!(length <= 0.0)) {
         renderBulletStandard(Tessellator.instance, 16760576, 16777215, length, false);
      }
   };
   public static BiConsumer<EntityBulletBaseMK4, Float> RENDER_FLECHETTE_BULLET = (bullet, interp) -> {
      double length = bullet.prevVelocity + (bullet.velocity - bullet.prevVelocity) * interp.floatValue();
      if (!(length <= 0.0)) {
         renderBulletStandard(Tessellator.instance, 9211020, 13290186, length, false);
      }
   };
   public static BiConsumer<EntityBulletBaseMK4, Float> RENDER_AP_BULLET = (bullet, interp) -> {
      double length = bullet.prevVelocity + (bullet.velocity - bullet.prevVelocity) * interp.floatValue();
      if (!(length <= 0.0)) {
         renderBulletStandard(Tessellator.instance, 16738816, 16769677, length, false);
      }
   };
   public static BiConsumer<EntityBulletBaseMK4, Float> RENDER_FRAGMENTATION = (bullet, interp) -> {
      double length = bullet.prevVelocity + (bullet.velocity - bullet.prevVelocity) * interp.floatValue();
      if (!(length <= 0.0)) {
         renderBulletStandard(Tessellator.instance, 16738816, 16769677, length, true);
      }
   };
   public static BiConsumer<EntityBulletBaseMK4, Float> RENDER_EXPRESS_BULLET = (bullet, interp) -> {
      double length = bullet.prevVelocity + (bullet.velocity - bullet.prevVelocity) * interp.floatValue();
      if (!(length <= 0.0)) {
         renderBulletStandard(Tessellator.instance, 10356782, 16747129, length, false);
      }
   };
   public static BiConsumer<EntityBulletBaseMK4, Float> RENDER_DU_BULLET = (bullet, interp) -> {
      double length = bullet.prevVelocity + (bullet.velocity - bullet.prevVelocity) * interp.floatValue();
      if (!(length <= 0.0)) {
         renderBulletStandard(Tessellator.instance, 6081857, 15335309, length, false);
      }
   };
   public static BiConsumer<EntityBulletBaseMK4, Float> RENDER_HE_BULLET = (bullet, interp) -> {
      double length = bullet.prevVelocity + (bullet.velocity - bullet.prevVelocity) * interp.floatValue();
      if (!(length <= 0.0)) {
         renderBulletStandard(Tessellator.instance, 14207488, 16773533, length, true);
      }
   };
   public static BiConsumer<EntityBulletBaseMK4, Float> RENDER_SM_BULLET = (bullet, interp) -> {
      double length = bullet.prevVelocity + (bullet.velocity - bullet.prevVelocity) * interp.floatValue();
      if (!(length <= 0.0)) {
         renderBulletStandard(Tessellator.instance, 4368605, 16777215, length, true);
      }
   };
   public static BiConsumer<EntityBulletBaseMK4, Float> RENDER_BLACK_BULLET = (bullet, interp) -> {
      double length = bullet.prevVelocity + (bullet.velocity - bullet.prevVelocity) * interp.floatValue();
      if (!(length <= 0.0)) {
         renderBulletStandard(Tessellator.instance, 0, 8323182, length, true);
      }
   };
   public static BiConsumer<EntityBulletBaseMK4, Float> RENDER_TRACER_BULLET = (bullet, interp) -> {
      double length = bullet.prevVelocity + (bullet.velocity - bullet.prevVelocity) * interp.floatValue();
      if (!(length <= 0.0)) {
         renderBulletStandard(Tessellator.instance, 10356782, 16747129, length, true);
      }
   };
   public static BiConsumer<EntityBulletBaseMK4, Float> RENDER_LEGENDARY_BULLET = (bullet, interp) -> {
      double length = bullet.prevVelocity + (bullet.velocity - bullet.prevVelocity) * interp.floatValue();
      if (!(length <= 0.0)) {
         renderBulletStandard(Tessellator.instance, 8323182, 16744429, length, true);
      }
   };
   public static BiConsumer<EntityBulletBaseMK4, Float> RENDER_FLARE = (bullet, interp) -> renderFlare(bullet, interp, 1.0F, 0.5F, 0.5F);
   public static BiConsumer<EntityBulletBaseMK4, Float> RENDER_FLARE_SUPPLY = (bullet, interp) -> renderFlare(bullet, interp, 0.5F, 0.5F, 1.0F);
   public static BiConsumer<EntityBulletBaseMK4, Float> RENDER_FLARE_WEAPON = (bullet, interp) -> renderFlare(bullet, interp, 0.5F, 1.0F, 0.5F);
   private static final ResourceLocation flare = new ResourceLocation("hbm:textures/particle/flare.png");
   public static BiConsumer<EntityBulletBaseMK4, Float> RENDER_GRAPHITE = (bullet, interp) -> {
      GL11.glScalef(2.0F, 2.0F, 2.0F);
      GL11.glShadeModel(7425);
      Minecraft.getMinecraft().getTextureManager().bindTexture(RenderRBMKDebris.tex_graphite);
      ResourceManager.deb_graphite.renderAll();
      GL11.glShadeModel(7424);
   };
   public static BiConsumer<EntityBulletBaseMK4, Float> RENDER_GRENADE = (bullet, interp) -> {
      GL11.glScalef(0.25F, 0.25F, 0.25F);
      GL11.glRotated(90.0, 0.0, 0.0, 1.0);
      GL11.glShadeModel(7425);
      Minecraft.getMinecraft().getTextureManager().bindTexture(ResourceManager.grenade_tex);
      ResourceManager.projectiles.renderPart("Grenade");
      GL11.glShadeModel(7424);
   };
   public static BiConsumer<EntityBulletBaseMK4, Float> RENDER_BIG_NUKE = (bullet, interp) -> {
      GL11.glScalef(0.5F, 0.5F, 0.5F);
      GL11.glRotated(90.0, 0.0, 0.0, 1.0);
      GL11.glShadeModel(7425);
      Minecraft.getMinecraft().getTextureManager().bindTexture(ResourceManager.rocket_mirv_tex);
      ResourceManager.projectiles.renderPart("MissileMIRV");
      GL11.glShadeModel(7424);
   };
   public static BiConsumer<EntityBulletBaseMK4, Float> RENDER_FLIEGERFAUST = (bullet, interp) -> {
      GL11.glPushMatrix();
      GL11.glScalef(1.0F, 0.125F, 0.125F);
      GL11.glRotated(90.0, 0.0, 0.0, 1.0);
      GL11.glTranslated(0.0, 0.25, 0.0);
      GL11.glShadeModel(7425);
      Minecraft.getMinecraft().getTextureManager().bindTexture(ResourceManager.grenade_tex);
      ResourceManager.projectiles.renderPart("Grenade");
      GL11.glShadeModel(7424);
      GL11.glPopMatrix();
      RenderArcFurnace.fullbright(true);
      GL11.glPushMatrix();
      GL11.glRotatef(bullet.prevRotationPitch + (bullet.rotationPitch - bullet.prevRotationPitch) * interp + 180.0F, 0.0F, 0.0F, -1.0F);
      GL11.glRotatef(bullet.prevRotationYaw + (bullet.rotationYaw - bullet.prevRotationYaw) * interp - 90.0F, 0.0F, -1.0F, 0.0F);
      renderFlareSprite(bullet, interp, 1.0F, 0.875F, 0.25F, 0.375, 0.125F, 0.25F);
      GL11.glPopMatrix();
      RenderArcFurnace.fullbright(false);
   };
   public static BiConsumer<EntityBulletBaseMK4, Float> RENDER_RPZB = (bullet, interp) -> {
      GL11.glPushMatrix();
      GL11.glScalef(0.125F, 0.125F, 0.125F);
      GL11.glRotated(90.0, 0.0, -1.0, 0.0);
      GL11.glTranslatef(0.0F, 0.0F, 3.5F);
      GL11.glShadeModel(7425);
      Minecraft.getMinecraft().getTextureManager().bindTexture(ResourceManager.panzerschreck_tex);
      ResourceManager.panzerschreck.renderPart("Rocket");
      GL11.glShadeModel(7424);
      GL11.glPopMatrix();
      GL11.glTranslatef(0.375F, 0.0F, 0.0F);
      double length = bullet.prevVelocity + (bullet.velocity - bullet.prevVelocity) * interp.floatValue();
      if (length > 0.0) {
         renderBulletStandard(Tessellator.instance, 8421504, 16773799, length * 2.0, true);
      }
   };
   public static BiConsumer<EntityBulletBaseMK4, Float> RENDER_QD = (bullet, interp) -> {
      GL11.glPushMatrix();
      GL11.glRotated(90.0, 0.0, 0.0, 1.0);
      GL11.glShadeModel(7425);
      Minecraft.getMinecraft().getTextureManager().bindTexture(ResourceManager.rocket_tex);
      ResourceManager.projectiles.renderPart("Rocket");
      GL11.glShadeModel(7424);
      GL11.glPopMatrix();
      GL11.glTranslatef(0.375F, 0.0F, 0.0F);
      double length = bullet.prevVelocity + (bullet.velocity - bullet.prevVelocity) * interp.floatValue();
      if (length > 0.0) {
         renderBulletStandard(Tessellator.instance, 8421504, 16773799, length * 2.0, true);
      }
   };
   public static BiConsumer<EntityBulletBaseMK4, Float> RENDER_ML = (bullet, interp) -> {
      GL11.glPushMatrix();
      GL11.glScalef(0.25F, 0.25F, 0.25F);
      GL11.glRotated(-90.0, 0.0, 1.0, 0.0);
      GL11.glTranslatef(0.0F, -1.0F, -4.5F);
      GL11.glShadeModel(7425);
      Minecraft.getMinecraft().getTextureManager().bindTexture(ResourceManager.missile_launcher_tex);
      ResourceManager.missile_launcher.renderPart("Missile");
      GL11.glShadeModel(7424);
      GL11.glPopMatrix();
      GL11.glTranslatef(0.375F, 0.0F, 0.0F);
      double length = bullet.prevVelocity + (bullet.velocity - bullet.prevVelocity) * interp.floatValue();
      if (length > 0.0) {
         renderBulletStandard(Tessellator.instance, 8421504, 16773799, length * 2.0, true);
      }
   };
   public static BiConsumer<EntityBulletBeamBase, Float> RENDER_LIGHTNING = (bullet, interp) -> {
      RenderArcFurnace.fullbright(true);
      GL11.glPushMatrix();
      GL11.glRotatef(180.0F - bullet.rotationYaw, 0.0F, 1.0F, 0.0F);
      GL11.glRotatef(-bullet.rotationPitch - 90.0F, 1.0F, 0.0F, 0.0F);
      Vec3 delta = Vec3.createVectorHelper(0.0, bullet.beamLength, 0.0);
      double age = MathHelper.clamp_double(1.0 - (bullet.ticksExisted - 2.0 + interp.floatValue()) / bullet.getBulletConfig().expires, 0.0, 1.0);
      GL11.glScaled(age / 2.0 + 0.5, 1.0, age / 2.0 + 0.5);
      double scale = 0.075;
      int colorInner = (int)(32.0 * age) << 16 | (int)(32.0 * age) << 8 | (int)(64.0 * age);
      int colorOuter = (int)(64.0 * age) << 16 | (int)(64.0 * age) << 8 | (int)(128.0 * age);
      BeamPronter.prontBeam(
         delta,
         BeamPronter.EnumWaveType.RANDOM,
         BeamPronter.EnumBeamType.SOLID,
         colorInner,
         colorInner,
         bullet.ticksExisted / 3,
         (int)(bullet.beamLength / 2.0 + 1.0),
         (float)scale * 1.0F,
         4,
         0.25F
      );
      BeamPronter.prontBeam(
         delta,
         BeamPronter.EnumWaveType.RANDOM,
         BeamPronter.EnumBeamType.SOLID,
         colorOuter,
         colorOuter,
         bullet.ticksExisted,
         (int)(bullet.beamLength / 2.0 + 1.0),
         (float)scale * 7.0F,
         2,
         0.0625F
      );
      BeamPronter.prontBeam(
         delta,
         BeamPronter.EnumWaveType.RANDOM,
         BeamPronter.EnumBeamType.SOLID,
         colorOuter,
         colorOuter,
         bullet.ticksExisted / 2,
         (int)(bullet.beamLength / 2.0 + 1.0),
         (float)scale * 7.0F,
         2,
         0.0625F
      );
      GL11.glPopMatrix();
      RenderArcFurnace.fullbright(false);
   };
   public static BiConsumer<EntityBulletBeamBase, Float> RENDER_LIGHTNING_SUB = (bullet, interp) -> {
      RenderArcFurnace.fullbright(true);
      GL11.glPushMatrix();
      GL11.glRotatef(180.0F - bullet.rotationYaw, 0.0F, 1.0F, 0.0F);
      GL11.glRotatef(-bullet.rotationPitch - 90.0F, 1.0F, 0.0F, 0.0F);
      Vec3 delta = Vec3.createVectorHelper(0.0, bullet.beamLength, 0.0);
      double age = MathHelper.clamp_double(1.0 - (bullet.ticksExisted - 2.0 + interp.floatValue()) / bullet.getBulletConfig().expires, 0.0, 1.0);
      GL11.glScaled(age / 2.0 + 0.15, 1.0, age / 2.0 + 0.15);
      double scale = 0.075;
      int colorInner = (int)(32.0 * age) << 16 | (int)(32.0 * age) << 8 | (int)(64.0 * age);
      int colorOuter = (int)(64.0 * age) << 16 | (int)(64.0 * age) << 8 | (int)(128.0 * age);
      BeamPronter.prontBeam(
         delta,
         BeamPronter.EnumWaveType.RANDOM,
         BeamPronter.EnumBeamType.SOLID,
         colorInner,
         colorInner,
         bullet.ticksExisted / 3,
         (int)(bullet.beamLength / 2.0 + 1.0),
         (float)scale * 1.0F,
         4,
         0.25F
      );
      BeamPronter.prontBeam(
         delta,
         BeamPronter.EnumWaveType.RANDOM,
         BeamPronter.EnumBeamType.SOLID,
         colorOuter,
         colorOuter,
         bullet.ticksExisted,
         (int)(bullet.beamLength / 2.0 + 1.0),
         (float)scale * 7.0F,
         2,
         0.0625F
      );
      BeamPronter.prontBeam(
         delta,
         BeamPronter.EnumWaveType.RANDOM,
         BeamPronter.EnumBeamType.SOLID,
         colorOuter,
         colorOuter,
         bullet.ticksExisted / 2,
         (int)(bullet.beamLength / 2.0 + 1.0),
         (float)scale * 7.0F,
         2,
         0.0625F
      );
      GL11.glPopMatrix();
      RenderArcFurnace.fullbright(false);
   };
   public static BiConsumer<EntityBulletBeamBase, Float> RENDER_TAU = (bullet, interp) -> {
      RenderArcFurnace.fullbright(true);
      double age = MathHelper.clamp_double(1.0 - (bullet.ticksExisted - 2.0 + interp.floatValue()) / bullet.getBulletConfig().expires, 0.0, 1.0);
      GL11.glPushMatrix();
      GL11.glRotatef(180.0F - bullet.rotationYaw, 0.0F, 1.0F, 0.0F);
      GL11.glRotatef(-bullet.rotationPitch - 90.0F, 1.0F, 0.0F, 0.0F);
      GL11.glPushMatrix();
      Vec3 delta = Vec3.createVectorHelper(0.0, bullet.beamLength, 0.0);
      GL11.glScaled(age / 2.0 + 0.5, 1.0, age / 2.0 + 0.5);
      double scale = 0.075;
      int colorInner = (int)(48.0 * age) << 16 | (int)(37.0 * age) << 8 | (int)(16.0 * age);
      BeamPronter.prontBeam(
         delta,
         BeamPronter.EnumWaveType.RANDOM,
         BeamPronter.EnumBeamType.SOLID,
         colorInner,
         colorInner,
         (bullet.ticksExisted + bullet.getEntityId()) / 2,
         (int)(bullet.beamLength / 2.0 + 1.0),
         (float)scale * 4.0F,
         2,
         0.0625F
      );
      GL11.glPopMatrix();
      GL11.glScaled(age * 2.0, 1.0, age * 2.0);
      GL11.glTranslated(0.0, bullet.beamLength, 0.0);
      GL11.glRotatef(-90.0F, 0.0F, 0.0F, 1.0F);
      renderBulletStandard(Tessellator.instance, 16760576, 16777215, bullet.beamLength, true);
      GL11.glPopMatrix();
      RenderArcFurnace.fullbright(false);
   };
   public static BiConsumer<EntityBulletBeamBase, Float> RENDER_TAU_CHARGE = (bullet, interp) -> {
      RenderArcFurnace.fullbright(true);
      double age = MathHelper.clamp_double(1.0 - (bullet.ticksExisted - 2.0 + interp.floatValue()) / bullet.getBulletConfig().expires, 0.0, 1.0);
      GL11.glPushMatrix();
      GL11.glRotatef(180.0F - bullet.rotationYaw, 0.0F, 1.0F, 0.0F);
      GL11.glRotatef(-bullet.rotationPitch - 90.0F, 1.0F, 0.0F, 0.0F);
      GL11.glPushMatrix();
      Vec3 delta = Vec3.createVectorHelper(0.0, bullet.beamLength, 0.0);
      GL11.glScaled(age / 2.0 + 0.5, 1.0, age / 2.0 + 0.5);
      double scale = 0.075;
      int colorInner = (int)(96.0 * age) << 16 | (int)(80.0 * age) << 8 | (int)(48.0 * age);
      BeamPronter.prontBeam(
         delta,
         BeamPronter.EnumWaveType.RANDOM,
         BeamPronter.EnumBeamType.SOLID,
         colorInner,
         colorInner,
         (bullet.ticksExisted + bullet.getEntityId()) / 2,
         (int)(bullet.beamLength / 2.0 + 1.0),
         (float)scale * 4.0F,
         2,
         0.0625F
      );
      GL11.glPopMatrix();
      GL11.glScaled(age * 2.0, 1.0, age * 2.0);
      GL11.glTranslated(0.0, bullet.beamLength, 0.0);
      GL11.glRotatef(-90.0F, 0.0F, 0.0F, 1.0F);
      renderBulletStandard(Tessellator.instance, 16773280, 16777215, bullet.beamLength, true);
      GL11.glPopMatrix();
      RenderArcFurnace.fullbright(false);
   };
   public static BiConsumer<EntityBulletBeamBase, Float> RENDER_CRACKLE = (bullet, interp) -> {
      RenderArcFurnace.fullbright(true);
      double age = MathHelper.clamp_double(1.0 - (bullet.ticksExisted - 2.0 + interp.floatValue()) / bullet.getBulletConfig().expires, 0.0, 1.0);
      GL11.glPushMatrix();
      GL11.glRotatef(180.0F - bullet.rotationYaw, 0.0F, 1.0F, 0.0F);
      GL11.glRotatef(-bullet.rotationPitch - 90.0F, 1.0F, 0.0F, 0.0F);
      double scale = 5.0;
      GL11.glScaled(age * scale, 1.0, age * scale);
      GL11.glTranslated(0.0, bullet.beamLength, 0.0);
      GL11.glRotatef(-90.0F, 0.0F, 0.0F, 1.0F);
      renderBulletStandard(Tessellator.instance, 14931602, 16777215, bullet.beamLength, true);
      GL11.glPopMatrix();
      RenderArcFurnace.fullbright(false);
   };
   public static BiConsumer<EntityBulletBeamBase, Float> RENDER_BLACK_LIGHTNING = (bullet, interp) -> {
      RenderArcFurnace.fullbright(true);
      double age = MathHelper.clamp_double(1.0 - (bullet.ticksExisted - 2.0 + interp.floatValue()) / bullet.getBulletConfig().expires, 0.0, 1.0);
      GL11.glPushMatrix();
      GL11.glRotatef(180.0F - bullet.rotationYaw, 0.0F, 1.0F, 0.0F);
      GL11.glRotatef(-bullet.rotationPitch - 90.0F, 1.0F, 0.0F, 0.0F);
      double scale = 5.0;
      GL11.glScaled(age * scale, 1.0, age * scale);
      GL11.glTranslated(0.0, bullet.beamLength, 0.0);
      GL11.glRotatef(-90.0F, 0.0F, 0.0F, 1.0F);
      renderBulletStandard(Tessellator.instance, 4993171, 0, bullet.beamLength, true);
      GL11.glPopMatrix();
      RenderArcFurnace.fullbright(false);
   };
   public static BiConsumer<EntityBulletBeamBase, Float> RENDER_NI4NI_BOLT = (bullet, interp) -> {
      RenderArcFurnace.fullbright(true);
      double age = MathHelper.clamp_double(1.0 - (bullet.ticksExisted - 2.0 + interp.floatValue()) / bullet.getBulletConfig().expires, 0.0, 1.0);
      GL11.glPushMatrix();
      GL11.glRotatef(180.0F - bullet.rotationYaw, 0.0F, 1.0F, 0.0F);
      GL11.glRotatef(-bullet.rotationPitch - 90.0F, 1.0F, 0.0F, 0.0F);
      double scale = 5.0;
      GL11.glScaled(age * scale, 1.0, age * scale);
      GL11.glTranslated(0.0, bullet.beamLength, 0.0);
      GL11.glRotatef(-90.0F, 0.0F, 0.0F, 1.0F);
      renderBulletStandard(Tessellator.instance, 11195109, 16777215, bullet.beamLength, true);
      GL11.glPopMatrix();
      RenderArcFurnace.fullbright(false);
   };
   public static BiConsumer<EntityBulletBeamBase, Float> RENDER_LASER_RED = (bullet, interp) -> renderStandardLaser(bullet, interp, 128, 21, 21);
   public static BiConsumer<EntityBulletBeamBase, Float> RENDER_LASER_EMERALD = (bullet, interp) -> renderStandardLaser(bullet, interp, 21, 128, 21);
   public static BiConsumer<EntityBulletBeamBase, Float> RENDER_LASER_CYAN = (bullet, interp) -> renderStandardLaser(bullet, interp, 21, 21, 128);
   public static BiConsumer<EntityBulletBeamBase, Float> RENDER_LASER_PURPLE = (bullet, interp) -> renderStandardLaser(bullet, interp, 96, 21, 128);
   public static BiConsumer<EntityBulletBeamBase, Float> RENDER_LASER_WHITE = (bullet, interp) -> renderStandardLaser(bullet, interp, 21, 21, 21);
   public static BiConsumer<EntityBulletBeamBase, Float> RENDER_FOLLY = (bullet, interp) -> {
      double age = MathHelper.clamp_double(1.0 - (bullet.ticksExisted - 2.0 + interp.floatValue()) / bullet.getBulletConfig().expires, 0.0, 1.0);
      RenderArcFurnace.fullbright(true);
      GL11.glPushMatrix();
      renderFlareSprite(bullet, interp, 1.0F, 1.0F, 1.0F, (1.0 - age) * 7.5 + 1.5, 0.5F * (float)age, 0.75F * (float)age);
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      GL11.glBlendFunc(770, 1);
      GL11.glAlphaFunc(516, 0.0F);
      GL11.glRotatef(180.0F - bullet.rotationYaw, 0.0F, 1.0F, 0.0F);
      GL11.glRotatef(-bullet.rotationPitch - 90.0F, 1.0F, 0.0F, 0.0F);
      Vec3 delta = Vec3.createVectorHelper(0.0, bullet.beamLength, 0.0);
      GL11.glScaled((1.0 - age) * 25.0 + 2.5, 1.0, (1.0 - age) * 25.0 + 2.5);
      int colorInner = (int)(32.0 * age) << 16 | (int)(32.0 * age) << 8 | (int)(32.0 * age);
      BeamPronter.prontBeam(
         delta,
         BeamPronter.EnumWaveType.RANDOM,
         BeamPronter.EnumBeamType.SOLID,
         colorInner,
         colorInner,
         bullet.ticksExisted / 3,
         (int)(bullet.beamLength / 2.0 + 1.0),
         0.0F,
         8,
         0.0625F
      );
      GL11.glAlphaFunc(516, 0.1F);
      GL11.glDisable(3042);
      GL11.glPopMatrix();
      RenderArcFurnace.fullbright(false);
   };
   public static BiConsumer<EntityBulletBaseMK4, Float> RENDER_NUKE = (bullet, interp) -> {
      GL11.glPushMatrix();
      GL11.glScalef(0.125F, 0.125F, 0.125F);
      GL11.glRotated(-90.0, 0.0, 1.0, 0.0);
      GL11.glTranslatef(0.0F, -1.0F, 1.0F);
      GL11.glShadeModel(7425);
      Minecraft.getMinecraft().getTextureManager().bindTexture(ResourceManager.fatman_mininuke_tex);
      ResourceManager.fatman.renderPart("MiniNuke");
      GL11.glShadeModel(7424);
      GL11.glPopMatrix();
   };
   public static BiConsumer<EntityBulletBaseMK4, Float> RENDER_BOMB = (bullet, interp) -> {
      GL11.glPushMatrix();
      GL11.glScalef(0.0625F, 0.0625F, 0.0625F);
      GL11.glRotated(-90.0, 0.0, 1.0, 0.0);
      GL11.glTranslatef(0.0F, -1.0F, 1.0F);
      GL11.glShadeModel(7425);
      Minecraft.getMinecraft().getTextureManager().bindTexture(ResourceManager.cluster_submunition_tex);
      ResourceManager.fatman.renderPart("MiniNuke");
      GL11.glShadeModel(7424);
      GL11.glPopMatrix();
   };
   public static BiConsumer<EntityBulletBaseMK4, Float> RENDER_NUKE_BALEFIRE = (bullet, interp) -> {
      GL11.glPushMatrix();
      GL11.glScalef(0.125F, 0.125F, 0.125F);
      GL11.glRotated(-90.0, 0.0, 1.0, 0.0);
      GL11.glTranslatef(0.0F, -1.0F, 1.0F);
      GL11.glShadeModel(7425);
      ItemRenderFatMan.renderBalefire(interp);
      GL11.glShadeModel(7424);
      GL11.glPopMatrix();
   };
   public static BiConsumer<EntityBulletBaseMK4, Float> RENDER_HIVE = (bullet, interp) -> {
      GL11.glPushMatrix();
      GL11.glScalef(0.125F, 0.125F, 0.125F);
      GL11.glRotated(90.0, 0.0, -1.0, 0.0);
      GL11.glTranslatef(0.0F, 0.0F, 3.5F);
      GL11.glShadeModel(7425);
      Minecraft.getMinecraft().getTextureManager().bindTexture(ResourceManager.panzerschreck_tex);
      ResourceManager.panzerschreck.renderPart("Rocket");
      GL11.glShadeModel(7424);
      GL11.glPopMatrix();
   };
   public static BiConsumer<EntityBulletBaseMK4, Float> RENDER_CT_HOOK = (bullet, interp) -> {
      GL11.glPushMatrix();
      GL11.glRotatef(bullet.prevRotationYaw + (bullet.rotationYaw - bullet.prevRotationYaw) * interp - 90.0F, 0.0F, 1.0F, 0.0F);
      GL11.glRotatef(bullet.prevRotationPitch + (bullet.rotationPitch - bullet.prevRotationPitch) * interp + 180.0F, 0.0F, 0.0F, 1.0F);
      GL11.glScalef(0.125F, 0.125F, 0.125F);
      GL11.glRotated(90.0, 0.0, -1.0, 0.0);
      GL11.glRotated(180.0, 0.0, 0.0, 1.0);
      GL11.glTranslatef(0.0F, 0.0F, -6.0F);
      GL11.glShadeModel(7425);
      Minecraft.getMinecraft().renderEngine.bindTexture(ResourceManager.charge_thrower_hook_tex);
      ResourceManager.charge_thrower.renderPart("Hook");
      GL11.glShadeModel(7424);
      GL11.glPopMatrix();
      if (bullet.getThrower() instanceof EntityPlayer) {
         EntityPlayer player = (EntityPlayer)bullet.getThrower();
         if (player.getHeldItem() != null
            && player.getHeldItem().getItem() == ModItems.gun_charge_thrower
            && ItemGunChargeThrower.getLastHook(player.getHeldItem()) == bullet.getEntityId()) {
            renderWire(bullet, interp);
         }
      }
   };
   public static BiConsumer<EntityBulletBaseMK4, Float> RENDER_CT_MORTAR = (bullet, interp) -> {
      GL11.glPushMatrix();
      GL11.glScalef(0.125F, 0.125F, 0.125F);
      GL11.glRotated(90.0, 0.0, -1.0, 0.0);
      GL11.glRotated(180.0, 0.0, 0.0, 1.0);
      GL11.glTranslatef(0.0F, 0.0F, -6.0F);
      GL11.glShadeModel(7425);
      Minecraft.getMinecraft().renderEngine.bindTexture(ResourceManager.charge_thrower_mortar_tex);
      ResourceManager.charge_thrower.renderPart("Mortar");
      GL11.glShadeModel(7424);
      GL11.glPopMatrix();
   };
   public static BiConsumer<EntityBulletBaseMK4, Float> RENDER_CT_MORTAR_CHARGE = (bullet, interp) -> {
      GL11.glPushMatrix();
      GL11.glScalef(0.125F, 0.125F, 0.125F);
      GL11.glRotated(90.0, 0.0, -1.0, 0.0);
      GL11.glRotated(180.0, 0.0, 0.0, 1.0);
      GL11.glTranslatef(0.0F, 0.0F, -6.0F);
      GL11.glShadeModel(7425);
      Minecraft.getMinecraft().renderEngine.bindTexture(ResourceManager.charge_thrower_mortar_tex);
      ResourceManager.charge_thrower.renderPart("Mortar");
      ResourceManager.charge_thrower.renderPart("Oomph");
      GL11.glShadeModel(7424);
      GL11.glPopMatrix();
   };

   public static void renderBulletStandard(Tessellator tess, int dark, int light, double length, boolean fullbright) {
      renderBulletStandard(tess, dark, light, length, 0.03125, 0.0078125, fullbright);
   }

   public static void renderBulletStandard(Tessellator tess, int dark, int light, double length, double widthF, double widthB, boolean fullbright) {
      GL11.glDisable(3553);
      GL11.glDisable(2884);
      GL11.glDisable(2896);
      GL11.glShadeModel(7425);
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      tess.startDrawingQuads();
      if (fullbright) {
         tess.setBrightness(240);
      }

      tess.setNormal(0.0F, 1.0F, 0.0F);
      tess.setColorOpaque_I(dark);
      tess.addVertex(length, widthB, -widthB);
      tess.addVertex(length, widthB, widthB);
      tess.setColorOpaque_I(light);
      tess.addVertex(0.0, widthF, widthF);
      tess.addVertex(0.0, widthF, -widthF);
      tess.setColorOpaque_I(dark);
      tess.addVertex(length, -widthB, -widthB);
      tess.addVertex(length, -widthB, widthB);
      tess.setColorOpaque_I(light);
      tess.addVertex(0.0, -widthF, widthF);
      tess.addVertex(0.0, -widthF, -widthF);
      tess.setColorOpaque_I(dark);
      tess.addVertex(length, -widthB, widthB);
      tess.addVertex(length, widthB, widthB);
      tess.setColorOpaque_I(light);
      tess.addVertex(0.0, widthF, widthF);
      tess.addVertex(0.0, -widthF, widthF);
      tess.setColorOpaque_I(dark);
      tess.addVertex(length, -widthB, -widthB);
      tess.addVertex(length, widthB, -widthB);
      tess.setColorOpaque_I(light);
      tess.addVertex(0.0, widthF, -widthF);
      tess.addVertex(0.0, -widthF, -widthF);
      tess.setColorOpaque_I(dark);
      tess.addVertex(length, widthB, widthB);
      tess.addVertex(length, widthB, -widthB);
      tess.addVertex(length, -widthB, -widthB);
      tess.addVertex(length, -widthB, widthB);
      tess.setColorOpaque_I(light);
      tess.addVertex(0.0, widthF, widthF);
      tess.addVertex(0.0, widthF, -widthF);
      tess.addVertex(0.0, -widthF, -widthF);
      tess.addVertex(0.0, -widthF, widthF);
      tess.draw();
      GL11.glShadeModel(7424);
      GL11.glEnable(2896);
      GL11.glEnable(2884);
      GL11.glEnable(3553);
   }

   public static void renderFlare(Entity bullet, float interp, float r, float g, float b) {
      if (bullet.ticksExisted >= 2) {
         RenderArcFurnace.fullbright(true);
         boolean fog = GL11.glIsEnabled(2912);
         GL11.glDisable(2912);
         double scale = Math.min(5.0, (bullet.ticksExisted + interp - 2.0F) * 0.5) * (0.8 + bullet.worldObj.rand.nextDouble() * 0.4);
         renderFlareSprite(bullet, interp, r, g, b, scale, 0.5F, 0.75F);
         if (fog) {
            GL11.glEnable(2912);
         }

         RenderArcFurnace.fullbright(false);
      }
   }

   public static void renderFlareSprite(Entity bullet, float interp, float r, float g, float b, double scale, float outerAlpha, float innerAlpha) {
      GL11.glPushMatrix();
      GL11.glEnable(3042);
      GL11.glBlendFunc(770, 1);
      GL11.glAlphaFunc(516, 0.0F);
      GL11.glDisable(3008);
      GL11.glDepthMask(false);
      RenderHelper.disableStandardItemLighting();
      Minecraft.getMinecraft().getTextureManager().bindTexture(flare);
      Tessellator tess = Tessellator.instance;
      tess.startDrawingQuads();
      float f1 = ActiveRenderInfo.rotationX;
      float f2 = ActiveRenderInfo.rotationZ;
      float f3 = ActiveRenderInfo.rotationYZ;
      float f4 = ActiveRenderInfo.rotationXY;
      float f5 = ActiveRenderInfo.rotationXZ;
      double posX = 0.0;
      double posY = 0.0;
      double posZ = 0.0;
      tess.setColorRGBA_F(r, g, b, outerAlpha);
      tess.addVertexWithUV(posX - f1 * scale - f3 * scale, posY - f5 * scale, posZ - f2 * scale - f4 * scale, 1.0, 1.0);
      tess.addVertexWithUV(posX - f1 * scale + f3 * scale, posY + f5 * scale, posZ - f2 * scale + f4 * scale, 1.0, 0.0);
      tess.addVertexWithUV(posX + f1 * scale + f3 * scale, posY + f5 * scale, posZ + f2 * scale + f4 * scale, 0.0, 0.0);
      tess.addVertexWithUV(posX + f1 * scale - f3 * scale, posY - f5 * scale, posZ + f2 * scale - f4 * scale, 0.0, 1.0);
      scale *= 0.5;
      tess.setColorRGBA_F(1.0F, 1.0F, 1.0F, innerAlpha);
      tess.addVertexWithUV(posX - f1 * scale - f3 * scale, posY - f5 * scale, posZ - f2 * scale - f4 * scale, 1.0, 1.0);
      tess.addVertexWithUV(posX - f1 * scale + f3 * scale, posY + f5 * scale, posZ - f2 * scale + f4 * scale, 1.0, 0.0);
      tess.addVertexWithUV(posX + f1 * scale + f3 * scale, posY + f5 * scale, posZ + f2 * scale + f4 * scale, 0.0, 0.0);
      tess.addVertexWithUV(posX + f1 * scale - f3 * scale, posY - f5 * scale, posZ + f2 * scale - f4 * scale, 0.0, 1.0);
      tess.draw();
      GL11.glDepthMask(true);
      GL11.glEnable(3008);
      RenderHelper.enableStandardItemLighting();
      GL11.glAlphaFunc(516, 0.1F);
      GL11.glDisable(3042);
      GL11.glPopMatrix();
   }

   public static void renderStandardLaser(EntityBulletBeamBase bullet, float interp, int r, int g, int b) {
      RenderArcFurnace.fullbright(true);
      GL11.glPushMatrix();
      GL11.glRotatef(180.0F - bullet.rotationYaw, 0.0F, 1.0F, 0.0F);
      GL11.glRotatef(-bullet.rotationPitch - 90.0F, 1.0F, 0.0F, 0.0F);
      Vec3 delta = Vec3.createVectorHelper(0.0, bullet.beamLength, 0.0);
      double age = MathHelper.clamp_double(1.0 - (bullet.ticksExisted - 2.0 + interp) / bullet.getBulletConfig().expires, 0.0, 1.0);
      GL11.glScaled(age / 2.0 + 0.5, 1.0, age / 2.0 + 0.5);
      int colorInner = (int)(r * age) << 16 | (int)(g * age) << 8 | (int)(b * age);
      BeamPronter.prontBeam(
         delta,
         BeamPronter.EnumWaveType.RANDOM,
         BeamPronter.EnumBeamType.SOLID,
         colorInner,
         colorInner,
         bullet.ticksExisted / 3,
         (int)(bullet.beamLength / 2.0 + 1.0),
         0.0F,
         4,
         0.025F
      );
      GL11.glPopMatrix();
      RenderArcFurnace.fullbright(false);
   }

   public static void renderWire(EntityBulletBaseMK4 bullet, float interp) {
      Minecraft.getMinecraft().getTextureManager().bindTexture(ResourceManager.wire_greyscale_tex);
      double bx = bullet.prevPosX + (bullet.posX - bullet.prevPosX) * interp;
      double by = bullet.prevPosY + (bullet.posY - bullet.prevPosY) * interp;
      double bz = bullet.prevPosZ + (bullet.posZ - bullet.prevPosZ) * interp;
      Entity thrower = bullet.getThrower();
      double x = thrower.prevPosX + (thrower.posX - thrower.prevPosX) * interp;
      double y = thrower.prevPosY + (thrower.posY - thrower.prevPosY) * interp;
      double z = thrower.prevPosZ + (thrower.posZ - thrower.prevPosZ) * interp;
      double eyaw = thrower.prevRotationYaw + (thrower.rotationYaw - thrower.prevRotationYaw) * interp;
      double epitch = thrower.prevRotationPitch + (thrower.rotationPitch - thrower.prevRotationPitch) * interp;
      Vec3 offset = Vec3.createVectorHelper(0.125, 0.25, -0.75);
      offset.rotateAroundX((float)(-epitch) / 180.0F * (float) Math.PI);
      offset.rotateAroundY((float)(-eyaw) / 180.0F * (float) Math.PI);
      Vec3 target = Vec3.createVectorHelper(x - offset.xCoord, y + thrower.getEyeHeight() - offset.yCoord, z - offset.zCoord);
      GL11.glDisable(2896);
      GL11.glDisable(2884);
      double deltaX = target.xCoord - bx;
      double deltaY = target.yCoord - by;
      double deltaZ = target.zCoord - bz;
      Vec3 delta = Vec3.createVectorHelper(deltaX, deltaY, deltaZ);
      Tessellator tess = Tessellator.instance;
      tess.startDrawingQuads();
      int count = 10;
      double hang = Math.min(delta.lengthVector() / 15.0, 0.5);
      double girth = 0.03125;
      double hyp = Math.sqrt(delta.xCoord * delta.xCoord + delta.zCoord * delta.zCoord);
      double yaw = Math.atan2(delta.xCoord, delta.zCoord);
      double pitch = Math.atan2(delta.yCoord, hyp);
      double rotator = Math.PI / 2;
      double newPitch = pitch + rotator;
      double newYaw = yaw + rotator;
      double iZ = Math.cos(yaw) * Math.cos(newPitch) * girth;
      double iX = Math.sin(yaw) * Math.cos(newPitch) * girth;
      double iY = Math.sin(newPitch) * girth;
      double jZ = Math.cos(newYaw) * girth;
      double jX = Math.sin(newYaw) * girth;

      for (float j = 0.0F; j < count; j++) {
         float k = j + 1.0F;
         double sagJ = Math.sin(j / count * Math.PI) * hang;
         double sagK = Math.sin(k / count * Math.PI) * hang;
         double sagMean = (sagJ + sagK) / 2.0;
         double ja = j + 0.5;
         double ix = bx + deltaX / count * ja;
         double iy = by + deltaY / count * ja - sagMean;
         double iz = bz + deltaZ / count * ja;
         int brightness = bullet.worldObj
            .getLightBrightnessForSkyBlocks(MathHelper.floor_double(ix), MathHelper.floor_double(iy), MathHelper.floor_double(iz), 0);
         tess.setBrightness(brightness);
         tess.setColorOpaque_I(6316128);
         drawLineSegment(
            tess,
            deltaX * j / count,
            deltaY * j / count - sagJ,
            deltaZ * j / count,
            deltaX * k / count,
            deltaY * k / count - sagK,
            deltaZ * k / count,
            iX,
            iY,
            iZ,
            jX,
            jZ
         );
      }

      tess.draw();
      GL11.glEnable(2896);
      GL11.glEnable(2884);
   }

   public static void drawLineSegment(
      Tessellator tessellator, double x, double y, double z, double a, double b, double c, double iX, double iY, double iZ, double jX, double jZ
   ) {
      double deltaX = a - x;
      double deltaY = b - y;
      double deltaZ = c - z;
      double length = Math.sqrt(deltaX * deltaX + deltaY * deltaY + deltaZ * deltaZ);
      int wrap = (int)Math.ceil(length * 8.0);
      if (deltaX + deltaZ < 0.0) {
         wrap *= -1;
         jZ *= -1.0;
         jX *= -1.0;
      }

      tessellator.addVertexWithUV(x + iX, y + iY, z + iZ, 0.0, 0.0);
      tessellator.addVertexWithUV(x - iX, y - iY, z - iZ, 0.0, 1.0);
      tessellator.addVertexWithUV(a - iX, b - iY, c - iZ, wrap, 1.0);
      tessellator.addVertexWithUV(a + iX, b + iY, c + iZ, wrap, 0.0);
      tessellator.addVertexWithUV(x + jX, y, z + jZ, 0.0, 0.0);
      tessellator.addVertexWithUV(x - jX, y, z - jZ, 0.0, 1.0);
      tessellator.addVertexWithUV(a - jX, b, c - jZ, wrap, 1.0);
      tessellator.addVertexWithUV(a + jX, b, c + jZ, wrap, 0.0);
   }
}

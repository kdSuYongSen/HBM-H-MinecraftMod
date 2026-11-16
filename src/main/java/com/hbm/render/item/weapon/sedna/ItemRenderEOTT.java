package com.hbm.render.item.weapon.sedna;

import com.hbm.items.weapon.sedna.ItemGunBaseNT;
import com.hbm.main.ResourceManager;
import com.hbm.render.anim.HbmAnimations;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.IItemRenderer.ItemRenderType;
import org.lwjgl.opengl.GL11;

public class ItemRenderEOTT extends ItemRenderWeaponBase {
   @Override
   public boolean isAkimbo(EntityLivingBase entity) {
      return true;
   }

   @Override
   protected float getTurnMagnitude(ItemStack stack) {
      return ItemGunBaseNT.getIsAiming(stack) ? 2.5F : -0.25F;
   }

   @Override
   public float getViewFOV(ItemStack stack, float fov) {
      float aimingProgress = ItemGunBaseNT.prevAimingProgress + (ItemGunBaseNT.aimingProgress - ItemGunBaseNT.prevAimingProgress) * interp;
      return fov * (1.0F - aimingProgress * 0.33F);
   }

   @Override
   public void setupFirstPerson(ItemStack stack) {
      GL11.glTranslated(0.0, 0.0, 1.0);
   }

   @Override
   public void renderFirstPerson(ItemStack stack) {
      ItemGunBaseNT gun = (ItemGunBaseNT)stack.getItem();
      float offset = 0.8F;

      for (int i = -1; i <= 1; i += 2) {
         Minecraft.getMinecraft().renderEngine.bindTexture(ResourceManager.eott_tex);
         int index = i == -1 ? 0 : 1;
         GL11.glPushMatrix();
         standardAimingTransform(stack, -1.0F * offset * i, -1.25F * offset, 1.25F * offset, 0.0, -0.65625, 0.125);
         double scale = 0.25;
         GL11.glScaled(scale, scale, scale);
         double[] equip = HbmAnimations.getRelevantTransformation("EQUIP", index);
         double[] rise = HbmAnimations.getRelevantTransformation("RISE", index);
         double[] recoil = HbmAnimations.getRelevantTransformation("RECOIL", index);
         double[] slide = HbmAnimations.getRelevantTransformation("SLIDE", index);
         double[] bullet = HbmAnimations.getRelevantTransformation("BULLET", index);
         double[] hammer = HbmAnimations.getRelevantTransformation("HAMMER", index);
         double[] roll = HbmAnimations.getRelevantTransformation("ROLL", index);
         double[] mag = HbmAnimations.getRelevantTransformation("MAG", index);
         double[] magroll = HbmAnimations.getRelevantTransformation("MAGROLL", index);
         double[] sight = HbmAnimations.getRelevantTransformation("SIGHT", index);
         GL11.glTranslated(0.0, rise[1], 0.0);
         GL11.glTranslated(0.0, 1.0, -2.25);
         GL11.glRotated(equip[0], 1.0, 0.0, 0.0);
         GL11.glTranslated(0.0, -1.0, 2.25);
         GL11.glTranslated(0.0, -1.0, -4.0);
         GL11.glRotated(recoil[0], 1.0, 0.0, 0.0);
         GL11.glTranslated(0.0, 1.0, 4.0);
         GL11.glTranslated(0.0, 1.0, 0.0);
         GL11.glRotated(roll[2] * i, 0.0, 0.0, 1.0);
         GL11.glTranslated(0.0, -1.0, 0.0);
         GL11.glShadeModel(7425);
         ResourceManager.aberrator.renderPart("Gun");
         GL11.glPushMatrix();
         GL11.glTranslated(0.0, 2.4375, -1.9375);
         GL11.glRotated(sight[0], 1.0, 0.0, 0.0);
         GL11.glTranslated(0.0, -2.4375, 1.9375);
         ResourceManager.aberrator.renderPart("Sight");
         GL11.glPopMatrix();
         GL11.glPushMatrix();
         GL11.glTranslated(mag[0] * i, mag[1], mag[2]);
         GL11.glTranslated(0.0, 1.0, 0.0);
         GL11.glRotated(magroll[2] * i, 0.0, 0.0, 1.0);
         GL11.glTranslated(0.0, -1.0, 0.0);
         ResourceManager.aberrator.renderPart("Magazine");
         GL11.glTranslated(bullet[0], bullet[1], bullet[2]);
         ResourceManager.aberrator.renderPart("Bullet");
         GL11.glPopMatrix();
         GL11.glPushMatrix();
         GL11.glTranslated(0.0, 0.0, slide[2]);
         ResourceManager.aberrator.renderPart("Slide");
         GL11.glPopMatrix();
         GL11.glPushMatrix();
         GL11.glTranslated(0.0, 1.25, -3.625);
         GL11.glRotated(-45.0 + hammer[0], 1.0, 0.0, 0.0);
         GL11.glTranslated(0.0, -1.25, 3.625);
         ResourceManager.aberrator.renderPart("Hammer");
         GL11.glPopMatrix();
         double smokeScale = 0.5;
         GL11.glPushMatrix();
         GL11.glTranslated(0.0, 2.0, 4.0);
         GL11.glRotated(recoil[0], -1.0, 0.0, 0.0);
         GL11.glRotated(roll[2] * i, 0.0, 0.0, -1.0);
         GL11.glRotated(90.0, 0.0, 1.0, 0.0);
         GL11.glScaled(smokeScale, smokeScale, smokeScale);
         renderSmokeNodes(gun.getConfig(stack, index).smokeNodes, 0.5);
         GL11.glPopMatrix();
         GL11.glShadeModel(7424);
         GL11.glPushMatrix();
         GL11.glTranslated(0.0, 2.0, 4.0);
         GL11.glRotated(90.0, 0.0, 1.0, 0.0);
         GL11.glRotated(90.0 * gun.shotRand, 1.0, 0.0, 0.0);
         GL11.glScaled(0.75, 0.75, 0.75);
         renderMuzzleFlash(gun.lastShot[index], 75, 7.5);
         GL11.glPopMatrix();
         GL11.glPushMatrix();
         GL11.glTranslated(0.0, 2.0, -1.5);
         GL11.glScaled(0.5, 0.5, 0.5);
         renderFireball(gun.lastShot[index]);
         GL11.glPopMatrix();
         GL11.glPopMatrix();
      }
   }

   @Override
   public void setupThirdPerson(ItemStack stack) {
      super.setupThirdPerson(stack);
      GL11.glTranslated(0.0, -1.0, 4.0);
      double scale = 1.5;
      GL11.glScaled(scale, scale, scale);
   }

   @Override
   public void setupThirdPersonAkimbo(ItemStack stack) {
      super.setupThirdPersonAkimbo(stack);
      GL11.glTranslated(0.0, -1.0, 4.0);
      double scale = 1.5;
      GL11.glScaled(scale, scale, scale);
   }

   @Override
   public void setupInv(ItemStack stack) {
      GL11.glScaled(1.0, 1.0, -1.0);
      GL11.glTranslated(8.0, 8.0, 0.0);
      double scale = 2.5;
      GL11.glScaled(scale, scale, scale);
   }

   @Override
   public void setupModTable(ItemStack stack) {
      double scale = -12.5;
      GL11.glScaled(scale, scale, scale);
      GL11.glRotated(90.0, 0.0, 1.0, 0.0);
      GL11.glTranslated(0.0, -1.0, 0.5);
   }

   @Override
   public void renderInv(ItemStack stack) {
      GL11.glEnable(2896);
      GL11.glShadeModel(7425);
      GL11.glTranslated(0.0, 1.0, 0.0);
      GL11.glPushMatrix();
      GL11.glRotated(225.0, 0.0, 0.0, 1.0);
      GL11.glRotated(90.0, 0.0, 1.0, 0.0);
      GL11.glRotated(25.0, 1.0, 0.0, 0.0);
      GL11.glRotated(45.0, 0.0, 1.0, 0.0);
      GL11.glTranslated(-1.0, 0.0, 0.0);
      Minecraft.getMinecraft().renderEngine.bindTexture(ResourceManager.eott_tex);
      ResourceManager.aberrator.renderPart("Gun");
      ResourceManager.aberrator.renderPart("Hammer");
      ResourceManager.aberrator.renderPart("Magazine");
      ResourceManager.aberrator.renderPart("Slide");
      ResourceManager.aberrator.renderPart("Sight");
      GL11.glPopMatrix();
      GL11.glTranslated(0.0, 0.0, 5.0);
      GL11.glPushMatrix();
      GL11.glRotated(225.0, 0.0, 0.0, 1.0);
      GL11.glRotated(-90.0, 0.0, 1.0, 0.0);
      GL11.glRotated(-90.0, 1.0, 0.0, 0.0);
      GL11.glRotated(25.0, 1.0, 0.0, 0.0);
      GL11.glRotated(-45.0, 0.0, 1.0, 0.0);
      GL11.glTranslated(1.0, 0.0, 0.0);
      Minecraft.getMinecraft().renderEngine.bindTexture(ResourceManager.eott_tex);
      ResourceManager.aberrator.renderPart("Gun");
      ResourceManager.aberrator.renderPart("Hammer");
      ResourceManager.aberrator.renderPart("Magazine");
      ResourceManager.aberrator.renderPart("Slide");
      ResourceManager.aberrator.renderPart("Sight");
      GL11.glPopMatrix();
      GL11.glShadeModel(7424);
   }

   @Override
   public void renderEquipped(ItemStack stack, Object... data) {
      GL11.glShadeModel(7425);
      Minecraft.getMinecraft().renderEngine.bindTexture(ResourceManager.eott_tex);
      ResourceManager.aberrator.renderPart("Gun");
      ResourceManager.aberrator.renderPart("Hammer");
      ResourceManager.aberrator.renderPart("Magazine");
      ResourceManager.aberrator.renderPart("Slide");
      ResourceManager.aberrator.renderPart("Sight");
      GL11.glShadeModel(7424);
      EntityLivingBase ent = (EntityLivingBase)data[1];
      double shotRand = 0.0;
      long shot;
      if (ent == Minecraft.getMinecraft().thePlayer) {
         ItemGunBaseNT gun = (ItemGunBaseNT)stack.getItem();
         shot = gun.lastShot[1];
         shotRand = gun.shotRand;
      } else {
         shot = ItemRenderWeaponBase.flashMap.getOrDefault(ent, -1L);
         if (shot < 0L) {
            return;
         }
      }

      GL11.glPushMatrix();
      GL11.glTranslated(0.0, 2.0, 4.0);
      GL11.glRotated(90.0, 0.0, 1.0, 0.0);
      GL11.glRotated(90.0 * shotRand, 1.0, 0.0, 0.0);
      GL11.glScaled(0.75, 0.75, 0.75);
      renderMuzzleFlash(shot, 75, 7.5);
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      GL11.glTranslated(0.0, 2.0, -1.5);
      GL11.glScaled(0.5, 0.5, 0.5);
      renderFireball(shot);
      GL11.glPopMatrix();
   }

   @Override
   public void renderEquippedAkimbo(ItemStack stack, EntityLivingBase ent) {
      GL11.glShadeModel(7425);
      Minecraft.getMinecraft().renderEngine.bindTexture(ResourceManager.eott_tex);
      ResourceManager.aberrator.renderPart("Gun");
      ResourceManager.aberrator.renderPart("Hammer");
      ResourceManager.aberrator.renderPart("Magazine");
      ResourceManager.aberrator.renderPart("Slide");
      ResourceManager.aberrator.renderPart("Sight");
      GL11.glShadeModel(7424);
      double shotRand = 0.0;
      long shot;
      if (ent == Minecraft.getMinecraft().thePlayer) {
         ItemGunBaseNT gun = (ItemGunBaseNT)stack.getItem();
         shot = gun.lastShot[0];
         shotRand = gun.shotRand;
      } else {
         shot = ItemRenderWeaponBase.flashMap.getOrDefault(ent, -1L);
         if (shot < 0L) {
            return;
         }
      }

      GL11.glPushMatrix();
      GL11.glTranslated(0.0, 2.0, 4.0);
      GL11.glRotated(90.0, 0.0, 1.0, 0.0);
      GL11.glRotated(90.0 * shotRand, 1.0, 0.0, 0.0);
      GL11.glScaled(0.75, 0.75, 0.75);
      renderMuzzleFlash(shot, 75, 7.5);
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      GL11.glTranslated(0.0, 2.0, -1.5);
      GL11.glScaled(0.5, 0.5, 0.5);
      renderFireball(shot);
      GL11.glPopMatrix();
   }

   @Override
   public void renderModTable(ItemStack stack, int index) {
      this.renderOther(stack, ItemRenderType.INVENTORY);
   }

   @Override
   public void renderEntity(ItemStack stack) {
      GL11.glEnable(2896);
      GL11.glShadeModel(7425);
      GL11.glPushMatrix();
      Minecraft.getMinecraft().renderEngine.bindTexture(ResourceManager.eott_tex);
      GL11.glTranslated(-1.0, 1.0, 0.0);
      ResourceManager.aberrator.renderPart("Gun");
      ResourceManager.aberrator.renderPart("Hammer");
      ResourceManager.aberrator.renderPart("Magazine");
      ResourceManager.aberrator.renderPart("Slide");
      ResourceManager.aberrator.renderPart("Sight");
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      GL11.glTranslated(1.0, 1.0, 0.0);
      ResourceManager.aberrator.renderPart("Gun");
      ResourceManager.aberrator.renderPart("Hammer");
      ResourceManager.aberrator.renderPart("Magazine");
      ResourceManager.aberrator.renderPart("Slide");
      ResourceManager.aberrator.renderPart("Sight");
      GL11.glPopMatrix();
      GL11.glShadeModel(7424);
   }

   @Override
   public void renderOther(ItemStack stack, ItemRenderType type, Object... data) {
      GL11.glEnable(2896);
      GL11.glAlphaFunc(516, 0.0F);
      GL11.glEnable(3008);
      GL11.glShadeModel(7425);
      Minecraft.getMinecraft().renderEngine.bindTexture(ResourceManager.eott_tex);
      ResourceManager.aberrator.renderPart("Gun");
      ResourceManager.aberrator.renderPart("Hammer");
      ResourceManager.aberrator.renderPart("Magazine");
      ResourceManager.aberrator.renderPart("Slide");
      ResourceManager.aberrator.renderPart("Sight");
      GL11.glShadeModel(7424);
   }

   public static void renderFireball(long lastShot) {
      Tessellator tess = Tessellator.instance;
      int flash = 150;
      if (System.currentTimeMillis() - lastShot < flash) {
         GL11.glEnable(3042);
         GL11.glBlendFunc(770, 1);
         GL11.glDisable(2884);
         GL11.glPushMatrix();
         double fire = (double)(System.currentTimeMillis() - lastShot) / flash;
         double height = 5.0 * fire;
         double length = 10.0 * fire;
         double offset = 1.0 * fire;
         double lengthOffset = -1.125;
         Minecraft.getMinecraft().renderEngine.bindTexture(flash_plume);
         tess.startDrawingQuads();
         tess.setBrightness(240);
         tess.setNormal(0.0F, 1.0F, 0.0F);
         tess.setColorRGBA_F(1.0F, 1.0F, 1.0F, 1.0F);
         tess.addVertexWithUV(height, -offset, 0.0, 0.0, 1.0);
         tess.addVertexWithUV(-height, -offset, 0.0, 1.0, 1.0);
         tess.addVertexWithUV(-height, -offset + length, -lengthOffset, 1.0, 0.0);
         tess.addVertexWithUV(height, -offset + length, -lengthOffset, 0.0, 0.0);
         tess.addVertexWithUV(height, -offset, 0.0, 0.0, 1.0);
         tess.addVertexWithUV(-height, -offset, 0.0, 1.0, 1.0);
         tess.addVertexWithUV(-height, -offset + length, lengthOffset, 1.0, 0.0);
         tess.addVertexWithUV(height, -offset + length, lengthOffset, 0.0, 0.0);
         tess.draw();
         GL11.glPopMatrix();
         GL11.glDisable(3042);
         GL11.glEnable(2884);
      }
   }
}

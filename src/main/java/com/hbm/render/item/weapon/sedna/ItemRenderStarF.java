package com.hbm.render.item.weapon.sedna;

import com.hbm.items.weapon.sedna.ItemGunBaseNT;
import com.hbm.items.weapon.sedna.mods.XWeaponModManager;
import com.hbm.main.ResourceManager;
import com.hbm.render.anim.HbmAnimations;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.IItemRenderer.ItemRenderType;
import org.lwjgl.opengl.GL11;

public class ItemRenderStarF extends ItemRenderWeaponBase {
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
      GL11.glTranslated(0.0, 0.0, 0.875);
      float offset = 0.8F;
      standardAimingTransform(stack, -1.75F * offset, -1.75F * offset, 2.5F * offset, 0.0, -0.953125, 1.0);
   }

   @Override
   public void renderFirstPerson(ItemStack stack) {
      ItemGunBaseNT gun = (ItemGunBaseNT)stack.getItem();
      Minecraft.getMinecraft().renderEngine.bindTexture(ResourceManager.star_f_tex);
      double scale = 0.25;
      GL11.glScaled(scale, scale, scale);
      double[] equip = HbmAnimations.getRelevantTransformation("EQUIP");
      double[] recoil = HbmAnimations.getRelevantTransformation("RECOIL");
      double[] hammer = HbmAnimations.getRelevantTransformation("HAMMER");
      double[] tilt = HbmAnimations.getRelevantTransformation("TILT");
      double[] turn = HbmAnimations.getRelevantTransformation("TURN");
      double[] mag = HbmAnimations.getRelevantTransformation("MAG");
      double[] bullet = HbmAnimations.getRelevantTransformation("BULLET");
      double[] slide = HbmAnimations.getRelevantTransformation("SLIDE");
      GL11.glTranslated(0.0, -2.0, -8.0);
      GL11.glRotated(equip[0], 1.0, 0.0, 0.0);
      GL11.glTranslated(0.0, 2.0, 8.0);
      GL11.glTranslated(0.0, 1.0, -3.0);
      GL11.glRotated(turn[2], 0.0, 0.0, 1.0);
      GL11.glRotated(tilt[0], 1.0, 0.0, 0.0);
      GL11.glTranslated(0.0, -1.0, 3.0);
      GL11.glTranslated(0.0, 0.0, recoil[2]);
      GL11.glShadeModel(7425);
      ResourceManager.star_f.renderPart("Gun");
      GL11.glPushMatrix();
      GL11.glTranslated(0.0, 1.75, -4.25);
      GL11.glRotated(60.0 * (hammer[0] - 1.0), 1.0, 0.0, 0.0);
      GL11.glTranslated(0.0, -1.75, 4.25);
      ResourceManager.star_f.renderPart("Hammer");
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      GL11.glTranslated(0.0, 0.0, slide[2] * 2.3125);
      ResourceManager.star_f.renderPart("Slide");
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      GL11.glTranslated(mag[0], mag[1], mag[2]);
      ResourceManager.star_f.renderPart("Mag");
      GL11.glTranslated(bullet[0], bullet[1], bullet[2]);
      ResourceManager.star_f.renderPart("Bullet");
      GL11.glPopMatrix();
      if (this.hasSilencer(stack)) {
         GL11.glPushMatrix();
         GL11.glTranslated(0.0, 2.375, -0.25);
         Minecraft.getMinecraft().renderEngine.bindTexture(ResourceManager.uzi_tex);
         ResourceManager.uzi.renderPart("Silencer");
         GL11.glPopMatrix();
      } else {
         double smokeScale = 0.5;
         GL11.glPushMatrix();
         GL11.glTranslated(0.0, 3.0, 6.125);
         GL11.glRotated(90.0, 0.0, 1.0, 0.0);
         GL11.glScaled(smokeScale, smokeScale, smokeScale);
         renderSmokeNodes(gun.getConfig(stack, 0).smokeNodes, 0.75);
         GL11.glPopMatrix();
         GL11.glShadeModel(7424);
         GL11.glPushMatrix();
         GL11.glTranslated(0.0, 3.0, 6.125);
         GL11.glScaled(0.75, 0.75, 0.75);
         GL11.glRotated(90.0, 0.0, 1.0, 0.0);
         GL11.glRotated(90.0 * gun.shotRand, 1.0, 0.0, 0.0);
         renderMuzzleFlash(gun.lastShot[0], 75, 7.5);
         GL11.glPopMatrix();
      }
   }

   @Override
   public void setupThirdPerson(ItemStack stack) {
      super.setupThirdPerson(stack);
      GL11.glTranslated(0.0, -0.25, 1.75);
      double scale = 0.75;
      GL11.glScaled(scale, scale, scale);
   }

   @Override
   public void setupInv(ItemStack stack) {
      super.setupInv(stack);
      double scale = 1.5;
      GL11.glScaled(scale, scale, scale);
      GL11.glRotated(25.0, 1.0, 0.0, 0.0);
      GL11.glRotated(45.0, 0.0, 1.0, 0.0);
      GL11.glTranslated(-1.0, -0.5, 0.0);
   }

   @Override
   public void setupModTable(ItemStack stack) {
      double scale = -6.25;
      GL11.glScaled(scale, scale, scale);
      GL11.glRotated(90.0, 0.0, 1.0, 0.0);
      GL11.glTranslated(0.0, -0.25, -5.0);
   }

   @Override
   public void renderModTable(ItemStack stack, int index) {
      GL11.glEnable(2896);
      this.renderStandardGun(stack);
   }

   @Override
   public void renderOther(ItemStack stack, ItemRenderType type, Object... data) {
      GL11.glEnable(2896);
      boolean silenced = this.hasSilencer(stack);
      if (silenced && type == ItemRenderType.INVENTORY) {
         double scale = 0.625;
         GL11.glScaled(scale, scale, scale);
         GL11.glTranslated(0.0, 0.0, -6.0);
      }

      this.renderStandardGun(stack);
      if (type == ItemRenderType.EQUIPPED && !silenced) {
         EntityLivingBase ent = (EntityLivingBase)data[1];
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
         GL11.glTranslated(0.0, 3.0, 6.25);
         GL11.glScaled(0.75, 0.75, 0.75);
         GL11.glRotated(90.0, 0.0, 1.0, 0.0);
         GL11.glRotated(90.0 * shotRand, 1.0, 0.0, 0.0);
         renderMuzzleFlash(shot, 75, 7.5);
         GL11.glPopMatrix();
      }
   }

   public boolean hasSilencer(ItemStack stack) {
      return XWeaponModManager.hasUpgrade(stack, 0, 201);
   }

   public void renderStandardGun(ItemStack stack) {
      GL11.glShadeModel(7425);
      Minecraft.getMinecraft().renderEngine.bindTexture(ResourceManager.star_f_tex);
      ResourceManager.star_f.renderPart("Gun");
      ResourceManager.star_f.renderPart("Slide");
      ResourceManager.star_f.renderPart("Mag");
      ResourceManager.star_f.renderPart("Hammer");
      boolean silenced = this.hasSilencer(stack);
      if (silenced) {
         GL11.glTranslated(0.0, 2.375, -0.25);
         Minecraft.getMinecraft().renderEngine.bindTexture(ResourceManager.uzi_tex);
         ResourceManager.uzi.renderPart("Silencer");
      }

      GL11.glShadeModel(7424);
   }
}

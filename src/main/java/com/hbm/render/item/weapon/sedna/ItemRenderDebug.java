package com.hbm.render.item.weapon.sedna;

import com.hbm.items.weapon.sedna.ItemGunBaseNT;
import com.hbm.main.ResourceManager;
import com.hbm.render.anim.HbmAnimations;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.IItemRenderer.ItemRenderType;
import org.lwjgl.opengl.GL11;

public class ItemRenderDebug extends ItemRenderWeaponBase {
   @Override
   protected float getTurnMagnitude(ItemStack stack) {
      return ItemGunBaseNT.getIsAiming(stack) ? 2.5F : -0.25F;
   }

   @Override
   public void setupFirstPerson(ItemStack stack) {
      GL11.glTranslated(0.0, 0.0, 1.0);
      float offset = 0.8F;
      standardAimingTransform(stack, -1.0F * offset, -0.75F * offset, 1.0F * offset, 0.0, -0.484375, 0.0);
   }

   @Override
   public void renderFirstPerson(ItemStack stack) {
      ItemGunBaseNT gun = (ItemGunBaseNT)stack.getItem();
      double scale = 0.125;
      GL11.glScaled(scale, scale, scale);
      GL11.glRotated(90.0, 0.0, 1.0, 0.0);
      double[] equipSpin = HbmAnimations.getRelevantTransformation("ROTATE");
      double[] recoil = HbmAnimations.getRelevantTransformation("RECOIL");
      double[] reloadLift = HbmAnimations.getRelevantTransformation("RELOAD_LIFT");
      double[] reloadJolt = HbmAnimations.getRelevantTransformation("RELOAD_JOLT");
      double[] reloadTilt = HbmAnimations.getRelevantTransformation("RELAOD_TILT");
      double[] cylinderFlip = HbmAnimations.getRelevantTransformation("RELOAD_CYLINDER");
      double[] reloadBullets = HbmAnimations.getRelevantTransformation("RELOAD_BULLETS");
      GL11.glRotated(equipSpin[0], 0.0, 0.0, 1.0);
      standardAimingTransform(stack, 0.0, 0.0, recoil[2], -recoil[2], 0.0, 0.0);
      GL11.glRotated(recoil[2] * 10.0, 0.0, 0.0, 1.0);
      GL11.glShadeModel(7425);
      GL11.glPushMatrix();
      GL11.glTranslated(-9.0, 2.5, 0.0);
      GL11.glRotated(recoil[2] * -10.0, 0.0, 0.0, 1.0);
      renderSmokeNodes(gun.getConfig(stack, 0).smokeNodes, 0.5);
      GL11.glPopMatrix();
      GL11.glRotated(reloadLift[0], 0.0, 0.0, 1.0);
      GL11.glTranslated(reloadJolt[0], 0.0, 0.0);
      GL11.glRotated(reloadTilt[0], 1.0, 0.0, 0.0);
      Minecraft.getMinecraft().renderEngine.bindTexture(ResourceManager.debug_gun_tex);
      ResourceManager.lilmac.renderPart("Gun");
      GL11.glPushMatrix();
      GL11.glRotated(cylinderFlip[0], 1.0, 0.0, 0.0);
      ResourceManager.lilmac.renderPart("Pivot");
      GL11.glTranslated(0.0, 1.75, 0.0);
      GL11.glRotated(HbmAnimations.getRelevantTransformation("DRUM")[2] * -60.0, 1.0, 0.0, 0.0);
      GL11.glTranslated(0.0, -1.75, 0.0);
      ResourceManager.lilmac.renderPart("Cylinder");
      GL11.glTranslated(reloadBullets[0], reloadBullets[1], reloadBullets[2]);
      if (HbmAnimations.getRelevantTransformation("RELOAD_BULLETS_CON")[0] != 1.0) {
         ResourceManager.lilmac.renderPart("Bullets");
      }

      ResourceManager.lilmac.renderPart("Casings");
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      GL11.glTranslated(4.0, 1.25, 0.0);
      GL11.glRotated(-30.0 + 30.0 * HbmAnimations.getRelevantTransformation("HAMMER")[2], 0.0, 0.0, 1.0);
      GL11.glTranslated(-4.0, -1.25, 0.0);
      ResourceManager.lilmac.renderPart("Hammer");
      GL11.glPopMatrix();
      GL11.glShadeModel(7424);
      GL11.glPushMatrix();
      GL11.glTranslated(0.125, 2.5, 0.0);
      renderGapFlash(gun.lastShot[0]);
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      GL11.glTranslated(-9.5, 2.5, 0.0);
      GL11.glRotated(90.0 * gun.shotRand, 1.0, 0.0, 0.0);
      GL11.glPopMatrix();
   }

   @Override
   public void setupThirdPerson(ItemStack stack) {
      super.setupThirdPerson(stack);
      GL11.glScaled(0.75, 0.75, 0.75);
      GL11.glTranslated(0.0, 1.0, 3.0);
   }

   @Override
   public void setupInv(ItemStack stack) {
      super.setupInv(stack);
      double scale = 1.25;
      GL11.glScaled(scale, scale, scale);
      GL11.glRotated(25.0, 1.0, 0.0, 0.0);
      GL11.glRotated(45.0, 0.0, 1.0, 0.0);
   }

   @Override
   public void setupModTable(ItemStack stack) {
      double scale = -5.0;
      GL11.glScaled(scale, scale, scale);
      GL11.glRotated(90.0, 0.0, 1.0, 0.0);
   }

   @Override
   public void renderOther(ItemStack stack, ItemRenderType type, Object... data) {
      GL11.glRotated(90.0, 0.0, 1.0, 0.0);
      GL11.glEnable(2896);
      GL11.glAlphaFunc(516, 0.0F);
      GL11.glEnable(3008);
      GL11.glShadeModel(7425);
      Minecraft.getMinecraft().renderEngine.bindTexture(ResourceManager.debug_gun_tex);
      ResourceManager.lilmac.renderPart("Gun");
      ResourceManager.lilmac.renderPart("Cylinder");
      ResourceManager.lilmac.renderPart("Bullets");
      ResourceManager.lilmac.renderPart("Casings");
      ResourceManager.lilmac.renderPart("Pivot");
      ResourceManager.lilmac.renderPart("Hammer");
      GL11.glShadeModel(7424);
      if (type == ItemRenderType.EQUIPPED) {
         EntityLivingBase ent = (EntityLivingBase)data[1];
         long shot;
         if (ent == Minecraft.getMinecraft().thePlayer) {
            ItemGunBaseNT gun = (ItemGunBaseNT)stack.getItem();
            shot = gun.lastShot[0];
         } else {
            shot = ItemRenderWeaponBase.flashMap.getOrDefault(ent, -1L);
            if (shot < 0L) {
               return;
            }
         }

         GL11.glPushMatrix();
         GL11.glTranslated(0.125, 2.5, 0.0);
         renderGapFlash(shot);
         GL11.glPopMatrix();
      }
   }
}

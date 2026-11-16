package com.hbm.render.item.weapon.sedna;

import com.hbm.items.weapon.sedna.ItemGunBaseNT;
import com.hbm.main.ResourceManager;
import com.hbm.render.anim.HbmAnimations;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.IItemRenderer.ItemRenderType;
import org.lwjgl.opengl.GL11;

public class ItemRenderHangman extends ItemRenderWeaponBase {
   @Override
   protected float getTurnMagnitude(ItemStack stack) {
      return ItemGunBaseNT.getIsAiming(stack) ? 2.5F : -0.5F;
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
      standardAimingTransform(stack, -1.5F * offset, -0.875F * offset, 1.75F * offset, 0.0, -0.1875, 1.25);
   }

   @Override
   public void renderFirstPerson(ItemStack stack) {
      ItemGunBaseNT gun = (ItemGunBaseNT)stack.getItem();
      Minecraft.getMinecraft().renderEngine.bindTexture(ResourceManager.hangman_tex);
      float offset = 0.8F;
      double[] equip = HbmAnimations.getRelevantTransformation("EQUIP");
      double[] recoil = HbmAnimations.getRelevantTransformation("RECOIL");
      double[] roll = HbmAnimations.getRelevantTransformation("ROLL");
      double[] turn = HbmAnimations.getRelevantTransformation("TURN");
      double[] smack = HbmAnimations.getRelevantTransformation("SMACK");
      double[] lid = HbmAnimations.getRelevantTransformation("LID");
      double[] mag = HbmAnimations.getRelevantTransformation("MAG");
      double[] bullets = HbmAnimations.getRelevantTransformation("BULLETS");
      GL11.glTranslated(1.5F * offset, 0.0, -1.0);
      GL11.glRotated(turn[1], 0.0, 1.0, 0.0);
      GL11.glTranslated(-1.5F * offset, 0.0, 1.0);
      GL11.glRotated(roll[2], 0.0, 0.0, 1.0);
      GL11.glTranslated(smack[0], smack[1], smack[2]);
      double scale = 0.125;
      GL11.glScaled(scale, scale, scale);
      GL11.glTranslated(0.0, -4.0, -10.0);
      GL11.glRotated(equip[0], 1.0, 0.0, 0.0);
      GL11.glTranslated(0.0, 4.0, 10.0);
      GL11.glTranslated(0.0, 0.0, recoil[2]);
      GL11.glShadeModel(7425);
      ResourceManager.hangman.renderPart("Rifle");
      ResourceManager.hangman.renderPart("Internals");
      GL11.glPushMatrix();
      GL11.glTranslated(-2.1875, -1.75, 0.0);
      GL11.glRotated(lid[2], 0.0, 0.0, 1.0);
      GL11.glTranslated(2.1875, 1.75, 0.0);
      ResourceManager.hangman.renderPart("Lid");
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      GL11.glTranslated(mag[0], mag[1], mag[2]);
      ResourceManager.hangman.renderPart("Magazine");
      if (bullets[0] == 0.0) {
         ResourceManager.hangman.renderPart("Bullets");
      }

      GL11.glPopMatrix();
      double smokeScale = 1.5;
      GL11.glPushMatrix();
      GL11.glTranslated(0.0, 0.0, 29.0);
      GL11.glRotated(90.0, 0.0, 1.0, 0.0);
      GL11.glScaled(smokeScale, smokeScale, smokeScale);
      renderSmokeNodes(gun.getConfig(stack, 0).smokeNodes, 0.5);
      GL11.glPopMatrix();
      GL11.glShadeModel(7424);
      GL11.glPushMatrix();
      GL11.glTranslated(0.0, 0.0, 29.0);
      GL11.glRotated(90.0, 0.0, 1.0, 0.0);
      GL11.glRotated(90.0 * gun.shotRand, 1.0, 0.0, 0.0);
      GL11.glScaled(2.0, 2.0, 2.0);
      renderMuzzleFlash(gun.lastShot[0], 75, 7.5);
      GL11.glPopMatrix();
   }

   @Override
   public void setupThirdPerson(ItemStack stack) {
      super.setupThirdPerson(stack);
      double scale = 0.5;
      GL11.glScaled(scale, scale, scale);
      GL11.glTranslated(0.0, 4.25, 11.0);
   }

   @Override
   public void setupInv(ItemStack stack) {
      super.setupInv(stack);
      double scale = 0.375;
      GL11.glScaled(scale, scale, scale);
      GL11.glRotated(25.0, 1.0, 0.0, 0.0);
      GL11.glRotated(45.0, 0.0, 1.0, 0.0);
      GL11.glTranslated(-0.5, 2.5, 0.0);
   }

   @Override
   public void setupEntity(ItemStack stack) {
      double scale = 0.0625;
      GL11.glScaled(scale, scale, scale);
   }

   @Override
   public void setupModTable(ItemStack stack) {
      double scale = -2.5;
      GL11.glScaled(scale, scale, scale);
      GL11.glRotated(90.0, 0.0, 1.0, 0.0);
   }

   @Override
   public void renderOther(ItemStack stack, ItemRenderType type, Object... data) {
      GL11.glEnable(2896);
      GL11.glShadeModel(7425);
      Minecraft.getMinecraft().renderEngine.bindTexture(ResourceManager.hangman_tex);
      ResourceManager.hangman.renderAll();
      GL11.glShadeModel(7424);
      if (type == ItemRenderType.EQUIPPED) {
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
         GL11.glTranslated(0.0, 0.0, 29.0);
         GL11.glRotated(90.0, 0.0, 1.0, 0.0);
         GL11.glRotated(90.0 * shotRand, 1.0, 0.0, 0.0);
         GL11.glScaled(2.0, 2.0, 2.0);
         renderMuzzleFlash(shot, 75, 7.5);
         GL11.glPopMatrix();
      }
   }
}

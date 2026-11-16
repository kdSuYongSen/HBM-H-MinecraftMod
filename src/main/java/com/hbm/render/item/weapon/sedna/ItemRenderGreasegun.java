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

public class ItemRenderGreasegun extends ItemRenderWeaponBase {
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
      standardAimingTransform(stack, -1.5F * offset, -1.0F * offset, 1.75F * offset, 0.0, -0.328125, 1.125);
   }

   @Override
   public void renderFirstPerson(ItemStack stack) {
      ItemGunBaseNT gun = (ItemGunBaseNT)stack.getItem();
      Minecraft.getMinecraft().renderEngine.bindTexture(this.isRefurbished(stack) ? ResourceManager.greasegun_clean_tex : ResourceManager.greasegun_tex);
      double scale = 0.375;
      GL11.glScaled(scale, scale, scale);
      double[] equip = HbmAnimations.getRelevantTransformation("EQUIP");
      double[] stock = HbmAnimations.getRelevantTransformation("STOCK");
      double[] recoil = HbmAnimations.getRelevantTransformation("RECOIL");
      double[] flap = HbmAnimations.getRelevantTransformation("FLAP");
      double[] lift = HbmAnimations.getRelevantTransformation("LIFT");
      double[] handle = HbmAnimations.getRelevantTransformation("HANDLE");
      double[] mag = HbmAnimations.getRelevantTransformation("MAG");
      double[] turn = HbmAnimations.getRelevantTransformation("TURN");
      double[] bullet = HbmAnimations.getRelevantTransformation("BULLET");
      GL11.glTranslated(0.0, -3.0, -3.0);
      GL11.glRotated(equip[0], 1.0, 0.0, 0.0);
      GL11.glTranslated(0.0, 3.0, 3.0);
      GL11.glTranslated(0.0, -3.0, -3.0);
      GL11.glRotated(lift[0], 1.0, 0.0, 0.0);
      GL11.glTranslated(0.0, 3.0, 3.0);
      if (ItemGunBaseNT.aimingProgress < 1.0F) {
         GL11.glRotated(turn[2], 0.0, 0.0, 1.0);
      }

      GL11.glTranslated(0.0, 0.0, recoil[2]);
      GL11.glShadeModel(7425);
      ResourceManager.greasegun.renderPart("Gun");
      GL11.glPushMatrix();
      GL11.glTranslated(0.0, 0.0, -4.0 - stock[2]);
      ResourceManager.greasegun.renderPart("Stock");
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      GL11.glTranslated(mag[0], mag[1], mag[2]);
      ResourceManager.greasegun.renderPart("Magazine");
      if (bullet[0] != 1.0) {
         ResourceManager.greasegun.renderPart("Bullet");
      }

      GL11.glPopMatrix();
      GL11.glPushMatrix();
      GL11.glTranslated(0.0, -1.4375, -0.125);
      GL11.glRotated(handle[0], 1.0, 0.0, 0.0);
      GL11.glTranslated(0.0, 1.4375, 0.125);
      ResourceManager.greasegun.renderPart("Handle");
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      GL11.glTranslated(0.0, 0.53125, 0.0);
      GL11.glRotated(flap[2], 0.0, 0.0, 1.0);
      GL11.glTranslated(0.0, -0.5125, 0.0);
      ResourceManager.greasegun.renderPart("Flap");
      GL11.glPopMatrix();
      double smokeScale = 0.25;
      GL11.glPushMatrix();
      GL11.glTranslated(-0.25, 0.0, 1.5);
      GL11.glRotated(turn[2], 0.0, 0.0, -1.0);
      GL11.glRotated(90.0, 0.0, 1.0, 0.0);
      GL11.glScaled(smokeScale, smokeScale, smokeScale);
      renderSmokeNodes(gun.getConfig(stack, 0).smokeNodes, 1.0);
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      GL11.glTranslated(0.0, 0.0, 8.0);
      GL11.glRotated(turn[2], 0.0, 0.0, -1.0);
      GL11.glRotated(90.0, 0.0, 1.0, 0.0);
      GL11.glScaled(smokeScale, smokeScale, smokeScale);
      renderSmokeNodes(gun.getConfig(stack, 0).smokeNodes, 1.0);
      GL11.glPopMatrix();
      GL11.glShadeModel(7424);
      GL11.glPushMatrix();
      GL11.glTranslated(0.0, 0.0, 8.0);
      GL11.glRotated(90.0, 0.0, 1.0, 0.0);
      GL11.glRotated(90.0 * gun.shotRand, 1.0, 0.0, 0.0);
      GL11.glScaled(0.5, 0.5, 0.5);
      renderMuzzleFlash(gun.lastShot[0], 75, 7.5);
      GL11.glPopMatrix();
   }

   @Override
   public void setupThirdPerson(ItemStack stack) {
      super.setupThirdPerson(stack);
      GL11.glTranslated(0.0, 1.0, 3.0);
   }

   @Override
   public void setupInv(ItemStack stack) {
      super.setupInv(stack);
      double scale = 1.5;
      GL11.glScaled(scale, scale, scale);
      GL11.glRotated(25.0, 1.0, 0.0, 0.0);
      GL11.glRotated(45.0, 0.0, 1.0, 0.0);
      GL11.glTranslated(-0.5, 2.0, 0.0);
   }

   @Override
   public void setupModTable(ItemStack stack) {
      double scale = -7.5;
      GL11.glScaled(scale, scale, scale);
      GL11.glRotated(90.0, 0.0, 1.0, 0.0);
      GL11.glTranslated(0.0, 2.0, 0.0);
   }

   @Override
   public void renderOther(ItemStack stack, ItemRenderType type, Object... data) {
      GL11.glEnable(2896);
      GL11.glShadeModel(7425);
      Minecraft.getMinecraft().renderEngine.bindTexture(this.isRefurbished(stack) ? ResourceManager.greasegun_clean_tex : ResourceManager.greasegun_tex);
      ResourceManager.greasegun.renderAll();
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
         GL11.glTranslated(0.0, 0.0, 8.0);
         GL11.glRotated(90.0, 0.0, 1.0, 0.0);
         GL11.glRotated(90.0 * shotRand, 1.0, 0.0, 0.0);
         GL11.glScaled(0.5, 0.5, 0.5);
         renderMuzzleFlash(shot, 75, 7.5);
         GL11.glPopMatrix();
      }
   }

   public boolean isRefurbished(ItemStack stack) {
      return XWeaponModManager.hasUpgrade(stack, 0, 206);
   }
}

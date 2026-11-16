package com.hbm.render.item.weapon.sedna;

import com.hbm.items.weapon.sedna.ItemGunBaseNT;
import com.hbm.main.ResourceManager;
import com.hbm.render.anim.HbmAnimations;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.IItemRenderer.ItemRenderType;
import org.lwjgl.opengl.GL11;

public class ItemRenderDANI extends ItemRenderWeaponBase {
   @Override
   public boolean isAkimbo(EntityLivingBase entity) {
      return true;
   }

   @Override
   protected float getTurnMagnitude(ItemStack stack) {
      return ItemGunBaseNT.getIsAiming(stack) ? 2.5F : -0.25F;
   }

   @Override
   public void setupFirstPerson(ItemStack stack) {
      GL11.glTranslated(0.0, 0.0, 0.875);
   }

   @Override
   public void renderFirstPerson(ItemStack stack) {
      ItemGunBaseNT gun = (ItemGunBaseNT)stack.getItem();
      float offset = 0.8F;

      for (int i = -1; i <= 1; i += 2) {
         int index = i == -1 ? 0 : 1;
         Minecraft.getMinecraft().renderEngine.bindTexture(index == 0 ? ResourceManager.dani_celestial_tex : ResourceManager.dani_lunar_tex);
         GL11.glPushMatrix();
         standardAimingTransform(stack, -1.5F * offset * i, -0.75F * offset, 1.0F * offset, 0.0, -0.390625, 0.25);
         double scale = 0.125;
         GL11.glScaled(scale, scale, scale);
         GL11.glShadeModel(7425);
         double[] recoil = HbmAnimations.getRelevantTransformation("RECOIL", index);
         double[] reloadMove = HbmAnimations.getRelevantTransformation("RELOAD_MOVE", index);
         double[] reloadRot = HbmAnimations.getRelevantTransformation("RELOAD_ROT", index);
         double[] equip = HbmAnimations.getRelevantTransformation("EQUIP", index);
         GL11.glTranslated(recoil[0], recoil[1], recoil[2]);
         GL11.glRotated(recoil[2] * 10.0, 1.0, 0.0, 0.0);
         GL11.glTranslated(0.0, -2.0, -2.0);
         GL11.glRotated(equip[0], -1.0, 0.0, 0.0);
         GL11.glTranslated(0.0, 2.0, 2.0);
         GL11.glPushMatrix();
         GL11.glTranslated(0.0, 1.5, 9.25);
         GL11.glRotated(-recoil[2] * 10.0, 1.0, 0.0, 0.0);
         GL11.glRotated(90.0, 0.0, 1.0, 0.0);
         renderSmokeNodes(gun.getConfig(stack, index).smokeNodes, 0.5);
         GL11.glPopMatrix();
         GL11.glTranslated(reloadMove[0], reloadMove[1], reloadMove[2]);
         GL11.glRotated(reloadRot[0], 1.0, 0.0, 0.0);
         GL11.glRotated(reloadRot[2] * i, 0.0, 0.0, 1.0);
         GL11.glRotated(reloadRot[1] * i, 0.0, 1.0, 0.0);
         ResourceManager.bio_revolver.renderPart("Grip");
         GL11.glPushMatrix();
         GL11.glRotated(HbmAnimations.getRelevantTransformation("FRONT", index)[2], 1.0, 0.0, 0.0);
         ResourceManager.bio_revolver.renderPart("Barrel");
         GL11.glPushMatrix();
         GL11.glTranslated(0.0, 2.3125, -0.875);
         GL11.glRotated(HbmAnimations.getRelevantTransformation("LATCH", index)[2], 1.0, 0.0, 0.0);
         GL11.glTranslated(0.0, -2.3125, 0.875);
         ResourceManager.bio_revolver.renderPart("Latch");
         GL11.glPopMatrix();
         GL11.glPushMatrix();
         GL11.glTranslated(0.0, 1.0, 0.0);
         GL11.glRotated(HbmAnimations.getRelevantTransformation("DRUM", index)[2] * 60.0, 0.0, 0.0, 1.0);
         GL11.glTranslated(0.0, -1.0, 0.0);
         GL11.glTranslated(0.0, 0.0, HbmAnimations.getRelevantTransformation("DRUM_PUSH", index)[2]);
         ResourceManager.bio_revolver.renderPart("Drum");
         GL11.glPopMatrix();
         GL11.glPopMatrix();
         GL11.glPushMatrix();
         GL11.glTranslated(0.0, 0.0, -4.5);
         GL11.glRotated(-45.0 + 45.0 * HbmAnimations.getRelevantTransformation("HAMMER", index)[2], 1.0, 0.0, 0.0);
         GL11.glTranslated(0.0, 0.0, 4.5);
         ResourceManager.bio_revolver.renderPart("Hammer");
         GL11.glPopMatrix();
         GL11.glShadeModel(7424);
         GL11.glPushMatrix();
         GL11.glTranslated(0.0, 1.5, 9.25);
         GL11.glRotated(90.0, 0.0, 1.0, 0.0);
         renderMuzzleFlash(gun.lastShot[index], 75, 7.5);
         GL11.glPopMatrix();
         GL11.glPopMatrix();
      }
   }

   @Override
   public void setupThirdPerson(ItemStack stack) {
      super.setupThirdPerson(stack);
      GL11.glTranslated(0.0, 1.0, 3.0);
   }

   @Override
   public void setupThirdPersonAkimbo(ItemStack stack) {
      super.setupThirdPersonAkimbo(stack);
      GL11.glTranslated(0.0, 1.0, 3.0);
   }

   @Override
   public void setupInv(ItemStack stack) {
      GL11.glScaled(1.0, 1.0, -1.0);
      GL11.glTranslated(8.0, 6.0, 0.0);
      double scale = 1.125;
      GL11.glScaled(scale, scale, scale);
   }

   @Override
   public void setupModTable(ItemStack stack) {
      double scale = -5.0;
      GL11.glScaled(scale, scale, scale);
      GL11.glRotated(90.0, 0.0, 1.0, 0.0);
      GL11.glTranslated(0.0, 1.5, 0.0);
   }

   @Override
   public void renderInv(ItemStack stack) {
      GL11.glEnable(2896);
      GL11.glShadeModel(7425);
      GL11.glPushMatrix();
      GL11.glRotated(225.0, 0.0, 0.0, 1.0);
      GL11.glRotated(90.0, 0.0, 1.0, 0.0);
      GL11.glRotated(25.0, 1.0, 0.0, 0.0);
      GL11.glRotated(45.0, 0.0, 1.0, 0.0);
      GL11.glTranslated(2.0, 0.0, 0.0);
      Minecraft.getMinecraft().renderEngine.bindTexture(ResourceManager.dani_celestial_tex);
      ResourceManager.bio_revolver.renderAll();
      GL11.glPopMatrix();
      GL11.glTranslated(0.0, 0.0, 5.0);
      GL11.glPushMatrix();
      GL11.glRotated(225.0, 0.0, 0.0, 1.0);
      GL11.glRotated(-90.0, 0.0, 1.0, 0.0);
      GL11.glRotated(-90.0, 1.0, 0.0, 0.0);
      GL11.glRotated(25.0, 1.0, 0.0, 0.0);
      GL11.glRotated(-45.0, 0.0, 1.0, 0.0);
      GL11.glTranslated(-2.0, 0.0, 0.0);
      Minecraft.getMinecraft().renderEngine.bindTexture(ResourceManager.dani_lunar_tex);
      ResourceManager.bio_revolver.renderAll();
      GL11.glPopMatrix();
      GL11.glShadeModel(7424);
   }

   @Override
   public void renderEquipped(ItemStack stack, Object... data) {
      GL11.glShadeModel(7425);
      Minecraft.getMinecraft().renderEngine.bindTexture(ResourceManager.dani_lunar_tex);
      ResourceManager.bio_revolver.renderAll();
      GL11.glShadeModel(7424);
      EntityLivingBase ent = (EntityLivingBase)data[1];
      long shot;
      if (ent == Minecraft.getMinecraft().thePlayer) {
         ItemGunBaseNT gun = (ItemGunBaseNT)stack.getItem();
         shot = gun.lastShot[1];
      } else {
         shot = ItemRenderWeaponBase.flashMap.getOrDefault(ent, -1L);
         if (shot < 0L) {
            return;
         }
      }

      GL11.glPushMatrix();
      GL11.glTranslated(0.0, 1.5, 9.25);
      GL11.glRotated(90.0, 0.0, 1.0, 0.0);
      renderMuzzleFlash(shot, 75, 7.5);
      GL11.glPopMatrix();
   }

   @Override
   public void renderEquippedAkimbo(ItemStack stack, EntityLivingBase ent) {
      GL11.glShadeModel(7425);
      Minecraft.getMinecraft().renderEngine.bindTexture(ResourceManager.dani_celestial_tex);
      ResourceManager.bio_revolver.renderAll();
      GL11.glShadeModel(7424);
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
      GL11.glTranslated(0.0, 1.5, 9.25);
      GL11.glRotated(90.0, 0.0, 1.0, 0.0);
      renderMuzzleFlash(shot, 75, 7.5);
      GL11.glPopMatrix();
   }

   @Override
   public void renderModTable(ItemStack stack, int index) {
      GL11.glEnable(2896);
      GL11.glShadeModel(7425);
      Minecraft.getMinecraft().renderEngine.bindTexture(index == 1 ? ResourceManager.dani_celestial_tex : ResourceManager.dani_lunar_tex);
      ResourceManager.bio_revolver.renderAll();
      GL11.glShadeModel(7424);
   }

   @Override
   public void renderEntity(ItemStack stack) {
      GL11.glEnable(2896);
      GL11.glShadeModel(7425);
      GL11.glPushMatrix();
      GL11.glTranslated(-2.0, 1.0, 0.0);
      Minecraft.getMinecraft().renderEngine.bindTexture(ResourceManager.dani_lunar_tex);
      ResourceManager.bio_revolver.renderAll();
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      GL11.glTranslated(2.0, 1.0, 0.0);
      Minecraft.getMinecraft().renderEngine.bindTexture(ResourceManager.dani_celestial_tex);
      ResourceManager.bio_revolver.renderAll();
      GL11.glPopMatrix();
      GL11.glShadeModel(7424);
   }

   @Override
   public void renderOther(ItemStack stack, ItemRenderType type, Object... data) {
      GL11.glShadeModel(7425);
      Minecraft.getMinecraft().renderEngine.bindTexture(ResourceManager.dani_celestial_tex);
      ResourceManager.bio_revolver.renderAll();
      GL11.glShadeModel(7424);
   }
}

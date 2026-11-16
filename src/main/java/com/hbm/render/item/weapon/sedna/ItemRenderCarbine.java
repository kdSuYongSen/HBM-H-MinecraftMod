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

public class ItemRenderCarbine extends ItemRenderWeaponBase {
   @Override
   protected float getTurnMagnitude(ItemStack stack) {
      return ItemGunBaseNT.getIsAiming(stack) ? 2.5F : -0.5F;
   }

   @Override
   public float getViewFOV(ItemStack stack, float fov) {
      float aimingProgress = ItemGunBaseNT.prevAimingProgress + (ItemGunBaseNT.aimingProgress - ItemGunBaseNT.prevAimingProgress) * interp;
      return fov * (1.0F - aimingProgress * (this.isScoped(stack) ? 0.66F : 0.33F));
   }

   @Override
   public void setupFirstPerson(ItemStack stack) {
      GL11.glTranslated(0.0, 0.0, 0.875);
      float offset = 0.8F;
      if (this.isScoped(stack)) {
         standardAimingTransform(stack, -1.5F * offset, -1.5F * offset, 0.875F * offset, 0.0, -1.0, 0.25);
      } else {
         standardAimingTransform(stack, -1.5F * offset, -1.5F * offset, 0.875F * offset, 0.0, -0.78125, 0.25);
      }
   }

   @Override
   public void renderFirstPerson(ItemStack stack) {
      boolean isScoped = this.isScoped(stack);
      if (!isScoped || ItemGunBaseNT.prevAimingProgress != 1.0F || ItemGunBaseNT.aimingProgress != 1.0F) {
         ItemGunBaseNT gun = (ItemGunBaseNT)stack.getItem();
         Minecraft.getMinecraft().renderEngine.bindTexture(ResourceManager.carbine_tex);
         double scale = 0.5;
         GL11.glScaled(scale, scale, scale);
         double[] equip = HbmAnimations.getRelevantTransformation("EQUIP");
         double[] recoil = HbmAnimations.getRelevantTransformation("RECOIL");
         double[] slide = HbmAnimations.getRelevantTransformation("SLIDE");
         double[] mag = HbmAnimations.getRelevantTransformation("MAG");
         double[] lift = HbmAnimations.getRelevantTransformation("LIFT");
         double[] bullet = HbmAnimations.getRelevantTransformation("BULLET");
         double[] rel = HbmAnimations.getRelevantTransformation("REL");
         double[] stab = HbmAnimations.getRelevantTransformation("STAB");
         GL11.glTranslated(0.0, -1.0, -2.0);
         GL11.glRotated(equip[0], 1.0, 0.0, 0.0);
         GL11.glTranslated(0.0, 1.0, 2.0);
         GL11.glTranslated(0.0, 0.0, -2.0);
         GL11.glRotated(lift[0], 1.0, 0.0, 0.0);
         GL11.glTranslated(0.0, 0.0, 2.0);
         GL11.glTranslated(stab[0], stab[1], stab[2]);
         GL11.glTranslated(0.0, 0.0, recoil[2]);
         GL11.glShadeModel(7425);
         ResourceManager.carbine.renderPart("Gun");
         GL11.glPushMatrix();
         GL11.glTranslated(0.0, 0.0, slide[2]);
         ResourceManager.carbine.renderPart("Slide");
         GL11.glPopMatrix();
         GL11.glPushMatrix();
         GL11.glTranslated(mag[0], mag[1], mag[2]);
         ResourceManager.carbine.renderPart("Magazine");
         GL11.glTranslated(rel[0], rel[1], rel[2]);
         if (bullet[0] != 1.0) {
            ResourceManager.carbine.renderPart("Bullet");
         }

         GL11.glPopMatrix();
         if (!this.isScoped(stack)) {
            ResourceManager.carbine.renderPart("IronSight");
         } else {
            Minecraft.getMinecraft().renderEngine.bindTexture(ResourceManager.carbine_scope_tex);
            ResourceManager.carbine.renderPart("Scope");
         }

         if (this.hasBayonet(stack)) {
            Minecraft.getMinecraft().renderEngine.bindTexture(ResourceManager.carbine_bayonet_tex);
            ResourceManager.carbine.renderPart("Bayonet");
         }

         GL11.glPushMatrix();
         GL11.glTranslated(0.0, 1.0, 8.0);
         GL11.glRotated(90.0, 0.0, 1.0, 0.0);
         renderSmokeNodes(gun.getConfig(stack, 0).smokeNodes, 0.25);
         GL11.glPopMatrix();
         GL11.glShadeModel(7424);
         GL11.glPushMatrix();
         GL11.glTranslated(0.0, 1.0, 8.0);
         GL11.glRotated(90.0, 0.0, 1.0, 0.0);
         GL11.glRotated(90.0 * gun.shotRand, 1.0, 0.0, 0.0);
         GL11.glScaled(0.5, 0.5, 0.5);
         renderMuzzleFlash(gun.lastShot[0], 75, 7.5);
         GL11.glPopMatrix();
      }
   }

   @Override
   public void setupThirdPerson(ItemStack stack) {
      super.setupThirdPerson(stack);
      double scale = 1.375;
      GL11.glScaled(scale, scale, scale);
      GL11.glTranslated(0.0, 0.0, 2.0);
   }

   @Override
   public void setupInv(ItemStack stack) {
      super.setupInv(stack);
      if (this.hasBayonet(stack)) {
         double scale = 1.1875;
         GL11.glScaled(scale, scale, scale);
         GL11.glRotated(25.0, 1.0, 0.0, 0.0);
         GL11.glRotated(45.0, 0.0, 1.0, 0.0);
         GL11.glTranslated(1.5, 0.0, 0.0);
      } else {
         double scale = 1.375;
         GL11.glScaled(scale, scale, scale);
         GL11.glRotated(25.0, 1.0, 0.0, 0.0);
         GL11.glRotated(45.0, 0.0, 1.0, 0.0);
         GL11.glTranslated(-0.5, 0.0, 0.0);
      }
   }

   @Override
   public void setupModTable(ItemStack stack) {
      double scale = -7.75;
      GL11.glScaled(scale, scale, scale);
      GL11.glRotated(90.0, 0.0, 1.0, 0.0);
      GL11.glTranslated(0.0, 0.0, -1.75);
   }

   @Override
   public void renderOther(ItemStack stack, ItemRenderType type, Object... data) {
      GL11.glEnable(2896);
      GL11.glShadeModel(7425);
      Minecraft.getMinecraft().renderEngine.bindTexture(ResourceManager.carbine_tex);
      ResourceManager.carbine.renderPart("Gun");
      ResourceManager.carbine.renderPart("Slide");
      ResourceManager.carbine.renderPart("Magazine");
      if (!this.isScoped(stack)) {
         ResourceManager.carbine.renderPart("IronSight");
      } else {
         Minecraft.getMinecraft().renderEngine.bindTexture(ResourceManager.carbine_scope_tex);
         ResourceManager.carbine.renderPart("Scope");
      }

      if (this.hasBayonet(stack)) {
         Minecraft.getMinecraft().renderEngine.bindTexture(ResourceManager.carbine_bayonet_tex);
         ResourceManager.carbine.renderPart("Bayonet");
      }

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
         GL11.glTranslated(0.0, 1.0, 8.0);
         GL11.glRotated(90.0, 0.0, 1.0, 0.0);
         GL11.glRotated(90.0 * shotRand, 1.0, 0.0, 0.0);
         GL11.glScaled(0.5, 0.5, 0.5);
         renderMuzzleFlash(shot, 75, 7.5);
         GL11.glPopMatrix();
      }
   }

   public boolean isScoped(ItemStack stack) {
      return XWeaponModManager.hasUpgrade(stack, 0, 202);
   }

   public boolean hasBayonet(ItemStack stack) {
      return XWeaponModManager.hasUpgrade(stack, 0, 219);
   }
}

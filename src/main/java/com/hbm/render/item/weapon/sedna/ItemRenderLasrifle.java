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

public class ItemRenderLasrifle extends ItemRenderWeaponBase {
   @Override
   protected float getTurnMagnitude(ItemStack stack) {
      return ItemGunBaseNT.getIsAiming(stack) ? 2.5F : -0.25F;
   }

   @Override
   public float getViewFOV(ItemStack stack, float fov) {
      float aimingProgress = ItemGunBaseNT.prevAimingProgress + (ItemGunBaseNT.aimingProgress - ItemGunBaseNT.prevAimingProgress) * interp;
      return fov * (1.0F - aimingProgress * (this.hasScope(stack) ? 0.75F : 0.66F));
   }

   @Override
   public void setupFirstPerson(ItemStack stack) {
      GL11.glTranslated(0.0, 0.0, 0.875);
      float offset = 0.8F;
      if (this.hasScope(stack)) {
         standardAimingTransform(stack, -1.5F * offset, -1.5F * offset, 2.5F * offset, 0.0, -0.921875, 0.75);
      } else {
         standardAimingTransform(stack, -1.5F * offset, -1.5F * offset, 2.5F * offset, 0.0, -0.65625, 1.0);
      }
   }

   @Override
   public void renderFirstPerson(ItemStack stack) {
      if (!this.hasScope(stack) || ItemGunBaseNT.prevAimingProgress != 1.0F || ItemGunBaseNT.aimingProgress != 1.0F) {
         ItemGunBaseNT gun = (ItemGunBaseNT)stack.getItem();
         Minecraft.getMinecraft().renderEngine.bindTexture(ResourceManager.lasrifle_tex);
         double scale = 0.3125;
         GL11.glScaled(scale, scale, scale);
         double[] equip = HbmAnimations.getRelevantTransformation("EQUIP");
         double[] recoil = HbmAnimations.getRelevantTransformation("RECOIL");
         double[] lever = HbmAnimations.getRelevantTransformation("LEVER");
         double[] mag = HbmAnimations.getRelevantTransformation("MAG");
         GL11.glTranslated(0.0, -1.0, -6.0);
         GL11.glRotated(equip[0], 1.0, 0.0, 0.0);
         GL11.glTranslated(0.0, 1.0, 6.0);
         GL11.glTranslated(0.0, 0.0, recoil[2]);
         GL11.glShadeModel(7425);
         ResourceManager.lasrifle.renderPart("Gun");
         ResourceManager.lasrifle.renderPart("Stock");
         if (this.hasScope(stack)) {
            ResourceManager.lasrifle.renderPart("Scope");
         }

         GL11.glPushMatrix();
         GL11.glTranslated(0.0, -0.375, 2.375);
         GL11.glRotated(lever[0], 1.0, 0.0, 0.0);
         GL11.glTranslated(0.0, 0.375, -2.375);
         ResourceManager.lasrifle.renderPart("Lever");
         GL11.glPopMatrix();
         GL11.glPushMatrix();
         GL11.glTranslated(mag[0], mag[1], mag[2]);
         ResourceManager.lasrifle.renderPart("Battery");
         GL11.glPopMatrix();
         if (!this.hasShotgun(stack)) {
            ResourceManager.lasrifle.renderPart("Barrel");
         }

         Minecraft.getMinecraft().renderEngine.bindTexture(ResourceManager.lasrifle_mods_tex);
         if (this.hasShotgun(stack)) {
            ResourceManager.lasrifle_mods.renderPart("BarrelShotgun");
         }

         if (this.hasCapacitor(stack)) {
            ResourceManager.lasrifle_mods.renderPart("UnderBarrel");
         }

         GL11.glPushMatrix();
         GL11.glTranslated(0.0, 1.5, 12.0);
         GL11.glRotated(90.0, 0.0, 1.0, 0.0);
         renderLaserFlash(gun.lastShot[0], 150, 1.5, 16711680);
         GL11.glTranslated(0.0, 0.0, -0.25);
         renderLaserFlash(gun.lastShot[0], 150, 0.75, 16744448);
         GL11.glPopMatrix();
         GL11.glShadeModel(7424);
      }
   }

   @Override
   public void setupThirdPerson(ItemStack stack) {
      super.setupThirdPerson(stack);
      double scale = 1.25;
      GL11.glScaled(scale, scale, scale);
      GL11.glTranslated(0.0, 0.0, 4.0);
   }

   @Override
   public void setupInv(ItemStack stack) {
      super.setupInv(stack);
      double scale = 1.03125;
      GL11.glScaled(scale, scale, scale);
      GL11.glRotated(25.0, 1.0, 0.0, 0.0);
      GL11.glRotated(45.0, 0.0, 1.0, 0.0);
      GL11.glTranslated(0.75, 0.0, 0.0);
   }

   @Override
   public void setupModTable(ItemStack stack) {
      double scale = -6.25;
      GL11.glScaled(scale, scale, scale);
      GL11.glRotated(90.0, 0.0, 1.0, 0.0);
      GL11.glTranslated(0.0, -1.0, -1.0);
   }

   @Override
   public void renderOther(ItemStack stack, ItemRenderType type, Object... data) {
      GL11.glEnable(2896);
      GL11.glShadeModel(7425);
      Minecraft.getMinecraft().renderEngine.bindTexture(ResourceManager.lasrifle_tex);
      ResourceManager.lasrifle.renderPart("Gun");
      ResourceManager.lasrifle.renderPart("Stock");
      if (this.hasScope(stack)) {
         ResourceManager.lasrifle.renderPart("Scope");
      }

      ResourceManager.lasrifle.renderPart("Lever");
      ResourceManager.lasrifle.renderPart("Battery");
      if (!this.hasShotgun(stack)) {
         ResourceManager.lasrifle.renderPart("Barrel");
      }

      Minecraft.getMinecraft().renderEngine.bindTexture(ResourceManager.lasrifle_mods_tex);
      if (this.hasShotgun(stack)) {
         ResourceManager.lasrifle_mods.renderPart("BarrelShotgun");
      }

      if (this.hasCapacitor(stack)) {
         ResourceManager.lasrifle_mods.renderPart("UnderBarrel");
      }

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
         GL11.glTranslated(0.0, 1.5, 12.0);
         GL11.glRotated(90.0, 0.0, 1.0, 0.0);
         renderLaserFlash(shot, 150, 1.5, 16711680);
         GL11.glTranslated(0.0, 0.0, -0.25);
         renderLaserFlash(shot, 150, 0.75, 16744448);
         GL11.glPopMatrix();
      }

      GL11.glShadeModel(7424);
   }

   public boolean hasScope(ItemStack stack) {
      return !XWeaponModManager.hasUpgrade(stack, 0, 218);
   }

   public boolean hasShotgun(ItemStack stack) {
      return XWeaponModManager.hasUpgrade(stack, 0, 216);
   }

   public boolean hasCapacitor(ItemStack stack) {
      return XWeaponModManager.hasUpgrade(stack, 0, 217);
   }
}

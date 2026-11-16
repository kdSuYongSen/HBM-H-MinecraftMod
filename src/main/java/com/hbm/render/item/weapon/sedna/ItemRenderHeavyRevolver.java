package com.hbm.render.item.weapon.sedna;

import com.hbm.items.ModItems;
import com.hbm.items.weapon.sedna.ItemGunBaseNT;
import com.hbm.items.weapon.sedna.mods.XWeaponModManager;
import com.hbm.main.ResourceManager;
import com.hbm.render.anim.HbmAnimations;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.IItemRenderer.ItemRenderType;
import org.lwjgl.opengl.GL11;

public class ItemRenderHeavyRevolver extends ItemRenderWeaponBase {
   protected ResourceLocation texture;

   public ItemRenderHeavyRevolver(ResourceLocation texture) {
      this.texture = texture;
   }

   @Override
   protected float getTurnMagnitude(ItemStack stack) {
      return ItemGunBaseNT.getIsAiming(stack) ? 2.5F : -0.25F;
   }

   @Override
   public float getViewFOV(ItemStack stack, float fov) {
      float aimingProgress = ItemGunBaseNT.prevAimingProgress + (ItemGunBaseNT.aimingProgress - ItemGunBaseNT.prevAimingProgress) * interp;
      return fov * (1.0F - aimingProgress * (this.isScoped(stack) ? 0.66F : 0.33F));
   }

   @Override
   public void setupFirstPerson(ItemStack stack) {
      GL11.glTranslated(0.0, 0.0, 1.0);
      boolean isScoped = this.isScoped(stack);
      float offset = 0.8F;
      standardAimingTransform(stack, -1.0F * offset, -0.75F * offset, 1.0F * offset, 0.0, isScoped ? -0.59375 : -0.484375, isScoped ? -0.25 : 0.0);
   }

   @Override
   public void renderFirstPerson(ItemStack stack) {
      boolean isScoped = this.isScoped(stack);
      if (!isScoped || ItemGunBaseNT.prevAimingProgress != 1.0F || ItemGunBaseNT.aimingProgress != 1.0F) {
         ItemGunBaseNT gun = (ItemGunBaseNT)stack.getItem();
         double scale = 0.125;
         GL11.glScaled(scale, scale, scale);
         GL11.glRotated(90.0, 0.0, 1.0, 0.0);
         double[] equipSpin = HbmAnimations.getRelevantTransformation("ROTATE");
         double[] spin = HbmAnimations.getRelevantTransformation("SPIN");
         double[] recoil = HbmAnimations.getRelevantTransformation("RECOIL");
         double[] reloadLift = HbmAnimations.getRelevantTransformation("RELOAD_LIFT");
         double[] reloadJolt = HbmAnimations.getRelevantTransformation("RELOAD_JOLT");
         double[] reloadTilt = HbmAnimations.getRelevantTransformation("RELAOD_TILT");
         double[] cylinderFlip = HbmAnimations.getRelevantTransformation("RELOAD_CYLINDER");
         double[] reloadBullets = HbmAnimations.getRelevantTransformation("RELOAD_BULLETS");
         GL11.glRotated(spin[0], 0.0, 0.0, 1.0);
         GL11.glTranslated(6.0, -3.0, 0.0);
         GL11.glRotated(equipSpin[0], 0.0, 0.0, 1.0);
         GL11.glTranslated(-6.0, 3.0, 0.0);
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
         Minecraft.getMinecraft().renderEngine.bindTexture(this.texture);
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
         if (isScoped) {
            Minecraft.getMinecraft().renderEngine.bindTexture(ResourceManager.lilmac_scope_tex);
            ResourceManager.lilmac.renderPart("Scope");
         }

         GL11.glShadeModel(7424);
         GL11.glPushMatrix();
         GL11.glTranslated(0.125, 2.5, 0.0);
         renderGapFlash(gun.lastShot[0]);
         GL11.glPopMatrix();
      }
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
      if (this.isScoped(stack)) {
         double scale = 1.125;
         GL11.glScaled(scale, scale, scale);
         GL11.glRotated(25.0, 1.0, 0.0, 0.0);
         GL11.glRotated(45.0, 0.0, 1.0, 0.0);
         GL11.glTranslated(0.0, -0.5, 0.0);
      } else {
         double scale = 1.25;
         GL11.glScaled(scale, scale, scale);
         GL11.glRotated(25.0, 1.0, 0.0, 0.0);
         GL11.glRotated(45.0, 0.0, 1.0, 0.0);
      }
   }

   @Override
   public void setupModTable(ItemStack stack) {
      double scale = -5.0;
      GL11.glScaled(scale, scale, scale);
      GL11.glRotated(90.0, 0.0, 1.0, 0.0);
      GL11.glTranslated(0.0, -0.5, 0.0);
   }

   @Override
   public void renderOther(ItemStack stack, ItemRenderType type, Object... data) {
      GL11.glRotated(90.0, 0.0, 1.0, 0.0);
      GL11.glEnable(2896);
      GL11.glAlphaFunc(516, 0.0F);
      GL11.glEnable(3008);
      GL11.glShadeModel(7425);
      Minecraft.getMinecraft().renderEngine.bindTexture(this.texture);
      ResourceManager.lilmac.renderPart("Gun");
      ResourceManager.lilmac.renderPart("Cylinder");
      ResourceManager.lilmac.renderPart("Bullets");
      ResourceManager.lilmac.renderPart("Casings");
      ResourceManager.lilmac.renderPart("Pivot");
      ResourceManager.lilmac.renderPart("Hammer");
      if (this.isScoped(stack)) {
         Minecraft.getMinecraft().renderEngine.bindTexture(ResourceManager.lilmac_scope_tex);
         ResourceManager.lilmac.renderPart("Scope");
      }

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

   public boolean isScoped(ItemStack stack) {
      return stack.getItem() == ModItems.gun_heavy_revolver_lilmac || XWeaponModManager.hasUpgrade(stack, 0, 202);
   }
}

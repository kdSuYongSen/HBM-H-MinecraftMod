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

public class ItemRenderPanzerschreck extends ItemRenderWeaponBase {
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
      standardAimingTransform(stack, -2.75F * offset, -2.0F * offset, 2.5F * offset, -0.9375, -1.15625, 0.25);
   }

   @Override
   public void renderFirstPerson(ItemStack stack) {
      ItemGunBaseNT gun = (ItemGunBaseNT)stack.getItem();
      Minecraft.getMinecraft().renderEngine.bindTexture(ResourceManager.panzerschreck_tex);
      double scale = 1.25;
      GL11.glScaled(scale, scale, scale);
      double[] equip = HbmAnimations.getRelevantTransformation("EQUIP");
      double[] reload = HbmAnimations.getRelevantTransformation("RELOAD");
      double[] rocket = HbmAnimations.getRelevantTransformation("ROCKET");
      GL11.glTranslated(0.0, -1.0, -1.0);
      GL11.glRotated(equip[0], 1.0, 0.0, 0.0);
      GL11.glTranslated(0.0, 1.0, 1.0);
      GL11.glTranslated(0.0, -4.0, -3.0);
      GL11.glRotated(reload[0], 1.0, 0.0, 0.0);
      GL11.glTranslated(0.0, 4.0, 3.0);
      GL11.glShadeModel(7425);
      ResourceManager.panzerschreck.renderPart("Tube");
      if (this.hasShield(stack)) {
         ResourceManager.panzerschreck.renderPart("Shield");
      }

      GL11.glPushMatrix();
      GL11.glTranslated(rocket[0], rocket[1], rocket[2]);
      ResourceManager.panzerschreck.renderPart("Rocket");
      GL11.glPopMatrix();
      GL11.glShadeModel(7424);
      GL11.glPushMatrix();
      GL11.glTranslated(0.0, 0.0, 6.5);
      GL11.glRotated(90.0, 0.0, 1.0, 0.0);
      GL11.glRotated(90.0 * gun.shotRand, 1.0, 0.0, 0.0);
      GL11.glScaled(0.75, 0.75, 0.75);
      renderMuzzleFlash(gun.lastShot[0], 150, 7.5);
      GL11.glPopMatrix();
   }

   @Override
   public void setupThirdPerson(ItemStack stack) {
      super.setupThirdPerson(stack);
      double scale = 3.0;
      GL11.glScaled(scale, scale, scale);
      GL11.glTranslated(0.0, 0.5, 1.0);
   }

   @Override
   public void setupInv(ItemStack stack) {
      super.setupInv(stack);
      double scale = 1.5;
      GL11.glScaled(scale, scale, scale);
      GL11.glRotated(25.0, 1.0, 0.0, 0.0);
      GL11.glRotated(45.0, 0.0, 1.0, 0.0);
      GL11.glTranslated(-0.5, 0.5, 0.0);
   }

   @Override
   public void setupModTable(ItemStack stack) {
      double scale = -10.0;
      GL11.glScaled(scale, scale, scale);
      GL11.glRotated(90.0, 0.0, 1.0, 0.0);
   }

   @Override
   public void renderOther(ItemStack stack, ItemRenderType type, Object... data) {
      GL11.glEnable(2896);
      GL11.glShadeModel(7425);
      Minecraft.getMinecraft().renderEngine.bindTexture(ResourceManager.panzerschreck_tex);
      ResourceManager.panzerschreck.renderPart("Tube");
      if (this.hasShield(stack)) {
         ResourceManager.panzerschreck.renderPart("Shield");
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
         GL11.glTranslated(0.0, 0.0, 6.5);
         GL11.glRotated(90.0, 0.0, 1.0, 0.0);
         GL11.glRotated(90.0 * shotRand, 1.0, 0.0, 0.0);
         GL11.glScaled(0.75, 0.75, 0.75);
         renderMuzzleFlash(shot, 150, 7.5);
         GL11.glPopMatrix();
      }
   }

   public boolean hasShield(ItemStack stack) {
      return !XWeaponModManager.hasUpgrade(stack, 0, 204);
   }
}

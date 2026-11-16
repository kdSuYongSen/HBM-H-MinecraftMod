package com.hbm.render.item.weapon.sedna;

import com.hbm.items.weapon.sedna.ItemGunBaseNT;
import com.hbm.main.ResourceManager;
import com.hbm.render.anim.HbmAnimations;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.IItemRenderer.ItemRenderType;
import org.lwjgl.opengl.GL11;

public class ItemRenderAtlas extends ItemRenderWeaponBase {
   public ResourceLocation texture;

   public ItemRenderAtlas(ResourceLocation texture) {
      this.texture = texture;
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
      GL11.glTranslated(0.0, 0.0, 0.875);
      float offset = 0.8F;
      standardAimingTransform(stack, -1.0F * offset, -0.75F * offset, 1.0F * offset, 0.0, -0.390625, 0.25);
   }

   @Override
   public void renderFirstPerson(ItemStack stack) {
      ItemGunBaseNT gun = (ItemGunBaseNT)stack.getItem();
      Minecraft.getMinecraft().renderEngine.bindTexture(this.texture);
      double scale = 0.125;
      GL11.glScaled(scale, scale, scale);
      GL11.glShadeModel(7425);
      double[] recoil = HbmAnimations.getRelevantTransformation("RECOIL");
      double[] reloadMove = HbmAnimations.getRelevantTransformation("RELOAD_MOVE");
      double[] reloadRot = HbmAnimations.getRelevantTransformation("RELOAD_ROT");
      double[] equip = HbmAnimations.getRelevantTransformation("EQUIP");
      GL11.glTranslated(recoil[0], recoil[1], recoil[2]);
      GL11.glRotated(recoil[2] * 10.0, 1.0, 0.0, 0.0);
      GL11.glTranslated(0.0, 0.0, -7.0);
      GL11.glRotated(equip[0], -1.0, 0.0, 0.0);
      GL11.glTranslated(0.0, 0.0, 7.0);
      GL11.glPushMatrix();
      GL11.glTranslated(0.0, 1.5, 9.25);
      GL11.glRotated(-recoil[2] * 10.0, 1.0, 0.0, 0.0);
      GL11.glRotated(90.0, 0.0, 1.0, 0.0);
      renderSmokeNodes(gun.getConfig(stack, 0).smokeNodes, 0.5);
      GL11.glPopMatrix();
      GL11.glTranslated(reloadMove[0], reloadMove[1], reloadMove[2]);
      GL11.glRotated(reloadRot[0], 1.0, 0.0, 0.0);
      GL11.glRotated(reloadRot[2], 0.0, 0.0, 1.0);
      GL11.glRotated(reloadRot[1], 0.0, 1.0, 0.0);
      ResourceManager.bio_revolver.renderPart("Grip");
      GL11.glPushMatrix();
      GL11.glRotated(HbmAnimations.getRelevantTransformation("FRONT")[2], 1.0, 0.0, 0.0);
      ResourceManager.bio_revolver.renderPart("Barrel");
      GL11.glPushMatrix();
      GL11.glTranslated(0.0, 2.3125, -0.875);
      GL11.glRotated(HbmAnimations.getRelevantTransformation("LATCH")[2], 1.0, 0.0, 0.0);
      GL11.glTranslated(0.0, -2.3125, 0.875);
      ResourceManager.bio_revolver.renderPart("Latch");
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      GL11.glTranslated(0.0, 1.0, 0.0);
      GL11.glRotated(HbmAnimations.getRelevantTransformation("DRUM")[2] * 60.0, 0.0, 0.0, 1.0);
      GL11.glTranslated(0.0, -1.0, 0.0);
      GL11.glTranslated(0.0, 0.0, HbmAnimations.getRelevantTransformation("DRUM_PUSH")[2]);
      ResourceManager.bio_revolver.renderPart("Drum");
      GL11.glPopMatrix();
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      GL11.glTranslated(0.0, 0.0, -4.5);
      GL11.glRotated(-45.0 + 45.0 * HbmAnimations.getRelevantTransformation("HAMMER")[2], 1.0, 0.0, 0.0);
      GL11.glTranslated(0.0, 0.0, 4.5);
      ResourceManager.bio_revolver.renderPart("Hammer");
      GL11.glPopMatrix();
      GL11.glShadeModel(7424);
      GL11.glPushMatrix();
      GL11.glTranslated(0.0, 1.5, 9.25);
      GL11.glRotated(90.0, 0.0, 1.0, 0.0);
      renderMuzzleFlash(gun.lastShot[0], 75, 7.5);
      GL11.glPopMatrix();
   }

   @Override
   public void setupThirdPerson(ItemStack stack) {
      super.setupThirdPerson(stack);
      double scale = 0.75;
      GL11.glScaled(scale, scale, scale);
      GL11.glTranslated(0.0, 1.0, 3.0);
   }

   @Override
   public void setupInv(ItemStack stack) {
      super.setupInv(stack);
      double scale = 1.125;
      GL11.glScaled(scale, scale, scale);
      GL11.glRotated(25.0, 1.0, 0.0, 0.0);
      GL11.glRotated(45.0, 0.0, 1.0, 0.0);
      GL11.glTranslated(-0.5, 1.5, 0.0);
   }

   @Override
   public void setupModTable(ItemStack stack) {
      double scale = -5.0;
      GL11.glScaled(scale, scale, scale);
      GL11.glRotated(90.0, 0.0, 1.0, 0.0);
      GL11.glTranslated(0.0, 1.5, 0.0);
   }

   @Override
   public void renderOther(ItemStack stack, ItemRenderType type, Object... data) {
      GL11.glEnable(2896);
      GL11.glShadeModel(7425);
      Minecraft.getMinecraft().renderEngine.bindTexture(this.texture);
      ResourceManager.bio_revolver.renderAll();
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
         GL11.glTranslated(0.0, 1.5, 9.25);
         GL11.glRotated(90.0, 0.0, 1.0, 0.0);
         renderMuzzleFlash(shot, 75, 7.5);
         GL11.glPopMatrix();
      }
   }
}

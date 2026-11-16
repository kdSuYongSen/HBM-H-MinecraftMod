package com.hbm.render.item.weapon.sedna;

import com.hbm.items.weapon.sedna.ItemGunBaseNT;
import com.hbm.main.ResourceManager;
import com.hbm.render.anim.HbmAnimations;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.IItemRenderer.ItemRenderType;
import org.lwjgl.opengl.GL11;

public class ItemRenderLAG extends ItemRenderWeaponBase {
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
      standardAimingTransform(stack, -1.5F * offset, -1.0F * offset, 1.5F * offset, 0.0, -0.421875, 0.5);
   }

   @Override
   public void renderFirstPerson(ItemStack stack) {
      ItemGunBaseNT gun = (ItemGunBaseNT)stack.getItem();
      Minecraft.getMinecraft().renderEngine.bindTexture(ResourceManager.mike_hawk_tex);
      double scale = 0.25;
      GL11.glScaled(scale, scale, scale);
      GL11.glRotated(90.0, 0.0, 1.0, 0.0);
      double[] equip = HbmAnimations.getRelevantTransformation("EQUIP");
      double[] addTrans = HbmAnimations.getRelevantTransformation("ADD_TRANS");
      double[] addRot = HbmAnimations.getRelevantTransformation("ADD_ROT");
      GL11.glTranslated(4.0, -4.0, 0.0);
      GL11.glRotated(-equip[0], 0.0, 0.0, 1.0);
      GL11.glTranslated(-4.0, 4.0, 0.0);
      GL11.glTranslated(addTrans[0], addTrans[1], addTrans[2]);
      GL11.glRotated(addRot[2], 0.0, 0.0, 1.0);
      GL11.glRotated(addRot[1], 0.0, 1.0, 0.0);
      GL11.glShadeModel(7425);
      GL11.glPushMatrix();
      HbmAnimations.applyRelevantTransformation("Grip");
      ResourceManager.mike_hawk.renderPart("Grip");
      GL11.glPushMatrix();
      HbmAnimations.applyRelevantTransformation("Slide");
      ResourceManager.mike_hawk.renderPart("Slide");
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      GL11.glTranslated(3.125, 0.125, 0.0);
      GL11.glRotated(-25.0, 0.0, 0.0, 1.0);
      GL11.glTranslated(-3.125, -0.125, 0.0);
      HbmAnimations.applyRelevantTransformation("Hammer");
      ResourceManager.mike_hawk.renderPart("Hammer");
      GL11.glPopMatrix();
      if (gun.getConfig(stack, 0).getReceivers(stack)[0].getMagazine(stack).getAmount(stack, null) > 0) {
         GL11.glPushMatrix();
         HbmAnimations.applyRelevantTransformation("Bullet");
         ResourceManager.mike_hawk.renderPart("Bullet");
         GL11.glPopMatrix();
      }

      GL11.glPushMatrix();
      HbmAnimations.applyRelevantTransformation("Magazine");
      ResourceManager.mike_hawk.renderPart("Magazine");
      GL11.glPopMatrix();
      double smokeScale = 0.5;
      GL11.glPushMatrix();
      GL11.glTranslated(-10.25, 1.0, 0.0);
      GL11.glScaled(smokeScale, smokeScale, smokeScale);
      renderSmokeNodes(gun.getConfig(stack, 0).smokeNodes, 0.5);
      GL11.glPopMatrix();
      GL11.glShadeModel(7424);
      GL11.glPushMatrix();
      GL11.glTranslated(-10.25, 1.0, 0.0);
      GL11.glRotated(90.0 * gun.shotRand, 1.0, 0.0, 0.0);
      renderMuzzleFlash(gun.lastShot[0], 75, 7.5);
      GL11.glPopMatrix();
      GL11.glPopMatrix();
   }

   @Override
   public void setupThirdPerson(ItemStack stack) {
      super.setupThirdPerson(stack);
      GL11.glTranslated(0.0, 1.0, 1.0);
   }

   @Override
   public void setupInv(ItemStack stack) {
      super.setupInv(stack);
      double scale = 1.5;
      GL11.glScaled(scale, scale, scale);
      GL11.glRotated(25.0, 1.0, 0.0, 0.0);
      GL11.glRotated(45.0, 0.0, 1.0, 0.0);
      GL11.glTranslated(2.5, 1.0, 0.0);
   }

   @Override
   public void setupModTable(ItemStack stack) {
      double scale = -7.5;
      GL11.glScaled(scale, scale, scale);
      GL11.glRotated(90.0, 0.0, 1.0, 0.0);
      GL11.glTranslated(0.0, 0.5, -2.0);
   }

   @Override
   public void renderOther(ItemStack stack, ItemRenderType type, Object... data) {
      GL11.glEnable(2896);
      GL11.glRotated(90.0, 0.0, 1.0, 0.0);
      GL11.glShadeModel(7425);
      Minecraft.getMinecraft().renderEngine.bindTexture(ResourceManager.mike_hawk_tex);
      ResourceManager.mike_hawk.renderPart("Grip");
      ResourceManager.mike_hawk.renderPart("Slide");
      ResourceManager.mike_hawk.renderPart("Hammer");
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
         GL11.glTranslated(-10.25, 1.0, 0.0);
         GL11.glRotated(90.0 * shotRand, 1.0, 0.0, 0.0);
         renderMuzzleFlash(shot, 75, 7.5);
         GL11.glPopMatrix();
      }
   }
}

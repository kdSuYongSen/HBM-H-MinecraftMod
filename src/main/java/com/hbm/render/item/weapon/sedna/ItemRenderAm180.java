package com.hbm.render.item.weapon.sedna;

import com.hbm.items.weapon.sedna.ItemGunBaseNT;
import com.hbm.items.weapon.sedna.mods.XWeaponModManager;
import com.hbm.main.MainRegistry;
import com.hbm.main.ResourceManager;
import com.hbm.render.anim.HbmAnimations;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.IItemRenderer.ItemRenderType;
import org.lwjgl.opengl.GL11;

public class ItemRenderAm180 extends ItemRenderWeaponBase {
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
      standardAimingTransform(stack, -1.0F * offset, -1.0F * offset, 1.0F * offset, 0.0, -0.5234375, 0.25);
   }

   @Override
   public void renderFirstPerson(ItemStack stack) {
      ItemGunBaseNT gun = (ItemGunBaseNT)stack.getItem();
      Minecraft.getMinecraft().renderEngine.bindTexture(ResourceManager.am180_tex);
      double scale = 0.1875;
      GL11.glScaled(scale, scale, scale);
      boolean silenced = this.hasSilencer(stack);
      double[] equip = HbmAnimations.getRelevantTransformation("EQUIP");
      double[] recoil = HbmAnimations.getRelevantTransformation("RECOIL");
      double[] magazine = HbmAnimations.getRelevantTransformation("MAG");
      double[] magTurn = HbmAnimations.getRelevantTransformation("MAGTURN");
      double[] magSpin = HbmAnimations.getRelevantTransformation("MAGSPIN");
      double[] bolt = HbmAnimations.getRelevantTransformation("BOLT");
      double[] turn = HbmAnimations.getRelevantTransformation("TURN");
      GL11.glTranslated(0.0, -2.0, -6.0);
      GL11.glRotated(equip[0], 1.0, 0.0, 0.0);
      GL11.glTranslated(0.0, 2.0, 6.0);
      GL11.glRotated(turn[2], 0.0, 0.0, 1.0);
      GL11.glShadeModel(7425);
      GL11.glTranslated(0.0, 0.0, recoil[2]);
      HbmAnimations.applyRelevantTransformation("Gun");
      ResourceManager.am180.renderPart("Gun");
      if (silenced) {
         ResourceManager.am180.renderPart("Silencer");
      }

      GL11.glPushMatrix();
      HbmAnimations.applyRelevantTransformation("Trigger");
      ResourceManager.am180.renderPart("Trigger");
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      GL11.glTranslated(0.0, 0.0, bolt[2]);
      HbmAnimations.applyRelevantTransformation("Bolt");
      ResourceManager.am180.renderPart("Bolt");
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      GL11.glTranslated(magazine[0], magazine[1], magazine[2]);
      GL11.glTranslated(0.0, 2.0625, 3.75);
      GL11.glRotated(magTurn[0], 1.0, 0.0, 0.0);
      GL11.glRotated(magTurn[2], 0.0, 0.0, 1.0);
      GL11.glTranslated(0.0, -2.0625, -3.75);
      GL11.glTranslated(0.0, 2.3125, 1.5);
      GL11.glRotated(magSpin[0], 1.0, 0.0, 0.0);
      GL11.glTranslated(0.0, -2.3125, -1.5);
      HbmAnimations.applyRelevantTransformation("Mag");
      GL11.glPushMatrix();
      int mag = gun.getConfig(stack, 0).getReceivers(stack)[0].getMagazine(stack).getAmount(stack, MainRegistry.proxy.me().inventory);
      GL11.glTranslated(0.0, 0.0, 1.5);
      GL11.glRotated(mag / 59.0 * 360.0, 0.0, -1.0, 0.0);
      GL11.glTranslated(0.0, 0.0, -1.5);
      ResourceManager.am180.renderPart("Mag");
      GL11.glPopMatrix();
      ResourceManager.am180.renderPart("MagPlate");
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      GL11.glTranslated(0.0, 1.875, silenced ? 17.0 : 13.0);
      GL11.glRotated(turn[2], 0.0, 0.0, -1.0);
      GL11.glRotated(90.0, 0.0, 1.0, 0.0);
      renderSmokeNodes(gun.getConfig(stack, 0).smokeNodes, 0.25);
      GL11.glPopMatrix();
      GL11.glShadeModel(7424);
      GL11.glPushMatrix();
      GL11.glTranslated(0.0, 1.875, silenced ? 16.75 : 12.0);
      GL11.glRotated(90.0, 0.0, 1.0, 0.0);
      GL11.glRotated(90.0 * gun.shotRand, 1.0, 0.0, 0.0);
      double flashScale = silenced ? 0.5 : 0.75;
      GL11.glScaled(flashScale, flashScale, flashScale);
      renderMuzzleFlash(gun.lastShot[0], silenced ? 75 : 50, silenced ? 5.0 : 7.5);
      GL11.glPopMatrix();
   }

   @Override
   public void setupThirdPerson(ItemStack stack) {
      super.setupThirdPerson(stack);
      double scale = 1.0;
      GL11.glScaled(scale, scale, scale);
      GL11.glTranslated(0.0, -0.5, 3.0);
   }

   @Override
   public void setupInv(ItemStack stack) {
      super.setupInv(stack);
      double scale = 0.75;
      GL11.glScaled(scale, scale, scale);
      GL11.glRotated(25.0, 1.0, 0.0, 0.0);
      GL11.glRotated(45.0, 0.0, 1.0, 0.0);
      GL11.glTranslated(1.5, 0.0, 0.0);
   }

   @Override
   public void setupModTable(ItemStack stack) {
      double scale = -5.0;
      GL11.glScaled(scale, scale, scale);
      GL11.glRotated(90.0, 0.0, 1.0, 0.0);
      GL11.glTranslated(0.0, 0.0, -2.0);
   }

   @Override
   public void renderOther(ItemStack stack, ItemRenderType type, Object... data) {
      GL11.glEnable(2896);
      GL11.glShadeModel(7425);
      Minecraft.getMinecraft().renderEngine.bindTexture(ResourceManager.am180_tex);
      ResourceManager.am180.renderPart("Gun");
      if (this.hasSilencer(stack)) {
         ResourceManager.am180.renderPart("Silencer");
      }

      ResourceManager.am180.renderPart("Trigger");
      ResourceManager.am180.renderPart("Bolt");
      ResourceManager.am180.renderPart("Mag");
      ResourceManager.am180.renderPart("MagPlate");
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

         boolean silenced = this.hasSilencer(stack);
         GL11.glPushMatrix();
         GL11.glTranslated(0.0, 1.875, silenced ? 16.75 : 12.0);
         GL11.glRotated(90.0, 0.0, 1.0, 0.0);
         GL11.glRotated(90.0 * shotRand, 1.0, 0.0, 0.0);
         double flashScale = silenced ? 0.5 : 0.75;
         GL11.glScaled(flashScale, flashScale, flashScale);
         renderMuzzleFlash(shot, silenced ? 75 : 50, silenced ? 5.0 : 7.5);
         GL11.glPopMatrix();
      }
   }

   public boolean hasSilencer(ItemStack stack) {
      return XWeaponModManager.hasUpgrade(stack, 0, 201);
   }
}

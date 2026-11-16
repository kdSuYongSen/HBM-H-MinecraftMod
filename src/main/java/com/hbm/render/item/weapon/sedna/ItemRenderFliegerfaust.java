package com.hbm.render.item.weapon.sedna;

import com.hbm.items.weapon.sedna.ItemGunBaseNT;
import com.hbm.main.ResourceManager;
import com.hbm.render.anim.HbmAnimations;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.IItemRenderer.ItemRenderType;
import org.lwjgl.opengl.GL11;

public class ItemRenderFliegerfaust extends ItemRenderWeaponBase {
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
      standardAimingTransform(stack, -2.75F * offset, -2.0F * offset, -1.5F * offset, -0.9375, -0.96875, -2.5);
   }

   @Override
   public void renderFirstPerson(ItemStack stack) {
      ItemGunBaseNT gun = (ItemGunBaseNT)stack.getItem();
      Minecraft.getMinecraft().renderEngine.bindTexture(ResourceManager.fliegerfaust_tex);
      float aimingProgress = ItemGunBaseNT.prevAimingProgress + (ItemGunBaseNT.aimingProgress - ItemGunBaseNT.prevAimingProgress) * interp;
      double scale = 1.25;
      GL11.glScaled(scale, scale, scale);
      double[] equip = HbmAnimations.getRelevantTransformation("EQUIP");
      double[] reload = HbmAnimations.getRelevantTransformation("RELOAD");
      double[] drum = HbmAnimations.getRelevantTransformation("DRUM");
      double[] drumrot = HbmAnimations.getRelevantTransformation("DRUMROT");
      double[] recoil = HbmAnimations.getRelevantTransformation("RECOIL");
      double[] unloading = HbmAnimations.getRelevantTransformation("UNLOADING");
      int rocketNum = unloading[0] > 0.0 ? gun.getConfig(stack, 0).getReceivers(stack)[0].getMagazine(stack).getAmount(stack, null) : 9;
      GL11.glRotated(aimingProgress * -45.0F, 0.0, 0.0, 1.0);
      GL11.glTranslated(0.0, 0.0, 1.0);
      GL11.glRotated(equip[0], 1.0, 0.0, 0.0);
      GL11.glTranslated(0.0, 0.0, -1.0);
      GL11.glTranslated(0.0, -6.0, -1.0);
      GL11.glRotated(reload[0], 1.0, 0.0, 0.0);
      GL11.glTranslated(0.0, 6.0, 1.0);
      GL11.glTranslated(0.0, 0.0, recoil[2]);
      GL11.glShadeModel(7425);
      ResourceManager.fliegerfaust.renderPart("Launcher");
      GL11.glPushMatrix();
      GL11.glTranslated(0.0, 0.0, 2.0);
      GL11.glTranslated(drum[0], drum[1], drum[2]);
      GL11.glTranslated(0.0, 0.0, -8.5);
      GL11.glRotated(drumrot[0], 1.0, 0.0, 0.0);
      GL11.glTranslated(0.0, 0.0, 8.5);
      ResourceManager.fliegerfaust.renderPart("Drum");

      for (int i = 1; i <= rocketNum; i++) {
         ResourceManager.fliegerfaust.renderPart("Rocket" + i);
      }

      GL11.glPopMatrix();
      GL11.glShadeModel(7424);
      GL11.glPushMatrix();
      GL11.glTranslated(0.0, 0.0, 8.0);
      GL11.glRotated(90.0, 0.0, 1.0, 0.0);
      GL11.glRotated(90.0 * gun.shotRand, 1.0, 0.0, 0.0);
      GL11.glScaled(0.75, 0.75, 0.75);
      renderMuzzleFlash(gun.lastShot[0], 75, 5.0);
      GL11.glPopMatrix();
   }

   @Override
   public void setupThirdPerson(ItemStack stack) {
      super.setupThirdPerson(stack);
      double scale = 2.0;
      GL11.glScaled(scale, scale, scale);
      GL11.glTranslated(0.0, 1.0, -2.0);
   }

   @Override
   public void setupInv(ItemStack stack) {
      super.setupInv(stack);
      double scale = 1.375;
      GL11.glScaled(scale, scale, scale);
      GL11.glRotated(25.0, 1.0, 0.0, 0.0);
      GL11.glRotated(45.0, 0.0, 1.0, 0.0);
      GL11.glTranslated(0.0, 0.5, 0.0);
   }

   @Override
   public void setupModTable(ItemStack stack) {
      double scale = -8.5;
      GL11.glScaled(scale, scale, scale);
      GL11.glRotated(90.0, 0.0, 1.0, 0.0);
   }

   @Override
   public void renderOther(ItemStack stack, ItemRenderType type, Object... data) {
      GL11.glEnable(2896);
      GL11.glShadeModel(7425);
      Minecraft.getMinecraft().renderEngine.bindTexture(ResourceManager.fliegerfaust_tex);
      ResourceManager.fliegerfaust.renderPart("Launcher");
      GL11.glTranslated(0.0, 0.0, 2.0);
      ResourceManager.fliegerfaust.renderPart("Drum");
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
         GL11.glScaled(0.75, 0.75, 0.75);
         renderMuzzleFlash(shot, 150, 7.5);
         GL11.glPopMatrix();
      }
   }
}

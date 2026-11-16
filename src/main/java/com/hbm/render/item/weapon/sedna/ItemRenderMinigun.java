package com.hbm.render.item.weapon.sedna;

import com.hbm.items.ModItems;
import com.hbm.items.weapon.sedna.ItemGunBaseNT;
import com.hbm.main.ResourceManager;
import com.hbm.render.anim.HbmAnimations;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.IItemRenderer.ItemRenderType;
import org.lwjgl.opengl.GL11;

public class ItemRenderMinigun extends ItemRenderWeaponBase {
   protected ResourceLocation texture;

   public ItemRenderMinigun(ResourceLocation texture) {
      this.texture = texture;
   }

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
      standardAimingTransform(stack, -1.75F * offset, -1.75F * offset, 3.5F * offset, 0.0, -0.78125, 1.0);
   }

   @Override
   public void renderFirstPerson(ItemStack stack) {
      ItemGunBaseNT gun = (ItemGunBaseNT)stack.getItem();
      Minecraft.getMinecraft().renderEngine.bindTexture(this.texture);
      double scale = 0.375;
      GL11.glScaled(scale, scale, scale);
      double[] equip = HbmAnimations.getRelevantTransformation("EQUIP");
      double[] recoil = HbmAnimations.getRelevantTransformation("RECOIL");
      double[] rotate = HbmAnimations.getRelevantTransformation("ROTATE");
      GL11.glTranslated(0.0, 3.0, -6.0);
      GL11.glRotated(equip[0], 1.0, 0.0, 0.0);
      GL11.glTranslated(0.0, -3.0, 6.0);
      GL11.glTranslated(0.0, 0.0, recoil[2]);
      GL11.glShadeModel(7425);
      ResourceManager.minigun.renderPart("Gun");
      ResourceManager.minigun.renderPart("Grip");
      GL11.glPushMatrix();
      GL11.glRotated(rotate[2], 0.0, 0.0, 1.0);
      ResourceManager.minigun.renderPart("Barrels");
      GL11.glPopMatrix();
      double smokeScale = 0.5;
      GL11.glPushMatrix();
      GL11.glTranslated(-2.0, 1.25, -3.5);
      GL11.glRotated(45.0, 0.0, 1.0, 0.0);
      GL11.glScaled(smokeScale, smokeScale, smokeScale);
      renderSmokeNodes(gun.getConfig(stack, 0).smokeNodes, 0.5);
      GL11.glPopMatrix();
      GL11.glShadeModel(7424);
      GL11.glPushMatrix();
      GL11.glTranslated(0.0, 0.0, 12.0);
      GL11.glRotated(90.0, 0.0, 1.0, 0.0);
      if (stack.getItem() == ModItems.gun_minigun_lacunae) {
         renderLaserFlash(gun.lastShot[0], 50, 1.0, 16711935);
         GL11.glTranslated(0.0, 0.0, -0.25);
         renderLaserFlash(gun.lastShot[0], 50, 0.5, 16711808);
      } else {
         GL11.glTranslated(0.0, 0.5, 0.0);
         GL11.glRotated(gun.shotRand * 90.0, 1.0, 0.0, 0.0);
         GL11.glScaled(1.5, 1.5, 1.5);
         renderMuzzleFlash(gun.lastShot[0], 50, 7.5);
      }

      GL11.glPopMatrix();
   }

   @Override
   public void setupThirdPerson(ItemStack stack) {
      super.setupThirdPerson(stack);
      double scale = 1.75;
      GL11.glScaled(scale, scale, scale);
      GL11.glTranslated(1.0, -3.5, 8.0);
   }

   @Override
   public void setupInv(ItemStack stack) {
      super.setupInv(stack);
      double scale = 0.875;
      GL11.glScaled(scale, scale, scale);
      GL11.glRotated(25.0, 1.0, 0.0, 0.0);
      GL11.glRotated(45.0, 0.0, 1.0, 0.0);
      GL11.glTranslated(-0.25, 0.5, 0.0);
   }

   @Override
   public void setupModTable(ItemStack stack) {
      double scale = -6.25;
      GL11.glScaled(scale, scale, scale);
      GL11.glRotated(90.0, 0.0, 1.0, 0.0);
   }

   @Override
   public void renderOther(ItemStack stack, ItemRenderType type, Object... data) {
      GL11.glEnable(2896);
      GL11.glShadeModel(7425);
      Minecraft.getMinecraft().renderEngine.bindTexture(this.texture);
      ResourceManager.minigun.renderPart("Gun");
      ResourceManager.minigun.renderPart("Grip");
      ResourceManager.minigun.renderPart("Barrels");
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
         GL11.glTranslated(0.0, 0.0, 12.25);
         GL11.glRotated(90.0, 0.0, 1.0, 0.0);
         if (stack.getItem() == ModItems.gun_minigun_lacunae) {
            renderLaserFlash(shot, 50, 1.0, 16711935);
            GL11.glTranslated(0.0, 0.0, -0.25);
            renderLaserFlash(shot, 50, 0.5, 16711808);
         } else {
            GL11.glTranslated(0.0, 0.5, 0.0);
            GL11.glRotated(shotRand * 90.0, 1.0, 0.0, 0.0);
            GL11.glScaled(1.5, 1.5, 1.5);
            renderMuzzleFlash(shot, 50, 7.55);
         }

         GL11.glPopMatrix();
      }
   }
}

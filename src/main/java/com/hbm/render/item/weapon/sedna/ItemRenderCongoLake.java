package com.hbm.render.item.weapon.sedna;

import com.hbm.items.weapon.sedna.ItemGunBaseNT;
import com.hbm.items.weapon.sedna.mags.IMagazine;
import com.hbm.main.MainRegistry;
import com.hbm.main.ResourceManager;
import com.hbm.particle.SpentCasing;
import com.hbm.render.anim.AnimationEnums;
import com.hbm.render.anim.HbmAnimations;
import java.awt.Color;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.IItemRenderer.ItemRenderType;
import org.lwjgl.opengl.GL11;

public class ItemRenderCongoLake extends ItemRenderWeaponBase {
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
      standardAimingTransform(stack, -1.5F * offset, -2.0F * offset, 1.25F * offset, 0.0, -1.25, 0.25);
   }

   @Override
   public void renderFirstPerson(ItemStack stack) {
      ItemGunBaseNT gun = (ItemGunBaseNT)stack.getItem();
      Minecraft.getMinecraft().renderEngine.bindTexture(ResourceManager.congolake_tex);
      double scale = 0.5;
      GL11.glScaled(scale, scale, scale);
      HbmAnimations.applyRelevantTransformation("Gun");
      ResourceManager.congolake.renderPart("Gun");
      GL11.glPushMatrix();
      HbmAnimations.applyRelevantTransformation("Pump");
      ResourceManager.congolake.renderPart("Pump");
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      float aimingProgress = ItemGunBaseNT.prevAimingProgress + (ItemGunBaseNT.aimingProgress - ItemGunBaseNT.prevAimingProgress) * interp;
      HbmAnimations.applyRelevantTransformation("Sight");
      GL11.glTranslated(0.0, 2.125, 3.0);
      GL11.glRotated(aimingProgress * -90.0F, 1.0, 0.0, 0.0);
      GL11.glTranslated(0.0, -2.125, -3.0);
      ResourceManager.congolake.renderPart("Sight");
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      HbmAnimations.applyRelevantTransformation("Loop");
      ResourceManager.congolake.renderPart("Loop");
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      HbmAnimations.applyRelevantTransformation("GuardOuter");
      ResourceManager.congolake.renderPart("GuardOuter");
      GL11.glPushMatrix();
      HbmAnimations.applyRelevantTransformation("GuardInner");
      ResourceManager.congolake.renderPart("GuardInner");
      GL11.glPopMatrix();
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      IMagazine mag = gun.getConfig(stack, 0).getReceivers(stack)[0].getMagazine(stack);
      if (ItemGunBaseNT.getLastAnim(stack, 0) != AnimationEnums.GunAnimation.INSPECT || mag.getAmount(stack, MainRegistry.proxy.me().inventory) > 0) {
         Minecraft.getMinecraft().renderEngine.bindTexture(ResourceManager.casings_tex);
         HbmAnimations.applyRelevantTransformation("Shell");
         SpentCasing casing = mag.getCasing(stack, MainRegistry.proxy.me().inventory);
         int[] colors = casing != null ? casing.getColors() : new int[]{5329233};
         Color shellColor = new Color(colors[0]);
         GL11.glColor3f(shellColor.getRed() / 255.0F, shellColor.getGreen() / 255.0F, shellColor.getBlue() / 255.0F);
         ResourceManager.congolake.renderPart("Shell");
         Color shellForeColor = new Color(colors.length > 1 ? colors[1] : colors[0]);
         GL11.glColor3f(shellForeColor.getRed() / 255.0F, shellForeColor.getGreen() / 255.0F, shellForeColor.getBlue() / 255.0F);
         ResourceManager.congolake.renderPart("ShellFore");
         GL11.glColor3f(1.0F, 1.0F, 1.0F);
      }

      GL11.glPopMatrix();
      double smokeScale = 0.25;
      GL11.glShadeModel(7425);
      GL11.glPushMatrix();
      GL11.glTranslated(0.0, 1.75, 4.25);
      double[] transform = HbmAnimations.getRelevantTransformation("Gun");
      GL11.glRotated(-transform[5], 0.0, 0.0, 1.0);
      GL11.glRotated(-transform[4], 0.0, 1.0, 0.0);
      GL11.glRotated(-transform[3], 1.0, 0.0, 0.0);
      GL11.glRotated(90.0, 0.0, 1.0, 0.0);
      GL11.glScaled(smokeScale, smokeScale, smokeScale);
      renderSmokeNodes(gun.getConfig(stack, 0).smokeNodes, 1.0);
      GL11.glPopMatrix();
      GL11.glShadeModel(7424);
      GL11.glPushMatrix();
      GL11.glTranslated(0.0, 1.75, 4.25);
      GL11.glRotated(90.0, 0.0, 1.0, 0.0);
      GL11.glRotated(90.0 * gun.shotRand, 1.0, 0.0, 0.0);
      GL11.glScaled(0.5, 0.5, 0.5);
      renderMuzzleFlash(gun.lastShot[0], 150, 7.5);
      GL11.glPopMatrix();
   }

   @Override
   public void setupThirdPerson(ItemStack stack) {
      super.setupThirdPerson(stack);
      GL11.glTranslated(0.0, -2.5, 4.0);
      double scale = 2.5;
      GL11.glScaled(scale, scale, scale);
   }

   @Override
   public void setupInv(ItemStack stack) {
      super.setupInv(stack);
      double scale = 2.5;
      GL11.glScaled(scale, scale, scale);
      GL11.glRotated(25.0, 1.0, 0.0, 0.0);
      GL11.glRotated(45.0, 0.0, 1.0, 0.0);
      GL11.glTranslated(0.0, -1.25, 0.0);
   }

   @Override
   public void setupModTable(ItemStack stack) {
      double scale = -15.0;
      GL11.glScaled(scale, scale, scale);
      GL11.glRotated(90.0, 0.0, 1.0, 0.0);
      GL11.glTranslated(0.0, -1.25, 0.0);
   }

   @Override
   public void renderOther(ItemStack stack, ItemRenderType type, Object... data) {
      GL11.glEnable(2896);
      GL11.glShadeModel(7425);
      Minecraft.getMinecraft().renderEngine.bindTexture(ResourceManager.congolake_tex);
      ResourceManager.congolake.renderAll();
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
         GL11.glTranslated(0.0, 1.75, 4.25);
         GL11.glRotated(90.0, 0.0, 1.0, 0.0);
         GL11.glRotated(90.0 * shotRand, 1.0, 0.0, 0.0);
         GL11.glScaled(0.5, 0.5, 0.5);
         renderMuzzleFlash(shot, 150, 7.5);
         GL11.glPopMatrix();
      }
   }
}

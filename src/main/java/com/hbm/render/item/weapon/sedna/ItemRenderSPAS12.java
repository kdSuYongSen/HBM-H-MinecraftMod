package com.hbm.render.item.weapon.sedna;

import com.hbm.items.weapon.sedna.ItemGunBaseNT;
import com.hbm.main.MainRegistry;
import com.hbm.main.ResourceManager;
import com.hbm.particle.SpentCasing;
import com.hbm.render.anim.HbmAnimations;
import java.awt.Color;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.IItemRenderer.ItemRenderType;
import org.lwjgl.opengl.GL11;

public class ItemRenderSPAS12 extends ItemRenderWeaponBase {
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
      standardAimingTransform(stack, -1.25F * offset, -1.75F * offset, -0.5F * offset, 0.0, 0.0, 0.0);
   }

   @Override
   public void renderFirstPerson(ItemStack stack) {
      ItemGunBaseNT gun = (ItemGunBaseNT)stack.getItem();
      Minecraft.getMinecraft().renderEngine.bindTexture(ResourceManager.spas_12_tex);
      double scale = 0.5;
      GL11.glScaled(scale, scale, scale);
      GL11.glRotated(180.0, 0.0, 1.0, 0.0);
      double[] equip = HbmAnimations.getRelevantTransformation("EQUIP");
      GL11.glRotated(equip[0], 1.0, 0.0, 0.0);
      GL11.glShadeModel(7425);
      HbmAnimations.applyRelevantTransformation("MainBody");
      ResourceManager.spas_12.renderPart("MainBody");
      GL11.glPushMatrix();
      HbmAnimations.applyRelevantTransformation("PumpGrip");
      ResourceManager.spas_12.renderPart("PumpGrip");
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      Minecraft.getMinecraft().renderEngine.bindTexture(ResourceManager.casings_tex);
      HbmAnimations.applyRelevantTransformation("Shell");
      SpentCasing casing = gun.getConfig(stack, 0).getReceivers(stack)[0].getMagazine(stack).getCasing(stack, MainRegistry.proxy.me().inventory);
      int color0 = 15450974;
      int color1 = 15450974;
      if (casing != null) {
         int[] colors = casing.getColors();
         color0 = colors[0];
         color1 = colors[colors.length > 1 ? 1 : 0];
      }

      Color shellColor = new Color(color1);
      GL11.glColor3f(shellColor.getRed() / 255.0F, shellColor.getGreen() / 255.0F, shellColor.getBlue() / 255.0F);
      ResourceManager.spas_12.renderPart("Shell");
      Color shellForeColor = new Color(color0);
      GL11.glColor3f(shellForeColor.getRed() / 255.0F, shellForeColor.getGreen() / 255.0F, shellForeColor.getBlue() / 255.0F);
      ResourceManager.spas_12.renderPart("ShellFore");
      GL11.glColor3f(1.0F, 1.0F, 1.0F);
      double smokeScale = 0.25;
      GL11.glPushMatrix();
      GL11.glTranslated(0.0, 1.5, -11.0);
      GL11.glRotated(-90.0, 0.0, 1.0, 0.0);
      GL11.glScaled(smokeScale, smokeScale, smokeScale);
      renderSmokeNodes(gun.getConfig(stack, 0).smokeNodes, 0.75);
      GL11.glPopMatrix();
      GL11.glShadeModel(7424);
      GL11.glPushMatrix();
      GL11.glTranslated(0.0, 1.5, -11.0);
      GL11.glRotated(-90.0, 0.0, 1.0, 0.0);
      GL11.glRotated(90.0 * gun.shotRand, 1.0, 0.0, 0.0);
      renderMuzzleFlash(gun.lastShot[0], 75, 7.5);
      GL11.glPopMatrix();
      GL11.glPopMatrix();
   }

   @Override
   public void setupThirdPerson(ItemStack stack) {
      super.setupThirdPerson(stack);
      double scale = 1.75;
      GL11.glScaled(scale, scale, scale);
      GL11.glTranslated(0.0, -0.75, 0.0);
   }

   @Override
   public void setupInv(ItemStack stack) {
      super.setupInv(stack);
      double scale = 2.0;
      GL11.glScaled(scale, scale, scale);
      GL11.glRotated(25.0, 1.0, 0.0, 0.0);
      GL11.glRotated(45.0, 0.0, 1.0, 0.0);
      GL11.glTranslated(4.25, -0.5, 0.0);
   }

   @Override
   public void setupModTable(ItemStack stack) {
      double scale = -10.0;
      GL11.glScaled(scale, scale, scale);
      GL11.glRotated(90.0, 0.0, 1.0, 0.0);
      GL11.glTranslated(0.0, -0.5, -4.25);
   }

   @Override
   public void renderOther(ItemStack stack, ItemRenderType type, Object... data) {
      GL11.glEnable(2896);
      GL11.glRotated(180.0, 0.0, 1.0, 0.0);
      GL11.glShadeModel(7425);
      Minecraft.getMinecraft().renderEngine.bindTexture(ResourceManager.spas_12_tex);
      ResourceManager.spas_12.renderPart("MainBody");
      ResourceManager.spas_12.renderPart("PumpGrip");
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
         GL11.glTranslated(0.0, 1.5, -11.0);
         GL11.glRotated(-90.0, 0.0, 1.0, 0.0);
         GL11.glRotated(90.0 * shotRand, 1.0, 0.0, 0.0);
         renderMuzzleFlash(shot, 75, 7.5);
         GL11.glPopMatrix();
      }
   }
}

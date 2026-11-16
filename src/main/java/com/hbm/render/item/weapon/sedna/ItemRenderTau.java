package com.hbm.render.item.weapon.sedna;

import com.hbm.items.weapon.sedna.ItemGunBaseNT;
import com.hbm.main.ResourceManager;
import com.hbm.render.anim.HbmAnimations;
import net.minecraft.client.Minecraft;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.IItemRenderer.ItemRenderType;
import org.lwjgl.opengl.GL11;

public class ItemRenderTau extends ItemRenderWeaponBase {
   @Override
   protected float getTurnMagnitude(ItemStack stack) {
      return ItemGunBaseNT.getIsAiming(stack) ? 2.5F : -0.5F;
   }

   @Override
   public void setupFirstPerson(ItemStack stack) {
      GL11.glTranslated(0.0, 0.0, 0.875);
      float offset = 0.8F;
      standardAimingTransform(stack, -1.75F * offset, -1.75F * offset, 3.5F * offset, -1.75F * offset, -1.75F * offset, 3.5F * offset);
   }

   @Override
   public void renderFirstPerson(ItemStack stack) {
      Minecraft.getMinecraft().renderEngine.bindTexture(ResourceManager.tau_tex);
      double scale = 0.75;
      GL11.glScaled(scale, scale, scale);
      double[] equip = HbmAnimations.getRelevantTransformation("EQUIP");
      double[] recoil = HbmAnimations.getRelevantTransformation("RECOIL");
      double[] rotate = HbmAnimations.getRelevantTransformation("ROTATE");
      GL11.glTranslated(0.0, -1.0, -4.0);
      GL11.glRotated(equip[0], 1.0, 0.0, 0.0);
      GL11.glTranslated(0.0, 1.0, 4.0);
      GL11.glTranslated(0.0, 0.0, recoil[2]);
      GL11.glTranslated(0.0, 0.0, -2.0);
      GL11.glRotated(recoil[2] * 5.0, 1.0, 0.0, 0.0);
      GL11.glTranslated(0.0, 0.0, 2.0);
      GL11.glShadeModel(7425);
      GL11.glDisable(2884);
      ResourceManager.tau.renderPart("Body");
      GL11.glPushMatrix();
      GL11.glTranslated(0.0, -0.25, 0.0);
      GL11.glRotated(rotate[2], 0.0, 0.0, 1.0);
      GL11.glTranslated(0.0, 0.25, 0.0);
      ResourceManager.tau.renderPart("Rotor");
      GL11.glPopMatrix();
      GL11.glEnable(2884);
      GL11.glShadeModel(7424);
   }

   @Override
   public void setupThirdPerson(ItemStack stack) {
      super.setupThirdPerson(stack);
      double scale = 2.5;
      GL11.glScaled(scale, scale, scale);
      GL11.glTranslated(0.0, 1.0, 2.0);
   }

   @Override
   public void setupInv(ItemStack stack) {
      super.setupInv(stack);
      double scale = 2.0;
      GL11.glScaled(scale, scale, scale);
      GL11.glRotated(25.0, 1.0, 0.0, 0.0);
      GL11.glRotated(45.0, 0.0, 1.0, 0.0);
      GL11.glTranslated(-0.25, 0.5, 0.0);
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
      GL11.glDisable(2884);
      Minecraft.getMinecraft().renderEngine.bindTexture(ResourceManager.tau_tex);
      ResourceManager.tau.renderAll();
      GL11.glEnable(2884);
      GL11.glShadeModel(7424);
   }
}

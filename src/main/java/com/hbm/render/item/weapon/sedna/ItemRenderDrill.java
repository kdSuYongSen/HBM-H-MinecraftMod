package com.hbm.render.item.weapon.sedna;

import com.hbm.items.weapon.sedna.ItemGunBaseNT;
import com.hbm.items.weapon.sedna.mags.IMagazine;
import com.hbm.main.ResourceManager;
import com.hbm.render.anim.HbmAnimations;
import net.minecraft.client.Minecraft;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.IItemRenderer.ItemRenderType;
import org.lwjgl.opengl.GL11;

public class ItemRenderDrill extends ItemRenderWeaponBase {
   @Override
   protected float getTurnMagnitude(ItemStack stack) {
      return ItemGunBaseNT.getIsAiming(stack) ? 0.0F : -0.5F;
   }

   @Override
   public void setupFirstPerson(ItemStack stack) {
      GL11.glTranslated(0.0, 0.0, 0.875);
      float offset = 0.8F;
      standardAimingTransform(stack, -1.25F * offset, -1.75F * offset, 1.75F * offset, -1.0F * offset, -1.75F * offset, 1.25F * offset);
   }

   @Override
   public void renderFirstPerson(ItemStack stack) {
      ItemGunBaseNT gun = (ItemGunBaseNT)stack.getItem();
      Minecraft.getMinecraft().renderEngine.bindTexture(ResourceManager.drill_tex);
      double scale = 0.375;
      GL11.glScaled(scale, scale, scale);
      IMagazine mag = gun.getConfig(stack, 0).getReceivers(stack)[0].getMagazine(stack);
      double gauge = (double)mag.getAmount(stack, null) / mag.getCapacity(stack);
      double[] equip = HbmAnimations.getRelevantTransformation("EQUIP");
      double[] deploy = HbmAnimations.getRelevantTransformation("DEPLOY");
      double[] lift = HbmAnimations.getRelevantTransformation("LIFT");
      double[] spin = HbmAnimations.getRelevantTransformation("SPIN");
      GL11.glRotated(15.0 * (1.0 - deploy[0] * 0.5), 0.0, 1.0, 0.0);
      GL11.glRotated(-10.0 * (1.0 - deploy[0] * 0.5), 1.0, 0.0, 0.0);
      GL11.glTranslated(0.0, 2.0, -6.0);
      GL11.glRotated(equip[0] * -45.0, 0.0, 1.0, 0.0);
      GL11.glRotated(equip[0] * -20.0, 1.0, 0.0, 0.0);
      GL11.glTranslated(0.0, -2.0, 6.0);
      GL11.glRotated(lift[0], 1.0, 0.0, 0.0);
      GL11.glTranslated(0.0, 0.0, deploy[0]);
      GL11.glShadeModel(7425);
      ResourceManager.drill.renderPart("Base");
      GL11.glPushMatrix();
      GL11.glTranslated(1.0, 2.0625, -1.75);
      GL11.glRotated(45.0, 1.0, 0.0, 0.0);
      GL11.glRotated(-135.0 + gauge * 270.0, 0.0, 0.0, 1.0);
      GL11.glRotated(-45.0, 1.0, 0.0, 0.0);
      GL11.glTranslated(-1.0, -2.0625, 1.75);
      ResourceManager.drill.renderPart("Gauge");
      GL11.glPopMatrix();
      double rot = spin[0];
      double rot2 = rot * 5.0;
      GL11.glPushMatrix();
      GL11.glTranslated(0.0, Math.sin(rot2 * Math.PI / 180.0) * 0.125 - 0.125, 0.0);
      ResourceManager.drill.renderPart("Piston1");
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      GL11.glTranslated(0.0, Math.sin(rot2 * Math.PI / 180.0 + (Math.PI * 2.0 / 3.0)) * 0.125 - 0.125, 0.0);
      ResourceManager.drill.renderPart("Piston2");
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      GL11.glTranslated(0.0, Math.sin(rot2 * Math.PI / 180.0 + (Math.PI * 4.0 / 3.0)) * 0.125 - 0.125, 0.0);
      ResourceManager.drill.renderPart("Piston3");
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      GL11.glRotated(rot, 0.0, 0.0, -1.0);
      ResourceManager.drill.renderPart("DrillBack");
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      GL11.glRotated(rot, 0.0, 0.0, 1.0);
      ResourceManager.drill.renderPart("DrillFront");
      GL11.glPopMatrix();
      GL11.glShadeModel(7424);
   }

   @Override
   public void setupThirdPerson(ItemStack stack) {
      super.setupThirdPerson(stack);
      double scale = 2.25;
      GL11.glScaled(scale, scale, scale);
      GL11.glTranslated(1.0, -2.0, 6.0);
   }

   @Override
   public void setupInv(ItemStack stack) {
      super.setupInv(stack);
      double scale = 1.25;
      GL11.glScaled(scale, scale, scale);
      GL11.glRotated(25.0, 1.0, 0.0, 0.0);
      GL11.glRotated(45.0, 0.0, 1.0, 0.0);
      GL11.glTranslated(-0.5, 0.0, 0.0);
   }

   @Override
   public void setupModTable(ItemStack stack) {
      double scale = -8.75;
      GL11.glScaled(scale, scale, scale);
      GL11.glRotated(90.0, 0.0, 1.0, 0.0);
      GL11.glTranslated(0.0, 0.0, 0.0);
   }

   @Override
   public void renderOther(ItemStack stack, ItemRenderType type, Object... data) {
      GL11.glEnable(2896);
      GL11.glShadeModel(7425);
      Minecraft.getMinecraft().renderEngine.bindTexture(ResourceManager.drill_tex);
      ResourceManager.drill.renderAll();
      GL11.glShadeModel(7424);
   }
}

package com.hbm.render.item.weapon.sedna;

import com.hbm.items.weapon.sedna.ItemGunBaseNT;
import com.hbm.items.weapon.sedna.mags.IMagazine;
import com.hbm.main.MainRegistry;
import com.hbm.main.ResourceManager;
import com.hbm.render.anim.HbmAnimations;
import net.minecraft.client.Minecraft;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.IItemRenderer.ItemRenderType;
import org.lwjgl.opengl.GL11;

public class ItemRenderChemthrower extends ItemRenderWeaponBase {
   @Override
   protected float getTurnMagnitude(ItemStack stack) {
      return ItemGunBaseNT.getIsAiming(stack) ? 2.5F : -0.25F;
   }

   @Override
   public void setupFirstPerson(ItemStack stack) {
      GL11.glTranslated(0.0, 0.0, 0.875);
      float offset = 0.8F;
      standardAimingTransform(stack, -2.5F * offset, -2.5F * offset, 2.5F * offset, 0.0, -0.546875, 1.0);
   }

   @Override
   public void renderFirstPerson(ItemStack stack) {
      ItemGunBaseNT gun = (ItemGunBaseNT)stack.getItem();
      Minecraft.getMinecraft().renderEngine.bindTexture(ResourceManager.chemthrower_tex);
      double scale = 0.75;
      GL11.glScaled(scale, scale, scale);
      double[] equip = HbmAnimations.getRelevantTransformation("EQUIP");
      GL11.glTranslated(0.0, -2.0, -4.0);
      GL11.glRotated(equip[0], -1.0, 0.0, 0.0);
      GL11.glTranslated(0.0, 2.0, 4.0);
      GL11.glShadeModel(7425);
      GL11.glRotated(90.0, 0.0, 1.0, 0.0);
      ResourceManager.chemthrower.renderPart("Gun");
      ResourceManager.chemthrower.renderPart("Hose");
      ResourceManager.chemthrower.renderPart("Nozzle");
      GL11.glTranslated(0.0, 0.875, 1.75);
      IMagazine mag = gun.getConfig(stack, 0).getReceivers(stack)[0].getMagazine(stack);
      double d = (double)mag.getAmount(stack, MainRegistry.proxy.me().inventory) / mag.getCapacity(stack);
      GL11.glRotated(135.0 - d * 270.0, 1.0, 0.0, 0.0);
      GL11.glTranslated(0.0, -0.875, -1.75);
      ResourceManager.chemthrower.renderPart("Gauge");
      GL11.glShadeModel(7424);
   }

   @Override
   public void setupThirdPerson(ItemStack stack) {
      super.setupThirdPerson(stack);
      double scale = 2.0;
      GL11.glScaled(scale, scale, scale);
      GL11.glTranslated(0.0, -2.5, 0.5);
   }

   @Override
   public void setupInv(ItemStack stack) {
      super.setupInv(stack);
      double scale = 2.0;
      GL11.glScaled(scale, scale, scale);
      GL11.glRotated(25.0, 1.0, 0.0, 0.0);
      GL11.glRotated(45.0, 0.0, 1.0, 0.0);
      GL11.glTranslated(0.875, 0.0, 0.0);
   }

   @Override
   public void setupModTable(ItemStack stack) {
      double scale = -10.0;
      GL11.glScaled(scale, scale, scale);
      GL11.glRotated(90.0, 0.0, 1.0, 0.0);
      GL11.glTranslated(0.0, -0.5, -0.5);
   }

   @Override
   public void renderOther(ItemStack stack, ItemRenderType type, Object... data) {
      GL11.glEnable(2896);
      GL11.glRotated(90.0, 0.0, 1.0, 0.0);
      GL11.glShadeModel(7425);
      Minecraft.getMinecraft().renderEngine.bindTexture(ResourceManager.chemthrower_tex);
      ResourceManager.chemthrower.renderPart("Gun");
      ResourceManager.chemthrower.renderPart("Hose");
      ResourceManager.chemthrower.renderPart("Nozzle");
      ResourceManager.chemthrower.renderPart("Gauge");
      GL11.glShadeModel(7424);
   }
}

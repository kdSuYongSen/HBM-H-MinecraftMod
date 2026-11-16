package com.hbm.render.item.weapon.sedna;

import com.hbm.items.ModItems;
import com.hbm.items.weapon.sedna.ItemGunBaseNT;
import com.hbm.items.weapon.sedna.mags.IMagazine;
import com.hbm.main.MainRegistry;
import com.hbm.main.ResourceManager;
import com.hbm.render.anim.HbmAnimations;
import net.minecraft.client.Minecraft;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.IItemRenderer.ItemRenderType;
import org.lwjgl.opengl.GL11;

public class ItemRenderFlamer extends ItemRenderWeaponBase {
   public ResourceLocation texture;

   public ItemRenderFlamer(ResourceLocation texture) {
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
      standardAimingTransform(stack, -1.5F * offset, -1.5F * offset, 2.75F * offset, 0.0, -0.578125, 0.25);
   }

   @Override
   public void renderFirstPerson(ItemStack stack) {
      ItemGunBaseNT gun = (ItemGunBaseNT)stack.getItem();
      Minecraft.getMinecraft().renderEngine.bindTexture(this.texture);
      double scale = 0.375;
      GL11.glScaled(scale, scale, scale);
      double[] equip = HbmAnimations.getRelevantTransformation("EQUIP");
      double[] rotate = HbmAnimations.getRelevantTransformation("ROTATE");
      GL11.glTranslated(0.0, 2.0, -6.0);
      GL11.glRotated(-equip[0], 1.0, 0.0, 0.0);
      GL11.glTranslated(0.0, -2.0, 6.0);
      GL11.glTranslated(0.0, 1.0, 0.0);
      GL11.glRotated(rotate[2], 0.0, 0.0, 1.0);
      GL11.glTranslated(0.0, -1.0, 0.0);
      GL11.glShadeModel(7425);
      GL11.glPushMatrix();
      HbmAnimations.applyRelevantTransformation("Gun");
      ResourceManager.flamethrower.renderPart("Gun");
      if (this.hasShield(stack)) {
         ResourceManager.flamethrower.renderPart("HeatShield");
      }

      GL11.glPopMatrix();
      GL11.glPushMatrix();
      HbmAnimations.applyRelevantTransformation("Tank");
      ResourceManager.flamethrower.renderPart("Tank");
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      HbmAnimations.applyRelevantTransformation("Gauge");
      GL11.glTranslated(1.25, 1.25, 0.0);
      IMagazine mag = gun.getConfig(stack, 0).getReceivers(stack)[0].getMagazine(stack);
      GL11.glRotated(-135.0 + mag.getAmount(stack, MainRegistry.proxy.me().inventory) * 270.0 / mag.getCapacity(stack), 0.0, 0.0, 1.0);
      GL11.glTranslated(-1.25, -1.25, 0.0);
      ResourceManager.flamethrower.renderPart("Gauge");
      GL11.glPopMatrix();
      GL11.glShadeModel(7424);
   }

   @Override
   public void setupThirdPerson(ItemStack stack) {
      super.setupThirdPerson(stack);
      double scale = 1.75;
      GL11.glScaled(scale, scale, scale);
      GL11.glTranslated(0.0, -3.0, 4.0);
   }

   @Override
   public void setupInv(ItemStack stack) {
      super.setupInv(stack);
      double scale = 1.25;
      GL11.glScaled(scale, scale, scale);
      GL11.glRotated(25.0, 1.0, 0.0, 0.0);
      GL11.glRotated(45.0, 0.0, 1.0, 0.0);
      GL11.glTranslated(-1.0, 1.0, 0.0);
   }

   @Override
   public void setupModTable(ItemStack stack) {
      double scale = -7.5;
      GL11.glScaled(scale, scale, scale);
      GL11.glRotated(90.0, 0.0, 1.0, 0.0);
      GL11.glTranslated(0.0, 0.0, 1.0);
   }

   @Override
   public void renderOther(ItemStack stack, ItemRenderType type, Object... data) {
      GL11.glEnable(2896);
      GL11.glShadeModel(7425);
      Minecraft.getMinecraft().renderEngine.bindTexture(this.texture);
      ResourceManager.flamethrower.renderPart("Gun");
      ResourceManager.flamethrower.renderPart("Tank");
      ResourceManager.flamethrower.renderPart("Gauge");
      if (this.hasShield(stack)) {
         ResourceManager.flamethrower.renderPart("HeatShield");
      }

      GL11.glShadeModel(7424);
   }

   public boolean hasShield(ItemStack stack) {
      return stack.getItem() == ModItems.gun_flamer_daybreaker;
   }
}
